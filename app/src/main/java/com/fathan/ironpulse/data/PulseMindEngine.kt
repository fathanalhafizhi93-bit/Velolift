package com.fathan.ironpulse.data

import androidx.compose.runtime.Immutable
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.DaySchedule
import com.fathan.ironpulse.model.DayTimePhase
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.MascotExpression
import com.fathan.ironpulse.model.MascotMood
import com.fathan.ironpulse.model.MascotPersonality
import com.fathan.ironpulse.model.MascotSpeechLine
import com.fathan.ironpulse.model.MuscleGroup
import com.fathan.ironpulse.model.TimePhasePose
import com.fathan.ironpulse.model.WorkoutLog
import com.fathan.ironpulse.ui.viewmodel.AppTab
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.abs

@Immutable
data class PulseBioState(
    val energy: Float = 0.78f,
    val curiosity: Float = 0.64f,
    val bond: Float = 0.56f,
    val annoyance: Float = 0f,
    val recentMemoryTags: List<String> = emptyList(),
    val lastInteractionMs: Long = 0L,
    val consecutiveTaps: Int = 0
)

data class PulseSituation(
    val lang: AppLanguage,
    val personality: MascotPersonality,
    val timePhase: DayTimePhase,
    val userName: String,
    val activeTab: AppTab,
    val todayDayKey: DayKey,
    val todaySchedule: DaySchedule?,
    val completedSets: Int,
    val totalSets: Int,
    val workoutHistory: List<WorkoutLog>,
    val weeklyStreak: Int,
    val restRemainingSec: Int,
    val runningExerciseName: String?,
    val isPetting: Boolean = false,
    val tapBurstCount: Int = 1,
    val nowMs: Long = System.currentTimeMillis()
)

data class PulseMindDecision(
    val nextBioState: PulseBioState,
    val line: MascotSpeechLine,
    val mood: MascotMood,
    val suggestedPose: TimePhasePose?,
    val chirpVariant: String,
    val reasonTag: String
)

/**
 * Pure on-device living creature reasoning engine for Pulse.
 * Combines internal biological state (energy, curiosity, bond, annoyance)
 * with workout/schedule/history awareness and short-term conversational continuity.
 */
object PulseMindEngine {

    private val dateParser = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
    }

    fun evaluateInteraction(
        prevBio: PulseBioState,
        situation: PulseSituation,
        roll: Int = 0
    ): PulseMindDecision {
        val cleanName = situation.userName.trim()
        val n = if (cleanName.isNotEmpty()) ", $cleanName" else ""
        val firstName = if (cleanName.isNotEmpty()) cleanName else situation.lang.t("Atlet", "Athlete")
        val lang = situation.lang
        val isCoach = situation.personality == MascotPersonality.COACH
        val timeDeltaMs = if (prevBio.lastInteractionMs > 0L) {
            (situation.nowMs - prevBio.lastInteractionMs).coerceAtLeast(0L)
        } else {
            60_000L
        }

        // Decay annoyance after breathing space
        val cooledAnnoyance = if (timeDeltaMs > 12_000L) {
            (prevBio.annoyance - 0.35f).coerceAtLeast(0f)
        } else {
            prevBio.annoyance
        }

        val updatedBio = when {
            situation.isPetting -> prevBio.copy(
                energy = lerpF(prevBio.energy, if (situation.timePhase == DayTimePhase.NIGHT) 0.32f else 0.72f, 0.25f),
                curiosity = (prevBio.curiosity + 0.06f).coerceIn(0.2f, 1f),
                bond = (prevBio.bond + 0.08f).coerceIn(0.1f, 1f),
                annoyance = (cooledAnnoyance - 0.30f).coerceAtLeast(0f),
                lastInteractionMs = situation.nowMs,
                consecutiveTaps = 0
            )
            situation.tapBurstCount >= 4 -> prevBio.copy(
                energy = (prevBio.energy + 0.10f).coerceIn(0.2f, 1f),
                curiosity = (prevBio.curiosity - 0.04f).coerceIn(0.2f, 1f),
                bond = prevBio.bond,
                annoyance = (cooledAnnoyance + 0.24f).coerceIn(0f, 1f),
                lastInteractionMs = situation.nowMs,
                consecutiveTaps = situation.tapBurstCount
            )
            else -> prevBio.copy(
                energy = lerpF(
                    prevBio.energy,
                    when {
                        situation.timePhase == DayTimePhase.NIGHT && situation.completedSets == 0 -> 0.36f
                        situation.completedSets > 0 -> 0.88f
                        else -> 0.78f
                    },
                    0.3f
                ),
                curiosity = (prevBio.curiosity + 0.08f).coerceIn(0.2f, 1f),
                bond = (prevBio.bond + 0.02f).coerceIn(0.1f, 1f),
                annoyance = (cooledAnnoyance + if (timeDeltaMs < 2400L) 0.08f else -0.08f).coerceIn(0f, 1f),
                lastInteractionMs = situation.nowMs,
                consecutiveTaps = situation.tapBurstCount
            )
        }

        val candidates = buildReasoningCandidates(updatedBio, situation, n, firstName, isCoach)
        val filtered = candidates.filterNot { it.reasonTag in prevBio.recentMemoryTags.takeLast(2) }
            .ifEmpty { candidates }
        val chosen = filtered[abs(roll + updatedBio.recentMemoryTags.size) % filtered.size]

        val nextMemory = (prevBio.recentMemoryTags + chosen.reasonTag).takeLast(5)
        return chosen.copy(
            nextBioState = updatedBio.copy(recentMemoryTags = nextMemory)
        )
    }

    private fun buildReasoningCandidates(
        bio: PulseBioState,
        s: PulseSituation,
        n: String,
        firstName: String,
        isCoach: Boolean
    ): List<PulseMindDecision> {
        val lang = s.lang
        val list = mutableListOf<PulseMindDecision>()

        // 1. Gentle affection / petting
        if (s.isPetting) {
            if (bio.bond >= 0.78f) {
                list += PulseMindDecision(
                    nextBioState = bio,
                    line = MascotSpeechLine(
                        id = "mind_pet_high_bond_${if (isCoach) "c" else "p"}",
                        headline = if (isCoach) {
                            lang.t("Fokus tenang terjaga$n", "Steady focus locked$n")
                        } else {
                            lang.t("Hehe, makin akrab nih kita$n!", "Hehe, our bond keeps growing$n!")
                        },
                        subline = if (isCoach) {
                            lang.t(
                                "Ritme latihan kita sudah sejalan. Kapan siap, kita eksekusi target hari ini.",
                                "Our training rhythm is aligned. Whenever you're ready, we execute today's targets."
                            )
                        } else {
                            lang.t(
                                "Senang banget bisa nemenin progresmu hari demi hari.",
                                "Love being right here in your corner session after session."
                            )
                        },
                        expression = MascotExpression.COZY
                    ),
                    mood = MascotMood.READY,
                    suggestedPose = if (isCoach) TimePhasePose.ZEN else TimePhasePose.COZY,
                    chirpVariant = "pet",
                    reasonTag = "pet_bond"
                )
            }
            list += PulseMindDecision(
                nextBioState = bio,
                line = MascotSpeechLine(
                    id = "mind_pet_cozy_${if (isCoach) "c" else "p"}",
                    headline = if (isCoach) {
                        lang.t("Tarik napas dulu, lalu gas lagi.", "Deep breath, reset composure.")
                    } else {
                        lang.t("Nyaman sekali dielus$n~", "That head pat feels soothing$n~")
                    },
                    subline = if (isCoach) {
                        lang.t(
                            "Recovery mental itu bagian dari kekuatan fisik.",
                            "Mental recovery sharpens physical output."
                        )
                    } else {
                        lang.t(
                            "Otot butuh jeda, aku juga seneng ditemani sebentar.",
                            "Muscles need breathers, and I love hanging out for a moment."
                        )
                    },
                    expression = MascotExpression.COZY
                ),
                mood = MascotMood.READY,
                suggestedPose = TimePhasePose.COZY,
                chirpVariant = "pet",
                reasonTag = "pet_calm"
            )
            return list
        }

        // 2. Rapid poke annoyance / playful reaction (nalar reaksi makhluk hidup)
        if (s.tapBurstCount >= 4 && s.timePhase != DayTimePhase.NIGHT) {
            list += PulseMindDecision(
                nextBioState = bio,
                line = MascotSpeechLine(
                    id = "mind_poke_playful_${if (isCoach) "c" else "p"}",
                    headline = if (isCoach) {
                        lang.t("Simpan tenagamu untuk barbel, $firstName!", "Save those reps for the barbell, $firstName!")
                    } else {
                        lang.t("Eits! Jangan ditusuk terus dong$n!", "Whoa! Easy on the pokes$n!")
                    },
                    subline = if (isCoach) {
                        lang.t(
                            "Ketukan ${s.tapBurstCount}x berturut tidak menambah volume bebanmu—ayo salurkan ke set.",
                            "${s.tapBurstCount} quick taps won't add load—channel that speed into your next set."
                        )
                    } else {
                        lang.t(
                            "Kamu ketuk aku ${s.tapBurstCount}x cepat banget! Kalau tanganku gerak, sudah aku balas tos nih.",
                            "That's ${s.tapBurstCount} fast pokes! Give me a break or trade me a real set!"
                        )
                    },
                    expression = if (isCoach) MascotExpression.FOCUSED else MascotExpression.EXCITED
                ),
                mood = MascotMood.READY,
                suggestedPose = if (isCoach) TimePhasePose.SALUTE else TimePhasePose.BEAST,
                chirpVariant = if (isCoach) "clap" else "celebrate",
                reasonTag = "poke_burst"
            )
        }

        // 3. Running timer / Rest timer real-time awareness
        if (!s.runningExerciseName.isNullOrBlank()) {
            list += PulseMindDecision(
                nextBioState = bio,
                line = MascotSpeechLine(
                    id = "mind_active_timer",
                    headline = lang.t("Timer ${s.runningExerciseName} sedang berjalan!", "${s.runningExerciseName} timer is live!"),
                    subline = if (isCoach) {
                        lang.t("Kunci napas & jaga postur sampai detik terakhir.", "Brace core and hold strict form through the final second.")
                    } else {
                        lang.t("Aku ikut hitungin waktunya dari sini, tahan terus!", "Counting every second right here with you—hold strong!")
                    },
                    expression = MascotExpression.FOCUSED
                ),
                mood = MascotMood.TIMER_ACTIVE,
                suggestedPose = TimePhasePose.FLEX,
                chirpVariant = "starting",
                reasonTag = "active_timer"
            )
        } else if (s.restRemainingSec > 0) {
            val fmt = GymModelHelpers.formatRestDuration(s.restRemainingSec)
            list += PulseMindDecision(
                nextBioState = bio,
                line = MascotSpeechLine(
                    id = "mind_rest_timer",
                    headline = lang.t("Sisa istirahat $fmt", "$fmt rest left"),
                    subline = if (isCoach) {
                        lang.t("Atur napas perlahan, siap masuk ke set berikutnya.", "Slow the heart rate down, prep your grip for the next set.")
                    } else {
                        lang.t("Minum air dulu biar performa set depan tetap segar!", "Take a sip of water so your next set hits clean!")
                    },
                    expression = MascotExpression.CHEERFUL
                ),
                mood = MascotMood.REST,
                suggestedPose = TimePhasePose.HYDRATE,
                chirpVariant = "rest",
                reasonTag = "rest_timer"
            )
        }

        // 4. Nighttime groggy living reasoning
        if (s.timePhase == DayTimePhase.NIGHT && s.completedSets == 0 && s.restRemainingSec <= 0) {
            list += PulseMindDecision(
                nextBioState = bio,
                line = MascotSpeechLine(
                    id = "mind_night_sleepy",
                    headline = if (isCoach) {
                        lang.t("Sudah larut$n — prioritaskan pemulihan.", "Late hour$n — prioritize recovery.")
                    } else {
                        lang.t("Hoaam... udah malam nih$n.", "Yaaawn... it's getting late$n.")
                    },
                    subline = if (isCoach) {
                        lang.t(
                            "Otot bertumbuh saat kamu tidur nyenyak. Tutup hari dengan tenang.",
                            "Muscle adapts while you sleep deeply. Wind down cleanly tonight."
                        )
                    } else {
                        lang.t(
                            "Mataku udah berat... besok kita lanjut angkat beban lagi ya.",
                            "My eyes are getting heavy... let's crush tomorrow's session rested."
                        )
                    },
                    expression = MascotExpression.SLEEPY
                ),
                mood = MascotMood.READY,
                suggestedPose = if (s.tapBurstCount >= 2) TimePhasePose.MOONLIT else TimePhasePose.YAWN,
                chirpVariant = "night",
                reasonTag = "night_sleepy"
            )
            if (s.todaySchedule?.isGymDay == true && s.todaySchedule.exercises.isNotEmpty()) {
                val focus = s.todaySchedule.focusTitle.ifBlank { lang.t("Latihan", "Workout") }
                list += PulseMindDecision(
                    nextBioState = bio,
                    line = MascotSpeechLine(
                        id = "mind_night_unfinished_sched",
                        headline = lang.t("Menu $focus masih menunggu, atau geser besok?", "$focus still waiting, or roll to tomorrow?"),
                        subline = lang.t(
                            "Kalau masih kuat boleh peregangan ringan; kalau capek, tidur lebih bernilai.",
                            "If energy remains, do light mobility; otherwise good sleep wins."
                        ),
                        expression = MascotExpression.SLEEPY
                    ),
                    mood = MascotMood.READY,
                    suggestedPose = TimePhasePose.COZY,
                    chirpVariant = "night",
                    reasonTag = "night_plan"
                )
            }
            return list
        }

        // 5. Screen / Tab Contextual Awareness (Notice what screen the user tapped Pulse on)
        when (s.activeTab) {
            AppTab.SCHEDULE -> {
                val gymDays = s.workoutHistory.size
                list += PulseMindDecision(
                    nextBioState = bio,
                    line = MascotSpeechLine(
                        id = "mind_tab_schedule",
                        headline = if (isCoach) {
                            lang.t("Mengatur jadwal mingguan, $firstName?", "Dialing in the weekly split, $firstName?")
                        } else {
                            lang.t("Lagi atur jadwal ya$n?", "Planning your week$n?")
                        },
                        subline = lang.t(
                            "Pastikan ada hari istirahat cukup di antara sesi otot besar (total $gymDays riwayat tercatat).",
                            "Leave solid recovery between heavy muscle days ($gymDays logged sessions so far)."
                        ),
                        expression = MascotExpression.CHEERFUL
                    ),
                    mood = MascotMood.READY,
                    suggestedPose = TimePhasePose.CURIOUS,
                    chirpVariant = "ready",
                    reasonTag = "tab_schedule"
                )
            }
            AppTab.HISTORY -> {
                val totalDone = s.workoutHistory.count {
                    it.completed || it.entries.any { e -> e.sets.any { st -> st.completed } }
                }
                list += PulseMindDecision(
                    nextBioState = bio,
                    line = MascotSpeechLine(
                        id = "mind_tab_history",
                        headline = lang.t("Sudah $totalDone sesi tercatat!", "$totalDone sessions in the books!"),
                        subline = if (s.weeklyStreak >= 2) {
                            lang.t(
                                "Streak ${s.weeklyStreak} minggu aktif — bukti nyata konsistensimu.",
                                "${s.weeklyStreak}-week streak going strong — real proof of consistency."
                            )
                        } else {
                            lang.t(
                                "Setiap sesi yang tersimpan ikut membangun kebiasaan jangka panjang.",
                                "Every saved session compounds your long-term habit."
                            )
                        },
                        expression = MascotExpression.PROUD
                    ),
                    mood = MascotMood.MILESTONE,
                    suggestedPose = TimePhasePose.SPARKLE,
                    chirpVariant = "milestone",
                    reasonTag = "tab_history"
                )
            }
            AppTab.EXERCISES -> {
                list += PulseMindDecision(
                    nextBioState = bio,
                    line = MascotSpeechLine(
                        id = "mind_tab_exercises",
                        headline = lang.t("Cari variasi gerakan baru$n?", "Scouting fresh movements$n?"),
                        subline = lang.t(
                            "Pilih gerakan yang nyaman di sendi dan langsung kerasa di otot target.",
                            "Pick movements that feel smooth on your joints and hit the target muscle."
                        ),
                        expression = MascotExpression.CURIOUS
                    ),
                    mood = MascotMood.READY,
                    suggestedPose = TimePhasePose.CURIOUS,
                    chirpVariant = "ready",
                    reasonTag = "tab_exercises"
                )
            }
            AppTab.SETTINGS -> {
                list += PulseMindDecision(
                    nextBioState = bio,
                    line = MascotSpeechLine(
                        id = "mind_tab_settings",
                        headline = lang.t("Sesuaikan tampilan & gaya suaraku!", "Tuning visuals and my voice!"),
                        subline = lang.t(
                            "Aku selalu mengikuti suasana tema & kepribadian yang kamu pilih.",
                            "I adapt right alongside whatever theme and personality you pick."
                        ),
                        expression = MascotExpression.CHEERFUL
                    ),
                    mood = MascotMood.READY,
                    suggestedPose = TimePhasePose.WINK,
                    chirpVariant = "ready",
                    reasonTag = "tab_settings"
                )
            }
            AppTab.TODAY, AppTab.WORKOUT -> Unit
        }

        // 6. Progress & fatigue reasoning inside active workout
        if (s.totalSets > 0 && s.completedSets > 0) {
            val pct = (s.completedSets * 100) / s.totalSets
            when {
                s.completedSets >= s.totalSets -> list += PulseMindDecision(
                    nextBioState = bio,
                    line = MascotSpeechLine(
                        id = "mind_all_done",
                        headline = if (isCoach) {
                            lang.t("Semua ${s.totalSets} set tuntas$n. Disiplin solid!", "All ${s.totalSets} sets cleared$n. Solid discipline!")
                        } else {
                            lang.t("Yeay! Semua ${s.totalSets} set kelar semua$n!", "Woohoo! All ${s.totalSets} sets finished$n!")
                        },
                        subline = lang.t(
                            "Waktunya pendinginan, hidrasi, dan asupan protein pemulihan.",
                            "Time to cool down, hydrate, and refuel for recovery."
                        ),
                        expression = MascotExpression.PROUD
                    ),
                    mood = MascotMood.CELEBRATE,
                    suggestedPose = TimePhasePose.SPARKLE,
                    chirpVariant = "celebrate",
                    reasonTag = "session_done"
                )
                pct >= 75 -> list += PulseMindDecision(
                    nextBioState = bio,
                    line = MascotSpeechLine(
                        id = "mind_near_finish",
                        headline = lang.t("Tinggal sedikit lagi ($pct%)!", "Almost at the finish ($pct%)!"),
                        subline = if (isCoach) {
                            lang.t("Sisa ${s.totalSets - s.completedSets} set lagi. Tutup dengan teknik bersih.", "${s.totalSets - s.completedSets} sets left. Finish with strict form.")
                        } else {
                            lang.t("Sisa ${s.totalSets - s.completedSets} set terakhir, aku semangatin sampai beres!", "Only ${s.totalSets - s.completedSets} left—pushing with you all the way!")
                        },
                        expression = MascotExpression.ENERGETIC
                    ),
                    mood = MascotMood.MILESTONE,
                    suggestedPose = TimePhasePose.BEAST,
                    chirpVariant = "milestone",
                    reasonTag = "session_finish_push"
                )
                else -> list += PulseMindDecision(
                    nextBioState = bio,
                    line = MascotSpeechLine(
                        id = "mind_mid_session",
                        headline = lang.t("Momentum bagus: ${s.completedSets}/${s.totalSets} set!", "Great pace: ${s.completedSets}/${s.totalSets} sets!"),
                        subline = lang.t(
                            "Jangan terburu-buru antar set—kualitas tiap repetisi lebih penting.",
                            "Don't rush sets—clean rep quality wins over speed."
                        ),
                        expression = MascotExpression.FOCUSED
                    ),
                    mood = MascotMood.CLAP,
                    suggestedPose = TimePhasePose.STRETCH,
                    chirpVariant = "clap",
                    reasonTag = "session_mid"
                )
            }
        }

        // 7. History & Recovery Gap Deduction (Comback after break / streak recognition)
        val daysGap = computeDaysSinceLastSession(s.workoutHistory, s.nowMs)
        if (daysGap != null && daysGap >= 3 && s.completedSets == 0) {
            list += PulseMindDecision(
                nextBioState = bio,
                line = MascotSpeechLine(
                    id = "mind_comeback_gap_$daysGap",
                    headline = if (isCoach) {
                        lang.t("Selamat kembali setelah $daysGap hari rehat$n.", "Welcome back after $daysGap days off$n.")
                    } else {
                        lang.t("Akhirnya ketemu lagi setelah $daysGap hari$n!", "Missed seeing you for $daysGap days$n!")
                    },
                    subline = if (isCoach) {
                        lang.t(
                            "Pemanasan ekstra 5 menit di set pertama agar sendi cepat beradaptasi lagi.",
                            "Take an extra warmup set today so joints reacclimate smoothly."
                        )
                    } else {
                        lang.t(
                            "Nggak masalah sempat jeda — yang penting hari ini kita mulai gerak lagi!",
                            "Breaks happen to everyone—what counts is showing up right now!"
                        )
                    },
                    expression = MascotExpression.CHEERFUL
                ),
                mood = MascotMood.READY,
                suggestedPose = TimePhasePose.STRETCH,
                chirpVariant = "ready",
                reasonTag = "comeback_gap"
            )
        } else if (s.weeklyStreak >= 2) {
            list += PulseMindDecision(
                nextBioState = bio,
                line = MascotSpeechLine(
                    id = "mind_streak_${s.weeklyStreak}",
                    headline = lang.t("Streak ${s.weeklyStreak} minggu menyala$n!", "${s.weeklyStreak}-week streak burning$n!"),
                    subline = if (isCoach) {
                        lang.t("Konsistensi ini sudah jadi identitasmu. Pertahankan ritmenya.", "This consistency is now your baseline. Protect the rhythm.")
                    } else {
                        lang.t("Kamu keren banget jaga rutinitas minggu demi minggu!", "You've been crushing it week after week!")
                    },
                    expression = MascotExpression.PROUD
                ),
                mood = MascotMood.MILESTONE,
                suggestedPose = TimePhasePose.SALUTE,
                chirpVariant = "milestone",
                reasonTag = "streak_pride"
            )
        }

        // 8. Schedule / Muscle Focus Awareness
        val sched = s.todaySchedule
        if (sched != null && !sched.isGymDay) {
            list += PulseMindDecision(
                nextBioState = bio,
                line = MascotSpeechLine(
                    id = "mind_rest_day",
                    headline = lang.t("Hari ini jadwal Istirahat & Pemulihan$n", "Active Rest & Recovery today$n"),
                    subline = if (isCoach) {
                        lang.t(
                            "Jalan santai, mobilitas ringan, dan tidur cukup akan mengangkat bebanmu minggu ini.",
                            "Light walking, mobility work, and deep sleep drive next session's PRs."
                        )
                    } else {
                        lang.t(
                            "Nggak harus angkat berat tiap hari — nikmati waktu santai buat otot tumbuh!",
                            "No need to go heavy daily—let your muscles rebuild stronger today!"
                        )
                    },
                    expression = MascotExpression.CHEERFUL
                ),
                mood = MascotMood.RESTDAY,
                suggestedPose = TimePhasePose.HYDRATE,
                chirpVariant = "restday",
                reasonTag = "rest_day"
            )
        } else if (sched != null && sched.exercises.isNotEmpty()) {
            val dominantMuscle = sched.exercises
                .groupingBy { it.muscleGroup }
                .eachCount()
                .maxByOrNull { it.value }
                ?.key
            val muscleHint = when (dominantMuscle) {
                MuscleGroup.DADA, MuscleGroup.BAHU ->
                    lang.t("Fokus dorong (Push) hari ini — jaga bahu tetap stabil di tiap repetisi.", "Push focus today—keep shoulders packed and stable through every rep.")
                MuscleGroup.PUNGGUNG ->
                    lang.t("Hari tarik (Pull) — rasakan kontraksi punggung, bukan sekadar ayunan lengan.", "Pull day ahead—drive through elbows and feel the back contract.")
                MuscleGroup.KAKI ->
                    lang.t("Hari kaki! Pemanasan pinggul & lutut dulu sebelum beban berat.", "Leg day! Open up hips and knees well before loading the bar.")
                MuscleGroup.LENGAN ->
                    lang.t("Sesi Lengan — kendalikan fase turun agar kontraksi biceps & triceps maksimal.", "Arm focus—control the eccentric to maximize bicep & tricep tension.")
                MuscleGroup.CORE ->
                    lang.t("Sesi Core — kendalikan napas dan tahan ketegangan penuh.", "Core session—control breathing and keep steady tension.")
                MuscleGroup.KARDIO, null ->
                    lang.t("Pemanasan singkat dulu lalu jaga tempo stabil di seluruh ${sched.exercises.size} gerakan.", "Brief warmup first, then hold a crisp tempo across all ${sched.exercises.size} exercises.")
            }
            val focus = sched.focusTitle.ifBlank { s.todayDayKey.label(lang) }
            list += PulseMindDecision(
                nextBioState = bio,
                line = MascotSpeechLine(
                    id = "mind_focus_${dominantMuscle?.name ?: "GEN"}",
                    headline = lang.t("Menu ${s.todayDayKey.label(lang)}: $focus", "${s.todayDayKey.label(lang)}'s focus: $focus"),
                    subline = muscleHint,
                    expression = MascotExpression.ENERGETIC
                ),
                mood = MascotMood.READY,
                suggestedPose = if (s.timePhase == DayTimePhase.MORNING) TimePhasePose.PERK else TimePhasePose.FLEX,
                chirpVariant = "ready",
                reasonTag = "focus_advice"
            )
        }

        // 9. Living bio curiosity fallback
        list += PulseMindDecision(
            nextBioState = bio,
            line = MascotSpeechLine(
                id = "mind_curious_check_${if (isCoach) "c" else "p"}",
                headline = if (isCoach) {
                    lang.t("Kondisi badan terasa prima hari ini$n?", "How's readiness feeling today$n?")
                } else {
                    lang.t("Aku lagi mikirin target latihan kita$n!", "Thinking about our training groove today$n!")
                },
                subline = if (isCoach) {
                    lang.t("Cek energi tubuhmu sebentar sebelum menaikkan intensitas set.", "Gauge energy and joint readiness before pushing top intensity.")
                } else {
                    lang.t("Kalau mau lihat jadwal atau langsung mulai set, aku selalu siap nemenin.", "Whenever you want to check your plan or hit a set, I'm right here.")
                },
                expression = MascotExpression.CURIOUS
            ),
            mood = MascotMood.READY,
            suggestedPose = TimePhasePose.CURIOUS,
            chirpVariant = "ready",
            reasonTag = "curiosity_chat"
        )

        return list
    }

    private fun computeDaysSinceLastSession(history: List<WorkoutLog>, nowMs: Long): Int? {
        val sdf = dateParser.get() ?: return null
        val latestEpoch = history
            .filter { it.completed || it.entries.any { e -> e.sets.any { s -> s.completed } } }
            .mapNotNull { runCatching { sdf.parse(it.dateKey)?.time }.getOrNull() }
            .maxOrNull() ?: return null
        val diffDays = ((nowMs - latestEpoch) / 86_400_000L).toInt()
        return diffDays.coerceAtLeast(0)
    }

    private fun lerpF(a: Float, b: Float, t: Float): Float = a + (b - a) * t.coerceIn(0f, 1f)
}
