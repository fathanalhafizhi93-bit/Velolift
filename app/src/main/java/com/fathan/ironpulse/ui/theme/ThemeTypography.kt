package com.fathan.ironpulse.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.R
import com.fathan.ironpulse.model.ClockStyle
import com.fathan.ironpulse.model.UiTheme

val PlusJakartaSansFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans, FontWeight.ExtraBold)
)

val SpaceGroteskFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.SemiBold),
    Font(R.font.space_grotesk, FontWeight.Bold),
    Font(R.font.space_grotesk, FontWeight.ExtraBold)
)

val JetBrainsMonoFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono, FontWeight.Bold),
    Font(R.font.jetbrains_mono, FontWeight.ExtraBold)
)

val SoraFamily = FontFamily(
    Font(R.font.sora, FontWeight.Normal),
    Font(R.font.sora, FontWeight.Medium),
    Font(R.font.sora, FontWeight.SemiBold),
    Font(R.font.sora, FontWeight.Bold),
    Font(R.font.sora, FontWeight.ExtraBold)
)

val NunitoFamily = FontFamily(
    Font(R.font.nunito, FontWeight.Normal),
    Font(R.font.nunito, FontWeight.Medium),
    Font(R.font.nunito, FontWeight.SemiBold),
    Font(R.font.nunito, FontWeight.Bold),
    Font(R.font.nunito, FontWeight.ExtraBold)
)

val OswaldFamily = FontFamily(
    Font(R.font.oswald, FontWeight.Normal),
    Font(R.font.oswald, FontWeight.Medium),
    Font(R.font.oswald, FontWeight.SemiBold),
    Font(R.font.oswald, FontWeight.Bold),
    Font(R.font.oswald, FontWeight.ExtraBold)
)

val OutfitFamily = FontFamily(
    Font(R.font.outfit, FontWeight.Normal),
    Font(R.font.outfit, FontWeight.Medium),
    Font(R.font.outfit, FontWeight.SemiBold),
    Font(R.font.outfit, FontWeight.Bold),
    Font(R.font.outfit, FontWeight.ExtraBold)
)

val ChakraPetchFamily = FontFamily(
    Font(R.font.chakra_petch, FontWeight.Normal),
    Font(R.font.chakra_petch, FontWeight.Medium),
    Font(R.font.chakra_petch, FontWeight.SemiBold),
    Font(R.font.chakra_petch, FontWeight.Bold),
    Font(R.font.chakra_petch, FontWeight.ExtraBold)
)

val TekoFamily = FontFamily(
    Font(R.font.teko, FontWeight.Normal),
    Font(R.font.teko, FontWeight.Medium),
    Font(R.font.teko, FontWeight.SemiBold),
    Font(R.font.teko, FontWeight.Bold),
    Font(R.font.teko, FontWeight.ExtraBold)
)

val PlayfairDisplayFamily = FontFamily(
    Font(R.font.playfair_display, FontWeight.Normal),
    Font(R.font.playfair_display, FontWeight.Medium),
    Font(R.font.playfair_display, FontWeight.SemiBold),
    Font(R.font.playfair_display, FontWeight.Bold),
    Font(R.font.playfair_display, FontWeight.ExtraBold)
)

val OrbitronFamily = FontFamily(
    Font(R.font.orbitron, FontWeight.Normal),
    Font(R.font.orbitron, FontWeight.Medium),
    Font(R.font.orbitron, FontWeight.SemiBold),
    Font(R.font.orbitron, FontWeight.Bold),
    Font(R.font.orbitron, FontWeight.ExtraBold)
)

fun resolveClockFontFamily(style: ClockStyle): FontFamily = when (style) {
    ClockStyle.MODERN -> PlusJakartaSansFamily
    ClockStyle.DIGITAL_LED -> JetBrainsMonoFamily
    ClockStyle.FLIP_3D -> OswaldFamily
    ClockStyle.SERIF_EDITORIAL -> PlayfairDisplayFamily
    ClockStyle.CYBER_NEON -> OrbitronFamily
    ClockStyle.SPORTY_STACKED -> TekoFamily
    ClockStyle.DOT_MATRIX -> JetBrainsMonoFamily
    ClockStyle.OUTLINE_STENCIL -> ChakraPetchFamily
    ClockStyle.CHRONO_DUAL -> SpaceGroteskFamily
    ClockStyle.RETRO_NIXIE -> OswaldFamily
    ClockStyle.CLASSIC_MINIMAL -> PlayfairDisplayFamily
    ClockStyle.SPRINT_LAP -> TekoFamily
    ClockStyle.RADIAL_ORBIT -> OrbitronFamily
    ClockStyle.TERMINAL_MONO -> JetBrainsMonoFamily
}

@Immutable
data class ThemeFontPack(
    val displayFont: FontFamily,
    val bodyFont: FontFamily,
    val monoFont: FontFamily,
    val fontDisplayName: String,
    val osBadgeLabel: String
)

fun resolveThemeFontPack(theme: UiTheme): ThemeFontPack = when (theme) {
    UiTheme.MATERIAL_YOU -> ThemeFontPack(
        displayFont = PlusJakartaSansFamily,
        bodyFont = PlusJakartaSansFamily,
        monoFont = JetBrainsMonoFamily,
        fontDisplayName = "Plus Jakarta Sans",
        osBadgeLabel = "TONAL"
    )
    UiTheme.STUDIO_SLATE -> ThemeFontPack(
        displayFont = OutfitFamily,
        bodyFont = PlusJakartaSansFamily,
        monoFont = JetBrainsMonoFamily,
        fontDisplayName = "Outfit + Jakarta",
        osBadgeLabel = "SLATE"
    )
    UiTheme.AMOLED_STEALTH -> ThemeFontPack(
        displayFont = SoraFamily,
        bodyFont = SpaceGroteskFamily,
        monoFont = JetBrainsMonoFamily,
        fontDisplayName = "Sora + Space Grotesk",
        osBadgeLabel = "OLED"
    )
    UiTheme.FRUTIGER_AERO -> ThemeFontPack(
        displayFont = NunitoFamily,
        bodyFont = NunitoFamily,
        monoFont = JetBrainsMonoFamily,
        fontDisplayName = "Nunito Sans",
        osBadgeLabel = "GLASS"
    )
    UiTheme.GTA_VI -> ThemeFontPack(
        displayFont = OswaldFamily,
        bodyFont = OutfitFamily,
        monoFont = JetBrainsMonoFamily,
        fontDisplayName = "Oswald + Outfit",
        osBadgeLabel = "DUSK"
    )
    UiTheme.CHRISTMAS_PINE -> ThemeFontPack(
        displayFont = PlayfairDisplayFamily,
        bodyFont = PlusJakartaSansFamily,
        monoFont = JetBrainsMonoFamily,
        fontDisplayName = "Playfair + Jakarta",
        osBadgeLabel = "NOEL"
    )
    UiTheme.GALAXY -> ThemeFontPack(
        displayFont = SpaceGroteskFamily,
        bodyFont = PlusJakartaSansFamily,
        monoFont = JetBrainsMonoFamily,
        fontDisplayName = "Space Grotesk + Jakarta",
        osBadgeLabel = "COSMOS"
    )
}

fun buildIronPulseTypography(theme: UiTheme): Typography {
    val pack = resolveThemeFontPack(theme)
    val display = pack.displayFont
    val body = pack.bodyFont
    val displayTracking = when (theme) {
        UiTheme.AMOLED_STEALTH -> (-0.25).sp
        UiTheme.FRUTIGER_AERO -> (-0.25).sp
        UiTheme.MATERIAL_YOU -> (-0.15).sp
        UiTheme.STUDIO_SLATE -> (-0.20).sp
        UiTheme.GTA_VI -> 0.45.sp
        UiTheme.CHRISTMAS_PINE -> 0.10.sp
        UiTheme.GALAXY -> 0.05.sp
    }
    val labelTracking = when (theme) {
        UiTheme.AMOLED_STEALTH -> 0.2.sp
        UiTheme.MATERIAL_YOU, UiTheme.FRUTIGER_AERO -> 0.2.sp
        UiTheme.STUDIO_SLATE -> 0.15.sp
        UiTheme.GTA_VI -> 0.55.sp
        UiTheme.CHRISTMAS_PINE -> 0.25.sp
        UiTheme.GALAXY -> 0.28.sp
    }

    return Typography(
        displayLarge = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 44.sp,
            lineHeight = 50.sp,
            letterSpacing = displayTracking,
            fontFeatureSettings = "tnum"
        ),
        displayMedium = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 36.sp,
            lineHeight = 42.sp,
            letterSpacing = displayTracking,
            fontFeatureSettings = "tnum"
        ),
        displaySmall = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 31.sp,
            lineHeight = 36.sp,
            letterSpacing = displayTracking,
            fontFeatureSettings = "tnum"
        ),
        headlineMedium = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 25.sp,
            lineHeight = 30.sp,
            letterSpacing = displayTracking
        ),
        headlineSmall = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.Bold,
            fontSize = 21.sp,
            lineHeight = 27.sp,
            letterSpacing = displayTracking
        ),
        titleLarge = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            lineHeight = 25.sp,
            letterSpacing = displayTracking
        ),
        titleMedium = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp
        ),
        titleSmall = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 20.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 22.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 19.sp
        ),
        bodySmall = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp
        ),
        labelLarge = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = labelTracking,
            fontFeatureSettings = "tnum"
        ),
        labelMedium = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = labelTracking,
            fontFeatureSettings = "tnum"
        ),
        labelSmall = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.Bold,
            fontSize = 10.5.sp,
            lineHeight = 14.sp,
            letterSpacing = labelTracking,
            fontFeatureSettings = "tnum"
        )
    )
}
