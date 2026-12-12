package com.fathan.ironpulse.ui.theme

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.data.AppPreferences
import com.fathan.ironpulse.model.AppIconStyle
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.ClockAnimation
import com.fathan.ironpulse.model.ClockFormat
import com.fathan.ironpulse.model.ClockStyle
import com.fathan.ironpulse.model.DayTimePhase
import com.fathan.ironpulse.model.PerformancePreferences
import com.fathan.ironpulse.model.ThemeAnimationStyle
import com.fathan.ironpulse.model.UiTheme
import com.fathan.ironpulse.ui.components.LocalThemeMotionSpec
import com.fathan.ironpulse.ui.components.MotionStyleCatalog
import com.fathan.ironpulse.ui.components.tactilePress

@Immutable
data class PhaseThemeTokens(
    val phase: DayTimePhase,
    val accentHex: String,
    val accentBrightHex: String,
    val accent: Color,
    val accentBright: Color,
    val heroStart: Color,
    val heroMid: Color,
    val heroEnd: Color,
    val heroBorder: Color,
    val headerBorder: Color,
    val glowPrimary: Color,
    val glowSecondary: Color
)

fun resolvePhaseThemeTokens(phase: DayTimePhase, isLight: Boolean = false): PhaseThemeTokens = when (phase) {
    DayTimePhase.MORNING -> if (isLight) PhaseThemeTokens(
        phase = phase,
        accentHex = "#B45309",
        accentBrightHex = "#B45309",
        accent = Color(0xFFB45309),
        accentBright = Color(0xFFC2410C),
        heroStart = Color(0xCCFFF9E6),
        heroMid = Color(0xCCE8F7FF),
        heroEnd = Color(0xD8EEFDF3),
        heroBorder = Color(0x99D97706),
        headerBorder = Color(0x700088CC),
        glowPrimary = Color(0x36FBBF24),
        glowSecondary = Color(0x2838BDF8)
    ) else PhaseThemeTokens(
        phase = phase,
        accentHex = "#F59E0B",
        accentBrightHex = "#FBBF24",
        accent = Color(0xFFF59E0B),
        accentBright = Color(0xFFFBBF24),
        heroStart = Color(0xCC2A1B08),
        heroMid = Color(0xB8181410),
        heroEnd = Color(0xD612151C),
        heroBorder = Color(0x52FBBF24),
        headerBorder = Color(0x38F59E0B),
        glowPrimary = Color(0x28FBBF24),
        glowSecondary = Color(0x1AEAB308)
    )
    DayTimePhase.AFTERNOON -> if (isLight) PhaseThemeTokens(
        phase = phase,
        accentHex = "#0369A1",
        accentBrightHex = "#005F9E",
        accent = Color(0xFF0369A1),
        accentBright = Color(0xFF005F9E),
        heroStart = Color(0xD6E3F6FF),
        heroMid = Color(0xDCEFFAFF),
        heroEnd = Color(0xE0ECFCF2),
        heroBorder = Color(0xA60088CC),
        headerBorder = Color(0x700088CC),
        glowPrimary = Color(0x3438BDF8),
        glowSecondary = Color(0x284ADE80)
    ) else PhaseThemeTokens(
        phase = phase,
        accentHex = "#38BDF8",
        accentBrightHex = "#7DD3FC",
        accent = Color(0xFF38BDF8),
        accentBright = Color(0xFF7DD3FC),
        heroStart = Color(0xCC0D2337),
        heroMid = Color(0xB8121B28),
        heroEnd = Color(0xD612151C),
        heroBorder = Color(0x477DD3FC),
        headerBorder = Color(0x3338BDF8),
        glowPrimary = Color(0x2438BDF8),
        glowSecondary = Color(0x160EA5E9)
    )
    DayTimePhase.NIGHT -> if (isLight) PhaseThemeTokens(
        phase = phase,
        accentHex = "#1D4ED8",
        accentBrightHex = "#1E40AF",
        accent = Color(0xFF1D4ED8),
        accentBright = Color(0xFF1E40AF),
        heroStart = Color(0xD6E2ECFF),
        heroMid = Color(0xDCEAF6FF),
        heroEnd = Color(0xE0EFF9FF),
        heroBorder = Color(0x992563EB),
        headerBorder = Color(0x700088CC),
        glowPrimary = Color(0x3060A5FA),
        glowSecondary = Color(0x2438BDF8)
    ) else PhaseThemeTokens(
        phase = phase,
        accentHex = "#818CF8",
        accentBrightHex = "#A5B4FC",
        accent = Color(0xFF818CF8),
        accentBright = Color(0xFFA5B4FC),
        heroStart = Color(0xD6161432),
        heroMid = Color(0xC2121321),
        heroEnd = Color(0xDE0E1017),
        heroBorder = Color(0x47A5B4FC),
        headerBorder = Color(0x33818CF8),
        glowPrimary = Color(0x26818CF8),
        glowSecondary = Color(0x186366F1)
    )
}

@Immutable
data class IronPulseThemeTokens(
    val uiTheme: UiTheme,
    val palette: MaterialYouPalette,
    val accentColor: Color,
    val onAccentColor: Color,
    val accentTextColor: Color = accentColor,
    val dividerColor: Color = Color.White.copy(alpha = 0.09f),
    val successColor: Color = Color(0xFF4ADE80),
    val warningColor: Color = Color(0xFFFBBF24),
    val dangerColor: Color = Color(0xFFF87171),
    val infoColor: Color = Color(0xFF38BDF8),
    val effectiveTintColor: Color,
    val canvasBg: Color,
    val canvasSecondaryBg: Color,
    val wellBg: Color,
    val controlBg: Color,
    val subtleChipBg: Color,
    val mutedTextColor: Color,
    val cardTopHighlight: Color,
    val surfaceBorderColor: Color,
    val subtleBorderColor: Color,
    val cardRadius: Dp,
    val buttonRadius: Dp,
    val inputRadius: Dp,
    val bubbleRadius: Dp,
    val cardShape: Shape = RoundedCornerShape(cardRadius),
    val subtleCardShape: Shape = RoundedCornerShape(cardRadius),
    val buttonShape: Shape = RoundedCornerShape(buttonRadius),
    val inputShape: Shape = RoundedCornerShape(inputRadius),
    val chipShape: Shape = buttonShape,
    val pillShape: Shape = RoundedCornerShape(bubbleRadius),
    val sheetTopShape: Shape = RoundedCornerShape(topStart = cardRadius, topEnd = cardRadius),
    val heroScrimAlpha: Float,
    val buttonHasGloss: Boolean,
    val isLightTheme: Boolean = false,
    val isAeroNight: Boolean = false,
    val accentLocked: Boolean = false,
    val fontPack: ThemeFontPack = resolveThemeFontPack(UiTheme.AMOLED_STEALTH),
    val timePhase: DayTimePhase,
    val phaseTokens: PhaseThemeTokens,
    val performance: PerformancePreferences,
    val lang: AppLanguage,
    val clockFormat: ClockFormat,
    val clockStyle: ClockStyle = ClockStyle.MODERN,
    val clockAnimation: ClockAnimation = ClockAnimation.SLIDE_VERTICAL,
    val animationStyle: ThemeAnimationStyle = ThemeAnimationStyle.SILK_GLIDE,
    val appIconStyle: AppIconStyle = AppIconStyle.STEALTH_OBSIDIAN
) {
    val isBoxyTheme: Boolean
        get() = uiTheme == UiTheme.MATCHDAY_PITCH

    fun adaptiveShape(defaultRadius: Dp): Shape =
        if (isBoxyTheme) RoundedCornerShape(minOf(defaultRadius, 2.dp))
        else RoundedCornerShape(defaultRadius)

    fun adaptiveCircleOrBoxShape(): Shape =
        if (isBoxyTheme) RoundedCornerShape(2.dp) else CircleShape
}

private val DefaultPalette = MaterialYouColorEngine.generateMaterialYouPalette(
    MaterialYouColorEngine.DEFAULT_ACCENT_COLOR,
    null
)

val LocalIronPulseTokens = staticCompositionLocalOf {
    IronPulseThemeTokens(
        uiTheme = UiTheme.MATERIAL_YOU,
        palette = DefaultPalette,
        accentColor = DefaultPalette.primary,
        onAccentColor = DefaultPalette.onPrimary,
        effectiveTintColor = MaterialYouColorEngine.parseColor("#1C1B22"),
        canvasBg = DefaultPalette.surface,
        canvasSecondaryBg = DefaultPalette.surfaceContainerLowest,
        wellBg = DefaultPalette.surfaceContainerLowest,
        controlBg = DefaultPalette.surfaceContainerHigh,
        subtleChipBg = DefaultPalette.surfaceContainerHigh,
        mutedTextColor = DefaultPalette.onSurfaceVariant,
        cardTopHighlight = Color.White.copy(alpha = 0.06f),
        surfaceBorderColor = DefaultPalette.outlineVariant,
        subtleBorderColor = DefaultPalette.outlineVariant.copy(alpha = 0.7f),
        cardRadius = 24.dp,
        buttonRadius = 999.dp,
        inputRadius = 14.dp,
        bubbleRadius = 20.dp,
        heroScrimAlpha = 0.68f,
        buttonHasGloss = false,
        isLightTheme = false,
        accentLocked = false,
        timePhase = DayTimePhase.MORNING,
        phaseTokens = resolvePhaseThemeTokens(DayTimePhase.MORNING),
        performance = PerformancePreferences(),
        lang = AppLanguage.ID,
        clockFormat = ClockFormat.H24
    )
}

val LocalTabActive = compositionLocalOf { true }
val LocalTabSettled = compositionLocalOf { true }
val LocalSuppressTabCardFade = compositionLocalOf { false }
val LocalScrollActiveState = staticCompositionLocalOf<State<Boolean>> { mutableStateOf(false) }

/**
 * Hardware-accelerated repeating GPU shader textures cached once per density/mode key.
 * Zero per-card CPU Path loops: AMOLED Stealth micro-dot stealth matrix renders in a single GPU pass.
 */
object ThemeMaterialShaderCache {
    private val stealthCache = ConcurrentHashMap<Long, ShaderBrush>()
    private val matchdayCarbonCache = ConcurrentHashMap<Long, ShaderBrush>()

    fun getAmoledStealthMatrixBrush(cellPx: Int = 6, subtle: Boolean = false): ShaderBrush {
        val safeCell = cellPx.coerceIn(4, 14)
        val key = (safeCell.toLong() shl 1) or (if (subtle) 1L else 0L)
        return stealthCache[key] ?: synchronized(stealthCache) {
            stealthCache[key] ?: buildAmoledStealthMatrixBrush(safeCell, subtle).also { stealthCache[key] = it }
        }
    }

    /**
     * Hardware-accelerated EA Sports FC-inspired matte dark carbon & 60-degree isometric weave
     * cached once in GPU memory. Zero per-frame CPU path loops.
     */
    fun getMatchdayCarbonBrush(cellPx: Int = 10, subtle: Boolean = false): ShaderBrush {
        val safeCell = cellPx.coerceIn(6, 18)
        val key = (safeCell.toLong() shl 1) or (if (subtle) 1L else 0L)
        return matchdayCarbonCache[key] ?: synchronized(matchdayCarbonCache) {
            matchdayCarbonCache[key] ?: buildMatchdayCarbonBrush(safeCell, subtle).also { matchdayCarbonCache[key] = it }
        }
    }

    private fun buildAmoledStealthMatrixBrush(cell: Int, subtle: Boolean): ShaderBrush {
        val period = cell * 2
        val tileSize = period * 2
        val bitmap = Bitmap.createBitmap(tileSize, tileSize, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bitmap)
        val dotSize = (cell / 4f).coerceAtLeast(1.2f)
        val dotPaint = Paint().apply {
            color = android.graphics.Color.argb(if (subtle) 10 else 16, 224, 242, 255)
            isAntiAlias = false
        }
        val faintDotPaint = Paint().apply {
            color = android.graphics.Color.argb(if (subtle) 5 else 9, 255, 255, 255)
            isAntiAlias = false
        }
        // Staggered micro-dot stealth matrix: crisp OLED feel, near-zero pixel luminance
        for (py in 0 until 2) {
            for (px in 0 until 2) {
                val ox = (px * period).toFloat()
                val oy = (py * period).toFloat()
                canvas.drawRect(ox, oy, ox + dotSize, oy + dotSize, dotPaint)
                canvas.drawRect(ox + cell, oy + cell, ox + cell + dotSize, oy + cell + dotSize, faintDotPaint)
            }
        }
        val imageShader = ImageShader(bitmap.asImageBitmap(), TileMode.Repeated, TileMode.Repeated)
        return ShaderBrush(imageShader)
    }

    private fun buildMatchdayCarbonBrush(cell: Int, subtle: Boolean): ShaderBrush {
        val tileW = cell * 2
        val tileH = ((cell * 1.732f).roundToInt()).coerceAtLeast(10)
        val bitmap = Bitmap.createBitmap(tileW, tileH, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bitmap)
        val lightFiber = Paint().apply {
            color = android.graphics.Color.argb(if (subtle) 14 else 22, 215, 245, 232)
            strokeWidth = 1.1f
            isAntiAlias = true
        }
        val shadowFiber = Paint().apply {
            color = android.graphics.Color.argb(if (subtle) 18 else 28, 0, 0, 0)
            strokeWidth = 1.2f
            isAntiAlias = true
        }
        val nodePaint = Paint().apply {
            color = android.graphics.Color.argb(if (subtle) 12 else 20, 34, 255, 122)
            isAntiAlias = false
        }
        val w = tileW.toFloat()
        val h = tileH.toFloat()
        // 60-degree isometric carbon-triangular weave
        canvas.drawLine(0f, h, w * 0.5f, 0f, lightFiber)
        canvas.drawLine(w * 0.5f, h, w, 0f, lightFiber)
        canvas.drawLine(0f, 0f, w * 0.5f, h, shadowFiber)
        canvas.drawLine(w * 0.5f, 0f, w, h, shadowFiber)
        canvas.drawLine(0f, h * 0.5f, w, h * 0.5f, shadowFiber)
        canvas.drawRect(0f, 0f, 1.5f, 1.5f, nodePaint)
        canvas.drawRect(w * 0.5f, h * 0.5f, w * 0.5f + 1.5f, h * 0.5f + 1.5f, nodePaint)
        val imageShader = ImageShader(bitmap.asImageBitmap(), TileMode.Repeated, TileMode.Repeated)
        return ShaderBrush(imageShader)
    }
}

@Composable
fun Modifier.ironGlassSurface(
    tokens: IronPulseThemeTokens,
    subtle: Boolean = false,
    borderOverride: Color? = null,
    radiusOverride: Dp? = null,
    elevated: Boolean = false,
    ambientGlowColor: Color? = null
): Modifier {
    val effectiveRadius = radiusOverride?.let {
        if (tokens.isBoxyTheme) minOf(it, 2.dp) else it
    } ?: tokens.cardRadius
    val shape = remember(effectiveRadius) { RoundedCornerShape(effectiveRadius) }
    val showGlow = !tokens.performance.noAmbientGlow && (elevated || ambientGlowColor != null)
    val glowTint = ambientGlowColor ?: tokens.accentColor

    val topBg = when (tokens.uiTheme) {
        UiTheme.MATERIAL_YOU -> if (subtle) {
            tokens.palette.surfaceContainerLow
        } else if (elevated) {
            lerp(tokens.palette.surfaceContainerHighest, tokens.accentColor, 0.12f)
        } else {
            lerp(tokens.palette.surfaceContainerHigh, tokens.accentColor, 0.04f)
        }
        UiTheme.STUDIO_SLATE -> if (tokens.isLightTheme) {
            when {
                elevated -> Color(0xFFFFFFFF)
                subtle -> Color(0xFFF8FAFC)
                else -> Color(0xFFFFFFFF)
            }
        } else {
            when {
                elevated -> Color(0xFF25272B)
                subtle -> Color(0xFF18191B)
                else -> Color(0xFF1E1F22)
            }
        }
        UiTheme.AMOLED_STEALTH -> when {
            elevated -> Color(0xFF0B1018)
            subtle -> Color(0xFF040609)
            else -> Color(0xFF070A10)
        }
        UiTheme.FRUTIGER_AERO -> if (tokens.isAeroNight) {
            when {
                elevated -> Color(0xFF214275)
                subtle -> Color(0xFF132747)
                else -> Color(0xFF1A3560)
            }
        } else {
            when {
                elevated -> Color(0xFFFFFFFF)
                subtle -> Color(0xFFF2FAFF)
                else -> Color(0xFFFCFEFF)
            }
        }
        UiTheme.GTA_VI -> when {
            elevated -> Color(0xEC272842)
            subtle -> Color(0xE0141628)
            else -> Color(0xE51C1E33)
        }
        UiTheme.CHRISTMAS_PINE -> when {
            elevated -> Color(0xEC163E2D)
            subtle -> Color(0xE0091E15)
            else -> Color(0xE80E2B1F)
        }
        UiTheme.MATCHDAY_PITCH -> when {
            elevated -> Color(0xF5141B22)
            subtle -> Color(0xEC090C10)
            else -> Color(0xF20E1318)
        }
    }
    val bottomBg = when (tokens.uiTheme) {
        UiTheme.MATERIAL_YOU -> if (subtle) {
            tokens.palette.surfaceContainerLowest
        } else if (elevated) {
            tokens.palette.surfaceContainer
        } else {
            tokens.palette.surfaceContainerLow
        }
        UiTheme.STUDIO_SLATE -> topBg
        UiTheme.AMOLED_STEALTH -> when {
            elevated -> Color(0xFF020408)
            subtle -> Color(0xFF000000)
            else -> Color(0xFF010204)
        }
        UiTheme.FRUTIGER_AERO -> if (tokens.isAeroNight) {
            when {
                elevated -> Color(0xFF0E203D)
                subtle -> Color(0xFF0C1A32)
                else -> Color(0xFF102444)
            }
        } else {
            when {
                elevated -> Color(0xFFDDF3FF)
                subtle -> Color(0xFFE6F5FF)
                else -> Color(0xFFECF8FF)
            }
        }
        UiTheme.GTA_VI -> when {
            elevated -> Color(0xF215172B)
            subtle -> Color(0xEB101221)
            else -> Color(0xEF121424)
        }
        UiTheme.CHRISTMAS_PINE -> when {
            elevated -> Color(0xF2081B13)
            subtle -> Color(0xEB05130D)
            else -> Color(0xEF071710)
        }
        UiTheme.MATCHDAY_PITCH -> when {
            elevated -> Color(0xFA0B0F14)
            subtle -> Color(0xF506080B)
            else -> Color(0xF8080B0E)
        }
    }

    val resolvedBorder = borderOverride ?: when {
        elevated && tokens.uiTheme == UiTheme.STUDIO_SLATE ->
            tokens.accentColor.copy(alpha = if (tokens.isLightTheme) 0.44f else 0.40f)
        tokens.uiTheme == UiTheme.STUDIO_SLATE -> if (tokens.isLightTheme) {
            if (subtle) Color(0xFFE2E8F0) else Color(0xFFCBD5E1)
        } else {
            if (subtle) Color(0xFF25272D) else Color(0xFF30333A)
        }
        elevated && tokens.uiTheme == UiTheme.AMOLED_STEALTH -> glowTint.copy(alpha = 0.44f)
        tokens.uiTheme == UiTheme.AMOLED_STEALTH -> if (subtle) Color(0xFF141B26) else Color(0xFF1D2736)
        elevated && tokens.uiTheme == UiTheme.FRUTIGER_AERO -> if (tokens.isAeroNight) Color(0x887DD3FC) else Color(0x850088CC)
        tokens.uiTheme == UiTheme.FRUTIGER_AERO -> if (tokens.isAeroNight) Color(0x4A5BC6FA) else Color(0x520088CC)
        elevated && tokens.uiTheme == UiTheme.GTA_VI -> Color(0x6EE58FA9)
        tokens.uiTheme == UiTheme.GTA_VI -> if (subtle) Color(0x2C7D749E) else Color(0x40A48FA8)
        elevated && tokens.uiTheme == UiTheme.CHRISTMAS_PINE -> Color(0x7AF4C452)
        tokens.uiTheme == UiTheme.CHRISTMAS_PINE -> if (subtle) Color(0x34295843) else Color(0x4EF4C452)
        elevated && tokens.uiTheme == UiTheme.MATCHDAY_PITCH -> Color(0xC822FF7A)
        tokens.uiTheme == UiTheme.MATCHDAY_PITCH -> if (subtle) Color(0x502B3D4A) else Color(0x7E00E5FF)
        elevated -> tokens.accentColor.copy(alpha = 0.34f)
        else -> tokens.palette.outlineVariant.copy(alpha = if (subtle) 0.42f else 0.72f)
    }
    val borderWidth = when {
        tokens.uiTheme == UiTheme.MATCHDAY_PITCH && (borderOverride != null || elevated) -> 1.4.dp
        tokens.uiTheme == UiTheme.MATCHDAY_PITCH -> 1.1.dp
        tokens.uiTheme == UiTheme.STUDIO_SLATE -> 1.dp
        borderOverride != null || elevated -> 1.2.dp
        else -> 1.dp
    }

    return this
        .clip(shape)
        .drawWithCache {
            val baseBrush = Brush.verticalGradient(listOf(topBg, bottomBg))
            val stealthMatrixBrush = if (tokens.uiTheme == UiTheme.AMOLED_STEALTH && !subtle && !tokens.performance.noAmbientGlow) {
                ThemeMaterialShaderCache.getAmoledStealthMatrixBrush(cellPx = 6, subtle = !elevated)
            } else null
            val matchdayCarbonBrush = if (tokens.uiTheme == UiTheme.MATCHDAY_PITCH) {
                ThemeMaterialShaderCache.getMatchdayCarbonBrush(cellPx = 10, subtle = subtle && !elevated)
            } else null

            val aeroDomeBrush = if (tokens.uiTheme == UiTheme.FRUTIGER_AERO) {
                val glossPeak = if (tokens.isAeroNight) {
                    if (elevated) 0.16f else 0.10f
                } else {
                    if (elevated) 0.64f else 0.44f
                }
                val domeTint = if (tokens.isAeroNight) Color(0xFFBAE6FD) else Color.White
                Brush.verticalGradient(
                    0.0f to domeTint.copy(alpha = glossPeak),
                    0.40f to domeTint.copy(alpha = glossPeak * 0.25f),
                    0.46f to Color.Transparent,
                    1.0f to Color.Transparent
                )
            } else null

            // Matte carbon Matchday FC & minimalist Studio Slate cards skip radial glass glow
            val glowBrush = if (showGlow && tokens.uiTheme != UiTheme.MATCHDAY_PITCH && tokens.uiTheme != UiTheme.STUDIO_SLATE) {
                val peakAlpha = when (tokens.uiTheme) {
                    UiTheme.AMOLED_STEALTH -> if (elevated) 0.14f else 0.06f
                    UiTheme.FRUTIGER_AERO -> if (tokens.isAeroNight) 0.16f else 0.11f
                    UiTheme.MATERIAL_YOU -> if (elevated) 0.12f else 0.05f
                    UiTheme.STUDIO_SLATE -> 0f
                    UiTheme.GTA_VI -> if (elevated) 0.11f else 0.05f
                    UiTheme.CHRISTMAS_PINE -> if (elevated) 0.14f else 0.06f
                    UiTheme.MATCHDAY_PITCH -> 0f
                }
                val glowRadius = (maxOf(size.width, size.height) * 0.62f)
                    .coerceAtLeast(minOf(size.width, size.height) * 0.78f)
                    .coerceAtLeast(1f)
                Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to glowTint.copy(alpha = peakAlpha),
                        0.52f to glowTint.copy(alpha = peakAlpha * 0.28f),
                        1.0f to Color.Transparent
                    ),
                    center = Offset(size.width * 0.50f, size.height * 0.24f),
                    radius = glowRadius
                )
            } else {
                null
            }
            val topGlossAlpha = when (tokens.uiTheme) {
                UiTheme.FRUTIGER_AERO -> if (tokens.isAeroNight) 0.34f else 0.85f
                UiTheme.AMOLED_STEALTH -> if (elevated) 0.46f else 0.20f
                UiTheme.MATERIAL_YOU -> if (elevated) 0.22f else 0.10f
                UiTheme.STUDIO_SLATE -> 0f
                UiTheme.GTA_VI -> if (elevated) 0.34f else 0.18f
                UiTheme.CHRISTMAS_PINE -> if (elevated) 0.42f else 0.20f
                UiTheme.MATCHDAY_PITCH -> if (elevated) 0.75f else 0.38f
            }
            val topHighlightColor = when (tokens.uiTheme) {
                UiTheme.FRUTIGER_AERO -> Color.White.copy(alpha = topGlossAlpha)
                UiTheme.AMOLED_STEALTH -> (if (elevated) glowTint else Color(0xFF94A3B8)).copy(alpha = topGlossAlpha)
                UiTheme.MATERIAL_YOU -> (if (elevated) tokens.accentColor else Color.White).copy(alpha = topGlossAlpha)
                UiTheme.STUDIO_SLATE -> Color.Transparent
                UiTheme.GTA_VI -> (if (elevated) Color(0xFFE8B590) else Color(0xFFE58FA9)).copy(alpha = topGlossAlpha)
                UiTheme.CHRISTMAS_PINE -> (if (elevated) Color(0xFFF4C452) else Color(0xFFDDF3EA)).copy(alpha = topGlossAlpha)
                UiTheme.MATCHDAY_PITCH -> (if (elevated) Color(0xFF22FF7A) else Color(0xFF00E5FF)).copy(alpha = topGlossAlpha)
            }
            val rimBrush = Brush.horizontalGradient(
                0.0f to Color.Transparent,
                0.20f to topHighlightColor.copy(alpha = topHighlightColor.alpha * 0.62f),
                0.5f to topHighlightColor,
                0.80f to topHighlightColor.copy(alpha = topHighlightColor.alpha * 0.62f),
                1.0f to Color.Transparent
            )
            val rimStrokePx = 1.25.dp.toPx()
            val insetX = effectiveRadius.toPx().coerceAtLeast(12.dp.toPx())
            val fcStripeWidthPx = 2.8.dp.toPx()
            val fcTopBarPx = 1.6.dp.toPx()
            onDrawBehind {
                drawRect(baseBrush)
                if (stealthMatrixBrush != null) {
                    drawRect(stealthMatrixBrush, alpha = if (elevated) 0.48f else 0.34f)
                }
                if (matchdayCarbonBrush != null) {
                    drawRect(matchdayCarbonBrush, alpha = if (elevated) 0.78f else if (subtle) 0.45f else 0.62f)
                }
                if (aeroDomeBrush != null) {
                    drawRect(aeroDomeBrush)
                }
                if (glowBrush != null) {
                    drawRect(glowBrush)
                }
                if (tokens.uiTheme == UiTheme.MATCHDAY_PITCH) {
                    // Crisp edge-to-edge tactical top line + left neon focus stripe on elevated FC tiles
                    drawRect(
                        color = topHighlightColor,
                        topLeft = Offset.Zero,
                        size = Size(size.width, fcTopBarPx)
                    )
                    if (elevated) {
                        drawRect(
                            color = Color(0xFF22FF7A).copy(alpha = 0.92f),
                            topLeft = Offset.Zero,
                            size = Size(fcStripeWidthPx, size.height)
                        )
                    }
                } else if (tokens.uiTheme != UiTheme.STUDIO_SLATE && size.width > insetX * 2f) {
                    drawLine(
                        brush = rimBrush,
                        start = Offset(insetX, rimStrokePx * 0.65f),
                        end = Offset(size.width - insetX, rimStrokePx * 0.65f),
                        strokeWidth = rimStrokePx
                    )
                }
            }
        }
        .border(width = borderWidth, color = resolvedBorder, shape = shape)
}

@Composable
fun Modifier.ironGlassBar(
    tokens: IronPulseThemeTokens,
    shapeRadius: Dp = 0.dp,
    topHairlineColor: Color? = null,
    bottomHairlineColor: Color? = null
): Modifier {
    val effectiveRadius = if (tokens.isBoxyTheme) minOf(shapeRadius, 2.dp) else shapeRadius
    val shape = remember(effectiveRadius) { RoundedCornerShape(effectiveRadius) }
    val showGlow = !tokens.performance.noAmbientGlow

    return this
        .clip(shape)
        .drawWithCache {
            val strokePx = 1.dp.toPx()
            val topBg = when (tokens.uiTheme) {
                UiTheme.MATERIAL_YOU -> tokens.palette.surfaceContainerHigh.copy(alpha = 0.96f)
                UiTheme.STUDIO_SLATE -> if (tokens.isLightTheme) Color(0xFAFFFFFF) else Color(0xF818191B)
                UiTheme.AMOLED_STEALTH -> Color(0xF005080D)
                UiTheme.FRUTIGER_AERO -> if (tokens.isAeroNight) Color(0xEC18335E) else Color(0xF4FFFFFF)
                UiTheme.GTA_VI -> Color(0xEE181A2E)
                UiTheme.CHRISTMAS_PINE -> Color(0xEE0D291D)
                UiTheme.MATCHDAY_PITCH -> Color(0xF50E1319)
            }
            val bottomBg = when (tokens.uiTheme) {
                UiTheme.MATERIAL_YOU -> tokens.palette.surfaceContainer.copy(alpha = 0.98f)
                UiTheme.STUDIO_SLATE -> topBg
                UiTheme.AMOLED_STEALTH -> Color(0xF8000000)
                UiTheme.FRUTIGER_AERO -> if (tokens.isAeroNight) Color(0xF00D1E38) else Color(0xF0E6F6FF)
                UiTheme.GTA_VI -> Color(0xF5101220)
                UiTheme.CHRISTMAS_PINE -> Color(0xF506150F)
                UiTheme.MATCHDAY_PITCH -> Color(0xFA06090C)
            }
            val barBrush = Brush.verticalGradient(listOf(topBg, bottomBg))
            val matchdayCarbonBrush = if (tokens.uiTheme == UiTheme.MATCHDAY_PITCH) {
                ThemeMaterialShaderCache.getMatchdayCarbonBrush(cellPx = 10, subtle = true)
            } else null
            val accentEdgeBrush = if (showGlow && tokens.uiTheme != UiTheme.STUDIO_SLATE) {
                Brush.horizontalGradient(
                    0.0f to Color.Transparent,
                    0.5f to tokens.accentColor.copy(
                        alpha = when (tokens.uiTheme) {
                            UiTheme.AMOLED_STEALTH -> 0.28f
                            UiTheme.FRUTIGER_AERO -> 0.30f
                            UiTheme.MATERIAL_YOU -> 0.18f
                            UiTheme.STUDIO_SLATE -> 0f
                            UiTheme.GTA_VI -> 0.24f
                            UiTheme.CHRISTMAS_PINE -> 0.30f
                            UiTheme.MATCHDAY_PITCH -> 0.56f
                        }
                    ),
                    1.0f to Color.Transparent
                )
            } else {
                null
            }
            onDrawBehind {
                drawRect(barBrush)
                if (matchdayCarbonBrush != null) {
                    drawRect(matchdayCarbonBrush, alpha = 0.55f)
                }
                if (topHairlineColor != null) {
                    drawLine(
                        color = topHairlineColor,
                        start = Offset(0f, strokePx * 0.5f),
                        end = Offset(size.width, strokePx * 0.5f),
                        strokeWidth = strokePx
                    )
                    if (accentEdgeBrush != null) {
                        drawLine(
                            brush = accentEdgeBrush,
                            start = Offset(0f, strokePx * 1.1f),
                            end = Offset(size.width, strokePx * 1.1f),
                            strokeWidth = strokePx * 1.2f
                        )
                    }
                }
                if (bottomHairlineColor != null) {
                    drawLine(
                        color = bottomHairlineColor,
                        start = Offset(0f, size.height - strokePx * 0.5f),
                        end = Offset(size.width, size.height - strokePx * 0.5f),
                        strokeWidth = strokePx
                    )
                    if (accentEdgeBrush != null) {
                        drawLine(
                            brush = accentEdgeBrush,
                            start = Offset(0f, size.height - strokePx * 1.1f),
                            end = Offset(size.width, size.height - strokePx * 1.1f),
                            strokeWidth = strokePx * 1.2f
                        )
                    }
                }
            }
        }
}

@Composable
fun Modifier.ironTonalControl(
    tokens: IronPulseThemeTokens,
    shape: Shape,
    baseColor: Color,
    isAccent: Boolean = false,
    glossAlphaMultiplier: Float = 1f
): Modifier {
    if (baseColor.alpha < 0.02f) {
        return this.clip(shape).background(baseColor, shape)
    }

    return when (tokens.uiTheme) {
        UiTheme.GTA_VI -> {
            if (!isAccent) {
                this.clip(shape).background(baseColor, shape)
            } else {
                val alpha = baseColor.alpha.coerceIn(0.08f, 1f)
                val gradient = if (baseColor == tokens.accentColor && alpha >= 0.85f) {
                    Brush.horizontalGradient(listOf(Color(0xFFE58FA9), Color(0xFFD688B0)))
                } else {
                    val opaque = baseColor.copy(alpha = 1f)
                    Brush.verticalGradient(
                        listOf(
                            lerp(opaque, Color.White, 0.08f).copy(alpha = alpha),
                            opaque.copy(alpha = alpha)
                        )
                    )
                }
                this.clip(shape).background(gradient, shape)
            }
        }

        UiTheme.CHRISTMAS_PINE -> {
            if (!isAccent) {
                this.clip(shape).background(baseColor, shape)
            } else {
                val alpha = baseColor.alpha.coerceIn(0.08f, 1f)
                val gradient = if (baseColor == tokens.accentColor && alpha >= 0.85f) {
                    Brush.horizontalGradient(listOf(Color(0xFFF6D068), Color(0xFFE6AC39)))
                } else {
                    val opaque = baseColor.copy(alpha = 1f)
                    Brush.verticalGradient(
                        listOf(
                            lerp(opaque, Color(0xFFFFF7D6), 0.14f).copy(alpha = alpha),
                            opaque.copy(alpha = alpha)
                        )
                    )
                }
                this.clip(shape).background(gradient, shape)
            }
        }

        UiTheme.MATCHDAY_PITCH -> {
            val alpha = baseColor.alpha.coerceIn(0.08f, 1f)
            val isPrimaryAccentFill = isAccent && alpha >= 0.72f
            val matchdayCarbon = ThemeMaterialShaderCache.getMatchdayCarbonBrush(
                cellPx = 8,
                subtle = !isPrimaryAccentFill
            )
            if (isPrimaryAccentFill) {
                val gradient = if (baseColor == tokens.accentColor) {
                    Brush.horizontalGradient(listOf(Color(0xFF22FF7A), Color(0xFF0FE67D)))
                } else {
                    val opaque = baseColor.copy(alpha = 1f)
                    Brush.verticalGradient(
                        listOf(
                            lerp(opaque, Color(0xFFE0FFF4), 0.12f).copy(alpha = alpha),
                            lerp(opaque, Color(0xFF06100C), 0.16f).copy(alpha = alpha)
                        )
                    )
                }
                this
                    .clip(shape)
                    .background(gradient, shape)
                    .drawWithCache {
                        val stripeW = 3.dp.toPx()
                        onDrawBehind {
                            drawRect(matchdayCarbon, alpha = 0.22f)
                            drawRect(
                                color = Color(0xFF04130B).copy(alpha = 0.34f),
                                topLeft = Offset.Zero,
                                size = Size(stripeW, size.height)
                            )
                        }
                    }
            } else {
                val opaque = baseColor.copy(alpha = 1f)
                val darkCarbonTop = lerp(opaque, Color(0xFF141B22), 0.45f).copy(alpha = alpha)
                val darkCarbonBottom = lerp(opaque, Color(0xFF070A0E), 0.65f).copy(alpha = alpha)
                this
                    .clip(shape)
                    .background(Brush.verticalGradient(listOf(darkCarbonTop, darkCarbonBottom)), shape)
                    .drawWithCache {
                        val topRimH = 1.dp.toPx()
                        val topTint = if (isAccent) Color(0xFF22FF7A).copy(alpha = 0.72f) else Color(0xFF00E5FF).copy(alpha = 0.42f)
                        onDrawBehind {
                            drawRect(matchdayCarbon, alpha = 0.62f)
                            drawRect(
                                color = topTint,
                                topLeft = Offset.Zero,
                                size = Size(size.width, topRimH)
                            )
                        }
                    }
            }
        }

        UiTheme.AMOLED_STEALTH -> {
            val alpha = baseColor.alpha.coerceIn(0.05f, 1f)
            val opaque = baseColor.copy(alpha = 1f)
            val topStop = if (isAccent) {
                lerp(opaque, Color.White, 0.14f).copy(alpha = alpha)
            } else {
                lerp(opaque, Color(0xFF1E293B), 0.10f).copy(alpha = alpha)
            }
            val bottomStop = if (isAccent) {
                lerp(opaque, Color.Black, 0.12f).copy(alpha = alpha)
            } else {
                lerp(opaque, Color.Black, 0.25f).copy(alpha = alpha)
            }
            this.clip(shape).background(Brush.verticalGradient(listOf(topStop, bottomStop)), shape)
        }

        UiTheme.MATERIAL_YOU -> {
            if (!isAccent) {
                this.clip(shape).background(baseColor, shape)
            } else {
                val alpha = baseColor.alpha.coerceIn(0.08f, 1f)
                val opaque = baseColor.copy(alpha = 1f)
                val gradient = Brush.verticalGradient(
                    listOf(
                        lerp(opaque, Color.White, 0.10f).copy(alpha = alpha),
                        opaque.copy(alpha = alpha)
                    )
                )
                this.clip(shape).background(gradient, shape)
            }
        }

        UiTheme.STUDIO_SLATE -> {
            this.clip(shape).background(baseColor, shape)
        }

        UiTheme.FRUTIGER_AERO -> {
            val isNight = tokens.isAeroNight
            val isPrimarySkyAccent = isAccent && baseColor == tokens.accentColor
            val alpha = baseColor.alpha.coerceIn(0.05f, 1f)
            val opaqueBase = baseColor.copy(alpha = 1f)

            val topStop: Color
            val midStop: Color
            val bottomStop: Color
            if (isPrimarySkyAccent) {
                topStop = if (isNight) Color(0xFF67D8FF) else Color(0xFF38BDF8)
                midStop = if (isNight) Color(0xFF0EA5E9) else Color(0xFF0284C7)
                bottomStop = if (isNight) Color(0xFF0369A1) else Color(0xFF005A94)
            } else if (isAccent && alpha >= 0.72f) {
                topStop = lerp(opaqueBase, Color.White, 0.26f).copy(alpha = alpha)
                midStop = opaqueBase.copy(alpha = alpha)
                bottomStop = lerp(opaqueBase, Color.Black, 0.12f).copy(alpha = alpha)
            } else if (isAccent) {
                topStop = lerp(opaqueBase, Color.White, 0.18f).copy(alpha = alpha)
                midStop = baseColor
                bottomStop = lerp(opaqueBase, Color(0xFFC5EBFF), 0.16f).copy(alpha = alpha)
            } else {
                val glossAlpha = (if (isNight) 0.12f else 0.40f) * glossAlphaMultiplier
                topStop = lerp(opaqueBase, Color.White, glossAlpha.coerceIn(0f, 0.6f)).copy(alpha = alpha)
                midStop = baseColor
                bottomStop = lerp(opaqueBase, if (isNight) Color(0xFF0B1C38) else Color(0xFFD6EFFF), 0.12f).copy(alpha = alpha)
            }

            this
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        0.0f to topStop,
                        0.48f to midStop,
                        1.0f to bottomStop
                    ),
                    shape
                )
        }
    }
}

/**
 * Canonical tonal/glossy surface for IronPulse buttons, pills, badges, and cards.
 * Keeps touch-target expansion (`minimumInteractiveComponentSize`) strictly on an outer transparent
 * wrapper while drawing shape clipping, tonal/glossy fill, border, and ripple on the exact same
 * inner visual box—preventing fill from ever spilling outside borders in any theme.
 */
@Composable
fun IronPulseTonalSurface(
    shape: Shape,
    baseColor: Color,
    modifier: Modifier = Modifier,
    visualModifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    isAccent: Boolean = false,
    glossAlphaMultiplier: Float = 1f,
    border: BorderStroke? = null,
    contentColor: Color = Color.Unspecified,
    pressedScale: Float = 0.96f,
    enableTactilePress: Boolean = onClick != null,
    minTouchTarget: Boolean = onClick != null,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    val resolvedContentColor = when {
        contentColor != Color.Unspecified -> contentColor
        isAccent -> tokens.onAccentColor
        else -> tokens.palette.onSurface
    }
    val interactiveOuterModifier = if (onClick != null) {
        Modifier
            .then(
                if (enableTactilePress) {
                    Modifier.tactilePress(
                        enabled = enabled,
                        pressedScale = pressedScale,
                        disabledByPerf = tokens.performance.noAnimations
                    )
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .then(
                if (minTouchTarget) {
                    Modifier.layout { measurable, constraints ->
                        // Measure visual child with exact caller constraints (not inflated to 48.dp)
                        val placeable = measurable.measure(constraints)
                        val minTouchPx = 48.dp.roundToPx()
                        val w = maxOf(placeable.width, minTouchPx)
                            .coerceIn(constraints.minWidth, maxOf(constraints.maxWidth, minTouchPx))
                        val h = maxOf(placeable.height, minTouchPx)
                            .coerceIn(constraints.minHeight, maxOf(constraints.maxHeight, minTouchPx))
                        layout(w, h) {
                            placeable.placeRelative(
                                (w - placeable.width) / 2,
                                (h - placeable.height) / 2
                            )
                        }
                    }
                } else {
                    Modifier
                }
            )
    } else {
        Modifier
    }

    val effectiveShape = if (tokens.isBoxyTheme) tokens.buttonShape else shape
    val resolvedBorder = border ?: if (tokens.isBoxyTheme && baseColor.alpha >= 0.08f) {
        BorderStroke(
            width = if (isAccent) 1.4.dp else 1.1.dp,
            color = if (isAccent) Color(0xFF22FF7A) else Color(0x7A00E5FF)
        )
    } else null

    Box(
        modifier = modifier.then(interactiveOuterModifier),
        contentAlignment = Alignment.Center,
        propagateMinConstraints = true
    ) {
        Box(
            modifier = visualModifier
                .clip(effectiveShape)
                .ironTonalControl(
                    tokens = tokens,
                    shape = effectiveShape,
                    baseColor = baseColor,
                    isAccent = isAccent,
                    glossAlphaMultiplier = glossAlphaMultiplier
                )
                .then(if (resolvedBorder != null) Modifier.border(resolvedBorder, effectiveShape) else Modifier)
                .then(if (onClick != null) Modifier.indication(interactionSource, ripple()) else Modifier),
            contentAlignment = contentAlignment,
            propagateMinConstraints = false
        ) {
            CompositionLocalProvider(LocalContentColor provides resolvedContentColor) {
                content()
            }
        }
    }
}

@Composable
fun IronPulseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = LocalIronPulseTokens.current.buttonShape,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    if (tokens.uiTheme != UiTheme.FRUTIGER_AERO && tokens.uiTheme != UiTheme.MATCHDAY_PITCH) {
        Button(
            onClick = onClick,
            modifier = modifier.tactilePress(
                enabled = enabled,
                pressedScale = 0.962f,
                disabledByPerf = tokens.performance.noAnimations
            ),
            enabled = enabled,
            shape = shape,
            colors = colors,
            border = border,
            contentPadding = contentPadding,
            content = content
        )
        return
    }
    val effectiveShape = if (tokens.isBoxyTheme) tokens.buttonShape else shape
    val rawContainerColor = if (enabled) colors.containerColor else colors.disabledContainerColor
    val effectiveContainerColor = if (rawContainerColor == Color.Unspecified) tokens.accentColor else rawContainerColor
    val rawContentColor = if (enabled) colors.contentColor else colors.disabledContentColor
    val effectiveContentColor = if (rawContentColor == Color.Unspecified) tokens.onAccentColor else rawContentColor
    val isTransparent = effectiveContainerColor.alpha < 0.02f
    val isVibrant = !isTransparent &&
        effectiveContainerColor != tokens.controlBg &&
        effectiveContainerColor != tokens.wellBg &&
        effectiveContainerColor != tokens.subtleChipBg
    val resolvedBorder = border ?: if (tokens.isBoxyTheme) {
        BorderStroke(
            width = if (isVibrant) 1.5.dp else 1.2.dp,
            color = if (!enabled) {
                tokens.subtleBorderColor
            } else if (isVibrant) {
                Color(0xFF22FF7A)
            } else {
                Color(0x9400E5FF)
            }
        )
    } else null

    IronPulseTonalSurface(
        onClick = onClick,
        enabled = enabled,
        shape = effectiveShape,
        baseColor = effectiveContainerColor,
        isAccent = isVibrant,
        glossAlphaMultiplier = if (enabled) 1f else 0.45f,
        border = resolvedBorder,
        contentColor = effectiveContentColor,
        pressedScale = 0.962f,
        enableTactilePress = true,
        modifier = modifier,
        visualModifier = Modifier.defaultMinSize(
            minWidth = ButtonDefaults.MinWidth,
            minHeight = ButtonDefaults.MinHeight
        )
    ) {
        Row(
            modifier = Modifier.padding(contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun IronPulseOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = LocalIronPulseTokens.current.buttonShape,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
    border: BorderStroke? = ButtonDefaults.outlinedButtonBorder(enabled),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    if (tokens.uiTheme != UiTheme.FRUTIGER_AERO && tokens.uiTheme != UiTheme.MATCHDAY_PITCH) {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.tactilePress(
                enabled = enabled,
                pressedScale = 0.962f,
                disabledByPerf = tokens.performance.noAnimations
            ),
            enabled = enabled,
            shape = shape,
            colors = colors,
            border = border,
            contentPadding = contentPadding,
            content = content
        )
        return
    }
    val effectiveShape = if (tokens.isBoxyTheme) tokens.buttonShape else shape
    val rawContainer = if (enabled) colors.containerColor else colors.disabledContainerColor
    val baseGlassColor = if (tokens.uiTheme == UiTheme.MATCHDAY_PITCH) {
        if (rawContainer.alpha < 0.02f) {
            if (enabled) Color(0xFF0E141B) else Color(0x880B1015)
        } else {
            rawContainer
        }
    } else if (rawContainer.alpha < 0.02f) {
        val frosted = if (tokens.isAeroNight) Color(0xFF1A3359) else Color(0xFFEAF6FF)
        if (enabled) frosted else frosted.copy(alpha = 0.55f)
    } else {
        rawContainer
    }
    val effectiveContentColor = if (enabled) {
        if (colors.contentColor == Color.Unspecified) tokens.palette.onSurface else colors.contentColor
    } else {
        colors.disabledContentColor
    }
    val resolvedBorder = if (tokens.uiTheme == UiTheme.MATCHDAY_PITCH) {
        BorderStroke(
            width = 1.25.dp,
            color = if (enabled) Color(0xAA00E5FF) else Color(0x442B3D4A)
        )
    } else border

    IronPulseTonalSurface(
        onClick = onClick,
        enabled = enabled,
        shape = effectiveShape,
        baseColor = baseGlassColor,
        isAccent = false,
        glossAlphaMultiplier = if (enabled) 1f else 0.45f,
        border = resolvedBorder,
        contentColor = effectiveContentColor,
        pressedScale = 0.962f,
        enableTactilePress = true,
        modifier = modifier,
        visualModifier = Modifier.defaultMinSize(
            minWidth = ButtonDefaults.MinWidth,
            minHeight = ButtonDefaults.MinHeight
        )
    ) {
        Row(
            modifier = Modifier.padding(contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

private val IronPulseTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 32.sp,
        lineHeight = 36.sp,
        fontFeatureSettings = "tnum"
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 25.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontFeatureSettings = "tnum"
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum"
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontFeatureSettings = "tnum"
    )
)

@Composable
fun IronPulseTheme(
    prefs: AppPreferences = AppPreferences(),
    timePhase: DayTimePhase = DayTimePhase.MORNING,
    content: @Composable () -> Unit
) {
    val uiTheme = prefs.uiTheme
    val isAero = uiTheme == UiTheme.FRUTIGER_AERO
    val isStudioSlate = uiTheme == UiTheme.STUDIO_SLATE
    val isGtaVi = uiTheme == UiTheme.GTA_VI
    val isChristmas = uiTheme == UiTheme.CHRISTMAS_PINE
    val isMatchday = uiTheme == UiTheme.MATCHDAY_PITCH
    val isAeroNight = isAero && timePhase == DayTimePhase.NIGHT
    val isLightAero = isAero && !isAeroNight
    val isSlateDark = isStudioSlate && timePhase == DayTimePhase.NIGHT
    val isSlateLight = isStudioSlate && !isSlateDark
    val isLightTheme = isLightAero || isSlateLight
    val isDefaultAccent = prefs.accentColorHex.equals(
        MaterialYouColorEngine.DEFAULT_ACCENT_COLOR,
        ignoreCase = true
    )
    val effectiveAccentHex = when {
        // Exclusive themes lock their signature palette while keeping saved custom colors intact
        isAero -> MaterialYouColorEngine.AERO_SKY_ACCENT
        isGtaVi -> MaterialYouColorEngine.VICE_MAGENTA_ACCENT
        isChristmas -> MaterialYouColorEngine.CHRISTMAS_GOLD_ACCENT
        isMatchday -> MaterialYouColorEngine.MATCHDAY_NEON_GREEN_ACCENT
        isStudioSlate && !prefs.hasExplicitAccent -> if (isSlateLight) {
            MaterialYouColorEngine.STUDIO_SLATE_LIGHT_ACCENT
        } else {
            MaterialYouColorEngine.STUDIO_SLATE_DARK_ACCENT
        }
        uiTheme == UiTheme.AMOLED_STEALTH && !prefs.hasExplicitAccent && isDefaultAccent ->
            MaterialYouColorEngine.AMOLED_STEALTH_CYAN_ACCENT
        else -> prefs.accentColorHex
    }

    val effectiveTintOverride = when {
        uiTheme.isExclusive || isStudioSlate -> null
        else -> prefs.materialTintColorHex
    }
    val effectiveTintHex = effectiveTintOverride ?: when {
        isAeroNight -> "#162A52"
        isSlateLight -> "#F8FAFC"
        else -> MaterialYouColorEngine.defaultTintForTheme(uiTheme)
    }

    val palette = remember(
        effectiveAccentHex,
        effectiveTintOverride,
        uiTheme,
        isLightAero,
        isAeroNight,
        isGtaVi,
        isChristmas,
        isMatchday,
        isStudioSlate,
        isSlateLight
    ) {
        MaterialYouColorEngine.generateMaterialYouPalette(
            seedHex = effectiveAccentHex,
            surfaceTintOverrideHex = effectiveTintOverride,
            isLight = isLightAero || isSlateLight,
            isAeroNight = isAeroNight,
            isGtaVice = isGtaVi,
            isChristmas = isChristmas,
            isMatchday = isMatchday,
            isStudioSlate = isStudioSlate
        )
    }

    val phaseTokens = remember(timePhase, isLightAero, isAeroNight, isGtaVi, isChristmas, isMatchday, isStudioSlate, isSlateLight) {
        when {
            isStudioSlate -> if (isSlateLight) PhaseThemeTokens(
                phase = timePhase,
                accentHex = "#3B5BDB",
                accentBrightHex = "#4F6DF5",
                accent = Color(0xFF3B5BDB),
                accentBright = Color(0xFF4F6DF5),
                heroStart = Color(0xFFFFFFFF),
                heroMid = Color(0xFFF8FAFC),
                heroEnd = Color(0xFFF1F5F9),
                heroBorder = Color(0xFFCBD5E1),
                headerBorder = Color(0xFFE2E8F0),
                glowPrimary = Color(0x103B5BDB),
                glowSecondary = Color(0x086366F1)
            ) else PhaseThemeTokens(
                phase = timePhase,
                accentHex = "#8AB4F8",
                accentBrightHex = "#A5B4FC",
                accent = Color(0xFF8AB4F8),
                accentBright = Color(0xFFA5B4FC),
                heroStart = Color(0xFF1E1F22),
                heroMid = Color(0xFF1B1C1F),
                heroEnd = Color(0xFF18191B),
                heroBorder = Color(0xFF30333A),
                headerBorder = Color(0xFF2B2D33),
                glowPrimary = Color(0x148AB4F8),
                glowSecondary = Color(0x0C818CF8)
            )
            isChristmas -> PhaseThemeTokens(
                phase = timePhase,
                accentHex = "#F4C452",
                accentBrightHex = "#FFE394",
                accent = Color(0xFFF4C452),
                accentBright = Color(0xFFFFE394),
                heroStart = Color(0xDF163E2C),
                heroMid = Color(0xD80E2B1E),
                heroEnd = Color(0xE8071710),
                heroBorder = Color(0x88F4C452),
                headerBorder = Color(0x66DDF3EA),
                glowPrimary = Color(0x30F4C452),
                glowSecondary = Color(0x22E05A66)
            )
            isMatchday -> PhaseThemeTokens(
                phase = timePhase,
                accentHex = "#22FF7A",
                accentBrightHex = "#00E5FF",
                accent = Color(0xFF22FF7A),
                accentBright = Color(0xFF00E5FF),
                heroStart = Color(0xF0121820),
                heroMid = Color(0xEA0C1117),
                heroEnd = Color(0xF4070A0E),
                heroBorder = Color(0xAC22FF7A),
                headerBorder = Color(0x8800E5FF),
                glowPrimary = Color(0x3222FF7A),
                glowSecondary = Color(0x2400E5FF)
            )
            isGtaVi -> PhaseThemeTokens(
                phase = timePhase,
                accentHex = "#E58FA9",
                accentBrightHex = "#86CBD6",
                accent = Color(0xFFE58FA9),
                accentBright = Color(0xFF86CBD6),
                heroStart = Color(0xDD2B2542),
                heroMid = Color(0xD21D1D34),
                heroEnd = Color(0xE5111322),
                heroBorder = Color(0x7AE58FA9),
                headerBorder = Color(0x5E86CBD6),
                glowPrimary = Color(0x2AE58FA9),
                glowSecondary = Color(0x2086CBD6)
            )
            isAeroNight -> PhaseThemeTokens(
                phase = DayTimePhase.NIGHT,
                accentHex = "#38BDF8",
                accentBrightHex = "#7DD3FC",
                accent = Color(0xFF38BDF8),
                accentBright = Color(0xFF7DD3FC),
                heroStart = Color(0xDE1C3A6B),
                heroMid = Color(0xDC16335A),
                heroEnd = Color(0xE011344A),
                heroBorder = Color(0x995BC6FA),
                headerBorder = Color(0x8838BDF8),
                glowPrimary = Color(0x3838BDF8),
                glowSecondary = Color(0x2E2DD4BF)
            )
            else -> resolvePhaseThemeTokens(timePhase, isLight = isLightAero)
        }
    }

    val fontPack = remember(uiTheme) { resolveThemeFontPack(uiTheme) }
    val themeTypography = remember(uiTheme) { buildIronPulseTypography(uiTheme) }

    val tokens = remember(
        uiTheme,
        palette,
        effectiveTintHex,
        timePhase,
        phaseTokens,
        prefs,
        isAero,
        isStudioSlate,
        isSlateLight,
        isGtaVi,
        isChristmas,
        isMatchday,
        isAeroNight,
        isLightTheme,
        fontPack
    ) {
        val canvasBg = when (uiTheme) {
            UiTheme.MATERIAL_YOU -> palette.surface
            UiTheme.STUDIO_SLATE -> if (isSlateLight) Color(0xFFF8FAFC) else Color(0xFF131314)
            UiTheme.AMOLED_STEALTH -> Color(0xFF000000)
            UiTheme.FRUTIGER_AERO -> if (isAeroNight) Color(0xFF162A52) else Color(0xFF7FD9FF)
            UiTheme.GTA_VI -> Color(0xFF101220)
            UiTheme.CHRISTMAS_PINE -> Color(0xFF061710)
            UiTheme.MATCHDAY_PITCH -> Color(0xFF06090C)
        }
        val canvasSecondaryBg = when (uiTheme) {
            UiTheme.MATERIAL_YOU -> palette.surfaceContainerLowest
            UiTheme.STUDIO_SLATE -> if (isSlateLight) Color(0xFFFFFFFF) else Color(0xFF18191B)
            UiTheme.AMOLED_STEALTH -> Color(0xFF000000)
            UiTheme.FRUTIGER_AERO -> if (isAeroNight) Color(0xFF0F3D3E) else Color(0xFFDFFCE9)
            UiTheme.GTA_VI -> Color(0xFF1E1F36)
            UiTheme.CHRISTMAS_PINE -> Color(0xFF0D2B1E)
            UiTheme.MATCHDAY_PITCH -> Color(0xFF0E141A)
        }
        val borderColor = when (uiTheme) {
            UiTheme.MATERIAL_YOU -> palette.outlineVariant.copy(alpha = 0.56f)
            UiTheme.STUDIO_SLATE -> if (isSlateLight) Color(0xFFCBD5E1) else Color(0xFF32353B)
            UiTheme.AMOLED_STEALTH -> palette.primary.copy(alpha = 0.34f)
            UiTheme.FRUTIGER_AERO -> if (isAeroNight) Color(0x585BC6FA) else Color(0x580088CC)
            UiTheme.GTA_VI -> Color(0x46E58FA9)
            UiTheme.CHRISTMAS_PINE -> Color(0x56F4C452)
            UiTheme.MATCHDAY_PITCH -> Color(0x9422FF7A)
        }
        val subtleBorder = when (uiTheme) {
            UiTheme.MATERIAL_YOU -> palette.outlineVariant.copy(alpha = 0.34f)
            UiTheme.STUDIO_SLATE -> if (isSlateLight) Color(0xFFE2E8F0) else Color(0xFF26282E)
            UiTheme.AMOLED_STEALTH -> Color(0xFF151C26)
            UiTheme.FRUTIGER_AERO -> if (isAeroNight) Color(0x345BC6FA) else Color(0x380088CC)
            UiTheme.GTA_VI -> Color(0x307D749E)
            UiTheme.CHRISTMAS_PINE -> Color(0x38285440)
            UiTheme.MATCHDAY_PITCH -> Color(0x5400E5FF)
        }
        val cardRadius = when (uiTheme) {
            UiTheme.MATERIAL_YOU -> 22.dp
            UiTheme.STUDIO_SLATE -> 16.dp
            UiTheme.AMOLED_STEALTH -> 14.dp
            UiTheme.FRUTIGER_AERO -> 20.dp
            UiTheme.GTA_VI -> 18.dp
            UiTheme.CHRISTMAS_PINE -> 20.dp
            UiTheme.MATCHDAY_PITCH -> 2.dp
        }
        val buttonRadius = when (uiTheme) {
            UiTheme.MATERIAL_YOU -> 999.dp
            UiTheme.STUDIO_SLATE -> 12.dp
            UiTheme.AMOLED_STEALTH -> 12.dp
            UiTheme.FRUTIGER_AERO -> 999.dp
            UiTheme.GTA_VI -> 14.dp
            UiTheme.CHRISTMAS_PINE -> 16.dp
            UiTheme.MATCHDAY_PITCH -> 2.dp
        }
        val inputRadius = when (uiTheme) {
            UiTheme.AMOLED_STEALTH -> 12.dp
            UiTheme.STUDIO_SLATE -> 12.dp
            UiTheme.MATERIAL_YOU -> 14.dp
            UiTheme.FRUTIGER_AERO -> 14.dp
            UiTheme.GTA_VI -> 12.dp
            UiTheme.CHRISTMAS_PINE -> 14.dp
            UiTheme.MATCHDAY_PITCH -> 2.dp
        }
        val bubbleRadius = when (uiTheme) {
            UiTheme.MATERIAL_YOU -> 20.dp
            UiTheme.STUDIO_SLATE -> 16.dp
            UiTheme.AMOLED_STEALTH -> 14.dp
            UiTheme.FRUTIGER_AERO -> 18.dp
            UiTheme.GTA_VI -> 16.dp
            UiTheme.CHRISTMAS_PINE -> 18.dp
            UiTheme.MATCHDAY_PITCH -> 2.dp
        }
        val cardShape: Shape = RoundedCornerShape(cardRadius)
        val subtleCardShape: Shape = RoundedCornerShape(cardRadius)
        val buttonShape: Shape = RoundedCornerShape(buttonRadius)
        val inputShape: Shape = RoundedCornerShape(inputRadius)
        val heroScrimAlpha = when (uiTheme) {
            UiTheme.AMOLED_STEALTH -> 0.88f
            UiTheme.MATERIAL_YOU -> 0.62f
            UiTheme.STUDIO_SLATE -> if (isSlateLight) 0.08f else 0.30f
            UiTheme.FRUTIGER_AERO -> if (isAeroNight) 0.28f else 0.12f
            UiTheme.GTA_VI -> 0.30f
            UiTheme.CHRISTMAS_PINE -> 0.28f
            UiTheme.MATCHDAY_PITCH -> 0.36f
        }
        val wellBg = when (uiTheme) {
            UiTheme.MATERIAL_YOU -> palette.surfaceContainerLowest
            UiTheme.STUDIO_SLATE -> if (isSlateLight) Color(0xFFF1F5F9) else Color(0xFF18191B)
            UiTheme.AMOLED_STEALTH -> Color(0xFF020408)
            UiTheme.FRUTIGER_AERO -> if (isAeroNight) Color(0xFF0E1D36) else Color(0xFFE7F5FF)
            UiTheme.GTA_VI -> Color(0xFF111322)
            UiTheme.CHRISTMAS_PINE -> Color(0xFF05130D)
            UiTheme.MATCHDAY_PITCH -> Color(0xFF070A0E)
        }
        val controlBg = when (uiTheme) {
            UiTheme.MATERIAL_YOU -> palette.surfaceContainerHigh
            UiTheme.STUDIO_SLATE -> if (isSlateLight) Color(0xFFFFFFFF) else Color(0xFF1E1F22)
            UiTheme.AMOLED_STEALTH -> Color(0xFF0C111A)
            UiTheme.FRUTIGER_AERO -> if (isAeroNight) Color(0xFF1D3964) else Color(0xFFF6FBFF)
            UiTheme.GTA_VI -> Color(0xFF21223A)
            UiTheme.CHRISTMAS_PINE -> Color(0xFF123325)
            UiTheme.MATCHDAY_PITCH -> Color(0xFF10161D)
        }
        val subtleChipBg = when (uiTheme) {
            UiTheme.MATERIAL_YOU -> palette.surfaceContainerHigh.copy(alpha = 0.82f)
            UiTheme.STUDIO_SLATE -> if (isSlateLight) Color(0xFFF1F5F9) else Color(0xFF25272C)
            UiTheme.AMOLED_STEALTH -> Color(0xFF0A0E16)
            UiTheme.FRUTIGER_AERO -> if (isAeroNight) Color(0xFF183054) else Color(0xFFDFF2FF)
            UiTheme.GTA_VI -> Color(0xFF1A1C30)
            UiTheme.CHRISTMAS_PINE -> Color(0xFF0E291E)
            UiTheme.MATCHDAY_PITCH -> Color(0xFF0C1117)
        }
        val mutedTextColor = when (uiTheme) {
            UiTheme.AMOLED_STEALTH -> Color(0xFF94A3B8)
            UiTheme.STUDIO_SLATE -> if (isSlateLight) Color(0xFF475569) else Color(0xFF9AA0A6)
            UiTheme.FRUTIGER_AERO -> if (isAeroNight) Color(0xFFB4D3EB) else Color(0xFF24496A)
            UiTheme.MATERIAL_YOU -> palette.onSurfaceVariant
            UiTheme.GTA_VI -> Color(0xFFC4BEDA)
            UiTheme.CHRISTMAS_PINE -> Color(0xFFB6CFC2)
            UiTheme.MATCHDAY_PITCH -> Color(0xFFA2B4C0)
        }
        val cardTopHighlight = when (uiTheme) {
            UiTheme.AMOLED_STEALTH -> palette.primary.copy(alpha = 0.44f)
            UiTheme.STUDIO_SLATE -> Color.Transparent
            UiTheme.MATERIAL_YOU -> Color.White.copy(alpha = 0.07f)
            UiTheme.FRUTIGER_AERO -> if (isAeroNight) Color(0xFFBAE6FD).copy(alpha = 0.44f) else Color.White.copy(alpha = 0.88f)
            UiTheme.GTA_VI -> Color(0xFFE58FA9).copy(alpha = 0.28f)
            UiTheme.CHRISTMAS_PINE -> Color(0xFFF4C452).copy(alpha = 0.34f)
            UiTheme.MATCHDAY_PITCH -> Color(0xFF22FF7A).copy(alpha = 0.56f)
        }
        val accentTextColor = when {
            isLightAero -> Color(0xFF005F9E)
            isSlateLight -> MaterialYouColorEngine.readableAccentOnLight(palette.primary)
            isSlateDark -> palette.primary
            isAeroNight -> Color(0xFF7DD3FC)
            isGtaVi -> Color(0xFFF1ABC0)
            isChristmas -> Color(0xFFFFD873)
            isMatchday -> Color(0xFF39FF88)
            else -> palette.primary
        }
        val dividerColor = when {
            isLightAero -> Color(0x1E0B4B75)
            isSlateLight -> Color(0xFFE2E8F0)
            isSlateDark -> Color(0xFF2A2C32)
            isAeroNight -> Color(0x287DD3FC)
            isGtaVi -> Color(0x26C4BEDA)
            isChristmas -> Color(0x2CF4C452)
            isMatchday -> Color(0x2C00E5FF)
            uiTheme == UiTheme.AMOLED_STEALTH -> Color(0xFF151D28)
            else -> Color.White.copy(alpha = 0.09f)
        }
        val successColor = when {
            isLightTheme -> Color(0xFF15803D)
            isMatchday -> Color(0xFF22FF7A)
            else -> Color(0xFF4ADE80)
        }
        val warningColor = when {
            isLightTheme -> Color(0xFFB45309)
            isGtaVi -> Color(0xFFE8B590)
            isChristmas -> Color(0xFFF4C452)
            else -> Color(0xFFFBBF24)
        }
        val dangerColor = when {
            isLightTheme -> Color(0xFFB91C1C)
            isChristmas -> Color(0xFFFB7185)
            else -> Color(0xFFF87171)
        }
        val infoColor = when {
            isLightTheme -> Color(0xFF0369A1)
            isGtaVi -> Color(0xFF86CBD6)
            isChristmas -> Color(0xFFA7F3D0)
            isMatchday -> Color(0xFF00E5FF)
            else -> Color(0xFF38BDF8)
        }

        IronPulseThemeTokens(
            uiTheme = uiTheme,
            palette = palette,
            accentColor = palette.primary,
            onAccentColor = palette.onPrimary,
            accentTextColor = accentTextColor,
            dividerColor = dividerColor,
            successColor = successColor,
            warningColor = warningColor,
            dangerColor = dangerColor,
            infoColor = infoColor,
            effectiveTintColor = MaterialYouColorEngine.parseColor(effectiveTintHex, Color(0xFF070A0F)),
            canvasBg = canvasBg,
            canvasSecondaryBg = canvasSecondaryBg,
            wellBg = wellBg,
            controlBg = controlBg,
            subtleChipBg = subtleChipBg,
            mutedTextColor = mutedTextColor,
            cardTopHighlight = cardTopHighlight,
            surfaceBorderColor = borderColor,
            subtleBorderColor = subtleBorder,
            cardRadius = cardRadius,
            buttonRadius = buttonRadius,
            inputRadius = inputRadius,
            bubbleRadius = bubbleRadius,
            cardShape = cardShape,
            subtleCardShape = subtleCardShape,
            buttonShape = buttonShape,
            inputShape = inputShape,
            heroScrimAlpha = heroScrimAlpha,
            buttonHasGloss = isAero,
            isLightTheme = isLightTheme,
            isAeroNight = isAeroNight,
            accentLocked = uiTheme.isExclusive,
            fontPack = fontPack,
            timePhase = timePhase,
            phaseTokens = phaseTokens,
            performance = prefs.performance,
            lang = prefs.lang,
            clockFormat = prefs.clockFormat,
            clockStyle = prefs.clockStyle,
            clockAnimation = prefs.clockAnimation,
            animationStyle = prefs.themeAnimationStyle,
            appIconStyle = prefs.appIconStyle
        )
    }

    val motionSpec = MotionStyleCatalog.fluidSpec

    val colorScheme = remember(tokens) {
        if (tokens.isLightTheme) {
            lightColorScheme(
                primary = tokens.palette.primary,
                onPrimary = tokens.palette.onPrimary,
                primaryContainer = tokens.palette.primaryContainer,
                onPrimaryContainer = tokens.palette.onPrimaryContainer,
                secondary = tokens.palette.secondary,
                onSecondary = tokens.palette.onSecondary,
                secondaryContainer = tokens.palette.secondaryContainer,
                onSecondaryContainer = tokens.palette.onSecondaryContainer,
                tertiary = tokens.palette.tertiary,
                onTertiary = tokens.palette.onTertiary,
                tertiaryContainer = tokens.palette.tertiaryContainer,
                onTertiaryContainer = tokens.palette.onTertiaryContainer,
                background = tokens.canvasBg,
                onBackground = tokens.palette.onSurface,
                surface = tokens.canvasBg,
                onSurface = tokens.palette.onSurface,
                surfaceVariant = tokens.palette.surfaceContainerHigh,
                onSurfaceVariant = tokens.palette.onSurfaceVariant,
                surfaceContainerLowest = tokens.palette.surfaceContainerLowest,
                surfaceContainerLow = tokens.palette.surfaceContainerLow,
                surfaceContainer = tokens.palette.surfaceContainer,
                surfaceContainerHigh = tokens.palette.surfaceContainerHigh,
                surfaceContainerHighest = tokens.palette.surfaceContainerHighest,
                outline = tokens.palette.outline,
                outlineVariant = tokens.palette.outlineVariant,
                error = Color(0xFFDC2626),
                onError = Color.White
            )
        } else {
            darkColorScheme(
                primary = tokens.palette.primary,
                onPrimary = tokens.palette.onPrimary,
                primaryContainer = tokens.palette.primaryContainer,
                onPrimaryContainer = tokens.palette.onPrimaryContainer,
                secondary = tokens.palette.secondary,
                onSecondary = tokens.palette.onSecondary,
                secondaryContainer = tokens.palette.secondaryContainer,
                onSecondaryContainer = tokens.palette.onSecondaryContainer,
                tertiary = tokens.palette.tertiary,
                onTertiary = tokens.palette.onTertiary,
                tertiaryContainer = tokens.palette.tertiaryContainer,
                onTertiaryContainer = tokens.palette.onTertiaryContainer,
                background = tokens.canvasBg,
                onBackground = tokens.palette.onSurface,
                surface = tokens.canvasBg,
                onSurface = tokens.palette.onSurface,
                surfaceVariant = tokens.palette.surfaceContainerHigh,
                onSurfaceVariant = tokens.palette.onSurfaceVariant,
                surfaceContainerLowest = tokens.palette.surfaceContainerLowest,
                surfaceContainerLow = tokens.palette.surfaceContainerLow,
                surfaceContainer = tokens.palette.surfaceContainer,
                surfaceContainerHigh = tokens.palette.surfaceContainerHigh,
                surfaceContainerHighest = tokens.palette.surfaceContainerHighest,
                outline = tokens.palette.outline,
                outlineVariant = tokens.palette.outlineVariant,
                error = Color(0xFFF87171),
                onError = Color(0xFF2F0808)
            )
        }
    }

    CompositionLocalProvider(
        LocalIronPulseTokens provides tokens,
        LocalThemeMotionSpec provides motionSpec
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = themeTypography,
            content = content
        )
    }
}
