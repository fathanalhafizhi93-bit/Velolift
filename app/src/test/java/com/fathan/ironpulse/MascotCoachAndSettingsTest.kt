package com.fathan.ironpulse

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.fathan.ironpulse.data.AppPreferences
import com.fathan.ironpulse.data.GymPresets
import com.fathan.ironpulse.model.ActiveSetReminderTarget
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.DaySchedule
import com.fathan.ironpulse.model.ExerciseItem
import com.fathan.ironpulse.model.ExerciseTrackingMode
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.MascotCoachEvaluator
import com.fathan.ironpulse.model.MascotPersonality
import com.fathan.ironpulse.model.MascotSpeechLine
import com.fathan.ironpulse.model.MuscleGroup
import com.fathan.ironpulse.model.PerformancePreferences
import com.fathan.ironpulse.model.UiTheme
import com.fathan.ironpulse.model.WorkoutLog
import com.fathan.ironpulse.model.WorkoutLogEntry
import com.fathan.ironpulse.model.WorkoutSetLog
import com.fathan.ironpulse.ui.components.MascotOrbFace
import com.fathan.ironpulse.ui.components.MascotSmartHubModal
import com.fathan.ironpulse.ui.screens.SettingsCategory
import com.fathan.ironpulse.ui.screens.SettingsScreen
import com.fathan.ironpulse.ui.screens.TodayScreen
import com.fathan.ironpulse.ui.theme.IronPulseTheme
import com.fathan.ironpulse.ui.theme.LocalTabActive
import com.fathan.ironpulse.ui.viewmodel.GymViewModel
import com.fathan.ironpulse.ui.viewmodel.MascotEyeState
import com.fathan.ironpulse.ui.viewmodel.MascotUiState
import com.fathan.ironpulse.ui.viewmodel.RestTimerDisplayState
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MascotCoachAndSettingsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun evaluator_weightedBodyweightAndTimerSuggestions_followCleanProgressionRules() {
        val bench = ExerciseItem(
            id = "ex_bench",
            name = "Bench Press",
            muscleGroup = MuscleGroup.DADA,
            equipment = "Barbel",
            targetSets = 3,
            targetReps = "8-10",
            targetWeightKg = 60.0,
            restSeconds = 90,
            notes = "",
            usesWeight = true,
            trackingMode = ExerciseTrackingMode.REPS
        )
        val curl = ExerciseItem(
            id = "ex_curl",
            name = "Dumbbell Curl",
            muscleGroup = MuscleGroup.LENGAN,
            equipment = "Dumbbell",
            targetSets = 3,
            targetReps = "10",
            targetWeightKg = 12.5,
            restSeconds = 60,
            notes = "",
            usesWeight = true,
            trackingMode = ExerciseTrackingMode.REPS
        )
        val pushup = ExerciseItem(
            id = "ex_pushup",
            name = "Push Up",
            muscleGroup = MuscleGroup.DADA,
            equipment = "Tanpa Alat",
            targetSets = 3,
            targetReps = "12",
            targetWeightKg = 0.0,
            restSeconds = 60,
            notes = "",
            usesWeight = false,
            trackingMode = ExerciseTrackingMode.REPS
        )
        val plank = ExerciseItem(
            id = "ex_plank",
            name = "Plank",
            muscleGroup = MuscleGroup.CORE,
            equipment = "Tanpa Alat",
            targetSets = 2,
            targetReps = "45d",
            targetWeightKg = 0.0,
            restSeconds = 45,
            notes = "",
            usesWeight = false,
            trackingMode = ExerciseTrackingMode.TIMER,
            targetDurationSeconds = 45
        )
        val incompleteSquat = ExerciseItem(
            id = "ex_squat",
            name = "Back Squat",
            muscleGroup = MuscleGroup.KAKI,
            equipment = "Barbel",
            targetSets = 3,
            targetReps = "8",
            targetWeightKg = 80.0,
            restSeconds = 120,
            notes = "",
            usesWeight = true,
            trackingMode = ExerciseTrackingMode.REPS
        )

        val todaySchedule = DaySchedule(
            userId = "u_eval",
            dayKey = DayKey.MON,
            isGymDay = true,
            alarmEnabled = true,
            alarmTime = "06:30",
            focusTitle = "Full Body",
            exercises = listOf(bench, curl, pushup, plank, incompleteSquat)
        )

        val historyLog = WorkoutLog(
            userId = "u_eval",
            dateKey = "2026-11-20",
            dayKey = DayKey.MON,
            focusTitle = "Full Body",
            completed = true,
            entries = listOf(
                WorkoutLogEntry(
                    exerciseId = bench.id,
                    name = bench.name,
                    muscleGroup = MuscleGroup.DADA,
                    sets = List(3) { idx ->
                        WorkoutSetLog(setNumber = idx + 1, reps = 10, weightKg = 60.0, completed = true)
                    }
                ),
                WorkoutLogEntry(
                    exerciseId = curl.id,
                    name = curl.name,
                    muscleGroup = MuscleGroup.LENGAN,
                    sets = List(3) { idx ->
                        WorkoutSetLog(setNumber = idx + 1, reps = 10, weightKg = 12.5, completed = true)
                    }
                ),
                WorkoutLogEntry(
                    exerciseId = pushup.id,
                    name = pushup.name,
                    muscleGroup = MuscleGroup.DADA,
                    usesWeight = false,
                    sets = List(3) { idx ->
                        WorkoutSetLog(setNumber = idx + 1, reps = 12, weightKg = 0.0, completed = true)
                    }
                ),
                WorkoutLogEntry(
                    exerciseId = plank.id,
                    name = plank.name,
                    muscleGroup = MuscleGroup.CORE,
                    trackingMode = ExerciseTrackingMode.TIMER,
                    usesWeight = false,
                    targetDurationSeconds = 45,
                    sets = List(2) { idx ->
                        WorkoutSetLog(setNumber = idx + 1, weightKg = 0.0, reps = 1, durationSeconds = 45, completed = true)
                    }
                ),
                WorkoutLogEntry(
                    exerciseId = incompleteSquat.id,
                    name = incompleteSquat.name,
                    muscleGroup = MuscleGroup.KAKI,
                    sets = listOf(
                        WorkoutSetLog(setNumber = 1, reps = 8, weightKg = 80.0, completed = true),
                        WorkoutSetLog(setNumber = 2, reps = 6, weightKg = 80.0, completed = true),
                        WorkoutSetLog(setNumber = 3, reps = 0, weightKg = 80.0, completed = false)
                    )
                )
            )
        )

        val suggestions = MascotCoachEvaluator.evaluateProgressionSuggestions(
            todaySchedule = todaySchedule,
            todayLog = WorkoutLog(userId = "u_eval", dateKey = "2026-11-29", dayKey = DayKey.SUN, focusTitle = "Rest"),
            workoutHistory = listOf(historyLog)
        )

        assertEquals(4, suggestions.size)
        val benchSug = suggestions.first { it.exerciseId == bench.id }
        assertEquals(62.5, benchSug.suggestedWeightKg, 0.01)

        val curlSug = suggestions.first { it.exerciseId == curl.id }
        assertEquals(13.75, curlSug.suggestedWeightKg, 0.01)

        val pushupSug = suggestions.first { it.exerciseId == pushup.id }
        assertEquals("14", pushupSug.suggestedReps)

        val plankSug = suggestions.first { it.exerciseId == plank.id }
        assertEquals(50, plankSug.suggestedDurationSeconds)

        assertNull(suggestions.firstOrNull { it.exerciseId == incompleteSquat.id })

        // Already-bumped schedule weight waits until user logs at that weight
        val alreadyBumpedSchedule = todaySchedule.copy(
            exercises = todaySchedule.exercises.map {
                if (it.id == bench.id) it.copy(targetWeightKg = 62.5) else it
            }
        )
        val afterBump = MascotCoachEvaluator.evaluateProgressionSuggestions(
            todaySchedule = alreadyBumpedSchedule,
            todayLog = null,
            workoutHistory = listOf(historyLog)
        )
        assertNull(afterBump.firstOrNull { it.exerciseId == bench.id })
    }

    @Test
    fun evaluator_restCountdownAndActiveSetReminder_respectDeduplicationAndCooldown() {
        val spokenMarks = mutableSetOf<Int>()
        val cue10 = MascotCoachEvaluator.evaluateRestCountdownCue(
            remainingSeconds = 10,
            isActive = true,
            exerciseName = "Bench Press",
            lang = AppLanguage.ID,
            personality = MascotPersonality.PARTNER,
            spokenMarks = spokenMarks
        )
        assertNotNull(cue10)
        assertEquals(10, cue10!!.first)
        assertTrue(cue10.second.contains("10"))
        spokenMarks.add(cue10.first)

        // Same second should not repeat
        assertNull(
            MascotCoachEvaluator.evaluateRestCountdownCue(
                remainingSeconds = 10,
                isActive = true,
                exerciseName = "Bench Press",
                lang = AppLanguage.ID,
                personality = MascotPersonality.PARTNER,
                spokenMarks = spokenMarks
            )
        )

        val cue5 = MascotCoachEvaluator.evaluateRestCountdownCue(
            remainingSeconds = 5,
            isActive = true,
            exerciseName = "Bench Press",
            lang = AppLanguage.EN,
            personality = MascotPersonality.COACH,
            spokenMarks = spokenMarks
        )
        assertEquals(5 to "5", cue5)

        // Ignored when inactive
        assertNull(
            MascotCoachEvaluator.evaluateRestCountdownCue(
                remainingSeconds = 4,
                isActive = false,
                exerciseName = "Bench Press",
                lang = AppLanguage.EN,
                personality = MascotPersonality.COACH,
                spokenMarks = spokenMarks
            )
        )

        val sched = DaySchedule(
            userId = "u_rem",
            dayKey = DayKey.MON,
            isGymDay = true,
            alarmEnabled = true,
            alarmTime = "06:30",
            focusTitle = "Upper",
            exercises = listOf(
                ExerciseItem(
                    id = "ex1",
                    name = "Incline Press",
                    muscleGroup = MuscleGroup.DADA,
                    equipment = "Barbel",
                    targetSets = 3,
                    targetReps = "10",
                    targetWeightKg = 40.0,
                    restSeconds = 90,
                    notes = ""
                )
            )
        )
        val partialEntries = listOf(
            WorkoutLogEntry(
                exerciseId = "ex1",
                name = "Incline Press",
                muscleGroup = MuscleGroup.DADA,
                sets = listOf(
                    WorkoutSetLog(setNumber = 1, reps = 10, weightKg = 40.0, completed = true),
                    WorkoutSetLog(setNumber = 2, reps = 10, weightKg = 40.0, completed = false),
                    WorkoutSetLog(setNumber = 3, reps = 10, weightKg = 40.0, completed = false)
                )
            )
        )

        // Suppressed while rest timer active
        assertNull(
            MascotCoachEvaluator.evaluateActiveSetReminder(
                todaySchedule = sched,
                entries = partialEntries,
                restActive = true,
                lastSetCompletedAtMs = 1_000L,
                nowMs = 200_000L,
                lastReminderAtMs = 0L
            )
        )

        // Fires once idle >= threshold
        val target: ActiveSetReminderTarget? = MascotCoachEvaluator.evaluateActiveSetReminder(
            todaySchedule = sched,
            entries = partialEntries,
            restActive = false,
            lastSetCompletedAtMs = 1_000L,
            nowMs = 160_000L,
            lastReminderAtMs = 0L
        )
        assertNotNull(target)
        assertEquals("ex1", target!!.exerciseId)
        assertEquals(2, target.nextSetNumber)

        // Suppressed during cooldown
        assertNull(
            MascotCoachEvaluator.evaluateActiveSetReminder(
                todaySchedule = sched,
                entries = partialEntries,
                restActive = false,
                lastSetCompletedAtMs = 1_000L,
                nowMs = 250_000L,
                lastReminderAtMs = 160_000L
            )
        )
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun mascotSmartHub_opensOnTapAppliesProgressionAndHoldsVoiceSwitches() {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (FirebaseApp.getApps(ctx).isEmpty()) {
            FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory.getInstance(ctx)
            )[GymViewModel::class.java]
            viewModel.setUiTheme(UiTheme.MATERIAL_YOU)
            viewModel.setLang(AppLanguage.ID)
            viewModel.setPerformance(noAnimations = true, noAmbientGlow = true, staticMascot = true)
            viewModel.setMascotRestCountdownVoiceEnabled(true)
            viewModel.setMascotActiveSetReminderEnabled(true)

            val todayKey = GymModelHelpers.getTodayDayKey()
            val todayDateKey = GymModelHelpers.formatLocalDateKey()
            val bench = ExerciseItem(
                id = "ex_hub_bench",
                name = "Flat Bench Press",
                muscleGroup = MuscleGroup.DADA,
                equipment = "Barbel",
                targetSets = 3,
                targetReps = "8",
                targetWeightKg = 50.0,
                restSeconds = 90,
                notes = "",
                usesWeight = true,
                trackingMode = ExerciseTrackingMode.REPS
            )
            val schedules = GymPresets.createDefaultSchedules("u_mascot_hub").toMutableMap().apply {
                this[todayKey] = DaySchedule(
                    userId = "u_mascot_hub",
                    dayKey = todayKey,
                    isGymDay = true,
                    alarmEnabled = true,
                    alarmTime = "06:30",
                    focusTitle = "Chest Power",
                    exercises = listOf(bench)
                )
            }
            val historyLog = WorkoutLog(
                userId = "u_mascot_hub",
                dateKey = "2026-11-20",
                dayKey = todayKey,
                focusTitle = "Chest Power",
                completed = true,
                entries = listOf(
                    WorkoutLogEntry(
                        exerciseId = bench.id,
                        name = bench.name,
                        muscleGroup = MuscleGroup.DADA,
                        usesWeight = true,
                        sets = List(3) { idx ->
                            WorkoutSetLog(setNumber = idx + 1, reps = 8, weightKg = 50.0, completed = true)
                        }
                    )
                )
            )
            val todayLog = WorkoutLog(
                userId = "u_mascot_hub",
                dateKey = todayDateKey,
                dayKey = todayKey,
                focusTitle = "Chest Power",
                entries = listOf(
                    WorkoutLogEntry(
                        exerciseId = bench.id,
                        name = bench.name,
                        muscleGroup = MuscleGroup.DADA,
                        usesWeight = true,
                        sets = List(3) { idx ->
                            WorkoutSetLog(setNumber = idx + 1, reps = 8, weightKg = 50.0, completed = false)
                        }
                    )
                )
            )
            viewModel.seedMascotCoachingDataForTesting(
                uid = "u_mascot_hub",
                schedules = schedules,
                workoutHistory = listOf(historyLog),
                todayLog = todayLog
            )

            composeRule.setContent {
                val vmState by viewModel.uiState.collectAsStateWithLifecycle()
                val renderedState = vmState.copy(authReady = true, userUid = "u_mascot_hub")
                val listState = rememberLazyListState()
                IronPulseTheme(prefs = renderedState.appPrefs) {
                    CompositionLocalProvider(LocalTabActive provides true) {
                        TodayScreen(
                            state = renderedState,
                            listState = listState,
                            contentPadding = PaddingValues(0.dp),
                            clockSecondsFlow = viewModel.clockSecondsFlow,
                            restTimerFlow = viewModel.restTimerDisplayFlow,
                            mascotEyeFlow = viewModel.mascotEyeFlow,
                            onTapMascot = { viewModel.openMascotHub() },
                            onPetMascot = { viewModel.petMascot(true) },
                            onReplayMascotVoice = { viewModel.replayMascotVoice() },
                            onStartRestPreset = { _, _ -> },
                            onToggleRestPauseOrStart = {},
                            onAdjustRest = {},
                            onResetRest = {},
                            onOpenWorkout = {},
                            onOpenSchedule = {},
                            onOpenExercisesForDay = {}
                        )

                        if (renderedState.mascotHubOpen) {
                            MascotSmartHubModal(
                                mascot = renderedState.mascot,
                                eyeStateFlow = viewModel.mascotEyeFlow,
                                restTimerFlow = viewModel.restTimerDisplayFlow,
                                todaySchedule = renderedState.schedules[renderedState.todayDayKey],
                                suggestions = renderedState.mascotProgressionSuggestions,
                                nextPendingSet = renderedState.nextPendingSetTarget,
                                mascotVoiceEnabled = renderedState.appPrefs.mascotVoiceEnabled,
                                restCountdownVoiceEnabled = renderedState.appPrefs.mascotRestCountdownVoiceEnabled,
                                activeSetReminderEnabled = renderedState.appPrefs.mascotActiveSetReminderEnabled,
                                isVoiceSpeaking = false,
                                onPokeChat = { viewModel.pokeMascotForChat() },
                                onReplayVoice = { viewModel.replayMascotVoice() },
                                onApplySuggestion = { viewModel.applyProgressionSuggestion(it) },
                                onStartRestPreset = { _, _ -> },
                                onStopRest = {},
                                onOpenWorkoutExercise = { viewModel.closeMascotHub() },
                                onToggleRestCountdownVoice = { viewModel.setMascotRestCountdownVoiceEnabled(it) },
                                onToggleActiveSetReminder = { viewModel.setMascotActiveSetReminderEnabled(it) },
                                onDismiss = { viewModel.closeMascotHub() }
                            )
                        }
                    }
                }
            }

            composeRule.waitForIdle()
            composeRule.onNodeWithTag("today_mascot_card").performClick()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("mascot_smart_hub").assertIsDisplayed()
            composeRule.onNodeWithTag("mascot_suggestion_card_ex_hub_bench")
                .performScrollTo()
                .assertIsDisplayed()
            composeRule.onNodeWithTag("mascot_apply_suggestion_ex_hub_bench")
                .performScrollTo()
                .performClick()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("mascot_applied_badge_ex_hub_bench")
                .performScrollTo()
                .assertIsDisplayed()

            val updatedSchedWeight = viewModel.uiState.value.schedules[todayKey]
                ?.exercises
                ?.firstOrNull { it.id == bench.id }
                ?.targetWeightKg ?: 0.0
            assertEquals(52.5, updatedSchedWeight, 0.01)
            val updatedTodaySetWeight = viewModel.uiState.value.effectiveTodayEntries
                .firstOrNull { it.exerciseId == bench.id }
                ?.sets
                ?.firstOrNull()
                ?.weightKg ?: 0.0
            assertEquals(52.5, updatedTodaySetWeight, 0.01)

            composeRule.onNodeWithTag("mascot_hub_voice_countdown_switch")
                .performScrollTo()
                .assertIsOn()
                .performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("mascot_hub_voice_countdown_switch").assertIsOff()
            assertFalse(viewModel.uiState.value.appPrefs.mascotRestCountdownVoiceEnabled)

            composeRule.onNodeWithTag("mascot_hub_set_reminder_switch")
                .performScrollTo()
                .assertIsOn()
                .performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("mascot_hub_set_reminder_switch").assertIsOff()
            assertFalse(viewModel.uiState.value.appPrefs.mascotActiveSetReminderEnabled)
        } finally {
            vmStore.clear()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun settingsHubAndThemeTemplates_showOverviewHeroAndApplyColorTemplateFromLockedTheme() {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (FirebaseApp.getApps(ctx).isEmpty()) {
            FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory.getInstance(ctx)
            )[GymViewModel::class.java]
            viewModel.setUiTheme(UiTheme.FRUTIGER_AERO)
            viewModel.setLang(AppLanguage.ID)
            viewModel.setPerformance(noAnimations = true, noAmbientGlow = true, staticMascot = true)
            viewModel.seedSchedulesForTesting(
                uid = "u_settings_templates",
                schedules = GymPresets.createDefaultSchedules("u_settings_templates")
            )

            composeRule.setContent {
                val vmState by viewModel.uiState.collectAsStateWithLifecycle()
                val renderedState = vmState.copy(
                    authReady = true,
                    userUid = "u_settings_templates",
                    userDisplayName = "Nadia",
                    userEmail = "nadia@velolift.app"
                )
                IronPulseTheme(prefs = renderedState.appPrefs) {
                    CompositionLocalProvider(LocalTabActive provides true) {
                        SettingsScreen(
                            state = renderedState,
                            viewModel = viewModel,
                            contentPadding = PaddingValues(0.dp),
                            onBack = {},
                            onRequestNotificationPermission = {},
                            onOpenExactAlarmSettings = {},
                            onPickCustomRingtone = {}
                        )
                    }
                }
            }

            composeRule.waitForIdle()
            composeRule.onNodeWithTag("settings_overview_hero").assertIsDisplayed()
            composeRule.onNodeWithTag("settings_hero_theme_chip").assertIsDisplayed()
            composeRule.onNodeWithTag("settings_hero_system_chip").assertIsDisplayed()
            composeRule.onNodeWithTag("settings_hero_alarm_chip").assertIsDisplayed()

            // Rest countdown & active set reminder toggles must stay strictly in Smart Mascot Hub
            composeRule.onNodeWithTag("mascot_hub_voice_countdown_switch").assertDoesNotExist()
            composeRule.onNodeWithTag("mascot_hub_set_reminder_switch").assertDoesNotExist()

            // Navigate to THEME via category row
            composeRule.onNodeWithTag(SettingsCategory.THEME.testTag).performClick()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("settings_list")
                .performScrollToNode(hasTestTag("color_pair_templates_card"))
            composeRule.onNodeWithTag("color_pair_templates_card").assertIsDisplayed()

            composeRule.onNodeWithTag("color_template_cyber-neon")
                .performScrollTo()
                .assertIsDisplayed()
                .performClick()
            composeRule.waitForIdle()

            val updatedPrefs = viewModel.uiState.value.appPrefs
            assertEquals(UiTheme.MATERIAL_YOU, updatedPrefs.uiTheme)
            assertEquals("#00E5FF", updatedPrefs.accentColorHex)
            assertEquals("#10192E", updatedPrefs.materialTintColorHex)
        } finally {
            vmStore.clear()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun mascotOrbAndSmartHub_idleBreathingAndTalkStateAnimateSmoothly() {
        val eyeFlow = MutableStateFlow(MascotEyeState())
        val restFlow = MutableStateFlow(RestTimerDisplayState())
        var setTalking: ((Boolean) -> Unit)? = null
        var setLine: ((MascotUiState) -> Unit)? = null

        composeRule.mainClock.autoAdvance = false
        try {
            composeRule.setContent {
                var talking by remember { mutableStateOf(false) }
                var mascotState by remember {
                    mutableStateOf(
                        MascotUiState(
                            speechEventId = 1,
                            activeLine = MascotSpeechLine(
                                id = "idle_line",
                                headline = "Siap latihan hari ini?",
                                subline = "Jaga ritme napas setiap set."
                            )
                        )
                    )
                }
                setTalking = { talking = it }
                setLine = { mascotState = it }

                IronPulseTheme(
                    prefs = AppPreferences(
                        uiTheme = UiTheme.MATERIAL_YOU,
                        lang = AppLanguage.ID,
                        performance = PerformancePreferences(
                            noAnimations = false,
                            noAmbientGlow = false,
                            staticMascot = false
                        )
                    )
                ) {
                    CompositionLocalProvider(LocalTabActive provides true) {
                        MascotOrbFace(
                            mascot = mascotState,
                            eyeStateFlow = eyeFlow,
                            isTalking = talking
                        )
                        MascotSmartHubModal(
                            mascot = mascotState,
                            eyeStateFlow = eyeFlow,
                            restTimerFlow = restFlow,
                            todaySchedule = null,
                            suggestions = emptyList(),
                            nextPendingSet = null,
                            mascotVoiceEnabled = true,
                            restCountdownVoiceEnabled = true,
                            activeSetReminderEnabled = true,
                            isVoiceSpeaking = talking,
                            onPokeChat = {
                                mascotState = mascotState.copy(
                                    speechEventId = mascotState.speechEventId + 1,
                                    activeLine = MascotSpeechLine(
                                        id = "chat_line",
                                        headline = "Ayo tambah 2.5 kg pelan-pelan!",
                                        subline = "Form tetap rapi ya."
                                    )
                                )
                            },
                            onReplayVoice = {},
                            onApplySuggestion = {},
                            onStartRestPreset = { _, _ -> },
                            onStopRest = {},
                            onOpenWorkoutExercise = {},
                            onToggleRestCountdownVoice = {},
                            onToggleActiveSetReminder = {},
                            onDismiss = {}
                        )
                    }
                }
            }

            // Idle breathing frames
            composeRule.mainClock.advanceTimeBy(350L)
            composeRule.onNodeWithTag("mascot_smart_hub").assertIsDisplayed()
            composeRule.onNodeWithTag("mascot_hub_talking_indicator").assertDoesNotExist()

            // Switch to Talk state via voice speaking
            composeRule.runOnUiThread { setTalking?.invoke(true) }
            composeRule.mainClock.advanceTimeBy(220L)
            composeRule.onNodeWithTag("mascot_hub_talking_indicator").assertIsDisplayed()

            // Return to Idle state, then tap Chat button to trigger speech reveal talk state
            composeRule.runOnUiThread { setTalking?.invoke(false) }
            composeRule.mainClock.advanceTimeBy(320L)
            composeRule.onNodeWithTag("mascot_hub_talking_indicator").assertDoesNotExist()

            composeRule.onNodeWithTag("mascot_hub_chat_button").performClick()
            composeRule.mainClock.advanceTimeBy(220L)
            composeRule.onNodeWithTag("mascot_hub_talking_indicator").assertIsDisplayed()

            // After text reveal completes, Mascot returns smoothly to Idle breathing
            composeRule.mainClock.advanceTimeBy(1800L)
            composeRule.onNodeWithTag("mascot_hub_talking_indicator").assertDoesNotExist()
        } finally {
            composeRule.mainClock.autoAdvance = true
        }
    }
}
