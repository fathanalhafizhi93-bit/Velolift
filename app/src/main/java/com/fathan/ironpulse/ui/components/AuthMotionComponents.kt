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
    val accent = tokens.accentColor
    val isLight = tokens.isLightTheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.canvasBg)
            .testTag("auth_living_aura_backdrop")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Subtle tonal header band at top
            drawRect(
                color = accent.copy(alpha = if (isLight) 0.045f else 0.06f),
                topLeft = Offset.Zero,
                size = Size(w, h * 0.28f)
            )

            // Crisp architectural hairline grid
            val gridColor = tokens.subtleBorderColor.copy(alpha = if (isLight) 0.24f else 0.16f)
            val step = 48.dp.toPx()
            var gx = step * 0.5f
            while (gx < w) {
                drawLine(gridColor, Offset(gx, 0f), Offset(gx, h * 0.62f), 0.65.dp.toPx())
                gx += step
            }
            // Precision horizontal registration rule
            drawLine(
                color = accent.copy(alpha = if (isLight) 0.24f else 0.30f),
                start = Offset(0f, h * 0.28f),
                end = Offset(w, h * 0.28f),
                strokeWidth = 1.dp.toPx()
            )
        }
    }
}

/**
 * Crisp Performance Journal status badge.
 */
@Composable
fun AuthKineticStatusBadge(
    text: String,
    tokens: IronPulseThemeTokens,
    noAnim: Boolean,
    modifier: Modifier = Modifier
) {
    val badgeShape = tokens.adaptiveShape(6.dp)
    Row(
        modifier = modifier
            .clip(badgeShape)
            .background(tokens.accentColor.copy(alpha = 0.10f))
            .border(1.dp, tokens.accentColor.copy(alpha = 0.35f), badgeShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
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

    LaunchedEffect(tapCount, noAnim) {
        if (tapCount > 0 && !noAnim) {
            tapKick.snapTo(0.92f)
            tapKick.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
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
            .padding(horizontal = 16.dp, vertical = 14.dp)
    } else {
        modifier
            .fillMaxWidth()
            .testTag("auth_mascot_greeting_card")
            .tactilePress(pressedScale = 0.985f, disabledByPerf = noAnim)
            .ironGlassSurface(
                tokens = tokens,
                subtle = false,
                borderOverride = tokens.surfaceBorderColor,
                radiusOverride = tokens.cardRadius
            )
            .clickable(onClick = onTapMascot)
            .padding(horizontal = 16.dp, vertical = 16.dp)
    }

    Row(
        modifier = cardModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .graphicsLayer {
                    scaleX = tapKick.value
                    scaleY = tapKick.value
                }
                .clip(tokens.adaptiveShape(10.dp))
                .background(tokens.wellBg)
                .border(1.dp, tokens.subtleBorderColor, tokens.adaptiveShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            MascotOrbFace(
                mascot = displayMascot,
                eyeStateFlow = mascotEyeFlow,
                size = 64.dp,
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
                radiusOverride = tokens.cardRadius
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
                    targetValue = if (active) tokens.accentColor.copy(alpha = 0.14f) else tokens.wellBg,
                    animationSpec = tween(if (noAnim) 0 else 180),
                    label = "authFeatTabBg_$idx"
                )
                IronPulseTonalSurface(
                    onClick = {
                        userPauseNonce += 1
                        onSelectTab(idx, true)
                    },
                    shape = tokens.adaptiveShape(8.dp),
                    baseColor = pillBg,
                    isAccent = false,
                    border = BorderStroke(
                        width = 1.dp,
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
                .height(2.5.dp)
                .clip(tokens.adaptiveShape(2.dp))
                .background(tokens.subtleBorderColor.copy(alpha = 0.45f))
                .testTag("auth_feature_cycle_progress")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(cycleProgress.coerceIn(0.06f, 1f))
                    .height(2.5.dp)
                    .background(tokens.accentColor)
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
                        animationSpec = spring(dampingRatio = 0.88f, stiffness = 460f),
                        initialOffsetX = { if (forward) it / 4 else -it / 4 }
                    ) + fadeIn(tween(180))
                    val exit = slideOutHorizontally(
                        animationSpec = tween(150),
                        targetOffsetX = { if (forward) -it / 5 else it / 5 }
                    ) + fadeOut(tween(130))
                    enter togetherWith exit
                }
            },
            label = "authFeaturePreviewStage"
        ) { tab ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .tactilePress(pressedScale = 0.985f, disabledByPerf = noAnim)
                    .clip(tokens.adaptiveShape(8.dp))
                    .background(tokens.wellBg)
                    .border(1.dp, tokens.subtleBorderColor, tokens.adaptiveShape(8.dp))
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Canvas(modifier = Modifier.size(44.dp)) {
            val c = center
            val r = size.minDimension * 0.38f
            drawCircle(
                color = Color(0xFFD97706),
                radius = r,
                center = c
            )
            drawCircle(
                color = Color(0xFFFDE68A),
                radius = r * 0.72f,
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
