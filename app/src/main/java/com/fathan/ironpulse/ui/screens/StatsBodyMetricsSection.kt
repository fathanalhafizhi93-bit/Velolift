package com.fathan.ironpulse.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import com.fathan.ironpulse.ui.theme.IronPulseIconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.model.AnalyticsPeriod
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.BodyMetricEntry
import com.fathan.ironpulse.model.BodyMetricKind
import com.fathan.ironpulse.model.BodyMetricSummary
import com.fathan.ironpulse.model.BodyMetricsEvaluator
import com.fathan.ironpulse.model.BodyTrainingProfile
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.ui.components.AnimatedMetricText
import com.fathan.ironpulse.ui.components.ConfirmDeleteDialog
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.PolishedEmptyStateCard
import com.fathan.ironpulse.ui.components.ThemedIcon
import com.fathan.ironpulse.ui.components.ThemedIronDialog
import com.fathan.ironpulse.ui.components.staggeredCardEntrance
import com.fathan.ironpulse.ui.components.tactilePress
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseOutlinedButton
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.theme.ironTonalControl
import kotlin.math.roundToInt

@Composable
fun StatsBodyMetricsContent(
    entries: List<BodyMetricEntry>,
    bodyProfile: BodyTrainingProfile,
    period: AnalyticsPeriod,
    todayDateKey: String,
    lang: AppLanguage,
    tabActive: Boolean,
    noAnim: Boolean,
    onSaveEntry: (BodyMetricEntry) -> Unit,
    onDeleteEntry: (String) -> Unit
) {
    val tokens = LocalIronPulseTokens.current

    var selectedKind by rememberSaveable { mutableStateOf(BodyMetricKind.WEIGHT) }
    var editingEntry by remember { mutableStateOf<BodyMetricEntry?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var pendingDeleteDateKey by remember { mutableStateOf<String?>(null) }

    val sortedEntries = remember(entries) { BodyMetricsEvaluator.sortedDescending(entries) }
    val summary = remember(entries, selectedKind, period, bodyProfile.safeHeightCm, todayDateKey) {
        BodyMetricsEvaluator.evaluateSummary(
            entries = entries,
            kind = selectedKind,
            period = period,
            profileHeightCm = bodyProfile.safeHeightCm,
            todayDateKey = todayDateKey
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stats_body_metrics_content")
    ) {
        val isWideBody = maxWidth >= 720.dp
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isWideBody) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .staggeredCardEntrance(2, active = tabActive, disabledByPerf = noAnim)
                                .ironGlassSurface(tokens)
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = lang.t("Pelacak Berat & Tubuh", "Body & Weight Tracker"),
                                        fontFamily = tokens.fontPack.displayFont,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = tokens.palette.onSurface
                                    )
                                    val subtitle = summary.daysSinceLastLog?.let { days ->
                                        if (days == 0) lang.t("Hari ini", "Today")
                                        else lang.t("${days}h lalu", "${days}d ago")
                                    } ?: lang.t("Belum ada data", "No logs yet")
                                    Text(
                                        text = subtitle,
                                        fontSize = 11.5.sp,
                                        color = tokens.mutedTextColor
                                    )
                                }

                                IronPulseButton(
                                    onClick = { showCreateDialog = true },
                                    shape = tokens.buttonShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = tokens.accentColor,
                                        contentColor = tokens.onAccentColor
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .tactilePress(disabledByPerf = noAnim)
                                        .testTag("body_metrics_add_btn")
                                ) {
                                    ThemedIcon(
                                        icon = IronPulseIcon.ADD,
                                        contentDescription = null,
                                        tint = tokens.onAccentColor,
                                        size = 16.dp
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = lang.t("Catat", "Log"),
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }

                            Column(modifier = Modifier.fillMaxWidth()) {
                                androidx.compose.material3.HorizontalDivider(color = tokens.dividerColor)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val latestText = summary.latestValue?.let {
                                        BodyMetricsEvaluator.formatValueWithUnit(it, selectedKind.unit)
                                    } ?: "-"
                                    val deltaText = summary.periodDelta?.let { d ->
                                        val sign = if (d > 0) "+" else ""
                                        "$sign${BodyMetricsEvaluator.formatValueWithUnit(d, selectedKind.unit)}"
                                    } ?: "-"
                                    val bmiText = summary.bmi?.let { b ->
                                        val cat = lang.t(summary.bmiCategoryId ?: "", summary.bmiCategoryEn ?: "")
                                        "$b ($cat)"
                                    } ?: "-"

                                    BodyKpiMiniStat(
                                        label = selectedKind.label(lang),
                                        value = latestText,
                                        accent = tokens.accentTextColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Box(modifier = Modifier.width(1.dp).height(26.dp).background(tokens.dividerColor))
                                    BodyKpiMiniStat(
                                        label = lang.t("Perubahan", "Delta"),
                                        value = deltaText,
                                        accent = if ((summary.periodDelta ?: 0.0) <= 0.0) tokens.infoColor else tokens.warningColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Box(modifier = Modifier.width(1.dp).height(26.dp).background(tokens.dividerColor))
                                    BodyKpiMiniStat(
                                        label = "BMI",
                                        value = bmiText,
                                        accent = tokens.successColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                androidx.compose.material3.HorizontalDivider(color = tokens.dividerColor)
                            }
                        }

                        LazyRow(
                            contentPadding = PaddingValues(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .staggeredCardEntrance(3, active = tabActive, disabledByPerf = noAnim)
                        ) {
                            items(BodyMetricKind.entries, key = { it.wireValue }) { kind ->
                                val selected = kind == selectedKind
                                val bg by animateColorAsState(
                                    targetValue = if (selected) tokens.accentColor else tokens.controlBg,
                                    animationSpec = tween(if (noAnim) 0 else 180),
                                    label = "bodyKindBgWide"
                                )
                                val fg by animateColorAsState(
                                    targetValue = if (selected) tokens.onAccentColor else tokens.palette.onSurfaceVariant,
                                    animationSpec = tween(if (noAnim) 0 else 180),
                                    label = "bodyKindFgWide"
                                )
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .tactilePress(disabledByPerf = noAnim)
                                        .clip(tokens.buttonShape)
                                        .background(bg)
                                        .border(
                                            1.dp,
                                            if (selected) tokens.accentColor else tokens.dividerColor,
                                            tokens.buttonShape
                                        )
                                        .clickable(role = Role.Tab) { selectedKind = kind }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .testTag("body_metric_kind_${kind.wireValue}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${kind.label(lang)} (${kind.unit})",
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = fg,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    BodyMetricsTrendChartCard(
                        summary = summary,
                        period = period,
                        lang = lang,
                        tabActive = tabActive,
                        noAnim = noAnim,
                        onOpenAdd = { showCreateDialog = true },
                        modifier = Modifier
                            .weight(1.1f)
                            .staggeredCardEntrance(4, active = tabActive, disabledByPerf = noAnim)
                    )
                }
            } else {
                // 1. Summary KPIs + Log CTA
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .staggeredCardEntrance(2, active = tabActive, disabledByPerf = noAnim)
                        .ironGlassSurface(tokens)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = lang.t("Pelacak Berat & Tubuh", "Body & Weight Tracker"),
                                fontFamily = tokens.fontPack.displayFont,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = tokens.palette.onSurface
                            )
                            val subtitle = summary.daysSinceLastLog?.let { days ->
                                if (days == 0) lang.t("Hari ini", "Today")
                                else lang.t("${days}h lalu", "${days}d ago")
                            } ?: lang.t("Belum ada data", "No logs yet")
                            Text(
                                text = subtitle,
                                fontSize = 11.5.sp,
                                color = tokens.mutedTextColor
                            )
                        }

                        IronPulseButton(
                            onClick = { showCreateDialog = true },
                            shape = tokens.buttonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tokens.accentColor,
                                contentColor = tokens.onAccentColor
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .tactilePress(disabledByPerf = noAnim)
                                .testTag("body_metrics_add_btn")
                        ) {
                            ThemedIcon(
                                icon = IronPulseIcon.ADD,
                                contentDescription = null,
                                tint = tokens.onAccentColor,
                                size = 16.dp
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = lang.t("Catat", "Log"),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    // 3 KPI tiles
                    Column(modifier = Modifier.fillMaxWidth()) {
                        androidx.compose.material3.HorizontalDivider(color = tokens.dividerColor)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val latestText = summary.latestValue?.let {
                                BodyMetricsEvaluator.formatValueWithUnit(it, selectedKind.unit)
                            } ?: "-"
                            val deltaText = summary.periodDelta?.let { d ->
                                val sign = if (d > 0) "+" else ""
                                "$sign${BodyMetricsEvaluator.formatValueWithUnit(d, selectedKind.unit)}"
                            } ?: "-"
                            val bmiText = summary.bmi?.let { b ->
                                val cat = lang.t(summary.bmiCategoryId ?: "", summary.bmiCategoryEn ?: "")
                                "$b ($cat)"
                            } ?: "-"

                            BodyKpiMiniStat(
                                label = selectedKind.label(lang),
                                value = latestText,
                                accent = tokens.accentTextColor,
                                modifier = Modifier.weight(1f)
                            )
                            Box(modifier = Modifier.width(1.dp).height(26.dp).background(tokens.dividerColor))
                            BodyKpiMiniStat(
                                label = lang.t("Perubahan", "Delta"),
                                value = deltaText,
                                accent = if ((summary.periodDelta ?: 0.0) <= 0.0) tokens.infoColor else tokens.warningColor,
                                modifier = Modifier.weight(1f)
                            )
                            Box(modifier = Modifier.width(1.dp).height(26.dp).background(tokens.dividerColor))
                            BodyKpiMiniStat(
                                label = "BMI",
                                value = bmiText,
                                accent = tokens.successColor,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        androidx.compose.material3.HorizontalDivider(color = tokens.dividerColor)
                    }
                }

                // 2. Metric Kind Chips
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredCardEntrance(3, active = tabActive, disabledByPerf = noAnim)
                ) {
                    items(BodyMetricKind.entries, key = { it.wireValue }) { kind ->
                        val selected = kind == selectedKind
                        val bg by animateColorAsState(
                            targetValue = if (selected) tokens.accentColor else tokens.controlBg,
                            animationSpec = tween(if (noAnim) 0 else 180),
                            label = "bodyKindBg"
                        )
                        val fg by animateColorAsState(
                            targetValue = if (selected) tokens.onAccentColor else tokens.palette.onSurfaceVariant,
                            animationSpec = tween(if (noAnim) 0 else 180),
                            label = "bodyKindFg"
                        )
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .tactilePress(disabledByPerf = noAnim)
                                .clip(tokens.buttonShape)
                                .background(bg)
                                .border(
                                    1.dp,
                                    if (selected) tokens.accentColor else tokens.dividerColor,
                                    tokens.buttonShape
                                )
                                .clickable(role = Role.Tab) { selectedKind = kind }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("body_metric_kind_${kind.wireValue}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${kind.label(lang)} (${kind.unit})",
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = fg,
                                maxLines = 1
                            )
                        }
                    }
                }

                // 3. Trend Chart Card (Raw + EMA)
                BodyMetricsTrendChartCard(
                    summary = summary,
                    period = period,
                    lang = lang,
                    tabActive = tabActive,
                    noAnim = noAnim,
                    onOpenAdd = { showCreateDialog = true },
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .staggeredCardEntrance(4, active = tabActive, disabledByPerf = noAnim)
                )
            }

        // 4. Chronological Check-In Logs
        if (sortedEntries.isEmpty()) {
            PolishedEmptyStateCard(
                icon = IronPulseIcon.PERSON,
                title = lang.t("Catat Progres Tubuh", "Track Body Metrics"),
                description = lang.t(
                    "Simpan berat badan dan ukuran tubuh berkala.",
                    "Log weight and body measurements periodically."
                ),
                accentTint = tokens.accentTextColor,
                actionLabel = lang.t("+ Catat Berat Pertama", "+ Log First Weight"),
                actionIcon = IronPulseIcon.ADD,
                actionTestTag = "body_metrics_empty_add_btn",
                onAction = { showCreateDialog = true },
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .staggeredCardEntrance(5, active = tabActive, disabledByPerf = noAnim)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .staggeredCardEntrance(5, active = tabActive, disabledByPerf = noAnim),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = lang.t("Riwayat Catatan Tubuh (${sortedEntries.size})", "Body Log History (${sortedEntries.size})"),
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.palette.onSurface,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                sortedEntries.forEach { entry ->
                    BodyMetricHistoryRowCard(
                        entry = entry,
                        lang = lang,
                        onEdit = { editingEntry = entry },
                        onDelete = { pendingDeleteDateKey = entry.dateKey }
                    )
                }
            }
        }
        }
    }

    if (showCreateDialog) {
        val defaultWeight = sortedEntries.firstOrNull()?.weightKg ?: bodyProfile.safeWeightKg
        BodyMetricEntryDialog(
            initialEntry = null,
            defaultDateKey = todayDateKey,
            defaultWeightKg = defaultWeight,
            lang = lang,
            onSave = { entry ->
                onSaveEntry(entry)
                showCreateDialog = false
            },
            onDismiss = { showCreateDialog = false }
        )
    }

    editingEntry?.let { current ->
        BodyMetricEntryDialog(
            initialEntry = current,
            defaultDateKey = current.dateKey,
            defaultWeightKg = current.weightKg,
            lang = lang,
            onSave = { updated ->
                onSaveEntry(updated)
                editingEntry = null
            },
            onDismiss = { editingEntry = null }
        )
    }

    pendingDeleteDateKey?.let { dateKey ->
        ConfirmDeleteDialog(
            title = lang.t("Hapus Catatan Tubuh?", "Delete Body Check-In?"),
            message = lang.t(
                "Catatan tanggal ${GymModelHelpers.formatReadableDate(dateKey, lang)} akan dihapus permanen.",
                "Entry for ${GymModelHelpers.formatReadableDate(dateKey, lang)} will be removed permanently."
            ),
            confirmLabel = lang.t("Hapus", "Delete"),
            cancelLabel = lang.t("Batal", "Cancel"),
            onConfirm = {
                onDeleteEntry(dateKey)
                pendingDeleteDateKey = null
            },
            onDismiss = { pendingDeleteDateKey = null }
        )
    }
}

@Composable
private fun BodyMetricsTrendChartCard(
    summary: BodyMetricSummary,
    period: AnalyticsPeriod,
    lang: AppLanguage,
    tabActive: Boolean,
    noAnim: Boolean,
    onOpenAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val points = summary.points
    var selectedIdx by remember(points) {
        mutableIntStateOf((points.size - 1).coerceAtLeast(0))
    }
    val reveal = remember { Animatable(if (noAnim) 1f else 0f) }

    LaunchedEffect(points, summary.kind, period, noAnim, tabActive) {
        if (!tabActive) return@LaunchedEffect
        if (noAnim) {
            reveal.snapTo(1f)
        } else {
            reveal.snapTo(0f)
            reveal.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens)
            .animateContentSize(animationSpec = tween(if (noAnim) 0 else 200))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${lang.t("Tren", "Trend")}: ${summary.kind.label(lang)}",
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.palette.onSurface
                )
                Text(
                    text = "${period.label(lang)} · ${lang.t("EMA & titik data", "EMA & raw points")}",
                    fontSize = 11.sp,
                    color = tokens.mutedTextColor
                )
            }
        }

        if (points.isEmpty()) {
            val emptyChartShape = tokens.cardShape
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(emptyChartShape)
                    .background(tokens.wellBg)
                    .border(1.dp, tokens.dividerColor, emptyChartShape)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = lang.t(
                            "Belum ada data ${summary.kind.label(lang)} pada periode ini.",
                            "No ${summary.kind.label(lang)} entries in this period yet."
                        ),
                        fontSize = 12.5.sp,
                        color = tokens.mutedTextColor
                    )
                    IronPulseTonalSurface(
                        onClick = onOpenAdd,
                        shape = tokens.buttonShape,
                        baseColor = tokens.accentColor.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, tokens.accentColor.copy(alpha = 0.40f)),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = lang.t("+ Tambah Pengukuran", "+ Add Measurement"),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = tokens.accentTextColor
                            )
                        }
                    }
                }
            }
        } else {
            val safeIdx = selectedIdx.coerceIn(0, points.lastIndex)
            val allVals = points.flatMap { listOf(it.rawValue, it.emaValue) }
            val rawMin = allVals.minOrNull() ?: 0.0
            val rawMax = allVals.maxOrNull() ?: 1.0
            val span = (rawMax - rawMin).coerceAtLeast(2.0)
            val minBound = rawMin - span * 0.15
            val maxBound = rawMax + span * 0.15
            val range = (maxBound - minBound).coerceAtLeast(1.0)

            val accent = tokens.accentColor
            val rawDotColor = tokens.infoColor
            val gridColor = tokens.dividerColor
            val progress = reveal.value

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .pointerInput(points) {
                        detectTapGestures { offset ->
                            if (points.isNotEmpty() && size.width > 0) {
                                val pad = 16.dp.toPx()
                                val usableW = (size.width.toFloat() - pad * 2f).coerceAtLeast(1f)
                                if (points.size == 1) {
                                    selectedIdx = 0
                                } else {
                                    val stepX = usableW / (points.size - 1)
                                    val idx = ((offset.x - pad) / stepX).roundToInt().coerceIn(0, points.lastIndex)
                                    selectedIdx = idx
                                }
                            }
                        }
                    }
                    .testTag("body_metrics_chart")
            ) {
                val padX = 16.dp.toPx()
                val padY = 14.dp.toPx()
                val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
                val usableH = (size.height - padY * 2f).coerceAtLeast(12f)

                for (step in 0..2) {
                    val y = padY + usableH * (step / 2f)
                    drawLine(
                        color = gridColor,
                        start = Offset(padX, y),
                        end = Offset(size.width - padX, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                fun xForIndex(i: Int): Float = if (points.size <= 1) {
                    padX + usableW * 0.5f
                } else {
                    padX + usableW * (i.toFloat() / (points.size - 1))
                }

                fun yForValue(v: Double): Float {
                    val ratio = ((v - minBound) / range).toFloat().coerceIn(0f, 1f)
                    return padY + usableH * (1f - ratio)
                }

                val emaOffsets = points.mapIndexed { i, pt -> Offset(xForIndex(i), yForValue(pt.emaValue)) }
                val rawOffsets = points.mapIndexed { i, pt -> Offset(xForIndex(i), yForValue(pt.rawValue)) }

                // Crosshair for inspected point
                val selX = emaOffsets[safeIdx].x
                drawLine(
                    color = accent.copy(alpha = 0.35f),
                    start = Offset(selX, padY),
                    end = Offset(selX, padY + usableH),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f))
                )

                if (emaOffsets.size >= 2) {
                    val linePath = Path().apply {
                        moveTo(emaOffsets.first().x, emaOffsets.first().y)
                        for (i in 1 until emaOffsets.size) {
                            val prev = emaOffsets[i - 1]
                            val cur = emaOffsets[i]
                            val midX = (prev.x + cur.x) * 0.5f
                            cubicTo(midX, prev.y, midX, cur.y, cur.x, cur.y)
                        }
                    }
                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(emaOffsets.last().x, padY + usableH)
                        lineTo(emaOffsets.first().x, padY + usableH)
                        close()
                    }
                    clipRect(right = padX + usableW * progress + 12.dp.toPx()) {
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    accent.copy(alpha = 0.14f),
                                    accent.copy(alpha = 0.02f)
                                ),
                                startY = padY,
                                endY = padY + usableH
                            )
                        )
                        drawPath(
                            path = linePath,
                            color = accent,
                            style = Stroke(
                                width = 2.5.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }

                // Draw raw dots + highlight selected point
                rawOffsets.forEachIndexed { i, pt ->
                    val isSel = i == safeIdx
                    drawCircle(
                        color = rawDotColor.copy(alpha = if (isSel) 1f else 0.70f),
                        radius = if (isSel) 4.5.dp.toPx() else 3.dp.toPx(),
                        center = pt
                    )
                    if (isSel) {
                        drawCircle(
                            color = accent,
                            radius = 5.5.dp.toPx(),
                            center = emaOffsets[i]
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 2.2.dp.toPx(),
                            center = emaOffsets[i]
                        )
                    }
                }
            }

            val activePt = points[safeIdx]
            val activePtShape = tokens.buttonShape
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(activePtShape)
                    .background(tokens.wellBg)
                    .border(1.dp, tokens.dividerColor, activePtShape)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = GymModelHelpers.formatReadableDate(activePt.dateKey, lang),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.palette.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${lang.t("Asli", "Raw")}: ${BodyMetricsEvaluator.formatValueWithUnit(activePt.rawValue, summary.kind.unit)}",
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.infoColor
                    )
                    AnimatedMetricText(
                        text = "EMA ${BodyMetricsEvaluator.formatValueWithUnit(activePt.emaValue, summary.kind.unit)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.accentTextColor
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BodyMetricHistoryRowCard(
    entry: BodyMetricEntry,
    lang: AppLanguage,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val optionalTags = remember(entry, lang) {
        buildList {
            entry.waistCm?.let { add("${lang.t("Pinggang", "Waist")} ${BodyMetricsEvaluator.formatValueWithUnit(it, "cm")}") }
            entry.chestCm?.let { add("${lang.t("Dada", "Chest")} ${BodyMetricsEvaluator.formatValueWithUnit(it, "cm")}") }
            entry.armCm?.let { add("${lang.t("Lengan", "Arm")} ${BodyMetricsEvaluator.formatValueWithUnit(it, "cm")}") }
            entry.thighCm?.let { add("${lang.t("Paha", "Thigh")} ${BodyMetricsEvaluator.formatValueWithUnit(it, "cm")}") }
            entry.bodyFatPct?.let { add("${lang.t("Lemak", "BF")} ${BodyMetricsEvaluator.formatValueWithUnit(it, "%")}") }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (tokens.performance.noAnimations) Modifier else Modifier.animateContentSize(tween(200)))
            .ironGlassSurface(tokens, subtle = true)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("body_metric_entry_${entry.dateKey}"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = BodyMetricsEvaluator.formatValueWithUnit(entry.weightKg, "kg"),
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.palette.onSurface
                )
                Text(
                    text = GymModelHelpers.formatReadableDate(entry.dateKey, lang),
                    fontSize = 11.5.sp,
                    color = tokens.mutedTextColor
                )
            }

            IronPulseIconButton(
                onClick = onEdit,
                modifier = Modifier.testTag("body_metric_edit_${entry.dateKey}")
            ) {
                ThemedIcon(
                    icon = IronPulseIcon.EDIT,
                    contentDescription = lang.t("Ubah catatan", "Edit entry"),
                    tint = tokens.accentTextColor,
                    size = 18.dp
                )
            }
            IronPulseIconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("body_metric_delete_${entry.dateKey}")
            ) {
                ThemedIcon(
                    icon = IronPulseIcon.DELETE,
                    contentDescription = lang.t("Hapus catatan", "Delete entry"),
                    tint = tokens.dangerColor,
                    size = 18.dp
                )
            }
        }

        if (optionalTags.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                optionalTags.forEach { tag ->
                    val tagShape = tokens.adaptiveShape(6.dp)
                    Box(
                        modifier = Modifier
                            .clip(tagShape)
                            .background(tokens.wellBg)
                            .border(1.dp, tokens.dividerColor, tagShape)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = tag,
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 11.sp,
                            color = tokens.palette.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (entry.note.isNotBlank()) {
            Text(
                text = entry.note,
                fontSize = 12.sp,
                color = tokens.mutedTextColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BodyMetricEntryDialog(
    initialEntry: BodyMetricEntry?,
    defaultDateKey: String,
    defaultWeightKg: Double,
    lang: AppLanguage,
    onSave: (BodyMetricEntry) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations
    val isEditing = initialEntry != null

    var dateKey by remember { mutableStateOf(initialEntry?.dateKey ?: defaultDateKey) }
    var weightText by remember {
        mutableStateOf(
            GymModelHelpers.formatWeight(initialEntry?.weightKg ?: defaultWeightKg)
        )
    }
    var waistText by remember { mutableStateOf(initialEntry?.waistCm?.let { GymModelHelpers.formatWeight(it) }.orEmpty()) }
    var chestText by remember { mutableStateOf(initialEntry?.chestCm?.let { GymModelHelpers.formatWeight(it) }.orEmpty()) }
    var armText by remember { mutableStateOf(initialEntry?.armCm?.let { GymModelHelpers.formatWeight(it) }.orEmpty()) }
    var thighText by remember { mutableStateOf(initialEntry?.thighCm?.let { GymModelHelpers.formatWeight(it) }.orEmpty()) }
    var bodyFatText by remember { mutableStateOf(initialEntry?.bodyFatPct?.let { GymModelHelpers.formatWeight(it) }.orEmpty()) }
    var noteText by remember { mutableStateOf(initialEntry?.note.orEmpty()) }
    var showOptional by remember {
        mutableStateOf(
            initialEntry != null && (
                initialEntry.waistCm != null ||
                    initialEntry.chestCm != null ||
                    initialEntry.armCm != null ||
                    initialEntry.thighCm != null ||
                    initialEntry.bodyFatPct != null ||
                    initialEntry.note.isNotBlank()
                )
        )
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    ThemedIronDialog(
        onDismissRequest = onDismiss,
        maxWidth = 460.dp,
        scrollable = true,
        borderOverride = tokens.accentColor.copy(alpha = 0.45f),
        modifier = Modifier.testTag("body_metric_entry_dialog"),
        title = {
            Text(
                text = if (isEditing) {
                    lang.t("Ubah Ukuran Tubuh", "Edit Body Check-In")
                } else {
                    lang.t("Catat Berat & Ukuran Tubuh", "Log Weight & Body Metrics")
                },
                fontFamily = tokens.fontPack.displayFont,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = tokens.palette.onSurface
            )
        },
        actions = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IronPulseOutlinedButton(
                    onClick = onDismiss,
                    shape = tokens.buttonShape,
                    border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(lang.t("Batal", "Cancel"), color = tokens.palette.onSurface)
                }
                IronPulseButton(
                    onClick = {
                        val trimmedDate = dateKey.trim()
                        val parsedWeight = weightText.replace(',', '.').toDoubleOrNull()
                        if (!BodyMetricsEvaluator.isValidDateKey(trimmedDate)) {
                            validationError = lang.t(
                                "Format tanggal harus YYYY-MM-DD (misal $defaultDateKey).",
                                "Date must use YYYY-MM-DD format (e.g. $defaultDateKey)."
                            )
                            return@IronPulseButton
                        }
                        if (parsedWeight == null || parsedWeight !in 25.0..300.0) {
                            validationError = lang.t(
                                "Berat badan harus di antara 25–300 kg.",
                                "Body weight must be between 25–300 kg."
                            )
                            return@IronPulseButton
                        }
                        onSave(
                            BodyMetricEntry(
                                userId = initialEntry?.userId.orEmpty(),
                                dateKey = trimmedDate,
                                weightKg = parsedWeight,
                                waistCm = waistText.replace(',', '.').toDoubleOrNull()?.takeIf { it in 15.0..250.0 },
                                chestCm = chestText.replace(',', '.').toDoubleOrNull()?.takeIf { it in 15.0..250.0 },
                                armCm = armText.replace(',', '.').toDoubleOrNull()?.takeIf { it in 15.0..250.0 },
                                thighCm = thighText.replace(',', '.').toDoubleOrNull()?.takeIf { it in 15.0..250.0 },
                                bodyFatPct = bodyFatText.replace(',', '.').toDoubleOrNull()?.takeIf { it in 2.0..70.0 },
                                note = noteText.trim().take(200),
                                serverCreatedAtMs = initialEntry?.serverCreatedAtMs ?: 0L,
                                serverUpdatedAtMs = initialEntry?.serverUpdatedAtMs ?: 0L
                            )
                        )
                    },
                    shape = tokens.buttonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.accentColor,
                        contentColor = tokens.onAccentColor
                    ),
                    modifier = Modifier
                        .weight(1.3f)
                        .heightIn(min = 48.dp)
                        .tactilePress(disabledByPerf = noAnim)
                        .testTag("body_metric_save_btn")
                ) {
                    Text(
                        text = lang.t("Simpan", "Save"),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (isEditing) {
                Text(
                    text = "${lang.t("Tanggal", "Date")}: ${GymModelHelpers.formatReadableDate(dateKey, lang)}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.accentTextColor
                )
            } else {
                OutlinedTextField(
                    value = dateKey,
                    onValueChange = {
                        dateKey = it
                        validationError = null
                    },
                    label = { Text(lang.t("Tanggal (YYYY-MM-DD)", "Date (YYYY-MM-DD)")) },
                    singleLine = true,
                    shape = tokens.inputShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tokens.accentColor,
                        unfocusedBorderColor = tokens.subtleBorderColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("body_metric_date_input")
                )
            }

            OutlinedTextField(
                value = weightText,
                onValueChange = {
                    weightText = it
                    validationError = null
                },
                label = { Text(lang.t("Berat Badan (kg) *", "Body Weight (kg) *")) },
                singleLine = true,
                shape = tokens.inputShape,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = tokens.accentColor,
                    unfocusedBorderColor = tokens.subtleBorderColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("body_metric_weight_input")
            )

            IronPulseTonalSurface(
                onClick = { showOptional = !showOptional },
                shape = tokens.buttonShape,
                baseColor = tokens.wellBg,
                border = BorderStroke(1.dp, tokens.dividerColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("body_metric_optional_toggle")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = lang.t(
                            "Lingkar Tubuh, % Lemak & Catatan (Opsional)",
                            "Circumferences, Body Fat & Note (Optional)"
                        ),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.palette.onSurfaceVariant
                    )
                    ThemedIcon(
                        icon = if (showOptional) IronPulseIcon.EXPAND_LESS else IronPulseIcon.EXPAND_MORE,
                        contentDescription = null,
                        tint = tokens.accentTextColor,
                        size = 18.dp
                    )
                }
            }

            AnimatedVisibility(visible = showOptional) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricNumberField(
                            value = waistText,
                            onValueChange = { waistText = it },
                            label = lang.t("Pinggang (cm)", "Waist (cm)"),
                            modifier = Modifier.weight(1f).testTag("body_metric_waist_input")
                        )
                        MetricNumberField(
                            value = chestText,
                            onValueChange = { chestText = it },
                            label = lang.t("Dada (cm)", "Chest (cm)"),
                            modifier = Modifier.weight(1f).testTag("body_metric_chest_input")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricNumberField(
                            value = armText,
                            onValueChange = { armText = it },
                            label = lang.t("Lengan (cm)", "Arm (cm)"),
                            modifier = Modifier.weight(1f).testTag("body_metric_arm_input")
                        )
                        MetricNumberField(
                            value = thighText,
                            onValueChange = { thighText = it },
                            label = lang.t("Paha (cm)", "Thigh (cm)"),
                            modifier = Modifier.weight(1f).testTag("body_metric_thigh_input")
                        )
                    }
                    MetricNumberField(
                        value = bodyFatText,
                        onValueChange = { bodyFatText = it },
                        label = lang.t("Persentase Lemak (%)", "Body Fat (%)"),
                        modifier = Modifier.fillMaxWidth().testTag("body_metric_bf_input")
                    )
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it.take(200) },
                        label = { Text(lang.t("Catatan singkat", "Short note")) },
                        maxLines = 2,
                        shape = tokens.inputShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = tokens.accentColor,
                            unfocusedBorderColor = tokens.subtleBorderColor
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("body_metric_note_input")
                    )
                }
            }

            validationError?.let { err ->
                Text(
                    text = err,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.dangerColor
                )
            }
        }
    }
}

@Composable
private fun MetricNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        shape = tokens.inputShape,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = tokens.accentColor,
            unfocusedBorderColor = tokens.subtleBorderColor
        ),
        modifier = modifier
    )
}

@Composable
private fun BodyKpiMiniStat(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        AnimatedMetricText(
            text = value,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accent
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
