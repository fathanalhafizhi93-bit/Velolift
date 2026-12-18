package com.fathan.ironpulse.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import com.fathan.ironpulse.ui.theme.IronPulseIconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.BodyMetricKind
import com.fathan.ironpulse.model.BodyMetricsEvaluator
import com.fathan.ironpulse.model.ClockFormat
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.DaySchedule
import com.fathan.ironpulse.model.DayTimePhase
import com.fathan.ironpulse.model.ExerciseTrackingMode
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.UiTheme
import com.fathan.ironpulse.model.WorkoutLog
import com.fathan.ironpulse.ui.components.AnimatedMetricText
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.IronPulseMotion
import com.fathan.ironpulse.ui.components.LiveFluidClockSlot
import com.fathan.ironpulse.ui.components.LocalThemeMotionSpec
import com.fathan.ironpulse.ui.components.OrbBoundsHolder
import com.fathan.ironpulse.ui.components.PolishedEmptyStateCard
import com.fathan.ironpulse.ui.components.StartWorkoutCtaCard
import com.fathan.ironpulse.ui.components.ThemedIcon
import com.fathan.ironpulse.ui.components.TodayMascot
import com.fathan.ironpulse.ui.components.TutorialSpotlightTarget
import com.fathan.ironpulse.ui.components.staggeredCardEntrance
import com.fathan.ironpulse.ui.components.tactilePress
import com.fathan.ironpulse.ui.components.tutorialSpotlightTarget
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseThemeTokens
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.LocalTabActive
import com.fathan.ironpulse.ui.theme.LocalTabSettled
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.viewmodel.IronPulseUiState
import com.fathan.ironpulse.ui.viewmodel.MascotEyeState
import com.fathan.ironpulse.ui.viewmodel.RestTimerDisplayState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TodayScreen(
    state: IronPulseUiState,
    listState: LazyListState,
    contentPadding: PaddingValues,
    clockSecondsFlow: StateFlow<Long>,
    restTimerFlow: StateFlow<RestTimerDisplayState>,
    mascotEyeFlow: StateFlow<MascotEyeState>,
    homeOrbAlphaProvider: () -> Float = { 1f },
    homeOrbAnimActive: Boolean = true,
    homeOrbAnimActiveProvider: (() -> Boolean)? = null,
    homeOrbBoundsHolder: OrbBoundsHolder? = null,
    homeLandingTick: Int = 0,
    homeLandingTickState: State<Int>? = null,
    isMascotVoiceSpeaking: Boolean = false,
    onMascotSpeechRevealFinished: (Int) -> Unit = {},
    onTapMascot: () -> Unit,
    onPetMascot: () -> Unit = {},
    onReplayMascotVoice: () -> Unit,
    onStartRestPreset: (Int, String?) -> Unit = { _, _ -> },
    onSelectRestPreset: ((Int, String?) -> Unit)? = null,
    onToggleRestPauseOrStart: () -> Unit,
    onAdjustRest: (Int) -> Unit,
    onResetRest: () -> Unit,
    onOpenWorkout: (String?) -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenExercisesForDay: (DayKey) -> Unit,
    onOpenBodyTracker: (() -> Unit)? = null
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val tabActive = LocalTabActive.current
    val secUnit = lang.t("d", "s")
    val activeSchedule = state.schedules[state.todayDayKey]
    val dayLabel = state.todayDayKey.label(lang)
    val todayEntries = state.effectiveTodayEntries
    val specById = remember(activeSchedule?.exercises) {
        activeSchedule?.exercises?.associateBy { it.id } ?: emptyMap()
    }

    val summary = remember(todayEntries, specById) {
        var total = 0
        var done = 0
        var volume = 0.0
        var timedSecs = 0
        for (entry in todayEntries) {
            val spec = specById[entry.exerciseId]
            val mode = spec?.trackingMode ?: entry.trackingMode
            val usesWeight = GymModelHelpers.resolveUsesWeight(
                usesWeight = entry.usesWeight,
                trackingMode = mode,
                targetWeightKg = spec?.targetWeightKg ?: entry.sets.firstOrNull()?.weightKg ?: 0.0,
                equipment = spec?.equipment
            )
            for (s in entry.sets) {
                total += 1
                if (s.completed) {
                    done += 1
                    if (mode == ExerciseTrackingMode.TIMER) {
                        timedSecs += s.durationSeconds.coerceAtLeast(0)
                    } else if (usesWeight) {
                        volume += s.weightKg.coerceAtLeast(0.0) * s.reps.coerceAtLeast(0)
                    }
                }
            }
        }
        val pct = if (total > 0) (done * 100) / total else 0
        TodayProgressStats(total, done, volume.toInt(), timedSecs, pct)
    }

    val startBtnLabel = when {
        summary.totalSets > 0 && summary.completedSets == summary.totalSets ->
            lang.t("Lihat / Ubah Set Latihan", "Review Workout Sets")
        summary.completedSets > 0 ->
            lang.t("Lanjutkan Latihan", "Continue Workout")
        else ->
            lang.t("Mulai Latihan", "Start Workout")
    }

    val numberFormat = remember(lang) {
        NumberFormat.getIntegerInstance(if (lang == AppLanguage.EN) Locale.US else Locale.forLanguageTag("id-ID"))
    }
    val bodyCheckInSummary = remember(state.bodyMetrics, state.bodyProfile.safeHeightCm, state.todayDateKey) {
        BodyMetricsEvaluator.evaluateSummary(
            entries = state.bodyMetrics,
            kind = BodyMetricKind.WEIGHT,
            period = com.fathan.ironpulse.model.AnalyticsPeriod.ALL_TIME,
            profileHeightCm = state.bodyProfile.safeHeightCm,
            todayDateKey = state.todayDateKey
        )
    }
    val needsBodyCheckIn = onOpenBodyTracker != null &&
        (bodyCheckInSummary.totalEntries == 0 || (bodyCheckInSummary.daysSinceLastLog ?: 0) >= 7)

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWideToday = maxWidth >= 720.dp
        val contentMaxWidth = if (isWideToday) 920.dp else 640.dp

        // Quarter-circle ringed phase atmosphere anchored at top-right corner fading smoothly into the canvas
        HeroAnimatedAtmosphereLayer(
            modifier = Modifier
                .fillMaxWidth()
                .height(236.dp)
                .align(Alignment.TopCenter)
                .graphicsLayer {
                    translationY = if (listState.firstVisibleItemIndex == 0) {
                        -listState.firstVisibleItemScrollOffset.toFloat()
                    } else {
                        -2000f
                    }
                },
            noAnim = noAnim,
            fadeBottomEdge = true
        )

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                start = if (isWideToday) 24.dp else 16.dp,
                end = if (isWideToday) 24.dp else 16.dp,
                top = contentPadding.calculateTopPadding() + 14.dp,
                bottom = contentPadding.calculateBottomPadding() + 92.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .widthIn(max = contentMaxWidth)
                .fillMaxSize()
                .testTag("today_list")
        ) {
        // 1. BORDERLESS EDITORIAL HERO (Clock + Date + Phase/Alarm Chips framed by quarter-circle ringed phase backdrop)
        item(key = "hero_banner", contentType = "hero") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredCardEntrance(0, active = tabActive, disabledByPerf = noAnim)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TodayLongDateLabel(
                        clockSecondsFlow = clockSecondsFlow,
                        lang = lang,
                        accentColor = tokens.accentTextColor,
                        monoFont = tokens.fontPack.monoFont
                    )
                    LiveFluidClockSlot(
                        clockSecondsFlow = clockSecondsFlow,
                        clockFormat = tokens.clockFormat,
                        lang = lang,
                        heroShowcase = true,
                        heroScale = 1.14f
                    )
                }

                val alarmText = if (activeSchedule?.isGymDay == true) {
                    val fmt = GymModelHelpers.formatAlarmTime(activeSchedule.alarmTime, tokens.clockFormat, lang)
                    if (activeSchedule.alarmEnabled) {
                        "${lang.t("Alarm", "Alarm")} $fmt"
                    } else {
                        "$fmt (${lang.t("Mati", "Off")})"
                    }
                } else {
                    lang.t("Hari Istirahat", "Rest Day")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = state.timePhase.label(lang),
                        fontFamily = tokens.fontPack.bodyFont,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = tokens.accentTextColor
                    )
                    Text(
                        text = "·",
                        fontSize = 12.5.sp,
                        color = tokens.mutedTextColor
                    )
                    ThemedIcon(
                        icon = IronPulseIcon.NOTIFICATIONS,
                        contentDescription = null,
                        tint = tokens.mutedTextColor,
                        size = 13.dp
                    )
                    Text(
                        text = alarmText,
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = tokens.palette.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 2. ASYMMETRIC BENTO GRID: FOCUS + KPIs TILE (LEFT) | RADIAL RING + STREAK TILE (RIGHT)
        item(key = "bento_focus_row", contentType = "bento_focus") {
            val isGymWithMoves = activeSchedule?.isGymDay == true && activeSchedule.exercises.isNotEmpty()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max)
                    .staggeredCardEntrance(1, active = tabActive, disabledByPerf = noAnim),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.38f)
                        .fillMaxHeight()
                        .ironGlassSurface(tokens = tokens)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = lang.t("Fokus Hari Ini", "Today's Focus"),
                            fontFamily = tokens.fontPack.bodyFont,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = tokens.accentTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (activeSchedule?.isGymDay == true) {
                                activeSchedule.focusTitle
                            } else {
                                lang.t("Hari Istirahat", "Rest Day")
                            },
                            fontFamily = tokens.fontPack.displayFont,
                            fontSize = 20.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.4).sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = tokens.palette.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (isGymWithMoves) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CockpitCompactKpiPill(
                                label = lang.t("Set", "Sets"),
                                value = "${summary.completedSets}/${summary.totalSets}",
                                valueColor = if (summary.progressPct == 100) tokens.successColor else tokens.palette.onSurface,
                                tokens = tokens,
                                modifier = Modifier.weight(0.84f)
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(26.dp)
                                    .background(tokens.dividerColor)
                            )
                            val showTimed = summary.totalTimedSeconds > 0 && summary.totalVolumeKg == 0
                            CockpitCompactKpiPill(
                                label = if (showTimed) lang.t("Durasi", "Timed") else lang.t("Volume", "Volume"),
                                value = if (showTimed) {
                                    GymModelHelpers.formatCompactDuration(summary.totalTimedSeconds, lang)
                                } else {
                                    "${numberFormat.format(summary.totalVolumeKg)} kg"
                                },
                                valueColor = if (showTimed) tokens.infoColor else tokens.palette.onSurface,
                                tokens = tokens,
                                modifier = Modifier.weight(1.16f)
                            )
                        }
                    } else {
                        Text(
                            text = if (activeSchedule?.isGymDay == false) {
                                lang.t("Pemulihan aktif · hidrasi", "Active recovery · hydrate")
                            } else {
                                lang.t("Tambah gerakan di Gerakan", "Add exercises in Exercises")
                            },
                            fontFamily = tokens.fontPack.bodyFont,
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                            color = tokens.mutedTextColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(0.92f)
                        .fillMaxHeight()
                        .ironGlassSurface(tokens = tokens, subtle = true)
                        .padding(horizontal = 10.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    if (isGymWithMoves) {
                        TodayCockpitRadialRing(
                            progressPct = summary.progressPct,
                            completedSets = summary.completedSets,
                            totalSets = summary.totalSets,
                            lang = lang,
                            tokens = tokens,
                            noAnim = noAnim,
                            ringSize = 84.dp
                        )
                    } else {
                        val emptyIconShape = tokens.adaptiveCircleOrBoxShape()
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(emptyIconShape)
                                .background(tokens.wellBg.copy(alpha = 0.72f))
                                .border(1.dp, tokens.subtleBorderColor.copy(alpha = 0.55f), emptyIconShape),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                icon = if (activeSchedule?.isGymDay == false) IronPulseIcon.TIMER else IronPulseIcon.EXERCISES,
                                contentDescription = null,
                                tint = if (activeSchedule?.isGymDay == false) tokens.infoColor else tokens.accentTextColor,
                                size = 26.dp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val streakActive = state.weeklyStreak > 0
                    val streakPillColor = if (streakActive) tokens.warningColor else tokens.mutedTextColor
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                            .testTag("today_weekly_streak_badge"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ThemedIcon(
                            icon = IronPulseIcon.FLAME,
                            contentDescription = null,
                            tint = streakPillColor,
                            size = 13.dp
                        )
                        Text(
                            text = if (streakActive) {
                                "${state.weeklyStreak} ${lang.t("mgg", "wk")}"
                            } else {
                                lang.t("Minggu #1", "Week #1")
                            },
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (streakActive) streakPillColor else tokens.palette.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 3. DOCKED START WORKOUT CTA DIRECTLY BENEATH FOCUS BENTO ROW
        if (activeSchedule?.isGymDay == true && todayEntries.isNotEmpty()) {
            item(key = "start_workout_cta", contentType = "cta") {
                val allExercisesDone = summary.totalSets > 0 && summary.completedSets == summary.totalSets
                val nextExercise = remember(todayEntries) {
                    todayEntries.firstOrNull { entry -> entry.sets.any { !it.completed } }
                }
                val nextExerciseLabel = nextExercise?.let { entry ->
                    lang.t("Berikutnya: ${entry.name}", "Next: ${entry.name}")
                }
                val ctaSubtitle = if (allExercisesDone) {
                    lang.t("Semua set hari ini selesai", "All sets completed today")
                } else {
                    lang.t(
                        "${todayEntries.size} gerakan · ${summary.totalSets} set",
                        "${todayEntries.size} exercises · ${summary.totalSets} sets"
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredCardEntrance(2, active = tabActive, disabledByPerf = noAnim)
                ) {
                    StartWorkoutCtaCard(
                        title = startBtnLabel,
                        subtitle = ctaSubtitle,
                        completedSets = summary.completedSets,
                        totalSets = summary.totalSets,
                        allExercisesDone = allExercisesDone,
                        nextExerciseLabel = nextExerciseLabel,
                        onClick = { onOpenWorkout(null) },
                        activeAnimation = tabActive
                    )
                }
            }
        }

        // 4. FULL-WIDTH PULSE MASCOT CARD
        item(key = "today_mascot_card", contentType = "mascot") {
            TodayMascot(
                mascot = state.mascot,
                eyeStateFlow = mascotEyeFlow,
                voiceEnabled = state.appPrefs.mascotVoiceEnabled,
                isVoiceSpeaking = isMascotVoiceSpeaking,
                orbVisibleAlpha = homeOrbAlphaProvider,
                orbAnimActive = homeOrbAnimActive,
                orbAnimActiveProvider = homeOrbAnimActiveProvider,
                hideForTutorial = state.tutorialOpen,
                homeOrbBoundsHolder = homeOrbBoundsHolder,
                landingPulseTick = homeLandingTick,
                landingPulseTickState = homeLandingTickState,
                onSpeechRevealFinished = onMascotSpeechRevealFinished,
                onTapMascot = onTapMascot,
                onPetMascot = onPetMascot,
                onReplayVoice = onReplayMascotVoice,
                compact = true,
                bentoTile = false,
                modifier = Modifier
                    .staggeredCardEntrance(3, active = tabActive, disabledByPerf = noAnim)
                    .testTag("today_mascot_card")
            )
        }

        // 5. FULL-WIDTH REST TIMER CARD (COMPACT BAR BY DEFAULT, AUTO-EXPANDS ON ACTIVE/EXPAND)
        item(key = "rest_timer_card", contentType = "rest_timer") {
            val rest by restTimerFlow.collectAsStateWithLifecycle()
            var manualRestExpanded by remember { mutableStateOf(false) }
            val restTotal = rest.totalSeconds.coerceAtLeast(1)
            val isPausedMidway = !rest.isActive && rest.remainingSeconds in 1 until restTotal
            val isFinished = rest.remainingSeconds == 0
            val restIsExpanded = rest.isActive || isPausedMidway || isFinished || manualRestExpanded

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredCardEntrance(4, active = tabActive, disabledByPerf = noAnim)
                    .tutorialSpotlightTarget(TutorialSpotlightTarget.TODAY_REST_TIMER)
            ) {
                RestTimerHeroCard(
                    rest = rest,
                    schedules = state.schedules,
                    clockSecondsFlow = clockSecondsFlow,
                    secUnit = secUnit,
                    bentoTile = false,
                    isExpanded = restIsExpanded,
                    onRequestExpand = { manualRestExpanded = true },
                    onCollapse = { manualRestExpanded = false },
                    onSelectRestPreset = onSelectRestPreset ?: onStartRestPreset,
                    onToggleRestPauseOrStart = onToggleRestPauseOrStart,
                    onAdjustRest = onAdjustRest,
                    onResetRest = onResetRest
                )
            }
        }

        // Subtle Periodic Body Check-In Prompt Strip (empty or >= 7 days overdue)
        if (needsBodyCheckIn && onOpenBodyTracker != null) {
            item(key = "today_body_checkin_pill", contentType = "body_checkin") {
                IronPulseTonalSurface(
                    onClick = onOpenBodyTracker,
                    shape = tokens.adaptiveShape(14.dp),
                    baseColor = tokens.controlBg,
                    border = BorderStroke(1.dp, tokens.subtleBorderColor.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredCardEntrance(4, active = tabActive, disabledByPerf = noAnim)
                        .testTag("today_body_checkin_pill")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ThemedIcon(
                            icon = IronPulseIcon.PERSON,
                            contentDescription = null,
                            tint = tokens.accentTextColor,
                            size = 18.dp
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = if (bodyCheckInSummary.totalEntries == 0) {
                                    lang.t("Catat Berat Badan", "Log Body Weight")
                                } else {
                                    lang.t(
                                        "Cek Berat (${bodyCheckInSummary.daysSinceLastLog}h lalu)",
                                        "Weight Check-In (${bodyCheckInSummary.daysSinceLastLog}d)"
                                    )
                                },
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = tokens.palette.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = lang.t("Statistik · Tubuh", "Stats · Body"),
                                fontSize = 11.sp,
                                color = tokens.mutedTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        ThemedIcon(
                            icon = IronPulseIcon.FORWARD,
                            contentDescription = null,
                            tint = tokens.mutedTextColor,
                            size = 16.dp
                        )
                    }
                }
            }
        }

        // 4. REST DAY / EMPTY / FLATTENED RECYCLABLE EXERCISE OVERVIEW
        if (activeSchedule != null && !activeSchedule.isGymDay) {
            item(key = "rest_day_card", contentType = "rest_day") {
                PolishedEmptyStateCard(
                    icon = IronPulseIcon.TIMER,
                    title = lang.t("Hari Istirahat · $dayLabel", "$dayLabel Rest Day"),
                    description = lang.t(
                        "Aktifkan di Jadwal jika ingin latihan hari ini.",
                        "Enable in Schedule if you want to train today."
                    ),
                    accentTint = tokens.infoColor,
                    actionLabel = lang.t("Buka Jadwal", "Open Schedule"),
                    actionIcon = IronPulseIcon.SCHEDULE,
                    actionTestTag = "today_rest_open_schedule_button",
                    onAction = onOpenSchedule,
                    modifier = Modifier
                        .staggeredCardEntrance(if (needsBodyCheckIn) 5 else 4, active = tabActive, disabledByPerf = noAnim)
                        .testTag("rest_day_card")
                )
            }
        } else if (activeSchedule != null && activeSchedule.exercises.isEmpty()) {
            item(key = "empty_exercises_card", contentType = "empty") {
                PolishedEmptyStateCard(
                    icon = IronPulseIcon.EXERCISES,
                    title = lang.t("Belum Ada Gerakan", "No Exercises Yet"),
                    description = lang.t(
                        "Tambah gerakan dari tab Gerakan.",
                        "Add exercises from the Exercises tab."
                    ),
                    accentTint = tokens.accentTextColor,
                    actionLabel = lang.t("Tambah Gerakan", "Add Exercises"),
                    actionIcon = IronPulseIcon.ADD,
                    actionTestTag = "today_empty_add_exercise_button",
                    onAction = { onOpenExercisesForDay(state.todayDayKey) },
                    modifier = Modifier
                        .staggeredCardEntrance(if (needsBodyCheckIn) 5 else 4, active = tabActive, disabledByPerf = noAnim)
                        .testTag("empty_exercises_card")
                )
            }
        } else if (todayEntries.isNotEmpty()) {
            item(key = "overview_header", contentType = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredCardEntrance(if (needsBodyCheckIn) 5 else 4, active = tabActive, disabledByPerf = noAnim)
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = lang.t("Daftar Gerakan", "Today's Exercises"),
                        fontFamily = tokens.fontPack.displayFont,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.palette.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    val doneExercisesCount = todayEntries.count { e -> e.sets.isNotEmpty() && e.sets.all { it.completed } }
                    Text(
                        text = if (doneExercisesCount > 0) {
                            "$doneExercisesCount/${todayEntries.size} ${lang.t("Selesai", "Done")}"
                        } else {
                            "${todayEntries.size} ${lang.t("Gerakan", "Moves")}"
                        },
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (doneExercisesCount == todayEntries.size && todayEntries.isNotEmpty()) {
                            tokens.successColor
                        } else {
                            tokens.mutedTextColor
                        }
                    )
                }
            }

            item(key = "today_session_plan_sheet", contentType = "session_plan_sheet") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredCardEntrance(if (needsBodyCheckIn) 6 else 5, active = tabActive, disabledByPerf = noAnim)
                        .ironGlassSurface(tokens = tokens)
                ) {
                    todayEntries.forEachIndexed { idx, entry ->
                        val spec = specById[entry.exerciseId]
                        val mode = spec?.trackingMode ?: entry.trackingMode
                        val targetDur = GymModelHelpers.resolveTargetDurationSeconds(
                            spec?.targetDurationSeconds ?: entry.targetDurationSeconds,
                            spec?.targetReps
                        )
                        val doneCount = entry.sets.count { it.completed }
                        val totalCount = entry.sets.size.coerceAtLeast(1)
                        val allDone = entry.sets.isNotEmpty() && doneCount == entry.sets.size
                        val rowProgress = (doneCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
                        val targetBadge = if (spec != null) {
                            if (mode == ExerciseTrackingMode.TIMER) {
                                "${spec.targetSets}×${GymModelHelpers.formatCompactDuration(targetDur, lang)}"
                            } else {
                                "${spec.targetSets}×${spec.targetReps}"
                            }
                        } else {
                            "${entry.sets.size} set"
                        }

                        val itemOrderLabel = remember(idx) { (idx + 1).toString().padStart(2, '0') }
                        val itemSubtitle = remember(entry.muscleGroup, spec?.equipment, targetBadge, lang) {
                            listOfNotNull(
                                entry.muscleGroup.label(lang),
                                spec?.equipment?.takeIf { it.isNotBlank() },
                                targetBadge
                            ).joinToString(" · ")
                        }
                        val doneGreen = tokens.successColor
                        val animatedRowProgress by animateFloatAsState(
                            targetValue = rowProgress,
                            animationSpec = tween(if (noAnim) 0 else 280),
                            label = "todayRowProgress_${entry.exerciseId}"
                        )
                        val rowStatusColor by animateColorAsState(
                            targetValue = if (allDone) doneGreen else tokens.mutedTextColor,
                            animationSpec = tween(if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                            label = "todayRowStatus_${entry.exerciseId}"
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .tactilePress(pressedScale = 0.985f, disabledByPerf = noAnim)
                                .clickable { onOpenWorkout(entry.exerciseId) }
                                .padding(horizontal = 16.dp, vertical = 13.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = itemOrderLabel,
                                    fontFamily = tokens.fontPack.monoFont,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = rowStatusColor,
                                    modifier = Modifier.width(24.dp)
                                )

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = entry.name,
                                        fontFamily = tokens.fontPack.displayFont,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tokens.palette.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = itemSubtitle,
                                        fontFamily = tokens.fontPack.bodyFont,
                                        fontSize = 12.sp,
                                        color = tokens.mutedTextColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "$doneCount/${entry.sets.size}",
                                        fontFamily = tokens.fontPack.monoFont,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = rowStatusColor
                                    )
                                    ThemedIcon(
                                        icon = if (allDone) IronPulseIcon.CHECK_CIRCLE else IronPulseIcon.CHEVRON_RIGHT,
                                        contentDescription = null,
                                        tint = rowStatusColor,
                                        size = 18.dp
                                    )
                                }
                            }

                            if (doneCount > 0 && !allDone) {
                                val progressShape = tokens.adaptiveShape(999.dp)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 40.dp)
                                        .height(3.dp)
                                        .clip(progressShape)
                                        .background(tokens.wellBg)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(animatedRowProgress)
                                            .height(3.dp)
                                            .clip(progressShape)
                                            .background(tokens.accentColor)
                                    )
                                }
                            }
                        }

                        if (idx < todayEntries.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 56.dp, end = 16.dp),
                                color = tokens.dividerColor
                            )
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun CockpitCompactKpiPill(
    label: String,
    value: String,
    valueColor: Color,
    tokens: IronPulseThemeTokens,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontFamily = tokens.fontPack.bodyFont,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = tokens.mutedTextColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        AnimatedMetricText(
            text = value,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor
        )
    }
}

@Composable
private fun TodayCockpitRadialRing(
    progressPct: Int,
    completedSets: Int,
    totalSets: Int,
    lang: AppLanguage,
    tokens: IronPulseThemeTokens,
    noAnim: Boolean,
    ringSize: Dp = 92.dp
) {
    val barMotionSpec = LocalThemeMotionSpec.current
    val animatedProgress by animateFloatAsState(
        targetValue = (progressPct / 100f).coerceIn(0f, 1f),
        animationSpec = if (noAnim) tween(0) else tween(barMotionSpec.progressFillMs, easing = FastOutSlowInEasing),
        label = "cockpitRadialRing"
    )
    val isComplete = progressPct >= 100 && totalSets > 0
    val ringStartColor = if (isComplete) tokens.successColor else tokens.accentColor
    val ringTipColor = if (isComplete) Color(0xFF86EFAC) else tokens.phaseTokens.accentBright
    val ringTrackColor = if (tokens.isLightTheme) Color(0xFF0077B6).copy(alpha = 0.14f) else Color.White.copy(alpha = 0.09f)

    Box(
        modifier = Modifier
            .size(ringSize)
            .testTag("today_cockpit_progress_ring"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 7.dp.toPx()
            val inset = strokePx * 0.5f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            val arcTopLeft = Offset(inset, inset)
            drawArc(
                color = ringTrackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(strokePx)
            )
            if (animatedProgress > 0.005f) {
                drawArc(
                    color = ringStartColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(strokePx, cap = StrokeCap.Butt)
                )
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            AnimatedMetricText(
                text = "$progressPct%",
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isComplete) tokens.successColor else tokens.palette.onSurface
            )
            Text(
                text = lang.t("PROGRES", "PROGRESS"),
                fontFamily = tokens.fontPack.monoFont,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                color = tokens.mutedTextColor
            )
        }
    }
}


@Composable
private fun TodayLongDateLabel(
    clockSecondsFlow: StateFlow<Long>,
    lang: AppLanguage,
    accentColor: Color,
    monoFont: FontFamily
) {
    val tabActive = LocalTabActive.current
    val initialMinuteBucket = remember(clockSecondsFlow) { clockSecondsFlow.value / 60L }
    val minuteBucketFlow = remember(clockSecondsFlow) {
        clockSecondsFlow.map { it / 60L }.distinctUntilChanged()
    }
    val minuteBucket = if (tabActive) {
        minuteBucketFlow.collectAsStateWithLifecycle(initialValue = initialMinuteBucket).value
    } else {
        initialMinuteBucket
    }
    val formatted = remember(minuteBucket, lang) {
        GymModelHelpers.formatLongTodayDate(Date(minuteBucket * 60_000L), lang)
    }
    Text(
        text = formatted.uppercase(),
        fontFamily = monoFont,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        color = accentColor
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NextAlarmStatusBar(
    schedules: Map<DayKey, DaySchedule>,
    clockSecondsFlow: StateFlow<Long>,
    clockFormat: ClockFormat,
    lang: AppLanguage
) {
    val tokens = LocalIronPulseTokens.current
    val tabActive = LocalTabActive.current
    val initialHalfMinuteBucket = remember(clockSecondsFlow) { clockSecondsFlow.value / 30L }
    val halfMinuteFlow = remember(clockSecondsFlow) {
        clockSecondsFlow.map { it / 30L }.distinctUntilChanged()
    }
    val halfMinuteBucket = if (tabActive) {
        halfMinuteFlow.collectAsStateWithLifecycle(initialValue = initialHalfMinuteBucket).value
    } else {
        initialHalfMinuteBucket
    }
    val nextAlarm = remember(schedules, halfMinuteBucket, lang) {
        GymModelHelpers.computeNextAlarm(schedules, lang)
    }
    val nextCountdown = remember(nextAlarm, halfMinuteBucket, lang) {
        nextAlarm?.let { formatNextCountdown(it.triggerAtMillis, halfMinuteBucket * 30_000L, lang) } ?: ""
    }

    val stripShape = tokens.adaptiveShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(stripShape)
            .background(tokens.wellBg.copy(alpha = if (tokens.isLightTheme) 0.72f else 0.78f))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ThemedIcon(
            icon = IronPulseIcon.NOTIFICATIONS,
            contentDescription = null,
            tint = tokens.accentTextColor,
            size = 15.dp
        )
        if (nextAlarm != null) {
            val alarmFmt = GymModelHelpers.formatAlarmTime(nextAlarm.alarmTime, clockFormat, lang)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = lang.t("Alarm:", "Alarm:"),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.mutedTextColor
                )
                Text(
                    text = nextAlarm.dayLabel,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurface
                )
                Text("·", fontSize = 11.5.sp, color = tokens.mutedTextColor)
                Text(
                    text = alarmFmt,
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.accentTextColor
                )
                Text("·", fontSize = 11.5.sp, color = tokens.mutedTextColor)
                Text(
                    text = nextCountdown,
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = tokens.palette.onSurfaceVariant
                )
            }
        } else {
            Text(
                text = lang.t("Belum ada alarm aktif", "No active alarms"),
                fontSize = 11.5.sp,
                color = tokens.mutedTextColor
            )
        }
    }
}

@Composable
private fun RestTimerHeroCard(
    rest: RestTimerDisplayState,
    schedules: Map<DayKey, DaySchedule>,
    clockSecondsFlow: StateFlow<Long>,
    secUnit: String,
    bentoTile: Boolean,
    isExpanded: Boolean,
    onRequestExpand: () -> Unit,
    onCollapse: () -> Unit,
    onSelectRestPreset: (Int, String?) -> Unit,
    onToggleRestPauseOrStart: () -> Unit,
    onAdjustRest: (Int) -> Unit,
    onResetRest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations

    val restRunning = rest.isActive
    val restRemaining = rest.remainingSeconds
    val restTotal = rest.totalSeconds.coerceAtLeast(1)
    val restLabel = rest.exerciseName

    val isPausedMidway = !restRunning && restRemaining in 1 until restTotal
    val isFinished = restRemaining == 0

    val targetProgress = (restRemaining.toFloat() / restTotal.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = if (noAnim) tween(0) else tween(260),
        label = "restArc"
    )

    val targetRestBorder = when {
        restRunning -> tokens.accentColor.copy(alpha = 0.56f)
        isFinished -> tokens.successColor.copy(alpha = 0.52f)
        else -> Color.Transparent
    }
    val animatedRestBorder by animateColorAsState(
        targetValue = targetRestBorder,
        animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
        label = "restBorderColor"
    )
    val restBorder = if (animatedRestBorder.alpha > 0.01f) animatedRestBorder else null

    val targetStatusColor = when {
        isFinished -> tokens.successColor
        restRunning -> tokens.accentTextColor
        isPausedMidway -> tokens.warningColor
        else -> tokens.palette.onSurfaceVariant
    }
    val statusColor by animateColorAsState(
        targetValue = targetStatusColor,
        animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
        label = "restStatusColor"
    )
    val statusBadgeLabel = when {
        isFinished -> lang.t("SELESAI", "COMPLETE")
        restRunning -> lang.t("BERJALAN", "RUNNING")
        isPausedMidway -> lang.t("JEDA", "PAUSED")
        else -> lang.t("SIAP", "READY")
    }
    val ringColor by animateColorAsState(
        targetValue = if (isFinished) tokens.successColor else tokens.accentColor,
        animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
        label = "restRingColor"
    )

    val buttonShape = tokens.buttonShape
    val presetChipShape = tokens.adaptiveShape(10.dp)
    val cardRadius = if (bentoTile && !isExpanded) {
        (tokens.cardRadius * 0.88f).coerceAtLeast(8.dp)
    } else null

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("today_rest_timer_card")
            .animateContentSize(animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS))
            .ironGlassSurface(
                tokens = tokens,
                subtle = bentoTile && !isExpanded,
                elevated = restRunning,
                borderOverride = restBorder,
                radiusOverride = cardRadius,
                ambientGlowColor = null
            )
            .padding(if (isExpanded) 16.dp else 14.dp),
        verticalArrangement = Arrangement.spacedBy(if (isExpanded) 14.dp else 10.dp)
    ) {
        if (!isExpanded) {
            // COMPACT FULL-WIDTH REST TIMER BAR
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = lang.t("TIMER ISTIRAHAT", "REST TIMER"),
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.75.sp,
                                color = tokens.accentTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(tokens.adaptiveCircleOrBoxShape())
                                    .background(statusColor)
                            )
                        }
                        Text(
                            text = GymModelHelpers.formatRestDuration(restRemaining),
                            fontFamily = tokens.fontPack.monoFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp,
                            color = tokens.palette.onSurface,
                            modifier = Modifier.testTag("today_rest_time_text")
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IronPulseButton(
                        onClick = onToggleRestPauseOrStart,
                        shape = buttonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.accentColor,
                            contentColor = tokens.onAccentColor
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .testTag("today_rest_toggle_button")
                    ) {
                        ThemedIcon(
                            icon = IronPulseIcon.PLAY,
                            contentDescription = null,
                            tint = tokens.onAccentColor,
                            size = 15.dp
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = lang.t("Mulai", "Start"),
                            fontFamily = tokens.fontPack.displayFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    IronPulseIconButton(
                        onClick = onRequestExpand,
                        modifier = Modifier.testTag("today_rest_expand_button")
                    ) {
                        ThemedIcon(
                            icon = IronPulseIcon.EXPAND_MORE,
                            contentDescription = lang.t("Perluas kontrol timer", "Expand timer controls"),
                            tint = tokens.mutedTextColor,
                            size = 20.dp
                        )
                    }
                }
            }

            RestTimerPresetStrip(
                restTotal = restTotal,
                restLabel = restLabel,
                secUnit = secUnit,
                chipShape = presetChipShape,
                chipHeight = 48.dp,
                tokens = tokens,
                noAnim = noAnim,
                onSelectRestPreset = onSelectRestPreset
            )
        } else {
            // EXPANDED FULL-WIDTH RECOVERY CARD
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = lang.t("TIMER ISTIRAHAT", "REST TIMER"),
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.0.sp,
                    color = tokens.accentTextColor
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(tokens.adaptiveShape(999.dp))
                            .background(statusColor.copy(alpha = 0.14f))
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(tokens.adaptiveCircleOrBoxShape())
                                .background(statusColor)
                        )
                        AnimatedContent(
                            targetState = statusBadgeLabel,
                            transitionSpec = {
                                if (noAnim) {
                                    EnterTransition.None togetherWith ExitTransition.None
                                } else {
                                    (slideInVertically(tween(IronPulseMotion.DURATION_FAST_MS)) { it / 2 } +
                                        fadeIn(tween(IronPulseMotion.DURATION_FAST_MS)))
                                        .togetherWith(
                                            slideOutVertically(tween(IronPulseMotion.DURATION_FAST_MS)) { -it / 2 } +
                                                fadeOut(tween(IronPulseMotion.DURATION_FAST_MS / 2))
                                        )
                                }
                            },
                            label = "restStatusBadge"
                        ) { label ->
                            Text(
                                text = label,
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp,
                                color = statusColor
                            )
                        }
                    }

                    if (!restRunning && !isPausedMidway && !isFinished) {
                        IronPulseIconButton(
                            onClick = onCollapse,
                            modifier = Modifier.testTag("today_rest_collapse_button")
                        ) {
                            ThemedIcon(
                                icon = IronPulseIcon.EXPAND_LESS,
                                contentDescription = lang.t("Ringkas timer", "Collapse timer"),
                                tint = tokens.mutedTextColor,
                                size = 18.dp
                            )
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .graphicsLayer { },
                    contentAlignment = Alignment.Center
                ) {
                    val ringTrack = if (tokens.isLightTheme) Color(0xFF0077B6).copy(alpha = 0.14f) else Color.White.copy(alpha = 0.08f)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 6.dp.toPx()
                        val inset = stroke * 0.5f
                        val arcSize = Size(size.width - stroke, size.height - stroke)
                        val arcTopLeft = Offset(inset, inset)
                        drawArc(
                            color = ringTrack,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = Stroke(stroke)
                        )
                        drawArc(
                            color = ringColor,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = Stroke(stroke, cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = GymModelHelpers.formatRestDuration(restRemaining),
                        fontFamily = tokens.fontPack.monoFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 19.5.sp,
                        color = tokens.palette.onSurface,
                        modifier = Modifier.testTag("today_rest_time_text")
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = restLabel.ifBlank {
                            lang.t("Pemulihan Antar Set", "Between-Set Recovery")
                        },
                        fontFamily = tokens.fontPack.displayFont,
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.palette.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val statusMessage = when {
                        isFinished -> lang.t("Istirahat selesai", "Rest complete")
                        restRunning -> lang.t("Berjalan", "Active")
                        isPausedMidway -> lang.t("Dijeda", "Paused")
                        else -> lang.t("Pilih durasi", "Pick duration")
                    }
                    AnimatedContent(
                        targetState = statusMessage,
                        transitionSpec = {
                            if (noAnim) {
                                EnterTransition.None togetherWith ExitTransition.None
                            } else {
                                fadeIn(tween(IronPulseMotion.DURATION_FAST_MS))
                                    .togetherWith(fadeOut(tween(IronPulseMotion.DURATION_FAST_MS / 2)))
                            }
                        },
                        label = "restStatusMessage"
                    ) { msg ->
                        Text(
                            text = msg,
                            fontFamily = tokens.fontPack.bodyFont,
                            fontSize = 12.sp,
                            lineHeight = 16.5.sp,
                            color = tokens.mutedTextColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            RestTimerPresetStrip(
                restTotal = restTotal,
                restLabel = restLabel,
                secUnit = secUnit,
                chipShape = presetChipShape,
                chipHeight = 44.dp,
                tokens = tokens,
                noAnim = noAnim,
                onSelectRestPreset = onSelectRestPreset
            )

            // Controls Row: -15s | Start/Pause | +15s | Reset
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IronPulseTonalSurface(
                    onClick = { onAdjustRest(-15) },
                    shape = buttonShape,
                    baseColor = tokens.controlBg,
                    border = null,
                    visualModifier = Modifier.height(48.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "-15$secUnit",
                            fontFamily = tokens.fontPack.monoFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = tokens.palette.onSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                IronPulseButton(
                    onClick = onToggleRestPauseOrStart,
                    shape = buttonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.accentColor,
                        contentColor = tokens.onAccentColor
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("today_rest_toggle_button")
                ) {
                    ThemedIcon(
                        icon = if (restRunning) IronPulseIcon.PAUSE else IronPulseIcon.PLAY,
                        contentDescription = null,
                        tint = tokens.onAccentColor,
                        size = 18.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            restRunning -> lang.t("Jeda", "Pause")
                            restRemaining > 0 -> lang.t("Mulai", "Start")
                            else -> lang.t("Ulangi", "Restart")
                        },
                        fontFamily = tokens.fontPack.displayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IronPulseTonalSurface(
                    onClick = { onAdjustRest(15) },
                    shape = buttonShape,
                    baseColor = tokens.controlBg,
                    border = null,
                    visualModifier = Modifier.height(48.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "+15$secUnit",
                            fontFamily = tokens.fontPack.monoFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = tokens.palette.onSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                IronPulseTonalSurface(
                    onClick = {
                        onCollapse()
                        onResetRest()
                    },
                    shape = buttonShape,
                    baseColor = tokens.controlBg,
                    border = null,
                    visualModifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        ThemedIcon(
                            icon = IronPulseIcon.REFRESH,
                            contentDescription = lang.t("Reset timer", "Reset timer"),
                            tint = tokens.mutedTextColor,
                            size = 18.dp
                        )
                    }
                }
            }

            HorizontalDivider(color = tokens.dividerColor)

            NextAlarmStatusBar(
                schedules = schedules,
                clockSecondsFlow = clockSecondsFlow,
                clockFormat = tokens.clockFormat,
                lang = lang
            )
        }
    }
}


@Composable
private fun RestTimerPresetStrip(
    restTotal: Int,
    restLabel: String,
    secUnit: String,
    chipShape: androidx.compose.ui.graphics.Shape,
    chipHeight: Dp,
    tokens: IronPulseThemeTokens,
    noAnim: Boolean,
    onSelectRestPreset: (Int, String?) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(45, 60, 90, 120).forEach { sec ->
            RestTimerPresetChip(
                sec = sec,
                activePreset = restTotal == sec,
                restLabel = restLabel,
                secUnit = secUnit,
                chipShape = chipShape,
                chipHeight = chipHeight,
                tokens = tokens,
                noAnim = noAnim,
                onSelectRestPreset = onSelectRestPreset,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun RestTimerPresetChip(
    sec: Int,
    activePreset: Boolean,
    restLabel: String,
    secUnit: String,
    chipShape: androidx.compose.ui.graphics.Shape,
    chipHeight: Dp,
    tokens: IronPulseThemeTokens,
    noAnim: Boolean,
    onSelectRestPreset: (Int, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val chipBg by animateColorAsState(
        targetValue = if (activePreset) tokens.accentColor.copy(alpha = 0.20f) else tokens.wellBg.copy(alpha = 0.72f),
        animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
        label = "restPresetBg_$sec"
    )
    val chipBorderColor by animateColorAsState(
        targetValue = if (activePreset) tokens.accentColor else Color.Transparent,
        animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
        label = "restPresetBorder_$sec"
    )
    val chipTextColor by animateColorAsState(
        targetValue = if (activePreset) tokens.accentTextColor else tokens.palette.onSurfaceVariant,
        animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
        label = "restPresetText_$sec"
    )
    IronPulseTonalSurface(
        onClick = { onSelectRestPreset(sec, restLabel.ifBlank { null }) },
        shape = chipShape,
        baseColor = chipBg,
        isAccent = activePreset,
        pressedScale = 0.94f,
        border = if (chipBorderColor.alpha > 0.01f) BorderStroke(1.dp, chipBorderColor) else null,
        modifier = modifier.testTag("today_rest_preset_$sec"),
        visualModifier = Modifier
            .fillMaxWidth()
            .height(chipHeight)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$sec$secUnit",
                fontFamily = tokens.fontPack.monoFont,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = chipTextColor,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.testTag("today_rest_preset_text_$sec")
            )
        }
    }
}

private data class TodayProgressStats(
    val totalSets: Int,
    val completedSets: Int,
    val totalVolumeKg: Int,
    val totalTimedSeconds: Int,
    val progressPct: Int
)

private fun formatNextCountdown(targetMillis: Long, nowMillis: Long, lang: AppLanguage): String {
    val diffMins = ((targetMillis - nowMillis).coerceAtLeast(0L) / 60_000L).toInt()
    val days = diffMins / (60 * 24)
    val hours = (diffMins % (60 * 24)) / 60
    val mins = diffMins % 60
    return if (lang == AppLanguage.EN) {
        when {
            days > 0 -> "in ${days}d ${hours}h"
            hours > 0 -> "in ${hours}h ${mins}m"
            else -> "in ${mins}m"
        }
    } else {
        when {
            days > 0 -> "dalam ${days}h ${hours}j"
            hours > 0 -> "dalam ${hours}j ${mins}m"
            else -> "dalam ${mins}m"
        }
    }
}

internal data class ClockCornerOrbPalette(
    val orbCoreCenter: Color,
    val orbCoreMid: Color,
    val ringBright: Color,
    val ringAccent: Color,
    val ringRest: Color
)

internal fun resolveClockCornerOrbPalette(tokens: IronPulseThemeTokens): ClockCornerOrbPalette {
    val phase = tokens.timePhase
    return if (tokens.isLightTheme) {
        when (phase) {
            DayTimePhase.MORNING -> ClockCornerOrbPalette(
                orbCoreCenter = Color(0xFFD97706).copy(alpha = 0.37f),
                orbCoreMid = Color(0xFFF59E0B).copy(alpha = 0.21f),
                ringBright = Color(0xFFB45309).copy(alpha = 0.56f),
                ringAccent = Color(0xFFD97706).copy(alpha = 0.34f),
                ringRest = Color(0xFFD97706).copy(alpha = 0.14f)
            )
            DayTimePhase.AFTERNOON -> ClockCornerOrbPalette(
                orbCoreCenter = Color(0xFF0284C7).copy(alpha = 0.36f),
                orbCoreMid = Color(0xFF38BDF8).copy(alpha = 0.21f),
                ringBright = Color(0xFF0369A1).copy(alpha = 0.56f),
                ringAccent = Color(0xFF0284C7).copy(alpha = 0.34f),
                ringRest = Color(0xFF0284C7).copy(alpha = 0.14f)
            )
            DayTimePhase.NIGHT -> ClockCornerOrbPalette(
                orbCoreCenter = Color(0xFF4338CA).copy(alpha = 0.36f),
                orbCoreMid = Color(0xFF0284C7).copy(alpha = 0.20f),
                ringBright = Color(0xFF3730A3).copy(alpha = 0.54f),
                ringAccent = Color(0xFF4F46E5).copy(alpha = 0.32f),
                ringRest = Color(0xFF4338CA).copy(alpha = 0.14f)
            )
        }
    } else {
        when (phase) {
            DayTimePhase.MORNING -> ClockCornerOrbPalette(
                orbCoreCenter = Color(0xFFFBBF24).copy(alpha = 0.35f),
                orbCoreMid = Color(0xFFF97316).copy(alpha = 0.18f),
                ringBright = Color(0xFFFDE68A).copy(alpha = 0.42f),
                ringAccent = Color(0xFFF59E0B).copy(alpha = 0.25f),
                ringRest = Color(0xFFFBBF24).copy(alpha = 0.11f)
            )
            DayTimePhase.AFTERNOON -> ClockCornerOrbPalette(
                orbCoreCenter = Color(0xFF38BDF8).copy(alpha = 0.34f),
                orbCoreMid = Color(0xFF0EA5E9).copy(alpha = 0.18f),
                ringBright = Color(0xFFBAE6FD).copy(alpha = 0.42f),
                ringAccent = Color(0xFF38BDF8).copy(alpha = 0.24f),
                ringRest = Color(0xFF38BDF8).copy(alpha = 0.11f)
            )
            DayTimePhase.NIGHT -> ClockCornerOrbPalette(
                orbCoreCenter = if (tokens.isAeroNight) {
                    Color(0xFF38BDF8).copy(alpha = 0.34f)
                } else {
                    Color(0xFF818CF8).copy(alpha = 0.35f)
                },
                orbCoreMid = if (tokens.isAeroNight) {
                    Color(0xFF2DD4BF).copy(alpha = 0.17f)
                } else {
                    Color(0xFF6366F1).copy(alpha = 0.18f)
                },
                ringBright = if (tokens.isAeroNight) {
                    Color(0xFF7DD3FC).copy(alpha = 0.42f)
                } else {
                    Color(0xFFC7D2FE).copy(alpha = 0.42f)
                },
                ringAccent = Color(0xFF818CF8).copy(alpha = 0.24f),
                ringRest = Color(0xFF818CF8).copy(alpha = 0.11f)
            )
        }
    }
}

private val AfternoonRayLengthFactors = floatArrayOf(
    0.26f, 0.11f, 0.19f, 0.34f, 0.13f, 0.22f,
    0.10f, 0.30f, 0.16f, 0.24f, 0.12f, 0.32f,
    0.18f, 0.11f, 0.28f, 0.15f, 0.21f, 0.35f,
    0.12f, 0.25f, 0.14f, 0.29f, 0.10f, 0.20f
)

@Composable
internal fun HeroAnimatedAtmosphereLayer(
    modifier: Modifier = Modifier,
    noAnim: Boolean,
    fadeBottomEdge: Boolean = false
) {
    val tokens = LocalIronPulseTokens.current
    val motionSpec = LocalThemeMotionSpec.current
    val tabActive = LocalTabActive.current
    val timePhase = tokens.timePhase
    val orbPalette = remember(tokens, timePhase) { resolveClockCornerOrbPalette(tokens) }
    val animate = !noAnim && tabActive

    val bandAlpha = (tokens.heroScrimAlpha * 0.26f).coerceIn(0.06f, 0.30f)
    val bandColor = tokens.phaseTokens.heroStart.copy(alpha = bandAlpha)
    val hairlineColor = tokens.dividerColor.copy(alpha = if (tokens.isLightTheme) 0.42f else 0.56f)

    // Theme-harmonized phase fills & rings fading softly toward the outer edge
    val accentHint = tokens.phaseTokens.accentBright
    val coreCenter = lerp(orbPalette.orbCoreCenter, accentHint, 0.18f)
    val coreMid = lerp(orbPalette.orbCoreMid, accentHint, 0.14f)
    val ringInner = lerp(orbPalette.ringBright, accentHint, 0.15f)
    val ringMid = lerp(orbPalette.ringAccent, accentHint, 0.12f)
    val ringOuter = orbPalette.ringRest

    val phaseTag = when (timePhase) {
        DayTimePhase.MORNING -> "hero_atmosphere_morning"
        DayTimePhase.AFTERNOON -> "hero_atmosphere_afternoon_sunrays"
        DayTimePhase.NIGHT -> "hero_atmosphere_night_pulse"
    }

    val orbitDurationMs = motionSpec.heroOrbitMs.coerceIn(9000, 26000)
    val breathDurationMs = motionSpec.heroBreathMs.coerceIn(2800, 7200)

    val orbitProgress: Float
    val rayRotationDeg: Float
    val nightPulse: Float
    if (animate) {
        val infinite = rememberInfiniteTransition(label = "heroPhaseCorner_${timePhase.name}")
        when (timePhase) {
            DayTimePhase.MORNING -> {
                orbitProgress = infinite.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = orbitDurationMs, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "morningOrbit"
                ).value
                rayRotationDeg = 0f
                nightPulse = 0.5f
            }
            DayTimePhase.AFTERNOON -> {
                orbitProgress = 0f
                rayRotationDeg = infinite.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = orbitDurationMs * 2, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "afternoonRayRotation"
                ).value
                nightPulse = 0.5f
            }
            DayTimePhase.NIGHT -> {
                orbitProgress = 0f
                rayRotationDeg = 0f
                nightPulse = infinite.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = breathDurationMs, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "nightBreathPulse"
                ).value
            }
        }
    } else {
        orbitProgress = 0f
        rayRotationDeg = 14f
        nightPulse = 0.5f
    }

    val softFadeModifier = if (fadeBottomEdge) {
        Modifier
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.verticalGradient(
                        0.0f to Color.Black,
                        0.60f to Color.Black.copy(alpha = 0.78f),
                        1.0f to Color.Transparent
                    ),
                    blendMode = BlendMode.DstIn
                )
            }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(softFadeModifier)
            .clipToBounds()
            .testTag("hero_atmosphere_layer")
    ) {
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .testTag(phaseTag)
        ) {
            // Subtle header wash and bottom architectural rule
            drawRect(color = bandColor)
            val ruleY = size.height * 0.76f
            drawLine(
                color = hairlineColor,
                start = Offset(0f, ruleY),
                end = Offset(size.width, ruleY),
                strokeWidth = 1.dp.toPx()
            )

            // Quarter-circle centered cleanly at the top-right corner
            val center = Offset(size.width, 0f)
            val baseRadius = minOf(size.width * 0.64f, size.height * 0.96f)
                .coerceIn(144.dp.toPx(), 248.dp.toPx())
            val twoPi = (PI * 2.0).toFloat()

            val coreBoost = when (timePhase) {
                DayTimePhase.NIGHT -> 0.90f + 0.14f * nightPulse
                DayTimePhase.MORNING -> 1.0f
                DayTimePhase.AFTERNOON -> 1.02f
            }

            // Filled phase core that blurs/fades smoothly outward to transparent
            val outerFadeRadius = baseRadius * (if (timePhase == DayTimePhase.NIGHT) (1.06f + 0.14f * nightPulse) else 1.16f)
            drawCircle(
                brush = Brush.radialGradient(
                    0.00f to coreCenter.copy(alpha = (coreCenter.alpha * 1.48f * coreBoost).coerceIn(0f, 0.72f)),
                    0.24f to coreCenter.copy(alpha = (coreCenter.alpha * 1.08f * coreBoost).coerceIn(0f, 0.56f)),
                    0.46f to coreMid.copy(alpha = (coreMid.alpha * 0.92f * coreBoost).coerceIn(0f, 0.36f)),
                    0.72f to coreMid.copy(alpha = (coreMid.alpha * 0.30f * coreBoost).coerceIn(0f, 0.14f)),
                    1.00f to Color.Transparent,
                    center = center,
                    radius = outerFadeRadius
                ),
                radius = outerFadeRadius,
                center = center
            )

            when (timePhase) {
                DayTimePhase.MORNING -> {
                    // Inner sunlit core disc
                    val rCore = baseRadius * 0.28f
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to ringInner.copy(alpha = if (tokens.isLightTheme) 0.38f else 0.44f),
                            0.62f to coreCenter.copy(alpha = if (tokens.isLightTheme) 0.24f else 0.28f),
                            1.0f to Color.Transparent,
                            center = center,
                            radius = rCore * 1.25f
                        ),
                        radius = rCore * 1.25f,
                        center = center
                    )

                    // 3 concentric rings fading outward
                    val ringRadii = floatArrayOf(baseRadius * 0.42f, baseRadius * 0.67f, baseRadius * 0.92f)
                    val ringWidths = floatArrayOf(1.45.dp.toPx(), 1.15.dp.toPx(), 0.9.dp.toPx())
                    val ringColors = arrayOf(
                        ringInner.copy(alpha = (ringInner.alpha * 1.05f).coerceIn(0f, 0.72f)),
                        ringMid.copy(alpha = (ringMid.alpha * 0.95f).coerceIn(0f, 0.48f)),
                        ringOuter.copy(alpha = (ringOuter.alpha * 0.85f).coerceIn(0f, 0.24f))
                    )
                    for (i in ringRadii.indices) {
                        drawCircle(
                            color = ringColors[i],
                            radius = ringRadii[i],
                            center = center,
                            style = Stroke(width = ringWidths[i])
                        )
                    }

                    // Orbiting beads traveling continuously along each ring
                    fun drawOrbitalBead(ringIndex: Int, baseAngleDeg: Float, speedMul: Float, dotDp: Float, alpha: Float) {
                        val angleRad = ((baseAngleDeg + orbitProgress * 360f * speedMul) * (PI / 180.0)).toFloat()
                        val radius = ringRadii[ringIndex]
                        val dotPos = Offset(
                            x = center.x + cos(angleRad) * radius,
                            y = center.y + sin(angleRad) * radius
                        )
                        val dotRadiusPx = dotDp.dp.toPx()
                        val baseColor = ringColors[ringIndex]
                        // Soft halo
                        drawCircle(
                            brush = Brush.radialGradient(
                                0.0f to baseColor.copy(alpha = (alpha * 0.58f).coerceIn(0f, 0.65f)),
                                1.0f to Color.Transparent,
                                center = dotPos,
                                radius = dotRadiusPx * 2.5f
                            ),
                            radius = dotRadiusPx * 2.5f,
                            center = dotPos
                        )
                        // Crisp bead core
                        drawCircle(
                            color = ringInner.copy(alpha = alpha.coerceIn(0f, 0.95f)),
                            radius = dotRadiusPx,
                            center = dotPos
                        )
                    }

                    // Ring 1 pearls (inner, brighter)
                    drawOrbitalBead(0, baseAngleDeg = 122f, speedMul = 1f, dotDp = 4.6f, alpha = 0.92f)
                    drawOrbitalBead(0, baseAngleDeg = 302f, speedMul = 1f, dotDp = 3.2f, alpha = 0.78f)
                    // Ring 2 beads (counter-orbit for richer motion)
                    drawOrbitalBead(1, baseAngleDeg = 108f, speedMul = -1f, dotDp = 3.9f, alpha = 0.72f)
                    drawOrbitalBead(1, baseAngleDeg = 228f, speedMul = -1f, dotDp = 2.8f, alpha = 0.58f)
                    drawOrbitalBead(1, baseAngleDeg = 348f, speedMul = -1f, dotDp = 3.3f, alpha = 0.64f)
                    // Ring 3 outer motes (softer / more faded)
                    drawOrbitalBead(2, baseAngleDeg = 148f, speedMul = 1f, dotDp = 2.7f, alpha = 0.44f)
                    drawOrbitalBead(2, baseAngleDeg = 268f, speedMul = 1f, dotDp = 2.2f, alpha = 0.34f)
                    drawOrbitalBead(2, baseAngleDeg = 28f, speedMul = 1f, dotDp = 2.5f, alpha = 0.38f)
                }

                DayTimePhase.AFTERNOON -> {
                    val rCore = baseRadius * 0.31f
                    // Crisp filled solar core with soft fading corona
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to ringInner.copy(alpha = if (tokens.isLightTheme) 0.42f else 0.48f),
                            0.68f to coreCenter.copy(alpha = if (tokens.isLightTheme) 0.28f else 0.34f),
                            1.0f to Color.Transparent,
                            center = center,
                            radius = rCore * 1.24f
                        ),
                        radius = rCore * 1.24f,
                        center = center
                    )
                    // Tight inner framing ring around the filled core
                    drawCircle(
                        color = ringInner.copy(alpha = (ringInner.alpha * 0.92f).coerceIn(0f, 0.66f)),
                        radius = rCore * 1.08f,
                        center = center,
                        style = Stroke(width = 1.3.dp.toPx())
                    )

                    // Faint outer horizon ring
                    drawCircle(
                        color = ringOuter.copy(alpha = (ringOuter.alpha * 0.72f).coerceIn(0f, 0.18f)),
                        radius = baseRadius * 0.88f,
                        center = center,
                        style = Stroke(width = 0.85.dp.toPx())
                    )

                    // Rotating radial rays of varied lengths surrounding the inner circle
                    val rayCount = AfternoonRayLengthFactors.size
                    val rayStartRadius = rCore * 1.24f
                    val baseAngleStep = twoPi / rayCount
                    val rotationRad = (rayRotationDeg * (PI / 180.0)).toFloat()

                    for (i in 0 until rayCount) {
                        val factor = AfternoonRayLengthFactors[i]
                        val rayLen = baseRadius * factor
                        val endRadius = rayStartRadius + rayLen
                        val angle = rotationRad + i * baseAngleStep
                        val dx = cos(angle)
                        val dy = sin(angle)
                        val start = Offset(center.x + dx * rayStartRadius, center.y + dy * rayStartRadius)
                        val end = Offset(center.x + dx * endRadius, center.y + dy * endRadius)
                        val strokeWidthPx = when {
                            factor >= 0.28f -> 2.1.dp.toPx()
                            factor >= 0.19f -> 1.55.dp.toPx()
                            else -> 1.1.dp.toPx()
                        }
                        val rayAlpha = when {
                            factor >= 0.28f -> if (tokens.isLightTheme) 0.54f else 0.60f
                            factor >= 0.19f -> if (tokens.isLightTheme) 0.38f else 0.44f
                            else -> if (tokens.isLightTheme) 0.26f else 0.30f
                        }
                        drawLine(
                            brush = Brush.linearGradient(
                                0.0f to ringInner.copy(alpha = rayAlpha),
                                0.65f to ringMid.copy(alpha = rayAlpha * 0.62f),
                                1.0f to Color.Transparent,
                                start = start,
                                end = end
                            ),
                            start = start,
                            end = end,
                            strokeWidth = strokeWidthPx,
                            cap = StrokeCap.Round
                        )
                    }
                }

                DayTimePhase.NIGHT -> {
                    // Calm breathing pulse ONLY — no orbiting dots, no rotating rays
                    val coreScale = 0.92f + 0.14f * nightPulse
                    val rCore = baseRadius * 0.31f * coreScale
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to ringInner.copy(alpha = (0.34f + 0.16f * nightPulse).coerceIn(0f, 0.56f)),
                            0.58f to coreCenter.copy(alpha = (0.20f + 0.14f * nightPulse).coerceIn(0f, 0.38f)),
                            1.0f to Color.Transparent,
                            center = center,
                            radius = rCore * 1.32f
                        ),
                        radius = rCore * 1.32f,
                        center = center
                    )

                    val pulseRadii = floatArrayOf(
                        baseRadius * (0.43f + 0.045f * nightPulse),
                        baseRadius * (0.67f + 0.060f * nightPulse),
                        baseRadius * (0.91f + 0.075f * nightPulse)
                    )
                    val pulseWidths = floatArrayOf(1.5.dp.toPx(), 1.15.dp.toPx(), 0.9.dp.toPx())
                    val pulseAlphas = floatArrayOf(
                        (0.32f + 0.28f * nightPulse).coerceIn(0f, 0.66f),
                        (0.18f + 0.18f * nightPulse).coerceIn(0f, 0.42f),
                        (0.08f + 0.10f * nightPulse).coerceIn(0f, 0.22f)
                    )
                    val pulseColors = arrayOf(ringInner, ringMid, ringOuter)
                    for (i in pulseRadii.indices) {
                        drawCircle(
                            color = pulseColors[i].copy(alpha = pulseAlphas[i]),
                            radius = pulseRadii[i],
                            center = center,
                            style = Stroke(width = pulseWidths[i])
                        )
                    }
                }
            }
        }
    }
}


