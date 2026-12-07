package com.fathan.ironpulse.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.LoadSuggestionAction
import com.fathan.ironpulse.model.PulseCoachReport
import com.fathan.ironpulse.model.PulseLoadSuggestion
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import kotlin.math.abs

@Composable
fun PulseLoadSuggestionPill(
    suggestion: PulseLoadSuggestion,
    currentWeightKg: Double,
    currentReps: Int,
    onApply: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val isDeload = suggestion.action == LoadSuggestionAction.DELOAD
    val tint = if (isDeload) tokens.warningColor else tokens.accentColor
    val alreadyApplied = abs(currentWeightKg - suggestion.suggestedWeightKg) < 0.05 &&
        currentReps == suggestion.suggestedReps

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(tint.copy(alpha = 0.11f))
            .border(1.dp, tint.copy(alpha = 0.34f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("hud_coach_suggestion_pill"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            ThemedIcon(
                icon = IronPulseIcon.SPARKLE,
                contentDescription = null,
                tint = tint,
                size = 17.dp
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "${lang.t("SARAN PULSE", "PULSE ADVICE")} · ${suggestion.headline(lang)}",
                fontFamily = tokens.fontPack.monoFont,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = suggestion.reason(lang),
                fontSize = 11.5.sp,
                lineHeight = 15.5.sp,
                color = tokens.palette.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        IronPulseTonalSurface(
            onClick = onApply,
            enabled = !alreadyApplied,
            shape = RoundedCornerShape(11.dp),
            baseColor = if (alreadyApplied) tokens.successColor.copy(alpha = 0.18f) else tint,
            isAccent = !alreadyApplied,
            border = null,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .tactilePress(enabled = !alreadyApplied, disabledByPerf = noAnim)
                .testTag("hud_coach_apply_btn")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (alreadyApplied) {
                    ThemedIcon(
                        icon = IronPulseIcon.CHECK,
                        contentDescription = null,
                        tint = tokens.successColor,
                        size = 15.dp
                    )
                }
                Text(
                    text = if (alreadyApplied) lang.t("Dipakai", "Applied") else lang.t("Pakai", "Apply"),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (alreadyApplied) tokens.successColor else tokens.onAccentColor
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PulseCoachCard(
    report: PulseCoachReport,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations
    val noGlow = tokens.performance.noAmbientGlow

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(
                tokens = tokens,
                elevated = true,
                ambientGlowColor = if (noGlow) null else tokens.accentColor
            )
            .animateContentSize(animationSpec = tween(if (noAnim) 0 else 200))
            .padding(18.dp)
            .testTag("pulse_coach_card"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(tokens.accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(
                    icon = IronPulseIcon.SPARKLE,
                    contentDescription = null,
                    tint = tokens.accentTextColor,
                    size = 20.dp
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = lang.t("Pelatih AI Pulse", "Pulse AI Coach"),
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.palette.onSurface
                )
                Text(
                    text = lang.t("Analisis progres ringan on-device", "Fast on-device training coach"),
                    fontSize = 11.5.sp,
                    color = tokens.mutedTextColor
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(tokens.accentColor.copy(alpha = 0.16f))
                    .border(1.dp, tokens.accentColor.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
                    .testTag("pulse_coach_momentum_badge")
            ) {
                Text(
                    text = "${report.momentumScore}/100 · ${report.momentumLabel(lang)}",
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.accentTextColor
                )
            }
        }

        // Primary Headline + Insight
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(tokens.wellBg)
                .border(1.dp, tokens.subtleBorderColor.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = report.primaryHeadline(lang),
                fontFamily = tokens.fontPack.displayFont,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = tokens.palette.onSurface
            )
            Text(
                text = report.primaryDetail(lang),
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = tokens.palette.onSurfaceVariant
            )
        }

        // Compact 3-stat strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(tokens.wellBg)
                .border(1.dp, tokens.subtleBorderColor.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                .padding(vertical = 10.dp, horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CoachMiniMetric(
                label = lang.t("Sesi 30H", "30D Sessions"),
                value = "${report.sessionsLast30Days}",
                accent = tokens.infoColor,
                modifier = Modifier.weight(1f)
            )
            Box(modifier = Modifier.width(1.dp).height(26.dp).background(tokens.dividerColor))
            CoachMiniMetric(
                label = "Push / Pull",
                value = report.pushPullRatio?.let { "${it}x" } ?: "-",
                accent = tokens.accentTextColor,
                modifier = Modifier.weight(1f)
            )
            Box(modifier = Modifier.width(1.dp).height(26.dp).background(tokens.dividerColor))
            CoachMiniMetric(
                label = lang.t("1RM : BB", "1RM : BW"),
                value = report.strengthToBodyweightRatio?.let { "${GymModelHelpers.formatWeight(it)}x" } ?: "-",
                accent = tokens.successColor,
                modifier = Modifier.weight(1f)
            )
        }

        // Plateau badges if detected
        if (report.plateauLifts.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                report.plateauLifts.forEach { lift ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(tokens.warningColor.copy(alpha = 0.14f))
                            .border(1.dp, tokens.warningColor.copy(alpha = 0.38f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        ThemedIcon(
                            icon = IronPulseIcon.WARNING,
                            contentDescription = null,
                            tint = tokens.warningColor,
                            size = 13.dp
                        )
                        Text(
                            text = "${lang.t("Datar", "Plateau")}: $lift",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.warningColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CoachMiniMetric(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            fontFamily = tokens.fontPack.monoFont,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accent,
            maxLines = 1
        )
        Text(
            text = label,
            fontSize = 10.5.sp,
            color = tokens.mutedTextColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
