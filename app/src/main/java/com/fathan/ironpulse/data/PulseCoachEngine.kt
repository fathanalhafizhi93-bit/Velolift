package com.fathan.ironpulse.data

import com.fathan.ironpulse.model.AnalyticsPeriod
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.BodyMetricEntry
import com.fathan.ironpulse.model.BodyMetricsEvaluator
import com.fathan.ironpulse.model.BodyTrainingProfile
import com.fathan.ironpulse.model.ExerciseTrackingMode
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.LoadSuggestionAction
import com.fathan.ironpulse.model.MascotPersonality
import com.fathan.ironpulse.model.PulseCoachAnswer
import com.fathan.ironpulse.model.PulseCoachQuickPrompt
import com.fathan.ironpulse.model.PulseCoachReport
import com.fathan.ironpulse.model.PulseLoadSuggestion
import com.fathan.ironpulse.model.WorkoutAnalyticsEvaluator
import com.fathan.ironpulse.model.WorkoutLog
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Lightweight 100% on-device coaching engine (<2ms, zero network/AI SDK overhead).
 * Analyzes WorkoutLogs, PR trajectories, MuscleAnalytics balance, and BodyMetrics
 * to generate progressive-overload cues and structured coaching insights.
 */
object PulseCoachEngine {

    private val dateParser = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
    }

    fun suggestLoadForExercise(
        exerciseName: String,
        targetRepsSpec: String,
        equipment: String,
        usesWeight: Boolean,
        priorLogs: List<WorkoutLog>,
        todayDateKey: String = GymModelHelpers.formatLocalDateKey(),
        personality: MascotPersonality = MascotPersonality.PARTNER
    ): PulseLoadSuggestion? {
        if (!usesWeight) return null
        val targetKey = WorkoutAnalyticsEvaluator.normalizeExerciseKey(exerciseName)
        if (targetKey.isBlank()) return null

        val (targetMinReps, targetMaxReps) = parseRepRange(targetRepsSpec)
        val pastSessions = priorLogs
            .filter { it.dateKey < todayDateKey }
            .sortedByDescending { it.dateKey }
            .mapNotNull { log ->
                val doneSets = log.entries
                    .filter {
                        WorkoutAnalyticsEvaluator.normalizeExerciseKey(it.name) == targetKey &&
                            it.usesWeight &&
                            it.trackingMode == ExerciseTrackingMode.REPS
                    }
                    .flatMap { it.sets }
                    .filter { it.completed && it.weightKg > 0.0 && it.reps > 0 }
                if (doneSets.isEmpty()) null else log.dateKey to doneSets
            }

        if (pastSessions.isEmpty()) return null

        val (latestDateKey, latestSets) = pastSessions.first()
        val prevTopWeight = latestSets.maxOf { it.weightKg }
        val topWeightSets = latestSets.filter { abs(it.weightKg - prevTopWeight) < 0.05 }
        val prevAvgReps = topWeightSets.map { it.reps }.average().roundToInt().coerceAtLeast(1)
        val minRepsAtTopWeight = topWeightSets.minOf { it.reps }
        val daysGap = daysBetween(latestDateKey, todayDateKey)

        val recent3Best1Rm = pastSessions.take(3).map { (_, sets) ->
            sets.maxOf { WorkoutAnalyticsEvaluator.estimateOneRepMaxKg(it.weightKg, it.reps) }
        }
        val isStalled = recent3Best1Rm.size >= 3 &&
            (recent3Best1Rm.max() - recent3Best1Rm.min()) <= 0.5

        val stepKg = resolveMicroIncrementKg(equipment, prevTopWeight)
        val isCoach = personality == MascotPersonality.COACH

        return when {
            daysGap != null && daysGap >= 14 -> {
                val deloadWeight = roundToStep(prevTopWeight * 0.875, stepKg).coerceAtLeast(2.5)
                PulseLoadSuggestion(
                    exerciseKey = targetKey,
                    action = LoadSuggestionAction.DELOAD,
                    suggestedWeightKg = deloadWeight,
                    suggestedReps = targetMinReps,
                    previousWeightKg = prevTopWeight,
                    previousReps = prevAvgReps,
                    headlineId = "Deload Aman (${GymModelHelpers.formatWeight(deloadWeight)} kg)",
                    headlineEn = "Safe Ramp-Up (${GymModelHelpers.formatWeight(deloadWeight)} kg)",
                    reasonId = if (isCoach) {
                        "Jeda $daysGap hari terdeteksi. Mulai ~88% agar sendi dan teknik kembali tajam."
                    } else {
                        "Sudah jeda $daysGap hari—mulai di ${GymModelHelpers.formatWeight(deloadWeight)} kg biar badan panas tanpa kaget."
                    },
                    reasonEn = if (isCoach) {
                        "$daysGap-day layoff detected. Re-enter at ~88% to lock in clean technique."
                    } else {
                        "After $daysGap days off, easing in at ${GymModelHelpers.formatWeight(deloadWeight)} kg keeps joints happy."
                    },
                    sessionsAnalyzed = pastSessions.size
                )
            }

            minRepsAtTopWeight >= targetMaxReps && latestSets.size >= 2 -> {
                val nextWeight = roundToStep(prevTopWeight + stepKg, stepKg)
                PulseLoadSuggestion(
                    exerciseKey = targetKey,
                    action = LoadSuggestionAction.INCREASE_WEIGHT,
                    suggestedWeightKg = nextWeight,
                    suggestedReps = targetMinReps,
                    previousWeightKg = prevTopWeight,
                    previousReps = prevAvgReps,
                    headlineId = "Naikkan +${GymModelHelpers.formatWeight(stepKg)} kg -> ${GymModelHelpers.formatWeight(nextWeight)} kg",
                    headlineEn = "Add +${GymModelHelpers.formatWeight(stepKg)} kg -> ${GymModelHelpers.formatWeight(nextWeight)} kg",
                    reasonId = if (isCoach) {
                        "Target $targetMaxReps rep sudah dikuasai di sesi lalu. Naik ke ${GymModelHelpers.formatWeight(nextWeight)} kg × $targetMinReps."
                    } else {
                        "Keren! Sesi lalu kamu tembus $targetMaxReps rep di ${GymModelHelpers.formatWeight(prevTopWeight)} kg—waktunya naik ke ${GymModelHelpers.formatWeight(nextWeight)} kg."
                    },
                    reasonEn = if (isCoach) {
                        "You hit $targetMaxReps reps cleanly last session. Move to ${GymModelHelpers.formatWeight(nextWeight)} kg × $targetMinReps."
                    } else {
                        "Nice work hitting $targetMaxReps reps last time! Ready for ${GymModelHelpers.formatWeight(nextWeight)} kg × $targetMinReps."
                    },
                    sessionsAnalyzed = pastSessions.size
                )
            }

            isStalled -> {
                val pushReps = (prevAvgReps + 1).coerceAtMost(targetMaxReps + 2)
                PulseLoadSuggestion(
                    exerciseKey = targetKey,
                    action = LoadSuggestionAction.ADD_REPS,
                    suggestedWeightKg = prevTopWeight,
                    suggestedReps = pushReps,
                    previousWeightKg = prevTopWeight,
                    previousReps = prevAvgReps,
                    headlineId = "Pecah Stagnasi: $pushReps Rep @ ${GymModelHelpers.formatWeight(prevTopWeight)} kg",
                    headlineEn = "Break Plateau: $pushReps Reps @ ${GymModelHelpers.formatWeight(prevTopWeight)} kg",
                    reasonId = if (isCoach) {
                        "3 sesi terakhir stagnan di angka sama. Paksa +1 rep atau perlambat eksentrik 3 detik."
                    } else {
                        "Angkatan masih sama 3 sesi terakhir. Yuk kejar $pushReps rep di ${GymModelHelpers.formatWeight(prevTopWeight)} kg!"
                    },
                    reasonEn = if (isCoach) {
                        "Flat output for 3 sessions. Push +1 rep or use a strict 3-second eccentric today."
                    } else {
                        "Numbers stayed flat across 3 sessions—aim for $pushReps reps at ${GymModelHelpers.formatWeight(prevTopWeight)} kg today!"
                    },
                    sessionsAnalyzed = pastSessions.size
                )
            }

            prevAvgReps < targetMaxReps -> {
                val targetRepsNext = (prevAvgReps + 1).coerceAtMost(targetMaxReps)
                PulseLoadSuggestion(
                    exerciseKey = targetKey,
                    action = LoadSuggestionAction.ADD_REPS,
                    suggestedWeightKg = prevTopWeight,
                    suggestedReps = targetRepsNext,
                    previousWeightKg = prevTopWeight,
                    previousReps = prevAvgReps,
                    headlineId = "Target $targetRepsNext Rep @ ${GymModelHelpers.formatWeight(prevTopWeight)} kg",
                    headlineEn = "Aim $targetRepsNext Reps @ ${GymModelHelpers.formatWeight(prevTopWeight)} kg",
                    reasonId = if (isCoach) {
                        "Pertahankan ${GymModelHelpers.formatWeight(prevTopWeight)} kg dan tambah +1 rep bersih sebelum naik beban."
                    } else {
                        "Pertahankan ${GymModelHelpers.formatWeight(prevTopWeight)} kg dan tambah 1 repetisi lagi biar makin solid."
                    },
                    reasonEn = if (isCoach) {
                        "Hold ${GymModelHelpers.formatWeight(prevTopWeight)} kg and earn +1 clean rep before adding plates."
                    } else {
                        "Keep ${GymModelHelpers.formatWeight(prevTopWeight)} kg and push for 1 extra rep today."
                    },
                    sessionsAnalyzed = pastSessions.size
                )
            }

            else -> {
                PulseLoadSuggestion(
                    exerciseKey = targetKey,
                    action = LoadSuggestionAction.HOLD,
                    suggestedWeightKg = prevTopWeight,
                    suggestedReps = prevAvgReps,
                    previousWeightKg = prevTopWeight,
                    previousReps = prevAvgReps,
                    headlineId = "Kunci Konsistensi ${GymModelHelpers.formatWeight(prevTopWeight)} kg × $prevAvgReps",
                    headlineEn = "Lock In ${GymModelHelpers.formatWeight(prevTopWeight)} kg × $prevAvgReps",
                    reasonId = "Ulangi target terbaik sesi terakhir dengan tempo terkontrol.",
                    reasonEn = "Match your last session's top output with crisp control.",
                    sessionsAnalyzed = pastSessions.size
                )
            }
        }
    }

    fun evaluateReport(
        logs: List<WorkoutLog>,
        bodyMetrics: List<BodyMetricEntry>,
        bodyProfile: BodyTrainingProfile,
        todayDateKey: String = GymModelHelpers.formatLocalDateKey(),
        personality: MascotPersonality = MascotPersonality.PARTNER
    ): PulseCoachReport {
        val completedLogs30 = WorkoutAnalyticsEvaluator.buildVolumeTrend(
            logs = logs,
            period = AnalyticsPeriod.DAYS_30,
            todayDateKey = todayDateKey
        )
        val muscle30 = WorkoutAnalyticsEvaluator.computeMuscleAnalytics(
            logs = logs,
            period = AnalyticsPeriod.DAYS_30,
            todayDateKey = todayDateKey
        )
        val prs = WorkoutAnalyticsEvaluator.computePersonalRecords(logs, todayDateKey)
        val streak = GymModelHelpers.computeWeeklyStreak(logs)
        val expectedSessions30 = (bodyProfile.weeklyFrequency.coerceIn(2, 6) * 4.2).coerceAtLeast(8.0)
        val adherenceScore = ((completedLogs30.totalSessions / expectedSessions30) * 58.0).coerceIn(0.0, 58.0)
        val streakScore = (streak * 7).coerceIn(0, 22)
        val volumeBonus = when {
            (completedLogs30.deltaPercent ?: 0.0) >= 5.0 -> 20
            completedLogs30.totalSessions >= 3 -> 12
            completedLogs30.totalSessions >= 1 -> 6
            else -> 0
        }
        val momentumScore = (adherenceScore.roundToInt() + streakScore + volumeBonus).coerceIn(0, 100)

        val (momLabelId, momLabelEn) = when {
            completedLogs30.totalSessions == 0 -> "Belum Aktif" to "No Sessions Yet"
            momentumScore >= 82 -> "On Fire" to "Peak Momentum"
            momentumScore >= 60 -> "Konsisten" to "Steady Climb"
            momentumScore >= 35 -> "Membangun Ritme" to "Building Rhythm"
            else -> "Baru Mulai" to "Warming Up"
        }

        // Top lift gain & plateau detection over exercise history
        var bestLiftName: String? = null
        var bestLiftGainPct: Double? = null
        val plateaus = mutableListOf<String>()
        val options = WorkoutAnalyticsEvaluator.listExerciseOptions(logs)
        for (opt in options) {
            if (!opt.usesWeight || opt.trackingMode != ExerciseTrackingMode.REPS || opt.sessionCount < 2) continue
            val pts = WorkoutAnalyticsEvaluator.buildExerciseProgress(
                logs = logs,
                exerciseKey = opt.exerciseKey,
                period = AnalyticsPeriod.DAYS_90,
                todayDateKey = todayDateKey
            ).filter { it.est1RmKg > 0.0 }
            if (pts.size >= 2) {
                val first = pts.first().est1RmKg
                val last = pts.last().est1RmKg
                if (first > 0.0) {
                    val pct = ((last - first) / first) * 100.0
                    if (pct > 1.0 && (bestLiftGainPct == null || pct > bestLiftGainPct)) {
                        bestLiftGainPct = (pct * 10.0).roundToInt() / 10.0
                        bestLiftName = opt.name
                    }
                }
            }
            if (pts.size >= 3) {
                val tail3 = pts.takeLast(3).map { it.est1RmKg }
                if ((tail3.max() - tail3.min()) <= 0.5) {
                    plateaus += opt.name
                }
            }
        }

        val pushPullRatio = if (muscle30.pullSets > 0) {
            ((muscle30.pushSets.toFloat() / muscle30.pullSets.toFloat()) * 100f).roundToInt() / 100f
        } else if (muscle30.pushSets > 0) {
            9.99f
        } else null

        val bodySummary = BodyMetricsEvaluator.evaluateSummary(
            entries = bodyMetrics,
            kind = com.fathan.ironpulse.model.BodyMetricKind.WEIGHT,
            period = AnalyticsPeriod.DAYS_30,
            profileHeightCm = bodyProfile.safeHeightCm,
            todayDateKey = todayDateKey
        )
        val latestWeight = bodySummary.latestEntry?.weightKg
            ?: bodyProfile.safeWeightKg.takeIf { bodyProfile.isConfigured }
        val topCompound1Rm = prs
            .filter { it.usesWeight && it.bestEst1RmKg > 0.0 }
            .maxOfOrNull { it.bestEst1RmKg }
        val strengthRatio = if (latestWeight != null && latestWeight > 0.0 && topCompound1Rm != null) {
            ((topCompound1Rm / latestWeight) * 100.0).roundToInt() / 100.0
        } else null

        val isCoach = personality == MascotPersonality.COACH
        val (headId, headEn, detailId, detailEn) = when {
            completedLogs30.totalSessions == 0 -> Quad(
                if (isCoach) "Data Latihan Kosong" else "Siap Mulai Pelacakan",
                if (isCoach) "No Workout Data Yet" else "Ready to Track Progress",
                if (isCoach) {
                    "Selesaikan minimal 1–2 sesi di tab Latihan agar Pulse bisa menganalisis beban & progresmu."
                } else {
                    "Catat sesi pertamamu hari ini supaya Pulse bisa bantu kasih saran beban dan cek progres otomatis!"
                },
                if (isCoach) {
                    "Complete 1–2 logged sessions so Pulse can calculate your progression targets."
                } else {
                    "Log your first session today so Pulse can start personalizing your weights and trends!"
                }
            )
            plateaus.isNotEmpty() -> {
                val firstStall = plateaus.first()
                Quad(
                    "Deteksi Stagnasi: $firstStall",
                    "Plateau Alert: $firstStall",
                    if (isCoach) {
                        "Estimasi 1RM datar dalam 3 sesi terakhir. Kejar +1 repetisi atau terapkan reset ringan 10%."
                    } else {
                        "Angkatan $firstStall datar di 3 sesi terakhir—coba tambah 1 rep di set pertama hari ini."
                    },
                    if (isCoach) {
                        "Est. 1RM held flat across 3 sessions. Push +1 rep or run a crisp 10% reset."
                    } else {
                        "$firstStall held steady across 3 sessions—try adding 1 extra rep on your opening set!"
                    }
                )
            }
            pushPullRatio != null && pushPullRatio > 1.45f -> Quad(
                "Volume Push Lebih Tinggi",
                "Push Volume Leads Pull",
                "Rasio Push/Pull 30 hari di ${pushPullRatio}x. Tambahkan 2–3 set Row atau Face Pull untuk postur bahu seimbang.",
                "30-day Push/Pull ratio is ${pushPullRatio}x. Add 2–3 sets of Rows or Face Pulls for balanced shoulder health."
            )
            bestLiftName != null && bestLiftGainPct != null -> Quad(
                "$bestLiftName Naik +${WorkoutAnalyticsEvaluator.formatPercentOneDecimal(bestLiftGainPct)}",
                "$bestLiftName Up +${WorkoutAnalyticsEvaluator.formatPercentOneDecimal(bestLiftGainPct)}",
                if (isCoach) {
                    "Momentum 30 hari di $momentumScore/100 ($streak minggu beruntun). Pertahankan progres set kerja."
                } else {
                    "Skor momentum 30 harimu $momentumScore/100 dengan streak $streak minggu—pertahankan ritme bagus ini!"
                },
                if (isCoach) {
                    "30-day momentum sits at $momentumScore/100 ($streak-week streak). Keep executing."
                } else {
                    "Your 30-day momentum is $momentumScore/100 on a $streak-week streak—keep this rhythm rolling!"
                }
            )
            else -> Quad(
                "Momentum $momentumScore/100 · ${completedLogs30.totalSessions} Sesi",
                "Momentum $momentumScore/100 · ${completedLogs30.totalSessions} Sessions",
                "Rata-rata volume ${GymModelHelpers.formatWeight(completedLogs30.averageSessionVolumeKg)} kg per sesi dalam 30 hari terakhir.",
                "Averaging ${GymModelHelpers.formatWeight(completedLogs30.averageSessionVolumeKg)} kg volume per session over the last 30 days."
            )
        }

        return PulseCoachReport(
            momentumScore = momentumScore,
            momentumLabelId = momLabelId,
            momentumLabelEn = momLabelEn,
            sessionsLast30Days = completedLogs30.totalSessions,
            topProgressLift = bestLiftName,
            topProgressDeltaPct = bestLiftGainPct,
            plateauLifts = plateaus.take(3),
            pushPullRatio = pushPullRatio,
            strengthToBodyweightRatio = strengthRatio,
            bodyWeightTrendKg = bodySummary.periodDelta,
            primaryHeadlineId = headId,
            primaryHeadlineEn = headEn,
            primaryDetailId = detailId,
            primaryDetailEn = detailEn
        )
    }

    fun answerQuickPrompt(
        prompt: PulseCoachQuickPrompt,
        report: PulseCoachReport,
        logs: List<WorkoutLog>,
        bodyMetrics: List<BodyMetricEntry>,
        bodyProfile: BodyTrainingProfile,
        todayDateKey: String = GymModelHelpers.formatLocalDateKey(),
        lang: AppLanguage = AppLanguage.ID,
        personality: MascotPersonality = MascotPersonality.PARTNER
    ): PulseCoachAnswer {
        val vol30 = WorkoutAnalyticsEvaluator.buildVolumeTrend(logs, AnalyticsPeriod.DAYS_30, todayDateKey)
        val muscle30 = WorkoutAnalyticsEvaluator.computeMuscleAnalytics(logs, AnalyticsPeriod.DAYS_30, todayDateKey)
        val bodySummary = BodyMetricsEvaluator.evaluateSummary(
            entries = bodyMetrics,
            kind = com.fathan.ironpulse.model.BodyMetricKind.WEIGHT,
            period = AnalyticsPeriod.DAYS_30,
            profileHeightCm = bodyProfile.safeHeightCm,
            todayDateKey = todayDateKey
        )
        val isCoach = personality == MascotPersonality.COACH

        return when (prompt) {
            PulseCoachQuickPrompt.PROGRESS_30D -> {
                val deltaText = vol30.deltaPercent?.let { d ->
                    val sign = if (d >= 0) "+" else ""
                    "$sign${WorkoutAnalyticsEvaluator.formatPercentOneDecimal(d)}"
                } ?: lang.t("baseline awal", "initial baseline")
                val topGain = if (report.topProgressLift != null && report.topProgressDeltaPct != null) {
                    lang.t(
                        "${report.topProgressLift} memimpin progres dengan kenaikan +${WorkoutAnalyticsEvaluator.formatPercentOneDecimal(report.topProgressDeltaPct)} est. 1RM.",
                        "${report.topProgressLift} leads gains with +${WorkoutAnalyticsEvaluator.formatPercentOneDecimal(report.topProgressDeltaPct)} est. 1RM."
                    )
                } else {
                    lang.t(
                        "Catat gerakan yang sama minimal 2 kali untuk melihat kurva kenaikan 1RM.",
                        "Log the same lift at least twice to unlock its 1RM growth curve."
                    )
                }
                PulseCoachAnswer(
                    prompt = prompt,
                    headline = lang.t(
                        "Ringkasan 30 Hari · Skor ${report.momentumScore}/100",
                        "30-Day Summary · Score ${report.momentumScore}/100"
                    ),
                    summary = lang.t(
                        "Kamu menyelesaikan ${vol30.totalSessions} sesi dengan total volume ${GymModelHelpers.formatWeight(vol30.totalVolumeKg)} kg ($deltaText dibanding periode sebelumnya).",
                        "You completed ${vol30.totalSessions} sessions totaling ${GymModelHelpers.formatWeight(vol30.totalVolumeKg)} kg ($deltaText vs prior period)."
                    ),
                    bullets = listOf(
                        lang.t("Rata-rata volume per sesi: ${GymModelHelpers.formatWeight(vol30.averageSessionVolumeKg)} kg", "Avg session volume: ${GymModelHelpers.formatWeight(vol30.averageSessionVolumeKg)} kg"),
                        topGain,
                        lang.t("Target mingguanmu: ${bodyProfile.weeklyFrequency} hari/minggu.", "Your weekly target: ${bodyProfile.weeklyFrequency} days/week.")
                    ),
                    actionTip = if (isCoach) {
                        lang.t("Pertahankan konsistensi 2+ sesi per minggu tanpa melewatkan set kerja utama.", "Keep hitting 2+ sessions weekly without skipping working sets.")
                    } else {
                        lang.t("Pertahankan ritmemu! Setiap set yang selesai hari ini langsung menaikkan skor minggu ini.", "Keep your rhythm going! Every completed set builds this week's momentum.")
                    }
                )
            }

            PulseCoachQuickPrompt.WEEKLY_LOAD_ADVICE -> {
                val options = WorkoutAnalyticsEvaluator.listExerciseOptions(logs)
                    .filter { it.usesWeight && it.trackingMode == ExerciseTrackingMode.REPS }
                    .take(3)
                val bullets = options.mapNotNull { opt ->
                    val sug = suggestLoadForExercise(
                        exerciseName = opt.name,
                        targetRepsSpec = bodyProfile.goal.compoundReps,
                        equipment = "Barbell",
                        usesWeight = true,
                        priorLogs = logs,
                        todayDateKey = todayDateKey,
                        personality = personality
                    )
                    sug?.let { "${opt.name}: ${it.headline(lang)}" }
                }.ifEmpty {
                    listOf(
                        lang.t(
                            "Belum ada riwayat set beban untuk dihitung—gunakan Kalkulator Pelat & 1RM di layar Latihan.",
                            "No weighted sets logged yet—use the Barbell & 1RM calculator inside Workout."
                        )
                    )
                }
                PulseCoachAnswer(
                    prompt = prompt,
                    headline = lang.t("Saran Beban Minggu Ini", "This Week's Load Targets"),
                    summary = lang.t(
                        "Rekomendasi dihitung otomatis dari set kerja terakhirmu dan target ${bodyProfile.goal.title(lang)}.",
                        "Calculated directly from your recent working sets and ${bodyProfile.goal.title(lang)} goal."
                    ),
                    bullets = bullets,
                    actionTip = lang.t(
                        "Saat di tab Latihan, ketuk pil 'Saran Pulse' di atas tombol selesai untuk mengisi beban otomatis.",
                        "Inside the Workout tab, tap 'Pulse Advice' right above the complete button to auto-fill load & reps."
                    )
                )
            }

            PulseCoachQuickPrompt.PLATEAU_CHECK -> {
                val stalled = report.plateauLifts
                PulseCoachAnswer(
                    prompt = prompt,
                    headline = if (stalled.isEmpty()) {
                        lang.t("Tidak Ada Stagnasi Serius", "No Major Plateaus Found")
                    } else {
                        lang.t("Terdeteksi ${stalled.size} Gerakan Datar", "${stalled.size} Flat Lift(s) Detected")
                    },
                    summary = if (stalled.isEmpty()) {
                        lang.t(
                            "Progres beban dan repetisimu masih bergerak naik secara sehat.",
                            "Your load and rep progression is moving smoothly without 3-session stalls."
                        )
                    } else {
                        lang.t(
                            "Gerakan yang statis di 3 sesi terakhir: ${stalled.joinToString(", ")}.",
                            "Lifts unchanged across your last 3 sessions: ${stalled.joinToString(", ")}."
                        )
                    },
                    bullets = listOf(
                        lang.t("Strategi 1: Tambahkan +1 rep pada beban saat ini sebelum menambah pelat.", "Strategy 1: Add +1 rep at the same weight before increasing plates."),
                        lang.t("Strategi 2: Pakai tempo turun 3 detik atau jeda istirahat penuh 2–3 menit pada lift utama.", "Strategy 2: Use a 3s eccentric lowering phase and take full 2–3 min rests on main lifts."),
                        lang.t("Strategi 3: Pastikan berat badan dan asupan protein konsisten di tab Tubuh.", "Strategy 3: Check weight recovery trends in the Body tab.")
                    ),
                    actionTip = if (isCoach) {
                        lang.t("Pilih satu lift yang datar hari ini dan kalahkan minimal 1 repetisi dari catatan terakhir.", "Pick one flat lift today and beat your last session by at least 1 clean rep.")
                    } else {
                        lang.t("Jangan khawatir soal stagnasi singkat—cukup tambah 1 rep ekstra atau perbaiki kontrol turunnya!", "Short plateaus are normal—just aim for 1 extra rep or cleaner control today!")
                    }
                )
            }

            PulseCoachQuickPrompt.MUSCLE_BODY_BALANCE -> {
                val ratioText = report.pushPullRatio?.let { r -> "${r}x" } ?: "-"
                val bwText = bodySummary.latestEntry?.let { entry ->
                    val bmiText = bodySummary.bmi?.let { " · BMI $it" }.orEmpty()
                    "${GymModelHelpers.formatWeight(entry.weightKg)} kg$bmiText"
                } ?: lang.t("Belum dicatat di tab Tubuh", "Not logged yet in Body tab")
                val undertrained = muscle30.undertrainedMuscle?.label(lang)
                    ?: lang.t("Merata", "Balanced")
                val strBw = report.strengthToBodyweightRatio?.let { "${it}x BB" } ?: "-"
                PulseCoachAnswer(
                    prompt = prompt,
                    headline = lang.t("Audit Keseimbangan Otot & Tubuh", "Muscle & Body Balance Audit"),
                    summary = lang.t(
                        "Rasio Push/Pull 30 hari: $ratioText · Area perlu perhatian: $undertrained.",
                        "30-day Push/Pull ratio: $ratioText · Undertrained area: $undertrained."
                    ),
                    bullets = listOf(
                        lang.t("Set Push: ${muscle30.pushSets} · Set Pull: ${muscle30.pullSets} · Kaki: ${muscle30.lowerSets}", "Push sets: ${muscle30.pushSets} · Pull sets: ${muscle30.pullSets} · Legs: ${muscle30.lowerSets}"),
                        lang.t("Berat tubuh terkini: $bwText", "Latest body weight: $bwText"),
                        lang.t("Rasio 1RM terbaik terhadap berat badan: $strBw", "Best 1RM-to-bodyweight ratio: $strBw")
                    ),
                    actionTip = lang.t(
                        "Catat berat & lingkar pinggang tiap 1–2 minggu di tab Statistik -> Tubuh agar rasio kekuatan makin akurat.",
                        "Log weight & waist every 1–2 weeks in Stats -> Body for sharper strength-to-bodyweight tracking."
                    )
                )
            }
        }
    }

    private fun parseRepRange(spec: String): Pair<Int, Int> {
        val nums = Regex("\\d+").findAll(spec).mapNotNull { it.value.toIntOrNull() }.toList()
        return when {
            nums.size >= 2 -> {
                val a = nums[0].coerceIn(1, 50)
                val b = nums[1].coerceIn(a, 60)
                a to b
            }
            nums.size == 1 -> {
                val v = nums[0].coerceIn(1, 50)
                v to v
            }
            else -> 8 to 12
        }
    }

    private fun resolveMicroIncrementKg(equipment: String, currentWeightKg: Double): Double {
        val eq = equipment.lowercase(Locale.ROOT)
        return when {
            eq.contains("dumbbell") || eq.contains("kabel") || eq.contains("cable") -> {
                if (currentWeightKg < 15.0) 1.0 else 2.0
            }
            else -> 2.5
        }
    }

    private fun roundToStep(valueKg: Double, stepKg: Double): Double {
        if (stepKg <= 0.0) return valueKg
        val steps = (valueKg / stepKg).roundToInt().coerceAtLeast(1)
        return ((steps * stepKg) * 100.0).roundToInt() / 100.0
    }

    private fun daysBetween(olderDateKey: String, newerDateKey: String): Int? {
        val sdf = dateParser.get() ?: return null
        val older = runCatching { sdf.parse(olderDateKey)?.time }.getOrNull() ?: return null
        val newer = runCatching { sdf.parse(newerDateKey)?.time }.getOrNull() ?: return null
        return ((newer - older) / 86_400_000L).toInt().coerceAtLeast(0)
    }

    private data class Quad<A, B, C, D>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D
    )
}
