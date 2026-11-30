package com.fathan.ironpulse.model

import androidx.compose.runtime.Immutable
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

@Immutable
data class ExercisePersonalRecord(
    val exerciseKey: String,
    val name: String,
    val muscleGroup: MuscleGroup,
    val trackingMode: ExerciseTrackingMode,
    val usesWeight: Boolean,
    val bestWeightKg: Double,
    val bestWeightReps: Int,
    val bestWeightDateKey: String,
    val bestEst1RmKg: Double,
    val bestEst1RmDateKey: String,
    val bestReps: Int,
    val bestRepsDateKey: String,
    val bestSessionVolumeKg: Double,
    val bestSessionVolumeDateKey: String,
    val bestDurationSeconds: Int,
    val bestDurationDateKey: String,
    val latestDateKey: String,
    val sessionCount: Int,
    val isRecentPr: Boolean
)

@Immutable
data class NewPrAchievement(
    val exerciseName: String,
    val isWeightPr: Boolean,
    val isOneRmPr: Boolean,
    val isDurationPr: Boolean,
    val newWeightKg: Double,
    val newEst1RmKg: Double,
    val newDurationSeconds: Int
)

@Immutable
data class VolumeTrendPoint(
    val dateKey: String,
    val label: String,
    val focusTitle: String,
    val volumeKg: Double,
    val completedSets: Int,
    val durationMinutes: Int
)

@Immutable
data class VolumeTrendSummary(
    val points: List<VolumeTrendPoint>,
    val totalVolumeKg: Double,
    val averageSessionVolumeKg: Double,
    val deltaPercent: Double?,
    val totalSessions: Int
)

@Immutable
data class ExerciseProgressOption(
    val exerciseKey: String,
    val name: String,
    val muscleGroup: MuscleGroup,
    val trackingMode: ExerciseTrackingMode,
    val usesWeight: Boolean,
    val sessionCount: Int
)

@Immutable
data class ExerciseProgressPoint(
    val dateKey: String,
    val label: String,
    val est1RmKg: Double,
    val maxWeightKg: Double,
    val maxReps: Int,
    val sessionVolumeKg: Double,
    val maxDurationSeconds: Int
)

@Immutable
data class MuscleGroupStats(
    val muscleGroup: MuscleGroup,
    val completedSets: Int,
    val volumeKg: Double,
    val sharePercent: Float,
    val heatIntensity: Float,
    val topExercises: List<String>
)

@Immutable
data class MuscleAnalyticsSummary(
    val period: AnalyticsPeriod,
    val totalCompletedSets: Int,
    val totalVolumeKg: Double,
    val groupStats: Map<MuscleGroup, MuscleGroupStats>,
    val regionHeat: Map<MuscleRegion, Float>,
    val pushSets: Int,
    val pullSets: Int,
    val upperSets: Int,
    val lowerSets: Int,
    val dominantMuscle: MuscleGroup?,
    val undertrainedMuscle: MuscleGroup?
)

/**
 * Pure deterministic analytics evaluator that computes Personal Records, Epley 1RM,
 * volume trends, per-exercise strength progression, and anatomical muscle heatmaps
 * directly from merged WorkoutLogs without requiring any external backend schema change.
 */
object WorkoutAnalyticsEvaluator {

    private val dateParser = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
    }

    private val shortLabelFormat = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat = SimpleDateFormat("dd/MM", Locale.US)
    }

    fun mergeWorkoutLogs(
        workoutHistory: List<WorkoutLog>,
        todayLog: WorkoutLog?
    ): List<WorkoutLog> {
        val byDate = LinkedHashMap<String, WorkoutLog>(workoutHistory.size + 1)
        workoutHistory.forEach { byDate[it.dateKey] = it }
        if (todayLog != null) {
            val existing = byDate[todayLog.dateKey]
            val todayDone = todayLog.entries.sumOf { e -> e.sets.count { it.completed } }
            val existingDone = existing?.entries?.sumOf { e -> e.sets.count { it.completed } } ?: -1
            if (existing == null || todayDone >= existingDone) {
                byDate[todayLog.dateKey] = todayLog
            }
        }
        return byDate.values.toList()
    }

    fun normalizeExerciseKey(name: String): String =
        name.trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), " ")

    fun estimateOneRepMaxKg(weightKg: Double, reps: Int): Double {
        if (weightKg <= 0.0 || reps <= 0) return 0.0
        if (reps == 1) return weightKg
        return weightKg * (1.0 + reps.coerceAtMost(30) / 30.0)
    }

    fun computePersonalRecords(
        logs: List<WorkoutLog>,
        referenceDateKey: String = GymModelHelpers.formatLocalDateKey()
    ): List<ExercisePersonalRecord> {
        data class Acc(
            var displayName: String,
            var muscleGroup: MuscleGroup,
            var trackingMode: ExerciseTrackingMode,
            var usesWeight: Boolean,
            var bestWeightKg: Double = 0.0,
            var bestWeightReps: Int = 0,
            var bestWeightDateKey: String = "",
            var bestEst1RmKg: Double = 0.0,
            var bestEst1RmDateKey: String = "",
            var bestReps: Int = 0,
            var bestRepsDateKey: String = "",
            var bestSessionVolumeKg: Double = 0.0,
            var bestSessionVolumeDateKey: String = "",
            var bestDurationSeconds: Int = 0,
            var bestDurationDateKey: String = "",
            var latestDateKey: String = "",
            val sessionDates: MutableSet<String> = LinkedHashSet()
        )

        val map = LinkedHashMap<String, Acc>()
        val sortedLogs = logs.sortedBy { it.dateKey }
        val refEpochMs = parseDateMs(referenceDateKey)

        for (log in sortedLogs) {
            for (entry in log.entries) {
                val doneSets = entry.sets.filter { it.completed }
                if (doneSets.isEmpty()) continue
                val key = normalizeExerciseKey(entry.name)
                if (key.isBlank()) continue

                val acc = map.getOrPut(key) {
                    Acc(
                        displayName = entry.name.trim(),
                        muscleGroup = entry.muscleGroup,
                        trackingMode = entry.trackingMode,
                        usesWeight = entry.usesWeight
                    )
                }
                acc.displayName = entry.name.trim()
                acc.muscleGroup = entry.muscleGroup
                acc.trackingMode = entry.trackingMode
                acc.usesWeight = entry.usesWeight
                acc.sessionDates += log.dateKey
                if (log.dateKey >= acc.latestDateKey) {
                    acc.latestDateKey = log.dateKey
                }

                var sessionVol = 0.0
                for (set in doneSets) {
                    if (entry.trackingMode == ExerciseTrackingMode.TIMER) {
                        if (set.durationSeconds > acc.bestDurationSeconds ||
                            (set.durationSeconds == acc.bestDurationSeconds && log.dateKey >= acc.bestDurationDateKey)
                        ) {
                            if (set.durationSeconds >= acc.bestDurationSeconds && set.durationSeconds > 0) {
                                acc.bestDurationSeconds = set.durationSeconds
                                acc.bestDurationDateKey = log.dateKey
                            }
                        }
                    } else {
                        if (set.reps > acc.bestReps) {
                            acc.bestReps = set.reps
                            acc.bestRepsDateKey = log.dateKey
                        }
                        if (entry.usesWeight && set.weightKg > 0.0) {
                            val est1Rm = estimateOneRepMaxKg(set.weightKg, set.reps)
                            sessionVol += set.weightKg * set.reps
                            if (set.weightKg > acc.bestWeightKg ||
                                (set.weightKg == acc.bestWeightKg && set.reps > acc.bestWeightReps)
                            ) {
                                acc.bestWeightKg = set.weightKg
                                acc.bestWeightReps = set.reps
                                acc.bestWeightDateKey = log.dateKey
                            }
                            if (est1Rm > acc.bestEst1RmKg) {
                                acc.bestEst1RmKg = est1Rm
                                acc.bestEst1RmDateKey = log.dateKey
                            }
                        }
                    }
                }
                if (sessionVol > acc.bestSessionVolumeKg) {
                    acc.bestSessionVolumeKg = sessionVol
                    acc.bestSessionVolumeDateKey = log.dateKey
                }
            }
        }

        return map.entries.map { (key, acc) ->
            val prDateKey = listOf(
                acc.bestEst1RmDateKey,
                acc.bestWeightDateKey,
                acc.bestDurationDateKey,
                acc.bestRepsDateKey
            ).filter { it.isNotBlank() }.maxOrNull().orEmpty()
            val prEpoch = parseDateMs(prDateKey)
            val isRecent = refEpochMs != null && prEpoch != null &&
                ((refEpochMs - prEpoch) in 0L..(7L * 86_400_000L))
            ExercisePersonalRecord(
                exerciseKey = key,
                name = acc.displayName,
                muscleGroup = acc.muscleGroup,
                trackingMode = acc.trackingMode,
                usesWeight = acc.usesWeight,
                bestWeightKg = acc.bestWeightKg,
                bestWeightReps = acc.bestWeightReps,
                bestWeightDateKey = acc.bestWeightDateKey,
                bestEst1RmKg = acc.bestEst1RmKg,
                bestEst1RmDateKey = acc.bestEst1RmDateKey,
                bestReps = acc.bestReps,
                bestRepsDateKey = acc.bestRepsDateKey,
                bestSessionVolumeKg = acc.bestSessionVolumeKg,
                bestSessionVolumeDateKey = acc.bestSessionVolumeDateKey,
                bestDurationSeconds = acc.bestDurationSeconds,
                bestDurationDateKey = acc.bestDurationDateKey,
                latestDateKey = acc.latestDateKey,
                sessionCount = acc.sessionDates.size,
                isRecentPr = isRecent
            )
        }.sortedWith(
            compareByDescending<ExercisePersonalRecord> { it.isRecentPr }
                .thenByDescending { it.bestEst1RmKg }
                .thenByDescending { it.bestDurationSeconds }
                .thenByDescending { it.sessionCount }
        )
    }

    /**
     * Checks whether a newly completed set breaks a prior established record for that exercise.
     * Requires at least one previously completed set of the same exercise so day-1 set #1
     * establishes a baseline rather than falsely firing a PR toast.
     */
    fun detectNewPrsInSet(
        exerciseName: String,
        completedSet: WorkoutSetLog,
        trackingMode: ExerciseTrackingMode,
        usesWeight: Boolean,
        priorLogs: List<WorkoutLog>,
        todayEntriesBeforeSet: List<WorkoutLogEntry>,
        todayDateKey: String
    ): NewPrAchievement? {
        if (!completedSet.completed) return null
        val targetKey = normalizeExerciseKey(exerciseName)
        if (targetKey.isBlank()) return null

        var hasPriorCompletedSet = false
        var prevBestWeight = 0.0
        var prevBestEst1Rm = 0.0
        var prevBestDuration = 0

        fun scanEntry(entry: WorkoutLogEntry) {
            if (normalizeExerciseKey(entry.name) != targetKey) return
            entry.sets.filter { it.completed }.forEach { s ->
                hasPriorCompletedSet = true
                if (entry.trackingMode == ExerciseTrackingMode.TIMER) {
                    if (s.durationSeconds > prevBestDuration) prevBestDuration = s.durationSeconds
                } else if (entry.usesWeight && s.weightKg > 0.0) {
                    if (s.weightKg > prevBestWeight) prevBestWeight = s.weightKg
                    val e1rm = estimateOneRepMaxKg(s.weightKg, s.reps)
                    if (e1rm > prevBestEst1Rm) prevBestEst1Rm = e1rm
                }
            }
        }

        priorLogs.filter { it.dateKey != todayDateKey }.forEach { log ->
            log.entries.forEach(::scanEntry)
        }
        todayEntriesBeforeSet.forEach { entry ->
            if (normalizeExerciseKey(entry.name) != targetKey) return@forEach
            entry.sets.filter { it.completed && it.setNumber != completedSet.setNumber }.forEach { s ->
                hasPriorCompletedSet = true
                if (entry.trackingMode == ExerciseTrackingMode.TIMER) {
                    if (s.durationSeconds > prevBestDuration) prevBestDuration = s.durationSeconds
                } else if (entry.usesWeight && s.weightKg > 0.0) {
                    if (s.weightKg > prevBestWeight) prevBestWeight = s.weightKg
                    val e1rm = estimateOneRepMaxKg(s.weightKg, s.reps)
                    if (e1rm > prevBestEst1Rm) prevBestEst1Rm = e1rm
                }
            }
        }

        if (!hasPriorCompletedSet) return null

        return if (trackingMode == ExerciseTrackingMode.TIMER) {
            val isDurPr = completedSet.durationSeconds > prevBestDuration && completedSet.durationSeconds > 0
            if (!isDurPr) null else NewPrAchievement(
                exerciseName = exerciseName.trim(),
                isWeightPr = false,
                isOneRmPr = false,
                isDurationPr = true,
                newWeightKg = 0.0,
                newEst1RmKg = 0.0,
                newDurationSeconds = completedSet.durationSeconds
            )
        } else if (usesWeight && completedSet.weightKg > 0.0) {
            val newEst = estimateOneRepMaxKg(completedSet.weightKg, completedSet.reps)
            val isWeightPr = completedSet.weightKg > prevBestWeight + 0.05
            val is1RmPr = newEst > prevBestEst1Rm + 0.25
            if (!isWeightPr && !is1RmPr) null else NewPrAchievement(
                exerciseName = exerciseName.trim(),
                isWeightPr = isWeightPr,
                isOneRmPr = is1RmPr,
                isDurationPr = false,
                newWeightKg = completedSet.weightKg,
                newEst1RmKg = newEst,
                newDurationSeconds = 0
            )
        } else {
            null
        }
    }

    fun buildVolumeTrend(
        logs: List<WorkoutLog>,
        period: AnalyticsPeriod,
        todayDateKey: String = GymModelHelpers.formatLocalDateKey()
    ): VolumeTrendSummary {
        val currentLogs = filterLogsForPeriod(logs, period, todayDateKey, offsetPeriod = false)
            .filter { log -> log.entries.any { e -> e.sets.any { it.completed } } || log.completed }
            .sortedBy { it.dateKey }

        val points = currentLogs.map { log ->
            val vol = logVolumeKg(log)
            val doneSets = log.entries.sumOf { e -> e.sets.count { it.completed } }
            VolumeTrendPoint(
                dateKey = log.dateKey,
                label = formatShortDateLabel(log.dateKey),
                focusTitle = log.focusTitle,
                volumeKg = vol,
                completedSets = doneSets,
                durationMinutes = (log.activeDurationSeconds / 60).coerceAtLeast(0)
            )
        }

        val totalVol = points.sumOf { it.volumeKg }
        val avgVol = if (points.isNotEmpty()) totalVol / points.size else 0.0

        val deltaPct: Double? = if (period.days != null) {
            val prevLogs = filterLogsForPeriod(logs, period, todayDateKey, offsetPeriod = true)
                .filter { log -> log.entries.any { e -> e.sets.any { it.completed } } || log.completed }
            val prevVol = prevLogs.sumOf { logVolumeKg(it) }
            if (prevVol > 0.0) {
                ((totalVol - prevVol) / prevVol) * 100.0
            } else null
        } else null

        return VolumeTrendSummary(
            points = points,
            totalVolumeKg = totalVol,
            averageSessionVolumeKg = avgVol,
            deltaPercent = deltaPct,
            totalSessions = points.size
        )
    }

    fun listExerciseOptions(logs: List<WorkoutLog>): List<ExerciseProgressOption> {
        val sorted = logs.sortedBy { it.dateKey }
        val map = LinkedHashMap<String, Triple<WorkoutLogEntry, MutableSet<String>, String>>()
        for (log in sorted) {
            for (entry in log.entries) {
                if (entry.sets.none { it.completed }) continue
                val key = normalizeExerciseKey(entry.name)
                if (key.isBlank()) continue
                val existing = map[key]
                if (existing == null) {
                    map[key] = Triple(entry, linkedSetOf(log.dateKey), log.dateKey)
                } else {
                    existing.second += log.dateKey
                    map[key] = Triple(entry, existing.second, log.dateKey)
                }
            }
        }
        return map.entries.map { (key, triple) ->
            val entry = triple.first
            ExerciseProgressOption(
                exerciseKey = key,
                name = entry.name.trim(),
                muscleGroup = entry.muscleGroup,
                trackingMode = entry.trackingMode,
                usesWeight = entry.usesWeight,
                sessionCount = triple.second.size
            )
        }.sortedWith(
            compareByDescending<ExerciseProgressOption> { it.sessionCount }
                .thenBy { it.name }
        )
    }

    fun buildExerciseProgress(
        logs: List<WorkoutLog>,
        exerciseKey: String,
        period: AnalyticsPeriod,
        todayDateKey: String = GymModelHelpers.formatLocalDateKey()
    ): List<ExerciseProgressPoint> {
        val target = exerciseKey.trim().lowercase(Locale.ROOT)
        if (target.isBlank()) return emptyList()
        val scoped = filterLogsForPeriod(logs, period, todayDateKey, offsetPeriod = false)
            .sortedBy { it.dateKey }

        val out = mutableListOf<ExerciseProgressPoint>()
        for (log in scoped) {
            val matching = log.entries.filter {
                normalizeExerciseKey(it.name) == target && it.sets.any { s -> s.completed }
            }
            if (matching.isEmpty()) continue
            var maxEst1Rm = 0.0
            var maxWeight = 0.0
            var maxReps = 0
            var sessionVol = 0.0
            var maxDur = 0
            matching.forEach { entry ->
                entry.sets.filter { it.completed }.forEach { s ->
                    if (entry.trackingMode == ExerciseTrackingMode.TIMER) {
                        if (s.durationSeconds > maxDur) maxDur = s.durationSeconds
                    } else {
                        if (s.reps > maxReps) maxReps = s.reps
                        if (entry.usesWeight && s.weightKg > 0.0) {
                            if (s.weightKg > maxWeight) maxWeight = s.weightKg
                            val est = estimateOneRepMaxKg(s.weightKg, s.reps)
                            if (est > maxEst1Rm) maxEst1Rm = est
                            sessionVol += s.weightKg * s.reps
                        }
                    }
                }
            }
            out += ExerciseProgressPoint(
                dateKey = log.dateKey,
                label = formatShortDateLabel(log.dateKey),
                est1RmKg = maxEst1Rm,
                maxWeightKg = maxWeight,
                maxReps = maxReps,
                sessionVolumeKg = sessionVol,
                maxDurationSeconds = maxDur
            )
        }
        return out
    }

    fun computeMuscleAnalytics(
        logs: List<WorkoutLog>,
        period: AnalyticsPeriod,
        todayDateKey: String = GymModelHelpers.formatLocalDateKey()
    ): MuscleAnalyticsSummary {
        val scoped = filterLogsForPeriod(logs, period, todayDateKey, offsetPeriod = false)

        val groupSets = mutableMapOf<MuscleGroup, Int>()
        val groupVol = mutableMapOf<MuscleGroup, Double>()
        val groupExerciseCounts = mutableMapOf<MuscleGroup, MutableMap<String, Int>>()
        val regionScores = mutableMapOf<MuscleRegion, Float>()

        var pushSets = 0
        var pullSets = 0
        var upperSets = 0
        var lowerSets = 0

        for (log in scoped) {
            for (entry in log.entries) {
                val doneSets = entry.sets.filter { it.completed }
                if (doneSets.isEmpty()) continue
                val setCount = doneSets.size
                val vol = if (entry.usesWeight && entry.trackingMode == ExerciseTrackingMode.REPS) {
                    doneSets.sumOf { it.weightKg * it.reps }
                } else 0.0

                val g = entry.muscleGroup
                groupSets[g] = (groupSets[g] ?: 0) + setCount
                groupVol[g] = (groupVol[g] ?: 0.0) + vol

                val exMap = groupExerciseCounts.getOrPut(g) { LinkedHashMap() }
                val cleanName = entry.name.trim()
                exMap[cleanName] = (exMap[cleanName] ?: 0) + setCount

                val spec = MuscleAnatomyResolver.resolve(entry.name, g)
                spec.primary.forEach { reg ->
                    regionScores[reg] = (regionScores[reg] ?: 0f) + setCount.toFloat()
                }
                spec.secondary.forEach { reg ->
                    regionScores[reg] = (regionScores[reg] ?: 0f) + setCount * 0.42f
                }

                when (g) {
                    MuscleGroup.DADA, MuscleGroup.BAHU -> {
                        pushSets += setCount
                        upperSets += setCount
                    }
                    MuscleGroup.PUNGGUNG -> {
                        pullSets += setCount
                        upperSets += setCount
                    }
                    MuscleGroup.LENGAN -> {
                        upperSets += setCount
                        val isTricep = MuscleRegion.TRICEPS in spec.primary && MuscleRegion.BICEPS !in spec.primary
                        val isBicep = MuscleRegion.BICEPS in spec.primary && MuscleRegion.TRICEPS !in spec.primary
                        when {
                            isTricep -> pushSets += setCount
                            isBicep -> pullSets += setCount
                            else -> {
                                pushSets += (setCount + 1) / 2
                                pullSets += setCount / 2
                            }
                        }
                    }
                    MuscleGroup.CORE -> upperSets += setCount
                    MuscleGroup.KAKI -> lowerSets += setCount
                    MuscleGroup.KARDIO -> Unit
                }
            }
        }

        val totalSets = groupSets.values.sum()
        val totalVol = groupVol.values.sum()
        val maxGroupSets = (groupSets.values.maxOrNull() ?: 0).coerceAtLeast(1)

        val statsMap = MuscleGroup.entries.associateWith { g ->
            val sets = groupSets[g] ?: 0
            val vol = groupVol[g] ?: 0.0
            val share = if (totalSets > 0) (sets * 100f) / totalSets else 0f
            val heat = if (sets == 0) 0f else (sets.toFloat() / maxGroupSets.toFloat()).coerceIn(0.14f, 1f)
            val topEx = groupExerciseCounts[g]
                ?.entries
                ?.sortedByDescending { it.value }
                ?.take(3)
                ?.map { it.key }
                ?: emptyList()
            MuscleGroupStats(
                muscleGroup = g,
                completedSets = sets,
                volumeKg = vol,
                sharePercent = share,
                heatIntensity = heat,
                topExercises = topEx
            )
        }

        val maxRegionScore = (regionScores.values.maxOrNull() ?: 0f).coerceAtLeast(1f)
        val normalizedRegions = MuscleRegion.entries.associateWith { reg ->
            val raw = regionScores[reg] ?: 0f
            if (raw <= 0f) 0f else (raw / maxRegionScore).coerceIn(0.12f, 1f)
        }

        val dominant = if (totalSets == 0) null else groupSets.maxByOrNull { it.value }?.key
        val resistanceGroups = listOf(
            MuscleGroup.DADA,
            MuscleGroup.PUNGGUNG,
            MuscleGroup.BAHU,
            MuscleGroup.KAKI,
            MuscleGroup.LENGAN,
            MuscleGroup.CORE
        )
        val undertrained = if (totalSets == 0) {
            null
        } else {
            val sortedLeast = resistanceGroups.sortedBy { groupSets[it] ?: 0 }
            val candidate = sortedLeast.firstOrNull()
            if (candidate != null && candidate != dominant) candidate else null
        }

        return MuscleAnalyticsSummary(
            period = period,
            totalCompletedSets = totalSets,
            totalVolumeKg = totalVol,
            groupStats = statsMap,
            regionHeat = normalizedRegions,
            pushSets = pushSets,
            pullSets = pullSets,
            upperSets = upperSets,
            lowerSets = lowerSets,
            dominantMuscle = dominant,
            undertrainedMuscle = undertrained
        )
    }

    private fun logVolumeKg(log: WorkoutLog): Double =
        log.entries
            .filter { it.usesWeight && it.trackingMode == ExerciseTrackingMode.REPS }
            .sumOf { e -> e.sets.filter { it.completed }.sumOf { it.weightKg * it.reps } }

    private fun filterLogsForPeriod(
        logs: List<WorkoutLog>,
        period: AnalyticsPeriod,
        todayDateKey: String,
        offsetPeriod: Boolean
    ): List<WorkoutLog> {
        val days = period.days ?: return if (offsetPeriod) emptyList() else logs
        val refMs = parseDateMs(todayDateKey) ?: return logs
        val cal = Calendar.getInstance().apply {
            timeInMillis = refMs
            if (offsetPeriod) {
                add(Calendar.DAY_OF_YEAR, -days)
            }
        }
        val endMs = cal.timeInMillis
        cal.add(Calendar.DAY_OF_YEAR, -(days - 1))
        val startMs = cal.timeInMillis
        return logs.filter { log ->
            val ms = parseDateMs(log.dateKey) ?: return@filter false
            ms in startMs..endMs
        }
    }

    private fun parseDateMs(dateKey: String): Long? {
        if (dateKey.isBlank()) return null
        val sdf = dateParser.get() ?: return null
        return runCatching { sdf.parse(dateKey)?.time }.getOrNull()
    }

    private fun formatShortDateLabel(dateKey: String): String {
        val ms = parseDateMs(dateKey) ?: return dateKey.takeLast(5)
        val fmt = shortLabelFormat.get() ?: return dateKey.takeLast(5)
        return fmt.format(ms)
    }

    fun formatPercentOneDecimal(value: Double): String {
        val rounded = (value * 10.0).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) "${rounded.toInt()}%" else "$rounded%"
    }
}
