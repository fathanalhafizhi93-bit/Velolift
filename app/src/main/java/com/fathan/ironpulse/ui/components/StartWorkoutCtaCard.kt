package com.fathan.ironpulse.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.model.ResolvedWorkoutCtaVisual
import com.fathan.ironpulse.ui.theme.IronPulseThemeTokens
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens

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
    activeAnimation: Boolean = true,
    noAnimOverride: Boolean? = null,
    buttonTestTag: String = "start_workout_cta",
    compact: Boolean = false
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = noAnimOverride ?: tokens.performance.noAnimations
    val suppressGlow = tokens.performance.noAmbientGlow
    val motionSpec = LocalThemeMotionSpec.current
    val visual = visualOverride ?: tokens.workoutCtaTheme.resolveVisual(tokens.uiTheme)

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

    val shape = remember(spec.cornerRadiusDp) {
        RoundedCornerShape(spec.cornerRadiusDp.dp)
    }
    val iconWellShape = remember(visual) {
        when (visual) {
            ResolvedWorkoutCtaVisual.CYBER_HUD,
            ResolvedWorkoutCtaVisual.OBSIDIAN_OLED_NATIVE -> RoundedCornerShape(9.dp)
            ResolvedWorkoutCtaVisual.CARBON_STEALTH,
            ResolvedWorkoutCtaVisual.SPORT_KINETIC,
            ResolvedWorkoutCtaVisual.STUDIO_SLATE_NATIVE -> RoundedCornerShape(10.dp)
            ResolvedWorkoutCtaVisual.TONAL_VELVET_NATIVE,
            ResolvedWorkoutCtaVisual.SKY_GLASS_NATIVE,
            ResolvedWorkoutCtaVisual.SUNSET_GLASS -> CircleShape
            else -> RoundedCornerShape(12.dp)
        }
    }
    val badgeShape = remember(visual) {
        when (visual) {
            ResolvedWorkoutCtaVisual.CYBER_HUD,
            ResolvedWorkoutCtaVisual.CARBON_STEALTH,
            ResolvedWorkoutCtaVisual.OBSIDIAN_OLED_NATIVE -> RoundedCornerShape(8.dp)
            ResolvedWorkoutCtaVisual.SPORT_KINETIC -> RoundedCornerShape(9.dp)
            else -> RoundedCornerShape(999.dp)
        }
    }
    val borderStroke = remember(spec) {
        if (spec.borderBrush != null) {
            BorderStroke(spec.borderWidthDp.dp, spec.borderBrush)
        } else {
            BorderStroke(spec.borderWidthDp.dp, spec.borderColor)
        }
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
        visualModifier = Modifier.defaultMinSize(minHeight = if (compact) 62.dp else 70.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            StartWorkoutCtaAtmosphere(
                visual = visual,
                tokens = tokens,
                active = activeAnimation && !noAnim,
                calmCompleted = allExercisesDone,
                suppressGlow = suppressGlow,
                exposePrimaryGalaxyTag = buttonTestTag == "start_workout_cta",
                modifier = Modifier
                    .matchParentSize()
                    .testTag("${buttonTestTag}_visual_${visual.wireValue}")
            )

            GpuSheenOverlay(
                active = !allExercisesDone && activeAnimation && !noAnim && !suppressGlow,
                tint = spec.sheenTint,
                peakAlpha = motionSpec.sheenPeakAlpha * if (visual == ResolvedWorkoutCtaVisual.LUXE_GOLD) 1.15f else 1f,
                durationMs = motionSpec.sheenDurationMs,
                modifier = Modifier.matchParentSize()
            )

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
                        size = if (compact) 18.dp else 20.dp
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
                        text = subtitle,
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
                            text = if (visual == ResolvedWorkoutCtaVisual.CYBER_HUD) {
                                "[$completedSets/$totalSets]"
                            } else {
                                "$completedSets/$totalSets"
                            },
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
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
            val bg = if (allExercisesDone) Color(0xFF0F4C5C) else Color(0xFF0284C7)
            StartWorkoutCtaPalette(
                baseColor = bg,
                titleColor = Color.White,
                subtitleColor = Color(0xFFE0F2FE),
                iconWellBg = Color.White.copy(alpha = 0.22f),
                iconWellBorder = Color.White.copy(alpha = 0.56f),
                leadingTint = if (allExercisesDone) Color(0xFF86EFAC) else Color.White,
                badgeBg = Color.White.copy(alpha = 0.22f),
                badgeBorder = Color.White.copy(alpha = 0.48f),
                badgeTextColor = Color.White,
                trailingTint = Color.White.copy(alpha = 0.90f),
                borderBrush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.78f), Color(0xFF7DD3FC).copy(alpha = 0.42f))
                ),
                borderColor = Color.White.copy(alpha = 0.6f),
                borderWidthDp = 1.25f,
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

        ResolvedWorkoutCtaVisual.CYBER_HUD -> {
            val hudCyan = if (allExercisesDone) Color(0xFF4ADE80) else Color(0xFF00F0FF)
            StartWorkoutCtaPalette(
                baseColor = Color(0xFF060E1C),
                titleColor = Color(0xFFECFEFF),
                subtitleColor = Color(0xFF67E8F9),
                iconWellBg = hudCyan.copy(alpha = 0.12f),
                iconWellBorder = hudCyan.copy(alpha = 0.65f),
                leadingTint = hudCyan,
                badgeBg = Color(0xFF031727),
                badgeBorder = hudCyan.copy(alpha = 0.68f),
                badgeTextColor = hudCyan,
                trailingTint = hudCyan,
                borderBrush = null,
                borderColor = hudCyan.copy(alpha = if (allExercisesDone) 0.44f else 0.78f),
                borderWidthDp = 1.25f,
                cornerRadiusDp = 12f,
                sheenTint = hudCyan,
                isAccentSurface = !allExercisesDone
            )
        }

        ResolvedWorkoutCtaVisual.CARBON_STEALTH -> {
            val ember = if (allExercisesDone) Color(0xFF4ADE80) else Color(0xFFF97316)
            StartWorkoutCtaPalette(
                baseColor = Color(0xFF0F1218),
                titleColor = Color(0xFFF8FAFC),
                subtitleColor = Color(0xFF94A3B8),
                iconWellBg = ember.copy(alpha = 0.16f),
                iconWellBorder = ember.copy(alpha = 0.56f),
                leadingTint = ember,
                badgeBg = Color(0xFF1A202C),
                badgeBorder = Color(0xFF64748B).copy(alpha = 0.65f),
                badgeTextColor = if (allExercisesDone) Color(0xFF86EFAC) else Color(0xFFFDBA74),
                trailingTint = Color(0xFFCBD5E1),
                borderBrush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF94A3B8), Color(0xFF475569), ember.copy(alpha = 0.85f))
                ),
                borderColor = Color(0xFF64748B),
                borderWidthDp = 1.25f,
                cornerRadiusDp = 13f,
                sheenTint = Color(0xFFCBD5E1),
                isAccentSurface = !allExercisesDone
            )
        }

        ResolvedWorkoutCtaVisual.SUNSET_GLASS -> {
            val rose = if (allExercisesDone) Color(0xFF6EE7B7) else Color(0xFFFDA4AF)
            StartWorkoutCtaPalette(
                baseColor = if (allExercisesDone) Color(0xFF281528) else Color(0xFF3A1831),
                titleColor = Color(0xFFFFF7ED),
                subtitleColor = Color(0xFFFED7AA),
                iconWellBg = Color.White.copy(alpha = 0.16f),
                iconWellBorder = Color(0xFFFDBA74).copy(alpha = 0.60f),
                leadingTint = rose,
                badgeBg = Color.White.copy(alpha = 0.14f),
                badgeBorder = Color(0xFFFDBA74).copy(alpha = 0.55f),
                badgeTextColor = Color(0xFFFFEDD5),
                trailingTint = Color(0xFFFDBA74),
                borderBrush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFDBA74).copy(alpha = 0.80f), Color(0xFFF43F5E).copy(alpha = 0.45f))
                ),
                borderColor = Color(0xFFFDBA74),
                borderWidthDp = 1.25f,
                cornerRadiusDp = 20f,
                sheenTint = Color(0xFFFDE68A),
                isAccentSurface = !allExercisesDone
            )
        }

        ResolvedWorkoutCtaVisual.SPORT_KINETIC -> {
            val volt = if (allExercisesDone) Color(0xFF4ADE80) else Color(0xFFA3E635)
            StartWorkoutCtaPalette(
                baseColor = if (allExercisesDone) Color(0xFF111810) else Color(0xFF141B09),
                titleColor = Color(0xFFF7FEE7),
                subtitleColor = Color(0xFFD9F99D),
                iconWellBg = volt.copy(alpha = 0.20f),
                iconWellBorder = volt.copy(alpha = 0.72f),
                leadingTint = volt,
                badgeBg = volt.copy(alpha = 0.20f),
                badgeBorder = volt.copy(alpha = 0.72f),
                badgeTextColor = volt,
                trailingTint = volt,
                borderBrush = Brush.horizontalGradient(
                    colors = listOf(volt, Color(0xFF65A30D), volt)
                ),
                borderColor = volt,
                borderWidthDp = 1.3f,
                cornerRadiusDp = 14f,
                sheenTint = volt,
                isAccentSurface = !allExercisesDone
            )
        }

        ResolvedWorkoutCtaVisual.LUXE_GOLD -> {
            val gold = if (allExercisesDone) Color(0xFF6EE7B7) else Color(0xFFF5D06F)
            StartWorkoutCtaPalette(
                baseColor = if (allExercisesDone) Color(0xFF12100B) else Color(0xFF161108),
                titleColor = Color(0xFFFFFBEB),
                subtitleColor = Color(0xFFFDE68A),
                iconWellBg = gold.copy(alpha = 0.16f),
                iconWellBorder = gold.copy(alpha = 0.65f),
                leadingTint = gold,
                badgeBg = Color(0xFF231A09),
                badgeBorder = gold.copy(alpha = 0.65f),
                badgeTextColor = gold,
                trailingTint = gold,
                borderBrush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFFDE68A), Color(0xFFD97706), Color(0xFFF5D06F))
                ),
                borderColor = gold,
                borderWidthDp = 1.35f,
                cornerRadiusDp = 16f,
                sheenTint = Color(0xFFFDE68A),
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
                    val skyGrad = Brush.verticalGradient(
                        colors = if (calmCompleted) {
                            listOf(Color(0xFF155E75), Color(0xFF0F3E4E))
                        } else {
                            listOf(Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF0369A1))
                        }
                    )
                    val glossGrad = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (calmCompleted) 0.20f else 0.44f),
                            Color.White.copy(alpha = if (calmCompleted) 0.04f else 0.12f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = h * 0.56f
                    )
                    val waterGlow = Brush.radialGradient(
                        colors = listOf(Color(0x88BAE6FD), Color.Transparent),
                        center = Offset(w * 0.22f, h * 0.88f),
                        radius = w * 0.45f
                    )
                    onDrawBehind {
                        drawRect(skyGrad)
                        if (!suppressGlow && !calmCompleted) drawRect(waterGlow)
                        drawRoundRect(
                            brush = glossGrad,
                            topLeft = Offset(2.dp.toPx(), 1.5.dp.toPx()),
                            size = Size(w - 4.dp.toPx(), h * 0.52f),
                            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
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

                ResolvedWorkoutCtaVisual.CYBER_HUD -> {
                    val hudBg = Brush.linearGradient(
                        colors = listOf(Color(0xFF050C18), Color(0xFF0A1A32)),
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                    val neon = if (calmCompleted) Color(0xFF4ADE80) else Color(0xFF00F0FF)
                    val arm = 11.dp.toPx()
                    val pad = 5.dp.toPx()
                    val strokeW = 1.4.dp.toPx()
                    val tickStep = 10.dp.toPx()
                    onDrawBehind {
                        drawRect(hudBg)
                        val c = neon.copy(alpha = if (calmCompleted) 0.55f else 0.88f)
                        // 4 corner HUD brackets
                        drawLine(c, Offset(pad, pad), Offset(pad + arm, pad), strokeW)
                        drawLine(c, Offset(pad, pad), Offset(pad, pad + arm), strokeW)
                        drawLine(c, Offset(w - pad - arm, pad), Offset(w - pad, pad), strokeW)
                        drawLine(c, Offset(w - pad, pad), Offset(w - pad, pad + arm), strokeW)
                        drawLine(c, Offset(pad, h - pad), Offset(pad + arm, h - pad), strokeW)
                        drawLine(c, Offset(pad, h - pad - arm), Offset(pad, h - pad), strokeW)
                        drawLine(c, Offset(w - pad - arm, h - pad), Offset(w - pad, h - pad), strokeW)
                        drawLine(c, Offset(w - pad, h - pad - arm), Offset(w - pad, h - pad), strokeW)

                        // Bottom cockpit telemetry ticks
                        var tx = w * 0.24f
                        while (tx < w * 0.72f) {
                            drawLine(
                                color = neon.copy(alpha = 0.22f),
                                start = Offset(tx, h - 3.dp.toPx()),
                                end = Offset(tx + 4.dp.toPx(), h - 3.dp.toPx()),
                                strokeWidth = 1.dp.toPx()
                            )
                            tx += tickStep
                        }
                    }
                }

                ResolvedWorkoutCtaVisual.CARBON_STEALTH -> {
                    val carbonBg = Brush.linearGradient(
                        colors = listOf(Color(0xFF0C0F14), Color(0xFF171C24)),
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                    val weaveLight = Color.White.copy(alpha = 0.045f)
                    val weaveDark = Color.Black.copy(alpha = 0.28f)
                    val cell = 8.dp.toPx()
                    val emberRail = if (calmCompleted) Color(0xFF4ADE80) else Color(0xFFF97316)
                    onDrawBehind {
                        drawRect(carbonBg)
                        var x = -h
                        while (x < w + h) {
                            drawLine(weaveLight, Offset(x, 0f), Offset(x + h, h), 1.6.dp.toPx())
                            drawLine(weaveDark, Offset(x + cell * 0.5f, 0f), Offset(x + cell * 0.5f + h, h), 1.6.dp.toPx())
                            x += cell
                        }
                        // Crisp orange/green side racing accent notch
                        drawRect(
                            color = emberRail.copy(alpha = 0.88f),
                            topLeft = Offset(0f, h * 0.22f),
                            size = Size(3.5.dp.toPx(), h * 0.56f)
                        )
                    }
                }

                ResolvedWorkoutCtaVisual.SUNSET_GLASS -> {
                    val glassBg = Brush.linearGradient(
                        colors = if (calmCompleted) {
                            listOf(Color(0xFF281629), Color(0xFF3E1F38))
                        } else {
                            listOf(Color(0xFF431637), Color(0xFF9D2B54), Color(0xFFD97736))
                        },
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                    val topGloss = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = if (calmCompleted) 0.14f else 0.30f), Color.Transparent),
                        startY = 0f,
                        endY = h * 0.48f
                    )
                    val sunsetOrb = Brush.radialGradient(
                        colors = listOf(Color(if (calmCompleted) 0x20FDBA74 else 0x55FDE047), Color.Transparent),
                        center = Offset(w * 0.18f, h * 0.24f),
                        radius = w * 0.42f
                    )
                    onDrawBehind {
                        drawRect(glassBg)
                        if (!suppressGlow) drawRect(sunsetOrb)
                        drawRect(topGloss)
                    }
                }

                ResolvedWorkoutCtaVisual.SPORT_KINETIC -> {
                    val sportBg = Brush.linearGradient(
                        colors = if (calmCompleted) {
                            listOf(Color(0xFF101812), Color(0xFF17261A))
                        } else {
                            listOf(Color(0xFF121808), Color(0xFF1E290B))
                        },
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                    val volt = if (calmCompleted) Color(0xFF4ADE80) else Color(0xFFA3E635)
                    val stripe1 = Path().apply {
                        moveTo(w * 0.72f, 0f)
                        lineTo(w * 0.78f, 0f)
                        lineTo(w * 0.70f, h)
                        lineTo(w * 0.64f, h)
                        close()
                    }
                    val stripe2 = Path().apply {
                        moveTo(w * 0.81f, 0f)
                        lineTo(w * 0.85f, 0f)
                        lineTo(w * 0.77f, h)
                        lineTo(w * 0.73f, h)
                        close()
                    }
                    onDrawBehind {
                        drawRect(sportBg)
                        drawPath(stripe1, color = volt.copy(alpha = if (calmCompleted) 0.10f else 0.18f))
                        drawPath(stripe2, color = volt.copy(alpha = if (calmCompleted) 0.06f else 0.12f))
                    }
                }

                ResolvedWorkoutCtaVisual.LUXE_GOLD -> {
                    val obsidianBg = Brush.linearGradient(
                        colors = if (calmCompleted) {
                            listOf(Color(0xFF11100C), Color(0xFF1D1A12))
                        } else {
                            listOf(Color(0xFF120E06), Color(0xFF261C0B), Color(0xFF151008))
                        },
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                    val goldSheen = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFFFDE68A).copy(alpha = if (calmCompleted) 0.08f else 0.16f),
                            Color.Transparent
                        ),
                        start = Offset(w * 0.25f, 0f),
                        end = Offset(w * 0.75f, h)
                    )
                    val champagneTrim = Color(0xFFF5D06F).copy(alpha = if (calmCompleted) 0.25f else 0.45f)
                    onDrawBehind {
                        drawRect(obsidianBg)
                        drawRect(goldSheen)
                        drawLine(champagneTrim, Offset(14.dp.toPx(), 4.dp.toPx()), Offset(w - 14.dp.toPx(), 4.dp.toPx()), 0.7.dp.toPx())
                        drawLine(champagneTrim.copy(alpha = 0.22f), Offset(14.dp.toPx(), h - 4.dp.toPx()), Offset(w - 14.dp.toPx(), h - 4.dp.toPx()), 0.7.dp.toPx())
                    }
                }

                ResolvedWorkoutCtaVisual.GALAXY_NATIVE -> onDrawBehind {}
            }
        }
    )
}
