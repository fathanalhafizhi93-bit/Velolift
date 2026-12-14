package com.fathan.ironpulse.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.ClockAnimation
import com.fathan.ironpulse.model.ClockFormat
import com.fathan.ironpulse.model.ClockStyle
import com.fathan.ironpulse.model.DayTimePhase
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.UiTheme
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseOutlinedButton
import com.fathan.ironpulse.ui.theme.resolveClockFontFamily
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.LocalTabActive
import com.fathan.ironpulse.ui.theme.LocalTabSettled
import com.fathan.ironpulse.ui.theme.ThemeMaterialShaderCache
import com.fathan.ironpulse.ui.theme.ironGlassBar
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.theme.ironTonalControl
import com.fathan.ironpulse.ui.viewmodel.AppTab
import com.fathan.ironpulse.ui.viewmodel.RestTimerDisplayState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val clock24Sdf = object : ThreadLocal<SimpleDateFormat>() {
    override fun initialValue(): SimpleDateFormat = SimpleDateFormat("HH:mm", Locale.US)
}
private val clock12Sdf = object : ThreadLocal<SimpleDateFormat>() {
    override fun initialValue(): SimpleDateFormat = SimpleDateFormat("h:mm", Locale.US)
}
private val secSdf = object : ThreadLocal<SimpleDateFormat>() {
    override fun initialValue(): SimpleDateFormat = SimpleDateFormat("ss", Locale.US)
}

@Composable
fun AmbientPhaseBackdrop(modifier: Modifier = Modifier) {
    val tokens = LocalIronPulseTokens.current
    val motionSpec = LocalThemeMotionSpec.current
    val suppressGlow = tokens.performance.noAmbientGlow
    val tabSettled = LocalTabSettled.current
    val runAnim = !tokens.performance.noAnimations && LocalTabActive.current && tabSettled

    Box(modifier = modifier.fillMaxSize()) {
        // Static cached OS backdrop: shaders, base gradient, ambient glows, and nocturnal stars draw ONCE
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .testTag("os_backdrop_${tokens.uiTheme.wireValue}")
                .drawWithCache {
                    val canvasColor = tokens.canvasBg
                    val backdropShader: androidx.compose.ui.graphics.ShaderBrush? = null
                    val shaderAlpha = 0f
                    val baseGradient = when (tokens.uiTheme) {
                        UiTheme.FRUTIGER_AERO -> if (tokens.isAeroNight) {
                            Brush.linearGradient(
                                0.0f to Color(0xFF0D2145),
                                0.35f to Color(0xFF133A64),
                                0.68f to Color(0xFF0F475B),
                                1.0f to Color(0xFF0B3D3C),
                                start = Offset.Zero,
                                end = Offset(size.width, size.height)
                            )
                        } else {
                            Brush.linearGradient(
                                0.0f to Color(0xFF4AC7FA),
                                0.32f to Color(0xFF8EE3FF),
                                0.66f to Color(0xFFCFF8EE),
                                1.0f to Color(0xFF7BE8B8),
                                start = Offset.Zero,
                                end = Offset(size.width, size.height)
                            )
                        }
                        UiTheme.MATERIAL_YOU -> Brush.verticalGradient(
                            0.0f to tokens.palette.surfaceContainerLow,
                            0.45f to tokens.palette.surface,
                            1.0f to tokens.palette.surfaceContainerLowest
                        )
                        UiTheme.STUDIO_SLATE -> if (tokens.isLightTheme) {
                            Brush.verticalGradient(
                                0.0f to Color(0xFFEEF1F5),
                                0.55f to Color(0xFFEDF0F4),
                                1.0f to Color(0xFFE6EBF1)
                            )
                        } else {
                            Brush.verticalGradient(
                                0.0f to tokens.canvasBg,
                                1.0f to tokens.canvasBg
                            )
                        }
                        UiTheme.AMOLED_STEALTH -> null
                        UiTheme.GTA_VI -> Brush.verticalGradient(
                            0.0f to Color(0xFF0F0920),
                            0.26f to Color(0xFF23113B),
                            0.52f to Color(0xFF4B1A52),
                            0.74f to Color(0xFF7B285B),
                            0.90f to Color(0xFF3A1842),
                            1.0f to Color(0xFF130D24)
                        )
                        UiTheme.CHRISTMAS_PINE -> Brush.verticalGradient(
                            0.0f to Color(0xFF04140D),
                            0.34f to Color(0xFF092117),
                            0.70f to Color(0xFF0E2B1E),
                            1.0f to Color(0xFF05130D)
                        )
                        UiTheme.GALAXY -> Brush.linearGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0xFF010207),
                                0.34f to Color(0xFF030A1C),
                                0.66f to Color(0xFF061534),
                                1.0f to Color(0xFF02040D)
                            ),
                            start = Offset.Zero,
                            end = Offset(size.width * 0.85f, size.height)
                        )
                    }
                    val topGlow = when {
                        suppressGlow -> null
                        tokens.uiTheme == UiTheme.STUDIO_SLATE -> Brush.radialGradient(
                            colors = listOf(
                                tokens.accentColor.copy(alpha = if (tokens.isLightTheme) 0.035f else 0.045f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.50f, 0f),
                            radius = size.width.coerceAtLeast(480f) * 0.80f
                        )
                        tokens.uiTheme == UiTheme.AMOLED_STEALTH -> Brush.radialGradient(
                            colors = listOf(tokens.accentColor.copy(alpha = 0.06f), Color.Transparent),
                            center = Offset(size.width * 0.5f, 0f),
                            radius = size.width.coerceAtLeast(480f) * 0.70f
                        )
                        tokens.uiTheme == UiTheme.FRUTIGER_AERO -> if (tokens.isAeroNight) {
                            Brush.radialGradient(
                                colors = listOf(Color(0x527DD3FC), Color(0x2638BDF8), Color.Transparent),
                                center = Offset(size.width * 0.84f, size.height * 0.11f),
                                radius = size.width.coerceAtLeast(520f) * 0.96f
                            )
                        } else {
                            Brush.radialGradient(
                                colors = listOf(Color(0xC8FFFFFF), Color(0x4C7CE8FF), Color.Transparent),
                                center = Offset(size.width * 0.84f, size.height * 0.11f),
                                radius = size.width.coerceAtLeast(520f) * 0.96f
                            )
                        }
                        tokens.uiTheme == UiTheme.GTA_VI -> Brush.radialGradient(
                            colors = listOf(
                                Color(0x42FFB067),
                                Color(0x2EFF5E97),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.72f, size.height * 0.64f),
                            radius = size.width.coerceAtLeast(540f) * 0.96f
                        )
                        tokens.uiTheme == UiTheme.CHRISTMAS_PINE -> Brush.radialGradient(
                            colors = listOf(
                                Color(0x36F4C452),
                                Color(0x14E05A66),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.78f, size.height * 0.12f),
                            radius = size.width.coerceAtLeast(540f) * 0.92f
                        )
                        tokens.uiTheme == UiTheme.GALAXY -> Brush.radialGradient(
                            colors = listOf(
                                Color(0x301D4ED8),
                                Color(0x1606B6D4),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.72f, size.height * 0.22f),
                            radius = size.width.coerceAtLeast(540f) * 0.96f
                        )
                        else -> Brush.radialGradient(
                            colors = listOf(tokens.accentColor.copy(alpha = 0.14f), Color.Transparent),
                            center = Offset(size.width * 0.20f, size.height * 0.06f),
                            radius = size.width.coerceAtLeast(560f) * 0.88f
                        )
                    }
                    val secondaryGlow = when {
                        suppressGlow -> null
                        tokens.uiTheme == UiTheme.MATERIAL_YOU -> Brush.radialGradient(
                            colors = listOf(tokens.palette.tertiary.copy(alpha = 0.10f), Color.Transparent),
                            center = Offset(size.width * 0.86f, size.height * 0.72f),
                            radius = size.width.coerceAtLeast(520f) * 0.85f
                        )
                        tokens.uiTheme == UiTheme.FRUTIGER_AERO -> if (tokens.isAeroNight) {
                            Brush.radialGradient(
                                colors = listOf(Color(0x3810B981), Color.Transparent),
                                center = Offset(size.width * 0.14f, size.height * 0.88f),
                                radius = size.width.coerceAtLeast(520f) * 0.90f
                            )
                        } else {
                            Brush.radialGradient(
                                colors = listOf(Color(0x4634D399), Color.Transparent),
                                center = Offset(size.width * 0.14f, size.height * 0.88f),
                                radius = size.width.coerceAtLeast(520f) * 0.90f
                            )
                        }
                        tokens.uiTheme == UiTheme.GTA_VI -> Brush.radialGradient(
                            colors = listOf(Color(0x2622D3EE), Color(0x14FF5E97), Color.Transparent),
                            center = Offset(size.width * 0.16f, size.height * 0.24f),
                            radius = size.width.coerceAtLeast(520f) * 0.90f
                        )
                        tokens.uiTheme == UiTheme.CHRISTMAS_PINE -> Brush.radialGradient(
                            colors = listOf(Color(0x20D7F3EC), Color.Transparent),
                            center = Offset(size.width * 0.16f, size.height * 0.80f),
                            radius = size.width.coerceAtLeast(520f) * 0.90f
                        )
                        tokens.uiTheme == UiTheme.GALAXY -> Brush.radialGradient(
                            colors = listOf(Color(0x2806B6D4), Color(0x120F2B6B), Color.Transparent),
                            center = Offset(size.width * 0.22f, size.height * 0.76f),
                            radius = size.width.coerceAtLeast(540f) * 0.94f
                        )
                        else -> null
                    }
                    val aeroGlossSheen = if (tokens.uiTheme == UiTheme.FRUTIGER_AERO && !suppressGlow) {
                        if (tokens.isAeroNight) {
                            Brush.linearGradient(
                                0.0f to Color(0x1EE0F4FF),
                                0.38f to Color(0x0A7DD3FC),
                                0.72f to Color.Transparent,
                                start = Offset.Zero,
                                end = Offset(size.width * 0.82f, size.height * 0.56f)
                            )
                        } else {
                            Brush.linearGradient(
                                0.0f to Color(0x3EFFFFFF),
                                0.36f to Color(0x18FFFFFF),
                                0.70f to Color.Transparent,
                                start = Offset.Zero,
                                end = Offset(size.width * 0.82f, size.height * 0.56f)
                            )
                        }
                    } else null

                    onDrawBehind {
                        drawRect(canvasColor)
                        if (baseGradient != null) drawRect(baseGradient)
                        if (backdropShader != null) drawRect(backdropShader, alpha = shaderAlpha)
                        if (topGlow != null) drawRect(topGlow)
                        if (secondaryGlow != null) drawRect(secondaryGlow)
                        if (aeroGlossSheen != null) drawRect(aeroGlossSheen)
                    }
                }
        )

        // Lightweight animated overlay for exclusive themes
        if (tokens.uiTheme == UiTheme.FRUTIGER_AERO && !suppressGlow) {
            AeroAnimatedOverlay(
                isAeroNight = tokens.isAeroNight,
                runAnim = runAnim,
                cadenceScale = motionSpec.backdropCadenceScale
            )
        } else if (tokens.uiTheme == UiTheme.GTA_VI) {
            ViceNeonAnimatedOverlay(
                runAnim = runAnim,
                suppressGlow = suppressGlow,
                cadenceScale = motionSpec.backdropCadenceScale
            )
        } else if (tokens.uiTheme == UiTheme.CHRISTMAS_PINE) {
            ChristmasAnimatedOverlay(
                runAnim = runAnim,
                suppressGlow = suppressGlow,
                cadenceScale = motionSpec.backdropCadenceScale
            )
        } else if (tokens.uiTheme == UiTheme.GALAXY) {
            GalaxyAnimatedOverlay(
                runAnim = runAnim,
                suppressGlow = suppressGlow,
                cadenceScale = motionSpec.backdropCadenceScale
            )
        } else if (tokens.uiTheme != UiTheme.STUDIO_SLATE && !suppressGlow && runAnim && motionSpec.backdropBreathAlpha > 0.005f) {
            // Pure GPU-alpha ambient veil (Canvas drawn once via drawWithCache, zero redraws per frame)
            val breathInf = rememberInfiniteTransition(label = "backdropBreathInfinite")
            val breathAlpha = breathInf.animateFloat(
                initialValue = 0.25f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = (motionSpec.heroBreathMs * 1.25f).roundToInt().coerceIn(2800, 8000),
                        easing = FastOutSlowInEasing
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "backdropBreathAlpha"
            )
            val veilTint = tokens.accentColor
            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = breathAlpha.value * motionSpec.backdropBreathAlpha
                    }
                    .drawWithCache {
                        val veil = Brush.radialGradient(
                            colors = listOf(veilTint, Color.Transparent),
                            center = Offset(size.width * 0.78f, size.height * 0.14f),
                            radius = size.maxDimension.coerceAtLeast(480f) * 0.65f
                        )
                        onDrawBehind {
                            drawRect(veil)
                        }
                    }
            )
        }
    }
}

@Composable
private fun AeroAnimatedOverlay(
    isAeroNight: Boolean,
    runAnim: Boolean,
    cadenceScale: Float = 1.0f
) {
    val staticMid = remember { mutableFloatStateOf(0.5f) }
    val aeroFlarePulseState: State<Float>
    val aeroBubbleDriftState: State<Float>
    if (runAnim) {
        val aeroInfinite = rememberInfiniteTransition(label = "aeroBackdropInfinite")
        val flareDuration = (4400f * cadenceScale).roundToInt().coerceIn(2600, 7200)
        val driftDuration = (6800f * cadenceScale).roundToInt().coerceIn(3800, 9800)
        aeroFlarePulseState = aeroInfinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = flareDuration, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "aeroFlarePulse"
        )
        aeroBubbleDriftState = aeroInfinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = driftDuration, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "aeroBubbleDrift"
        )
    } else {
        aeroFlarePulseState = staticMid
        aeroBubbleDriftState = staticMid
    }

    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                val strokePx = 1.dp.toPx()
                val flareCenter = Offset(size.width * 0.84f, size.height * 0.11f)
                val halfSpan = size.width * 0.58f
                val flareY = size.height * 0.11f
                val streakStart = Offset(flareCenter.x - halfSpan, flareY)
                val streakEnd = Offset(flareCenter.x + halfSpan, flareY)
                val aeroAnamorphicStreak = Brush.horizontalGradient(
                    0.0f to Color.Transparent,
                    0.32f to (if (isAeroNight) Color(0x1A7DD3FC) else Color(0x28FFFFFF)),
                    0.50f to (if (isAeroNight) Color(0x4CBCEEFF) else Color(0x70FFFFFF)),
                    0.68f to (if (isAeroNight) Color(0x1A5EEAD4) else Color(0x28D1FAE5)),
                    1.0f to Color.Transparent,
                    startX = flareCenter.x - halfSpan,
                    endX = flareCenter.x + halfSpan
                )
                val flareCoreBrush = Brush.radialGradient(
                    colors = if (isAeroNight) {
                        listOf(
                            Color(0xA6E0F7FF),
                            Color(0x4438BDF8),
                            Color(0x162DD4BF),
                            Color.Transparent
                        )
                    } else {
                        listOf(
                            Color(0xE8FFFFFF),
                            Color(0x66C7F5FF),
                            Color(0x246EE7B7),
                            Color.Transparent
                        )
                    },
                    center = flareCenter,
                    radius = (size.width * 0.28f).coerceAtLeast(1f)
                )
                val starColorBase = Color(0xFFDCF4FF)
                val starOffsets = if (isAeroNight) {
                    listOf(
                        Offset(size.width * 0.14f, size.height * 0.09f) to 1.3.dp.toPx(),
                        Offset(size.width * 0.32f, size.height * 0.16f) to 1.1.dp.toPx(),
                        Offset(size.width * 0.56f, size.height * 0.10f) to 1.5.dp.toPx(),
                        Offset(size.width * 0.71f, size.height * 0.20f) to 1.0.dp.toPx(),
                        Offset(size.width * 0.92f, size.height * 0.24f) to 1.3.dp.toPx()
                    )
                } else null

                val axisEnd = Offset(size.width * 0.16f, size.height * 0.60f)
                val dx = axisEnd.x - flareCenter.x
                val dy = axisEnd.y - flareCenter.y
                val driftSpanPx = 14.dp.toPx()

                val outerRingColor = if (isAeroNight) Color(0xFF7DD3FC) else Color.White
                val secondRingColor = if (isAeroNight) Color(0xFF5EEAD4) else Color(0xFFA7F3D0)
                val b1BaseColor = if (isAeroNight) Color(0xFF7DD3FC) else Color.White
                val b2BaseColor = if (isAeroNight) Color(0xFF5EEAD4) else Color(0xFFA7F3D0)
                val b2RimBaseColor = if (isAeroNight) Color(0xFFBAE6FD) else Color.White
                val b3BaseColor = if (isAeroNight) Color(0xFF38BDF8) else Color(0xFF99F6E4)
                val b4BaseColor = if (isAeroNight) Color(0xFF2DD4BF) else Color(0xFF6EE7B7)
                val b4RimBaseColor = if (isAeroNight) Color(0xFF5EEAD4) else Color.White

                val bubbleRimColor = if (isAeroNight) Color(0xFFBAE6FD).copy(alpha = 0.28f) else Color.White.copy(alpha = 0.44f)
                val bubbleGlintColor = if (isAeroNight) Color(0xFFE0F7FF).copy(alpha = 0.44f) else Color.White.copy(alpha = 0.62f)
                val bubble1Rad = size.width * 0.072f
                val bubble2Rad = size.width * 0.052f
                val bubble3Rad = size.width * 0.036f
                val bubble1Fill = if (isAeroNight) Color(0x1A2DD4BF) else Color(0x266EE7B7)
                val bubble2Fill = if (isAeroNight) Color(0x1838BDF8) else Color.White.copy(alpha = 0.20f)
                val bubble3Fill = if (isAeroNight) Color(0x167DD3FC) else Color.White.copy(alpha = 0.22f)
                val ringStroke = Stroke(strokePx * 1.3f)
                val unitStroke = Stroke(strokePx)

                onDrawBehind {
                    val pulse = aeroFlarePulseState.value
                    val drift = aeroBubbleDriftState.value
                    val pulseFactor = 0.88f + pulse * 0.24f
                    val driftPx = (drift - 0.5f) * driftSpanPx

                    if (starOffsets != null) {
                        starOffsets.forEachIndexed { idx, (pos, rad) ->
                            val twinkle = if (idx % 2 == 0) 0.28f + pulse * 0.22f else 0.44f - pulse * 0.16f
                            drawCircle(color = starColorBase.copy(alpha = twinkle), radius = rad, center = pos)
                        }
                    }

                    drawCircle(
                        brush = flareCoreBrush,
                        radius = size.width * 0.27f * (0.94f + pulse * 0.12f),
                        center = flareCenter
                    )
                    drawLine(
                        brush = aeroAnamorphicStreak,
                        start = streakStart,
                        end = streakEnd,
                        strokeWidth = (2.2f + pulse * 0.8f).dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = outerRingColor.copy(alpha = (if (isAeroNight) 0.22f else 0.34f) * pulseFactor),
                        radius = size.width * (0.14f + pulse * 0.015f),
                        center = flareCenter,
                        style = ringStroke
                    )
                    drawCircle(
                        color = secondRingColor.copy(alpha = (if (isAeroNight) 0.16f else 0.30f) * pulseFactor),
                        radius = size.width * (0.21f + pulse * 0.02f),
                        center = flareCenter,
                        style = unitStroke
                    )

                    val b1 = Offset(flareCenter.x + dx * 0.28f + driftPx * 0.35f, flareCenter.y + dy * 0.28f - driftPx * 0.25f)
                    val b2 = Offset(flareCenter.x + dx * 0.50f - driftPx * 0.25f, flareCenter.y + dy * 0.50f + driftPx * 0.30f)
                    val b3 = Offset(flareCenter.x + dx * 0.72f + driftPx * 0.45f, flareCenter.y + dy * 0.72f + driftPx * 0.20f)
                    val b4 = Offset(flareCenter.x + dx * 0.90f - driftPx * 0.30f, flareCenter.y + dy * 0.90f - driftPx * 0.35f)

                    drawCircle(b1BaseColor.copy(alpha = (if (isAeroNight) 0.11f else 0.20f) * pulseFactor), size.width * 0.042f, b1)
                    drawCircle(b2BaseColor.copy(alpha = (if (isAeroNight) 0.14f else 0.24f) * pulseFactor), size.width * 0.068f, b2)
                    drawCircle(b2RimBaseColor.copy(alpha = (if (isAeroNight) 0.22f else 0.36f) * pulseFactor), size.width * 0.068f, b2, style = unitStroke)
                    drawCircle(b3BaseColor.copy(alpha = (if (isAeroNight) 0.09f else 0.18f) * pulseFactor), size.width * 0.030f, b3)
                    drawCircle(b4BaseColor.copy(alpha = (if (isAeroNight) 0.13f else 0.22f) * pulseFactor), size.width * 0.088f, b4)
                    drawCircle(b4RimBaseColor.copy(alpha = (if (isAeroNight) 0.20f else 0.30f) * pulseFactor), size.width * 0.088f, b4, style = unitStroke)

                    val c1 = Offset(size.width * 0.14f + driftPx * 0.35f, size.height * 0.74f - driftPx * 0.9f)
                    drawCircle(bubble1Fill, bubble1Rad, c1)
                    drawCircle(bubbleRimColor, bubble1Rad, c1, style = unitStroke)
                    drawCircle(bubbleGlintColor, bubble1Rad * 0.16f, Offset(c1.x - bubble1Rad * 0.34f, c1.y - bubble1Rad * 0.34f))

                    val c2 = Offset(size.width * 0.87f - driftPx * 0.45f, size.height * 0.83f + driftPx * 0.7f)
                    drawCircle(bubble2Fill, bubble2Rad, c2)
                    drawCircle(bubbleRimColor, bubble2Rad, c2, style = unitStroke)
                    drawCircle(bubbleGlintColor, bubble2Rad * 0.16f, Offset(c2.x - bubble2Rad * 0.34f, c2.y - bubble2Rad * 0.34f))

                    val c3 = Offset(size.width * 0.22f - driftPx * 0.3f, size.height * 0.22f + driftPx * 0.8f)
                    drawCircle(bubble3Fill, bubble3Rad, c3)
                    drawCircle(bubbleRimColor, bubble3Rad, c3, style = unitStroke)
                    drawCircle(bubbleGlintColor, bubble3Rad * 0.16f, Offset(c3.x - bubble3Rad * 0.34f, c3.y - bubble3Rad * 0.34f))
                }
            }
    )
}

@Composable
private fun ViceNeonAnimatedOverlay(
    runAnim: Boolean,
    suppressGlow: Boolean,
    cadenceScale: Float = 1.0f
) {
    val swayState: State<Float>
    val shimmerState: State<Float>
    if (runAnim) {
        val viceInfinite = rememberInfiniteTransition(label = "vicePalmInfinite")
        val swayMs = (6400f * cadenceScale).roundToInt().coerceIn(3800, 9600)
        val shimmerMs = (4200f * cadenceScale).roundToInt().coerceIn(2400, 7200)
        swayState = viceInfinite.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = swayMs, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "vicePalmSway"
        )
        shimmerState = viceInfinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = shimmerMs, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "viceSunShimmer"
        )
    } else {
        swayState = remember { mutableFloatStateOf(0f) }
        shimmerState = remember { mutableFloatStateOf(0.5f) }
    }

    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                val palmColorMain = Color(0xFF0A0614).copy(alpha = 0.88f)
                val palmColorBack = Color(0xFF140B26).copy(alpha = 0.58f)
                val sunCenter = Offset(size.width * 0.72f, size.height * 0.64f)
                val sunRadius = (size.minDimension * 0.30f).coerceIn(72.dp.toPx(), 138.dp.toPx())
                val sunGlowRadius = sunRadius * 2.15f
                val sunGlowBrush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x46FFB067),
                        Color(0x2EFF5E97),
                        Color.Transparent
                    ),
                    center = sunCenter,
                    radius = sunGlowRadius
                )
                val sunDiscBrush = Brush.verticalGradient(
                    0.0f to Color(0x66FFD27D),
                    0.48f to Color(0x58FF8A65),
                    1.0f to Color(0x4EFF4F93),
                    startY = sunCenter.y - sunRadius,
                    endY = sunCenter.y + sunRadius
                )
                val horizonCyanLine = Brush.horizontalGradient(
                    0.0f to Color.Transparent,
                    0.38f to Color(0x2A22D3EE),
                    0.68f to Color(0x3EFF5E97),
                    1.0f to Color.Transparent
                )
                val stripeColor = Color(0xFF3E1947).copy(alpha = 0.65f)
                val duskStarColor = Color(0xFFFFE4F2)
                val starSpecs = listOf(
                    Offset(size.width * 0.14f, size.height * 0.11f) to 1.4.dp.toPx(),
                    Offset(size.width * 0.29f, size.height * 0.18f) to 1.1.dp.toPx(),
                    Offset(size.width * 0.52f, size.height * 0.09f) to 1.5.dp.toPx(),
                    Offset(size.width * 0.82f, size.height * 0.15f) to 1.2.dp.toPx(),
                    Offset(size.width * 0.91f, size.height * 0.25f) to 1.1.dp.toPx()
                )
                val reusableTrunkPath = Path()
                val reusableLeafPath = Path()
                onDrawBehind {
                    val swayPx = swayState.value * 7.dp.toPx()
                    val shimmer = shimmerState.value

                    // High-altitude twilight stars before nightfall
                    starSpecs.forEachIndexed { idx, (pos, r) ->
                        val alpha = if (idx % 2 == 0) 0.28f + 0.28f * shimmer else 0.48f - 0.22f * shimmer
                        drawCircle(color = duskStarColor.copy(alpha = alpha), radius = r, center = pos)
                    }

                    // Iconic GTA VI Leonida setting sun behind palm silhouettes
                    if (!suppressGlow) {
                        drawCircle(
                            brush = sunGlowBrush,
                            radius = sunGlowRadius * (0.96f + 0.06f * shimmer),
                            center = sunCenter
                        )
                    }
                    drawCircle(brush = sunDiscBrush, radius = sunRadius, center = sunCenter)
                    // Subtle Leonida horizon scanlines slicing across lower half of sun disc
                    listOf(0.24f, 0.48f, 0.70f).forEachIndexed { idx, frac ->
                        val sy = sunCenter.y + sunRadius * frac
                        val halfChord = sunRadius * kotlin.math.sqrt((1f - frac * frac).coerceAtLeast(0.05f))
                        drawLine(
                            color = stripeColor,
                            start = Offset(sunCenter.x - halfChord, sy),
                            end = Offset(sunCenter.x + halfChord, sy),
                            strokeWidth = (1.8f + idx * 0.9f).dp.toPx()
                        )
                    }

                    // Electric cyan Vice horizon rim glint beneath the palms
                    drawLine(
                        brush = horizonCyanLine,
                        start = Offset(0f, sunCenter.y + sunRadius * 0.88f),
                        end = Offset(size.width, sunCenter.y + sunRadius * 0.88f),
                        strokeWidth = 1.6.dp.toPx()
                    )

                    // Soft dusk distant palm silhouette on far left for horizon depth
                    drawFilledPalmSilhouette(
                        base = Offset(size.width * 0.08f, size.height * 1.02f),
                        crown = Offset(size.width * 0.16f + swayPx * 0.65f, size.height * 0.72f),
                        controlBendX = size.width * 0.09f + swayPx * 0.30f,
                        baseHalfWidthPx = 8.dp.toPx(),
                        crownHalfWidthPx = 2.6.dp.toPx(),
                        frondScalePx = size.width * 0.16f,
                        color = palmColorBack,
                        swayOffsetPx = swayPx * 0.7f,
                        trunkPath = reusableTrunkPath,
                        leafPath = reusableLeafPath
                    )

                    // Hero foreground GTA sunset/night palm silhouette on lower right framing the sun
                    drawFilledPalmSilhouette(
                        base = Offset(size.width * 0.94f, size.height * 1.02f),
                        crown = Offset(size.width * 0.79f + swayPx, size.height * 0.54f),
                        controlBendX = size.width * 0.90f + swayPx * 0.42f,
                        baseHalfWidthPx = 11.dp.toPx(),
                        crownHalfWidthPx = 3.2.dp.toPx(),
                        frondScalePx = size.width * 0.24f,
                        color = palmColorMain,
                        swayOffsetPx = swayPx,
                        trunkPath = reusableTrunkPath,
                        leafPath = reusableLeafPath
                    )
                }
            }
    )
}

private data class PalmFrondSpec(
    val tipDx: Float,
    val tipDy: Float,
    val archLift: Float,
    val thickness: Float,
    val swayMult: Float
)

private val PALM_FRONDS = arrayOf(
    PalmFrondSpec(-1.05f, -0.14f, 0.34f, 0.11f, 0.70f),
    PalmFrondSpec(-0.92f, 0.32f, 0.26f, 0.10f, 0.55f),
    PalmFrondSpec(-0.62f, -0.58f, 0.30f, 0.10f, 0.85f),
    PalmFrondSpec(-0.08f, -0.74f, 0.24f, 0.095f, 0.95f),
    PalmFrondSpec(0.56f, -0.62f, 0.28f, 0.10f, 1.00f),
    PalmFrondSpec(0.95f, -0.18f, 0.32f, 0.105f, 0.90f),
    PalmFrondSpec(0.84f, 0.34f, 0.25f, 0.095f, 0.75f)
)

internal fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFilledPalmSilhouette(
    base: Offset,
    crown: Offset,
    controlBendX: Float,
    baseHalfWidthPx: Float,
    crownHalfWidthPx: Float,
    frondScalePx: Float,
    color: Color,
    swayOffsetPx: Float = 0f,
    trunkPath: Path = Path(),
    leafPath: Path = Path()
) {
    val midY = (base.y + crown.y) * 0.52f
    trunkPath.reset()
    trunkPath.moveTo(base.x - baseHalfWidthPx, base.y)
    trunkPath.quadraticTo(controlBendX - crownHalfWidthPx, midY, crown.x - crownHalfWidthPx, crown.y)
    trunkPath.lineTo(crown.x + crownHalfWidthPx, crown.y)
    trunkPath.quadraticTo(controlBendX + baseHalfWidthPx * 0.6f, midY, base.x + baseHalfWidthPx, base.y)
    trunkPath.close()
    drawPath(trunkPath, color = color)

    for (f in PALM_FRONDS) {
        val tipX = crown.x + f.tipDx * frondScalePx + swayOffsetPx * f.swayMult
        val tipY = crown.y + f.tipDy * frondScalePx
        val archCtrlX = (crown.x + tipX) * 0.5f
        val archCtrlY = minOf(crown.y, tipY) - f.archLift * frondScalePx
        val leafDepth = f.thickness * frondScalePx
        leafPath.reset()
        leafPath.moveTo(crown.x, crown.y)
        leafPath.quadraticTo(archCtrlX, archCtrlY - leafDepth * 0.32f, tipX, tipY)
        leafPath.quadraticTo(archCtrlX, archCtrlY + leafDepth * 0.95f, crown.x, crown.y)
        leafPath.close()
        drawPath(leafPath, color = color)
    }
}

private data class PineTreeSpec(
    val centerXFrac: Float,
    val baseYFrac: Float,
    val heightFrac: Float,
    val halfWidthFrac: Float,
    val tiers: Int,
    val foreground: Boolean
)

private val WINTER_PINE_SILHOUETTES = arrayOf(
    PineTreeSpec(0.08f, 1.03f, 0.28f, 0.088f, 3, true),
    PineTreeSpec(0.21f, 1.03f, 0.20f, 0.068f, 2, false),
    PineTreeSpec(0.77f, 1.03f, 0.21f, 0.070f, 2, false),
    PineTreeSpec(0.91f, 1.03f, 0.33f, 0.105f, 3, true)
)

private data class SnowFlakeSpec(
    val xFrac: Float,
    val startYFrac: Float,
    val radiusDp: Float,
    val speedMult: Float,
    val swayAmpDp: Float,
    val alpha: Float
)

private val WINTER_SNOW_FLAKES = arrayOf(
    SnowFlakeSpec(0.09f, 0.08f, 2.2f, 1.0f, 9f, 0.70f),
    SnowFlakeSpec(0.19f, 0.36f, 1.6f, 0.82f, -7f, 0.48f),
    SnowFlakeSpec(0.31f, 0.18f, 2.5f, 1.15f, 11f, 0.74f),
    SnowFlakeSpec(0.43f, 0.62f, 1.4f, 0.76f, -6f, 0.42f),
    SnowFlakeSpec(0.54f, 0.27f, 2.0f, 0.95f, 8f, 0.64f),
    SnowFlakeSpec(0.65f, 0.74f, 1.7f, 0.85f, -9f, 0.50f),
    SnowFlakeSpec(0.76f, 0.13f, 2.4f, 1.10f, 10f, 0.72f),
    SnowFlakeSpec(0.86f, 0.48f, 1.5f, 0.80f, -8f, 0.46f),
    SnowFlakeSpec(0.93f, 0.24f, 2.1f, 1.05f, 7f, 0.62f),
    SnowFlakeSpec(0.25f, 0.82f, 1.8f, 0.90f, -6f, 0.52f)
)

@Composable
private fun ChristmasAnimatedOverlay(
    runAnim: Boolean,
    suppressGlow: Boolean,
    cadenceScale: Float = 1.0f
) {
    val staticMid = remember { mutableFloatStateOf(0.5f) }
    val staticZero = remember { mutableFloatStateOf(0f) }
    val twinkleState: State<Float>
    val snowCycleState: State<Float>
    if (runAnim) {
        val xmasInfinite = rememberInfiniteTransition(label = "xmasBackdropInfinite")
        val twinkleMs = (3200f * cadenceScale).roundToInt().coerceIn(1800, 5200)
        val snowMs = (9600f * cadenceScale).roundToInt().coerceIn(5800, 14000)
        twinkleState = xmasInfinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = twinkleMs, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "xmasTwinkle"
        )
        snowCycleState = xmasInfinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = snowMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "xmasSnowCycle"
        )
    } else {
        twinkleState = staticMid
        snowCycleState = staticZero
    }

    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                val backPineColor = Color(0xFF04140D).copy(alpha = 0.68f)
                val frontPineColor = Color(0xFF03100A).copy(alpha = 0.88f)
                val snowRidgeBrush = Brush.verticalGradient(
                    0.0f to Color.Transparent,
                    0.45f to Color(0x0CD7F3EC),
                    1.0f to Color(0x20D7F3EC),
                    startY = size.height * 0.84f,
                    endY = size.height
                )
                val goldLight = Color(0xFFF4C452)
                val berryLight = Color(0xFFE05A66)
                val frostWhite = Color(0xFFEAFBF6)
                val starGlowBrush = Brush.radialGradient(
                    colors = listOf(Color(0x5CF4C452), Color(0x1FF4C452), Color.Transparent),
                    center = Offset(size.width * 0.91f, size.height * 0.68f),
                    radius = (size.width * 0.16f).coerceAtLeast(1f)
                )
                val fairyCoords = arrayOf(
                    Offset(size.width * 0.12f, size.height * 0.08f) to true,
                    Offset(size.width * 0.29f, size.height * 0.11f) to false,
                    Offset(size.width * 0.48f, size.height * 0.07f) to true,
                    Offset(size.width * 0.68f, size.height * 0.10f) to false,
                    Offset(size.width * 0.86f, size.height * 0.08f) to true
                )
                val reusablePinePath = Path()
                val lightRadiusPx = 2.6.dp.toPx()
                val haloRadiusPx = 11.dp.toPx()

                onDrawBehind {
                    val twinkle = twinkleState.value
                    val snowT = snowCycleState.value

                    // Soft frost drift along bottom horizon
                    drawRect(snowRidgeBrush)

                    // Layered evergreen pine silhouettes along the lower corners
                    for (tree in WINTER_PINE_SILHOUETTES) {
                        val cx = size.width * tree.centerXFrac
                        val baseY = size.height * tree.baseYFrac
                        val totalH = size.height * tree.heightFrac
                        val maxHalfW = size.width * tree.halfWidthFrac
                        val treeColor = if (tree.foreground) frontPineColor else backPineColor

                        for (tier in 0 until tree.tiers) {
                            val tierFactor = 1f - tier * 0.24f
                            val tierBottomY = baseY - tier * totalH * 0.28f
                            val tierTopY = tierBottomY - totalH * 0.46f * tierFactor
                            val halfW = maxHalfW * tierFactor
                            reusablePinePath.reset()
                            reusablePinePath.moveTo(cx, tierTopY)
                            reusablePinePath.lineTo(cx + halfW, tierBottomY)
                            reusablePinePath.lineTo(cx - halfW, tierBottomY)
                            reusablePinePath.close()
                            drawPath(reusablePinePath, color = treeColor)
                        }
                    }

                    // Warm golden star beacon & subtle fairy lights
                    if (!suppressGlow) {
                        drawCircle(
                            brush = starGlowBrush,
                            radius = size.width * 0.16f * (0.94f + twinkle * 0.10f),
                            center = Offset(size.width * 0.91f, size.height * 0.68f)
                        )
                        fairyCoords.forEachIndexed { idx, (pos, isGold) ->
                            val phase = if (idx % 2 == 0) twinkle else 1f - twinkle
                            val bulbAlpha = 0.28f + phase * 0.52f
                            val tint = if (isGold) goldLight else berryLight
                            drawCircle(
                                color = tint.copy(alpha = bulbAlpha * 0.26f),
                                radius = haloRadiusPx * (0.85f + phase * 0.25f),
                                center = pos
                            )
                            drawCircle(
                                color = tint.copy(alpha = bulbAlpha),
                                radius = lightRadiusPx,
                                center = pos
                            )
                        }
                    }

                    // Gentle drifting winter snow flakes
                    for (flake in WINTER_SNOW_FLAKES) {
                        val progressY = (flake.startYFrac + snowT * flake.speedMult) % 1f
                        val swayX = kotlin.math.sin((progressY * 2f * Math.PI).toDouble()).toFloat() * flake.swayAmpDp.dp.toPx()
                        val fx = (size.width * flake.xFrac + swayX).coerceIn(0f, size.width)
                        val fy = progressY * size.height
                        drawCircle(
                            color = frostWhite.copy(alpha = flake.alpha),
                            radius = flake.radiusDp.dp.toPx(),
                            center = Offset(fx, fy)
                        )
                    }
                }
            }
    )
}

private data class GalaxyStarSpec(
    val xFrac: Float,
    val yFrac: Float,
    val radiusDp: Float,
    val phaseOffset: Float,
    val baseAlpha: Float,
    val diffractionLevel: Int, // 0 = pinpoint, 1 = 4-point Hubble spike, 2 = bright 4-point + halo + subtle X flare
    val tintKind: Int // 0 = ice white, 1 = electric cyan, 2 = cosmic blue, 3 = faint warm starlight
)

// High-density multi-magnitude astrophotography starfield: bright diffraction stars, nebula nursery clusters, and deep-void pinpoints
private val GALAXY_STARS = arrayOf(
    // Tier 1: Hero telescope stars with Hubble diffraction spikes
    GalaxyStarSpec(0.14f, 0.11f, 1.75f, 0.4f, 0.94f, 2, 1),
    GalaxyStarSpec(0.76f, 0.18f, 1.85f, 1.8f, 0.96f, 2, 0),
    GalaxyStarSpec(0.38f, 0.34f, 1.60f, 3.1f, 0.88f, 1, 1),
    GalaxyStarSpec(0.84f, 0.46f, 1.70f, 4.4f, 0.92f, 2, 2),
    GalaxyStarSpec(0.21f, 0.62f, 1.80f, 2.2f, 0.94f, 2, 0),
    GalaxyStarSpec(0.64f, 0.71f, 1.65f, 0.9f, 0.90f, 1, 1),
    GalaxyStarSpec(0.46f, 0.86f, 1.55f, 5.2f, 0.86f, 1, 0),
    GalaxyStarSpec(0.11f, 0.88f, 1.45f, 3.8f, 0.82f, 1, 2),

    // Tier 2: Bright mid-field stars & cyan cluster giants
    GalaxyStarSpec(0.07f, 0.24f, 1.25f, 1.1f, 0.78f, 1, 2),
    GalaxyStarSpec(0.31f, 0.08f, 1.20f, 2.7f, 0.76f, 0, 0),
    GalaxyStarSpec(0.52f, 0.12f, 1.35f, 4.9f, 0.82f, 1, 1),
    GalaxyStarSpec(0.63f, 0.07f, 1.15f, 0.3f, 0.72f, 0, 3),
    GalaxyStarSpec(0.91f, 0.09f, 1.30f, 3.5f, 0.80f, 1, 0),
    GalaxyStarSpec(0.61f, 0.25f, 1.35f, 2.4f, 0.84f, 1, 1),
    GalaxyStarSpec(0.70f, 0.28f, 1.15f, 5.6f, 0.78f, 0, 0),
    GalaxyStarSpec(0.28f, 0.45f, 1.25f, 1.5f, 0.76f, 0, 1),
    GalaxyStarSpec(0.55f, 0.44f, 1.40f, 4.1f, 0.84f, 1, 0),
    GalaxyStarSpec(0.08f, 0.51f, 1.15f, 0.7f, 0.70f, 0, 2),
    GalaxyStarSpec(0.42f, 0.59f, 1.25f, 2.9f, 0.78f, 0, 1),
    GalaxyStarSpec(0.75f, 0.59f, 1.30f, 5.1f, 0.80f, 1, 3),
    GalaxyStarSpec(0.92f, 0.67f, 1.20f, 1.9f, 0.74f, 0, 0),
    GalaxyStarSpec(0.33f, 0.75f, 1.30f, 4.5f, 0.82f, 1, 1),
    GalaxyStarSpec(0.84f, 0.84f, 1.25f, 2.3f, 0.76f, 0, 2),

    // Tier 3: Dense Star-Nursery clusters inside the ionized cyan ridges (upper-right & lower-left)
    GalaxyStarSpec(0.65f, 0.20f, 0.85f, 0.8f, 0.74f, 0, 1),
    GalaxyStarSpec(0.68f, 0.23f, 0.72f, 2.1f, 0.68f, 0, 0),
    GalaxyStarSpec(0.72f, 0.21f, 0.92f, 3.7f, 0.78f, 0, 1),
    GalaxyStarSpec(0.74f, 0.26f, 0.68f, 5.4f, 0.64f, 0, 2),
    GalaxyStarSpec(0.79f, 0.24f, 0.88f, 1.2f, 0.74f, 0, 0),
    GalaxyStarSpec(0.82f, 0.29f, 0.76f, 4.2f, 0.70f, 0, 1),
    GalaxyStarSpec(0.62f, 0.31f, 0.82f, 2.8f, 0.72f, 0, 1),
    GalaxyStarSpec(0.58f, 0.35f, 0.70f, 0.5f, 0.62f, 0, 0),
    GalaxyStarSpec(0.51f, 0.39f, 0.86f, 3.3f, 0.74f, 0, 1),
    GalaxyStarSpec(0.47f, 0.42f, 0.66f, 5.7f, 0.62f, 0, 2),
    GalaxyStarSpec(0.43f, 0.48f, 0.84f, 1.6f, 0.72f, 0, 0),
    GalaxyStarSpec(0.36f, 0.53f, 0.76f, 4.0f, 0.68f, 0, 1),
    GalaxyStarSpec(0.31f, 0.57f, 0.90f, 2.0f, 0.76f, 0, 0),
    GalaxyStarSpec(0.26f, 0.60f, 0.72f, 5.0f, 0.66f, 0, 1),
    GalaxyStarSpec(0.23f, 0.66f, 0.86f, 0.9f, 0.72f, 0, 2),
    GalaxyStarSpec(0.18f, 0.69f, 0.70f, 3.4f, 0.64f, 0, 0),
    GalaxyStarSpec(0.15f, 0.74f, 0.82f, 4.8f, 0.70f, 0, 1),
    GalaxyStarSpec(0.28f, 0.68f, 0.68f, 1.4f, 0.62f, 0, 0),
    GalaxyStarSpec(0.53f, 0.31f, 0.74f, 2.5f, 0.66f, 0, 1),
    GalaxyStarSpec(0.67f, 0.36f, 0.78f, 4.7f, 0.70f, 0, 0),

    // Tier 4: Faint deep-void pinpoint dust stars across the black sky
    GalaxyStarSpec(0.05f, 0.08f, 0.58f, 1.3f, 0.44f, 0, 0),
    GalaxyStarSpec(0.19f, 0.05f, 0.62f, 3.9f, 0.48f, 0, 2),
    GalaxyStarSpec(0.24f, 0.18f, 0.56f, 5.3f, 0.42f, 0, 0),
    GalaxyStarSpec(0.41f, 0.14f, 0.64f, 0.6f, 0.48f, 0, 1),
    GalaxyStarSpec(0.46f, 0.22f, 0.54f, 2.9f, 0.40f, 0, 0),
    GalaxyStarSpec(0.57f, 0.19f, 0.60f, 4.3f, 0.46f, 0, 2),
    GalaxyStarSpec(0.84f, 0.14f, 0.58f, 1.7f, 0.44f, 0, 1),
    GalaxyStarSpec(0.95f, 0.22f, 0.62f, 3.2f, 0.46f, 0, 0),
    GalaxyStarSpec(0.12f, 0.34f, 0.58f, 5.5f, 0.44f, 0, 2),
    GalaxyStarSpec(0.22f, 0.31f, 0.64f, 2.2f, 0.50f, 0, 1),
    GalaxyStarSpec(0.32f, 0.27f, 0.56f, 0.4f, 0.42f, 0, 0),
    GalaxyStarSpec(0.89f, 0.35f, 0.60f, 4.6f, 0.46f, 0, 1),
    GalaxyStarSpec(0.94f, 0.42f, 0.55f, 1.0f, 0.42f, 0, 0),
    GalaxyStarSpec(0.16f, 0.43f, 0.62f, 3.6f, 0.48f, 0, 2),
    GalaxyStarSpec(0.04f, 0.61f, 0.58f, 5.8f, 0.44f, 0, 0),
    GalaxyStarSpec(0.65f, 0.49f, 0.60f, 2.6f, 0.46f, 0, 1),
    GalaxyStarSpec(0.73f, 0.42f, 0.56f, 0.2f, 0.42f, 0, 3),
    GalaxyStarSpec(0.79f, 0.53f, 0.64f, 4.1f, 0.50f, 0, 0),
    GalaxyStarSpec(0.58f, 0.58f, 0.58f, 1.8f, 0.44f, 0, 2),
    GalaxyStarSpec(0.50f, 0.66f, 0.62f, 3.0f, 0.48f, 0, 1),
    GalaxyStarSpec(0.60f, 0.79f, 0.56f, 5.1f, 0.42f, 0, 0),
    GalaxyStarSpec(0.71f, 0.83f, 0.64f, 0.7f, 0.50f, 0, 2),
    GalaxyStarSpec(0.90f, 0.76f, 0.58f, 2.4f, 0.46f, 0, 1),
    GalaxyStarSpec(0.95f, 0.91f, 0.60f, 4.4f, 0.44f, 0, 0),
    GalaxyStarSpec(0.77f, 0.92f, 0.56f, 1.5f, 0.42f, 0, 3),
    GalaxyStarSpec(0.56f, 0.93f, 0.64f, 3.8f, 0.48f, 0, 1),
    GalaxyStarSpec(0.36f, 0.90f, 0.58f, 5.9f, 0.44f, 0, 2),
    GalaxyStarSpec(0.24f, 0.94f, 0.62f, 2.0f, 0.46f, 0, 0),
    GalaxyStarSpec(0.06f, 0.78f, 0.56f, 4.9f, 0.42f, 0, 1),
    GalaxyStarSpec(0.04f, 0.93f, 0.60f, 0.1f, 0.44f, 0, 0),
    GalaxyStarSpec(0.39f, 0.21f, 0.55f, 3.5f, 0.42f, 0, 2),
    GalaxyStarSpec(0.86f, 0.62f, 0.60f, 1.1f, 0.46f, 0, 0)
)

private data class GalaxyMeteorSpec(
    val startXFrac: Float,
    val startYFrac: Float,
    val endXFrac: Float,
    val endYFrac: Float,
    val windowStart: Float,
    val windowEnd: Float,
    val tailLengthDp: Float,
    val angleDeg: Float
)

private val GALAXY_METEORS = arrayOf(
    GalaxyMeteorSpec(
        startXFrac = 0.88f,
        startYFrac = 0.08f,
        endXFrac = 0.30f,
        endYFrac = 0.34f,
        windowStart = 0.06f,
        windowEnd = 0.27f,
        tailLengthDp = 88f,
        angleDeg = 155f
    ),
    GalaxyMeteorSpec(
        startXFrac = 0.62f,
        startYFrac = 0.14f,
        endXFrac = 0.12f,
        endYFrac = 0.39f,
        windowStart = 0.44f,
        windowEnd = 0.64f,
        tailLengthDp = 72f,
        angleDeg = 154f
    ),
    GalaxyMeteorSpec(
        startXFrac = 0.93f,
        startYFrac = 0.55f,
        endXFrac = 0.44f,
        endYFrac = 0.77f,
        windowStart = 0.75f,
        windowEnd = 0.95f,
        tailLengthDp = 68f,
        angleDeg = 155f
    )
)

@Composable
private fun GalaxyAnimatedOverlay(
    runAnim: Boolean,
    suppressGlow: Boolean,
    cadenceScale: Float = 1.0f
) {
    val staticDrift = remember { mutableFloatStateOf(0.42f) }
    val staticMorph = remember { mutableFloatStateOf(0.55f) }
    val staticTwinkle = remember { mutableFloatStateOf(0.24f) }
    val staticMeteor = remember { mutableFloatStateOf(0.16f) }

    val nebulaDriftState: State<Float>
    val cosmosMorphState: State<Float>
    val starTwinkleState: State<Float>
    val meteorCycleState: State<Float>

    if (runAnim) {
        val galaxyInfinite = rememberInfiniteTransition(label = "galaxyBackdropInfinite")
        val driftMs = (11600f * cadenceScale).roundToInt().coerceIn(6800, 17000)
        val morphMs = (15400f * cadenceScale).roundToInt().coerceIn(8800, 21000)
        val twinkleMs = (5800f * cadenceScale).roundToInt().coerceIn(3400, 8800)
        val meteorMs = (9400f * cadenceScale).roundToInt().coerceIn(5600, 14000)

        nebulaDriftState = galaxyInfinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = driftMs, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "galaxyNebulaDrift"
        )
        cosmosMorphState = galaxyInfinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = morphMs, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "galaxyCosmosMorph"
        )
        starTwinkleState = galaxyInfinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = twinkleMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "galaxyStarTwinkle"
        )
        meteorCycleState = galaxyInfinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = meteorMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "galaxyMeteorCycle"
        )
    } else {
        nebulaDriftState = staticDrift
        cosmosMorphState = staticMorph
        starTwinkleState = staticTwinkle
        meteorCycleState = staticMeteor
    }

    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width.coerceAtLeast(320f)
                val h = size.height.coerceAtLeast(480f)
                val maxDim = size.maxDimension.coerceAtLeast(480f)

                // 1. Volumetric Bezier Nebula Plume A (sweeping lower-left -> upper-right cosmic cloud)
                val mainGasPlumePath = Path().apply {
                    moveTo(-w * 0.14f, h * 0.88f)
                    cubicTo(w * 0.08f, h * 0.62f, w * 0.24f, h * 0.44f, w * 0.46f, h * 0.34f)
                    cubicTo(w * 0.62f, h * 0.26f, w * 0.78f, h * 0.10f, w * 1.12f, h * 0.08f)
                    lineTo(w * 1.18f, h * 0.42f)
                    cubicTo(w * 0.90f, h * 0.48f, w * 0.72f, h * 0.56f, w * 0.54f, h * 0.68f)
                    cubicTo(w * 0.36f, h * 0.80f, w * 0.18f, h * 0.98f, -w * 0.08f, h * 1.05f)
                    close()
                }
                val mainGasPlumeBrush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0x00020308),
                        0.22f to Color(0x52091E52),
                        0.48f to Color(0x76123C8C),
                        0.72f to Color(0x5E0E6EA6),
                        1.0f to Color(0x00020308)
                    ),
                    start = Offset(0f, h * 0.92f),
                    end = Offset(w, h * 0.12f)
                )

                // 2. Secondary Cosmic Sapphire Plume B (upper-left canopy + lower-right tail)
                val upperSapphirePlumePath = Path().apply {
                    moveTo(-w * 0.10f, h * 0.12f)
                    cubicTo(w * 0.14f, h * 0.04f, w * 0.38f, h * 0.18f, w * 0.56f, h * 0.28f)
                    cubicTo(w * 0.44f, h * 0.42f, w * 0.22f, h * 0.48f, -w * 0.08f, h * 0.42f)
                    close()
                }
                val upperSapphirePlumeBrush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0x4E1D4ED8),
                        0.52f to Color(0x2A0B245C),
                        1.0f to Color.Transparent
                    ),
                    center = Offset(w * 0.22f, h * 0.24f),
                    radius = maxDim * 0.42f
                )

                // 3. Bright Ionized Electric-Cyan Cloud Core & Shock Front Ribbons
                val ionizedCyanCorePath = Path().apply {
                    moveTo(w * 0.04f, h * 0.80f)
                    cubicTo(w * 0.22f, h * 0.66f, w * 0.36f, h * 0.50f, w * 0.54f, h * 0.38f)
                    cubicTo(w * 0.68f, h * 0.28f, w * 0.82f, h * 0.20f, w * 1.06f, h * 0.19f)
                    cubicTo(w * 0.90f, h * 0.30f, w * 0.72f, h * 0.40f, w * 0.56f, h * 0.52f)
                    cubicTo(w * 0.38f, h * 0.64f, w * 0.22f, h * 0.78f, w * 0.06f, h * 0.90f)
                    close()
                }
                val ionizedCyanCoreBrush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0x0006B6D4),
                        0.28f to Color(0x440891B2),
                        0.54f to Color(0x6E22D3EE),
                        0.76f to Color(0x5238BDF8),
                        1.0f to Color(0x000284C7)
                    ),
                    start = Offset(w * 0.05f, h * 0.86f),
                    end = Offset(w * 0.96f, h * 0.18f)
                )

                val ionizedShockRidgePrimary = Path().apply {
                    moveTo(w * 0.10f, h * 0.74f)
                    cubicTo(w * 0.26f, h * 0.64f, w * 0.34f, h * 0.49f, w * 0.50f, h * 0.41f)
                    cubicTo(w * 0.64f, h * 0.34f, w * 0.76f, h * 0.21f, w * 0.96f, h * 0.22f)
                }
                val ionizedShockRidgeSecondary = Path().apply {
                    moveTo(w * 0.24f, h * 0.79f)
                    cubicTo(w * 0.40f, h * 0.66f, w * 0.54f, h * 0.56f, w * 0.68f, h * 0.44f)
                    cubicTo(w * 0.80f, h * 0.34f, w * 0.90f, h * 0.34f, w * 1.04f, h * 0.32f)
                }

                // Luminous Nebula Star-Nursery Pockets (radial cyan/ice bursts behind dust pillars)
                val nurseryUpperGlow = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0x68E0F9FF),
                        0.22f to Color(0x5622D3EE),
                        0.55f to Color(0x2C0284C7),
                        1.0f to Color.Transparent
                    ),
                    center = Offset.Zero,
                    radius = maxDim * 0.30f
                )
                val nurseryLowerGlow = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0x5667E8F9),
                        0.32f to Color(0x380EA5E9),
                        0.68f to Color(0x181D4ED8),
                        1.0f to Color.Transparent
                    ),
                    center = Offset.Zero,
                    radius = maxDim * 0.28f
                )
                val deepCobaltWash = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0x461D4ED8),
                        0.48f to Color(0x200A1D4E),
                        1.0f to Color.Transparent
                    ),
                    center = Offset.Zero,
                    radius = maxDim * 0.44f
                )

                // 4. Sculpted Dark Cosmic Dust Pillars & Rift Lanes (JWST/Hubble foreground occlusion)
                val darkDustPillarLeft = Path().apply {
                    moveTo(-w * 0.04f, h * 1.02f)
                    lineTo(-w * 0.04f, h * 0.58f)
                    cubicTo(w * 0.07f, h * 0.57f, w * 0.16f, h * 0.62f, w * 0.24f, h * 0.55f)
                    cubicTo(w * 0.29f, h * 0.50f, w * 0.36f, h * 0.52f, w * 0.37f, h * 0.58f)
                    cubicTo(w * 0.38f, h * 0.65f, w * 0.26f, h * 0.72f, w * 0.22f, h * 0.80f)
                    cubicTo(w * 0.18f, h * 0.88f, w * 0.28f, h * 0.94f, w * 0.22f, h * 1.02f)
                    close()
                }
                val darkDustPillarRimLeft = Path().apply {
                    moveTo(-w * 0.02f, h * 0.58f)
                    cubicTo(w * 0.07f, h * 0.57f, w * 0.16f, h * 0.62f, w * 0.24f, h * 0.55f)
                    cubicTo(w * 0.29f, h * 0.50f, w * 0.36f, h * 0.52f, w * 0.37f, h * 0.58f)
                }

                val darkDustRiftCenter = Path().apply {
                    moveTo(w * 0.38f, h * 0.46f)
                    cubicTo(w * 0.46f, h * 0.39f, w * 0.56f, h * 0.35f, w * 0.66f, h * 0.29f)
                    cubicTo(w * 0.72f, h * 0.26f, w * 0.77f, h * 0.28f, w * 0.72f, h * 0.34f)
                    cubicTo(w * 0.64f, h * 0.41f, w * 0.52f, h * 0.48f, w * 0.41f, h * 0.52f)
                    cubicTo(w * 0.35f, h * 0.53f, w * 0.33f, h * 0.49f, w * 0.38f, h * 0.46f)
                    close()
                }

                val darkDustPillarRight = Path().apply {
                    moveTo(w * 1.06f, h * 0.28f)
                    cubicTo(w * 0.92f, h * 0.28f, w * 0.81f, h * 0.34f, w * 0.74f, h * 0.42f)
                    cubicTo(w * 0.69f, h * 0.48f, w * 0.75f, h * 0.54f, w * 0.85f, h * 0.50f)
                    cubicTo(w * 0.94f, h * 0.47f, w * 0.99f, h * 0.52f, w * 1.06f, h * 0.56f)
                    close()
                }
                val darkDustPillarRimRight = Path().apply {
                    moveTo(w * 1.02f, h * 0.28f)
                    cubicTo(w * 0.92f, h * 0.28f, w * 0.81f, h * 0.34f, w * 0.74f, h * 0.42f)
                    cubicTo(w * 0.69f, h * 0.48f, w * 0.75f, h * 0.54f, w * 0.85f, h * 0.50f)
                }

                val darkDustBrush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xEB010207),
                        0.55f to Color(0xDE02050E),
                        1.0f to Color(0xF2010206)
                    )
                )

                val ridgeOuterStroke = 18.dp.toPx()
                val ridgeMidStroke = 6.dp.toPx()
                val ridgeCoreStroke = 1.6.dp.toPx()
                val pillarRimGlowStroke = 5.dp.toPx()
                val pillarRimCoreStroke = 1.35.dp.toPx()

                val starWhite = Color(0xFFF8FAFF)
                val starCyan = Color(0xFF67E8F9)
                val starBlue = Color(0xFF93C5FD)
                val starWarm = Color(0xFFFDE68A)
                val glintStrokePx = 1.05.dp.toPx()
                val secondaryGlintStrokePx = 0.75.dp.toPx()

                val maxTailPx = 88.dp.toPx()
                val meteorTailBrush = Brush.horizontalGradient(
                    colorStops = arrayOf(
                        0.0f to Color.Transparent,
                        0.45f to Color(0x4E22D3EE),
                        0.82f to Color(0xBC67E8F9),
                        1.0f to Color(0xFFF8FAFF)
                    ),
                    startX = -maxTailPx,
                    endX = 0f
                )
                val meteorStrokePx = 1.9.dp.toPx()
                val meteorCoreRadiusPx = 1.8.dp.toPx()
                val meteorHaloRadiusPx = 6.5.dp.toPx()

                onDrawBehind {
                    val drift = nebulaDriftState.value
                    val morph = cosmosMorphState.value
                    val twinkle = starTwinkleState.value
                    val meteorT = meteorCycleState.value

                    val orbitAngle = drift * 2f * PI.toFloat()
                    val morphAngle = morph * 2f * PI.toFloat()
                    val shiftX = cos(orbitAngle.toDouble()).toFloat() * w * 0.06f
                    val shiftY = sin(orbitAngle.toDouble()).toFloat() * h * 0.04f
                    val morphShiftX = sin(morphAngle.toDouble()).toFloat() * w * 0.05f
                    val morphShiftY = cos(morphAngle.toDouble()).toFloat() * h * 0.035f

                    // Subtle deep cosmic-blue breathing wash over pitch black void
                    val washAlpha = 0.04f + morph * 0.06f
                    drawRect(
                        color = lerp(Color(0xFF030B22), Color(0xFF082254), morph).copy(alpha = washAlpha)
                    )

                    // Layer 1 & 2: Volumetric Cosmic Blue & Electric Cyan Nebula Gas Plumes
                    withTransform({
                        translate(shiftX * 0.45f, shiftY * 0.45f)
                    }) {
                        drawPath(
                            path = mainGasPlumePath,
                            brush = mainGasPlumeBrush,
                            alpha = 0.88f + 0.12f * drift
                        )
                        drawPath(
                            path = upperSapphirePlumePath,
                            brush = upperSapphirePlumeBrush,
                            alpha = 0.78f + 0.22f * morph
                        )
                        drawPath(
                            path = ionizedCyanCorePath,
                            brush = ionizedCyanCoreBrush,
                            alpha = 0.76f + 0.24f * morph
                        )
                    }

                    if (!suppressGlow) {
                        // Deep cobalt volumetric swells
                        withTransform({
                            translate(w * 0.44f - morphShiftX, h * 0.50f + shiftY)
                            scale(scaleX = 1.24f, scaleY = 0.86f, pivot = Offset.Zero)
                        }) {
                            drawCircle(
                                brush = deepCobaltWash,
                                radius = maxDim * 0.44f,
                                center = Offset.Zero,
                                alpha = 0.65f + 0.30f * drift
                            )
                        }

                        // Star-Nursery luminous pockets (Upper-Right & Lower-Left)
                        withTransform({
                            translate(w * 0.72f + shiftX * 0.7f, h * 0.25f + shiftY * 0.7f)
                        }) {
                            drawCircle(
                                brush = nurseryUpperGlow,
                                radius = maxDim * 0.30f,
                                center = Offset.Zero,
                                alpha = 0.72f + 0.28f * morph
                            )
                        }
                        withTransform({
                            translate(w * 0.24f - morphShiftX * 0.7f, h * 0.66f - morphShiftY * 0.7f)
                        }) {
                            drawCircle(
                                brush = nurseryLowerGlow,
                                radius = maxDim * 0.28f,
                                center = Offset.Zero,
                                alpha = 0.68f + 0.28f * drift
                            )
                        }

                        // Ionized Cyan Shock Front Ribbons (outer bloom + mid cyan + ice-white filament)
                        withTransform({
                            translate(shiftX * 0.55f, shiftY * 0.55f)
                        }) {
                            drawPath(
                                path = ionizedShockRidgePrimary,
                                color = Color(0xFF06B6D4).copy(alpha = 0.18f + 0.08f * morph),
                                style = Stroke(width = ridgeOuterStroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                            drawPath(
                                path = ionizedShockRidgePrimary,
                                color = Color(0xFF22D3EE).copy(alpha = 0.42f + 0.14f * morph),
                                style = Stroke(width = ridgeMidStroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                            drawPath(
                                path = ionizedShockRidgePrimary,
                                color = Color(0xFFE0F9FF).copy(alpha = 0.56f + 0.18f * drift),
                                style = Stroke(width = ridgeCoreStroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                            drawPath(
                                path = ionizedShockRidgeSecondary,
                                color = Color(0xFF38BDF8).copy(alpha = 0.16f + 0.08f * drift),
                                style = Stroke(width = ridgeOuterStroke * 0.85f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                            drawPath(
                                path = ionizedShockRidgeSecondary,
                                color = Color(0xFF67E8F9).copy(alpha = 0.36f + 0.12f * drift),
                                style = Stroke(width = ridgeMidStroke * 0.72f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }

                    // Layer 3: Sculpted Dark Cosmic Dust Pillars & Rift Lanes occluding gas light behind them
                    withTransform({
                        translate(shiftX * 0.85f, shiftY * 0.85f)
                    }) {
                        drawPath(path = darkDustPillarLeft, brush = darkDustBrush)
                        drawPath(path = darkDustRiftCenter, brush = darkDustBrush, alpha = 0.88f)
                        drawPath(path = darkDustPillarRight, brush = darkDustBrush)

                        if (!suppressGlow) {
                            // Backlit electric-cyan ionization edges on dust pillar silhouettes
                            drawPath(
                                path = darkDustPillarRimLeft,
                                color = Color(0x3622D3EE),
                                style = Stroke(width = pillarRimGlowStroke, cap = StrokeCap.Round)
                            )
                            drawPath(
                                path = darkDustPillarRimLeft,
                                color = Color(0x88A5F3FC),
                                style = Stroke(width = pillarRimCoreStroke, cap = StrokeCap.Round)
                            )
                            drawPath(
                                path = darkDustPillarRimRight,
                                color = Color(0x3038BDF8),
                                style = Stroke(width = pillarRimGlowStroke, cap = StrokeCap.Round)
                            )
                            drawPath(
                                path = darkDustPillarRimRight,
                                color = Color(0x7867E8F9),
                                style = Stroke(width = pillarRimCoreStroke, cap = StrokeCap.Round)
                            )
                        }
                    }

                    // Layer 4: Multi-magnitude Starfield & Hubble Telescope Diffraction Spikes
                    for (star in GALAXY_STARS) {
                        val sx = w * star.xFrac
                        val sy = h * star.yFrac
                        val wave = 0.5f + 0.5f * sin((twinkle * 2f * PI + star.phaseOffset).toDouble()).toFloat()
                        val starAlpha = (star.baseAlpha * (0.38f + 0.62f * wave)).coerceIn(0.18f, 0.99f)
                        val starColor = when (star.tintKind) {
                            1 -> starCyan
                            2 -> starBlue
                            3 -> starWarm
                            else -> starWhite
                        }.copy(alpha = starAlpha)
                        val rPx = star.radiusDp.dp.toPx()

                        if (!suppressGlow && star.diffractionLevel >= 1) {
                            drawCircle(
                                color = starColor.copy(alpha = (starAlpha * 0.22f).coerceAtMost(0.28f)),
                                radius = rPx * (2.6f + star.diffractionLevel * 0.7f),
                                center = Offset(sx, sy)
                            )
                        }
                        drawCircle(color = starColor, radius = rPx, center = Offset(sx, sy))

                        if (star.diffractionLevel >= 1 && wave > 0.25f) {
                            val spikeLen = rPx * (if (star.diffractionLevel == 2) 4.1f + wave * 1.6f else 2.8f + wave * 1.1f)
                            val spikeColor = starColor.copy(alpha = (starAlpha * 0.85f).coerceAtMost(0.92f))
                            drawLine(
                                color = spikeColor,
                                start = Offset(sx - spikeLen, sy),
                                end = Offset(sx + spikeLen, sy),
                                strokeWidth = glintStrokePx,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = spikeColor,
                                start = Offset(sx, sy - spikeLen),
                                end = Offset(sx, sy + spikeLen),
                                strokeWidth = glintStrokePx,
                                cap = StrokeCap.Round
                            )
                            if (star.diffractionLevel == 2) {
                                val diagLen = spikeLen * 0.44f
                                val diagColor = starColor.copy(alpha = (starAlpha * 0.45f).coerceAtMost(0.55f))
                                drawLine(
                                    color = diagColor,
                                    start = Offset(sx - diagLen, sy - diagLen),
                                    end = Offset(sx + diagLen, sy + diagLen),
                                    strokeWidth = secondaryGlintStrokePx,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = diagColor,
                                    start = Offset(sx - diagLen, sy + diagLen),
                                    end = Offset(sx + diagLen, sy - diagLen),
                                    strokeWidth = secondaryGlintStrokePx,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }

                    // Layer 5: Periodic diagonal shooting stars across deep-space dark pockets
                    for (meteor in GALAXY_METEORS) {
                        if (meteorT in meteor.windowStart..meteor.windowEnd) {
                            val localT = ((meteorT - meteor.windowStart) / (meteor.windowEnd - meteor.windowStart))
                                .coerceIn(0f, 1f)
                            val fadeEnvelope = sin((localT * PI).toDouble()).toFloat().coerceIn(0f, 1f)
                            val hx = lerpFloat(w * meteor.startXFrac, w * meteor.endXFrac, localT)
                            val hy = lerpFloat(h * meteor.startYFrac, h * meteor.endYFrac, localT)
                            val tailPx = meteor.tailLengthDp.dp.toPx().coerceAtMost(maxTailPx)
                            withTransform({
                                translate(hx, hy)
                                rotate(degrees = meteor.angleDeg, pivot = Offset.Zero)
                            }) {
                                drawLine(
                                    brush = meteorTailBrush,
                                    start = Offset(-tailPx, 0f),
                                    end = Offset.Zero,
                                    strokeWidth = meteorStrokePx,
                                    cap = StrokeCap.Round,
                                    alpha = fadeEnvelope
                                )
                                if (!suppressGlow) {
                                    drawCircle(
                                        color = starCyan.copy(alpha = 0.34f * fadeEnvelope),
                                        radius = meteorHaloRadiusPx,
                                        center = Offset.Zero
                                    )
                                }
                                drawCircle(
                                    color = starWhite.copy(alpha = 0.98f * fadeEnvelope),
                                    radius = meteorCoreRadiusPx,
                                    center = Offset.Zero
                                )
                            }
                        }
                    }
                }
            }
    )
}

private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float = start + (stop - start) * fraction

private data class GalaxyCtaStarSpec(
    val xFrac: Float,
    val yFrac: Float,
    val radiusDp: Float,
    val phase: Float,
    val baseAlpha: Float,
    val crossGlint: Boolean,
    val tintKind: Int
)

private val GALAXY_CTA_STARS = arrayOf(
    GalaxyCtaStarSpec(0.06f, 0.24f, 1.05f, 0.3f, 0.78f, false, 1),
    GalaxyCtaStarSpec(0.11f, 0.72f, 0.85f, 1.7f, 0.62f, false, 0),
    GalaxyCtaStarSpec(0.17f, 0.38f, 1.30f, 2.5f, 0.88f, true, 1),
    GalaxyCtaStarSpec(0.24f, 0.82f, 0.80f, 4.1f, 0.56f, false, 2),
    GalaxyCtaStarSpec(0.31f, 0.18f, 0.90f, 0.9f, 0.64f, false, 0),
    GalaxyCtaStarSpec(0.38f, 0.66f, 0.75f, 3.2f, 0.52f, false, 1),
    GalaxyCtaStarSpec(0.45f, 0.28f, 0.95f, 5.0f, 0.66f, false, 2),
    GalaxyCtaStarSpec(0.52f, 0.79f, 1.05f, 1.3f, 0.70f, false, 0),
    GalaxyCtaStarSpec(0.58f, 0.19f, 0.85f, 3.9f, 0.60f, false, 1),
    GalaxyCtaStarSpec(0.64f, 0.54f, 0.75f, 2.1f, 0.52f, false, 2),
    GalaxyCtaStarSpec(0.71f, 0.22f, 1.35f, 4.6f, 0.90f, true, 0),
    GalaxyCtaStarSpec(0.76f, 0.76f, 0.90f, 0.6f, 0.64f, false, 1),
    GalaxyCtaStarSpec(0.83f, 0.34f, 1.00f, 2.8f, 0.72f, false, 2),
    GalaxyCtaStarSpec(0.89f, 0.68f, 1.15f, 5.4f, 0.78f, false, 1),
    GalaxyCtaStarSpec(0.94f, 0.22f, 0.85f, 1.1f, 0.64f, false, 0),
    GalaxyCtaStarSpec(0.95f, 0.81f, 0.80f, 3.6f, 0.58f, false, 2)
)

/**
 * Deep-space telescope viewport surface for Galaxy theme workout CTAs: renders pitch-black
 * void, cosmic-blue & electric-cyan nebula veil, dark dust silhouette, orbital arcs, and starfield.
 */
@Composable
fun GalaxySpaceButtonAtmosphere(
    active: Boolean,
    calmCompleted: Boolean = false,
    suppressGlow: Boolean = false,
    modifier: Modifier = Modifier
) {
    val staticPhase = remember { mutableFloatStateOf(0.28f) }
    val pulseState: State<Float> = if (active) {
        val inf = rememberInfiniteTransition(label = "galaxyCtaSpace")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "galaxyCtaTwinkle"
        )
    } else {
        staticPhase
    }

    Spacer(
        modifier = modifier.drawWithCache {
            val w = size.width.coerceAtLeast(160f)
            val h = size.height.coerceAtLeast(48f)
            val baseBrush = if (calmCompleted) {
                Brush.linearGradient(
                    0.0f to Color(0xFF02040C),
                    0.52f to Color(0xFF06132E),
                    1.0f to Color(0xFF030816),
                    start = Offset.Zero,
                    end = Offset(w, h)
                )
            } else {
                Brush.linearGradient(
                    0.0f to Color(0xFF01030A),
                    0.46f to Color(0xFF081A45),
                    0.82f to Color(0xFF072957),
                    1.0f to Color(0xFF020512),
                    start = Offset.Zero,
                    end = Offset(w, h)
                )
            }
            val nebulaCobalt = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to Color(if (calmCompleted) 0x361D4ED8 else 0x6A1D4ED8),
                    0.52f to Color(if (calmCompleted) 0x18091B47 else 0x34091B47),
                    1.0f to Color.Transparent
                ),
                center = Offset(w * 0.18f, h * 0.34f),
                radius = (w * 0.54f).coerceAtLeast(120f)
            )
            val nebulaCyan = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to Color(if (calmCompleted) 0x2622D3EE else 0x5E22D3EE),
                    0.48f to Color(if (calmCompleted) 0x100284C7 else 0x2E0284C7),
                    1.0f to Color.Transparent
                ),
                center = Offset(w * 0.82f, h * 0.68f),
                radius = (w * 0.52f).coerceAtLeast(110f)
            )
            val ionizedCore = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to Color(if (calmCompleted) 0x1A67E8F9 else 0x3AE0F9FF),
                    0.40f to Color(if (calmCompleted) 0x1206B6D4 else 0x2A06B6D4),
                    1.0f to Color.Transparent
                ),
                center = Offset(w * 0.56f, h * 0.36f),
                radius = (w * 0.36f).coerceAtLeast(90f)
            )
            val dustSilhouette = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.68f)
                cubicTo(w * 0.14f, h * 0.62f, w * 0.24f, h * 0.80f, w * 0.36f, h * 0.72f)
                cubicTo(w * 0.45f, h * 0.65f, w * 0.54f, h * 0.86f, w * 0.66f, h * 0.84f)
                lineTo(w * 0.66f, h)
                close()
            }
            val topRimHighlight = Brush.verticalGradient(
                0.0f to Color(if (calmCompleted) 0x2438BDF8 else 0x4867E8F9),
                0.35f to Color.Transparent
            )
            val orbitStrokePx = 1.25.dp.toPx()
            val glintStrokePx = 0.9.dp.toPx()
            val orbitPrimaryBrush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(if (calmCompleted) 0x4822D3EE else 0xA822D3EE),
                    Color(if (calmCompleted) 0x4C60A5FA else 0x9C38BDF8),
                    Color.Transparent
                )
            )
            val orbitSecondaryBrush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(if (calmCompleted) 0x2E38BDF8 else 0x6A67E8F9),
                    Color(if (calmCompleted) 0x3460A5FA else 0x761D4ED8),
                    Color.Transparent
                )
            )
            val starWhite = Color(0xFFF8FAFF)
            val starCyan = Color(0xFF67E8F9)
            val starBlue = Color(0xFF93C5FD)
            val meteorStart = Offset(w * 0.91f, h * 0.18f)
            val meteorEnd = Offset(w * 0.74f, h * 0.42f)
            val meteorBrush = Brush.linearGradient(
                colors = listOf(Color.Transparent, Color(0xB422D3EE), Color(0xFFF8FAFF)),
                start = meteorStart,
                end = meteorEnd
            )

            onDrawBehind {
                val p = pulseState.value
                val phaseRad = p * 2f * PI.toFloat()
                val drift = sin(phaseRad.toDouble()).toFloat()

                drawRect(baseBrush)
                if (!suppressGlow) {
                    drawRect(nebulaCobalt, alpha = 0.85f + 0.15f * drift)
                    drawRect(nebulaCyan, alpha = 0.85f - 0.15f * drift)
                    drawRect(ionizedCore)
                }
                drawPath(path = dustSilhouette, color = Color(0xAE010207))
                drawRect(topRimHighlight)

                // Sweeping elliptical orbital rings across the button interior
                withTransform({
                    translate(w * 0.54f, h * 0.56f)
                    rotate(degrees = -9f, pivot = Offset.Zero)
                }) {
                    drawOval(
                        brush = orbitPrimaryBrush,
                        topLeft = Offset(-w * 0.58f, -h * 0.38f),
                        size = Size(w * 1.16f, h * 0.76f),
                        style = Stroke(width = orbitStrokePx, cap = StrokeCap.Round)
                    )
                }
                withTransform({
                    translate(w * 0.42f, h * 0.44f)
                    rotate(degrees = 7f, pivot = Offset.Zero)
                }) {
                    drawOval(
                        brush = orbitSecondaryBrush,
                        topLeft = Offset(-w * 0.62f, -h * 0.48f),
                        size = Size(w * 1.24f, h * 0.96f),
                        style = Stroke(width = orbitStrokePx * 0.85f, cap = StrokeCap.Round)
                    )
                }

                // Micro-node along upper-right orbital arc when active
                if (!calmCompleted) {
                    val nodeX = w * 0.79f + drift * 2.5.dp.toPx()
                    val nodeY = h * 0.25f - drift * 1.2.dp.toPx()
                    if (!suppressGlow) {
                        drawCircle(Color(0x4C22D3EE), radius = 4.8.dp.toPx(), center = Offset(nodeX, nodeY))
                    }
                    drawCircle(Color(0xFFE0F9FF), radius = 1.9.dp.toPx(), center = Offset(nodeX, nodeY))
                }

                // Twinkling starfield pinned inside button
                val dimAlphaScale = if (calmCompleted) 0.58f else 1f
                for (star in GALAXY_CTA_STARS) {
                    val sx = w * star.xFrac
                    val sy = h * star.yFrac
                    val wave = 0.5f + 0.5f * sin((phaseRad + star.phase).toDouble()).toFloat()
                    val alpha = (star.baseAlpha * (0.42f + 0.58f * wave) * dimAlphaScale).coerceIn(0.14f, 0.96f)
                    val color = when (star.tintKind) {
                        1 -> starCyan
                        2 -> starBlue
                        else -> starWhite
                    }.copy(alpha = alpha)
                    val rPx = star.radiusDp.dp.toPx()
                    drawCircle(color = color, radius = rPx, center = Offset(sx, sy))
                    if (star.crossGlint && !calmCompleted && wave > 0.35f) {
                        val glen = rPx * (2.2f + wave * 1.1f)
                        val gcol = color.copy(alpha = (alpha * 0.82f).coerceAtMost(0.90f))
                        drawLine(gcol, Offset(sx - glen, sy), Offset(sx + glen, sy), glintStrokePx, StrokeCap.Round)
                        drawLine(gcol, Offset(sx, sy - glen), Offset(sx, sy + glen), glintStrokePx, StrokeCap.Round)
                    }
                }

                // Subtle shooting star streak in active state
                if (!calmCompleted) {
                    drawLine(
                        brush = meteorBrush,
                        start = meteorStart,
                        end = meteorEnd,
                        strokeWidth = 1.25.dp.toPx(),
                        cap = StrokeCap.Round,
                        alpha = 0.74f + 0.22f * drift
                    )
                    drawCircle(
                        color = starWhite.copy(alpha = 0.90f),
                        radius = 1.4.dp.toPx(),
                        center = meteorEnd
                    )
                }
            }
        }
    )
}

@Composable
fun IronPulseTopBar(
    activeTab: AppTab,
    onLogoClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onTestAlarm: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val theme = tokens.uiTheme
    val isAero = theme == UiTheme.FRUTIGER_AERO
    val isStudioSlate = theme == UiTheme.STUDIO_SLATE
    val isStealth = theme == UiTheme.AMOLED_STEALTH

    val iconShape = remember(theme) {
        when (theme) {
            UiTheme.MATERIAL_YOU -> RoundedCornerShape(999.dp)
            UiTheme.STUDIO_SLATE -> RoundedCornerShape(10.dp)
            UiTheme.AMOLED_STEALTH -> RoundedCornerShape(8.dp)
            UiTheme.FRUTIGER_AERO -> CircleShape
            UiTheme.GTA_VI -> RoundedCornerShape(12.dp)
            UiTheme.CHRISTMAS_PINE -> RoundedCornerShape(14.dp)
            UiTheme.GALAXY -> RoundedCornerShape(13.dp)
        }
    }
    val headerBorder = tokens.dividerColor

    val settingsActive = activeTab == AppTab.SETTINGS

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("os_top_bar_${theme.wireValue}")
            .ironGlassBar(tokens = tokens, bottomHairlineColor = headerBorder)
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxWidth()
                .height(58.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                ThemeBrandLockup(
                    theme = theme,
                    accentColor = tokens.accentColor,
                    emblemSize = 27.dp,
                    fontSize = 18.5.sp,
                    onClick = onLogoClick,
                    activeTab = activeTab,
                    iconStyleOverride = tokens.appIconStyle
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TopBarIconButton(
                    icon = IronPulseIcon.SETTINGS,
                    contentDescription = lang.t("Buka pengaturan", "Open settings"),
                    active = settingsActive,
                    shape = iconShape,
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("topbar_settings_button")
                )

                val ctaShape = tokens.buttonShape
                val ctaContentTint = if (isStealth) tokens.accentColor else tokens.onAccentColor
                val ctaContainerColor = if (isStealth) tokens.accentColor.copy(alpha = 0.16f) else tokens.accentColor
                val ctaBorder = BorderStroke(
                    1.dp,
                    when {
                        isStealth -> tokens.accentColor.copy(alpha = 0.48f)
                        isStudioSlate -> tokens.accentColor.copy(alpha = 0.30f)
                        else -> Color.White.copy(alpha = 0.28f)
                    }
                )
                IronPulseTonalSurface(
                    onClick = onTestAlarm,
                    shape = ctaShape,
                    baseColor = ctaContainerColor,
                    isAccent = !isStealth,
                    border = ctaBorder,
                    contentColor = ctaContentTint,
                    pressedScale = 0.95f,
                    modifier = Modifier.testTag("topbar_test_alarm_button"),
                    visualModifier = Modifier.height(38.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        ThemedIcon(
                            icon = IronPulseIcon.ALARM,
                            contentDescription = null,
                            tint = ctaContentTint,
                            size = 14.dp
                        )
                        Text(
                            text = lang.t("Tes Alarm", "Test Alarm"),
                            fontSize = 11.5.sp,
                            fontFamily = tokens.fontPack.displayFont,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = if (isStealth) 0.25.sp else 0.1.sp,
                            color = ctaContentTint,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopBarIconButton(
    icon: IronPulseIcon,
    contentDescription: String,
    active: Boolean,
    shape: androidx.compose.ui.graphics.Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val isMaterialYou = tokens.uiTheme == UiTheme.MATERIAL_YOU
    val isStudioSlate = tokens.uiTheme == UiTheme.STUDIO_SLATE
    val isAero = tokens.uiTheme == UiTheme.FRUTIGER_AERO
    val isAeroNight = tokens.isAeroNight
    val isStealth = tokens.uiTheme == UiTheme.AMOLED_STEALTH
    val isGtaVi = tokens.uiTheme == UiTheme.GTA_VI
    val isChristmas = tokens.uiTheme == UiTheme.CHRISTMAS_PINE
    val isGalaxy = tokens.uiTheme == UiTheme.GALAXY
    val animSpec = tween<Color>(durationMillis = if (tokens.performance.noAnimations) 0 else 180)
    val rawContainerColor = when {
        active && isMaterialYou -> tokens.palette.secondaryContainer
        active && isStudioSlate -> tokens.palette.primaryContainer
        active && isAero -> if (isAeroNight) Color(0xFF0099E5) else Color(0xFF0084CE)
        active && isStealth -> tokens.accentColor.copy(alpha = 0.18f)
        active && isGtaVi -> Color(0x3AFF5E97)
        active && isChristmas -> Color(0x32F4C452)
        active && isGalaxy -> Color(0x3622D3EE)
        active -> tokens.accentColor.copy(alpha = 0.22f)
        isAero -> if (isAeroNight) Color(0xFF1D3964) else Color(0xFFFFFFFF)
        isStudioSlate -> if (tokens.isLightTheme) Color(0xFFFFFFFF) else Color(0xFF18191C)
        isStealth -> Color(0xFF141B26)
        isGtaVi -> Color(0xFF281845)
        isChristmas -> Color(0xFF113022)
        isGalaxy -> Color(0xFF151B42)
        isMaterialYou -> tokens.palette.surfaceContainerHigh
        else -> tokens.controlBg
    }
    val rawTint = when {
        active && isMaterialYou -> tokens.palette.onSecondaryContainer
        active && isStudioSlate -> tokens.palette.onPrimaryContainer
        active && isAero -> Color.White
        active && isGtaVi -> Color(0xFFFF8CB6)
        active && isChristmas -> Color(0xFFFAD77B)
        active && isGalaxy -> Color(0xFF67E8F9)
        active -> tokens.accentColor
        isStudioSlate -> if (tokens.isLightTheme) Color(0xFF374151) else Color(0xFFE5E7EB)
        isAero -> if (isAeroNight) Color(0xFFE0F2FE) else Color(0xFF073B66)
        isGtaVi -> Color(0xFFEBD9F6)
        isChristmas -> Color(0xFFE6F4EC)
        isGalaxy -> Color(0xFFE0E7FF)
        else -> tokens.palette.onSurfaceVariant
    }
    val containerColor by animateColorAsState(rawContainerColor, animSpec, label = "topBarIconBg")
    val tint by animateColorAsState(rawTint, animSpec, label = "topBarIconTint")

    val buttonBorder = BorderStroke(
        1.dp,
        if (isStudioSlate) {
            if (active) tokens.accentColor.copy(alpha = 0.45f) else tokens.subtleBorderColor
        } else if (active) {
            tokens.accentColor.copy(alpha = 0.48f)
        } else {
            tokens.subtleBorderColor.copy(alpha = 0.55f)
        }
    )
    IronPulseTonalSurface(
        onClick = onClick,
        shape = shape,
        baseColor = containerColor,
        isAccent = active && isAero,
        border = buttonBorder,
        modifier = modifier,
        visualModifier = Modifier.size(38.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            ThemedIcon(
                icon = icon,
                contentDescription = contentDescription,
                tint = tint,
                size = 18.dp,
                filledBadge = false
            )
        }
    }
}

@Composable
fun IronPulseBottomNav(
    activeTab: AppTab,
    restTimerFlow: StateFlow<RestTimerDisplayState>,
    onSelectTab: (AppTab) -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val theme = tokens.uiTheme
    val isMaterialYou = theme == UiTheme.MATERIAL_YOU
    val isStudioSlate = theme == UiTheme.STUDIO_SLATE
    val isStealth = theme == UiTheme.AMOLED_STEALTH
    val isAero = theme == UiTheme.FRUTIGER_AERO
    val isGtaVi = theme == UiTheme.GTA_VI
    val isChristmas = theme == UiTheme.CHRISTMAS_PINE
    val isGalaxy = theme == UiTheme.GALAXY

    val items = remember(lang) {
        listOf(
            Triple(AppTab.TODAY, lang.t("Hari Ini", "Today"), IronPulseIcon.TODAY),
            Triple(AppTab.SCHEDULE, lang.t("Jadwal", "Schedule"), IronPulseIcon.SCHEDULE),
            Triple(AppTab.HISTORY, lang.t("Riwayat", "History"), IronPulseIcon.HISTORY),
            Triple(AppTab.STATS, lang.t("Statistik", "Stats"), IronPulseIcon.STATS),
            Triple(AppTab.EXERCISES, lang.t("Gerakan", "Exercises"), IronPulseIcon.EXERCISES)
        )
    }

    val activeIdx = when (activeTab) {
        AppTab.TODAY, AppTab.WORKOUT -> 0
        AppTab.SCHEDULE -> 1
        AppTab.HISTORY -> 2
        AppTab.STATS -> 3
        AppTab.EXERCISES -> 4
        AppTab.SETTINGS -> -1
    }

    val topBorder = tokens.dividerColor

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("os_bottom_nav_${theme.wireValue}")
            .ironGlassBar(tokens, topHairlineColor = topBorder)
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .height(66.dp)
                .padding(horizontal = 4.dp)
        ) {
            val slotWidth = maxWidth / items.size
            val slotWidthPx = with(LocalDensity.current) { slotWidth.toPx() }

            val motionSpec = LocalThemeMotionSpec.current
            if (activeIdx >= 0) {
                val indicatorTransition = updateTransition(
                    targetState = activeIdx,
                    label = "navIndicatorTransition"
                )
                val indicatorIndexState = indicatorTransition.animateFloat(
                    transitionSpec = {
                        if (tokens.performance.noAnimations) {
                            snap()
                        } else {
                            motionSpec.navIndicatorSpring
                        }
                    },
                    label = "navIndicatorIndex"
                ) { idxState ->
                    idxState.toFloat()
                }

                // Selection energy pulse triggered when switching tabs
                var prevAnimatedIdx by remember { mutableIntStateOf(activeIdx) }
                val selectionPulse = remember { Animatable(0f) }
                LaunchedEffect(activeIdx, tokens.performance.noAnimations) {
                    if (tokens.performance.noAnimations) {
                        prevAnimatedIdx = activeIdx
                        selectionPulse.snapTo(0f)
                    } else if (prevAnimatedIdx != activeIdx) {
                        prevAnimatedIdx = activeIdx
                        selectionPulse.snapTo(0.01f)
                        selectionPulse.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
                        )
                        selectionPulse.snapTo(0f)
                    }
                }

                val showNavGlow = !tokens.performance.noAmbientGlow && !isStudioSlate
                if (showNavGlow) {
                    val glowAccent = tokens.accentColor
                    val pulseGlowColor = if (isAero) Color(0xFF7DD3FC) else glowAccent
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val centerX = (indicatorIndexState.value + 0.5f) * slotWidthPx
                        val centerY = if (isStealth) size.height * 0.50f else 23.dp.toPx().coerceAtMost(size.height * 0.45f)
                        val maxSafeRy = minOf(centerY, size.height - centerY).coerceAtLeast(1f) * 0.94f
                        val haloRadiusY = minOf(size.height * 0.44f, maxSafeRy).coerceAtLeast(1f)
                        val maxSafeRx = minOf(centerX, size.width - centerX).coerceAtLeast(1f) * 0.96f
                        val scaleX = (minOf(haloRadiusY * 1.40f, maxSafeRx) / haloRadiusY).coerceIn(0.9f, 1.40f)
                        val pulseProgress = selectionPulse.value
                        val burstBoost = if (pulseProgress > 0f) (1f - pulseProgress) * 0.08f else 0f
                        val peakAlpha = (if (isStealth) 0.22f else 0.15f) + burstBoost
                        val glowCenter = Offset(centerX, centerY)
                        withTransform({
                            scale(scaleX = scaleX, scaleY = 1f, pivot = glowCenter)
                        }) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colorStops = arrayOf(
                                        0.0f to pulseGlowColor.copy(alpha = peakAlpha),
                                        0.55f to pulseGlowColor.copy(alpha = peakAlpha * 0.35f),
                                        1.0f to Color.Transparent
                                    ),
                                    center = glowCenter,
                                    radius = haloRadiusY
                                ),
                                radius = haloRadiusY,
                                center = glowCenter
                            )
                        }

                        // Expanding futuristic energy ripple ring inside safe unclipped canvas bounds
                        if (pulseProgress in 0.02f..0.96f && !tokens.performance.noAnimations) {
                            val ringMaxR = minOf(maxSafeRy * 0.92f, maxSafeRx * 0.85f).coerceAtLeast(4f)
                            val ringR = (haloRadiusY * 0.36f) + (ringMaxR - haloRadiusY * 0.36f).coerceAtLeast(1f) * pulseProgress
                            val ringAlpha = (1f - pulseProgress) * (if (isStealth) 0.42f else 0.34f)
                            drawCircle(
                                color = pulseGlowColor.copy(alpha = ringAlpha),
                                radius = ringR,
                                center = glowCenter,
                                style = Stroke(width = (1.6f - pulseProgress * 0.9f).coerceAtLeast(0.6f).dp.toPx())
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            translationX = indicatorIndexState.value * slotWidthPx
                            val travelDelta = abs(indicatorIndexState.value - activeIdx.toFloat()).coerceIn(0f, 1.4f)
                            val pulseStretch = if (selectionPulse.value in 0.02f..0.60f) {
                                val bell = 1f - abs(selectionPulse.value - 0.22f) / 0.38f
                                bell.coerceIn(0f, 1f) * 0.045f
                            } else 0f
                            val stretchX = if (tokens.performance.noAnimations) 1f else 1f + travelDelta * 0.09f + pulseStretch
                            scaleX = stretchX
                            scaleY = if (tokens.performance.noAnimations) 1f else (1f - (stretchX - 1f) * 0.25f)
                        }
                        .width(slotWidth)
                        .fillMaxHeight()
                        .padding(horizontal = 2.dp),
                    contentAlignment = if (isStealth) Alignment.Center else Alignment.TopCenter
                ) {
                    val pulseProgress = selectionPulse.value
                    val burstFlash = if (pulseProgress in 0.01f..0.95f && !tokens.performance.noAnimations) {
                        (1f - pulseProgress)
                    } else 0f

                    when {
                        isAero -> {
                            val bubbleShape = remember { RoundedCornerShape(999.dp) }
                            val bubbleBorder = remember(tokens.isAeroNight) {
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = if (tokens.isAeroNight) 0.62f else 0.88f),
                                        Color(0xFF7DD3FC).copy(alpha = 0.42f)
                                    )
                                )
                            }
                            val aeroShimmer = remember {
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, Color.White, Color.Transparent)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .padding(top = 7.dp)
                                    .width(56.dp)
                                    .height(32.dp)
                                    .clip(bubbleShape)
                                    .ironTonalControl(
                                        tokens = tokens,
                                        shape = bubbleShape,
                                        baseColor = tokens.accentColor,
                                        isAccent = true
                                    )
                                    .drawWithCache {
                                        val topDome = Brush.verticalGradient(
                                            0.0f to Color.White.copy(alpha = if (tokens.isAeroNight) 0.40f else 0.62f),
                                            0.48f to Color.White.copy(alpha = if (tokens.isAeroNight) 0.10f else 0.20f),
                                            0.52f to Color.Transparent
                                        )
                                        val bottomRefraction = Brush.verticalGradient(
                                            0.55f to Color.Transparent,
                                            1.0f to Color(0xFF7DD3FC).copy(alpha = if (tokens.isAeroNight) 0.32f else 0.44f)
                                        )
                                        onDrawBehind {
                                            drawRect(topDome)
                                            drawRect(bottomRefraction)
                                        }
                                    }
                                    .border(width = 1.dp, brush = bubbleBorder, shape = bubbleShape)
                            ) {
                                if (burstFlash > 0.02f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .graphicsLayer {
                                                translationX = (pulseProgress * 2f - 1f) * size.width * 0.85f
                                                alpha = burstFlash * 0.65f
                                            }
                                            .background(aeroShimmer)
                                    )
                                }
                            }
                        }
                        isStealth -> {
                            val hudShape = remember { RoundedCornerShape(12.dp) }
                            val hudFill = remember(tokens.accentColor, burstFlash) {
                                Brush.verticalGradient(
                                    listOf(
                                        tokens.accentColor.copy(alpha = 0.22f + burstFlash * 0.12f),
                                        tokens.accentColor.copy(alpha = 0.08f),
                                        tokens.accentColor.copy(alpha = 0.04f)
                                    )
                                )
                            }
                            val hudBorder = remember(tokens.accentColor) {
                                Brush.verticalGradient(
                                    listOf(
                                        tokens.accentColor.copy(alpha = 0.68f),
                                        tokens.accentColor.copy(alpha = 0.24f),
                                        tokens.accentColor.copy(alpha = 0.14f)
                                    )
                                )
                            }
                            val emitterBrush = remember(tokens.accentColor) {
                                Brush.horizontalGradient(
                                    listOf(
                                        tokens.accentColor.copy(alpha = 0.35f),
                                        Color.White.copy(alpha = 0.92f),
                                        tokens.accentColor.copy(alpha = 0.35f)
                                    )
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(vertical = 5.dp, horizontal = 3.dp)
                                    .clip(hudShape)
                                    .background(hudFill)
                                    .border(1.dp, hudBorder, hudShape)
                            ) {
                                // HUD corner brackets & top neon emitter sweep
                                val accent = tokens.accentColor
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val bracketLen = 5.dp.toPx()
                                    val inset = 3.5.dp.toPx()
                                    val tickAlpha = 0.55f + burstFlash * 0.35f
                                    val strokePx = 1.2.dp.toPx()
                                    drawLine(
                                        color = accent.copy(alpha = tickAlpha),
                                        start = Offset(inset, inset + bracketLen),
                                        end = Offset(inset, inset),
                                        strokeWidth = strokePx,
                                        cap = StrokeCap.Round
                                    )
                                    drawLine(
                                        color = accent.copy(alpha = tickAlpha),
                                        start = Offset(inset, inset),
                                        end = Offset(inset + bracketLen, inset),
                                        strokeWidth = strokePx,
                                        cap = StrokeCap.Round
                                    )
                                    drawLine(
                                        color = accent.copy(alpha = tickAlpha),
                                        start = Offset(size.width - inset - bracketLen, inset),
                                        end = Offset(size.width - inset, inset),
                                        strokeWidth = strokePx,
                                        cap = StrokeCap.Round
                                    )
                                    drawLine(
                                        color = accent.copy(alpha = tickAlpha),
                                        start = Offset(size.width - inset, inset),
                                        end = Offset(size.width - inset, inset + bracketLen),
                                        strokeWidth = strokePx,
                                        cap = StrokeCap.Round
                                    )
                                    val barW = size.width * 0.34f
                                    drawLine(
                                        brush = Brush.horizontalGradient(
                                            listOf(
                                                Color.Transparent,
                                                accent.copy(alpha = 0.45f + burstFlash * 0.30f),
                                                Color.Transparent
                                            ),
                                            startX = (size.width - barW) * 0.5f,
                                            endX = (size.width + barW) * 0.5f
                                        ),
                                        start = Offset((size.width - barW) * 0.5f, size.height - 2.dp.toPx()),
                                        end = Offset((size.width + barW) * 0.5f, size.height - 2.dp.toPx()),
                                        strokeWidth = 1.2.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                    if (burstFlash > 0.02f) {
                                        val sweepX = size.width * pulseProgress
                                        drawRoundRect(
                                            brush = Brush.horizontalGradient(
                                                listOf(
                                                    Color.Transparent,
                                                    accent.copy(alpha = 0.32f * burstFlash),
                                                    Color.White.copy(alpha = 0.28f * burstFlash),
                                                    Color.Transparent
                                                ),
                                                startX = sweepX - 18.dp.toPx(),
                                                endX = sweepX + 18.dp.toPx()
                                            ),
                                            topLeft = Offset.Zero,
                                            size = size,
                                            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                                        )
                                    }
                                }
                                // Top cyber neon emitter bar
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .width(26.dp)
                                        .height(2.5.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(emitterBrush)
                                )
                            }
                        }
                        isStudioSlate -> {
                            val slatePillShape = remember { RoundedCornerShape(10.dp) }
                            val slateFill = lerp(
                                tokens.palette.primaryContainer,
                                tokens.accentColor,
                                if (tokens.isLightTheme) 0.04f else 0.08f
                            )
                            val slateBorder = tokens.accentColor.copy(
                                alpha = if (tokens.isLightTheme) 0.28f else 0.34f
                            )
                            Box(
                                modifier = Modifier
                                    .padding(top = 7.dp)
                                    .width(56.dp)
                                    .height(32.dp)
                                    .clip(slatePillShape)
                                    .background(slateFill)
                                    .border(width = 1.dp, color = slateBorder, shape = slatePillShape)
                            )
                        }
                        isMaterialYou -> {
                            val pillShape = remember { RoundedCornerShape(999.dp) }
                            val pillFill = lerp(
                                tokens.palette.secondaryContainer,
                                tokens.accentColor,
                                0.14f + burstFlash * 0.10f
                            )
                            val m3Border = remember(tokens.accentColor) {
                                Brush.verticalGradient(
                                    listOf(
                                        tokens.accentColor.copy(alpha = 0.44f),
                                        tokens.accentColor.copy(alpha = 0.12f)
                                    )
                                )
                            }
                            val m3Shimmer = remember {
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, Color.White, Color.Transparent)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .padding(top = 7.dp)
                                    .width(58.dp)
                                    .height(32.dp)
                                    .clip(pillShape)
                                    .background(pillFill)
                                    .drawWithCache {
                                        val topSheen = Brush.verticalGradient(
                                            0.0f to Color.White.copy(alpha = 0.22f),
                                            0.50f to Color.Transparent
                                        )
                                        onDrawBehind {
                                            drawRect(topSheen)
                                        }
                                    }
                                    .border(width = 1.dp, brush = m3Border, shape = pillShape)
                            ) {
                                if (burstFlash > 0.02f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .graphicsLayer {
                                                translationX = (pulseProgress * 2f - 1f) * size.width * 0.80f
                                                alpha = burstFlash * 0.40f
                                            }
                                            .background(m3Shimmer)
                                    )
                                }
                            }
                        }
                        isGtaVi -> {
                            val viceShape = remember { RoundedCornerShape(14.dp) }
                            val viceFill = remember(burstFlash) {
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFFFF5E97).copy(alpha = 0.26f + burstFlash * 0.14f),
                                        Color(0xFFFFB067).copy(alpha = 0.18f),
                                        Color(0xFF22D3EE).copy(alpha = 0.24f + burstFlash * 0.12f)
                                    )
                                )
                            }
                            val viceBorder = remember {
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFFFF5E97).copy(alpha = 0.78f),
                                        Color(0xFFFFB067).copy(alpha = 0.62f),
                                        Color(0xFF22D3EE).copy(alpha = 0.78f)
                                    )
                                )
                            }
                            val topBarBrush = remember {
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFFF5E97), Color(0xFFFFB067), Color(0xFF22D3EE))
                                )
                            }
                            val shimmerBrush = remember {
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, Color(0xFF22D3EE), Color.Transparent)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .width(60.dp)
                                    .height(34.dp)
                                    .clip(viceShape)
                                    .background(viceFill)
                                    .border(1.0.dp, viceBorder, viceShape)
                            ) {
                                // Top pastel dusk bar
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = 1.dp)
                                        .width(30.dp)
                                        .height(2.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(topBarBrush)
                                )
                                if (burstFlash > 0.02f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .graphicsLayer {
                                                translationX = (pulseProgress * 2f - 1f) * size.width * 0.85f
                                                alpha = burstFlash * 0.44f
                                            }
                                            .background(shimmerBrush)
                                    )
                                }
                            }
                        }
                        isChristmas -> {
                            val pineShape = remember { RoundedCornerShape(16.dp) }
                            val pineFill = remember(burstFlash) {
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFFF4C452).copy(alpha = 0.22f + burstFlash * 0.12f),
                                        Color(0xFF174531).copy(alpha = 0.55f),
                                        Color(0xFFE05A66).copy(alpha = 0.18f + burstFlash * 0.10f)
                                    )
                                )
                            }
                            val pineBorder = remember {
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFFF4C452).copy(alpha = 0.72f),
                                        Color(0xFFD7F3EC).copy(alpha = 0.44f),
                                        Color(0xFFE05A66).copy(alpha = 0.60f)
                                    )
                                )
                            }
                            val garlandBrush = remember {
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFF4C452), Color(0xFFFFF4D2), Color(0xFFE05A66))
                                )
                            }
                            val shimmerBrush = remember {
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, Color(0xFFFAD77B), Color.Transparent)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .width(60.dp)
                                    .height(34.dp)
                                    .clip(pineShape)
                                    .background(pineFill)
                                    .border(1.0.dp, pineBorder, pineShape)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = 1.dp)
                                        .width(30.dp)
                                        .height(2.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(garlandBrush)
                                )
                                if (burstFlash > 0.02f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .graphicsLayer {
                                                translationX = (pulseProgress * 2f - 1f) * size.width * 0.85f
                                                alpha = burstFlash * 0.42f
                                            }
                                            .background(shimmerBrush)
                                    )
                                }
                            }
                        }
                        isGalaxy -> {
                            val cosmosShape = remember { RoundedCornerShape(15.dp) }
                            val cosmosFill = remember(burstFlash) {
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF22D3EE).copy(alpha = 0.24f + burstFlash * 0.14f),
                                        Color(0xFF8B5CF6).copy(alpha = 0.28f + burstFlash * 0.12f),
                                        Color(0xFFE879F9).copy(alpha = 0.18f + burstFlash * 0.10f)
                                    )
                                )
                            }
                            val cosmosBorder = remember {
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF22D3EE).copy(alpha = 0.76f),
                                        Color(0xFFA78BFA).copy(alpha = 0.68f),
                                        Color(0xFFE879F9).copy(alpha = 0.60f)
                                    )
                                )
                            }
                            val auroraBarBrush = remember {
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF22D3EE), Color(0xFFA78BFA), Color(0xFFE879F9))
                                )
                            }
                            val shimmerBrush = remember {
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, Color(0xFF67E8F9), Color.Transparent)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .width(60.dp)
                                    .height(34.dp)
                                    .clip(cosmosShape)
                                    .background(cosmosFill)
                                    .border(1.0.dp, cosmosBorder, cosmosShape)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = 1.dp)
                                        .width(30.dp)
                                        .height(2.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(auroraBarBrush)
                                )
                                if (burstFlash > 0.02f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .graphicsLayer {
                                                translationX = (pulseProgress * 2f - 1f) * size.width * 0.85f
                                                alpha = burstFlash * 0.44f
                                            }
                                            .background(shimmerBrush)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.Top
            ) {
                items.forEachIndexed { idx, (tab, label, icon) ->
                    val isActive = idx == activeIdx

                    val itemContentColor by animateColorAsState(
                        targetValue = when {
                            isActive && isMaterialYou -> tokens.palette.onSurface
                            isActive && isStudioSlate -> tokens.accentTextColor
                            isActive && isAero -> if (tokens.isAeroNight) Color(0xFF7DD3FC) else Color(0xFF004B80)
                            isActive && isGtaVi -> Color(0xFFF3B5C8)
                            isActive && isChristmas -> Color(0xFFFAD77B)
                            isActive && isGalaxy -> Color(0xFF67E8F9)
                            isActive -> tokens.accentColor
                            isAero -> if (tokens.isAeroNight) Color(0xFFB4D3EB) else Color(0xFF1E496E)
                            else -> tokens.mutedTextColor
                        },
                        animationSpec = tween(if (tokens.performance.noAnimations) 0 else 180),
                        label = "navTint"
                    )
                    val iconActiveTransition = updateTransition(
                        targetState = isActive,
                        label = "navIconTransition_${tab.name}"
                    )
                    val iconScaleState = iconActiveTransition.animateFloat(
                        transitionSpec = {
                            if (tokens.performance.noAnimations) snap() else motionSpec.navIconSpring
                        },
                        label = "navIconScale"
                    ) { active ->
                        if (active && !tokens.performance.noAnimations) motionSpec.navActiveScale else 1f
                    }
                    val iconLiftState = iconActiveTransition.animateFloat(
                        transitionSpec = {
                            if (tokens.performance.noAnimations) snap() else motionSpec.navIconSpring
                        },
                        label = "navIconLift"
                    ) { active ->
                        if (active && !tokens.performance.noAnimations) 1f else 0f
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .tactilePress(pressedScale = 0.94f, disabledByPerf = tokens.performance.noAnimations)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelectTab(tab) },
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier.padding(top = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(52.dp)
                                    .height(30.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                ThemedIcon(
                                    icon = icon,
                                    contentDescription = label,
                                    tint = when {
                                        isActive && isMaterialYou -> tokens.palette.onSecondaryContainer
                                        isActive && isStudioSlate -> tokens.palette.onPrimaryContainer
                                        isActive && isAero -> Color.White
                                        else -> itemContentColor
                                    },
                                    size = 20.dp,
                                    filledBadge = false,
                                    modifier = Modifier.graphicsLayer {
                                        val s = iconScaleState.value
                                        scaleX = s
                                        scaleY = s
                                        translationY = -iconLiftState.value * 2.2.dp.toPx()
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier.graphicsLayer {
                                    translationY = -iconLiftState.value * 0.6.dp.toPx()
                                }
                            ) {
                                if (tab == AppTab.TODAY && activeTab != AppTab.WORKOUT) {
                                    BottomNavTodayLabel(
                                        defaultLabel = label,
                                        isActive = isActive,
                                        defaultColor = itemContentColor,
                                        accentColor = tokens.accentTextColor,
                                        restTimerFlow = restTimerFlow
                                    )
                                } else {
                                    Text(
                                        text = if (isStealth) label.uppercase() else label,
                                        fontSize = if (isStealth) 9.sp else 10.5.sp,
                                        fontFamily = tokens.fontPack.displayFont,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                        letterSpacing = if (isStealth) 0.2.sp else 0.sp,
                                        color = itemContentColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomNavTodayLabel(
    defaultLabel: String,
    isActive: Boolean,
    defaultColor: Color,
    accentColor: Color,
    restTimerFlow: StateFlow<RestTimerDisplayState>
) {
    val tokens = LocalIronPulseTokens.current
    val isStealth = tokens.uiTheme == UiTheme.AMOLED_STEALTH
    val labelFlow = remember(restTimerFlow) {
        restTimerFlow
            .map { if (it.isActive) GymModelHelpers.formatRestDuration(it.remainingSeconds) else null }
            .distinctUntilChanged()
    }
    val compactRestText by labelFlow.collectAsStateWithLifecycle(initialValue = null)
    val showCompactRest = compactRestText != null
    val renderedText = compactRestText ?: if (isStealth) defaultLabel.uppercase() else defaultLabel
    Text(
        text = renderedText,
        fontSize = if (isStealth) 9.sp else 10.5.sp,
        fontFamily = if (showCompactRest) tokens.fontPack.monoFont else tokens.fontPack.displayFont,
        fontWeight = if (showCompactRest || isActive) FontWeight.Bold else FontWeight.Medium,
        letterSpacing = if (isStealth) 0.2.sp else 0.sp,
        color = if (showCompactRest) accentColor else defaultColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
fun PhaseLogoEmblem(
    timePhase: DayTimePhase,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp
) {
    val tokens = LocalIronPulseTokens.current
    ThemedPhaseLogoEmblem(
        timePhase = timePhase,
        theme = tokens.uiTheme,
        modifier = modifier,
        size = size
    )
}

/**
 * Isolated per-digit fluid clock that collects [clockSecondsFlow] directly so parent screens
 * do NOT recompose every second, matching JS FluidClockDisplay's per-digit vertical pop.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiveFluidClockSlot(
    clockSecondsFlow: StateFlow<Long>,
    clockFormat: ClockFormat,
    lang: AppLanguage,
    heroShowcase: Boolean = false,
    heroScale: Float = 1f,
    clockStyleOverride: ClockStyle? = null,
    clockAnimationOverride: ClockAnimation? = null
) {
    val tabActive = LocalTabActive.current
    val clockSeconds = if (tabActive) {
        clockSecondsFlow.collectAsStateWithLifecycle().value
    } else {
        remember(clockSecondsFlow) { clockSecondsFlow.value }
    }
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations
    val activeStyle = clockStyleOverride ?: tokens.clockStyle
    val activeAnimation = clockAnimationOverride ?: tokens.clockAnimation
    val clockFontFamily = remember(activeStyle) { resolveClockFontFamily(activeStyle) }

    val date = remember(clockSeconds) { Date(clockSeconds * 1000L) }
    val hhmm = remember(clockSeconds, clockFormat) {
        val sdf = if (clockFormat == ClockFormat.H12) {
            clock12Sdf.get() ?: SimpleDateFormat("h:mm", Locale.US)
        } else {
            clock24Sdf.get() ?: SimpleDateFormat("HH:mm", Locale.US)
        }
        sdf.format(date)
    }
    val ss = remember(clockSeconds) {
        (secSdf.get() ?: SimpleDateFormat("ss", Locale.US)).format(date)
    }
    val minuteBucket = clockSeconds / 60L
    val periodLabel = remember(minuteBucket, clockFormat, lang) {
        if (clockFormat == ClockFormat.H24) {
            ""
        } else {
            val cal = Calendar.getInstance().apply { timeInMillis = clockSeconds * 1000L }
            val h = cal.get(Calendar.HOUR_OF_DAY)
            if (lang == AppLanguage.ID) {
                when {
                    h < 5 -> "Dini hari"
                    h < 11 -> "Pagi"
                    h < 15 -> "Siang"
                    h < 19 -> "Sore"
                    else -> "Malam"
                }
            } else {
                if (h >= 12) "PM" else "AM"
            }
        }
    }

    val accentBright = tokens.phaseTokens.accentBright
    val clockMainColor = when (activeStyle) {
        ClockStyle.DIGITAL_LED, ClockStyle.DOT_MATRIX ->
            lerp(tokens.palette.onSurface, accentBright, if (tokens.isLightTheme) 0.22f else 0.28f)
        ClockStyle.CYBER_NEON, ClockStyle.OUTLINE_STENCIL ->
            lerp(tokens.palette.onSurface, accentBright, if (tokens.isLightTheme) 0.20f else 0.28f)
        else -> tokens.palette.onSurface
    }
    val ledUnlitColor = clockMainColor.copy(alpha = if (tokens.isLightTheme) 0.11f else 0.09f)
    val periodPillBg = remember(tokens.phaseTokens.accent) { tokens.phaseTokens.accent.copy(alpha = 0.16f) }
    val secondsBadgeBg = when (activeStyle) {
        ClockStyle.MODERN -> tokens.phaseTokens.accent.copy(alpha = if (tokens.isLightTheme) 0.14f else 0.16f)
        ClockStyle.DIGITAL_LED, ClockStyle.DOT_MATRIX ->
            tokens.wellBg.copy(alpha = if (tokens.isLightTheme) 0.90f else 0.94f)
        ClockStyle.FLIP_3D -> tokens.wellBg.copy(alpha = if (tokens.isLightTheme) 0.90f else 0.95f)
        ClockStyle.SERIF_EDITORIAL -> Color.Transparent
        ClockStyle.CYBER_NEON -> tokens.phaseTokens.accent.copy(alpha = if (tokens.performance.noAmbientGlow) 0.14f else 0.22f)
        ClockStyle.SPORTY_STACKED -> tokens.phaseTokens.accent.copy(alpha = 0.22f)
        ClockStyle.OUTLINE_STENCIL -> Color.Transparent
        ClockStyle.CHRONO_DUAL -> tokens.phaseTokens.accent.copy(alpha = if (tokens.isLightTheme) 0.14f else 0.18f)
    }
    val secondsBadgeBorder = when (activeStyle) {
        ClockStyle.MODERN -> BorderStroke(1.dp, accentBright.copy(alpha = 0.34f))
        ClockStyle.DIGITAL_LED, ClockStyle.DOT_MATRIX -> BorderStroke(1.dp, accentBright.copy(alpha = 0.36f))
        ClockStyle.FLIP_3D -> BorderStroke(1.dp, tokens.subtleBorderColor.copy(alpha = 0.72f))
        ClockStyle.SERIF_EDITORIAL -> null
        ClockStyle.CYBER_NEON -> BorderStroke(
            width = 1.2.dp,
            color = accentBright.copy(alpha = if (tokens.performance.noAmbientGlow) 0.35f else 0.72f)
        )
        ClockStyle.SPORTY_STACKED -> BorderStroke(1.dp, accentBright.copy(alpha = 0.48f))
        ClockStyle.OUTLINE_STENCIL -> BorderStroke(1.2.dp, accentBright.copy(alpha = 0.62f))
        ClockStyle.CHRONO_DUAL -> BorderStroke(1.dp, accentBright.copy(alpha = 0.36f))
    }
    val colonAlpha = when {
        (activeStyle == ClockStyle.CYBER_NEON || activeStyle == ClockStyle.DIGITAL_LED || activeStyle == ClockStyle.DOT_MATRIX) && !noAnim ->
            if (clockSeconds % 2L == 0L) 0.95f else 0.34f
        activeStyle == ClockStyle.SERIF_EDITORIAL -> 0.54f
        activeStyle == ClockStyle.MODERN -> 0.62f
        else -> 0.68f
    }
    val colonMainColor = if (
        activeStyle == ClockStyle.CYBER_NEON ||
        activeStyle == ClockStyle.DIGITAL_LED ||
        activeStyle == ClockStyle.DOT_MATRIX ||
        activeStyle == ClockStyle.OUTLINE_STENCIL
    ) {
        accentBright.copy(alpha = colonAlpha)
    } else {
        clockMainColor.copy(alpha = colonAlpha)
    }
    val colonSecColor = accentBright.copy(alpha = 0.76f)
    val periodPillShape = tokens.adaptiveShape(999.dp)
    val secondsBadgeShape = remember(activeStyle, tokens.cornerScale) {
        when (activeStyle) {
            ClockStyle.MODERN, ClockStyle.SERIF_EDITORIAL -> RoundedCornerShape(999.dp)
            ClockStyle.DIGITAL_LED, ClockStyle.FLIP_3D, ClockStyle.DOT_MATRIX ->
                RoundedCornerShape((7f * tokens.cornerScale).dp.coerceIn(4.dp, 10.dp))
            ClockStyle.CYBER_NEON -> RoundedCornerShape((4f * tokens.cornerScale).dp.coerceIn(3.dp, 6.dp))
            ClockStyle.SPORTY_STACKED, ClockStyle.CHRONO_DUAL ->
                RoundedCornerShape((6f * tokens.cornerScale).dp.coerceIn(4.dp, 9.dp))
            ClockStyle.OUTLINE_STENCIL -> RoundedCornerShape((5f * tokens.cornerScale).dp.coerceIn(3.dp, 8.dp))
        }
    }
    val flipTileBg = tokens.wellBg.copy(alpha = if (tokens.isLightTheme) 0.92f else 0.96f)
    val flipTileBorder = tokens.subtleBorderColor.copy(alpha = 0.74f)
    val flipHingeColor = if (tokens.isLightTheme) {
        Color.Black.copy(alpha = 0.16f)
    } else {
        Color.Black.copy(alpha = 0.48f)
    }
    val outlineStrokePx = with(LocalDensity.current) { (1.85f * heroScale.coerceIn(1f, 1.15f)).dp.toPx() }
    val outlineStroke = remember(outlineStrokePx) {
        Stroke(width = outlineStrokePx, join = StrokeJoin.Round, cap = StrokeCap.Round)
    }

    // Isolated GPU RenderNode for 1Hz digit transitions so parent hero card doesn't re-record
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { }
            .testTag(if (clockStyleOverride == null) "today_hero_clock" else "settings_clock_preview_live")
    ) {
        if (heroShowcase) {
            val baseHeroSize = (when {
                maxWidth < 192.dp -> 38f
                maxWidth < 236.dp -> 44f
                else -> 52f
            } * heroScale).sp
            val ledDigitW = (when {
                maxWidth < 192.dp -> 19f
                maxWidth < 236.dp -> 22f
                else -> 26f
            } * heroScale).dp
            val dotMatrixW = (when {
                maxWidth < 192.dp -> 20f
                maxWidth < 236.dp -> 23f
                else -> 26.5f
            } * heroScale).dp
            val heroFontSize = when (activeStyle) {
                ClockStyle.MODERN -> (baseHeroSize.value + 1f).sp
                ClockStyle.SPORTY_STACKED -> (baseHeroSize.value - 2f).sp
                ClockStyle.FLIP_3D -> (baseHeroSize.value + 1f).sp
                ClockStyle.SERIF_EDITORIAL -> (baseHeroSize.value - 2f).sp
                ClockStyle.CYBER_NEON -> (baseHeroSize.value - 9f).sp
                ClockStyle.OUTLINE_STENCIL -> (baseHeroSize.value - 2f).sp
                ClockStyle.CHRONO_DUAL -> (baseHeroSize.value - 3f).sp
                ClockStyle.DIGITAL_LED, ClockStyle.DOT_MATRIX -> baseHeroSize
            }
            val heroLineHeight = when (activeStyle) {
                ClockStyle.SPORTY_STACKED -> heroFontSize * 0.80f
                ClockStyle.FLIP_3D -> heroFontSize * 0.98f
                ClockStyle.SERIF_EDITORIAL -> heroFontSize * 1.04f
                else -> heroFontSize * 1.02f
            }
            val heroWeight = when (activeStyle) {
                ClockStyle.SERIF_EDITORIAL,
                ClockStyle.FLIP_3D,
                ClockStyle.CYBER_NEON,
                ClockStyle.SPORTY_STACKED -> FontWeight.Bold
                ClockStyle.MODERN,
                ClockStyle.DIGITAL_LED,
                ClockStyle.DOT_MATRIX,
                ClockStyle.OUTLINE_STENCIL,
                ClockStyle.CHRONO_DUAL -> FontWeight.ExtraBold
            }
            val heroLetterSpacing = when (activeStyle) {
                ClockStyle.MODERN -> (-0.8).sp
                ClockStyle.FLIP_3D -> 0.5.sp
                ClockStyle.CYBER_NEON -> 1.2.sp
                ClockStyle.SPORTY_STACKED -> 0.8.sp
                ClockStyle.SERIF_EDITORIAL -> (-0.5).sp
                ClockStyle.OUTLINE_STENCIL -> 1.0.sp
                ClockStyle.CHRONO_DUAL -> (-0.6).sp
                ClockStyle.DIGITAL_LED, ClockStyle.DOT_MATRIX -> 0.sp
            }
            val heroDigitStyle = remember(
                heroFontSize,
                heroLineHeight,
                heroWeight,
                heroLetterSpacing,
                clockMainColor,
                clockFontFamily,
                activeStyle,
                outlineStroke
            ) {
                TextStyle(
                    fontFamily = clockFontFamily,
                    fontWeight = heroWeight,
                    fontSize = heroFontSize,
                    lineHeight = heroLineHeight,
                    letterSpacing = heroLetterSpacing,
                    fontFeatureSettings = "tnum",
                    color = clockMainColor,
                    drawStyle = if (activeStyle == ClockStyle.OUTLINE_STENCIL) outlineStroke else null
                )
            }
            val badgeSecSize = when (activeStyle) {
                ClockStyle.SPORTY_STACKED -> (18f * heroScale).sp
                ClockStyle.SERIF_EDITORIAL -> (14f * heroScale).sp
                ClockStyle.CYBER_NEON -> (13f * heroScale).sp
                else -> (15f * heroScale).sp
            }
            val badgeSecStyle = remember(accentBright, clockFontFamily, badgeSecSize, activeStyle) {
                TextStyle(
                    fontFamily = clockFontFamily,
                    fontWeight = if (activeStyle == ClockStyle.SERIF_EDITORIAL) FontWeight.SemiBold else FontWeight.Bold,
                    fontSize = badgeSecSize,
                    lineHeight = badgeSecSize * 1.05f,
                    fontFeatureSettings = "tnum",
                    color = accentBright
                )
            }

            if (activeStyle == ClockStyle.SPORTY_STACKED) {
                // STYLE 5: SPORTY STACKED — 2-line bold Teko vertical scoreboard (HH above MM + :SS)
                val hoursPart = hhmm.substringBefore(':')
                val minsPart = hhmm.substringAfter(':', "00")
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.5.dp)
                            .height(74.dp)
                            .clip(tokens.adaptiveShape(999.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(accentBright, tokens.phaseTokens.accent.copy(alpha = 0.42f))
                                )
                            )
                    )
                    Column(
                        verticalArrangement = Arrangement.spacedBy((-6).dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            for (ch in hoursPart) {
                                ClockDigitCell(
                                    digit = ch,
                                    clockAnimation = activeAnimation,
                                    noAnimations = noAnim,
                                    style = heroDigitStyle
                                )
                            }
                            if (periodLabel.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(6.dp))
                                IronPulseTonalSurface(
                                    shape = periodPillShape,
                                    baseColor = periodPillBg,
                                    border = null
                                ) {
                                    Text(
                                        text = periodLabel,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accentBright,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                for (ch in minsPart) {
                                    ClockDigitCell(
                                        digit = ch,
                                        clockAnimation = activeAnimation,
                                        noAnimations = noAnim,
                                        style = heroDigitStyle.copy(color = accentBright)
                                    )
                                }
                            }
                            IronPulseTonalSurface(
                                shape = secondsBadgeShape,
                                baseColor = secondsBadgeBg,
                                border = secondsBadgeBorder,
                                modifier = Modifier.testTag(
                                    if (clockStyleOverride == null) "today_hero_seconds_badge"
                                    else "settings_clock_preview_seconds"
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = ":",
                                        style = badgeSecStyle.copy(color = colonSecColor)
                                    )
                                    for (idx in ss.indices) {
                                        ClockDigitCell(
                                            digit = ss[idx],
                                            clockAnimation = activeAnimation,
                                            noAnimations = noAnim,
                                            style = badgeSecStyle
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (activeStyle == ClockStyle.CHRONO_DUAL) {
                // STYLE 9: CHRONO DUAL — Heavy hours | vertical divider | accent minutes + live 60s rail
                val hoursPart = hhmm.substringBefore(':')
                val minsPart = hhmm.substringAfter(':', "00")
                val secProgress = ((clockSeconds % 60L).toFloat() + 1f) / 60f
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                for (ch in hoursPart) {
                                    ClockDigitCell(
                                        digit = ch,
                                        clockAnimation = activeAnimation,
                                        noAnimations = noAnim,
                                        style = heroDigitStyle
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .width(2.5.dp)
                                    .height((heroFontSize.value * 0.70f).dp)
                                    .clip(tokens.adaptiveShape(999.dp))
                                    .background(accentBright.copy(alpha = 0.72f))
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                for (ch in minsPart) {
                                    ClockDigitCell(
                                        digit = ch,
                                        clockAnimation = activeAnimation,
                                        noAnimations = noAnim,
                                        style = heroDigitStyle.copy(color = accentBright)
                                    )
                                }
                            }
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            IronPulseTonalSurface(
                                shape = secondsBadgeShape,
                                baseColor = secondsBadgeBg,
                                border = secondsBadgeBorder,
                                modifier = Modifier.testTag(
                                    if (clockStyleOverride == null) "today_hero_seconds_badge"
                                    else "settings_clock_preview_seconds"
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = ":",
                                        style = badgeSecStyle.copy(color = colonSecColor)
                                    )
                                    for (idx in ss.indices) {
                                        ClockDigitCell(
                                            digit = ss[idx],
                                            clockAnimation = activeAnimation,
                                            noAnimations = noAnim,
                                            style = badgeSecStyle
                                        )
                                    }
                                }
                            }
                            if (periodLabel.isNotEmpty()) {
                                IronPulseTonalSurface(
                                    shape = periodPillShape,
                                    baseColor = periodPillBg,
                                    border = null
                                ) {
                                    Text(
                                        text = periodLabel,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accentBright,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Live 60-second chronograph progress rail
                    Box(
                        modifier = Modifier
                            .widthIn(min = 128.dp, max = 210.dp)
                            .fillMaxWidth(0.76f)
                            .height(4.dp)
                            .clip(tokens.adaptiveShape(999.dp))
                            .background(tokens.subtleBorderColor.copy(alpha = 0.42f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(secProgress.coerceIn(0.03f, 1f))
                                .clip(tokens.adaptiveShape(999.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(tokens.phaseTokens.accent, accentBright)
                                    )
                                )
                        )
                    }
                }
            } else {
                val frameModifier = if (activeStyle == ClockStyle.CYBER_NEON) {
                    val bracketColor = accentBright.copy(alpha = if (tokens.performance.noAmbientGlow) 0.55f else 0.88f)
                    val hudBg = if (tokens.performance.noAmbientGlow) {
                        tokens.wellBg.copy(alpha = 0.45f)
                    } else {
                        tokens.phaseTokens.accent.copy(alpha = if (tokens.isLightTheme) 0.08f else 0.11f)
                    }
                    Modifier
                        .clip(tokens.adaptiveShape(8.dp))
                        .background(hudBg)
                        .drawWithCache {
                            val strokePx = 1.6.dp.toPx()
                            val arm = 10.dp.toPx()
                            onDrawBehind {
                                // Top-left HUD bracket
                                drawLine(bracketColor, Offset(0f, 0f), Offset(arm, 0f), strokePx)
                                drawLine(bracketColor, Offset(0f, 0f), Offset(0f, arm), strokePx)
                                // Top-right HUD bracket
                                drawLine(bracketColor, Offset(size.width - arm, 0f), Offset(size.width, 0f), strokePx)
                                drawLine(bracketColor, Offset(size.width, 0f), Offset(size.width, arm), strokePx)
                                // Bottom-left HUD bracket
                                drawLine(bracketColor, Offset(0f, size.height), Offset(arm, size.height), strokePx)
                                drawLine(bracketColor, Offset(0f, size.height - arm), Offset(0f, size.height), strokePx)
                                // Bottom-right HUD bracket
                                drawLine(bracketColor, Offset(size.width - arm, size.height), Offset(size.width, size.height), strokePx)
                                drawLine(bracketColor, Offset(size.width, size.height - arm), Offset(size.width, size.height), strokePx)
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                } else {
                    Modifier
                }

                Row(
                    modifier = frameModifier,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(
                        when (activeStyle) {
                            ClockStyle.FLIP_3D -> 8.dp
                            ClockStyle.DIGITAL_LED, ClockStyle.DOT_MATRIX -> 9.dp
                            else -> 10.dp
                        }
                    )
                ) {
                    if (activeStyle == ClockStyle.DIGITAL_LED) {
                        val ledDigitH = ledDigitW * 1.72f
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (idx in hhmm.indices) {
                                val ch = hhmm[idx]
                                if (ch == ':') {
                                    DigitalLedColon(
                                        dotColor = colonMainColor,
                                        width = 8.dp,
                                        height = ledDigitH
                                    )
                                } else {
                                    ClockLedDigitCell(
                                        digit = ch,
                                        clockAnimation = activeAnimation,
                                        noAnimations = noAnim,
                                        litColor = clockMainColor,
                                        unlitColor = ledUnlitColor,
                                        width = ledDigitW,
                                        height = ledDigitH
                                    )
                                }
                            }
                        }
                    } else if (activeStyle == ClockStyle.DOT_MATRIX) {
                        val dotH = dotMatrixW * 1.46f
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.5.dp)
                        ) {
                            for (idx in hhmm.indices) {
                                val ch = hhmm[idx]
                                if (ch == ':') {
                                    DotMatrixColon(
                                        dotColor = colonMainColor,
                                        width = 7.dp,
                                        height = dotH
                                    )
                                } else {
                                    ClockDotMatrixDigitCell(
                                        digit = ch,
                                        clockAnimation = activeAnimation,
                                        noAnimations = noAnim,
                                        litColor = clockMainColor,
                                        unlitColor = ledUnlitColor,
                                        width = dotMatrixW,
                                        height = dotH
                                    )
                                }
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(if (activeStyle == ClockStyle.FLIP_3D) 3.dp else 1.dp)
                        ) {
                            for (idx in hhmm.indices) {
                                val ch = hhmm[idx]
                                if (ch == ':') {
                                    Text(
                                        text = ":",
                                        fontFamily = clockFontFamily,
                                        fontWeight = heroWeight,
                                        fontSize = heroFontSize,
                                        lineHeight = heroLineHeight,
                                        color = colonMainColor,
                                        modifier = Modifier.padding(
                                            start = if (activeStyle == ClockStyle.FLIP_3D) 2.dp else 0.dp,
                                            end = if (activeStyle == ClockStyle.FLIP_3D) 2.dp else 0.dp,
                                            bottom = if (activeStyle == ClockStyle.SERIF_EDITORIAL) 5.dp else 3.dp
                                        )
                                    )
                                } else if (activeStyle == ClockStyle.FLIP_3D) {
                                    FlipDigitTile(
                                        tileBg = flipTileBg,
                                        tileBorder = flipTileBorder,
                                        hingeColor = flipHingeColor,
                                        horizontalPad = 6.dp,
                                        verticalPad = 3.dp,
                                        cornerRadius = 8.dp
                                    ) {
                                        ClockDigitCell(
                                            digit = ch,
                                            clockAnimation = activeAnimation,
                                            noAnimations = noAnim,
                                            style = heroDigitStyle
                                        )
                                    }
                                } else {
                                    ClockDigitCell(
                                        digit = ch,
                                        clockAnimation = activeAnimation,
                                        noAnimations = noAnim,
                                        style = heroDigitStyle
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        when (activeStyle) {
                            ClockStyle.SERIF_EDITORIAL -> {
                                Row(
                                    modifier = Modifier
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                        .testTag(
                                            if (clockStyleOverride == null) "today_hero_seconds_badge"
                                            else "settings_clock_preview_seconds"
                                        ),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = ":",
                                        style = badgeSecStyle.copy(color = colonSecColor)
                                    )
                                    for (idx in ss.indices) {
                                        ClockDigitCell(
                                            digit = ss[idx],
                                            clockAnimation = activeAnimation,
                                            noAnimations = noAnim,
                                            style = badgeSecStyle
                                        )
                                    }
                                }
                            }
                            ClockStyle.DIGITAL_LED -> {
                                IronPulseTonalSurface(
                                    shape = secondsBadgeShape,
                                    baseColor = secondsBadgeBg,
                                    border = secondsBadgeBorder,
                                    modifier = Modifier.testTag(
                                        if (clockStyleOverride == null) "today_hero_seconds_badge"
                                        else "settings_clock_preview_seconds"
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        DigitalLedColon(
                                            dotColor = colonSecColor,
                                            width = 4.dp,
                                            height = 17.dp
                                        )
                                        for (idx in ss.indices) {
                                            ClockLedDigitCell(
                                                digit = ss[idx],
                                                clockAnimation = activeAnimation,
                                                noAnimations = noAnim,
                                                litColor = accentBright,
                                                unlitColor = accentBright.copy(alpha = 0.14f),
                                                width = 9.5.dp,
                                                height = 17.dp
                                            )
                                        }
                                    }
                                }
                            }
                            ClockStyle.DOT_MATRIX -> {
                                IronPulseTonalSurface(
                                    shape = secondsBadgeShape,
                                    baseColor = secondsBadgeBg,
                                    border = secondsBadgeBorder,
                                    modifier = Modifier.testTag(
                                        if (clockStyleOverride == null) "today_hero_seconds_badge"
                                        else "settings_clock_preview_seconds"
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        DotMatrixColon(
                                            dotColor = colonSecColor,
                                            width = 3.5.dp,
                                            height = 16.dp
                                        )
                                        for (idx in ss.indices) {
                                            ClockDotMatrixDigitCell(
                                                digit = ss[idx],
                                                clockAnimation = activeAnimation,
                                                noAnimations = noAnim,
                                                litColor = accentBright,
                                                unlitColor = accentBright.copy(alpha = 0.16f),
                                                width = 11.dp,
                                                height = 16.dp
                                            )
                                        }
                                    }
                                }
                            }
                            else -> {
                                Box(
                                    modifier = if (activeStyle == ClockStyle.CYBER_NEON && !tokens.performance.noAmbientGlow) {
                                        Modifier.background(
                                            Brush.radialGradient(
                                                listOf(accentBright.copy(alpha = 0.24f), Color.Transparent)
                                            ),
                                            shape = secondsBadgeShape
                                        )
                                    } else {
                                        Modifier
                                    }
                                ) {
                                    IronPulseTonalSurface(
                                        shape = secondsBadgeShape,
                                        baseColor = secondsBadgeBg,
                                        border = secondsBadgeBorder,
                                        modifier = Modifier.testTag(
                                            if (clockStyleOverride == null) "today_hero_seconds_badge"
                                            else "settings_clock_preview_seconds"
                                        )
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = ":",
                                                    style = badgeSecStyle.copy(color = colonSecColor)
                                                )
                                                for (idx in ss.indices) {
                                                    ClockDigitCell(
                                                        digit = ss[idx],
                                                        clockAnimation = activeAnimation,
                                                        noAnimations = noAnim,
                                                        style = badgeSecStyle
                                                    )
                                                }
                                            }
                                            if (activeStyle == ClockStyle.FLIP_3D) {
                                                Box(
                                                    modifier = Modifier
                                                        .matchParentSize()
                                                        .padding(horizontal = 2.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(1.dp)
                                                            .background(flipHingeColor)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (periodLabel.isNotEmpty()) {
                            IronPulseTonalSurface(
                                shape = periodPillShape,
                                baseColor = periodPillBg,
                                border = null
                            ) {
                                Text(
                                    text = periodLabel,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accentBright,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            val baseClockSize = when {
                maxWidth < 192.dp -> 28.sp
                maxWidth < 222.dp -> 32.sp
                maxWidth < 252.dp -> 35.sp
                else -> 38.sp
            }
            val clockFontSize = when (activeStyle) {
                ClockStyle.SPORTY_STACKED -> (baseClockSize.value + 5f).sp
                ClockStyle.CYBER_NEON -> (baseClockSize.value - 5f).sp
                else -> baseClockSize
            }
            val clockLineHeight = if (activeStyle == ClockStyle.SPORTY_STACKED) clockFontSize * 0.90f else clockFontSize * 1.08f
            val mainWeight = when (activeStyle) {
                ClockStyle.SERIF_EDITORIAL, ClockStyle.FLIP_3D, ClockStyle.CYBER_NEON, ClockStyle.SPORTY_STACKED -> FontWeight.Bold
                ClockStyle.MODERN, ClockStyle.DIGITAL_LED, ClockStyle.DOT_MATRIX, ClockStyle.OUTLINE_STENCIL, ClockStyle.CHRONO_DUAL -> FontWeight.ExtraBold
            }
            val mainDigitStyle = remember(clockFontSize, clockLineHeight, mainWeight, clockMainColor, clockFontFamily, activeStyle, outlineStroke) {
                TextStyle(
                    fontFamily = clockFontFamily,
                    fontWeight = mainWeight,
                    fontSize = clockFontSize,
                    lineHeight = clockLineHeight,
                    letterSpacing = when (activeStyle) {
                        ClockStyle.MODERN, ClockStyle.CHRONO_DUAL -> (-0.6).sp
                        ClockStyle.FLIP_3D, ClockStyle.CYBER_NEON, ClockStyle.OUTLINE_STENCIL -> 0.5.sp
                        else -> (-0.4).sp
                    },
                    fontFeatureSettings = "tnum",
                    color = clockMainColor,
                    drawStyle = if (activeStyle == ClockStyle.OUTLINE_STENCIL) outlineStroke else null
                )
            }
            val secondsDigitStyle = remember(mainDigitStyle, accentBright) {
                mainDigitStyle.copy(color = accentBright, drawStyle = null)
            }

            FlowRow(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (activeStyle == ClockStyle.DIGITAL_LED) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        for (ch in hhmm) {
                            if (ch == ':') {
                                DigitalLedColon(dotColor = colonMainColor, width = 6.dp, height = 30.dp)
                            } else {
                                ClockLedDigitCell(
                                    digit = ch,
                                    clockAnimation = activeAnimation,
                                    noAnimations = noAnim,
                                    litColor = clockMainColor,
                                    unlitColor = ledUnlitColor,
                                    width = 17.dp,
                                    height = 30.dp
                                )
                            }
                        }
                        DigitalLedColon(dotColor = colonSecColor, width = 6.dp, height = 30.dp)
                        for (ch in ss) {
                            ClockLedDigitCell(
                                digit = ch,
                                clockAnimation = activeAnimation,
                                noAnimations = noAnim,
                                litColor = accentBright,
                                unlitColor = accentBright.copy(alpha = 0.14f),
                                width = 17.dp,
                                height = 30.dp
                            )
                        }
                    }
                } else if (activeStyle == ClockStyle.DOT_MATRIX) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        for (ch in hhmm) {
                            if (ch == ':') {
                                DotMatrixColon(dotColor = colonMainColor, width = 5.dp, height = 28.dp)
                            } else {
                                ClockDotMatrixDigitCell(
                                    digit = ch,
                                    clockAnimation = activeAnimation,
                                    noAnimations = noAnim,
                                    litColor = clockMainColor,
                                    unlitColor = ledUnlitColor,
                                    width = 19.dp,
                                    height = 28.dp
                                )
                            }
                        }
                        DotMatrixColon(dotColor = colonSecColor, width = 5.dp, height = 28.dp)
                        for (ch in ss) {
                            ClockDotMatrixDigitCell(
                                digit = ch,
                                clockAnimation = activeAnimation,
                                noAnimations = noAnim,
                                litColor = accentBright,
                                unlitColor = accentBright.copy(alpha = 0.16f),
                                width = 19.dp,
                                height = 28.dp
                            )
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (activeStyle == ClockStyle.FLIP_3D) 2.dp else 0.dp)
                    ) {
                        for (idx in hhmm.indices) {
                            val ch = hhmm[idx]
                            if (ch == ':') {
                                Text(
                                    text = ":",
                                    fontFamily = clockFontFamily,
                                    fontWeight = mainWeight,
                                    fontSize = clockFontSize,
                                    lineHeight = clockLineHeight,
                                    color = colonMainColor,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            } else if (activeStyle == ClockStyle.FLIP_3D) {
                                FlipDigitTile(
                                    tileBg = flipTileBg,
                                    tileBorder = flipTileBorder,
                                    hingeColor = flipHingeColor,
                                    horizontalPad = 4.dp,
                                    verticalPad = 2.dp,
                                    cornerRadius = 6.dp
                                ) {
                                    ClockDigitCell(
                                        digit = ch,
                                        clockAnimation = activeAnimation,
                                        noAnimations = noAnim,
                                        style = mainDigitStyle
                                    )
                                }
                            } else {
                                ClockDigitCell(
                                    digit = ch,
                                    clockAnimation = activeAnimation,
                                    noAnimations = noAnim,
                                    style = mainDigitStyle
                                )
                            }
                        }

                        Text(
                            text = ":",
                            fontFamily = clockFontFamily,
                            fontWeight = mainWeight,
                            fontSize = clockFontSize,
                            lineHeight = clockLineHeight,
                            color = colonSecColor,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )

                        for (idx in ss.indices) {
                            if (activeStyle == ClockStyle.FLIP_3D) {
                                FlipDigitTile(
                                    tileBg = flipTileBg,
                                    tileBorder = flipTileBorder,
                                    hingeColor = flipHingeColor,
                                    horizontalPad = 4.dp,
                                    verticalPad = 2.dp,
                                    cornerRadius = 6.dp
                                ) {
                                    ClockDigitCell(
                                        digit = ss[idx],
                                        clockAnimation = activeAnimation,
                                        noAnimations = noAnim,
                                        style = secondsDigitStyle
                                    )
                                }
                            } else {
                                ClockDigitCell(
                                    digit = ss[idx],
                                    clockAnimation = activeAnimation,
                                    noAnimations = noAnim,
                                    style = secondsDigitStyle
                                )
                            }
                        }
                    }
                }

                if (periodLabel.isNotEmpty()) {
                    IronPulseTonalSurface(
                        shape = periodPillShape,
                        baseColor = periodPillBg,
                        border = null,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    ) {
                        Text(
                            text = periodLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentBright,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun DigitalLedColon(
    dotColor: Color,
    width: Dp,
    height: Dp
) {
    Canvas(modifier = Modifier.size(width = width, height = height)) {
        val r = (size.width * 0.28f).coerceAtLeast(1.2f)
        val cx = size.width * 0.5f
        drawCircle(color = dotColor, radius = r, center = Offset(cx, size.height * 0.34f))
        drawCircle(color = dotColor, radius = r, center = Offset(cx, size.height * 0.66f))
    }
}

@Composable
internal fun DigitalLedDigitCanvas(
    digit: Char,
    litColor: Color,
    unlitColor: Color,
    width: Dp,
    height: Dp
) {
    // 7-segment bitmask: bit 6=A(top), 5=B(topRight), 4=C(botRight), 3=D(bot), 2=E(botLeft), 1=F(topLeft), 0=G(mid)
    val mask = when (digit) {
        '0' -> 0b1111110
        '1' -> 0b0110000
        '2' -> 0b1101101
        '3' -> 0b1111001
        '4' -> 0b0110011
        '5' -> 0b1011011
        '6' -> 0b1011111
        '7' -> 0b1110000
        '8' -> 0b1111111
        '9' -> 0b1111011
        else -> 0b0000000
    }
    Canvas(modifier = Modifier.size(width = width, height = height)) {
        val w = size.width
        val h = size.height
        if (w <= 2f || h <= 2f) return@Canvas

        val t = (w * 0.21f).coerceIn(1.4f, h * 0.135f)
        val halfT = t * 0.5f
        val gap = (t * 0.34f).coerceAtLeast(0.8f)
        val midY = h * 0.5f

        fun drawHBar(x0: Float, x1: Float, yCenter: Float, color: Color) {
            if (x1 - x0 <= t) return
            val path = Path().apply {
                moveTo(x0, yCenter)
                lineTo(x0 + halfT, yCenter - halfT)
                lineTo(x1 - halfT, yCenter - halfT)
                lineTo(x1, yCenter)
                lineTo(x1 - halfT, yCenter + halfT)
                lineTo(x0 + halfT, yCenter + halfT)
                close()
            }
            drawPath(path, color = color)
        }

        fun drawVBar(xCenter: Float, y0: Float, y1: Float, color: Color) {
            if (y1 - y0 <= t) return
            val path = Path().apply {
                moveTo(xCenter, y0)
                lineTo(xCenter + halfT, y0 + halfT)
                lineTo(xCenter + halfT, y1 - halfT)
                lineTo(xCenter, y1)
                lineTo(xCenter - halfT, y1 - halfT)
                lineTo(xCenter - halfT, y0 + halfT)
                close()
            }
            drawPath(path, color = color)
        }

        val leftX = halfT
        val rightX = w - halfT
        val topY = halfT
        val botY = h - halfT

        val segAOn = (mask and 0b1000000) != 0
        val segBOn = (mask and 0b0100000) != 0
        val segCOn = (mask and 0b0010000) != 0
        val segDOn = (mask and 0b0001000) != 0
        val segEOn = (mask and 0b0000100) != 0
        val segFOn = (mask and 0b0000010) != 0
        val segGOn = (mask and 0b0000001) != 0

        drawHBar(leftX + gap, rightX - gap, topY, if (segAOn) litColor else unlitColor)
        drawVBar(rightX, topY + gap, midY - gap, if (segBOn) litColor else unlitColor)
        drawVBar(rightX, midY + gap, botY - gap, if (segCOn) litColor else unlitColor)
        drawHBar(leftX + gap, rightX - gap, botY, if (segDOn) litColor else unlitColor)
        drawVBar(leftX, midY + gap, botY - gap, if (segEOn) litColor else unlitColor)
        drawVBar(leftX, topY + gap, midY - gap, if (segFOn) litColor else unlitColor)
        drawHBar(leftX + gap, rightX - gap, midY, if (segGOn) litColor else unlitColor)
    }
}

@Composable
private fun FlipDigitTile(
    tileBg: Color,
    tileBorder: Color,
    hingeColor: Color,
    horizontalPad: Dp,
    verticalPad: Dp,
    cornerRadius: Dp,
    content: @Composable () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val effectiveRadius = (cornerRadius.value * tokens.cornerScale).dp.coerceIn(4.dp, 14.dp)
    val tileShape = remember(effectiveRadius) { RoundedCornerShape(effectiveRadius) }
    val topGloss = remember(tileBg) { lerp(tileBg, Color.White, 0.08f) }
    val botShade = remember(tileBg) { lerp(tileBg, Color.Black, 0.14f) }
    Box(
        modifier = Modifier
            .clip(tileShape)
            .background(Brush.verticalGradient(listOf(topGloss, tileBg, botShade)))
            .border(0.9.dp, tileBorder, tileShape),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.padding(horizontal = horizontalPad, vertical = verticalPad),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 1.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(hingeColor)
            )
        }
    }
}

@Composable
private fun ClockLedDigitCell(
    digit: Char,
    clockAnimation: ClockAnimation,
    noAnimations: Boolean,
    litColor: Color,
    unlitColor: Color,
    width: Dp,
    height: Dp
) {
    AnimatedDigitContainer(
        digit = digit,
        clockAnimation = clockAnimation,
        noAnimations = noAnimations
    ) { ch ->
        DigitalLedDigitCanvas(
            digit = ch,
            litColor = litColor,
            unlitColor = unlitColor,
            width = width,
            height = height
        )
    }
}

@Composable
internal fun DotMatrixColon(
    dotColor: Color,
    width: Dp,
    height: Dp
) {
    Canvas(modifier = Modifier.size(width = width, height = height)) {
        val r = (size.width * 0.34f).coerceAtLeast(1.3f)
        val cx = size.width * 0.5f
        drawCircle(color = dotColor, radius = r, center = Offset(cx, size.height * 0.32f))
        drawCircle(color = dotColor, radius = r, center = Offset(cx, size.height * 0.68f))
    }
}

@Composable
internal fun DotMatrixDigitCanvas(
    digit: Char,
    litColor: Color,
    unlitColor: Color,
    width: Dp,
    height: Dp
) {
    // 5x7 dot matrix font rows (5 bits per row, MSB left)
    val rows: IntArray = remember(digit) {
        when (digit) {
            '0' -> intArrayOf(0b01110, 0b10001, 0b10011, 0b10101, 0b11001, 0b10001, 0b01110)
            '1' -> intArrayOf(0b00100, 0b01100, 0b00100, 0b00100, 0b00100, 0b00100, 0b01110)
            '2' -> intArrayOf(0b01110, 0b10001, 0b00001, 0b00110, 0b01000, 0b10000, 0b11111)
            '3' -> intArrayOf(0b11110, 0b00001, 0b00001, 0b01110, 0b00001, 0b00001, 0b11110)
            '4' -> intArrayOf(0b00010, 0b00110, 0b01010, 0b10010, 0b11111, 0b00010, 0b00010)
            '5' -> intArrayOf(0b11111, 0b10000, 0b11110, 0b00001, 0b00001, 0b10001, 0b01110)
            '6' -> intArrayOf(0b00110, 0b01000, 0b10000, 0b11110, 0b10001, 0b10001, 0b01110)
            '7' -> intArrayOf(0b11111, 0b00001, 0b00010, 0b00100, 0b01000, 0b01000, 0b01000)
            '8' -> intArrayOf(0b01110, 0b10001, 0b10001, 0b01110, 0b10001, 0b10001, 0b01110)
            '9' -> intArrayOf(0b01110, 0b10001, 0b10001, 0b01111, 0b00001, 0b00010, 0b01100)
            else -> intArrayOf(0, 0, 0, 0, 0, 0, 0)
        }
    }
    Canvas(modifier = Modifier.size(width = width, height = height)) {
        val cols = 5
        val rowCount = 7
        val cellW = size.width / cols
        val cellH = size.height / rowCount
        val radius = (minOf(cellW, cellH) * 0.36f).coerceAtLeast(1f)
        for (r in 0 until rowCount) {
            val rowBits = rows[r]
            val cy = (r + 0.5f) * cellH
            for (c in 0 until cols) {
                val bit = (rowBits shr (cols - 1 - c)) and 1
                val cx = (c + 0.5f) * cellW
                drawCircle(
                    color = if (bit == 1) litColor else unlitColor,
                    radius = radius,
                    center = Offset(cx, cy)
                )
            }
        }
    }
}

@Composable
private fun ClockDotMatrixDigitCell(
    digit: Char,
    clockAnimation: ClockAnimation,
    noAnimations: Boolean,
    litColor: Color,
    unlitColor: Color,
    width: Dp,
    height: Dp
) {
    AnimatedDigitContainer(
        digit = digit,
        clockAnimation = clockAnimation,
        noAnimations = noAnimations
    ) { ch ->
        DotMatrixDigitCanvas(
            digit = ch,
            litColor = litColor,
            unlitColor = unlitColor,
            width = width,
            height = height
        )
    }
}

@Composable
private fun ClockDigitCell(
    digit: Char,
    clockAnimation: ClockAnimation,
    noAnimations: Boolean,
    style: TextStyle
) {
    AnimatedDigitContainer(
        digit = digit,
        clockAnimation = clockAnimation,
        noAnimations = noAnimations
    ) { ch ->
        Text(text = ch.toString(), style = style)
    }
}

@Composable
private fun AnimatedDigitContainer(
    digit: Char,
    clockAnimation: ClockAnimation,
    noAnimations: Boolean,
    content: @Composable (Char) -> Unit
) {
    if (clockAnimation == ClockAnimation.FLIP_3D) {
        val flipAnim = remember { Animatable(0f) }
        var initialized by remember { mutableStateOf(false) }
        LaunchedEffect(digit, noAnimations) {
            if (!initialized) {
                initialized = true
                flipAnim.snapTo(0f)
                return@LaunchedEffect
            }
            if (noAnimations) {
                flipAnim.snapTo(0f)
            } else {
                flipAnim.snapTo(-86f)
                flipAnim.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 210, easing = FastOutSlowInEasing)
                )
            }
        }
        Box(
            modifier = Modifier.graphicsLayer {
                rotationX = flipAnim.value
                cameraDistance = 12f * density
                alpha = if (flipAnim.value < -68f) 0.25f else 1f
            },
            contentAlignment = Alignment.Center
        ) {
            content(digit)
        }
        return
    }

    AnimatedContent(
        targetState = digit,
        transitionSpec = {
            if (noAnimations) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                when (clockAnimation) {
                    ClockAnimation.SLIDE_VERTICAL -> {
                        (slideInVertically(tween(180)) { -it / 2 } + fadeIn(tween(150))) togetherWith
                            (slideOutVertically(tween(130)) { it / 2 } + fadeOut(tween(110)))
                    }
                    ClockAnimation.GLIDE_HORIZONTAL -> {
                        (slideInHorizontally(tween(170)) { it / 2 } + fadeIn(tween(140))) togetherWith
                            (slideOutHorizontally(tween(120)) { -it / 2 } + fadeOut(tween(100)))
                    }
                    ClockAnimation.BOUNCE_POP -> {
                        (scaleIn(
                            initialScale = 0.68f,
                            animationSpec = spring(dampingRatio = 0.52f, stiffness = 540f)
                        ) + fadeIn(tween(130))) togetherWith
                            (scaleOut(targetScale = 1.12f, animationSpec = tween(100)) + fadeOut(tween(90)))
                    }
                    ClockAnimation.SOFT_FADE -> {
                        fadeIn(tween(260, easing = FastOutSlowInEasing)) togetherWith
                            fadeOut(tween(220))
                    }
                    ClockAnimation.ZOOM_BURST -> {
                        (scaleIn(
                            initialScale = 0.50f,
                            animationSpec = tween(175, easing = FastOutSlowInEasing)
                        ) + fadeIn(tween(130))) togetherWith
                            (scaleOut(targetScale = 1.24f, animationSpec = tween(120)) + fadeOut(tween(95)))
                    }
                    ClockAnimation.DROP_GRAVITY -> {
                        (slideInVertically(
                            animationSpec = spring(dampingRatio = 0.62f, stiffness = 460f)
                        ) { -it } + fadeIn(tween(120))) togetherWith
                            (slideOutVertically(tween(140)) { it } + fadeOut(tween(100)))
                    }
                    ClockAnimation.SHUTTER_WIPE -> {
                        (expandVertically(
                            expandFrom = Alignment.Top,
                            animationSpec = tween(180, easing = FastOutSlowInEasing)
                        ) + fadeIn(tween(130))) togetherWith
                            (shrinkVertically(
                                shrinkTowards = Alignment.Bottom,
                                animationSpec = tween(130)
                            ) + fadeOut(tween(100)))
                    }
                    ClockAnimation.FLIP_3D -> EnterTransition.None togetherWith ExitTransition.None
                }
            }
        },
        label = "clockDigitAnim_${clockAnimation.wireValue}"
    ) { ch ->
        content(ch)
    }
}

@Composable
fun TactileStepperControl(
    valueText: String,
    label: String? = null,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onDirectEdit: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    var editing by remember { mutableStateOf(false) }
    var draft by remember(valueText) { mutableStateOf(valueText) }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = tokens.mutedTextColor,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
        Row(
            modifier = Modifier
                .height(44.dp)
                .ironTonalControl(
                    tokens = tokens,
                    shape = tokens.inputShape,
                    baseColor = tokens.wellBg,
                    isAccent = false
                )
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val btnShape = tokens.adaptiveShape(8.dp)
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .tactilePress(pressedScale = 0.88f, disabledByPerf = tokens.performance.noAnimations)
                    .ironTonalControl(
                        tokens = tokens,
                        shape = btnShape,
                        baseColor = tokens.controlBg,
                        isAccent = false
                    )
                    .clickable(onClick = onDecrement),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(
                    icon = IronPulseIcon.REMOVE,
                    contentDescription = "-",
                    tint = tokens.palette.onSurface,
                    size = 16.dp
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = onDirectEdit != null) {
                        draft = valueText
                        editing = true
                    },
                contentAlignment = Alignment.Center
            ) {
                if (editing && onDirectEdit != null) {
                    BasicTextField(
                        value = draft,
                        onValueChange = { next ->
                            draft = next
                            onDirectEdit(next)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        textStyle = TextStyle(
                            color = tokens.accentTextColor,
                            fontFamily = tokens.fontPack.monoFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        ),
                        cursorBrush = SolidColor(tokens.accentTextColor),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = valueText,
                        fontFamily = tokens.fontPack.monoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = tokens.palette.onSurface,
                        maxLines = 1
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .tactilePress(pressedScale = 0.88f, disabledByPerf = tokens.performance.noAnimations)
                    .ironTonalControl(
                        tokens = tokens,
                        shape = btnShape,
                        baseColor = tokens.controlBg,
                        isAccent = false
                    )
                    .clickable(onClick = onIncrement),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(
                    icon = IronPulseIcon.ADD,
                    contentDescription = "+",
                    tint = tokens.accentTextColor,
                    size = 16.dp
                )
            }
        }
    }
}

@Composable
fun ThemedIronDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    maxWidth: Dp = 460.dp,
    borderOverride: Color? = null,
    scrollable: Boolean = false,
    title: (@Composable () -> Unit)? = null,
    actions: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = modifier
                    .widthIn(max = maxWidth)
                    .fillMaxWidth()
                    .fluidModalEntrance(disabledByPerf = noAnim)
                    .then(if (noAnim) Modifier else Modifier.animateContentSize(tween(200)))
                    .ironGlassSurface(
                        tokens = tokens,
                        borderOverride = borderOverride
                    )
                    .heightIn(max = 680.dp)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (title != null) {
                    title()
                }
                if (scrollable) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                    ) {
                        content()
                    }
                } else {
                    content()
                }
                if (actions != null) {
                    actions()
                }
            }
        }
    }
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations

    ThemedIronDialog(
        onDismissRequest = onDismiss,
        maxWidth = 420.dp,
        borderOverride = tokens.dangerColor.copy(alpha = 0.45f),
        modifier = Modifier.testTag("confirm_delete_dialog"),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(tokens.adaptiveCircleOrBoxShape())
                        .background(tokens.dangerColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        icon = IronPulseIcon.WARNING,
                        contentDescription = null,
                        tint = tokens.dangerColor,
                        size = 20.dp
                    )
                }
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.palette.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
        },
        actions = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IronPulseOutlinedButton(
                    onClick = onDismiss,
                    shape = tokens.buttonShape,
                    border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .tactilePress(disabledByPerf = noAnim)
                ) {
                    Text(cancelLabel, fontWeight = FontWeight.SemiBold, color = tokens.palette.onSurface)
                }
                IronPulseButton(
                    onClick = onConfirm,
                    shape = tokens.buttonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC2626),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .tactilePress(disabledByPerf = noAnim)
                ) {
                    Text(confirmLabel, fontWeight = FontWeight.Bold)
                }
            }
        }
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = tokens.palette.onSurfaceVariant
        )
    }
}
