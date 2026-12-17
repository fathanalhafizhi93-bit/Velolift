package com.fathan.ironpulse.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.MascotMood
import com.fathan.ironpulse.model.TimePhasePose
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseOutlinedButton
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.viewmodel.ActiveTestAlarmState
import com.fathan.ironpulse.ui.viewmodel.AppTab
import com.fathan.ironpulse.ui.viewmodel.AppUpdateState
import com.fathan.ironpulse.ui.viewmodel.MascotEyeState
import com.fathan.ironpulse.ui.viewmodel.MascotUiState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import com.fathan.ironpulse.model.UiTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@Composable
fun VeloliftLaunchSplash(
    isLoadingStatus: Boolean = false,
    onSkip: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val uiTheme = tokens.uiTheme
    val isLight = tokens.isLightTheme

    val introProgress = remember { Animatable(if (noAnim) 1f else 0f) }
    val emblemScale = remember { Animatable(if (noAnim) 1f else 0.72f) }
    val emblemAlpha = remember { Animatable(if (noAnim) 1f else 0f) }
    val emblemRotate = remember { Animatable(if (noAnim) 0f else -8f) }
    val textAlpha = remember { Animatable(if (noAnim) 1f else 0f) }
    val textOffsetDp = remember { Animatable(if (noAnim) 0f else 18f) }
    val barProgress = remember { Animatable(if (noAnim) 1f else 0f) }
    val skipAlpha = remember { Animatable(if (noAnim) 1f else 0f) }

    LaunchedEffect(noAnim) {
        if (noAnim) {
            introProgress.snapTo(1f)
            emblemScale.snapTo(1f)
            emblemAlpha.snapTo(1f)
            emblemRotate.snapTo(0f)
            textAlpha.snapTo(1f)
            textOffsetDp.snapTo(0f)
            barProgress.snapTo(1f)
            skipAlpha.snapTo(1f)
        } else {
            coroutineScope {
                launch {
                    introProgress.animateTo(1f, tween(1950, easing = LinearEasing))
                }
                launch {
                    emblemAlpha.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
                }
                launch {
                    emblemScale.animateTo(
                        1.04f,
                        tween(480, delayMillis = 60, easing = FastOutSlowInEasing)
                    )
                    emblemScale.animateTo(
                        1f,
                        tween(260, easing = FastOutSlowInEasing)
                    )
                }
                launch {
                    emblemRotate.animateTo(0f, tween(560, easing = FastOutSlowInEasing))
                }
                launch {
                    textAlpha.animateTo(1f, tween(420, delayMillis = 280, easing = FastOutSlowInEasing))
                }
                launch {
                    textOffsetDp.animateTo(0f, tween(460, delayMillis = 280, easing = FastOutSlowInEasing))
                }
                launch {
                    barProgress.animateTo(1f, tween(1820, delayMillis = 80, easing = FastOutSlowInEasing))
                }
                launch {
                    skipAlpha.animateTo(1f, tween(340, delayMillis = 220, easing = FastOutSlowInEasing))
                }
            }
        }
    }

    val spec = remember(uiTheme, isLight, tokens.accentColor, tokens.palette) {
        resolveSplashVisualSpec(
            theme = uiTheme,
            isLight = isLight,
            activeAccent = tokens.accentColor
        )
    }

    val wordmarkTitle = remember(spec, tokens.fontPack.displayFont) {
        buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = spec.primaryInk,
                    fontFamily = tokens.fontPack.displayFont,
                    fontWeight = FontWeight.Bold
                )
            ) {
                append("Velo")
            }
            withStyle(
                SpanStyle(
                    color = spec.accentInk,
                    fontFamily = tokens.fontPack.displayFont,
                    fontWeight = FontWeight.ExtraBold
                )
            ) {
                append("lift")
            }
        }
    }

    val themeTagline = remember(uiTheme, lang) {
        when (uiTheme) {
            UiTheme.AMOLED_STEALTH -> lang.t("Siluman · Presisi · Tanpa Kompromi", "Stealth · Precision · Unstoppable")
            UiTheme.MATERIAL_YOU -> lang.t("Fokus · Progres · Konsisten", "Focus · Progress · Consistency")
            UiTheme.FRUTIGER_AERO -> lang.t("Jernih · Ringan · Mengalir", "Crystal · Crisp · Effortless")
            UiTheme.GTA_VI -> lang.t("Energi Senja · Ritme Cepat", "Dusk Energy · High Velocity")
            UiTheme.CHRISTMAS_PINE -> lang.t("Tenang · Hangat · Disiplin", "Calm · Warm · Disciplined")
            UiTheme.STUDIO_SLATE -> lang.t("Arsitektur Latihan Presisi", "Precision Training Architecture")
            UiTheme.GALAXY -> lang.t("Menembus Batas Gravitasi", "Beyond Gravity Limits")
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = spec.bgGradient))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("velolift_splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        // Theme-matched full-screen animated stage
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("velolift_splash_theme_stage_${uiTheme.wireValue}")
        ) {
            drawThemeSplashBackdrop(
                theme = uiTheme,
                isLight = isLight,
                progress = introProgress.value,
                accent = spec.glowPrimary,
                secondary = spec.glowSecondary
            )
        }

        // Ambient radial halo behind logo
        Box(
            modifier = Modifier
                .size(300.dp)
                .graphicsLayer {
                    val pulse = 0.92f + 0.10f * sin(introProgress.value * PI.toFloat())
                    scaleX = pulse
                    scaleY = pulse
                    alpha = emblemAlpha.value
                }
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            spec.glowPrimary.copy(alpha = if (spec.isLightSurface) 0.24f else 0.30f),
                            spec.glowSecondary.copy(alpha = if (spec.isLightSurface) 0.10f else 0.12f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = emblemScale.value
                        scaleY = emblemScale.value
                        rotationZ = emblemRotate.value
                        alpha = emblemAlpha.value
                    }
                    .testTag("velolift_splash_emblem"),
                contentAlignment = Alignment.Center
            ) {
                ThemeBrandEmblem(
                    theme = uiTheme,
                    accentOverride = spec.glowPrimary,
                    size = 96.dp
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.graphicsLayer {
                    alpha = textAlpha.value
                    translationY = textOffsetDp.value.dp.toPx()
                }
            ) {
                Text(
                    text = wordmarkTitle,
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 34.sp,
                    letterSpacing = (-0.6).sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("velolift_splash_title")
                )
                Text(
                    text = if (isLoadingStatus) {
                        lang.t("Menyiapkan Velolift...", "Preparing Velolift...")
                    } else {
                        themeTagline
                    },
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.8.sp,
                    color = spec.secondaryInk,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .width(124.dp)
                    .height(4.dp)
                    .clip(tokens.adaptiveShape(999.dp))
                    .background(
                        if (spec.isLightSurface) Color(0xFF0F172A).copy(alpha = 0.12f)
                        else Color.White.copy(alpha = 0.12f)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = barProgress.value.coerceIn(0f, 1f)
                            transformOrigin = TransformOrigin(0f, 0.5f)
                        }
                        .clip(tokens.adaptiveShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(spec.glowSecondary, spec.glowPrimary)
                            )
                        )
                )
            }
        }

        // Bottom Skip action pill (>= 48dp touch target)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp)
                .graphicsLayer { alpha = skipAlpha.value }
        ) {
            Surface(
                onClick = onSkip,
                shape = RoundedCornerShape(999.dp),
                color = if (spec.isLightSurface) {
                    Color.White.copy(alpha = 0.78f)
                } else {
                    Color.White.copy(alpha = 0.10f)
                },
                border = BorderStroke(
                    1.dp,
                    if (spec.isLightSurface) {
                        spec.primaryInk.copy(alpha = 0.18f)
                    } else {
                        Color.White.copy(alpha = 0.20f)
                    }
                ),
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("velolift_splash_skip_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = lang.t("Lewati", "Skip"),
                        fontFamily = tokens.fontPack.bodyFont,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = spec.primaryInk
                    )
                    ThemedIcon(
                        icon = IronPulseIcon.CHEVRON_RIGHT,
                        tint = spec.accentInk,
                        size = 14.dp,
                        contentDescription = null
                    )
                }
            }
        }
    }
}

private data class SplashVisualSpec(
    val bgGradient: List<Color>,
    val primaryInk: Color,
    val secondaryInk: Color,
    val accentInk: Color,
    val glowPrimary: Color,
    val glowSecondary: Color,
    val isLightSurface: Boolean
)

private fun resolveSplashVisualSpec(
    theme: UiTheme,
    isLight: Boolean,
    activeAccent: Color
): SplashVisualSpec {
    val safeAccent = if (activeAccent.luminance() > 0.22f) activeAccent else Color(0xFF60A5FA)
    return when (theme) {
        UiTheme.AMOLED_STEALTH -> SplashVisualSpec(
            bgGradient = listOf(Color(0xFF000000), Color(0xFF04070C), Color(0xFF000000)),
            primaryInk = Color(0xFFF8FAFC),
            secondaryInk = Color(0xFF94A3B8),
            accentInk = safeAccent,
            glowPrimary = safeAccent,
            glowSecondary = Color(0xFF0EA5E9),
            isLightSurface = false
        )
        UiTheme.MATERIAL_YOU -> SplashVisualSpec(
            bgGradient = listOf(Color(0xFF15121E), Color(0xFF110E19), Color(0xFF0B0911)),
            primaryInk = Color(0xFFF5F3FF),
            secondaryInk = Color(0xFFC4B5FD).copy(alpha = 0.78f),
            accentInk = safeAccent,
            glowPrimary = safeAccent,
            glowSecondary = Color(0xFFA78BFA),
            isLightSurface = false
        )
        UiTheme.FRUTIGER_AERO -> if (isLight) {
            SplashVisualSpec(
                bgGradient = listOf(Color(0xFFF0F9FF), Color(0xFFCFEAFF), Color(0xFF9CD4FA)),
                primaryInk = Color(0xFF0B2545),
                secondaryInk = Color(0xFF1E4E79),
                accentInk = Color(0xFF0284C7),
                glowPrimary = Color(0xFF0EA5E9),
                glowSecondary = Color(0xFF38BDF8),
                isLightSurface = true
            )
        } else {
            SplashVisualSpec(
                bgGradient = listOf(Color(0xFF08182E), Color(0xFF0D2749), Color(0xFF071324)),
                primaryInk = Color(0xFFF0F9FF),
                secondaryInk = Color(0xFFBAE6FD),
                accentInk = Color(0xFF38BDF8),
                glowPrimary = Color(0xFF38BDF8),
                glowSecondary = Color(0xFF7DD3FC),
                isLightSurface = false
            )
        }
        UiTheme.GTA_VI -> SplashVisualSpec(
            bgGradient = listOf(Color(0xFF1B0928), Color(0xFF2B1139), Color(0xFF101528)),
            primaryInk = Color(0xFFFFF1F7),
            secondaryInk = Color(0xFFF9A8D4),
            accentInk = Color(0xFFFF5CA8),
            glowPrimary = Color(0xFFFF5CA8),
            glowSecondary = Color(0xFF22D3EE),
            isLightSurface = false
        )
        UiTheme.CHRISTMAS_PINE -> SplashVisualSpec(
            bgGradient = listOf(Color(0xFF071A13), Color(0xFF0D2A1F), Color(0xFF05120D)),
            primaryInk = Color(0xFFECFDF5),
            secondaryInk = Color(0xFFA7F3D0).copy(alpha = 0.85f),
            accentInk = Color(0xFFFACC15),
            glowPrimary = Color(0xFFFACC15),
            glowSecondary = Color(0xFF34D399),
            isLightSurface = false
        )
        UiTheme.STUDIO_SLATE -> if (isLight) {
            SplashVisualSpec(
                bgGradient = listOf(Color(0xFFF8FAFC), Color(0xFFEEF2F7), Color(0xFFE2E8F0)),
                primaryInk = Color(0xFF0F172A),
                secondaryInk = Color(0xFF475569),
                accentInk = Color(0xFF2563EB),
                glowPrimary = Color(0xFF2563EB),
                glowSecondary = Color(0xFF64748B),
                isLightSurface = true
            )
        } else {
            SplashVisualSpec(
                bgGradient = listOf(Color(0xFF111622), Color(0xFF0D111A), Color(0xFF080B12)),
                primaryInk = Color(0xFFF8FAFC),
                secondaryInk = Color(0xFF94A3B8),
                accentInk = Color(0xFF60A5FA),
                glowPrimary = Color(0xFF60A5FA),
                glowSecondary = Color(0xFF94A3B8),
                isLightSurface = false
            )
        }
        UiTheme.GALAXY -> SplashVisualSpec(
            bgGradient = listOf(Color(0xFF050614), Color(0xFF0B0E26), Color(0xFF04050D)),
            primaryInk = Color(0xFFF8FAFC),
            secondaryInk = Color(0xFFA5B4FC),
            accentInk = Color(0xFF38BDF8),
            glowPrimary = Color(0xFF38BDF8),
            glowSecondary = Color(0xFFFACC15),
            isLightSurface = false
        )
    }
}

private fun DrawScope.drawThemeSplashBackdrop(
    theme: UiTheme,
    isLight: Boolean,
    progress: Float,
    accent: Color,
    secondary: Color
) {
    val p = progress.coerceIn(0f, 1f)
    val cx = size.width / 2f
    val cy = size.height / 2f
    val minDim = size.minDimension

    when (theme) {
        UiTheme.AMOLED_STEALTH -> {
            // Tactical stealth radar concentric rings + rotating sweep wedge + scanline
            for (i in 1..4) {
                val radius = minDim * (0.14f * i + p * 0.05f)
                drawCircle(
                    color = accent.copy(alpha = (0.16f - i * 0.03f).coerceAtLeast(0.03f)),
                    radius = radius,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }
            val sweepAngle = -90f + p * 360f
            rotate(degrees = sweepAngle, pivot = Offset(cx, cy)) {
                drawArc(
                    brush = Brush.sweepGradient(
                        0.0f to Color.Transparent,
                        0.72f to Color.Transparent,
                        0.96f to accent.copy(alpha = 0.22f * (1f - p * 0.35f)),
                        1.0f to Color.Transparent,
                        center = Offset(cx, cy)
                    ),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = true,
                    topLeft = Offset(cx - minDim * 0.45f, cy - minDim * 0.45f),
                    size = Size(minDim * 0.90f, minDim * 0.90f)
                )
            }
            val scanY = size.height * (0.18f + 0.64f * p)
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, accent.copy(alpha = 0.28f), Color.Transparent)
                ),
                start = Offset(0f, scanY),
                end = Offset(size.width, scanY),
                strokeWidth = 1.4.dp.toPx()
            )
        }
        UiTheme.MATERIAL_YOU -> {
            // Expanding tonal concentric waves + gentle breathing aura ring
            for (i in 0..2) {
                val wave = ((p * 1.4f - i * 0.25f).coerceIn(0f, 1f))
                val radius = minDim * (0.16f + wave * 0.42f)
                val alpha = (1f - wave) * 0.24f
                drawCircle(
                    color = if (i % 2 == 0) accent.copy(alpha = alpha) else secondary.copy(alpha = alpha),
                    radius = radius,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.5.dp.toPx())
                )
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.14f),
                        secondary.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy * 0.92f),
                    radius = minDim * 0.56f
                ),
                radius = minDim * 0.56f,
                center = Offset(cx, cy * 0.92f)
            )
        }
        UiTheme.FRUTIGER_AERO -> {
            // Crystal sky prism diagonal specular sheen + floating lens bubbles
            val sheenX = size.width * (-0.3f + 1.6f * p)
            val sheenPath = Path().apply {
                moveTo(sheenX - size.width * 0.22f, 0f)
                lineTo(sheenX + size.width * 0.08f, 0f)
                lineTo(sheenX - size.width * 0.16f, size.height)
                lineTo(sheenX - size.width * 0.46f, size.height)
                close()
            }
            drawPath(
                path = sheenPath,
                color = Color.White.copy(alpha = if (isLight) 0.34f else 0.10f)
            )
            val bubbles = listOf(
                Triple(0.22f, 0.28f, 0.07f),
                Triple(0.78f, 0.24f, 0.09f),
                Triple(0.82f, 0.72f, 0.11f),
                Triple(0.18f, 0.76f, 0.08f)
            )
            bubbles.forEachIndexed { idx, (bx, by, br) ->
                val driftY = (by - p * (0.04f + idx * 0.01f)) * size.height
                val center = Offset(bx * size.width, driftY)
                val r = minDim * br
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isLight) 0.45f else 0.16f),
                            accent.copy(alpha = if (isLight) 0.16f else 0.10f),
                            Color.Transparent
                        ),
                        center = Offset(center.x - r * 0.3f, center.y - r * 0.3f),
                        radius = r
                    ),
                    radius = r,
                    center = center
                )
                drawCircle(
                    color = Color.White.copy(alpha = if (isLight) 0.50f else 0.18f),
                    radius = r,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }
        UiTheme.GTA_VI -> {
            // Sunset horizon glowing disc + rising synthwave scanlines + diagonal light streaks
            val horizonY = size.height * 0.56f
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFB86C).copy(alpha = 0.26f),
                        accent.copy(alpha = 0.22f),
                        Color.Transparent
                    )
                ),
                radius = minDim * (0.28f + 0.06f * p),
                center = Offset(cx, horizonY - minDim * 0.06f)
            )
            val lineCount = 12
            for (i in 0 until lineCount) {
                val frac = i / lineCount.toFloat()
                val y = horizonY + frac * (size.height * 0.44f)
                val alpha = (0.06f + frac * 0.10f) * (0.5f + 0.5f * p)
                drawLine(
                    color = secondary.copy(alpha = alpha),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = (1f + frac * 1.5f).dp.toPx()
                )
            }
            val streakOffset = (p * 1.2f - 0.1f) * size.width
            drawLine(
                color = accent.copy(alpha = 0.24f),
                start = Offset(streakOffset - 180f, size.height * 0.20f),
                end = Offset(streakOffset + 120f, size.height * 0.12f),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = secondary.copy(alpha = 0.24f),
                start = Offset(size.width - streakOffset - 120f, size.height * 0.80f),
                end = Offset(size.width - streakOffset + 180f, size.height * 0.72f),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        UiTheme.CHRISTMAS_PINE -> {
            // Warm champagne glow + softly falling winter snowflakes
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.18f),
                        secondary.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy * 0.88f),
                    radius = minDim * 0.55f
                ),
                radius = minDim * 0.55f,
                center = Offset(cx, cy * 0.88f)
            )
            for (i in 0 until 18) {
                val xFrac = ((i * 37 + 13) % 100) / 100f
                val startY = ((i * 53 + 7) % 100) / 100f
                val speed = 0.16f + (i % 4) * 0.05f
                val yFrac = (startY + p * speed) % 1f
                val sway = sin((p * 2f * PI + i).toDouble()).toFloat() * 14f
                val r = (2.0f + (i % 3) * 1.2f).dp.toPx()
                val isGoldFlake = i % 5 == 0
                drawCircle(
                    color = (if (isGoldFlake) accent else Color.White).copy(alpha = 0.35f + (i % 3) * 0.15f),
                    radius = r,
                    center = Offset(xFrac * size.width + sway, yFrac * size.height)
                )
            }
        }
        UiTheme.STUDIO_SLATE -> {
            // Precision architectural grid + converging calibration crosshairs
            val gridAlpha = (0.04f + 0.05f * p) * (if (isLight) 1.5f else 1f)
            val gridColor = (if (isLight) Color(0xFF0F172A) else Color(0xFF94A3B8)).copy(alpha = gridAlpha)
            val step = 44.dp.toPx()
            var gx = cx % step
            while (gx < size.width) {
                drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 0.8.dp.toPx())
                gx += step
            }
            var gy = cy % step
            while (gy < size.height) {
                drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 0.8.dp.toPx())
                gy += step
            }
            val spread = minDim * (0.34f - 0.12f * p)
            val bracketLen = 18.dp.toPx()
            val bracketColor = accent.copy(alpha = 0.48f)
            val stroke = 2.dp.toPx()
            // Top-left, top-right, bottom-left, bottom-right precision brackets
            val corners = listOf(
                Offset(cx - spread, cy - spread) to Offset(1f, 1f),
                Offset(cx + spread, cy - spread) to Offset(-1f, 1f),
                Offset(cx - spread, cy + spread) to Offset(1f, -1f),
                Offset(cx + spread, cy + spread) to Offset(-1f, -1f)
            )
            corners.forEach { (pt, dir) ->
                drawLine(bracketColor, pt, Offset(pt.x + dir.x * bracketLen, pt.y), strokeWidth = stroke)
                drawLine(bracketColor, pt, Offset(pt.x, pt.y + dir.y * bracketLen), strokeWidth = stroke)
            }
        }
        UiTheme.GALAXY -> {
            // Twinkling cosmic starfield + sweeping orbital comet arc
            for (i in 0 until 28) {
                val xFrac = ((i * 41 + 19) % 100) / 100f
                val yFrac = ((i * 67 + 11) % 100) / 100f
                val twinkle = 0.30f + 0.65f * ((sin((p * 3f * PI + i * 0.9f).toDouble()).toFloat() + 1f) * 0.5f)
                val starColor = when (i % 4) {
                    0 -> secondary
                    1 -> accent
                    else -> Color.White
                }
                drawCircle(
                    color = starColor.copy(alpha = twinkle * 0.65f),
                    radius = (1.2f + (i % 3) * 0.8f).dp.toPx(),
                    center = Offset(xFrac * size.width, yFrac * size.height)
                )
            }
            val orbitRadius = minDim * 0.34f
            drawCircle(
                color = accent.copy(alpha = 0.16f),
                radius = orbitRadius,
                center = Offset(cx, cy),
                style = Stroke(width = 1.2.dp.toPx())
            )
            val cometAngleDeg = -140f + p * 260f
            val cometRad = cometAngleDeg * (PI / 180.0)
            val cometX = cx + (cos(cometRad) * orbitRadius).toFloat()
            val cometY = cy + (sin(cometRad) * orbitRadius).toFloat()
            drawArc(
                brush = Brush.sweepGradient(
                    0f to Color.Transparent,
                    0.82f to Color.Transparent,
                    0.96f to secondary.copy(alpha = 0.55f),
                    1f to accent.copy(alpha = 0.90f),
                    center = Offset(cx, cy)
                ),
                startAngle = cometAngleDeg - 60f,
                sweepAngle = 60f,
                useCenter = false,
                topLeft = Offset(cx - orbitRadius, cy - orbitRadius),
                size = Size(orbitRadius * 2f, orbitRadius * 2f),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
            drawCircle(
                color = Color.White,
                radius = 4.dp.toPx(),
                center = Offset(cometX, cometY)
            )
        }
    }
}

@Composable
fun NamePromptModal(
    initialName: String,
    mascot: MascotUiState,
    mascotEyeFlow: StateFlow<MascotEyeState>? = null,
    onSelectLanguage: ((AppLanguage) -> Unit)? = null,
    onTapMascotFeedback: (() -> Unit)? = null,
    onSaveName: (String) -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var nameInput by remember { mutableStateOf(initialName.take(100)) }
    var hasUserEdited by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var tapBounce by remember { mutableStateOf(false) }

    LaunchedEffect(initialName) {
        if (!hasUserEdited && nameInput.isBlank() && initialName.isNotBlank()) {
            nameInput = initialName.take(100)
        }
    }

    LaunchedEffect(tapBounce) {
        if (tapBounce) {
            delay(220L)
            tapBounce = false
        }
    }

    val mascotScale by animateFloatAsState(
        targetValue = if (tapBounce) 1.12f else 1f,
        animationSpec = if (noAnim) tween(0) else spring(dampingRatio = 0.45f, stiffness = 420f),
        label = "nameIntroMascotScale"
    )
    val introMascot = remember(mascot) {
        mascot.copy(
            mood = MascotMood.WELCOME,
            urgentMood = null,
            activeTimePose = TimePhasePose.SPARKLE
        )
    }

    val submitName = {
        val cleaned = nameInput.trim()
        if (cleaned.isEmpty()) {
            errorMsg = lang.t("Masukkan nama panggilanmu terlebih dahulu.", "Please enter your name first.")
        } else {
            focusManager.clearFocus(force = true)
            keyboardController?.hide()
            onSaveName(cleaned)
        }
    }

    BackHandler { /* Name prompt requires entry */ }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF06080F),
                        Color(0xFF0A0E19),
                        Color(0xFF0D1220)
                    )
                )
            )
            .pointerInput(Unit) {
                detectTapGestures { }
            }
            .testTag("name_prompt_fullscreen")
    ) {
        // Subtle focused dark studio accent halo behind Pulse (cached Brush)
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val haloCenter = Offset(size.width * 0.5f, size.height * 0.27f)
                    val haloRadius = size.minDimension.coerceAtLeast(320f) * 0.62f
                    val haloBrush = Brush.radialGradient(
                        colors = listOf(
                            tokens.accentColor.copy(alpha = 0.19f),
                            tokens.accentColor.copy(alpha = 0.05f),
                            Color.Transparent
                        ),
                        center = haloCenter,
                        radius = haloRadius
                    )
                    onDrawBehind {
                        drawCircle(
                            brush = haloBrush,
                            center = haloCenter,
                            radius = haloRadius
                        )
                    }
                }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 22.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Brand mark + ID/EN toggle pills
            Row(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(tokens.adaptiveCircleOrBoxShape())
                            .background(tokens.accentColor)
                    )
                    Text(
                        text = "VELOLIFT · PULSE",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = Color(0xFF9FB0CC)
                    )
                }

                if (onSelectLanguage != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            Triple(AppLanguage.ID, "ID", "name_prompt_lang_id"),
                            Triple(AppLanguage.EN, "EN", "name_prompt_lang_en")
                        ).forEach { (option, shortCode, tag) ->
                            val selected = lang == option
                            Box(
                                modifier = Modifier
                                    .clip(tokens.adaptiveShape(999.dp))
                                    .background(
                                        if (selected) tokens.accentColor.copy(alpha = 0.22f)
                                        else Color(0xFF131A2B)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) tokens.accentColor else Color(0xFF28334D),
                                        shape = tokens.adaptiveShape(999.dp)
                                    )
                                    .clickable { onSelectLanguage(option) }
                                    .padding(horizontal = 13.dp, vertical = 7.dp)
                                    .testTag(tag),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = shortCode,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) tokens.accentColor else Color(0xFFB5C2D9)
                                )
                            }
                        }
                    }
                }
            }

            // Center Focused Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = mascotScale
                            scaleY = mascotScale
                        }
                        .clip(CircleShape)
                        .clickable {
                            tapBounce = true
                            onTapMascotFeedback?.invoke()
                        }
                        .testTag("name_prompt_mascot"),
                    contentAlignment = Alignment.Center
                ) {
                    MascotOrbFace(
                        mascot = introMascot,
                        eyeStateFlow = mascotEyeFlow,
                        size = 90.dp,
                        animActive = true
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Box(
                    modifier = Modifier
                        .clip(tokens.adaptiveShape(999.dp))
                        .background(tokens.accentColor.copy(alpha = 0.14f))
                        .border(1.dp, tokens.accentColor.copy(alpha = 0.36f), tokens.adaptiveShape(999.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = lang.t("PERKENALAN PERTAMA · PULSE", "FIRST INTRODUCTION · PULSE"),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = tokens.accentColor
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = lang.t("Hai! Siapa nama panggilanmu?", "Hi there! What should I call you?"),
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 26.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    color = Color(0xFFF4F7FF)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = lang.t(
                        "Sebelum kita menghitung jadwal latihan, gerakan, dan beban awal yang paling cocok buat tubuhmu, kenalan dulu yuk!",
                        "Before Pulse calculates your tailored split, exercises, and starting weights, let's get to know your name!"
                    ),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center,
                    color = Color(0xFFAAB7CF),
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(26.dp))

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = {
                        hasUserEdited = true
                        nameInput = it.take(100)
                        errorMsg = null
                    },
                    label = { Text(lang.t("Nama Panggilan", "Nickname / Display Name")) },
                    placeholder = { Text(lang.t("Contoh: Fathan", "e.g. Alex")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { submitName() }),
                    shape = tokens.inputShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tokens.accentColor,
                        unfocusedBorderColor = Color(0xFF2B3752),
                        focusedContainerColor = Color(0xFF0E1424),
                        unfocusedContainerColor = Color(0xFF0B101D),
                        focusedTextColor = Color(0xFFF4F7FF),
                        unfocusedTextColor = Color(0xFFF4F7FF),
                        focusedLabelColor = tokens.accentColor,
                        unfocusedLabelColor = Color(0xFF8FA0BE),
                        focusedPlaceholderColor = Color(0xFF5F6E8B),
                        unfocusedPlaceholderColor = Color(0xFF5F6E8B)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("name_prompt_input")
                )
            }

            // Sticky bottom primary action button
            Column(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (errorMsg != null) {
                    Text(
                        text = errorMsg ?: "",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = tokens.dangerColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("name_prompt_error")
                    )
                }
                IronPulseButton(
                    onClick = submitName,
                    shape = tokens.buttonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.accentColor,
                        contentColor = tokens.onAccentColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("name_prompt_submit_button")
                ) {
                    ThemedIcon(IronPulseIcon.CHECK, contentDescription = null, tint = tokens.onAccentColor, size = 19.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = lang.t("Mulai Kenalan & Hitung Jadwal", "Continue to Profile Setup"),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
fun CooldownAlertModal(
    cooldownSecondsFlow: StateFlow<Int>,
    exerciseName: String,
    setNumber: Int,
    bypassesRemaining: Int = 2,
    onBypass: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val cooldownRemaining by cooldownSecondsFlow.collectAsStateWithLifecycle()
    val progress = (cooldownRemaining.coerceIn(0, 30) / 30f)

    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .fluidModalEntrance(tokens.performance.noAnimations)
                .ironGlassSurface(
                    tokens = tokens,
                    borderOverride = tokens.warningColor.copy(alpha = 0.48f)
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ThemedIcon(IronPulseIcon.WARNING, contentDescription = null, tint = tokens.warningColor, size = 16.dp)
                Text(
                    text = lang.t("PENGAMAN SALAH KLIK · 30 DETIK", "ANTI-MISCLICK GUARD · 30S"),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.9.sp,
                    color = tokens.warningColor
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
            Box(modifier = Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 7.dp.toPx()
                    val inset = stroke * 0.5f
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    val arcTopLeft = Offset(inset, inset)
                    drawArc(
                        color = tokens.dividerColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(stroke)
                    )
                    drawArc(
                        color = tokens.warningColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$cooldownRemaining",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 40.sp,
                        color = tokens.accentTextColor
                    )
                    Text(
                        text = lang.t("d", "s"),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 15.sp,
                        color = tokens.palette.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = lang.t("Cegah Salah Klik Set!", "Hold On — Avoid Misclicks!"),
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = tokens.palette.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (bypassesRemaining > 0) {
                    lang.t(
                        "Jeda 30 detik menjaga keaslian set untuk Medali Bulanan pada \"$exerciseName\" Set #$setNumber. Sisa lewati sah sesi ini: $bypassesRemaining×.",
                        "This 30s guard keeps sets authentic for Monthly Medals on \"$exerciseName\" Set #$setNumber. Valid bypasses left this session: $bypassesRemaining×."
                    )
                } else {
                    lang.t(
                        "Kuota lewati sah sesi ini sudah habis. Set tetap tersimpan di catatan pribadi, namun tidak dihitung ke kuota Medali Bulanan.",
                        "Valid bypass quota reached for this session. This set still saves to your log, but won't count toward Monthly Medals."
                    )
                },
                fontSize = 13.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center,
                color = tokens.palette.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                IronPulseOutlinedButton(
                    onClick = onDismiss,
                    shape = tokens.buttonShape,
                    border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    ThemedIcon(IronPulseIcon.TIMER, contentDescription = null, tint = tokens.infoColor, size = 18.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(lang.t("Tunggu ($cooldownRemaining d)", "Wait (${cooldownRemaining}s)"), color = tokens.palette.onSurface)
                }

                IronPulseButton(
                    onClick = onBypass,
                    shape = tokens.buttonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (bypassesRemaining > 0) tokens.accentColor else tokens.warningColor,
                        contentColor = tokens.onAccentColor
                    ),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    ThemedIcon(IronPulseIcon.CHECK, contentDescription = null, tint = tokens.onAccentColor, size = 18.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (bypassesRemaining > 0) {
                            lang.t("Tetap Centang (Sisa $bypassesRemaining×)", "Confirm Anyway ($bypassesRemaining left)")
                        } else {
                            lang.t("Catat Saja (Non-Medali)", "Log Only (No Medal Credit)")
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun AboutDialog(onDismiss: () -> Unit) {
    val tokens = LocalIronPulseTokens.current

    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        AboutContentCards(
            wrapHeaderInCard = false,
            headerTrailing = {
                IconButton(onClick = onDismiss) {
                    ThemedIcon(IronPulseIcon.CLOSE, contentDescription = "Close", tint = tokens.palette.onSurfaceVariant, size = 20.dp)
                }
            },
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .fluidModalEntrance(tokens.performance.noAnimations)
                .ironGlassSurface(tokens)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        )
    }
}

@Composable
fun AboutContentCards(
    modifier: Modifier = Modifier,
    wrapHeaderInCard: Boolean = true,
    headerTrailing: (@Composable () -> Unit)? = null,
    updateState: AppUpdateState = AppUpdateState.Idle,
    onCheckOrOpenUpdate: (() -> Unit)? = null
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val context = LocalContext.current
    val appVersionLabel = remember(context) {
        val raw = runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull().orEmpty().ifBlank { "1.0.9" }
        "v${raw.replace('-', ' ')}"
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(if (wrapHeaderInCard) 12.dp else 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (wrapHeaderInCard) {
                        Modifier
                            .ironGlassSurface(tokens)
                            .padding(16.dp)
                    } else {
                        Modifier
                    }
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                ThemeBrandEmblem(
                    theme = tokens.uiTheme,
                    accentOverride = tokens.accentColor,
                    size = 44.dp
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    ThemeBrandWordmark(
                        theme = tokens.uiTheme,
                        accentColor = tokens.accentColor,
                        fontSize = 19.sp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "About Velolift",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.palette.onSurfaceVariant
                        )
                        Text(
                            text = appVersionLabel,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Monospace,
                            color = tokens.accentColor
                        )
                    }
                }
            }
            headerTrailing?.invoke()
        }

        if (onCheckOrOpenUpdate != null) {
            val statusLabel = when (updateState) {
                is AppUpdateState.Checking -> lang.t("Memeriksa Pembaruan...", "Checking for Updates...")
                is AppUpdateState.Available -> lang.t(
                    "Update v${updateState.release.versionName} Tersedia",
                    "Update v${updateState.release.versionName} Available"
                )
                is AppUpdateState.Downloading -> lang.t("Mengunduh Update...", "Downloading Update...")
                is AppUpdateState.ReadyToInstall -> lang.t(
                    "Siap Pasang v${updateState.release.versionName}",
                    "Ready to Install v${updateState.release.versionName}"
                )
                is AppUpdateState.NeedsInstallPermission -> lang.t(
                    "Izinkan & Pasang Update",
                    "Allow & Install Update"
                )
                is AppUpdateState.UpToDate -> lang.t("Versi Sudah Terbaru", "Up to Date")
                else -> lang.t("Cek Pembaruan Aplikasi", "Check for App Updates")
            }
            val highlightUpdate = updateState is AppUpdateState.Available ||
                updateState is AppUpdateState.ReadyToInstall ||
                updateState is AppUpdateState.NeedsInstallPermission
            IronPulseTonalSurface(
                onClick = onCheckOrOpenUpdate,
                shape = tokens.buttonShape,
                baseColor = if (highlightUpdate) tokens.accentColor.copy(alpha = 0.16f) else tokens.wellBg,
                border = if (highlightUpdate) BorderStroke(1.dp, tokens.accentColor.copy(alpha = 0.65f)) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("about_check_update_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ThemedIcon(
                            icon = IronPulseIcon.UPDATE_DOWNLOAD,
                            contentDescription = null,
                            tint = if (highlightUpdate) tokens.accentTextColor else tokens.palette.onSurfaceVariant,
                            size = 18.dp
                        )
                        Text(
                            text = statusLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (highlightUpdate) tokens.accentTextColor else tokens.palette.onSurface
                        )
                    }
                    ThemedIcon(
                        icon = IronPulseIcon.CHEVRON_RIGHT,
                        contentDescription = null,
                        tint = tokens.mutedTextColor,
                        size = 18.dp
                    )
                }
            }
        }

        // Credits Box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .ironGlassSurface(tokens, subtle = !wrapHeaderInCard)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = lang.t("Kredit & Pembuat", "Credits & Creators"),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurface
            )
            HorizontalDivider(color = tokens.subtleBorderColor)
            AboutCreditRow(
                label = "scripter",
                value = "Fathan, and Artificial intelligence",
                valueColor = tokens.palette.onSurface
            )
            AboutCreditRow(
                label = "concept",
                value = "fathan.",
                valueColor = tokens.accentColor,
                mono = true
            )
        }

        // About the App Box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .ironGlassSurface(tokens, subtle = !wrapHeaderInCard)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = lang.t("Tentang Aplikasi", "About the App"),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurface
            )
            Text(
                text = lang.t(
                    "Velolift dirancang untuk membantu konsistensi jadwal latihan gym Anda setiap minggu, lengkap dengan alarm hari aktif, unggahan ringtone kustom, panduan daftar gerakan harian, catatan beban/set/repetisi, riwayat kalender sesi, serta timer istirahat antar set yang tersinkronisasi ke Cloud.",
                    "Velolift is built to keep your weekly gym schedule consistent—featuring daily workout alarms, custom ringtones, daily movement plans, weight/set/rep logging, a workout history calendar, and cloud-synced rest timers."
                ),
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = tokens.palette.onSurfaceVariant
            )
            HorizontalDivider(color = tokens.subtleBorderColor)
            Text(
                text = listOf(
                    lang.t("Jadwal Mingguan", "Weekly Schedule"),
                    lang.t("Kalender Riwayat", "History Calendar"),
                    lang.t("Ringtone Kustom", "Custom Ringtones"),
                    lang.t("Alarm Background Android", "Android Background Alarms")
                ).joinToString(" · "),
                fontSize = 11.5.sp,
                color = tokens.palette.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AboutCreditRow(
    label: String,
    value: String,
    valueColor: Color,
    mono: Boolean = false
) {
    val tokens = LocalIronPulseTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = tokens.palette.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = if (mono) FontFamily.Monospace else FontFamily.SansSerif,
            color = valueColor,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun ActiveAlarmOverlay(
    alarm: ActiveTestAlarmState,
    snoozeMinutes: Int,
    onStartWorkout: () -> Unit,
    onSnooze: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val infinite = rememberInfiniteTransition(label = "inAppAlarm")
    val pulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "pulse"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .fluidModalEntrance(disabledByPerf = tokens.performance.noAnimations)
                .background(tokens.canvasBg.copy(alpha = 0.96f))
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = lang.t("SIMULASI ALARM LATIHAN", "WORKOUT ALARM PREVIEW"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.8.sp,
                        color = tokens.accentColor
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = alarm.timeLabel,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 44.sp,
                        color = tokens.palette.onSurface
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(144.dp)
                            .scale(if (tokens.performance.noAnimations) 1f else pulse)
                            .background(tokens.accentColor.copy(alpha = 0.16f), tokens.adaptiveCircleOrBoxShape()),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(98.dp)
                                .background(tokens.accentColor, tokens.adaptiveCircleOrBoxShape()),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                icon = IronPulseIcon.ALARM,
                                contentDescription = null,
                                tint = tokens.onAccentColor,
                                size = 46.dp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = alarm.focusTitle,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.palette.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    IronPulseTonalSurface(
                        shape = tokens.adaptiveShape(999.dp),
                        baseColor = tokens.palette.surfaceContainerHigh,
                        border = BorderStroke(1.dp, tokens.surfaceBorderColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ThemedIcon(IronPulseIcon.MUSIC, contentDescription = null, tint = tokens.accentColor, size = 14.dp)
                            Text(alarm.ringtoneName, fontSize = 12.sp, color = tokens.palette.onSurface)
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IronPulseButton(
                        onClick = onStartWorkout,
                        shape = tokens.buttonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.accentColor,
                            contentColor = tokens.onAccentColor
                        ),
                        modifier = Modifier.fillMaxWidth().height(54.dp)
                    ) {
                        ThemedIcon(IronPulseIcon.EXERCISES, contentDescription = null, tint = tokens.onAccentColor, size = 20.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(lang.t("Matikan & Mulai Latihan", "Dismiss & Start Workout"), fontWeight = FontWeight.Bold)
                    }
                    IronPulseOutlinedButton(
                        onClick = onSnooze,
                        shape = tokens.buttonShape,
                        border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        ThemedIcon(IronPulseIcon.SNOOZE, contentDescription = null, tint = tokens.palette.onSurface, size = 18.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (lang == AppLanguage.EN) "Snooze $snoozeMinutes Min" else "Tunda $snoozeMinutes Menit",
                            color = tokens.palette.onSurface
                        )
                    }
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(lang.t("Tutup", "Dismiss"), color = tokens.palette.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
