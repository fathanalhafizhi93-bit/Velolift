package com.fathan.ironpulse.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.ExerciseTrackingMode
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.MonthlyMedalEvaluator
import com.fathan.ironpulse.model.WorkoutAnalyticsEvaluator
import com.fathan.ironpulse.model.WorkoutIntegrityEvaluator
import com.fathan.ironpulse.model.WorkoutLog
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.IronPulseMotion
import com.fathan.ironpulse.ui.components.MonthlyMedalShowcaseCard
import com.fathan.ironpulse.ui.components.ThemedIcon
import com.fathan.ironpulse.ui.components.TutorialSpotlightTarget
import com.fathan.ironpulse.ui.components.staggeredCardEntrance
import com.fathan.ironpulse.ui.components.tactilePress
import com.fathan.ironpulse.ui.components.tutorialSpotlightTarget
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.LocalTabActive
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.theme.ironTonalControl
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fathan.ironpulse.ui.viewmodel.IronPulseUiState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class CalendarDayCell(
    val dayOfMonth: Int,
    val dateKey: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HistoryScreen(
    state: IronPulseUiState,
    contentPadding: PaddingValues,
    onStartTodayWorkout: () -> Unit,
    listState: LazyListState = rememberLazyListState(),
    landingBurstTick: Int = 0,
    liveSessionElapsedSecondsFlow: StateFlow<Int>? = null,
    onMedalSlotPositioned: (Offset) -> Unit = {}
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val tabActive = LocalTabActive.current
    val todayCal = remember(state.todayDateKey) { parseDateKeyToCalendar(state.todayDateKey) }
    val currentYear = todayCal.get(Calendar.YEAR)
    val currentMonth = todayCal.get(Calendar.MONTH)

    var viewYear by remember(currentYear, currentMonth) { mutableIntStateOf(currentYear) }
    var viewMonth by remember(currentYear, currentMonth) { mutableIntStateOf(currentMonth) }
    var selectedDateKey by remember(state.todayDateKey) { mutableStateOf(state.todayDateKey) }
    val isViewingCurrentMonth = viewYear == currentYear && viewMonth == currentMonth
    val liveElapsedMinuteFlow = remember(liveSessionElapsedSecondsFlow) {
        liveSessionElapsedSecondsFlow?.map { (it / 60) * 60 }?.distinctUntilChanged()
    }
    val liveElapsedSec = if (tabActive && isViewingCurrentMonth && liveElapsedMinuteFlow != null) {
        liveElapsedMinuteFlow.collectAsStateWithLifecycle(initialValue = state.liveSessionElapsedSeconds).value
    } else {
        state.liveSessionElapsedSeconds
    }

    val mergedLogs = remember(state.workoutHistory, state.todayLog) {
        WorkoutAnalyticsEvaluator.mergeWorkoutLogs(state.workoutHistory, state.todayLog)
    }

    val logsByDate = remember(mergedLogs) {
        mergedLogs.associateBy { it.dateKey }
    }

    val monthPrefix = remember(viewYear, viewMonth) {
        String.format(Locale.US, "%04d-%02d", viewYear, viewMonth + 1)
    }

    val completedSessions = remember(mergedLogs) {
        mergedLogs.count { log ->
            log.completed || log.entries.any { entry -> entry.sets.any { it.completed } }
        }
    }
    val weeklyStreak = state.weeklyStreak
    val monthlyVolumeKg = remember(mergedLogs, monthPrefix) {
        mergedLogs
            .filter { it.dateKey.startsWith(monthPrefix) }
            .sumOf { log ->
                log.entries.filter { it.usesWeight && it.trackingMode == ExerciseTrackingMode.REPS }
                    .sumOf { entry ->
                        entry.sets.filter { it.completed }.sumOf { it.weightKg * it.reps }
                    }
            }
    }
    val formattedMonthlyVolume = remember(monthlyVolumeKg) {
        when {
            monthlyVolumeKg >= 1000.0 -> String.format(Locale.US, "%.1ft", monthlyVolumeKg / 1000.0)
            else -> "${NumberFormat.getNumberInstance(Locale.US).format(monthlyVolumeKg.toInt())} kg"
        }
    }

    val monthTitle = remember(viewYear, viewMonth, lang) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, viewYear)
            set(Calendar.MONTH, viewMonth)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val loc = if (lang == AppLanguage.EN) Locale.US else Locale.forLanguageTag("id-ID")
        SimpleDateFormat("MMMM yyyy", loc).format(cal.time)
    }

    val viewedMonthMedal = remember(
        monthPrefix,
        mergedLogs,
        state.currentMonthMedal,
        state.todayDateKey,
        liveElapsedSec
    ) {
        val vmMedal = state.currentMonthMedal
        if (vmMedal != null && vmMedal.monthKey == monthPrefix && liveElapsedSec == 0) {
            vmMedal
        } else {
            MonthlyMedalEvaluator.summarizeMonth(
                monthKey = monthPrefix,
                logs = mergedLogs,
                todayDateKey = state.todayDateKey,
                liveTodayElapsedSec = liveElapsedSec
            )
        }
    }

    val archiveMedals = remember(mergedLogs, state.todayDateKey, liveElapsedSec) {
        MonthlyMedalEvaluator.earnedMonthlyMedalsArchive(
            logs = mergedLogs,
            todayDateKey = state.todayDateKey,
            liveTodayElapsedSec = liveElapsedSec
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 16.dp,
                bottom = contentPadding.calculateBottomPadding() + 92.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
        ) {
        // 0. Top Monthly Medal Showcase (always at very top of History tab)
        item(key = "history_monthly_medal", contentType = "monthly_medal") {
            MonthlyMedalShowcaseCard(
                summary = viewedMonthMedal,
                monthTitle = monthTitle,
                archiveMedals = archiveMedals,
                landingBurstTick = landingBurstTick,
                onSelectArchiveMonth = { ym ->
                    val parts = ym.split("-")
                    val y = parts.getOrNull(0)?.toIntOrNull()
                    val m = parts.getOrNull(1)?.toIntOrNull()?.minus(1)
                    if (y != null && m != null && m in 0..11) {
                        viewYear = y
                        viewMonth = m
                    }
                },
                onMedalSlotPositioned = onMedalSlotPositioned,
                modifier = Modifier.staggeredCardEntrance(0, active = tabActive, disabledByPerf = noAnim)
            )
        }

        // Loading skeleton vs KPI & Calendar
        if (state.historyLoading && state.workoutHistory.isEmpty()) {
            item(key = "history_loading", contentType = "loading") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredCardEntrance(2, active = tabActive, disabledByPerf = noAnim)
                        .ironGlassSurface(tokens)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    repeat(3) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .ironTonalControl(
                                    tokens = tokens,
                                    shape = RoundedCornerShape(12.dp),
                                    baseColor = tokens.subtleChipBg,
                                    isAccent = false
                                )
                        )
                    }
                }
            }
        } else {
            // Unified 3-column KPI Summary Strip
            item(key = "history_kpis", contentType = "kpis") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredCardEntrance(2, active = tabActive, disabledByPerf = noAnim)
                        .ironGlassSurface(tokens)
                        .padding(horizontal = 10.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HistoryKpiColumn(
                        icon = IronPulseIcon.CHECK_CIRCLE,
                        label = lang.t("Sesi Selesai", "Sessions"),
                        value = "$completedSessions",
                        accent = tokens.accentTextColor,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(38.dp)
                            .background(tokens.dividerColor)
                    )
                    HistoryKpiColumn(
                        icon = IronPulseIcon.FLAME,
                        label = lang.t("Streak Mgg", "Wk Streak"),
                        value = "$weeklyStreak${lang.t("m", "w")}",
                        accent = tokens.warningColor,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(38.dp)
                            .background(tokens.dividerColor)
                    )
                    HistoryKpiColumn(
                        icon = IronPulseIcon.EXERCISES,
                        label = lang.t("Vol. Bulan", "Mo. Vol"),
                        value = formattedMonthlyVolume,
                        accent = tokens.infoColor,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Interactive Month Calendar Card
            item(key = "history_calendar", contentType = "calendar") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredCardEntrance(3, active = tabActive, disabledByPerf = noAnim)
                        .tutorialSpotlightTarget(TutorialSpotlightTarget.HISTORY_CALENDAR)
                        .ironGlassSurface(tokens)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                if (viewMonth == 0) {
                                    viewMonth = 11
                                    viewYear -= 1
                                } else {
                                    viewMonth -= 1
                                }
                            },
                            modifier = Modifier.tactilePress(disabledByPerf = noAnim)
                        ) {
                            ThemedIcon(IronPulseIcon.CHEVRON_LEFT, contentDescription = "Prev", tint = tokens.palette.onSurface, size = 20.dp)
                        }

                        val monthKeyInt = viewYear * 12 + viewMonth
                        AnimatedContent(
                            targetState = monthKeyInt,
                            transitionSpec = {
                                if (noAnim) {
                                    EnterTransition.None togetherWith ExitTransition.None
                                } else {
                                    val dir = if (targetState >= initialState) 1 else -1
                                    (slideInHorizontally(tween(IronPulseMotion.DURATION_FAST_MS)) { it / 3 * dir } +
                                        fadeIn(tween(IronPulseMotion.DURATION_FAST_MS)))
                                        .togetherWith(
                                            slideOutHorizontally(tween(IronPulseMotion.DURATION_FAST_MS)) { -it / 3 * dir } +
                                                fadeOut(tween(IronPulseMotion.DURATION_FAST_MS / 2))
                                        )
                                }
                            },
                            label = "historyMonthTitle"
                        ) { _ ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = monthTitle,
                                    fontFamily = tokens.fontPack.displayFont,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = tokens.palette.onSurface
                                )
                                if (!isViewingCurrentMonth) {
                                    Text(
                                        text = lang.t("Kembali ke Bulan Ini", "Back to This Month"),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tokens.accentTextColor,
                                        modifier = Modifier
                                            .tactilePress(disabledByPerf = noAnim)
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable {
                                                viewYear = currentYear
                                                viewMonth = currentMonth
                                                selectedDateKey = state.todayDateKey
                                            }
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = {
                                if (viewMonth == 11) {
                                    viewMonth = 0
                                    viewYear += 1
                                } else {
                                    viewMonth += 1
                                }
                            },
                            modifier = Modifier.tactilePress(disabledByPerf = noAnim)
                        ) {
                            ThemedIcon(IronPulseIcon.CHEVRON_RIGHT, contentDescription = "Next", tint = tokens.palette.onSurface, size = 20.dp)
                        }
                    }

                    // Weekday Headers (Mon..Sun)
                    Row(modifier = Modifier.fillMaxWidth()) {
                        DayKey.entries.forEach { dk ->
                            Text(
                                text = dk.shortLabel(lang),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = tokens.palette.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Calendar Grid (Chunked in rows of 7) with directional month transition
                    val gridMonthKeyInt = viewYear * 12 + viewMonth
                    AnimatedContent(
                        targetState = gridMonthKeyInt,
                        transitionSpec = {
                            if (noAnim) {
                                EnterTransition.None togetherWith ExitTransition.None
                            } else {
                                val dir = if (targetState >= initialState) 1 else -1
                                (slideInHorizontally(tween(IronPulseMotion.DURATION_STANDARD_MS)) { it / 4 * dir } +
                                    fadeIn(tween(IronPulseMotion.DURATION_STANDARD_MS)))
                                    .togetherWith(
                                        slideOutHorizontally(tween(IronPulseMotion.DURATION_STANDARD_MS)) { -it / 4 * dir } +
                                            fadeOut(tween(IronPulseMotion.DURATION_FAST_MS))
                                    )
                            }
                        },
                        label = "historyCalendarGrid"
                    ) { targetKey ->
                        val targetYear = targetKey / 12
                        val targetMonth = targetKey % 12
                        val targetCells = remember(targetYear, targetMonth) { buildMonthGrid(targetYear, targetMonth) }
                        val rows = targetCells.chunked(7)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            rows.forEach { week ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    week.forEach { cell ->
                                        if (cell == null) {
                                            Box(modifier = Modifier.weight(1f).aspectRatio(1f))
                                        } else {
                                            val log = logsByDate[cell.dateKey]
                                            val doneSets = log?.entries?.sumOf { e -> e.sets.count { it.completed } } ?: 0
                                            val dayVerif = viewedMonthMedal.dayVerifications[cell.dateKey]
                                            val isMedalVerified = dayVerif?.isVerified == true
                                            val isShortLog = log != null && !isMedalVerified && doneSets > 0
                                            val isToday = cell.dateKey == state.todayDateKey
                                            val isSelected = cell.dateKey == selectedDateKey

                                            val targetBg = when {
                                                isMedalVerified -> tokens.accentColor.copy(alpha = if (tokens.isLightTheme) 0.16f else 0.22f)
                                                isShortLog -> tokens.infoColor.copy(alpha = 0.16f)
                                                isToday -> tokens.subtleChipBg
                                                else -> tokens.wellBg
                                            }
                                            val targetBorder = when {
                                                isSelected -> tokens.accentColor
                                                isToday -> tokens.palette.onSurface.copy(alpha = 0.42f)
                                                isMedalVerified -> tokens.accentColor.copy(alpha = 0.45f)
                                                isShortLog -> tokens.infoColor.copy(alpha = 0.40f)
                                                else -> Color.Transparent
                                            }
                                            val animatedBg by animateColorAsState(
                                                targetValue = targetBg,
                                                animationSpec = tween(if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                                                label = "calBg_${cell.dateKey}"
                                            )
                                            val animatedBorder by animateColorAsState(
                                                targetValue = targetBorder,
                                                animationSpec = tween(if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                                                label = "calBorder_${cell.dateKey}"
                                            )

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1f)
                                                    .tactilePress(pressedScale = 0.90f, disabledByPerf = noAnim)
                                                    .ironTonalControl(
                                                        tokens = tokens,
                                                        shape = RoundedCornerShape(12.dp),
                                                        baseColor = animatedBg,
                                                        isAccent = isMedalVerified
                                                    )
                                                    .then(
                                                        if (animatedBorder.alpha > 0.01f) {
                                                            Modifier.border(if (isSelected) 2.dp else 1.dp, animatedBorder, RoundedCornerShape(12.dp))
                                                        } else {
                                                            Modifier
                                                        }
                                                    )
                                                    .clickable { selectedDateKey = cell.dateKey },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(
                                                        text = "${cell.dayOfMonth}",
                                                        fontFamily = tokens.fontPack.monoFont,
                                                        fontSize = 13.sp,
                                                        fontWeight = if (isSelected || isToday || isMedalVerified) FontWeight.ExtraBold else FontWeight.Medium,
                                                        color = when {
                                                            isMedalVerified -> tokens.accentTextColor
                                                            isShortLog -> tokens.infoColor
                                                            else -> tokens.palette.onSurface
                                                        }
                                                    )
                                                    if (isMedalVerified || isShortLog) {
                                                        Spacer(modifier = Modifier.height(2.dp))
                                                        Box(
                                                            modifier = Modifier
                                                                .size(5.dp)
                                                                .clip(CircleShape)
                                                                .background(if (isMedalVerified) tokens.accentColor else tokens.infoColor)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Legend Row
                    HorizontalDivider(color = tokens.dividerColor)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CalendarLegendItem(tokens.accentTextColor, lang.t("Sah Medali", "Medal Verified"))
                        CalendarLegendItem(tokens.infoColor, lang.t("Log Singkat", "Short Log"))
                        CalendarLegendItem(tokens.palette.onSurface.copy(alpha = 0.55f), lang.t("Hari Ini", "Today"))
                    }
                }
            }

            // Selected Date Session Detail
            item(key = "history_detail", contentType = "detail") {
                AnimatedContent(
                    targetState = selectedDateKey,
                    transitionSpec = {
                        if (noAnim) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else {
                            fadeIn(tween(IronPulseMotion.DURATION_FAST_MS))
                                .togetherWith(fadeOut(tween(IronPulseMotion.DURATION_FAST_MS / 2)))
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredCardEntrance(4, active = tabActive, disabledByPerf = noAnim)
                        .animateContentSize(
                            animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_STANDARD_MS)
                        ),
                    label = "historySelectedDayDetail"
                ) { detailDateKey ->
                    val readableDate = remember(detailDateKey, lang) {
                        GymModelHelpers.formatReadableDate(detailDateKey, lang)
                    }
                    val detailLog = logsByDate[detailDateKey]

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .ironGlassSurface(tokens)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                                icon = IronPulseIcon.SCHEDULE,
                                contentDescription = null,
                                tint = tokens.accentColor,
                                size = 18.dp
                            )
                            Text(
                                text = readableDate,
                                fontFamily = tokens.fontPack.displayFont,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = tokens.palette.onSurface
                            )
                        }

                        if (detailLog != null) {
                            val totalSets = detailLog.entries.sumOf { it.sets.size }
                            val doneSets = detailLog.entries.sumOf { e -> e.sets.count { it.completed } }
                            val full = detailLog.completed || (totalSets > 0 && doneSets == totalSets)
                            IronPulseTonalSurface(
                                shape = RoundedCornerShape(999.dp),
                                baseColor = if (full) tokens.accentColor.copy(alpha = 0.16f) else tokens.infoColor.copy(alpha = 0.16f),
                                border = null
                            ) {
                                Text(
                                    text = if (full) lang.t("Selesai Penuh", "Completed") else "$doneSets/$totalSets set",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (full) tokens.accentTextColor else tokens.infoColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    if (detailLog == null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .ironGlassSurface(tokens, subtle = true)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = lang.t(
                                    "Tidak ada catatan latihan pada tanggal ini.",
                                    "No workout session recorded for this date."
                                ),
                                fontSize = 13.sp,
                                color = tokens.palette.onSurfaceVariant
                            )
                            if (detailDateKey == state.todayDateKey) {
                                IronPulseButton(
                                    onClick = onStartTodayWorkout,
                                    shape = tokens.buttonShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = tokens.accentColor,
                                        contentColor = tokens.onAccentColor
                                    )
                                ) {
                                    ThemedIcon(IronPulseIcon.PLAY, contentDescription = null, tint = tokens.onAccentColor, size = 18.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = lang.t("Mulai Catat Latihan Hari Ini", "Start Logging Today"),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    } else {
                        val totalVolume = detailLog.entries
                            .filter { it.usesWeight && it.trackingMode == ExerciseTrackingMode.REPS }
                            .sumOf { entry -> entry.sets.filter { it.completed }.sumOf { it.weightKg * it.reps } }
                        val totalTimedSeconds = detailLog.entries
                            .filter { it.trackingMode == ExerciseTrackingMode.TIMER }
                            .sumOf { entry -> entry.sets.filter { it.completed }.sumOf { it.durationSeconds } }
                        val doneSets = detailLog.entries.sumOf { e -> e.sets.count { it.completed } }
                        val totalSets = detailLog.entries.sumOf { it.sets.size }

                        val selectedVerif = remember(
                            detailLog,
                            detailDateKey,
                            viewedMonthMedal,
                            state.todayDateKey,
                            liveElapsedSec
                        ) {
                            viewedMonthMedal.dayVerifications[detailDateKey]
                                ?: WorkoutIntegrityEvaluator.evaluate(
                                    log = detailLog,
                                    liveElapsedSecondsOverride = if (detailDateKey == state.todayDateKey) liveElapsedSec else 0
                                )
                        }

                        Text(
                            text = detailLog.focusTitle,
                            fontFamily = tokens.fontPack.displayFont,
                            fontSize = 17.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tokens.palette.onSurface
                        )

                        // Session Verification Transparency Badge
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .ironTonalControl(
                                    tokens = tokens,
                                    shape = RoundedCornerShape(12.dp),
                                    baseColor = if (selectedVerif.isVerified) {
                                        tokens.accentColor.copy(alpha = 0.14f)
                                    } else {
                                        tokens.infoColor.copy(alpha = 0.12f)
                                    },
                                    isAccent = selectedVerif.isVerified
                                )
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemedIcon(
                                icon = if (selectedVerif.isVerified) IronPulseIcon.CHECK_CIRCLE else IronPulseIcon.INFO,
                                contentDescription = null,
                                tint = if (selectedVerif.isVerified) tokens.accentTextColor else tokens.infoColor,
                                size = 15.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedVerif.statusDescription(lang),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedVerif.isVerified) tokens.accentTextColor else tokens.palette.onSurface
                                )
                                if (selectedVerif.fastTappedSets > 0) {
                                    Text(
                                        text = lang.t(
                                            "${selectedVerif.fastTappedSets} set terlalu cepat (<20 dtk / lewat batas bypass) tidak dihitung ke medali.",
                                            "${selectedVerif.fastTappedSets} fast-tapped sets (<20s / over bypass limit) excluded from medal."
                                        ),
                                        fontSize = 10.5.sp,
                                        color = tokens.palette.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(tokens.wellBg)
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SessionStatItem(
                                icon = IronPulseIcon.CHECK_CIRCLE,
                                text = "$doneSets/$totalSets set",
                                modifier = Modifier.weight(1f)
                            )
                            if (totalVolume > 0) {
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(20.dp)
                                        .background(tokens.dividerColor)
                                )
                                SessionStatItem(
                                    icon = IronPulseIcon.EXERCISES,
                                    text = "${NumberFormat.getNumberInstance(Locale.US).format(totalVolume.toInt())} kg",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (totalTimedSeconds > 0) {
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(20.dp)
                                        .background(tokens.dividerColor)
                                )
                                SessionStatItem(
                                    icon = IronPulseIcon.TIMER,
                                    text = GymModelHelpers.formatCompactDuration(totalTimedSeconds, lang),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(tokens.wellBg)
                        ) {
                            detailLog.entries.forEachIndexed { idx, entry ->
                                if (idx > 0) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        color = tokens.dividerColor
                                    )
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = entry.name,
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = tokens.palette.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = entry.muscleGroup.label(lang),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = tokens.accentTextColor
                                        )
                                    }

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        entry.sets.forEach { s ->
                                            val label = when {
                                                !s.completed -> "S${s.setNumber}: ${lang.t("Belum", "Pending")}"
                                                entry.trackingMode == ExerciseTrackingMode.TIMER ->
                                                    "S${s.setNumber}: ${GymModelHelpers.formatCompactDuration(s.durationSeconds, lang)}"
                                                entry.usesWeight ->
                                                    "S${s.setNumber}: ${GymModelHelpers.formatWeight(s.weightKg)}kg × ${s.reps}"
                                                else ->
                                                    "S${s.setNumber}: ${s.reps} rep"
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(
                                                        if (s.completed) tokens.accentColor.copy(alpha = 0.14f)
                                                        else tokens.subtleChipBg
                                                    )
                                                    .padding(horizontal = 9.dp, vertical = 5.dp)
                                            ) {
                                                Text(
                                                    text = label,
                                                    fontFamily = tokens.fontPack.monoFont,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (s.completed) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (s.completed) tokens.accentTextColor else tokens.palette.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun HistoryKpiColumn(
    icon: IronPulseIcon,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    Column(
        modifier = modifier.padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ThemedIcon(icon = icon, contentDescription = null, tint = accent, size = 13.dp)
            Text(
                text = label.uppercase(),
                fontFamily = tokens.fontPack.monoFont,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                color = tokens.mutedTextColor,
                maxLines = 1
            )
        }
        Text(
            text = value,
            fontFamily = tokens.fontPack.monoFont,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = tokens.palette.onSurface,
            maxLines = 1
        )
    }
}

@Composable
private fun CalendarLegendItem(
    color: Color,
    label: String
) {
    val tokens = LocalIronPulseTokens.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, fontSize = 11.sp, color = tokens.palette.onSurfaceVariant)
    }
}

@Composable
private fun SessionStatItem(
    icon: IronPulseIcon,
    text: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    Row(
        modifier = modifier.padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        ThemedIcon(icon = icon, contentDescription = null, tint = tokens.accentColor, size = 14.dp)
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            fontFamily = tokens.fontPack.monoFont,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = tokens.palette.onSurface,
            maxLines = 1
        )
    }
}

private fun buildMonthGrid(year: Int, month: Int): List<CalendarDayCell?> {
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month)
        set(Calendar.DAY_OF_MONTH, 1)
    }
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDow = cal.get(Calendar.DAY_OF_WEEK) // Sun=1, Mon=2 .. Sat=7
    val leadingBlanks = if (firstDow == Calendar.SUNDAY) 6 else firstDow - Calendar.MONDAY

    val cells = mutableListOf<CalendarDayCell?>()
    repeat(leadingBlanks) { cells.add(null) }
    for (day in 1..daysInMonth) {
        val dateKey = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)
        cells.add(CalendarDayCell(day, dateKey))
    }
    while (cells.size % 7 != 0) {
        cells.add(null)
    }
    return cells
}

private fun parseDateKeyToCalendar(dateKey: String): Calendar {
    val parts = dateKey.trim().split("-")
    val year = parts.getOrNull(0)?.toIntOrNull()
    val monthOneBased = parts.getOrNull(1)?.toIntOrNull()
    val day = parts.getOrNull(2)?.toIntOrNull()
    return Calendar.getInstance().apply {
        if (year != null && monthOneBased != null && monthOneBased in 1..12 && day != null && day in 1..31) {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthOneBased - 1)
            set(Calendar.DAY_OF_MONTH, day)
        }
    }
}
