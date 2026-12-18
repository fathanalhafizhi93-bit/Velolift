package com.fathan.ironpulse.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.ExerciseTrackingMode
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.WorkoutLogEntry
import com.fathan.ironpulse.ui.components.AnimatedMetricText
import com.fathan.ironpulse.ui.components.BarbellPlateAndOneRmSheet
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.PolishedEmptyStateCard
import com.fathan.ironpulse.ui.components.ThemedIcon
import com.fathan.ironpulse.ui.components.WorkoutCelebrationOverlay
import com.fathan.ironpulse.ui.components.staggeredCardEntrance
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.LocalTabActive
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.viewmodel.ExerciseTimerUiState
import com.fathan.ironpulse.ui.viewmodel.GymViewModel
import com.fathan.ironpulse.ui.viewmodel.IronPulseUiState
import kotlinx.coroutines.flow.StateFlow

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

    var selectedExerciseId by remember { mutableStateOf("") }
    var restBarDismissed by remember { mutableStateOf(false) }
    var plateCalcTarget by remember { mutableStateOf<PlateCalcTargetState?>(null) }
    val expandedNotes = remember { mutableStateMapOf<String, Boolean>() }

    LaunchedEffect(state.focusedWorkoutExerciseId, todayEntries) {
        val target = state.focusedWorkoutExerciseId
        if (!target.isNullOrBlank() && todayEntries.any { it.exerciseId == target }) {
            selectedExerciseId = target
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

    val celebrationEvent by viewModel.workoutCelebrationFlow.collectAsStateWithLifecycle()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideWorkout = maxWidth >= 760.dp
        val contentMaxWidth = if (isWideWorkout) 1040.dp else 660.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(
                    top = contentPadding.calculateTopPadding() + 12.dp,
                    bottom = 20.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = contentMaxWidth)
                    .fillMaxWidth()
            ) {
            // 1. MINIMALIST JOURNAL HEADER (Back · Session Focus · Progress Ring)
            item(key = "workout_header", contentType = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .staggeredCardEntrance(0, active = tabActive, disabledByPerf = noAnim)
                        .testTag("workout_header"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IronPulseTonalSurface(
                        onClick = onBackToToday,
                        shape = tokens.buttonShape,
                        baseColor = tokens.controlBg,
                        border = BorderStroke(1.dp, tokens.dividerColor),
                        modifier = Modifier.testTag("workout_back_today"),
                        visualModifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ThemedIcon(
                                icon = IronPulseIcon.BACK,
                                contentDescription = lang.t("Kembali", "Back"),
                                tint = tokens.palette.onSurface,
                                size = 16.dp
                            )
                            Text(
                                text = lang.t("Kembali", "Back"),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = tokens.palette.onSurface
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = lang.t("SESI LATIHAN", "SESSION LOG"),
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = tokens.mutedTextColor,
                            maxLines = 1
                        )
                        Text(
                            text = activeSchedule?.focusTitle?.takeIf { it.isNotBlank() }
                                ?: lang.t("Sesi Latihan", "Workout Session"),
                            fontFamily = tokens.fontPack.displayFont,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tokens.palette.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Crisp Mini Progress Ring (no ambient glow)
                    val animProgress by animateFloatAsState(
                        targetValue = progressPct / 100f,
                        animationSpec = if (noAnim) tween(0) else tween(260),
                        label = "workoutRing"
                    )
                    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.size(42.dp)) {
                            val stroke = 3.dp.toPx()
                            val inset = stroke * 0.5f
                            val arcSize = Size(size.width - stroke, size.height - stroke)
                            val arcTopLeft = Offset(inset, inset)
                            drawArc(
                                color = tokens.dividerColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = arcTopLeft,
                                size = arcSize,
                                style = Stroke(stroke)
                            )
                            val ringColor = if (progressPct == 100) tokens.successColor else tokens.accentColor
                            drawArc(
                                color = ringColor,
                                startAngle = -90f,
                                sweepAngle = 360f * animProgress,
                                useCenter = false,
                                topLeft = arcTopLeft,
                                size = arcSize,
                                style = Stroke(stroke, cap = StrokeCap.Round)
                            )
                        }
                        AnimatedMetricText(
                            text = "$completedSets/$totalSets",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.palette.onSurface
                        )
                    }
                }
            }

            if (hasExercises) {
                item(key = "workout_cockpit_telemetry", contentType = "telemetry") {
                    WorkoutCockpitTelemetryStrip(
                        completedSets = completedSets,
                        totalSets = totalSets,
                        doneExercises = doneExercisesCount,
                        totalExercises = todayEntries.size,
                        progressPct = progressPct,
                        totalVolumeKg = totalVolumeKg,
                        totalTimedSeconds = totalTimedSeconds,
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .staggeredCardEntrance(0, active = tabActive, disabledByPerf = noAnim)
                    )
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
                            .padding(horizontal = 16.dp)
                            .staggeredCardEntrance(1, active = tabActive, disabledByPerf = noAnim)
                            .then(if (noAnim) Modifier else Modifier.animateItem())
                    )
                }
            }

            if (activeSchedule == null || !activeSchedule.isGymDay || todayEntries.isEmpty()) {
                item(key = "workout_empty", contentType = "empty") {
                    val isRestDay = activeSchedule?.isGymDay == false
                    PolishedEmptyStateCard(
                        icon = if (isRestDay) IronPulseIcon.TIMER else IronPulseIcon.EXERCISES,
                        title = if (isRestDay) {
                            lang.t("Hari Ini Rest Day", "Today is a Rest Day")
                        } else {
                            lang.t("Belum Ada Gerakan", "No Exercises Today")
                        },
                        description = if (isRestDay) {
                            lang.t(
                                "Aktifkan latihan di Jadwal untuk mulai sesi.",
                                "Enable training in Schedule to start."
                            )
                        } else {
                            lang.t(
                                "Tambahkan gerakan untuk memulai sesi.",
                                "Add exercises to start your session."
                            )
                        },
                        accentTint = if (isRestDay) tokens.infoColor else tokens.accentTextColor,
                        actionLabel = if (isRestDay) {
                            lang.t("Buka Jadwal", "Open Schedule")
                        } else {
                            lang.t("Tambah Gerakan", "Add Exercises")
                        },
                        actionIcon = if (isRestDay) IronPulseIcon.SCHEDULE else IronPulseIcon.ADD,
                        actionTestTag = "workout_empty_action_button",
                        onAction = {
                            if (isRestDay) onOpenSchedule()
                            else onOpenExercisesForDay(state.todayDayKey)
                        },
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .staggeredCardEntrance(1, active = tabActive, disabledByPerf = noAnim)
                            .testTag("workout_empty")
                    )
                }
            } else {
                // 2. COMPACT BORDERLESS EXERCISE SWITCHER STRIP
                if (todayEntries.size > 1) {
                    item(key = "hud_exercise_switcher", contentType = "switcher") {
                        HudExerciseSwitcherStrip(
                            entries = todayEntries,
                            selectedExerciseId = selectedExerciseId,
                            exerciseTimersFlow = viewModel.exerciseTimersFlow,
                            onSelectExercise = { selectedExerciseId = it },
                            modifier = Modifier.staggeredCardEntrance(1, active = tabActive, disabledByPerf = noAnim)
                        )
                    }
                }

                // 3. SINGLE FOCUS HUD STAGE (ALWAYS DEFAULT & ONLY WORKOUT UI)
                val activeIdx = todayEntries.indexOfFirst { it.exerciseId == selectedExerciseId }.coerceAtLeast(0)
                val activeEntry = todayEntries[activeIdx]
                item(key = "gym_focus_hud_stage", contentType = "hud_stage") {
                    AnimatedContent(
                        targetState = activeIdx to activeEntry.exerciseId,
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .staggeredCardEntrance(2, active = tabActive, disabledByPerf = noAnim),
                        transitionSpec = {
                            if (noAnim) {
                                EnterTransition.None togetherWith ExitTransition.None
                            } else {
                                val forward = targetState.first >= initialState.first
                                (androidx.compose.animation.slideInHorizontally(
                                    animationSpec = tween(220, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                                ) { w -> if (forward) w / 6 else -w / 6 } +
                                    androidx.compose.animation.scaleIn(initialScale = 0.96f, animationSpec = tween(200)) +
                                    fadeIn(tween(180))) togetherWith
                                    (androidx.compose.animation.slideOutHorizontally(
                                        animationSpec = tween(170, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                                    ) { w -> if (forward) -w / 8 else w / 8 } +
                                        androidx.compose.animation.scaleOut(targetScale = 0.96f, animationSpec = tween(160)) +
                                        fadeOut(tween(130)))
                            }
                        },
                        label = "hudExerciseSwap"
                    ) { (idx, _) ->
                        val entry = todayEntries.getOrNull(idx) ?: activeEntry
                        val spec = specById[entry.exerciseId]
                        val coachSuggestion = remember(
                            entry.exerciseId,
                            entry.name,
                            spec?.targetReps,
                            spec?.equipment,
                            state.workoutHistory,
                            state.todayDateKey,
                            state.appPrefs.mascotPersonality
                        ) {
                            viewModel.suggestLoadForActiveExercise(entry, spec)
                        }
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
                            secUnit = secUnit,
                            onOpenPlateCalculator = { w, r ->
                                val targetSetNum = entry.sets.firstOrNull { !it.completed }?.setNumber
                                    ?: entry.sets.firstOrNull()?.setNumber ?: 1
                                plateCalcTarget = PlateCalcTargetState(
                                    exerciseId = entry.exerciseId,
                                    exerciseName = entry.name,
                                    setNumber = targetSetNum,
                                    weightKg = w,
                                    reps = r
                                )
                            },
                            coachSuggestion = coachSuggestion,
                            onApplyCoachSuggestion = { sug ->
                                val targetSetNum = entry.sets.firstOrNull { !it.completed }?.setNumber
                                    ?: entry.sets.firstOrNull()?.setNumber ?: 1
                                viewModel.applyPulseLoadSuggestion(entry.exerciseId, targetSetNum, sug)
                            },
                            showInlineRestCard = false,
                            allowRepAndDurationEdit = state.appPrefs.allowWorkoutRepAndTimeEdit
                        )
                    }
                }
            }
        }

            if (hasExercises) {
                val activeIdx = todayEntries.indexOfFirst { it.exerciseId == selectedExerciseId }.coerceAtLeast(0)
                val activeEntry = todayEntries[activeIdx]
                val activeSpec = specById[activeEntry.exerciseId]
                WorkoutStickyRestBar(
                    restTimerFlow = viewModel.restTimerDisplayFlow,
                    restBarDismissed = restBarDismissed,
                    recommendedRestSeconds = activeSpec?.restSeconds ?: 60,
                    activeExerciseName = activeEntry.name,
                    secUnit = secUnit,
                    onStartRest = { secs ->
                        restBarDismissed = false
                        viewModel.startManualRestTimer(secs, activeEntry.name)
                    },
                    onAdjustRest = { delta -> viewModel.adjustRestTimer(delta) },
                    onToggleRestPause = { viewModel.toggleRestPauseOrStart() },
                    onDismissRest = {
                        restBarDismissed = true
                        viewModel.stopRestTimer()
                    },
                    onUndismissRest = { restBarDismissed = false },
                    modifier = Modifier
                        .widthIn(max = contentMaxWidth)
                        .fillMaxWidth()
                        .padding(
                            start = 14.dp,
                            end = 14.dp,
                            top = 6.dp,
                            bottom = contentPadding.calculateBottomPadding() + 10.dp
                        )
                )
            }
        }

        plateCalcTarget?.let { target ->
            BarbellPlateAndOneRmSheet(
                exerciseName = target.exerciseName,
                initialWeightKg = target.weightKg,
                initialReps = target.reps,
                barbellPrefs = state.appPrefs.barbellPrefs,
                onUpdatePrefs = { prefs -> viewModel.setBarbellToolPreferences(prefs) },
                onApplyToSet = { w, r ->
                    viewModel.applyBarbellLoadToSet(
                        target.exerciseId,
                        target.setNumber,
                        w,
                        if (state.appPrefs.allowWorkoutRepAndTimeEdit) r else null
                    )
                    plateCalcTarget = null
                },
                onDismiss = { plateCalcTarget = null }
            )
        }

        WorkoutCelebrationOverlay(
            event = celebrationEvent,
            onDismiss = { viewModel.dismissWorkoutCelebration(it) },
            modifier = Modifier
                .fillMaxSize()
                .padding(top = contentPadding.calculateTopPadding())
                .zIndex(20f)
        )
    }
}

@Composable
private fun HudExerciseSwitcherStrip(
    entries: List<WorkoutLogEntry>,
    selectedExerciseId: String,
    exerciseTimersFlow: StateFlow<Map<String, ExerciseTimerUiState>>,
    onSelectExercise: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val exerciseTimers by exerciseTimersFlow.collectAsStateWithLifecycle()
    val railState = rememberLazyListState()
    val selectedIndex = entries.indexOfFirst { it.exerciseId == selectedExerciseId }.coerceAtLeast(0)

    LaunchedEffect(selectedIndex) {
        if (selectedIndex >= 0 && selectedIndex < entries.size) {
            railState.animateScrollToItem(selectedIndex)
        }
    }

    LazyRow(
        state = railState,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("hud_exercise_switcher")
    ) {
        itemsIndexed(
            items = entries,
            key = { _, e -> e.exerciseId },
            contentType = { _, _ -> "exercise_switcher_pill" }
        ) { idx, entry ->
            val isSelected = entry.exerciseId == selectedExerciseId
            val allDone = entry.sets.isNotEmpty() && entry.sets.all { it.completed }
            val timerRunning = exerciseTimers[entry.exerciseId]?.running == true
            val doneGreen = if (tokens.isLightTheme) Color(0xFF15803D) else Color(0xFF4ADE80)
            val noAnim = tokens.performance.noAnimations

            val chipBgColor by animateColorAsState(
                targetValue = when {
                    isSelected -> tokens.accentColor
                    allDone -> Color(0x1E16A34A)
                    else -> tokens.controlBg
                },
                animationSpec = if (noAnim) tween(0) else tween(200),
                label = "hudSwitcherBg"
            )
            val chipNumColor by animateColorAsState(
                targetValue = when {
                    isSelected -> tokens.onAccentColor
                    allDone -> doneGreen
                    else -> tokens.accentTextColor
                },
                animationSpec = if (noAnim) tween(0) else tween(180),
                label = "hudSwitcherNum"
            )

            IronPulseTonalSurface(
                onClick = { onSelectExercise(entry.exerciseId) },
                shape = tokens.buttonShape,
                baseColor = chipBgColor,
                isAccent = isSelected,
                pressedScale = 0.96f,
                border = BorderStroke(
                    1.dp,
                    when {
                        isSelected -> tokens.accentColor
                        allDone -> doneGreen.copy(alpha = 0.45f)
                        else -> tokens.dividerColor
                    }
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .then(if (noAnim) Modifier else Modifier.animateItem())
                    .testTag("hud_exercise_chip_$idx")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val doneSetsForChip = entry.sets.count { it.completed }
                    Text(
                        text = "${idx + 1}",
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = chipNumColor
                    )
                    Text(
                        text = entry.name,
                        fontFamily = tokens.fontPack.displayFont,
                        fontSize = 12.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (isSelected) tokens.onAccentColor else tokens.palette.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .clip(tokens.adaptiveShape(6.dp))
                            .background(
                                when {
                                    isSelected -> tokens.onAccentColor.copy(alpha = 0.20f)
                                    allDone -> doneGreen.copy(alpha = 0.16f)
                                    else -> tokens.wellBg
                                }
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "$doneSetsForChip/${entry.sets.size}",
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isSelected -> tokens.onAccentColor
                                allDone -> doneGreen
                                else -> tokens.mutedTextColor
                            }
                        )
                    }
                    if (allDone) {
                        ThemedIcon(
                            icon = IronPulseIcon.CHECK_CIRCLE,
                            contentDescription = null,
                            tint = if (isSelected) tokens.onAccentColor else doneGreen,
                            size = 14.dp
                        )
                    } else if (timerRunning) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(tokens.adaptiveCircleOrBoxShape())
                                .background(if (isSelected) tokens.onAccentColor else Color(0xFF38BDF8))
                        )
                    }
                }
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
            .ironGlassSurface(
                tokens = tokens,
                elevated = true,
                radiusOverride = tokens.cardRadius,
                ambientGlowColor = null,
                borderOverride = tokens.successColor.copy(alpha = 0.45f)
            )
            .padding(18.dp)
            .testTag("workout_session_summary_card"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(tokens.adaptiveShape(8.dp))
                    .background(tokens.successColor.copy(alpha = 0.14f))
                    .border(1.dp, tokens.successColor.copy(alpha = 0.35f), tokens.adaptiveShape(8.dp)),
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

        val summaryCardShape = tokens.cardShape
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(summaryCardShape)
                .background(tokens.wellBg)
                .border(1.dp, tokens.dividerColor, summaryCardShape)
                .padding(horizontal = 6.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SummaryStatPill(
                label = lang.t("Gerakan", "Exercises"),
                value = "$doneExercises/$totalExercises",
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(28.dp)
                    .background(tokens.dividerColor)
            )
            SummaryStatPill(
                label = lang.t("Total Set", "Sets Done"),
                value = "$completedSets",
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(28.dp)
                    .background(tokens.dividerColor)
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
            IronPulseTonalSurface(
                onClick = onBackToToday,
                shape = tokens.buttonShape,
                baseColor = tokens.controlBg,
                border = null,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("summary_back_today_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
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
        modifier = modifier.padding(horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        AnimatedMetricText(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = tokens.palette.onSurface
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

@Composable
private fun WorkoutCockpitTelemetryStrip(
    completedSets: Int,
    totalSets: Int,
    doneExercises: Int,
    totalExercises: Int,
    progressPct: Int,
    totalVolumeKg: Double,
    totalTimedSeconds: Int,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val animPct by animateFloatAsState(
        targetValue = (progressPct / 100f).coerceIn(0f, 1f),
        animationSpec = if (noAnim) tween(0) else tween(260),
        label = "cockpitSessionProgress"
    )
    val accentDone = if (progressPct == 100) tokens.successColor else tokens.accentColor
    val metricLabel = when {
        totalVolumeKg > 0.0 -> lang.t("Volume", "Volume")
        totalTimedSeconds > 0 -> lang.t("Durasi", "Duration")
        else -> lang.t("Progres", "Progress")
    }
    val metricValue = when {
        totalVolumeKg > 0.0 -> "${GymModelHelpers.formatWeight(totalVolumeKg)} kg"
        totalTimedSeconds > 0 -> GymModelHelpers.formatCompactDuration(totalTimedSeconds, lang)
        else -> "$progressPct%"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(
                tokens = tokens,
                radiusOverride = tokens.cardRadius,
                borderOverride = tokens.dividerColor
            )
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("workout_cockpit_telemetry"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CockpitTelemetryPill(
                label = lang.t("Set", "Sets"),
                value = "$completedSets/$totalSets",
                highlight = progressPct == 100
            )
            CockpitTelemetryPill(
                label = lang.t("Gerakan", "Exercises"),
                value = "$doneExercises/$totalExercises",
                highlight = doneExercises == totalExercises && totalExercises > 0
            )
            CockpitTelemetryPill(
                label = metricLabel,
                value = metricValue,
                highlight = false
            )
        }
        val trackShape = tokens.adaptiveShape(2.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(trackShape)
                .background(tokens.dividerColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animPct.coerceAtLeast(0.015f))
                    .height(4.dp)
                    .clip(trackShape)
                    .background(accentDone)
            )
        }
    }
}

@Composable
private fun CockpitTelemetryPill(
    label: String,
    value: String,
    highlight: Boolean
) {
    val tokens = LocalIronPulseTokens.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = "$label:",
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = tokens.mutedTextColor
        )
        Text(
            text = value,
            fontFamily = tokens.fontPack.monoFont,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (highlight) tokens.successColor else tokens.palette.onSurface
        )
    }
}

@Composable
private fun WorkoutStickyRestBar(
    restTimerFlow: StateFlow<com.fathan.ironpulse.ui.viewmodel.RestTimerDisplayState>,
    restBarDismissed: Boolean,
    recommendedRestSeconds: Int,
    activeExerciseName: String,
    secUnit: String,
    onStartRest: (Int) -> Unit,
    onAdjustRest: (Int) -> Unit,
    onToggleRestPause: () -> Unit,
    onDismissRest: () -> Unit,
    onUndismissRest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val rest by restTimerFlow.collectAsStateWithLifecycle()

    LaunchedEffect(rest.isActive) {
        if (rest.isActive) onUndismissRest()
    }

    val restRunning = rest.isActive
    val restRemaining = rest.remainingSeconds
    val restTotal = rest.totalSeconds.coerceAtLeast(1)
    val showActiveRest = !restBarDismissed && (restRunning || (restRemaining in 1 until restTotal))
    val doneGreen = if (tokens.isLightTheme) Color(0xFF15803D) else Color(0xFF4ADE80)
    val ringColor = if (restRemaining == 0) doneGreen else tokens.accentColor

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(
                tokens = tokens,
                elevated = true,
                radiusOverride = tokens.cardRadius,
                ambientGlowColor = null,
                borderOverride = if (showActiveRest) ringColor.copy(alpha = 0.55f) else tokens.dividerColor
            )
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("workout_sticky_rest_bar"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (showActiveRest) {
            val frac by animateFloatAsState(
                targetValue = (restRemaining.toFloat() / restTotal.toFloat()).coerceIn(0f, 1f),
                animationSpec = if (noAnim) tween(0) else tween(200),
                label = "stickyRestProgress"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemedIcon(
                        icon = IronPulseIcon.TIMER,
                        contentDescription = null,
                        tint = ringColor,
                        size = 18.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = rest.exerciseName.ifBlank { activeExerciseName },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.mutedTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = GymModelHelpers.formatRestDuration(restRemaining),
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (restRemaining == 0) tokens.successColor else tokens.palette.onSurface,
                                modifier = Modifier.testTag("workout_sticky_rest_time")
                            )
                            Text(
                                text = "/ ${GymModelHelpers.formatRestDuration(restTotal)}",
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 11.sp,
                                color = tokens.mutedTextColor,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(tokens.adaptiveShape(6.dp))
                        .background(ringColor.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = when {
                            restRemaining == 0 -> lang.t("Selesai!", "Done!")
                            restRunning -> lang.t("Istirahat", "Resting")
                            else -> lang.t("Dijeda", "Paused")
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ringColor
                    )
                }
            }

            val trackShape = tokens.adaptiveShape(2.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(trackShape)
                    .background(tokens.dividerColor)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(frac.coerceAtLeast(0.01f))
                        .height(4.dp)
                        .clip(trackShape)
                        .background(ringColor)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IronPulseTonalSurface(
                    onClick = { onAdjustRest(-15) },
                    shape = tokens.buttonShape,
                    baseColor = tokens.controlBg,
                    border = BorderStroke(1.dp, tokens.dividerColor),
                    modifier = Modifier
                        .weight(0.95f)
                        .height(48.dp)
                        .testTag("workout_sticky_rest_minus_15")
                ) {
                    Text(
                        text = "-15$secUnit",
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.palette.onSurface
                    )
                }

                IronPulseButton(
                    onClick = onToggleRestPause,
                    shape = tokens.buttonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ringColor,
                        contentColor = if (restRemaining == 0) Color(0xFF0A0B0E) else tokens.onAccentColor
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(48.dp)
                        .testTag("workout_sticky_rest_toggle")
                ) {
                    ThemedIcon(
                        icon = if (restRunning) IronPulseIcon.PAUSE else IronPulseIcon.PLAY,
                        contentDescription = null,
                        size = 17.dp
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = when {
                            restRemaining == 0 -> lang.t("Ulang", "Restart")
                            restRunning -> lang.t("Jeda", "Pause")
                            else -> lang.t("Lanjut", "Resume")
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }

                IronPulseTonalSurface(
                    onClick = { onAdjustRest(15) },
                    shape = tokens.buttonShape,
                    baseColor = tokens.controlBg,
                    border = BorderStroke(1.dp, tokens.dividerColor),
                    modifier = Modifier
                        .weight(0.95f)
                        .height(48.dp)
                        .testTag("workout_sticky_rest_plus_15")
                ) {
                    Text(
                        text = "+15$secUnit",
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.palette.onSurface
                    )
                }

                IronPulseTonalSurface(
                    onClick = onDismissRest,
                    shape = tokens.buttonShape,
                    baseColor = tokens.wellBg,
                    border = BorderStroke(1.dp, tokens.dividerColor),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("workout_sticky_rest_skip")
                ) {
                    ThemedIcon(
                        icon = IronPulseIcon.CLOSE,
                        contentDescription = lang.t("Lewati Istirahat", "Skip Rest"),
                        tint = tokens.mutedTextColor,
                        size = 18.dp
                    )
                }
            }
        } else {
            val presets = remember(recommendedRestSeconds) {
                listOf(recommendedRestSeconds, 45, 60, 90, 120).distinct()
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    ThemedIcon(
                        icon = IronPulseIcon.TIMER,
                        contentDescription = null,
                        tint = tokens.accentColor,
                        size = 17.dp
                    )
                    Text(
                        text = lang.t("Istirahat", "Rest"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.palette.onSurface
                    )
                }
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    itemsIndexed(presets) { _, secs ->
                        val isRecommended = secs == recommendedRestSeconds
                        IronPulseTonalSurface(
                            onClick = { onStartRest(secs) },
                            shape = tokens.buttonShape,
                            baseColor = if (isRecommended) {
                                tokens.accentColor.copy(alpha = 0.16f)
                            } else {
                                tokens.controlBg
                            },
                            isAccent = isRecommended,
                            border = BorderStroke(
                                1.dp,
                                if (isRecommended) tokens.accentColor.copy(alpha = 0.50f)
                                else tokens.dividerColor
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("workout_sticky_rest_preset_$secs"),
                            visualModifier = Modifier.height(48.dp)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 13.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$secs$secUnit",
                                    fontFamily = tokens.fontPack.monoFont,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isRecommended) tokens.accentTextColor else tokens.palette.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class PlateCalcTargetState(
    val exerciseId: String,
    val exerciseName: String,
    val setNumber: Int,
    val weightKg: Double,
    val reps: Int
)
