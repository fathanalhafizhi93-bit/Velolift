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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.model.ResolvedWorkoutCtaVisual
import com.fathan.ironpulse.model.WorkoutCtaVariant
import com.fathan.ironpulse.ui.theme.IronPulseThemeTokens
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import kotlin.math.roundToInt

private data class StartWorkoutCtaPalette(
    val baseColor: Color,
    val titleColor: Color,
    val subtitleColor: Color,
    val iconWellBg: Color,
    val iconWellBorder: Color,
    val leadingTint: Color,
    val badgeBg: Color,
    val badgeBorder: Color,
    val badgeTextColor: Color,
    val trailingTint: Color,
    val borderBrush: Brush?,
    val borderColor: Color,
    val borderWidthDp: Float,
    val cornerRadiusDp: Float,
    val sheenTint: Color,
    val isAccentSurface: Boolean
)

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

    val spec = remember(visual, allExercisesDone, tokens.accentColor, tokens.onAccentColor, tokens.isLightTheme, tokens.successColor, tokens.cardRadius) {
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

    val effectiveCornerDp = when (variant) {
        WorkoutCtaVariant.PULSE_GLOW -> 999f
        WorkoutCtaVariant.NEXT_UP_FOCUS -> (spec.cornerRadiusDp + 2f).coerceAtLeast(16f)
        WorkoutCtaVariant.KINETIC_BORDER -> spec.cornerRadiusDp.coerceAtMost(14f)
        WorkoutCtaVariant.PROGRESS_FILL -> spec.cornerRadiusDp.coerceAtLeast(14f)
        WorkoutCtaVariant.WAVE_SURGE -> 20f
        WorkoutCtaVariant.RADAR_SWEEP -> 18f
        WorkoutCtaVariant.SPLIT_DOCK -> spec.cornerRadiusDp.coerceAtMost(14f)
        WorkoutCtaVariant.SHIMMER_PRISM -> 999f
        WorkoutCtaVariant.SPARK_LAUNCH -> 14f
        WorkoutCtaVariant.CLASSIC -> spec.cornerRadiusDp
    }

    val shape = remember(effectiveCornerDp) {
        RoundedCornerShape(effectiveCornerDp.dp)
    }
    val iconWellShape = remember(visual, variant) {
        when {
            variant == WorkoutCtaVariant.PULSE_GLOW ||
                variant == WorkoutCtaVariant.RADAR_SWEEP ||
                variant == WorkoutCtaVariant.SHIMMER_PRISM -> CircleShape
            variant == WorkoutCtaVariant.KINETIC_BORDER ||
                variant == WorkoutCtaVariant.SPLIT_DOCK ||
                variant == WorkoutCtaVariant.SPARK_LAUNCH -> RoundedCornerShape(9.dp)
            visual == ResolvedWorkoutCtaVisual.OBSIDIAN_OLED_NATIVE -> RoundedCornerShape(9.dp)
            visual == ResolvedWorkoutCtaVisual.STUDIO_SLATE_NATIVE -> RoundedCornerShape(10.dp)
            visual == ResolvedWorkoutCtaVisual.TONAL_VELVET_NATIVE ||
                visual == ResolvedWorkoutCtaVisual.SKY_GLASS_NATIVE -> CircleShape
            else -> RoundedCornerShape(12.dp)
        }
    }
    val badgeShape = remember(visual, variant) {
        when {
            variant == WorkoutCtaVariant.PULSE_GLOW ||
                variant == WorkoutCtaVariant.WAVE_SURGE ||
                variant == WorkoutCtaVariant.SHIMMER_PRISM -> RoundedCornerShape(999.dp)
            variant == WorkoutCtaVariant.KINETIC_BORDER ||
                variant == WorkoutCtaVariant.SPLIT_DOCK ||
                variant == WorkoutCtaVariant.SPARK_LAUNCH -> RoundedCornerShape(8.dp)
            visual == ResolvedWorkoutCtaVisual.OBSIDIAN_OLED_NATIVE -> RoundedCornerShape(8.dp)
            else -> RoundedCornerShape(999.dp)
        }
    }
    val borderStroke = remember(spec, variant) {
        val width = if (variant == WorkoutCtaVariant.KINETIC_BORDER) 0.9f else spec.borderWidthDp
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

    val minCardHeight = when (variant) {
        WorkoutCtaVariant.NEXT_UP_FOCUS -> if (compact) 76.dp else 86.dp
        WorkoutCtaVariant.SPLIT_DOCK -> if (compact) 68.dp else 76.dp
        WorkoutCtaVariant.PULSE_GLOW, WorkoutCtaVariant.SHIMMER_PRISM -> if (compact) 60.dp else 68.dp
        else -> if (compact) 62.dp else 70.dp
    }

    IronPulseTonalSurface(
        onClick = onClick,
        shape = shape,
        baseColor = animatedBase.value,
        isAccent = spec.isAccentSurface,
        contentColor = animatedTitle.value,
        border = borderStroke,
        pressedScale = 0.975f,
        modifier = modifier
            .fillMaxWidth()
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

            // Variant-specific surface effects & animated canvas layers
            when (variant) {
                WorkoutCtaVariant.CLASSIC -> Unit

                WorkoutCtaVariant.PULSE_GLOW -> {
                    val auraAlpha = if (suppressGlow) 0f else if (allExercisesDone) 0.14f else (0.14f + pulseProgress * 0.22f)
                    val auraRadiusScale = 0.42f + pulseProgress * 0.14f
                    Spacer(
                        modifier = Modifier
                            .matchParentSize()
                            .drawWithCache {
                                val c = Offset(size.width * 0.14f, size.height * 0.5f)
                                val r = (size.width * auraRadiusScale).coerceAtLeast(36f)
                                onDrawBehind {
                                    if (auraAlpha > 0f) {
                                        drawRect(
                                            brush = Brush.radialGradient(
                                                colors = listOf(spec.leadingTint.copy(alpha = auraAlpha), Color.Transparent),
                                                center = c,
                                                radius = r
                                            )
                                        )
                                    }
                                }
                            }
                    )
                }

                WorkoutCtaVariant.PROGRESS_FILL -> {
                    val fillBase = spec.leadingTint
                    val glowAccent = spec.sheenTint
                    Spacer(
                        modifier = Modifier
                            .matchParentSize()
                            .drawWithCache {
                                val w = size.width.coerceAtLeast(1f)
                                val h = size.height.coerceAtLeast(1f)
                                val fillW = (w * animatedProgress).coerceIn(0f, w)
                                val barH = 3.5.dp.toPx()
                                onDrawBehind {
                                    if (fillW > 2f) {
                                        drawRect(
                                            brush = Brush.horizontalGradient(
                                                colors = listOf(
                                                    fillBase.copy(alpha = if (allExercisesDone) 0.14f else 0.18f),
                                                    glowAccent.copy(alpha = if (allExercisesDone) 0.08f else 0.24f)
                                                ),
                                                startX = 0f,
                                                endX = fillW
                                            ),
                                            size = Size(fillW, h)
                                        )
                                        if (animatedProgress in 0.03f..0.97f) {
                                            drawLine(
                                                color = glowAccent.copy(alpha = 0.52f),
                                                start = Offset(fillW, 4.dp.toPx()),
                                                end = Offset(fillW, h - 4.dp.toPx()),
                                                strokeWidth = 1.4.dp.toPx(),
                                                cap = StrokeCap.Round
                                            )
                                        }
                                    }
                                    drawRect(
                                        color = Color.White.copy(alpha = 0.10f),
                                        topLeft = Offset(0f, h - barH),
                                        size = Size(w, barH)
                                    )
                                    if (fillW > 2f) {
                                        drawRect(
                                            brush = Brush.horizontalGradient(
                                                colors = listOf(fillBase, glowAccent),
                                                startX = 0f,
                                                endX = fillW
                                            ),
                                            topLeft = Offset(0f, h - barH),
                                            size = Size(fillW, barH)
                                        )
                                        if (animRunning && !suppressGlow) {
                                            val pulseX = (shimmerProgress * fillW).coerceIn(0f, fillW)
                                            drawCircle(
                                                color = Color.White.copy(alpha = 0.72f),
                                                radius = 5.dp.toPx(),
                                                center = Offset(pulseX, h - barH * 0.5f)
                                            )
                                        }
                                    }
                                }
                            }
                    )
                }

                WorkoutCtaVariant.NEXT_UP_FOCUS -> {
                    val accentEdge = spec.leadingTint
                    Spacer(
                        modifier = Modifier
                            .matchParentSize()
                            .drawWithCache {
                                val railW = 4.dp.toPx()
                                onDrawBehind {
                                    drawRect(
                                        color = accentEdge.copy(alpha = if (allExercisesDone) 0.55f else 0.90f),
                                        topLeft = Offset(0f, size.height * 0.16f),
                                        size = Size(railW, size.height * 0.68f)
                                    )
                                }
                            }
                    )
                }

                WorkoutCtaVariant.KINETIC_BORDER -> {
                    val orbitHead = if (allExercisesDone) Color(0xFF4ADE80) else spec.leadingTint
                    val orbitTail = spec.sheenTint
                    val cornerPxRadius = effectiveCornerDp
                    Spacer(
                        modifier = Modifier
                            .matchParentSize()
                            .drawWithCache {
                                val rPx = cornerPxRadius.dp.toPx()
                                val strokePx = 2.2.dp.toPx()
                                val inset = strokePx * 0.5f
                                val rectSize = Size(
                                    (size.width - strokePx).coerceAtLeast(1f),
                                    (size.height - strokePx).coerceAtLeast(1f)
                                )
                                val angleOffset = orbitAngleDeg
                                onDrawBehind {
                                    val sweepBrush = Brush.sweepGradient(
                                        colorStops = arrayOf(
                                            0.0f to orbitHead.copy(alpha = 0.12f),
                                            0.18f to orbitHead.copy(alpha = 0.96f),
                                            0.30f to orbitTail.copy(alpha = 0.85f),
                                            0.45f to orbitHead.copy(alpha = 0.14f),
                                            0.68f to orbitTail.copy(alpha = 0.72f),
                                            0.85f to orbitHead.copy(alpha = 0.12f),
                                            1.0f to orbitHead.copy(alpha = 0.12f)
                                        ),
                                        center = Offset(size.width * 0.5f, size.height * 0.5f)
                                    )
                                    val rad = Math.toRadians(angleOffset.toDouble())
                                    val dx = kotlin.math.cos(rad).toFloat()
                                    val dy = kotlin.math.sin(rad).toFloat()
                                    val cx = size.width * 0.5f
                                    val cy = size.height * 0.5f
                                    val span = maxOf(size.width, size.height) * 0.62f
                                    val rotatingLinear = Brush.linearGradient(
                                        colorStops = arrayOf(
                                            0.0f to orbitHead.copy(alpha = 0.16f),
                                            0.42f to orbitHead.copy(alpha = 0.95f),
                                            0.55f to Color.White.copy(alpha = if (suppressGlow) 0.40f else 0.85f),
                                            0.70f to orbitTail.copy(alpha = 0.80f),
                                            1.0f to orbitHead.copy(alpha = 0.16f)
                                        ),
                                        start = Offset(cx - dx * span, cy - dy * span),
                                        end = Offset(cx + dx * span, cy + dy * span)
                                    )
                                    drawRoundRect(
                                        brush = if (animRunning) rotatingLinear else sweepBrush,
                                        topLeft = Offset(inset, inset),
                                        size = rectSize,
                                        cornerRadius = CornerRadius(rPx, rPx),
                                        style = Stroke(width = strokePx)
                                    )
                                }
                            }
                    )
                }

                WorkoutCtaVariant.WAVE_SURGE -> {
                    val waveColor = spec.leadingTint
                    val crestColor = spec.sheenTint
                    Spacer(
                        modifier = Modifier
                            .matchParentSize()
                            .drawWithCache {
                                val w = size.width.coerceAtLeast(1f)
                                val h = size.height.coerceAtLeast(1f)
                                val phaseShift = shimmerProgress * (2.0 * Math.PI).toFloat()
                                onDrawBehind {
                                    val wave1 = Path().apply {
                                        moveTo(0f, h)
                                        val steps = 18
                                        for (i in 0..steps) {
                                            val x = (w / steps) * i
                                            val y = h * 0.66f + kotlin.math.sin((i / steps.toFloat()) * 4.5f + phaseShift) * (h * 0.11f)
                                            lineTo(x, y)
                                        }
                                        lineTo(w, h)
                                        close()
                                    }
                                    val wave2 = Path().apply {
                                        moveTo(0f, h)
                                        val steps = 18
                                        for (i in 0..steps) {
                                            val x = (w / steps) * i
                                            val y = h * 0.78f + kotlin.math.cos((i / steps.toFloat()) * 5.2f - phaseShift) * (h * 0.09f)
                                            lineTo(x, y)
                                        }
                                        lineTo(w, h)
                                        close()
                                    }
                                    drawPath(wave1, color = waveColor.copy(alpha = if (allExercisesDone) 0.10f else 0.16f))
                                    drawPath(wave2, color = crestColor.copy(alpha = if (allExercisesDone) 0.07f else 0.12f))
                                }
                            }
                    )
                }

                WorkoutCtaVariant.RADAR_SWEEP -> {
                    val radarTint = if (allExercisesDone) Color(0xFF4ADE80) else spec.leadingTint
                    Spacer(
                        modifier = Modifier
                            .matchParentSize()
                            .drawWithCache {
                                val w = size.width.coerceAtLeast(1f)
                                val h = size.height.coerceAtLeast(1f)
                                val center = Offset(28.dp.toPx(), h * 0.5f)
                                val rad = Math.toRadians(orbitAngleDeg.toDouble())
                                val rSpan = h * 0.75f
                                onDrawBehind {
                                    drawCircle(
                                        color = radarTint.copy(alpha = if (allExercisesDone) 0.12f else 0.22f),
                                        radius = rSpan * 0.68f,
                                        center = center,
                                        style = Stroke(1.dp.toPx())
                                    )
                                    if (!suppressGlow) {
                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                colors = listOf(radarTint.copy(alpha = 0.20f), Color.Transparent),
                                                center = center,
                                                radius = rSpan
                                            ),
                                            radius = rSpan,
                                            center = center
                                        )
                                    }
                                    if (animRunning && !allExercisesDone) {
                                        drawLine(
                                            color = radarTint.copy(alpha = 0.68f),
                                            start = center,
                                            end = Offset(
                                                center.x + kotlin.math.cos(rad).toFloat() * (rSpan * 0.66f),
                                                center.y + kotlin.math.sin(rad).toFloat() * (rSpan * 0.66f)
                                            ),
                                            strokeWidth = 1.6.dp.toPx(),
                                            cap = StrokeCap.Round
                                        )
                                    }
                                    // Right-edge subtle target reticle
                                    drawLine(
                                        color = radarTint.copy(alpha = 0.26f),
                                        start = Offset(w - 14.dp.toPx(), 6.dp.toPx()),
                                        end = Offset(w - 6.dp.toPx(), 6.dp.toPx()),
                                        strokeWidth = 1.2.dp.toPx()
                                    )
                                }
                            }
                    )
                }

                WorkoutCtaVariant.SPLIT_DOCK -> Unit

                WorkoutCtaVariant.SHIMMER_PRISM -> {
                    val prismTint = spec.sheenTint
                    Spacer(
                        modifier = Modifier
                            .matchParentSize()
                            .drawWithCache {
                                val w = size.width.coerceAtLeast(1f)
                                val h = size.height.coerceAtLeast(1f)
                                val bandStart = -w * 0.35f + shimmerProgress * (w * 1.7f)
                                val bandEnd = bandStart + w * 0.38f
                                onDrawBehind {
                                    if (!suppressGlow && !allExercisesDone) {
                                        drawRect(
                                            brush = Brush.linearGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    prismTint.copy(alpha = 0.18f),
                                                    Color.White.copy(alpha = 0.24f),
                                                    prismTint.copy(alpha = 0.14f),
                                                    Color.Transparent
                                                ),
                                                start = Offset(bandStart, 0f),
                                                end = Offset(bandEnd, h)
                                            )
                                        )
                                    }
                                    // Crisp inner top prism hairline
                                    drawLine(
                                        brush = Brush.horizontalGradient(
                                            listOf(Color.Transparent, Color.White.copy(alpha = 0.55f), Color.Transparent)
                                        ),
                                        start = Offset(w * 0.15f, 1.dp.toPx()),
                                        end = Offset(w * 0.85f, 1.dp.toPx()),
                                        strokeWidth = 1.1.dp.toPx()
                                    )
                                }
                            }
                    )
                }

                WorkoutCtaVariant.SPARK_LAUNCH -> {
                    val sparkTint = if (allExercisesDone) Color(0xFF4ADE80) else spec.leadingTint
                    Spacer(
                        modifier = Modifier
                            .matchParentSize()
                            .drawWithCache {
                                val w = size.width.coerceAtLeast(1f)
                                val h = size.height.coerceAtLeast(1f)
                                val railY = h - 2.5.dp.toPx()
                                val runnerX = shimmerProgress * w
                                onDrawBehind {
                                    drawRect(
                                        color = sparkTint.copy(alpha = 0.18f),
                                        topLeft = Offset(0f, railY),
                                        size = Size(w, 2.5.dp.toPx())
                                    )
                                    if (animRunning && !allExercisesDone) {
                                        drawLine(
                                            brush = Brush.horizontalGradient(
                                                colors = listOf(Color.Transparent, sparkTint, Color.White),
                                                startX = (runnerX - w * 0.26f).coerceAtLeast(0f),
                                                endX = runnerX.coerceAtLeast(1f)
                                            ),
                                            start = Offset((runnerX - w * 0.26f).coerceAtLeast(0f), railY),
                                            end = Offset(runnerX, railY),
                                            strokeWidth = 2.6.dp.toPx(),
                                            cap = StrokeCap.Round
                                        )
                                    }
                                }
                            }
                    )
                }
            }

            GpuSheenOverlay(
                active = !allExercisesDone && animRunning && !suppressGlow &&
                    variant != WorkoutCtaVariant.KINETIC_BORDER &&
                    variant != WorkoutCtaVariant.SHIMMER_PRISM,
                tint = spec.sheenTint,
                peakAlpha = motionSpec.sheenPeakAlpha * when {
                    variant == WorkoutCtaVariant.PULSE_GLOW -> 0.72f
                    variant == WorkoutCtaVariant.WAVE_SURGE -> 0.65f
                    else -> 1f
                },
                durationMs = motionSpec.sheenDurationMs,
                modifier = Modifier.matchParentSize()
            )

            // Foreground layout per CTA variant
            if (variant == WorkoutCtaVariant.NEXT_UP_FOCUS) {
                val primaryHeadline = if (!allExercisesDone && cleanNextName != null) {
                    cleanNextName
                } else {
                    title
                }
                val topTagText = if (allExercisesDone) {
                    lang.t("SELESAI HARI INI", "ALL SETS DONE")
                } else {
                    lang.t("BERIKUTNYA · LATIHAN", "NEXT UP · WORKOUT")
                }
                val arrowShiftPx = if (animRunning && !allExercisesDone) arrowSlideFraction * 10f else 0f

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = if (compact) 14.dp else 16.dp,
                            vertical = if (compact) 10.dp else 12.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(spec.badgeBg)
                                .border(0.9.dp, spec.badgeBorder, RoundedCornerShape(999.dp))
                                .padding(horizontal = 8.dp, vertical = 2.5.dp)
                        ) {
                            Text(
                                text = topTagText,
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.6.sp,
                                color = spec.badgeTextColor,
                                maxLines = 1
                            )
                        }
                        AnimatedMetricText(
                            text = "$completedSets/$totalSets ${lang.t("set", "sets")}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = spec.subtitleColor
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (compact) 34.dp else 38.dp)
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
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Text(
                                text = primaryHeadline,
                                fontFamily = tokens.fontPack.displayFont,
                                fontSize = if (compact) 15.sp else 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = animatedTitle.value,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (allExercisesDone) subtitle else "$title · $subtitle",
                                fontFamily = tokens.fontPack.bodyFont,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = spec.subtitleColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(spec.badgeBg)
                                .border(1.dp, spec.badgeBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                icon = IronPulseIcon.FORWARD,
                                contentDescription = null,
                                tint = spec.leadingTint,
                                size = 16.dp,
                                modifier = Modifier.graphicsLayer { translationX = arrowShiftPx }
                            )
                        }
                    }
                }
            } else if (variant == WorkoutCtaVariant.SPLIT_DOCK) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = if (compact) 13.dp else 15.dp,
                            vertical = if (compact) 11.dp else 13.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (compact) 34.dp else 38.dp)
                            .clip(iconWellShape)
                            .background(spec.iconWellBg)
                            .border(1.dp, spec.iconWellBorder, iconWellShape),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            icon = if (allExercisesDone) IronPulseIcon.CHECK_CIRCLE else IronPulseIcon.PLAY,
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
                            text = title,
                            fontFamily = tokens.fontPack.displayFont,
                            fontSize = if (compact) 14.5.sp else 15.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = animatedTitle.value,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitle,
                            fontFamily = tokens.fontPack.bodyFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = spec.subtitleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(width = 1.dp, height = 34.dp)
                            .background(spec.badgeBorder.copy(alpha = 0.55f))
                    )

                    Column(
                        modifier = Modifier.weight(0.76f),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (allExercisesDone) lang.t("TUNTAS", "DONE") else lang.t("BERIKUTNYA", "NEXT UP"),
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                            color = spec.leadingTint,
                            maxLines = 1
                        )
                        Text(
                            text = if (!allExercisesDone && cleanNextName != null) cleanNextName else "$completedSets/$totalSets",
                            fontFamily = tokens.fontPack.displayFont,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = animatedTitle.value,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                val remainingSets = (totalSets - completedSets).coerceAtLeast(0)
                val activeSubtitle = when {
                    allExercisesDone -> subtitle
                    cleanNextName != null && (
                        variant == WorkoutCtaVariant.PULSE_GLOW ||
                            variant == WorkoutCtaVariant.KINETIC_BORDER ||
                            variant == WorkoutCtaVariant.WAVE_SURGE ||
                            variant == WorkoutCtaVariant.RADAR_SWEEP ||
                            variant == WorkoutCtaVariant.SHIMMER_PRISM ||
                            variant == WorkoutCtaVariant.SPARK_LAUNCH
                        ) -> "${lang.t("Berikutnya", "Next")}: $cleanNextName · $subtitle"
                    cleanNextName != null && variant == WorkoutCtaVariant.PROGRESS_FILL ->
                        "${lang.t("Berikutnya", "Next")}: $cleanNextName"
                    else -> subtitle
                }

                val metricText = when (variant) {
                    WorkoutCtaVariant.PROGRESS_FILL -> {
                        val pct = (targetProgress * 100f).roundToInt()
                        "$pct% · $completedSets/$totalSets"
                    }
                    WorkoutCtaVariant.KINETIC_BORDER -> "$completedSets / $totalSets"
                    WorkoutCtaVariant.SHIMMER_PRISM -> if (allExercisesDone) "$completedSets/$totalSets" else "${lang.t("Sisa", "Left")} $remainingSets"
                    WorkoutCtaVariant.RADAR_SWEEP -> "${(targetProgress * 100f).roundToInt()}%"
                    else -> "$completedSets/$totalSets"
                }

                val haloScale = if ((variant == WorkoutCtaVariant.PULSE_GLOW || variant == WorkoutCtaVariant.WAVE_SURGE) && animRunning && !allExercisesDone) {
                    1f + pulseProgress * 0.08f
                } else {
                    1f
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = if (compact) 14.dp else 16.dp,
                            vertical = if (compact) 12.dp else 14.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (variant == WorkoutCtaVariant.PULSE_GLOW && !suppressGlow) {
                            Box(
                                modifier = Modifier
                                    .size(if (compact) 42.dp else 46.dp)
                                    .graphicsLayer {
                                        scaleX = 0.94f + pulseProgress * 0.22f
                                        scaleY = 0.94f + pulseProgress * 0.22f
                                        alpha = if (allExercisesDone) 0.28f else (0.55f - pulseProgress * 0.35f)
                                    }
                                    .border(1.5.dp, spec.leadingTint, CircleShape)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(if (compact) 36.dp else 40.dp)
                                .graphicsLayer {
                                    scaleX = haloScale
                                    scaleY = haloScale
                                }
                                .clip(iconWellShape)
                                .background(spec.iconWellBg)
                                .border(1.dp, spec.iconWellBorder, iconWellShape),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                icon = if (allExercisesDone) IronPulseIcon.CHECK_CIRCLE else IronPulseIcon.EXERCISES,
                                contentDescription = null,
                                tint = spec.leadingTint,
                                size = if (compact) 18.dp else 20.dp
                            )
                        }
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
                            text = activeSubtitle,
                            fontFamily = tokens.fontPack.bodyFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = spec.subtitleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(badgeShape)
                                .background(spec.badgeBg)
                                .border(1.dp, spec.badgeBorder, badgeShape)
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedMetricText(
                                text = metricText,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = if (variant == WorkoutCtaVariant.PROGRESS_FILL || variant == WorkoutCtaVariant.SHIMMER_PRISM) 11.sp else 12.sp,
                                color = spec.badgeTextColor
                            )
                        }
                        if (variant == WorkoutCtaVariant.SPARK_LAUNCH) {
                            val shift1 = if (animRunning && !allExercisesDone) arrowSlideFraction * 5f else 0f
                            Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                                ThemedIcon(
                                    icon = IronPulseIcon.CHEVRON_RIGHT,
                                    contentDescription = null,
                                    tint = spec.trailingTint.copy(alpha = 0.55f),
                                    size = 17.dp,
                                    modifier = Modifier.graphicsLayer { translationX = shift1 * 0.5f }
                                )
                                ThemedIcon(
                                    icon = IronPulseIcon.CHEVRON_RIGHT,
                                    contentDescription = null,
                                    tint = spec.trailingTint,
                                    size = 17.dp,
                                    modifier = Modifier.graphicsLayer { translationX = shift1 }
                                )
                            }
                        } else {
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

private fun resolveStartWorkoutCtaPalette(
    visual: ResolvedWorkoutCtaVisual,
    allExercisesDone: Boolean,
    tokens: IronPulseThemeTokens
): StartWorkoutCtaPalette {
    val accent = tokens.accentColor
    val calmAccent = lerp(accent, Color(0xFF10B981), 0.35f)

    return when (visual) {
        ResolvedWorkoutCtaVisual.STUDIO_SLATE_NATIVE -> {
            val darkSlate = !tokens.isLightTheme
            val bg = when {
                allExercisesDone && darkSlate -> Color(0xFF101827)
                allExercisesDone -> Color(0xFF1E293B)
                darkSlate -> Color(0xFF131D31)
                else -> Color(0xFF1D3B8B)
            }
            val rail = if (allExercisesDone) Color(0xFF34D399) else if (darkSlate) accent else Color(0xFF93C5FD)
            StartWorkoutCtaPalette(
                baseColor = bg,
                titleColor = Color(0xFFF8FAFC),
                subtitleColor = Color(0xFFCBD5E1),
                iconWellBg = rail.copy(alpha = 0.16f),
                iconWellBorder = rail.copy(alpha = 0.42f),
                leadingTint = rail,
                badgeBg = rail.copy(alpha = 0.15f),
                badgeBorder = rail.copy(alpha = 0.38f),
                badgeTextColor = if (allExercisesDone) Color(0xFF6EE7B7) else Color(0xFFE0F2FE),
                trailingTint = Color(0xFF94A3B8),
                borderBrush = null,
                borderColor = rail.copy(alpha = if (allExercisesDone) 0.40f else 0.55f),
                borderWidthDp = 1.15f,
                cornerRadiusDp = 14f,
                sheenTint = Color(0xFF93C5FD),
                isAccentSurface = !allExercisesDone
            )
        }

        ResolvedWorkoutCtaVisual.OBSIDIAN_OLED_NATIVE -> {
            val edge = if (allExercisesDone) Color(0xFF34D399) else accent
            StartWorkoutCtaPalette(
                baseColor = Color(0xFF04060A),
                titleColor = Color(0xFFF8FAFC),
                subtitleColor = Color(0xFF94A3B8),
                iconWellBg = edge.copy(alpha = 0.14f),
                iconWellBorder = edge.copy(alpha = 0.58f),
                leadingTint = edge,
                badgeBg = edge.copy(alpha = 0.14f),
                badgeBorder = edge.copy(alpha = 0.55f),
                badgeTextColor = edge,
                trailingTint = edge.copy(alpha = 0.85f),
                borderBrush = null,
                borderColor = edge.copy(alpha = if (allExercisesDone) 0.42f else 0.72f),
                borderWidthDp = 1.25f,
                cornerRadiusDp = 12f,
                sheenTint = edge,
                isAccentSurface = !allExercisesDone
            )
        }

        ResolvedWorkoutCtaVisual.TONAL_VELVET_NATIVE -> {
            val velvetBg = if (allExercisesDone) {
                lerp(Color(0xFF1F2430), calmAccent, 0.22f)
            } else {
                lerp(accent, Color(0xFF1D1336), 0.28f)
            }
            val fg = if (velvetBg.luminance() > 0.44f) Color(0xFF0F172A) else Color(0xFFFDF8FF)
            StartWorkoutCtaPalette(
                baseColor = velvetBg,
                titleColor = fg,
                subtitleColor = fg.copy(alpha = 0.80f),
                iconWellBg = fg.copy(alpha = 0.16f),
                iconWellBorder = fg.copy(alpha = 0.28f),
                leadingTint = if (allExercisesDone) Color(0xFF6EE7B7) else fg,
                badgeBg = fg.copy(alpha = 0.16f),
                badgeBorder = fg.copy(alpha = 0.26f),
                badgeTextColor = fg,
                trailingTint = fg.copy(alpha = 0.82f),
                borderBrush = null,
                borderColor = fg.copy(alpha = 0.24f),
                borderWidthDp = 1.0f,
                cornerRadiusDp = 24f,
                sheenTint = Color.White,
                isAccentSurface = !allExercisesDone
            )
        }

        ResolvedWorkoutCtaVisual.SKY_GLASS_NATIVE -> {
            val isNight = tokens.isAeroNight
            val bg = when {
                allExercisesDone -> Color(0xFF0E4D64)
                isNight -> Color(0xFF0E4D92)
                else -> Color(0xFF0277BD)
            }
            StartWorkoutCtaPalette(
                baseColor = bg,
                titleColor = Color.White,
                subtitleColor = Color(0xFFE6F4FF),
                iconWellBg = Color.White.copy(alpha = 0.20f),
                iconWellBorder = Color.White.copy(alpha = 0.72f),
                leadingTint = if (allExercisesDone) Color(0xFF86EFAC) else Color.White,
                badgeBg = Color.White.copy(alpha = 0.22f),
                badgeBorder = Color.White.copy(alpha = 0.62f),
                badgeTextColor = Color.White,
                trailingTint = Color.White,
                borderBrush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.90f), Color(0xFF7DD3FC).copy(alpha = 0.56f))
                ),
                borderColor = Color.White.copy(alpha = 0.75f),
                borderWidthDp = 1.2f,
                cornerRadiusDp = 22f,
                sheenTint = Color.White,
                isAccentSurface = !allExercisesDone
            )
        }

        ResolvedWorkoutCtaVisual.DUSK_PASTEL_NATIVE -> {
            val bg = if (allExercisesDone) Color(0xFF28193B) else Color(0xFF3E1E4E)
            val glowGold = if (allExercisesDone) Color(0xFF86EFAC) else Color(0xFFFDE047)
            StartWorkoutCtaPalette(
                baseColor = bg,
                titleColor = Color(0xFFFFF5EE),
                subtitleColor = Color(0xFFFBCFE8),
                iconWellBg = Color(0xFFF472B6).copy(alpha = 0.22f),
                iconWellBorder = Color(0xFFFBBF24).copy(alpha = 0.48f),
                leadingTint = glowGold,
                badgeBg = Color(0xFF1F1033).copy(alpha = 0.56f),
                badgeBorder = Color(0xFFFDA4AF).copy(alpha = 0.48f),
                badgeTextColor = Color(0xFFFFEDD5),
                trailingTint = Color(0xFFFDA4AF),
                borderBrush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFF472B6).copy(alpha = 0.72f), Color(0xFFFB923C).copy(alpha = 0.72f))
                ),
                borderColor = Color(0xFFF472B6),
                borderWidthDp = 1.2f,
                cornerRadiusDp = 18f,
                sheenTint = Color(0xFFFDE68A),
                isAccentSurface = !allExercisesDone
            )
        }

        ResolvedWorkoutCtaVisual.WINTER_PINE_NATIVE -> {
            val gold = if (allExercisesDone) Color(0xFF6EE7B7) else Color(0xFFFCD34D)
            StartWorkoutCtaPalette(
                baseColor = if (allExercisesDone) Color(0xFF0A2018) else Color(0xFF0B2B1F),
                titleColor = Color(0xFFECFDF5),
                subtitleColor = Color(0xFFA7F3D0),
                iconWellBg = gold.copy(alpha = 0.16f),
                iconWellBorder = gold.copy(alpha = 0.48f),
                leadingTint = gold,
                badgeBg = Color(0xFF061B13).copy(alpha = 0.68f),
                badgeBorder = gold.copy(alpha = 0.46f),
                badgeTextColor = gold,
                trailingTint = gold.copy(alpha = 0.85f),
                borderBrush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFFFDE047).copy(alpha = if (allExercisesDone) 0.35f else 0.70f),
                        Color(0xFF34D399).copy(alpha = if (allExercisesDone) 0.45f else 0.52f)
                    )
                ),
                borderColor = gold,
                borderWidthDp = 1.2f,
                cornerRadiusDp = 16f,
                sheenTint = Color(0xFFFEF08A),
                isAccentSurface = !allExercisesDone
            )
        }

        ResolvedWorkoutCtaVisual.GALAXY_NATIVE -> {
            val cyan = if (allExercisesDone) Color(0xFF7DD3FC) else Color(0xFF22D3EE)
            StartWorkoutCtaPalette(
                baseColor = if (allExercisesDone) Color(0xFF040918) else Color(0xFF020614),
                titleColor = if (allExercisesDone) Color(0xFFE2E8F0) else Color(0xFFF5F7FF),
                subtitleColor = if (allExercisesDone) Color(0xFF7DD3FC) else Color(0xFFBAE6FD),
                iconWellBg = cyan.copy(alpha = 0.15f),
                iconWellBorder = cyan.copy(alpha = 0.50f),
                leadingTint = if (allExercisesDone) tokens.successColor else Color(0xFF22D3EE),
                badgeBg = Color(0xFF071530).copy(alpha = 0.72f),
                badgeBorder = cyan.copy(alpha = 0.46f),
                badgeTextColor = if (allExercisesDone) tokens.successColor else Color(0xFF67E8F9),
                trailingTint = Color(0xFF7DD3FC),
                borderBrush = null,
                borderColor = if (allExercisesDone) Color(0x6638BDF8) else Color(0xC222D3EE),
                borderWidthDp = 1.15f,
                cornerRadiusDp = 16f,
                sheenTint = Color(0xFF7DD3FC),
                isAccentSurface = !allExercisesDone
            )
        }
    }
}

@Composable
private fun StartWorkoutCtaAtmosphere(
    visual: ResolvedWorkoutCtaVisual,
    tokens: IronPulseThemeTokens,
    active: Boolean,
    calmCompleted: Boolean,
    suppressGlow: Boolean,
    exposePrimaryGalaxyTag: Boolean,
    modifier: Modifier = Modifier
) {
    if (visual == ResolvedWorkoutCtaVisual.GALAXY_NATIVE) {
        Box(modifier = modifier) {
            GalaxySpaceButtonAtmosphere(
                active = active,
                calmCompleted = calmCompleted,
                suppressGlow = suppressGlow,
                modifier = Modifier
                    .fillMaxSize()
                    .let { if (exposePrimaryGalaxyTag) it.testTag("start_workout_cta_galaxy_space") else it }
            )
        }
        return
    }

    val accent = tokens.accentColor
    val isLightTheme = tokens.isLightTheme

    Spacer(
        modifier = modifier.drawWithCache {
            val w = size.width.coerceAtLeast(120f)
            val h = size.height.coerceAtLeast(48f)

            when (visual) {
                ResolvedWorkoutCtaVisual.STUDIO_SLATE_NATIVE -> {
                    val bgBrush = Brush.horizontalGradient(
                        colors = if (calmCompleted) {
                            listOf(Color(0xFF0F172A), Color(0xFF17253B))
                        } else if (!isLightTheme) {
                            listOf(Color(0xFF10192B), Color(0xFF192844))
                        } else {
                            listOf(Color(0xFF1E3A8A), Color(0xFF2563EB))
                        }
                    )
                    val railColor = if (calmCompleted) Color(0xFF34D399) else if (!isLightTheme) accent else Color(0xFF93C5FD)
                    val gridColor = Color.White.copy(alpha = 0.06f)
                    val railW = 4.dp.toPx()
                    val step = 18.dp.toPx()
                    onDrawBehind {
                        drawRect(bgBrush)
                        drawRect(color = railColor, topLeft = Offset.Zero, size = Size(railW, h))
                        var gx = w * 0.62f
                        while (gx < w) {
                            drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), 0.7.dp.toPx())
                            gx += step
                        }
                        drawLine(gridColor, Offset(w * 0.58f, h * 0.5f), Offset(w, h * 0.5f), 0.7.dp.toPx())
                    }
                }

                ResolvedWorkoutCtaVisual.OBSIDIAN_OLED_NATIVE -> {
                    val edge = if (calmCompleted) Color(0xFF34D399) else accent
                    val dotColor = edge.copy(alpha = 0.14f)
                    val dotStep = 12.dp.toPx()
                    val dotR = 0.85.dp.toPx()
                    val arm = 8.dp.toPx()
                    val pad = 6.dp.toPx()
                    val strokeW = 1.1.dp.toPx()
                    onDrawBehind {
                        drawRect(Color(0xFF04060A))
                        var x = w * 0.52f
                        while (x < w - pad) {
                            var y = pad
                            while (y < h - pad) {
                                drawCircle(dotColor, dotR, Offset(x, y))
                                y += dotStep
                            }
                            x += dotStep
                        }
                        val bracket = edge.copy(alpha = if (calmCompleted) 0.45f else 0.78f)
                        drawLine(bracket, Offset(pad, pad), Offset(pad + arm, pad), strokeW)
                        drawLine(bracket, Offset(pad, pad), Offset(pad, pad + arm), strokeW)
                        drawLine(bracket, Offset(w - pad - arm, h - pad), Offset(w - pad, h - pad), strokeW)
                        drawLine(bracket, Offset(w - pad, h - pad - arm), Offset(w - pad, h - pad), strokeW)
                    }
                }

                ResolvedWorkoutCtaVisual.TONAL_VELVET_NATIVE -> {
                    val c1 = if (calmCompleted) Color(0xFF1F2D2E) else lerp(accent, Color(0xFF1D1336), 0.34f)
                    val c2 = if (calmCompleted) Color(0xFF243B38) else lerp(accent, Color(0xFFFFFFFF), 0.08f)
                    val brush = Brush.linearGradient(listOf(c1, c2), start = Offset.Zero, end = Offset(w, h))
                    val orb = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = if (calmCompleted) 0.08f else 0.22f), Color.Transparent),
                        center = Offset(w * 0.85f, h * 0.18f),
                        radius = w * 0.46f
                    )
                    onDrawBehind {
                        drawRect(brush)
                        if (!suppressGlow) drawRect(orb)
                    }
                }

                ResolvedWorkoutCtaVisual.SKY_GLASS_NATIVE -> {
                    val isNight = tokens.isAeroNight
                    val skyGrad = Brush.verticalGradient(
                        colors = when {
                            calmCompleted -> listOf(Color(0xFF115268), Color(0xFF0A3446))
                            isNight -> listOf(Color(0xFF1E64B8), Color(0xFF0E3D7A), Color(0xFF092A59))
                            else -> listOf(Color(0xFF29A9EB), Color(0xFF0284C7), Color(0xFF0365A1))
                        }
                    )
                    val glossGrad = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (calmCompleted) 0.18f else 0.34f),
                            Color.White.copy(alpha = 0.04f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = h * 0.46f
                    )
                    val crystalRimColor = Color.White.copy(alpha = if (calmCompleted) 0.35f else 0.68f)
                    onDrawBehind {
                        drawRect(skyGrad)
                        drawRoundRect(
                            brush = glossGrad,
                            topLeft = Offset(2.dp.toPx(), 1.5.dp.toPx()),
                            size = Size(w - 4.dp.toPx(), h * 0.44f),
                            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
                        )
                        drawLine(
                            color = crystalRimColor,
                            start = Offset(16.dp.toPx(), 1.2.dp.toPx()),
                            end = Offset(w - 16.dp.toPx(), 1.2.dp.toPx()),
                            strokeWidth = 1.2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                ResolvedWorkoutCtaVisual.DUSK_PASTEL_NATIVE -> {
                    val duskGrad = Brush.linearGradient(
                        colorStops = if (calmCompleted) {
                            arrayOf(0.0f to Color(0xFF1F1635), 1.0f to Color(0xFF372245))
                        } else {
                            arrayOf(
                                0.0f to Color(0xFF281642),
                                0.55f to Color(0xFF7B2F68),
                                1.0f to Color(0xFFD96D68)
                            )
                        },
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                    val sunGlow = Brush.radialGradient(
                        colors = listOf(
                            Color(if (calmCompleted) 0x26FDE047 else 0x5CFBBF24),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.82f, h * 0.52f),
                        radius = h * 0.95f
                    )
                    val horizonColor = Color(0xFFFDE68A).copy(alpha = if (calmCompleted) 0.14f else 0.24f)
                    onDrawBehind {
                        drawRect(duskGrad)
                        if (!suppressGlow) drawRect(sunGlow)
                        drawLine(horizonColor, Offset(w * 0.58f, h * 0.72f), Offset(w * 0.94f, h * 0.72f), 1.dp.toPx())
                        drawLine(horizonColor.copy(alpha = 0.12f), Offset(w * 0.66f, h * 0.82f), Offset(w * 0.90f, h * 0.82f), 0.8.dp.toPx())
                    }
                }

                ResolvedWorkoutCtaVisual.WINTER_PINE_NATIVE -> {
                    val pineGrad = Brush.linearGradient(
                        colors = if (calmCompleted) {
                            listOf(Color(0xFF071B13), Color(0xFF0F2D21))
                        } else {
                            listOf(Color(0xFF072217), Color(0xFF103B2A), Color(0xFF174F38))
                        },
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                    val goldMist = Brush.radialGradient(
                        colors = listOf(Color(if (calmCompleted) 0x18FCD34D else 0x33FCD34D), Color.Transparent),
                        center = Offset(w * 0.88f, h * 0.28f),
                        radius = h * 1.05f
                    )
                    val snowDots = listOf(
                        Offset(0.18f, 0.22f) to 1.1f,
                        Offset(0.42f, 0.78f) to 0.9f,
                        Offset(0.64f, 0.26f) to 1.2f,
                        Offset(0.76f, 0.66f) to 0.9f,
                        Offset(0.90f, 0.34f) to 1.4f
                    )
                    onDrawBehind {
                        drawRect(pineGrad)
                        if (!suppressGlow) drawRect(goldMist)
                        for ((pos, r) in snowDots) {
                            drawCircle(
                                color = Color(0xFFFEF3C7).copy(alpha = if (calmCompleted) 0.24f else 0.48f),
                                radius = r.dp.toPx(),
                                center = Offset(w * pos.x, h * pos.y)
                            )
                        }
                    }
                }

                ResolvedWorkoutCtaVisual.GALAXY_NATIVE -> onDrawBehind {}
            }
        }
    )
}
