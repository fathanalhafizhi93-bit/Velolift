package com.fathan.ironpulse.data

import androidx.compose.runtime.Immutable
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.BondStage
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.DaySchedule
import com.fathan.ironpulse.model.DayTimePhase
import com.fathan.ironpulse.model.ExercisePersonalRecord
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.MascotExpression
import com.fathan.ironpulse.model.MascotMood
import com.fathan.ironpulse.model.MascotPersonality
import com.fathan.ironpulse.model.MascotSpeechLine
import com.fathan.ironpulse.model.MuscleGroup
import com.fathan.ironpulse.model.NewPrAchievement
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
    val bond: Float = PreferencesStore.DEFAULT_INITIAL_BOND_SCORE,
    val annoyance: Float = 0f,
    val annoyanceLevel: Int = 0, // 0=calm, 1=annoyed, 2=grumpy, 3=sulking
    val sulkingUntilMs: Long = 0L,
    val interactionCount: Int = 0,
    val lastMetDayKey: String = "",
    val recentMemoryTags: List<String> = emptyList(),
    val lastInteractionMs: Long = 0L,
    val consecutiveTaps: Int = 0
) {
    val bondStage: BondStage get() = BondStage.fromScore(bond)

    fun isSulking(nowMs: Long): Boolean = annoyanceLevel >= 3 && nowMs < sulkingUntilMs
}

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
    val nowMs: Long = System.currentTimeMillis(),
    val subViewTag: String? = null,
    val screenDetailLabel: String? = null,
    val topPr: ExercisePersonalRecord? = null,
    val recentPrName: String? = null,
    val dominantMuscle: MuscleGroup? = null,
    val undertrainedMuscle: MuscleGroup? = null,
    val pushPullRatio: Float? = null,
    val justAchievedPr: NewPrAchievement? = null,
    val isAutoContextEvent: Boolean = false
)

data class PulseMindDecision(
    val nextBioState: PulseBioState,
    val line: MascotSpeechLine,
    val mood: MascotMood,
    val suggestedPose: TimePhasePose?,
    val chirpVariant: String,
    val reasonTag: String
)

private data class ScoredCandidate(
    val score: Int,
    val decision: PulseMindDecision
)

/**
 * Pure on-device living creature reasoning engine for Pulse (100% local, zero cloud AI).
 * - Progressive relationship (STRANGER -> ACQUAINTANCE -> PARTNER -> BONDED), persisted across restarts.
 * - Graded annoyance & sulking escalation on rapid pokes (ANNOYED -> GRUMPY -> SULKING).
 * - Full tab + sub-view context awareness backed by workout/PR/muscle analytics.
 */
object PulseMindEngine {

    const val SULKING_DURATION_MS = 6000L

    private val dateParser = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
    }

    /**
     * Passive bond boost when user completes a workout set cleanly.
     */
    fun recordSetCompleted(
        prevBio: PulseBioState,
        todayDateKey: String,
        isNewPr: Boolean = false
    ): PulseBioState {
        val delta = if (isNewPr) 0.045f else 0.018f
        return prevBio.copy(
            bond = (prevBio.bond + delta).coerceIn(0.08f, 1f),
            energy = (prevBio.energy + 0.05f).coerceIn(0.2f, 1f),
            annoyance = (prevBio.annoyance - 0.25f).coerceAtLeast(0f),
            annoyanceLevel = if (prevBio.annoyance - 0.25f <= 0.28f) 0 else prevBio.annoyanceLevel,
            sulkingUntilMs = 0L,
            lastMetDayKey = todayDateKey.ifBlank { prevBio.lastMetDayKey }
        )
    }

    /**
     * Context-aware evaluation triggered smoothly when switching main tabs or sub-views.
     */
    fun evaluateTabContext(
        prevBio: PulseBioState,
        situation: PulseSituation,
        roll: Int = 0
    ): PulseMindDecision {
        val contextSituation = situation.copy(
            isPetting = false,
            tapBurstCount = 0,
            isAutoContextEvent = true
        )
        return evaluateInteraction(prevBio, contextSituation, roll)
    }

    fun evaluateInteraction(
        prevBio: PulseBioState,
        situation: PulseSituation,
        roll: Int = 0
    ): PulseMindDecision {
        val cleanName = situation.userName.trim()
        val n = if (cleanName.isNotEmpty()) ", $cleanName" else ""
        val firstName = if (cleanName.isNotEmpty()) cleanName else situation.lang.t("Atlet", "Athlete")
        val isCoach = situation.personality == MascotPersonality.COACH
        val timeDeltaMs = if (prevBio.lastInteractionMs > 0L) {
            (situation.nowMs - prevBio.lastInteractionMs).coerceAtLeast(0L)
        } else {
            60_000L
        }

        // Cool down annoyance & end expired sulking naturally
        val sulkExpired = prevBio.sulkingUntilMs > 0L && situation.nowMs >= prevBio.sulkingUntilMs
        val wasSulkingNow = prevBio.sulkingUntilMs > 0L && situation.nowMs < prevBio.sulkingUntilMs
        val cooledAnnoyance = when {
            timeDeltaMs > 25_000L -> 0f
            sulkExpired -> (prevBio.annoyance - 0.45f).coerceAtLeast(0.25f)
            timeDeltaMs > 10_000L -> (prevBio.annoyance - 0.36f).coerceAtLeast(0f)
            else -> prevBio.annoyance
        }

        val currentStage = prevBio.bondStage
        val updatedBio = when {
            situation.justAchievedPr != null -> prevBio.copy(
                energy = (prevBio.energy + 0.14f).coerceIn(0.2f, 1f),
                curiosity = (prevBio.curiosity + 0.10f).coerceIn(0.2f, 1f),
                bond = (prevBio.bond + 0.045f).coerceIn(0.08f, 1f),
                annoyance = 0f,
                annoyanceLevel = 0,
                sulkingUntilMs = 0L,
                interactionCount = prevBio.interactionCount + 1,
                lastMetDayKey = GymModelHelpers.formatLocalDateKey(),
                lastInteractionMs = situation.nowMs,
                consecutiveTaps = 0
            )

            wasSulkingNow && situation.isPetting -> {
                val canSoften = currentStage != BondStage.STRANGER
                val nextAnnoy = if (canSoften) (cooledAnnoyance - 0.42f).coerceAtLeast(0.18f) else cooledAnnoyance
                val nextLevel = annoyanceToLevel(nextAnnoy)
                prevBio.copy(
                    energy = lerpF(prevBio.energy, 0.52f, 0.2f),
                    curiosity = (prevBio.curiosity + 0.03f).coerceIn(0.2f, 1f),
                    bond = (prevBio.bond + if (canSoften) 0.02f else 0f).coerceIn(0.08f, 1f),
                    annoyance = nextAnnoy,
                    annoyanceLevel = if (canSoften) nextLevel else 3,
                    sulkingUntilMs = if (canSoften) 0L else (prevBio.sulkingUntilMs - 1500L).coerceAtLeast(situation.nowMs + 1500L),
                    interactionCount = prevBio.interactionCount + 1,
                    lastInteractionMs = situation.nowMs,
                    consecutiveTaps = 0
                )
            }

            wasSulkingNow && !situation.isAutoContextEvent -> prevBio.copy(
                annoyance = 1f,
                annoyanceLevel = 3,
                sulkingUntilMs = maxOf(prevBio.sulkingUntilMs, situation.nowMs + 2200L).coerceAtMost(situation.nowMs + 7500L),
                bond = (prevBio.bond - 0.008f).coerceIn(0.08f, 1f),
                interactionCount = prevBio.interactionCount + 1,
                lastInteractionMs = situation.nowMs,
                consecutiveTaps = maxOf(prevBio.consecutiveTaps + 1, situation.tapBurstCount)
            )

            situation.isPetting -> {
                val bondDelta = when (currentStage) {
                    BondStage.STRANGER -> 0.038f
                    BondStage.ACQUAINTANCE -> 0.055f
                    BondStage.PARTNER -> 0.065f
                    BondStage.BONDED -> 0.045f
                }
                val nextAnnoy = (cooledAnnoyance - 0.34f).coerceAtLeast(0f)
                prevBio.copy(
                    energy = lerpF(prevBio.energy, if (situation.timePhase == DayTimePhase.NIGHT) 0.32f else 0.74f, 0.25f),
                    curiosity = (prevBio.curiosity + 0.06f).coerceIn(0.2f, 1f),
                    bond = (prevBio.bond + bondDelta).coerceIn(0.08f, 1f),
                    annoyance = nextAnnoy,
                    annoyanceLevel = annoyanceToLevel(nextAnnoy),
                    sulkingUntilMs = 0L,
                    interactionCount = prevBio.interactionCount + 1,
                    lastMetDayKey = GymModelHelpers.formatLocalDateKey(),
                    lastInteractionMs = situation.nowMs,
                    consecutiveTaps = 0
                )
            }

            situation.isAutoContextEvent -> prevBio.copy(
                curiosity = (prevBio.curiosity + 0.05f).coerceIn(0.2f, 1f),
                annoyance = cooledAnnoyance,
                annoyanceLevel = if (wasSulkingNow) 3 else annoyanceToLevel(cooledAnnoyance),
                sulkingUntilMs = if (sulkExpired) 0L else prevBio.sulkingUntilMs,
                lastMetDayKey = GymModelHelpers.formatLocalDateKey()
            )

            situation.tapBurstCount >= 3 -> {
                val stepGain = when {
                    situation.tapBurstCount >= 7 -> 0.38f
                    situation.tapBurstCount >= 5 -> 0.28f
                    else -> 0.22f
                }
                val nextAnnoy = (cooledAnnoyance + stepGain).coerceIn(0f, 1f)
                val targetLevel = when {
                    situation.tapBurstCount >= 7 || nextAnnoy >= 0.88f -> 3
                    situation.tapBurstCount >= 5 || nextAnnoy >= 0.62f -> 2
                    else -> 1
                }
                val syncedAnnoy = when (targetLevel) {
                    3 -> maxOf(nextAnnoy, 0.92f)
                    2 -> maxOf(nextAnnoy, 0.64f)
                    else -> maxOf(nextAnnoy, 0.36f)
                }
                val nextSulkUntil = if (targetLevel >= 3 && situation.timePhase != DayTimePhase.NIGHT) {
                    situation.nowMs + SULKING_DURATION_MS
                } else {
                    0L
                }
                prevBio.copy(
                    energy = (prevBio.energy + 0.08f).coerceIn(0.2f, 1f),
                    curiosity = (prevBio.curiosity - 0.05f).coerceIn(0.2f, 1f),
                    bond = if (targetLevel >= 3) (prevBio.bond - 0.005f).coerceIn(0.08f, 1f) else prevBio.bond,
                    annoyance = syncedAnnoy,
                    annoyanceLevel = if (situation.timePhase == DayTimePhase.NIGHT) 0 else targetLevel,
                    sulkingUntilMs = nextSulkUntil,
                    interactionCount = prevBio.interactionCount + 1,
                    lastMetDayKey = GymModelHelpers.formatLocalDateKey(),
                    lastInteractionMs = situation.nowMs,
                    consecutiveTaps = situation.tapBurstCount
                )
            }

            else -> {
                val rapidTapBump = if (timeDeltaMs < 2200L) 0.14f else -0.10f
                val nextAnnoy = (cooledAnnoyance + rapidTapBump).coerceIn(0f, 1f)
                val nextLevel = annoyanceToLevel(nextAnnoy)
                val bondDelta = when (currentStage) {
                    BondStage.STRANGER -> 0.032f
                    BondStage.ACQUAINTANCE -> 0.028f
                    BondStage.PARTNER -> 0.022f
                    BondStage.BONDED -> 0.015f
                }
                prevBio.copy(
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
                    bond = (prevBio.bond + bondDelta).coerceIn(0.08f, 1f),
                    annoyance = nextAnnoy,
                    annoyanceLevel = nextLevel,
                    sulkingUntilMs = if (nextLevel >= 3) situation.nowMs + SULKING_DURATION_MS else 0L,
                    interactionCount = prevBio.interactionCount + 1,
                    lastMetDayKey = GymModelHelpers.formatLocalDateKey(),
                    lastInteractionMs = situation.nowMs,
                    consecutiveTaps = situation.tapBurstCount
                )
            }
        }

        val scored = buildScoredCandidates(
            bio = updatedBio,
            prevBio = prevBio,
            s = situation,
            n = n,
            firstName = firstName,
            isCoach = isCoach,
            wasSulkingBefore = wasSulkingNow
        )

        val recentTail = prevBio.recentMemoryTags.takeLast(2)
        val reranked = scored.map { candidate ->
            val repetitionPenalty = if (candidate.decision.reasonTag in recentTail) 22 else 0
            candidate.copy(score = candidate.score - repetitionPenalty)
        }.sortedByDescending { it.score }

        val topScore = reranked.first().score
        val topTier = reranked.filter { it.score >= topScore - 4 }
        val chosen = topTier[abs(roll + updatedBio.recentMemoryTags.size) % topTier.size].decision

        val nextMemory = (prevBio.recentMemoryTags + chosen.reasonTag).takeLast(6)
        return chosen.copy(
            nextBioState = updatedBio.copy(recentMemoryTags = nextMemory)
        )
    }

    private fun buildScoredCandidates(
        bio: PulseBioState,
        prevBio: PulseBioState,
        s: PulseSituation,
        n: String,
        firstName: String,
        isCoach: Boolean,
        wasSulkingBefore: Boolean
    ): List<ScoredCandidate> {
        val lang = s.lang
        val stage = bio.bondStage
        val out = mutableListOf<ScoredCandidate>()

        fun add(score: Int, d: PulseMindDecision) {
            out += ScoredCandidate(score, d)
        }

        // 0. Live PR Breakthrough Celebration (highest priority)
        val newPr = s.justAchievedPr
        if (newPr != null) {
            val metricLabel = when {
                newPr.isDurationPr -> GymModelHelpers.formatCompactDuration(newPr.newDurationSeconds, lang)
                newPr.isWeightPr -> "${GymModelHelpers.formatWeight(newPr.newWeightKg)} kg"
                else -> "Est. 1RM ${GymModelHelpers.formatWeight(newPr.newEst1RmKg)} kg"
            }
            add(
                score = 130,
                d = PulseMindDecision(
                    nextBioState = bio,
                    line = MascotSpeechLine(
                        id = "mind_new_pr_${newPr.exerciseName.hashCode()}",
                        headline = if (isCoach) {
                            lang.t("Rekor Baru Tercatat: ${newPr.exerciseName}!", "New PR Logged: ${newPr.exerciseName}!")
                        } else {
                            lang.t("WOOOW! Rekor Baru di ${newPr.exerciseName}!", "WHOA! New PR on ${newPr.exerciseName}!")
                        },
                        subline = if (stage == BondStage.STRANGER) {
                            lang.t(
                                "Angka $metricLabel barusan melampaui catatan sebelumnya. Impresif sekali$n!",
                                "$metricLabel just beat your previous mark. Really impressive$n!"
                            )
                        } else {
                            lang.t(
                                "Tembus $metricLabel! Kerja keras set demi set akhirnya pecah rekor hari ini.",
                                "Hit $metricLabel! Every disciplined set just paid off with a brand-new record."
                            )
                        },
                        expression = MascotExpression.IMPRESSED
                    ),
                    mood = MascotMood.CELEBRATE,
                    suggestedPose = TimePhasePose.SPARKLE,
                    chirpVariant = "impressed",
                    reasonTag = "pr_achieved"
                )
            )
            return out
        }

        // 1. Active Sulking Hold (after 7+ rapid taps)
        if (bio.isSulking(s.nowMs) && !s.isAutoContextEvent) {
            add(
                score = 120,
                d = PulseMindDecision(
                    nextBioState = bio,
                    line = MascotSpeechLine(
                        id = "mind_sulking_${if (isCoach) "c" else "p"}",
                        headline = if (isCoach) {
                            lang.t("Cukup. Saya tidak merespons gangguan.", "Enough. Distractions ignored.")
                        } else {
                            lang.t("Hmph... aku lagi ngambek nih.", "Hmph... I'm sulking right now.")
                        },
                        subline = if (isCoach) {
                            lang.t(
                                "Tunggu tenang sebentar atau kembali fokus ke latihan.",
                                "Take a moment to cool off, or get back to actual sets."
                            )
                        } else {
                            lang.t(
                                "Diketuk terus dari tadi... kasih aku jeda tenang sebentar baru mau ngobrol lagi.",
                                "Poke after poke... give me a few quiet seconds before we talk again."
                            )
                        },
                        expression = MascotExpression.SULKING
                    ),
                    mood = MascotMood.READY,
                    suggestedPose = null,
                    chirpVariant = "sulking",
                    reasonTag = "annoyance_sulking"
                )
            )
            return out
        }

        // 2. Gentle Petting (respects sulking reconciliation & Stranger awkwardness!)
        if (s.isPetting) {
            if (wasSulkingBefore && bio.annoyanceLevel < 3) {
                add(
                    score = 115,
                    d = PulseMindDecision(
                        nextBioState = bio,
                        line = MascotSpeechLine(
                            id = "mind_forgive_pet_${if (isCoach) "c" else "p"}",
                            headline = if (isCoach) {
                                lang.t("Baik. Emosi dinetralkan.", "Fine. Composure restored.")
                            } else {
                                lang.t("Mmm... oke deh, aku maafin$n.", "Mmm... alright, truce accepted$n.")
                            },
                            subline = lang.t(
                                "Lain kali jangan usil ketuk beruntun gitu ya. Yuk lanjut fokus lagi.",
                                "Just go easy on rapid pokes next time. Let's get back on track."
                            ),
                            expression = MascotExpression.CALM
                        ),
                        mood = MascotMood.READY,
                        suggestedPose = TimePhasePose.COZY,
                        chirpVariant = "pet",
                        reasonTag = "forgive_pet"
                    )
                )
                return out
            }

            if (stage == BondStage.STRANGER) {
                add(
                    score = 110,
                    d = PulseMindDecision(
                        nextBioState = bio,
                        line = MascotSpeechLine(
                            id = "mind_pet_stranger_${if (isCoach) "c" else "p"}",
                            headline = if (isCoach) {
                                lang.t("Jaga jarak profesional dulu$n.", "Keep a professional boundary first$n.")
                            } else {
                                lang.t("Eh—pelan-pelan dulu dong$n!", "Whoa—easy there$n!")
                            },
                            subline = if (isCoach) {
                                lang.t(
                                    "Kita baru saja mulai bekerja sama. Buktikan lewat konsistensi latihanmu.",
                                    "We just started working together. Earn familiarity through steady sets."
                                )
                            } else {
                                lang.t(
                                    "Kita kan baru kenalan, aku masih agak kaget kalau langsung dielus. Pelan-pelan aja ya!",
                                    "We just met, so sudden pats still catch me off guard. Let's warm up naturally!"
                                )
                            },
                            expression = MascotExpression.GUARDED
                        ),
                        mood = MascotMood.READY,
                        suggestedPose = TimePhasePose.CURIOUS,
                        chirpVariant = "guarded",
                        reasonTag = "pet_stranger_guarded"
                    )
                )
                return out
            }

            val isDeep = stage == BondStage.PARTNER || stage == BondStage.BONDED
            add(
                score = 110,
                d = PulseMindDecision(
                    nextBioState = bio,
                    line = MascotSpeechLine(
                        id = if (isDeep) "mind_pet_bonded_${if (isCoach) "c" else "p"}" else "mind_pet_acquaint_${if (isCoach) "c" else "p"}",
                        headline = when {
                            isCoach && isDeep -> lang.t("Fokus tenang terjaga$n.", "Steady focus locked$n.")
                            isCoach -> lang.t("Tarik napas, jaga ketenangan.", "Deep breath, reset composure.")
                            stage == BondStage.BONDED -> lang.t("Nyaman banget kalau udah akrab gini$n~", "Feels so warm now that we're close$n~")
                            isDeep -> lang.t("Hehe, makin kompak nih kita$n!", "Hehe, our rhythm keeps clicking$n!")
                            else -> lang.t("Lumayan menenangkan juga ya$n~", "Okay, that pat actually feels nice$n~")
                        },
                        subline = when {
                            isCoach -> lang.t(
                                "Ritme latihan kita sejalan. Kapan siap, kita tuntaskan target berikutnya.",
                                "Our rhythm is aligned. Whenever ready, execute the next target."
                            )
                            stage == BondStage.BONDED -> lang.t(
                                "Dari hari pertama sampai sekarang, senang banget bisa nemenin tiap progresmu.",
                                "From day one until now, love backing you through every session."
                            )
                            else -> lang.t(
                                "Otot butuh jeda, dan aku mulai terbiasa nemenin kamu latihan nih.",
                                "Muscles need recovery, and I'm really warming up to our sessions."
                            )
                        },
                        expression = MascotExpression.COZY
                    ),
                    mood = MascotMood.READY,
                    suggestedPose = if (isCoach) TimePhasePose.ZEN else TimePhasePose.COZY,
                    chirpVariant = "pet",
                    reasonTag = if (isDeep) "pet_bond" else "pet_calm"
                )
            )
            return out
        }

        // 3. Graded Annoyance Escalation (Level 1 ANNOYED -> Level 2 GRUMPY -> Level 3 SULKING)
        if (!s.isAutoContextEvent && s.timePhase != DayTimePhase.NIGHT && bio.annoyanceLevel >= 1) {
            when (bio.annoyanceLevel) {
                2 -> {
                    add(
                        score = 112,
                        d = PulseMindDecision(
                            nextBioState = bio,
                            line = MascotSpeechLine(
                                id = "mind_grumpy_${if (isCoach) "c" else "p"}",
                                headline = if (isCoach) {
                                    lang.t("Hentikan sekarang, $firstName!", "Stop tapping now, $firstName!")
                                } else {
                                    lang.t("Serius deh, mulai kesel beneran nih!", "Seriously, I'm getting really grumpy!")
                                },
                                subline = if (isCoach) {
                                    lang.t(
                                        "${s.tapBurstCount} ketukan tanpa tujuan membuang fokusmu. Pegang barbelmu.",
                                        "${s.tapBurstCount} pointless pokes waste mental focus. Hands back on the iron."
                                    )
                                } else {
                                    lang.t(
                                        "Udah ${s.tapBurstCount}x lho! Sekali lagi diterusin, aku beneran ngambek ya.",
                                        "That's ${s.tapBurstCount} pokes! One more streak like that and I'm going silent."
                                    )
                                },
                                expression = MascotExpression.GRUMPY
                            ),
                            mood = MascotMood.READY,
                            suggestedPose = null,
                            chirpVariant = "grumpy",
                            reasonTag = "annoyance_grumpy"
                        )
                    )
                    return out
                }
                1 -> {
                    add(
                        score = 104,
                        d = PulseMindDecision(
                            nextBioState = bio,
                            line = MascotSpeechLine(
                                id = "mind_annoyed_${if (isCoach) "c" else "p"}_${stage.name}",
                                headline = when {
                                    isCoach -> lang.t("Jari usil tidak mengangkat beban$n.", "Fidget taps don't move weight$n.")
                                    stage == BondStage.STRANGER -> lang.t("Permisi... tolong jangan diketuk terus ya.", "Excuse me... please stop poking repeatedly.")
                                    else -> lang.t("Hei! Jangan ditusuk-tusuk terus dong$n!", "Hey! Quit poking me like that$n!")
                                },
                                subline = when {
                                    isCoach -> lang.t(
                                        "Arahkan energimu ke set latihan, bukan ke layar.",
                                        "Channel that twitch energy into a clean set, not the glass."
                                    )
                                    stage == BondStage.STRANGER -> lang.t(
                                        "Kita baru kenal, agak risih rasanya kalau langsung diketuk berkali-kali.",
                                        "We barely met—rapid tapping gets irritating pretty quickly."
                                    )
                                    else -> lang.t(
                                        "Kalau butuh info latihan tanya aja sekali, jangan dijadiin samsak dong.",
                                        "Tap once if you want a check-in, I'm not a speed bag!"
                                    )
                                },
                                expression = MascotExpression.ANNOYED
                            ),
                            mood = MascotMood.READY,
                            suggestedPose = null,
                            chirpVariant = "annoyed",
                            reasonTag = "annoyance_mild"
                        )
                    )
                    return out
                }
            }
        }

        // 4. Active Timer / Rest Timer live priority
        if (!s.runningExerciseName.isNullOrBlank()) {
            add(
                score = 98,
                d = PulseMindDecision(
                    nextBioState = bio,
                    line = MascotSpeechLine(
                        id = "mind_active_timer",
                        headline = lang.t("Timer ${s.runningExerciseName} berjalan!", "${s.runningExerciseName} timer is live!"),
                        subline = if (isCoach) {
                            lang.t("Kunci napas & jaga postur sampai detik terakhir.", "Brace core and hold strict posture until zero.")
                        } else {
                            lang.t("Aku ikut pantau waktunya di sini, tahan terus$n!", "Counting every second right here with you—hold strong$n!")
                        },
                        expression = MascotExpression.FOCUSED
                    ),
                    mood = MascotMood.TIMER_ACTIVE,
                    suggestedPose = TimePhasePose.FLEX,
                    chirpVariant = "starting",
                    reasonTag = "active_timer"
                )
            )
        } else if (s.restRemainingSec > 0 && !s.isAutoContextEvent) {
            val fmt = GymModelHelpers.formatRestDuration(s.restRemainingSec)
            add(
                score = 92,
                d = PulseMindDecision(
                    nextBioState = bio,
                    line = MascotSpeechLine(
                        id = "mind_rest_timer",
                        headline = lang.t("Sisa istirahat $fmt", "$fmt rest left"),
                        subline = if (isCoach) {
                            lang.t("Turunkan detak jantung perlahan, bersiap ke set berikutnya.", "Slow heart rate cleanly and prepare grip for the next set.")
                        } else {
                            lang.t("Minum air dulu biar performa set berikutnya tetap maksimal!", "Sip some water so your next set hits fresh!")
                        },
                        expression = MascotExpression.CHEERFUL
                    ),
                    mood = MascotMood.REST,
                    suggestedPose = TimePhasePose.HYDRATE,
                    chirpVariant = "rest",
                    reasonTag = "rest_timer"
                )
            )
        }

        // 5. Nighttime low-energy reaction
        if (s.timePhase == DayTimePhase.NIGHT && s.completedSets == 0 && s.restRemainingSec <= 0 && !s.isAutoContextEvent) {
            add(
                score = 90,
                d = PulseMindDecision(
                    nextBioState = bio,
                    line = MascotSpeechLine(
                        id = "mind_night_sleepy",
                        headline = if (isCoach) {
                            lang.t("Sudah larut$n — prioritaskan pemulihan.", "Late hour$n — prioritize recovery.")
                        } else {
                            lang.t("Hoaam... udah malam nih$n.", "Yaaawn... it's getting late$n.")
                        },
                        subline = if (isCoach) {
                            lang.t("Otot bertumbuh saat kamu tidur nyenyak.", "Muscle adapts while you sleep deeply.")
                        } else {
                            lang.t("Mataku udah berat... besok kita lanjut lagi ya.", "Eyes getting heavy... let's crush tomorrow rested.")
                        },
                        expression = MascotExpression.SLEEPY
                    ),
                    mood = MascotMood.READY,
                    suggestedPose = if (s.tapBurstCount >= 2) TimePhasePose.MOONLIT else TimePhasePose.YAWN,
                    chirpVariant = "night",
                    reasonTag = "night_sleepy"
                )
            )
            return out
        }

        // 6. Full Tab + Sub-View Contextual Awareness
        val subViewWeight = if (s.isAutoContextEvent) 105 else 86
        when (s.activeTab) {
            AppTab.STATS, AppTab.HISTORY -> {
                when (s.subViewTag) {
                    "charts_pr" -> {
                        val pr = s.topPr
                        val prName = s.recentPrName ?: pr?.name
                        if (pr != null && prName != null) {
                            val statStr = if (pr.bestEst1RmKg > 0.0) {
                                "Est. 1RM ${GymModelHelpers.formatWeight(pr.bestEst1RmKg)} kg"
                            } else if (pr.bestDurationSeconds > 0) {
                                GymModelHelpers.formatCompactDuration(pr.bestDurationSeconds, lang)
                            } else {
                                "${pr.bestReps} rep"
                            }
                            add(
                                score = subViewWeight + 6,
                                d = PulseMindDecision(
                                    nextBioState = bio,
                                    line = MascotSpeechLine(
                                        id = "mind_sub_charts_pr_data",
                                        headline = lang.t("Rekor Terbaikmu: $prName!", "Top Record: $prName!"),
                                        subline = if (s.recentPrName != null) {
                                            lang.t(
                                                "Ada PR baru minggu ini ($statStr)! Grafik progresmu kelihatan menanjak.",
                                                "Fresh PR this week ($statStr)! Your strength curve is climbing."
                                            )
                                        } else {
                                            lang.t(
                                                "Angka puncakmu di $statStr. Pilih gerakan di grafik buat cek tren detailnya.",
                                                "Peak mark sits at $statStr. Pick any movement to inspect its curve."
                                            )
                                        },
                                        expression = MascotExpression.IMPRESSED
                                    ),
                                    mood = MascotMood.MILESTONE,
                                    suggestedPose = TimePhasePose.SPARKLE,
                                    chirpVariant = "impressed",
                                    reasonTag = "sub_charts_pr"
                                )
                            )
                        } else {
                            add(
                                score = subViewWeight,
                                d = PulseMindDecision(
                                    nextBioState = bio,
                                    line = MascotSpeechLine(
                                        id = "mind_sub_charts_pr_empty",
                                        headline = lang.t("Papan Rekor & Grafik siap mencatat!", "PR Board & Charts ready!"),
                                        subline = lang.t(
                                            "Selesaikan beberapa sesi beban atau timer untuk melihat kurva Est. 1RM dan PR pertamamu.",
                                            "Complete a few weighted or timed sessions to unlock your 1RM curve and first PRs."
                                        ),
                                        expression = MascotExpression.CURIOUS
                                    ),
                                    mood = MascotMood.READY,
                                    suggestedPose = TimePhasePose.CURIOUS,
                                    chirpVariant = "ready",
                                    reasonTag = "sub_charts_pr_empty"
                                )
                            )
                        }
                    }

                    "muscle_analytics" -> {
                        val under = s.undertrainedMuscle
                        val dom = s.dominantMuscle
                        val ratio = s.pushPullRatio
                        val headline = if (dom != null) {
                            lang.t(
                                "Otot Paling Aktif: ${dom.label(lang)}",
                                "Most Active Muscle: ${dom.label(lang)}"
                            )
                        } else {
                            lang.t("Membaca Peta Panas Otot...", "Reading Muscle Heatmap...")
                        }
                        val subline = when {
                            under != null -> lang.t(
                                "Otot ${under.label(lang)} terlihat paling sedikit set-nya pada periode ini — bisa ditambah minggu depan.",
                                "${under.label(lang)} has the fewest sets in this window — consider adding volume next week."
                            )
                            ratio != null && ratio > 1.45f -> lang.t(
                                "Volume Push lebih tinggi dari Pull. Tambah gerakan tarik agar bahu tetap seimbang.",
                                "Push sets outpace Pull. Adding extra pulling keeps shoulders balanced."
                            )
                            else -> lang.t(
                                "Ketuk bagian otot pada anatomi depan atau belakang untuk melihat rincian set & volumenya.",
                                "Tap any muscle group on the front/back anatomy to inspect sets and volume."
                            )
                        }
                        add(
                            score = subViewWeight + 6,
                            d = PulseMindDecision(
                                nextBioState = bio,
                                line = MascotSpeechLine(
                                    id = "mind_sub_muscle_analytics",
                                    headline = headline,
                                    subline = subline,
                                    expression = if (under != null) MascotExpression.FOCUSED else MascotExpression.CURIOUS
                                ),
                                mood = MascotMood.READY,
                                suggestedPose = TimePhasePose.CURIOUS,
                                chirpVariant = "ready",
                                reasonTag = "sub_muscle_analytics"
                            )
                        )
                    }

                    else -> {
                        val totalDone = s.workoutHistory.count {
                            it.completed || it.entries.any { e -> e.sets.any { st -> st.completed } }
                        }
                        add(
                            score = subViewWeight,
                            d = PulseMindDecision(
                                nextBioState = bio,
                                line = MascotSpeechLine(
                                    id = if (s.activeTab == AppTab.STATS) "mind_tab_stats" else "mind_tab_history",
                                    headline = lang.t("Sudah $totalDone sesi tercatat!", "$totalDone sessions logged!"),
                                    subline = if (s.weeklyStreak >= 2) {
                                        lang.t(
                                            "Streak ${s.weeklyStreak} minggu aktif — bukti nyata konsistensimu.",
                                            "${s.weeklyStreak}-week streak running — real proof of consistency."
                                        )
                                    } else {
                                        lang.t(
                                            "Cek kalender riwayat untuk rincian sesi atau buka tab Statistik untuk grafik & PR.",
                                            "Tap any calendar date for session details, or open Stats for charts & PRs."
                                        )
                                    },
                                    expression = if (totalDone > 0) MascotExpression.PROUD else MascotExpression.CURIOUS
                                ),
                                mood = if (totalDone > 0) MascotMood.MILESTONE else MascotMood.READY,
                                suggestedPose = TimePhasePose.SPARKLE,
                                chirpVariant = if (totalDone > 0) "milestone" else "ready",
                                reasonTag = if (s.activeTab == AppTab.STATS) "tab_stats" else "tab_history"
                            )
                        )
                    }
                }
            }

            AppTab.SCHEDULE -> {
                val gymDays = s.workoutHistory.size
                add(
                    score = subViewWeight,
                    d = PulseMindDecision(
                        nextBioState = bio,
                        line = MascotSpeechLine(
                            id = "mind_tab_schedule",
                            headline = if (isCoach) {
                                lang.t("Mengatur split mingguan, $firstName?", "Dialing in the weekly split, $firstName?")
                            } else {
                                lang.t("Lagi atur jadwal mingguan ya$n?", "Planning your training week$n?")
                            },
                            subline = lang.t(
                                "Pastikan ada jeda pemulihan di antara otot besar ($gymDays sesi tercatat sejauh ini).",
                                "Leave recovery space between heavy muscle groups ($gymDays logged sessions so far)."
                            ),
                            expression = if (stage == BondStage.STRANGER) MascotExpression.GUARDED else MascotExpression.CURIOUS
                        ),
                        mood = MascotMood.READY,
                        suggestedPose = TimePhasePose.CURIOUS,
                        chirpVariant = "ready",
                        reasonTag = "tab_schedule"
                    )
                )
            }

            AppTab.EXERCISES -> {
                val isLibrary = s.subViewTag == "library"
                add(
                    score = subViewWeight,
                    d = PulseMindDecision(
                        nextBioState = bio,
                        line = MascotSpeechLine(
                            id = if (isLibrary) "mind_sub_library" else "mind_tab_exercises",
                            headline = if (isLibrary) {
                                lang.t("Jelajah Katalog Gerakan & Anatomi!", "Browsing Exercise Library & Anatomy!")
                            } else {
                                lang.t("Memilih variasi gerakan$n?", "Scouting movements$n?")
                            },
                            subline = lang.t(
                                "Cek otot utama di diagram tubuh supaya target latihanmu tepat sasaran.",
                                "Check the highlighted muscles on the body map so every movement fits your split."
                            ),
                            expression = MascotExpression.CURIOUS
                        ),
                        mood = MascotMood.READY,
                        suggestedPose = TimePhasePose.CURIOUS,
                        chirpVariant = "ready",
                        reasonTag = if (isLibrary) "sub_library" else "tab_exercises"
                    )
                )
            }

            AppTab.SETTINGS -> {
                val catHeadline = when (s.subViewTag) {
                    "THEME" -> lang.t("Lagi eksperimen Tema & Warna UI?", "Experimenting with Theme & Palette?")
                    "ALARM" -> lang.t("Mengatur pengingat & nada alarm latihan?", "Tuning workout alarms & ringtones?")
                    "CONFIGURATION" -> lang.t("Menyesuaikan kepribadian & suaraku ya?", "Tuning my personality and voice?")
                    "PROFILE" -> lang.t("Cek profil & mode penyimpanan data.", "Reviewing profile & storage sync.")
                    else -> lang.t("Sesuaikan preferensi Velolift!", "Customizing your Velolift setup!")
                }
                add(
                    score = subViewWeight,
                    d = PulseMindDecision(
                        nextBioState = bio,
                        line = MascotSpeechLine(
                            id = "mind_tab_settings_${s.subViewTag ?: "hub"}",
                            headline = catHeadline,
                            subline = if (stage == BondStage.STRANGER) {
                                lang.t(
                                    "Silakan atur supaya nyaman dipakai saat sesi latihan nanti.",
                                    "Adjust things so everything feels clear for your upcoming sessions."
                                )
                            } else {
                                lang.t(
                                    "Aku langsung menyesuaikan gaya bicara & tampilanku mengikuti pilihanmu.",
                                    "I adapt my vibe and appearance right alongside whatever setup you pick."
                                )
                            },
                            expression = if (stage == BondStage.STRANGER) MascotExpression.CURIOUS else MascotExpression.CHEERFUL
                        ),
                        mood = MascotMood.READY,
                        suggestedPose = TimePhasePose.WINK,
                        chirpVariant = "ready",
                        reasonTag = "tab_settings_${s.subViewTag ?: "hub"}"
                    )
                )
            }

            AppTab.WORKOUT -> {
                if (s.isAutoContextEvent) {
                    val remaining = (s.totalSets - s.completedSets).coerceAtLeast(0)
                    add(
                        score = subViewWeight,
                        d = PulseMindDecision(
                            nextBioState = bio,
                            line = MascotSpeechLine(
                                id = "mind_tab_workout_enter",
                                headline = if (s.totalSets == 0) {
                                    lang.t("Sesi siap dimulai!", "Session ready to roll!")
                                } else if (remaining == 0) {
                                    lang.t("Semua set hari ini sudah tuntas!", "All sets done for today!")
                                } else {
                                    lang.t("Mode Latihan aktif — sisa $remaining set.", "Workout active — $remaining sets left.")
                                },
                                subline = if (isCoach) {
                                    lang.t("Kontrol tempo turun, jaga napas, dan catat beban sebenarnya.", "Control the eccentric, lock breathing, log honest numbers.")
                                } else {
                                    lang.t("Fokus satu set demi satu set — aku pantau di pojok sini.", "One clean set at a time — I'm right here tracking with you.")
                                },
                                expression = if (remaining == 0 && s.totalSets > 0) MascotExpression.PROUD else MascotExpression.FOCUSED
                            ),
                            mood = if (remaining == 0 && s.totalSets > 0) MascotMood.CELEBRATE else MascotMood.READY,
                            suggestedPose = TimePhasePose.FLEX,
                            chirpVariant = "ready",
                            reasonTag = "tab_workout"
                        )
                    )
                }
            }

            AppTab.TODAY -> Unit
        }

        // 7. Workout progress awareness
        if (s.totalSets > 0 && s.completedSets > 0) {
            val pct = (s.completedSets * 100) / s.totalSets
            when {
                s.completedSets >= s.totalSets -> add(
                    score = 84,
                    d = PulseMindDecision(
                        nextBioState = bio,
                        line = MascotSpeechLine(
                            id = "mind_all_done",
                            headline = if (isCoach) {
                                lang.t("Semua ${s.totalSets} set tuntas$n. Disiplin solid!", "All ${s.totalSets} sets cleared$n. Solid discipline!")
                            } else {
                                lang.t("Yeay! Semua ${s.totalSets} set selesai semua$n!", "Woohoo! All ${s.totalSets} sets finished$n!")
                            },
                            subline = lang.t(
                                "Waktunya pendinginan, hidrasi, dan pemulihan otot.",
                                "Time to cool down, hydrate, and refuel."
                            ),
                            expression = MascotExpression.PROUD
                        ),
                        mood = MascotMood.CELEBRATE,
                        suggestedPose = TimePhasePose.SPARKLE,
                        chirpVariant = "celebrate",
                        reasonTag = "session_done"
                    )
                )
                pct >= 75 -> add(
                    score = 80,
                    d = PulseMindDecision(
                        nextBioState = bio,
                        line = MascotSpeechLine(
                            id = "mind_near_finish",
                            headline = lang.t("Tinggal sedikit lagi ($pct%)!", "Almost at the finish ($pct%)!"),
                            subline = if (isCoach) {
                                lang.t("Sisa ${s.totalSets - s.completedSets} set. Tutup dengan teknik bersih.", "${s.totalSets - s.completedSets} sets left. Finish with strict form.")
                            } else {
                                lang.t("Sisa ${s.totalSets - s.completedSets} set terakhir — selesaikan dengan rapi!", "Just ${s.totalSets - s.completedSets} left—bring it home clean!")
                            },
                            expression = MascotExpression.ENERGETIC
                        ),
                        mood = MascotMood.MILESTONE,
                        suggestedPose = TimePhasePose.BEAST,
                        chirpVariant = "milestone",
                        reasonTag = "session_finish_push"
                    )
                )
                else -> add(
                    score = 74,
                    d = PulseMindDecision(
                        nextBioState = bio,
                        line = MascotSpeechLine(
                            id = "mind_mid_session",
                            headline = lang.t("Momentum stabil: ${s.completedSets}/${s.totalSets} set", "Steady pace: ${s.completedSets}/${s.totalSets} sets"),
                            subline = lang.t(
                                "Kualitas tiap repetisi jauh lebih berarti daripada buru-buru.",
                                "Clean rep quality wins over rushing."
                            ),
                            expression = MascotExpression.FOCUSED
                        ),
                        mood = MascotMood.CLAP,
                        suggestedPose = TimePhasePose.STRETCH,
                        chirpVariant = "clap",
                        reasonTag = "session_mid"
                    )
                )
            }
        }

        // 8. Bond-Stage-aware personal greeting & history deduction
        when (stage) {
            BondStage.STRANGER -> {
                add(
                    score = 78,
                    d = PulseMindDecision(
                        nextBioState = bio,
                        line = MascotSpeechLine(
                            id = "mind_stranger_intro_${if (isCoach) "c" else "p"}",
                            headline = if (isCoach) {
                                lang.t("Halo$n. Saya Pulse, pemantau disiplin latihanmu.", "Hello$n. I'm Pulse, your training discipline monitor.")
                            } else {
                                lang.t("Hai$n... aku Pulse. Baru kenalan ya kita?", "Hi$n... I'm Pulse. Just getting to know each other?")
                            },
                            subline = if (isCoach) {
                                lang.t(
                                    "Tunjukkan konsistensimu di set latihan, baru kita bicara lebih jauh.",
                                    "Prove consistency on the training floor, and we'll build trust from there."
                                )
                            } else {
                                lang.t(
                                    "Aku agak jaga jarak di awal biar nggak sok akrab—sering latihan bareng nanti kita makin nyambung!",
                                    "I keep a polite distance at first—complete sessions together and we'll warm up naturally!"
                                )
                            },
                            expression = MascotExpression.GUARDED
                        ),
                        mood = MascotMood.READY,
                        suggestedPose = TimePhasePose.CURIOUS,
                        chirpVariant = "guarded",
                        reasonTag = "bond_stranger_intro"
                    )
                )
            }
            BondStage.ACQUAINTANCE -> {
                add(
                    score = 70,
                    d = PulseMindDecision(
                        nextBioState = bio,
                        line = MascotSpeechLine(
                            id = "mind_acquaintance_checkin_${if (isCoach) "c" else "p"}",
                            headline = if (isCoach) {
                                lang.t("Mulai terbentuk ritme, $firstName.", "Your rhythm is taking shape, $firstName.")
                            } else {
                                lang.t("Senang lihat kamu balik lagi$n!", "Good to see you back again$n!")
                            },
                            subline = lang.t(
                                "Aku mulai hapal pola latihanmu. Lanjutkan satu sesi lagi hari ini.",
                                "I'm starting to learn your training habits. Let's stack another clean session."
                            ),
                            expression = MascotExpression.CURIOUS
                        ),
                        mood = MascotMood.READY,
                        suggestedPose = TimePhasePose.PERK,
                        chirpVariant = "ready",
                        reasonTag = "bond_acquaintance"
                    )
                )
            }
            BondStage.PARTNER, BondStage.BONDED -> {
                add(
                    score = 68,
                    d = PulseMindDecision(
                        nextBioState = bio,
                        line = MascotSpeechLine(
                            id = "mind_partner_checkin_${stage.name}_${if (isCoach) "c" else "p"}",
                            headline = if (isCoach) {
                                lang.t("Rekan solid di arena, $firstName.", "Locked in with you, $firstName.")
                            } else if (stage == BondStage.BONDED) {
                                lang.t("Partner andalan udah hadir nih$n!", "My favorite training partner is here$n!")
                            } else {
                                lang.t("Udah siap gas bareng lagi$n?", "Ready to crush it together again$n?")
                            },
                            subline = if (s.topPr != null) {
                                val pr = s.topPr
                                lang.t(
                                    "Ingat rekor ${pr.name} kita — setiap sesi teratur selalu bawa peluang PR baru.",
                                    "Keep that ${pr.name} standard in mind—consistent work keeps pushing PRs higher."
                                )
                            } else {
                                lang.t(
                                    "Aku sudah sangat paham ritme kamu—kapan mau mulai, tinggal ketuk mulai!",
                                    "I know your groove well by now—whenever you're set, let's roll!"
                                )
                            },
                            expression = if (stage == BondStage.BONDED) MascotExpression.PROUD else MascotExpression.CHEERFUL
                        ),
                        mood = MascotMood.READY,
                        suggestedPose = TimePhasePose.SPARKLE,
                        chirpVariant = "ready",
                        reasonTag = "bond_partner"
                    )
                )
            }
        }

        // 9. History comeback gap & streak
        val daysGap = computeDaysSinceLastSession(s.workoutHistory, s.nowMs)
        if (daysGap != null && daysGap >= 3 && s.completedSets == 0) {
            add(
                score = 72,
                d = PulseMindDecision(
                    nextBioState = bio,
                    line = MascotSpeechLine(
                        id = "mind_comeback_gap_$daysGap",
                        headline = if (isCoach) {
                            lang.t("Kembali setelah $daysGap hari jeda$n.", "Back after $daysGap days away$n.")
                        } else {
                            lang.t("Lama nggak ketemu ($daysGap hari)$n!", "Been $daysGap days since last session$n!")
                        },
                        subline = if (isCoach) {
                            lang.t("Tambahkan 1 set pemanasan ekstra agar sendi beradaptasi mulus.", "Add an extra warmup set today so joints reacclimate cleanly.")
                        } else {
                            lang.t("Nggak apa sempat rehat — yang penting hari ini mulai gerak lagi!", "Breaks happen—what matters is showing up right now!")
                        },
                        expression = MascotExpression.CHEERFUL
                    ),
                    mood = MascotMood.READY,
                    suggestedPose = TimePhasePose.STRETCH,
                    chirpVariant = "ready",
                    reasonTag = "comeback_gap"
                )
            )
        } else if (s.weeklyStreak >= 2) {
            add(
                score = 71,
                d = PulseMindDecision(
                    nextBioState = bio,
                    line = MascotSpeechLine(
                        id = "mind_streak_${s.weeklyStreak}",
                        headline = lang.t("Streak ${s.weeklyStreak} minggu menyala$n!", "${s.weeklyStreak}-week streak going strong$n!"),
                        subline = lang.t(
                            "Konsistensi mingguanmu benar-benar terjaga.",
                            "Your weekly consistency is seriously dialed in."
                        ),
                        expression = MascotExpression.PROUD
                    ),
                    mood = MascotMood.MILESTONE,
                    suggestedPose = TimePhasePose.SALUTE,
                    chirpVariant = "milestone",
                    reasonTag = "streak_pride"
                )
            )
        }

        // 10. Schedule / Muscle Focus Awareness fallback
        val sched = s.todaySchedule
        if (sched != null && !sched.isGymDay) {
            add(
                score = 62,
                d = PulseMindDecision(
                    nextBioState = bio,
                    line = MascotSpeechLine(
                        id = "mind_rest_day",
                        headline = lang.t("Hari ini jadwal Istirahat & Pemulihan$n", "Active Rest & Recovery today$n"),
                        subline = lang.t(
                            "Jalan santai, hidrasi cukup, dan tidur nyenyak ikut membangun ototmu.",
                            "Light walking, hydration, and good sleep rebuild your muscles stronger."
                        ),
                        expression = MascotExpression.CALM
                    ),
                    mood = MascotMood.RESTDAY,
                    suggestedPose = TimePhasePose.HYDRATE,
                    chirpVariant = "restday",
                    reasonTag = "rest_day"
                )
            )
        } else if (sched != null && sched.exercises.isNotEmpty()) {
            val domMuscle = sched.exercises
                .groupingBy { it.muscleGroup }
                .eachCount()
                .maxByOrNull { it.value }
                ?.key
            val focus = sched.focusTitle.ifBlank { s.todayDayKey.label(lang) }
            add(
                score = 64,
                d = PulseMindDecision(
                    nextBioState = bio,
                    line = MascotSpeechLine(
                        id = "mind_focus_${domMuscle?.name ?: "GEN"}",
                        headline = lang.t("Jadwal ${s.todayDayKey.label(lang)}: $focus", "${s.todayDayKey.label(lang)}'s plan: $focus"),
                        subline = muscleFocusHint(domMuscle, sched.exercises.size, lang),
                        expression = if (stage == BondStage.STRANGER) MascotExpression.FOCUSED else MascotExpression.ENERGETIC
                    ),
                    mood = MascotMood.READY,
                    suggestedPose = if (s.timePhase == DayTimePhase.MORNING) TimePhasePose.PERK else TimePhasePose.FLEX,
                    chirpVariant = "ready",
                    reasonTag = "focus_advice"
                )
            )
        }

        // 11. Guaranteed baseline fallback
        add(
            score = 50,
            d = PulseMindDecision(
                nextBioState = bio,
                line = MascotSpeechLine(
                    id = "mind_curious_check_${if (isCoach) "c" else "p"}",
                    headline = if (isCoach) {
                        lang.t("Siap eksekusi hari ini$n?", "Ready to execute today$n?")
                    } else {
                        lang.t("Lagi mantau target latihan kita$n!", "Checking in on our workout goals$n!")
                    },
                    subline = lang.t(
                        "Ketuk mulai kapan pun kamu siap masuk ke set pertama.",
                        "Jump in whenever you're ready for your first set."
                    ),
                    expression = MascotExpression.CURIOUS
                ),
                mood = MascotMood.READY,
                suggestedPose = TimePhasePose.CURIOUS,
                chirpVariant = "ready",
                reasonTag = "curiosity_chat"
            )
        )

        return out
    }

    private fun muscleFocusHint(
        muscle: MuscleGroup?,
        exerciseCount: Int,
        lang: AppLanguage
    ): String = when (muscle) {
        MuscleGroup.DADA, MuscleGroup.BAHU ->
            lang.t("Fokus dorong (Push) — jaga bahu tetap stabil di tiap repetisi.", "Push focus—keep shoulders packed and stable on every rep.")
        MuscleGroup.PUNGGUNG ->
            lang.t("Hari tarik (Pull) — rasakan kontraksi punggung lewat dorongan siku.", "Pull session—drive through your elbows and squeeze the back.")
        MuscleGroup.KAKI ->
            lang.t("Hari kaki! Pemanasan pinggul & lutut dulu sebelum beban utama.", "Leg day! Mobilize hips and knees well before loading heavy.")
        MuscleGroup.LENGAN ->
            lang.t("Sesi Lengan — kontrol fase turun untuk kontraksi maksimal.", "Arm focus—control the eccentric for maximum tension.")
        MuscleGroup.CORE ->
            lang.t("Sesi Core — kunci napas dan jaga ketegangan perut konstan.", "Core work—brace breathing and hold steady tension.")
        MuscleGroup.KARDIO, null ->
            lang.t("Pemanasan singkat dulu lalu jaga tempo stabil di $exerciseCount gerakan.", "Warm up briefly, then hold crisp pacing across $exerciseCount movements.")
    }

    private fun annoyanceToLevel(annoyance: Float): Int = when {
        annoyance >= 0.88f -> 3
        annoyance >= 0.62f -> 2
        annoyance >= 0.34f -> 1
        else -> 0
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
