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

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                top = contentPadding.calculateTopPadding() + 14.dp,
                bottom = contentPadding.calculateBottomPadding() + 92.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 640.dp)
                .fillMaxSize()
        ) {
            // 1. MINIMALIST TONAL TOP HEADER (Back to Today · Session Focus · Progress Ring)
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
                        shape = RoundedCornerShape(999.dp),
                        baseColor = tokens.controlBg,
                        border = BorderStroke(1.dp, tokens.subtleBorderColor.copy(alpha = 0.65f)),
                        modifier = Modifier.testTag("workout_back_today")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ThemedIcon(
                                icon = IronPulseIcon.BACK,
                                contentDescription = lang.t("Kembali ke Hari Ini", "Back to Today"),
                                tint = tokens.palette.onSurface,
                                size = 16.dp
                            )
                            Text(
                                text = lang.t("Hari Ini", "Today"),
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
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = activeSchedule?.focusTitle?.takeIf { it.isNotBlank() }
                                ?: lang.t("Sesi Latihan", "Workout Session"),
                            fontFamily = tokens.fontPack.displayFont,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.palette.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Mini Progress Ring
                    val animProgress by animateFloatAsState(
                        targetValue = progressPct / 100f,
                        animationSpec = if (noAnim) tween(0) else tween(260),
                        label = "workoutRing"
                    )
                    val miniTrack = if (tokens.isLightTheme) {
                        Color(0xFF0077B6).copy(alpha = 0.14f)
                    } else {
                        Color.White.copy(alpha = 0.10f)
                    }
                    Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 3.5.dp.toPx()
                            val inset = stroke * 0.5f
                            val arcSize = Size(size.width - stroke, size.height - stroke)
                            val arcTopLeft = Offset(inset, inset)
                            drawArc(
                                color = miniTrack,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = arcTopLeft,
                                size = arcSize,
                                style = Stroke(stroke)
                            )
                            val ringColor = if (progressPct == 100) tokens.successColor else tokens.accentColor
                            if (!tokens.performance.noAmbientGlow && animProgress > 0.02f) {
                                drawArc(
                                    color = ringColor.copy(alpha = 0.22f),
                                    startAngle = -90f,
                                    sweepAngle = 360f * animProgress,
                                    useCenter = false,
                                    topLeft = arcTopLeft,
                                    size = arcSize,
                                    style = Stroke(stroke * 2.2f, cap = StrokeCap.Round)
                                )
                            }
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
                            lang.t("Hari Ini Dijadwalkan Rest Day", "Today is a Rest Day")
                        } else {
                            lang.t("Belum Ada Gerakan Hari Ini", "No Exercises Scheduled Today")
                        },
                        description = if (isRestDay) {
                            lang.t(
                                "Pemulihan optimal membantu progres angkatan berikutnya. Aktifkan latihan di Jadwal jika ingin mulai sesi.",
                                "Optimal recovery fuels your next session. Enable training in Schedule if you want to lift today."
                            )
                        } else {
                            lang.t(
                                "Tambahkan gerakan untuk hari ini dari pustaka gerakan atau buat gerakan kustom.",
                                "Add movements for today from the exercise library or create your own."
                            )
                        },
                        accentTint = if (isRestDay) tokens.infoColor else tokens.accentTextColor,
                        actionLabel = if (isRestDay) {
                            lang.t("Buka Tab Jadwal", "Open Schedule Tab")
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
                            }
                        )
                    }
                }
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
                    viewModel.applyBarbellLoadToSet(target.exerciseId, target.setNumber, w, r)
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
                shape = RoundedCornerShape(999.dp),
                baseColor = chipBgColor,
                isAccent = isSelected,
                pressedScale = 0.95f,
                border = null,
                modifier = Modifier
                    .then(if (noAnim) Modifier else Modifier.animateItem())
                    .testTag("hud_exercise_chip_$idx")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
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
                                .clip(CircleShape)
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
                ambientGlowColor = tokens.successColor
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
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(tokens.wellBg.copy(alpha = if (tokens.isLightTheme) 0.62f else 0.64f))
                .border(1.dp, tokens.subtleBorderColor.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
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

private data class PlateCalcTargetState(
    val exerciseId: String,
    val exerciseName: String,
    val setNumber: Int,
    val weightKg: Double,
    val reps: Int
)
