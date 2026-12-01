package com.fathan.ironpulse.ui.screens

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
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
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.MuscleHeatmapDualDiagram
import com.fathan.ironpulse.ui.components.ThemedIcon
import com.fathan.ironpulse.ui.components.staggeredCardEntrance
import com.fathan.ironpulse.ui.components.tactilePress
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.theme.ironTonalControl
import kotlin.math.roundToInt

fun LazyListScope.historyMuscleAnalyticsItems(
    mergedLogs: List<WorkoutLog>,
    todayDateKey: String,
    period: AnalyticsPeriod,
    onSelectPeriod: (AnalyticsPeriod) -> Unit,
    lang: AppLanguage,
    tabActive: Boolean,
    noAnim: Boolean
) {
    item(key = "muscle_period_filter", contentType = "analytics_period") {
        AnalyticsPeriodRow(
            selectedPeriod = period,
            onSelectPeriod = onSelectPeriod,
            lang = lang,
            modifier = Modifier.staggeredCardEntrance(1, active = tabActive, disabledByPerf = noAnim)
        )
    }

    item(key = "muscle_analytics_body", contentType = "muscle_analytics") {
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
}

@OptIn(ExperimentalLayoutApi::class)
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
    val highlightedRegions = remember(selectedGroup) {
        selectedGroup?.let { regionsForMuscleGroup(it) } ?: emptySet()
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Anatomical Heatmap Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .staggeredCardEntrance(2, active = tabActive, disabledByPerf = noAnim)
                .ironGlassSurface(tokens)
                .padding(18.dp)
                .testTag("muscle_heatmap_card"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = lang.t("ANALITIK OTOT", "MUSCLE ANALYTICS"),
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.9.sp,
                        color = tokens.accentTextColor
                    )
                    Text(
                        text = lang.t("Peta Panas Aktivitas Otot", "Muscle Activity Heatmap"),
                        fontFamily = tokens.fontPack.displayFont,
                        fontSize = 17.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.palette.onSurface
                    )
                    Text(
                        text = "${summary.totalCompletedSets} ${lang.t("set selesai", "completed sets")} · ${period.label(lang)}",
                        fontFamily = tokens.fontPack.bodyFont,
                        fontSize = 12.sp,
                        color = tokens.palette.onSurfaceVariant
                    )
                }
                Text(
                    text = formatVolumeKg(summary.totalVolumeKg),
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.accentTextColor
                )
            }

            MuscleHeatmapDualDiagram(
                regionHeat = summary.regionHeat,
                highlightedRegions = highlightedRegions,
                lang = lang
            )

            Text(
                text = lang.t(
                    "Ketuk kelompok otot untuk menyorot area & rinciannya:",
                    "Tap a muscle group to highlight regions & inspect:"
                ),
                fontSize = 11.5.sp,
                color = tokens.palette.onSurfaceVariant
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MuscleGroup.entries.forEach { group ->
                    val isSel = selectedGroup == group
                    val stat = summary.groupStats[group]
                    val sets = stat?.completedSets ?: 0
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .tactilePress(disabledByPerf = noAnim)
                            .ironTonalControl(
                                tokens = tokens,
                                shape = tokens.buttonShape,
                                baseColor = if (isSel) tokens.accentColor else tokens.wellBg,
                                isAccent = isSel
                            )
                            .clip(tokens.buttonShape)
                            .clickable(role = Role.Tab) {
                                selectedGroup = if (isSel) null else group
                            }
                            .padding(horizontal = 11.dp, vertical = 10.dp)
                            .testTag("muscle_filter_chip_${group.name}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${group.label(lang)} ($sets)",
                            fontSize = 11.5.sp,
                            fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (isSel) tokens.onAccentColor else tokens.palette.onSurface
                        )
                    }
                }
            }
        }

        // 2. Balance Ratios & Undertrained Alert Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .staggeredCardEntrance(3, active = tabActive, disabledByPerf = noAnim)
                .ironGlassSurface(tokens)
                .padding(18.dp)
                .testTag("muscle_balance_card"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = lang.t("RASIO LATIHAN", "TRAINING RATIO"),
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.9.sp,
                    color = tokens.infoColor
                )
                Text(
                    text = lang.t("Keseimbangan Otot & Fokus", "Training Balance & Focus"),
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.palette.onSurface
                )
            }

            if (summary.totalCompletedSets == 0) {
                EmptyAnalyticsNote(
                    text = lang.t(
                        "Belum ada set selesai pada periode ini untuk analisis keseimbangan otot.",
                        "No completed sets in this period yet to analyze muscle balance."
                    )
                )
            } else {
                BalanceSplitBar(
                    leftLabel = lang.t("Push (Dorong)", "Push"),
                    leftValue = summary.pushSets,
                    rightLabel = lang.t("Pull (Tarik)", "Pull"),
                    rightValue = summary.pullSets,
                    leftColor = tokens.accentColor,
                    rightColor = tokens.infoColor,
                    lang = lang
                )

                BalanceSplitBar(
                    leftLabel = lang.t("Tubuh Atas", "Upper Body"),
                    leftValue = summary.upperSets,
                    rightLabel = lang.t("Tubuh Bawah", "Lower Body"),
                    rightValue = summary.lowerSets,
                    leftColor = tokens.successColor,
                    rightColor = tokens.warningColor,
                    lang = lang
                )

                val undertrained = summary.undertrainedMuscle
                val dominant = summary.dominantMuscle
                if (undertrained != null) {
                    val underSets = summary.groupStats[undertrained]?.completedSets ?: 0
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .ironTonalControl(
                                tokens = tokens,
                                shape = RoundedCornerShape(14.dp),
                                baseColor = tokens.warningColor.copy(alpha = 0.14f),
                                isAccent = false
                            )
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ThemedIcon(
                            icon = IronPulseIcon.WARNING,
                            contentDescription = null,
                            tint = tokens.warningColor,
                            size = 18.dp
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = lang.t(
                                    "Otot Perlu Perhatian: ${undertrained.label(lang)}",
                                    "Undertrained Focus: ${undertrained.label(lang)}"
                                ),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = tokens.palette.onSurface
                            )
                            Text(
                                text = if (dominant != null) {
                                    lang.t(
                                        "Baru $underSets set dibanding ${dominant.label(lang)} sebagai otot paling dominan.",
                                        "Only $underSets sets compared to dominant ${dominant.label(lang)}."
                                    )
                                } else {
                                    lang.t("Tambahkan variasi latihan untuk menyeimbangkan proporsi.", "Add targeted exercises to keep balance healthy.")
                                },
                                fontSize = 11.5.sp,
                                color = tokens.palette.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 3. Detailed Breakdown per Muscle Group
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .staggeredCardEntrance(4, active = tabActive, disabledByPerf = noAnim)
                .ironGlassSurface(tokens)
                .padding(18.dp)
                .testTag("muscle_breakdown_card"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = lang.t("Rincian per Kelompok Otot", "Muscle Group Breakdown"),
                fontFamily = tokens.fontPack.displayFont,
                fontSize = 17.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = tokens.palette.onSurface
            )

            val orderedStats = remember(summary, selectedGroup) {
                val all = summary.groupStats.values.sortedByDescending { it.completedSets }
                val sel = selectedGroup
                if (sel == null) all else listOfNotNull(summary.groupStats[sel]) + all.filter { it.muscleGroup != sel }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(tokens.wellBg)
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
                            selectedGroup = if (selectedGroup == stat.muscleGroup) null else stat.muscleGroup
                        },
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
    lang: AppLanguage
) {
    val tokens = LocalIronPulseTokens.current
    val total = (leftValue + rightValue).coerceAtLeast(1)
    val leftFraction = (leftValue.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    val leftPct = (leftFraction * 100f).roundToInt()
    val rightPct = 100 - leftPct

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$leftLabel · $leftValue set ($leftPct%)",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = leftColor
            )
            Text(
                text = "$rightLabel · $rightValue set ($rightPct%)",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = rightColor
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(tokens.wellBg)
        ) {
            if (leftValue == 0 && rightValue == 0) {
                Spacer(modifier = Modifier.weight(1f))
            } else {
                if (leftFraction > 0.01f) {
                    Box(
                        modifier = Modifier
                            .weight(leftFraction.coerceAtLeast(0.04f))
                            .fillMaxHeight()
                            .background(leftColor)
                    )
                }
                val rightFraction = (1f - leftFraction)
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
    lang: AppLanguage
) {
    val tokens = LocalIronPulseTokens.current
    val sharePct = (stat.sharePercent * 10f).roundToInt() / 10f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (highlighted) {
                    Modifier.background(tokens.accentColor.copy(alpha = 0.12f))
                } else {
                    Modifier
                }
            )
            .clickable(role = Role.Button) { onClick() }
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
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
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.palette.onSurface
                )
            }
            Text(
                text = "${stat.completedSets} set · $sharePct%",
                fontFamily = tokens.fontPack.monoFont,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (stat.completedSets > 0) tokens.accentTextColor else tokens.mutedTextColor
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(tokens.wellBg)
        ) {
            if (stat.heatIntensity > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(stat.heatIntensity.coerceIn(0.06f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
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
