package com.fathan.ironpulse.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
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
import com.fathan.ironpulse.model.MuscleGroup
import com.fathan.ironpulse.model.PulseCoachReport
import com.fathan.ironpulse.model.VolumeTrendPoint
import com.fathan.ironpulse.model.VolumeTrendSummary
import com.fathan.ironpulse.model.WorkoutAnalyticsEvaluator
import com.fathan.ironpulse.model.WorkoutLog
import com.fathan.ironpulse.ui.components.AnimatedMetricText
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.PulseCoachCard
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
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AnalyticsPeriod.entries.forEach { period ->
            val selected = period == selectedPeriod
            val bgColor by animateColorAsState(
                targetValue = if (selected) tokens.accentColor else tokens.wellBg,
                animationSpec = tween(if (noAnim) 0 else 180),
                label = "periodChipBg"
            )
            val textColor by animateColorAsState(
                targetValue = if (selected) tokens.onAccentColor else tokens.palette.onSurfaceVariant,
                animationSpec = tween(if (noAnim) 0 else 180),
                label = "periodChipFg"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .tactilePress(disabledByPerf = noAnim)
                    .ironTonalControl(
                        tokens = tokens,
                        shape = chipShape,
                        baseColor = bgColor,
                        isAccent = selected
                    )
                    .border(
                        width = if (selected) 1.dp else 0.75.dp,
                        color = if (selected) tokens.accentColor.copy(alpha = 0.55f) else tokens.subtleBorderColor.copy(alpha = 0.4f),
                        shape = chipShape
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
                    color = textColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun ChartsAndPrContent(
    mergedLogs: List<WorkoutLog>,
    todayDateKey: String,
    period: AnalyticsPeriod,
    lang: AppLanguage,
    tabActive: Boolean,
    noAnim: Boolean,
    pulseCoachReport: PulseCoachReport? = null
) {
    val volumeSummary = remember(mergedLogs, period, todayDateKey) {
        WorkoutAnalyticsEvaluator.buildVolumeTrend(mergedLogs, period, todayDateKey)
    }
    val exerciseOptions = remember(mergedLogs) {
        WorkoutAnalyticsEvaluator.listExerciseOptions(mergedLogs)
    }
    val personalRecords = remember(mergedLogs, todayDateKey) {
        WorkoutAnalyticsEvaluator.computePersonalRecords(mergedLogs, todayDateKey)
    }
    val hasCoach = pulseCoachReport != null

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (pulseCoachReport != null) {
            PulseCoachCard(
                report = pulseCoachReport,
                lang = lang,
                modifier = Modifier.staggeredCardEntrance(2, active = tabActive, disabledByPerf = noAnim)
            )
        }

        VolumeTrendCard(
            summary = volumeSummary,
            period = period,
            tabActive = tabActive,
            lang = lang,
            modifier = Modifier.staggeredCardEntrance(if (hasCoach) 3 else 2, active = tabActive, disabledByPerf = noAnim)
        )

        PersonalRecordsCard(
            records = personalRecords,
            lang = lang,
            modifier = Modifier.staggeredCardEntrance(if (hasCoach) 4 else 3, active = tabActive, disabledByPerf = noAnim)
        )

        ExerciseProgressCard(
            logs = mergedLogs,
            options = exerciseOptions,
            period = period,
            todayDateKey = todayDateKey,
            tabActive = tabActive,
            lang = lang,
            modifier = Modifier.staggeredCardEntrance(if (hasCoach) 5 else 4, active = tabActive, disabledByPerf = noAnim)
        )
    }
}

@Composable
private fun VolumeTrendCard(
    summary: VolumeTrendSummary,
    period: AnalyticsPeriod,
    tabActive: Boolean,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations
    val noGlow = tokens.performance.noAmbientGlow
    var selectedIdx by remember(summary.points) {
        mutableIntStateOf((summary.points.size - 1).coerceAtLeast(0))
    }
    var detailExpanded by rememberSaveable { mutableStateOf(false) }

    val chartReveal = remember { Animatable(if (noAnim) 1f else 0f) }
    LaunchedEffect(summary.points, period, noAnim, tabActive) {
        if (!tabActive) return@LaunchedEffect
        if (noAnim) {
            chartReveal.snapTo(1f)
        } else {
            chartReveal.snapTo(0f)
            chartReveal.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
        }
    }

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
            .testTag("volume_trend_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = lang.t("Tren Volume Latihan", "Training Volume"),
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.palette.onSurface
                )
                Text(
                    text = period.label(lang),
                    fontFamily = tokens.fontPack.bodyFont,
                    fontSize = 11.5.sp,
                    color = tokens.mutedTextColor
                )
            }

            summary.deltaPercent?.let { delta ->
                val positive = delta >= 0.0
                val badgeColor = if (positive) tokens.successColor else tokens.warningColor
                val formatted = (delta * 10.0).roundToInt() / 10.0
                val sign = if (positive) "+" else ""
                IronPulseTonalSurface(
                    shape = tokens.adaptiveShape(999.dp),
                    baseColor = badgeColor.copy(alpha = 0.16f),
                    border = null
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

        // Core Stats Summary: Sessions + Total Volume
        val summaryCardShape = tokens.adaptiveShape(14.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(summaryCardShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            tokens.wellBg.copy(alpha = 0.96f),
                            tokens.wellBg.copy(alpha = 0.72f)
                        )
                    )
                )
                .border(1.dp, tokens.subtleBorderColor, summaryCardShape)
                .padding(vertical = 10.dp, horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnalyticsMiniStat(
                label = lang.t("Total Sesi", "Sessions"),
                value = "${summary.totalSessions}",
                accent = tokens.infoColor,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(28.dp)
                    .background(tokens.dividerColor)
            )
            AnalyticsMiniStat(
                label = lang.t("Total Volume", "Total Volume"),
                value = formatVolumeKg(summary.totalVolumeKg),
                accent = tokens.accentTextColor,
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
            val reveal = chartReveal.value

            val animSelIdx by animateFloatAsState(
                targetValue = safeIdx.toFloat(),
                animationSpec = tween(if (noAnim) 0 else 220, easing = FastOutSlowInEasing),
                label = "volBarCrosshair"
            )

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .pointerInput(points) {
                        detectTapGestures { offset ->
                            if (points.isNotEmpty() && size.width > 0) {
                                val sidePad = 10.dp.toPx()
                                val usableW = (size.width.toFloat() - sidePad * 2f).coerceAtLeast(1f)
                                val stepX = usableW / points.size.coerceAtLeast(1)
                                val idx = ((offset.x - sidePad) / stepX).toInt().coerceIn(0, points.lastIndex)
                                selectedIdx = idx
                            }
                        }
                    }
                    .testTag("volume_trend_chart")
            ) {
                val sidePad = 10.dp.toPx()
                val topPad = 14.dp.toPx()
                val bottomPad = 12.dp.toPx()
                val usableW = (size.width - sidePad * 2f).coerceAtLeast(1f)
                val usableH = (size.height - topPad - bottomPad).coerceAtLeast(12f)

                for (step in 0..2) {
                    val y = topPad + usableH * (step / 2f)
                    drawLine(
                        color = gridColor,
                        start = Offset(sidePad, y),
                        end = Offset(size.width - sidePad, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                if (summary.averageSessionVolumeKg > 0.0) {
                    val avgRatio = (summary.averageSessionVolumeKg / maxVal).toFloat().coerceIn(0f, 1f)
                    val avgY = topPad + usableH * (1f - avgRatio)
                    drawLine(
                        color = info.copy(alpha = 0.65f),
                        start = Offset(sidePad, avgY),
                        end = Offset(size.width - sidePad, avgY),
                        strokeWidth = 1.2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                    )
                }

                val slotW = usableW / points.size.coerceAtLeast(1)
                val barW = (slotW * 0.56f).coerceIn(8.dp.toPx(), 26.dp.toPx())

                val glideCenterX = sidePad + slotW * animSelIdx + slotW * 0.5f
                drawLine(
                    color = accent.copy(alpha = 0.28f * reveal),
                    start = Offset(glideCenterX, topPad),
                    end = Offset(glideCenterX, topPad + usableH),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f))
                )

                val nBars = points.size.coerceAtLeast(1)
                points.forEachIndexed { i, pt ->
                    val staggerDelay = if (nBars <= 1) 0f else (i.toFloat() / (nBars - 1)) * 0.35f
                    val barReveal = if (noAnim || reveal >= 0.999f) 1f else ((reveal - staggerDelay) / (1f - staggerDelay)).coerceIn(0f, 1f)
                    val ratio = (pt.volumeKg / maxVal).toFloat().coerceIn(0f, 1f)
                    val targetBarH = (usableH * ratio).coerceAtLeast(if (pt.volumeKg > 0.0) 6.dp.toPx() else 2.dp.toPx())
                    val barH = (targetBarH * barReveal).coerceAtLeast(2.dp.toPx())
                    val left = sidePad + slotW * i + (slotW - barW) * 0.5f
                    val top = topPad + usableH - barH
                    val isSel = i == safeIdx
                    if (isSel && !noGlow) {
                        val glowCenter = Offset(
                            left + barW * 0.5f,
                            (top + barH * 0.45f).coerceIn(topPad, topPad + usableH)
                        )
                        val maxSafeR = minOf(
                            glowCenter.x,
                            size.width - glowCenter.x,
                            glowCenter.y,
                            size.height - glowCenter.y
                        ).coerceAtLeast(1f) * 0.94f
                        val glowRadius = minOf((barW * 1.18f).coerceAtLeast(14.dp.toPx()), maxSafeR)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colorStops = arrayOf(
                                    0.0f to accent.copy(alpha = 0.28f * barReveal),
                                    0.55f to accent.copy(alpha = 0.10f * barReveal),
                                    1.0f to Color.Transparent
                                ),
                                center = glowCenter,
                                radius = glowRadius
                            ),
                            radius = glowRadius,
                            center = glowCenter
                        )
                    }
                    val barCornerPx = if (tokens.isBoxyTheme) 1.dp.toPx() else 6.dp.toPx()
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                if (isSel) accent else accent.copy(alpha = 0.64f),
                                if (isSel) accent.copy(alpha = 0.48f) else accent.copy(alpha = 0.18f)
                            ),
                            startY = top,
                            endY = top + barH
                        ),
                        topLeft = Offset(left, top),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(barCornerPx, barCornerPx)
                    )
                    if (isSel) {
                        val capCornerPx = if (tokens.isBoxyTheme) 0.5.dp.toPx() else 3.dp.toPx()
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.38f * barReveal),
                            topLeft = Offset(left + 1.dp.toPx(), top + 1.dp.toPx()),
                            size = Size((barW - 2.dp.toPx()).coerceAtLeast(2f), 2.5.dp.toPx().coerceAtMost(barH)),
                            cornerRadius = CornerRadius(capCornerPx, capCornerPx)
                        )
                    }
                }
            }

            // Compact bar readout + Detail toggle
            val activePt: VolumeTrendPoint = points[safeIdx]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val readoutShape = tokens.adaptiveShape(10.dp)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                        .clip(readoutShape)
                        .background(tokens.wellBg)
                        .border(1.dp, tokens.accentColor.copy(alpha = 0.24f), readoutShape)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = GymModelHelpers.formatReadableDate(activePt.dateKey, lang),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = tokens.palette.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    AnimatedMetricText(
                        text = formatVolumeKg(activePt.volumeKg),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.accentTextColor
                    )
                }

                StatsDetailTogglePill(
                    label = if (detailExpanded) lang.t("Tutup Detail", "Hide Detail") else lang.t("Detail", "Details"),
                    expanded = detailExpanded,
                    noAnim = noAnim,
                    onClick = { detailExpanded = !detailExpanded },
                    modifier = Modifier.testTag("volume_detail_toggle_button")
                )
            }

            AnimatedVisibility(
                visible = detailExpanded,
                enter = if (noAnim) EnterTransition.None else expandVertically(tween(200)) + fadeIn(tween(180)),
                exit = if (noAnim) ExitTransition.None else shrinkVertically(tween(160)) + fadeOut(tween(140))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(tokens.adaptiveShape(12.dp))
                        .background(tokens.wellBg)
                        .padding(12.dp)
                        .testTag("volume_detail_panel"),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = lang.t("Rata-Rata / Sesi", "Avg / Session"),
                            fontSize = 11.5.sp,
                            color = tokens.mutedTextColor
                        )
                        Text(
                            text = formatVolumeKg(summary.averageSessionVolumeKg),
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.infoColor
                        )
                    }
                    HorizontalDivider(color = tokens.dividerColor)
                    Text(
                        text = activePt.focusTitle,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.palette.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${activePt.completedSets} set · ${activePt.durationMinutes} ${lang.t("menit", "min")}",
                        fontSize = 11.5.sp,
                        color = tokens.palette.onSurfaceVariant
                    )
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
    val noGlow = tokens.performance.noAmbientGlow
    var showAllDetails by rememberSaveable { mutableStateOf(false) }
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
    val visibleRecords = remember(filtered, showAllDetails) {
        if (showAllDetails) filtered else filtered.take(4)
    }
    val hasRecentPr = remember(records) { records.any { it.isRecentPr } }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(
                tokens = tokens,
                elevated = hasRecentPr,
                ambientGlowColor = if (!noGlow && hasRecentPr) tokens.accentColor else null
            )
            .animateContentSize(animationSpec = tween(if (noAnim) 0 else 200))
            .padding(vertical = 18.dp)
            .testTag("pr_hall_of_fame_card"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThemedIcon(
                    icon = IronPulseIcon.SPARKLE,
                    contentDescription = null,
                    tint = tokens.accentColor,
                    size = 18.dp,
                    filledBadge = true
                )
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = lang.t("Rekor Pribadi", "Personal Records"),
                        fontFamily = tokens.fontPack.displayFont,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.palette.onSurface
                    )
                    Text(
                        text = lang.t("${records.size} gerakan tercatat", "${records.size} tracked"),
                        fontFamily = tokens.fontPack.bodyFont,
                        fontSize = 11.5.sp,
                        color = tokens.mutedTextColor
                    )
                }
            }

            if (records.isNotEmpty()) {
                StatsDetailTogglePill(
                    label = if (showAllDetails) lang.t("Ringkas", "Compact") else lang.t("Lihat Semua", "See All"),
                    expanded = showAllDetails,
                    noAnim = noAnim,
                    onClick = { showAllDetails = !showAllDetails },
                    modifier = Modifier.testTag("pr_detail_toggle_button")
                )
            }
        }

        AnimatedVisibility(
            visible = showAllDetails,
            enter = if (noAnim) EnterTransition.None else expandVertically(tween(200)) + fadeIn(tween(180)),
            exit = if (noAnim) ExitTransition.None else shrinkVertically(tween(160)) + fadeOut(tween(140))
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                        .padding(horizontal = 18.dp)
                        .testTag("pr_search_input")
                )

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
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
            }
        }

        if (visibleRecords.isEmpty()) {
            EmptyAnalyticsNote(
                text = if (records.isEmpty()) {
                    lang.t(
                        "Selesaikan set latihan untuk mulai mencatat rekor pribadi.",
                        "Complete workout sets to start recording personal bests."
                    )
                } else {
                    lang.t(
                        "Belum ada rekor pribadi yang cocok dengan filter ini.",
                        "No personal records match this filter yet."
                    )
                },
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        } else {
            val prBoxShape = tokens.adaptiveShape(14.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .clip(prBoxShape)
                    .background(tokens.wellBg)
                    .border(1.dp, tokens.subtleBorderColor, prBoxShape)
            ) {
                visibleRecords.forEachIndexed { idx, rec ->
                    if (idx > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            color = tokens.dividerColor
                        )
                    }
                    PersonalRecordRowCard(
                        rec = rec,
                        expanded = showAllDetails,
                        lang = lang
                    )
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
    val bgColor by animateColorAsState(
        targetValue = if (selected) tokens.accentColor else tokens.wellBg,
        animationSpec = tween(if (noAnim) 0 else 180),
        label = "prMuscleChipBg"
    )
    val fgColor by animateColorAsState(
        targetValue = if (selected) tokens.onAccentColor else tokens.palette.onSurfaceVariant,
        animationSpec = tween(if (noAnim) 0 else 180),
        label = "prMuscleChipFg"
    )
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .tactilePress(disabledByPerf = noAnim)
            .ironTonalControl(
                tokens = tokens,
                shape = tokens.buttonShape,
                baseColor = bgColor,
                isAccent = selected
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
            color = fgColor
        )
    }
}

@Composable
private fun PersonalRecordRowCard(
    rec: ExercisePersonalRecord,
    expanded: Boolean,
    lang: AppLanguage
) {
    val tokens = LocalIronPulseTokens.current
    val primaryValue = when {
        rec.trackingMode == ExerciseTrackingMode.TIMER ->
            GymModelHelpers.formatCompactDuration(rec.bestDurationSeconds, lang)
        !rec.usesWeight ->
            "${rec.bestReps} rep"
        else ->
            "${GymModelHelpers.formatWeight(rec.bestWeightKg)}kg × ${rec.bestWeightReps}"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp)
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
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${rec.muscleGroup.label(lang)} · ${rec.sessionCount} ${lang.t("sesi", "sessions")}",
                    fontFamily = tokens.fontPack.bodyFont,
                    fontSize = 11.sp,
                    color = tokens.mutedTextColor
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (rec.isRecentPr) {
                    IronPulseTonalSurface(
                        shape = tokens.adaptiveShape(999.dp),
                        baseColor = tokens.accentColor.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, tokens.accentColor.copy(alpha = 0.62f))
                    ) {
                        Text(
                            text = lang.t("Baru", "New"),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tokens.accentTextColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                AnimatedMetricText(
                    text = primaryValue,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.accentTextColor
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(tokens.adaptiveShape(10.dp))
                    .background(tokens.subtleChipBg)
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                when {
                    rec.trackingMode == ExerciseTrackingMode.TIMER -> {
                        AnalyticsMiniStat(
                            label = lang.t("Durasi Terbaik", "Best Duration"),
                            value = GymModelHelpers.formatCompactDuration(rec.bestDurationSeconds, lang),
                            accent = tokens.accentTextColor,
                            modifier = Modifier.weight(1f)
                        )
                        Box(modifier = Modifier.width(1.dp).height(24.dp).background(tokens.dividerColor))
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
                        Box(modifier = Modifier.width(1.dp).height(24.dp).background(tokens.dividerColor))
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
                        Box(modifier = Modifier.width(1.dp).height(24.dp).background(tokens.dividerColor))
                        AnalyticsMiniStat(
                            label = "Est. 1RM",
                            value = "${GymModelHelpers.formatWeight(rec.bestEst1RmKg)} kg",
                            accent = tokens.infoColor,
                            modifier = Modifier.weight(1f)
                        )
                        Box(modifier = Modifier.width(1.dp).height(24.dp).background(tokens.dividerColor))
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
}

@Composable
private fun ExerciseProgressCard(
    logs: List<WorkoutLog>,
    options: List<ExerciseProgressOption>,
    period: AnalyticsPeriod,
    todayDateKey: String,
    tabActive: Boolean,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations
    val noGlow = tokens.performance.noAmbientGlow
    var chartExpanded by rememberSaveable { mutableStateOf(false) }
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

    val lineReveal = remember { Animatable(if (noAnim) 1f else 0f) }
    LaunchedEffect(chartExpanded, points, metric, noAnim, tabActive) {
        if (!chartExpanded || !tabActive) return@LaunchedEffect
        if (noAnim) {
            lineReveal.snapTo(1f)
        } else {
            lineReveal.snapTo(0f)
            lineReveal.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(
                tokens = tokens,
                elevated = chartExpanded,
                ambientGlowColor = if (!noGlow && chartExpanded) tokens.infoColor else null
            )
            .animateContentSize(animationSpec = tween(if (noAnim) 0 else 200))
            .padding(vertical = 18.dp)
            .testTag("exercise_progress_card"),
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
                    text = lang.t("Progres per Gerakan", "Progress by Exercise"),
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.palette.onSurface
                )
                val latestSummary = remember(selectedOption, points, lang) {
                    val opt = selectedOption
                    val last = points.lastOrNull()
                    when {
                        opt == null -> lang.t("Belum ada gerakan tercatat", "No exercises logged yet")
                        last == null -> "${opt.name} · ${opt.sessionCount} ${lang.t("sesi", "sessions")}"
                        opt.trackingMode == ExerciseTrackingMode.TIMER ->
                            "${opt.name} · ${GymModelHelpers.formatCompactDuration(last.maxDurationSeconds, lang)}"
                        !opt.usesWeight ->
                            "${opt.name} · ${last.maxReps} rep"
                        else ->
                            "${opt.name} · 1RM ${GymModelHelpers.formatWeight(last.est1RmKg)} kg"
                    }
                }
                Text(
                    text = latestSummary,
                    fontFamily = tokens.fontPack.bodyFont,
                    fontSize = 11.5.sp,
                    color = tokens.mutedTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (options.isNotEmpty()) {
                Spacer(modifier = Modifier.width(8.dp))
                StatsDetailTogglePill(
                    label = if (chartExpanded) lang.t("Tutup Grafik", "Hide Chart") else lang.t("Lihat Grafik", "View Chart"),
                    expanded = chartExpanded,
                    noAnim = noAnim,
                    onClick = { chartExpanded = !chartExpanded },
                    modifier = Modifier.testTag("exercise_progress_toggle_button")
                )
            }
        }

        AnimatedVisibility(
            visible = chartExpanded && options.isNotEmpty(),
            enter = if (noAnim) EnterTransition.None else expandVertically(tween(220)) + fadeIn(tween(180)),
            exit = if (noAnim) ExitTransition.None else shrinkVertically(tween(170)) + fadeOut(tween(140))
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 2.dp)
                ) {
                    items(options, key = { it.exerciseKey }) { opt ->
                        val isSelected = opt.exerciseKey == selectedOption?.exerciseKey
                        val chipBg by animateColorAsState(
                            targetValue = if (isSelected) tokens.accentColor else tokens.wellBg,
                            animationSpec = tween(if (noAnim) 0 else 180),
                            label = "exChipBg"
                        )
                        val chipFg by animateColorAsState(
                            targetValue = if (isSelected) tokens.onAccentColor else tokens.palette.onSurface,
                            animationSpec = tween(if (noAnim) 0 else 180),
                            label = "exChipFg"
                        )
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .tactilePress(disabledByPerf = noAnim)
                                .ironTonalControl(
                                    tokens = tokens,
                                    shape = tokens.buttonShape,
                                    baseColor = chipBg,
                                    isAccent = isSelected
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
                                color = chipFg,
                                maxLines = 1
                            )
                        }
                    }
                }

                if (selectedOption != null && selectedOption.trackingMode == ExerciseTrackingMode.REPS && selectedOption.usesWeight) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            StrengthChartMetric.EST_1RM to lang.t("Est. 1RM", "Est. 1RM"),
                            StrengthChartMetric.MAX_WEIGHT to lang.t("Beban Puncak", "Peak Load")
                        ).forEach { (m, title) ->
                            val active = metric == m
                            val metricBg by animateColorAsState(
                                targetValue = if (active) tokens.infoColor.copy(alpha = 0.18f) else tokens.wellBg,
                                animationSpec = tween(if (noAnim) 0 else 180),
                                label = "metricBg"
                            )
                            val metricFg by animateColorAsState(
                                targetValue = if (active) tokens.infoColor else tokens.palette.onSurfaceVariant,
                                animationSpec = tween(if (noAnim) 0 else 180),
                                label = "metricFg"
                            )
                            val metricShape = tokens.adaptiveShape(10.dp)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .tactilePress(disabledByPerf = noAnim)
                                    .ironTonalControl(
                                        tokens = tokens,
                                        shape = metricShape,
                                        baseColor = metricBg,
                                        isAccent = active
                                    )
                                    .clip(metricShape)
                                    .clickable(role = Role.Tab) { metric = m }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = title,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = metricFg,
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
                        ),
                        modifier = Modifier.padding(horizontal = 18.dp)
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
                    val reveal = lineReveal.value

                    val animLineIdx by animateFloatAsState(
                        targetValue = safeIdx.toFloat(),
                        animationSpec = tween(if (noAnim) 0 else 220, easing = FastOutSlowInEasing),
                        label = "lineCrosshairGlide"
                    )

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .height(152.dp)
                            .pointerInput(points) {
                                detectTapGestures { offset ->
                                    if (points.size > 1 && size.width > 0) {
                                        val padX = 18.dp.toPx()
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
                        val padX = 18.dp.toPx()
                        val topPad = 18.dp.toPx()
                        val bottomPad = 18.dp.toPx()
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

                        val clipRight = if (reveal >= 0.995f) size.width else size.width * reveal.coerceIn(0.05f, 1f)
                        clipRect(right = clipRight) {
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
                                        listOf(
                                            lineColor.copy(alpha = 0.34f),
                                            lineColor.copy(alpha = 0.08f),
                                            Color.Transparent
                                        ),
                                        startY = topPad,
                                        endY = topPad + usableH
                                    )
                                )
                                if (!noGlow) {
                                    drawPath(
                                        path = linePath,
                                        color = lineColor.copy(alpha = 0.22f),
                                        style = Stroke(width = 6.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                    )
                                }
                                drawPath(
                                    path = linePath,
                                    color = lineColor,
                                    style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }

                            if (coords.isNotEmpty()) {
                                val lo = animLineIdx.toInt().coerceIn(0, coords.lastIndex)
                                val hi = (lo + 1).coerceIn(0, coords.lastIndex)
                                val frac = (animLineIdx - lo).coerceIn(0f, 1f)
                                val glideX = coords[lo].x + (coords[hi].x - coords[lo].x) * frac
                                val glideY = coords[lo].y + (coords[hi].y - coords[lo].y) * frac
                                drawLine(
                                    color = dotAccent.copy(alpha = 0.52f),
                                    start = Offset(glideX, glideY),
                                    end = Offset(glideX, topPad + usableH),
                                    strokeWidth = 1.4.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f))
                                )
                            }

                            coords.forEachIndexed { idx, c ->
                                val isSel = idx == safeIdx
                                if (isSel) {
                                    if (!noGlow) {
                                        val maxHalo = minOf(c.x, size.width - c.x, c.y, size.height - c.y).coerceAtLeast(1f) * 0.92f
                                        val haloR = minOf(15.dp.toPx(), maxHalo)
                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                colorStops = arrayOf(
                                                    0.0f to dotAccent.copy(alpha = 0.38f),
                                                    0.55f to dotAccent.copy(alpha = 0.14f),
                                                    1.0f to Color.Transparent
                                                ),
                                                center = c,
                                                radius = haloR
                                            ),
                                            radius = haloR,
                                            center = c
                                        )
                                    }
                                    drawCircle(
                                        color = dotAccent.copy(alpha = 0.32f),
                                        radius = 10.dp.toPx(),
                                        center = c
                                    )
                                }
                                drawCircle(
                                    color = if (isSel) dotAccent else lineColor,
                                    radius = if (isSel) 5.5.dp.toPx() else 3.8.dp.toPx(),
                                    center = c
                                )
                                if (isSel) {
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.85f),
                                        radius = 2.dp.toPx(),
                                        center = c
                                    )
                                }
                            }
                        }
                    }

                    val pt = points[safeIdx]
                    val primaryReadout = when {
                        isTimer -> GymModelHelpers.formatCompactDuration(pt.maxDurationSeconds, lang)
                        !usesWeight -> "${pt.maxReps} rep"
                        metric == StrengthChartMetric.EST_1RM -> "${GymModelHelpers.formatWeight(pt.est1RmKg)} kg (1RM)"
                        else -> "${GymModelHelpers.formatWeight(pt.maxWeightKg)} kg × ${pt.maxReps}"
                    }

                    val ptReadoutShape = tokens.adaptiveShape(12.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .ironTonalControl(
                                tokens = tokens,
                                shape = ptReadoutShape,
                                baseColor = tokens.wellBg,
                                isAccent = false
                            )
                            .border(1.dp, tokens.infoColor.copy(alpha = 0.28f), ptReadoutShape)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = GymModelHelpers.formatReadableDate(pt.dateKey, lang),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.palette.onSurfaceVariant
                        )
                        AnimatedMetricText(
                            text = primaryReadout,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tokens.infoColor
                        )
                    }

                    Column(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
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
}

@Composable
internal fun StatsDetailTogglePill(
    label: String,
    expanded: Boolean,
    noAnim: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        animationSpec = tween(if (noAnim) 0 else 180),
        label = "detailChevronRot"
    )
    val bg by animateColorAsState(
        targetValue = if (expanded) tokens.accentColor.copy(alpha = 0.16f) else tokens.wellBg,
        animationSpec = tween(if (noAnim) 0 else 180),
        label = "detailPillBg"
    )
    val fg by animateColorAsState(
        targetValue = if (expanded) tokens.accentTextColor else tokens.palette.onSurfaceVariant,
        animationSpec = tween(if (noAnim) 0 else 180),
        label = "detailPillFg"
    )

    val pillShape = tokens.adaptiveShape(999.dp)
    Row(
        modifier = modifier
            .heightIn(min = 38.dp)
            .tactilePress(disabledByPerf = noAnim)
            .ironTonalControl(
                tokens = tokens,
                shape = pillShape,
                baseColor = bg,
                isAccent = expanded
            )
            .clip(pillShape)
            .clickable(role = Role.Button) { onClick() }
            .padding(horizontal = 11.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = fg,
            maxLines = 1
        )
        ThemedIcon(
            icon = IronPulseIcon.CHEVRON_RIGHT,
            contentDescription = null,
            tint = fg,
            size = 14.dp,
            modifier = Modifier.graphicsLayer { rotationZ = rotation }
        )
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
        modifier = modifier.padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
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
        AnimatedMetricText(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accent
        )
    }
}

@Composable
internal fun EmptyAnalyticsNote(
    text: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .ironTonalControl(
                tokens = tokens,
                shape = tokens.adaptiveShape(14.dp),
                baseColor = tokens.wellBg,
                isAccent = false
            )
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
