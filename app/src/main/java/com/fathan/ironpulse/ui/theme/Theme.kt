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
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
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
import com.fathan.ironpulse.model.WorkoutCtaTheme
import com.fathan.ironpulse.model.WorkoutCtaVariant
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
        heroStart = Color(0xECFFFFFF),
        heroMid = Color(0xE8F3FAFF),
        heroEnd = Color(0xE4E2F2FF),
        heroBorder = Color(0x99D97706),
        headerBorder = Color(0x883A76A8),
        glowPrimary = Color(0x2CFBBF24),
        glowSecondary = Color(0x2438BDF8)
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
        heroStart = Color(0xEEFFFFFF),
        heroMid = Color(0xEBF1F9FF),
        heroEnd = Color(0xE6DFF1FF),
        heroBorder = Color(0xB80284C7),
        headerBorder = Color(0x883A76A8),
        glowPrimary = Color(0x2E38BDF8),
        glowSecondary = Color(0x1E0EA5E9)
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
        heroStart = Color(0xEEFFFFFF),
        heroMid = Color(0xEBF0F6FF),
        heroEnd = Color(0xE6DFECFF),
        heroBorder = Color(0x992563EB),
        headerBorder = Color(0x883A76A8),
        glowPrimary = Color(0x2A60A5FA),
        glowSecondary = Color(0x2038BDF8)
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
    val cornerScale: Float = 1.0f,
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
    val appIconStyle: AppIconStyle = AppIconStyle.STEALTH_OBSIDIAN,
    val workoutCtaTheme: WorkoutCtaTheme = WorkoutCtaTheme.AUTO,
    val workoutCtaVariant: WorkoutCtaVariant = WorkoutCtaVariant.CLASSIC
) {
    fun adaptiveShape(defaultRadius: Dp): Shape =
        if (defaultRadius >= 500.dp) RoundedCornerShape(999.dp)
        else RoundedCornerShape((defaultRadius.value * cornerScale).dp.coerceIn(4.dp, 28.dp))

    fun adaptiveCircleOrBoxShape(): Shape = CircleShape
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

    fun getAmoledStealthMatrixBrush(cellPx: Int = 6, subtle: Boolean = false): ShaderBrush {
        val safeCell = cellPx.coerceIn(4, 14)
        val key = (safeCell.toLong() shl 1) or (if (subtle) 1L else 0L)
        return stealthCache[key] ?: synchronized(stealthCache) {
            stealthCache[key] ?: buildAmoledStealthMatrixBrush(safeCell, subtle).also { stealthCache[key] = it }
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
    val effectiveRadius = radiusOverride ?: tokens.cardRadius
    val shape = remember(effectiveRadius) { RoundedCornerShape(effectiveRadius) }
    val showGlow = !tokens.performance.noAmbientGlow && (elevated || ambientGlowColor != null)
    val glowTint = ambientGlowColor ?: tokens.accentColor
    val animSpec = tween<Color>(durationMillis = if (tokens.performance.noAnimations) 0 else 200)

    val rawTopBg = when (tokens.uiTheme) {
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
                subtle -> Color(0xFFF5F7FA)
                else -> Color(0xFFFFFFFF)
            }
        } else {
            when {
                elevated -> Color(0xFF202226)
                subtle -> Color(0xFF131417)
                else -> Color(0xFF18191C)
            }
        }
        UiTheme.AMOLED_STEALTH -> when {
            elevated -> Color(0xFF0B1018)
            subtle -> Color(0xFF040609)
            else -> Color(0xFF070A10)
        }
        UiTheme.FRUTIGER_AERO -> if (tokens.isAeroNight) {
            when {
                elevated -> Color(0xEB1D3C6E)
                subtle -> Color(0xDF102242)
                else -> Color(0xE6162F59)
            }
        } else {
            when {
                elevated -> Color(0xF6FFFFFF)
                subtle -> Color(0xEBF4FAFF)
                else -> Color(0xF2FFFFFF)
            }
        }
        UiTheme.GTA_VI -> when {
            elevated -> Color(0xEB31194A)
            subtle -> Color(0xDF180E2D)
            else -> Color(0xE623143C)
        }
        UiTheme.CHRISTMAS_PINE -> when {
            elevated -> Color(0xEC163E2D)
            subtle -> Color(0xE0091E15)
            else -> Color(0xE80E2B1F)
        }
        UiTheme.GALAXY -> when {
            elevated -> Color(0xD60C1E46)
            subtle -> Color(0xC6030714)
            else -> Color(0xCF060F28)
        }
    }
    val rawBottomBg = when (tokens.uiTheme) {
        UiTheme.MATERIAL_YOU -> if (subtle) {
            tokens.palette.surfaceContainerLowest
        } else if (elevated) {
            tokens.palette.surfaceContainer
        } else {
            tokens.palette.surfaceContainerLow
        }
        UiTheme.STUDIO_SLATE -> if (tokens.isLightTheme && elevated) Color(0xFFFAFBFD) else rawTopBg
        UiTheme.AMOLED_STEALTH -> when {
            elevated -> Color(0xFF020408)
            subtle -> Color(0xFF000000)
            else -> Color(0xFF010204)
        }
        UiTheme.FRUTIGER_AERO -> if (tokens.isAeroNight) {
            when {
                elevated -> Color(0xF00B1C3A)
                subtle -> Color(0xEA08152C)
                else -> Color(0xEE0D1F40)
            }
        } else {
            when {
                elevated -> Color(0xEDE6F4FF)
                subtle -> Color(0xE8EAF6FF)
                else -> Color(0xECEAF6FF)
            }
        }
        UiTheme.GTA_VI -> when {
            elevated -> Color(0xF2190E30)
            subtle -> Color(0xEC120B23)
            else -> Color(0xEF150D29)
        }
        UiTheme.CHRISTMAS_PINE -> when {
            elevated -> Color(0xF2081B13)
            subtle -> Color(0xEB05130D)
            else -> Color(0xEF071710)
        }
        UiTheme.GALAXY -> when {
            elevated -> Color(0xE0040B1D)
            subtle -> Color(0xD402040B)
            else -> Color(0xDB030715)
        }
    }

    val rawBorder = borderOverride ?: when {
        elevated && tokens.uiTheme == UiTheme.STUDIO_SLATE ->
            tokens.accentColor.copy(alpha = if (tokens.isLightTheme) 0.52f else 0.40f)
        tokens.uiTheme == UiTheme.STUDIO_SLATE -> if (tokens.isLightTheme) {
            if (subtle) Color(0xFFDCE3EC) else Color(0xFFCBD5E1)
        } else {
            if (subtle) Color(0xFF26282E) else Color(0xFF30333A)
        }
        elevated && tokens.uiTheme == UiTheme.AMOLED_STEALTH -> glowTint.copy(alpha = 0.34f)
        tokens.uiTheme == UiTheme.AMOLED_STEALTH -> if (subtle) Color(0xFF121822) else Color(0xFF1A222E)
        elevated && tokens.uiTheme == UiTheme.FRUTIGER_AERO -> if (tokens.isAeroNight) Color(0x8C7DD3FC) else Color(0xB80284C7)
        tokens.uiTheme == UiTheme.FRUTIGER_AERO -> if (tokens.isAeroNight) Color(0x5A6CB5E8) else Color(0x70487AA6)
        elevated && tokens.uiTheme == UiTheme.GTA_VI -> Color(0x7AFF5E97)
        tokens.uiTheme == UiTheme.GTA_VI -> if (subtle) Color(0x389D7FB8) else Color(0x52FF5E97)
        elevated && tokens.uiTheme == UiTheme.CHRISTMAS_PINE -> Color(0x62F4C452)
        tokens.uiTheme == UiTheme.CHRISTMAS_PINE -> if (subtle) Color(0x2D295843) else Color(0x40F4C452)
        elevated && tokens.uiTheme == UiTheme.GALAXY -> Color(0x8822D3EE)
        tokens.uiTheme == UiTheme.GALAXY -> if (subtle) Color(0x361D4ED8) else Color(0x5238BDF8)
        elevated -> tokens.accentColor.copy(alpha = 0.28f)
        else -> tokens.palette.outlineVariant.copy(alpha = if (subtle) 0.32f else 0.52f)
    }
    val topBg by animateColorAsState(targetValue = rawTopBg, animationSpec = animSpec, label = "cardTopBg")
    val bottomBg by animateColorAsState(targetValue = rawBottomBg, animationSpec = animSpec, label = "cardBottomBg")
    val resolvedBorder by animateColorAsState(targetValue = rawBorder, animationSpec = animSpec, label = "cardBorder")
    val borderWidth = when {
        tokens.uiTheme == UiTheme.STUDIO_SLATE -> 1.dp
        borderOverride != null || elevated -> 1.1.dp
        else -> 1.dp
    }

    return this
        .clip(shape)
        .drawWithCache {
            val baseBrush = Brush.verticalGradient(listOf(topBg, bottomBg))
            val stealthMatrixBrush = if (tokens.uiTheme == UiTheme.AMOLED_STEALTH && !subtle && !tokens.performance.noAmbientGlow) {
                ThemeMaterialShaderCache.getAmoledStealthMatrixBrush(cellPx = 6, subtle = !elevated)
            } else null

            val aeroDomeBrush = if (tokens.uiTheme == UiTheme.FRUTIGER_AERO) {
                val specularPeak = if (tokens.isAeroNight) {
                    if (elevated) 0.14f else 0.08f
                } else {
                    if (elevated) 0.58f else 0.40f
                }
                val glassTint = if (tokens.isAeroNight) Color(0xFFBAE6FD) else Color.White
                Brush.linearGradient(
                    0.0f to glassTint.copy(alpha = specularPeak),
                    0.32f to glassTint.copy(alpha = specularPeak * 0.16f),
                    0.56f to Color.Transparent,
                    1.0f to glassTint.copy(alpha = specularPeak * 0.08f)
                )
            } else null

            // Reserve soft radial card glow only for intentionally elevated focal surfaces
            val glowBrush = if (showGlow && elevated && tokens.uiTheme != UiTheme.STUDIO_SLATE && tokens.uiTheme != UiTheme.MATERIAL_YOU) {
                val peakAlpha = when (tokens.uiTheme) {
                    UiTheme.AMOLED_STEALTH -> 0.08f
                    UiTheme.FRUTIGER_AERO -> if (tokens.isAeroNight) 0.11f else 0.08f
                    UiTheme.MATERIAL_YOU -> 0f
                    UiTheme.STUDIO_SLATE -> 0f
                    UiTheme.GTA_VI -> 0.11f
                    UiTheme.CHRISTMAS_PINE -> 0.09f
                    UiTheme.GALAXY -> 0.12f
                }
                val glowRadius = (maxOf(size.width, size.height) * 0.62f)
                    .coerceAtLeast(minOf(size.width, size.height) * 0.78f)
                    .coerceAtLeast(1f)
                Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to glowTint.copy(alpha = peakAlpha),
                        0.52f to glowTint.copy(alpha = peakAlpha * 0.25f),
                        1.0f to Color.Transparent
                    ),
                    center = Offset(size.width * 0.50f, size.height * 0.24f),
                    radius = glowRadius
                )
            } else {
                null
            }
            val topGlossAlpha = when (tokens.uiTheme) {
                UiTheme.FRUTIGER_AERO -> if (tokens.isAeroNight) 0.38f else 0.84f
                UiTheme.AMOLED_STEALTH -> if (elevated) 0.24f else 0.08f
                UiTheme.MATERIAL_YOU -> if (elevated) 0.10f else 0f
                UiTheme.STUDIO_SLATE -> 0f
                UiTheme.GTA_VI -> if (elevated) 0.34f else 0.16f
                UiTheme.CHRISTMAS_PINE -> if (elevated) 0.26f else 0.10f
                UiTheme.GALAXY -> if (elevated) 0.34f else 0.16f
            }
            val topHighlightColor = when (tokens.uiTheme) {
                UiTheme.FRUTIGER_AERO -> Color.White.copy(alpha = topGlossAlpha)
                UiTheme.AMOLED_STEALTH -> (if (elevated) glowTint else Color(0xFF94A3B8)).copy(alpha = topGlossAlpha)
                UiTheme.MATERIAL_YOU -> (if (elevated) tokens.accentColor else Color.White).copy(alpha = topGlossAlpha)
                UiTheme.STUDIO_SLATE -> Color.Transparent
                UiTheme.GTA_VI -> (if (elevated) Color(0xFFFFB067) else Color(0xFFFF5E97)).copy(alpha = topGlossAlpha)
                UiTheme.CHRISTMAS_PINE -> (if (elevated) Color(0xFFF4C452) else Color(0xFFDDF3EA)).copy(alpha = topGlossAlpha)
                UiTheme.GALAXY -> (if (elevated) Color(0xFF22D3EE) else Color(0xFF38BDF8)).copy(alpha = topGlossAlpha)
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
            onDrawBehind {
                drawRect(baseBrush)
                if (stealthMatrixBrush != null) {
                    drawRect(stealthMatrixBrush, alpha = if (elevated) 0.48f else 0.34f)
                }
                if (aeroDomeBrush != null) {
                    drawRect(aeroDomeBrush)
                }
                if (glowBrush != null) {
                    drawRect(glowBrush)
                }
                if (tokens.uiTheme != UiTheme.STUDIO_SLATE && size.width > insetX * 2f) {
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
    val shape = remember(shapeRadius) { RoundedCornerShape(shapeRadius) }
    val showGlow = !tokens.performance.noAmbientGlow
    val animSpec = tween<Color>(durationMillis = if (tokens.performance.noAnimations) 0 else 200)
    val rawTopBg = when (tokens.uiTheme) {
        UiTheme.MATERIAL_YOU -> tokens.palette.surfaceContainerHigh.copy(alpha = 0.96f)
        UiTheme.STUDIO_SLATE -> if (tokens.isLightTheme) Color(0xFAFCFDFF) else Color(0xF818191C)
        UiTheme.AMOLED_STEALTH -> Color(0xF005080D)
        UiTheme.FRUTIGER_AERO -> if (tokens.isAeroNight) Color(0xEC162F59) else Color(0xF6FFFFFF)
        UiTheme.GTA_VI -> Color(0xEE211339)
        UiTheme.CHRISTMAS_PINE -> Color(0xEE0D291D)
        UiTheme.GALAXY -> Color(0xDC060F26)
    }
    val rawBottomBg = when (tokens.uiTheme) {
        UiTheme.MATERIAL_YOU -> tokens.palette.surfaceContainer.copy(alpha = 0.98f)
        UiTheme.STUDIO_SLATE -> rawTopBg
        UiTheme.AMOLED_STEALTH -> Color(0xF8000000)
        UiTheme.FRUTIGER_AERO -> if (tokens.isAeroNight) Color(0xF20B1B38) else Color(0xF0E6F3FF)
        UiTheme.GTA_VI -> Color(0xF5130D24)
        UiTheme.CHRISTMAS_PINE -> Color(0xF506150F)
        UiTheme.GALAXY -> Color(0xEC02040B)
    }
    val topBg by animateColorAsState(targetValue = rawTopBg, animationSpec = animSpec, label = "barTopBg")
    val bottomBg by animateColorAsState(targetValue = rawBottomBg, animationSpec = animSpec, label = "barBottomBg")

    return this
        .clip(shape)
        .drawWithCache {
            val strokePx = 1.dp.toPx()
            val barBrush = Brush.verticalGradient(listOf(topBg, bottomBg))
            val accentEdgeBrush = if (showGlow && tokens.uiTheme != UiTheme.STUDIO_SLATE) {
                Brush.horizontalGradient(
                    0.0f to Color.Transparent,
                    0.5f to tokens.accentColor.copy(
                        alpha = when (tokens.uiTheme) {
                            UiTheme.AMOLED_STEALTH -> 0.28f
                            UiTheme.FRUTIGER_AERO -> 0.30f
                            UiTheme.MATERIAL_YOU -> 0.18f
                            UiTheme.STUDIO_SLATE -> 0f
                            UiTheme.GTA_VI -> 0.36f
                            UiTheme.CHRISTMAS_PINE -> 0.30f
                            UiTheme.GALAXY -> 0.34f
                        }
                    ),
                    1.0f to Color.Transparent
                )
            } else {
                null
            }
            onDrawBehind {
                drawRect(barBrush)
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
                    Brush.horizontalGradient(listOf(Color(0xFFFF5E97), Color(0xFFFF9A62)))
                } else {
                    val opaque = baseColor.copy(alpha = 1f)
                    Brush.verticalGradient(
                        listOf(
                            lerp(opaque, Color(0xFFFFD1A6), 0.14f).copy(alpha = alpha),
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

        UiTheme.GALAXY -> {
            if (!isAccent) {
                this.clip(shape).background(baseColor, shape)
            } else {
                val alpha = baseColor.alpha.coerceIn(0.08f, 1f)
                val gradient = if (baseColor == tokens.accentColor && alpha >= 0.85f) {
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFF0284C7),
                            Color(0xFF0369A1),
                            Color(0xFF1D4ED8)
                        )
                    )
                } else {
                    val opaque = baseColor.copy(alpha = 1f)
                    Brush.verticalGradient(
                        listOf(
                            lerp(opaque, Color(0xFF38BDF8), 0.16f).copy(alpha = alpha),
                            opaque.copy(alpha = alpha)
                        )
                    )
                }
                this.clip(shape).background(gradient, shape)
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
                topStop = if (isNight) Color(0xFF56D2FF) else Color(0xFF2CB5F6)
                midStop = if (isNight) Color(0xFF0EA5E9) else Color(0xFF008CE0)
                bottomStop = if (isNight) Color(0xFF0369A1) else Color(0xFF005F9E)
            } else if (isAccent && alpha >= 0.72f) {
                topStop = lerp(opaqueBase, Color.White, 0.22f).copy(alpha = alpha)
                midStop = opaqueBase.copy(alpha = alpha)
                bottomStop = lerp(opaqueBase, Color.Black, 0.14f).copy(alpha = alpha)
            } else if (isAccent) {
                topStop = lerp(opaqueBase, Color.White, 0.16f).copy(alpha = alpha)
                midStop = baseColor
                bottomStop = lerp(opaqueBase, Color(0xFFCDEEFF), 0.16f).copy(alpha = alpha)
            } else {
                val glossAlpha = (if (isNight) 0.10f else 0.36f) * glossAlphaMultiplier
                topStop = lerp(opaqueBase, Color.White, glossAlpha.coerceIn(0f, 0.56f)).copy(alpha = alpha)
                midStop = baseColor
                bottomStop = lerp(opaqueBase, if (isNight) Color(0xFF0A1B38) else Color(0xFFD9EEFF), 0.12f).copy(alpha = alpha)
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

    Box(
        modifier = modifier.then(interactiveOuterModifier),
        contentAlignment = Alignment.Center,
        propagateMinConstraints = true
    ) {
        Box(
            modifier = visualModifier
                .clip(shape)
                .ironTonalControl(
                    tokens = tokens,
                    shape = shape,
                    baseColor = baseColor,
                    isAccent = isAccent,
                    glossAlphaMultiplier = glossAlphaMultiplier
                )
                .then(if (border != null) Modifier.border(border, shape) else Modifier)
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
    if (tokens.uiTheme != UiTheme.FRUTIGER_AERO) {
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
    val rawContainerColor = if (enabled) colors.containerColor else colors.disabledContainerColor
    val effectiveContainerColor = if (rawContainerColor == Color.Unspecified) tokens.accentColor else rawContainerColor
    val rawContentColor = if (enabled) colors.contentColor else colors.disabledContentColor
    val effectiveContentColor = if (rawContentColor == Color.Unspecified) tokens.onAccentColor else rawContentColor
    val isTransparent = effectiveContainerColor.alpha < 0.02f
    val isVibrant = !isTransparent &&
        effectiveContainerColor != tokens.controlBg &&
        effectiveContainerColor != tokens.wellBg &&
        effectiveContainerColor != tokens.subtleChipBg

    IronPulseTonalSurface(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        baseColor = effectiveContainerColor,
        isAccent = isVibrant,
        glossAlphaMultiplier = if (enabled) 1f else 0.45f,
        border = border,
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
    if (tokens.uiTheme != UiTheme.FRUTIGER_AERO) {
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
    val rawContainer = if (enabled) colors.containerColor else colors.disabledContainerColor
    val baseGlassColor = if (rawContainer.alpha < 0.02f) {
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

    IronPulseTonalSurface(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        baseColor = baseGlassColor,
        isAccent = false,
        glossAlphaMultiplier = if (enabled) 1f else 0.45f,
        border = border,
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
    val isGalaxy = uiTheme == UiTheme.GALAXY
    val isAeroNight = isAero && timePhase == DayTimePhase.NIGHT
    val isLightAero = isAero && !isAeroNight
    val isSlateDark = isStudioSlate && prefs.studioSlateDarkMode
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
        isGalaxy -> MaterialYouColorEngine.GALAXY_COSMIC_PRIMARY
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
        isSlateLight -> "#EEF1F5"
        else -> MaterialYouColorEngine.defaultTintForTheme(uiTheme)
    }

    val rawPalette = remember(
        effectiveAccentHex,
        effectiveTintOverride,
        uiTheme,
        isLightAero,
        isAeroNight,
        isGtaVi,
        isChristmas,
        isGalaxy,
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
            isStudioSlate = isStudioSlate,
            isGalaxy = isGalaxy
        )
    }

    val phaseTokens = remember(timePhase, isLightAero, isAeroNight, isGtaVi, isChristmas, isGalaxy, isStudioSlate, isSlateLight) {
        when {
            isStudioSlate -> if (isSlateLight) {
                when (timePhase) {
                    DayTimePhase.MORNING -> PhaseThemeTokens(
                        phase = timePhase,
                        accentHex = "#1D4ED8",
                        accentBrightHex = "#D97706",
                        accent = Color(0xFF1D4ED8),
                        accentBright = Color(0xFFD97706),
                        heroStart = Color(0xCCFEF3C7),
                        heroMid = Color(0xCCE8EEF6),
                        heroEnd = Color(0x00EEF1F5),
                        heroBorder = Color(0xFFCBD5E1),
                        headerBorder = Color(0xFFDCE3EC),
                        glowPrimary = Color(0x36F59E0B),
                        glowSecondary = Color(0x1E1D4ED8)
                    )
                    DayTimePhase.AFTERNOON -> PhaseThemeTokens(
                        phase = timePhase,
                        accentHex = "#1D4ED8",
                        accentBrightHex = "#0284C7",
                        accent = Color(0xFF1D4ED8),
                        accentBright = Color(0xFF0284C7),
                        heroStart = Color(0xCCDBEAFE),
                        heroMid = Color(0xCCE6EEF8),
                        heroEnd = Color(0x00EEF1F5),
                        heroBorder = Color(0xFFCBD5E1),
                        headerBorder = Color(0xFFDCE3EC),
                        glowPrimary = Color(0x360284C7),
                        glowSecondary = Color(0x201D4ED8)
                    )
                    DayTimePhase.NIGHT -> PhaseThemeTokens(
                        phase = timePhase,
                        accentHex = "#1D4ED8",
                        accentBrightHex = "#4338CA",
                        accent = Color(0xFF1D4ED8),
                        accentBright = Color(0xFF4338CA),
                        heroStart = Color(0xCCE0E7FF),
                        heroMid = Color(0xCCE8ECF6),
                        heroEnd = Color(0x00EEF1F5),
                        heroBorder = Color(0xFFCBD5E1),
                        headerBorder = Color(0xFFDCE3EC),
                        glowPrimary = Color(0x344338CA),
                        glowSecondary = Color(0x1E1D4ED8)
                    )
                }
            } else PhaseThemeTokens(
                phase = timePhase,
                accentHex = "#8AB4F8",
                accentBrightHex = "#A5B4FC",
                accent = Color(0xFF8AB4F8),
                accentBright = Color(0xFFA5B4FC),
                heroStart = Color(0xFF18191C),
                heroMid = Color(0xFF16171A),
                heroEnd = Color(0xFF131417),
                heroBorder = Color(0xFF30333A),
                headerBorder = Color(0xFF26282E),
                glowPrimary = Color(0x128AB4F8),
                glowSecondary = Color(0x0A818CF8)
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
            isGalaxy -> PhaseThemeTokens(
                phase = timePhase,
                accentHex = "#22D3EE",
                accentBrightHex = "#67E8F9",
                accent = Color(0xFF22D3EE),
                accentBright = Color(0xFF67E8F9),
                heroStart = Color(0x46041438),
                heroMid = Color(0x22030D26),
                heroEnd = Color(0x00010207),
                heroBorder = Color(0x8822D3EE),
                headerBorder = Color(0x6E38BDF8),
                glowPrimary = Color(0x360284C7),
                glowSecondary = Color(0x2A22D3EE)
            )
            isGtaVi -> PhaseThemeTokens(
                phase = timePhase,
                accentHex = "#FF5E97",
                accentBrightHex = "#22D3EE",
                accent = Color(0xFFFF5E97),
                accentBright = Color(0xFF22D3EE),
                heroStart = Color(0xDF521B4D),
                heroMid = Color(0xD62A143D),
                heroEnd = Color(0xE8130D24),
                heroBorder = Color(0x88FF5E97),
                headerBorder = Color(0x7022D3EE),
                glowPrimary = Color(0x3CFF5E97),
                glowSecondary = Color(0x2A22D3EE)
            )
            isAeroNight -> PhaseThemeTokens(
                phase = DayTimePhase.NIGHT,
                accentHex = "#38BDF8",
                accentBrightHex = "#7DD3FC",
                accent = Color(0xFF38BDF8),
                accentBright = Color(0xFF7DD3FC),
                heroStart = Color(0xEC1A3868),
                heroMid = Color(0xE6132B52),
                heroEnd = Color(0xEC0C1E3D),
                heroBorder = Color(0xA67DD3FC),
                headerBorder = Color(0x8838BDF8),
                glowPrimary = Color(0x3438BDF8),
                glowSecondary = Color(0x2860A5FA)
            )
            else -> resolvePhaseThemeTokens(timePhase, isLight = isLightAero)
        }
    }

    val fontPack = remember(uiTheme) { resolveThemeFontPack(uiTheme) }
    val themeTypography = remember(uiTheme) { buildIronPulseTypography(uiTheme) }
    val themeAnimSpec = tween<Color>(durationMillis = if (prefs.performance.noAnimations) 0 else 220)

    val rawCanvasBg = when (uiTheme) {
        UiTheme.MATERIAL_YOU -> rawPalette.surface
        UiTheme.STUDIO_SLATE -> if (isSlateLight) Color(0xFFEEF1F5) else Color(0xFF111214)
        UiTheme.AMOLED_STEALTH -> Color(0xFF000000)
        UiTheme.FRUTIGER_AERO -> if (isAeroNight) Color(0xFF162A52) else Color(0xFF7FD9FF)
        UiTheme.GTA_VI -> Color(0xFF130D24)
        UiTheme.CHRISTMAS_PINE -> Color(0xFF061710)
        UiTheme.GALAXY -> Color(0xFF020308)
    }
    val rawCanvasSecondaryBg = when (uiTheme) {
        UiTheme.MATERIAL_YOU -> rawPalette.surfaceContainerLowest
        UiTheme.STUDIO_SLATE -> if (isSlateLight) Color(0xFFFFFFFF) else Color(0xFF18191C)
        UiTheme.AMOLED_STEALTH -> Color(0xFF000000)
        UiTheme.FRUTIGER_AERO -> if (isAeroNight) Color(0xFF0C1D3B) else Color(0xFFF0F9FF)
        UiTheme.GTA_VI -> Color(0xFF281744)
        UiTheme.CHRISTMAS_PINE -> Color(0xFF0D2B1E)
        UiTheme.GALAXY -> Color(0xFF07173D)
    }
    val rawBorderColor = when (uiTheme) {
        UiTheme.MATERIAL_YOU -> rawPalette.outlineVariant.copy(alpha = 0.56f)
        UiTheme.STUDIO_SLATE -> if (isSlateLight) Color(0xFFCBD5E1) else Color(0xFF30333A)
        UiTheme.AMOLED_STEALTH -> rawPalette.primary.copy(alpha = 0.34f)
        UiTheme.FRUTIGER_AERO -> if (isAeroNight) Color(0x6E6CB5E8) else Color(0x78487AA6)
        UiTheme.GTA_VI -> Color(0x56FF5E97)
        UiTheme.CHRISTMAS_PINE -> Color(0x56F4C452)
        UiTheme.GALAXY -> Color(0x6622D3EE)
    }
    val rawSubtleBorder = when (uiTheme) {
        UiTheme.MATERIAL_YOU -> rawPalette.outlineVariant.copy(alpha = 0.34f)
        UiTheme.STUDIO_SLATE -> if (isSlateLight) Color(0xFFDCE3EC) else Color(0xFF26282E)
        UiTheme.AMOLED_STEALTH -> Color(0xFF151C26)
        UiTheme.FRUTIGER_AERO -> if (isAeroNight) Color(0x466CB5E8) else Color(0x4A487AA6)
        UiTheme.GTA_VI -> Color(0x3C9D7FB8)
        UiTheme.CHRISTMAS_PINE -> Color(0x38285440)
        UiTheme.GALAXY -> Color(0x3A1D4ED8)
    }
    val rawWellBg = when (uiTheme) {
        UiTheme.MATERIAL_YOU -> rawPalette.surfaceContainerLowest
        UiTheme.STUDIO_SLATE -> if (isSlateLight) Color(0xFFE6EBF1) else Color(0xFF131417)
        UiTheme.AMOLED_STEALTH -> Color(0xFF020408)
        UiTheme.FRUTIGER_AERO -> if (isAeroNight) Color(0xFF0C1A34) else Color(0xFFE6F4FF)
        UiTheme.GTA_VI -> Color(0xFF140D26)
        UiTheme.CHRISTMAS_PINE -> Color(0xFF05130D)
        UiTheme.GALAXY -> Color(0xFF02040B)
    }
    val rawControlBg = when (uiTheme) {
        UiTheme.MATERIAL_YOU -> rawPalette.surfaceContainerHigh
        UiTheme.STUDIO_SLATE -> if (isSlateLight) Color(0xFFF3F5F8) else Color(0xFF18191C)
        UiTheme.AMOLED_STEALTH -> Color(0xFF0C111A)
        UiTheme.FRUTIGER_AERO -> if (isAeroNight) Color(0xFF1A3663) else Color(0xFFFFFFFF)
        UiTheme.GTA_VI -> Color(0xFF2B1A48)
        UiTheme.CHRISTMAS_PINE -> Color(0xFF123325)
        UiTheme.GALAXY -> Color(0xFF09173B)
    }
    val rawSubtleChipBg = when (uiTheme) {
        UiTheme.MATERIAL_YOU -> rawPalette.surfaceContainerHigh.copy(alpha = 0.82f)
        UiTheme.STUDIO_SLATE -> if (isSlateLight) Color(0xFFE8EDF3) else Color(0xFF202226)
        UiTheme.AMOLED_STEALTH -> Color(0xFF0A0E16)
        UiTheme.FRUTIGER_AERO -> if (isAeroNight) Color(0xFF162F57) else Color(0xFFDDF0FF)
        UiTheme.GTA_VI -> Color(0xFF211438)
        UiTheme.CHRISTMAS_PINE -> Color(0xFF0E291E)
        UiTheme.GALAXY -> Color(0xFF07122F)
    }
    val rawMutedTextColor = when (uiTheme) {
        UiTheme.AMOLED_STEALTH -> Color(0xFF94A3B8)
        UiTheme.STUDIO_SLATE -> if (isSlateLight) Color(0xFF475569) else Color(0xFF9CA3AF)
        UiTheme.FRUTIGER_AERO -> if (isAeroNight) Color(0xFFC2DCF2) else Color(0xFF1E4266)
        UiTheme.MATERIAL_YOU -> rawPalette.onSurfaceVariant
        UiTheme.GTA_VI -> Color(0xFFDEC9EE)
        UiTheme.CHRISTMAS_PINE -> Color(0xFFB6CFC2)
        UiTheme.GALAXY -> Color(0xFFBAE6FD)
    }
    val rawAccentTextColor = when {
        isLightAero -> Color(0xFF005F9E)
        isSlateLight -> MaterialYouColorEngine.readableAccentOnLight(rawPalette.primary)
        isSlateDark -> rawPalette.primary
        isAeroNight -> Color(0xFF7DD3FC)
        isGtaVi -> Color(0xFFFF83B0)
        isChristmas -> Color(0xFFFFD873)
        isGalaxy -> Color(0xFF67E8F9)
        else -> rawPalette.primary
    }
    val rawDividerColor = when {
        isLightAero -> Color(0x1E0B4B75)
        isSlateLight -> Color(0xFFE2E8F0)
        isSlateDark -> Color(0xFF24262C)
        isAeroNight -> Color(0x287DD3FC)
        isGtaVi -> Color(0x32DEC9EE)
        isChristmas -> Color(0x2CF4C452)
        isGalaxy -> Color(0x30A78BFA)
        uiTheme == UiTheme.AMOLED_STEALTH -> Color(0xFF151D28)
        else -> Color.White.copy(alpha = 0.09f)
    }

    val canvasBg by animateColorAsState(rawCanvasBg, themeAnimSpec, label = "themeCanvasBg")
    val canvasSecondaryBg by animateColorAsState(rawCanvasSecondaryBg, themeAnimSpec, label = "themeCanvasSecBg")
    val borderColor by animateColorAsState(rawBorderColor, themeAnimSpec, label = "themeBorder")
    val subtleBorder by animateColorAsState(rawSubtleBorder, themeAnimSpec, label = "themeSubtleBorder")
    val wellBg by animateColorAsState(rawWellBg, themeAnimSpec, label = "themeWellBg")
    val controlBg by animateColorAsState(rawControlBg, themeAnimSpec, label = "themeControlBg")
    val subtleChipBg by animateColorAsState(rawSubtleChipBg, themeAnimSpec, label = "themeChipBg")
    val mutedTextColor by animateColorAsState(rawMutedTextColor, themeAnimSpec, label = "themeMutedText")
    val accentTextColor by animateColorAsState(rawAccentTextColor, themeAnimSpec, label = "themeAccentText")
    val dividerColor by animateColorAsState(rawDividerColor, themeAnimSpec, label = "themeDivider")

    val animPrimary by animateColorAsState(rawPalette.primary, themeAnimSpec, label = "m3Primary")
    val animOnPrimary by animateColorAsState(rawPalette.onPrimary, themeAnimSpec, label = "m3OnPrimary")
    val animPrimaryContainer by animateColorAsState(rawPalette.primaryContainer, themeAnimSpec, label = "m3PrimaryContainer")
    val animOnPrimaryContainer by animateColorAsState(rawPalette.onPrimaryContainer, themeAnimSpec, label = "m3OnPrimaryContainer")
    val animSurface by animateColorAsState(rawPalette.surface, themeAnimSpec, label = "m3Surface")
    val animSurfaceLowest by animateColorAsState(rawPalette.surfaceContainerLowest, themeAnimSpec, label = "m3SurfaceLowest")
    val animSurfaceLow by animateColorAsState(rawPalette.surfaceContainerLow, themeAnimSpec, label = "m3SurfaceLow")
    val animSurfaceContainer by animateColorAsState(rawPalette.surfaceContainer, themeAnimSpec, label = "m3SurfaceContainer")
    val animSurfaceHigh by animateColorAsState(rawPalette.surfaceContainerHigh, themeAnimSpec, label = "m3SurfaceHigh")
    val animSurfaceHighest by animateColorAsState(rawPalette.surfaceContainerHighest, themeAnimSpec, label = "m3SurfaceHighest")
    val animOnSurface by animateColorAsState(rawPalette.onSurface, themeAnimSpec, label = "m3OnSurface")
    val animOnSurfaceVariant by animateColorAsState(rawPalette.onSurfaceVariant, themeAnimSpec, label = "m3OnSurfaceVariant")
    val animOutline by animateColorAsState(rawPalette.outline, themeAnimSpec, label = "m3Outline")
    val animOutlineVariant by animateColorAsState(rawPalette.outlineVariant, themeAnimSpec, label = "m3OutlineVariant")

    val animatedPalette = remember(
        rawPalette,
        animPrimary,
        animOnPrimary,
        animPrimaryContainer,
        animOnPrimaryContainer,
        animSurface,
        animSurfaceLowest,
        animSurfaceLow,
        animSurfaceContainer,
        animSurfaceHigh,
        animSurfaceHighest,
        animOnSurface,
        animOnSurfaceVariant,
        animOutline,
        animOutlineVariant
    ) {
        rawPalette.copy(
            primary = animPrimary,
            onPrimary = animOnPrimary,
            primaryContainer = animPrimaryContainer,
            onPrimaryContainer = animOnPrimaryContainer,
            surface = animSurface,
            surfaceContainerLowest = animSurfaceLowest,
            surfaceContainerLow = animSurfaceLow,
            surfaceContainer = animSurfaceContainer,
            surfaceContainerHigh = animSurfaceHigh,
            surfaceContainerHighest = animSurfaceHighest,
            onSurface = animOnSurface,
            onSurfaceVariant = animOnSurfaceVariant,
            outline = animOutline,
            outlineVariant = animOutlineVariant
        )
    }

    val tokens = remember(
        uiTheme,
        animatedPalette,
        effectiveTintHex,
        timePhase,
        phaseTokens,
        prefs,
        isAero,
        isStudioSlate,
        isSlateLight,
        isGtaVi,
        isChristmas,
        isGalaxy,
        isAeroNight,
        isLightTheme,
        fontPack,
        canvasBg,
        canvasSecondaryBg,
        borderColor,
        subtleBorder,
        wellBg,
        controlBg,
        subtleChipBg,
        mutedTextColor,
        accentTextColor,
        dividerColor
    ) {
        val cardRadius = when (uiTheme) {
            UiTheme.AMOLED_STEALTH -> 10.dp
            UiTheme.STUDIO_SLATE -> 14.dp
            UiTheme.GTA_VI -> 16.dp
            UiTheme.CHRISTMAS_PINE -> 18.dp
            UiTheme.FRUTIGER_AERO -> 20.dp
            UiTheme.GALAXY -> 20.dp
            UiTheme.MATERIAL_YOU -> 22.dp
        }
        val buttonRadius = when (uiTheme) {
            UiTheme.AMOLED_STEALTH -> 8.dp
            UiTheme.STUDIO_SLATE -> 10.dp
            UiTheme.GTA_VI -> 12.dp
            UiTheme.CHRISTMAS_PINE -> 14.dp
            UiTheme.GALAXY -> 15.dp
            UiTheme.FRUTIGER_AERO -> 999.dp
            UiTheme.MATERIAL_YOU -> 999.dp
        }
        val inputRadius = when (uiTheme) {
            UiTheme.AMOLED_STEALTH -> 8.dp
            UiTheme.STUDIO_SLATE -> 10.dp
            UiTheme.GTA_VI -> 12.dp
            UiTheme.CHRISTMAS_PINE -> 14.dp
            UiTheme.GALAXY -> 14.dp
            UiTheme.FRUTIGER_AERO -> 15.dp
            UiTheme.MATERIAL_YOU -> 16.dp
        }
        val bubbleRadius = when (uiTheme) {
            UiTheme.AMOLED_STEALTH -> 10.dp
            UiTheme.STUDIO_SLATE -> 14.dp
            UiTheme.GTA_VI -> 16.dp
            UiTheme.CHRISTMAS_PINE -> 16.dp
            UiTheme.GALAXY -> 18.dp
            UiTheme.FRUTIGER_AERO -> 18.dp
            UiTheme.MATERIAL_YOU -> 20.dp
        }
        val cornerScale = when (uiTheme) {
            UiTheme.AMOLED_STEALTH -> 0.72f
            UiTheme.STUDIO_SLATE -> 0.90f
            UiTheme.GTA_VI -> 1.00f
            UiTheme.GALAXY -> 1.04f
            UiTheme.CHRISTMAS_PINE -> 1.08f
            UiTheme.FRUTIGER_AERO -> 1.15f
            UiTheme.MATERIAL_YOU -> 1.22f
        }
        val cardShape: Shape = RoundedCornerShape(cardRadius)
        val subtleCardShape: Shape = RoundedCornerShape(cardRadius)
        val buttonShape: Shape = RoundedCornerShape(buttonRadius)
        val inputShape: Shape = RoundedCornerShape(inputRadius)
        val heroScrimAlpha = when (uiTheme) {
            UiTheme.AMOLED_STEALTH -> 0.88f
            UiTheme.MATERIAL_YOU -> 0.62f
            UiTheme.STUDIO_SLATE -> if (isSlateLight) 0.72f else 0.76f
            UiTheme.FRUTIGER_AERO -> if (isAeroNight) 0.28f else 0.12f
            UiTheme.GTA_VI -> 0.46f
            UiTheme.CHRISTMAS_PINE -> 0.28f
            UiTheme.GALAXY -> 0.34f
        }
        val cardTopHighlight = when (uiTheme) {
            UiTheme.AMOLED_STEALTH -> animatedPalette.primary.copy(alpha = 0.44f)
            UiTheme.STUDIO_SLATE -> Color.Transparent
            UiTheme.MATERIAL_YOU -> Color.White.copy(alpha = 0.07f)
            UiTheme.FRUTIGER_AERO -> if (isAeroNight) Color(0xFFBAE6FD).copy(alpha = 0.44f) else Color.White.copy(alpha = 0.88f)
            UiTheme.GTA_VI -> Color(0xFFFF5E97).copy(alpha = 0.36f)
            UiTheme.CHRISTMAS_PINE -> Color(0xFFF4C452).copy(alpha = 0.34f)
            UiTheme.GALAXY -> Color(0xFF22D3EE).copy(alpha = 0.42f)
        }
        val successColor = when {
            isLightTheme -> Color(0xFF15803D)
            else -> Color(0xFF4ADE80)
        }
        val warningColor = when {
            isLightTheme -> Color(0xFFB45309)
            isGtaVi -> Color(0xFFFFB067)
            isChristmas -> Color(0xFFF4C452)
            isGalaxy -> Color(0xFFFDE047)
            else -> Color(0xFFFBBF24)
        }
        val dangerColor = when {
            isLightTheme -> Color(0xFFB91C1C)
            isChristmas -> Color(0xFFFB7185)
            isGalaxy -> Color(0xFFFB7185)
            else -> Color(0xFFF87171)
        }
        val infoColor = when {
            isLightTheme -> Color(0xFF0369A1)
            isGtaVi -> Color(0xFF22D3EE)
            isChristmas -> Color(0xFFA7F3D0)
            isGalaxy -> Color(0xFF7DD3FC)
            else -> Color(0xFF38BDF8)
        }

        IronPulseThemeTokens(
            uiTheme = uiTheme,
            palette = animatedPalette,
            accentColor = animatedPalette.primary,
            onAccentColor = animatedPalette.onPrimary,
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
            cornerScale = cornerScale,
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
            appIconStyle = prefs.appIconStyle,
            workoutCtaTheme = prefs.workoutCtaTheme,
            workoutCtaVariant = prefs.workoutCtaVariant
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
            typography = themeTypography
        ) {
            CompositionLocalProvider(
                LocalContentColor provides animatedPalette.onSurface,
                content = content
            )
        }
    }
}
