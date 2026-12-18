package com.fathan.ironpulse.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.model.AnalyticsPeriod
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.MuscleAnalyticsSummary
import com.fathan.ironpulse.model.MuscleGroup
import com.fathan.ironpulse.model.MuscleGroupStats
import com.fathan.ironpulse.model.MuscleRegion
import com.fathan.ironpulse.model.WorkoutAnalyticsEvaluator
import com.fathan.ironpulse.model.WorkoutLog
import com.fathan.ironpulse.ui.components.AnimatedMetricText
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.MuscleHeatmapDualDiagram
import com.fathan.ironpulse.ui.components.ThemedIcon
import com.fathan.ironpulse.ui.components.staggeredCardEntrance
import com.fathan.ironpulse.ui.components.tactilePress
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.theme.ironTonalControl
import kotlin.math.roundToInt

@Composable
fun MuscleAnalyticsContent(
    mergedLogs: List<WorkoutLog>,
    todayDateKey: String,
    period: AnalyticsPeriod,
    lang: AppLanguage,
    tabActive: Boolean,
    noAnim: Boolean
) {
    val summary = remember(mergedLogs, period, todayDateKey) {
        WorkoutAnalyticsEvaluator.computeMuscleAnalytics(mergedLogs, period, todayDateKey)
    }
    MuscleAnalyticsBundle(
        summary = summary,
        period = period,
        lang = lang,
        tabActive = tabActive,
        noAnim = noAnim
    )
}

@Composable
private fun MuscleAnalyticsBundle(
    summary: MuscleAnalyticsSummary,
    period: AnalyticsPeriod,
    lang: AppLanguage,
    tabActive: Boolean,
    noAnim: Boolean
) {
    val tokens = LocalIronPulseTokens.current
    var selectedGroup by remember { mutableStateOf<MuscleGroup?>(null) }
    var breakdownExpanded by rememberSaveable { mutableStateOf(false) }
    val highlightedRegions = remember(selectedGroup) {
        selectedGroup?.let { regionsForMuscleGroup(it) } ?: emptySet()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        val isWideMuscle = maxWidth >= 720.dp
        if (isWideMuscle) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                MuscleHeatmapCardContent(
                    summary = summary,
                    period = period,
                    selectedGroup = selectedGroup,
                    onSelectGroup = { selectedGroup = it },
                    highlightedRegions = highlightedRegions,
                    lang = lang,
                    tabActive = tabActive,
                    noAnim = noAnim,
                    modifier = Modifier.weight(1f)
                )
                MuscleBalanceCardContent(
                    summary = summary,
                    selectedGroup = selectedGroup,
                    onSelectGroup = { selectedGroup = it },
                    breakdownExpanded = breakdownExpanded,
                    onToggleBreakdown = { breakdownExpanded = !breakdownExpanded },
                    lang = lang,
                    tabActive = tabActive,
                    noAnim = noAnim,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MuscleHeatmapCardContent(
                    summary = summary,
                    period = period,
                    selectedGroup = selectedGroup,
                    onSelectGroup = { selectedGroup = it },
                    highlightedRegions = highlightedRegions,
                    lang = lang,
                    tabActive = tabActive,
                    noAnim = noAnim,
                    modifier = Modifier.fillMaxWidth()
                )
                MuscleBalanceCardContent(
                    summary = summary,
                    selectedGroup = selectedGroup,
                    onSelectGroup = { selectedGroup = it },
                    breakdownExpanded = breakdownExpanded,
                    onToggleBreakdown = { breakdownExpanded = !breakdownExpanded },
                    lang = lang,
                    tabActive = tabActive,
                    noAnim = noAnim,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun MuscleHeatmapCardContent(
    summary: MuscleAnalyticsSummary,
    period: AnalyticsPeriod,
    selectedGroup: MuscleGroup?,
    onSelectGroup: (MuscleGroup?) -> Unit,
    highlightedRegions: Set<MuscleRegion>,
    lang: AppLanguage,
    tabActive: Boolean,
    noAnim: Boolean,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    // 1. Compact Anatomical Heatmap Card with single-row horizontal chip strip
    Column(
        modifier = modifier
            .fillMaxWidth()
            .staggeredCardEntrance(2, active = tabActive, disabledByPerf = noAnim)
            .ironGlassSurface(tokens)
            .padding(vertical = 18.dp)
            .testTag("muscle_heatmap_card"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = lang.t("Peta Panas Otot", "Muscle Heatmap"),
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.palette.onSurface
                )
                Text(
                    text = "${summary.totalCompletedSets} ${lang.t("set selesai", "sets")} · ${period.label(lang)}",
                    fontFamily = tokens.fontPack.bodyFont,
                    fontSize = 11.5.sp,
                    color = tokens.mutedTextColor
                )
            }
            AnimatedMetricText(
                text = formatVolumeKg(summary.totalVolumeKg),
                fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = tokens.accentTextColor
            )
        }

        Box(modifier = Modifier.padding(horizontal = 18.dp)) {
            MuscleHeatmapDualDiagram(
                regionHeat = summary.regionHeat,
                highlightedRegions = highlightedRegions,
                lang = lang
            )
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(MuscleGroup.entries, key = { it.name }) { group ->
                val isSel = selectedGroup == group
                val stat = summary.groupStats[group]
                val sets = stat?.completedSets ?: 0
                val chipBg by animateColorAsState(
                    targetValue = if (isSel) tokens.accentColor else tokens.wellBg,
                    animationSpec = tween(if (noAnim) 0 else 180),
                    label = "muscleFilterBg"
                )
                val chipFg by animateColorAsState(
                    targetValue = if (isSel) tokens.onAccentColor else tokens.palette.onSurface,
                    animationSpec = tween(if (noAnim) 0 else 180),
                    label = "muscleFilterFg"
                )
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .tactilePress(disabledByPerf = noAnim)
                        .clip(tokens.buttonShape)
                        .background(chipBg)
                        .border(
                            1.dp,
                            if (isSel) tokens.accentColor else tokens.dividerColor,
                            tokens.buttonShape
                        )
                        .clickable(role = Role.Tab) {
                            onSelectGroup(if (isSel) null else group)
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("muscle_filter_chip_${group.name}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${group.label(lang)} ($sets)",
                        fontSize = 11.5.sp,
                        fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = chipFg,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun MuscleBalanceCardContent(
    summary: MuscleAnalyticsSummary,
    selectedGroup: MuscleGroup?,
    onSelectGroup: (MuscleGroup?) -> Unit,
    breakdownExpanded: Boolean,
    onToggleBreakdown: () -> Unit,
    lang: AppLanguage,
    tabActive: Boolean,
    noAnim: Boolean,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    // 2. Unified Balance Summary + Expandable Muscle Breakdown Card
    Column(
        modifier = modifier
            .fillMaxWidth()
            .staggeredCardEntrance(3, active = tabActive, disabledByPerf = noAnim)
            .ironGlassSurface(tokens)
            .animateContentSize(animationSpec = tween(if (noAnim) 0 else 200))
            .padding(18.dp)
            .testTag("muscle_balance_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = lang.t("Keseimbangan Otot", "Muscle Balance"),
                fontFamily = tokens.fontPack.displayFont,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = tokens.palette.onSurface
            )
            StatsDetailTogglePill(
                label = if (breakdownExpanded) lang.t("Tutup Rincian", "Hide Details") else lang.t("Detail Otot", "Details"),
                expanded = breakdownExpanded,
                noAnim = noAnim,
                onClick = onToggleBreakdown,
                modifier = Modifier.testTag("muscle_detail_toggle_button")
            )
        }

        if (summary.totalCompletedSets == 0) {
            EmptyAnalyticsNote(
                text = lang.t(
                    "Belum ada set selesai pada periode ini.",
                    "No completed sets recorded in this period yet."
                )
            )
        } else {
            BalanceSplitBar(
                leftLabel = lang.t("Push", "Push"),
                leftValue = summary.pushSets,
                rightLabel = lang.t("Pull", "Pull"),
                rightValue = summary.pullSets,
                leftColor = tokens.accentColor,
                rightColor = tokens.infoColor,
                noAnim = noAnim
            )

            BalanceSplitBar(
                leftLabel = lang.t("Atas", "Upper"),
                leftValue = summary.upperSets,
                rightLabel = lang.t("Bawah", "Lower"),
                rightValue = summary.lowerSets,
                leftColor = tokens.successColor,
                rightColor = tokens.warningColor,
                noAnim = noAnim
            )

            val undertrained = summary.undertrainedMuscle
            val dominant = summary.dominantMuscle
            if (undertrained != null) {
                val underSets = summary.groupStats[undertrained]?.completedSets ?: 0
                val warnShape = tokens.buttonShape
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(warnShape)
                        .background(tokens.warningColor.copy(alpha = 0.12f))
                        .border(1.dp, tokens.warningColor.copy(alpha = 0.35f), warnShape)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ThemedIcon(
                        icon = IronPulseIcon.WARNING,
                        contentDescription = null,
                        tint = tokens.warningColor,
                        size = 16.dp
                    )
                    Text(
                        text = if (dominant != null) {
                            lang.t(
                                "${undertrained.label(lang)} baru $underSets set dibanding ${dominant.label(lang)}.",
                                "${undertrained.label(lang)} has $underSets sets vs dominant ${dominant.label(lang)}."
                            )
                        } else {
                            lang.t(
                                "Fokus tambah variasi ${undertrained.label(lang)}.",
                                "Consider adding more ${undertrained.label(lang)} sets."
                            )
                        },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = tokens.palette.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = breakdownExpanded,
            enter = if (noAnim) EnterTransition.None else expandVertically(tween(220)) + fadeIn(tween(180)),
            exit = if (noAnim) ExitTransition.None else shrinkVertically(tween(170)) + fadeOut(tween(140))
        ) {
            val orderedStats = remember(summary, selectedGroup) {
                val all = summary.groupStats.values.sortedByDescending { it.completedSets }
                val sel = selectedGroup
                if (sel == null) all else listOfNotNull(summary.groupStats[sel]) + all.filter { it.muscleGroup != sel }
            }

            val breakdownShape = tokens.cardShape
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .clip(breakdownShape)
                    .background(tokens.wellBg)
                    .border(1.dp, tokens.dividerColor, breakdownShape)
                    .testTag("muscle_breakdown_card")
            ) {
                orderedStats.forEachIndexed { idx, stat ->
                    if (idx > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            color = tokens.dividerColor
                        )
                    }
                    MuscleGroupBreakdownRow(
                        stat = stat,
                        highlighted = selectedGroup == stat.muscleGroup,
                        onClick = {
                            onSelectGroup(if (selectedGroup == stat.muscleGroup) null else stat.muscleGroup)
                        },
                        noAnim = noAnim,
                        lang = lang
                    )
                }
            }
        }
    }
}

@Composable
private fun BalanceSplitBar(
    leftLabel: String,
    leftValue: Int,
    rightLabel: String,
    rightValue: Int,
    leftColor: Color,
    rightColor: Color,
    noAnim: Boolean
) {
    val tokens = LocalIronPulseTokens.current
    val total = (leftValue + rightValue).coerceAtLeast(1)
    val leftFractionTarget = (leftValue.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    val animatedLeftFraction by animateFloatAsState(
        targetValue = leftFractionTarget,
        animationSpec = tween(if (noAnim) 0 else 320, easing = FastOutSlowInEasing),
        label = "balanceSplitRatio"
    )
    val leftPct = (leftFractionTarget * 100f).roundToInt()
    val rightPct = 100 - leftPct

    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$leftLabel · $leftValue ($leftPct%)",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = leftColor
            )
            Text(
                text = "$rightLabel · $rightValue ($rightPct%)",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = rightColor
            )
        }

        val splitBarShape = tokens.adaptiveShape(4.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(splitBarShape)
                .background(tokens.wellBg)
                .border(1.dp, tokens.dividerColor, splitBarShape)
        ) {
            if (leftValue == 0 && rightValue == 0) {
                Spacer(modifier = Modifier.weight(1f))
            } else {
                if (animatedLeftFraction > 0.01f) {
                    Box(
                        modifier = Modifier
                            .weight(animatedLeftFraction.coerceAtLeast(0.04f))
                            .fillMaxHeight()
                            .background(leftColor)
                    )
                }
                val rightFraction = (1f - animatedLeftFraction)
                if (rightFraction > 0.01f) {
                    Box(
                        modifier = Modifier
                            .weight(rightFraction.coerceAtLeast(0.04f))
                            .fillMaxHeight()
                            .background(rightColor)
                    )
                }
            }
        }
    }
}

@Composable
private fun MuscleGroupBreakdownRow(
    stat: MuscleGroupStats,
    highlighted: Boolean,
    onClick: () -> Unit,
    noAnim: Boolean,
    lang: AppLanguage
) {
    val tokens = LocalIronPulseTokens.current
    val sharePct = (stat.sharePercent * 10f).roundToInt() / 10f
    val rowBg by animateColorAsState(
        targetValue = if (highlighted) tokens.accentColor.copy(alpha = 0.12f) else Color.Transparent,
        animationSpec = tween(if (noAnim) 0 else 180),
        label = "muscleRowBg"
    )
    val animatedHeat by animateFloatAsState(
        targetValue = if (stat.heatIntensity > 0f) stat.heatIntensity.coerceIn(0.06f, 1f) else 0f,
        animationSpec = tween(if (noAnim) 0 else 320, easing = FastOutSlowInEasing),
        label = "muscleRowHeat"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .background(rowBg)
            .clickable(role = Role.Button) { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(tokens.adaptiveCircleOrBoxShape())
                        .background(
                            when {
                                stat.heatIntensity >= 0.72f -> tokens.warningColor
                                stat.heatIntensity >= 0.35f -> tokens.accentColor
                                stat.completedSets > 0 -> tokens.infoColor
                                else -> tokens.mutedTextColor.copy(alpha = 0.4f)
                            }
                        )
                )
                Text(
                    text = stat.muscleGroup.label(lang),
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurface
                )
            }
            Text(
                text = "${stat.completedSets} set · $sharePct%",
                fontFamily = tokens.fontPack.monoFont,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (stat.completedSets > 0) tokens.accentTextColor else tokens.mutedTextColor
            )
        }

        val heatBarShape = tokens.adaptiveShape(3.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(heatBarShape)
                .background(tokens.subtleChipBg)
        ) {
            if (animatedHeat > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedHeat)
                        .fillMaxHeight()
                        .clip(heatBarShape)
                        .background(tokens.accentColor)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (stat.topExercises.isNotEmpty()) {
                    stat.topExercises.joinToString(" · ")
                } else {
                    lang.t("Belum ada latihan tercatat", "No exercises logged yet")
                },
                fontSize = 11.sp,
                color = tokens.palette.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (stat.volumeKg > 0.0) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formatVolumeKg(stat.volumeKg),
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.infoColor
                )
            }
        }
    }
}

private fun regionsForMuscleGroup(group: MuscleGroup): Set<MuscleRegion> = when (group) {
    MuscleGroup.DADA -> setOf(MuscleRegion.UPPER_CHEST, MuscleRegion.MID_CHEST)
    MuscleGroup.PUNGGUNG -> setOf(
        MuscleRegion.TRAPS,
        MuscleRegion.LATS,
        MuscleRegion.MID_BACK,
        MuscleRegion.LOWER_BACK
    )
    MuscleGroup.BAHU -> setOf(
        MuscleRegion.FRONT_DELTS,
        MuscleRegion.SIDE_DELTS,
        MuscleRegion.REAR_DELTS
    )
    MuscleGroup.KAKI -> setOf(
        MuscleRegion.QUADS,
        MuscleRegion.ADDUCTORS,
        MuscleRegion.TIBIALIS,
        MuscleRegion.GLUTES,
        MuscleRegion.HAMSTRINGS,
        MuscleRegion.CALVES
    )
    MuscleGroup.LENGAN -> setOf(
        MuscleRegion.BICEPS,
        MuscleRegion.TRICEPS,
        MuscleRegion.FOREARMS
    )
    MuscleGroup.CORE -> setOf(MuscleRegion.ABS, MuscleRegion.OBLIQUES, MuscleRegion.LOWER_BACK)
    MuscleGroup.KARDIO -> setOf(
        MuscleRegion.QUADS,
        MuscleRegion.HAMSTRINGS,
        MuscleRegion.CALVES,
        MuscleRegion.GLUTES,
        MuscleRegion.ABS
    )
}
