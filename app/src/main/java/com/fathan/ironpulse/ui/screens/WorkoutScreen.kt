package com.fathan.ironpulse.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import com.fathan.ironpulse.ui.components.IronPulseMotion
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.ExerciseItem
import com.fathan.ironpulse.model.ExerciseTrackingMode
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.SessionVerificationResult
import com.fathan.ironpulse.model.TimerDirection
import com.fathan.ironpulse.model.WorkoutIntegrityEvaluator
import com.fathan.ironpulse.model.WorkoutLogEntry
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.TactileStepperControl
import com.fathan.ironpulse.ui.components.ThemedIcon
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import com.fathan.ironpulse.ui.components.staggeredCardEntrance
import com.fathan.ironpulse.ui.components.tactilePress
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseOutlinedButton
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.LocalTabActive
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.theme.ironTonalControl
import com.fathan.ironpulse.ui.viewmodel.ExerciseTimerUiState
import com.fathan.ironpulse.ui.viewmodel.GymViewModel
import com.fathan.ironpulse.ui.viewmodel.IronPulseUiState
import com.fathan.ironpulse.ui.viewmodel.RestTimerDisplayState
import kotlin.math.roundToInt

@Composable
fun WorkoutScreen(
    state: IronPulseUiState,
    viewModel: GymViewModel,
    contentPadding: PaddingValues,
    onBackToToday: () -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenExercisesForDay: (DayKey) -> Unit,
    onOpenHistory: () -> Unit = {},
    listState: LazyListState = rememberLazyListState()
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val secUnit = lang.t("d", "s")
    val activeSchedule = state.schedules[state.todayDayKey]
    val todayEntries = state.effectiveTodayEntries
    val specById = remember(activeSchedule?.exercises) {
        activeSchedule?.exercises?.associateBy { it.id } ?: emptyMap()
    }

    var viewModeFocus by remember { mutableStateOf(true) }
    var selectedExerciseId by remember { mutableStateOf("") }
    var restBarDismissed by remember { mutableStateOf(false) }
    val expandedNotes = remember { mutableStateMapOf<String, Boolean>() }

    LaunchedEffect(state.focusedWorkoutExerciseId, todayEntries) {
        val target = state.focusedWorkoutExerciseId
        if (!target.isNullOrBlank() && todayEntries.any { it.exerciseId == target }) {
            selectedExerciseId = target
            viewModeFocus = true
        } else if (todayEntries.isNotEmpty() && todayEntries.none { it.exerciseId == selectedExerciseId }) {
            val firstIncomplete = todayEntries.firstOrNull { e -> e.sets.any { !it.completed } }
            selectedExerciseId = (firstIncomplete ?: todayEntries.first()).exerciseId
        }
    }

    val tabActive = LocalTabActive.current
    val hostView = LocalView.current
    val keepScreenOnActive = tabActive && state.appPrefs.keepScreenOnWorkout
    DisposableEffect(hostView, keepScreenOnActive) {
        hostView.keepScreenOn = keepScreenOnActive
        onDispose { hostView.keepScreenOn = false }
    }

    val hudEnabled = state.appPrefs.workoutFocusHudEnabled
    val totalSets = remember(todayEntries) { todayEntries.sumOf { it.sets.size } }
    val completedSets = remember(todayEntries) { todayEntries.sumOf { e -> e.sets.count { it.completed } } }
    val progressPct = if (totalSets > 0) (completedSets * 100) / totalSets else 0
    val hasExercises = activeSchedule?.isGymDay == true && todayEntries.isNotEmpty()
    val sessionComplete = hasExercises && totalSets > 0 && completedSets == totalSets
    val doneExercisesCount = remember(todayEntries) {
        todayEntries.count { e -> e.sets.isNotEmpty() && e.sets.all { it.completed } }
    }
    val totalVolumeKg = remember(todayEntries) {
        todayEntries.sumOf { e ->
            if (!e.usesWeight) 0.0 else e.sets.filter { it.completed }.sumOf { it.weightKg * it.reps }
        }
    }
    val totalTimedSeconds = remember(todayEntries) {
        todayEntries.sumOf { e ->
            if (e.trackingMode == ExerciseTrackingMode.TIMER) {
                e.sets.filter { it.completed }.sumOf { it.durationSeconds }
            } else 0
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 14.dp,
                bottom = contentPadding.calculateBottomPadding() + if (hasExercises && !hudEnabled) 148.dp else 92.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 640.dp)
                .fillMaxSize()
        ) {
            // 1. TOP WORKOUT COCKPIT BAR
            item(key = "workout_header", contentType = "header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredCardEntrance(0, active = tabActive, disabledByPerf = noAnim),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IronPulseTonalSurface(
                            onClick = onBackToToday,
                            shape = tokens.buttonShape,
                            baseColor = tokens.controlBg,
                            border = BorderStroke(1.dp, tokens.surfaceBorderColor)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ThemedIcon(
                                    icon = IronPulseIcon.BACK,
                                    contentDescription = null,
                                    tint = tokens.palette.onSurface,
                                    size = 16.dp
                                )
                                Text(
                                    text = lang.t("Hari Ini", "Today"),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tokens.palette.onSurface
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Quick HUD Focus Toggle Switch
                            IronPulseTonalSurface(
                                onClick = { viewModel.setWorkoutFocusHudEnabled(!hudEnabled) },
                                shape = RoundedCornerShape(999.dp),
                                baseColor = if (hudEnabled) tokens.accentColor else tokens.wellBg,
                                isAccent = hudEnabled,
                                pressedScale = 0.94f,
                                border = BorderStroke(
                                    1.dp,
                                    if (hudEnabled) tokens.accentColor else tokens.surfaceBorderColor
                                ),
                                modifier = Modifier.testTag("workout_hud_toggle")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    ThemedIcon(
                                        icon = IronPulseIcon.FOCUS_HUD,
                                        contentDescription = null,
                                        tint = if (hudEnabled) tokens.onAccentColor else tokens.accentColor,
                                        size = 16.dp
                                    )
                                    Text(
                                        text = lang.t("HUD Fokus", "Focus HUD"),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (hudEnabled) tokens.onAccentColor else tokens.palette.onSurface
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (hudEnabled) tokens.onAccentColor else tokens.mutedTextColor.copy(alpha = 0.55f)
                                            )
                                    )
                                }
                            }

                            // Mini Progress Ring
                            val animProgress by animateFloatAsState(
                                targetValue = progressPct / 100f,
                                animationSpec = if (noAnim) tween(0) else tween(260),
                                label = "workoutRing"
                            )
                            val miniTrack = if (tokens.isLightTheme) Color(0xFF0077B6).copy(alpha = 0.16f) else Color.White.copy(alpha = 0.1f)
                            Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val stroke = 3.5.dp.toPx()
                                    drawArc(
                                        color = miniTrack,
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(stroke)
                                    )
                                    drawArc(
                                        color = if (progressPct == 100) Color(0xFF16A34A) else tokens.accentColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f * animProgress,
                                        useCenter = false,
                                        style = Stroke(stroke, cap = StrokeCap.Round)
                                    )
                                }
                                Text(
                                    text = "$completedSets/$totalSets",
                                    fontFamily = tokens.fontPack.monoFont,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tokens.palette.onSurface
                                )
                            }
                        }
                    }

                    if (hasExercises && !hudEnabled) {
                        // Focus / All Mode Segmented Toggle for Standard Cockpit
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .ironTonalControl(
                                    tokens = tokens,
                                    shape = RoundedCornerShape(999.dp),
                                    baseColor = tokens.wellBg,
                                    isAccent = false
                                )
                                .border(1.dp, tokens.surfaceBorderColor, RoundedCornerShape(999.dp))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(
                                true to lang.t("Fokus 1 Gerakan", "Focus 1 Exercise"),
                                false to lang.t("Semua Gerakan", "All Exercises")
                            ).forEach { (isFocus, label) ->
                                val selected = viewModeFocus == isFocus
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .tactilePress(pressedScale = 0.96f, disabledByPerf = noAnim)
                                        .then(
                                            if (selected) {
                                                Modifier.ironTonalControl(
                                                    tokens = tokens,
                                                    shape = RoundedCornerShape(999.dp),
                                                    baseColor = tokens.accentColor,
                                                    isAccent = true
                                                )
                                            } else {
                                                Modifier.clip(RoundedCornerShape(999.dp))
                                            }
                                        )
                                        .clickable { viewModeFocus = isFocus }
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) tokens.onAccentColor else tokens.mutedTextColor
                                    )
                                }
                            }
                        }
                    }

                    if (hasExercises && !hudEnabled) {
                        WorkoutMedalVerificationStrip(
                            verification = state.todayVerification,
                            liveElapsedSec = state.liveSessionElapsedSeconds,
                            liveElapsedSecondsFlow = viewModel.liveSessionElapsedSecondsFlow
                        )
                    }
                }
            }

            if (sessionComplete) {
                item(key = "workout_session_summary", contentType = "session_summary") {
                    WorkoutSessionSummaryCard(
                        focusTitle = activeSchedule?.focusTitle ?: lang.t("Sesi Latihan", "Workout Session"),
                        doneExercises = doneExercisesCount,
                        totalExercises = todayEntries.size,
                        completedSets = completedSets,
                        totalVolumeKg = totalVolumeKg,
                        totalTimedSeconds = totalTimedSeconds,
                        onOpenHistory = onOpenHistory,
                        onBackToToday = onBackToToday,
                        modifier = Modifier
                            .staggeredCardEntrance(1, active = tabActive, disabledByPerf = noAnim)
                            .then(if (noAnim) Modifier else Modifier.animateItem())
                    )
                }
            }

            if (activeSchedule == null || !activeSchedule.isGymDay || todayEntries.isEmpty()) {
                item(key = "workout_empty", contentType = "empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredCardEntrance(1, active = tabActive, disabledByPerf = noAnim)
                            .ironGlassSurface(tokens)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ThemedIcon(
                            icon = IronPulseIcon.EXERCISES,
                            contentDescription = null,
                            tint = tokens.mutedTextColor,
                            size = 36.dp
                        )
                        Text(
                            text = if (activeSchedule?.isGymDay == false) {
                                lang.t("Hari Ini Dijadwalkan Rest Day", "Today is a Rest Day")
                            } else {
                                lang.t("Belum Ada Gerakan Hari Ini", "No Exercises Scheduled Today")
                            },
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.palette.onSurface
                        )
                        IronPulseButton(
                            onClick = {
                                if (activeSchedule?.isGymDay == false) onOpenSchedule()
                                else onOpenExercisesForDay(state.todayDayKey)
                            },
                            shape = tokens.buttonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.accentColor,
                            contentColor = tokens.onAccentColor
                        )
                    ) {
                        Text(
                            text = if (activeSchedule?.isGymDay == false) {
                                lang.t("Buka Tab Jadwal", "Open Schedule Tab")
                            } else {
                                lang.t("Tambah Gerakan", "Add Exercises")
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            } else if (hudEnabled) {
                val activeIdx = todayEntries.indexOfFirst { it.exerciseId == selectedExerciseId }.coerceAtLeast(0)
                val activeEntry = todayEntries[activeIdx]
                item(key = "gym_focus_hud_stage", contentType = "hud_stage") {
                    AnimatedContent(
                        targetState = activeIdx to activeEntry.exerciseId,
                        modifier = Modifier.staggeredCardEntrance(1, active = tabActive, disabledByPerf = noAnim),
                        transitionSpec = {
                            if (noAnim) {
                                EnterTransition.None togetherWith ExitTransition.None
                            } else {
                                fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                            }
                        },
                        label = "hudExerciseSwap"
                    ) { (idx, _) ->
                        val entry = todayEntries.getOrNull(idx) ?: activeEntry
                        val spec = specById[entry.exerciseId]
                        GymFocusHudStage(
                            index = idx,
                            totalExercises = todayEntries.size,
                            entry = entry,
                            spec = spec,
                            notesExpanded = expandedNotes[entry.exerciseId] == true,
                            onToggleNotes = {
                                expandedNotes[entry.exerciseId] = !(expandedNotes[entry.exerciseId] ?: false)
                            },
                            restBarDismissed = restBarDismissed,
                            restTimerFlow = viewModel.restTimerDisplayFlow,
                            exerciseTimersFlow = viewModel.exerciseTimersFlow,
                            cooldownSecondsFlow = viewModel.cooldownSecondsFlow,
                            onPrevExercise = {
                                if (idx > 0) {
                                    selectedExerciseId = todayEntries[idx - 1].exerciseId
                                }
                            },
                            onNextExercise = {
                                if (idx < todayEntries.lastIndex) {
                                    selectedExerciseId = todayEntries[idx + 1].exerciseId
                                }
                            },
                            onStartRest = { secs ->
                                restBarDismissed = false
                                viewModel.startManualRestTimer(secs, entry.name)
                            },
                            onAdjustRest = { delta ->
                                viewModel.adjustRestTimer(delta)
                            },
                            onToggleRestPause = {
                                viewModel.toggleRestPauseOrStart()
                            },
                            onDismissRest = {
                                restBarDismissed = true
                                viewModel.stopRestTimer()
                            },
                            onUndismissRest = {
                                restBarDismissed = false
                            },
                            onToggleSetComplete = { setNumber ->
                                viewModel.requestToggleSetComplete(entry.exerciseId, setNumber)
                            },
                            onUpdateSetMetrics = { setNumber, w, r ->
                                viewModel.updateSetMetrics(entry.exerciseId, setNumber, w, r)
                            },
                            onUpdateSetDuration = { setNumber, dur ->
                                viewModel.updateSetDuration(entry.exerciseId, setNumber, dur)
                            },
                            onToggleExerciseTimer = { setNumber ->
                                viewModel.toggleExerciseTimer(entry, setNumber)
                            },
                            onResetExerciseTimer = {
                                viewModel.resetExerciseTimer(entry)
                            },
                            onSelectExerciseTimerSet = { setNumber ->
                                viewModel.selectExerciseTimerSet(entry, setNumber)
                            },
                            onChangeTimerDirection = { dir ->
                                viewModel.changeExerciseTimerDirection(entry, dir)
                            },
                            onSaveExerciseTimer = {
                                viewModel.finishAndSaveExerciseTimer(entry)
                            },
                            onAddSet = { viewModel.addSetToExercise(entry.exerciseId) },
                            onRemoveSet = { viewModel.removeSetFromExercise(entry.exerciseId) },
                            secUnit = secUnit
                        )
                    }
                }
            } else {
                // 2. EXERCISE SWITCHER RAIL (isolated timer collection inside rail)
                if (viewModeFocus && todayEntries.size > 1) {
                    item(key = "exercise_switcher", contentType = "switcher") {
                        ExerciseSwitcherRail(
                            entries = todayEntries,
                            selectedExerciseId = selectedExerciseId,
                            exerciseTimersFlow = viewModel.exerciseTimersFlow,
                            onSelectExercise = { selectedExerciseId = it },
                            modifier = Modifier.staggeredCardEntrance(1, active = tabActive, disabledByPerf = noAnim)
                        )
                    }
                }

                val entriesToRender = if (viewModeFocus) {
                    val idx = todayEntries.indexOfFirst { it.exerciseId == selectedExerciseId }.coerceAtLeast(0)
                    listOf(idx to todayEntries[idx])
                } else {
                    todayEntries.mapIndexed { i, e -> i to e }
                }

                itemsIndexed(
                    items = entriesToRender,
                    key = { _, pair -> pair.second.exerciseId },
                    contentType = { _, _ -> "exercise_cockpit" }
                ) { listIdx, (index, entry) ->
                    val spec = specById[entry.exerciseId]
                    ExerciseCockpitCard(
                        index = index,
                        totalExercises = todayEntries.size,
                        entry = entry,
                        spec = spec,
                        notesExpanded = expandedNotes[entry.exerciseId] == true,
                        onToggleNotes = {
                            expandedNotes[entry.exerciseId] = !(expandedNotes[entry.exerciseId] ?: false)
                        },
                        exerciseTimersFlow = viewModel.exerciseTimersFlow,
                        cooldownSecondsFlow = viewModel.cooldownSecondsFlow,
                        onStartRest = { secs ->
                            restBarDismissed = false
                            viewModel.startManualRestTimer(secs, entry.name)
                        },
                        onToggleSetComplete = { setNumber ->
                            viewModel.requestToggleSetComplete(entry.exerciseId, setNumber)
                        },
                        onUpdateSetMetrics = { setNumber, w, r ->
                            viewModel.updateSetMetrics(entry.exerciseId, setNumber, w, r)
                        },
                        onUpdateSetDuration = { setNumber, dur ->
                            viewModel.updateSetDuration(entry.exerciseId, setNumber, dur)
                        },
                        onToggleExerciseTimer = { setNumber ->
                            viewModel.toggleExerciseTimer(entry, setNumber)
                        },
                        onResetExerciseTimer = {
                            viewModel.resetExerciseTimer(entry)
                        },
                        onSelectExerciseTimerSet = { setNumber ->
                            viewModel.selectExerciseTimerSet(entry, setNumber)
                        },
                        onChangeTimerDirection = { dir ->
                            viewModel.changeExerciseTimerDirection(entry, dir)
                        },
                        onSaveExerciseTimer = {
                            viewModel.finishAndSaveExerciseTimer(entry)
                        },
                        onAddSet = { viewModel.addSetToExercise(entry.exerciseId) },
                        onRemoveSet = { viewModel.removeSetFromExercise(entry.exerciseId) },
                        secUnit = secUnit,
                        modifier = if (listIdx < 2) {
                            Modifier.staggeredCardEntrance(listIdx + 2, active = tabActive, disabledByPerf = noAnim)
                        } else {
                            Modifier
                        }
                    )
                }
            }
        }

        // STICKY FLOATING REST BAR (isolated flow collection; hidden when HUD renders large rest ring)
        if (hasExercises && !hudEnabled) {
            WorkoutFloatingRestBar(
                restTimerFlow = viewModel.restTimerDisplayFlow,
                restBarDismissed = restBarDismissed,
                bottomInset = contentPadding.calculateBottomPadding(),
                secUnit = secUnit,
                onUndismiss = { restBarDismissed = false },
                onAdjust = { viewModel.adjustRestTimer(it) },
                onTogglePause = { viewModel.toggleRestPauseOrStart() },
                onDismissAndStop = {
                    restBarDismissed = true
                    viewModel.stopRestTimer()
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 640.dp)
            )
        }
    }
}

@Composable
private fun ExerciseSwitcherRail(
    entries: List<WorkoutLogEntry>,
    selectedExerciseId: String,
    exerciseTimersFlow: StateFlow<Map<String, ExerciseTimerUiState>>,
    onSelectExercise: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations
    val exerciseTimers by exerciseTimersFlow.collectAsStateWithLifecycle()

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        itemsIndexed(
            items = entries,
            key = { _, e -> e.exerciseId },
            contentType = { _, _ -> "exercise_switcher_pill" }
        ) { idx, entry ->
            val isSelected = entry.exerciseId == selectedExerciseId
            val allDone = entry.sets.isNotEmpty() && entry.sets.all { it.completed }
            val timerRunning = exerciseTimers[entry.exerciseId]?.running == true
            IronPulseTonalSurface(
                onClick = { onSelectExercise(entry.exerciseId) },
                shape = RoundedCornerShape(999.dp),
                baseColor = when {
                    isSelected -> tokens.accentColor
                    allDone -> Color(0x2616A34A)
                    else -> tokens.controlBg
                },
                isAccent = isSelected,
                pressedScale = 0.95f,
                border = BorderStroke(
                    1.dp,
                    when {
                        isSelected -> tokens.accentColor
                        timerRunning -> Color(0x9938BDF8)
                        allDone -> Color(0x6616A34A)
                        else -> tokens.surfaceBorderColor
                    }
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${idx + 1}.",
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) tokens.onAccentColor else tokens.accentTextColor
                    )
                    Text(
                        text = entry.name,
                        fontFamily = tokens.fontPack.displayFont,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) tokens.onAccentColor else tokens.palette.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (allDone) {
                        ThemedIcon(
                            icon = IronPulseIcon.CHECK_CIRCLE,
                            contentDescription = null,
                            tint = if (isSelected) tokens.onAccentColor else if (tokens.isLightTheme) Color(0xFF15803D) else Color(0xFF4ADE80),
                            size = 14.dp
                        )
                    } else if (timerRunning) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF38BDF8))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkoutFloatingRestBar(
    restTimerFlow: StateFlow<RestTimerDisplayState>,
    restBarDismissed: Boolean,
    bottomInset: androidx.compose.ui.unit.Dp,
    secUnit: String,
    onUndismiss: () -> Unit,
    onAdjust: (Int) -> Unit,
    onTogglePause: () -> Unit,
    onDismissAndStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val rest by restTimerFlow.collectAsStateWithLifecycle()

    LaunchedEffect(rest.isActive) {
        if (rest.isActive) onUndismiss()
    }

    val restRunning = rest.isActive
    val restRemaining = rest.remainingSeconds
    val restTotal = rest.totalSeconds.coerceAtLeast(1)
    val restLabel = rest.exerciseName
    val visible = !restBarDismissed && (restRunning || (restRemaining in 1 until restTotal))

    AnimatedVisibility(
        visible = visible,
        enter = if (noAnim) EnterTransition.None else slideInVertically(tween(240)) { it / 2 } + fadeIn(tween(200)),
        exit = if (noAnim) ExitTransition.None else slideOutVertically(tween(190)) { it / 2 } + fadeOut(tween(160)),
        modifier = modifier
            .padding(start = 16.dp, end = 16.dp, bottom = bottomInset + 14.dp)
            .fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .ironGlassSurface(
                    tokens = tokens,
                    borderOverride = if (restRemaining == 0) Color(0x8016A34A) else tokens.accentColor.copy(alpha = 0.55f),
                    radiusOverride = 20.dp
                )
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(modifier = Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                val doneGreen = if (tokens.isLightTheme) Color(0xFF15803D) else Color(0xFF4ADE80)
                val ringColor = if (restRemaining == 0) doneGreen else tokens.accentColor
                val ringTrack = if (tokens.isLightTheme) Color(0xFF0077B6).copy(alpha = 0.16f) else Color.White.copy(alpha = 0.1f)
                val frac by animateFloatAsState(
                    targetValue = (restRemaining.toFloat() / restTotal.toFloat()).coerceIn(0f, 1f),
                    animationSpec = if (noAnim) tween(0) else tween(220),
                    label = "floatingRestArc"
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 3.dp.toPx()
                    drawArc(ringTrack, 0f, 360f, false, style = Stroke(stroke))
                    drawArc(
                        ringColor,
                        -90f,
                        360f * frac,
                        false,
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
                ThemedIcon(
                    icon = IronPulseIcon.TIMER,
                    contentDescription = null,
                    tint = ringColor,
                    size = 16.dp
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = GymModelHelpers.formatRestDuration(restRemaining),
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (restRemaining == 0) {
                        tokens.successColor
                    } else {
                        tokens.palette.onSurface
                    }
                )
                Text(
                    text = restLabel.ifBlank { lang.t("Istirahat antar set", "Between-set rest") },
                    fontFamily = tokens.fontPack.bodyFont,
                    fontSize = 11.5.sp,
                    color = tokens.mutedTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IronPulseTonalSurface(
                onClick = { onAdjust(15) },
                shape = RoundedCornerShape(10.dp),
                baseColor = tokens.controlBg,
                border = BorderStroke(1.dp, tokens.subtleBorderColor)
            ) {
                Text(
                    text = "+15$secUnit",
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurface,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }

            IronPulseTonalSurface(
                onClick = onTogglePause,
                shape = RoundedCornerShape(10.dp),
                baseColor = tokens.accentColor,
                isAccent = true
            ) {
                Box(modifier = Modifier.padding(8.dp)) {
                    ThemedIcon(
                        icon = if (restRunning) IronPulseIcon.PAUSE else IronPulseIcon.PLAY,
                        contentDescription = null,
                        tint = tokens.onAccentColor,
                        size = 18.dp
                    )
                }
            }

            Surface(
                onClick = onDismissAndStop,
                shape = RoundedCornerShape(10.dp),
                color = Color.Transparent,
                modifier = Modifier.tactilePress(disabledByPerf = noAnim)
            ) {
                Box(modifier = Modifier.padding(6.dp)) {
                    ThemedIcon(
                        icon = IronPulseIcon.CLOSE,
                        contentDescription = lang.t("Lewati", "Skip"),
                        tint = tokens.mutedTextColor,
                        size = 18.dp
                    )
                }
            }
        }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExerciseCockpitCard(
    index: Int,
    totalExercises: Int,
    entry: WorkoutLogEntry,
    spec: ExerciseItem?,
    notesExpanded: Boolean,
    onToggleNotes: () -> Unit,
    exerciseTimersFlow: StateFlow<Map<String, ExerciseTimerUiState>>,
    cooldownSecondsFlow: StateFlow<Int>,
    onStartRest: (Int) -> Unit,
    onToggleSetComplete: (Int) -> Unit,
    onUpdateSetMetrics: (Int, Double, Int) -> Unit,
    onUpdateSetDuration: (Int, Int) -> Unit,
    onToggleExerciseTimer: (Int) -> Unit,
    onResetExerciseTimer: () -> Unit,
    onSelectExerciseTimerSet: (Int) -> Unit,
    onChangeTimerDirection: (TimerDirection) -> Unit,
    onSaveExerciseTimer: () -> Unit,
    onAddSet: () -> Unit,
    onRemoveSet: () -> Unit,
    secUnit: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val mode = spec?.trackingMode ?: entry.trackingMode
    val usesWeight = GymModelHelpers.resolveUsesWeight(
        usesWeight = entry.usesWeight,
        trackingMode = mode,
        targetWeightKg = spec?.targetWeightKg ?: entry.sets.firstOrNull()?.weightKg ?: 0.0,
        equipment = spec?.equipment
    )
    val defaultTargetDur = GymModelHelpers.resolveTargetDurationSeconds(
        spec?.targetDurationSeconds ?: entry.targetDurationSeconds,
        spec?.targetReps
    )
    val doneCount = entry.sets.count { it.completed }
    val allDone = entry.sets.isNotEmpty() && doneCount == entry.sets.size
    val firstIncompleteSet = entry.sets.firstOrNull { !it.completed }?.setNumber
        ?: entry.sets.firstOrNull()?.setNumber ?: 1

    val timerMap = if (mode == ExerciseTrackingMode.TIMER) {
        exerciseTimersFlow.collectAsStateWithLifecycle().value
    } else {
        emptyMap()
    }
    val timerState = timerMap[entry.exerciseId]
    val timerRunning = timerState?.running == true
    val activeSetNumber = timerState?.activeSetNumber?.takeIf { n -> entry.sets.any { it.setNumber == n } }
        ?: firstIncompleteSet

    val cardBorder = when {
        allDone -> Color(0x8016A34A)
        timerRunning -> Color(0x9938BDF8)
        else -> null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens, borderOverride = cardBorder)
            .then(if (noAnim) Modifier else Modifier.animateContentSize(IronPulseMotion.FluidCardSpring))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Spotlight Header
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(tokens.accentColor.copy(alpha = 0.14f))
                        .border(0.85.dp, tokens.accentColor.copy(alpha = 0.34f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${(index + 1).toString().padStart(2, '0')} / ${totalExercises.toString().padStart(2, '0')}",
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.accentTextColor
                    )
                }
                Text(
                    text = entry.muscleGroup.label(lang),
                    fontFamily = tokens.fontPack.bodyFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.mutedTextColor
                )
                if (!spec?.equipment.isNullOrBlank()) {
                    Text("·", fontSize = 12.sp, color = tokens.mutedTextColor)
                    Text(
                        text = spec?.equipment ?: "",
                        fontFamily = tokens.fontPack.bodyFont,
                        fontSize = 12.sp,
                        color = tokens.mutedTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Text(
                text = entry.name,
                fontFamily = tokens.fontPack.displayFont,
                fontSize = 24.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.3).sp,
                color = tokens.palette.onSurface
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (spec != null) {
                    Text(
                        text = if (mode == ExerciseTrackingMode.TIMER) {
                            "${lang.t("Timer", "Timer")} ${spec.targetSets}×${GymModelHelpers.formatCompactDuration(defaultTargetDur, lang)}"
                        } else {
                            "${lang.t("Target", "Target")} ${spec.targetSets}×${spec.targetReps}"
                        },
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 12.sp,
                        color = tokens.palette.onSurfaceVariant
                    )
                }
                if (!usesWeight) {
                    Text("· ${lang.t("Tanpa Beban", "Bodyweight")}", fontSize = 12.sp, color = tokens.mutedTextColor)
                }
                if (spec != null) {
                    Text(
                        text = "· ${lang.t("Istirahat", "Rest")} ${spec.restSeconds}$secUnit",
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 12.sp,
                        color = tokens.mutedTextColor
                    )
                }
                Text(
                    text = "· $doneCount/${entry.sets.size} ${lang.t("Set", "Sets")}",
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (allDone) tokens.successColor else tokens.accentTextColor
                )
            }
        }

        // Quick Rest Trigger & Notes Toggle
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IronPulseTonalSurface(
                onClick = { onStartRest(spec?.restSeconds ?: 60) },
                shape = RoundedCornerShape(999.dp),
                baseColor = tokens.accentColor.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, tokens.accentColor.copy(alpha = 0.38f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ThemedIcon(
                        icon = IronPulseIcon.TIMER,
                        contentDescription = null,
                        tint = tokens.accentTextColor,
                        size = 16.dp
                    )
                    Text(
                        text = "${lang.t("Istirahat", "Rest")} ${spec?.restSeconds ?: 60}$secUnit",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.accentTextColor
                    )
                }
            }

            if (!spec?.notes.isNullOrBlank()) {
                IronPulseTonalSurface(
                    onClick = onToggleNotes,
                    shape = RoundedCornerShape(999.dp),
                    baseColor = tokens.controlBg,
                    border = BorderStroke(1.dp, tokens.subtleBorderColor)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = lang.t("Teknik", "Form"),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = tokens.palette.onSurfaceVariant
                        )
                        ThemedIcon(
                            icon = if (notesExpanded) IronPulseIcon.EXPAND_LESS else IronPulseIcon.EXPAND_MORE,
                            contentDescription = null,
                            tint = tokens.mutedTextColor,
                            size = 16.dp
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = notesExpanded && !spec?.notes.isNullOrBlank(),
            enter = if (noAnim) EnterTransition.None else expandVertically(IronPulseMotion.FluidCardSpring) + fadeIn(tween(180)),
            exit = if (noAnim) ExitTransition.None else shrinkVertically(IronPulseMotion.FluidCardSpring) + fadeOut(tween(140))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(tokens.wellBg)
                    .border(1.dp, tokens.subtleBorderColor, RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = spec?.notes ?: "",
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    color = tokens.palette.onSurfaceVariant
                )
            }
        }

        // DEDICATED EXERCISE TIMER STAGE (Timer Mode Movements)
        if (mode == ExerciseTrackingMode.TIMER) {
            val timerDirection = timerState?.direction ?: spec?.timerDirection ?: entry.timerDirection
            val activeSetObj = entry.sets.firstOrNull { it.setNumber == activeSetNumber }
            val activeTargetSeconds = (activeSetObj?.durationSeconds?.takeIf { it > 0 } ?: defaultTargetDur).coerceAtLeast(5)
            val elapsedSeconds = timerState?.elapsedSeconds ?: 0
            val displayClockSeconds = if (timerDirection == TimerDirection.COUNTDOWN) {
                (activeTargetSeconds - elapsedSeconds).coerceAtLeast(0)
            } else {
                elapsedSeconds
            }
            val timerProgress = if (activeTargetSeconds > 0) {
                (elapsedSeconds.toFloat() / activeTargetSeconds.toFloat()).coerceIn(0f, 1f)
            } else 0f

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .ironTonalControl(
                        tokens = tokens,
                        shape = RoundedCornerShape(16.dp),
                        baseColor = if (timerRunning) {
                            if (tokens.isLightTheme) Color(0xCCDCF5FF) else Color(0xB30C1924)
                        } else {
                            tokens.wellBg
                        },
                        isAccent = false
                    )
                    .border(
                        1.dp,
                        if (timerRunning) Color(0x8C38BDF8) else tokens.subtleBorderColor,
                        RoundedCornerShape(16.dp)
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${lang.t("Timer Gerakan", "Exercise Timer")} · #$activeSetNumber",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (tokens.isLightTheme) Color(0xFF0284C7) else Color(0xFF38BDF8)
                )

                if (entry.sets.size > 1) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        entry.sets.forEach { s ->
                            val isActiveSet = s.setNumber == activeSetNumber
                            Box(
                                modifier = Modifier
                                    .tactilePress(pressedScale = 0.92f, disabledByPerf = noAnim)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        when {
                                            isActiveSet -> Color(0xFF38BDF8)
                                            s.completed -> Color(0x3316A34A)
                                            else -> tokens.subtleChipBg
                                        }
                                    )
                                    .clickable { onSelectExerciseTimerSet(s.setNumber) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "S${s.setNumber}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        isActiveSet -> Color(0xFF0A0B0E)
                                        s.completed -> if (tokens.isLightTheme) Color(0xFF15803D) else Color(0xFF86EFAC)
                                        else -> tokens.mutedTextColor
                                    }
                                )
                            }
                        }
                    }
                }

                // Countdown / Countup Mode Switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .ironTonalControl(
                            tokens = tokens,
                            shape = RoundedCornerShape(999.dp),
                            baseColor = tokens.controlBg,
                            isAccent = false
                        )
                        .border(1.dp, tokens.subtleBorderColor, RoundedCornerShape(999.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        TimerDirection.COUNTDOWN to lang.t("Hitung Mundur", "Countdown"),
                        TimerDirection.COUNTUP to lang.t("Hitung Maju", "Count-Up")
                    ).forEach { (dir, label) ->
                        val active = timerDirection == dir
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .tactilePress(pressedScale = 0.96f, disabledByPerf = noAnim)
                                .then(
                                    if (active) {
                                        Modifier.ironTonalControl(
                                            tokens = tokens,
                                            shape = RoundedCornerShape(999.dp),
                                            baseColor = if (dir == TimerDirection.COUNTDOWN) Color(0xFF38BDF8) else tokens.accentColor,
                                            isAccent = true
                                        )
                                    } else {
                                        Modifier.clip(RoundedCornerShape(999.dp))
                                    }
                                )
                                .clickable { onChangeTimerDirection(dir) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    active && dir == TimerDirection.COUNTDOWN -> Color(0xFF0A0B0E)
                                    active -> tokens.onAccentColor
                                    else -> tokens.mutedTextColor
                                }
                            )
                        }
                    }
                }

                Text(
                    text = GymModelHelpers.formatTimerClock(displayClockSeconds),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.palette.onSurface
                )
                Text(
                    text = if (timerDirection == TimerDirection.COUNTDOWN) {
                        "${lang.t("Target durasi", "Target duration")}: ${GymModelHelpers.formatCompactDuration(activeTargetSeconds, lang)}"
                    } else {
                        "${lang.t("Stopwatch dari 00:00 · Target", "Stopwatch from 00:00 · Target")} ${GymModelHelpers.formatCompactDuration(activeTargetSeconds, lang)}"
                    },
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = tokens.mutedTextColor
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IronPulseButton(
                        onClick = { onToggleExerciseTimer(activeSetNumber) },
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                timerRunning -> Color(0xFFF59E0B)
                                timerDirection == TimerDirection.COUNTDOWN -> Color(0xFF38BDF8)
                                else -> tokens.accentColor
                            },
                            contentColor = if (timerRunning || timerDirection == TimerDirection.COUNTDOWN) {
                                Color(0xFF0A0B0E)
                            } else {
                                tokens.onAccentColor
                            }
                        ),
                        modifier = Modifier.height(46.dp)
                    ) {
                        ThemedIcon(
                            icon = if (timerRunning) IronPulseIcon.PAUSE else IronPulseIcon.PLAY,
                            contentDescription = null,
                            size = 18.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                timerRunning -> lang.t("Jeda", "Pause")
                                elapsedSeconds > 0 -> lang.t("Lanjut", "Resume")
                                else -> lang.t("Mulai Timer", "Start Timer")
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    IronPulseOutlinedButton(
                        onClick = onResetExerciseTimer,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, tokens.subtleBorderColor),
                        modifier = Modifier.height(46.dp)
                    ) {
                        ThemedIcon(IronPulseIcon.REFRESH, contentDescription = null, tint = tokens.palette.onSurfaceVariant, size = 16.dp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(lang.t("Reset", "Reset"), fontSize = 12.5.sp, color = tokens.palette.onSurfaceVariant)
                    }

                    if (elapsedSeconds > 0 || timerRunning) {
                        IronPulseButton(
                            onClick = onSaveExerciseTimer,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF16A34A),
                                contentColor = Color.White
                            ),
                            modifier = Modifier.height(46.dp)
                        ) {
                            ThemedIcon(IronPulseIcon.CHECK, contentDescription = null, tint = Color.White, size = 16.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(lang.t("Simpan Set #$activeSetNumber", "Save Set #$activeSetNumber"), fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (tokens.isLightTheme) Color(0xFF0077B6).copy(alpha = 0.14f)
                            else Color.White.copy(alpha = 0.1f)
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .graphicsLayer {
                                scaleX = timerProgress
                                transformOrigin = TransformOrigin(0f, 0.5f)
                            }
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (timerDirection == TimerDirection.COUNTDOWN) Color(0xFF38BDF8) else tokens.accentColor)
                    )
                }
            }
        }

        // SET ROWS
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            entry.sets.forEach { setRow ->
                val isNextActiveSet = !allDone && setRow.setNumber == firstIncompleteSet
                val rowDur = if (setRow.durationSeconds > 0) setRow.durationSeconds else defaultTargetDur

                val rowBg = when {
                    setRow.completed -> Color(0x1A16A34A)
                    mode == ExerciseTrackingMode.TIMER && setRow.setNumber == activeSetNumber -> Color(0x1238BDF8)
                    isNextActiveSet -> tokens.subtleChipBg
                    else -> tokens.wellBg
                }
                val rowBorder = when {
                    setRow.completed -> Color(0x7316A34A)
                    mode == ExerciseTrackingMode.TIMER && setRow.setNumber == activeSetNumber -> Color(0x7338BDF8)
                    isNextActiveSet -> tokens.accentColor.copy(alpha = 0.48f)
                    else -> tokens.subtleBorderColor
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .ironTonalControl(
                            tokens = tokens,
                            shape = RoundedCornerShape(16.dp),
                            baseColor = rowBg,
                            isAccent = false
                        )
                        .border(1.dp, rowBorder, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Top Line: SET N + Isolated Cooldown/Done Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val doneGreen = if (tokens.isLightTheme) Color(0xFF15803D) else Color(0xFF4ADE80)
                            Text(
                                text = "SET ${setRow.setNumber}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = when {
                                    setRow.completed -> doneGreen
                                    isNextActiveSet -> tokens.accentColor
                                    else -> tokens.palette.onSurfaceVariant
                                }
                            )
                            if (isNextActiveSet && !setRow.completed) {
                                Text(
                                    text = lang.t("Berikutnya", "Up next"),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = tokens.accentColor
                                )
                            }
                            if (setRow.completed) {
                                Text(
                                    text = lang.t("Selesai", "Done"),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = doneGreen
                                )
                            }
                        }

                        SetCompletePillButton(
                            completed = setRow.completed,
                            isNextActiveSet = isNextActiveSet,
                            cooldownSecondsFlow = cooldownSecondsFlow,
                            secUnit = secUnit,
                            onClick = { onToggleSetComplete(setRow.setNumber) }
                        )
                    }

                    // Bottom Line: Weight + Reps/Duration Steppers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (usesWeight) {
                            TactileStepperControl(
                                label = "${lang.t("Beban", "Weight")} (kg)",
                                valueText = GymModelHelpers.formatWeight(setRow.weightKg),
                                onDecrement = {
                                    val next = ((setRow.weightKg - 2.5) * 10.0).roundToInt() / 10.0
                                    onUpdateSetMetrics(setRow.setNumber, next.coerceAtLeast(0.0), setRow.reps)
                                },
                                onIncrement = {
                                    val next = ((setRow.weightKg + 2.5) * 10.0).roundToInt() / 10.0
                                    onUpdateSetMetrics(setRow.setNumber, next.coerceAtMost(999.0), setRow.reps)
                                },
                                onDirectEdit = { raw ->
                                    val parsed = raw.replace(',', '.').toDoubleOrNull()
                                    if (parsed != null) {
                                        onUpdateSetMetrics(setRow.setNumber, parsed.coerceIn(0.0, 999.0), setRow.reps)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (mode == ExerciseTrackingMode.TIMER) {
                            TactileStepperControl(
                                label = lang.t("Durasi", "Duration"),
                                valueText = GymModelHelpers.formatTimerClock(rowDur),
                                onDecrement = {
                                    onUpdateSetDuration(setRow.setNumber, (rowDur - 10).coerceAtLeast(5))
                                },
                                onIncrement = {
                                    onUpdateSetDuration(setRow.setNumber, (rowDur + 10).coerceAtMost(10800))
                                },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            TactileStepperControl(
                                label = "${lang.t("Repetisi", "Reps")} (reps)",
                                valueText = setRow.reps.toString(),
                                onDecrement = {
                                    onUpdateSetMetrics(setRow.setNumber, setRow.weightKg, (setRow.reps - 1).coerceAtLeast(0))
                                },
                                onIncrement = {
                                    onUpdateSetMetrics(setRow.setNumber, setRow.weightKg, (setRow.reps + 1).coerceAtMost(999))
                                },
                                onDirectEdit = { raw ->
                                    val parsed = raw.toIntOrNull()
                                    if (parsed != null) {
                                        onUpdateSetMetrics(setRow.setNumber, setRow.weightKg, parsed.coerceIn(0, 999))
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // + Set / - Set Footer Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IronPulseOutlinedButton(
                onClick = onAddSet,
                enabled = entry.sets.size < 12,
                shape = tokens.buttonShape,
                border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
            ) {
                ThemedIcon(IronPulseIcon.ADD, contentDescription = null, tint = tokens.accentColor, size = 16.dp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(lang.t("Tambah Set", "Add Set"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = tokens.palette.onSurface)
            }

            IronPulseOutlinedButton(
                onClick = onRemoveSet,
                enabled = entry.sets.size > 1,
                shape = tokens.buttonShape,
                border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
            ) {
                ThemedIcon(IronPulseIcon.REMOVE, contentDescription = null, tint = tokens.mutedTextColor, size = 16.dp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(lang.t("Kurangi Set", "Remove Set"), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = tokens.palette.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SetCompletePillButton(
    completed: Boolean,
    isNextActiveSet: Boolean,
    cooldownSecondsFlow: StateFlow<Int>,
    secUnit: String,
    onClick: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val cooldownRemaining = if (!completed) {
        cooldownSecondsFlow.collectAsStateWithLifecycle().value
    } else {
        0
    }
    val isBlockedByCooldown = !completed && cooldownRemaining > 0

    IronPulseTonalSurface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        baseColor = when {
            completed -> Color(0xFF16A34A)
            isBlockedByCooldown -> tokens.wellBg
            isNextActiveSet -> tokens.accentColor
            else -> tokens.controlBg
        },
        isAccent = completed || isNextActiveSet,
        pressedScale = 0.94f,
        border = BorderStroke(
            1.dp,
            when {
                completed -> Color(0xFF16A34A)
                isBlockedByCooldown -> Color(0x7338BDF8)
                isNextActiveSet -> tokens.accentColor
                else -> tokens.subtleBorderColor
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (isBlockedByCooldown) {
                Text(
                    text = "$cooldownRemaining$secUnit",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.infoColor
                )
            } else {
                ThemedIcon(
                    icon = IronPulseIcon.CHECK,
                    contentDescription = null,
                    tint = when {
                        completed -> Color.White
                        isNextActiveSet -> tokens.onAccentColor
                        else -> tokens.palette.onSurface
                    },
                    size = 16.dp
                )
                Text(
                    text = lang.t("Selesai", "Done"),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        completed -> Color.White
                        isNextActiveSet -> tokens.onAccentColor
                        else -> tokens.palette.onSurface
                    }
                )
            }
        }
    }
}

@Composable
internal fun WorkoutSessionSummaryCard(
    focusTitle: String,
    doneExercises: Int,
    totalExercises: Int,
    completedSets: Int,
    totalVolumeKg: Double,
    totalTimedSeconds: Int,
    onOpenHistory: () -> Unit,
    onBackToToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations

    val volumeOrTimeLabel = when {
        totalVolumeKg > 0.0 -> lang.t("Total Volume", "Total Volume")
        totalTimedSeconds > 0 -> lang.t("Durasi Aktif", "Active Time")
        else -> lang.t("Status Sesi", "Session Status")
    }
    val volumeOrTimeValue = when {
        totalVolumeKg > 0.0 -> "${GymModelHelpers.formatWeight(totalVolumeKg)} kg"
        totalTimedSeconds > 0 -> GymModelHelpers.formatCompactDuration(totalTimedSeconds, lang)
        else -> "100%"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens, borderOverride = tokens.successColor.copy(alpha = 0.60f))
            .padding(16.dp)
            .testTag("workout_session_summary_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(tokens.successColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(
                    icon = IronPulseIcon.CHECK_CIRCLE,
                    contentDescription = null,
                    tint = tokens.successColor,
                    size = 24.dp
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = lang.t("SESI SELESAI!", "WORKOUT COMPLETE!"),
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.1.sp,
                    color = tokens.successColor
                )
                Text(
                    text = focusTitle,
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.palette.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SummaryStatPill(
                label = lang.t("Gerakan", "Exercises"),
                value = "$doneExercises/$totalExercises",
                modifier = Modifier.weight(1f)
            )
            SummaryStatPill(
                label = lang.t("Total Set", "Sets Done"),
                value = "$completedSets",
                modifier = Modifier.weight(1f)
            )
            SummaryStatPill(
                label = volumeOrTimeLabel,
                value = volumeOrTimeValue,
                modifier = Modifier.weight(1.15f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IronPulseOutlinedButton(
                onClick = onBackToToday,
                shape = tokens.buttonShape,
                border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("summary_back_today_button")
            ) {
                ThemedIcon(
                    icon = IronPulseIcon.TODAY,
                    contentDescription = null,
                    tint = tokens.palette.onSurface,
                    size = 16.dp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = lang.t("Hari Ini", "Today"),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurface
                )
            }
            IronPulseButton(
                onClick = onOpenHistory,
                shape = tokens.buttonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = tokens.accentColor,
                    contentColor = tokens.onAccentColor
                ),
                modifier = Modifier
                    .weight(1.25f)
                    .heightIn(min = 48.dp)
                    .testTag("summary_open_history_button")
            ) {
                ThemedIcon(
                    icon = IronPulseIcon.HISTORY,
                    contentDescription = null,
                    tint = tokens.onAccentColor,
                    size = 16.dp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = lang.t("Lihat Riwayat", "View History"),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun SummaryStatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    Column(
        modifier = modifier
            .ironTonalControl(
                tokens = tokens,
                shape = RoundedCornerShape(12.dp),
                baseColor = tokens.wellBg,
                isAccent = false
            )
            .border(1.dp, tokens.subtleBorderColor, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.5.sp,
            color = tokens.mutedTextColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            fontFamily = tokens.fontPack.monoFont,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            color = tokens.palette.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun WorkoutMedalVerificationStrip(
    verification: SessionVerificationResult,
    liveElapsedSec: Int,
    liveElapsedSecondsFlow: StateFlow<Int>? = null
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val tabActive = LocalTabActive.current
    val minuteFlow = remember(liveElapsedSecondsFlow) {
        liveElapsedSecondsFlow?.map { (it / 60) * 60 }?.distinctUntilChanged()
    }
    val collectedElapsedSec = if (tabActive && minuteFlow != null) {
        minuteFlow.collectAsStateWithLifecycle(initialValue = liveElapsedSec).value
    } else {
        liveElapsedSec
    }
    val effectiveSec = maxOf(verification.effectiveDurationSeconds, collectedElapsedSec)
    val mins = effectiveSec / 60
    val verified = verification.isVerified

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("workout_medal_verification_strip")
            .ironTonalControl(
                tokens = tokens,
                shape = RoundedCornerShape(12.dp),
                baseColor = if (verified) tokens.accentColor.copy(alpha = 0.14f) else tokens.wellBg,
                isAccent = verified
            )
            .border(
                1.dp,
                if (verified) tokens.accentColor.copy(alpha = 0.45f) else tokens.subtleBorderColor,
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ThemedIcon(
            icon = if (verified) IronPulseIcon.CHECK_CIRCLE else IronPulseIcon.TIMER,
            contentDescription = null,
            tint = if (verified) tokens.accentTextColor else tokens.mutedTextColor,
            size = 15.dp
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (verified) {
                    lang.t(
                        "Terverifikasi Medali Hari Ini · ${verification.verifiedSets} set sah · $mins mnt",
                        "Today Medal Verified · ${verification.verifiedSets} valid sets · $mins min"
                    )
                } else {
                    lang.t(
                        "Progres Medali: ${verification.verifiedExercises}/${WorkoutIntegrityEvaluator.MIN_EXERCISES} gerakan · ${verification.verifiedSets}/${WorkoutIntegrityEvaluator.MIN_VERIFIED_SETS} set sah · $mins/15 mnt",
                        "Medal Progress: ${verification.verifiedExercises}/${WorkoutIntegrityEvaluator.MIN_EXERCISES} exercises · ${verification.verifiedSets}/${WorkoutIntegrityEvaluator.MIN_VERIFIED_SETS} valid sets · $mins/15m"
                    )
                },
                fontSize = 11.sp,
                fontWeight = if (verified) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = if (verified) tokens.accentTextColor else tokens.palette.onSurface
            )
            if (!verified && verification.fastTappedSets > 0) {
                Text(
                    text = lang.t(
                        "${verification.fastTappedSets} set terlalu cepat tidak masuk hitungan medali.",
                        "${verification.fastTappedSets} fast-tapped sets excluded from medal credit."
                    ),
                    fontSize = 10.sp,
                    color = tokens.warningColor
                )
            }
        }
    }
}

