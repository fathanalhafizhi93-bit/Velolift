package com.fathan.ironpulse.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.LoadSuggestionAction
import com.fathan.ironpulse.model.PulseCoachAnswer
import com.fathan.ironpulse.model.PulseCoachQuickPrompt
import com.fathan.ironpulse.model.PulseCoachReport
import com.fathan.ironpulse.model.PulseLoadSuggestion
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.theme.ironTonalControl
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
    onAskPrompt: (PulseCoachQuickPrompt) -> PulseCoachAnswer,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations
    val noGlow = tokens.performance.noAmbientGlow
    var activeAnswer by remember { mutableStateOf<PulseCoachAnswer?>(null) }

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
        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                .clip(RoundedCornerShape(12.dp))
                .background(tokens.wellBg.copy(alpha = 0.8f))
                .padding(vertical = 10.dp, horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CoachMiniMetric(
                label = lang.t("Sesi 30H", "30D Sessions"),
                value = "${report.sessionsLast30Days}",
                accent = tokens.infoColor,
                modifier = Modifier.weight(1f)
            )
            Box(modifier = Modifier.width(1.dp).height(24.dp).background(tokens.dividerColor))
            CoachMiniMetric(
                label = "Push / Pull",
                value = report.pushPullRatio?.let { "${it}x" } ?: "-",
                accent = tokens.accentTextColor,
                modifier = Modifier.weight(1f)
            )
            Box(modifier = Modifier.width(1.dp).height(24.dp).background(tokens.dividerColor))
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
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                report.plateauLifts.forEach { lift ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(tokens.warningColor.copy(alpha = 0.14f))
                            .border(1.dp, tokens.warningColor.copy(alpha = 0.38f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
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

        // Interactive Quick Prompts
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = lang.t("Tanya Cepat Pulse", "Quick Ask Pulse"),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PulseCoachQuickPrompt.entries.forEach { prompt ->
                    val isSelected = activeAnswer?.prompt == prompt
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .tactilePress(disabledByPerf = noAnim)
                            .ironTonalControl(
                                tokens = tokens,
                                shape = RoundedCornerShape(12.dp),
                                baseColor = if (isSelected) tokens.accentColor else tokens.controlBg,
                                isAccent = isSelected
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) tokens.accentColor.copy(alpha = 0.5f) else tokens.subtleBorderColor.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button) {
                                activeAnswer = if (isSelected) null else onAskPrompt(prompt)
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("coach_prompt_${prompt.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = prompt.label(lang),
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (isSelected) tokens.onAccentColor else tokens.palette.onSurface
                        )
                    }
                }
            }
        }

        // Answer Panel
        AnimatedVisibility(
            visible = activeAnswer != null,
            enter = if (noAnim) EnterTransition.None else expandVertically(tween(200)) + fadeIn(tween(180)),
            exit = if (noAnim) ExitTransition.None else shrinkVertically(tween(160)) + fadeOut(tween(140))
        ) {
            activeAnswer?.let { answer ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(tokens.accentColor.copy(alpha = 0.10f))
                        .border(1.dp, tokens.accentColor.copy(alpha = 0.34f), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                        .testTag("coach_answer_panel"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = answer.headline,
                            fontFamily = tokens.fontPack.displayFont,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tokens.accentTextColor,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { activeAnswer = null },
                            modifier = Modifier.size(48.dp)
                        ) {
                            ThemedIcon(
                                icon = IronPulseIcon.CLOSE,
                                contentDescription = lang.t("Tutup jawaban", "Close answer"),
                                tint = tokens.mutedTextColor,
                                size = 16.dp
                            )
                        }
                    }

                    Text(
                        text = answer.summary,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = tokens.palette.onSurface
                    )

                    answer.bullets.forEach { bullet ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "•",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = tokens.accentTextColor
                            )
                            Text(
                                text = bullet,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = tokens.palette.onSurfaceVariant
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(tokens.wellBg)
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "${lang.t("Langkah Berikutnya", "Next Step")}: ${answer.actionTip}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 16.5.sp,
                            color = tokens.palette.onSurface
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
