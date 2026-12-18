package com.fathan.ironpulse.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.model.AppIconStyle
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.ClockAnimation
import com.fathan.ironpulse.model.ClockFormat
import com.fathan.ironpulse.model.ClockStyle
import com.fathan.ironpulse.model.ColorPairTemplate
import com.fathan.ironpulse.model.DayTimeMode
import com.fathan.ironpulse.model.DayTimePhase
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.UiTheme
import com.fathan.ironpulse.model.WorkoutCtaTheme
import com.fathan.ironpulse.model.WorkoutCtaVariant
import com.fathan.ironpulse.ui.components.DigitalLedColon
import com.fathan.ironpulse.ui.components.DigitalLedDigitCanvas
import com.fathan.ironpulse.ui.components.DotMatrixColon
import com.fathan.ironpulse.ui.components.DotMatrixDigitCanvas
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.IronPulseMotion
import com.fathan.ironpulse.ui.components.LiveFluidClockSlot
import com.fathan.ironpulse.ui.components.StartWorkoutCtaCard
import com.fathan.ironpulse.ui.components.ThemeBrandEmblem
import com.fathan.ironpulse.ui.components.ThemedIcon
import com.fathan.ironpulse.ui.components.UnifiedAppLogoCanvas
import com.fathan.ironpulse.ui.components.VisualPickColorPill
import com.fathan.ironpulse.ui.components.createChevronRailShape
import com.fathan.ironpulse.ui.components.createTicketPassShape
import com.fathan.ironpulse.ui.components.drawFilledPalmSilhouette
import com.fathan.ironpulse.ui.components.resolvePreviewAccentForTheme
import com.fathan.ironpulse.ui.components.tactilePress
import com.fathan.ironpulse.ui.theme.IronPulseTextButton
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseHaptics
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.MaterialYouColorEngine
import com.fathan.ironpulse.ui.theme.ThemeMaterialShaderCache
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.theme.resolveClockFontFamily
import com.fathan.ironpulse.ui.theme.resolveThemeFontPack
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.roundToInt

@Composable
private fun ThemeStudioSectionHeader(
    eyebrow: String,
    title: String,
    subtitle: String? = null,
    badgeText: String? = null,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val tokens = LocalIronPulseTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = eyebrow.uppercase(),
                fontFamily = tokens.fontPack.monoFont,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.9.sp,
                color = tokens.accentTextColor,
                maxLines = 1
            )
            Text(
                text = title,
                fontFamily = tokens.fontPack.displayFont,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    color = tokens.palette.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailingContent != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailingContent()
        } else if (badgeText != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(tokens.buttonShape)
                    .background(tokens.wellBg)
                    .border(1.dp, tokens.subtleBorderColor, tokens.buttonShape)
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Text(
                    text = badgeText,
                    style = TextStyle(
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = tokens.accentTextColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ThemeStudioSelectionBadge(
    selected: Boolean,
    accent: Color,
    contentDescription: String?,
    themeOverride: UiTheme? = null
) {
    val tokens = LocalIronPulseTokens.current
    val shape = tokens.adaptiveCircleOrBoxShape()
    if (selected) {
        val fg = if (accent.luminance() > 0.48f) Color(0xFF07101E) else Color.White
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(shape)
                .background(accent),
            contentAlignment = Alignment.Center
        ) {
            ThemedIcon(
                icon = IronPulseIcon.CHECK,
                contentDescription = contentDescription,
                tint = fg,
                size = 13.dp,
                themeOverride = themeOverride
            )
        }
    } else {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(shape)
                .border(1.dp, tokens.subtleBorderColor.copy(alpha = 0.72f), shape)
        )
    }
}

@Composable
internal fun ThemeSettingsSubTabBar(
    selectedTab: ThemeSettingsSubTab,
    onSelectTab: (ThemeSettingsSubTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations

    IronPulseTonalSurface(
        shape = tokens.cardShape,
        baseColor = tokens.wellBg,
        border = BorderStroke(1.dp, tokens.surfaceBorderColor.copy(alpha = 0.85f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("theme_settings_tab_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ThemeSettingsSubTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                val pillBg by animateColorAsState(
                    targetValue = if (isSelected) tokens.accentColor else Color.Transparent,
                    animationSpec = tween(if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                    label = "themeSubTabBg_${tab.name}"
                )
                val pillTextColor by animateColorAsState(
                    targetValue = if (isSelected) tokens.onAccentColor else tokens.mutedTextColor,
                    animationSpec = tween(if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                    label = "themeSubTabFg_${tab.name}"
                )
                IronPulseTonalSurface(
                    onClick = { onSelectTab(tab) },
                    shape = tokens.buttonShape,
                    baseColor = pillBg,
                    isAccent = isSelected,
                    contentColor = pillTextColor,
                    border = if (isSelected) {
                        BorderStroke(1.dp, lerp(tokens.accentColor, tokens.onAccentColor, 0.24f))
                    } else null,
                    pressedScale = 0.96f,
                    modifier = Modifier
                        .weight(1f)
                        .testTag(tab.testTag),
                    visualModifier = Modifier.defaultMinSize(minHeight = 40.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = lang.t(tab.labelId, tab.labelEn),
                            fontFamily = tokens.fontPack.displayFont,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            color = pillTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ThemesGridCard(
    selectedTheme: UiTheme,
    studioSlateDarkMode: Boolean,
    onSelectTheme: (UiTheme) -> Unit,
    onSelectStudioSlateTheme: (Boolean) -> Unit,
    onResetTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang

    val standardThemes = remember { UiTheme.entries.filter { !it.isExclusive } }
    val exclusiveThemes = remember { UiTheme.entries.filter { it.isExclusive } }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ThemeStudioSectionHeader(
            eyebrow = lang.t("STUDIO TAMPILAN", "VISUAL STUDIO"),
            title = lang.t(
                "Gaya Antarmuka (${UiTheme.entries.size} Tema)",
                "Interface Style (${UiTheme.entries.size} Themes)"
            ),
            subtitle = lang.t(
                "Permukaan, tipografi, dan atmosfer visual terkalibrasi",
                "Calibrated surface contrast, type scale, and atmosphere"
            ),
            trailingContent = {
                IronPulseTextButton(
                    onClick = onResetTheme,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    ThemedIcon(IronPulseIcon.REFRESH, contentDescription = null, tint = tokens.accentTextColor, size = 14.dp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(lang.t("Reset", "Reset"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = tokens.accentTextColor)
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("themes_group_standard"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = lang.t("Tema Standar", "Standard Themes"),
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    color = tokens.mutedTextColor
                )
                Box(
                    modifier = Modifier
                        .clip(tokens.buttonShape)
                        .background(tokens.wellBg)
                        .border(1.dp, tokens.subtleBorderColor, tokens.buttonShape)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${standardThemes.size}",
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.mutedTextColor
                    )
                }
            }
            standardThemes.forEach { theme ->
                ThemePreviewCard(
                    theme = theme,
                    selected = selectedTheme == theme,
                    lang = lang,
                    accentColor = tokens.accentColor,
                    studioSlateDarkMode = studioSlateDarkMode,
                    onSelectStudioSlateDarkMode = if (theme == UiTheme.STUDIO_SLATE) {
                        onSelectStudioSlateTheme
                    } else null,
                    onSelect = {
                        if (theme == UiTheme.STUDIO_SLATE) {
                            onSelectStudioSlateTheme(studioSlateDarkMode)
                        } else {
                            onSelectTheme(theme)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        HorizontalDivider(color = tokens.dividerColor)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("themes_group_exclusive"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = lang.t("Tema Eksklusif", "Exclusive Themes"),
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    color = tokens.accentTextColor
                )
                Box(
                    modifier = Modifier
                        .clip(tokens.buttonShape)
                        .background(tokens.accentColor.copy(alpha = 0.12f))
                        .border(1.dp, tokens.accentTextColor.copy(alpha = 0.35f), tokens.buttonShape)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${exclusiveThemes.size}",
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.accentTextColor
                    )
                }
            }
            exclusiveThemes.forEach { theme ->
                ThemePreviewCard(
                    theme = theme,
                    selected = selectedTheme == theme,
                    lang = lang,
                    accentColor = tokens.accentColor,
                    studioSlateDarkMode = studioSlateDarkMode,
                    onSelect = { onSelectTheme(theme) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ClockStylePickerCard(
    selectedStyle: ClockStyle,
    selectedAnimation: ClockAnimation,
    clockSecondsFlow: StateFlow<Long>,
    clockFormat: ClockFormat,
    onSelectStyle: (ClockStyle) -> Unit,
    onSelectAnimation: (ClockAnimation) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val previewShape = tokens.cardShape

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("clock_style_picker_card")
            .ironGlassSurface(tokens)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ThemeStudioSectionHeader(
            eyebrow = lang.t("INSTRUMEN WAKTU", "TIMEPIECE STUDIO"),
            title = lang.t("Gaya & Animasi Jam", "Clock Style & Motion"),
            subtitle = lang.t(
                "${ClockStyle.entries.size} bentuk jam kontras & ${ClockAnimation.entries.size} animasi digit",
                "${ClockStyle.entries.size} distinct clock styles & ${ClockAnimation.entries.size} digit motions"
            ),
            badgeText = "${selectedStyle.badgeLabel} · ${selectedAnimation.shortTag}"
        )

        // Studio Live Stage Frame
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(previewShape)
                .background(tokens.canvasSecondaryBg)
                .border(1.dp, tokens.surfaceBorderColor, previewShape)
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .testTag("clock_style_live_preview"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = lang.t(
                        "PRATINJAU LANGSUNG · ${lang.t(selectedStyle.titleId, selectedStyle.titleEn).uppercase()} · ${lang.t(selectedAnimation.titleId, selectedAnimation.titleEn).uppercase()}",
                        "LIVE PREVIEW · ${lang.t(selectedStyle.titleId, selectedStyle.titleEn).uppercase()} · ${lang.t(selectedAnimation.titleId, selectedAnimation.titleEn).uppercase()}"
                    ),
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp,
                    color = tokens.accentTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
            LiveFluidClockSlot(
                clockSecondsFlow = clockSecondsFlow,
                clockFormat = clockFormat,
                lang = lang,
                heroShowcase = true,
                clockStyleOverride = selectedStyle,
                clockAnimationOverride = selectedAnimation
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ClockStyle.entries.forEach { style ->
                val selected = selectedStyle == style
                val styleFont = remember(style) { resolveClockFontFamily(style) }
                val rowBg by animateColorAsState(
                    targetValue = if (selected) {
                        lerp(tokens.controlBg, tokens.accentColor, if (tokens.isLightTheme) 0.12f else 0.15f)
                    } else {
                        tokens.wellBg
                    },
                    animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                    label = "clockStyleBg_${style.wireValue}"
                )
                val rowBorder by animateColorAsState(
                    targetValue = if (selected) tokens.accentColor else tokens.subtleBorderColor,
                    animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                    label = "clockStyleBorder_${style.wireValue}"
                )

                IronPulseTonalSurface(
                    onClick = { onSelectStyle(style) },
                    shape = tokens.cardShape,
                    baseColor = rowBg,
                    isAccent = false,
                    pressedScale = 0.975f,
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = rowBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("clock_style_card_${style.wireValue}"),
                    visualModifier = Modifier.defaultMinSize(minHeight = 64.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ClockStyleMiniSwatch(
                            style = style,
                            styleFont = styleFont,
                            tokens = tokens
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = lang.t(style.titleId, style.titleEn),
                                    fontFamily = tokens.fontPack.displayFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) tokens.accentTextColor else tokens.palette.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(tokens.adaptiveShape(4.dp))
                                        .background(tokens.controlBg)
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = style.badgeLabel,
                                        fontFamily = tokens.fontPack.monoFont,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tokens.mutedTextColor,
                                        maxLines = 1
                                    )
                                }
                            }
                            Text(
                                text = lang.t(style.subtitleId, style.subtitleEn),
                                fontSize = 11.5.sp,
                                lineHeight = 15.sp,
                                color = tokens.palette.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        ThemeStudioSelectionBadge(
                            selected = selected,
                            accent = tokens.accentColor,
                            contentDescription = if (selected) lang.t("Aktif", "Active") else null
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = tokens.dividerColor)

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = lang.t(
                        "ANIMASI ANGKA JAM (${ClockAnimation.entries.size} EFEK)",
                        "DIGIT ANIMATION (${ClockAnimation.entries.size} EFFECTS)"
                    ),
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp,
                    color = tokens.mutedTextColor
                )
                Text(
                    text = selectedAnimation.shortTag,
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.accentTextColor
                )
            }

            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("clock_animation_selector_row"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ClockAnimation.entries.forEach { anim ->
                    val animSelected = selectedAnimation == anim
                    val chipBg by animateColorAsState(
                        targetValue = if (animSelected) tokens.accentColor else tokens.wellBg,
                        animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                        label = "clockAnimBg_${anim.wireValue}"
                    )
                    val chipBorder by animateColorAsState(
                        targetValue = if (animSelected) tokens.accentColor else tokens.subtleBorderColor,
                        animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                        label = "clockAnimBorder_${anim.wireValue}"
                    )
                    IronPulseTonalSurface(
                        onClick = { onSelectAnimation(anim) },
                        shape = tokens.buttonShape,
                        baseColor = chipBg,
                        isAccent = animSelected,
                        contentColor = if (animSelected) tokens.onAccentColor else tokens.palette.onSurface,
                        border = BorderStroke(1.dp, chipBorder),
                        modifier = Modifier.testTag("clock_anim_chip_${anim.wireValue}"),
                        visualModifier = Modifier.defaultMinSize(minHeight = 40.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = lang.t(anim.titleId, anim.titleEn),
                                fontFamily = tokens.fontPack.displayFont,
                                fontSize = 12.sp,
                                fontWeight = if (animSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (animSelected) tokens.onAccentColor else tokens.palette.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClockStyleMiniSwatch(
    style: ClockStyle,
    styleFont: androidx.compose.ui.text.font.FontFamily,
    tokens: com.fathan.ironpulse.ui.theme.IronPulseThemeTokens
) {
    val swatchShape = tokens.adaptiveShape(10.dp)
    val swatchMod = when (style) {
        ClockStyle.CYBER_NEON -> {
            val bracket = tokens.accentTextColor.copy(alpha = 0.85f)
            Modifier
                .clip(swatchShape)
                .background(tokens.accentColor.copy(alpha = 0.14f))
                .drawWithCache {
                    val s = 1.5.dp.toPx()
                    val arm = 8.dp.toPx()
                    onDrawBehind {
                        drawLine(bracket, Offset(3f, 3f), Offset(3f + arm, 3f), s)
                        drawLine(bracket, Offset(3f, 3f), Offset(3f, 3f + arm), s)
                        drawLine(bracket, Offset(size.width - 3f - arm, 3f), Offset(size.width - 3f, 3f), s)
                        drawLine(bracket, Offset(size.width - 3f, 3f), Offset(size.width - 3f, 3f + arm), s)
                        drawLine(bracket, Offset(3f, size.height - 3f), Offset(3f + arm, size.height - 3f), s)
                        drawLine(bracket, Offset(3f, size.height - 3f - arm), Offset(3f, size.height - 3f), s)
                        drawLine(bracket, Offset(size.width - 3f - arm, size.height - 3f), Offset(size.width - 3f, size.height - 3f), s)
                        drawLine(bracket, Offset(size.width - 3f, size.height - 3f - arm), Offset(size.width - 3f, size.height - 3f), s)
                    }
                }
        }
        ClockStyle.SERIF_EDITORIAL -> {
            Modifier
                .clip(swatchShape)
                .background(Color.Transparent)
                .border(0.7.dp, tokens.subtleBorderColor.copy(alpha = 0.35f), swatchShape)
        }
        ClockStyle.DIGITAL_LED -> {
            Modifier
                .clip(swatchShape)
                .background(tokens.controlBg)
                .border(0.9.dp, tokens.accentTextColor.copy(alpha = 0.34f), swatchShape)
        }
        ClockStyle.RETRO_NIXIE -> {
            Modifier
                .clip(swatchShape)
                .background(Color(0xFF1A1008))
                .border(0.9.dp, Color(0xFFF59E0B).copy(alpha = 0.56f), swatchShape)
        }
        ClockStyle.CLASSIC_MINIMAL -> {
            Modifier
                .clip(swatchShape)
                .background(tokens.wellBg.copy(alpha = 0.96f))
                .border(0.8.dp, tokens.subtleBorderColor.copy(alpha = 0.72f), swatchShape)
        }
        ClockStyle.SPRINT_LAP -> {
            Modifier
                .clip(swatchShape)
                .background(tokens.controlBg)
                .drawWithCache {
                    val accentStripe = tokens.accentColor
                    onDrawBehind {
                        drawRect(accentStripe, topLeft = Offset.Zero, size = Size(4.dp.toPx(), size.height))
                    }
                }
                .border(0.8.dp, tokens.accentColor.copy(alpha = 0.42f), swatchShape)
        }
        ClockStyle.RADIAL_ORBIT -> {
            Modifier
                .clip(swatchShape)
                .background(tokens.controlBg.copy(alpha = 0.94f))
                .border(0.9.dp, tokens.accentTextColor.copy(alpha = 0.44f), swatchShape)
        }
        ClockStyle.TERMINAL_MONO -> {
            Modifier
                .clip(swatchShape)
                .background(if (tokens.isLightTheme) Color(0xFF0C1420) else Color(0xFF050A10))
                .border(0.9.dp, tokens.accentTextColor.copy(alpha = 0.46f), swatchShape)
        }
        else -> {
            Modifier
                .clip(swatchShape)
                .background(tokens.controlBg.copy(alpha = 0.88f))
                .border(0.9.dp, tokens.subtleBorderColor.copy(alpha = 0.62f), swatchShape)
        }
    }

    Box(
        modifier = Modifier
            .width(78.dp)
            .height(44.dp)
            .then(swatchMod),
        contentAlignment = Alignment.Center
    ) {
        when (style) {
            ClockStyle.MODERN -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "09:45",
                        fontFamily = styleFont,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp,
                        color = tokens.palette.onSurface,
                        maxLines = 1
                    )
                    val secPillShape = tokens.adaptiveShape(999.dp)
                    Box(
                        modifier = Modifier
                            .clip(secPillShape)
                            .background(tokens.accentColor.copy(alpha = 0.16f))
                            .border(0.7.dp, tokens.accentTextColor.copy(alpha = 0.34f), secPillShape)
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ":30",
                            fontFamily = styleFont,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.accentTextColor,
                            maxLines = 1
                        )
                    }
                }
            }
            ClockStyle.DIGITAL_LED -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.5.dp)
                ) {
                    val lit = tokens.accentTextColor
                    val unlit = lit.copy(alpha = 0.14f)
                    DigitalLedDigitCanvas('0', lit, unlit, 10.dp, 18.dp)
                    DigitalLedDigitCanvas('9', lit, unlit, 10.dp, 18.dp)
                    DigitalLedColon(lit, 3.5.dp, 18.dp)
                    DigitalLedDigitCanvas('4', lit, unlit, 10.dp, 18.dp)
                    DigitalLedDigitCanvas('5', lit, unlit, 10.dp, 18.dp)
                }
            }
            ClockStyle.FLIP_3D -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    listOf("09", "45").forEachIndexed { idx, pair ->
                        if (idx == 1) {
                            Text(
                                text = ":",
                                fontFamily = styleFont,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = tokens.mutedTextColor
                            )
                        }
                        val miniFlipShape = tokens.adaptiveShape(5.dp)
                        Box(
                            modifier = Modifier
                                .clip(miniFlipShape)
                                .background(tokens.wellBg)
                                .border(0.7.dp, tokens.subtleBorderColor, miniFlipShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = pair,
                                fontFamily = styleFont,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = tokens.palette.onSurface,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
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
                                        .background(Color.Black.copy(alpha = if (tokens.isLightTheme) 0.18f else 0.48f))
                                )
                            }
                        }
                    }
                }
            }
            ClockStyle.SERIF_EDITORIAL -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "09:45",
                        fontFamily = styleFont,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.palette.onSurface,
                        maxLines = 1
                    )
                    Box(
                        modifier = Modifier
                            .width(34.dp)
                            .height(1.dp)
                            .background(tokens.accentTextColor.copy(alpha = 0.45f))
                    )
                }
            }
            ClockStyle.CYBER_NEON -> {
                Text(
                    text = "09:45",
                    fontFamily = styleFont,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = tokens.accentTextColor,
                    maxLines = 1
                )
            }
            ClockStyle.SPORTY_STACKED -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(28.dp)
                            .clip(tokens.adaptiveShape(999.dp))
                            .background(tokens.accentTextColor)
                    )
                    Column(
                        verticalArrangement = Arrangement.spacedBy((-5).dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "09",
                            fontFamily = styleFont,
                            fontSize = 17.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.palette.onSurface
                        )
                        Text(
                            text = "45",
                            fontFamily = styleFont,
                            fontSize = 17.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.accentTextColor
                        )
                    }
                }
            }
            ClockStyle.DOT_MATRIX -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.5.dp)
                ) {
                    val lit = tokens.accentTextColor
                    val unlit = lit.copy(alpha = 0.16f)
                    DotMatrixDigitCanvas('0', lit, unlit, 10.dp, 15.dp)
                    DotMatrixDigitCanvas('9', lit, unlit, 10.dp, 15.dp)
                    DotMatrixColon(lit, 3.dp, 15.dp)
                    DotMatrixDigitCanvas('4', lit, unlit, 10.dp, 15.dp)
                    DotMatrixDigitCanvas('5', lit, unlit, 10.dp, 15.dp)
                }
            }
            ClockStyle.OUTLINE_STENCIL -> {
                Text(
                    text = "09:45",
                    style = TextStyle(
                        fontFamily = styleFont,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp,
                        color = tokens.accentTextColor,
                        drawStyle = Stroke(width = 2.4f, join = StrokeJoin.Round, cap = StrokeCap.Round)
                    ),
                    maxLines = 1
                )
            }
            ClockStyle.CHRONO_DUAL -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "09",
                            fontFamily = styleFont,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tokens.palette.onSurface,
                            maxLines = 1
                        )
                        Box(
                            modifier = Modifier
                                .width(1.6.dp)
                                .height(13.dp)
                                .background(tokens.accentTextColor)
                        )
                        Text(
                            text = "45",
                            fontFamily = styleFont,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tokens.accentTextColor,
                            maxLines = 1
                        )
                    }
                    val chronoTrackShape = tokens.adaptiveShape(999.dp)
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(2.5.dp)
                            .clip(chronoTrackShape)
                            .background(tokens.subtleBorderColor.copy(alpha = 0.45f))
                    ) {
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(2.5.dp)
                                .clip(chronoTrackShape)
                                .background(tokens.accentTextColor)
                        )
                    }
                }
            }
            ClockStyle.RETRO_NIXIE -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    val tubeBg = Color(0xFF281608)
                    val tubeGlow = Color(0xFFFFA940)
                    val tubeBorder = Color(0xFFF59E0B).copy(alpha = 0.48f)
                    listOf("0", "9", ":", "4", "5").forEach { sym ->
                        if (sym == ":") {
                            Text(
                                text = ":",
                                fontFamily = styleFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = tubeGlow.copy(alpha = 0.85f)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .width(12.dp)
                                    .height(23.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(tubeBg)
                                    .border(0.6.dp, tubeBorder, RoundedCornerShape(4.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = sym,
                                    fontFamily = styleFont,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tubeGlow,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
            ClockStyle.CLASSIC_MINIMAL -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "09:45",
                        fontFamily = styleFont,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.3.sp,
                        color = tokens.palette.onSurface,
                        maxLines = 1
                    )
                    Box(
                        modifier = Modifier
                            .border(0.8.dp, tokens.subtleBorderColor, RoundedCornerShape(4.dp))
                            .padding(horizontal = 3.5.dp, vertical = 1.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "30",
                            fontFamily = styleFont,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = tokens.accentTextColor,
                            maxLines = 1
                        )
                    }
                }
            }
            ClockStyle.SPRINT_LAP -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "09:45",
                        style = TextStyle(
                            fontFamily = styleFont,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontStyle = FontStyle.Italic,
                            letterSpacing = 0.5.sp,
                            color = tokens.palette.onSurface
                        ),
                        maxLines = 1,
                        modifier = Modifier.padding(end = 3.dp)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(tokens.accentColor)
                            .padding(horizontal = 3.5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "30",
                            fontFamily = styleFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tokens.onAccentColor,
                            maxLines = 1
                        )
                    }
                }
            }
            ClockStyle.RADIAL_ORBIT -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "09:45",
                        fontFamily = styleFont,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.palette.onSurface,
                        maxLines = 1
                    )
                    val orbitAccent = tokens.accentTextColor
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .drawWithCache {
                                val sw = 2.dp.toPx()
                                onDrawBehind {
                                    drawCircle(orbitAccent.copy(alpha = 0.22f), style = Stroke(sw))
                                    drawArc(
                                        color = orbitAccent,
                                        startAngle = -90f,
                                        sweepAngle = 210f,
                                        useCenter = false,
                                        style = Stroke(sw, cap = StrokeCap.Round)
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "30",
                            fontFamily = styleFont,
                            fontSize = 6.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = orbitAccent,
                            maxLines = 1
                        )
                    }
                }
            }
            ClockStyle.TERMINAL_MONO -> {
                Text(
                    text = "[09:45_]",
                    fontFamily = styleFont,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.3.sp,
                    color = tokens.accentTextColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
internal fun WorkoutCtaThemePickerCard(
    selectedVariant: WorkoutCtaVariant,
    currentUiTheme: UiTheme,
    onSelectVariant: (WorkoutCtaVariant) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    var previewCompleted by remember { mutableStateOf(false) }
    val resolvedVisual = remember(currentUiTheme) {
        WorkoutCtaTheme.AUTO.resolveVisual(currentUiTheme)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("workout_cta_picker_card")
            .ironGlassSurface(tokens)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ThemeStudioSectionHeader(
            eyebrow = lang.t("AKSI UTAMA", "PRIMARY INSTRUMENT"),
            title = lang.t("Tombol Mulai Latihan", "Start Workout Button"),
            subtitle = lang.t(
                "Warna selaras ${currentUiTheme.titleId} · ${WorkoutCtaVariant.entries.size} siluet & telemetri CTA",
                "Colors adapt to ${currentUiTheme.titleEn} · ${WorkoutCtaVariant.entries.size} CTA silhouettes"
            ),
            badgeText = "${WorkoutCtaVariant.entries.size} CTA"
        )

        // Live Interactive Stage Box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("workout_cta_live_preview")
                .clip(tokens.cardShape)
                .background(tokens.canvasSecondaryBg)
                .border(1.dp, tokens.surfaceBorderColor, tokens.cardShape)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = lang.t("PRATINJAU LANGSUNG", "LIVE PREVIEW"),
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = tokens.accentTextColor
                )
                val toggleBg = if (previewCompleted) tokens.successColor.copy(alpha = 0.14f) else tokens.accentColor.copy(alpha = 0.14f)
                val toggleFg = if (previewCompleted) tokens.successColor else tokens.accentTextColor
                IronPulseTonalSurface(
                    onClick = { previewCompleted = !previewCompleted },
                    shape = tokens.buttonShape,
                    baseColor = toggleBg,
                    isAccent = false,
                    contentColor = toggleFg,
                    border = BorderStroke(1.dp, toggleFg.copy(alpha = 0.45f)),
                    modifier = Modifier.testTag("workout_cta_preview_state_toggle"),
                    visualModifier = Modifier.defaultMinSize(minHeight = 36.dp)
                ) {
                    Text(
                        text = if (previewCompleted) lang.t("Mode Selesai", "Completed") else lang.t("Mode Aktif", "Active"),
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = toggleFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            StartWorkoutCtaCard(
                title = if (previewCompleted) {
                    lang.t("Lihat / Ubah Set Latihan", "Review Workout Sets")
                } else {
                    lang.t("Mulai Latihan", "Start Workout")
                },
                subtitle = if (previewCompleted) {
                    lang.t("Semua set hari ini selesai", "All sets completed today")
                } else {
                    lang.t("5 gerakan · 16 set", "5 exercises · 16 sets")
                },
                completedSets = if (previewCompleted) 16 else 6,
                totalSets = 16,
                allExercisesDone = previewCompleted,
                onClick = { previewCompleted = !previewCompleted },
                visualOverride = resolvedVisual,
                variantOverride = selectedVariant,
                nextExerciseLabel = if (previewCompleted) {
                    null
                } else {
                    lang.t("Berikutnya: Incline Bench Press", "Next: Incline Bench Press")
                },
                activeAnimation = !noAnim,
                buttonTestTag = "workout_cta_preview_button",
                compact = true
            )

            Text(
                text = "${lang.t(selectedVariant.titleId, selectedVariant.titleEn)} · ${lang.t(currentUiTheme.titleId, currentUiTheme.titleEn)}",
                fontFamily = tokens.fontPack.monoFont,
                fontSize = 10.5.sp,
                color = tokens.mutedTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // BENTUK & ANIMASI CTA
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("workout_cta_variant_section"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = lang.t(
                        "BENTUK & ANIMASI CTA (${WorkoutCtaVariant.entries.size} VARIASI)",
                        "CTA SHAPE & ANIMATION (${WorkoutCtaVariant.entries.size} VARIANTS)"
                    ),
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp,
                    color = tokens.accentTextColor
                )
                Text(
                    text = lang.t("Ketuk untuk ubah", "Tap to switch"),
                    fontSize = 10.5.sp,
                    color = tokens.mutedTextColor
                )
            }

            WorkoutCtaVariant.entries.forEach { variant ->
                WorkoutCtaVariantOptionRow(
                    variant = variant,
                    selected = selectedVariant == variant,
                    noAnim = noAnim,
                    onClick = { onSelectVariant(variant) }
                )
            }
        }
    }
}

@Composable
private fun WorkoutCtaVariantOptionRow(
    variant: WorkoutCtaVariant,
    selected: Boolean,
    noAnim: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val rowBg by animateColorAsState(
        targetValue = if (selected) {
            lerp(tokens.controlBg, tokens.accentColor, if (tokens.isLightTheme) 0.12f else 0.15f)
        } else {
            tokens.wellBg
        },
        animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
        label = "ctaVariantBg_${variant.wireValue}"
    )
    val rowBorder by animateColorAsState(
        targetValue = if (selected) tokens.accentColor else tokens.subtleBorderColor,
        animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
        label = "ctaVariantBorder_${variant.wireValue}"
    )

    IronPulseTonalSurface(
        onClick = onClick,
        shape = tokens.cardShape,
        baseColor = rowBg,
        isAccent = false,
        pressedScale = 0.975f,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = rowBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("workout_cta_variant_card_${variant.wireValue}"),
        visualModifier = Modifier.defaultMinSize(minHeight = 64.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            WorkoutCtaVariantMiniSwatch(variant = variant, tokens = tokens)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = lang.t(variant.titleId, variant.titleEn),
                        fontFamily = tokens.fontPack.displayFont,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) tokens.accentTextColor else tokens.palette.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Box(
                        modifier = Modifier
                            .clip(tokens.adaptiveShape(4.dp))
                            .background(tokens.controlBg)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = variant.badgeLabel,
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.mutedTextColor,
                            maxLines = 1
                        )
                    }
                }
                Text(
                    text = lang.t(variant.subtitleId, variant.subtitleEn),
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp,
                    color = tokens.palette.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            ThemeStudioSelectionBadge(
                selected = selected,
                accent = tokens.accentColor,
                contentDescription = if (selected) lang.t("Aktif", "Active") else null
            )
        }
    }
}

@Composable
private fun WorkoutCtaVariantMiniSwatch(
    variant: WorkoutCtaVariant,
    tokens: com.fathan.ironpulse.ui.theme.IronPulseThemeTokens
) {
    val accent = tokens.accentColor
    val onAccent = if (accent.luminance() > 0.44f) Color(0xFF07101E) else Color.White
    val swatchShape = remember(variant) {
        when (variant) {
            WorkoutCtaVariant.PULSE_GLOW, WorkoutCtaVariant.CHRONO_PILL -> CircleShape
            WorkoutCtaVariant.KINETIC_BORDER -> CutCornerShape(7.dp)
            WorkoutCtaVariant.SHIMMER_PRISM -> RoundedCornerShape(
                topStart = 14.dp,
                bottomEnd = 14.dp,
                topEnd = 4.dp,
                bottomStart = 4.dp
            )
            WorkoutCtaVariant.TICKET_STUB -> createTicketPassShape(stubFraction = 0.68f)
            WorkoutCtaVariant.CHEVRON_RAIL -> createChevronRailShape()
            WorkoutCtaVariant.SPARK_LAUNCH -> RoundedCornerShape(7.dp)
            WorkoutCtaVariant.WAVE_SURGE -> RoundedCornerShape(14.dp)
            else -> RoundedCornerShape(10.dp)
        }
    }
    val usesCustomCompositeFrame = variant == WorkoutCtaVariant.RADAR_SWEEP ||
        variant == WorkoutCtaVariant.SPLIT_DOCK ||
        variant == WorkoutCtaVariant.PULSE_GLOW ||
        variant == WorkoutCtaVariant.MONOLITH_STACK ||
        variant == WorkoutCtaVariant.CHRONO_PILL

    Box(
        modifier = Modifier
            .width(62.dp)
            .height(38.dp)
            .then(
                if (usesCustomCompositeFrame) {
                    Modifier
                } else {
                    Modifier
                        .clip(swatchShape)
                        .border(1.dp, tokens.subtleBorderColor.copy(alpha = 0.65f), swatchShape)
                }
            )
            .drawWithCache {
                val w = size.width
                val h = size.height
                onDrawBehind {
                    if (!usesCustomCompositeFrame) {
                        drawRect(Color(0xFF0E1624))
                    }
                    when (variant) {
                        WorkoutCtaVariant.CLASSIC -> {
                            drawCircle(accent.copy(alpha = 0.88f), 5.5.dp.toPx(), Offset(13.dp.toPx(), h * 0.48f))
                            drawLine(Color.White.copy(alpha = 0.86f), Offset(24.dp.toPx(), h * 0.40f), Offset(46.dp.toPx(), h * 0.40f), 2.5.dp.toPx(), StrokeCap.Round)
                            drawLine(Color.White.copy(alpha = 0.42f), Offset(24.dp.toPx(), h * 0.60f), Offset(39.dp.toPx(), h * 0.60f), 2.dp.toPx(), StrokeCap.Round)
                            drawRect(accent, topLeft = Offset(0f, h - 2.5.dp.toPx()), size = Size(w * 0.58f, 2.5.dp.toPx()))
                        }
                        WorkoutCtaVariant.PULSE_GLOW -> {
                            val pw = w * 0.82f
                            val px = (w - pw) * 0.5f
                            val ph = h * 0.74f
                            val py = (h - ph) * 0.5f
                            drawRoundRect(
                                color = accent.copy(alpha = 0.34f),
                                topLeft = Offset(px - 2.dp.toPx(), py - 2.dp.toPx()),
                                size = Size(pw + 4.dp.toPx(), ph + 4.dp.toPx()),
                                cornerRadius = CornerRadius(ph * 0.6f),
                                style = Stroke(1.3.dp.toPx())
                            )
                            drawRoundRect(
                                color = Color(0xFF0E1624),
                                topLeft = Offset(px, py),
                                size = Size(pw, ph),
                                cornerRadius = CornerRadius(ph * 0.5f)
                            )
                            drawRoundRect(
                                color = accent.copy(alpha = 0.65f),
                                topLeft = Offset(px, py),
                                size = Size(pw, ph),
                                cornerRadius = CornerRadius(ph * 0.5f),
                                style = Stroke(1.dp.toPx())
                            )
                            drawCircle(accent, 3.6.dp.toPx(), Offset(w * 0.5f, py + ph * 0.36f))
                            drawLine(Color.White.copy(alpha = 0.88f), Offset(w * 0.30f, py + ph * 0.68f), Offset(w * 0.70f, py + ph * 0.68f), 2.2.dp.toPx(), StrokeCap.Round)
                        }
                        WorkoutCtaVariant.PROGRESS_FILL -> {
                            drawRect(accent.copy(alpha = 0.34f), size = Size(w * 0.62f, h))
                            drawLine(accent, Offset(w * 0.62f, 3.dp.toPx()), Offset(w * 0.62f, h - 3.dp.toPx()), 1.8.dp.toPx(), StrokeCap.Round)
                            drawLine(accent, Offset(8.dp.toPx(), h * 0.42f), Offset(28.dp.toPx(), h * 0.42f), 2.6.dp.toPx(), StrokeCap.Round)
                            drawLine(Color.White.copy(alpha = 0.72f), Offset(8.dp.toPx(), h * 0.64f), Offset(22.dp.toPx(), h * 0.64f), 2.dp.toPx(), StrokeCap.Round)
                            drawCircle(accent, 4.dp.toPx(), Offset(w * 0.82f, h * 0.50f))
                        }
                        WorkoutCtaVariant.NEXT_UP_FOCUS -> {
                            val topH = h * 0.40f
                            drawRect(accent.copy(alpha = 0.30f), topLeft = Offset.Zero, size = Size(w, topH))
                            drawRect(accent, topLeft = Offset.Zero, size = Size(4.dp.toPx(), topH))
                            drawLine(Color.White.copy(alpha = 0.90f), Offset(9.dp.toPx(), topH * 0.5f), Offset(40.dp.toPx(), topH * 0.5f), 2.1.dp.toPx(), StrokeCap.Round)
                            drawLine(Color.White.copy(alpha = 0.86f), Offset(9.dp.toPx(), h * 0.70f), Offset(38.dp.toPx(), h * 0.70f), 2.5.dp.toPx(), StrokeCap.Round)
                            drawCircle(accent, 4.2.dp.toPx(), Offset(w - 11.dp.toPx(), h * 0.70f))
                        }
                        WorkoutCtaVariant.KINETIC_BORDER -> {
                            drawRect(Color(0xFF04070D))
                            val c = 7.dp.toPx()
                            val p = Path().apply {
                                moveTo(c, 1.5f); lineTo(w - c, 1.5f); lineTo(w - 1.5f, c)
                                lineTo(w - 1.5f, h - c); lineTo(w - c, h - 1.5f); lineTo(c, h - 1.5f)
                                lineTo(1.5f, h - c); lineTo(1.5f, c); close()
                            }
                            drawPath(
                                path = p,
                                brush = Brush.linearGradient(listOf(accent, Color.White, accent.copy(alpha = 0.30f))),
                                style = Stroke(width = 2.2.dp.toPx())
                            )
                            drawLine(accent, Offset(10.dp.toPx(), h * 0.62f), Offset(13.5.dp.toPx(), h * 0.38f), 1.8.dp.toPx(), StrokeCap.Round)
                            drawLine(Color.White.copy(alpha = 0.88f), Offset(18.dp.toPx(), h * 0.5f), Offset(42.dp.toPx(), h * 0.5f), 2.5.dp.toPx(), StrokeCap.Round)
                            drawCircle(accent, 3.dp.toPx(), Offset(w - 10.dp.toPx(), h * 0.5f))
                        }
                        WorkoutCtaVariant.WAVE_SURGE -> {
                            val wavePath = Path().apply {
                                moveTo(0f, h * 0.58f)
                                cubicTo(w * 0.30f, h * 0.28f, w * 0.66f, h * 0.82f, w, h * 0.44f)
                                lineTo(w, h)
                                lineTo(0f, h)
                                close()
                            }
                            drawPath(wavePath, accent.copy(alpha = 0.44f))
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.18f),
                                topLeft = Offset(w * 0.24f, h * 0.28f),
                                size = Size(w * 0.52f, h * 0.44f),
                                cornerRadius = CornerRadius(8.dp.toPx())
                            )
                            drawLine(Color.White, Offset(w * 0.34f, h * 0.50f), Offset(w * 0.66f, h * 0.50f), 2.2.dp.toPx(), StrokeCap.Round)
                        }
                        WorkoutCtaVariant.RADAR_SWEEP -> {
                            val barH = h * 0.66f
                            val barY = (h - barH) * 0.5f
                            val barX = 14.dp.toPx()
                            drawRoundRect(
                                color = Color(0xFF0E1624),
                                topLeft = Offset(barX, barY),
                                size = Size(w - barX, barH),
                                cornerRadius = CornerRadius(9.dp.toPx())
                            )
                            drawRoundRect(
                                color = accent.copy(alpha = 0.50f),
                                topLeft = Offset(barX, barY),
                                size = Size(w - barX, barH),
                                cornerRadius = CornerRadius(9.dp.toPx()),
                                style = Stroke(1.dp.toPx())
                            )
                            drawLine(Color.White.copy(alpha = 0.88f), Offset(31.dp.toPx(), h * 0.46f), Offset(w - 8.dp.toPx(), h * 0.46f), 2.3.dp.toPx(), StrokeCap.Round)
                            val cx = 16.dp.toPx()
                            val cy = h * 0.5f
                            val rad = 14.5.dp.toPx()
                            drawCircle(Color(0xFF07111E), rad, Offset(cx, cy))
                            drawArc(
                                color = accent.copy(alpha = 0.72f),
                                startAngle = -35f,
                                sweepAngle = 82f,
                                useCenter = true,
                                topLeft = Offset(cx - rad + 2.dp.toPx(), cy - rad + 2.dp.toPx()),
                                size = Size((rad - 2.dp.toPx()) * 2f, (rad - 2.dp.toPx()) * 2f)
                            )
                            drawCircle(accent, rad, Offset(cx, cy), style = Stroke(1.6.dp.toPx()))
                            drawCircle(accent, 3.8.dp.toPx(), Offset(cx, cy))
                        }
                        WorkoutCtaVariant.SPLIT_DOCK -> {
                            val gap = 4.dp.toPx()
                            val leftW = w * 0.44f
                            val rightX = leftW + gap
                            drawRoundRect(
                                color = accent,
                                topLeft = Offset.Zero,
                                size = Size(leftW, h),
                                cornerRadius = CornerRadius(8.dp.toPx())
                            )
                            drawLine(onAccent, Offset(6.dp.toPx(), h * 0.5f), Offset(leftW - 6.dp.toPx(), h * 0.5f), 2.6.dp.toPx(), StrokeCap.Round)
                            drawRoundRect(
                                color = Color(0xFF0E1624),
                                topLeft = Offset(rightX, 0f),
                                size = Size(w - rightX, h),
                                cornerRadius = CornerRadius(8.dp.toPx())
                            )
                            drawRoundRect(
                                color = accent.copy(alpha = 0.50f),
                                topLeft = Offset(rightX, 0f),
                                size = Size(w - rightX, h),
                                cornerRadius = CornerRadius(8.dp.toPx()),
                                style = Stroke(1.dp.toPx())
                            )
                            drawLine(accent, Offset(rightX + 5.dp.toPx(), h * 0.38f), Offset(w - 5.dp.toPx(), h * 0.38f), 2.dp.toPx(), StrokeCap.Round)
                            drawLine(Color.White.copy(alpha = 0.60f), Offset(rightX + 5.dp.toPx(), h * 0.62f), Offset(w - 8.dp.toPx(), h * 0.62f), 1.8.dp.toPx(), StrokeCap.Round)
                        }
                        WorkoutCtaVariant.SHIMMER_PRISM -> {
                            val wedge = Path().apply {
                                moveTo(0f, 0f)
                                lineTo(w * 0.28f, 0f)
                                lineTo(w * 0.14f, h)
                                lineTo(0f, h)
                                close()
                            }
                            drawPath(wedge, accent.copy(alpha = 0.48f))
                            val prismBeam = Path().apply {
                                moveTo(w * 0.44f, 0f)
                                lineTo(w * 0.62f, 0f)
                                lineTo(w * 0.42f, h)
                                lineTo(w * 0.24f, h)
                                close()
                            }
                            drawPath(prismBeam, Color.White.copy(alpha = 0.22f))
                            drawLine(Color.White.copy(alpha = 0.90f), Offset(16.dp.toPx(), h * 0.5f), Offset(43.dp.toPx(), h * 0.5f), 2.5.dp.toPx(), StrokeCap.Round)
                            drawCircle(accent, 4.dp.toPx(), Offset(w - 9.dp.toPx(), h * 0.5f))
                        }
                        WorkoutCtaVariant.SPARK_LAUNCH -> {
                            val splitX = w * 0.70f
                            drawRect(accent, topLeft = Offset(splitX, 0f), size = Size(w - splitX, h))
                            drawLine(Color.White.copy(alpha = 0.88f), Offset(9.dp.toPx(), h * 0.44f), Offset(splitX - 8.dp.toPx(), h * 0.44f), 2.6.dp.toPx(), StrokeCap.Round)
                            drawLine(onAccent, Offset(splitX + 6.dp.toPx(), h * 0.34f), Offset(w - 6.dp.toPx(), h * 0.50f), 2.dp.toPx(), StrokeCap.Round)
                            drawLine(onAccent, Offset(w - 6.dp.toPx(), h * 0.50f), Offset(splitX + 6.dp.toPx(), h * 0.66f), 2.dp.toPx(), StrokeCap.Round)
                            drawLine(
                                brush = Brush.horizontalGradient(listOf(Color.Transparent, accent, Color.White)),
                                start = Offset(4.dp.toPx(), h - 3.dp.toPx()),
                                end = Offset(splitX - 3.dp.toPx(), h - 3.dp.toPx()),
                                strokeWidth = 2.2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                        WorkoutCtaVariant.RADIAL_GAUGE -> {
                            val cx = w * 0.5f
                            val cy = h * 0.58f
                            val rad = 15.dp.toPx()
                            drawArc(Color.White.copy(alpha = 0.16f), 180f, 180f, false, Offset(cx - rad, cy - rad), Size(rad * 2f, rad * 2f), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
                            drawArc(accent, 180f, 128f, false, Offset(cx - rad, cy - rad), Size(rad * 2f, rad * 2f), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
                            drawCircle(accent, 2.5.dp.toPx(), Offset(cx, cy - 2.dp.toPx()))
                            drawLine(Color.White.copy(alpha = 0.88f), Offset(12.dp.toPx(), h * 0.78f), Offset(w - 12.dp.toPx(), h * 0.78f), 2.3.dp.toPx(), StrokeCap.Round)
                        }
                        WorkoutCtaVariant.TICKET_STUB -> {
                            val spineW = 6.dp.toPx()
                            drawRect(accent, Offset.Zero, Size(spineW, h))
                            val stubX = w * 0.68f
                            drawRect(accent.copy(alpha = 0.16f), Offset(stubX, 0f), Size(w - stubX, h))
                            drawLine(
                                color = accent.copy(alpha = 0.75f),
                                start = Offset(stubX, 4.dp.toPx()),
                                end = Offset(stubX, h - 4.dp.toPx()),
                                strokeWidth = 1.2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 3f), 0f)
                            )
                            drawLine(Color.White.copy(alpha = 0.88f), Offset(10.dp.toPx(), h * 0.48f), Offset(stubX - 7.dp.toPx(), h * 0.48f), 2.4.dp.toPx(), StrokeCap.Round)
                            for (i in 0 until 4) {
                                val bx = stubX + 4.dp.toPx() + i * 3.dp.toPx()
                                drawLine(Color.White.copy(alpha = 0.75f), Offset(bx, h * 0.28f), Offset(bx, h * 0.72f), 1.3.dp.toPx())
                            }
                        }
                        WorkoutCtaVariant.CHRONO_PILL -> {
                            val tabW = w * 0.60f
                            val tabX = (w - tabW) * 0.5f
                            drawRoundRect(accent, Offset(tabX, 1.dp.toPx()), Size(tabW, 8.dp.toPx()), CornerRadius(4.dp.toPx()))
                            val capY = 7.dp.toPx()
                            val capH = h - capY - 1.dp.toPx()
                            drawRoundRect(Color(0xFF0E1624), Offset(0f, capY), Size(w, capH), CornerRadius(capH * 0.5f))
                            drawRoundRect(accent.copy(alpha = 0.60f), Offset(0f, capY), Size(w, capH), CornerRadius(capH * 0.5f), style = Stroke(1.dp.toPx()))
                            drawLine(Color.White.copy(alpha = 0.88f), Offset(11.dp.toPx(), capY + capH * 0.42f), Offset(w - 20.dp.toPx(), capY + capH * 0.42f), 2.4.dp.toPx(), StrokeCap.Round)
                            drawCircle(accent, 4.dp.toPx(), Offset(w - 11.dp.toPx(), capY + capH * 0.45f))
                            for (i in 0..6) {
                                val tx = 14.dp.toPx() + i * 5.5.dp.toPx()
                                drawLine(accent.copy(alpha = 0.75f), Offset(tx, h - 5.dp.toPx()), Offset(tx, h - 2.dp.toPx()), 1.1.dp.toPx())
                            }
                        }
                        WorkoutCtaVariant.CHEVRON_RAIL -> {
                            drawLine(Color.White.copy(alpha = 0.88f), Offset(8.dp.toPx(), h * 0.36f), Offset(32.dp.toPx(), h * 0.36f), 2.4.dp.toPx(), StrokeCap.Round)
                            for (i in 0 until 5) {
                                val bx = 8.dp.toPx() + i * 7.2.dp.toPx()
                                drawRoundRect(
                                    color = if (i < 3) accent else Color.White.copy(alpha = 0.18f),
                                    topLeft = Offset(bx, h * 0.62f),
                                    size = Size(5.5.dp.toPx(), 4.5.dp.toPx()),
                                    cornerRadius = CornerRadius(1.5.dp.toPx())
                                )
                            }
                            drawLine(accent, Offset(w - 15.dp.toPx(), h * 0.28f), Offset(w - 9.dp.toPx(), h * 0.42f), 1.9.dp.toPx(), StrokeCap.Round)
                            drawLine(accent, Offset(w - 9.dp.toPx(), h * 0.42f), Offset(w - 15.dp.toPx(), h * 0.56f), 1.9.dp.toPx(), StrokeCap.Round)
                        }
                        WorkoutCtaVariant.MONOLITH_STACK -> {
                            val d2W = w * 0.76f
                            drawRoundRect(accent.copy(alpha = 0.22f), Offset((w - d2W) * 0.5f, h - 5.dp.toPx()), Size(d2W, 5.dp.toPx()), CornerRadius(4.dp.toPx()))
                            val d1W = w * 0.88f
                            drawRoundRect(accent.copy(alpha = 0.42f), Offset((w - d1W) * 0.5f, h - 9.dp.toPx()), Size(d1W, 7.dp.toPx()), CornerRadius(6.dp.toPx()))
                            val topH = h - 9.dp.toPx()
                            drawRoundRect(Color(0xFF0E1624), Offset.Zero, Size(w, topH), CornerRadius(8.dp.toPx()))
                            drawRect(accent, Offset(1.dp.toPx(), 0f), Size(w - 2.dp.toPx(), 3.dp.toPx()))
                            drawRoundRect(accent.copy(alpha = 0.55f), Offset.Zero, Size(w, topH), CornerRadius(8.dp.toPx()), style = Stroke(1.dp.toPx()))
                            drawLine(Color.White.copy(alpha = 0.90f), Offset(9.dp.toPx(), topH * 0.55f), Offset(38.dp.toPx(), topH * 0.55f), 2.4.dp.toPx(), StrokeCap.Round)
                            drawCircle(accent, 4.dp.toPx(), Offset(w - 11.dp.toPx(), topH * 0.55f))
                        }
                    }
                }
            }
    )
}

@Composable
internal fun AppIconPickerCard(
    selectedStyle: AppIconStyle,
    onSelectStyle: (AppIconStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("app_icon_picker_card")
            .ironGlassSurface(tokens)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ThemeStudioSectionHeader(
            eyebrow = lang.t("IDENTITAS PELUNCUR", "HOME LAUNCHER"),
            title = lang.t(
                "Ikon Launcher (${AppIconStyle.entries.size} Variasi)",
                "Launcher Icon (${AppIconStyle.entries.size} Styles)"
            ),
            subtitle = lang.t(
                "Khusus ikon di layar utama HP · Ikon aplikasi mengikuti tema aktif",
                "Home screen icon only · In-app icons follow your active theme"
            ),
            badgeText = "${AppIconStyle.entries.size} Ikon"
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppIconStyle.entries.forEach { style ->
                val selected = selectedStyle == style
                val rowBg by animateColorAsState(
                    targetValue = if (selected) {
                        lerp(tokens.controlBg, tokens.accentColor, if (tokens.isLightTheme) 0.12f else 0.15f)
                    } else {
                        tokens.wellBg
                    },
                    animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                    label = "appIconBg_${style.wireValue}"
                )
                val rowBorder by animateColorAsState(
                    targetValue = if (selected) tokens.accentColor else tokens.subtleBorderColor,
                    animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                    label = "appIconBorder_${style.wireValue}"
                )

                IronPulseTonalSurface(
                    onClick = { onSelectStyle(style) },
                    shape = tokens.cardShape,
                    baseColor = rowBg,
                    isAccent = false,
                    pressedScale = 0.975f,
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = rowBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("app_icon_card_${style.wireValue}"),
                    visualModifier = Modifier.defaultMinSize(minHeight = 64.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        UnifiedAppLogoCanvas(
                            style = style,
                            size = 44.dp
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = lang.t(style.titleId, style.titleEn),
                                    fontFamily = tokens.fontPack.displayFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) tokens.accentTextColor else tokens.palette.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(tokens.adaptiveShape(4.dp))
                                        .background(tokens.controlBg)
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = style.badgeLabel,
                                        fontFamily = tokens.fontPack.monoFont,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tokens.mutedTextColor,
                                        maxLines = 1
                                    )
                                }
                            }
                            Text(
                                text = lang.t(style.subtitleId, style.subtitleEn),
                                fontSize = 11.5.sp,
                                lineHeight = 15.sp,
                                color = tokens.palette.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        ThemeStudioSelectionBadge(
                            selected = selected,
                            accent = tokens.accentColor,
                            contentDescription = if (selected) lang.t("Aktif", "Active") else null
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ColorPairTemplatesCard(
    accentColorHex: String,
    materialTintColorHex: String?,
    onSelectTemplate: (ColorPairTemplate) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val activeAccentHex = MaterialYouColorEngine.colorToHex(tokens.accentColor)
    val rows = remember { GymModelHelpers.COLOR_PAIR_TEMPLATES.chunked(2) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("color_pair_templates_card")
            .ironGlassSurface(tokens)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ThemeStudioSectionHeader(
            eyebrow = lang.t("KURASI PALET", "CURATED PAIRS"),
            title = lang.t("Template Warna Siap Pakai", "Ready-Made Color Templates"),
            subtitle = lang.t("Kombinasi aksen dan nuansa permukaan satu ketuk", "One-tap accent & surface combinations"),
            badgeText = "${GymModelHelpers.COLOR_PAIR_TEMPLATES.size} ${lang.t("Paket", "Pairs")}"
        )

        if (tokens.accentLocked) {
            Text(
                text = lang.t(
                    "Ketuk salah satu paket untuk beralih ke Tonal Velvet.",
                    "Tap any pair to switch to Tonal Velvet."
                ),
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = tokens.mutedTextColor
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { tmpl ->
                        val previewAccent = MaterialYouColorEngine.parseColor(tmpl.accentHex)
                        val previewTint = MaterialYouColorEngine.parseColor(tmpl.tintHex)
                        val isSelected = !tokens.accentLocked &&
                            activeAccentHex.equals(tmpl.accentHex, ignoreCase = true) &&
                            materialTintColorHex.equals(tmpl.tintHex, ignoreCase = true)
                        val noAnim = tokens.performance.noAnimations
                        val cardBg by animateColorAsState(
                            targetValue = if (isSelected) {
                                lerp(tokens.controlBg, previewAccent, 0.14f)
                            } else {
                                tokens.wellBg
                            },
                            animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                            label = "tmplCardBg_${tmpl.id}"
                        )
                        val cardBorder by animateColorAsState(
                            targetValue = if (isSelected) previewAccent else tokens.subtleBorderColor,
                            animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                            label = "tmplCardBorder_${tmpl.id}"
                        )

                        IronPulseTonalSurface(
                            onClick = { onSelectTemplate(tmpl) },
                            shape = tokens.cardShape,
                            baseColor = cardBg,
                            pressedScale = 0.965f,
                            border = BorderStroke(
                                if (isSelected) 1.5.dp else 1.dp,
                                cardBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("color_template_${tmpl.id}"),
                            visualModifier = Modifier.defaultMinSize(minHeight = 98.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(11.dp),
                                verticalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                val tmplSwatchShape = tokens.adaptiveShape(10.dp)
                                val tmplBarShape = tokens.adaptiveShape(999.dp)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(34.dp)
                                        .clip(tmplSwatchShape)
                                        .background(previewTint)
                                        .border(
                                            1.dp,
                                            Color.White.copy(alpha = 0.14f),
                                            tmplSwatchShape
                                        )
                                        .padding(horizontal = 8.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(24.dp)
                                                    .height(8.dp)
                                                    .clip(tmplBarShape)
                                                    .background(previewAccent)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(tokens.adaptiveCircleOrBoxShape())
                                                    .background(previewAccent.copy(alpha = 0.45f))
                                            )
                                        }

                                        if (isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clip(tokens.adaptiveCircleOrBoxShape())
                                                    .background(previewAccent),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                ThemedIcon(
                                                    icon = IronPulseIcon.CHECK,
                                                    contentDescription = null,
                                                    tint = if (previewAccent.luminance() > 0.45f) Color(0xFF0A0B0E) else Color.White,
                                                    size = 10.dp
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = lang.t(tmpl.badgeId, tmpl.badgeEn),
                                                fontFamily = tokens.fontPack.monoFont,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = previewAccent
                                            )
                                        }
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = lang.t(tmpl.titleId, tmpl.titleEn),
                                        fontFamily = tokens.fontPack.displayFont,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tokens.palette.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = lang.t(tmpl.subtitleId, tmpl.subtitleEn),
                                        fontSize = 10.5.sp,
                                        lineHeight = 14.sp,
                                        color = tokens.palette.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccentAndTintSettingsCard(
    accentColorHex: String,
    materialTintColorHex: String?,
    onSelectAccent: (String) -> Unit,
    onOpenAccentPicker: () -> Unit,
    onOpenTintPicker: () -> Unit,
    onSelectMaterialTint: (String?) -> Unit,
    selectedDayTimeMode: DayTimeMode = DayTimeMode.AUTO,
    onSelectDayTimeMode: ((DayTimeMode) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val haptics = LocalIronPulseHaptics.current
    val activeAccentHex = MaterialYouColorEngine.colorToHex(tokens.accentColor)
    val activeAccentName = remember(activeAccentHex, lang) {
        MaterialYouColorEngine.friendlyColorName(
            hex = activeAccentHex,
            presets = GymModelHelpers.ACCENT_COLOR_PRESETS,
            lang = lang
        )
    }
    val activeTintName = remember(materialTintColorHex, lang) {
        materialTintColorHex?.let {
            MaterialYouColorEngine.friendlyColorName(
                hex = it,
                presets = GymModelHelpers.MATERIAL_TINT_PRESETS,
                lang = lang
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ThemeStudioSectionHeader(
            eyebrow = lang.t("AKSEN & MATERIAL", "ACCENT & MATERIAL"),
            title = lang.t("Warna Aksen Utama", "Primary Accent Color"),
            trailingContent = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .testTag("accent_active_visual_badge")
                        .clip(tokens.buttonShape)
                        .background(tokens.wellBg)
                        .border(1.dp, tokens.subtleBorderColor, tokens.buttonShape)
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(tokens.adaptiveCircleOrBoxShape())
                            .background(tokens.accentColor)
                    )
                    Text(
                        text = activeAccentName,
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.palette.onSurface,
                        maxLines = 1
                    )
                }
            }
        )

        if (tokens.accentLocked) {
            val lockBadgeShape = when (tokens.uiTheme) {
                UiTheme.GTA_VI, UiTheme.CHRISTMAS_PINE, UiTheme.GALAXY -> RoundedCornerShape(11.dp)
                else -> CircleShape
            }
            val lockBadgeBrush = when (tokens.uiTheme) {
                UiTheme.GTA_VI -> Brush.linearGradient(
                    listOf(Color(0xFFFF5E97), Color(0xFF22D3EE), Color(0xFFFFB067))
                )
                UiTheme.CHRISTMAS_PINE -> Brush.linearGradient(
                    listOf(Color(0xFFF4C452), Color(0xFF1F6A47), Color(0xFFE05A66))
                )
                UiTheme.GALAXY -> Brush.linearGradient(
                    listOf(Color(0xFF02040B), Color(0xFF0B255E), Color(0xFF22D3EE))
                )
                else -> Brush.verticalGradient(
                    0.0f to Color(0xFF66DAFF),
                    0.5f to Color(0xFF0099E5),
                    1.0f to Color(0xFF006FB8)
                )
            }
            val lockedTitle = when (tokens.uiTheme) {
                UiTheme.GTA_VI -> lang.t("Palet Dusk Pastel Terkunci", "Dusk Pastel Palette Locked")
                UiTheme.CHRISTMAS_PINE -> lang.t("Palet Winter Pine Terkunci", "Winter Pine Palette Locked")
                UiTheme.GALAXY -> lang.t("Palet Galaxy Terkunci", "Galaxy Palette Locked")
                else -> lang.t("Palet Sky Glass Terkunci", "Sky Glass Palette Locked")
            }
            val lockedDesc = when (tokens.uiTheme) {
                UiTheme.GTA_VI -> lang.t(
                    "Tema Dusk Pastel mengunci palet senja Leonida ala GTA VI—coral-pink neon, emas matahari terbenam, dan cyan samudra—agar atmosfer tetap khas. Warna kustommu tetap tersimpan untuk tema lain.",
                    "Dusk Pastel locks its signature GTA VI Leonida sunset palette—coral-pink neon, sunset amber gold, and ocean cyan—for cohesive twilight vibes. Your custom colors remain saved for other themes."
                )
                UiTheme.CHRISTMAS_PINE -> lang.t(
                    "Tema Winter Pine mengunci palet emas hangat, hijau pinus gelap, dan putih salju agar atmosfer malam Natal tetap serasi. Warna kustommu tetap tersimpan untuk tema lain.",
                    "Winter Pine locks its warm gold, dark evergreen pine, and soft snow palette so the festive Christmas night stays cohesive. Your custom colors remain saved for other themes."
                )
                UiTheme.GALAXY -> lang.t(
                    "Tema Galaxy mengunci palet hitam pekat, biru kosmik, dan cyan elektrik agar nebula foto teleskop dan kaca ruang angkasa tetap serasi. Warna kustommu tetap tersimpan untuk tema lain.",
                    "Galaxy locks its pitch-black, cosmic-blue, and electric-cyan palette so the deep-space telescope nebula and translucent cards stay cohesive. Your custom colors remain saved for other themes."
                )
                else -> lang.t(
                    "Tema Sky Glass mengunci warna aksen biru langit agar nuansa kaca bening tetap serasi. Pilihan warna kustommu tetap aman untuk tema lainnya.",
                    "Sky Glass locks its signature sky-blue accent to keep the glossy glass look cohesive. Your custom color stays saved for other themes."
                )
            }
            IronPulseTonalSurface(
                shape = tokens.cardShape,
                baseColor = tokens.accentColor.copy(alpha = 0.11f),
                border = BorderStroke(1.dp, tokens.accentColor.copy(alpha = 0.42f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("accent_locked_banner")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(lockBadgeShape)
                            .background(lockBadgeBrush)
                            .border(1.dp, Color.White.copy(alpha = 0.78f), lockBadgeShape),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            icon = IronPulseIcon.LOCK,
                            contentDescription = lang.t("Warna aksen terkunci", "Accent color locked"),
                            tint = Color.White,
                            size = 18.dp
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = lockedTitle,
                            fontFamily = tokens.fontPack.displayFont,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.palette.onSurface
                        )
                        Text(
                            text = lockedDesc,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            color = tokens.palette.onSurfaceVariant
                        )
                    }
                }
            }

            if (tokens.uiTheme == UiTheme.FRUTIGER_AERO) {
                val stripShape = tokens.cardShape
                IronPulseTonalSurface(
                    shape = stripShape,
                    baseColor = tokens.wellBg,
                    border = BorderStroke(1.dp, tokens.subtleBorderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("aero_phase_preview_strip")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = lang.t("Fase Otomatis Sky Glass", "Sky Glass Auto Phase"),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tokens.palette.onSurface
                                )
                                Text(
                                    text = lang.t(
                                        "Otomatis beralih ke Senja Kaca Lembut pukul 18:00–04:59.",
                                        "Automatically switches to Soft Twilight Glass from 18:00–04:59."
                                    ),
                                    fontSize = 11.sp,
                                    color = tokens.palette.onSurfaceVariant
                                )
                            }
                            IronPulseTonalSurface(
                                shape = RoundedCornerShape(999.dp),
                                baseColor = if (tokens.isAeroNight) Color(0x3338BDF8) else tokens.accentColor.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, tokens.accentTextColor.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = if (tokens.isAeroNight) {
                                        lang.t("Senja Malam", "Twilight Night")
                                    } else {
                                        lang.t("Langit Cerah", "Bright Sky")
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tokens.accentTextColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val quickModes = listOf(
                                Triple(DayTimeMode.AUTO, lang.t("Auto", "Auto"), "aero_phase_btn_auto"),
                                Triple(DayTimeMode.AFTERNOON, lang.t("Siang", "Day"), "aero_phase_btn_day"),
                                Triple(DayTimeMode.NIGHT, lang.t("Malam", "Night"), "aero_phase_btn_night")
                            )
                            quickModes.forEach { (mode, label, tag) ->
                                val isActive = when (mode) {
                                    DayTimeMode.AUTO -> selectedDayTimeMode == DayTimeMode.AUTO
                                    DayTimeMode.AFTERNOON -> selectedDayTimeMode == DayTimeMode.AFTERNOON || selectedDayTimeMode == DayTimeMode.MORNING
                                    DayTimeMode.NIGHT -> selectedDayTimeMode == DayTimeMode.NIGHT
                                    else -> false
                                }
                                val pillShape = tokens.buttonShape
                                IronPulseTonalSurface(
                                    onClick = { onSelectDayTimeMode?.invoke(mode) },
                                    shape = pillShape,
                                    baseColor = if (isActive) tokens.accentColor else tokens.controlBg,
                                    isAccent = isActive,
                                    pressedScale = 0.95f,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isActive) {
                                            if (tokens.isAeroNight) Color(0xCCBAE6FD) else Color.White.copy(alpha = 0.85f)
                                        } else {
                                            tokens.dividerColor
                                        }
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag(tag),
                                    visualModifier = Modifier.defaultMinSize(minHeight = 42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isActive) Color.White else tokens.palette.onSurface,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GymModelHelpers.ACCENT_COLOR_PRESETS.forEach { opt ->
                    val color = MaterialYouColorEngine.parseColor(opt.hex)
                    val active = activeAccentHex.equals(opt.hex, ignoreCase = true)
                    val interaction = remember(opt.id) { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("accent_preset_${opt.id}")
                            .tactilePress(
                                pressedScale = 0.90f,
                                disabledByPerf = noAnim,
                                cornerRadius = 999.dp,
                                highlightColor = color
                            )
                            .clip(tokens.buttonShape)
                            .clickable(
                                interactionSource = interaction,
                                indication = null,
                                role = Role.RadioButton,
                                onClick = {
                                    haptics?.buttonTap()
                                    onSelectAccent(opt.hex)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (active) 42.dp else 38.dp)
                                .then(
                                    if (active) {
                                        Modifier.border(
                                            width = 1.75.dp,
                                            color = tokens.palette.onSurface.copy(alpha = 0.85f),
                                            shape = CircleShape
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .padding(if (active) 3.dp else 0.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = 1.dp,
                                    color = tokens.dividerColor,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (active) {
                                ThemedIcon(
                                    icon = IronPulseIcon.CHECK,
                                    contentDescription = lang.t(opt.labelId, opt.labelEn),
                                    tint = if (color.luminance() > 0.45f) Color(0xFF0A0B0E) else Color.White,
                                    size = 16.dp
                                )
                            }
                        }
                    }
                }

                VisualPickColorPill(
                    label = lang.t("Pilih Warna", "Pick Color"),
                    onClick = onOpenAccentPicker,
                    modifier = Modifier.testTag("accent_pick_color_button")
                )
            }

            if (tokens.uiTheme != UiTheme.STUDIO_SLATE) {
                HorizontalDivider(color = tokens.subtleBorderColor)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lang.t("Nuansa Permukaan (Material Tint)", "Material Surface Tint"),
                            fontFamily = tokens.fontPack.displayFont,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.palette.onSurface
                        )
                        if (activeTintName != null) {
                            Text(
                                text = activeTintName,
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 10.5.sp,
                                color = tokens.palette.onSurfaceVariant
                            )
                        }
                    }
                    IronPulseTextButton(
                        onClick = { onSelectMaterialTint(null) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = lang.t("Bawaan Tema", "Theme Default"),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (materialTintColorHex == null) tokens.accentTextColor else tokens.palette.onSurfaceVariant
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GymModelHelpers.MATERIAL_TINT_PRESETS.forEach { opt ->
                        val color = MaterialYouColorEngine.parseColor(opt.hex)
                        val active = materialTintColorHex.equals(opt.hex, ignoreCase = true)
                        val tintSwatchShape = tokens.adaptiveShape(8.dp)
                        val interaction = remember(opt.id) { MutableInteractionSource() }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("tint_preset_${opt.id}")
                                .tactilePress(
                                    pressedScale = 0.90f,
                                    disabledByPerf = noAnim,
                                    cornerRadius = 8.dp,
                                    highlightColor = tokens.accentColor
                                )
                                .clip(tokens.buttonShape)
                                .clickable(
                                    interactionSource = interaction,
                                    indication = null,
                                    role = Role.RadioButton,
                                    onClick = {
                                        haptics?.buttonTap()
                                        onSelectMaterialTint(opt.hex)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (active) 42.dp else 38.dp)
                                    .then(
                                        if (active) {
                                            Modifier.border(
                                                width = 1.75.dp,
                                                color = tokens.accentTextColor,
                                                shape = tintSwatchShape
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .padding(if (active) 3.dp else 0.dp)
                                    .clip(tintSwatchShape)
                                    .background(color)
                                    .border(
                                        width = 1.dp,
                                        color = tokens.dividerColor,
                                        shape = tintSwatchShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (active) {
                                    ThemedIcon(
                                        icon = IronPulseIcon.CHECK,
                                        contentDescription = lang.t(opt.labelId, opt.labelEn),
                                        tint = if (color.luminance() > 0.50f) Color(0xFF0A0B0E) else Color.White,
                                        size = 15.dp
                                    )
                                }
                            }
                        }
                    }

                    VisualPickColorPill(
                        label = lang.t("Pilih Warna", "Pick Color"),
                        onClick = onOpenTintPicker,
                        modifier = Modifier.testTag("tint_pick_color_button")
                    )
                }
            }
        }

        HorizontalDivider(color = tokens.subtleBorderColor)

        Text(
            text = if (tokens.uiTheme == UiTheme.MATERIAL_YOU) {
                lang.t("PALET TONAL AKTIF", "LIVE TONAL PALETTE")
            } else {
                lang.t("PALET TONAL TEMA AKTIF", "LIVE THEME TONAL PALETTE")
            },
            fontFamily = tokens.fontPack.monoFont,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.7.sp,
            color = tokens.mutedTextColor
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "Primary" to tokens.palette.primary,
                "PriCont" to tokens.palette.primaryContainer,
                "Second" to tokens.palette.secondary,
                "Tertiary" to tokens.palette.tertiary,
                "SurfHi" to tokens.palette.surfaceContainerHigh,
                "Outline" to tokens.palette.outlineVariant
            ).forEach { (label, swatchColor) ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    val swatchShape = tokens.adaptiveShape(6.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .clip(swatchShape)
                            .background(swatchColor)
                            .border(1.dp, tokens.subtleBorderColor, swatchShape)
                    )
                    Text(
                        text = label,
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 9.sp,
                        color = tokens.palette.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
internal fun TodayPhaseMoodCard(
    selectedMode: DayTimeMode,
    onSelectMode: (DayTimeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ThemeStudioSectionHeader(
            eyebrow = lang.t("ATMOSFER WAKTU", "AMBIENT LIGHTING"),
            title = lang.t("Suasana Waktu Hari Ini", "Today Time Phase Mood"),
            subtitle = if (tokens.uiTheme == UiTheme.STUDIO_SLATE) {
                lang.t(
                    "Studio Slate menggunakan sakelar Gelap/Terang pada kartu temanya.",
                    "Studio Slate uses the Dark/Light toggle on its theme card."
                )
            } else null
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val nightDot = if (tokens.isLightTheme) Color(0xFF4338CA) else Color(0xFFA5B4FC)
            listOf(
                Triple(DayTimeMode.AUTO, lang.t("Auto", "Auto"), tokens.successColor),
                Triple(DayTimeMode.MORNING, lang.t("Pagi", "Morning"), tokens.warningColor),
                Triple(DayTimeMode.AFTERNOON, lang.t("Siang", "Day"), tokens.infoColor),
                Triple(DayTimeMode.NIGHT, lang.t("Malam", "Night"), nightDot)
            ).forEach { (mode, label, dot) ->
                val active = selectedMode == mode
                val moodShape = tokens.buttonShape
                val moodBg by animateColorAsState(
                    targetValue = if (active) {
                        lerp(tokens.controlBg, dot, if (tokens.isLightTheme) 0.14f else 0.16f)
                    } else {
                        tokens.wellBg
                    },
                    animationSpec = tween(if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                    label = "moodBg_${mode.name}"
                )
                val moodBorder by animateColorAsState(
                    targetValue = if (active) dot else tokens.subtleBorderColor,
                    animationSpec = tween(if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                    label = "moodBorder_${mode.name}"
                )
                val moodTextColor by animateColorAsState(
                    targetValue = if (active) dot else tokens.palette.onSurface,
                    animationSpec = tween(if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                    label = "moodText_${mode.name}"
                )
                IronPulseTonalSurface(
                    onClick = { onSelectMode(mode) },
                    shape = moodShape,
                    baseColor = moodBg,
                    isAccent = false,
                    pressedScale = 0.95f,
                    border = BorderStroke(if (active) 1.5.dp else 1.dp, moodBorder),
                    modifier = Modifier.weight(1f),
                    visualModifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(tokens.adaptiveCircleOrBoxShape())
                                .background(dot)
                        )
                        Text(
                            text = label,
                            fontFamily = tokens.fontPack.displayFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = moodTextColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemePreviewCard(
    theme: UiTheme,
    selected: Boolean,
    lang: AppLanguage,
    accentColor: Color,
    studioSlateDarkMode: Boolean = true,
    onSelectStudioSlateDarkMode: ((Boolean) -> Unit)? = null,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations
    val haptics = LocalIronPulseHaptics.current
    val isAeroPreview = theme == UiTheme.FRUTIGER_AERO
    val isStudioSlatePreview = theme == UiTheme.STUDIO_SLATE
    val isGtaPreview = theme == UiTheme.GTA_VI
    val isChristmasPreview = theme == UiTheme.CHRISTMAS_PINE
    val isGalaxyPreview = theme == UiTheme.GALAXY
    val isAeroNightPreview = isAeroPreview && tokens.timePhase == DayTimePhase.NIGHT
    val isSlateLightPreview = isStudioSlatePreview && !studioSlateDarkMode
    val previewAccent = resolvePreviewAccentForTheme(
        theme = theme,
        activeAccent = accentColor,
        isSlateLight = isSlateLightPreview
    )
    val readableAccent = remember(previewAccent, tokens.isLightTheme) {
        if (tokens.isLightTheme) MaterialYouColorEngine.readableAccentOnLight(previewAccent) else previewAccent
    }
    val fontPack = remember(theme) { resolveThemeFontPack(theme) }

    val cardShape = tokens.cardShape

    val outerBaseColor by animateColorAsState(
        targetValue = if (selected) {
            lerp(tokens.controlBg, readableAccent, if (tokens.isLightTheme) 0.10f else 0.12f)
        } else {
            tokens.wellBg
        },
        animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
        label = "themeCardBg_${theme.wireValue}"
    )
    val outerBorderColor by animateColorAsState(
        targetValue = if (selected) readableAccent else tokens.subtleBorderColor,
        animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
        label = "themeCardBorder_${theme.wireValue}"
    )
    IronPulseTonalSurface(
        onClick = onSelect,
        shape = cardShape,
        baseColor = outerBaseColor,
        isAccent = false,
        pressedScale = 0.975f,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = outerBorderColor
        ),
        modifier = modifier.testTag("theme_card_${theme.wireValue}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val previewShape = when (theme) {
                    UiTheme.AMOLED_STEALTH -> RoundedCornerShape(6.dp)
                    UiTheme.STUDIO_SLATE -> RoundedCornerShape(10.dp)
                    UiTheme.GTA_VI -> RoundedCornerShape(12.dp)
                    UiTheme.CHRISTMAS_PINE -> RoundedCornerShape(13.dp)
                    UiTheme.GALAXY -> RoundedCornerShape(14.dp)
                    UiTheme.FRUTIGER_AERO -> RoundedCornerShape(15.dp)
                    UiTheme.MATERIAL_YOU -> RoundedCornerShape(16.dp)
                }
                Column(
                    modifier = Modifier
                        .width(104.dp)
                        .height(66.dp)
                        .clip(previewShape)
                        .drawWithCache {
                            val matrixCellPx = (3.dp.toPx()).roundToInt().coerceIn(5, 10)
                            val baseBg = when (theme) {
                                UiTheme.MATERIAL_YOU -> Color(0xFF221E2A)
                                UiTheme.STUDIO_SLATE -> if (isSlateLightPreview) Color(0xFFEEF1F5) else Color(0xFF101113)
                                UiTheme.AMOLED_STEALTH -> Color(0xFF000000)
                                UiTheme.FRUTIGER_AERO -> if (isAeroNightPreview) Color(0xFF162A52) else Color(0xFFD6F3FF)
                                UiTheme.GTA_VI -> Color(0xFF130D24)
                                UiTheme.CHRISTMAS_PINE -> Color(0xFF071511)
                                UiTheme.GALAXY -> Color(0xFF020308)
                            }
                            val shaderBrush = when (theme) {
                                UiTheme.AMOLED_STEALTH -> ThemeMaterialShaderCache.getAmoledStealthMatrixBrush(cellPx = matrixCellPx, subtle = false)
                                UiTheme.MATERIAL_YOU,
                                UiTheme.STUDIO_SLATE,
                                UiTheme.FRUTIGER_AERO,
                                UiTheme.GTA_VI,
                                UiTheme.CHRISTMAS_PINE,
                                UiTheme.GALAXY -> null
                            }
                            val finishBrush = when (theme) {
                                UiTheme.MATERIAL_YOU -> Brush.radialGradient(
                                    colors = listOf(previewAccent.copy(alpha = 0.28f), Color.Transparent),
                                    center = Offset(size.width * 0.85f, size.height * 0.20f),
                                    radius = (size.width * 0.85f).coerceAtLeast(1f)
                                )
                                UiTheme.STUDIO_SLATE -> Brush.verticalGradient(
                                    0.0f to if (isSlateLightPreview) Color(0xFFEEF1F5) else Color(0xFF18191C),
                                    1.0f to if (isSlateLightPreview) Color(0xFFE6EBF1) else Color(0xFF101113)
                                )
                                UiTheme.AMOLED_STEALTH -> Brush.verticalGradient(
                                    0.0f to previewAccent.copy(alpha = 0.16f),
                                    0.48f to Color.Transparent
                                )
                                UiTheme.FRUTIGER_AERO -> if (isAeroNightPreview) {
                                    Brush.linearGradient(
                                        0.0f to Color(0xFF07152E),
                                        0.55f to Color(0xFF0E2954),
                                        1.0f to Color(0xFF153D73),
                                        start = Offset.Zero,
                                        end = Offset(size.width, size.height)
                                    )
                                } else {
                                    Brush.linearGradient(
                                        0.0f to Color(0xFF9ADDFC),
                                        0.52f to Color(0xFFCDEEFF),
                                        1.0f to Color(0xFFF3FAFF),
                                        start = Offset.Zero,
                                        end = Offset(size.width, size.height)
                                    )
                                }
                                UiTheme.GTA_VI -> Brush.verticalGradient(
                                    0.0f to Color(0xFF130D24),
                                    0.35f to Color(0xFF3E184E),
                                    0.72f to Color(0xFF8B2D5D),
                                    0.90f to Color(0xFFCF5F6C),
                                    1.0f to Color(0xFF1C1030)
                                )
                                UiTheme.CHRISTMAS_PINE -> Brush.verticalGradient(
                                    0.0f to Color(0xFF06120F),
                                    0.54f to Color(0xFF0E291F),
                                    1.0f to Color(0xFF163D2E)
                                )
                                UiTheme.GALAXY -> Brush.linearGradient(
                                    0.0f to Color(0xFF010207),
                                    0.52f to Color(0xFF061538),
                                    1.0f to Color(0xFF020612),
                                    start = Offset.Zero,
                                    end = Offset(size.width, size.height)
                                )
                            }
                            val aeroFlareCenter = Offset(size.width * 0.78f, size.height * 0.24f)
                            val aeroFlareBrush = if (isAeroPreview) {
                                Brush.radialGradient(
                                    colors = if (isAeroNightPreview) {
                                        listOf(Color(0x99BAE6FD), Color(0x3838BDF8), Color.Transparent)
                                    } else {
                                        listOf(Color(0xE6FFFFFF), Color(0x557CE8FF), Color.Transparent)
                                    },
                                    center = aeroFlareCenter,
                                    radius = size.width * 0.34f
                                )
                            } else null
                            val aeroGlossDome = if (isAeroPreview) {
                                Path().apply {
                                    moveTo(0f, 0f)
                                    lineTo(size.width, 0f)
                                    lineTo(size.width, size.height * 0.42f)
                                    cubicTo(
                                        size.width * 0.66f, size.height * 0.56f,
                                        size.width * 0.34f, size.height * 0.36f,
                                        0f, size.height * 0.50f
                                    )
                                    close()
                                }
                            } else null
                            val christmasGlowBrush = if (isChristmasPreview) {
                                Brush.radialGradient(
                                    colors = listOf(Color(0x52F4C452), Color.Transparent),
                                    center = Offset(size.width * 0.78f, size.height * 0.34f),
                                    radius = size.width * 0.38f
                                )
                            } else null
                            val christmasPinePath = if (isChristmasPreview) {
                                Path().apply {
                                    moveTo(size.width * 0.66f, size.height)
                                    lineTo(size.width * 0.74f, size.height * 0.64f)
                                    lineTo(size.width * 0.80f, size.height * 0.64f)
                                    lineTo(size.width * 0.85f, size.height * 0.42f)
                                    lineTo(size.width * 0.90f, size.height * 0.64f)
                                    lineTo(size.width * 0.95f, size.height * 0.54f)
                                    lineTo(size.width * 1.03f, size.height)
                                    close()
                                }
                            } else null
                            val galaxyCobaltNebula = if (isGalaxyPreview) {
                                Brush.radialGradient(
                                    colors = listOf(Color(0x6E1D4ED8), Color(0x32091B47), Color.Transparent),
                                    center = Offset(size.width * 0.30f, size.height * 0.44f),
                                    radius = size.width * 0.62f
                                )
                            } else null
                            val galaxySpineNebula = if (isGalaxyPreview) {
                                Brush.radialGradient(
                                    colors = listOf(Color(0x5E0284C7), Color(0x2A0A2E66), Color.Transparent),
                                    center = Offset(size.width * 0.56f, size.height * 0.58f),
                                    radius = size.width * 0.56f
                                )
                            } else null
                            val galaxyCyanNebula = if (isGalaxyPreview) {
                                Brush.radialGradient(
                                    colors = listOf(Color(0x6C22D3EE), Color(0x2A06B6D4), Color.Transparent),
                                    center = Offset(size.width * 0.72f, size.height * 0.40f),
                                    radius = size.width * 0.44f
                                )
                            } else null
                            val galaxyPreviewRidgePath = if (isGalaxyPreview) {
                                Path().apply {
                                    moveTo(-size.width * 0.08f, size.height * 0.96f)
                                    cubicTo(size.width * 0.26f, size.height * 0.74f, size.width * 0.56f, size.height * 0.48f, size.width * 1.08f, size.height * 0.24f)
                                }
                            } else null
                            val galaxyDustFeatherLeft = if (isGalaxyPreview) {
                                Brush.radialGradient(
                                    colors = listOf(Color(0xC6010207), Color(0x5402050E), Color.Transparent),
                                    center = Offset(size.width * 0.14f, size.height * 0.86f),
                                    radius = size.width * 0.34f
                                )
                            } else null
                            val galaxyDustFeatherRight = if (isGalaxyPreview) {
                                Brush.radialGradient(
                                    colors = listOf(Color(0xBA010207), Color(0x4E02050E), Color.Transparent),
                                    center = Offset(size.width * 0.90f, size.height * 0.58f),
                                    radius = size.width * 0.28f
                                )
                            } else null
                            onDrawBehind {
                                drawRect(baseBg)
                                if (shaderBrush != null) {
                                    drawRect(shaderBrush, alpha = 0.90f)
                                }
                                drawRect(finishBrush)
                                if (isGtaPreview) {
                                    val previewSunCenter = Offset(size.width * 0.70f, size.height * 0.74f)
                                    val previewSunRadius = size.height * 0.25f
                                    drawCircle(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(Color(0xB8FFD07B), Color(0x9EFF5E97)),
                                            startY = previewSunCenter.y - previewSunRadius,
                                            endY = previewSunCenter.y + previewSunRadius
                                        ),
                                        radius = previewSunRadius,
                                        center = previewSunCenter
                                    )
                                    drawFilledPalmSilhouette(
                                        base = Offset(size.width * 0.88f, size.height),
                                        crown = Offset(size.width * 0.76f, size.height * 0.43f),
                                        controlBendX = size.width * 0.85f,
                                        baseHalfWidthPx = 3.dp.toPx(),
                                        crownHalfWidthPx = 1.dp.toPx(),
                                        frondScalePx = size.width * 0.16f,
                                        color = Color(0xFF0A0614)
                                    )
                                }
                                if (isChristmasPreview) {
                                    if (christmasGlowBrush != null) {
                                        drawRect(christmasGlowBrush)
                                    }
                                    if (christmasPinePath != null) {
                                        drawPath(christmasPinePath, color = Color(0xFF05110C))
                                    }
                                    drawCircle(Color(0xFFF4C452).copy(alpha = 0.92f), radius = 1.6.dp.toPx(), center = Offset(size.width * 0.85f, size.height * 0.39f))
                                    drawCircle(Color(0xFFE05A66).copy(alpha = 0.86f), radius = 1.2.dp.toPx(), center = Offset(size.width * 0.82f, size.height * 0.72f))
                                    drawCircle(Color(0xFFD7F3EC).copy(alpha = 0.72f), radius = 1.1.dp.toPx(), center = Offset(size.width * 0.24f, size.height * 0.38f))
                                    drawCircle(Color(0xFFD7F3EC).copy(alpha = 0.56f), radius = 0.9.dp.toPx(), center = Offset(size.width * 0.62f, size.height * 0.48f))
                                }
                                if (isGalaxyPreview) {
                                    if (galaxyCobaltNebula != null) drawRect(galaxyCobaltNebula)
                                    if (galaxySpineNebula != null) drawRect(galaxySpineNebula)
                                    if (galaxyCyanNebula != null) drawRect(galaxyCyanNebula)
                                    if (galaxyPreviewRidgePath != null) {
                                        val ridgeGlowBrush = Brush.linearGradient(
                                            colors = listOf(Color.Transparent, Color(0x4E22D3EE), Color(0x5267E8F9), Color.Transparent),
                                            start = Offset(0f, size.height * 0.92f),
                                            end = Offset(size.width, size.height * 0.28f)
                                        )
                                        val ridgeCoreBrush = Brush.linearGradient(
                                            colors = listOf(Color.Transparent, Color(0x9EE0F9FF), Color(0x7822D3EE), Color.Transparent),
                                            start = Offset(0f, size.height * 0.92f),
                                            end = Offset(size.width, size.height * 0.28f)
                                        )
                                        drawPath(
                                            path = galaxyPreviewRidgePath,
                                            brush = ridgeGlowBrush,
                                            style = Stroke(6.5.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                        drawPath(
                                            path = galaxyPreviewRidgePath,
                                            brush = ridgeCoreBrush,
                                            style = Stroke(1.3.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                    if (galaxyDustFeatherLeft != null) drawRect(galaxyDustFeatherLeft)
                                    if (galaxyDustFeatherRight != null) drawRect(galaxyDustFeatherRight)
                                    val hX = size.width * 0.74f
                                    val hY = size.height * 0.40f
                                    drawCircle(Color(0x4467E8F9), radius = 3.2.dp.toPx(), center = Offset(hX, hY))
                                    drawCircle(Color(0xFFF8FAFF), radius = 1.25.dp.toPx(), center = Offset(hX, hY))
                                    drawLine(Color(0xCCDFF9FF), Offset(hX - 4.dp.toPx(), hY), Offset(hX + 4.dp.toPx(), hY), 0.75.dp.toPx(), StrokeCap.Round)
                                    drawLine(Color(0xCCDFF9FF), Offset(hX, hY - 4.dp.toPx()), Offset(hX, hY + 4.dp.toPx()), 0.75.dp.toPx(), StrokeCap.Round)

                                    drawCircle(Color(0xFFF8FAFF).copy(alpha = 0.94f), radius = 1.05.dp.toPx(), center = Offset(size.width * 0.18f, size.height * 0.36f))
                                    drawCircle(Color(0xFF67E8F9).copy(alpha = 0.90f), radius = 1.15.dp.toPx(), center = Offset(size.width * 0.54f, size.height * 0.46f))
                                    drawCircle(Color(0xFF93C5FD).copy(alpha = 0.80f), radius = 0.9.dp.toPx(), center = Offset(size.width * 0.34f, size.height * 0.56f))
                                    drawCircle(Color(0xFFF8FAFF).copy(alpha = 0.82f), radius = 0.85.dp.toPx(), center = Offset(size.width * 0.46f, size.height * 0.82f))
                                    drawCircle(Color(0xFF67E8F9).copy(alpha = 0.78f), radius = 0.85.dp.toPx(), center = Offset(size.width * 0.22f, size.height * 0.78f))
                                    drawCircle(Color(0xFFBAE6FD).copy(alpha = 0.72f), radius = 0.75.dp.toPx(), center = Offset(size.width * 0.89f, size.height * 0.35f))
                                    drawLine(
                                        brush = Brush.linearGradient(
                                            colors = listOf(Color.Transparent, Color(0xB422D3EE), Color(0xFFF8FAFF)),
                                            start = Offset(size.width * 0.90f, size.height * 0.25f),
                                            end = Offset(size.width * 0.66f, size.height * 0.39f)
                                        ),
                                        start = Offset(size.width * 0.90f, size.height * 0.25f),
                                        end = Offset(size.width * 0.66f, size.height * 0.39f),
                                        strokeWidth = 1.1.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                }
                                if (aeroFlareBrush != null) {
                                    drawCircle(
                                        brush = aeroFlareBrush,
                                        radius = size.width * 0.34f,
                                        center = aeroFlareCenter
                                    )
                                }
                                if (aeroGlossDome != null) {
                                    drawPath(
                                        path = aeroGlossDome,
                                        brush = Brush.verticalGradient(
                                            if (isAeroNightPreview) {
                                                listOf(Color(0x36E0F4FF), Color(0x0EBAE6FD))
                                            } else {
                                                listOf(Color(0x78FFFFFF), Color(0x1CFFFFFF))
                                            }
                                        )
                                    )
                                }
                                if (theme == UiTheme.AMOLED_STEALTH) {
                                    val bLen = 5.5.dp.toPx()
                                    val bPad = 2.dp.toPx()
                                    val bColor = previewAccent.copy(alpha = 0.90f)
                                    val bSw = 1.15.dp.toPx()
                                    drawLine(bColor, Offset(bPad, bPad), Offset(bPad + bLen, bPad), bSw)
                                    drawLine(bColor, Offset(bPad, bPad), Offset(bPad, bPad + bLen), bSw)
                                    drawLine(bColor, Offset(size.width - bPad, bPad), Offset(size.width - bPad - bLen, bPad), bSw)
                                    drawLine(bColor, Offset(size.width - bPad, bPad), Offset(size.width - bPad, bPad + bLen), bSw)
                                    drawLine(bColor, Offset(bPad, size.height - bPad), Offset(bPad + bLen, size.height - bPad), bSw)
                                    drawLine(bColor, Offset(bPad, size.height - bPad), Offset(bPad, size.height - bPad - bLen), bSw)
                                    drawLine(bColor, Offset(size.width - bPad, size.height - bPad), Offset(size.width - bPad - bLen, size.height - bPad), bSw)
                                    drawLine(bColor, Offset(size.width - bPad, size.height - bPad), Offset(size.width - bPad, size.height - bPad - bLen), bSw)
                                }
                            }
                        }
                        .border(
                            1.dp,
                            when (theme) {
                                UiTheme.AMOLED_STEALTH -> previewAccent.copy(alpha = 0.56f)
                                UiTheme.STUDIO_SLATE -> if (isSlateLightPreview) Color(0xFFCBD5E1) else Color(0xFF30333A)
                                UiTheme.FRUTIGER_AERO -> if (isAeroNightPreview) Color(0xB45BC6FA) else Color(0xC20082C8)
                                UiTheme.MATERIAL_YOU -> previewAccent.copy(alpha = 0.36f)
                                UiTheme.GTA_VI -> Color(0xCCFF5E97)
                                UiTheme.CHRISTMAS_PINE -> Color(0xAAF4C452)
                                UiTheme.GALAXY -> Color(0xB822D3EE)
                            },
                            previewShape
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(13.dp)
                            .background(
                                when (theme) {
                                    UiTheme.FRUTIGER_AERO -> if (isAeroNightPreview) Color(0xCC1E3D6B) else Color.White.copy(alpha = 0.66f)
                                    UiTheme.STUDIO_SLATE -> if (isSlateLightPreview) Color(0xFFFFFFFF) else Color(0xFF1E2024)
                                    UiTheme.AMOLED_STEALTH -> Color(0xFF070A0F)
                                    UiTheme.MATERIAL_YOU -> Color.White.copy(alpha = 0.08f)
                                    UiTheme.GTA_VI -> Color(0xE0211339)
                                    UiTheme.CHRISTMAS_PINE -> Color(0xDC0B1F17)
                                    UiTheme.GALAXY -> Color(0xDA050E26)
                                }
                            )
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    when {
                                        isAeroNightPreview -> Color(0xFF7DD3FC).copy(alpha = 0.85f)
                                        isAeroPreview -> Color(0xFF073B66).copy(alpha = 0.65f)
                                        isGtaPreview -> Color(0xFFFF5E97).copy(alpha = 0.92f)
                                        isChristmasPreview -> Color(0xFFF4C452).copy(alpha = 0.88f)
                                        isGalaxyPreview -> Color(0xFF22D3EE).copy(alpha = 0.92f)
                                        else -> previewAccent.copy(alpha = 0.85f)
                                    }
                                )
                        )
                        Box(
                            modifier = Modifier
                                .size(4.5.dp)
                                .clip(if (theme == UiTheme.AMOLED_STEALTH) RoundedCornerShape(1.dp) else CircleShape)
                                .background(
                                    when (theme) {
                                        UiTheme.GTA_VI -> Color(0xFF22D3EE)
                                        UiTheme.CHRISTMAS_PINE -> Color(0xFFF4C452)
                                        UiTheme.GALAXY -> Color(0xFF22D3EE)
                                        UiTheme.FRUTIGER_AERO -> Color(0xFF38BDF8)
                                        else -> previewAccent
                                    }
                                )
                        )
                    }
                    HorizontalDivider(
                        thickness = 0.75.dp,
                        color = when {
                            isAeroNightPreview -> Color(0x667DD3FC)
                            isAeroPreview -> Color(0x550082C8)
                            isSlateLightPreview -> Color(0xFFCBD5E1)
                            isStudioSlatePreview -> Color(0xFF2B2D33)
                            isGtaPreview -> Color(0x8822D3EE)
                            isChristmasPreview -> Color(0x66F4C452)
                            isGalaxyPreview -> Color(0x7022D3EE)
                            else -> Color.White.copy(alpha = 0.10f)
                        }
                    )

                    // Architectural mini surface card + brand emblem
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 7.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val innerCardBg = when (theme) {
                            UiTheme.AMOLED_STEALTH -> Color(0xFF0A0D14)
                            UiTheme.STUDIO_SLATE -> if (isSlateLightPreview) Color(0xFFFFFFFF) else Color(0xFF1C1E22)
                            UiTheme.MATERIAL_YOU -> Color.White.copy(alpha = 0.08f)
                            UiTheme.FRUTIGER_AERO -> if (isAeroNightPreview) Color(0x8816325C) else Color.White.copy(alpha = 0.65f)
                            UiTheme.GTA_VI -> Color(0x9923133D)
                            UiTheme.CHRISTMAS_PINE -> Color(0x990D241C)
                            UiTheme.GALAXY -> Color(0x9907122D)
                        }
                        val innerCardBorder = when (theme) {
                            UiTheme.AMOLED_STEALTH -> previewAccent.copy(alpha = 0.45f)
                            UiTheme.STUDIO_SLATE -> if (isSlateLightPreview) Color(0xFFCBD5E1) else Color(0xFF33363E)
                            UiTheme.FRUTIGER_AERO -> if (isAeroNightPreview) Color(0x667DD3FC) else Color.White.copy(alpha = 0.85f)
                            UiTheme.MATERIAL_YOU -> previewAccent.copy(alpha = 0.25f)
                            UiTheme.GTA_VI -> Color(0x80FF5E97)
                            UiTheme.CHRISTMAS_PINE -> Color(0x80F4C452)
                            UiTheme.GALAXY -> Color(0x8022D3EE)
                        }
                        val innerShape = RoundedCornerShape(6.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(innerShape)
                                .background(innerCardBg)
                                .border(0.75.dp, innerCardBorder, innerShape)
                                .padding(horizontal = 6.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            ThemeBrandEmblem(
                                theme = theme,
                                accentOverride = previewAccent,
                                size = 24.dp,
                                isLightOverride = if (isStudioSlatePreview) isSlateLightPreview else null
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.9f)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(
                                            when {
                                                isAeroNightPreview -> Color(0xFFE0F2FE).copy(alpha = 0.90f)
                                                isAeroPreview -> Color(0xFF072B4A).copy(alpha = 0.78f)
                                                isSlateLightPreview -> Color(0xFF0B1220).copy(alpha = 0.85f)
                                                isStudioSlatePreview -> Color(0xFFF3F4F6).copy(alpha = 0.88f)
                                                isGtaPreview -> Color(0xFF22D3EE).copy(alpha = 0.92f)
                                                isChristmasPreview -> Color(0xFFD7F3EC).copy(alpha = 0.88f)
                                                isGalaxyPreview -> Color(0xFFE0E7FF).copy(alpha = 0.90f)
                                                else -> Color.White.copy(alpha = 0.80f)
                                            }
                                        )
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.55f)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(
                                            when {
                                                isAeroNightPreview -> Color(0xFF38BDF8)
                                                isAeroPreview -> Color(0xFF0284C7)
                                                isGtaPreview -> Color(0xFFFF5E97)
                                                isChristmasPreview -> Color(0xFFF4C452)
                                                isGalaxyPreview -> Color(0xFF22D3EE)
                                                else -> previewAccent
                                            }
                                        )
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = lang.t(theme.titleId, theme.titleEn),
                            fontFamily = fontPack.displayFont,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.palette.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Box(
                            modifier = Modifier
                                .clip(tokens.buttonShape)
                                .background(readableAccent.copy(alpha = if (tokens.isLightTheme) 0.12f else 0.16f))
                                .border(
                                    1.dp,
                                    readableAccent.copy(alpha = if (tokens.isLightTheme) 0.36f else 0.34f),
                                    tokens.buttonShape
                                )
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = fontPack.osBadgeLabel,
                                fontFamily = fontPack.monoFont,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = readableAccent,
                                maxLines = 1
                            )
                        }
                    }
                    Text(
                        text = fontPack.fontDisplayName,
                        fontFamily = fontPack.monoFont,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = readableAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = lang.t(theme.subtitleId, theme.subtitleEn),
                        fontSize = 11.5.sp,
                        lineHeight = 15.sp,
                        color = tokens.palette.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                ThemeStudioSelectionBadge(
                    selected = selected,
                    accent = readableAccent,
                    contentDescription = if (selected) lang.t("Dipilih", "Selected") else null,
                    themeOverride = theme
                )
            }

            if (isStudioSlatePreview && onSelectStudioSlateDarkMode != null) {
                val darkSelected = studioSlateDarkMode
                val lightSelected = !studioSlateDarkMode
                val splitShape = tokens.buttonShape
                val darkHalfBorder by animateColorAsState(
                    targetValue = if (darkSelected && selected) Color(0xFFF3F4F6)
                    else if (darkSelected) readableAccent
                    else Color(0xFF30333A),
                    animationSpec = tween(if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                    label = "studioSlateDarkSplitBorder"
                )
                val lightHalfBorder by animateColorAsState(
                    targetValue = if (lightSelected && selected) Color(0xFF0D1117)
                    else if (lightSelected) readableAccent
                    else Color(0xFFD1D5DB),
                    animationSpec = tween(if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                    label = "studioSlateLightSplitBorder"
                )
                val darkInteraction = remember { MutableInteractionSource() }
                val lightInteraction = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("theme_card_studio_slate_split_toggle"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .tactilePress(
                                pressedScale = 0.965f,
                                disabledByPerf = noAnim,
                                cornerRadius = tokens.buttonRadius,
                                highlightColor = readableAccent
                            )
                            .clip(splitShape)
                            .background(Color(0xFF18191C))
                            .border(
                                width = if (darkSelected) 1.75.dp else 1.dp,
                                color = darkHalfBorder,
                                shape = splitShape
                            )
                            .clickable(
                                interactionSource = darkInteraction,
                                indication = null,
                                role = Role.RadioButton,
                                onClick = {
                                    haptics?.toggle()
                                    onSelectStudioSlateDarkMode(true)
                                }
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("theme_card_studio_slate_dark"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF101113))
                                .border(1.dp, Color(0xFF9AA0A6), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = lang.t("Gelap", "Dark"),
                            fontFamily = fontPack.displayFont,
                            fontSize = 12.5.sp,
                            fontWeight = if (darkSelected) FontWeight.Bold else FontWeight.SemiBold,
                            color = Color(0xFFF3F4F6),
                            maxLines = 1
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .tactilePress(
                                pressedScale = 0.965f,
                                disabledByPerf = noAnim,
                                cornerRadius = tokens.buttonRadius,
                                highlightColor = readableAccent
                            )
                            .clip(splitShape)
                            .background(Color(0xFFFFFFFF))
                            .border(
                                width = if (lightSelected) 1.75.dp else 1.dp,
                                color = lightHalfBorder,
                                shape = splitShape
                            )
                            .clickable(
                                interactionSource = lightInteraction,
                                indication = null,
                                role = Role.RadioButton,
                                onClick = {
                                    haptics?.toggle()
                                    onSelectStudioSlateDarkMode(false)
                                }
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("theme_card_studio_slate_light"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF3F4F6))
                                .border(1.dp, Color(0xFF0D1117), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = lang.t("Terang", "Light"),
                            fontFamily = fontPack.displayFont,
                            fontSize = 12.5.sp,
                            fontWeight = if (lightSelected) FontWeight.Bold else FontWeight.SemiBold,
                            color = Color(0xFF0D1117),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
