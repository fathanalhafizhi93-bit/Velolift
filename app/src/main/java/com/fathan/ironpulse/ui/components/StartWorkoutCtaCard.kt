package com.fathan.ironpulse.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.model.ResolvedWorkoutCtaVisual
import com.fathan.ironpulse.model.WorkoutCtaVariant
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun StartWorkoutCtaCard(
    title: String,
    subtitle: String,
    completedSets: Int,
    totalSets: Int,
    allExercisesDone: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    visualOverride: ResolvedWorkoutCtaVisual? = null,
    variantOverride: WorkoutCtaVariant? = null,
    nextExerciseLabel: String? = null,
    activeAnimation: Boolean = true,
    noAnimOverride: Boolean? = null,
    buttonTestTag: String = "start_workout_cta",
    compact: Boolean = false
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = noAnimOverride ?: tokens.performance.noAnimations
    val suppressGlow = tokens.performance.noAmbientGlow
    val motionSpec = LocalThemeMotionSpec.current
    val visual = visualOverride ?: tokens.workoutCtaTheme.resolveVisual(tokens.uiTheme)
    val variant = variantOverride ?: tokens.workoutCtaVariant
    val animRunning = activeAnimation && !noAnim

    val spec = remember(
        visual,
        allExercisesDone,
        tokens.accentColor,
        tokens.onAccentColor,
        tokens.isLightTheme,
        tokens.successColor,
        tokens.cardRadius
    ) {
        resolveStartWorkoutCtaPalette(
            visual = visual,
            allExercisesDone = allExercisesDone,
            tokens = tokens
        )
    }

    val animatedBase = animateColorAsState(
        targetValue = spec.baseColor,
        animationSpec = if (noAnim) tween(0) else tween(220),
        label = "workoutCtaBase_${visual.wireValue}"
    )
    val animatedTitle = animateColorAsState(
        targetValue = spec.titleColor,
        animationSpec = if (noAnim) tween(0) else tween(200),
        label = "workoutCtaTitle_${visual.wireValue}"
    )

    val shape: Shape = remember(variant, spec.cornerRadiusDp) {
        when (variant) {
            WorkoutCtaVariant.PULSE_GLOW -> CircleShape
            WorkoutCtaVariant.KINETIC_BORDER -> CutCornerShape(14.dp)
            WorkoutCtaVariant.SHIMMER_PRISM -> RoundedCornerShape(
                topStart = 28.dp,
                bottomEnd = 28.dp,
                topEnd = 4.dp,
                bottomStart = 4.dp
            )
            WorkoutCtaVariant.WAVE_SURGE -> RoundedCornerShape(30.dp)
            WorkoutCtaVariant.RADAR_SWEEP -> CircleShape
            WorkoutCtaVariant.NEXT_UP_FOCUS -> RoundedCornerShape(18.dp)
            WorkoutCtaVariant.PROGRESS_FILL -> RoundedCornerShape(14.dp)
            WorkoutCtaVariant.SPARK_LAUNCH -> RoundedCornerShape(12.dp)
            WorkoutCtaVariant.RADIAL_GAUGE -> RoundedCornerShape(22.dp)
            WorkoutCtaVariant.TICKET_STUB -> createTicketPassShape(stubFraction = 0.68f)
            WorkoutCtaVariant.CHEVRON_RAIL -> createChevronRailShape()
            WorkoutCtaVariant.CHRONO_PILL -> CircleShape
            WorkoutCtaVariant.SPLIT_DOCK,
            WorkoutCtaVariant.MONOLITH_STACK,
            WorkoutCtaVariant.CLASSIC -> RoundedCornerShape(spec.cornerRadiusDp.dp)
        }
    }

    val iconWellShape = remember(visual, variant) {
        when {
            variant == WorkoutCtaVariant.PULSE_GLOW ||
                variant == WorkoutCtaVariant.RADAR_SWEEP -> CircleShape
            variant == WorkoutCtaVariant.KINETIC_BORDER -> CutCornerShape(6.dp)
            variant == WorkoutCtaVariant.SPLIT_DOCK ||
                variant == WorkoutCtaVariant.SPARK_LAUNCH -> RoundedCornerShape(9.dp)
            visual == ResolvedWorkoutCtaVisual.OBSIDIAN_OLED_NATIVE -> RoundedCornerShape(9.dp)
            visual == ResolvedWorkoutCtaVisual.STUDIO_SLATE_NATIVE -> RoundedCornerShape(10.dp)
            visual == ResolvedWorkoutCtaVisual.TONAL_VELVET_NATIVE ||
                visual == ResolvedWorkoutCtaVisual.SKY_GLASS_NATIVE -> CircleShape
            else -> RoundedCornerShape(12.dp)
        }
    }

    val borderStroke = remember(spec, variant) {
        val width = when (variant) {
            WorkoutCtaVariant.KINETIC_BORDER -> 0.5f
            WorkoutCtaVariant.CHEVRON_RAIL, WorkoutCtaVariant.TICKET_STUB -> 1.15f
            else -> spec.borderWidthDp
        }
        if (spec.borderBrush != null) {
            BorderStroke(width.dp, spec.borderBrush)
        } else {
            BorderStroke(width.dp, spec.borderColor)
        }
    }

    val targetProgress = remember(completedSets, totalSets, allExercisesDone) {
        when {
            allExercisesDone -> 1f
            totalSets > 0 -> (completedSets.toFloat() / totalSets.toFloat()).coerceIn(0f, 1f)
            else -> 0f
        }
    }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = if (noAnim) tween(0) else tween(480, easing = FastOutSlowInEasing),
        label = "ctaProgressFill"
    )

    val pulseProgress: Float
    val shimmerProgress: Float
    val arrowSlideFraction: Float
    val orbitAngleDeg: Float
    if (animRunning && variant != WorkoutCtaVariant.CLASSIC) {
        val transition = rememberInfiniteTransition(label = "ctaVariantInfinite_${variant.wireValue}")
        val pulseState = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1650, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ctaPulse"
        )
        val sweepState = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ctaOrbitSweep"
        )
        pulseProgress = pulseState.value
        shimmerProgress = sweepState.value
        arrowSlideFraction = pulseState.value
        orbitAngleDeg = sweepState.value * 360f
    } else {
        pulseProgress = 0.25f
        shimmerProgress = 0f
        arrowSlideFraction = 0f
        orbitAngleDeg = 35f
    }

    val cleanNextName = remember(nextExerciseLabel) {
        nextExerciseLabel
            ?.trim()
            ?.removePrefix("Berikutnya:")
            ?.removePrefix("Next:")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
    }

    // --- RADICALLY DISTINCT COMPOSITE SILHOUETTES ---
    when (variant) {
        WorkoutCtaVariant.SPLIT_DOCK -> {
            SplitDockCompositeCta(
                title = title,
                subtitle = subtitle,
                cleanNextName = cleanNextName,
                completedSets = completedSets,
                totalSets = totalSets,
                allExercisesDone = allExercisesDone,
                visual = visual,
                spec = spec,
                animatedBase = animatedBase.value,
                animatedTitle = animatedTitle.value,
                borderStroke = borderStroke,
                animRunning = animRunning,
                noAnim = noAnim,
                suppressGlow = suppressGlow,
                motionSpec = motionSpec,
                compact = compact,
                buttonTestTag = buttonTestTag,
                onClick = onClick,
                modifier = modifier
            )
            return
        }

        WorkoutCtaVariant.RADAR_SWEEP -> {
            RadarSweepCompositeCta(
                title = title,
                subtitle = subtitle,
                cleanNextName = cleanNextName,
                completedSets = completedSets,
                totalSets = totalSets,
                targetProgress = targetProgress,
                allExercisesDone = allExercisesDone,
                visual = visual,
                spec = spec,
                animatedBase = animatedBase.value,
                animatedTitle = animatedTitle.value,
                borderStroke = borderStroke,
                orbitAngleDeg = orbitAngleDeg,
                animRunning = animRunning,
                noAnim = noAnim,
                suppressGlow = suppressGlow,
                motionSpec = motionSpec,
                compact = compact,
                buttonTestTag = buttonTestTag,
                onClick = onClick,
                modifier = modifier
            )
            return
        }

        WorkoutCtaVariant.CHRONO_PILL -> {
            ChronoPillCompositeCta(
                title = title,
                subtitle = subtitle,
                cleanNextName = cleanNextName,
                completedSets = completedSets,
                totalSets = totalSets,
                targetProgress = targetProgress,
                allExercisesDone = allExercisesDone,
                visual = visual,
                spec = spec,
                animatedBase = animatedBase.value,
                animatedTitle = animatedTitle.value,
                borderStroke = borderStroke,
                shimmerProgress = shimmerProgress,
                pulseProgress = pulseProgress,
                animRunning = animRunning,
                noAnim = noAnim,
                suppressGlow = suppressGlow,
                motionSpec = motionSpec,
                compact = compact,
                buttonTestTag = buttonTestTag,
                onClick = onClick,
                modifier = modifier
            )
            return
        }

        WorkoutCtaVariant.MONOLITH_STACK -> {
            MonolithStackCompositeCta(
                title = title,
                subtitle = subtitle,
                cleanNextName = cleanNextName,
                completedSets = completedSets,
                totalSets = totalSets,
                animatedProgress = animatedProgress,
                allExercisesDone = allExercisesDone,
                visual = visual,
                spec = spec,
                animatedBase = animatedBase.value,
                animatedTitle = animatedTitle.value,
                borderStroke = borderStroke,
                animRunning = animRunning,
                noAnim = noAnim,
                suppressGlow = suppressGlow,
                motionSpec = motionSpec,
                compact = compact,
                buttonTestTag = buttonTestTag,
                onClick = onClick,
                modifier = modifier
            )
            return
        }

        else -> Unit
    }

    val minCardHeight = when (variant) {
        WorkoutCtaVariant.RADIAL_GAUGE -> if (compact) 104.dp else 116.dp
        WorkoutCtaVariant.NEXT_UP_FOCUS -> if (compact) 94.dp else 104.dp
        WorkoutCtaVariant.WAVE_SURGE -> if (compact) 78.dp else 88.dp
        WorkoutCtaVariant.PROGRESS_FILL -> if (compact) 70.dp else 78.dp
        WorkoutCtaVariant.CHEVRON_RAIL -> if (compact) 70.dp else 78.dp
        WorkoutCtaVariant.TICKET_STUB -> if (compact) 68.dp else 76.dp
        WorkoutCtaVariant.PULSE_GLOW -> if (compact) 62.dp else 70.dp
        WorkoutCtaVariant.SPARK_LAUNCH -> if (compact) 58.dp else 64.dp
        else -> if (compact) 62.dp else 68.dp
    }

    val containerWidthFraction = if (variant == WorkoutCtaVariant.PULSE_GLOW) 0.84f else 1f

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        IronPulseTonalSurface(
            onClick = onClick,
            shape = shape,
            baseColor = animatedBase.value,
            isAccent = spec.isAccentSurface,
            contentColor = animatedTitle.value,
            border = borderStroke,
            pressedScale = 0.975f,
            modifier = Modifier
                .fillMaxWidth(containerWidthFraction)
                .testTag(buttonTestTag),
            visualModifier = Modifier.defaultMinSize(minHeight = minCardHeight)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("${buttonTestTag}_variant_${variant.wireValue}")
            ) {
                StartWorkoutCtaAtmosphere(
                    visual = visual,
                    tokens = tokens,
                    active = animRunning,
                    calmCompleted = allExercisesDone,
                    suppressGlow = suppressGlow,
                    exposePrimaryGalaxyTag = buttonTestTag == "start_workout_cta",
                    modifier = Modifier
                        .matchParentSize()
                        .testTag("${buttonTestTag}_visual_${visual.wireValue}")
                )

                StartWorkoutCtaEffectCanvas(
                    variant = variant,
                    spec = spec,
                    animatedProgress = animatedProgress,
                    pulseProgress = pulseProgress,
                    shimmerProgress = shimmerProgress,
                    orbitAngleDeg = orbitAngleDeg,
                    animRunning = animRunning,
                    allExercisesDone = allExercisesDone,
                    suppressGlow = suppressGlow,
                    modifier = Modifier.matchParentSize()
                )

                GpuSheenOverlay(
                    active = !allExercisesDone && animRunning && !suppressGlow &&
                        variant != WorkoutCtaVariant.KINETIC_BORDER &&
                        variant != WorkoutCtaVariant.SHIMMER_PRISM,
                    tint = spec.sheenTint,
                    peakAlpha = motionSpec.sheenPeakAlpha * 0.85f,
                    durationMs = motionSpec.sheenDurationMs,
                    modifier = Modifier.matchParentSize()
                )

                when (variant) {
                    WorkoutCtaVariant.NEXT_UP_FOCUS -> CtaNextUpFocusContent(
                        title = title,
                        subtitle = subtitle,
                        cleanNextName = cleanNextName,
                        completedSets = completedSets,
                        totalSets = totalSets,
                        allExercisesDone = allExercisesDone,
                        spec = spec,
                        animatedTitleColor = animatedTitle.value,
                        arrowSlideFraction = arrowSlideFraction,
                        animRunning = animRunning,
                        compact = compact,
                        lang = lang,
                        tokens = tokens
                    )

                    WorkoutCtaVariant.PULSE_GLOW -> CtaPulseGlowCenteredContent(
                        title = title,
                        subtitle = subtitle,
                        cleanNextName = cleanNextName,
                        targetProgress = targetProgress,
                        allExercisesDone = allExercisesDone,
                        spec = spec,
                        animatedTitleColor = animatedTitle.value,
                        pulseProgress = pulseProgress,
                        animRunning = animRunning,
                        suppressGlow = suppressGlow,
                        compact = compact,
                        lang = lang,
                        tokens = tokens
                    )

                    WorkoutCtaVariant.PROGRESS_FILL -> CtaProgressFillTankContent(
                        title = title,
                        subtitle = subtitle,
                        cleanNextName = cleanNextName,
                        completedSets = completedSets,
                        totalSets = totalSets,
                        targetProgress = targetProgress,
                        allExercisesDone = allExercisesDone,
                        spec = spec,
                        animatedTitleColor = animatedTitle.value,
                        compact = compact,
                        lang = lang,
                        tokens = tokens
                    )

                    WorkoutCtaVariant.RADIAL_GAUGE -> CtaRadialGaugeContent(
                        title = title,
                        subtitle = subtitle,
                        cleanNextName = cleanNextName,
                        completedSets = completedSets,
                        totalSets = totalSets,
                        animatedProgress = animatedProgress,
                        targetProgress = targetProgress,
                        allExercisesDone = allExercisesDone,
                        spec = spec,
                        animatedTitleColor = animatedTitle.value,
                        pulseProgress = pulseProgress,
                        animRunning = animRunning,
                        compact = compact,
                        lang = lang,
                        tokens = tokens
                    )

                    WorkoutCtaVariant.TICKET_STUB -> CtaTicketStubContent(
                        title = title,
                        subtitle = subtitle,
                        cleanNextName = cleanNextName,
                        completedSets = completedSets,
                        totalSets = totalSets,
                        targetProgress = targetProgress,
                        allExercisesDone = allExercisesDone,
                        spec = spec,
                        animatedTitleColor = animatedTitle.value,
                        arrowSlideFraction = arrowSlideFraction,
                        animRunning = animRunning,
                        compact = compact,
                        lang = lang,
                        tokens = tokens
                    )

                    WorkoutCtaVariant.CHEVRON_RAIL -> CtaChevronRailContent(
                        title = title,
                        subtitle = subtitle,
                        cleanNextName = cleanNextName,
                        completedSets = completedSets,
                        totalSets = totalSets,
                        animatedProgress = animatedProgress,
                        allExercisesDone = allExercisesDone,
                        spec = spec,
                        animatedTitleColor = animatedTitle.value,
                        shimmerProgress = shimmerProgress,
                        animRunning = animRunning,
                        compact = compact,
                        lang = lang,
                        tokens = tokens
                    )

                    WorkoutCtaVariant.WAVE_SURGE -> {
                        // Tall centered floating launch pill suspended over liquid waves
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = if (compact) 12.dp else 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.28f))
                                    .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                                    .padding(horizontal = 14.dp, vertical = 5.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    ThemedIcon(
                                        icon = if (allExercisesDone) IronPulseIcon.CHECK_CIRCLE else IronPulseIcon.PLAY,
                                        contentDescription = null,
                                        tint = Color.White,
                                        size = 14.dp
                                    )
                                    Text(
                                        text = title,
                                        fontFamily = tokens.fontPack.displayFont,
                                        fontSize = if (compact) 14.sp else 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Text(
                                text = if (!allExercisesDone && cleanNextName != null) {
                                    "$cleanNextName · $completedSets/$totalSets"
                                } else subtitle,
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = animatedTitle.value,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    WorkoutCtaVariant.SPARK_LAUNCH -> {
                        // Sleek left track + oversized full-height solid accent trigger block on right
                        val remainingSets = (totalSets - completedSets).coerceAtLeast(0)
                        val shift1 = if (animRunning && !allExercisesDone) arrowSlideFraction * 5f else 0f
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(0.74f)
                                    .padding(start = 14.dp, end = 10.dp, top = 11.dp, bottom = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = title,
                                    fontFamily = tokens.fontPack.displayFont,
                                    fontSize = if (compact) 14.5.sp else 15.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = animatedTitle.value,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (!allExercisesDone && cleanNextName != null) {
                                        "$cleanNextName · ${lang.t("Sisa", "Left")} $remainingSets"
                                    } else subtitle,
                                    fontFamily = tokens.fontPack.monoFont,
                                    fontSize = 10.5.sp,
                                    color = spec.subtitleColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(0.26f)
                                    .fillMaxHeight()
                                    .background(if (allExercisesDone) Color(0xFF22C55E) else spec.leadingTint)
                                    .padding(horizontal = 8.dp, vertical = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                                    ThemedIcon(
                                        icon = IronPulseIcon.CHEVRON_RIGHT,
                                        contentDescription = null,
                                        tint = spec.onLeadingTint.copy(alpha = 0.55f),
                                        size = 18.dp,
                                        modifier = Modifier.graphicsLayer { translationX = shift1 * 0.5f }
                                    )
                                    ThemedIcon(
                                        icon = IronPulseIcon.CHEVRON_RIGHT,
                                        contentDescription = null,
                                        tint = spec.onLeadingTint,
                                        size = 18.dp,
                                        modifier = Modifier.graphicsLayer { translationX = shift1 }
                                    )
                                }
                            }
                        }
                    }

                    WorkoutCtaVariant.SHIMMER_PRISM -> {
                        // Diagonal corner color wedge on left + 45-degree diamond icon + crisp editorial text
                        val remainingSets = (totalSets - completedSets).coerceAtLeast(0)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = if (compact) 12.dp else 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (compact) 34.dp else 38.dp)
                                    .graphicsLayer { rotationZ = 45f }
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(spec.baseColor.copy(alpha = 0.92f))
                                    .border(1.4.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(9.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                ThemedIcon(
                                    icon = if (allExercisesDone) IronPulseIcon.CHECK_CIRCLE else IronPulseIcon.SPARKLE,
                                    contentDescription = null,
                                    tint = spec.leadingTint,
                                    size = 17.dp,
                                    modifier = Modifier.graphicsLayer { rotationZ = -45f }
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = title,
                                    fontFamily = tokens.fontPack.displayFont,
                                    fontSize = if (compact) 15.sp else 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = animatedTitle.value,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (!allExercisesDone && cleanNextName != null) {
                                        "$cleanNextName · ${lang.t("Sisa", "Left")} $remainingSets"
                                    } else subtitle,
                                    fontFamily = tokens.fontPack.bodyFont,
                                    fontSize = 11.5.sp,
                                    color = spec.subtitleColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            ThemedIcon(
                                icon = IronPulseIcon.FORWARD,
                                contentDescription = null,
                                tint = Color.White,
                                size = 18.dp
                            )
                        }
                    }

                    // CLASSIC & KINETIC_BORDER
                    else -> {
                        val isKinetic = variant == WorkoutCtaVariant.KINETIC_BORDER
                        val metricText = if (isKinetic) "[$completedSets/$totalSets]" else "$completedSets/$totalSets"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = if (compact) 14.dp else 16.dp,
                                    vertical = if (compact) 11.dp else 13.dp
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (compact) 36.dp else 40.dp)
                                    .clip(iconWellShape)
                                    .background(spec.iconWellBg)
                                    .border(1.dp, spec.iconWellBorder, iconWellShape),
                                contentAlignment = Alignment.Center
                            ) {
                                ThemedIcon(
                                    icon = if (allExercisesDone) IronPulseIcon.CHECK_CIRCLE else IronPulseIcon.EXERCISES,
                                    contentDescription = null,
                                    tint = spec.leadingTint,
                                    size = if (compact) 17.dp else 19.dp
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (isKinetic) "// $title" else title,
                                    fontFamily = if (isKinetic) tokens.fontPack.monoFont else tokens.fontPack.displayFont,
                                    fontSize = if (compact) 14.5.sp else 15.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = animatedTitle.value,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isKinetic && !allExercisesDone && cleanNextName != null) {
                                        "$cleanNextName · $subtitle"
                                    } else subtitle,
                                    fontFamily = if (isKinetic) tokens.fontPack.monoFont else tokens.fontPack.bodyFont,
                                    fontSize = 11.5.sp,
                                    color = spec.subtitleColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(if (isKinetic) CutCornerShape(5.dp) else RoundedCornerShape(999.dp))
                                    .background(spec.badgeBg)
                                    .border(
                                        1.dp,
                                        spec.badgeBorder,
                                        if (isKinetic) CutCornerShape(5.dp) else RoundedCornerShape(999.dp)
                                    )
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                AnimatedMetricText(
                                    text = metricText,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp,
                                    color = spec.badgeTextColor
                                )
                            }
                            ThemedIcon(
                                icon = IronPulseIcon.FORWARD,
                                contentDescription = null,
                                tint = spec.trailingTint,
                                size = 18.dp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RadarSweepCompositeCta(
    title: String,
    subtitle: String,
    cleanNextName: String?,
    completedSets: Int,
    totalSets: Int,
    targetProgress: Float,
    allExercisesDone: Boolean,
    visual: ResolvedWorkoutCtaVisual,
    spec: StartWorkoutCtaPalette,
    animatedBase: Color,
    animatedTitle: Color,
    borderStroke: BorderStroke,
    orbitAngleDeg: Float,
    animRunning: Boolean,
    noAnim: Boolean,
    suppressGlow: Boolean,
    motionSpec: ThemeMotionSpec,
    compact: Boolean,
    buttonTestTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val interactionSource = remember { MutableInteractionSource() }
    val radarTint = if (allExercisesDone) Color(0xFF4ADE80) else spec.leadingTint
    val orbSize = if (compact) 68.dp else 76.dp
    val pct = (targetProgress * 100f).roundToInt()

    // Asymmetric protruding large circular radar orb docked onto a slimmer control bar
    Box(
        modifier = modifier
            .fillMaxWidth()
            .tactilePress(pressedScale = 0.975f, disabledByPerf = noAnim)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false),
                role = Role.Button,
                onClick = onClick
            )
            .testTag(buttonTestTag),
        contentAlignment = Alignment.CenterStart
    ) {
        // Slim right control bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = orbSize * 0.45f)
                .defaultMinSize(minHeight = if (compact) 52.dp else 58.dp)
                .clip(RoundedCornerShape(topEnd = 18.dp, bottomEnd = 18.dp, topStart = 8.dp, bottomStart = 8.dp))
                .background(animatedBase)
                .border(
                    borderStroke,
                    RoundedCornerShape(topEnd = 18.dp, bottomEnd = 18.dp, topStart = 8.dp, bottomStart = 8.dp)
                )
                .testTag("${buttonTestTag}_variant_radar-sweep")
        ) {
            StartWorkoutCtaAtmosphere(
                visual = visual,
                tokens = tokens,
                active = animRunning,
                calmCompleted = allExercisesDone,
                suppressGlow = suppressGlow,
                exposePrimaryGalaxyTag = buttonTestTag == "start_workout_cta",
                modifier = Modifier
                    .matchParentSize()
                    .testTag("${buttonTestTag}_visual_${visual.wireValue}")
            )
            GpuSheenOverlay(
                active = !allExercisesDone && animRunning && !suppressGlow,
                tint = spec.sheenTint,
                peakAlpha = motionSpec.sheenPeakAlpha * 0.75f,
                durationMs = motionSpec.sheenDurationMs,
                modifier = Modifier.matchParentSize()
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = orbSize * 0.62f, end = 14.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = title,
                        fontFamily = tokens.fontPack.displayFont,
                        fontSize = if (compact) 14.sp else 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = animatedTitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (!allExercisesDone && cleanNextName != null) {
                            "${lang.t("Target", "Target")}: $cleanNextName"
                        } else subtitle,
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 10.5.sp,
                        color = spec.subtitleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$pct%",
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = radarTint
                    )
                    Text(
                        text = "$completedSets/$totalSets",
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 9.sp,
                        color = spec.subtitleColor
                    )
                }
            }
        }

        // Protruding oversized Radar Orb on the left
        Box(
            modifier = Modifier
                .size(orbSize)
                .clip(CircleShape)
                .background(Color(0xFF040914))
                .border(2.dp, radarTint.copy(alpha = 0.85f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val c = center
                val r = size.minDimension * 0.44f
                drawCircle(radarTint.copy(alpha = 0.25f), r * 0.65f, c, style = Stroke(1.dp.toPx()))
                drawLine(radarTint.copy(alpha = 0.22f), Offset(c.x - r, c.y), Offset(c.x + r, c.y), 0.8.dp.toPx())
                drawLine(radarTint.copy(alpha = 0.22f), Offset(c.x, c.y - r), Offset(c.x, c.y + r), 0.8.dp.toPx())
                if (!allExercisesDone) {
                    val startA = if (animRunning) orbitAngleDeg - 52f else -45f
                    drawArc(
                        color = radarTint.copy(alpha = 0.46f),
                        startAngle = startA,
                        sweepAngle = 62f,
                        useCenter = true,
                        topLeft = Offset(c.x - r, c.y - r),
                        size = Size(r * 2f, r * 2f)
                    )
                    val rad = Math.toRadians((startA + 62f).toDouble())
                    drawLine(
                        color = radarTint,
                        start = c,
                        end = Offset(c.x + cos(rad).toFloat() * r, c.y + sin(rad).toFloat() * r),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
            ThemedIcon(
                icon = if (allExercisesDone) IronPulseIcon.CHECK_CIRCLE else IronPulseIcon.PLAY,
                contentDescription = null,
                tint = Color.White,
                size = 20.dp
            )
        }
    }
}

@Composable
private fun SplitDockCompositeCta(
    title: String,
    subtitle: String,
    cleanNextName: String?,
    completedSets: Int,
    totalSets: Int,
    allExercisesDone: Boolean,
    visual: ResolvedWorkoutCtaVisual,
    spec: StartWorkoutCtaPalette,
    animatedBase: Color,
    animatedTitle: Color,
    borderStroke: BorderStroke,
    animRunning: Boolean,
    noAnim: Boolean,
    suppressGlow: Boolean,
    motionSpec: ThemeMotionSpec,
    compact: Boolean,
    buttonTestTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val interactionSource = remember { MutableInteractionSource() }
    val leftShape = RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp, topEnd = 6.dp, bottomEnd = 6.dp)
    val rightShape = RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 18.dp, bottomEnd = 18.dp)
    val minH = if (compact) 68.dp else 76.dp
    val podAccentBg = if (allExercisesDone) Color(0xFF22C55E) else spec.leadingTint

    Row(
        modifier = modifier
            .fillMaxWidth()
            .tactilePress(pressedScale = 0.975f, disabledByPerf = noAnim)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                role = Role.Button,
                onClick = onClick
            )
            .testTag(buttonTestTag),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Pod: SOLID high-contrast accent launch block!
        Box(
            modifier = Modifier
                .weight(1.18f)
                .defaultMinSize(minHeight = minH)
                .clip(leftShape)
                .background(podAccentBg)
                .border(1.2.dp, Color.White.copy(alpha = 0.35f), leftShape)
                .testTag("${buttonTestTag}_variant_split-dock")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (compact) 12.dp else 14.dp, vertical = if (compact) 12.dp else 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(if (compact) 32.dp else 36.dp)
                        .clip(CircleShape)
                        .background(spec.onLeadingTint.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        icon = if (allExercisesDone) IronPulseIcon.CHECK_CIRCLE else IronPulseIcon.PLAY,
                        contentDescription = null,
                        tint = spec.onLeadingTint,
                        size = 18.dp
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = title,
                        fontFamily = tokens.fontPack.displayFont,
                        fontSize = if (compact) 14.sp else 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = spec.onLeadingTint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        fontFamily = tokens.fontPack.bodyFont,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = spec.onLeadingTint.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Right Pod: Dark Theme-Atmosphere Next-Up Telemetry Pod
        Box(
            modifier = Modifier
                .weight(0.92f)
                .defaultMinSize(minHeight = minH)
                .clip(rightShape)
                .background(animatedBase)
                .border(borderStroke, rightShape),
            contentAlignment = Alignment.CenterEnd
        ) {
            StartWorkoutCtaAtmosphere(
                visual = visual,
                tokens = tokens,
                active = animRunning,
                calmCompleted = allExercisesDone,
                suppressGlow = suppressGlow,
                exposePrimaryGalaxyTag = buttonTestTag == "start_workout_cta",
                modifier = Modifier
                    .matchParentSize()
                    .testTag("${buttonTestTag}_visual_${visual.wireValue}")
            )
            GpuSheenOverlay(
                active = !allExercisesDone && animRunning && !suppressGlow,
                tint = spec.sheenTint,
                peakAlpha = motionSpec.sheenPeakAlpha * 0.7f,
                durationMs = motionSpec.sheenDurationMs,
                modifier = Modifier.matchParentSize()
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (compact) 10.dp else 12.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = if (allExercisesDone) lang.t("TUNTAS", "DONE") else lang.t("BERIKUTNYA", "NEXT UP"),
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp,
                    color = spec.leadingTint,
                    maxLines = 1
                )
                Text(
                    text = if (!allExercisesDone && cleanNextName != null) cleanNextName else "$completedSets/$totalSets",
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = animatedTitle,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$completedSets/$totalSets ${lang.t("set", "sets")}",
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 9.sp,
                    color = spec.subtitleColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ChronoPillCompositeCta(
    title: String,
    subtitle: String,
    cleanNextName: String?,
    completedSets: Int,
    totalSets: Int,
    targetProgress: Float,
    allExercisesDone: Boolean,
    visual: ResolvedWorkoutCtaVisual,
    spec: StartWorkoutCtaPalette,
    animatedBase: Color,
    animatedTitle: Color,
    borderStroke: BorderStroke,
    shimmerProgress: Float,
    pulseProgress: Float,
    animRunning: Boolean,
    noAnim: Boolean,
    suppressGlow: Boolean,
    motionSpec: ThemeMotionSpec,
    compact: Boolean,
    buttonTestTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val interactionSource = remember { MutableInteractionSource() }
    val pct = (targetProgress * 100f).roundToInt()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .tactilePress(pressedScale = 0.975f, disabledByPerf = noAnim)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false),
                role = Role.Button,
                onClick = onClick
            )
            .testTag(buttonTestTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy((-4).dp)
    ) {
        // Slim Chrono Telemetry Collar docked over main capsule
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .background(spec.leadingTint)
                .padding(horizontal = 14.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .graphicsLayer {
                        alpha = if (animRunning && !allExercisesDone) 0.45f + pulseProgress * 0.55f else 1f
                    }
                    .clip(CircleShape)
                    .background(spec.onLeadingTint)
            )
            Text(
                text = if (allExercisesDone) {
                    lang.t("SESI SELESAI · $completedSets/$totalSets SET", "SESSION DONE · $completedSets/$totalSets SETS")
                } else {
                    lang.t("CHRONO AKTIF · $completedSets/$totalSets SET · $pct%", "CHRONO LIVE · $completedSets/$totalSets SETS · $pct%")
                },
                fontFamily = tokens.fontPack.monoFont,
                fontSize = 9.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp,
                color = spec.onLeadingTint,
                maxLines = 1
            )
        }

        // Main Full-Pill Launch Capsule with Bottom Stopwatch Ruler Ticks
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = if (compact) 58.dp else 66.dp)
                .clip(CircleShape)
                .background(animatedBase)
                .border(borderStroke, CircleShape)
                .testTag("${buttonTestTag}_variant_chrono-pill")
        ) {
            StartWorkoutCtaAtmosphere(
                visual = visual,
                tokens = tokens,
                active = animRunning,
                calmCompleted = allExercisesDone,
                suppressGlow = suppressGlow,
                exposePrimaryGalaxyTag = buttonTestTag == "start_workout_cta",
                modifier = Modifier
                    .matchParentSize()
                    .testTag("${buttonTestTag}_visual_${visual.wireValue}")
            )
            StartWorkoutCtaEffectCanvas(
                variant = WorkoutCtaVariant.CHRONO_PILL,
                spec = spec,
                animatedProgress = targetProgress,
                pulseProgress = pulseProgress,
                shimmerProgress = shimmerProgress,
                orbitAngleDeg = 0f,
                animRunning = animRunning,
                allExercisesDone = allExercisesDone,
                suppressGlow = suppressGlow,
                modifier = Modifier.matchParentSize()
            )
            GpuSheenOverlay(
                active = !allExercisesDone && animRunning && !suppressGlow,
                tint = spec.sheenTint,
                peakAlpha = motionSpec.sheenPeakAlpha * 0.8f,
                durationMs = motionSpec.sheenDurationMs,
                modifier = Modifier.matchParentSize()
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (compact) 16.dp else 18.dp, vertical = if (compact) 11.dp else 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ThemedIcon(
                    icon = if (allExercisesDone) IronPulseIcon.CHECK_CIRCLE else IronPulseIcon.TIMER,
                    contentDescription = null,
                    tint = spec.leadingTint,
                    size = 20.dp
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = title,
                        fontFamily = tokens.fontPack.displayFont,
                        fontSize = if (compact) 14.5.sp else 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = animatedTitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (!allExercisesDone && cleanNextName != null) {
                            "${lang.t("Berikutnya", "Next")}: $cleanNextName · $subtitle"
                        } else subtitle,
                        fontFamily = tokens.fontPack.bodyFont,
                        fontSize = 11.sp,
                        color = spec.subtitleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(spec.badgeBg)
                        .border(1.dp, spec.badgeBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        icon = IronPulseIcon.FORWARD,
                        contentDescription = null,
                        tint = spec.leadingTint,
                        size = 15.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun MonolithStackCompositeCta(
    title: String,
    subtitle: String,
    cleanNextName: String?,
    completedSets: Int,
    totalSets: Int,
    animatedProgress: Float,
    allExercisesDone: Boolean,
    visual: ResolvedWorkoutCtaVisual,
    spec: StartWorkoutCtaPalette,
    animatedBase: Color,
    animatedTitle: Color,
    borderStroke: BorderStroke,
    animRunning: Boolean,
    noAnim: Boolean,
    suppressGlow: Boolean,
    motionSpec: ThemeMotionSpec,
    compact: Boolean,
    buttonTestTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val interactionSource = remember { MutableInteractionSource() }
    val deckShape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .tactilePress(pressedScale = 0.975f, disabledByPerf = noAnim)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false),
                role = Role.Button,
                onClick = onClick
            )
            .testTag(buttonTestTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Elevated Foreground Deck Card topped with crisp accent bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = if (compact) 68.dp else 76.dp)
                .clip(deckShape)
                .background(animatedBase)
                .border(borderStroke, deckShape)
                .testTag("${buttonTestTag}_variant_monolith-stack")
        ) {
            StartWorkoutCtaAtmosphere(
                visual = visual,
                tokens = tokens,
                active = animRunning,
                calmCompleted = allExercisesDone,
                suppressGlow = suppressGlow,
                exposePrimaryGalaxyTag = buttonTestTag == "start_workout_cta",
                modifier = Modifier
                    .matchParentSize()
                    .testTag("${buttonTestTag}_visual_${visual.wireValue}")
            )
            GpuSheenOverlay(
                active = !allExercisesDone && animRunning && !suppressGlow,
                tint = spec.sheenTint,
                peakAlpha = motionSpec.sheenPeakAlpha * 0.85f,
                durationMs = motionSpec.sheenDurationMs,
                modifier = Modifier.matchParentSize()
            )
            Column(modifier = Modifier.fillMaxWidth()) {
                // Top Monolith Solid Accent Cap Rule
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(if (allExercisesDone) Color(0xFF4ADE80) else spec.leadingTint)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (compact) 14.dp else 16.dp, vertical = if (compact) 10.dp else 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Text(
                                text = title,
                                fontFamily = tokens.fontPack.displayFont,
                                fontSize = if (compact) 15.sp else 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = animatedTitle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (!allExercisesDone && cleanNextName != null) {
                                    "${lang.t("Berikutnya", "Next")}: $cleanNextName · $subtitle"
                                } else subtitle,
                                fontFamily = tokens.fontPack.bodyFont,
                                fontSize = 11.5.sp,
                                color = spec.subtitleColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(spec.badgeBg)
                                .border(1.dp, spec.badgeBorder, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "$completedSets/$totalSets",
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = spec.badgeTextColor
                            )
                        }
                        ThemedIcon(
                            icon = IronPulseIcon.FORWARD,
                            contentDescription = null,
                            tint = spec.leadingTint,
                            size = 18.dp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress.coerceIn(0.05f, 1f))
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(if (allExercisesDone) Color(0xFF4ADE80) else spec.leadingTint)
                        )
                    }
                }
            }
        }

        // Stacked 3D Deck Lips peeking cleanly underneath
        Box(
            modifier = Modifier
                .fillMaxWidth(0.91f)
                .height(6.dp)
                .clip(RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))
                .background(spec.leadingTint.copy(alpha = 0.42f))
                .border(0.9.dp, spec.borderColor.copy(alpha = 0.45f), RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(0.81f)
                .height(5.dp)
                .clip(RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp))
                .background(spec.leadingTint.copy(alpha = 0.22f))
                .border(0.8.dp, spec.borderColor.copy(alpha = 0.28f), RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp))
        )
    }
}
