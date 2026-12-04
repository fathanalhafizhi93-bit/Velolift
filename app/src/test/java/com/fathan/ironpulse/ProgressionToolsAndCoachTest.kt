package com.fathan.ironpulse

import android.app.Application
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.fathan.ironpulse.data.AppPreferences
import com.fathan.ironpulse.data.GymCachedSnapshot
import com.fathan.ironpulse.data.LocalGymCacheStore
import com.fathan.ironpulse.data.PulseCoachEngine
import com.fathan.ironpulse.data.VeloliftBackupCodec
import com.fathan.ironpulse.data.VeloliftBackupPayload
import com.fathan.ironpulse.model.AnalyticsPeriod
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.BarbellPlateCalculator
import com.fathan.ironpulse.model.BarbellToolPreferences
import com.fathan.ironpulse.model.BodyMetricEntry
import com.fathan.ironpulse.model.BodyMetricKind
import com.fathan.ironpulse.model.BodyMetricsEvaluator
import com.fathan.ironpulse.model.BodyTrainingProfile
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.LoadSuggestionAction
import com.fathan.ironpulse.model.MascotPersonality
import com.fathan.ironpulse.model.MuscleGroup
import com.fathan.ironpulse.model.PerformancePreferences
import com.fathan.ironpulse.model.PulseCoachQuickPrompt
import com.fathan.ironpulse.model.StatsViewMode
import com.fathan.ironpulse.model.UiTheme
import com.fathan.ironpulse.model.UserProfile
import com.fathan.ironpulse.model.WorkoutLog
import com.fathan.ironpulse.model.WorkoutLogEntry
import com.fathan.ironpulse.model.WorkoutSetLog
import com.fathan.ironpulse.ui.components.BarbellPlateAndOneRmSheet
import com.fathan.ironpulse.ui.components.PulseCoachCard
import com.fathan.ironpulse.ui.screens.StatsScreen
import com.fathan.ironpulse.ui.theme.IronPulseTheme
import com.fathan.ironpulse.ui.theme.LocalTabActive
import com.fathan.ironpulse.ui.viewmodel.IronPulseUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ProgressionToolsAndCoachTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun barbellCalculator_solvesExactAndNearestLoadsAndOneRmZones() {
        val seventy = BarbellPlateCalculator.solveLoad(targetWeightKg = 70.0, barWeightKg = 20.0)
        assertTrue(seventy.isExactMatch)
        assertEquals(70.0, seventy.achievedWeightKg, 0.01)
        assertEquals(1, seventy.perSidePlates.size)
        assertEquals(25.0, seventy.perSidePlates.first().plateKg, 0.01)
        assertEquals(1, seventy.perSidePlates.first().countPerSide)

        val hundred = BarbellPlateCalculator.solveLoad(targetWeightKg = 100.0, barWeightKg = 20.0)
        assertTrue(hundred.isExactMatch)
        assertEquals(100.0, hundred.achievedWeightKg, 0.01)
        assertEquals(2, hundred.perSidePlates.size)
        assertEquals(listOf(25.0, 15.0), hundred.perSidePlates.map { it.plateKg })

        // With 1.25 kg disabled, 72.5 kg with 20 kg bar wants 26.25 kg/side -> nearest 70 or 75 kg
        val limited = BarbellPlateCalculator.solveLoad(
            targetWeightKg = 72.5,
            barWeightKg = 20.0,
            enabledPlatesKg = setOf(20.0, 10.0, 5.0, 2.5)
        )
        assertFalse(limited.isExactMatch)
        assertTrue(limited.achievedWeightKg in listOf(70.0, 75.0))

        // CSV round-trip
        val encoded = BarbellPlateCalculator.encodePlatesCsv(setOf(20.0, 5.0, 1.25))
        assertEquals(setOf(20.0, 5.0, 1.25), BarbellPlateCalculator.decodePlatesCsv(encoded))

        // Empty bar when target <= bar
        val barOnly = BarbellPlateCalculator.solveLoad(targetWeightKg = 15.0, barWeightKg = 20.0)
        assertEquals(20.0, barOnly.achievedWeightKg, 0.01)
        assertTrue(barOnly.perSidePlates.isEmpty())

        // 1RM estimate + zones
        val est = BarbellPlateCalculator.estimateOneRm(weightKg = 80.0, reps = 8)
        assertTrue(est.estimated1RmKg > 98.0)
        assertEquals(8, est.zones.size)
        assertEquals(100, est.zones.first().percent)
    }

    @Test
    fun bodyMetricsEvaluator_computesEmaDeltaAndBmi() {
        val entries = listOf(
            BodyMetricEntry(userId = "u1", dateKey = "2026-11-01", weightKg = 76.0, waistCm = 84.0),
            BodyMetricEntry(userId = "u1", dateKey = "2026-11-15", weightKg = 74.5, waistCm = 82.5),
            BodyMetricEntry(userId = "u1", dateKey = "2026-11-29", weightKg = 73.0, waistCm = 81.0)
        )
        val summary = BodyMetricsEvaluator.evaluateSummary(
            entries = entries,
            kind = BodyMetricKind.WEIGHT,
            period = AnalyticsPeriod.DAYS_30,
            profileHeightCm = 175.0,
            todayDateKey = "2026-11-30"
        )
        assertEquals(3, summary.points.size)
        assertEquals(73.0, summary.latestValue ?: 0.0, 0.01)
        assertEquals(-3.0, summary.periodDelta ?: 0.0, 0.01)
        assertNotNull(summary.bmi)
        assertEquals(1, summary.daysSinceLastLog)
        // EMA trails above the latest drop
        assertTrue(summary.points.last().emaValue > 73.0)
    }

    @Test
    fun pulseCoachEngine_generatesLoadSuggestionsAndReportAndAnswers() {
        val logs = listOf(
            WorkoutLog(
                userId = "u1",
                dateKey = "2026-11-24",
                dayKey = DayKey.TUE,
                focusTitle = "Push",
                completed = true,
                entries = listOf(
                    WorkoutLogEntry(
                        exerciseId = "bench",
                        name = "Bench Press",
                        muscleGroup = MuscleGroup.DADA,
                        usesWeight = true,
                        sets = listOf(
                            WorkoutSetLog(1, 70.0, 10, completed = true),
                            WorkoutSetLog(2, 70.0, 10, completed = true)
                        )
                    )
                )
            ),
            WorkoutLog(
                userId = "u1",
                dateKey = "2026-11-28",
                dayKey = DayKey.SAT,
                focusTitle = "Upper",
                completed = true,
                entries = listOf(
                    WorkoutLogEntry(
                        exerciseId = "bench",
                        name = "Bench Press",
                        muscleGroup = MuscleGroup.DADA,
                        usesWeight = true,
                        sets = listOf(
                            WorkoutSetLog(1, 75.0, 10, completed = true),
                            WorkoutSetLog(2, 75.0, 10, completed = true)
                        )
                    )
                )
            )
        )

        val suggestion = PulseCoachEngine.suggestLoadForExercise(
            exerciseName = "Bench Press",
            targetRepsSpec = "8-10",
            equipment = "Barbell",
            usesWeight = true,
            priorLogs = logs,
            todayDateKey = "2026-11-30",
            personality = MascotPersonality.COACH
        )
        assertNotNull(suggestion)
        assertEquals(LoadSuggestionAction.INCREASE_WEIGHT, suggestion!!.action)
        assertEquals(77.5, suggestion.suggestedWeightKg, 0.01)

        val report = PulseCoachEngine.evaluateReport(
            logs = logs,
            bodyMetrics = listOf(BodyMetricEntry(userId = "u1", dateKey = "2026-11-29", weightKg = 72.0)),
            bodyProfile = BodyTrainingProfile(heightCm = 175.0, weightKg = 72.0, weeklyFrequency = 4),
            todayDateKey = "2026-11-30",
            personality = MascotPersonality.PARTNER
        )
        assertTrue(report.momentumScore > 0)
        assertEquals("Bench Press", report.topProgressLift)

        PulseCoachQuickPrompt.entries.forEach { prompt ->
            val ans = PulseCoachEngine.answerQuickPrompt(
                prompt = prompt,
                report = report,
                logs = logs,
                bodyMetrics = emptyList(),
                bodyProfile = BodyTrainingProfile(),
                todayDateKey = "2026-11-30",
                lang = AppLanguage.ID
            )
            assertTrue(ans.headline.isNotBlank())
            assertTrue(ans.bullets.isNotEmpty())
        }
    }

    @Test
    fun backupCodecAndLocalCache_preserveBodyMetricsAndBarbellPrefs() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val cacheStore = LocalGymCacheStore(context)
        val metric = BodyMetricEntry(
            userId = "u_local",
            dateKey = "2026-11-29",
            weightKg = 71.8,
            waistCm = 79.5,
            note = "Pagi hari"
        )
        cacheStore.saveSnapshot(
            "u_local",
            GymCachedSnapshot(
                userInitialized = true,
                bodyMetrics = listOf(metric)
            )
        )
        val loaded = cacheStore.loadSnapshot("u_local")
        assertNotNull(loaded)
        assertEquals(1, loaded!!.bodyMetrics.size)
        assertEquals(71.8, loaded.bodyMetrics.first().weightKg, 0.01)

        val payload = VeloliftBackupPayload(
            exportedAtMs = 1_700_000_000_000L,
            profile = UserProfile(userId = "u_local", displayName = "Test", email = "t@example.com"),
            preferences = AppPreferences(
                barbellPrefs = BarbellToolPreferences(
                    barWeightKg = 15.0,
                    enabledPlatesKg = setOf(20.0, 10.0, 5.0)
                )
            ),
            schedules = emptyMap(),
            bodyMetrics = listOf(metric)
        )
        val encoded = VeloliftBackupCodec.encodeBackup(payload)
        val decoded = VeloliftBackupCodec.decodeBackup(encoded, targetUid = "u_local")
        assertEquals(15.0, decoded.preferences!!.barbellPrefs.barWeightKg, 0.01)
        assertEquals(setOf(20.0, 10.0, 5.0), decoded.preferences.barbellPrefs.enabledPlatesKg)
        assertEquals(1, decoded.bodyMetrics.size)
        assertEquals("Pagi hari", decoded.bodyMetrics.first().note)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun barbellPlateSheet_appliesCalculatedLoad() {
        var appliedWeight = 0.0
        var appliedReps = 0

        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.AMOLED_STEALTH,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true)
                )
            ) {
                BarbellPlateAndOneRmSheet(
                    exerciseName = "Bench Press",
                    initialWeightKg = 80.0,
                    initialReps = 8,
                    barbellPrefs = BarbellToolPreferences(),
                    onUpdatePrefs = {},
                    onApplyToSet = { w, r ->
                        appliedWeight = w
                        appliedReps = r
                    },
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithTag("barbell_plate_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("plate_calc_apply_btn").performClick()
        assertEquals(80.0, appliedWeight, 0.01)
        assertEquals(8, appliedReps)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun pulseCoachCard_expandsQuickAskAnswerPanel() {
        val report = PulseCoachEngine.evaluateReport(
            logs = emptyList(),
            bodyMetrics = emptyList(),
            bodyProfile = BodyTrainingProfile(),
            todayDateKey = "2026-11-30"
        )

        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.AMOLED_STEALTH,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true)
                )
            ) {
                PulseCoachCard(
                    report = report,
                    lang = AppLanguage.ID,
                    onAskPrompt = { prompt ->
                        PulseCoachEngine.answerQuickPrompt(
                            prompt = prompt,
                            report = report,
                            logs = emptyList(),
                            bodyMetrics = emptyList(),
                            bodyProfile = BodyTrainingProfile(),
                            todayDateKey = "2026-11-30",
                            lang = AppLanguage.ID
                        )
                    }
                )
            }
        }

        composeRule.onNodeWithTag("coach_prompt_progress_30d").performClick()
        composeRule.onNodeWithTag("coach_answer_panel").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun statsBodyTracker_savesNewBodyMetricEntry() {
        composeRule.setContent {
            var bodyMetrics by remember {
                mutableStateOf(
                    listOf(BodyMetricEntry(userId = "local", dateKey = "2026-11-25", weightKg = 74.0))
                )
            }
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.AMOLED_STEALTH,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true)
                )
            ) {
                CompositionLocalProvider(LocalTabActive provides true) {
                    StatsScreen(
                        state = IronPulseUiState(
                            todayDateKey = "2026-11-30",
                            bodyMetrics = bodyMetrics
                        ),
                        contentPadding = PaddingValues(0.dp),
                        requestedMode = StatsViewMode.BODY_METRICS,
                        onSaveBodyMetric = { entry ->
                            bodyMetrics = BodyMetricsEvaluator.sortedDescending(
                                bodyMetrics.filterNot { it.dateKey == entry.dateKey } + entry
                            )
                        }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("stats_body_metrics_content").assertIsDisplayed()
        composeRule.onNodeWithTag("body_metrics_add_btn").performClick()
        composeRule.onNodeWithTag("body_metric_weight_input").performTextReplacement("72.5")
        composeRule.onNodeWithTag("body_metric_save_btn").performClick()
        composeRule.onNodeWithTag("body_metric_entry_2026-11-30").assertIsDisplayed()
    }
}
