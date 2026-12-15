package com.fathan.ironpulse.data

import com.fathan.ironpulse.model.AppIconStyle
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.AthleteGender
import com.fathan.ironpulse.model.BarbellPlateCalculator
import com.fathan.ironpulse.model.BarbellToolPreferences
import com.fathan.ironpulse.model.BodyMetricEntry
import com.fathan.ironpulse.model.BodyMetricsEvaluator
import com.fathan.ironpulse.model.BodyTrainingProfile
import com.fathan.ironpulse.model.ClockAnimation
import com.fathan.ironpulse.model.ClockFormat
import com.fathan.ironpulse.model.ClockStyle
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.DaySchedule
import com.fathan.ironpulse.model.DayTimeMode
import com.fathan.ironpulse.model.EquipmentAccessProfile
import com.fathan.ironpulse.model.ExerciseItem
import com.fathan.ironpulse.model.ExerciseTrackingMode
import com.fathan.ironpulse.model.FitnessGoal
import com.fathan.ironpulse.model.GymExperienceLevel
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.JointComfortPreference
import com.fathan.ironpulse.model.MascotPersonality
import com.fathan.ironpulse.model.MuscleGroup
import com.fathan.ironpulse.model.PerformancePreferences
import com.fathan.ironpulse.model.SavedCustomSchedule
import com.fathan.ironpulse.model.ScheduleLibraryState
import com.fathan.ironpulse.model.ThemeAnimationStyle
import com.fathan.ironpulse.model.TimerDirection
import com.fathan.ironpulse.model.UiTheme
import com.fathan.ironpulse.model.UserProfile
import com.fathan.ironpulse.model.WorkoutAnalyticsEvaluator
import com.fathan.ironpulse.model.WorkoutCtaTheme
import com.fathan.ironpulse.model.WorkoutCtaVariant
import com.fathan.ironpulse.model.WorkoutLog
import com.fathan.ironpulse.model.WorkoutLogEntry
import com.fathan.ironpulse.model.WorkoutRecommendationCalculator
import com.fathan.ironpulse.model.WorkoutSetLog
import com.fathan.ironpulse.ui.theme.MaterialYouColorEngine
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

data class VeloliftBackupPayload(
    val format: String = VeloliftBackupCodec.BACKUP_FORMAT_ID,
    val schemaVersion: Int = VeloliftBackupCodec.CURRENT_SCHEMA_VERSION,
    val exportedAtMs: Long = System.currentTimeMillis(),
    val profile: UserProfile? = null,
    val preferences: AppPreferences? = null,
    val schedules: Map<DayKey, DaySchedule> = emptyMap(),
    val savedCustomSchedules: List<SavedCustomSchedule> = emptyList(),
    val activeScheduleProfileId: String? = null,
    val activeScheduleProfileName: String? = null,
    val workoutHistory: List<WorkoutLog> = emptyList(),
    val todayLog: WorkoutLog? = null,
    val weeklyStreak: Int = 0,
    val bodyProfile: BodyTrainingProfile? = null,
    val bodyMetrics: List<BodyMetricEntry> = emptyList()
)

data class BackupPreviewSummary(
    val exportedAtMs: Long,
    val profileDisplayName: String,
    val workoutLogsCount: Int,
    val gymDaysCount: Int,
    val totalExercisesCount: Int,
    val savedSchedulesCount: Int,
    val hasPreferences: Boolean,
    val bodyMetricsCount: Int = 0
)

data class BackupMergeOutcome(
    val mergedProfile: UserProfile,
    val mergedPreferences: AppPreferences,
    val mergedSchedules: Map<DayKey, DaySchedule>,
    val mergedScheduleLibrary: ScheduleLibraryState,
    val mergedWorkoutHistory: List<WorkoutLog>,
    val mergedTodayLog: WorkoutLog?,
    val mergedWeeklyStreak: Int,
    val addedWorkoutsCount: Int,
    val updatedWorkoutsCount: Int,
    val addedExercisesCount: Int,
    val addedSavedSchedulesCount: Int,
    val mergedBodyProfile: BodyTrainingProfile? = null,
    val mergedBodyMetrics: List<BodyMetricEntry> = emptyList(),
    val addedBodyMetricsCount: Int = 0
)

enum class BackupCodecErrorReason {
    EMPTY,
    INVALID_JSON,
    UNSUPPORTED_FORMAT,
    UNSUPPORTED_VERSION,
    NO_RECOGNIZED_DATA
}

class VeloliftBackupException(val reason: BackupCodecErrorReason) : IllegalArgumentException(reason.name)

object VeloliftBackupCodec {

    const val BACKUP_FORMAT_ID = "velolift_backup"
    const val CURRENT_SCHEMA_VERSION = 1
    private val DATE_KEY_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")
    private val TIME_REGEX = Regex("^([01]\\d|2[0-3]):([0-5]\\d)$")
    private val HEX_COLOR_REGEX = Regex("^#[0-9A-Fa-f]{6}$")

    fun encodeBackup(
        payload: VeloliftBackupPayload,
        prettyIndent: Int = 2
    ): String {
        val root = JSONObject().apply {
            put("format", BACKUP_FORMAT_ID)
            put("schemaVersion", CURRENT_SCHEMA_VERSION)
            put("exportedAtMs", payload.exportedAtMs)
            put("weeklyStreak", payload.weeklyStreak.coerceAtLeast(0))
            payload.profile?.let { put("profile", encodeProfile(it)) }
            payload.bodyProfile?.let { put("bodyProfile", encodeBodyProfile(it)) }
            payload.preferences?.let { put("preferences", encodePreferences(it)) }
            put("schedules", JSONArray().apply {
                DayKey.entries.forEach { day ->
                    payload.schedules[day]?.let { put(encodeSchedule(it)) }
                }
            })
            if (payload.savedCustomSchedules.isNotEmpty() ||
                !payload.activeScheduleProfileId.isNullOrBlank() ||
                !payload.activeScheduleProfileName.isNullOrBlank()
            ) {
                put("scheduleLibrary", JSONObject().apply {
                    if (!payload.activeScheduleProfileId.isNullOrBlank()) {
                        put("activeProfileId", payload.activeScheduleProfileId)
                    }
                    if (!payload.activeScheduleProfileName.isNullOrBlank()) {
                        put("activeProfileName", payload.activeScheduleProfileName)
                    }
                    put("savedSchedules", JSONArray().apply {
                        payload.savedCustomSchedules
                            .take(ScheduleProfileStore.MAX_SAVED_PROFILES)
                            .forEach { put(encodeSavedSchedule(it)) }
                    })
                })
            }
            val mergedLogs = WorkoutAnalyticsEvaluator.mergeWorkoutLogs(
                workoutHistory = payload.workoutHistory,
                todayLog = payload.todayLog
            ).sortedByDescending { it.dateKey }
            put("workoutLogs", JSONArray().apply {
                mergedLogs.forEach { put(encodeWorkoutLog(it)) }
            })
            if (payload.bodyMetrics.isNotEmpty()) {
                put("bodyMetrics", JSONArray().apply {
                    BodyMetricsEvaluator.sortedDescending(payload.bodyMetrics).forEach {
                        put(encodeBodyMetric(it))
                    }
                })
            }
        }
        return if (prettyIndent > 0) root.toString(prettyIndent) else root.toString()
    }

    fun decodeBackup(rawJson: String, targetUid: String): VeloliftBackupPayload {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) {
            throw VeloliftBackupException(BackupCodecErrorReason.EMPTY)
        }
        val root = runCatching { JSONObject(trimmed) }.getOrElse {
            throw VeloliftBackupException(BackupCodecErrorReason.INVALID_JSON)
        }
        val format = root.optString("format", "")
        if (format != BACKUP_FORMAT_ID) {
            throw VeloliftBackupException(BackupCodecErrorReason.UNSUPPORTED_FORMAT)
        }
        val schemaVersion = root.optInt("schemaVersion", -1)
        if (schemaVersion <= 0 || schemaVersion > CURRENT_SCHEMA_VERSION) {
            throw VeloliftBackupException(BackupCodecErrorReason.UNSUPPORTED_VERSION)
        }

        val profile = root.optJSONObject("profile")?.let { decodeProfile(it, targetUid) }
        val bodyProfile = root.optJSONObject("bodyProfile")?.let { decodeBodyProfile(it) }
        val preferences = root.optJSONObject("preferences")?.let { decodePreferences(it) }

        val schedules = linkedMapOf<DayKey, DaySchedule>()
        val schedArr = root.optJSONArray("schedules")
        if (schedArr != null) {
            for (i in 0 until schedArr.length()) {
                val obj = schedArr.optJSONObject(i) ?: continue
                val parsed = decodeSchedule(obj, targetUid)
                schedules[parsed.dayKey] = parsed
            }
        }

        val libObj = root.optJSONObject("scheduleLibrary")
        val savedSchedules = mutableListOf<SavedCustomSchedule>()
        if (libObj != null) {
            val savedArr = libObj.optJSONArray("savedSchedules")
            if (savedArr != null) {
                for (i in 0 until savedArr.length()) {
                    val obj = savedArr.optJSONObject(i) ?: continue
                    val parsed = decodeSavedSchedule(obj, targetUid)
                    if (parsed.schedules.isNotEmpty()) {
                        savedSchedules += parsed
                    }
                }
            }
        }

        val logsByDate = linkedMapOf<String, WorkoutLog>()
        val logsArr = root.optJSONArray("workoutLogs") ?: root.optJSONArray("workoutHistory")
        if (logsArr != null) {
            for (i in 0 until logsArr.length()) {
                val obj = logsArr.optJSONObject(i) ?: continue
                val parsed = decodeWorkoutLog(obj, targetUid) ?: continue
                logsByDate[parsed.dateKey] = parsed
            }
        }
        val legacyToday = root.optJSONObject("todayLog")?.let { decodeWorkoutLog(it, targetUid) }
        if (legacyToday != null && legacyToday.dateKey !in logsByDate) {
            logsByDate[legacyToday.dateKey] = legacyToday
        }

        val bodyMetrics = mutableListOf<BodyMetricEntry>()
        val bodyMetricsArr = root.optJSONArray("bodyMetrics")
        if (bodyMetricsArr != null) {
            for (i in 0 until bodyMetricsArr.length()) {
                val obj = bodyMetricsArr.optJSONObject(i) ?: continue
                decodeBodyMetric(obj, targetUid)?.let { bodyMetrics += it }
            }
        }

        val hasAnyDomainData = profile != null ||
            bodyProfile != null ||
            preferences != null ||
            schedules.isNotEmpty() ||
            savedSchedules.isNotEmpty() ||
            logsByDate.isNotEmpty() ||
            bodyMetrics.isNotEmpty()
        if (!hasAnyDomainData) {
            throw VeloliftBackupException(BackupCodecErrorReason.NO_RECOGNIZED_DATA)
        }

        val sortedLogs = logsByDate.values.sortedByDescending { it.dateKey }
        val sortedMetrics = BodyMetricsEvaluator.sortedDescending(bodyMetrics)
        return VeloliftBackupPayload(
            format = format,
            schemaVersion = schemaVersion,
            exportedAtMs = root.optLong("exportedAtMs", 0L).coerceAtLeast(0L),
            profile = profile,
            preferences = preferences,
            schedules = schedules,
            savedCustomSchedules = savedSchedules.take(ScheduleProfileStore.MAX_SAVED_PROFILES),
            activeScheduleProfileId = libObj?.optString("activeProfileId")?.takeIf { it.isNotBlank() },
            activeScheduleProfileName = libObj?.optString("activeProfileName")?.takeIf { it.isNotBlank() },
            workoutHistory = sortedLogs,
            todayLog = null,
            weeklyStreak = root.optInt("weeklyStreak", 0).coerceAtLeast(0),
            bodyProfile = bodyProfile,
            bodyMetrics = sortedMetrics
        )
    }

    fun summarize(payload: VeloliftBackupPayload): BackupPreviewSummary {
        val mergedLogs = WorkoutAnalyticsEvaluator.mergeWorkoutLogs(
            workoutHistory = payload.workoutHistory,
            todayLog = payload.todayLog
        )
        val gymDaysCount = payload.schedules.values.count { it.isGymDay }
        val totalExercises = payload.schedules.values.sumOf { it.exercises.size }
        val nonBackupSaved = payload.savedCustomSchedules.count { !it.isAutoBackup }
        return BackupPreviewSummary(
            exportedAtMs = payload.exportedAtMs,
            profileDisplayName = payload.profile?.displayName?.takeIf { it.isNotBlank() } ?: "Atlet Velolift",
            workoutLogsCount = mergedLogs.size,
            gymDaysCount = gymDaysCount,
            totalExercisesCount = totalExercises,
            savedSchedulesCount = nonBackupSaved,
            hasPreferences = payload.preferences != null,
            bodyMetricsCount = payload.bodyMetrics.size
        )
    }

    fun mergeBackup(
        payload: VeloliftBackupPayload,
        targetUid: String,
        todayDateKey: String,
        existingProfile: UserProfile?,
        existingPreferences: AppPreferences,
        existingSchedules: Map<DayKey, DaySchedule>,
        existingScheduleLibrary: ScheduleLibraryState,
        existingWorkoutHistory: List<WorkoutLog>,
        existingTodayLog: WorkoutLog?,
        availableCustomRingtoneIds: Set<String>,
        existingBodyProfile: BodyTrainingProfile? = null,
        existingBodyMetrics: List<BodyMetricEntry> = emptyList()
    ): BackupMergeOutcome {
        val builtinIds = GymModelHelpers.BUILTIN_RINGTONES.map { it.id }.toSet()
        fun isRingtoneAvailable(id: String): Boolean =
            id in builtinIds || id in availableCustomRingtoneIds

        // 1. Merge Workout Logs (never discard today's or existing completed sets)
        val existingLogs = WorkoutAnalyticsEvaluator.mergeWorkoutLogs(existingWorkoutHistory, existingTodayLog)
        val importedLogs = WorkoutAnalyticsEvaluator.mergeWorkoutLogs(payload.workoutHistory, payload.todayLog)
        val mergedByDate = LinkedHashMap<String, WorkoutLog>(existingLogs.size + importedLogs.size)
        existingLogs.forEach { log ->
            mergedByDate[log.dateKey] = log.copy(userId = targetUid)
        }

        var addedWorkoutsCount = 0
        var updatedWorkoutsCount = 0
        importedLogs.forEach { importedRaw ->
            val imported = importedRaw.copy(userId = targetUid)
            val current = mergedByDate[imported.dateKey]
            if (current == null) {
                mergedByDate[imported.dateKey] = imported
                addedWorkoutsCount += 1
            } else {
                val combined = mergeSameDateWorkoutLogs(current, imported)
                if (combined != current) {
                    mergedByDate[imported.dateKey] = combined
                    updatedWorkoutsCount += 1
                }
            }
        }

        val mergedHistory = mergedByDate.values.sortedByDescending { it.dateKey }
        val mergedTodayLog = mergedByDate[todayDateKey]
        val mergedWeeklyStreak = GymModelHelpers.computeWeeklyStreak(mergedHistory)

        // 2. Merge Weekly Schedules (day-by-day safe union)
        var addedExercisesCount = 0
        val mergedSchedules = DayKey.entries.associateWith { day ->
            val current = existingSchedules[day]
            val imported = payload.schedules[day]
            when {
                current == null && imported == null -> DaySchedule(
                    userId = targetUid,
                    dayKey = day,
                    isGymDay = false,
                    alarmEnabled = false,
                    alarmTime = "06:30",
                    focusTitle = "Rest Day",
                    ringtoneId = "default",
                    exercises = emptyList()
                )
                current == null && imported != null -> {
                    addedExercisesCount += imported.exercises.size
                    sanitizeImportedDaySchedule(imported, targetUid, availableCustomRingtoneIds)
                }
                current != null && imported == null -> current.copy(userId = targetUid)
                else -> {
                    val cur = current!!
                    val imp = imported!!
                    val currentIsBlankRestDay = !cur.isGymDay && cur.exercises.isEmpty()
                    if (currentIsBlankRestDay && (imp.isGymDay || imp.exercises.isNotEmpty())) {
                        addedExercisesCount += imp.exercises.size
                        sanitizeImportedDaySchedule(imp, targetUid, availableCustomRingtoneIds)
                    } else {
                        val existingKeys = cur.exercises
                            .map { WorkoutAnalyticsEvaluator.normalizeExerciseKey(it.name) }
                            .toMutableSet()
                        val mergedExercises = cur.exercises.toMutableList()
                        for (ex in imp.exercises) {
                            if (mergedExercises.size >= 30) break
                            val key = WorkoutAnalyticsEvaluator.normalizeExerciseKey(ex.name)
                            if (key.isNotBlank() && key !in existingKeys) {
                                existingKeys += key
                                mergedExercises += GymModelHelpers.sanitizeExerciseItem(ex)
                                addedExercisesCount += 1
                            }
                        }
                        cur.copy(
                            userId = targetUid,
                            exercises = mergedExercises.take(30)
                        )
                    }
                }
            }
        }

        // 3. Merge Saved Custom Schedule Profiles
        val currentSaved = existingScheduleLibrary.savedSchedules.toMutableList()
        val existingIds = currentSaved.map { it.id }.toMutableSet()
        val existingNames = currentSaved.map { it.name.trim().lowercase(Locale.ROOT) }.toMutableSet()
        var addedSavedSchedulesCount = 0
        payload.savedCustomSchedules.forEach { importedSlot ->
            if (currentSaved.size >= ScheduleProfileStore.MAX_SAVED_PROFILES) return@forEach
            val normName = importedSlot.name.trim().lowercase(Locale.ROOT)
            if (importedSlot.isAutoBackup) return@forEach
            if (importedSlot.id !in existingIds && normName !in existingNames) {
                val safeScheds = importedSlot.schedules.mapValues { (_, sched) ->
                    sanitizeImportedDaySchedule(sched, targetUid, availableCustomRingtoneIds)
                }
                currentSaved += importedSlot.copy(schedules = safeScheds)
                existingIds += importedSlot.id
                existingNames += normName
                addedSavedSchedulesCount += 1
            }
        }
        val mergedScheduleLib = ScheduleLibraryState(
            savedSchedules = currentSaved.take(ScheduleProfileStore.MAX_SAVED_PROFILES),
            activeProfileId = existingScheduleLibrary.activeProfileId ?: payload.activeScheduleProfileId,
            activeProfileName = existingScheduleLibrary.activeProfileName ?: payload.activeScheduleProfileName
        )

        // 4. Merge UserProfile
        val baseProfile = existingProfile ?: UserProfile(
            userId = targetUid,
            displayName = "Atlet Velolift",
            email = ""
        )
        val impProf = payload.profile
        val mergedDisplayName = when {
            baseProfile.displayName.isNotBlank() &&
                baseProfile.displayName != "Atlet Velolift" -> baseProfile.displayName
            impProf != null && impProf.displayName.isNotBlank() -> impProf.displayName
            else -> baseProfile.displayName
        }
        val resolvedDefaultTone = impProf?.defaultRingtoneId
            ?.takeIf { it.isNotBlank() && isRingtoneAvailable(it) }
            ?: baseProfile.defaultRingtoneId
        val resolvedRestTone = impProf?.restRingtoneId
            ?.takeIf { it.isNotBlank() && isRingtoneAvailable(it) }
            ?: baseProfile.restRingtoneId
        val mergedProfile = baseProfile.copy(
            userId = targetUid,
            displayName = mergedDisplayName,
            defaultRingtoneId = resolvedDefaultTone,
            restRingtoneId = resolvedRestTone,
            volume = impProf?.volume?.coerceIn(0.0, 1.0) ?: baseProfile.volume,
            snoozeMinutes = impProf?.snoozeMinutes?.coerceIn(1, 60) ?: baseProfile.snoozeMinutes,
            autoStartRestTimer = impProf?.autoStartRestTimer ?: baseProfile.autoStartRestTimer
        )

        // 5. Merge AppPreferences (always keep existing storageMode & floating orb anchor)
        val impPrefs = payload.preferences
        val mergedPreferences = if (impPrefs != null) {
            impPrefs.copy(
                floatingOrbSideRight = existingPreferences.floatingOrbSideRight,
                floatingOrbYRatio = existingPreferences.floatingOrbYRatio,
                storageMode = existingPreferences.storageMode
            )
        } else {
            existingPreferences
        }

        val resolvedBodyProfile = when {
            existingBodyProfile != null && existingBodyProfile.isConfigured -> existingBodyProfile
            payload.bodyProfile != null -> payload.bodyProfile
            else -> existingBodyProfile
        }

        // 6. Merge BodyMetrics by dateKey (newer serverUpdatedAtMs or richer detail wins)
        val metricsByDate = LinkedHashMap<String, BodyMetricEntry>(existingBodyMetrics.size + payload.bodyMetrics.size)
        existingBodyMetrics.forEach { m ->
            if (BodyMetricsEvaluator.isValidDateKey(m.dateKey)) {
                metricsByDate[m.dateKey] = BodyMetricsEvaluator.sanitizeEntry(m.copy(userId = targetUid))
            }
        }
        var addedBodyMetricsCount = 0
        payload.bodyMetrics.forEach { rawImp ->
            val imp = BodyMetricsEvaluator.sanitizeEntry(rawImp.copy(userId = targetUid))
            if (!BodyMetricsEvaluator.isValidDateKey(imp.dateKey)) return@forEach
            val existingMetric = metricsByDate[imp.dateKey]
            if (existingMetric == null) {
                metricsByDate[imp.dateKey] = imp
                addedBodyMetricsCount += 1
            } else {
                val impDetailCount = listOfNotNull(imp.waistCm, imp.chestCm, imp.armCm, imp.thighCm, imp.bodyFatPct).size
                val curDetailCount = listOfNotNull(existingMetric.waistCm, existingMetric.chestCm, existingMetric.armCm, existingMetric.thighCm, existingMetric.bodyFatPct).size
                val takeImp = when {
                    imp.serverUpdatedAtMs > existingMetric.serverUpdatedAtMs -> true
                    imp.serverUpdatedAtMs < existingMetric.serverUpdatedAtMs -> false
                    else -> impDetailCount > curDetailCount
                }
                if (takeImp) {
                    metricsByDate[imp.dateKey] = imp
                }
            }
        }
        val mergedBodyMetrics = BodyMetricsEvaluator.sortedDescending(metricsByDate.values.toList())

        return BackupMergeOutcome(
            mergedProfile = mergedProfile,
            mergedPreferences = mergedPreferences,
            mergedSchedules = mergedSchedules,
            mergedScheduleLibrary = mergedScheduleLib,
            mergedWorkoutHistory = mergedHistory,
            mergedTodayLog = mergedTodayLog,
            mergedWeeklyStreak = mergedWeeklyStreak,
            addedWorkoutsCount = addedWorkoutsCount,
            updatedWorkoutsCount = updatedWorkoutsCount,
            addedExercisesCount = addedExercisesCount,
            addedSavedSchedulesCount = addedSavedSchedulesCount,
            mergedBodyProfile = resolvedBodyProfile,
            mergedBodyMetrics = mergedBodyMetrics,
            addedBodyMetricsCount = addedBodyMetricsCount
        )
    }

    private fun mergeSameDateWorkoutLogs(
        current: WorkoutLog,
        imported: WorkoutLog
    ): WorkoutLog {
        val currentCompleted = current.entries.sumOf { e -> e.sets.count { it.completed } }
        val importedCompleted = imported.entries.sumOf { e -> e.sets.count { it.completed } }
        val preferImportedPrimary = when {
            importedCompleted > currentCompleted -> true
            importedCompleted < currentCompleted -> false
            imported.completed && !current.completed -> true
            !imported.completed && current.completed -> false
            imported.serverUpdatedAtMs > current.serverUpdatedAtMs -> true
            else -> false
        }
        val primary = if (preferImportedPrimary) imported else current
        val secondary = if (preferImportedPrimary) current else imported

        val seenKeys = primary.entries
            .map { WorkoutAnalyticsEvaluator.normalizeExerciseKey(it.name) }
            .toMutableSet()
        val mergedEntries = primary.entries.toMutableList()
        var mergedAnySecondaryEntry = false
        for (extra in secondary.entries) {
            if (mergedEntries.size >= 30) break
            val key = WorkoutAnalyticsEvaluator.normalizeExerciseKey(extra.name)
            if (key.isNotBlank() && key !in seenKeys) {
                seenKeys += key
                mergedEntries += extra
                mergedAnySecondaryEntry = true
            }
        }

        if (!preferImportedPrimary && !mergedAnySecondaryEntry) {
            return current
        }
        val allSets = mergedEntries.flatMap { it.sets }
        val recomputedDone = allSets.isNotEmpty() && allSets.all { it.completed }
        return primary.copy(
            entries = mergedEntries.take(30),
            completed = primary.completed || recomputedDone,
            activeDurationSeconds = maxOf(current.activeDurationSeconds, imported.activeDurationSeconds),
            serverUpdatedAtMs = maxOf(current.serverUpdatedAtMs, imported.serverUpdatedAtMs)
        )
    }

    private fun sanitizeImportedDaySchedule(
        sched: DaySchedule,
        targetUid: String,
        availableCustomRingtoneIds: Set<String>
    ): DaySchedule {
        val builtinIds = GymModelHelpers.BUILTIN_RINGTONES.map { it.id }.toSet()
        val safeRingtone = when {
            sched.ringtoneId == "default" ||
                sched.ringtoneId in builtinIds ||
                sched.ringtoneId in availableCustomRingtoneIds -> sched.ringtoneId
            else -> "default"
        }
        val safeTime = if (TIME_REGEX.matches(sched.alarmTime)) sched.alarmTime else "06:30"
        return sched.copy(
            userId = targetUid,
            alarmTime = safeTime,
            alarmEnabled = sched.isGymDay && sched.alarmEnabled,
            focusTitle = sched.focusTitle.trim().take(80).ifEmpty {
                if (sched.isGymDay) "Sesi Latihan" else "Rest Day"
            },
            ringtoneId = safeRingtone,
            exercises = sched.exercises.take(30).map { GymModelHelpers.sanitizeExerciseItem(it) }
        )
    }

    private fun encodeProfile(p: UserProfile): JSONObject = JSONObject().apply {
        put("userId", p.userId)
        put("displayName", p.displayName)
        put("email", p.email)
        put("defaultRingtoneId", p.defaultRingtoneId)
        put("restRingtoneId", p.restRingtoneId)
        put("volume", p.volume)
        put("notificationsEnabled", p.notificationsEnabled)
        put("snoozeMinutes", p.snoozeMinutes)
        put("autoStartRestTimer", p.autoStartRestTimer)
    }

    private fun decodeProfile(o: JSONObject, uid: String): UserProfile = UserProfile(
        userId = uid,
        displayName = o.optString("displayName", "Atlet Velolift").trim().take(100).ifBlank { "Atlet Velolift" },
        email = o.optString("email", "").take(200),
        defaultRingtoneId = o.optString("defaultRingtoneId", "builtin_athletic_bell").ifBlank { "builtin_athletic_bell" },
        restRingtoneId = o.optString("restRingtoneId", "builtin_kettlebell_chime").ifBlank { "builtin_kettlebell_chime" },
        volume = o.optDouble("volume", 0.85).coerceIn(0.0, 1.0),
        notificationsEnabled = o.optBoolean("notificationsEnabled", false),
        snoozeMinutes = o.optInt("snoozeMinutes", 5).coerceIn(1, 60),
        autoStartRestTimer = o.optBoolean("autoStartRestTimer", true)
    )

    private fun encodeBodyProfile(bp: BodyTrainingProfile): JSONObject = JSONObject().apply {
        put("weightKg", bp.safeWeightKg)
        put("heightCm", bp.safeHeightCm)
        put("experience", bp.experience.wireValue)
        put("goal", bp.goal.wireValue)
        put("weeklyFrequency", bp.weeklyFrequency)
        put("preferredGymDays", JSONArray().apply {
            DayKey.entries.filter { it in bp.preferredGymDays }.forEach { put(it.key) }
        })
        put("equipmentAccess", bp.equipmentAccess.wireValue)
        put("gender", bp.gender.wireValue)
        put("ageYears", bp.safeAgeYears)
        put("focusMuscles", JSONArray().apply {
            MuscleGroup.entries.filter { it in bp.focusMuscles }.forEach { put(it.name) }
        })
        put("jointComfort", bp.jointComfort.wireValue)
        put("isConfigured", bp.isConfigured)
    }

    private fun decodeBodyProfile(o: JSONObject): BodyTrainingProfile {
        val freq = o.optInt("weeklyFrequency", 4).coerceIn(2, 6)
        val arr = o.optJSONArray("preferredGymDays")
        val days = buildSet {
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val token = arr.optString(i)
                    DayKey.entries.firstOrNull { it.key == token }?.let { add(it) }
                }
            }
        }.ifEmpty { WorkoutRecommendationCalculator.defaultDaysForFrequency(freq) }
        val focusArr = o.optJSONArray("focusMuscles")
        val focusMuscles = buildSet {
            if (focusArr != null) {
                for (i in 0 until focusArr.length()) {
                    val token = focusArr.optString(i)
                    MuscleGroup.entries.firstOrNull { it.name == token }?.let { add(it) }
                }
            }
        }
        return BodyTrainingProfile(
            weightKg = o.optDouble("weightKg", 68.0).coerceIn(30.0, 220.0),
            heightCm = o.optDouble("heightCm", 172.0).coerceIn(120.0, 230.0),
            experience = GymExperienceLevel.fromWire(o.optString("experience")),
            goal = FitnessGoal.fromWire(o.optString("goal")),
            weeklyFrequency = days.size.coerceIn(2, 6),
            preferredGymDays = days,
            equipmentAccess = EquipmentAccessProfile.fromWire(o.optString("equipmentAccess")),
            gender = AthleteGender.fromWire(o.optString("gender")),
            ageYears = o.optInt("ageYears", 24).coerceIn(14, 75),
            focusMuscles = focusMuscles,
            jointComfort = JointComfortPreference.fromWire(o.optString("jointComfort")),
            isConfigured = o.optBoolean("isConfigured", false)
        )
    }

    private fun encodePreferences(p: AppPreferences): JSONObject = JSONObject().apply {
        put("lang", p.lang.wireValue)
        put("clockFormat", p.clockFormat.wireValue)
        put("clockStyle", p.clockStyle.wireValue)
        put("clockAnimation", p.clockAnimation.wireValue)
        put("todayThemeMode", p.todayThemeMode.wireValue)
        put("uiTheme", p.uiTheme.wireValue)
        put("studioSlateDarkMode", p.studioSlateDarkMode)
        put("appIconStyle", p.appIconStyle.wireValue)
        put("workoutCtaTheme", p.workoutCtaTheme.wireValue)
        put("workoutCtaVariant", p.workoutCtaVariant.wireValue)
        put("themeAnimationStyle", p.themeAnimationStyle.wireValue)
        put("accentColorHex", p.accentColorHex)
        put("hasExplicitAccent", p.hasExplicitAccent)
        if (!p.materialTintColorHex.isNullOrBlank()) {
            put("materialTintColorHex", p.materialTintColorHex)
        }
        put("hapticsEnabled", p.hapticsEnabled)
        put("mascotVoiceEnabled", p.mascotVoiceEnabled)
        put("mascotPersonality", p.mascotPersonality.wireValue)
        put("noAnimations", p.performance.noAnimations)
        put("noAmbientGlow", p.performance.noAmbientGlow)
        put("staticMascot", p.performance.staticMascot)
        put("workoutFocusHudEnabled", p.workoutFocusHudEnabled)
        put("keepScreenOnWorkout", p.keepScreenOnWorkout)
        put("allowWorkoutRepAndTimeEdit", p.allowWorkoutRepAndTimeEdit)
        put("barbellBarKg", p.barbellPrefs.barWeightKg)
        put("barbellPlatesCsv", BarbellPlateCalculator.encodePlatesCsv(p.barbellPrefs.enabledPlatesKg))
    }

    private fun decodePreferences(o: JSONObject): AppPreferences {
        val rawTint = o.optString("materialTintColorHex", "").takeIf { HEX_COLOR_REGEX.matches(it) }?.uppercase()
        val accentHex = MaterialYouColorEngine.normalizeHexColor(
            o.optString("accentColorHex", MaterialYouColorEngine.STUDIO_SLATE_DARK_ACCENT),
            MaterialYouColorEngine.STUDIO_SLATE_DARK_ACCENT
        )
        val hasExplicitAccent = if (o.has("hasExplicitAccent")) {
            o.optBoolean("hasExplicitAccent", false)
        } else {
            !accentHex.equals(MaterialYouColorEngine.DEFAULT_ACCENT_COLOR, ignoreCase = true) ||
                rawTint != null
        }
        return AppPreferences(
            lang = AppLanguage.fromWire(o.optString("lang", "id")),
            clockFormat = ClockFormat.fromWire(o.optString("clockFormat", "24h")),
            clockStyle = ClockStyle.fromWire(o.optString("clockStyle", ClockStyle.MODERN.wireValue)),
            clockAnimation = ClockAnimation.fromWire(
                o.optString("clockAnimation", ClockAnimation.SLIDE_VERTICAL.wireValue)
            ),
            todayThemeMode = DayTimeMode.fromWire(o.optString("todayThemeMode", "auto")),
            uiTheme = UiTheme.fromWire(o.optString("uiTheme", UiTheme.STUDIO_SLATE.wireValue)),
            studioSlateDarkMode = o.optBoolean("studioSlateDarkMode", true),
            appIconStyle = AppIconStyle.fromWire(
                o.optString("appIconStyle", AppIconStyle.STEALTH_OBSIDIAN.wireValue)
            ),
            workoutCtaTheme = WorkoutCtaTheme.fromWire(
                o.optString("workoutCtaTheme", WorkoutCtaTheme.AUTO.wireValue)
            ),
            workoutCtaVariant = WorkoutCtaVariant.fromWire(
                o.optString("workoutCtaVariant", WorkoutCtaVariant.CLASSIC.wireValue)
            ),
            themeAnimationStyle = ThemeAnimationStyle.fromWire(o.optString("themeAnimationStyle", ThemeAnimationStyle.SILK_GLIDE.wireValue)),
            accentColorHex = accentHex,
            materialTintColorHex = rawTint,
            hasExplicitAccent = hasExplicitAccent,
            hapticsEnabled = o.optBoolean("hapticsEnabled", true),
            mascotVoiceEnabled = o.optBoolean("mascotVoiceEnabled", true),
            mascotPersonality = MascotPersonality.fromWire(o.optString("mascotPersonality", MascotPersonality.PARTNER.wireValue)),
            performance = PerformancePreferences(
                noAnimations = o.optBoolean("noAnimations", false),
                noAmbientGlow = o.optBoolean("noAmbientGlow", false),
                staticMascot = o.optBoolean("staticMascot", false)
            ),
            workoutFocusHudEnabled = o.optBoolean("workoutFocusHudEnabled", true),
            keepScreenOnWorkout = o.optBoolean("keepScreenOnWorkout", true),
            allowWorkoutRepAndTimeEdit = o.optBoolean("allowWorkoutRepAndTimeEdit", false),
            barbellPrefs = BarbellToolPreferences(
                barWeightKg = o.optDouble("barbellBarKg", 20.0).coerceIn(5.0, 50.0),
                enabledPlatesKg = BarbellPlateCalculator.decodePlatesCsv(
                    o.optString("barbellPlatesCsv", "").takeIf { it.isNotBlank() }
                )
            )
        )
    }

    private fun encodeSchedule(s: DaySchedule): JSONObject = JSONObject().apply {
        put("dayKey", s.dayKey.key)
        put("isGymDay", s.isGymDay)
        put("alarmEnabled", s.alarmEnabled)
        put("alarmTime", s.alarmTime)
        put("focusTitle", s.focusTitle)
        put("ringtoneId", s.ringtoneId)
        put("exercises", JSONArray().apply {
            s.exercises.take(30).forEach { put(encodeExercise(it)) }
        })
    }

    private fun decodeSchedule(o: JSONObject, uid: String): DaySchedule {
        val exArr = o.optJSONArray("exercises")
        val exercises = mutableListOf<ExerciseItem>()
        if (exArr != null) {
            for (i in 0 until exArr.length()) {
                val eo = exArr.optJSONObject(i) ?: continue
                exercises += decodeExercise(eo, i)
            }
        }
        val rawTime = o.optString("alarmTime", "06:30")
        return DaySchedule(
            userId = uid,
            dayKey = DayKey.fromKey(o.optString("dayKey")),
            isGymDay = o.optBoolean("isGymDay", false),
            alarmEnabled = o.optBoolean("alarmEnabled", false),
            alarmTime = if (TIME_REGEX.matches(rawTime)) rawTime else "06:30",
            focusTitle = o.optString("focusTitle", "Sesi Latihan").trim().take(80).ifBlank { "Sesi Latihan" },
            ringtoneId = o.optString("ringtoneId", "default").trim().take(128).ifBlank { "default" },
            exercises = exercises.take(30)
        )
    }

    private fun encodeSavedSchedule(p: SavedCustomSchedule): JSONObject = JSONObject().apply {
        put("id", p.id)
        put("name", p.name)
        put("isAutoBackup", p.isAutoBackup)
        put("updatedAtMs", p.updatedAtMs)
        put("schedules", JSONArray().apply {
            DayKey.entries.forEach { day ->
                p.schedules[day]?.let { put(encodeSchedule(it)) }
            }
        })
    }

    private fun decodeSavedSchedule(o: JSONObject, uid: String): SavedCustomSchedule {
        val schedArr = o.optJSONArray("schedules")
        val map = mutableMapOf<DayKey, DaySchedule>()
        if (schedArr != null) {
            for (i in 0 until schedArr.length()) {
                val so = schedArr.optJSONObject(i) ?: continue
                val sched = decodeSchedule(so, uid)
                map[sched.dayKey] = sched
            }
        }
        return SavedCustomSchedule(
            id = o.optString("id").ifBlank { "custom_${System.currentTimeMillis()}" },
            name = o.optString("name", "Jadwal Kustom").trim().take(48).ifEmpty { "Jadwal Kustom" },
            isAutoBackup = o.optBoolean("isAutoBackup", false),
            updatedAtMs = o.optLong("updatedAtMs", 0L),
            schedules = map
        )
    }

    private fun encodeExercise(e: ExerciseItem): JSONObject = JSONObject().apply {
        put("id", e.id)
        put("name", e.name)
        put("muscleGroup", e.muscleGroup.labelId)
        put("equipment", e.equipment)
        put("targetSets", e.targetSets)
        put("targetReps", e.targetReps)
        put("targetWeightKg", e.targetWeightKg)
        put("restSeconds", e.restSeconds)
        put("notes", e.notes)
        put("trackingMode", e.trackingMode.wireValue)
        put("usesWeight", e.usesWeight)
        put("timerDirection", e.timerDirection.wireValue)
        put("targetDurationSeconds", e.targetDurationSeconds)
    }

    private fun decodeExercise(o: JSONObject, idx: Int): ExerciseItem = GymModelHelpers.sanitizeExerciseItem(
        ExerciseItem(
            id = o.optString("id").ifBlank { "ex_$idx" },
            name = o.optString("name", "Gerakan").ifBlank { "Gerakan" },
            muscleGroup = MuscleGroup.fromLabel(o.optString("muscleGroup")),
            equipment = o.optString("equipment", "Bebas").ifBlank { "Bebas" },
            targetSets = o.optInt("targetSets", 3).coerceIn(1, 12),
            targetReps = o.optString("targetReps", "10").ifBlank { "10" },
            targetWeightKg = o.optDouble("targetWeightKg", 0.0),
            restSeconds = o.optInt("restSeconds", 60).coerceIn(15, 600),
            notes = o.optString("notes", ""),
            trackingMode = ExerciseTrackingMode.fromWire(o.optString("trackingMode")),
            usesWeight = o.optBoolean("usesWeight", true),
            timerDirection = TimerDirection.fromWire(o.optString("timerDirection")),
            targetDurationSeconds = o.optInt("targetDurationSeconds", 60).coerceIn(5, 10800)
        )
    )

    private fun encodeWorkoutLog(log: WorkoutLog): JSONObject = JSONObject().apply {
        put("dateKey", log.dateKey)
        put("dayKey", log.dayKey.key)
        put("focusTitle", log.focusTitle)
        put("completed", log.completed)
        put("activeDurationSeconds", log.activeDurationSeconds)
        put("firstSetElapsedMs", log.firstSetElapsedMs)
        put("serverCreatedAtMs", log.serverCreatedAtMs)
        put("serverUpdatedAtMs", log.serverUpdatedAtMs)
        put("entries", JSONArray().apply {
            log.entries.take(30).forEach { entry ->
                put(JSONObject().apply {
                    put("exerciseId", entry.exerciseId)
                    put("name", entry.name)
                    put("muscleGroup", entry.muscleGroup.labelId)
                    put("trackingMode", entry.trackingMode.wireValue)
                    put("usesWeight", entry.usesWeight)
                    put("timerDirection", entry.timerDirection.wireValue)
                    put("targetDurationSeconds", entry.targetDurationSeconds)
                    put("sets", JSONArray().apply {
                        entry.sets.forEach { s ->
                            put(JSONObject().apply {
                                put("setNumber", s.setNumber)
                                put("weightKg", s.weightKg)
                                put("reps", s.reps)
                                put("durationSeconds", s.durationSeconds)
                                put("completed", s.completed)
                                put("medalVerified", s.medalVerified)
                                put("completedAtEpochMs", s.completedAtEpochMs)
                            })
                        }
                    })
                })
            }
        })
    }

    private fun decodeWorkoutLog(o: JSONObject, uid: String): WorkoutLog? {
        val dateKey = o.optString("dateKey")
        if (!DATE_KEY_REGEX.matches(dateKey)) return null
        val entriesArr = o.optJSONArray("entries")
        val entries = mutableListOf<WorkoutLogEntry>()
        if (entriesArr != null) {
            for (i in 0 until entriesArr.length()) {
                val eo = entriesArr.optJSONObject(i) ?: continue
                val setsArr = eo.optJSONArray("sets")
                val sets = mutableListOf<WorkoutSetLog>()
                if (setsArr != null) {
                    for (sIdx in 0 until setsArr.length()) {
                        val so = setsArr.optJSONObject(sIdx) ?: continue
                        sets += WorkoutSetLog(
                            setNumber = so.optInt("setNumber", sIdx + 1).coerceAtLeast(1),
                            weightKg = so.optDouble("weightKg", 0.0).coerceIn(0.0, 999.0),
                            reps = so.optInt("reps", 0).coerceIn(0, 999),
                            durationSeconds = so.optInt("durationSeconds", 0).coerceIn(0, 86400),
                            completed = so.optBoolean("completed", false),
                            medalVerified = so.optBoolean("medalVerified", true),
                            completedAtEpochMs = so.optLong("completedAtEpochMs", 0L).coerceAtLeast(0L)
                        )
                    }
                }
                entries += WorkoutLogEntry(
                    exerciseId = eo.optString("exerciseId").ifBlank { "ex_$i" },
                    name = eo.optString("name", "Gerakan").trim().take(60).ifBlank { "Gerakan" },
                    muscleGroup = MuscleGroup.fromLabel(eo.optString("muscleGroup")),
                    trackingMode = ExerciseTrackingMode.fromWire(eo.optString("trackingMode")),
                    usesWeight = eo.optBoolean("usesWeight", true),
                    timerDirection = TimerDirection.fromWire(eo.optString("timerDirection")),
                    targetDurationSeconds = eo.optInt("targetDurationSeconds", 60).coerceIn(5, 10800),
                    sets = sets
                )
            }
        }
        return WorkoutLog(
            userId = uid,
            dateKey = dateKey,
            dayKey = DayKey.fromKey(o.optString("dayKey")),
            focusTitle = o.optString("focusTitle", "Latihan").trim().take(80).ifBlank { "Latihan" },
            entries = entries.take(30),
            completed = o.optBoolean("completed", false),
            activeDurationSeconds = o.optInt("activeDurationSeconds", 0).coerceIn(0, 86400),
            firstSetElapsedMs = o.optLong("firstSetElapsedMs", 0L).coerceAtLeast(0L),
            serverCreatedAtMs = o.optLong("serverCreatedAtMs", 0L).coerceAtLeast(0L),
            serverUpdatedAtMs = o.optLong("serverUpdatedAtMs", 0L).coerceAtLeast(0L)
        )
    }

    private fun encodeBodyMetric(m: BodyMetricEntry): JSONObject = JSONObject().apply {
        put("dateKey", m.dateKey)
        put("weightKg", m.weightKg)
        m.waistCm?.let { put("waistCm", it) }
        m.chestCm?.let { put("chestCm", it) }
        m.armCm?.let { put("armCm", it) }
        m.thighCm?.let { put("thighCm", it) }
        m.bodyFatPct?.let { put("bodyFatPct", it) }
        if (m.note.isNotBlank()) put("note", m.note.take(200))
        put("serverCreatedAtMs", m.serverCreatedAtMs)
        put("serverUpdatedAtMs", m.serverUpdatedAtMs)
    }

    private fun decodeBodyMetric(o: JSONObject, uid: String): BodyMetricEntry? {
        val dateKey = o.optString("dateKey")
        if (!BodyMetricsEvaluator.isValidDateKey(dateKey)) return null
        val weight = o.optDouble("weightKg", -1.0)
        if (!weight.isFinite() || weight < 25.0 || weight > 300.0) return null
        fun optMeasure(key: String, min: Double, max: Double): Double? {
            if (!o.has(key) || o.isNull(key)) return null
            val v = o.optDouble(key, Double.NaN)
            return if (v.isFinite() && v in min..max) v else null
        }
        return BodyMetricsEvaluator.sanitizeEntry(
            BodyMetricEntry(
                userId = uid,
                dateKey = dateKey,
                weightKg = weight,
                waistCm = optMeasure("waistCm", 15.0, 250.0),
                chestCm = optMeasure("chestCm", 15.0, 250.0),
                armCm = optMeasure("armCm", 15.0, 250.0),
                thighCm = optMeasure("thighCm", 15.0, 250.0),
                bodyFatPct = optMeasure("bodyFatPct", 2.0, 70.0),
                note = o.optString("note", "").take(200),
                serverCreatedAtMs = o.optLong("serverCreatedAtMs", 0L).coerceAtLeast(0L),
                serverUpdatedAtMs = o.optLong("serverUpdatedAtMs", 0L).coerceAtLeast(0L)
            )
        )
    }
}
