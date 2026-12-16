package com.fathan.ironpulse.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.ResolvedWorkoutCtaVisual
import com.fathan.ironpulse.model.WorkoutCtaVariant
import com.fathan.ironpulse.ui.theme.IronPulseThemeTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

internal data class StartWorkoutCtaPalette(
    val baseColor: Color,
    val titleColor: Color,
    val subtitleColor: Color,
    val iconWellBg: Color,
    val iconWellBorder: Color,
    val leadingTint: Color,
    val onLeadingTint: Color,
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

internal fun createTicketPassShape(stubFraction: Float = 0.68f): Shape = GenericShape { size, _ ->
    val w = size.width.coerceAtLeast(24f)
    val h = size.height.coerceAtLeast(24f)
    val cr = (h * 0.16f).coerceIn(8f, 22f)
    val notchX = w * stubFraction
    val nr = (h * 0.13f).coerceIn(6f, 14f)

    moveTo(0f, cr)
    quadraticTo(0f, 0f, cr, 0f)
    lineTo(notchX - nr, 0f)
    arcTo(
        rect = Rect(notchX - nr, -nr, notchX + nr, nr),
        startAngleDegrees = 180f,
        sweepAngleDegrees = -180f,
        forceMoveTo = false
    )
    lineTo(w - cr, 0f)
    quadraticTo(w, 0f, w, cr)
    lineTo(w, h - cr)
    quadraticTo(w, h, w - cr, h)
    lineTo(notchX + nr, h)
    arcTo(
        rect = Rect(notchX - nr, h - nr, notchX + nr, h + nr),
        startAngleDegrees = 0f,
        sweepAngleDegrees = -180f,
        forceMoveTo = false
    )
    lineTo(cr, h)
    quadraticTo(0f, h, 0f, h - cr)
    close()
}

internal fun createChevronRailShape(): Shape = GenericShape { size, _ ->
    val w = size.width.coerceAtLeast(24f)
    val h = size.height.coerceAtLeast(24f)
    val cr = (h * 0.16f).coerceIn(6f, 18f)
    val noseInset = (h * 0.30f).coerceIn(14f, 28f)

    moveTo(0f, cr)
    quadraticTo(0f, 0f, cr, 0f)
    lineTo(w - noseInset, 0f)
    lineTo(w, h * 0.5f)
    lineTo(w - noseInset, h)
    lineTo(cr, h)
    quadraticTo(0f, h, 0f, h - cr)
    close()
}

internal fun resolveStartWorkoutCtaPalette(
    visual: ResolvedWorkoutCtaVisual,
    allExercisesDone: Boolean,
    tokens: IronPulseThemeTokens
): StartWorkoutCtaPalette {
    val accent = tokens.accentColor
    val calmAccent = lerp(accent, Color(0xFF10B981), 0.35f)

    fun contrastOn(c: Color): Color =
        if (c.luminance() > 0.44f) Color(0xFF07101E) else Color(0xFFF8FAFC)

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
                onLeadingTint = contrastOn(rail),
                badgeBg = rail.copy(alpha = 0.15f),
                badgeBorder = rail.copy(alpha = 0.38f),
                badgeTextColor = if (allExercisesDone) Color(0xFF6EE7B7) else Color(0xFFE0F2FE),
                trailingTint = Color(0xFFCBD5E1),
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
                onLeadingTint = contrastOn(edge),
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
            val lead = if (allExercisesDone) Color(0xFF6EE7B7) else lerp(accent, Color.White, 0.25f)
            StartWorkoutCtaPalette(
                baseColor = velvetBg,
                titleColor = fg,
                subtitleColor = fg.copy(alpha = 0.80f),
                iconWellBg = fg.copy(alpha = 0.16f),
                iconWellBorder = fg.copy(alpha = 0.28f),
                leadingTint = lead,
                onLeadingTint = contrastOn(lead),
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
            val lead = if (allExercisesDone) Color(0xFF86EFAC) else Color(0xFF38BDF8)
            StartWorkoutCtaPalette(
                baseColor = bg,
                titleColor = Color.White,
                subtitleColor = Color(0xFFE6F4FF),
                iconWellBg = Color.White.copy(alpha = 0.20f),
                iconWellBorder = Color.White.copy(alpha = 0.72f),
                leadingTint = lead,
                onLeadingTint = Color(0xFF041C32),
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
                onLeadingTint = Color(0xFF261036),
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
                onLeadingTint = Color(0xFF082017),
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
                onLeadingTint = Color(0xFF030B1A),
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
internal fun StartWorkoutCtaAtmosphere(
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
                    val gridColor = Color.White.copy(alpha = 0.05f)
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
                    }
                }

                ResolvedWorkoutCtaVisual.OBSIDIAN_OLED_NATIVE -> {
                    val edge = if (calmCompleted) Color(0xFF34D399) else accent
                    val dotColor = edge.copy(alpha = 0.14f)
                    val dotStep = 12.dp.toPx()
                    val dotR = 0.85.dp.toPx()
                    onDrawBehind {
                        drawRect(Color(0xFF04060A))
                        var x = w * 0.54f
                        while (x < w - 8.dp.toPx()) {
                            var y = 8.dp.toPx()
                            while (y < h - 8.dp.toPx()) {
                                drawCircle(dotColor, dotR, Offset(x, y))
                                y += dotStep
                            }
                            x += dotStep
                        }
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
                    onDrawBehind {
                        drawRect(skyGrad)
                        drawRoundRect(
                            brush = glossGrad,
                            topLeft = Offset(2.dp.toPx(), 1.5.dp.toPx()),
                            size = Size(w - 4.dp.toPx(), h * 0.44f),
                            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
                        )
                    }
                }

                ResolvedWorkoutCtaVisual.DUSK_PASTEL_NATIVE -> {
                    val duskGrad = Brush.linearGradient(
                        colorStops = if (calmCompleted) {
                            arrayOf(0.0f to Color(0xFF1F1635), 1.0f to Color(0xFF372245))
                        } else {
                            arrayOf(0.0f to Color(0xFF281642), 0.55f to Color(0xFF7B2F68), 1.0f to Color(0xFFD96D68))
                        },
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                    val sunGlow = Brush.radialGradient(
                        colors = listOf(Color(if (calmCompleted) 0x26FDE047 else 0x5CFBBF24), Color.Transparent),
                        center = Offset(w * 0.82f, h * 0.52f),
                        radius = h * 0.95f
                    )
                    onDrawBehind {
                        drawRect(duskGrad)
                        if (!suppressGlow) drawRect(sunGlow)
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
                    val snowDots = listOf(
                        Offset(0.18f, 0.22f) to 1.1f,
                        Offset(0.42f, 0.78f) to 0.9f,
                        Offset(0.64f, 0.26f) to 1.2f,
                        Offset(0.90f, 0.34f) to 1.4f
                    )
                    onDrawBehind {
                        drawRect(pineGrad)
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

@Composable
internal fun StartWorkoutCtaEffectCanvas(
    variant: WorkoutCtaVariant,
    spec: StartWorkoutCtaPalette,
    animatedProgress: Float,
    pulseProgress: Float,
    shimmerProgress: Float,
    orbitAngleDeg: Float,
    animRunning: Boolean,
    allExercisesDone: Boolean,
    suppressGlow: Boolean,
    modifier: Modifier = Modifier
) {
    when (variant) {
        WorkoutCtaVariant.CLASSIC -> {
            val railColor = if (allExercisesDone) Color(0xFF34D399) else spec.leadingTint
            Spacer(
                modifier = modifier.drawWithCache {
                    val w = size.width.coerceAtLeast(1f)
                    val h = size.height.coerceAtLeast(1f)
                    val railH = 3.dp.toPx()
                    val fillW = (w * animatedProgress).coerceIn(0f, w)
                    onDrawBehind {
                        drawRect(Color.White.copy(alpha = 0.08f), Offset(0f, h - railH), Size(w, railH))
                        if (fillW > 2f) {
                            drawRect(railColor.copy(alpha = 0.88f), Offset(0f, h - railH), Size(fillW, railH))
                        }
                    }
                }
            )
        }

        WorkoutCtaVariant.PULSE_GLOW -> {
            val auraAlpha = if (suppressGlow) 0f else if (allExercisesDone) 0.14f else (0.18f + pulseProgress * 0.26f)
            Spacer(
                modifier = modifier.drawWithCache {
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.5f
                    onDrawBehind {
                        if (auraAlpha > 0f) {
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(spec.leadingTint.copy(alpha = auraAlpha), Color.Transparent),
                                    center = Offset(cx, cy),
                                    radius = size.width * 0.55f
                                )
                            )
                        }
                        if (!suppressGlow) {
                            drawCircle(
                                color = spec.leadingTint.copy(alpha = 0.16f + pulseProgress * 0.20f),
                                radius = size.height * (0.48f + pulseProgress * 0.16f),
                                center = Offset(cx, cy),
                                style = Stroke(1.4.dp.toPx())
                            )
                        }
                    }
                }
            )
        }

        WorkoutCtaVariant.PROGRESS_FILL -> {
            // Dramatic high-contrast solid color-blocked liquid tank filling across width
            val fillSolid = if (allExercisesDone) Color(0xFF22C55E) else spec.leadingTint
            val phase = shimmerProgress * (2.0 * PI).toFloat()
            Spacer(
                modifier = modifier.drawWithCache {
                    val w = size.width.coerceAtLeast(1f)
                    val h = size.height.coerceAtLeast(1f)
                    val fillW = (w * animatedProgress.coerceIn(0.28f, 1f)).coerceIn(0f, w)
                    onDrawBehind {
                        val waveEdge = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(fillW, 0f)
                            val steps = 12
                            for (i in 0..steps) {
                                val t = i / steps.toFloat()
                                val wOff = if (animRunning && animatedProgress < 0.96f) {
                                    sin(t * 4.5f + phase) * 5.dp.toPx()
                                } else 0f
                                lineTo((fillW + wOff).coerceIn(0f, w), h * t)
                            }
                            lineTo(0f, h)
                            close()
                        }
                        drawPath(
                            path = waveEdge,
                            brush = Brush.horizontalGradient(
                                colors = listOf(fillSolid.copy(alpha = 0.88f), fillSolid.copy(alpha = 0.70f)),
                                startX = 0f,
                                endX = fillW.coerceAtLeast(16f)
                            )
                        )
                        // Sharp vertical edge sheen along fill front
                        drawLine(
                            color = Color.White.copy(alpha = 0.55f),
                            start = Offset(fillW.coerceAtLeast(4f), 6.dp.toPx()),
                            end = Offset(fillW.coerceAtLeast(4f), h - 6.dp.toPx()),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            )
        }

        WorkoutCtaVariant.KINETIC_BORDER -> {
            val orbitHead = if (allExercisesDone) Color(0xFF4ADE80) else spec.leadingTint
            val orbitTail = spec.sheenTint
            Spacer(
                modifier = modifier.drawWithCache {
                    val cut = 14.dp.toPx()
                    val strokePx = 2.6.dp.toPx()
                    val inset = strokePx * 0.5f
                    val w = size.width
                    val h = size.height
                    val bevelPath = Path().apply {
                        moveTo(inset + cut, inset)
                        lineTo(w - inset - cut, inset)
                        lineTo(w - inset, inset + cut)
                        lineTo(w - inset, h - inset - cut)
                        lineTo(w - inset - cut, h - inset)
                        lineTo(inset + cut, h - inset)
                        lineTo(inset, h - inset - cut)
                        lineTo(inset, inset + cut)
                        close()
                    }
                    val rad = Math.toRadians(orbitAngleDeg.toDouble())
                    val dx = cos(rad).toFloat()
                    val dy = sin(rad).toFloat()
                    val cx = w * 0.5f
                    val cy = h * 0.5f
                    val span = maxOf(w, h) * 0.65f
                    val rotatingLinear = Brush.linearGradient(
                        colorStops = arrayOf(
                            0.0f to orbitHead.copy(alpha = 0.14f),
                            0.42f to orbitHead.copy(alpha = 0.98f),
                            0.52f to Color.White.copy(alpha = if (suppressGlow) 0.45f else 0.96f),
                            0.68f to orbitTail.copy(alpha = 0.85f),
                            1.0f to orbitHead.copy(alpha = 0.14f)
                        ),
                        start = Offset(cx - dx * span, cy - dy * span),
                        end = Offset(cx + dx * span, cy + dy * span)
                    )
                    onDrawBehind {
                        // Deep hollow obsidian interior contrast
                        drawRect(Color(0xFF04070D).copy(alpha = 0.82f))
                        drawPath(bevelPath, brush = rotatingLinear, style = Stroke(width = strokePx, join = StrokeJoin.Miter))
                    }
                }
            )
        }

        WorkoutCtaVariant.WAVE_SURGE -> {
            // Deep rising dual-wave fluid filling the lower 58% of tall rounded-30dp capsule
            val waveColor = spec.leadingTint
            val crestColor = spec.sheenTint
            Spacer(
                modifier = modifier.drawWithCache {
                    val w = size.width.coerceAtLeast(1f)
                    val h = size.height.coerceAtLeast(1f)
                    val phaseShift = shimmerProgress * (2.0 * PI).toFloat()
                    onDrawBehind {
                        val wave1 = Path().apply {
                            moveTo(0f, h)
                            val steps = 20
                            for (i in 0..steps) {
                                val x = (w / steps) * i
                                val y = h * 0.46f + sin((i / steps.toFloat()) * 4.5f + phaseShift) * (h * 0.12f)
                                lineTo(x, y)
                            }
                            lineTo(w, h)
                            close()
                        }
                        val wave2 = Path().apply {
                            moveTo(0f, h)
                            val steps = 20
                            for (i in 0..steps) {
                                val x = (w / steps) * i
                                val y = h * 0.62f + cos((i / steps.toFloat()) * 5.2f - phaseShift) * (h * 0.09f)
                                lineTo(x, y)
                            }
                            lineTo(w, h)
                            close()
                        }
                        drawPath(wave1, color = waveColor.copy(alpha = if (allExercisesDone) 0.22f else 0.38f))
                        drawPath(wave2, color = crestColor.copy(alpha = if (allExercisesDone) 0.16f else 0.26f))
                    }
                }
            )
        }

        WorkoutCtaVariant.SHIMMER_PRISM -> {
            // Sharp diagonal corner color-block wedge + diagonal specular beam
            val wedgeTint = if (allExercisesDone) Color(0xFF22C55E) else spec.leadingTint
            Spacer(
                modifier = modifier.drawWithCache {
                    val w = size.width.coerceAtLeast(1f)
                    val h = size.height.coerceAtLeast(1f)
                    val wedge = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(w * 0.30f, 0f)
                        lineTo(w * 0.18f, h)
                        lineTo(0f, h)
                        close()
                    }
                    val bandStart = -w * 0.35f + shimmerProgress * (w * 1.7f)
                    val bandEnd = bandStart + w * 0.34f
                    onDrawBehind {
                        drawPath(wedge, wedgeTint.copy(alpha = 0.88f))
                        drawLine(Color.White.copy(alpha = 0.55f), Offset(w * 0.30f, 0f), Offset(w * 0.18f, h), 1.6.dp.toPx())
                        if (!suppressGlow && !allExercisesDone) {
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        spec.sheenTint.copy(alpha = 0.22f),
                                        Color.White.copy(alpha = 0.34f),
                                        Color.Transparent
                                    ),
                                    start = Offset(bandStart, 0f),
                                    end = Offset(bandEnd, h)
                                )
                            )
                        }
                    }
                }
            )
        }

        WorkoutCtaVariant.SPARK_LAUNCH -> {
            val sparkTint = if (allExercisesDone) Color(0xFF4ADE80) else spec.leadingTint
            Spacer(
                modifier = modifier.drawWithCache {
                    val w = size.width.coerceAtLeast(1f)
                    val h = size.height.coerceAtLeast(1f)
                    val railY = h - 3.dp.toPx()
                    val runnerX = shimmerProgress * (w * 0.74f)
                    onDrawBehind {
                        drawRect(sparkTint.copy(alpha = 0.22f), Offset(0f, railY), Size(w * 0.74f, 3.dp.toPx()))
                        if (animRunning && !allExercisesDone) {
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color.Transparent, sparkTint, Color.White),
                                    startX = (runnerX - w * 0.25f).coerceAtLeast(0f),
                                    endX = runnerX.coerceAtLeast(1f)
                                ),
                                start = Offset((runnerX - w * 0.25f).coerceAtLeast(0f), railY),
                                end = Offset(runnerX, railY),
                                strokeWidth = 3.2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            )
        }

        WorkoutCtaVariant.TICKET_STUB -> {
            // Left solid accent spine + contrasting right stub + dashed perforation + vertical barcode
            val stubXFraction = 0.68f
            val perfColor = if (allExercisesDone) Color(0xFF22C55E) else spec.leadingTint
            Spacer(
                modifier = modifier.drawWithCache {
                    val w = size.width.coerceAtLeast(1f)
                    val h = size.height.coerceAtLeast(1f)
                    val stubX = w * stubXFraction
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()), 0f)
                    onDrawBehind {
                        // Left vertical solid accent spine
                        drawRect(perfColor, topLeft = Offset.Zero, size = Size(10.dp.toPx(), h))
                        // Contrasting lighter stub fill
                        drawRect(
                            color = Color.White.copy(alpha = 0.14f),
                            topLeft = Offset(stubX, 0f),
                            size = Size(w - stubX, h)
                        )
                        drawLine(
                            color = Color.White.copy(alpha = 0.65f),
                            start = Offset(stubX, 10.dp.toPx()),
                            end = Offset(stubX, h - 10.dp.toPx()),
                            strokeWidth = 1.4.dp.toPx(),
                            pathEffect = dashEffect
                        )
                        // Mini vertical barcode strips along far right edge
                        val barWidths = listOf(2f, 1f, 3f, 1.5f, 2.5f)
                        var bx = w - 16.dp.toPx()
                        barWidths.forEach { bw ->
                            drawRect(
                                color = Color.White.copy(alpha = 0.34f),
                                topLeft = Offset(bx, h * 0.22f),
                                size = Size(bw.dp.toPx(), h * 0.56f)
                            )
                            bx -= (bw + 2f).dp.toPx()
                        }
                    }
                }
            )
        }

        WorkoutCtaVariant.CHRONO_PILL -> {
            val tickColor = spec.leadingTint
            Spacer(
                modifier = modifier.drawWithCache {
                    val w = size.width.coerceAtLeast(1f)
                    val h = size.height.coerceAtLeast(1f)
                    val scanX = w * shimmerProgress
                    onDrawBehind {
                        if (animRunning && !suppressGlow) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(tickColor.copy(alpha = 0.22f), Color.Transparent),
                                    center = Offset(scanX, h * 0.5f),
                                    radius = 52.dp.toPx()
                                )
                            )
                        }
                        // Real stopwatch ruler tick marks along bottom arc
                        val tickCount = 24
                        val padX = 24.dp.toPx()
                        val usableW = (w - padX * 2f).coerceAtLeast(10f)
                        for (i in 0..tickCount) {
                            val tx = padX + (usableW / tickCount) * i
                            val th = if (i % 4 == 0) 6.dp.toPx() else 3.dp.toPx()
                            drawLine(
                                color = tickColor.copy(alpha = if (i % 4 == 0) 0.55f else 0.22f),
                                start = Offset(tx, h - th),
                                end = Offset(tx, h),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                    }
                }
            )
        }

        WorkoutCtaVariant.CHEVRON_RAIL -> {
            val railAccent = spec.leadingTint
            Spacer(
                modifier = modifier.drawWithCache {
                    val w = size.width.coerceAtLeast(1f)
                    val h = size.height.coerceAtLeast(1f)
                    val shift = (shimmerProgress * 28.dp.toPx())
                    onDrawBehind {
                        var x = -24.dp.toPx() + shift
                        while (x < w * 0.90f) {
                            drawLine(
                                color = railAccent.copy(alpha = 0.14f),
                                start = Offset(x, h * 0.14f),
                                end = Offset(x + 12.dp.toPx(), h * 0.5f),
                                strokeWidth = 2.6.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = railAccent.copy(alpha = 0.14f),
                                start = Offset(x + 12.dp.toPx(), h * 0.5f),
                                end = Offset(x, h * 0.86f),
                                strokeWidth = 2.6.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            x += 28.dp.toPx()
                        }
                    }
                }
            )
        }

        WorkoutCtaVariant.NEXT_UP_FOCUS,
        WorkoutCtaVariant.RADAR_SWEEP,
        WorkoutCtaVariant.SPLIT_DOCK,
        WorkoutCtaVariant.RADIAL_GAUGE,
        WorkoutCtaVariant.MONOLITH_STACK -> Unit
    }
}

@Composable
internal fun CtaNextUpFocusContent(
    title: String,
    subtitle: String,
    cleanNextName: String?,
    completedSets: Int,
    totalSets: Int,
    allExercisesDone: Boolean,
    spec: StartWorkoutCtaPalette,
    animatedTitleColor: Color,
    arrowSlideFraction: Float,
    animRunning: Boolean,
    compact: Boolean,
    lang: AppLanguage,
    tokens: IronPulseThemeTokens
) {
    val primaryHeadline = if (!allExercisesDone && cleanNextName != null) cleanNextName else title
    val topTagText = if (allExercisesDone) {
        lang.t("SELESAI HARI INI", "ALL SETS DONE")
    } else {
        lang.t("FOKUS BERIKUTNYA", "NEXT UP FOCUS")
    }
    val arrowShiftPx = if (animRunning && !allExercisesDone) arrowSlideFraction * 10f else 0f

    Column(modifier = Modifier.fillMaxWidth()) {
        // Top Editorial Highlight Tier
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(spec.leadingTint.copy(alpha = 0.20f))
                .padding(horizontal = if (compact) 14.dp else 16.dp, vertical = if (compact) 9.dp else 11.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = topTagText,
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp,
                    color = spec.leadingTint
                )
                Text(
                    text = "$completedSets/$totalSets ${lang.t("SET", "SETS")}",
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = animatedTitleColor.copy(alpha = 0.85f)
                )
            }
            Text(
                text = primaryHeadline,
                fontFamily = tokens.fontPack.displayFont,
                fontSize = if (compact) 16.5.sp else 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = animatedTitleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Bottom Command Strip Tier
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compact) 14.dp else 16.dp, vertical = if (compact) 9.dp else 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (allExercisesDone) subtitle else "$title · $subtitle",
                fontFamily = tokens.fontPack.bodyFont,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = spec.subtitleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(spec.leadingTint),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(
                    icon = if (allExercisesDone) IronPulseIcon.CHECK_CIRCLE else IronPulseIcon.FORWARD,
                    contentDescription = null,
                    tint = spec.onLeadingTint,
                    size = 15.dp,
                    modifier = Modifier.graphicsLayer { translationX = arrowShiftPx }
                )
            }
        }
    }
}

@Composable
internal fun CtaPulseGlowCenteredContent(
    title: String,
    subtitle: String,
    cleanNextName: String?,
    targetProgress: Float,
    allExercisesDone: Boolean,
    spec: StartWorkoutCtaPalette,
    animatedTitleColor: Color,
    pulseProgress: Float,
    animRunning: Boolean,
    suppressGlow: Boolean,
    compact: Boolean,
    lang: AppLanguage,
    tokens: IronPulseThemeTokens
) {
    val pct = (targetProgress * 100f).roundToInt()
    val ringScale = if (animRunning && !allExercisesDone) 0.94f + pulseProgress * 0.24f else 1f
    val ringAlpha = if (allExercisesDone) 0.28f else (0.62f - pulseProgress * 0.36f)
    val subLine = when {
        allExercisesDone -> subtitle
        cleanNextName != null -> "$cleanNextName · $pct%"
        else -> "$subtitle · $pct%"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = if (compact) 10.dp else 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(32.dp),
                contentAlignment = Alignment.Center
            ) {
                if (!suppressGlow) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .graphicsLayer {
                                scaleX = ringScale
                                scaleY = ringScale
                                alpha = ringAlpha
                            }
                            .border(1.5.dp, spec.leadingTint, CircleShape)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(spec.leadingTint),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        icon = if (allExercisesDone) IronPulseIcon.CHECK_CIRCLE else IronPulseIcon.PLAY,
                        contentDescription = null,
                        tint = spec.onLeadingTint,
                        size = 13.dp
                    )
                }
            }
            Text(
                text = title,
                fontFamily = tokens.fontPack.displayFont,
                fontSize = if (compact) 14.5.sp else 15.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = animatedTitleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = subLine,
            fontFamily = tokens.fontPack.monoFont,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = spec.subtitleColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun CtaProgressFillTankContent(
    title: String,
    subtitle: String,
    cleanNextName: String?,
    completedSets: Int,
    totalSets: Int,
    targetProgress: Float,
    allExercisesDone: Boolean,
    spec: StartWorkoutCtaPalette,
    animatedTitleColor: Color,
    compact: Boolean,
    lang: AppLanguage,
    tokens: IronPulseThemeTokens
) {
    val pct = (targetProgress * 100f).roundToInt()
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
        // Bold left hero metric block over filled zone
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            AnimatedMetricText(
                text = "$pct%",
                fontWeight = FontWeight.Black,
                fontSize = if (compact) 21.sp else 23.sp,
                color = spec.onLeadingTint
            )
            Text(
                text = "$completedSets/$totalSets ${lang.t("SET", "SETS")}",
                fontFamily = tokens.fontPack.monoFont,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = spec.onLeadingTint.copy(alpha = 0.85f)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                fontFamily = tokens.fontPack.displayFont,
                fontSize = if (compact) 15.sp else 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = animatedTitleColor,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (!allExercisesDone && cleanNextName != null) cleanNextName else subtitle,
                fontFamily = tokens.fontPack.bodyFont,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = animatedTitleColor.copy(alpha = 0.84f),
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        ThemedIcon(
            icon = if (allExercisesDone) IronPulseIcon.CHECK_CIRCLE else IronPulseIcon.FORWARD,
            contentDescription = null,
            tint = animatedTitleColor,
            size = 18.dp
        )
    }
}

@Composable
internal fun CtaRadialGaugeContent(
    title: String,
    subtitle: String,
    cleanNextName: String?,
    completedSets: Int,
    totalSets: Int,
    animatedProgress: Float,
    targetProgress: Float,
    allExercisesDone: Boolean,
    spec: StartWorkoutCtaPalette,
    animatedTitleColor: Color,
    pulseProgress: Float,
    animRunning: Boolean,
    compact: Boolean,
    lang: AppLanguage,
    tokens: IronPulseThemeTokens
) {
    val gaugeTint = if (allExercisesDone) Color(0xFF4ADE80) else spec.leadingTint
    val pct = (targetProgress * 100f).roundToInt()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = if (compact) 10.dp else 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Wide 180-degree Speedometer Arch at top center
        Box(
            modifier = Modifier
                .width(if (compact) 132.dp else 148.dp)
                .height(if (compact) 52.dp else 58.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeW = 5.5.dp.toPx()
                val arcW = size.width - strokeW * 2f
                val arcH = arcW
                val topLeft = Offset(strokeW, size.height - arcH * 0.5f - strokeW * 0.5f)
                drawArc(
                    color = Color.White.copy(alpha = 0.14f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(arcW, arcH),
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
                val sweep = 180f * animatedProgress.coerceIn(0.08f, 1f)
                drawArc(
                    brush = Brush.horizontalGradient(listOf(gaugeTint, spec.sheenTint)),
                    startAngle = 180f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(arcW, arcH),
                    style = Stroke(
                        width = strokeW + if (animRunning) pulseProgress * 1.1f else 0f,
                        cap = StrokeCap.Round
                    )
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$pct%",
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = gaugeTint
                )
                Text(
                    text = "$completedSets/$totalSets ${lang.t("SET", "SETS")}",
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 9.sp,
                    color = spec.subtitleColor
                )
            }
        }

        // Bottom Centered Launch Command Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(spec.leadingTint.copy(alpha = 0.14f))
                .border(1.dp, spec.leadingTint.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (!allExercisesDone && cleanNextName != null) "$title · $cleanNextName" else title,
                fontFamily = tokens.fontPack.displayFont,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = animatedTitleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            ThemedIcon(
                icon = if (allExercisesDone) IronPulseIcon.CHECK_CIRCLE else IronPulseIcon.FORWARD,
                contentDescription = null,
                tint = gaugeTint,
                size = 16.dp
            )
        }
    }
}

@Composable
internal fun CtaTicketStubContent(
    title: String,
    subtitle: String,
    cleanNextName: String?,
    completedSets: Int,
    totalSets: Int,
    targetProgress: Float,
    allExercisesDone: Boolean,
    spec: StartWorkoutCtaPalette,
    animatedTitleColor: Color,
    arrowSlideFraction: Float,
    animRunning: Boolean,
    compact: Boolean,
    lang: AppLanguage,
    tokens: IronPulseThemeTokens
) {
    val pct = (targetProgress * 100f).roundToInt()
    val shiftX = if (animRunning && !allExercisesDone) arrowSlideFraction * 5f else 0f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = if (compact) 11.dp else 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(0.68f)
                .padding(start = 18.dp, end = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = lang.t("TIKET LATIHAN · GYM PASS", "WORKOUT TICKET · PASS"),
                fontFamily = tokens.fontPack.monoFont,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.7.sp,
                color = spec.leadingTint,
                maxLines = 1
            )
            Text(
                text = title,
                fontFamily = tokens.fontPack.displayFont,
                fontSize = if (compact) 14.5.sp else 15.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = animatedTitleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (!allExercisesDone && cleanNextName != null) {
                    "$cleanNextName · $completedSets/$totalSets"
                } else subtitle,
                fontFamily = tokens.fontPack.bodyFont,
                fontSize = 11.sp,
                color = spec.subtitleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(
            modifier = Modifier
                .weight(0.32f)
                .padding(start = 8.dp, end = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = if (allExercisesDone) lang.t("TUNTAS", "DONE") else lang.t("MASUK", "PASS"),
                fontFamily = tokens.fontPack.monoFont,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
                color = spec.leadingTint
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "$pct%",
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = animatedTitleColor
                )
                ThemedIcon(
                    icon = IronPulseIcon.FORWARD,
                    contentDescription = null,
                    tint = spec.leadingTint,
                    size = 15.dp,
                    modifier = Modifier.graphicsLayer { translationX = shiftX }
                )
            }
        }
    }
}

@Composable
internal fun CtaChevronRailContent(
    title: String,
    subtitle: String,
    cleanNextName: String?,
    completedSets: Int,
    totalSets: Int,
    animatedProgress: Float,
    allExercisesDone: Boolean,
    spec: StartWorkoutCtaPalette,
    animatedTitleColor: Color,
    shimmerProgress: Float,
    animRunning: Boolean,
    compact: Boolean,
    lang: AppLanguage,
    tokens: IronPulseThemeTokens
) {
    val blockCount = totalSets.coerceIn(4, 10)
    val filledBlocks = (animatedProgress * blockCount).roundToInt().coerceIn(0, blockCount)
    val activeTint = if (allExercisesDone) Color(0xFF4ADE80) else spec.leadingTint

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = if (compact) 14.dp else 16.dp,
                end = if (compact) 24.dp else 28.dp,
                top = if (compact) 10.dp else 12.dp,
                bottom = if (compact) 9.dp else 11.dp
            ),
        verticalArrangement = Arrangement.spacedBy(7.dp)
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
                    color = animatedTitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (!allExercisesDone && cleanNextName != null) {
                        "${lang.t("Berikutnya", "Next")}: $cleanNextName · $completedSets/$totalSets"
                    } else subtitle,
                    fontFamily = tokens.fontPack.bodyFont,
                    fontSize = 11.5.sp,
                    color = spec.subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                for (i in 0 until 3) {
                    val waveAlpha = if (animRunning && !allExercisesDone) {
                        val phase = (shimmerProgress * 3f - i * 0.45f)
                        (0.32f + 0.68f * ((sin(phase * PI) + 1.0) * 0.5).toFloat()).coerceIn(0.28f, 1f)
                    } else 0.78f
                    ThemedIcon(
                        icon = IronPulseIcon.CHEVRON_RIGHT,
                        contentDescription = null,
                        tint = activeTint.copy(alpha = waveAlpha),
                        size = 18.dp
                    )
                }
            }
        }

        // Segmented battery-cell block progress rail
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (idx in 0 until blockCount) {
                val isDoneBlock = idx < filledBlocks
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (isDoneBlock) activeTint else Color.White.copy(alpha = 0.14f)
                        )
                )
            }
        }
    }
}
