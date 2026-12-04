package com.fathan.ironpulse.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import com.fathan.ironpulse.model.AnalyticsPeriod
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.BodyMetricEntry
import com.fathan.ironpulse.model.PulseCoachAnswer
import com.fathan.ironpulse.model.PulseCoachQuickPrompt
import com.fathan.ironpulse.model.StatsViewMode
import com.fathan.ironpulse.model.WorkoutAnalyticsEvaluator
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.ThemedIcon
import com.fathan.ironpulse.ui.components.TutorialSpotlightTarget
import com.fathan.ironpulse.ui.components.staggeredCardEntrance
import com.fathan.ironpulse.ui.components.tactilePress
import com.fathan.ironpulse.ui.components.tutorialSpotlightTarget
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
    onSubModeChanged: (StatsViewMode) -> Unit = {},
    requestedMode: StatsViewMode? = null,
    onConsumeRequestedMode: () -> Unit = {},
    onAskPulseCoach: ((PulseCoachQuickPrompt) -> PulseCoachAnswer)? = null,
    onSaveBodyMetric: (BodyMetricEntry) -> Unit = {},
    onDeleteBodyMetric: (String) -> Unit = {}
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val tabActive = LocalTabActive.current

    var statsMode by rememberSaveable { mutableStateOf(StatsViewMode.CHARTS_AND_PR) }
    var analyticsPeriod by rememberSaveable { mutableStateOf(AnalyticsPeriod.DAYS_30) }

    LaunchedEffect(requestedMode) {
        if (requestedMode != null) {
            statsMode = requestedMode
            onConsumeRequestedMode()
        }
    }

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
                top = contentPadding.calculateTopPadding() + 14.dp,
                bottom = contentPadding.calculateBottomPadding() + 92.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .testTag("stats_list")
        ) {
            item(key = "stats_mode_switcher", contentType = "mode_switcher") {
                StatsModeSwitcher(
                    selectedMode = statsMode,
                    onSelectMode = { statsMode = it },
                    lang = lang,
                    modifier = Modifier
                        .tutorialSpotlightTarget(TutorialSpotlightTarget.STATS_HEADER)
                        .staggeredCardEntrance(0, active = tabActive, disabledByPerf = noAnim)
                )
            }

            item(key = "stats_period_filter", contentType = "analytics_period") {
                AnalyticsPeriodRow(
                    selectedPeriod = analyticsPeriod,
                    onSelectPeriod = { analyticsPeriod = it },
                    lang = lang,
                    modifier = Modifier.staggeredCardEntrance(1, active = tabActive, disabledByPerf = noAnim)
                )
            }

            item(key = "stats_mode_content", contentType = "stats_body") {
                AnimatedContent(
                    targetState = statsMode,
                    transitionSpec = {
                        if (noAnim) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else {
                            val forward = targetState.ordinal >= initialState.ordinal
                            (slideInHorizontally(tween(220)) { if (forward) it / 8 else -it / 8 } +
                                fadeIn(tween(180))) togetherWith
                                (slideOutHorizontally(tween(170)) { if (forward) -it / 10 else it / 10 } +
                                    fadeOut(tween(140)))
                        }
                    },
                    label = "statsModeTransition"
                ) { activeMode ->
                    when (activeMode) {
                        StatsViewMode.CHARTS_AND_PR -> {
                            ChartsAndPrContent(
                                mergedLogs = mergedLogs,
                                todayDateKey = state.todayDateKey,
                                period = analyticsPeriod,
                                lang = lang,
                                tabActive = tabActive,
                                noAnim = noAnim,
                                pulseCoachReport = state.pulseCoachReport,
                                onAskPulseCoach = onAskPulseCoach
                            )
                        }

                        StatsViewMode.MUSCLE_ANALYTICS -> {
                            MuscleAnalyticsContent(
                                mergedLogs = mergedLogs,
                                todayDateKey = state.todayDateKey,
                                period = analyticsPeriod,
                                lang = lang,
                                tabActive = tabActive,
                                noAnim = noAnim
                            )
                        }

                        StatsViewMode.BODY_METRICS -> {
                            StatsBodyMetricsContent(
                                entries = state.bodyMetrics,
                                bodyProfile = state.bodyProfile,
                                period = analyticsPeriod,
                                todayDateKey = state.todayDateKey,
                                lang = lang,
                                tabActive = tabActive,
                                noAnim = noAnim,
                                onSaveEntry = onSaveBodyMetric,
                                onDeleteEntry = onDeleteBodyMetric
                            )
                        }
                    }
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
    val noGlow = tokens.performance.noAmbientGlow
    val pillShape = RoundedCornerShape(14.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(
                tokens = tokens,
                elevated = true,
                ambientGlowColor = if (noGlow) null else tokens.accentColor
            )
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
                    lang.t("Otot", "Muscle"),
                    IronPulseIcon.EXERCISES
                )
                StatsViewMode.BODY_METRICS -> Triple(
                    "stats_mode_body_metrics",
                    lang.t("Tubuh", "Body"),
                    IronPulseIcon.PERSON
                )
            }
            val bgColor by animateColorAsState(
                targetValue = if (selected) tokens.accentColor else tokens.wellBg,
                animationSpec = tween(if (noAnim) 0 else 180),
                label = "statsModeBg"
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) tokens.onAccentColor else tokens.palette.onSurfaceVariant,
                animationSpec = tween(if (noAnim) 0 else 180),
                label = "statsModeFg"
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .tactilePress(disabledByPerf = noAnim)
                    .ironTonalControl(
                        tokens = tokens,
                        shape = pillShape,
                        baseColor = bgColor,
                        isAccent = selected
                    )
                    .border(
                        width = if (selected) 1.dp else 0.75.dp,
                        color = if (selected) tokens.accentColor.copy(alpha = 0.58f) else tokens.subtleBorderColor.copy(alpha = 0.42f),
                        shape = pillShape
                    )
                    .clip(pillShape)
                    .clickable(role = Role.Tab) { onSelectMode(mode) }
                    .padding(horizontal = 6.dp, vertical = 10.dp)
                    .testTag(tag),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                ThemedIcon(
                    icon = icon,
                    contentDescription = null,
                    tint = contentColor,
                    size = 15.dp
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = label,
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 11.5.sp,
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
