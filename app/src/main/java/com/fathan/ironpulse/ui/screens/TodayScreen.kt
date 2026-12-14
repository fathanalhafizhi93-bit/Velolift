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
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.fathan.ironpulse.ui.components.GalaxySpaceButtonAtmosphere
import com.fathan.ironpulse.ui.components.GpuSheenOverlay
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.IronPulseMotion
import com.fathan.ironpulse.ui.components.LiveFluidClockSlot
import com.fathan.ironpulse.ui.components.LocalThemeMotionSpec
import com.fathan.ironpulse.ui.components.OrbBoundsHolder
import com.fathan.ironpulse.ui.components.PhaseLogoEmblem
import com.fathan.ironpulse.ui.components.PolishedEmptyStateCard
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

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        // Soft downward-fading phase atmosphere backdrop (morning orbital ring, afternoon sunrays, night pulse)
        HeroAnimatedAtmosphereLayer(
            modifier = Modifier
                .fillMaxWidth()
                .height(256.dp)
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
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 14.dp,
                bottom = contentPadding.calculateBottomPadding() + 92.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .testTag("today_list")
        ) {
        // 1. BORDERLESS EDITORIAL HERO (Clock + Date + Phase/Alarm Chips on left | 72dp Phase Emblem on right)
        item(key = "hero_banner", contentType = "hero") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredCardEntrance(0, active = tabActive, disabledByPerf = noAnim)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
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

                    Box(contentAlignment = Alignment.Center) {
                        if (!tokens.performance.noAmbientGlow) {
                            Box(
                                modifier = Modifier
                                    .size(88.dp)
                                    .clip(tokens.adaptiveCircleOrBoxShape())
                                    .background(
                                        Brush.radialGradient(
                                            listOf(
                                                tokens.phaseTokens.accent.copy(alpha = if (tokens.isLightTheme) 0.16f else 0.24f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                        }
                        PhaseLogoEmblem(
                            timePhase = state.timePhase,
                            size = 72.dp
                        )
                    }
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
                val isGalaxy = tokens.uiTheme == UiTheme.GALAXY
                val ctaShape = tokens.adaptiveShape((tokens.cardRadius * 0.85f).coerceAtLeast(12.dp))
                val ctaMotionSpec = LocalThemeMotionSpec.current
                val allExercisesDone = summary.totalSets > 0 && summary.completedSets == summary.totalSets
                val ctaBg by animateColorAsState(
                    targetValue = when {
                        isGalaxy && allExercisesDone -> Color(0xFF040918)
                        isGalaxy -> Color(0xFF020614)
                        allExercisesDone -> tokens.controlBg
                        else -> tokens.accentColor
                    },
                    animationSpec = if (noAnim) tween(0) else tween(220),
                    label = "todayCtaBg"
                )
                val ctaContentColor by animateColorAsState(
                    targetValue = when {
                        isGalaxy && allExercisesDone -> Color(0xFFE2E8F0)
                        isGalaxy -> Color(0xFFF5F7FF)
                        allExercisesDone -> tokens.palette.onSurface
                        else -> tokens.onAccentColor
                    },
                    animationSpec = if (noAnim) tween(0) else tween(200),
                    label = "todayCtaContent"
                )
                val ctaSubColor = when {
                    isGalaxy && allExercisesDone -> Color(0xFF7DD3FC)
                    isGalaxy -> Color(0xFFBAE6FD)
                    allExercisesDone -> tokens.mutedTextColor
                    else -> tokens.onAccentColor.copy(alpha = 0.84f)
                }
                val ctaBadgeTextColor = when {
                    allExercisesDone -> tokens.successColor
                    isGalaxy -> Color(0xFF67E8F9)
                    else -> tokens.onAccentColor
                }
                val ctaLeadingTint = when {
                    allExercisesDone -> tokens.successColor
                    isGalaxy -> Color(0xFF22D3EE)
                    else -> tokens.onAccentColor
                }
                val ctaTrailingTint = when {
                    allExercisesDone -> tokens.mutedTextColor
                    isGalaxy -> Color(0xFF7DD3FC)
                    else -> tokens.onAccentColor
                }
                val ctaBorder = if (isGalaxy) {
                    BorderStroke(
                        1.15.dp,
                        if (allExercisesDone) Color(0x6638BDF8) else Color(0xC222D3EE)
                    )
                } else {
                    BorderStroke(
                        1.dp,
                        if (allExercisesDone) tokens.subtleBorderColor.copy(alpha = 0.72f)
                        else Color.White.copy(alpha = 0.30f)
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredCardEntrance(2, active = tabActive, disabledByPerf = noAnim)
                ) {
                    IronPulseTonalSurface(
                        onClick = { onOpenWorkout(null) },
                        shape = ctaShape,
                        baseColor = ctaBg,
                        isAccent = !allExercisesDone,
                        contentColor = ctaContentColor,
                        border = ctaBorder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("start_workout_cta")
                    ) {
                        if (isGalaxy) {
                            GalaxySpaceButtonAtmosphere(
                                active = tabActive && !noAnim,
                                calmCompleted = allExercisesDone,
                                suppressGlow = tokens.performance.noAmbientGlow,
                                modifier = Modifier
                                    .matchParentSize()
                                    .testTag("start_workout_cta_galaxy_space")
                            )
                        }
                        GpuSheenOverlay(
                            active = !allExercisesDone && tabActive && !noAnim && !tokens.performance.noAmbientGlow,
                            tint = if (isGalaxy) Color(0xFF7DD3FC) else Color.White,
                            peakAlpha = ctaMotionSpec.sheenPeakAlpha,
                            durationMs = ctaMotionSpec.sheenDurationMs,
                            modifier = Modifier.matchParentSize()
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 15.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ThemedIcon(
                                icon = if (allExercisesDone) IronPulseIcon.CHECK_CIRCLE else IronPulseIcon.EXERCISES,
                                contentDescription = null,
                                tint = ctaLeadingTint,
                                size = 22.dp
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(
                                    text = startBtnLabel,
                                    fontFamily = tokens.fontPack.displayFont,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ctaContentColor
                                )
                                Text(
                                    text = if (allExercisesDone) {
                                        lang.t("Semua set hari ini selesai", "All sets completed today")
                                    } else {
                                        lang.t(
                                            "${todayEntries.size} gerakan · ${summary.totalSets} set",
                                            "${todayEntries.size} exercises · ${summary.totalSets} sets"
                                        )
                                    },
                                    fontFamily = tokens.fontPack.bodyFont,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = ctaSubColor
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AnimatedMetricText(
                                    text = "${summary.completedSets}/${summary.totalSets}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = ctaBadgeTextColor
                                )
                                ThemedIcon(
                                    icon = IronPulseIcon.FORWARD,
                                    contentDescription = null,
                                    tint = ctaTrailingTint,
                                    size = 18.dp
                                )
                            }
                        }
                    }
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
                    brush = Brush.sweepGradient(
                        0.0f to ringStartColor,
                        0.5f to ringTipColor,
                        1.0f to ringStartColor
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(strokePx, cap = StrokeCap.Round)
                )
            }
            if (!tokens.performance.noAmbientGlow && animatedProgress > 0.02f) {
                val angleRad = Math.toRadians((-90f + 360f * animatedProgress).toDouble())
                val radius = arcSize.minDimension * 0.5f
                val cx = size.width * 0.5f + (kotlin.math.cos(angleRad) * radius).toFloat()
                val cy = size.height * 0.5f + (kotlin.math.sin(angleRad) * radius).toFloat()
                drawCircle(
                    color = ringTipColor.copy(alpha = 0.42f),
                    radius = strokePx * 0.92f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.92f),
                    radius = strokePx * 0.30f,
                    center = Offset(cx, cy)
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
    val minuteBucketFlow = remember(clockSecondsFlow) {
        clockSecondsFlow.map { it / 60L }.distinctUntilChanged()
    }
    val minuteBucket = if (tabActive) {
        minuteBucketFlow.collectAsStateWithLifecycle(initialValue = clockSecondsFlow.value / 60L).value
    } else {
        remember(clockSecondsFlow) { clockSecondsFlow.value / 60L }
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
    val halfMinuteFlow = remember(clockSecondsFlow) {
        clockSecondsFlow.map { it / 30L }.distinctUntilChanged()
    }
    val halfMinuteBucket = if (tabActive) {
        halfMinuteFlow.collectAsStateWithLifecycle(initialValue = clockSecondsFlow.value / 30L).value
    } else {
        remember(clockSecondsFlow) { clockSecondsFlow.value / 30L }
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
                ambientGlowColor = when {
                    restRunning -> tokens.accentColor
                    isFinished -> tokens.successColor
                    else -> null
                }
            )
            .padding(if (isExpanded) 18.dp else 14.dp),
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
                            .height(40.dp)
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

                    IconButton(
                        onClick = onRequestExpand,
                        modifier = Modifier
                            .size(48.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("today_rest_expand_button")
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
                chipHeight = 36.dp,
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
                        IconButton(
                            onClick = onCollapse,
                            modifier = Modifier
                                .size(36.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("today_rest_collapse_button")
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

@Composable
internal fun HeroAnimatedAtmosphereLayer(
    modifier: Modifier = Modifier,
    noAnim: Boolean,
    fadeBottomEdge: Boolean = false
) {
    val tokens = LocalIronPulseTokens.current
    val motionSpec = LocalThemeMotionSpec.current
    val tabActive = LocalTabActive.current
    val tabSettled = LocalTabSettled.current
    val animate = !noAnim && tabActive && tabSettled
    val noAmbientGlow = tokens.performance.noAmbientGlow
    val timePhase = tokens.timePhase

    val breatheState: State<Float>
    val ringAngleState: State<Float>
    if (animate) {
        val inf = rememberInfiniteTransition(label = "heroAtmosphere")
        breatheState = inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = if (timePhase == DayTimePhase.NIGHT) {
                        (motionSpec.heroBreathMs * 0.85f).toInt().coerceAtLeast(2200)
                    } else {
                        motionSpec.heroBreathMs
                    },
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "breathe"
        )
        ringAngleState = when (timePhase) {
            DayTimePhase.MORNING -> inf.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = motionSpec.heroOrbitMs, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "clockCornerRingRotate"
            )
            DayTimePhase.AFTERNOON -> inf.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = (motionSpec.heroOrbitMs * 1.85f).toInt().coerceAtLeast(28_000),
                        easing = LinearEasing
                    ),
                    repeatMode = RepeatMode.Restart
                ),
                label = "afternoonSunRaysRotate"
            )
            DayTimePhase.NIGHT -> remember { mutableFloatStateOf(0f) }
        }
    } else {
        breatheState = remember { mutableFloatStateOf(0.5f) }
        ringAngleState = remember { mutableFloatStateOf(if (timePhase == DayTimePhase.NIGHT) 0f else 42f) }
    }

    val scrimAlpha = tokens.heroScrimAlpha
    val targetHeroStart = tokens.phaseTokens.heroStart.copy(alpha = tokens.phaseTokens.heroStart.alpha * scrimAlpha)
    val targetHeroMid = tokens.phaseTokens.heroMid.copy(alpha = tokens.phaseTokens.heroMid.alpha * scrimAlpha)
    val targetHeroEnd = tokens.phaseTokens.heroEnd.copy(alpha = tokens.phaseTokens.heroEnd.alpha * scrimAlpha)
    val colorAnimSpec = if (animate) {
        tween<Color>(durationMillis = 360, easing = FastOutSlowInEasing)
    } else {
        tween(durationMillis = 0)
    }
    val heroStart by animateColorAsState(targetHeroStart, animationSpec = colorAnimSpec, label = "heroStart")
    val heroMid by animateColorAsState(targetHeroMid, animationSpec = colorAnimSpec, label = "heroMid")
    val heroEnd by animateColorAsState(targetHeroEnd, animationSpec = colorAnimSpec, label = "heroEnd")
    val glowColor = tokens.phaseTokens.glowPrimary
    val accentBright = tokens.phaseTokens.accentBright
    val orbPalette = remember(timePhase, tokens.isLightTheme, tokens.isAeroNight) {
        resolveClockCornerOrbPalette(tokens)
    }
    val isLight = tokens.isLightTheme

    val phaseTag = when (timePhase) {
        DayTimePhase.MORNING -> "hero_atmosphere_morning"
        DayTimePhase.AFTERNOON -> "hero_atmosphere_afternoon_sunrays"
        DayTimePhase.NIGHT -> "hero_atmosphere_night_pulse"
    }

    val softFadeModifier = if (fadeBottomEdge) {
        Modifier
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.verticalGradient(
                        0.0f to Color.Black,
                        0.28f to Color.Black,
                        0.66f to Color.Black.copy(alpha = 0.42f),
                        0.90f to Color.Black.copy(alpha = 0.08f),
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
        // Shared phase gradient backdrop with synchronous phase tag for fast deterministic updates
        Spacer(
            modifier = Modifier
                .matchParentSize()
                .testTag(phaseTag)
                .drawWithCache {
                    val bgGradient = Brush.linearGradient(colors = listOf(heroStart, heroMid, heroEnd))
                    onDrawBehind { drawRect(bgGradient) }
                }
        )

        // Foreground celestial corner geometry with smooth phase crossfade
        AnimatedContent(
            targetState = timePhase,
            transitionSpec = {
                if (animate) {
                    fadeIn(animationSpec = tween(320, easing = FastOutSlowInEasing)) togetherWith
                        fadeOut(animationSpec = tween(220, easing = FastOutSlowInEasing))
                } else {
                    EnterTransition.None togetherWith ExitTransition.None
                }
            },
            modifier = Modifier.matchParentSize(),
            label = "heroPhaseVisuals"
        ) { activePhase ->
            Box(modifier = Modifier.fillMaxSize()) {
                when (activePhase) {
                    DayTimePhase.MORNING, DayTimePhase.AFTERNOON -> {
                        // Static corner orb + crisp inner rim (shared foundation for Morning & Afternoon)
                        Spacer(
                            modifier = Modifier
                                .matchParentSize()
                                .drawWithCache {
                                    if (size.width <= 2f || size.height <= 2f) {
                                        return@drawWithCache onDrawBehind {}
                                    }
                                    val center = Offset(size.width, 0f)
                                    val orbRadius = (size.minDimension * 0.68f)
                                        .coerceIn(136.dp.toPx(), 200.dp.toPx())
                                        .coerceAtLeast(1f)
                                    val innerRimStrokePx = 0.95.dp.toPx()
                                    val orbBrush = Brush.radialGradient(
                                        colorStops = arrayOf(
                                            0.0f to orbPalette.orbCoreCenter,
                                            0.55f to orbPalette.orbCoreMid,
                                            1.0f to Color.Transparent
                                        ),
                                        center = center,
                                        radius = orbRadius
                                    )
                                    val rimCap = if (isLight) 0.25f else 0.19f
                                    val rimColor = orbPalette.ringRest.copy(
                                        alpha = (orbPalette.ringRest.alpha * 1.55f).coerceAtMost(rimCap)
                                    )
                                    onDrawBehind {
                                        drawCircle(brush = orbBrush, radius = orbRadius, center = center)
                                        drawCircle(
                                            color = rimColor,
                                            radius = orbRadius * 0.94f,
                                            center = center,
                                            style = Stroke(width = innerRimStrokePx)
                                        )
                                    }
                                }
                        )

                        // GPU-scaled breathing ambient aura
                        if (!noAmbientGlow) {
                            Spacer(
                                modifier = Modifier
                                    .matchParentSize()
                                    .graphicsLayer {
                                        val swing = motionSpec.heroAuraSwing
                                        val pulseScale = (1f - swing * 0.45f) + swing * breatheState.value
                                        scaleX = pulseScale
                                        scaleY = pulseScale
                                        alpha = 0.80f + 0.20f * breatheState.value
                                        transformOrigin = TransformOrigin(1f, 0f)
                                    }
                                    .drawWithCache {
                                        if (size.width <= 2f || size.height <= 2f) {
                                            return@drawWithCache onDrawBehind {}
                                        }
                                        val center = Offset(size.width, 0f)
                                        val orbRadius = (size.minDimension * 0.68f)
                                            .coerceIn(136.dp.toPx(), 200.dp.toPx())
                                            .coerceAtLeast(1f)
                                        val auraRadius = (orbRadius * 1.34f).coerceAtLeast(1f)
                                        val primaryAuraAlpha = if (isLight) 0.18f else 0.15f
                                        val secondaryAuraAlpha = if (isLight) 0.08f else 0.06f
                                        val auraBrush = Brush.radialGradient(
                                            colors = listOf(
                                                glowColor.copy(alpha = primaryAuraAlpha),
                                                accentBright.copy(alpha = secondaryAuraAlpha),
                                                Color.Transparent
                                            ),
                                            center = center,
                                            radius = auraRadius
                                        )
                                        onDrawBehind {
                                            drawCircle(brush = auraBrush, radius = auraRadius, center = center)
                                        }
                                    }
                            )
                        }

                        if (activePhase == DayTimePhase.MORNING) {
                            // Morning outer counter-rotating subtle depth ring
                            Spacer(
                                modifier = Modifier
                                    .matchParentSize()
                                    .graphicsLayer {
                                        rotationZ = -ringAngleState.value * 0.55f
                                        alpha = 0.72f + 0.28f * breatheState.value
                                        transformOrigin = TransformOrigin(1f, 0f)
                                    }
                                    .drawWithCache {
                                        if (size.width <= 2f || size.height <= 2f) {
                                            return@drawWithCache onDrawBehind {}
                                        }
                                        val center = Offset(size.width, 0f)
                                        val orbRadius = (size.minDimension * 0.68f)
                                            .coerceIn(136.dp.toPx(), 200.dp.toPx())
                                            .coerceAtLeast(1f)
                                        val outerRingRadius = (orbRadius + 24.dp.toPx()).coerceAtLeast(1f)
                                        val outerStrokePx = 1.0.dp.toPx()
                                        val outerSweepBrush = Brush.sweepGradient(
                                            0.00f to orbPalette.ringAccent.copy(alpha = orbPalette.ringAccent.alpha * 0.85f),
                                            0.20f to Color.Transparent,
                                            0.50f to orbPalette.ringAccent.copy(alpha = orbPalette.ringAccent.alpha * 0.85f),
                                            0.70f to Color.Transparent,
                                            1.00f to orbPalette.ringAccent.copy(alpha = orbPalette.ringAccent.alpha * 0.85f),
                                            center = center
                                        )
                                        onDrawBehind {
                                            drawCircle(
                                                brush = outerSweepBrush,
                                                radius = outerRingRadius,
                                                center = center,
                                                style = Stroke(width = outerStrokePx, cap = StrokeCap.Round)
                                            )
                                        }
                                    }
                            )

                            // Morning primary GPU-rotated luminous ring + shimmering orbital beads
                            Spacer(
                                modifier = Modifier
                                    .matchParentSize()
                                    .graphicsLayer {
                                        rotationZ = ringAngleState.value
                                        transformOrigin = TransformOrigin(1f, 0f)
                                    }
                                    .drawWithCache {
                                        if (size.width <= 2f || size.height <= 2f) {
                                            return@drawWithCache onDrawBehind {}
                                        }
                                        val cx = size.width
                                        val cy = 0f
                                        val center = Offset(cx, cy)
                                        val orbRadius = (size.minDimension * 0.68f)
                                            .coerceIn(136.dp.toPx(), 200.dp.toPx())
                                            .coerceAtLeast(1f)
                                        val ringRadius = (orbRadius + 12.dp.toPx()).coerceAtLeast(1f)
                                        val ringStrokePx = 1.85.dp.toPx()
                                        val nodeRadiusPx = 2.5.dp.toPx()
                                        val haloRadiusPx = 6.5.dp.toPx()
                                        val ringSweepBrush = Brush.sweepGradient(
                                            0.00f to orbPalette.ringBright,
                                            0.14f to orbPalette.ringAccent,
                                            0.28f to orbPalette.ringRest,
                                            0.40f to orbPalette.ringAccent,
                                            0.50f to orbPalette.ringBright,
                                            0.64f to orbPalette.ringAccent,
                                            0.78f to orbPalette.ringRest,
                                            0.90f to orbPalette.ringAccent,
                                            1.00f to orbPalette.ringBright,
                                            center = center
                                        )
                                        val bead1 = Offset(cx + ringRadius, cy)
                                        val bead2 = Offset(cx - ringRadius, cy)
                                        val halo1Brush = Brush.radialGradient(
                                            colors = listOf(orbPalette.ringBright.copy(alpha = 0.45f), Color.Transparent),
                                            center = bead1,
                                            radius = haloRadiusPx
                                        )
                                        val halo2Brush = Brush.radialGradient(
                                            colors = listOf(orbPalette.ringBright.copy(alpha = 0.45f), Color.Transparent),
                                            center = bead2,
                                            radius = haloRadiusPx
                                        )
                                        onDrawBehind {
                                            drawCircle(
                                                brush = ringSweepBrush,
                                                radius = ringRadius,
                                                center = center,
                                                style = Stroke(width = ringStrokePx, cap = StrokeCap.Round)
                                            )
                                            drawCircle(brush = halo1Brush, radius = haloRadiusPx, center = bead1)
                                            drawCircle(brush = halo2Brush, radius = haloRadiusPx, center = bead2)
                                            drawCircle(color = orbPalette.ringBright, radius = nodeRadiusPx, center = bead1)
                                            drawCircle(color = orbPalette.ringBright, radius = nodeRadiusPx, center = bead2)
                                        }
                                    }
                            )
                        } else {
                            // Afternoon primary long rays: rotating + subtle breath extension
                            Spacer(
                                modifier = Modifier
                                    .matchParentSize()
                                    .graphicsLayer {
                                        val breathScale = 0.985f + 0.045f * breatheState.value
                                        scaleX = breathScale
                                        scaleY = breathScale
                                        rotationZ = ringAngleState.value
                                        transformOrigin = TransformOrigin(1f, 0f)
                                    }
                                    .drawWithCache {
                                        if (size.width <= 2f || size.height <= 2f) {
                                            return@drawWithCache onDrawBehind {}
                                        }
                                        val cx = size.width
                                        val cy = 0f
                                        val orbRadius = (size.minDimension * 0.68f)
                                            .coerceIn(136.dp.toPx(), 200.dp.toPx())
                                            .coerceAtLeast(1f)
                                        val rayCount = 36
                                        val longStrokePx = 1.75.dp.toPx()
                                        val longBaseAlpha = if (isLight) 0.44f else 0.42f

                                        val longRays = (0 until rayCount step 2).map { idx ->
                                            val angleRad = Math.toRadians(idx * (360.0 / rayCount))
                                            val cosA = kotlin.math.cos(angleRad).toFloat()
                                            val sinA = kotlin.math.sin(angleRad).toFloat()
                                            val rInner = orbRadius * 0.90f
                                            val rOuter = orbRadius * 1.48f
                                            val startPt = Offset(cx + cosA * rInner, cy + sinA * rInner)
                                            val endPt = Offset(cx + cosA * rOuter, cy + sinA * rOuter)
                                            val rayColor = orbPalette.ringBright.copy(alpha = longBaseAlpha)
                                            val brush = Brush.linearGradient(
                                                colorStops = arrayOf(
                                                    0.0f to rayColor,
                                                    0.55f to rayColor.copy(alpha = rayColor.alpha * 0.44f),
                                                    1.0f to Color.Transparent
                                                ),
                                                start = startPt,
                                                end = endPt
                                            )
                                            Triple(startPt, endPt, brush)
                                        }

                                        onDrawBehind {
                                            longRays.forEach { (startPt, endPt, brush) ->
                                                drawLine(
                                                    brush = brush,
                                                    start = startPt,
                                                    end = endPt,
                                                    strokeWidth = longStrokePx,
                                                    cap = StrokeCap.Round
                                                )
                                            }
                                        }
                                    }
                            )

                            // Afternoon secondary short shimmer rays: counter-phase subtle shimmer
                            Spacer(
                                modifier = Modifier
                                    .matchParentSize()
                                    .graphicsLayer {
                                        rotationZ = ringAngleState.value
                                        alpha = 0.68f + 0.32f * (1f - breatheState.value)
                                        transformOrigin = TransformOrigin(1f, 0f)
                                    }
                                    .drawWithCache {
                                        if (size.width <= 2f || size.height <= 2f) {
                                            return@drawWithCache onDrawBehind {}
                                        }
                                        val cx = size.width
                                        val cy = 0f
                                        val orbRadius = (size.minDimension * 0.68f)
                                            .coerceIn(136.dp.toPx(), 200.dp.toPx())
                                            .coerceAtLeast(1f)
                                        val rayCount = 36
                                        val shortStrokePx = 1.25.dp.toPx()
                                        val shortBaseAlpha = if (isLight) 0.32f else 0.30f

                                        val shortRays = (1 until rayCount step 2).map { idx ->
                                            val angleRad = Math.toRadians(idx * (360.0 / rayCount))
                                            val cosA = kotlin.math.cos(angleRad).toFloat()
                                            val sinA = kotlin.math.sin(angleRad).toFloat()
                                            val rInner = orbRadius * 0.94f
                                            val rOuter = orbRadius * 1.26f
                                            val startPt = Offset(cx + cosA * rInner, cy + sinA * rInner)
                                            val endPt = Offset(cx + cosA * rOuter, cy + sinA * rOuter)
                                            val rayColor = orbPalette.ringAccent.copy(alpha = shortBaseAlpha)
                                            val brush = Brush.linearGradient(
                                                colorStops = arrayOf(
                                                    0.0f to rayColor,
                                                    0.55f to rayColor.copy(alpha = rayColor.alpha * 0.44f),
                                                    1.0f to Color.Transparent
                                                ),
                                                start = startPt,
                                                end = endPt
                                            )
                                            Triple(startPt, endPt, brush)
                                        }

                                        onDrawBehind {
                                            shortRays.forEach { (startPt, endPt, brush) ->
                                                drawLine(
                                                    brush = brush,
                                                    start = startPt,
                                                    end = endPt,
                                                    strokeWidth = shortStrokePx,
                                                    cap = StrokeCap.Round
                                                )
                                            }
                                        }
                                    }
                            )
                        }
                    }

                    DayTimePhase.NIGHT -> {
                        // Night: same corner orb + ring geometry, pulsing smoothly with serene twinkling stars
                        val pulseScale = 0.90f + 0.20f * breatheState.value
                        val orbAndRingModifier = Modifier
                            .matchParentSize()
                            .graphicsLayer {
                                scaleX = pulseScale
                                scaleY = pulseScale
                                rotationZ = 0f
                                transformOrigin = TransformOrigin(1f, 0f)
                            }

                        Spacer(
                            modifier = orbAndRingModifier.drawWithCache {
                                if (size.width <= 2f || size.height <= 2f) {
                                    return@drawWithCache onDrawBehind {}
                                }
                                val cx = size.width
                                val cy = 0f
                                val center = Offset(cx, cy)
                                val orbRadius = (size.minDimension * 0.68f)
                                    .coerceIn(136.dp.toPx(), 200.dp.toPx())
                                    .coerceAtLeast(1f)
                                val auraRadius = (orbRadius * 1.34f).coerceAtLeast(1f)
                                val ringRadius = (orbRadius + 12.dp.toPx()).coerceAtLeast(1f)
                                val innerRimStrokePx = 0.95.dp.toPx()
                                val ringStrokePx = 1.85.dp.toPx()
                                val nodeRadiusPx = 2.5.dp.toPx()
                                val haloRadiusPx = 6.5.dp.toPx()

                                val auraBrush = Brush.radialGradient(
                                    colors = listOf(
                                        glowColor.copy(alpha = if (isLight) 0.18f else 0.15f),
                                        accentBright.copy(alpha = if (isLight) 0.08f else 0.06f),
                                        Color.Transparent
                                    ),
                                    center = center,
                                    radius = auraRadius
                                )
                                val orbBrush = Brush.radialGradient(
                                    colorStops = arrayOf(
                                        0.0f to orbPalette.orbCoreCenter,
                                        0.55f to orbPalette.orbCoreMid,
                                        1.0f to Color.Transparent
                                    ),
                                    center = center,
                                    radius = orbRadius
                                )
                                val rimCap = if (isLight) 0.25f else 0.19f
                                val rimColor = orbPalette.ringRest.copy(
                                    alpha = (orbPalette.ringRest.alpha * 1.55f).coerceAtMost(rimCap)
                                )
                                val ringSweepBrush = Brush.sweepGradient(
                                    0.00f to orbPalette.ringBright,
                                    0.14f to orbPalette.ringAccent,
                                    0.28f to orbPalette.ringRest,
                                    0.40f to orbPalette.ringAccent,
                                    0.50f to orbPalette.ringBright,
                                    0.64f to orbPalette.ringAccent,
                                    0.78f to orbPalette.ringRest,
                                    0.90f to orbPalette.ringAccent,
                                    1.00f to orbPalette.ringBright,
                                    center = center
                                )
                                val beadAngleRad = Math.toRadians(145.0)
                                val beadVisible = Offset(
                                    cx + (kotlin.math.cos(beadAngleRad) * ringRadius).toFloat(),
                                    cy + (kotlin.math.sin(beadAngleRad) * ringRadius).toFloat()
                                )
                                val beadTop = Offset(cx - ringRadius, cy)
                                val visibleHalo = Brush.radialGradient(
                                    colors = listOf(orbPalette.ringBright.copy(alpha = 0.42f), Color.Transparent),
                                    center = beadVisible,
                                    radius = haloRadiusPx
                                )

                                onDrawBehind {
                                    if (!noAmbientGlow) {
                                        drawCircle(brush = auraBrush, radius = auraRadius, center = center)
                                    }
                                    drawCircle(brush = orbBrush, radius = orbRadius, center = center)
                                    drawCircle(
                                        color = rimColor,
                                        radius = orbRadius * 0.94f,
                                        center = center,
                                        style = Stroke(width = innerRimStrokePx)
                                    )
                                    drawCircle(
                                        brush = ringSweepBrush,
                                        radius = ringRadius,
                                        center = center,
                                        style = Stroke(width = ringStrokePx, cap = StrokeCap.Round)
                                    )
                                    drawCircle(brush = visibleHalo, radius = haloRadiusPx, center = beadVisible)
                                    drawCircle(color = orbPalette.ringBright, radius = nodeRadiusPx, center = beadVisible)
                                    drawCircle(color = orbPalette.ringBright, radius = nodeRadiusPx, center = beadTop)
                                }
                            }
                        )

                        // Two alternating micro-star groups twinkling softly along the nocturnal upper-right arc
                        Spacer(
                            modifier = Modifier
                                .matchParentSize()
                                .graphicsLayer {
                                    alpha = 0.42f + 0.58f * breatheState.value
                                }
                                .drawWithCache {
                                    if (size.width <= 2f || size.height <= 2f) {
                                        return@drawWithCache onDrawBehind {}
                                    }
                                    val cx = size.width
                                    val cy = 0f
                                    val orbRadius = (size.minDimension * 0.68f)
                                        .coerceIn(136.dp.toPx(), 200.dp.toPx())
                                        .coerceAtLeast(1f)
                                    val starColor = orbPalette.ringBright.copy(alpha = if (isLight) 0.56f else 0.62f)
                                    val starDots = listOf(
                                        Triple(118.0, 1.34f, 1.7.dp.toPx()),
                                        Triple(142.0, 1.54f, 1.4.dp.toPx()),
                                        Triple(164.0, 1.38f, 1.8.dp.toPx())
                                    ).map { (deg, mult, rPx) ->
                                        val rad = Math.toRadians(deg)
                                        val r = orbRadius * mult
                                        Offset(
                                            cx + (kotlin.math.cos(rad) * r).toFloat(),
                                            cy + (kotlin.math.sin(rad) * r).toFloat()
                                        ) to rPx
                                    }
                                    onDrawBehind {
                                        starDots.forEach { (pt, rPx) ->
                                            drawCircle(color = starColor, radius = rPx, center = pt)
                                        }
                                    }
                                }
                        )
                        Spacer(
                            modifier = Modifier
                                .matchParentSize()
                                .graphicsLayer {
                                    alpha = 0.42f + 0.58f * (1f - breatheState.value)
                                }
                                .drawWithCache {
                                    if (size.width <= 2f || size.height <= 2f) {
                                        return@drawWithCache onDrawBehind {}
                                    }
                                    val cx = size.width
                                    val cy = 0f
                                    val orbRadius = (size.minDimension * 0.68f)
                                        .coerceIn(136.dp.toPx(), 200.dp.toPx())
                                        .coerceAtLeast(1f)
                                    val starColor = orbPalette.ringAccent.copy(alpha = if (isLight) 0.52f else 0.58f)
                                    val starDots = listOf(
                                        Triple(129.0, 1.46f, 1.5.dp.toPx()),
                                        Triple(154.0, 1.24f, 1.3.dp.toPx())
                                    ).map { (deg, mult, rPx) ->
                                        val rad = Math.toRadians(deg)
                                        val r = orbRadius * mult
                                        Offset(
                                            cx + (kotlin.math.cos(rad) * r).toFloat(),
                                            cy + (kotlin.math.sin(rad) * r).toFloat()
                                        ) to rPx
                                    }
                                    onDrawBehind {
                                        starDots.forEach { (pt, rPx) ->
                                            drawCircle(color = starColor, radius = rPx, center = pt)
                                        }
                                    }
                                }
                        )
                    }
                }
            }
        }
    }
}


