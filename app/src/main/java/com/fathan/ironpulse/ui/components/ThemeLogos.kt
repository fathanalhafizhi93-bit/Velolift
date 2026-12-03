package com.fathan.ironpulse.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.model.DayTimePhase
import com.fathan.ironpulse.model.UiTheme
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.MaterialYouColorEngine
import com.fathan.ironpulse.ui.viewmodel.AppTab
import kotlin.math.cos
import kotlin.math.sin

fun resolvePreviewAccentForTheme(
    theme: UiTheme,
    activeAccent: Color,
    timePhase: DayTimePhase = DayTimePhase.AFTERNOON
): Color = when (theme) {
    UiTheme.FRUTIGER_AERO -> MaterialYouColorEngine.parseColor(MaterialYouColorEngine.AERO_SKY_ACCENT)
    UiTheme.GTA_VI -> MaterialYouColorEngine.parseColor(MaterialYouColorEngine.VICE_MAGENTA_ACCENT)
    UiTheme.AMOLED_STEALTH -> if (activeAccent == MaterialYouColorEngine.parseColor(MaterialYouColorEngine.DEFAULT_ACCENT_COLOR)) {
        MaterialYouColorEngine.parseColor(MaterialYouColorEngine.AMOLED_STEALTH_CYAN_ACCENT)
    } else {
        activeAccent
    }
    UiTheme.MATERIAL_YOU -> activeAccent
}

@Composable
fun ThemeBrandEmblem(
    theme: UiTheme,
    accentOverride: Color? = null,
    size: Dp = 32.dp,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val accent = accentOverride ?: resolvePreviewAccentForTheme(theme, tokens.accentColor, tokens.timePhase)

    Canvas(
        modifier = modifier
            .size(size)
            .testTag("theme_brand_emblem_${theme.wireValue}")
    ) {
        when (theme) {
            UiTheme.MATERIAL_YOU -> drawMaterialYouEmblem(accent)
            UiTheme.AMOLED_STEALTH -> drawAmoledStealthEmblem(accent)
            UiTheme.FRUTIGER_AERO -> drawFrutigerAeroEmblem()
            UiTheme.GTA_VI -> drawGtaViEmblem()
        }
    }
}

private fun DrawScope.drawMaterialYouEmblem(accent: Color) {
    val w = size.width
    val h = size.height
    val corner = w * 0.34f

    // M3 Tonal Soft Squircle Container
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(accent.copy(alpha = 0.28f), accent.copy(alpha = 0.12f)),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        ),
        cornerRadius = CornerRadius(corner, corner)
    )
    // Layered M3 inner tonal pill shape
    drawRoundRect(
        color = accent.copy(alpha = 0.22f),
        topLeft = Offset(w * 0.14f, h * 0.14f),
        size = Size(w * 0.72f, h * 0.72f),
        cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
    )
    // Crisp soft outer tonal stroke
    drawRoundRect(
        color = accent.copy(alpha = 0.75f),
        topLeft = Offset(w * 0.04f, h * 0.04f),
        size = Size(w * 0.92f, h * 0.92f),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = w * 0.055f)
    )
    // Crisp Velolift kinetic lift chevron + terminal lift dot
    val vLift = Path().apply {
        moveTo(w * 0.23f, h * 0.34f)
        lineTo(w * 0.43f, h * 0.69f)
        lineTo(w * 0.60f, h * 0.36f)
        lineTo(w * 0.60f, h * 0.67f)
        lineTo(w * 0.78f, h * 0.67f)
    }
    drawPath(
        path = vLift,
        color = accent,
        style = Stroke(width = w * 0.095f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.92f),
        radius = w * 0.06f,
        center = Offset(w * 0.78f, h * 0.35f)
    )
}

private fun DrawScope.drawAmoledStealthEmblem(accent: Color) {
    val w = size.width
    val h = size.height

    // True pitch-black OLED base
    drawRoundRect(
        color = Color(0xFF000000),
        cornerRadius = CornerRadius(w * 0.22f, w * 0.22f)
    )

    // Tactical 4-corner micro brackets
    val pad = w * 0.08f
    val arm = w * 0.18f
    val bracketStroke = Stroke(width = w * 0.052f, cap = StrokeCap.Square)
    val bracketColor = accent.copy(alpha = 0.55f)
    // Top-left
    drawLine(bracketColor, Offset(pad, pad + arm), Offset(pad, pad), bracketStroke.width)
    drawLine(bracketColor, Offset(pad, pad), Offset(pad + arm, pad), bracketStroke.width)
    // Top-right
    drawLine(bracketColor, Offset(w - pad - arm, pad), Offset(w - pad, pad), bracketStroke.width)
    drawLine(bracketColor, Offset(w - pad, pad), Offset(w - pad, pad + arm), bracketStroke.width)
    // Bottom-left
    drawLine(bracketColor, Offset(pad, h - pad - arm), Offset(pad, h - pad), bracketStroke.width)
    drawLine(bracketColor, Offset(pad, h - pad), Offset(pad + arm, h - pad), bracketStroke.width)
    // Bottom-right
    drawLine(bracketColor, Offset(w - pad - arm, h - pad), Offset(w - pad, h - pad), bracketStroke.width)
    drawLine(bracketColor, Offset(w - pad, h - pad - arm), Offset(w - pad, h - pad), bracketStroke.width)

    // Crisp wireframe diamond reticle
    val diamond = Path().apply {
        moveTo(w * 0.50f, h * 0.13f)
        lineTo(w * 0.87f, h * 0.50f)
        lineTo(w * 0.50f, h * 0.87f)
        lineTo(w * 0.13f, h * 0.50f)
        close()
    }
    drawPath(
        path = diamond,
        color = accent,
        style = Stroke(width = w * 0.05f, join = StrokeJoin.Miter)
    )

    // Ultra-crisp wireframe telemetry pulse
    val wave = Path().apply {
        moveTo(w * 0.25f, h * 0.50f)
        lineTo(w * 0.39f, h * 0.50f)
        lineTo(w * 0.46f, h * 0.32f)
        lineTo(w * 0.54f, h * 0.68f)
        lineTo(w * 0.61f, h * 0.50f)
        lineTo(w * 0.75f, h * 0.50f)
    }
    drawPath(
        path = wave,
        color = Color.White,
        style = Stroke(width = w * 0.055f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawFrutigerAeroEmblem() {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val r = w * 0.46f

    // 3D Glossy Aqua Glass Sphere Base
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFF7CE8FF),
                0.52f to Color(0xFF00A8F0),
                0.86f to Color(0xFF0068B5),
                1.0f to Color(0xFF004C8C)
            ),
            center = Offset(cx * 0.92f, cy * 0.80f),
            radius = r * 1.15f
        ),
        radius = r,
        center = Offset(cx, cy)
    )
    // Fresh Aero leaf-green lower inner glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x994ADE80), Color.Transparent),
            center = Offset(cx * 1.05f, cy * 1.48f),
            radius = r * 0.85f
        ),
        radius = r,
        center = Offset(cx, cy)
    )
    // Iconic Y2K Curved Upper Gel Specular Dome
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = 0.88f), Color.White.copy(alpha = 0.08f))
        ),
        topLeft = Offset(cx - r * 0.68f, cy - r * 0.88f),
        size = Size(r * 1.36f, r * 0.82f)
    )
    // Luminous White + Mint Aero Pulse Wave inside glass orb
    val pulse = Path().apply {
        moveTo(w * 0.22f, h * 0.55f)
        lineTo(w * 0.37f, h * 0.55f)
        lineTo(w * 0.46f, h * 0.34f)
        lineTo(w * 0.55f, h * 0.69f)
        lineTo(w * 0.64f, h * 0.49f)
        lineTo(w * 0.78f, h * 0.49f)
    }
    drawPath(
        path = pulse,
        color = Color(0xFF86EFAC).copy(alpha = 0.65f),
        style = Stroke(width = w * 0.13f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawPath(
        path = pulse,
        color = Color.White,
        style = Stroke(width = w * 0.072f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    // Tiny glossy bubble glint
    drawCircle(
        color = Color.White.copy(alpha = 0.92f),
        radius = w * 0.055f,
        center = Offset(w * 0.72f, h * 0.29f)
    )
    // Crystal white outer glass rim
    drawCircle(
        color = Color.White.copy(alpha = 0.85f),
        radius = r,
        center = Offset(cx, cy),
        style = Stroke(width = w * 0.048f)
    )
}

private fun DrawScope.drawGtaViEmblem() {
    val w = size.width
    val h = size.height
    val corner = w * 0.24f

    // Vice twilight gradient container
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF1A0736), Color(0xFF330C4E), Color(0xFF0A1D3D)),
            start = Offset.Zero,
            end = Offset(w, h)
        ),
        cornerRadius = CornerRadius(corner, corner)
    )
    // Neon sunset disc behind silhouette
    drawCircle(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFFB84D), Color(0xFFFF3B9A))
        ),
        radius = w * 0.25f,
        center = Offset(w * 0.50f, h * 0.44f)
    )
    // Retro scan stripes across sunset disc
    drawLine(Color(0xFF1E0838), Offset(w * 0.24f, h * 0.48f), Offset(w * 0.76f, h * 0.48f), w * 0.042f)
    drawLine(Color(0xFF1E0838), Offset(w * 0.26f, h * 0.58f), Offset(w * 0.74f, h * 0.58f), w * 0.048f)

    // Palm silhouette trunk + 3 fronds
    val trunk = Path().apply {
        moveTo(w * 0.58f, h * 0.86f)
        quadraticBezierTo(w * 0.56f, h * 0.62f, w * 0.64f, h * 0.42f)
    }
    drawPath(trunk, Color(0xFF070212), style = Stroke(width = w * 0.075f, cap = StrokeCap.Round))
    val frondLeft = Path().apply {
        moveTo(w * 0.64f, h * 0.43f)
        quadraticBezierTo(w * 0.46f, h * 0.30f, w * 0.32f, h * 0.42f)
    }
    val frondMid = Path().apply {
        moveTo(w * 0.64f, h * 0.43f)
        quadraticBezierTo(w * 0.58f, h * 0.22f, w * 0.72f, h * 0.20f)
    }
    val frondRight = Path().apply {
        moveTo(w * 0.64f, h * 0.43f)
        quadraticBezierTo(w * 0.78f, h * 0.34f, w * 0.86f, h * 0.49f)
    }
    drawPath(frondLeft, Color(0xFF070212), style = Stroke(width = w * 0.06f, cap = StrokeCap.Round))
    drawPath(frondMid, Color(0xFF070212), style = Stroke(width = w * 0.06f, cap = StrokeCap.Round))
    drawPath(frondRight, Color(0xFF070212), style = Stroke(width = w * 0.055f, cap = StrokeCap.Round))

    // Vice neon pulse wave across bottom foreground
    val pulse = Path().apply {
        moveTo(w * 0.16f, h * 0.72f)
        lineTo(w * 0.32f, h * 0.72f)
        lineTo(w * 0.40f, h * 0.56f)
        lineTo(w * 0.49f, h * 0.81f)
        lineTo(w * 0.58f, h * 0.66f)
        lineTo(w * 0.84f, h * 0.66f)
    }
    drawPath(pulse, Color(0xFF00E5FF), style = Stroke(width = w * 0.07f, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Magenta-cyan neon rim
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFFF3B9A), Color(0xFF00E5FF)),
            start = Offset.Zero,
            end = Offset(w, h)
        ),
        topLeft = Offset(w * 0.03f, h * 0.03f),
        size = Size(w * 0.94f, h * 0.94f),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = w * 0.06f)
    )
}

@Composable
fun ThemeBrandWordmark(
    theme: UiTheme,
    accentColor: Color,
    fontSize: TextUnit = 21.sp,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val isAeroNight = tokens.isAeroNight
    val aeroOceanBrush = remember(isAeroNight) {
        if (isAeroNight) {
            Brush.verticalGradient(colors = listOf(Color(0xFFFFFFFF), Color(0xFFBAE6FD)))
        } else {
            Brush.verticalGradient(colors = listOf(Color(0xFF062A4D), Color(0xFF005A99)))
        }
    }
    val aeroAquaLeafBrush = remember(isAeroNight) {
        if (isAeroNight) {
            Brush.horizontalGradient(colors = listOf(Color(0xFF38BDF8), Color(0xFF2DD4BF), Color(0xFF6EE7B7)))
        } else {
            Brush.horizontalGradient(colors = listOf(Color(0xFF006EB8), Color(0xFF0284A8), Color(0xFF15803D)))
        }
    }

    val fontPack = remember(theme) { com.fathan.ironpulse.ui.theme.resolveThemeFontPack(theme) }
    val text = when (theme) {
        UiTheme.MATERIAL_YOU -> buildAnnotatedString {
            withStyle(SpanStyle(color = Color(0xFFF4F1F8), fontFamily = fontPack.displayFont, fontWeight = FontWeight.Bold)) {
                append("Velo")
            }
            withStyle(SpanStyle(color = accentColor, fontFamily = fontPack.displayFont, fontWeight = FontWeight.ExtraBold)) {
                append("lift")
            }
        }
        UiTheme.AMOLED_STEALTH -> buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = Color(0xFFFFFFFF),
                    fontFamily = fontPack.displayFont,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.25.sp
                )
            ) {
                append("VELO")
            }
            withStyle(
                SpanStyle(
                    color = accentColor,
                    fontFamily = fontPack.displayFont,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.25.sp
                )
            ) {
                append("_LIFT")
            }
        }
        UiTheme.FRUTIGER_AERO -> buildAnnotatedString {
            withStyle(
                SpanStyle(
                    brush = aeroOceanBrush,
                    fontFamily = fontPack.displayFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = (-0.4).sp
                )
            ) {
                append("Velo")
            }
            withStyle(
                SpanStyle(
                    brush = aeroAquaLeafBrush,
                    fontFamily = fontPack.displayFont,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.3).sp
                )
            ) {
                append("lift")
            }
        }
        UiTheme.GTA_VI -> buildAnnotatedString {
            withStyle(
                SpanStyle(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFFFFB84D), Color(0xFFFF3B9A))
                    ),
                    fontFamily = fontPack.displayFont,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.9.sp
                )
            ) {
                append("VELO")
            }
            withStyle(
                SpanStyle(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFFFF3B9A), Color(0xFF00E5FF))
                    ),
                    fontFamily = fontPack.displayFont,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 1.1.sp
                )
            ) {
                append("LIFT VI")
            }
        }
    }

    val effectiveSize = when (theme) {
        UiTheme.AMOLED_STEALTH -> (fontSize.value * 0.84f).sp
        UiTheme.GTA_VI -> (fontSize.value * 0.94f).sp
        UiTheme.MATERIAL_YOU, UiTheme.FRUTIGER_AERO -> fontSize
    }

    Text(
        text = text,
        fontSize = effectiveSize,
        fontFamily = fontPack.displayFont,
        maxLines = 1,
        modifier = modifier.testTag("theme_brand_wordmark_${theme.wireValue}")
    )
}

@Composable
fun ThemeBrandLockup(
    theme: UiTheme,
    accentColor: Color,
    emblemSize: Dp = 30.dp,
    fontSize: TextUnit = 21.sp,
    onClick: (() -> Unit)? = null,
    activeTab: AppTab? = null,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lockupShape = RoundedCornerShape(10.dp)
    val baseMod = modifier
        .clip(lockupShape)
        .then(
            if (onClick != null) {
                Modifier
                    .tactilePress(disabledByPerf = tokens.performance.noAnimations)
                    .clickable(onClick = onClick)
            } else {
                Modifier
            }
        )
        .padding(vertical = 3.dp, horizontal = 2.dp)
        .testTag("theme_brand_lockup_${theme.wireValue}")

    Row(
        modifier = baseMod,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ThemeBrandEmblem(theme = theme, accentOverride = accentColor, size = emblemSize)
        ThemeBrandWordmark(theme = theme, accentColor = accentColor, fontSize = fontSize)
    }
}

@Composable
fun ThemedPhaseLogoEmblem(
    timePhase: DayTimePhase,
    theme: UiTheme,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val accent = tokens.phaseTokens.accentBright
    val softAccent = tokens.phaseTokens.accent

    val containerShape = remember(theme) {
        when (theme) {
            UiTheme.MATERIAL_YOU -> RoundedCornerShape(18.dp)
            UiTheme.AMOLED_STEALTH -> RoundedCornerShape(10.dp)
            UiTheme.FRUTIGER_AERO -> CircleShape
            UiTheme.GTA_VI -> RoundedCornerShape(16.dp)
        }
    }

    val containerBg = when (theme) {
        UiTheme.MATERIAL_YOU -> softAccent.copy(alpha = 0.16f)
        UiTheme.AMOLED_STEALTH -> Color(0xFF000000)
        UiTheme.FRUTIGER_AERO -> Color.Transparent
        UiTheme.GTA_VI -> Color(0xFF1A0A33)
    }
    val containerBorder = when (theme) {
        UiTheme.MATERIAL_YOU -> softAccent.copy(alpha = 0.25f)
        UiTheme.AMOLED_STEALTH -> accent.copy(alpha = 0.72f)
        UiTheme.FRUTIGER_AERO -> Color.White.copy(alpha = 0.90f)
        UiTheme.GTA_VI -> Color(0xFF00E5FF).copy(alpha = 0.82f)
    }

    Box(
        modifier = modifier
            .size(52.dp)
            .clip(containerShape)
            .background(containerBg, containerShape)
            .border(1.2.dp, containerBorder, containerShape)
            .testTag("phase_emblem_${theme.wireValue}_${timePhase.name.lowercase()}"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(if (theme == UiTheme.FRUTIGER_AERO) 52.dp else 32.dp)) {
            when (theme) {
                UiTheme.MATERIAL_YOU -> drawMaterialYouPhase(timePhase, accent, softAccent)
                UiTheme.AMOLED_STEALTH -> drawAmoledStealthPhase(timePhase, accent)
                UiTheme.FRUTIGER_AERO -> drawFrutigerAeroPhase(timePhase)
                UiTheme.GTA_VI -> drawGtaViPhase(timePhase)
            }
        }
    }
}

private fun DrawScope.drawGtaViPhase(phase: DayTimePhase) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    when (phase) {
        DayTimePhase.MORNING, DayTimePhase.AFTERNOON -> {
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFB84D), Color(0xFFFF3B9A))
                ),
                radius = w * 0.32f,
                center = Offset(cx, cy)
            )
            drawLine(Color(0xFF1A0A33), Offset(w * 0.18f, h * 0.58f), Offset(w * 0.82f, h * 0.58f), 2.2.dp.toPx())
            drawLine(Color(0xFF00E5FF), Offset(w * 0.14f, h * 0.74f), Offset(w * 0.86f, h * 0.74f), 1.8.dp.toPx(), StrokeCap.Round)
        }
        DayTimePhase.NIGHT -> {
            drawCrescentPath(Color(0xFFFF3B9A))
            drawCircle(Color(0xFF00E5FF), 2.5.dp.toPx(), Offset(w * 0.74f, h * 0.26f))
            drawCircle(Color(0xFFFFB84D), 1.8.dp.toPx(), Offset(w * 0.24f, h * 0.28f))
        }
    }
}

private fun DrawScope.drawMaterialYouPhase(phase: DayTimePhase, accent: Color, soft: Color) {
    val w = size.width
    val h = size.height
    when (phase) {
        DayTimePhase.MORNING -> {
            val cx = w * 0.5f
            val hy = h * 0.72f
            val r = w * 0.27f
            drawArc(soft.copy(alpha = 0.35f), 180f, 180f, true, Offset(cx - r * 1.3f, hy - r * 1.3f), Size(r * 2.6f, r * 2.6f))
            drawArc(accent, 180f, 180f, true, Offset(cx - r, hy - r), Size(r * 2f, r * 2f))
            drawLine(soft, Offset(w * 0.14f, hy + 2.5.dp.toPx()), Offset(w * 0.86f, hy + 2.5.dp.toPx()), 3.dp.toPx(), cap = StrokeCap.Round)
        }
        DayTimePhase.AFTERNOON -> {
            val cx = w * 0.5f
            val cy = h * 0.5f
            // M3 scalloped sun petals
            for (i in 0 until 8) {
                val a = Math.toRadians((i * 45).toDouble())
                drawCircle(
                    color = soft.copy(alpha = 0.42f),
                    radius = w * 0.11f,
                    center = Offset((cx + w * 0.28f * cos(a)).toFloat(), (cy + w * 0.28f * sin(a)).toFloat())
                )
            }
            drawCircle(color = accent, radius = w * 0.24f, center = Offset(cx, cy))
        }
        DayTimePhase.NIGHT -> {
            drawCircle(color = soft.copy(alpha = 0.22f), radius = w * 0.38f, center = Offset(w * 0.48f, h * 0.52f))
            drawCrescentPath(accent)
            drawCircle(color = accent, radius = 2.4.dp.toPx(), center = Offset(w * 0.75f, h * 0.27f))
        }
    }
}

private fun DrawScope.drawAmoledStealthPhase(phase: DayTimePhase, accent: Color) {
    val w = size.width
    val h = size.height
    val wire = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    when (phase) {
        DayTimePhase.MORNING -> {
            val cx = w * 0.5f
            val hy = h * 0.72f
            val r = w * 0.25f
            drawArc(accent, 180f, 180f, false, Offset(cx - r, hy - r), Size(r * 2f, r * 2f), style = wire)
            drawLine(Color.White.copy(alpha = 0.85f), Offset(w * 0.14f, hy), Offset(w * 0.86f, hy), 1.8.dp.toPx(), cap = StrokeCap.Round)
            drawLine(accent, Offset(cx, h * 0.18f), Offset(cx, h * 0.30f), 1.8.dp.toPx(), cap = StrokeCap.Round)
        }
        DayTimePhase.AFTERNOON -> {
            val cx = w * 0.5f
            val cy = h * 0.5f
            drawCircle(accent, w * 0.20f, Offset(cx, cy), style = wire)
            for (i in 0 until 4) {
                val a = Math.toRadians((i * 90).toDouble())
                drawLine(
                    color = Color.White.copy(alpha = 0.9f),
                    start = Offset((cx + w * 0.29f * cos(a)).toFloat(), (cy + w * 0.29f * sin(a)).toFloat()),
                    end = Offset((cx + w * 0.43f * cos(a)).toFloat(), (cy + w * 0.43f * sin(a)).toFloat()),
                    strokeWidth = 1.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
        DayTimePhase.NIGHT -> {
            val moonPath = buildCrescentPath()
            drawPath(moonPath, color = accent, style = wire)
            drawLine(Color.White, Offset(w * 0.74f, h * 0.20f), Offset(w * 0.74f, h * 0.34f), 1.5.dp.toPx(), cap = StrokeCap.Round)
            drawLine(Color.White, Offset(w * 0.67f, h * 0.27f), Offset(w * 0.81f, h * 0.27f), 1.5.dp.toPx(), cap = StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawFrutigerAeroPhase(phase: DayTimePhase) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val r = w * 0.48f

    // 3D Glossy Sky Weather Orb per phase
    val sphereBrush = when (phase) {
        DayTimePhase.MORNING -> Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFFFFF4B8),
                0.48f to Color(0xFF4CC9F0),
                0.88f to Color(0xFF0088D1),
                1.0f to Color(0xFF005F99)
            ),
            center = Offset(cx * 0.85f, cy * 0.78f),
            radius = r * 1.15f
        )
        DayTimePhase.AFTERNOON -> Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFFA6F2FF),
                0.50f to Color(0xFF00A8F0),
                0.88f to Color(0xFF0072C6),
                1.0f to Color(0xFF004F91)
            ),
            center = Offset(cx * 0.85f, cy * 0.75f),
            radius = r * 1.15f
        )
        DayTimePhase.NIGHT -> Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFF60A5FA),
                0.55f to Color(0xFF1D4ED8),
                0.90f to Color(0xFF1E3A8A),
                1.0f to Color(0xFF0F172A)
            ),
            center = Offset(cx * 0.88f, cy * 0.76f),
            radius = r * 1.15f
        )
    }
    drawCircle(brush = sphereBrush, radius = r, center = Offset(cx, cy))

    // Lower fresh green/aqua wave bounce inside glass orb
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                if (phase == DayTimePhase.NIGHT) Color(0x6638BDF8) else Color(0x884ADE80),
                Color.Transparent
            ),
            center = Offset(cx, cy * 1.55f),
            radius = r * 0.85f
        ),
        radius = r,
        center = Offset(cx, cy)
    )

    // Phase icon inside glossy sphere
    when (phase) {
        DayTimePhase.MORNING -> {
            drawCircle(Color(0xFFFFE066), w * 0.16f, Offset(cx, h * 0.56f))
            val wave = Path().apply {
                moveTo(w * 0.14f, h * 0.67f)
                quadraticBezierTo(w * 0.34f, h * 0.59f, w * 0.52f, h * 0.66f)
                quadraticBezierTo(w * 0.70f, h * 0.73f, w * 0.86f, h * 0.64f)
            }
            drawPath(wave, Color.White.copy(alpha = 0.92f), style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round))
        }
        DayTimePhase.AFTERNOON -> {
            drawCircle(Color(0xFFFFF59D), w * 0.17f, Offset(cx, cy))
            drawCircle(Color.White.copy(alpha = 0.55f), w * 0.25f, Offset(cx, cy), style = Stroke(1.8.dp.toPx()))
            drawCircle(Color.White.copy(alpha = 0.72f), w * 0.06f, Offset(w * 0.72f, h * 0.68f))
        }
        DayTimePhase.NIGHT -> {
            val moon = Path().apply {
                moveTo(w * 0.56f, h * 0.24f)
                cubicTo(w * 0.35f, h * 0.26f, w * 0.26f, h * 0.52f, w * 0.40f, h * 0.70f)
                cubicTo(w * 0.51f, h * 0.82f, w * 0.71f, h * 0.78f, w * 0.77f, h * 0.64f)
                cubicTo(w * 0.58f, h * 0.69f, w * 0.46f, h * 0.55f, w * 0.49f, h * 0.39f)
                close()
            }
            drawPath(moon, Color(0xFFFEF08A))
            drawCircle(Color.White, 2.2.dp.toPx(), Offset(w * 0.70f, h * 0.34f))
        }
    }

    // Classic Y2K top glossy gel arc reflection
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = 0.82f), Color.White.copy(alpha = 0.06f))
        ),
        topLeft = Offset(cx - r * 0.66f, cy - r * 0.86f),
        size = Size(r * 1.32f, r * 0.76f)
    )
}

private fun DrawScope.buildCrescentPath(): Path {
    val w = size.width
    val h = size.height
    return Path().apply {
        moveTo(w * 0.58f, h * 0.16f)
        cubicTo(w * 0.31f, h * 0.18f, w * 0.20f, h * 0.52f, w * 0.38f, h * 0.75f)
        cubicTo(w * 0.52f, h * 0.90f, w * 0.77f, h * 0.84f, w * 0.84f, h * 0.67f)
        cubicTo(w * 0.61f, h * 0.73f, w * 0.45f, h * 0.55f, w * 0.49f, h * 0.35f)
        cubicTo(w * 0.51f, h * 0.26f, w * 0.55f, h * 0.20f, w * 0.58f, h * 0.16f)
        close()
    }
}

private fun DrawScope.drawCrescentPath(color: Color) {
    drawPath(buildCrescentPath(), color = color)
}
