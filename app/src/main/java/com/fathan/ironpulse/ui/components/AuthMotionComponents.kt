package com.fathan.ironpulse.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.R
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.MascotSpeechLine
import com.fathan.ironpulse.ui.theme.IronPulseThemeTokens
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.viewmodel.MascotEyeState
import com.fathan.ironpulse.ui.viewmodel.MascotUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class AuthAmbientParticle(
    val baseX: Float,
    val baseY: Float,
    val radiusDp: Float,
    val driftSpeed: Float,
    val phaseOffset: Float,
    val baseAlpha: Float
)

private val AUTH_AMBIENT_PARTICLES = listOf(
    AuthAmbientParticle(0.14f, 0.18f, 2.6f, 1.0f, 0.2f, 0.42f),
    AuthAmbientParticle(0.84f, 0.14f, 2.0f, 1.3f, 1.4f, 0.34f),
    AuthAmbientParticle(0.28f, 0.36f, 1.8f, 0.85f, 2.3f, 0.28f),
    AuthAmbientParticle(0.72f, 0.31f, 3.0f, 1.15f, 3.1f, 0.46f),
    AuthAmbientParticle(0.10f, 0.56f, 2.2f, 0.95f, 4.0f, 0.32f),
    AuthAmbientParticle(0.90f, 0.52f, 2.4f, 1.25f, 5.1f, 0.38f),
    AuthAmbientParticle(0.46f, 0.12f, 1.7f, 1.4f, 0.9f, 0.30f),
    AuthAmbientParticle(0.62f, 0.78f, 2.5f, 0.9f, 2.7f, 0.36f),
    AuthAmbientParticle(0.22f, 0.84f, 2.1f, 1.1f, 4.8f, 0.30f),
    AuthAmbientParticle(0.81f, 0.86f, 1.9f, 1.35f, 1.8f, 0.26f)
)

/**
 * Staggered spring entrance choreography combining vertical slide, scale lift, and smooth fade.
 * Runs exclusively on GPU layer transforms via [graphicsLayer].
 */
fun Modifier.authStaggeredFloatReveal(
    stepIndex: Int,
    disabledByPerf: Boolean
): Modifier = composed {
    if (disabledByPerf) return@composed this

    val progress = remember(stepIndex) { Animatable(0f) }
    val density = LocalDensity.current
    val slideOffsetPx = with(density) { 26.dp.toPx() }

    LaunchedEffect(stepIndex) {
        if (stepIndex > 0) {
            delay(stepIndex * 75L)
        }
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.76f,
                stiffness = 380f
            )
        )
    }

    this.graphicsLayer {
        val p = progress.value.coerceIn(0f, 1.06f)
        alpha = p.coerceIn(0f, 1f)
        translationY = (1f - p) * slideOffsetPx
        val s = 0.94f + 0.06f * p
        scaleX = s
        scaleY = s
    }
}

/**
 * Gentle continuous sinusoidal levitation transform powered by a shared phase angle.
 */
fun Modifier.authFloatingMotion(
    phaseRad: Float,
    amplitudeDp: Dp = 5.dp,
    phaseOffsetRad: Float = 0f,
    tiltDeg: Float = 0f,
    disabled: Boolean = false
): Modifier = composed {
    if (disabled) return@composed this
    val ampPx = with(LocalDensity.current) { amplitudeDp.toPx() }
    this.graphicsLayer {
        val wave = sin(phaseRad + phaseOffsetRad)
        translationY = wave * ampPx
        if (tiltDeg != 0f) {
            rotationZ = cos(phaseRad + phaseOffsetRad) * tiltDeg
        }
    }
}

/**
 * Living gradient aura backdrop with breathing dual radial glows, rhythmic pulse wave lines,
 * and subtle drifting luminous particles. Cleanly falls back to a crisp static atmospheric frame
 * when Performance Mode disables animations or ambient glow.
 */
@Composable
fun AuthLivingAuraBackdrop(
    tokens: IronPulseThemeTokens,
    ambientPhaseRad: Float,
    pulseWavePhaseRad: Float,
    noAnim: Boolean,
    noGlow: Boolean
) {
    val backdropBitmap = rememberScaledResourceBitmap(R.drawable.gym_arena_backdrop, 1024)
    val accent = tokens.accentColor
    val secondaryGlow = tokens.phaseTokens.accentBright
    val isLight = tokens.isLightTheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.canvasBg)
            .testTag("auth_living_aura_backdrop")
    ) {
        if (backdropBitmap != null) {
            Image(
                bitmap = backdropBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (isLight) 0.07f else 0.25f)
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Atmospheric vertical veil for crisp contrast over backdrop photo
            drawRect(
                Brush.verticalGradient(
                    colors = listOf(
                        tokens.canvasBg.copy(alpha = 0.66f),
                        tokens.canvasBg.copy(alpha = 0.88f),
                        tokens.canvasBg.copy(alpha = 0.98f)
                    )
                )
            )

            // Subtle architectural vertical lines
            val gridColor = tokens.subtleBorderColor.copy(alpha = if (isLight) 0.18f else 0.12f)
            val step = 44.dp.toPx()
            var gx = step * 0.5f
            while (gx < w) {
                drawLine(gridColor, Offset(gx, 0f), Offset(gx, h * 0.55f), 0.6.dp.toPx())
                gx += step
            }

            // Breathing dual radial gradient aura
            val driftX = if (!noAnim && !noGlow) sin(ambientPhaseRad) * w * 0.075f else 0f
            val driftY = if (!noAnim && !noGlow) cos(ambientPhaseRad * 0.7f) * h * 0.045f else 0f
            if (!noGlow) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = if (isLight) 0.18f else 0.29f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.22f + driftX, h * 0.20f + driftY),
                        radius = w * 0.72f
                    ),
                    radius = w * 0.72f,
                    center = Offset(w * 0.22f + driftX, h * 0.20f + driftY)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            secondaryGlow.copy(alpha = if (isLight) 0.14f else 0.22f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.82f - driftX, h * 0.68f - driftY),
                        radius = w * 0.66f
                    ),
                    radius = w * 0.66f,
                    center = Offset(w * 0.82f - driftX, h * 0.68f - driftY)
                )
            }

            // Rhythmic dual pulse lines across upper-mid backdrop
            val wave1Path = Path()
            val wave2Path = Path()
            val steps = 36
            val baseWaveY1 = h * 0.27f
            val baseWaveY2 = h * 0.31f
            val waveAmp1 = 14.dp.toPx()
            val waveAmp2 = 9.dp.toPx()
            for (i in 0..steps) {
                val frac = i / steps.toFloat()
                val px = w * frac
                val envelope = sin(frac * PI.toFloat())
                val y1 = baseWaveY1 + sin(frac * 2.6f * PI.toFloat() + pulseWavePhaseRad) * waveAmp1 * envelope
                val y2 = baseWaveY2 + cos(frac * 2.1f * PI.toFloat() - pulseWavePhaseRad * 0.85f) * waveAmp2 * envelope
                if (i == 0) {
                    wave1Path.moveTo(px, y1)
                    wave2Path.moveTo(px, y2)
                } else {
                    wave1Path.lineTo(px, y1)
                    wave2Path.lineTo(px, y2)
                }
            }
            drawPath(
                path = wave1Path,
                color = accent.copy(alpha = if (isLight) 0.22f else 0.34f),
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = wave2Path,
                color = secondaryGlow.copy(alpha = if (isLight) 0.14f else 0.22f),
                style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round)
            )

            // Soft drifting luminous particles
            if (!noGlow) {
                AUTH_AMBIENT_PARTICLES.forEach { p ->
                    val phase = ambientPhaseRad * p.driftSpeed + p.phaseOffset
                    val px = (p.baseX * w + sin(phase) * 16.dp.toPx()).coerceIn(8f, w - 8f)
                    val py = (p.baseY * h + cos(phase * 0.85f) * 20.dp.toPx()).coerceIn(8f, h - 8f)
                    val twinkle = if (noAnim) 0.8f else 0.55f + 0.45f * sin(phase * 1.4f)
                    val alpha = (p.baseAlpha * twinkle * (if (isLight) 0.72f else 1f)).coerceIn(0.05f, 0.75f)
                    val r = p.radiusDp.dp.toPx()

                    drawCircle(
                        color = accent.copy(alpha = alpha * 0.28f),
                        radius = r * 2.8f,
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = secondaryGlow.copy(alpha = alpha),
                        radius = r,
                        center = Offset(px, py)
                    )
                }
            }
        }
    }
}

/**
 * Kinetic status pill with a rhythmic breathing pulse dot.
 */
@Composable
fun AuthKineticStatusBadge(
    text: String,
    tokens: IronPulseThemeTokens,
    noAnim: Boolean,
    modifier: Modifier = Modifier
) {
    val dotScale = if (!noAnim) {
        val inf = rememberInfiniteTransition(label = "authBadgeBeacon")
        inf.animateFloat(
            initialValue = 0.78f,
            targetValue = 1.24f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "authBeaconScale"
        ).value
    } else {
        1f
    }

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(tokens.accentColor.copy(alpha = 0.14f))
            .border(1.dp, tokens.accentColor.copy(alpha = 0.36f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .graphicsLayer {
                    scaleX = dotScale
                    scaleY = dotScale
                }
                .clip(CircleShape)
                .background(tokens.accentColor)
        )
        Text(
            text = text,
            fontFamily = tokens.fontPack.monoFont,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = tokens.accentTextColor
        )
    }
}

/**
 * Floating mascot pane with orbital energy rings, spring tap bounce, and smooth greeting transition.
 */
@Composable
fun AuthMascotMotionStage(
    displayMascot: MascotUiState,
    mascotEyeFlow: StateFlow<MascotEyeState>?,
    displayedGreeting: MascotSpeechLine,
    greetingAlpha: Float,
    tapCount: Int,
    isTalking: Boolean,
    isCoolingDown: Boolean,
    floatPhaseRad: Float,
    noAnim: Boolean,
    tokens: IronPulseThemeTokens,
    embeddedInUnifiedCard: Boolean = false,
    onTapMascot: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = tokens.lang
    val tapKick = remember { Animatable(1f) }
    val ringRotation = if (!noAnim) {
        val inf = rememberInfiniteTransition(label = "authMascotOrbit")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 14000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "authMascotRingDeg"
        ).value
    } else {
        0f
    }

    LaunchedEffect(tapCount, noAnim) {
        if (tapCount > 0 && !noAnim) {
            tapKick.snapTo(0.88f)
            tapKick.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        } else {
            tapKick.snapTo(1f)
        }
    }

    val cardModifier = if (embeddedInUnifiedCard) {
        modifier
            .fillMaxWidth()
            .testTag("auth_mascot_greeting_card")
            .tactilePress(pressedScale = 0.985f, disabledByPerf = noAnim)
            .clickable(onClick = onTapMascot)
            .padding(horizontal = 16.dp, vertical = 16.dp)
    } else {
        modifier
            .fillMaxWidth()
            .testTag("auth_mascot_greeting_card")
            .tactilePress(pressedScale = 0.985f, disabledByPerf = noAnim)
            .ironGlassSurface(
                tokens = tokens,
                subtle = false,
                borderOverride = tokens.phaseTokens.accent.copy(alpha = 0.44f),
                radiusOverride = 22.dp
            )
            .clickable(onClick = onTapMascot)
            .padding(horizontal = 18.dp, vertical = 18.dp)
    }

    Row(
        modifier = cardModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .authFloatingMotion(
                    phaseRad = floatPhaseRad,
                    amplitudeDp = 4.5.dp,
                    phaseOffsetRad = 0.3f,
                    tiltDeg = 1.6f,
                    disabled = noAnim
                )
                .graphicsLayer {
                    scaleX = tapKick.value
                    scaleY = tapKick.value
                },
            contentAlignment = Alignment.Center
        ) {
            // Subtle orbital dashed arc behind mascot orb
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationZ = ringRotation }
            ) {
                val r = size.minDimension * 0.47f
                drawCircle(
                    color = tokens.phaseTokens.accentBright.copy(alpha = 0.20f),
                    radius = r,
                    style = Stroke(width = 1.2.dp.toPx())
                )
                drawArc(
                    color = tokens.accentColor.copy(alpha = 0.72f),
                    startAngle = -35f,
                    sweepAngle = 92f,
                    useCenter = false,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = tokens.phaseTokens.accentBright.copy(alpha = 0.55f),
                    startAngle = 145f,
                    sweepAngle = 68f,
                    useCenter = false,
                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            MascotOrbFace(
                mascot = displayMascot,
                eyeStateFlow = mascotEyeFlow,
                size = 74.dp,
                animActive = !noAnim,
                isTalking = isTalking && !noAnim,
                modifier = Modifier.testTag("auth_mascot_orb")
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .graphicsLayer { alpha = greetingAlpha },
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = displayedGreeting.headline,
                fontFamily = tokens.fontPack.displayFont,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = tokens.phaseTokens.accentBright
            )
            Text(
                text = displayedGreeting.subline,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = tokens.palette.onSurfaceVariant
            )
            Text(
                text = if (isCoolingDown) {
                    lang.t("• • jeda sejenak", "• • pausing")
                } else {
                    lang.t("Ketuk maskot untuk sapaan lain", "Tap mascot for another greeting")
                },
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isCoolingDown) tokens.phaseTokens.accentBright.copy(alpha = 0.85f) else tokens.mutedTextColor,
                modifier = Modifier.testTag("auth_mascot_cooldown_hint")
            )
        }
    }
}

/**
 * Auto-cycling & touch-reactive feature showcase pane.
 * Cycles automatically across the 3 feature cards with a smooth live progress line,
 * slides directionally on switches, and pauses temporarily when tapped by the user.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthAutoFeatureShowcasePane(
    featureHighlights: List<Pair<IronPulseIcon, String>>,
    selectedTab: Int,
    onSelectTab: (Int, Boolean) -> Unit,
    floatPhaseRad: Float,
    noAnim: Boolean,
    tokens: IronPulseThemeTokens,
    embeddedInUnifiedCard: Boolean = false,
    autoCycleEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val lang = tokens.lang
    val tabCount = featureHighlights.size.coerceAtLeast(1)
    var userPauseNonce by remember { mutableStateOf(0) }
    var cycleProgress by remember(selectedTab, userPauseNonce) { mutableFloatStateOf(0f) }

    LaunchedEffect(selectedTab, userPauseNonce, autoCycleEnabled, noAnim) {
        if (!autoCycleEnabled || noAnim || tabCount <= 1) {
            cycleProgress = 1f
            return@LaunchedEffect
        }
        // If user just interacted, wait a comfortable reading pause before resuming progress sweep
        if (userPauseNonce > 0) {
            cycleProgress = 0f
            delay(3600L)
        }
        val totalCycleMs = 4400L
        val steps = 44
        val stepDelayMs = totalCycleMs / steps
        for (i in 1..steps) {
            cycleProgress = i / steps.toFloat()
            delay(stepDelayMs)
        }
        onSelectTab((selectedTab + 1) % tabCount, false)
    }

    val containerMod = if (embeddedInUnifiedCard) {
        modifier
            .fillMaxWidth()
            .testTag("auth_feature_preview_card")
            .padding(horizontal = 16.dp, vertical = 14.dp)
    } else {
        modifier
            .fillMaxWidth()
            .testTag("auth_feature_preview_card")
            .ironGlassSurface(
                tokens = tokens,
                subtle = true,
                borderOverride = tokens.surfaceBorderColor,
                radiusOverride = 22.dp
            )
            .padding(horizontal = 16.dp, vertical = 16.dp)
    }

    Column(
        modifier = containerMod,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            featureHighlights.forEachIndexed { idx, (icon, label) ->
                val active = selectedTab == idx
                val pillBg by animateColorAsState(
                    targetValue = if (active) tokens.accentColor.copy(alpha = 0.18f) else tokens.wellBg,
                    animationSpec = tween(if (noAnim) 0 else 180),
                    label = "authFeatTabBg_$idx"
                )
                IronPulseTonalSurface(
                    onClick = {
                        userPauseNonce += 1
                        onSelectTab(idx, true)
                    },
                    shape = tokens.adaptiveShape(999.dp),
                    baseColor = pillBg,
                    isAccent = false,
                    border = BorderStroke(
                        width = if (active) 1.2.dp else 1.dp,
                        color = if (active) tokens.accentColor else tokens.subtleBorderColor
                    ),
                    modifier = Modifier.testTag("auth_feature_tab_$idx"),
                    visualModifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ThemedIcon(
                            icon = icon,
                            contentDescription = null,
                            tint = if (active) tokens.accentTextColor else tokens.mutedTextColor,
                            size = 14.dp
                        )
                        Text(
                            text = label,
                            fontSize = 11.5.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (active) tokens.accentTextColor else tokens.palette.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Thin animated progress track indicating live auto-cycle state
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(CircleShape)
                .background(tokens.subtleBorderColor.copy(alpha = 0.35f))
                .testTag("auth_feature_cycle_progress")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(cycleProgress.coerceIn(0.06f, 1f))
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(tokens.accentColor, tokens.phaseTokens.accentBright)
                        )
                    )
            )
        }

        // Touch-reactive animated preview viewport (tap preview to jump to next feature)
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                if (noAnim) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    val forward = (targetState > initialState && !(initialState == 0 && targetState == tabCount - 1)) ||
                        (initialState == tabCount - 1 && targetState == 0)
                    val enter = slideInHorizontally(
                        animationSpec = spring(dampingRatio = 0.82f, stiffness = 460f),
                        initialOffsetX = { if (forward) it / 3 else -it / 3 }
                    ) + fadeIn(tween(220)) + scaleIn(initialScale = 0.96f, animationSpec = tween(220))
                    val exit = slideOutHorizontally(
                        animationSpec = tween(180),
                        targetOffsetX = { if (forward) -it / 4 else it / 4 }
                    ) + fadeOut(tween(150)) + scaleOut(targetScale = 0.96f, animationSpec = tween(150))
                    enter togetherWith exit
                }
            },
            label = "authFeaturePreviewStage"
        ) { tab ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .tactilePress(pressedScale = 0.985f, disabledByPerf = noAnim)
                    .clip(tokens.adaptiveShape(14.dp))
                    .background(tokens.wellBg.copy(alpha = if (tokens.isLightTheme) 0.76f else 0.82f))
                    .border(0.95.dp, tokens.accentColor.copy(alpha = 0.24f), tokens.adaptiveShape(14.dp))
                    .clickable {
                        userPauseNonce += 1
                        onSelectTab((tab + 1) % tabCount, true)
                    }
                    .padding(12.dp)
            ) {
                when (tab) {
                    0 -> AuthFeatureExercisesPreview(lang, tokens, floatPhaseRad, noAnim)
                    1 -> AuthFeatureMedalsPreview(lang, tokens, floatPhaseRad, noAnim)
                    else -> AuthFeatureAlarmPreview(lang, tokens, floatPhaseRad, noAnim)
                }
            }
        }
    }
}

@Composable
private fun AuthFeatureExercisesPreview(
    lang: AppLanguage,
    tokens: IronPulseThemeTokens,
    floatPhaseRad: Float,
    noAnim: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Canvas(modifier = Modifier.size(48.dp)) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                color = tokens.accentColor.copy(alpha = 0.16f),
                cornerRadius = CornerRadius(11.dp.toPx(), 11.dp.toPx())
            )
            val baseBars = listOf(0.80f, 0.56f, 0.90f)
            baseBars.forEachIndexed { idx, baseFrac ->
                val osc = if (noAnim) 0f else sin(floatPhaseRad * 1.6f + idx * 1.2f) * 0.11f
                val frac = (baseFrac + osc).coerceIn(0.32f, 0.96f)
                val y = h * (0.28f + idx * 0.22f)
                drawLine(
                    color = Color.White.copy(alpha = 0.14f),
                    start = Offset(w * 0.18f, y),
                    end = Offset(w * 0.82f, y),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tokens.accentColor,
                    start = Offset(w * 0.18f, y),
                    end = Offset(w * (0.18f + 0.64f * frac), y),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = lang.t("Peta Otot & Target Set Presisi", "Precision Muscle Map & Set Targets"),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = lang.t(
                    "Pilih otot primer/sekunder, catat beban & timer istirahat otomatis.",
                    "Browse primary/secondary muscles, log weights & auto rest timers."
                ),
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = tokens.mutedTextColor
            )
        }
    }
}

@Composable
private fun AuthFeatureMedalsPreview(
    lang: AppLanguage,
    tokens: IronPulseThemeTokens,
    floatPhaseRad: Float,
    noAnim: Boolean
) {
    val medalScale = if (noAnim) 1f else 0.96f + 0.06f * sin(floatPhaseRad * 1.8f)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Canvas(
            modifier = Modifier
                .size(48.dp)
                .graphicsLayer {
                    scaleX = medalScale
                    scaleY = medalScale
                }
        ) {
            val c = center
            val r = size.minDimension * 0.40f
            drawCircle(
                color = Color(0xFFFDE047).copy(alpha = 0.22f),
                radius = r * 1.24f,
                center = c
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFFDE047), Color(0xFFD97706))),
                radius = r,
                center = c
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.55f),
                radius = r * 0.70f,
                center = c,
                style = Stroke(1.5.dp.toPx())
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = lang.t("Streak Mingguan & Medali Bulanan", "Weekly Streaks & Monthly Medals"),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = lang.t(
                    "Raih medali perunggu, perak, hingga emas dari konsistensi jadwalmu.",
                    "Unlock bronze, silver, and gold tiers from consistent training days."
                ),
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = tokens.mutedTextColor
            )
        }
    }
}

@Composable
private fun AuthFeatureAlarmPreview(
    lang: AppLanguage,
    tokens: IronPulseThemeTokens,
    floatPhaseRad: Float,
    noAnim: Boolean
) {
    val ringPulse = if (noAnim) 0.5f else (0.5f + 0.5f * sin(floatPhaseRad * 2.2f)).coerceIn(0f, 1f)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tokens.accentColor.copy(alpha = 0.14f + 0.08f * ringPulse))
                .border(
                    width = (1f + 0.6f * ringPulse).dp,
                    color = tokens.accentColor.copy(alpha = 0.40f + 0.35f * ringPulse),
                    shape = RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "06:30",
                fontFamily = tokens.fontPack.monoFont,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = tokens.accentTextColor
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = lang.t("Pengingat Hari Gym Otomatis", "Automated Gym Day Alarms"),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = lang.t(
                    "Jam berbeda per hari dengan nada alarm bawaan maupun MP3 pilihanmu.",
                    "Per-day alarm times paired with built-in chimes or custom audio."
                ),
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = tokens.mutedTextColor
            )
        }
    }
}
