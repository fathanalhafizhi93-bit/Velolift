package com.fathan.ironpulse

import com.fathan.ironpulse.data.PulseBioState
import com.fathan.ironpulse.data.PulseMindEngine
import com.fathan.ironpulse.data.PulseSituation
import com.fathan.ironpulse.model.AnalyticsPeriod
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.BondStage
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.DayTimePhase
import com.fathan.ironpulse.model.ExerciseTrackingMode
import com.fathan.ironpulse.model.MascotExpression
import com.fathan.ironpulse.model.MascotPersonality
import com.fathan.ironpulse.model.MuscleGroup
import com.fathan.ironpulse.model.MuscleRegion
import com.fathan.ironpulse.model.WorkoutAnalyticsEvaluator
import com.fathan.ironpulse.model.WorkoutLog
import com.fathan.ironpulse.model.WorkoutLogEntry
import com.fathan.ironpulse.model.WorkoutSetLog
import com.fathan.ironpulse.ui.viewmodel.AppTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutAnalyticsAndPulseMindTest {

    private fun sampleLogs(): List<WorkoutLog> = listOf(
        WorkoutLog(
            userId = "u1",
            dateKey = "2026-11-01",
            dayKey = DayKey.SUN,
            focusTitle = "Push Power",
            completed = true,
            activeDurationSeconds = 2400,
            entries = listOf(
                WorkoutLogEntry(
                    exerciseId = "bench",
                    name = "Bench Press",
                    muscleGroup = MuscleGroup.DADA,
                    usesWeight = true,
                    sets = listOf(
                        WorkoutSetLog(1, 60.0, 10, completed = true),
                        WorkoutSetLog(2, 65.0, 8, completed = true)
                    )
                ),
                WorkoutLogEntry(
                    exerciseId = "ohp",
                    name = "Overhead Press",
                    muscleGroup = MuscleGroup.BAHU,
                    usesWeight = true,
                    sets = listOf(
                        WorkoutSetLog(1, 40.0, 8, completed = true)
                    )
                )
            )
        ),
        WorkoutLog(
            userId = "u1",
            dateKey = "2026-11-28",
            dayKey = DayKey.SAT,
            focusTitle = "Upper Strength",
            completed = true,
            activeDurationSeconds = 2700,
            entries = listOf(
                WorkoutLogEntry(
                    exerciseId = "bench",
                    name = "Bench Press",
                    muscleGroup = MuscleGroup.DADA,
                    usesWeight = true,
                    sets = listOf(
                        WorkoutSetLog(1, 70.0, 8, completed = true),
                        WorkoutSetLog(2, 75.0, 6, completed = true)
                    )
                ),
                WorkoutLogEntry(
                    exerciseId = "row",
                    name = "Barbell Row",
                    muscleGroup = MuscleGroup.PUNGGUNG,
                    usesWeight = true,
                    sets = listOf(
                        WorkoutSetLog(1, 60.0, 10, completed = true)
                    )
                ),
                WorkoutLogEntry(
                    exerciseId = "plank",
                    name = "Plank Hold",
                    muscleGroup = MuscleGroup.CORE,
                    trackingMode = ExerciseTrackingMode.TIMER,
                    usesWeight = false,
                    sets = listOf(
                        WorkoutSetLog(1, 0.0, 1, durationSeconds = 75, completed = true)
                    )
                )
            )
        )
    )

    @Test
    fun analyticsEvaluator_computes1RmAndPersonalRecordsAccurately() {
        assertEquals(100.0, WorkoutAnalyticsEvaluator.estimateOneRepMaxKg(100.0, 1), 0.01)
        assertEquals(106.67, WorkoutAnalyticsEvaluator.estimateOneRepMaxKg(80.0, 10), 0.1)
        assertEquals(0.0, WorkoutAnalyticsEvaluator.estimateOneRepMaxKg(0.0, 12), 0.01)

        val records = WorkoutAnalyticsEvaluator.computePersonalRecords(
            logs = sampleLogs(),
            referenceDateKey = "2026-11-30"
        )
        val benchPr = records.first { it.exerciseKey == "bench press" }
        assertEquals(75.0, benchPr.bestWeightKg, 0.01)
        assertEquals(6, benchPr.bestWeightReps)
        assertEquals("2026-11-28", benchPr.bestWeightDateKey)
        assertTrue(benchPr.isRecentPr)
        assertEquals(2, benchPr.sessionCount)

        val plankPr = records.first { it.exerciseKey == "plank hold" }
        assertEquals(75, plankPr.bestDurationSeconds)
        assertTrue(plankPr.isRecentPr)
    }

    @Test
    fun analyticsEvaluator_detectsLivePrOnlyAfterPriorBaseline() {
        val baselineOnly = WorkoutAnalyticsEvaluator.detectNewPrsInSet(
            exerciseName = "Bench Press",
            completedSet = WorkoutSetLog(1, 60.0, 8, completed = true),
            trackingMode = ExerciseTrackingMode.REPS,
            usesWeight = true,
            priorLogs = emptyList(),
            todayEntriesBeforeSet = emptyList(),
            todayDateKey = "2026-11-30"
        )
        assertNull(baselineOnly)

        val beatenPr = WorkoutAnalyticsEvaluator.detectNewPrsInSet(
            exerciseName = "Bench Press",
            completedSet = WorkoutSetLog(1, 80.0, 5, completed = true),
            trackingMode = ExerciseTrackingMode.REPS,
            usesWeight = true,
            priorLogs = sampleLogs(),
            todayEntriesBeforeSet = emptyList(),
            todayDateKey = "2026-11-30"
        )
        assertNotNull(beatenPr)
        assertTrue(beatenPr!!.isWeightPr)
        assertTrue(beatenPr.isOneRmPr)
        assertEquals(80.0, beatenPr.newWeightKg, 0.01)
    }

    @Test
    fun analyticsEvaluator_buildsVolumeTrendAndMuscleAnalytics() {
        val logs = sampleLogs()
        val trend30 = WorkoutAnalyticsEvaluator.buildVolumeTrend(
            logs = logs,
            period = AnalyticsPeriod.DAYS_30,
            todayDateKey = "2026-11-30"
        )
        assertEquals(2, trend30.totalSessions)
        assertTrue(trend30.totalVolumeKg > 2000.0)

        val trend7 = WorkoutAnalyticsEvaluator.buildVolumeTrend(
            logs = logs,
            period = AnalyticsPeriod.DAYS_7,
            todayDateKey = "2026-11-30"
        )
        assertEquals(1, trend7.totalSessions)

        val muscle = WorkoutAnalyticsEvaluator.computeMuscleAnalytics(
            logs = logs,
            period = AnalyticsPeriod.ALL_TIME,
            todayDateKey = "2026-11-30"
        )
        assertEquals(MuscleGroup.DADA, muscle.dominantMuscle)
        assertTrue(muscle.pushSets > muscle.pullSets)
        assertTrue(muscle.upperSets > muscle.lowerSets)
        assertEquals(0, muscle.lowerSets)
        assertNotNull(muscle.undertrainedMuscle)
        assertTrue((muscle.regionHeat[MuscleRegion.MID_CHEST] ?: 0f) > 0.5f)
        assertEquals(0f, muscle.regionHeat[MuscleRegion.QUADS] ?: 0f, 0.001f)
    }

    private fun baseSituation(
        tab: AppTab = AppTab.TODAY,
        subViewTag: String? = null,
        isPetting: Boolean = false,
        tapBurstCount: Int = 1,
        nowMs: Long = 100_000L
    ): PulseSituation = PulseSituation(
        lang = AppLanguage.ID,
        personality = MascotPersonality.PARTNER,
        timePhase = DayTimePhase.MORNING,
        userName = "Raka",
        activeTab = tab,
        todayDayKey = DayKey.MON,
        todaySchedule = null,
        completedSets = 2,
        totalSets = 6,
        workoutHistory = sampleLogs(),
        weeklyStreak = 2,
        restRemainingSec = 0,
        runningExerciseName = null,
        isPetting = isPetting,
        tapBurstCount = tapBurstCount,
        nowMs = nowMs,
        subViewTag = subViewTag
    )

    @Test
    fun pulseMind_startsGuardedAndGrowsBondProgressively() {
        val freshBio = PulseBioState()
        assertEquals(BondStage.STRANGER, freshBio.bondStage)

        val earlyPet = PulseMindEngine.evaluateInteraction(
            prevBio = freshBio,
            situation = baseSituation(isPetting = true, tapBurstCount = 1, nowMs = 100_000L)
        )
        assertEquals(MascotExpression.GUARDED, earlyPet.line.expression)

        // Completing sets gradually builds trust into PARTNER/BONDED
        var bio = freshBio
        repeat(45) {
            bio = PulseMindEngine.recordSetCompleted(bio, "2026-11-30", isNewPr = false)
        }
        assertEquals(BondStage.BONDED, bio.bondStage)
    }

    @Test
    fun pulseMind_rapidPokesEscalateToAnnoyedGrumpyAndSulking() {
        var bio = PulseBioState(bond = 0.65f, lastInteractionMs = 10_000L)

        // Burst 1: Annoyed
        val d1 = PulseMindEngine.evaluateInteraction(
            prevBio = bio,
            situation = baseSituation(tapBurstCount = 4, nowMs = 11_000L)
        )
        assertEquals(MascotExpression.ANNOYED, d1.line.expression)
        bio = d1.nextBioState

        // Burst 2 quickly: Grumpy (tapBurstCount = 5)
        val d2 = PulseMindEngine.evaluateInteraction(
            prevBio = bio,
            situation = baseSituation(tapBurstCount = 5, nowMs = 11_400L)
        )
        assertEquals(MascotExpression.GRUMPY, d2.line.expression)
        bio = d2.nextBioState

        // Burst 3 quickly: Sulking (tapBurstCount = 8)
        val d3 = PulseMindEngine.evaluateInteraction(
            prevBio = bio,
            situation = baseSituation(tapBurstCount = 8, nowMs = 11_800L)
        )
        assertEquals(MascotExpression.SULKING, d3.line.expression)
        assertTrue(d3.nextBioState.isSulking(12_000L))

        // Casual poke during sulking remains sulking
        val d4 = PulseMindEngine.evaluateInteraction(
            prevBio = d3.nextBioState,
            situation = baseSituation(tapBurstCount = 1, nowMs = 12_500L)
        )
        assertEquals(MascotExpression.SULKING, d4.line.expression)
        assertFalse(d4.nextBioState.isSulking(25_000L))
    }

    @Test
    fun pulseMind_reactsToHistoryAnalyticsSubViewsAndPrBreakthrough() {
        val logs = sampleLogs()
        val records = WorkoutAnalyticsEvaluator.computePersonalRecords(logs, "2026-11-30")
        val muscle = WorkoutAnalyticsEvaluator.computeMuscleAnalytics(logs, AnalyticsPeriod.DAYS_30, "2026-11-30")
        val partnerBio = PulseBioState(bond = 0.68f, lastInteractionMs = 1_000L)

        val chartsRemark = PulseMindEngine.evaluateTabContext(
            prevBio = partnerBio,
            situation = baseSituation(tab = AppTab.HISTORY, subViewTag = "charts_pr", nowMs = 40_000L)
                .copy(topPr = records.firstOrNull())
        )
        assertTrue(
            chartsRemark.line.subline.contains("Bench Press") ||
                chartsRemark.line.headline.contains("PR", ignoreCase = true)
        )

        val muscleRemark = PulseMindEngine.evaluateTabContext(
            prevBio = partnerBio,
            situation = baseSituation(tab = AppTab.HISTORY, subViewTag = "muscle_analytics", nowMs = 80_000L)
                .copy(
                    dominantMuscle = muscle.dominantMuscle,
                    undertrainedMuscle = muscle.undertrainedMuscle
                )
        )
        assertTrue(
            muscleRemark.line.headline.isNotBlank() &&
                muscleRemark.line.subline.isNotBlank()
        )

        val prAch = WorkoutAnalyticsEvaluator.detectNewPrsInSet(
            exerciseName = "Bench Press",
            completedSet = WorkoutSetLog(1, 82.5, 5, completed = true),
            trackingMode = ExerciseTrackingMode.REPS,
            usesWeight = true,
            priorLogs = logs,
            todayEntriesBeforeSet = emptyList(),
            todayDateKey = "2026-11-30"
        )
        val prDecision = PulseMindEngine.evaluateInteraction(
            prevBio = partnerBio,
            situation = baseSituation(nowMs = 95_000L).copy(justAchievedPr = prAch)
        )
        assertEquals(MascotExpression.IMPRESSED, prDecision.line.expression)
    }
}
