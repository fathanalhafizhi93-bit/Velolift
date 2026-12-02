package com.fathan.ironpulse

import android.app.Application
import android.net.Uri
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.fathan.ironpulse.data.AppPreferences
import com.fathan.ironpulse.data.BackupCodecErrorReason
import com.fathan.ironpulse.data.ScheduleProfileStore
import com.fathan.ironpulse.data.VeloliftBackupCodec
import com.fathan.ironpulse.data.VeloliftBackupException
import com.fathan.ironpulse.data.VeloliftBackupPayload
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.ClockFormat
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.DaySchedule
import com.fathan.ironpulse.model.DayTimeMode
import com.fathan.ironpulse.model.ExerciseItem
import com.fathan.ironpulse.model.ExerciseTrackingMode
import com.fathan.ironpulse.model.MuscleGroup
import com.fathan.ironpulse.model.PerformancePreferences
import com.fathan.ironpulse.model.SavedCustomSchedule
import com.fathan.ironpulse.model.ScheduleLibraryState
import com.fathan.ironpulse.model.StorageMode
import com.fathan.ironpulse.model.UiTheme
import com.fathan.ironpulse.model.UserProfile
import com.fathan.ironpulse.model.WorkoutLog
import com.fathan.ironpulse.model.WorkoutLogEntry
import com.fathan.ironpulse.model.WorkoutSetLog
import com.fathan.ironpulse.ui.screens.SettingsCategory
import com.fathan.ironpulse.ui.screens.SettingsScreen
import com.fathan.ironpulse.ui.screens.WorkoutScreen
import com.fathan.ironpulse.ui.theme.IronPulseTheme
import com.fathan.ironpulse.ui.theme.LocalTabActive
import com.fathan.ironpulse.ui.viewmodel.GymViewModel
import com.fathan.ironpulse.ui.viewmodel.IronPulseUiState
import com.fathan.ironpulse.ui.viewmodel.WorkoutCelebrationEvent
import com.fathan.ironpulse.ui.viewmodel.WorkoutCelebrationKind
import com.google.firebase.FirebaseApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BackupAndWorkoutPolishTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun waitUntilMainLooperAndUi(
        timeoutMillis: Long = 5_000L,
        condition: () -> Boolean
    ) {
        val deadlineNanos = System.nanoTime() + timeoutMillis * 1_000_000L
        while (!condition()) {
            ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()
            if (condition()) return
            if (System.nanoTime() >= deadlineNanos) {
                break
            }
            Thread.sleep(20)
        }
        ShadowLooper.idleMainLooper()
        composeRule.waitForIdle()
        assertTrue("Condition still not satisfied after $timeoutMillis ms", condition())
    }

    private fun sampleExercise(
        id: String,
        name: String,
        muscle: MuscleGroup = MuscleGroup.DADA,
        weight: Double = 60.0
    ) = ExerciseItem(
        id = id,
        name = name,
        muscleGroup = muscle,
        equipment = "Barbell",
        targetSets = 3,
        targetReps = "10",
        targetWeightKg = weight,
        restSeconds = 90,
        notes = ""
    )

    private fun samplePayload(): VeloliftBackupPayload {
        val bench = sampleExercise("bench_1", "Bench Press", MuscleGroup.DADA, 70.0)
        val squat = sampleExercise("squat_1", "Back Squat", MuscleGroup.KAKI, 100.0)
        val mon = DaySchedule(
            userId = "source_uid",
            dayKey = DayKey.MON,
            isGymDay = true,
            alarmEnabled = true,
            alarmTime = "06:15",
            focusTitle = "Upper Push",
            exercises = listOf(bench)
        )
        val wed = DaySchedule(
            userId = "source_uid",
            dayKey = DayKey.WED,
            isGymDay = true,
            alarmEnabled = false,
            alarmTime = "07:00",
            focusTitle = "Leg Day",
            exercises = listOf(squat)
        )
        val savedSlot = SavedCustomSchedule(
            id = "custom_ppl_1",
            name = "PPL Klasik",
            isAutoBackup = false,
            updatedAtMs = 1_700_000_000_000L,
            schedules = mapOf(DayKey.MON to mon)
        )
        val pastLog = WorkoutLog(
            userId = "source_uid",
            dateKey = "2026-11-20",
            dayKey = DayKey.FRI,
            focusTitle = "Push Power",
            completed = true,
            activeDurationSeconds = 2100,
            entries = listOf(
                WorkoutLogEntry(
                    exerciseId = "bench_1",
                    name = "Bench Press",
                    muscleGroup = MuscleGroup.DADA,
                    usesWeight = true,
                    sets = listOf(
                        WorkoutSetLog(1, 70.0, 8, completed = true),
                        WorkoutSetLog(2, 75.0, 6, completed = true)
                    )
                )
            )
        )
        return VeloliftBackupPayload(
            exportedAtMs = 1_764_000_000_000L,
            profile = UserProfile(
                userId = "source_uid",
                displayName = "Fathan Lift",
                email = "fathan@example.com",
                snoozeMinutes = 7,
                autoStartRestTimer = false
            ),
            preferences = AppPreferences(
                lang = AppLanguage.EN,
                clockFormat = ClockFormat.H12,
                todayThemeMode = DayTimeMode.NIGHT,
                uiTheme = UiTheme.MATERIAL_YOU,
                accentColorHex = "#38BDF8",
                hapticsEnabled = false,
                storageMode = StorageMode.CLOUD
            ),
            schedules = mapOf(DayKey.MON to mon, DayKey.WED to wed),
            savedCustomSchedules = listOf(savedSlot),
            activeScheduleProfileId = savedSlot.id,
            activeScheduleProfileName = savedSlot.name,
            workoutHistory = listOf(pastLog),
            weeklyStreak = 3
        )
    }

    @Test
    fun backupCodec_roundTripAndErrorHandling() {
        val original = samplePayload()
        val encoded = VeloliftBackupCodec.encodeBackup(original)
        val decoded = VeloliftBackupCodec.decodeBackup(encoded, targetUid = "local_uid")

        assertEquals(VeloliftBackupCodec.BACKUP_FORMAT_ID, decoded.format)
        assertEquals(VeloliftBackupCodec.CURRENT_SCHEMA_VERSION, decoded.schemaVersion)
        assertEquals("Fathan Lift", decoded.profile?.displayName)
        assertEquals("local_uid", decoded.profile?.userId)
        assertEquals(AppLanguage.EN, decoded.preferences?.lang)
        assertEquals(ClockFormat.H12, decoded.preferences?.clockFormat)
        assertEquals(UiTheme.MATERIAL_YOU, decoded.preferences?.uiTheme)
        assertEquals(2, decoded.schedules.size)
        assertEquals("Upper Push", decoded.schedules[DayKey.MON]?.focusTitle)
        assertEquals(1, decoded.savedCustomSchedules.size)
        assertEquals("PPL Klasik", decoded.savedCustomSchedules.first().name)
        assertEquals(1, decoded.workoutHistory.size)
        assertEquals("2026-11-20", decoded.workoutHistory.first().dateKey)

        val summary = VeloliftBackupCodec.summarize(decoded)
        assertEquals("Fathan Lift", summary.profileDisplayName)
        assertEquals(1, summary.workoutLogsCount)
        assertEquals(2, summary.gymDaysCount)
        assertEquals(2, summary.totalExercisesCount)
        assertEquals(1, summary.savedSchedulesCount)
        assertTrue(summary.hasPreferences)

        fun assertReason(raw: String, expected: BackupCodecErrorReason) {
            try {
                VeloliftBackupCodec.decodeBackup(raw, "local_uid")
                fail("Expected VeloliftBackupException($expected)")
            } catch (e: VeloliftBackupException) {
                assertEquals(expected, e.reason)
            }
        }

        assertReason("   ", BackupCodecErrorReason.EMPTY)
        assertReason("{broken json", BackupCodecErrorReason.INVALID_JSON)
        assertReason("""{"format":"other","schemaVersion":1}""", BackupCodecErrorReason.UNSUPPORTED_FORMAT)
        assertReason("""{"format":"velolift_backup","schemaVersion":99}""", BackupCodecErrorReason.UNSUPPORTED_VERSION)
        assertReason("""{"format":"velolift_backup","schemaVersion":1}""", BackupCodecErrorReason.NO_RECOGNIZED_DATA)
    }

    @Test
    fun backupCodec_smartMergePreservesTodayLogAndActiveSchedules() {
        val todayKey = "2026-12-02"
        val existingTodayLog = WorkoutLog(
            userId = "active_uid",
            dateKey = todayKey,
            dayKey = DayKey.WED,
            focusTitle = "Current Upper",
            completed = false,
            entries = listOf(
                WorkoutLogEntry(
                    exerciseId = "row_cur",
                    name = "Barbell Row",
                    muscleGroup = MuscleGroup.PUNGGUNG,
                    usesWeight = true,
                    sets = listOf(WorkoutSetLog(1, 60.0, 10, completed = true))
                )
            )
        )
        val existingMon = DaySchedule(
            userId = "active_uid",
            dayKey = DayKey.MON,
            isGymDay = true,
            alarmEnabled = true,
            alarmTime = "05:45",
            focusTitle = "Active Push",
            exercises = listOf(sampleExercise("incline_cur", "Incline Press", MuscleGroup.DADA, 50.0))
        )
        val existingWedBlankRest = DaySchedule(
            userId = "active_uid",
            dayKey = DayKey.WED,
            isGymDay = false,
            alarmEnabled = false,
            alarmTime = "06:30",
            focusTitle = "Rest Day",
            exercises = emptyList()
        )
        val existingPrefs = AppPreferences(
            lang = AppLanguage.ID,
            storageMode = StorageMode.LOCAL,
            floatingOrbSideRight = false,
            floatingOrbYRatio = 0.28f
        )

        val imported = samplePayload()
        val outcome = VeloliftBackupCodec.mergeBackup(
            payload = imported,
            targetUid = "active_uid",
            todayDateKey = todayKey,
            existingProfile = UserProfile(userId = "active_uid", displayName = "Atlet Velolift", email = ""),
            existingPreferences = existingPrefs,
            existingSchedules = mapOf(DayKey.MON to existingMon, DayKey.WED to existingWedBlankRest),
            existingScheduleLibrary = ScheduleLibraryState(
                savedSchedules = listOf(
                    SavedCustomSchedule(
                        id = "existing_slot",
                        name = "PPL Klasik",
                        schedules = mapOf(DayKey.MON to existingMon)
                    )
                ),
                activeProfileId = "existing_slot",
                activeProfileName = "PPL Klasik"
            ),
            existingWorkoutHistory = listOf(existingTodayLog),
            existingTodayLog = existingTodayLog,
            availableCustomRingtoneIds = emptySet()
        )

        // Existing today log stays intact, imported past log is added
        assertNotNull(outcome.mergedTodayLog)
        assertEquals("Current Upper", outcome.mergedTodayLog?.focusTitle)
        assertEquals(2, outcome.mergedWorkoutHistory.size)
        assertEquals(1, outcome.addedWorkoutsCount)

        // Existing Monday focus preserved while missing Bench Press merged in
        val mergedMon = outcome.mergedSchedules[DayKey.MON]!!
        assertEquals("Active Push", mergedMon.focusTitle)
        assertEquals("05:45", mergedMon.alarmTime)
        assertEquals(listOf("Incline Press", "Bench Press"), mergedMon.exercises.map { it.name })

        // Blank Wednesday rest day filled with imported Leg Day
        val mergedWed = outcome.mergedSchedules[DayKey.WED]!!
        assertTrue(mergedWed.isGymDay)
        assertEquals("Leg Day", mergedWed.focusTitle)

        // Duplicate saved schedule name "PPL Klasik" skipped
        assertEquals(0, outcome.addedSavedSchedulesCount)
        assertEquals(1, outcome.mergedScheduleLibrary.savedSchedules.size)

        // Profile placeholder upgraded to imported name
        assertEquals("Fathan Lift", outcome.mergedProfile.displayName)

        // StorageMode & Floating Orb anchor always preserved from active device
        assertEquals(StorageMode.LOCAL, outcome.mergedPreferences.storageMode)
        assertFalse(outcome.mergedPreferences.floatingOrbSideRight)
        assertEquals(0.28f, outcome.mergedPreferences.floatingOrbYRatio, 0.001f)
        // Other imported theme/language settings applied
        assertEquals(AppLanguage.EN, outcome.mergedPreferences.lang)
        assertEquals(UiTheme.MATERIAL_YOU, outcome.mergedPreferences.uiTheme)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun settingsBackupUi_showsCardAndPreviewDialogFromBackupFile() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        if (FirebaseApp.getApps(ctx).isEmpty()) {
            FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        val tempFile = File(ctx.cacheDir, "velolift_test_backup.json")
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]
            tempFile.writeText(VeloliftBackupCodec.encodeBackup(samplePayload()), Charsets.UTF_8)

            var exportTapped = false
            var importTapped = false

            composeRule.setContent {
                val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
                IronPulseTheme(
                    prefs = AppPreferences(
                        uiTheme = UiTheme.AMOLED_STEALTH,
                        lang = AppLanguage.ID,
                        performance = PerformancePreferences(noAnimations = true)
                    )
                ) {
                    CompositionLocalProvider(LocalTabActive provides true) {
                        SettingsScreen(
                            state = uiState,
                            viewModel = viewModel,
                            contentPadding = PaddingValues(0.dp),
                            onBack = {},
                            onRequestNotificationPermission = {},
                            onOpenExactAlarmSettings = {},
                            onPickCustomRingtone = {},
                            onExportBackup = { exportTapped = true },
                            onImportBackup = { importTapped = true },
                            activeCategory = SettingsCategory.SYSTEM
                        )
                    }
                }
            }

            composeRule.runOnUiThread {
                viewModel.chooseLocalStorageMode()
            }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("settings_list")
                .performScrollToNode(hasTestTag("settings_backup_card"))
            composeRule.onNodeWithTag("settings_backup_card").assertIsDisplayed()
            composeRule.onNodeWithTag("settings_export_backup_button").performClick()
            composeRule.onNodeWithTag("settings_import_backup_button").performClick()
            assertTrue(exportTapped)
            assertTrue(importTapped)

            // Inspect backup file URI -> shows preview dialog and can cancel
            composeRule.runOnUiThread {
                viewModel.inspectBackupFromUri(Uri.fromFile(tempFile))
            }
            waitUntilMainLooperAndUi(timeoutMillis = 5_000L) {
                viewModel.pendingBackupImportFlow.value != null
            }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("backup_import_preview_dialog").assertIsDisplayed()
            composeRule.onNodeWithTag("backup_confirm_merge_button").assertIsDisplayed()
            composeRule.onNodeWithTag("backup_cancel_merge_button").performClick()
            composeRule.waitForIdle()
            assertNull(viewModel.pendingBackupImportFlow.value)

            // Inspect again and confirm merge -> merges backup logs and profile
            composeRule.runOnUiThread {
                viewModel.inspectBackupFromUri(Uri.fromFile(tempFile))
            }
            waitUntilMainLooperAndUi(timeoutMillis = 5_000L) {
                viewModel.pendingBackupImportFlow.value != null
            }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("backup_confirm_merge_button").performClick()
            waitUntilMainLooperAndUi(timeoutMillis = 5_000L) {
                viewModel.pendingBackupImportFlow.value == null &&
                    viewModel.uiState.value.workoutHistory.any { it.dateKey == "2026-11-20" }
            }
            composeRule.waitForIdle()
            assertEquals("Fathan Lift", viewModel.uiState.value.profile?.displayName)
        } finally {
            tempFile.delete()
            vmStore.clear()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun workoutScreen_displaysCelebrationBannerAndPolishedRestEmptyState() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        if (FirebaseApp.getApps(ctx).isEmpty()) {
            FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]

            composeRule.setContent {
                val baseState = viewModel.uiState.collectAsStateWithLifecycle().value
                val restState = baseState.copy(
                    todayDayKey = DayKey.SUN,
                    schedules = baseState.schedules + (
                        DayKey.SUN to DaySchedule(
                            userId = "test_uid",
                            dayKey = DayKey.SUN,
                            isGymDay = false,
                            alarmEnabled = false,
                            alarmTime = "06:30",
                            focusTitle = "Rest Day",
                            exercises = emptyList()
                        )
                    ),
                    todayLog = null
                )
                IronPulseTheme(
                    prefs = AppPreferences(
                        uiTheme = UiTheme.AMOLED_STEALTH,
                        lang = AppLanguage.ID,
                        performance = PerformancePreferences(noAnimations = true)
                    )
                ) {
                    CompositionLocalProvider(LocalTabActive provides true) {
                        WorkoutScreen(
                            state = restState,
                            viewModel = viewModel,
                            contentPadding = PaddingValues(0.dp),
                            onBackToToday = {},
                            onOpenSchedule = {},
                            onOpenExercisesForDay = {}
                        )
                    }
                }
            }

            composeRule.waitForIdle()
            composeRule.onNodeWithTag("workout_empty").assertIsDisplayed()
            composeRule.onNodeWithTag("workout_empty_action_button").assertIsDisplayed()

            composeRule.runOnUiThread {
                viewModel.triggerCelebrationForTesting(
                    WorkoutCelebrationEvent(
                        id = 101L,
                        kind = WorkoutCelebrationKind.NEW_PR,
                        title = "REKOR PR BARU!",
                        subtitle = "Bench Press · 85 kg",
                        badgeText = "NEW PR"
                    )
                )
            }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("workout_celebration_banner").assertIsDisplayed()
            composeRule.onNodeWithTag("workout_celebration_title").assertTextEquals("REKOR PR BARU!")
            composeRule.onNodeWithTag("workout_celebration_subtitle").assertTextEquals("Bench Press · 85 kg")
            composeRule.onNodeWithTag("workout_celebration_badge").assertTextEquals("NEW PR")
        } finally {
            vmStore.clear()
        }
    }
}
