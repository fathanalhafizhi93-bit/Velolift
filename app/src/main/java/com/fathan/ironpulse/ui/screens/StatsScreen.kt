package com.fathan.ironpulse.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.foundation.clickable
import com.fathan.ironpulse.model.AnalyticsPeriod
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.StatsViewMode
import com.fathan.ironpulse.model.WorkoutAnalyticsEvaluator
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.ThemedIcon
import com.fathan.ironpulse.ui.components.staggeredCardEntrance
import com.fathan.ironpulse.ui.components.tactilePress
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.LocalTabActive
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.theme.ironTonalControl
import com.fathan.ironpulse.ui.viewmodel.IronPulseUiState

@Composable
fun StatsScreen(
    state: IronPulseUiState,
    contentPadding: PaddingValues,
    listState: LazyListState = rememberLazyListState(),
    onSubModeChanged: (StatsViewMode) -> Unit = {}
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val tabActive = LocalTabActive.current

    var statsMode by rememberSaveable { mutableStateOf(StatsViewMode.CHARTS_AND_PR) }
    var analyticsPeriod by rememberSaveable { mutableStateOf(AnalyticsPeriod.DAYS_30) }

    LaunchedEffect(statsMode, tabActive) {
        if (tabActive) {
            onSubModeChanged(statsMode)
        }
    }

    val mergedLogs = remember(state.workoutHistory, state.todayLog) {
        WorkoutAnalyticsEvaluator.mergeWorkoutLogs(state.workoutHistory, state.todayLog)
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
            item(key = "stats_mode_switcher", contentType = "mode_switcher") {
                StatsModeSwitcher(
                    selectedMode = statsMode,
                    onSelectMode = { statsMode = it },
                    lang = lang,
                    modifier = Modifier.staggeredCardEntrance(0, active = tabActive, disabledByPerf = noAnim)
                )
            }

            when (statsMode) {
                StatsViewMode.CHARTS_AND_PR -> {
                    historyChartsAndPrItems(
                        mergedLogs = mergedLogs,
                        todayDateKey = state.todayDateKey,
                        period = analyticsPeriod,
                        onSelectPeriod = { analyticsPeriod = it },
                        lang = lang,
                        tabActive = tabActive,
                        noAnim = noAnim
                    )
                }

                StatsViewMode.MUSCLE_ANALYTICS -> {
                    historyMuscleAnalyticsItems(
                        mergedLogs = mergedLogs,
                        todayDateKey = state.todayDateKey,
                        period = analyticsPeriod,
                        onSelectPeriod = { analyticsPeriod = it },
                        lang = lang,
                        tabActive = tabActive,
                        noAnim = noAnim
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsModeSwitcher(
    selectedMode: StatsViewMode,
    onSelectMode: (StatsViewMode) -> Unit,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations
    val pillShape = RoundedCornerShape(14.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens)
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        StatsViewMode.entries.forEach { mode ->
            val selected = mode == selectedMode
            val (tag, label, icon) = when (mode) {
                StatsViewMode.CHARTS_AND_PR -> Triple(
                    "stats_mode_charts_pr",
                    lang.t("Grafik & PR", "Charts & PR"),
                    IronPulseIcon.STATS
                )
                StatsViewMode.MUSCLE_ANALYTICS -> Triple(
                    "stats_mode_muscle",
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
                        baseColor = if (selected) tokens.accentColor else tokens.wellBg,
                        isAccent = selected
                    )
                    .clip(pillShape)
                    .clickable(role = Role.Tab) { onSelectMode(mode) }
                    .padding(horizontal = 10.dp, vertical = 10.dp)
                    .testTag(tag),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                ThemedIcon(
                    icon = icon,
                    contentDescription = null,
                    tint = if (selected) tokens.onAccentColor else tokens.palette.onSurfaceVariant,
                    size = 16.dp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 12.5.sp,
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = if (selected) tokens.onAccentColor else tokens.palette.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
