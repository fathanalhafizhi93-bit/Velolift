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
import androidx.compose.ui.graphics.drawscope.rotate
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
import com.fathan.ironpulse.model.AppIconStyle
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
    UiTheme.CHRISTMAS_PINE -> MaterialYouColorEngine.parseColor(MaterialYouColorEngine.CHRISTMAS_GOLD_ACCENT)
    UiTheme.MATCHDAY_PITCH -> MaterialYouColorEngine.parseColor(MaterialYouColorEngine.MATCHDAY_NEON_GREEN_ACCENT)
    UiTheme.AMOLED_STEALTH -> if (activeAccent == MaterialYouColorEngine.parseColor(MaterialYouColorEngine.DEFAULT_ACCENT_COLOR)) {
        MaterialYouColorEngine.parseColor(MaterialYouColorEngine.AMOLED_STEALTH_CYAN_ACCENT)
    } else {
        activeAccent
    }
    UiTheme.STUDIO_SLATE -> {
        val defaultSlateHex = if (timePhase != DayTimePhase.NIGHT) {
            MaterialYouColorEngine.STUDIO_SLATE_LIGHT_ACCENT
        } else {
            MaterialYouColorEngine.STUDIO_SLATE_DARK_ACCENT
        }
        val activeHex = MaterialYouColorEngine.colorToHex(activeAccent)
        val builtInDefaults = setOf(
            MaterialYouColorEngine.DEFAULT_ACCENT_COLOR,
            MaterialYouColorEngine.AMOLED_STEALTH_CYAN_ACCENT,
            MaterialYouColorEngine.AERO_SKY_ACCENT,
            MaterialYouColorEngine.VICE_MAGENTA_ACCENT,
            MaterialYouColorEngine.CHRISTMAS_GOLD_ACCENT,
            MaterialYouColorEngine.MATCHDAY_NEON_GREEN_ACCENT,
            MaterialYouColorEngine.STUDIO_SLATE_LIGHT_ACCENT,
            MaterialYouColorEngine.STUDIO_SLATE_DARK_ACCENT
        )
        if (activeHex in builtInDefaults) {
            MaterialYouColorEngine.parseColor(defaultSlateHex)
        } else {
            activeAccent
        }
    }
    UiTheme.MATERIAL_YOU -> activeAccent
}

@Composable
fun UnifiedAppLogoCanvas(
    style: AppIconStyle,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(size)
            .testTag("unified_app_logo_${style.wireValue}")
    ) {
        drawUnifiedAppLogo(style)
    }
}

@Composable
fun ThemeBrandEmblem(
    theme: UiTheme,
    accentOverride: Color? = null,
    size: Dp = 32.dp,
    iconStyleOverride: AppIconStyle? = null,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val accent = accentOverride ?: resolvePreviewAccentForTheme(theme, tokens.accentColor, tokens.timePhase)

    Canvas(
        modifier = modifier
            .size(size)
            .testTag("theme_brand_emblem_${theme.wireValue}")
    ) {
        if (iconStyleOverride != null) {
            drawUnifiedAppLogo(iconStyleOverride)
        } else {
            when (theme) {
                UiTheme.MATERIAL_YOU -> drawMaterialYouEmblem(accent)
                UiTheme.STUDIO_SLATE -> drawStudioSlateEmblem(
                    accent = accent,
                    isLight = tokens.timePhase != DayTimePhase.NIGHT
                )
                UiTheme.AMOLED_STEALTH -> drawAmoledStealthEmblem(accent)
                UiTheme.FRUTIGER_AERO -> drawFrutigerAeroEmblem()
                UiTheme.GTA_VI -> drawGtaViEmblem()
                UiTheme.CHRISTMAS_PINE -> drawChristmasPineEmblem()
                UiTheme.MATCHDAY_PITCH -> drawMatchdayPitchEmblem()
            }
        }
    }
}

private data class AppLogoPalette(
    val bgStart: Color,
    val bgMid: Color,
    val bgEnd: Color,
    val borderStart: Color,
    val borderEnd: Color,
    val halo: Color,
    val contour: Color,
    val bar: Color,
    val barSheen: Color,
    val collar: Color,
    val outerCap: Color,
    val outerCapSheen: Color,
    val midPlate: Color,
    val midPlateSheen: Color,
    val innerPlate: Color,
    val innerPlateSheen: Color,
    val corePulse: Color,
    val glossTopDome: Boolean = false
)

private fun paletteForAppIcon(style: AppIconStyle): AppLogoPalette = when (style) {
    AppIconStyle.STEALTH_OBSIDIAN -> AppLogoPalette(
        bgStart = Color(0xFF0D1726),
        bgMid = Color(0xFF070C14),
        bgEnd = Color(0xFF000000),
        borderStart = Color(0xFF00E5FF),
        borderEnd = Color(0xFF0284C7),
        halo = Color(0x3300E5FF),
        contour = Color(0xFF05080F),
        bar = Color(0xFF94A3B8),
        barSheen = Color(0xFFE2E8F0),
        collar = Color(0xFF64748B),
        outerCap = Color(0xFF0284C7),
        outerCapSheen = Color(0xFF7DD3FC),
        midPlate = Color(0xFF00E5FF),
        midPlateSheen = Color(0xCCFFFFFF),
        innerPlate = Color(0xFF38BDF8),
        innerPlateSheen = Color(0x99E0F2FE),
        corePulse = Color(0xFF00E5FF)
    )
    AppIconStyle.MATERIAL_VELVET -> AppLogoPalette(
        bgStart = Color(0xFF3B2E58),
        bgMid = Color(0xFF241C38),
        bgEnd = Color(0xFF120E1D),
        borderStart = Color(0xFFC4B5FD),
        borderEnd = Color(0xFF8B5CF6),
        halo = Color(0x36A78BFA),
        contour = Color(0xFF120D1F),
        bar = Color(0xFFCBD5E1),
        barSheen = Color(0xFFF8FAFC),
        collar = Color(0xFF94A3B8),
        outerCap = Color(0xFF8B5CF6),
        outerCapSheen = Color(0xFFDDD6FE),
        midPlate = Color(0xFFC4B5FD),
        midPlateSheen = Color(0xBBFFFFFF),
        innerPlate = Color(0xFFDDD6FE),
        innerPlateSheen = Color(0x88F5F3FF),
        corePulse = Color(0xFFC4B5FD)
    )
    AppIconStyle.AERO_GLASS -> AppLogoPalette(
        bgStart = Color(0xFF67E8F9),
        bgMid = Color(0xFF0094DC),
        bgEnd = Color(0xFF0A5C8A),
        borderStart = Color(0xEEFFFFFF),
        borderEnd = Color(0xFFBAE6FD),
        halo = Color(0x45FFFFFF),
        contour = Color(0xFF04335C),
        bar = Color(0xFFE0F2FE),
        barSheen = Color(0xFFFFFFFF),
        collar = Color(0xFF7DD3FC),
        outerCap = Color(0xFF10B981),
        outerCapSheen = Color(0xFFA7F3D0),
        midPlate = Color(0xFFE0F7FA),
        midPlateSheen = Color(0xDDFFFFFF),
        innerPlate = Color(0xFFFFFFFF),
        innerPlateSheen = Color(0xFFBAE6FD),
        corePulse = Color(0xFF34D399),
        glossTopDome = true
    )
    AppIconStyle.VICE_PASTEL -> AppLogoPalette(
        bgStart = Color(0xFF483452),
        bgMid = Color(0xFF28223E),
        bgEnd = Color(0xFF101220),
        borderStart = Color(0xFFE58FA9),
        borderEnd = Color(0xFF86CBD6),
        halo = Color(0x36E58FA9),
        contour = Color(0xFF0B0D18),
        bar = Color(0xFFD4CCE8),
        barSheen = Color(0xFFF5F3FF),
        collar = Color(0xFF86CBD6),
        outerCap = Color(0xFFE8B590),
        outerCapSheen = Color(0xFFFDE6D2),
        midPlate = Color(0xFFE58FA9),
        midPlateSheen = Color(0xBBFCE7F3),
        innerPlate = Color(0xFFF2B8C9),
        innerPlateSheen = Color(0x99FFF1F5),
        corePulse = Color(0xFF86CBD6)
    )
    AppIconStyle.CLASSIC_VOLT -> AppLogoPalette(
        bgStart = Color(0xFF4C1D95),
        bgMid = Color(0xFF190933),
        bgEnd = Color(0xFF050508),
        borderStart = Color(0xFFC8FF2E),
        borderEnd = Color(0xFF84CC16),
        halo = Color(0x387C3AED),
        contour = Color(0xFF08080F),
        bar = Color(0xFFCBD5E1),
        barSheen = Color(0xFFF8FAFC),
        collar = Color(0xFF94A3B8),
        outerCap = Color(0xFF84CC16),
        outerCapSheen = Color(0xFFD9F99D),
        midPlate = Color(0xFFC8FF2E),
        midPlateSheen = Color(0xAAFFFFFF),
        innerPlate = Color(0xFFA3E635),
        innerPlateSheen = Color(0x88ECFCCB),
        corePulse = Color(0xFFC8FF2E)
    )
    AppIconStyle.TITANIUM_SILVER -> AppLogoPalette(
        bgStart = Color(0xFF475569),
        bgMid = Color(0xFF1E293B),
        bgEnd = Color(0xFF0B0F17),
        borderStart = Color(0xFFF1F5F9),
        borderEnd = Color(0xFF93C5FD),
        halo = Color(0x3093C5FD),
        contour = Color(0xFF090D16),
        bar = Color(0xFF94A3B8),
        barSheen = Color(0xFFF8FAFC),
        collar = Color(0xFFCBD5E1),
        outerCap = Color(0xFF94A3B8),
        outerCapSheen = Color(0xFFF8FAFC),
        midPlate = Color(0xFFE2E8F0),
        midPlateSheen = Color(0xDDFFFFFF),
        innerPlate = Color(0xFFCBD5E1),
        innerPlateSheen = Color(0xAAE0F2FE),
        corePulse = Color(0xFF93C5FD),
        glossTopDome = true
    )
    AppIconStyle.CRIMSON_VOLT -> AppLogoPalette(
        bgStart = Color(0xFF450A0A),
        bgMid = Color(0xFF1C0507),
        bgEnd = Color(0xFF050507),
        borderStart = Color(0xFFF87171),
        borderEnd = Color(0xFFDC2626),
        halo = Color(0x3AEF4444),
        contour = Color(0xFF0B0405),
        bar = Color(0xFFCBD5E1),
        barSheen = Color(0xFFF8FAFC),
        collar = Color(0xFF94A3B8),
        outerCap = Color(0xFFDC2626),
        outerCapSheen = Color(0xFFFCA5A5),
        midPlate = Color(0xFFEF4444),
        midPlateSheen = Color(0xBBFFFFFF),
        innerPlate = Color(0xFFFB7185),
        innerPlateSheen = Color(0x99FFE4E6),
        corePulse = Color(0xFFF87171)
    )
    AppIconStyle.EMERALD_CARBON -> AppLogoPalette(
        bgStart = Color(0xFF064E3B),
        bgMid = Color(0xFF05231B),
        bgEnd = Color(0xFF040706),
        borderStart = Color(0xFF34D399),
        borderEnd = Color(0xFF059669),
        halo = Color(0x3610B981),
        contour = Color(0xFF030D0A),
        bar = Color(0xFFCBD5E1),
        barSheen = Color(0xFFF8FAFC),
        collar = Color(0xFF6EE7B7),
        outerCap = Color(0xFF059669),
        outerCapSheen = Color(0xFFA7F3D0),
        midPlate = Color(0xFF10B981),
        midPlateSheen = Color(0xBBFFFFFF),
        innerPlate = Color(0xFF34D399),
        innerPlateSheen = Color(0x99D1FAE5),
        corePulse = Color(0xFF6EE7B7)
    )
}

fun DrawScope.drawUnifiedAppLogo(style: AppIconStyle) {
    val w = size.width
    val h = size.height
    val corner = w * 0.25f
    val p = paletteForAppIcon(style)

    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(p.bgStart, p.bgMid, p.bgEnd),
            start = Offset.Zero,
            end = Offset(w, h)
        ),
        cornerRadius = CornerRadius(corner, corner)
    )

    if (p.glossTopDome) {
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 0.56f), Color.Transparent)
            ),
            topLeft = Offset(w * 0.12f, h * 0.05f),
            size = Size(w * 0.76f, h * 0.42f)
        )
    }

    drawCircle(
        color = p.halo,
        radius = w * 0.29f,
        center = Offset(w * 0.5f, h * 0.5f)
    )

    // Unified -28 deg athletic dumbbell + central pulse core across all 5 styles
    rotate(degrees = -28f, pivot = Offset(w * 0.5f, h * 0.5f)) {
        val sx = w / 108f
        val sy = h / 108f

        // Backing contour silhouette
        drawRoundRect(
            color = p.contour,
            topLeft = Offset(39.8f * sx, 49.4f * sy),
            size = Size(28.4f * sx, 9.2f * sy),
            cornerRadius = CornerRadius(2f * sx, 2f * sy)
        )
        drawRoundRect(
            color = p.contour,
            topLeft = Offset(25.2f * sx, 43.2f * sy),
            size = Size(7.2f * sx, 21.6f * sy),
            cornerRadius = CornerRadius(2.4f * sx, 2.4f * sy)
        )
        drawRoundRect(
            color = p.contour,
            topLeft = Offset(30.6f * sx, 39.2f * sy),
            size = Size(7.2f * sx, 29.6f * sy),
            cornerRadius = CornerRadius(2.4f * sx, 2.4f * sy)
        )
        drawRoundRect(
            color = p.contour,
            topLeft = Offset(35.8f * sx, 36.2f * sy),
            size = Size(7.6f * sx, 35.6f * sy),
            cornerRadius = CornerRadius(2.6f * sx, 2.6f * sy)
        )
        drawRoundRect(
            color = p.contour,
            topLeft = Offset(64.6f * sx, 36.2f * sy),
            size = Size(7.6f * sx, 35.6f * sy),
            cornerRadius = CornerRadius(2.6f * sx, 2.6f * sy)
        )
        drawRoundRect(
            color = p.contour,
            topLeft = Offset(70.2f * sx, 39.2f * sy),
            size = Size(7.2f * sx, 29.6f * sy),
            cornerRadius = CornerRadius(2.4f * sx, 2.4f * sy)
        )
        drawRoundRect(
            color = p.contour,
            topLeft = Offset(75.6f * sx, 43.2f * sy),
            size = Size(7.2f * sx, 21.6f * sy),
            cornerRadius = CornerRadius(2.4f * sx, 2.4f * sy)
        )

        // Metallic center bar + collars + signature center pulse core
        drawRect(p.bar, topLeft = Offset(41.5f * sx, 51.4f * sy), size = Size(25.0f * sx, 5.2f * sy))
        drawRect(p.barSheen, topLeft = Offset(41.5f * sx, 51.4f * sy), size = Size(25.0f * sx, 2.2f * sy))
        drawRect(p.corePulse, topLeft = Offset(51.0f * sx, 52.0f * sy), size = Size(6.0f * sx, 4.0f * sy))
        drawRect(p.collar, topLeft = Offset(42.2f * sx, 50.8f * sy), size = Size(2.4f * sx, 6.4f * sy))
        drawRect(p.collar, topLeft = Offset(63.4f * sx, 50.8f * sy), size = Size(2.4f * sx, 6.4f * sy))

        // Left & Right Outer Caps
        listOf(27.0f, 76.4f).forEach { x ->
            drawRoundRect(
                color = p.outerCap,
                topLeft = Offset(x * sx, 45.0f * sy),
                size = Size(4.6f * sx, 18.0f * sy),
                cornerRadius = CornerRadius(1.2f * sx, 1.2f * sy)
            )
            drawRoundRect(
                color = p.outerCapSheen,
                topLeft = Offset(x * sx, 45.0f * sy),
                size = Size(4.6f * sx, 4.2f * sy),
                cornerRadius = CornerRadius(1.2f * sx, 1.2f * sy)
            )
        }

        // Left & Right Mid Plates
        listOf(31.8f, 71.4f).forEach { x ->
            drawRoundRect(
                color = p.midPlate,
                topLeft = Offset(x * sx, 40.8f * sy),
                size = Size(4.8f * sx, 26.4f * sy),
                cornerRadius = CornerRadius(1.5f * sx, 1.5f * sy)
            )
            drawRoundRect(
                color = p.midPlateSheen,
                topLeft = Offset(x * sx, 40.8f * sy),
                size = Size(4.8f * sx, 4.6f * sy),
                cornerRadius = CornerRadius(1.5f * sx, 1.5f * sy)
            )
        }

        // Left & Right Heavy Inner Plates
        listOf(36.8f, 65.8f).forEach { x ->
            drawRoundRect(
                color = p.innerPlate,
                topLeft = Offset(x * sx, 37.8f * sy),
                size = Size(5.4f * sx, 32.4f * sy),
                cornerRadius = CornerRadius(1.8f * sx, 1.8f * sy)
            )
            drawRoundRect(
                color = p.innerPlateSheen,
                topLeft = Offset(x * sx, 37.8f * sy),
                size = Size(5.4f * sx, 5.2f * sy),
                cornerRadius = CornerRadius(1.8f * sx, 1.8f * sy)
            )
        }
    }

    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(p.borderStart.copy(alpha = 0.78f), p.borderEnd.copy(alpha = 0.72f)),
            start = Offset.Zero,
            end = Offset(w, h)
        ),
        topLeft = Offset(w * 0.03f, h * 0.03f),
        size = Size(w * 0.94f, h * 0.94f),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = w * 0.052f)
    )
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

private fun DrawScope.drawStudioSlateEmblem(accent: Color, isLight: Boolean) {
    val w = size.width
    val h = size.height
    val corner = w * 0.28f
    val bgColor = if (isLight) Color(0xFFFFFFFF) else Color(0xFF1E1F22)
    val borderColor = if (isLight) Color(0xFFCBD5E1) else Color(0xFF383C46)
    val inkColor = if (isLight) Color(0xFF0F172A) else Color(0xFFECEEF2)

    drawRoundRect(
        color = bgColor,
        cornerRadius = CornerRadius(corner, corner)
    )
    drawRoundRect(
        color = borderColor,
        topLeft = Offset(w * 0.03f, h * 0.03f),
        size = Size(w * 0.94f, h * 0.94f),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = w * 0.052f)
    )
    // Minimalist modern V mark + subtle Gemini-inspired 4-point accent spark
    val vMark = Path().apply {
        moveTo(w * 0.26f, h * 0.35f)
        lineTo(w * 0.48f, h * 0.71f)
        lineTo(w * 0.67f, h * 0.38f)
    }
    drawPath(
        path = vMark,
        color = inkColor,
        style = Stroke(width = w * 0.092f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    val sx = w * 0.74f
    val sy = h * 0.31f
    val sr = w * 0.11f
    val spark = Path().apply {
        moveTo(sx, sy - sr)
        quadraticTo(sx, sy, sx + sr, sy)
        quadraticTo(sx, sy, sx, sy + sr)
        quadraticTo(sx, sy, sx - sr, sy)
        quadraticTo(sx, sy, sx, sy - sr)
        close()
    }
    drawPath(spark, color = accent)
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

    // Soft Vice Pastel twilight gradient container
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF101220), Color(0xFF28223E), Color(0xFF392B45)),
            start = Offset.Zero,
            end = Offset(w, h)
        ),
        cornerRadius = CornerRadius(corner, corner)
    )
    // Soft pastel peach-rose dusk sun disc
    drawCircle(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFE8B590), Color(0xFFE58FA9))
        ),
        radius = w * 0.25f,
        center = Offset(w * 0.50f, h * 0.44f)
    )
    // Soft horizon scan stripes
    drawLine(Color(0xFF1B1C32), Offset(w * 0.24f, h * 0.48f), Offset(w * 0.76f, h * 0.48f), w * 0.040f)
    drawLine(Color(0xFF1B1C32), Offset(w * 0.26f, h * 0.58f), Offset(w * 0.74f, h * 0.58f), w * 0.044f)

    // Palm silhouette trunk + 3 fronds
    val trunk = Path().apply {
        moveTo(w * 0.58f, h * 0.86f)
        quadraticBezierTo(w * 0.56f, h * 0.62f, w * 0.64f, h * 0.42f)
    }
    drawPath(trunk, Color(0xFF0A0C16), style = Stroke(width = w * 0.075f, cap = StrokeCap.Round))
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
    drawPath(frondLeft, Color(0xFF0A0C16), style = Stroke(width = w * 0.06f, cap = StrokeCap.Round))
    drawPath(frondMid, Color(0xFF0A0C16), style = Stroke(width = w * 0.06f, cap = StrokeCap.Round))
    drawPath(frondRight, Color(0xFF0A0C16), style = Stroke(width = w * 0.055f, cap = StrokeCap.Round))

    // Seafoam mist telemetry wave across lower horizon
    val pulse = Path().apply {
        moveTo(w * 0.16f, h * 0.72f)
        lineTo(w * 0.32f, h * 0.72f)
        lineTo(w * 0.40f, h * 0.56f)
        lineTo(w * 0.49f, h * 0.81f)
        lineTo(w * 0.58f, h * 0.66f)
        lineTo(w * 0.84f, h * 0.66f)
    }
    drawPath(pulse, Color(0xFF86CBD6), style = Stroke(width = w * 0.07f, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Soft dusty-coral to seafoam rim
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFE58FA9).copy(alpha = 0.85f), Color(0xFF86CBD6).copy(alpha = 0.85f)),
            start = Offset.Zero,
            end = Offset(w, h)
        ),
        topLeft = Offset(w * 0.03f, h * 0.03f),
        size = Size(w * 0.94f, h * 0.94f),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = w * 0.055f)
    )
}

private fun DrawScope.drawChristmasPineEmblem() {
    val w = size.width
    val h = size.height
    val corner = w * 0.28f

    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF061A11), Color(0xFF0E3022), Color(0xFF174531)),
            start = Offset.Zero,
            end = Offset(w, h)
        ),
        cornerRadius = CornerRadius(corner, corner)
    )
    // Subtle warm golden glow behind star
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x4CF4C452), Color.Transparent),
            center = Offset(w * 0.50f, h * 0.32f),
            radius = w * 0.36f
        ),
        radius = w * 0.36f,
        center = Offset(w * 0.50f, h * 0.32f)
    )
    // Layered Festive Evergreen Pine Tree
    val topTier = Path().apply {
        moveTo(w * 0.50f, h * 0.25f)
        lineTo(w * 0.68f, h * 0.49f)
        lineTo(w * 0.32f, h * 0.49f)
        close()
    }
    val midTier = Path().apply {
        moveTo(w * 0.50f, h * 0.39f)
        lineTo(w * 0.75f, h * 0.67f)
        lineTo(w * 0.25f, h * 0.67f)
        close()
    }
    val botTier = Path().apply {
        moveTo(w * 0.50f, h * 0.53f)
        lineTo(w * 0.80f, h * 0.80f)
        lineTo(w * 0.20f, h * 0.80f)
        close()
    }
    drawPath(botTier, Color(0xFF1F6B4B))
    drawPath(midTier, Color(0xFF28825C))
    drawPath(topTier, Color(0xFF34A173))
    // Golden North Star crowning tree
    val star = Path().apply {
        moveTo(w * 0.50f, h * 0.11f)
        lineTo(w * 0.54f, h * 0.19f)
        lineTo(w * 0.62f, h * 0.21f)
        lineTo(w * 0.54f, h * 0.24f)
        lineTo(w * 0.50f, h * 0.31f)
        lineTo(w * 0.46f, h * 0.24f)
        lineTo(w * 0.38f, h * 0.21f)
        lineTo(w * 0.46f, h * 0.19f)
        close()
    }
    drawPath(star, Color(0xFFF4C452))
    // Holly berry & snow ornament pips
    drawCircle(Color(0xFFE05A66), w * 0.048f, Offset(w * 0.43f, h * 0.59f))
    drawCircle(Color(0xFFF4C452), w * 0.045f, Offset(w * 0.58f, h * 0.70f))
    drawCircle(Color(0xFFEAFBF6), w * 0.042f, Offset(w * 0.24f, h * 0.26f))

    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFF4C452).copy(alpha = 0.88f), Color(0xFFD7F3EC).copy(alpha = 0.72f)),
            start = Offset.Zero,
            end = Offset(w, h)
        ),
        topLeft = Offset(w * 0.03f, h * 0.03f),
        size = Size(w * 0.94f, h * 0.94f),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = w * 0.055f)
    )
}

private fun DrawScope.drawMatchdayPitchEmblem() {
    val w = size.width
    val h = size.height
    val corner = w * 0.22f

    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF050C12), Color(0xFF0A1D28), Color(0xFF0C2A2A)),
            start = Offset.Zero,
            end = Offset(w, h)
        ),
        cornerRadius = CornerRadius(corner, corner)
    )
    // Tactical Pitch Center Circle & Midfield Line inside badge
    drawLine(
        color = Color(0x38E0FFF2),
        start = Offset(w * 0.10f, h * 0.52f),
        end = Offset(w * 0.90f, h * 0.52f),
        strokeWidth = w * 0.032f
    )
    drawCircle(
        color = Color(0x3800E5FF),
        radius = w * 0.24f,
        center = Offset(w * 0.50f, h * 0.52f),
        style = Stroke(width = w * 0.032f)
    )
    // Athletic Matchday Crest Shield Chevron
    val crest = Path().apply {
        moveTo(w * 0.24f, h * 0.30f)
        lineTo(w * 0.50f, h * 0.74f)
        lineTo(w * 0.76f, h * 0.30f)
    }
    drawPath(
        path = crest,
        brush = Brush.linearGradient(listOf(Color(0xFF22FF7A), Color(0xFF00E5FF))),
        style = Stroke(width = w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawCircle(Color(0xFF22FF7A), w * 0.065f, Offset(w * 0.50f, h * 0.27f))

    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF22FF7A).copy(alpha = 0.88f), Color(0xFF00E5FF).copy(alpha = 0.85f)),
            start = Offset.Zero,
            end = Offset(w, h)
        ),
        topLeft = Offset(w * 0.03f, h * 0.03f),
        size = Size(w * 0.94f, h * 0.94f),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = w * 0.055f)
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
        UiTheme.STUDIO_SLATE -> buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = if (tokens.isLightTheme) Color(0xFF0F172A) else Color(0xFFECEEF2),
                    fontFamily = fontPack.displayFont,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp
                )
            ) {
                append("Velo")
            }
            withStyle(
                SpanStyle(
                    color = tokens.accentTextColor,
                    fontFamily = fontPack.displayFont,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp
                )
            ) {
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
                        colors = listOf(Color(0xFFE8B590), Color(0xFFE58FA9))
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
                        colors = listOf(Color(0xFFE58FA9), Color(0xFF86CBD6))
                    ),
                    fontFamily = fontPack.displayFont,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 1.1.sp
                )
            ) {
                append("LIFT")
            }
        }
        UiTheme.CHRISTMAS_PINE -> buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = Color(0xFFF2FBF7),
                    fontFamily = fontPack.displayFont,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.2.sp
                )
            ) {
                append("Velo")
            }
            withStyle(
                SpanStyle(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFFF4C452), Color(0xFFFFE599))
                    ),
                    fontFamily = fontPack.displayFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 0.2.sp
                )
            ) {
                append("lift")
            }
        }
        UiTheme.MATCHDAY_PITCH -> buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = Color(0xFFF1FBF7),
                    fontFamily = fontPack.displayFont,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.55.sp
                )
            ) {
                append("VELO")
            }
            withStyle(
                SpanStyle(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF22FF7A), Color(0xFF00E5FF))
                    ),
                    fontFamily = fontPack.displayFont,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 0.75.sp
                )
            ) {
                append("LIFT")
            }
        }
    }

    val effectiveSize = when (theme) {
        UiTheme.AMOLED_STEALTH -> (fontSize.value * 0.84f).sp
        UiTheme.GTA_VI -> (fontSize.value * 0.94f).sp
        UiTheme.MATCHDAY_PITCH -> (fontSize.value * 0.90f).sp
        UiTheme.MATERIAL_YOU, UiTheme.STUDIO_SLATE, UiTheme.FRUTIGER_AERO, UiTheme.CHRISTMAS_PINE -> fontSize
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
    iconStyleOverride: AppIconStyle? = null,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lockupShape = tokens.adaptiveShape(10.dp)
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
        ThemeBrandEmblem(
            theme = theme,
            accentOverride = accentColor,
            size = emblemSize,
            iconStyleOverride = iconStyleOverride
        )
        ThemeBrandWordmark(theme = theme, accentColor = accentColor, fontSize = fontSize)
    }
}

@Composable
fun ThemedPhaseLogoEmblem(
    timePhase: DayTimePhase,
    theme: UiTheme,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp
) {
    val tokens = LocalIronPulseTokens.current
    val accent = tokens.phaseTokens.accentBright
    val softAccent = tokens.phaseTokens.accent

    val containerShape = remember(theme, size) {
        when (theme) {
            UiTheme.MATERIAL_YOU -> RoundedCornerShape(size * 0.346f)
            UiTheme.STUDIO_SLATE -> RoundedCornerShape(size * 0.26f)
            UiTheme.AMOLED_STEALTH -> RoundedCornerShape(size * 0.192f)
            UiTheme.FRUTIGER_AERO -> CircleShape
            UiTheme.GTA_VI, UiTheme.CHRISTMAS_PINE -> RoundedCornerShape(size * 0.308f)
            UiTheme.MATCHDAY_PITCH -> RoundedCornerShape(2.dp)
        }
    }

    val containerBg = when (theme) {
        UiTheme.MATERIAL_YOU -> softAccent.copy(alpha = 0.16f)
        UiTheme.STUDIO_SLATE -> if (tokens.isLightTheme) Color(0xFFFFFFFF) else Color(0xFF1E1F22)
        UiTheme.AMOLED_STEALTH -> Color(0xFF000000)
        UiTheme.FRUTIGER_AERO -> Color.Transparent
        UiTheme.GTA_VI -> Color(0xFF181A2E)
        UiTheme.CHRISTMAS_PINE -> Color(0xFF092418)
        UiTheme.MATCHDAY_PITCH -> Color(0xFF0B0F14)
    }
    val containerBorder = when (theme) {
        UiTheme.MATERIAL_YOU -> softAccent.copy(alpha = 0.25f)
        UiTheme.STUDIO_SLATE -> if (tokens.isLightTheme) Color(0xFFCBD5E1) else Color(0xFF32353B)
        UiTheme.AMOLED_STEALTH -> accent.copy(alpha = 0.72f)
        UiTheme.FRUTIGER_AERO -> Color.White.copy(alpha = 0.90f)
        UiTheme.GTA_VI -> Color(0xFF86CBD6).copy(alpha = 0.68f)
        UiTheme.CHRISTMAS_PINE -> Color(0xFFF4C452).copy(alpha = 0.72f)
        UiTheme.MATCHDAY_PITCH -> Color(0xFF22FF7A).copy(alpha = 0.74f)
    }
    val canvasSize = if (theme == UiTheme.FRUTIGER_AERO) size else size * (32f / 52f)

    Box(
        modifier = modifier
            .size(size)
            .clip(containerShape)
            .background(containerBg, containerShape)
            .border(1.dp, containerBorder, containerShape)
            .testTag("phase_emblem_${theme.wireValue}_${timePhase.name.lowercase()}"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(canvasSize)) {
            when (theme) {
                UiTheme.MATERIAL_YOU -> drawMaterialYouPhase(timePhase, accent, softAccent)
                UiTheme.STUDIO_SLATE -> drawStudioSlatePhase(timePhase, tokens.accentTextColor, tokens.isLightTheme)
                UiTheme.AMOLED_STEALTH -> drawAmoledStealthPhase(timePhase, accent)
                UiTheme.FRUTIGER_AERO -> drawFrutigerAeroPhase(timePhase)
                UiTheme.GTA_VI -> drawGtaViPhase(timePhase)
                UiTheme.CHRISTMAS_PINE -> drawChristmasPinePhase(timePhase)
                UiTheme.MATCHDAY_PITCH -> drawMatchdayPitchPhase(timePhase)
            }
        }
    }
}

private fun DrawScope.drawStudioSlatePhase(phase: DayTimePhase, accent: Color, isLight: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val ink = if (isLight) Color(0xFF334155) else Color(0xFFE2E8F0)
    when (phase) {
        DayTimePhase.MORNING -> {
            drawArc(
                color = accent,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.22f, h * 0.34f),
                size = Size(w * 0.56f, h * 0.56f),
                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
            )
            drawLine(
                color = ink,
                start = Offset(w * 0.14f, h * 0.68f),
                end = Offset(w * 0.86f, h * 0.68f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        DayTimePhase.AFTERNOON -> {
            drawCircle(
                color = accent,
                radius = w * 0.23f,
                center = Offset(cx, cy),
                style = Stroke(width = 2.1.dp.toPx())
            )
            drawCircle(
                color = accent.copy(alpha = 0.24f),
                radius = w * 0.16f,
                center = Offset(cx, cy)
            )
        }
        DayTimePhase.NIGHT -> {
            drawCrescentPath(accent)
            val sx = w * 0.74f
            val sy = h * 0.27f
            val sr = w * 0.10f
            val spark = Path().apply {
                moveTo(sx, sy - sr)
                quadraticTo(sx, sy, sx + sr, sy)
                quadraticTo(sx, sy, sx, sy + sr)
                quadraticTo(sx, sy, sx - sr, sy)
                quadraticTo(sx, sy, sx, sy - sr)
                close()
            }
            drawPath(spark, color = ink)
        }
    }
}

private fun DrawScope.drawChristmasPinePhase(phase: DayTimePhase) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    when (phase) {
        DayTimePhase.MORNING -> {
            drawCircle(Color(0xFFF4C452), w * 0.24f, Offset(cx, h * 0.54f))
            drawLine(Color(0xFFD7F3EC), Offset(w * 0.14f, h * 0.74f), Offset(w * 0.86f, h * 0.74f), 2.2.dp.toPx(), StrokeCap.Round)
            drawCircle(Color(0xFFE05A66), 2.dp.toPx(), Offset(w * 0.78f, h * 0.28f))
        }
        DayTimePhase.AFTERNOON -> {
            val star = Path().apply {
                moveTo(cx, h * 0.14f)
                lineTo(w * 0.59f, h * 0.39f)
                lineTo(w * 0.84f, cy)
                lineTo(w * 0.59f, h * 0.61f)
                lineTo(cx, h * 0.86f)
                lineTo(w * 0.41f, h * 0.61f)
                lineTo(w * 0.16f, cy)
                lineTo(w * 0.41f, h * 0.39f)
                close()
            }
            drawPath(star, Color(0xFFF4C452))
            drawCircle(Color(0xFFD7F3EC), 2.1.dp.toPx(), Offset(w * 0.22f, h * 0.24f))
        }
        DayTimePhase.NIGHT -> {
            drawCrescentPath(Color(0xFFFAD77B))
            drawCircle(Color(0xFFD7F3EC), 2.3.dp.toPx(), Offset(w * 0.74f, h * 0.26f))
            drawCircle(Color(0xFFE05A66), 1.9.dp.toPx(), Offset(w * 0.22f, h * 0.28f))
        }
    }
}

private fun DrawScope.drawMatchdayPitchPhase(phase: DayTimePhase) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    when (phase) {
        DayTimePhase.MORNING -> {
            drawArc(Color(0xFF22FF7A), 180f, 180f, true, Offset(w * 0.20f, h * 0.36f), Size(w * 0.60f, h * 0.60f))
            drawLine(Color(0xFF00E5FF), Offset(w * 0.12f, h * 0.70f), Offset(w * 0.88f, h * 0.70f), 2.2.dp.toPx(), StrokeCap.Round)
        }
        DayTimePhase.AFTERNOON -> {
            drawCircle(Color(0xFF22FF7A), w * 0.28f, Offset(cx, cy), style = Stroke(2.2.dp.toPx()))
            drawCircle(Color(0xFF00E5FF), w * 0.12f, Offset(cx, cy))
            drawLine(Color(0xFFE0FFF2).copy(alpha = 0.7f), Offset(w * 0.14f, cy), Offset(w * 0.86f, cy), 1.4.dp.toPx())
        }
        DayTimePhase.NIGHT -> {
            drawCrescentPath(Color(0xFF00E5FF))
            drawCircle(Color(0xFF22FF7A), 2.5.dp.toPx(), Offset(w * 0.74f, h * 0.26f))
            drawCircle(Color(0xFFE0FFF2), 1.7.dp.toPx(), Offset(w * 0.23f, h * 0.26f))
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
                    colors = listOf(Color(0xFFE8B590), Color(0xFFE58FA9))
                ),
                radius = w * 0.32f,
                center = Offset(cx, cy)
            )
            drawLine(Color(0xFF181A2E), Offset(w * 0.18f, h * 0.58f), Offset(w * 0.82f, h * 0.58f), 2.2.dp.toPx())
            drawLine(Color(0xFF86CBD6), Offset(w * 0.14f, h * 0.74f), Offset(w * 0.86f, h * 0.74f), 1.8.dp.toPx(), StrokeCap.Round)
        }
        DayTimePhase.NIGHT -> {
            drawCrescentPath(Color(0xFFE58FA9))
            drawCircle(Color(0xFF86CBD6), 2.5.dp.toPx(), Offset(w * 0.74f, h * 0.26f))
            drawCircle(Color(0xFFE8B590), 1.8.dp.toPx(), Offset(w * 0.24f, h * 0.28f))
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
