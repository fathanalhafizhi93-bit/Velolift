package com.fathan.ironpulse.model

import androidx.compose.runtime.Immutable
import java.util.Locale

@Immutable
data class MascotProgressionSuggestion(
    val exerciseId: String,
    val exerciseName: String,
    val muscleGroup: MuscleGroup,
    val trackingMode: ExerciseTrackingMode,
    val usesWeight: Boolean,
    val currentWeightKg: Double,
    val suggestedWeightKg: Double,
    val currentReps: String,
    val suggestedReps: String,
    val currentDurationSeconds: Int,
    val suggestedDurationSeconds: Int,
    val lastSessionDateKey: String,
    val lastSummaryId: String,
    val lastSummaryEn: String,
    val reasonId: String,
    val reasonEn: String,
    val isApplied: Boolean = false
)

@Immutable
data class ActiveSetReminderTarget(
    val exerciseId: String,
    val exerciseName: String,
    val nextSetNumber: Int,
    val totalSets: Int,
    val idleSeconds: Int = 0
)

object MascotCoachEvaluator {

    private const val WEIGHT_EPSILON = 0.05

    fun parseTargetRepBaseline(rawReps: String): Int {
        val nums = Regex("\\d+").findAll(rawReps).mapNotNull { it.value.toIntOrNull() }.toList()
        if (nums.isEmpty()) return 10
        return nums.first().coerceIn(1, 100)
    }

    fun parseTargetRepUpper(rawReps: String): Int {
        val nums = Regex("\\d+").findAll(rawReps).mapNotNull { it.value.toIntOrNull() }.toList()
        if (nums.isEmpty()) return 10
        return nums.last().coerceIn(1, 100)
    }

    fun evaluateProgressionSuggestions(
        todaySchedule: DaySchedule?,
        todayLog: WorkoutLog?,
        workoutHistory: List<WorkoutLog>,
        appliedExerciseIds: Set<String> = emptySet()
    ): List<MascotProgressionSuggestion> {
        if (todaySchedule == null || !todaySchedule.isGymDay || todaySchedule.exercises.isEmpty()) {
            return emptyList()
        }

        val todayDateKey = todayLog?.dateKey
        val orderedHistory = workoutHistory
            .filter { it.dateKey != todayDateKey }
            .sortedByDescending { it.dateKey }

        if (orderedHistory.isEmpty()) {
            return emptyList()
        }

        val results = mutableListOf<MascotProgressionSuggestion>()

        for (ex in todaySchedule.exercises) {
            val matchedLogWithEntry = findLatestExerciseHistory(ex, orderedHistory)
            if (matchedLogWithEntry == null) continue

            val (histLog, histEntry) = matchedLogWithEntry
            val completedSets = histEntry.sets.filter { it.completed }
            if (completedSets.isEmpty()) continue

            val safeUsesWeight = GymModelHelpers.resolveUsesWeight(
                usesWeight = ex.usesWeight,
                trackingMode = ex.trackingMode,
                targetWeightKg = ex.targetWeightKg,
                equipment = ex.equipment
            )

            when {
                ex.trackingMode == ExerciseTrackingMode.TIMER -> {
                    val targetDur = GymModelHelpers.resolveTargetDurationSeconds(
                        targetDurationSeconds = ex.targetDurationSeconds,
                        targetReps = ex.targetReps
                    )
                    val allSetsHitDuration = completedSets.size >= ex.targetSets &&
                        completedSets.all { it.durationSeconds >= targetDur }
                    if (!allSetsHitDuration) continue

                    val avgDur = completedSets.map { it.durationSeconds }.average().toInt().coerceAtLeast(targetDur)
                    val baseDur = maxOf(targetDur, avgDur)
                    val step = if (baseDur >= 60) 10 else 5
                    val suggestedDur = (baseDur + step).coerceAtMost(1800)
                    if (suggestedDur <= targetDur && ex.id !in appliedExerciseIds) continue

                    results += MascotProgressionSuggestion(
                        exerciseId = ex.id,
                        exerciseName = ex.name,
                        muscleGroup = ex.muscleGroup,
                        trackingMode = ex.trackingMode,
                        usesWeight = false,
                        currentWeightKg = 0.0,
                        suggestedWeightKg = 0.0,
                        currentReps = ex.targetReps,
                        suggestedReps = ex.targetReps,
                        currentDurationSeconds = targetDur,
                        suggestedDurationSeconds = suggestedDur.coerceAtLeast(targetDur),
                        lastSessionDateKey = histLog.dateKey,
                        lastSummaryId = "Sesi lalu: ${completedSets.size} set tuntas (${targetDur}d)",
                        lastSummaryEn = "Last session: ${completedSets.size} sets hit (${targetDur}s)",
                        reasonId = "Semua target durasi tuntas rapi — siap tambah +${step} detik.",
                        reasonEn = "All timed sets met target cleanly — ready for +${step}s.",
                        isApplied = ex.id in appliedExerciseIds
                    )
                }

                safeUsesWeight -> {
                    val repFloor = parseTargetRepBaseline(ex.targetReps)
                    val maxLoggedWeight = completedSets.maxOf { it.weightKg }
                    val minLoggedReps = completedSets.minOf { it.reps }
                    val metSets = completedSets.size >= ex.targetSets
                    val metReps = minLoggedReps >= repFloor
                    if (!metSets || !metReps) continue

                    // If user already bumped schedule weight meaningfully above last session's weight,
                    // wait until they complete a session at the new weight (unless applied in this hub session).
                    if (ex.targetWeightKg > maxLoggedWeight + WEIGHT_EPSILON && ex.id !in appliedExerciseIds) {
                        continue
                    }

                    val baseWeight = maxOf(ex.targetWeightKg, maxLoggedWeight)
                    val stepKg = when {
                        baseWeight <= 0.0 -> 2.5
                        baseWeight >= 20.0 -> 2.5
                        else -> 1.25
                    }
                    val rawSuggested = (baseWeight + stepKg).coerceAtMost(999.0)
                    val roundedSuggested = ((rawSuggested * 4.0).let { kotlin.math.round(it) }) / 4.0
                    if (roundedSuggested <= ex.targetWeightKg + WEIGHT_EPSILON && ex.id !in appliedExerciseIds) {
                        continue
                    }

                    val lastWeightLabel = GymModelHelpers.formatWeight(maxLoggedWeight)
                    val stepLabel = GymModelHelpers.formatWeight(stepKg)
                    results += MascotProgressionSuggestion(
                        exerciseId = ex.id,
                        exerciseName = ex.name,
                        muscleGroup = ex.muscleGroup,
                        trackingMode = ex.trackingMode,
                        usesWeight = true,
                        currentWeightKg = ex.targetWeightKg,
                        suggestedWeightKg = roundedSuggested,
                        currentReps = ex.targetReps,
                        suggestedReps = ex.targetReps,
                        currentDurationSeconds = 0,
                        suggestedDurationSeconds = 0,
                        lastSessionDateKey = histLog.dateKey,
                        lastSummaryId = "Sesi lalu: ${completedSets.size}x${minLoggedReps} @ $lastWeightLabel kg",
                        lastSummaryEn = "Last session: ${completedSets.size}x${minLoggedReps} @ $lastWeightLabel kg",
                        reasonId = "Semua target set & rep tuntas penuh — siap naik +$stepLabel kg.",
                        reasonEn = "All target sets & reps completed cleanly — ready for +$stepLabel kg.",
                        isApplied = ex.id in appliedExerciseIds
                    )
                }

                else -> {
                    val repBase = parseTargetRepUpper(ex.targetReps)
                    val minLoggedReps = completedSets.minOf { it.reps }
                    if (completedSets.size < ex.targetSets || minLoggedReps < repBase) continue

                    val step = if (repBase >= 12) 2 else 1
                    val suggestedRepsNum = (maxOf(repBase, minLoggedReps) + step).coerceAtMost(50)
                    if (suggestedRepsNum <= repBase && ex.id !in appliedExerciseIds) continue

                    results += MascotProgressionSuggestion(
                        exerciseId = ex.id,
                        exerciseName = ex.name,
                        muscleGroup = ex.muscleGroup,
                        trackingMode = ex.trackingMode,
                        usesWeight = false,
                        currentWeightKg = 0.0,
                        suggestedWeightKg = 0.0,
                        currentReps = ex.targetReps,
                        suggestedReps = suggestedRepsNum.toString(),
                        currentDurationSeconds = 0,
                        suggestedDurationSeconds = 0,
                        lastSessionDateKey = histLog.dateKey,
                        lastSummaryId = "Sesi lalu: ${completedSets.size}x${minLoggedReps} rep",
                        lastSummaryEn = "Last session: ${completedSets.size}x${minLoggedReps} reps",
                        reasonId = "Kontrol gerakan stabil di semua set — coba naik +$step rep.",
                        reasonEn = "Consistent control across all sets — push +$step reps.",
                        isApplied = ex.id in appliedExerciseIds
                    )
                }
            }
        }

        return results
    }

    private fun findLatestExerciseHistory(
        exercise: ExerciseItem,
        orderedHistory: List<WorkoutLog>
    ): Pair<WorkoutLog, WorkoutLogEntry>? {
        val normName = exercise.name.trim().lowercase(Locale.ROOT)
        for (log in orderedHistory) {
            val byId = log.entries.firstOrNull {
                it.exerciseId == exercise.id && it.sets.any { s -> s.completed }
            }
            if (byId != null) return log to byId

            val byName = log.entries.firstOrNull {
                it.name.trim().lowercase(Locale.ROOT) == normName && it.sets.any { s -> s.completed }
            }
            if (byName != null) return log to byName
        }
        return null
    }

    fun findNextPendingSet(
        todaySchedule: DaySchedule?,
        todayEntries: List<WorkoutLogEntry>
    ): ActiveSetReminderTarget? {
        if (todaySchedule == null || !todaySchedule.isGymDay || todayEntries.isEmpty()) {
            return null
        }
        for (entry in todayEntries) {
            val pendingSet = entry.sets.firstOrNull { !it.completed }
            if (pendingSet != null) {
                return ActiveSetReminderTarget(
                    exerciseId = entry.exerciseId,
                    exerciseName = entry.name,
                    nextSetNumber = pendingSet.setNumber,
                    totalSets = entry.sets.size.coerceAtLeast(1)
                )
            }
        }
        return null
    }

    fun evaluateRestCountdownCue(
        remainingSeconds: Int,
        isActive: Boolean,
        exerciseName: String,
        lang: AppLanguage,
        personality: MascotPersonality,
        spokenMarks: Set<Int>
    ): Pair<Int, String>? {
        if (!isActive || remainingSeconds <= 0) return null
        if (remainingSeconds in spokenMarks) return null

        val cleanEx = exerciseName.trim()
        val markText = when (remainingSeconds) {
            10 -> when {
                lang == AppLanguage.EN && personality == MascotPersonality.COACH ->
                    if (cleanEx.isNotEmpty()) "10 seconds. Get ready for $cleanEx." else "10 seconds. Get set."
                lang == AppLanguage.EN ->
                    if (cleanEx.isNotEmpty()) "10 seconds left for $cleanEx!" else "10 seconds left!"
                personality == MascotPersonality.COACH ->
                    if (cleanEx.isNotEmpty()) "10 detik. Siapkan posisi $cleanEx." else "10 detik. Siapkan posisi."
                else ->
                    if (cleanEx.isNotEmpty()) "10 detik lagi untuk $cleanEx!" else "10 detik lagi!"
            }
            5 -> "5"
            4 -> "4"
            3 -> "3"
            2 -> "2"
            1 -> "1"
            else -> null
        } ?: return null

        return remainingSeconds to markText
    }

    fun restFinishedCue(
        exerciseName: String,
        lang: AppLanguage,
        personality: MascotPersonality
    ): String {
        val cleanEx = exerciseName.trim()
        return when {
            lang == AppLanguage.EN && personality == MascotPersonality.COACH ->
                if (cleanEx.isNotEmpty()) "Time. Hit $cleanEx now!" else "Time. Next set now!"
            lang == AppLanguage.EN ->
                if (cleanEx.isNotEmpty()) "Go! Time for $cleanEx!" else "Go! Next set!"
            personality == MascotPersonality.COACH ->
                if (cleanEx.isNotEmpty()) "Waktu habis. Lanjut $cleanEx!" else "Waktu habis. Lanjut set berikutnya!"
            else ->
                if (cleanEx.isNotEmpty()) "Lanjut! Ayo mulai $cleanEx!" else "Lanjut! Set berikutnya!"
        }
    }

    fun evaluateActiveSetReminder(
        todaySchedule: DaySchedule?,
        entries: List<WorkoutLogEntry>,
        restActive: Boolean,
        lastSetCompletedAtMs: Long,
        nowMs: Long,
        lastReminderAtMs: Long,
        idleThresholdMs: Long = 150_000L,
        cooldownMs: Long = 180_000L
    ): ActiveSetReminderTarget? {
        if (restActive || lastSetCompletedAtMs <= 0L) return null
        val elapsedIdle = nowMs - lastSetCompletedAtMs
        if (elapsedIdle < idleThresholdMs) return null
        if (lastReminderAtMs > 0L && nowMs - lastReminderAtMs < cooldownMs) return null

        val hasCompletedAny = entries.any { e -> e.sets.any { it.completed } }
        if (!hasCompletedAny) return null

        val nextTarget = findNextPendingSet(todaySchedule, entries) ?: return null
        return nextTarget.copy(idleSeconds = (elapsedIdle / 1000L).toInt().coerceAtLeast(1))
    }
}
