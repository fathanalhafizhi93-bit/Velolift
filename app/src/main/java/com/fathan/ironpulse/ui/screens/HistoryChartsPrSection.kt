package com.fathan.ironpulse.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.model.AnalyticsPeriod
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.ExercisePersonalRecord
import com.fathan.ironpulse.model.ExerciseProgressOption
import com.fathan.ironpulse.model.ExerciseProgressPoint
import com.fathan.ironpulse.model.ExerciseTrackingMode
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.HistoryViewMode
import com.fathan.ironpulse.model.MuscleGroup
import com.fathan.ironpulse.model.VolumeTrendPoint
import com.fathan.ironpulse.model.VolumeTrendSummary
import com.fathan.ironpulse.model.WorkoutAnalyticsEvaluator
import com.fathan.ironpulse.model.WorkoutLog
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.ThemedIcon
import com.fathan.ironpulse.ui.components.staggeredCardEntrance
import com.fathan.ironpulse.ui.components.tactilePress
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.theme.ironTonalControl
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class StrengthChartMetric {
    EST_1RM,
    MAX_WEIGHT
}

@Composable
fun HistoryModeSwitcher(
    selectedMode: HistoryViewMode,
    onSelectMode: (HistoryViewMode) -> Unit,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations
    val containerShape = RoundedCornerShape(16.dp)
    val pillShape = RoundedCornerShape(12.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens)
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        HistoryViewMode.entries.forEach { mode ->
            val selected = mode == selectedMode
            val (tag, label, icon) = when (mode) {
                HistoryViewMode.CALENDAR -> Triple(
                    "history_mode_calendar",
                    lang.t("Kalender", "Calendar"),
                    IronPulseIcon.SCHEDULE
                )
                HistoryViewMode.CHARTS_AND_PR -> Triple(
                    "history_mode_charts_pr",
                    lang.t("Grafik & PR", "Charts & PR"),
                    IronPulseIcon.SPARKLE
                )
                HistoryViewMode.MUSCLE_ANALYTICS -> Triple(
                    "history_mode_muscle",
                    lang.t("Analitik Otot", "Muscle Stats"),
                    IronPulseIcon.EXERCISES
                )
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .tactilePress(disabledByPerf = noAnim)
                    .ironTonalControl(
                        tokens = tokens,
                        shape = pillShape,
                        baseColor = if (selected) tokens.accentColor.copy(alpha = 0.20f) else tokens.wellBg,
                        isAccent = selected
                    )
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) tokens.accentColor else tokens.subtleBorderColor,
                        shape = pillShape
                    )
                    .clip(pillShape)
                    .clickable(role = Role.Tab) { onSelectMode(mode) }
                    .padding(horizontal = 8.dp, vertical = 10.dp)
                    .testTag(tag),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                ThemedIcon(
                    icon = icon,
                    contentDescription = null,
                    tint = if (selected) tokens.accentTextColor else tokens.palette.onSurfaceVariant,
                    size = 15.dp
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = label,
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 11.5.sp,
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = if (selected) tokens.accentTextColor else tokens.palette.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun AnalyticsPeriodRow(
    selectedPeriod: AnalyticsPeriod,
    onSelectPeriod: (AnalyticsPeriod) -> Unit,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations
    val chipShape = tokens.buttonShape

    Row(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens, subtle = true)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AnalyticsPeriod.entries.forEach { period ->
            val selected = period == selectedPeriod
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .tactilePress(disabledByPerf = noAnim)
                    .ironTonalControl(
                        tokens = tokens,
                        shape = chipShape,
                        baseColor = if (selected) tokens.accentColor else tokens.wellBg,
                        isAccent = selected
                    )
                    .border(
                        1.dp,
                        if (selected) tokens.accentColor else tokens.subtleBorderColor,
                        chipShape
                    )
                    .clip(chipShape)
                    .clickable(role = Role.Tab) { onSelectPeriod(period) }
                    .padding(horizontal = 6.dp, vertical = 8.dp)
                    .testTag("analytics_period_${period.name}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = period.shortLabel(lang),
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = if (selected) tokens.onAccentColor else tokens.palette.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

fun LazyListScope.historyChartsAndPrItems(
    mergedLogs: List<WorkoutLog>,
    todayDateKey: String,
    period: AnalyticsPeriod,
    onSelectPeriod: (AnalyticsPeriod) -> Unit,
    lang: AppLanguage,
    tabActive: Boolean,
    noAnim: Boolean
) {
    item(key = "charts_period_filter", contentType = "analytics_period") {
        AnalyticsPeriodRow(
            selectedPeriod = period,
            onSelectPeriod = onSelectPeriod,
            lang = lang,
            modifier = Modifier.staggeredCardEntrance(1, active = tabActive, disabledByPerf = noAnim)
        )
    }

    item(key = "volume_trend_card", contentType = "volume_trend") {
        val summary = remember(mergedLogs, period, todayDateKey) {
            WorkoutAnalyticsEvaluator.buildVolumeTrend(mergedLogs, period, todayDateKey)
        }
        VolumeTrendCard(
            summary = summary,
            period = period,
            lang = lang,
            modifier = Modifier.staggeredCardEntrance(2, active = tabActive, disabledByPerf = noAnim)
        )
    }

    item(key = "exercise_progress_card", contentType = "exercise_progress") {
        val options = remember(mergedLogs) {
            WorkoutAnalyticsEvaluator.listExerciseOptions(mergedLogs)
        }
        ExerciseProgressCard(
            logs = mergedLogs,
            options = options,
            period = period,
            todayDateKey = todayDateKey,
            lang = lang,
            modifier = Modifier.staggeredCardEntrance(3, active = tabActive, disabledByPerf = noAnim)
        )
    }

    item(key = "pr_hall_of_fame_card", contentType = "pr_hall_of_fame") {
        val records = remember(mergedLogs, todayDateKey) {
            WorkoutAnalyticsEvaluator.computePersonalRecords(mergedLogs, todayDateKey)
        }
        PersonalRecordsCard(
            records = records,
            lang = lang,
            modifier = Modifier.staggeredCardEntrance(4, active = tabActive, disabledByPerf = noAnim)
        )
    }
}

@Composable
private fun VolumeTrendCard(
    summary: VolumeTrendSummary,
    period: AnalyticsPeriod,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    var selectedIdx by remember(summary.points) {
        mutableIntStateOf((summary.points.size - 1).coerceAtLeast(0))
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens)
            .padding(16.dp)
            .testTag("volume_trend_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = lang.t("ANALITIK VOLUME", "VOLUME ANALYTICS"),
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.9.sp,
                    color = tokens.accentTextColor
                )
                Text(
                    text = lang.t("Tren Volume Latihan", "Training Volume Trend"),
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 17.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.palette.onSurface
                )
                Text(
                    text = "${summary.totalSessions} ${lang.t("sesi", "sessions")} · ${period.label(lang)}",
                    fontFamily = tokens.fontPack.bodyFont,
                    fontSize = 12.sp,
                    color = tokens.palette.onSurfaceVariant
                )
            }

            summary.deltaPercent?.let { delta ->
                val positive = delta >= 0.0
                val badgeColor = if (positive) tokens.successColor else tokens.warningColor
                val formatted = (delta * 10.0).roundToInt() / 10.0
                val sign = if (positive) "+" else ""
                IronPulseTonalSurface(
                    shape = RoundedCornerShape(999.dp),
                    baseColor = badgeColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "$sign$formatted%",
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AnalyticsMiniStat(
                label = lang.t("Total Volume", "Total Volume"),
                value = formatVolumeKg(summary.totalVolumeKg),
                accent = tokens.accentTextColor,
                modifier = Modifier.weight(1f)
            )
            AnalyticsMiniStat(
                label = lang.t("Rata-Rata / Sesi", "Avg / Session"),
                value = formatVolumeKg(summary.averageSessionVolumeKg),
                accent = tokens.infoColor,
                modifier = Modifier.weight(1f)
            )
        }

        if (summary.points.isEmpty()) {
            EmptyAnalyticsNote(
                text = lang.t(
                    "Belum ada sesi dengan beban tercatat pada periode ini.",
                    "No weighted sessions recorded in this period yet."
                )
            )
        } else {
            val safeIdx = selectedIdx.coerceIn(0, summary.points.lastIndex)
            val points = summary.points
            val maxVal = (points.maxOfOrNull { it.volumeKg } ?: 0.0).coerceAtLeast(1.0)
            val accent = tokens.accentColor
            val info = tokens.infoColor
            val gridColor = tokens.dividerColor

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .pointerInput(points) {
                        detectTapGestures { offset ->
                            if (points.isNotEmpty() && size.width > 0) {
                                val stepX = size.width.toFloat() / points.size.coerceAtLeast(1)
                                val idx = (offset.x / stepX).toInt().coerceIn(0, points.lastIndex)
                                selectedIdx = idx
                            }
                        }
                    }
                    .testTag("volume_trend_chart")
            ) {
                val topPad = 12.dp.toPx()
                val bottomPad = 10.dp.toPx()
                val usableH = (size.height - topPad - bottomPad).coerceAtLeast(12f)

                // Horizontal reference gridlines
                for (step in 0..2) {
                    val y = topPad + usableH * (step / 2f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Dashed average volume line
                if (summary.averageSessionVolumeKg > 0.0) {
                    val avgRatio = (summary.averageSessionVolumeKg / maxVal).toFloat().coerceIn(0f, 1f)
                    val avgY = topPad + usableH * (1f - avgRatio)
                    drawLine(
                        color = info.copy(alpha = 0.72f),
                        start = Offset(0f, avgY),
                        end = Offset(size.width, avgY),
                        strokeWidth = 1.4.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                    )
                }

                val slotW = size.width / points.size.coerceAtLeast(1)
                val barW = (slotW * 0.56f).coerceIn(8.dp.toPx(), 28.dp.toPx())

                points.forEachIndexed { i, pt ->
                    val ratio = (pt.volumeKg / maxVal).toFloat().coerceIn(0f, 1f)
                    val barH = (usableH * ratio).coerceAtLeast(if (pt.volumeKg > 0.0) 6.dp.toPx() else 2.dp.toPx())
                    val left = slotW * i + (slotW - barW) * 0.5f
                    val top = topPad + usableH - barH
                    val isSel = i == safeIdx
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                if (isSel) accent else accent.copy(alpha = 0.65f),
                                if (isSel) accent.copy(alpha = 0.52f) else accent.copy(alpha = 0.22f)
                            ),
                            startY = top,
                            endY = top + barH
                        ),
                        topLeft = Offset(left, top),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }

            // Selected session inspection pill
            val activePt: VolumeTrendPoint = points[safeIdx]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .ironTonalControl(
                        tokens = tokens,
                        shape = tokens.subtleCardShape,
                        baseColor = tokens.wellBg,
                        isAccent = false
                    )
                    .border(1.dp, tokens.accentColor.copy(alpha = 0.35f), tokens.subtleCardShape)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "${GymModelHelpers.formatReadableDate(activePt.dateKey, lang)} · ${activePt.focusTitle}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.palette.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${activePt.completedSets} set · ${activePt.durationMinutes} ${lang.t("mnt", "min")}",
                        fontSize = 11.sp,
                        color = tokens.palette.onSurfaceVariant
                    )
                }
                Text(
                    text = formatVolumeKg(activePt.volumeKg),
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.accentTextColor
                )
            }
        }
    }
}

@Composable
private fun ExerciseProgressCard(
    logs: List<WorkoutLog>,
    options: List<ExerciseProgressOption>,
    period: AnalyticsPeriod,
    todayDateKey: String,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations
    var selectedKey by remember(options) {
        mutableStateOf(options.firstOrNull()?.exerciseKey.orEmpty())
    }
    val selectedOption = options.firstOrNull { it.exerciseKey == selectedKey } ?: options.firstOrNull()
    var metric by remember { mutableStateOf(StrengthChartMetric.EST_1RM) }

    val points = remember(logs, selectedOption?.exerciseKey, period, todayDateKey) {
        val opt = selectedOption ?: return@remember emptyList()
        WorkoutAnalyticsEvaluator.buildExerciseProgress(logs, opt.exerciseKey, period, todayDateKey)
    }

    var selectedPointIdx by remember(points) {
        mutableIntStateOf((points.size - 1).coerceAtLeast(0))
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens)
            .padding(16.dp)
            .testTag("exercise_progress_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = lang.t("PROGRES KEKUATAN", "STRENGTH PROGRESSION"),
                fontFamily = tokens.fontPack.monoFont,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.9.sp,
                color = tokens.infoColor
            )
            Text(
                text = lang.t("Progres Kekuatan per Gerakan", "Strength Progress by Exercise"),
                fontFamily = tokens.fontPack.displayFont,
                fontSize = 17.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = tokens.palette.onSurface
            )
        }

        if (options.isEmpty()) {
            EmptyAnalyticsNote(
                text = lang.t(
                    "Selesaikan minimal satu set latihan untuk melihat grafik progres gerakan.",
                    "Complete at least one workout set to unlock per-exercise progress charts."
                )
            )
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(options, key = { it.exerciseKey }) { opt ->
                    val isSelected = opt.exerciseKey == selectedOption?.exerciseKey
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .tactilePress(disabledByPerf = noAnim)
                            .ironTonalControl(
                                tokens = tokens,
                                shape = tokens.buttonShape,
                                baseColor = if (isSelected) tokens.accentColor.copy(alpha = 0.20f) else tokens.wellBg,
                                isAccent = isSelected
                            )
                            .border(
                                1.dp,
                                if (isSelected) tokens.accentColor else tokens.subtleBorderColor,
                                tokens.buttonShape
                            )
                            .clip(tokens.buttonShape)
                            .clickable(role = Role.Tab) { selectedKey = opt.exerciseKey }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("exercise_progress_chip_${opt.exerciseKey}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${opt.name} (${opt.sessionCount})",
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (isSelected) tokens.accentTextColor else tokens.palette.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }

            if (selectedOption != null && selectedOption.trackingMode == ExerciseTrackingMode.REPS && selectedOption.usesWeight) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        StrengthChartMetric.EST_1RM to lang.t("Est. 1RM (Epley)", "Est. 1RM (Epley)"),
                        StrengthChartMetric.MAX_WEIGHT to lang.t("Beban Puncak", "Peak Load")
                    ).forEach { (m, title) ->
                        val active = metric == m
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .tactilePress(disabledByPerf = noAnim)
                                .ironTonalControl(
                                    tokens = tokens,
                                    shape = RoundedCornerShape(10.dp),
                                    baseColor = if (active) tokens.infoColor.copy(alpha = 0.18f) else tokens.wellBg,
                                    isAccent = active
                                )
                                .border(
                                    1.dp,
                                    if (active) tokens.infoColor else tokens.subtleBorderColor,
                                    RoundedCornerShape(10.dp)
                                )
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(role = Role.Tab) { metric = m }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                fontSize = 11.5.sp,
                                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (active) tokens.infoColor else tokens.palette.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            if (points.isEmpty()) {
                EmptyAnalyticsNote(
                    text = lang.t(
                        "Belum ada sesi untuk gerakan ini pada rentang waktu yang dipilih.",
                        "No sessions found for this exercise in the selected time range."
                    )
                )
            } else {
                val safeIdx = selectedPointIdx.coerceIn(0, points.lastIndex)
                val isTimer = selectedOption?.trackingMode == ExerciseTrackingMode.TIMER
                val usesWeight = selectedOption?.usesWeight == true

                fun extractValue(pt: ExerciseProgressPoint): Double = when {
                    isTimer -> pt.maxDurationSeconds.toDouble()
                    !usesWeight -> pt.maxReps.toDouble()
                    metric == StrengthChartMetric.EST_1RM -> pt.est1RmKg
                    else -> pt.maxWeightKg
                }

                val values = points.map(::extractValue)
                val minV = (values.minOrNull() ?: 0.0)
                val maxV = (values.maxOrNull() ?: 1.0)
                val span = (maxV - minV).coerceAtLeast(1.0)
                val lineColor = tokens.infoColor
                val dotAccent = tokens.accentColor
                val gridColor = tokens.dividerColor

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(156.dp)
                        .pointerInput(points) {
                            detectTapGestures { offset ->
                                if (points.size > 1 && size.width > 0) {
                                    val padX = 16.dp.toPx()
                                    val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
                                    val ratio = ((offset.x - padX) / usableW).coerceIn(0f, 1f)
                                    selectedPointIdx = (ratio * points.lastIndex).roundToInt()
                                        .coerceIn(0, points.lastIndex)
                                } else {
                                    selectedPointIdx = 0
                                }
                            }
                        }
                        .testTag("exercise_progress_chart")
                ) {
                    val padX = 14.dp.toPx()
                    val topPad = 14.dp.toPx()
                    val bottomPad = 14.dp.toPx()
                    val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
                    val usableH = (size.height - topPad - bottomPad).coerceAtLeast(12f)

                    for (g in 0..2) {
                        val y = topPad + usableH * (g / 2f)
                        drawLine(gridColor, Offset(padX, y), Offset(size.width - padX, y), strokeWidth = 1.dp.toPx())
                    }

                    val coords = points.mapIndexed { idx, pt ->
                        val x = if (points.size == 1) size.width * 0.5f else padX + usableW * (idx.toFloat() / points.lastIndex)
                        val norm = ((extractValue(pt) - minV) / span).toFloat().coerceIn(0f, 1f)
                        val y = topPad + usableH * (1f - norm)
                        Offset(x, y)
                    }

                    if (coords.size >= 2) {
                        val linePath = Path().apply {
                            coords.forEachIndexed { idx, c ->
                                if (idx == 0) moveTo(c.x, c.y) else lineTo(c.x, c.y)
                            }
                        }
                        val fillPath = Path().apply {
                            addPath(linePath)
                            lineTo(coords.last().x, topPad + usableH)
                            lineTo(coords.first().x, topPad + usableH)
                            close()
                        }
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                listOf(lineColor.copy(alpha = 0.28f), lineColor.copy(alpha = 0.02f)),
                                startY = topPad,
                                endY = topPad + usableH
                            )
                        )
                        drawPath(
                            path = linePath,
                            color = lineColor,
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }

                    coords.forEachIndexed { idx, c ->
                        val isSel = idx == safeIdx
                        drawCircle(
                            color = if (isSel) dotAccent else lineColor,
                            radius = if (isSel) 6.dp.toPx() else 4.dp.toPx(),
                            center = c
                        )
                        if (isSel) {
                            drawCircle(
                                color = dotAccent.copy(alpha = 0.28f),
                                radius = 11.dp.toPx(),
                                center = c
                            )
                        }
                    }
                }

                // Selected point readout + recent session logs
                val pt = points[safeIdx]
                val primaryReadout = when {
                    isTimer -> GymModelHelpers.formatCompactDuration(pt.maxDurationSeconds, lang)
                    !usesWeight -> "${pt.maxReps} rep"
                    metric == StrengthChartMetric.EST_1RM -> "${GymModelHelpers.formatWeight(pt.est1RmKg)} kg (1RM)"
                    else -> "${GymModelHelpers.formatWeight(pt.maxWeightKg)} kg × ${pt.maxReps}"
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .ironTonalControl(
                            tokens = tokens,
                            shape = tokens.subtleCardShape,
                            baseColor = tokens.wellBg,
                            isAccent = false
                        )
                        .border(1.dp, tokens.infoColor.copy(alpha = 0.38f), tokens.subtleCardShape)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = GymModelHelpers.formatReadableDate(pt.dateKey, lang),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = tokens.palette.onSurfaceVariant
                    )
                    Text(
                        text = primaryReadout,
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.infoColor
                    )
                }

                HorizontalDivider(color = tokens.dividerColor)

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    points.asReversed().take(5).forEach { rowPt ->
                        val rightText = when {
                            isTimer -> GymModelHelpers.formatCompactDuration(rowPt.maxDurationSeconds, lang)
                            !usesWeight -> "${rowPt.maxReps} rep"
                            else -> "${GymModelHelpers.formatWeight(rowPt.maxWeightKg)}kg×${rowPt.maxReps} · 1RM ${GymModelHelpers.formatWeight(rowPt.est1RmKg)}kg"
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = GymModelHelpers.formatReadableDate(rowPt.dateKey, lang),
                                fontSize = 11.5.sp,
                                color = tokens.palette.onSurfaceVariant
                            )
                            Text(
                                text = rightText,
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = tokens.palette.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonalRecordsCard(
    records: List<ExercisePersonalRecord>,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations
    var query by remember { mutableStateOf("") }
    var selectedMuscle by remember { mutableStateOf<MuscleGroup?>(null) }

    val filtered = remember(records, query, selectedMuscle) {
        val q = query.trim().lowercase(Locale.ROOT)
        records.filter { rec ->
            (selectedMuscle == null || rec.muscleGroup == selectedMuscle) &&
                (q.isEmpty() || rec.name.lowercase(Locale.ROOT).contains(q) ||
                    rec.muscleGroup.label(lang).lowercase(Locale.ROOT).contains(q))
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens)
            .padding(16.dp)
            .testTag("pr_hall_of_fame_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThemedIcon(
                    icon = IronPulseIcon.SPARKLE,
                    contentDescription = null,
                    tint = tokens.accentColor,
                    size = 20.dp,
                    filledBadge = true
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = lang.t("REKOR PRIBADI", "PERSONAL BESTS"),
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.9.sp,
                        color = tokens.accentTextColor
                    )
                    Text(
                        text = lang.t("Hall of Fame Rekor Pribadi", "Personal Records Hall of Fame"),
                        fontFamily = tokens.fontPack.displayFont,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.palette.onSurface
                    )
                    Text(
                        text = lang.t(
                            "${records.size} gerakan tercatat · Urut rekor terbaik",
                            "${records.size} tracked movements · Ranked by best PR"
                        ),
                        fontFamily = tokens.fontPack.bodyFont,
                        fontSize = 11.5.sp,
                        color = tokens.palette.onSurfaceVariant
                    )
                }
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            placeholder = {
                Text(
                    text = lang.t("Cari gerakan PR...", "Search PR exercise..."),
                    fontSize = 13.sp,
                    color = tokens.mutedTextColor
                )
            },
            leadingIcon = {
                ThemedIcon(
                    icon = IronPulseIcon.SEARCH,
                    contentDescription = lang.t("Cari", "Search"),
                    tint = tokens.palette.onSurfaceVariant,
                    size = 18.dp
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        ThemedIcon(
                            icon = IronPulseIcon.CLOSE,
                            contentDescription = lang.t("Hapus pencarian", "Clear search"),
                            tint = tokens.palette.onSurfaceVariant,
                            size = 16.dp
                        )
                    }
                }
            },
            shape = tokens.inputShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = tokens.accentColor,
                unfocusedBorderColor = tokens.subtleBorderColor,
                focusedContainerColor = tokens.wellBg,
                unfocusedContainerColor = tokens.wellBg
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pr_search_input")
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item(key = "pr_filter_all") {
                PrMuscleChip(
                    label = lang.t("Semua", "All"),
                    selected = selectedMuscle == null,
                    onClick = { selectedMuscle = null },
                    noAnim = noAnim
                )
            }
            items(MuscleGroup.entries, key = { it.name }) { mg ->
                PrMuscleChip(
                    label = mg.label(lang),
                    selected = selectedMuscle == mg,
                    onClick = { selectedMuscle = if (selectedMuscle == mg) null else mg },
                    noAnim = noAnim
                )
            }
        }

        if (filtered.isEmpty()) {
            EmptyAnalyticsNote(
                text = lang.t(
                    "Belum ada rekor pribadi yang cocok dengan filter ini.",
                    "No personal records match this filter yet."
                )
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filtered.forEach { rec ->
                    PersonalRecordRowCard(rec = rec, lang = lang)
                }
            }
        }
    }
}

@Composable
private fun PrMuscleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    noAnim: Boolean
) {
    val tokens = LocalIronPulseTokens.current
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .tactilePress(disabledByPerf = noAnim)
            .ironTonalControl(
                tokens = tokens,
                shape = tokens.buttonShape,
                baseColor = if (selected) tokens.accentColor else tokens.wellBg,
                isAccent = selected
            )
            .border(
                1.dp,
                if (selected) tokens.accentColor else tokens.subtleBorderColor,
                tokens.buttonShape
            )
            .clip(tokens.buttonShape)
            .clickable(role = Role.Tab) { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (selected) tokens.onAccentColor else tokens.palette.onSurfaceVariant
        )
    }
}

@Composable
private fun PersonalRecordRowCard(
    rec: ExercisePersonalRecord,
    lang: AppLanguage
) {
    val tokens = LocalIronPulseTokens.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens, subtle = true)
            .padding(12.dp)
            .testTag("pr_card_${rec.exerciseKey}"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = rec.name,
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.palette.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${rec.muscleGroup.label(lang)} · ${rec.sessionCount} ${lang.t("sesi", "sessions")}",
                    fontFamily = tokens.fontPack.bodyFont,
                    fontSize = 11.sp,
                    color = tokens.palette.onSurfaceVariant
                )
            }
            if (rec.isRecentPr) {
                IronPulseTonalSurface(
                    shape = RoundedCornerShape(999.dp),
                    baseColor = tokens.accentColor.copy(alpha = 0.20f),
                    border = BorderStroke(1.dp, tokens.accentColor.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ThemedIcon(
                            icon = IronPulseIcon.SPARKLE,
                            contentDescription = null,
                            tint = tokens.accentTextColor,
                            size = 12.dp
                        )
                        Text(
                            text = lang.t("PR Baru!", "New PR!"),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tokens.accentTextColor
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            when {
                rec.trackingMode == ExerciseTrackingMode.TIMER -> {
                    AnalyticsMiniStat(
                        label = lang.t("Durasi Terbaik", "Best Duration"),
                        value = GymModelHelpers.formatCompactDuration(rec.bestDurationSeconds, lang),
                        accent = tokens.accentTextColor,
                        modifier = Modifier.weight(1f)
                    )
                    AnalyticsMiniStat(
                        label = lang.t("Tanggal", "Achieved"),
                        value = GymModelHelpers.formatReadableDate(rec.bestDurationDateKey.ifBlank { rec.latestDateKey }, lang),
                        accent = tokens.infoColor,
                        modifier = Modifier.weight(1f)
                    )
                }
                !rec.usesWeight -> {
                    AnalyticsMiniStat(
                        label = lang.t("Rep Terbaik", "Best Reps"),
                        value = "${rec.bestReps} rep",
                        accent = tokens.accentTextColor,
                        modifier = Modifier.weight(1f)
                    )
                    AnalyticsMiniStat(
                        label = lang.t("Tanggal", "Achieved"),
                        value = GymModelHelpers.formatReadableDate(rec.bestRepsDateKey.ifBlank { rec.latestDateKey }, lang),
                        accent = tokens.infoColor,
                        modifier = Modifier.weight(1f)
                    )
                }
                else -> {
                    AnalyticsMiniStat(
                        label = lang.t("Beban Puncak", "Peak Load"),
                        value = "${GymModelHelpers.formatWeight(rec.bestWeightKg)}kg×${rec.bestWeightReps}",
                        accent = tokens.accentTextColor,
                        modifier = Modifier.weight(1f)
                    )
                    AnalyticsMiniStat(
                        label = "Est. 1RM",
                        value = "${GymModelHelpers.formatWeight(rec.bestEst1RmKg)} kg",
                        accent = tokens.infoColor,
                        modifier = Modifier.weight(1f)
                    )
                    AnalyticsMiniStat(
                        label = lang.t("Vol. Sesi", "Best Vol"),
                        value = formatVolumeKg(rec.bestSessionVolumeKg),
                        accent = tokens.warningColor,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
internal fun AnalyticsMiniStat(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    Column(
        modifier = modifier
            .ironTonalControl(
                tokens = tokens,
                shape = RoundedCornerShape(10.dp),
                baseColor = tokens.wellBg,
                isAccent = false
            )
            .border(1.dp, tokens.subtleBorderColor, RoundedCornerShape(10.dp))
            .padding(horizontal = 9.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = tokens.mutedTextColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            fontFamily = tokens.fontPack.monoFont,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun EmptyAnalyticsNote(text: String) {
    val tokens = LocalIronPulseTokens.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .ironTonalControl(
                tokens = tokens,
                shape = tokens.subtleCardShape,
                baseColor = tokens.wellBg,
                isAccent = false
            )
            .border(1.dp, tokens.subtleBorderColor, tokens.subtleCardShape)
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 12.5.sp,
            color = tokens.palette.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

internal fun formatVolumeKg(volumeKg: Double): String {
    if (volumeKg <= 0.0) return "0 kg"
    return if (volumeKg >= 1000.0) {
        String.format(Locale.US, "%.1ft", volumeKg / 1000.0)
    } else {
        "${NumberFormat.getNumberInstance(Locale.US).format(abs(volumeKg).roundToInt())} kg"
    }
}
