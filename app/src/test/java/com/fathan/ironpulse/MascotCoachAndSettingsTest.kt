package com.fathan.ironpulse

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.fathan.ironpulse.data.AppPreferences
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.MascotExpression
import com.fathan.ironpulse.model.MascotPersonality
import com.fathan.ironpulse.model.MascotSpeechLine
import com.fathan.ironpulse.model.MuscleGroup
import com.fathan.ironpulse.model.PerformancePreferences
import com.fathan.ironpulse.model.UiTheme
import com.fathan.ironpulse.model.WorkoutLog
import com.fathan.ironpulse.model.WorkoutLogEntry
import com.fathan.ironpulse.model.WorkoutSetLog
import com.fathan.ironpulse.ui.components.MascotOrbFace
import com.fathan.ironpulse.ui.components.TodayMascot
import com.fathan.ironpulse.ui.screens.HistoryScreen
import com.fathan.ironpulse.ui.screens.StatsScreen
import com.fathan.ironpulse.ui.theme.IronPulseTheme
import com.fathan.ironpulse.ui.theme.LocalTabActive
import com.fathan.ironpulse.ui.viewmodel.GymViewModel
import com.fathan.ironpulse.ui.viewmodel.IronPulseUiState
import com.fathan.ironpulse.ui.viewmodel.MascotEyeState
import com.fathan.ironpulse.ui.viewmodel.MascotUiState
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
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
    fun mascotPreferences_toggleVoiceAndPersonalityCleanly() {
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
            var latestState: IronPulseUiState? = null

            composeRule.setContent {
                latestState = viewModel.uiState.collectAsStateWithLifecycle().value
            }
            composeRule.waitForIdle()

            composeRule.runOnUiThread { viewModel.setMascotVoiceEnabled(false) }
            composeRule.waitForIdle()
            assertFalse(latestState!!.appPrefs.mascotVoiceEnabled)

            composeRule.runOnUiThread { viewModel.setMascotVoiceEnabled(true) }
            composeRule.waitForIdle()
            assertTrue(latestState!!.appPrefs.mascotVoiceEnabled)

            composeRule.runOnUiThread { viewModel.setMascotPersonality(MascotPersonality.COACH) }
            composeRule.waitForIdle()
            assertEquals(MascotPersonality.COACH, latestState!!.appPrefs.mascotPersonality)

            composeRule.runOnUiThread { viewModel.setMascotPersonality(MascotPersonality.PARTNER) }
            composeRule.waitForIdle()
            assertEquals(MascotPersonality.PARTNER, latestState!!.appPrefs.mascotPersonality)
        } finally {
            vmStore.clear()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun todayMascot_tapInvokesDirectGreetingCycleWithoutHubModal() {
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
            val eyeFlow = MutableStateFlow(MascotEyeState())
            var tapCount = 0
            var latestState: IronPulseUiState? = null

            composeRule.setContent {
                val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
                latestState = uiState
                IronPulseTheme(
                    prefs = AppPreferences(
                        uiTheme = UiTheme.AMOLED_STEALTH,
                        lang = AppLanguage.ID,
                        performance = PerformancePreferences(
                            noAnimations = true,
                            staticMascot = true
                        )
                    )
                ) {
                    CompositionLocalProvider(LocalTabActive provides true) {
                        TodayMascot(
                            mascot = uiState.mascot,
                            eyeStateFlow = eyeFlow,
                            voiceEnabled = uiState.appPrefs.mascotVoiceEnabled,
                            onTapMascot = {
                                tapCount += 1
                                viewModel.pokeMascotForChat()
                            },
                            onPetMascot = { viewModel.petMascot(true) },
                            onReplayVoice = { viewModel.replayMascotVoice() },
                            onSpeechRevealFinished = { id ->
                                viewModel.onMascotSpeechRevealFinished(id)
                            },
                            modifier = Modifier.testTag("today_mascot_card")
                        )
                    }
                }
            }

            composeRule.waitForIdle()
            val initialEventId = latestState!!.mascot.speechEventId
            composeRule.onNodeWithTag("mascot_orb_${UiTheme.AMOLED_STEALTH.wireValue}", useUnmergedTree = true)
                .assertIsDisplayed()
            composeRule.onNodeWithTag("today_mascot_card").performClick()
            composeRule.waitForIdle()

            assertEquals(1, tapCount)
            assertNotEquals(initialEventId, latestState!!.mascot.speechEventId)
            assertTrue(latestState!!.mascot.activeLine.headline.isNotBlank())
        } finally {
            vmStore.clear()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun mascotOrbFace_rendersAllNewExpressionsWithoutErrors() {
        val eyeFlow = MutableStateFlow(MascotEyeState())
        val newExpressions = listOf(
            MascotExpression.GUARDED,
            MascotExpression.ANNOYED,
            MascotExpression.GRUMPY,
            MascotExpression.SULKING,
            MascotExpression.IMPRESSED
        )
        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.MATERIAL_YOU,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                )
            ) {
                CompositionLocalProvider(LocalTabActive provides true) {
                    androidx.compose.foundation.layout.Row {
                        newExpressions.forEach { expr ->
                            MascotOrbFace(
                                mascot = MascotUiState(
                                    activeLine = MascotSpeechLine("id_${expr.name}", "Hi", "Sub", expr)
                                ),
                                eyeStateFlow = eyeFlow,
                                animActive = false,
                                modifier = Modifier.testTag("orb_expr_${expr.name}")
                            )
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()
        newExpressions.forEach { expr ->
            composeRule.onNodeWithTag("orb_expr_${expr.name}").assertIsDisplayed()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun mascotOrbFace_rendersAllSevenThemeCharactersWithoutErrors() {
        val eyeFlow = MutableStateFlow(MascotEyeState())
        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.MATERIAL_YOU,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                )
            ) {
                CompositionLocalProvider(LocalTabActive provides true) {
                    androidx.compose.foundation.layout.Column {
                        UiTheme.entries.forEach { theme ->
                            MascotOrbFace(
                                mascot = MascotUiState(
                                    activeLine = MascotSpeechLine(
                                        "id_${theme.wireValue}",
                                        "Hi",
                                        "Sub",
                                        MascotExpression.IMPRESSED
                                    )
                                ),
                                eyeStateFlow = eyeFlow,
                                animActive = false,
                                themeOverride = theme
                            )
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()
        UiTheme.entries.forEach { theme ->
            composeRule.onNodeWithTag("mascot_orb_${theme.wireValue}").assertIsDisplayed()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun historyScreen_switchesBetweenCalendarChartsPrAndMuscleAnalytics() {
        val sampleLogs = listOf(
            WorkoutLog(
                userId = "u1",
                dateKey = "2026-11-28",
                dayKey = DayKey.SAT,
                focusTitle = "Upper Power",
                completed = true,
                activeDurationSeconds = 2200,
                entries = listOf(
                    WorkoutLogEntry(
                        exerciseId = "bench",
                        name = "Bench Press",
                        muscleGroup = MuscleGroup.DADA,
                        usesWeight = true,
                        sets = listOf(
                            WorkoutSetLog(1, 75.0, 8, completed = true),
                            WorkoutSetLog(2, 80.0, 5, completed = true)
                        )
                    ),
                    WorkoutLogEntry(
                        exerciseId = "row",
                        name = "Barbell Row",
                        muscleGroup = MuscleGroup.PUNGGUNG,
                        usesWeight = true,
                        sets = listOf(
                            WorkoutSetLog(1, 65.0, 10, completed = true)
                        )
                    )
                )
            )
        )
        val uiState = IronPulseUiState(
            authReady = true,
            userUid = "u1",
            dataLoading = false,
            historyLoading = false,
            todayDateKey = "2026-11-30",
            workoutHistory = sampleLogs,
            weeklyStreak = 2
        )

        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.AMOLED_STEALTH,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                )
            ) {
                CompositionLocalProvider(LocalTabActive provides true) {
                    androidx.compose.foundation.layout.Column {
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier.weight(1f)
                        ) {
                            HistoryScreen(
                                state = uiState,
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(),
                                onStartTodayWorkout = {}
                            )
                        }
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier.weight(1f)
                        ) {
                            StatsScreen(
                                state = uiState,
                                contentPadding = androidx.compose.foundation.layout.PaddingValues()
                            )
                        }
                    }
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("history_monthly_medal_card").assertIsDisplayed()
        composeRule.onNodeWithTag("stats_mode_charts_pr").assertIsDisplayed()
        composeRule.onNodeWithTag("volume_trend_card").assertIsDisplayed()

        composeRule.onNodeWithTag("stats_mode_muscle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("muscle_heatmap_card").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun statsScreen_simplifiedSummaryAndDetailToggles_workCleanly() {
        val sampleLogs = listOf(
            WorkoutLog(
                userId = "u1",
                dateKey = "2026-11-28",
                dayKey = DayKey.SAT,
                focusTitle = "Upper Power",
                completed = true,
                activeDurationSeconds = 2400,
                entries = listOf(
                    WorkoutLogEntry(
                        exerciseId = "bench",
                        name = "Bench Press",
                        muscleGroup = MuscleGroup.DADA,
                        usesWeight = true,
                        sets = listOf(
                            WorkoutSetLog(1, 80.0, 8, completed = true),
                            WorkoutSetLog(2, 85.0, 6, completed = true)
                        )
                    ),
                    WorkoutLogEntry(
                        exerciseId = "row",
                        name = "Barbell Row",
                        muscleGroup = MuscleGroup.PUNGGUNG,
                        usesWeight = true,
                        sets = listOf(
                            WorkoutSetLog(1, 70.0, 10, completed = true)
                        )
                    )
                )
            )
        )
        val uiState = IronPulseUiState(
            authReady = true,
            userUid = "u1",
            dataLoading = false,
            historyLoading = false,
            todayDateKey = "2026-11-30",
            workoutHistory = sampleLogs,
            weeklyStreak = 2
        )

        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.MATERIAL_YOU,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                )
            ) {
                CompositionLocalProvider(LocalTabActive provides true) {
                    StatsScreen(
                        state = uiState,
                        contentPadding = androidx.compose.foundation.layout.PaddingValues()
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stats_mode_charts_pr").assertIsDisplayed()
        composeRule.onNodeWithTag("volume_trend_card").assertIsDisplayed()
        composeRule.onNodeWithTag("volume_detail_panel").assertDoesNotExist()

        composeRule.onNodeWithTag("volume_detail_toggle_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("volume_detail_panel").assertIsDisplayed()

        composeRule.onNodeWithTag("pr_hall_of_fame_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("pr_search_input").assertDoesNotExist()
        composeRule.onNodeWithTag("pr_detail_toggle_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pr_search_input").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("exercise_progress_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("exercise_progress_chart").assertDoesNotExist()
        composeRule.onNodeWithTag("exercise_progress_toggle_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("exercise_progress_chart").performScrollTo().assertIsDisplayed()

        // Switch to Muscle Analytics sub-tab and verify compact summary + detail toggle
        composeRule.onNodeWithTag("stats_list").performScrollToNode(hasTestTag("stats_mode_muscle"))
        composeRule.onNodeWithTag("stats_mode_muscle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("muscle_heatmap_card").assertIsDisplayed()
        composeRule.onNodeWithTag("muscle_balance_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("muscle_breakdown_card").assertDoesNotExist()

        composeRule.onNodeWithTag("muscle_detail_toggle_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("muscle_breakdown_card").performScrollTo().assertIsDisplayed()
    }
}
