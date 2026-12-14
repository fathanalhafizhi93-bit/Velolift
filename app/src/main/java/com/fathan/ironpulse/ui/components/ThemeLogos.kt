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
    isSlateLight: Boolean = false
): Color = when (theme) {
    UiTheme.FRUTIGER_AERO -> MaterialYouColorEngine.parseColor(MaterialYouColorEngine.AERO_SKY_ACCENT)
    UiTheme.GTA_VI -> MaterialYouColorEngine.parseColor(MaterialYouColorEngine.VICE_MAGENTA_ACCENT)
    UiTheme.CHRISTMAS_PINE -> MaterialYouColorEngine.parseColor(MaterialYouColorEngine.CHRISTMAS_GOLD_ACCENT)
    UiTheme.GALAXY -> MaterialYouColorEngine.parseColor(MaterialYouColorEngine.GALAXY_CYAN_ACCENT)
    UiTheme.AMOLED_STEALTH -> if (activeAccent == MaterialYouColorEngine.parseColor(MaterialYouColorEngine.DEFAULT_ACCENT_COLOR)) {
        MaterialYouColorEngine.parseColor(MaterialYouColorEngine.AMOLED_STEALTH_CYAN_ACCENT)
    } else {
        activeAccent
    }
    UiTheme.STUDIO_SLATE -> {
        val defaultSlateHex = if (isSlateLight) {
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
            MaterialYouColorEngine.GALAXY_CYAN_ACCENT,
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
    isLightOverride: Boolean? = null,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val isSlateLight = isLightOverride ?: (tokens.uiTheme == UiTheme.STUDIO_SLATE && tokens.isLightTheme)
    val accent = accentOverride ?: resolvePreviewAccentForTheme(theme, tokens.accentColor, isSlateLight)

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
                    isLight = isSlateLight
                )
                UiTheme.AMOLED_STEALTH -> drawAmoledStealthEmblem(accent)
                UiTheme.FRUTIGER_AERO -> drawFrutigerAeroEmblem()
                UiTheme.GTA_VI -> drawGtaViEmblem()
                UiTheme.CHRISTMAS_PINE -> drawChristmasPineEmblem()
                UiTheme.GALAXY -> drawGalaxyEmblem()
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
        bgStart = Color(0xFF7B285B),
        bgMid = Color(0xFF35144B),
        bgEnd = Color(0xFF130D24),
        borderStart = Color(0xFFFF5E97),
        borderEnd = Color(0xFF22D3EE),
        halo = Color(0x40FF5E97),
        contour = Color(0xFF120A22),
        bar = Color(0xFFE7D9F6),
        barSheen = Color(0xFFFFF8FC),
        collar = Color(0xFF22D3EE),
        outerCap = Color(0xFFFFB067),
        outerCapSheen = Color(0xFFFFE5B8),
        midPlate = Color(0xFFFF5E97),
        midPlateSheen = Color(0xCCFFE0EE),
        innerPlate = Color(0xFFFF85B3),
        innerPlateSheen = Color(0xAAFFF5FA),
        corePulse = Color(0xFF22D3EE)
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
    AppIconStyle.ROYAL_GOLD -> AppLogoPalette(
        bgStart = Color(0xFF3E2B11),
        bgMid = Color(0xFF1D1408),
        bgEnd = Color(0xFF090704),
        borderStart = Color(0xFFFCE38A),
        borderEnd = Color(0xFFD49B35),
        halo = Color(0x38F4C452),
        contour = Color(0xFF0C0903),
        bar = Color(0xFFE5DCC8),
        barSheen = Color(0xFFFFFBEB),
        collar = Color(0xFFFBBF24),
        outerCap = Color(0xFFD49B35),
        outerCapSheen = Color(0xFFFEF3C7),
        midPlate = Color(0xFFF4C452),
        midPlateSheen = Color(0xCCFFFFFF),
        innerPlate = Color(0xFFFDE68A),
        innerPlateSheen = Color(0xAAFFFDF0),
        corePulse = Color(0xFFFDE047),
        glossTopDome = true
    )
    AppIconStyle.CYBER_SYNTHWAVE -> AppLogoPalette(
        bgStart = Color(0xFF581C87),
        bgMid = Color(0xFF280B4D),
        bgEnd = Color(0xFF0B041B),
        borderStart = Color(0xFFF43F9E),
        borderEnd = Color(0xFF22D3EE),
        halo = Color(0x3CF43F9E),
        contour = Color(0xFF090316),
        bar = Color(0xFFD8D0F0),
        barSheen = Color(0xFFFDF7FF),
        collar = Color(0xFF22D3EE),
        outerCap = Color(0xFF9333EA),
        outerCapSheen = Color(0xFFE9D5FF),
        midPlate = Color(0xFFF43F9E),
        midPlateSheen = Color(0xCCFCE7F3),
        innerPlate = Color(0xFFFB71B8),
        innerPlateSheen = Color(0x99FFFFFF),
        corePulse = Color(0xFF22D3EE)
    )
    AppIconStyle.SOLAR_EMBER -> AppLogoPalette(
        bgStart = Color(0xFF7C2D12),
        bgMid = Color(0xFF321006),
        bgEnd = Color(0xFF0D0503),
        borderStart = Color(0xFFFB923C),
        borderEnd = Color(0xFFEA580C),
        halo = Color(0x3BF97316),
        contour = Color(0xFF100502),
        bar = Color(0xFFE5D5C8),
        barSheen = Color(0xFFFFF7ED),
        collar = Color(0xFFFBBF24),
        outerCap = Color(0xFFEA580C),
        outerCapSheen = Color(0xFFFED7AA),
        midPlate = Color(0xFFF97316),
        midPlateSheen = Color(0xCCFFEDD5),
        innerPlate = Color(0xFFFB923C),
        innerPlateSheen = Color(0xAAFFFBEB),
        corePulse = Color(0xFFFACC15)
    )
    AppIconStyle.NORDIC_FROST -> AppLogoPalette(
        bgStart = Color(0xFF1E3A5F),
        bgMid = Color(0xFF0F213A),
        bgEnd = Color(0xFF060E1A),
        borderStart = Color(0xFFBAE6FD),
        borderEnd = Color(0xFF38BDF8),
        halo = Color(0x387DD3FC),
        contour = Color(0xFF040A14),
        bar = Color(0xFFE2E8F0),
        barSheen = Color(0xFFFFFFFF),
        collar = Color(0xFF7DD3FC),
        outerCap = Color(0xFF0284C7),
        outerCapSheen = Color(0xFFE0F2FE),
        midPlate = Color(0xFF38BDF8),
        midPlateSheen = Color(0xDDFFFFFF),
        innerPlate = Color(0xFFBAE6FD),
        innerPlateSheen = Color(0xBBF0F9FF),
        corePulse = Color(0xFFE0F2FE),
        glossTopDome = true
    )
    AppIconStyle.SAKURA_BLOOM -> AppLogoPalette(
        bgStart = Color(0xFF5D2041),
        bgMid = Color(0xFF2B1024),
        bgEnd = Color(0xFF110610),
        borderStart = Color(0xFFF9A8D4),
        borderEnd = Color(0xFFF472B6),
        halo = Color(0x36F9A8D4),
        contour = Color(0xFF12050E),
        bar = Color(0xFFF1E4EC),
        barSheen = Color(0xFFFFF5FA),
        collar = Color(0xFFFBCFE8),
        outerCap = Color(0xFFDB2777),
        outerCapSheen = Color(0xFFFCE7F3),
        midPlate = Color(0xFFF472B6),
        midPlateSheen = Color(0xCCFFF1F7),
        innerPlate = Color(0xFFF9A8D4),
        innerPlateSheen = Color(0xAAFFFFFF),
        corePulse = Color(0xFFFDE68A)
    )
    AppIconStyle.STUDIO_CERAMIC -> AppLogoPalette(
        bgStart = Color(0xFFFFFFFF),
        bgMid = Color(0xFFEEF2F7),
        bgEnd = Color(0xFFDCE3EC),
        borderStart = Color(0xFF1D4ED8),
        borderEnd = Color(0xFF94A3B8),
        halo = Color(0x221D4ED8),
        contour = Color(0xFF0F172A),
        bar = Color(0xFF475569),
        barSheen = Color(0xFFCBD5E1),
        collar = Color(0xFF1D4ED8),
        outerCap = Color(0xFF334155),
        outerCapSheen = Color(0xFF94A3B8),
        midPlate = Color(0xFF1D4ED8),
        midPlateSheen = Color(0xFF93C5FD),
        innerPlate = Color(0xFF2563EB),
        innerPlateSheen = Color(0xFFBFDBFE),
        corePulse = Color(0xFF60A5FA),
        glossTopDome = true
    )
    AppIconStyle.COSMIC_NEBULA -> AppLogoPalette(
        bgStart = Color(0xFF4C1D95),
        bgMid = Color(0xFF1E1B4B),
        bgEnd = Color(0xFF07091A),
        borderStart = Color(0xFF22D3EE),
        borderEnd = Color(0xFFA78BFA),
        halo = Color(0x408B5CF6),
        contour = Color(0xFF060818),
        bar = Color(0xFFE0E7FF),
        barSheen = Color(0xFFFFFFFF),
        collar = Color(0xFF22D3EE),
        outerCap = Color(0xFF7C3AED),
        outerCapSheen = Color(0xFFDDD6FE),
        midPlate = Color(0xFF22D3EE),
        midPlateSheen = Color(0xCCFFFFFF),
        innerPlate = Color(0xFFA78BFA),
        innerPlateSheen = Color(0xAAEDE9FE),
        corePulse = Color(0xFFFDE68A),
        glossTopDome = false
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
        val domeAlpha = if (style == AppIconStyle.STUDIO_CERAMIC) 0.28f else 0.56f
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = domeAlpha), Color.Transparent)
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
    val bgColor = if (isLight) Color(0xFFFFFFFF) else Color(0xFF18191C)
    val borderColor = if (isLight) Color(0xFFCBD5E1) else Color(0xFF30333A)
    val inkColor = if (isLight) Color(0xFF0B1220) else Color(0xFFF3F4F6)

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

    // GTA VI Leonida sunset twilight-to-coral gradient container
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF140B29), Color(0xFF4B1A52), Color(0xFF9B2F64)),
            start = Offset.Zero,
            end = Offset(w, h)
        ),
        cornerRadius = CornerRadius(corner, corner)
    )
    // Vibrant golden-peach to Vice pink setting sun disc
    drawCircle(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFFD07B), Color(0xFFFF8668), Color(0xFFFF5E97))
        ),
        radius = w * 0.27f,
        center = Offset(w * 0.48f, h * 0.44f)
    )
    // Retro Leonida horizon scan stripes
    drawLine(Color(0xFF3A1645), Offset(w * 0.22f, h * 0.49f), Offset(w * 0.74f, h * 0.49f), w * 0.042f)
    drawLine(Color(0xFF281038), Offset(w * 0.24f, h * 0.59f), Offset(w * 0.72f, h * 0.59f), w * 0.046f)

    // Palm silhouette trunk + 3 fronds
    val trunk = Path().apply {
        moveTo(w * 0.60f, h * 0.88f)
        quadraticBezierTo(w * 0.57f, h * 0.62f, w * 0.65f, h * 0.41f)
    }
    drawPath(trunk, Color(0xFF0A0614), style = Stroke(width = w * 0.075f, cap = StrokeCap.Round))
    val frondLeft = Path().apply {
        moveTo(w * 0.65f, h * 0.42f)
        quadraticBezierTo(w * 0.46f, h * 0.29f, w * 0.32f, h * 0.41f)
    }
    val frondMid = Path().apply {
        moveTo(w * 0.65f, h * 0.42f)
        quadraticBezierTo(w * 0.59f, h * 0.21f, w * 0.73f, h * 0.19f)
    }
    val frondRight = Path().apply {
        moveTo(w * 0.65f, h * 0.42f)
        quadraticBezierTo(w * 0.79f, h * 0.33f, w * 0.87f, h * 0.48f)
    }
    drawPath(frondLeft, Color(0xFF0A0614), style = Stroke(width = w * 0.06f, cap = StrokeCap.Round))
    drawPath(frondMid, Color(0xFF0A0614), style = Stroke(width = w * 0.06f, cap = StrokeCap.Round))
    drawPath(frondRight, Color(0xFF0A0614), style = Stroke(width = w * 0.055f, cap = StrokeCap.Round))

    // Electric Vice cyan telemetry wave across lower horizon
    val pulse = Path().apply {
        moveTo(w * 0.15f, h * 0.73f)
        lineTo(w * 0.31f, h * 0.73f)
        lineTo(w * 0.39f, h * 0.57f)
        lineTo(w * 0.48f, h * 0.82f)
        lineTo(w * 0.57f, h * 0.67f)
        lineTo(w * 0.85f, h * 0.67f)
    }
    drawPath(pulse, Color(0xFF22D3EE), style = Stroke(width = w * 0.072f, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Coral-pink to electric-cyan outer Vice rim
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFFF5E97).copy(alpha = 0.92f), Color(0xFF22D3EE).copy(alpha = 0.90f)),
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

private fun DrawScope.drawGalaxyEmblem() {
    val w = size.width
    val h = size.height
    val corner = w * 0.28f

    // Deep space indigo to nebula violet cosmic base
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF07091A), Color(0xFF19194D), Color(0xFF3B196D)),
            start = Offset.Zero,
            end = Offset(w, h)
        ),
        cornerRadius = CornerRadius(corner, corner)
    )
    // Nebula violet & starlight cyan core aura
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x668B5CF6), Color(0x2E22D3EE), Color.Transparent),
            center = Offset(w * 0.50f, h * 0.50f),
            radius = w * 0.40f
        ),
        radius = w * 0.40f,
        center = Offset(w * 0.50f, h * 0.50f)
    )
    // Tilted luminous planetary orbit ring
    rotate(degrees = -26f, pivot = Offset(w * 0.5f, h * 0.5f)) {
        drawOval(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF22D3EE), Color(0xFFA78BFA), Color(0xFFE879F9))
            ),
            topLeft = Offset(w * 0.12f, h * 0.38f),
            size = Size(w * 0.76f, h * 0.24f),
            style = Stroke(width = w * 0.068f, cap = StrokeCap.Round)
        )
    }
    // Bright 4-point starlight beacon in center
    val star = Path().apply {
        moveTo(w * 0.50f, h * 0.22f)
        lineTo(w * 0.56f, h * 0.44f)
        lineTo(w * 0.78f, h * 0.50f)
        lineTo(w * 0.56f, h * 0.56f)
        lineTo(w * 0.50f, h * 0.78f)
        lineTo(w * 0.44f, h * 0.56f)
        lineTo(w * 0.22f, h * 0.50f)
        lineTo(w * 0.44f, h * 0.44f)
        close()
    }
    drawPath(
        path = star,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFF7DD3FC))
        )
    )
    // Micro distant stars
    drawCircle(Color(0xFFE0E7FF), w * 0.040f, Offset(w * 0.24f, h * 0.26f))
    drawCircle(Color(0xFF22D3EE), w * 0.036f, Offset(w * 0.77f, h * 0.72f))

    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF22D3EE).copy(alpha = 0.90f), Color(0xFFA78BFA).copy(alpha = 0.84f)),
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
                    color = if (tokens.isLightTheme) Color(0xFF0D1117) else Color(0xFFF3F4F6),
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
                        colors = listOf(Color(0xFFFFB067), Color(0xFFFF5E97))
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
                        colors = listOf(Color(0xFFFF5E97), Color(0xFF22D3EE))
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
        UiTheme.GALAXY -> buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = Color(0xFFF5F7FF),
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
                        colors = listOf(Color(0xFF22D3EE), Color(0xFFC084FC))
                    ),
                    fontFamily = fontPack.displayFont,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.2.sp
                )
            ) {
                append("lift")
            }
        }
    }

    val effectiveSize = when (theme) {
        UiTheme.AMOLED_STEALTH -> (fontSize.value * 0.84f).sp
        UiTheme.GTA_VI -> (fontSize.value * 0.94f).sp
        UiTheme.MATERIAL_YOU, UiTheme.STUDIO_SLATE, UiTheme.FRUTIGER_AERO, UiTheme.CHRISTMAS_PINE, UiTheme.GALAXY -> fontSize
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
            UiTheme.STUDIO_SLATE -> RoundedCornerShape(size * 0.25f)
            UiTheme.AMOLED_STEALTH -> RoundedCornerShape(size * 0.192f)
            UiTheme.FRUTIGER_AERO -> CircleShape
            UiTheme.GTA_VI, UiTheme.CHRISTMAS_PINE, UiTheme.GALAXY -> RoundedCornerShape(size * 0.308f)
        }
    }

    val containerBrush = when (theme) {
        UiTheme.MATERIAL_YOU -> Brush.linearGradient(
            colors = listOf(softAccent.copy(alpha = 0.22f), accent.copy(alpha = 0.11f)),
            start = Offset.Zero,
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )
        UiTheme.STUDIO_SLATE -> Brush.verticalGradient(
            if (tokens.isLightTheme) listOf(Color(0xFFFFFFFF), Color(0xFFF3F6FA))
            else listOf(Color(0xFF1F2127), Color(0xFF15161B))
        )
        UiTheme.AMOLED_STEALTH -> Brush.verticalGradient(
            listOf(Color(0xFF04070D), Color(0xFF000000))
        )
        UiTheme.FRUTIGER_AERO -> Brush.linearGradient(
            listOf(Color.Transparent, Color.Transparent)
        )
        UiTheme.GTA_VI -> when (timePhase) {
            DayTimePhase.MORNING -> Brush.verticalGradient(
                listOf(Color(0xFF2B124C), Color(0xFF6F235D))
            )
            DayTimePhase.AFTERNOON -> Brush.verticalGradient(
                listOf(Color(0xFF21103A), Color(0xFF832761))
            )
            DayTimePhase.NIGHT -> Brush.verticalGradient(
                listOf(Color(0xFF110A24), Color(0xFF251242))
            )
        }
        UiTheme.CHRISTMAS_PINE -> Brush.verticalGradient(
            listOf(Color(0xFF071E14), Color(0xFF0E3222))
        )
        UiTheme.GALAXY -> Brush.linearGradient(
            colors = listOf(Color(0xFF02040B), Color(0xFF081B45), Color(0xFF030B1E)),
            start = Offset.Zero,
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )
    }
    val containerBorder = when (theme) {
        UiTheme.MATERIAL_YOU -> softAccent.copy(alpha = 0.32f)
        UiTheme.STUDIO_SLATE -> if (tokens.isLightTheme) Color(0xFFCBD5E1) else Color(0xFF343842)
        UiTheme.AMOLED_STEALTH -> accent.copy(alpha = 0.78f)
        UiTheme.FRUTIGER_AERO -> Color.White.copy(alpha = 0.90f)
        UiTheme.GTA_VI -> when (timePhase) {
            DayTimePhase.NIGHT -> Color(0xFF22D3EE).copy(alpha = 0.78f)
            else -> Color(0xFFFF5E97).copy(alpha = 0.78f)
        }
        UiTheme.CHRISTMAS_PINE -> Color(0xFFF4C452).copy(alpha = 0.78f)
        UiTheme.GALAXY -> Color(0xFF22D3EE).copy(alpha = 0.80f)
    }
    val canvasSize = if (theme == UiTheme.FRUTIGER_AERO) size else size * (36f / 52f)

    Box(
        modifier = modifier
            .size(size)
            .clip(containerShape)
            .background(containerBrush, containerShape)
            .border(1.1.dp, containerBorder, containerShape)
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
                UiTheme.GALAXY -> drawGalaxyPhase(timePhase)
            }
        }
    }
}

private fun DrawScope.drawGalaxyPhase(phase: DayTimePhase) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f

    // Subtle starry cosmos background pips inside emblem
    drawCircle(Color(0xFFF5F7FF).copy(alpha = 0.85f), 1.0.dp.toPx(), Offset(w * 0.16f, h * 0.18f))
    drawCircle(Color(0xFFBAE6FD).copy(alpha = 0.72f), 0.9.dp.toPx(), Offset(w * 0.86f, h * 0.22f))
    drawCircle(Color(0xFFDDD6FE).copy(alpha = 0.68f), 0.8.dp.toPx(), Offset(w * 0.20f, h * 0.84f))

    when (phase) {
        DayTimePhase.MORNING -> {
            // Planetary Dawn: cosmic horizon glow rising behind a cyan-ringed planet
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x6622D3EE), Color(0x248B5CF6), Color.Transparent),
                    center = Offset(cx, h * 0.66f),
                    radius = w * 0.44f
                ),
                radius = w * 0.44f,
                center = Offset(cx, h * 0.66f)
            )
            // Tilted orbital back ring
            rotate(degrees = -18f, pivot = Offset(cx, h * 0.54f)) {
                drawArc(
                    color = Color(0x88A78BFA),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.10f, h * 0.43f),
                    size = Size(w * 0.80f, h * 0.22f),
                    style = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            // Lit rising planet sphere
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFE0F2FE), Color(0xFF38BDF8), Color(0xFF4F46E5), Color(0xFF1E1B4B)),
                    center = Offset(w * 0.42f, h * 0.44f),
                    radius = w * 0.34f
                ),
                radius = w * 0.23f,
                center = Offset(cx, h * 0.54f)
            )
            // Front orbital ring
            rotate(degrees = -18f, pivot = Offset(cx, h * 0.54f)) {
                drawArc(
                    color = Color(0xFF22D3EE),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.10f, h * 0.43f),
                    size = Size(w * 0.80f, h * 0.22f),
                    style = Stroke(width = 2.0.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            // Rising cosmic horizon beam + starlight glint
            drawLine(
                brush = Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFF7DD3FC), Color(0xFFF5F7FF), Color(0xFF7DD3FC), Color.Transparent)),
                start = Offset(w * 0.08f, h * 0.82f),
                end = Offset(w * 0.92f, h * 0.82f),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawFourPointStar(Offset(w * 0.78f, h * 0.22f), w * 0.10f, Color(0xFFFDE68A))
        }
        DayTimePhase.AFTERNOON -> {
            // Supernova Pulsar: radiant 4-point star inside dual tilted intersecting orbital rings
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x5522D3EE), Color(0x28A855F7), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = w * 0.46f
                ),
                radius = w * 0.46f,
                center = Offset(cx, cy)
            )
            rotate(degrees = -26f, pivot = Offset(cx, cy)) {
                drawOval(
                    color = Color(0x9922D3EE),
                    topLeft = Offset(w * 0.08f, h * 0.36f),
                    size = Size(w * 0.84f, h * 0.28f),
                    style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            rotate(degrees = 26f, pivot = Offset(cx, cy)) {
                drawOval(
                    color = Color(0x99C084FC),
                    topLeft = Offset(w * 0.08f, h * 0.36f),
                    size = Size(w * 0.84f, h * 0.28f),
                    style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            drawFourPointStar(
                center = Offset(cx, cy),
                radius = w * 0.34f,
                color = Color(0xFF7DD3FC)
            )
            drawFourPointStar(
                center = Offset(cx, cy),
                radius = w * 0.19f,
                color = Color(0xFFF5F7FF)
            )
            drawCircle(Color(0xFFE879F9), 2.1.dp.toPx(), Offset(w * 0.80f, h * 0.76f))
        }
        DayTimePhase.NIGHT -> {
            // Deep-Space Nocturnal: glowing ice-cyan crescent cradling a miniature ringed planet
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x368B5CF6), Color.Transparent),
                    center = Offset(w * 0.46f, cy),
                    radius = w * 0.44f
                ),
                radius = w * 0.44f,
                center = Offset(w * 0.46f, cy)
            )
            drawPath(
                path = buildCrescentPath(),
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFE0F2FE), Color(0xFF22D3EE), Color(0xFFA78BFA))
                )
            )
            // Miniature ringed planet nestled in the crescent's embrace
            val mpCenter = Offset(w * 0.71f, h * 0.43f)
            val mpR = w * 0.115f
            rotate(degrees = -22f, pivot = mpCenter) {
                drawArc(
                    color = Color(0x88E879F9),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(mpCenter.x - mpR * 1.85f, mpCenter.y - mpR * 0.50f),
                    size = Size(mpR * 3.7f, mpR * 1.0f),
                    style = Stroke(1.3.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFF5D0FE), Color(0xFF8B5CF6), Color(0xFF1E1B4B)),
                    center = Offset(mpCenter.x - mpR * 0.3f, mpCenter.y - mpR * 0.3f),
                    radius = mpR * 1.4f
                ),
                radius = mpR,
                center = mpCenter
            )
            rotate(degrees = -22f, pivot = mpCenter) {
                drawArc(
                    color = Color(0xFF7DD3FC),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(mpCenter.x - mpR * 1.85f, mpCenter.y - mpR * 0.50f),
                    size = Size(mpR * 3.7f, mpR * 1.0f),
                    style = Stroke(1.3.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            drawFourPointStar(Offset(w * 0.78f, h * 0.19f), w * 0.085f, Color(0xFFF5F7FF))
        }
    }
}

private fun DrawScope.drawStudioSlatePhase(phase: DayTimePhase, accent: Color, isLight: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val ink = if (isLight) Color(0xFF1E293B) else Color(0xFFE5E7EB)
    val softInk = if (isLight) Color(0xFF94A3B8) else Color(0xFF64748B)
    val strokeW = 2.0.dp.toPx()

    when (phase) {
        DayTimePhase.MORNING -> {
            // Precision Swiss-watch sunrise: rising sun arc + 3 upward radial ticks + calibrated baseline
            val r = w * 0.25f
            val hy = h * 0.66f
            drawArc(
                color = accent.copy(alpha = 0.20f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - r, hy - r),
                size = Size(r * 2f, r * 2f)
            )
            drawArc(
                color = accent,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - r, hy - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
            for (deg in listOf(-90.0, -135.0, -45.0)) {
                val rad = Math.toRadians(deg)
                drawLine(
                    color = accent,
                    start = Offset((cx + w * 0.34f * cos(rad)).toFloat(), (hy + w * 0.34f * sin(rad)).toFloat()),
                    end = Offset((cx + w * 0.44f * cos(rad)).toFloat(), (hy + w * 0.44f * sin(rad)).toFloat()),
                    strokeWidth = 1.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            drawLine(ink, Offset(w * 0.12f, hy), Offset(w * 0.88f, hy), strokeW, StrokeCap.Round)
            drawLine(softInk, Offset(w * 0.24f, h * 0.78f), Offset(w * 0.76f, h * 0.78f), 1.5.dp.toPx(), StrokeCap.Round)
        }
        DayTimePhase.AFTERNOON -> {
            // Concentric architectural solar ring with filled core & cardinal compass ticks
            drawCircle(
                color = accent.copy(alpha = 0.22f),
                radius = w * 0.27f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = accent,
                radius = w * 0.25f,
                center = Offset(cx, cy),
                style = Stroke(width = strokeW)
            )
            drawCircle(
                color = accent,
                radius = w * 0.13f,
                center = Offset(cx, cy)
            )
            for (i in 0 until 4) {
                val rad = Math.toRadians((i * 90).toDouble())
                drawLine(
                    color = ink,
                    start = Offset((cx + w * 0.34f * cos(rad)).toFloat(), (cy + w * 0.34f * sin(rad)).toFloat()),
                    end = Offset((cx + w * 0.44f * cos(rad)).toFloat(), (cy + w * 0.44f * sin(rad)).toFloat()),
                    strokeWidth = 1.9.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
        DayTimePhase.NIGHT -> {
            // Precision architectural crescent + crisp 4-point North star & calibrated orbital dot
            drawCircle(
                color = softInk.copy(alpha = 0.22f),
                radius = w * 0.38f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.2.dp.toPx())
            )
            drawCrescentPath(accent)
            drawFourPointStar(Offset(w * 0.75f, h * 0.28f), w * 0.125f, ink)
            drawCircle(accent, 1.8.dp.toPx(), Offset(w * 0.78f, h * 0.68f))
        }
    }
}

private fun DrawScope.drawChristmasPinePhase(phase: DayTimePhase) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val gold = Color(0xFFF4C452)
    val warmGold = Color(0xFFFFE599)
    val pineDark = Color(0xFF0A2E1F)
    val pineMid = Color(0xFF14533B)
    val frostWhite = Color(0xFFE6FAF5)
    val hollyRed = Color(0xFFE05A66)

    when (phase) {
        DayTimePhase.MORNING -> {
            // Golden dawn sun rising behind snow-capped twin pine peaks
            drawCircle(
                brush = Brush.radialGradient(colors = listOf(warmGold, gold, Color(0x00F4C452))),
                radius = w * 0.28f,
                center = Offset(cx, h * 0.42f)
            )
            drawCircle(gold, w * 0.17f, Offset(cx, h * 0.42f))
            // Left pine silhouette + snow cap
            val leftPine = Path().apply {
                moveTo(w * 0.10f, h * 0.84f)
                lineTo(w * 0.34f, h * 0.38f)
                lineTo(w * 0.58f, h * 0.84f)
                close()
            }
            drawPath(leftPine, pineMid)
            val leftSnow = Path().apply {
                moveTo(w * 0.34f, h * 0.38f)
                lineTo(w * 0.25f, h * 0.54f)
                lineTo(w * 0.34f, h * 0.50f)
                lineTo(w * 0.43f, h * 0.54f)
                close()
            }
            drawPath(leftSnow, frostWhite)
            // Right taller pine silhouette + snow cap
            val rightPine = Path().apply {
                moveTo(w * 0.40f, h * 0.84f)
                lineTo(w * 0.68f, h * 0.30f)
                lineTo(w * 0.92f, h * 0.84f)
                close()
            }
            drawPath(rightPine, pineDark)
            val rightSnow = Path().apply {
                moveTo(w * 0.68f, h * 0.30f)
                lineTo(w * 0.58f, h * 0.49f)
                lineTo(w * 0.68f, h * 0.45f)
                lineTo(w * 0.78f, h * 0.49f)
                close()
            }
            drawPath(rightSnow, frostWhite)
            drawLine(frostWhite.copy(alpha = 0.85f), Offset(w * 0.10f, h * 0.84f), Offset(w * 0.90f, h * 0.84f), 2.0.dp.toPx(), StrokeCap.Round)
            drawCircle(frostWhite, 1.5.dp.toPx(), Offset(w * 0.22f, h * 0.22f))
        }
        DayTimePhase.AFTERNOON -> {
            // Festive golden Bethlehem compass star inside evergreen & holly berry wreath
            drawCircle(
                color = Color(0xFF1A6B4A),
                radius = w * 0.37f,
                center = Offset(cx, cy),
                style = Stroke(width = 3.2.dp.toPx())
            )
            drawCircle(
                color = gold.copy(alpha = 0.45f),
                radius = w * 0.30f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.1.dp.toPx())
            )
            drawFourPointStar(Offset(cx, cy), w * 0.29f, gold)
            drawFourPointStar(Offset(cx, cy), w * 0.15f, warmGold)
            // Holly berries around wreath
            drawCircle(hollyRed, 2.2.dp.toPx(), Offset(cx, h * 0.13f))
            drawCircle(hollyRed, 2.0.dp.toPx(), Offset(w * 0.19f, h * 0.72f))
            drawCircle(hollyRed, 2.0.dp.toPx(), Offset(w * 0.81f, h * 0.72f))
            drawCircle(frostWhite, 1.4.dp.toPx(), Offset(w * 0.24f, h * 0.24f))
            drawCircle(frostWhite, 1.4.dp.toPx(), Offset(w * 0.76f, h * 0.24f))
        }
        DayTimePhase.NIGHT -> {
            // Winter crescent moon above snow-dusted pine + crimson ornament pip & snow stars
            drawPath(
                path = Path().apply {
                    moveTo(w * 0.46f, h * 0.15f)
                    cubicTo(w * 0.22f, h * 0.17f, w * 0.14f, h * 0.45f, w * 0.30f, h * 0.64f)
                    cubicTo(w * 0.42f, h * 0.76f, w * 0.62f, h * 0.71f, w * 0.68f, h * 0.56f)
                    cubicTo(w * 0.48f, h * 0.62f, w * 0.35f, h * 0.46f, w * 0.39f, h * 0.30f)
                    close()
                },
                color = warmGold
            )
            val nightPine = Path().apply {
                moveTo(w * 0.50f, h * 0.88f)
                lineTo(w * 0.72f, h * 0.42f)
                lineTo(w * 0.94f, h * 0.88f)
                close()
            }
            drawPath(nightPine, pineMid)
            val pineCap = Path().apply {
                moveTo(w * 0.72f, h * 0.42f)
                lineTo(w * 0.64f, h * 0.58f)
                lineTo(w * 0.72f, h * 0.54f)
                lineTo(w * 0.80f, h * 0.58f)
                close()
            }
            drawPath(pineCap, frostWhite)
            drawCircle(hollyRed, 2.0.dp.toPx(), Offset(w * 0.72f, h * 0.73f))
            drawFourPointStar(Offset(w * 0.76f, h * 0.22f), w * 0.095f, frostWhite)
            drawCircle(frostWhite, 1.4.dp.toPx(), Offset(w * 0.20f, h * 0.76f))
        }
    }
}

private fun DrawScope.drawGtaViPhase(phase: DayTimePhase) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val vicePink = Color(0xFFFF5E97)
    val vicePeach = Color(0xFFFFD07B)
    val viceCoral = Color(0xFFFF8F6B)
    val viceCyan = Color(0xFF22D3EE)
    val darkSil = Color(0xFF140826)

    when (phase) {
        DayTimePhase.MORNING -> {
            // Vice Dawn: pastel sunrise dome rising over turquoise shimmer lines + curved palm silhouette
            val hy = h * 0.72f
            drawArc(
                brush = Brush.verticalGradient(colors = listOf(vicePeach, vicePink)),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(w * 0.14f, hy - w * 0.30f),
                size = Size(w * 0.60f, w * 0.60f)
            )
            // Ocean horizon shimmer bars
            drawLine(viceCyan, Offset(w * 0.08f, hy), Offset(w * 0.92f, hy), 2.0.dp.toPx(), StrokeCap.Round)
            drawLine(viceCyan.copy(alpha = 0.62f), Offset(w * 0.18f, h * 0.84f), Offset(w * 0.64f, h * 0.84f), 1.6.dp.toPx(), StrokeCap.Round)
            // Iconic Vice palm tree on right foreground
            drawFilledPalmSilhouette(
                base = Offset(w * 0.80f, h * 0.90f),
                crown = Offset(w * 0.70f, h * 0.34f),
                controlBendX = w * 0.83f,
                baseHalfWidthPx = 2.0.dp.toPx(),
                crownHalfWidthPx = 0.8.dp.toPx(),
                frondScalePx = w * 0.22f,
                color = darkSil
            )
        }
        DayTimePhase.AFTERNOON -> {
            // Vice Noon: blazing full neon sunset/chrome disc sliced by synthwave scanlines
            val sunR = w * 0.34f
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFE08A), viceCoral, vicePink),
                    startY = cy - sunR,
                    endY = cy + sunR
                ),
                radius = sunR,
                center = Offset(cx, h * 0.45f)
            )
            // Classic Vice synthwave slice bars cutting through lower sun
            drawLine(Color(0xFF3E154E), Offset(w * 0.16f, h * 0.52f), Offset(w * 0.84f, h * 0.52f), 2.1.dp.toPx())
            drawLine(Color(0xFF491856), Offset(w * 0.20f, h * 0.62f), Offset(w * 0.80f, h * 0.62f), 2.4.dp.toPx())
            drawLine(Color(0xFF561B5E), Offset(w * 0.25f, h * 0.72f), Offset(w * 0.75f, h * 0.72f), 2.6.dp.toPx())
            // Electric cyan ocean reflection line at bottom
            drawLine(viceCyan, Offset(w * 0.10f, h * 0.84f), Offset(w * 0.90f, h * 0.84f), 2.1.dp.toPx(), StrokeCap.Round)
        }
        DayTimePhase.NIGHT -> {
            // Vice Midnight: glowing pink-lavender crescent moon + neon cyan 4-point star + dark city skyline
            drawCircle(
                brush = Brush.radialGradient(colors = listOf(Color(0x40FF5E97), Color.Transparent)),
                radius = w * 0.44f,
                center = Offset(w * 0.46f, h * 0.44f)
            )
            drawPath(
                path = buildCrescentPath(),
                brush = Brush.linearGradient(colors = listOf(Color(0xFFFFD0EC), vicePink, Color(0xFFC084FC)))
            )
            drawFourPointStar(Offset(w * 0.76f, h * 0.25f), w * 0.12f, viceCyan)
            drawCircle(vicePeach, 1.8.dp.toPx(), Offset(w * 0.20f, h * 0.26f))
            // Minimalist Vice Miami skyline silhouette along bottom edge
            drawRect(darkSil, Offset(w * 0.10f, h * 0.76f), Size(w * 0.16f, h * 0.18f))
            drawRect(darkSil, Offset(w * 0.28f, h * 0.70f), Size(w * 0.14f, h * 0.24f))
            drawRect(darkSil, Offset(w * 0.62f, h * 0.72f), Size(w * 0.15f, h * 0.22f))
            drawRect(darkSil, Offset(w * 0.79f, h * 0.78f), Size(w * 0.13f, h * 0.16f))
            drawLine(viceCyan.copy(alpha = 0.75f), Offset(w * 0.08f, h * 0.92f), Offset(w * 0.92f, h * 0.92f), 1.4.dp.toPx(), StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawMaterialYouPhase(phase: DayTimePhase, accent: Color, soft: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    when (phase) {
        DayTimePhase.MORNING -> {
            // Expressive M3 rising sun dome over layered tonal rolling hills
            val hy = h * 0.66f
            val r = w * 0.27f
            drawArc(
                color = soft.copy(alpha = 0.30f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - r * 1.28f, hy - r * 1.28f),
                size = Size(r * 2.56f, r * 2.56f)
            )
            drawArc(
                color = accent,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - r, hy - r),
                size = Size(r * 2f, r * 2f)
            )
            // Rolling hill wave silhouette
            val hill = Path().apply {
                moveTo(w * 0.08f, h * 0.84f)
                quadraticBezierTo(w * 0.32f, h * 0.62f, w * 0.56f, h * 0.73f)
                quadraticBezierTo(w * 0.76f, h * 0.80f, w * 0.92f, h * 0.68f)
                lineTo(w * 0.92f, h * 0.88f)
                lineTo(w * 0.08f, h * 0.88f)
                close()
            }
            drawPath(hill, soft.copy(alpha = 0.65f))
            drawCircle(accent, 1.8.dp.toPx(), Offset(w * 0.78f, h * 0.24f))
        }
        DayTimePhase.AFTERNOON -> {
            // Expressive M3 10-petal scalloped sun badge with luminous inner ring
            for (i in 0 until 10) {
                val a = Math.toRadians((i * 36).toDouble())
                drawCircle(
                    color = soft.copy(alpha = 0.45f),
                    radius = w * 0.115f,
                    center = Offset((cx + w * 0.29f * cos(a)).toFloat(), (cy + w * 0.29f * sin(a)).toFloat())
                )
            }
            drawCircle(color = accent, radius = w * 0.27f, center = Offset(cx, cy))
            drawCircle(
                color = Color.White.copy(alpha = 0.38f),
                radius = w * 0.17f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.6.dp.toPx())
            )
        }
        DayTimePhase.NIGHT -> {
            // Tonal M3 aura disc cradling sculpted crescent + 4-point M3 diamond star
            drawCircle(color = soft.copy(alpha = 0.24f), radius = w * 0.40f, center = Offset(cx, cy))
            drawCrescentPath(accent)
            drawFourPointStar(Offset(w * 0.76f, h * 0.28f), w * 0.115f, soft.copy(alpha = 0.95f))
            drawCircle(accent.copy(alpha = 0.75f), 1.8.dp.toPx(), Offset(w * 0.74f, h * 0.69f))
        }
    }
}

private fun DrawScope.drawAmoledStealthPhase(phase: DayTimePhase, accent: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val wire = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val hudWhite = Color.White.copy(alpha = 0.90f)

    when (phase) {
        DayTimePhase.MORNING -> {
            // Tactical HUD horizon reticle + rising neon sun arc & segmented telemetry line
            val hy = h * 0.68f
            val r = w * 0.24f
            drawArc(
                color = accent.copy(alpha = 0.24f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - r, hy - r),
                size = Size(r * 2f, r * 2f)
            )
            drawArc(accent, 180f, 180f, false, Offset(cx - r, hy - r), Size(r * 2f, r * 2f), style = wire)
            drawLine(hudWhite, Offset(w * 0.10f, hy), Offset(w * 0.40f, hy), 1.8.dp.toPx(), StrokeCap.Round)
            drawLine(hudWhite, Offset(w * 0.60f, hy), Offset(w * 0.90f, hy), 1.8.dp.toPx(), StrokeCap.Round)
            drawCircle(accent, 2.0.dp.toPx(), Offset(cx, hy))
            drawLine(accent, Offset(cx, h * 0.16f), Offset(cx, h * 0.31f), 1.8.dp.toPx(), StrokeCap.Round)
            drawLine(accent.copy(alpha = 0.7f), Offset(w * 0.20f, h * 0.28f), Offset(w * 0.28f, h * 0.36f), 1.5.dp.toPx(), StrokeCap.Round)
            drawLine(accent.copy(alpha = 0.7f), Offset(w * 0.80f, h * 0.28f), Offset(w * 0.72f, h * 0.36f), 1.5.dp.toPx(), StrokeCap.Round)
        }
        DayTimePhase.AFTERNOON -> {
            // Cyber solar radar lock: glowing core + outer broken HUD reticle + 4 diagonal beams
            drawCircle(accent.copy(alpha = 0.20f), w * 0.18f, Offset(cx, cy))
            drawCircle(accent, w * 0.18f, Offset(cx, cy), style = wire)
            for (startAngle in listOf(-30f, 60f, 150f, 240f)) {
                drawArc(
                    color = hudWhite.copy(alpha = 0.70f),
                    startAngle = startAngle,
                    sweepAngle = 45f,
                    useCenter = false,
                    topLeft = Offset(w * 0.17f, h * 0.17f),
                    size = Size(w * 0.66f, h * 0.66f),
                    style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            for (i in 0 until 4) {
                val a = Math.toRadians((i * 90 + 45).toDouble())
                drawLine(
                    color = accent,
                    start = Offset((cx + w * 0.25f * cos(a)).toFloat(), (cy + w * 0.25f * sin(a)).toFloat()),
                    end = Offset((cx + w * 0.43f * cos(a)).toFloat(), (cy + w * 0.43f * sin(a)).toFloat()),
                    strokeWidth = 1.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
        DayTimePhase.NIGHT -> {
            // Night-vision HUD moon arc + sharp cross-reticle target star
            drawArc(
                color = accent.copy(alpha = 0.30f),
                startAngle = 285f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(w * 0.12f, h * 0.12f),
                size = Size(w * 0.76f, h * 0.76f),
                style = Stroke(1.3.dp.toPx(), cap = StrokeCap.Round)
            )
            val moonPath = buildCrescentPath()
            drawPath(moonPath, color = accent.copy(alpha = 0.22f))
            drawPath(moonPath, color = accent, style = wire)
            drawFourPointStar(Offset(w * 0.74f, h * 0.28f), w * 0.115f, hudWhite)
            drawCircle(accent, 1.8.dp.toPx(), Offset(w * 0.78f, h * 0.72f))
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
                0.0f to Color(0xFFFFF1B8),
                0.42f to Color(0xFF56D4F8),
                0.84f to Color(0xFF008AD3),
                1.0f to Color(0xFF005C99)
            ),
            center = Offset(cx * 0.82f, cy * 0.76f),
            radius = r * 1.15f
        )
        DayTimePhase.AFTERNOON -> Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFFB3F5FF),
                0.46f to Color(0xFF00B4F5),
                0.86f to Color(0xFF0077CC),
                1.0f to Color(0xFF004C91)
            ),
            center = Offset(cx * 0.85f, cy * 0.74f),
            radius = r * 1.15f
        )
        DayTimePhase.NIGHT -> Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFF4F8FF7),
                0.52f to Color(0xFF1D4ED8),
                0.88f to Color(0xFF172B6E),
                1.0f to Color(0xFF0B132B)
            ),
            center = Offset(cx * 0.86f, cy * 0.76f),
            radius = r * 1.15f
        )
    }
    drawCircle(brush = sphereBrush, radius = r, center = Offset(cx, cy))

    // Lower translucent emerald-aqua bounce light inside the glass sphere
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                if (phase == DayTimePhase.NIGHT) Color(0x6622D3EE) else Color(0x904ADE80),
                Color.Transparent
            ),
            center = Offset(cx, cy * 1.54f),
            radius = r * 0.86f
        ),
        radius = r,
        center = Offset(cx, cy)
    )

    when (phase) {
        DayTimePhase.MORNING -> {
            // Golden peach sunrise orb resting above twin glossy aqua waves
            drawCircle(
                brush = Brush.radialGradient(colors = listOf(Color(0xFFFFF9C4), Color(0xFFFFC145))),
                radius = w * 0.175f,
                center = Offset(cx, h * 0.50f)
            )
            val wave1 = Path().apply {
                moveTo(w * 0.10f, h * 0.66f)
                quadraticBezierTo(w * 0.34f, h * 0.56f, w * 0.54f, h * 0.65f)
                quadraticBezierTo(w * 0.72f, h * 0.73f, w * 0.90f, h * 0.62f)
            }
            val wave2 = Path().apply {
                moveTo(w * 0.16f, h * 0.77f)
                quadraticBezierTo(w * 0.42f, h * 0.70f, w * 0.66f, h * 0.78f)
                quadraticBezierTo(w * 0.78f, h * 0.81f, w * 0.86f, h * 0.75f)
            }
            drawPath(wave1, Color.White.copy(alpha = 0.94f), style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round))
            drawPath(wave2, Color(0xFFA7F3D0).copy(alpha = 0.85f), style = Stroke(1.7.dp.toPx(), cap = StrokeCap.Round))
        }
        DayTimePhase.AFTERNOON -> {
            // Bright high-noon sun flare + crisp lens ring + floating Y2K glass bubbles
            drawCircle(Color(0x88FFFFFF), w * 0.28f, Offset(cx, cy))
            drawCircle(
                brush = Brush.radialGradient(colors = listOf(Color(0xFFFFFFFF), Color(0xFFFFF176))),
                radius = w * 0.18f,
                center = Offset(cx, cy)
            )
            drawCircle(Color.White.copy(alpha = 0.68f), w * 0.27f, Offset(cx, cy), style = Stroke(1.6.dp.toPx()))
            drawCircle(Color.White.copy(alpha = 0.78f), w * 0.065f, Offset(w * 0.73f, h * 0.69f))
            drawCircle(Color.White.copy(alpha = 0.62f), w * 0.045f, Offset(w * 0.25f, h * 0.64f))
        }
        DayTimePhase.NIGHT -> {
            // Midnight gel crescent moon + glowing aurora swoosh + 4-point sparkle
            val aurora = Path().apply {
                moveTo(w * 0.16f, h * 0.72f)
                quadraticBezierTo(w * 0.50f, h * 0.82f, w * 0.84f, h * 0.65f)
            }
            drawPath(aurora, Color(0x705EEAD4), style = Stroke(3.0.dp.toPx(), cap = StrokeCap.Round))
            val moon = Path().apply {
                moveTo(w * 0.56f, h * 0.22f)
                cubicTo(w * 0.34f, h * 0.24f, w * 0.25f, h * 0.52f, w * 0.40f, h * 0.70f)
                cubicTo(w * 0.52f, h * 0.82f, w * 0.72f, h * 0.77f, w * 0.78f, h * 0.63f)
                cubicTo(w * 0.58f, h * 0.68f, w * 0.46f, h * 0.54f, w * 0.49f, h * 0.37f)
                close()
            }
            drawPath(moon, Color(0xFFFEF08A))
            drawFourPointStar(Offset(w * 0.72f, h * 0.33f), w * 0.095f, Color.White)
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

private fun DrawScope.drawFourPointStar(center: Offset, radius: Float, color: Color) {
    val inner = radius * 0.28f
    val star = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(star, color = color)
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
