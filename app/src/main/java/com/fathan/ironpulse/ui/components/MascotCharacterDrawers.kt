package com.fathan.ironpulse.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.fathan.ironpulse.model.MascotExpression
import com.fathan.ironpulse.model.UiTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun resolveMascotCharacterShape(theme: UiTheme): Shape = when (theme) {
    UiTheme.AMOLED_STEALTH -> GenericShape { size, _ ->
        val w = size.width
        val h = size.height
        val cx = w * 0.22f
        val cy = h * 0.20f
        moveTo(cx, 0f)
        lineTo(w - cx, 0f)
        lineTo(w, cy)
        lineTo(w, h - cy)
        lineTo(w - cx, h)
        lineTo(cx, h)
        lineTo(0f, h - cy)
        lineTo(0f, cy)
        close()
    }

    UiTheme.MATERIAL_YOU -> GenericShape { size, _ ->
        val w = size.width
        val h = size.height
        // Soft pillowy pebble blossom slightly broader at lower cheeks
        moveTo(w * 0.50f, h * 0.03f)
        cubicTo(w * 0.84f, h * 0.03f, w * 0.96f, h * 0.22f, w * 0.96f, h * 0.50f)
        cubicTo(w * 0.97f, h * 0.80f, w * 0.82f, h * 0.97f, w * 0.50f, h * 0.97f)
        cubicTo(w * 0.18f, h * 0.97f, w * 0.03f, h * 0.80f, w * 0.04f, h * 0.50f)
        cubicTo(w * 0.04f, h * 0.22f, w * 0.16f, h * 0.03f, w * 0.50f, h * 0.03f)
        close()
    }

    UiTheme.STUDIO_SLATE -> RoundedCornerShape(percent = 34)

    UiTheme.FRUTIGER_AERO -> GenericShape { size, _ ->
        val w = size.width
        val h = size.height
        // Y2K Aqua Hydro-Droplet silhouette
        moveTo(w * 0.50f, 0f)
        cubicTo(w * 0.62f, h * 0.14f, w * 0.97f, h * 0.38f, w * 0.97f, h * 0.64f)
        cubicTo(w * 0.97f, h * 0.88f, w * 0.77f, h, w * 0.50f, h)
        cubicTo(w * 0.23f, h, w * 0.03f, h * 0.88f, w * 0.03f, h * 0.64f)
        cubicTo(w * 0.03f, h * 0.38f, w * 0.38f, h * 0.14f, w * 0.50f, 0f)
        close()
    }

    UiTheme.CHRISTMAS_PINE -> GenericShape { size, _ ->
        val w = size.width
        val h = size.height
        // Cozy plump Snow-Guard face contour
        moveTo(w * 0.50f, h * 0.06f)
        cubicTo(w * 0.80f, h * 0.06f, w * 0.95f, h * 0.28f, w * 0.97f, h * 0.56f)
        cubicTo(w * 0.99f, h * 0.84f, w * 0.79f, h * 0.98f, w * 0.50f, h * 0.98f)
        cubicTo(w * 0.21f, h * 0.98f, w * 0.01f, h * 0.84f, w * 0.03f, h * 0.56f)
        cubicTo(w * 0.05f, h * 0.28f, w * 0.20f, h * 0.06f, w * 0.50f, h * 0.06f)
        close()
    }

    UiTheme.GTA_VI,
    UiTheme.GALAXY -> CircleShape
}

internal fun DrawScope.drawMascotOuterStage(
    theme: UiTheme,
    orbPalette: MascotOrbPalette,
    ringBorderColor: Color,
    isLightTheme: Boolean,
    noGlow: Boolean,
    orbitPhaseRad: Float,
    reactionRingProgress: Float,
    talkStateWeight: Float,
    talkAperture: Float,
    switchAuraProgress: Float,
    runAnim: Boolean
) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val maxSafeR = size.minDimension * 0.49f
    val r = size.minDimension * 0.46f
    val haloR = minOf(r * 1.06f, maxSafeR)
    val sw = 2.dp.toPx()

    when (theme) {
        UiTheme.AMOLED_STEALTH -> {
            if (!noGlow) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orbPalette.haloPrimary.copy(alpha = 0.24f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = haloR
                    ),
                    radius = haloR,
                    center = Offset(cx, cy)
                )
            }
            // Tactical laser targeting brackets at 4 quadrants
            val hud = orbPalette.haloPrimary.copy(alpha = 0.88f)
            val pad = size.minDimension * 0.04f
            val arm = size.minDimension * 0.14f
            drawLine(hud, Offset(pad, pad + arm), Offset(pad, pad), sw * 0.85f, StrokeCap.Square)
            drawLine(hud, Offset(pad, pad), Offset(pad + arm, pad), sw * 0.85f, StrokeCap.Square)
            drawLine(hud, Offset(size.width - pad - arm, pad), Offset(size.width - pad, pad), sw * 0.85f, StrokeCap.Square)
            drawLine(hud, Offset(size.width - pad, pad), Offset(size.width - pad, pad + arm), sw * 0.85f, StrokeCap.Square)
            drawLine(hud, Offset(pad, size.height - pad - arm), Offset(pad, size.height - pad), sw * 0.85f, StrokeCap.Square)
            drawLine(hud, Offset(pad, size.height - pad), Offset(pad + arm, size.height - pad), sw * 0.85f, StrokeCap.Square)
            drawLine(hud, Offset(size.width - pad - arm, size.height - pad), Offset(size.width - pad, size.height - pad), sw * 0.85f, StrokeCap.Square)
            drawLine(hud, Offset(size.width - pad, size.height - pad), Offset(size.width - pad, size.height - pad - arm), sw * 0.85f, StrokeCap.Square)
        }

        UiTheme.MATERIAL_YOU -> {
            if (!noGlow) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            orbPalette.haloPrimary.copy(alpha = if (isLightTheme) 0.22f else 0.30f),
                            orbPalette.haloSecondary.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = haloR
                    ),
                    radius = haloR,
                    center = Offset(cx, cy)
                )
            }
            // Organic pastel petal halo dots floating gently
            val dotR = size.minDimension * 0.032f
            val dAngle = if (runAnim) orbitPhaseRad * 0.45f else 0.3f
            for (i in 0 until 3) {
                val a = dAngle + (i * (2f * PI.toFloat() / 3f))
                val dx = cx + cos(a) * r * 0.98f
                val dy = cy + sin(a) * r * 0.98f
                drawCircle(ringBorderColor.copy(alpha = 0.65f), dotR, Offset(dx, dy))
            }
        }

        UiTheme.STUDIO_SLATE -> {
            if (!noGlow) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            orbPalette.haloPrimary.copy(alpha = if (isLightTheme) 0.10f else 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = haloR
                    ),
                    radius = haloR,
                    center = Offset(cx, cy)
                )
            }
            // Architectural blueprint calibration ticks around ring
            val tickColor = orbPalette.borderColor.copy(alpha = 0.65f)
            val tickLen = size.minDimension * 0.045f
            for (deg in listOf(0, 90, 180, 270)) {
                val rad = Math.toRadians(deg.toDouble())
                val x1 = cx + cos(rad).toFloat() * (r * 0.94f)
                val y1 = cy + sin(rad).toFloat() * (r * 0.94f)
                val x2 = cx + cos(rad).toFloat() * (r * 0.94f + tickLen)
                val y2 = cy + sin(rad).toFloat() * (r * 0.94f + tickLen)
                drawLine(tickColor, Offset(x1, y1), Offset(x2, y2), sw * 0.65f, StrokeCap.Round)
            }
        }

        UiTheme.FRUTIGER_AERO -> {
            if (!noGlow) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orbPalette.haloPrimary, orbPalette.haloSecondary, Color.Transparent),
                        center = Offset(cx, cy),
                        radius = haloR
                    ),
                    radius = haloR,
                    center = Offset(cx, cy)
                )
            }
            // Translucent floating soap/water satellite bubbles
            val bOff = if (runAnim) sin(orbitPhaseRad) * r * 0.06f else 0f
            drawCircle(Color.White.copy(alpha = 0.55f), r * 0.065f, Offset(cx - r * 0.84f, cy - r * 0.42f + bOff), style = Stroke(sw * 0.55f))
            drawCircle(Color.White.copy(alpha = 0.45f), r * 0.045f, Offset(cx + r * 0.86f, cy - r * 0.30f - bOff), style = Stroke(sw * 0.5f))
            drawCircle(Color(0xFF7DD3FC).copy(alpha = 0.60f), r * 0.04f, Offset(cx + r * 0.78f, cy + r * 0.62f + bOff))
        }

        UiTheme.GTA_VI -> {
            if (!noGlow) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x52FF5E97), Color(0x3022D3EE), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = haloR
                    ),
                    radius = haloR,
                    center = Offset(cx, cy)
                )
            }
            // Synthwave sunset horizontal stripe aura behind character
            val stripeW = r * 1.72f
            val stripeColor1 = Color(0xFFFFB067).copy(alpha = 0.34f)
            val stripeColor2 = Color(0xFFFF5E97).copy(alpha = 0.32f)
            drawLine(stripeColor1, Offset(cx - stripeW * 0.46f, cy + r * 0.25f), Offset(cx + stripeW * 0.46f, cy + r * 0.25f), sw * 1.1f, StrokeCap.Round)
            drawLine(stripeColor2, Offset(cx - stripeW * 0.38f, cy + r * 0.48f), Offset(cx + stripeW * 0.38f, cy + r * 0.48f), sw * 0.9f, StrokeCap.Round)
        }

        UiTheme.CHRISTMAS_PINE -> {
            if (!noGlow) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x48F4C452), Color(0x22E05A66), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = haloR
                    ),
                    radius = haloR,
                    center = Offset(cx, cy)
                )
            }
            val drift = if (runAnim) sin(orbitPhaseRad) * r * 0.04f else 0f
            drawCircle(Color(0xFFF4C452).copy(alpha = 0.90f), sw * 0.95f, Offset(cx - r * 0.80f, cy - r * 0.56f + drift))
            drawCircle(Color(0xFFD7F3EC).copy(alpha = 0.85f), sw * 0.80f, Offset(cx + r * 0.84f, cy - r * 0.32f - drift))
            drawCircle(Color(0xFFE05A66).copy(alpha = 0.78f), sw * 0.70f, Offset(cx - r * 0.76f, cy + r * 0.62f - drift))
        }

        UiTheme.GALAXY -> {
            if (!noGlow) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x508B5CF6), Color(0x3222D3EE), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = haloR
                    ),
                    radius = haloR,
                    center = Offset(cx, cy)
                )
            }
            // Tilted Saturn Back Ring Arc (behind character body!)
            withTransform({
                rotate(degrees = -22f, pivot = Offset(cx, cy))
            }) {
                drawArc(
                    color = Color(0xFFA78BFA).copy(alpha = 0.86f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 1.04f, cy - r * 0.30f),
                    size = Size(r * 2.08f, r * 0.60f),
                    style = Stroke(width = sw * 1.15f, cap = StrokeCap.Round)
                )
            }
            drawCircle(Color(0xFFF5F7FF).copy(alpha = 0.92f), sw * 0.70f, Offset(cx - r * 0.80f, cy - r * 0.64f))
            drawCircle(Color(0xFF22D3EE).copy(alpha = 0.86f), sw * 0.65f, Offset(cx + r * 0.82f, cy - r * 0.54f))
        }
    }

    if (!noGlow && reactionRingProgress > 0.005f && reactionRingProgress < 0.995f) {
        val rFade = (1f - reactionRingProgress).coerceIn(0f, 1f)
        drawCircle(
            color = orbPalette.expressionAccent.copy(alpha = rFade * 0.68f),
            radius = r * lerp(0.92f, 1.36f, reactionRingProgress),
            center = Offset(cx, cy),
            style = Stroke(width = sw * lerp(1.5f, 0.5f, reactionRingProgress))
        )
    }
    if (talkStateWeight > 0.02f) {
        val voicePulse = talkAperture.coerceIn(0f, 1f)
        drawCircle(
            color = orbPalette.expressionAccent.copy(alpha = talkStateWeight * lerp(0.18f, 0.54f, voicePulse)),
            radius = r * lerp(0.96f, 1.20f, voicePulse),
            center = Offset(cx, cy),
            style = Stroke(width = sw * lerp(0.8f, 1.55f, voicePulse))
        )
    }
    if (switchAuraProgress > 0.005f && switchAuraProgress < 0.995f) {
        val fade = (1f - switchAuraProgress).coerceIn(0f, 1f)
        val auraRadius = r * lerp(0.76f, 1.34f, switchAuraProgress)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    orbPalette.expressionAccent.copy(alpha = fade * 0.44f),
                    orbPalette.haloPrimary.copy(alpha = fade * 0.24f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = auraRadius
            ),
            radius = auraRadius,
            center = Offset(cx, cy)
        )
    }
}

internal fun DrawScope.drawMascotCharacterChassisBackdrop(
    theme: UiTheme,
    orbPalette: MascotOrbPalette,
    isLightTheme: Boolean,
    animPhase: Float,
    runAnim: Boolean,
    pathA: Path
) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val r = size.minDimension * 0.52f

    // Base volumetric 2.5D character shading per theme
    val baseGrad = when (theme) {
        UiTheme.GTA_VI -> Brush.linearGradient(
            colors = listOf(Color(0xFF4F1D5E), Color(0xFF7B2863), Color(0xFF1F1035)),
            start = Offset(w * 0.2f, 0f),
            end = Offset(w * 0.8f, h)
        )
        UiTheme.STUDIO_SLATE -> Brush.radialGradient(
            colorStops = if (isLightTheme) {
                arrayOf(0.0f to Color(0xFF323C4E), 0.62f to Color(0xFF202736), 1.0f to Color(0xFF131824))
            } else {
                arrayOf(0.0f to orbPalette.coreStart, 0.56f to orbPalette.coreMid, 1.0f to orbPalette.coreEnd)
            },
            center = Offset(cx * 0.78f, cy * 0.66f),
            radius = r * 1.18f
        )
        else -> Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to orbPalette.coreStart,
                0.56f to orbPalette.coreMid,
                1.0f to orbPalette.coreEnd
            ),
            center = Offset(cx * 0.78f, cy * 0.66f),
            radius = r * 1.18f
        )
    }
    drawRect(baseGrad)

    // Lower ambient bounce light
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(orbPalette.lowerBounce, Color.Transparent),
            center = Offset(cx * 1.04f, cy * 1.56f),
            radius = r * 0.90f
        )
    )

    // Character-specific internal textures & structural details
    when (theme) {
        UiTheme.AMOLED_STEALTH -> {
            // Precision OLED chamfered stealth core + recessed cyber scanline band
            val seamColor = orbPalette.expressionAccent.copy(alpha = 0.22f)
            drawLine(seamColor, Offset(w * 0.16f, h * 0.20f), Offset(w * 0.28f, h * 0.30f), w * 0.014f, StrokeCap.Round)
            drawLine(seamColor, Offset(w * 0.84f, h * 0.20f), Offset(w * 0.72f, h * 0.30f), w * 0.014f, StrokeCap.Round)
            drawLine(seamColor, Offset(w * 0.32f, h * 0.86f), Offset(w * 0.68f, h * 0.86f), w * 0.014f, StrokeCap.Round)
            drawRoundRect(
                color = Color(0xFF020409).copy(alpha = 0.88f),
                topLeft = Offset(w * 0.15f, h * 0.35f),
                size = Size(w * 0.70f, h * 0.185f),
                cornerRadius = CornerRadius(w * 0.06f)
            )
        }

        UiTheme.MATERIAL_YOU -> {
            // Soft concentric tonal velvet waves inside cushion medallion
            val wave1 = orbPalette.haloPrimary.copy(alpha = if (isLightTheme) 0.14f else 0.18f)
            val wave2 = orbPalette.haloSecondary.copy(alpha = if (isLightTheme) 0.10f else 0.14f)
            drawCircle(
                color = wave1,
                radius = w * 0.44f,
                center = Offset(w * 0.50f, h * 0.56f),
                style = Stroke(width = w * 0.030f)
            )
            drawCircle(
                color = wave2,
                radius = w * 0.34f,
                center = Offset(w * 0.50f, h * 0.60f),
                style = Stroke(width = w * 0.022f)
            )
        }

        UiTheme.STUDIO_SLATE -> {
            // Clean architectural studio bevel & subtle diagonal matte reflection (formal geometric)
            val bevelColor = (if (isLightTheme) Color(0xFF94A3B8) else orbPalette.borderColor).copy(alpha = 0.32f)
            drawRoundRect(
                color = bevelColor,
                topLeft = Offset(w * 0.08f, h * 0.08f),
                size = Size(w * 0.84f, h * 0.84f),
                cornerRadius = CornerRadius(w * 0.24f),
                style = Stroke(width = w * 0.018f)
            )
            drawLine(
                color = Color.White.copy(alpha = 0.10f),
                start = Offset(w * 0.20f, h * 0.14f),
                end = Offset(w * 0.48f, h * 0.14f),
                strokeWidth = w * 0.016f,
                cap = StrokeCap.Round
            )
        }

        UiTheme.FRUTIGER_AERO -> {
            // Internal rising translucent micro-bubbles inside the aqua hydro-droplet
            val rise = if (runAnim) (animPhase / (2f * PI.toFloat())) else 0.35f
            val b1Y = h * (0.86f - ((rise + 0.1f) % 1f) * 0.56f)
            val b2Y = h * (0.88f - ((rise + 0.55f) % 1f) * 0.52f)
            drawCircle(Color.White.copy(alpha = 0.24f), w * 0.045f, Offset(w * 0.22f, b1Y))
            drawCircle(Color(0xFFA5F3FC).copy(alpha = 0.28f), w * 0.032f, Offset(w * 0.78f, b2Y))
            // Y2K crisp droplet specular arch near upper curve
            drawOval(
                brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.46f), Color.Transparent)),
                topLeft = Offset(w * 0.28f, h * 0.12f),
                size = Size(w * 0.44f, h * 0.24f)
            )
        }

        UiTheme.GTA_VI -> {
            // Geometric Leonida sunset horizon strata lines & warm golden glow
            drawOval(
                brush = Brush.verticalGradient(listOf(Color.Transparent, Color(0x52FFB067))),
                topLeft = Offset(w * 0.12f, h * 0.54f),
                size = Size(w * 0.76f, h * 0.40f)
            )
            drawLine(Color(0xFFFFB067).copy(alpha = 0.26f), Offset(w * 0.18f, h * 0.70f), Offset(w * 0.82f, h * 0.70f), w * 0.016f, StrokeCap.Round)
            drawLine(Color(0xFF22D3EE).copy(alpha = 0.22f), Offset(w * 0.26f, h * 0.80f), Offset(w * 0.74f, h * 0.80f), w * 0.014f, StrokeCap.Round)
        }

        UiTheme.CHRISTMAS_PINE -> {
            // Subtle snowy frost sparkles inside winter guard face
            drawCircle(Color(0xFFD7F3EC).copy(alpha = 0.22f), w * 0.025f, Offset(w * 0.20f, h * 0.36f))
            drawCircle(Color(0xFFFDE68A).copy(alpha = 0.22f), w * 0.022f, Offset(w * 0.82f, h * 0.40f))
        }

        UiTheme.GALAXY -> {
            // Twinkling deep-space stardust speckles inside cosmic alien head
            val twinkle = if (runAnim) 0.35f + 0.55f * ((sin(animPhase * 2f) + 1f) * 0.5f) else 0.70f
            drawCircle(Color.White.copy(alpha = twinkle * 0.65f), w * 0.020f, Offset(w * 0.22f, h * 0.24f))
            drawCircle(Color(0xFF22D3EE).copy(alpha = twinkle * 0.60f), w * 0.022f, Offset(w * 0.76f, h * 0.20f))
            drawCircle(Color(0xFFE879F9).copy(alpha = 0.42f), w * 0.018f, Offset(w * 0.74f, h * 0.78f))
        }
    }

    // Universal 3D limb darkening rim
    drawRect(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.62f to Color.Transparent,
                0.92f to Color.Black.copy(alpha = 0.26f),
                1.0f to orbPalette.borderColor.copy(alpha = 0.30f)
            ),
            center = Offset(cx, cy),
            radius = r
        )
    )
}

@Composable
internal fun MascotCharacterAccessoryForeground(
    theme: UiTheme,
    orbPalette: MascotOrbPalette,
    phaseColor: Color,
    isLightTheme: Boolean,
    animPhase: Float,
    swayPhase: Float,
    runAnim: Boolean,
    isClosedEyeExpression: Boolean,
    expr: MascotExpression,
    pathA: Path,
    pathB: Path
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        when (theme) {
            UiTheme.AMOLED_STEALTH -> {
                // Sleek Geometric Visor Band Frame + Laser Scanline (no robot ears or antennae)
                val visorTop = h * 0.35f
                val visorH = h * 0.185f
                drawRoundRect(
                    color = phaseColor.copy(alpha = 0.78f),
                    topLeft = Offset(w * 0.15f, visorTop),
                    size = Size(w * 0.70f, visorH),
                    cornerRadius = CornerRadius(w * 0.06f),
                    style = Stroke(w * 0.024f)
                )
                if (runAnim && !isClosedEyeExpression) {
                    val scanProgress = (animPhase / (2f * PI.toFloat()))
                    val scanX = w * (0.19f + scanProgress * 0.62f)
                    drawLine(
                        color = phaseColor.copy(alpha = 0.38f),
                        start = Offset(scanX, visorTop + w * 0.02f),
                        end = Offset(scanX, visorTop + visorH - w * 0.02f),
                        strokeWidth = w * 0.020f,
                        cap = StrokeCap.Round
                    )
                }
            }

            UiTheme.MATERIAL_YOU -> {
                // Pure abstract layered tonal velvet arc accent around upper curve (no sprout/leaves)
                drawArc(
                    color = orbPalette.haloPrimary.copy(alpha = 0.42f),
                    startAngle = 215f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(-w * 0.06f, -h * 0.06f),
                    size = Size(w * 1.12f, h * 1.12f),
                    style = Stroke(width = w * 0.022f, cap = StrokeCap.Round)
                )
            }

            UiTheme.STUDIO_SLATE -> {
                // Formal minimal architectural hairline accent frame (no owl tufts, no spectacles, no beak)
                val studioHairline = if (isLightTheme) Color(0xFF475569).copy(alpha = 0.34f) else orbPalette.borderColor.copy(alpha = 0.38f)
                drawArc(
                    color = studioHairline,
                    startAngle = -55f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(-w * 0.06f, -h * 0.06f),
                    size = Size(w * 1.12f, h * 1.12f),
                    style = Stroke(width = w * 0.018f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = studioHairline,
                    startAngle = 125f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(-w * 0.06f, -h * 0.06f),
                    size = Size(w * 1.12f, h * 1.12f),
                    style = Stroke(width = w * 0.018f, cap = StrokeCap.Round)
                )
            }

            UiTheme.FRUTIGER_AERO -> {
                // Translucent Y2K Aqua Hydro-Droplet side winglets
                val finFill = Brush.verticalGradient(listOf(Color(0xFF7DD3FC), Color(0xFF0284C7)))
                pathA.reset()
                pathA.moveTo(w * 0.06f, h * 0.52f)
                pathA.cubicTo(-w * 0.09f, h * 0.44f, -w * 0.08f, h * 0.68f, w * 0.06f, h * 0.68f)
                pathA.close()
                drawPath(pathA, finFill)
                drawPath(pathA, Color.White.copy(alpha = 0.85f), style = Stroke(w * 0.020f, join = StrokeJoin.Round))

                pathB.reset()
                pathB.moveTo(w * 0.94f, h * 0.52f)
                pathB.cubicTo(w * 1.09f, h * 0.44f, w * 1.08f, h * 0.68f, w * 0.94f, h * 0.68f)
                pathB.close()
                drawPath(pathB, finFill)
                drawPath(pathB, Color.White.copy(alpha = 0.85f), style = Stroke(w * 0.020f, join = StrokeJoin.Round))
            }

            UiTheme.GTA_VI -> {
                // Geometric Leonida Sunset Solar Horizon Halo (no palm hair, no sunglasses, no gold chain)
                val rimPulse = if (runAnim) 0.55f + 0.30f * sin(animPhase * 1.5f) else 0.72f
                drawCircle(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFB067).copy(alpha = rimPulse), Color(0xFFFF5E97).copy(alpha = 0.82f), Color(0xFF22D3EE).copy(alpha = 0.80f))
                    ),
                    radius = w * 0.54f,
                    center = Offset(w * 0.50f, h * 0.50f),
                    style = Stroke(width = w * 0.022f)
                )
            }

            UiTheme.CHRISTMAS_PINE -> {
                // Crimson Winter Knit Beanie with Snow Trim & Pom-Pom
                pathA.reset()
                pathA.moveTo(w * 0.14f, h * 0.24f)
                pathA.cubicTo(w * 0.25f, -h * 0.05f, w * 0.56f, -h * 0.13f, w * 0.78f, -h * 0.01f)
                pathA.cubicTo(w * 0.87f, h * 0.04f, w * 0.89f, h * 0.12f, w * 0.85f, h * 0.24f)
                pathA.close()
                drawPath(
                    path = pathA,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFE63946), Color(0xFFB91C1C)),
                        start = Offset(w * 0.25f, -h * 0.04f),
                        end = Offset(w * 0.78f, h * 0.24f)
                    )
                )
                drawPath(pathA, Color(0xFFF4C452).copy(alpha = 0.60f), style = Stroke(w * 0.022f, join = StrokeJoin.Round))

                pathB.reset()
                pathB.moveTo(w * 0.10f, h * 0.24f)
                pathB.quadraticTo(w * 0.50f, h * 0.15f, w * 0.90f, h * 0.24f)
                drawPath(pathB, Color(0xFFEAFBF6), style = Stroke(h * 0.10f, cap = StrokeCap.Round))
                drawCircle(Color(0xFFF7FFFC), w * 0.085f, Offset(w * 0.85f, h * 0.03f))
                drawCircle(Color(0xFFF4C452), w * 0.032f, Offset(w * 0.70f, h * 0.18f))

                // Cozy Crimson & Gold Striped Scarf + Fluttering Tail
                pathA.reset()
                pathA.moveTo(w * 0.13f, h * 0.84f)
                pathA.quadraticTo(w * 0.50f, h * 0.97f, w * 0.87f, h * 0.84f)
                drawPath(pathA, Color(0xFFE63946), style = Stroke(h * 0.12f, cap = StrokeCap.Round))
                drawPath(pathA, Color(0xFFF4C452).copy(alpha = 0.80f), style = Stroke(w * 0.025f, cap = StrokeCap.Round))

                val tailWave = if (runAnim) sin(swayPhase * 1.4f) * w * 0.03f else 0f
                pathB.reset()
                pathB.moveTo(w * 0.66f, h * 0.88f)
                pathB.lineTo(w * 0.78f + tailWave, h * 1.04f)
                pathB.lineTo(w * 0.65f + tailWave, h * 1.05f)
                pathB.lineTo(w * 0.57f, h * 0.91f)
                pathB.close()
                drawPath(pathB, Color(0xFFDC2626))
                drawLine(Color(0xFFF4C452), Offset(w * 0.66f + tailWave, h * 1.01f), Offset(w * 0.76f + tailWave, h * 1.00f), w * 0.025f, StrokeCap.Round)

                // Cute Warm Carrot Button Nose cleanly between eyes and mouth
                pathA.reset()
                pathA.moveTo(w * 0.485f, h * 0.472f)
                pathA.lineTo(w * 0.56f, h * 0.498f)
                pathA.lineTo(w * 0.485f, h * 0.522f)
                pathA.close()
                drawPath(pathA, Color(0xFFFB923C))
            }

            UiTheme.GALAXY -> {
                // Cosmic Crescent / Starlight Alien Antennae
                drawLine(Color(0xFF22D3EE), Offset(w * 0.28f, h * 0.08f), Offset(w * 0.20f, -h * 0.07f), w * 0.028f, StrokeCap.Round)
                drawLine(Color(0xFFA78BFA), Offset(w * 0.72f, h * 0.08f), Offset(w * 0.80f, -h * 0.07f), w * 0.028f, StrokeCap.Round)
                drawCircle(Color(0xFFFDE68A), w * 0.044f, Offset(w * 0.20f, -h * 0.08f))
                drawCircle(Color(0xFF67E8F9), w * 0.044f, Offset(w * 0.80f, -h * 0.08f))

                // Foreground Tilted Saturn Planetary Ring Arc sweeping cleanly in front of lower body + Orbiting Moon!
                val c = Offset(w * 0.50f, h * 0.50f)
                val rx = w * 0.62f
                val ry = h * 0.18f
                withTransform({
                    rotate(degrees = -22f, pivot = c)
                }) {
                    drawArc(
                        brush = Brush.horizontalGradient(listOf(Color(0xFF22D3EE), Color(0xFFFDE68A), Color(0xFFA78BFA))),
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(c.x - rx, c.y - ry),
                        size = Size(rx * 2f, ry * 2f),
                        style = Stroke(width = w * 0.045f, cap = StrokeCap.Round)
                    )
                    val satAngle = if (runAnim) animPhase else 0.55f
                    if (sin(satAngle) >= -0.25f) {
                        val sx = c.x + cos(satAngle) * rx
                        val sy = c.y + sin(satAngle) * ry
                        drawCircle(Color.White, w * 0.048f, Offset(sx, sy))
                        drawCircle(Color(0xFF22D3EE).copy(alpha = 0.45f), w * 0.075f, Offset(sx, sy))
                    }
                }
            }
        }
    }
}
