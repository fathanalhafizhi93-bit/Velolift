package com.fathan.ironpulse.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.fathan.ironpulse.data.GymPresets
import com.fathan.ironpulse.data.PresetExerciseTemplate
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.EquipmentBucket
import com.fathan.ironpulse.model.ExerciseItem
import com.fathan.ironpulse.model.ExerciseTrackingMode
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.MuscleAnatomyResolver
import com.fathan.ironpulse.model.MuscleGroup
import com.fathan.ironpulse.model.TimerDirection
import com.fathan.ironpulse.ui.components.AmbientPhaseBackdrop
import com.fathan.ironpulse.ui.components.ConfirmDeleteDialog
import com.fathan.ironpulse.ui.components.ExerciseAnatomyDetailDialog
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.IronPulseMotion
import com.fathan.ironpulse.ui.components.MuscleAnatomyThumbnail
import com.fathan.ironpulse.ui.components.PolishedEmptyStateCard
import com.fathan.ironpulse.ui.components.ThemedIcon
import com.fathan.ironpulse.ui.components.fluidModalEntrance
import com.fathan.ironpulse.ui.components.staggeredCardEntrance
import com.fathan.ironpulse.ui.components.tactilePress
import com.fathan.ironpulse.ui.components.TutorialSpotlightTarget
import com.fathan.ironpulse.ui.components.tutorialSpotlightTarget
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseOutlinedButton
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.LocalTabActive
import com.fathan.ironpulse.ui.theme.ironGlassBar
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.theme.ironTonalControl
import com.fathan.ironpulse.ui.viewmodel.GymViewModel
import com.fathan.ironpulse.ui.viewmodel.IronPulseUiState
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExercisesScreen(
    state: IronPulseUiState,
    viewModel: GymViewModel,
    contentPadding: PaddingValues,
    listState: LazyListState = rememberLazyListState(),
    onOpenLibrary: (() -> Unit)? = null
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val tabActive = LocalTabActive.current
    val selectedDay = state.selectedExerciseDayKey
    val schedule = state.schedules[selectedDay]
    val exercises = schedule?.exercises ?: emptyList()
    val dayRailListState = rememberLazyListState()

    LaunchedEffect(selectedDay, noAnim) {
        val targetIdx = DayKey.entries.indexOf(selectedDay)
        if (targetIdx >= 0) {
            if (noAnim) {
                dayRailListState.scrollToItem(targetIdx)
            } else {
                dayRailListState.animateScrollToItem(targetIdx)
            }
        }
    }

    var localShowLibrary by remember { mutableStateOf(false) }
    val openLibrary: () -> Unit = {
        if (onOpenLibrary != null) onOpenLibrary() else localShowLibrary = true
    }
    var editingExercise by remember { mutableStateOf<ExerciseItem?>(null) }
    var inspectingExercise by remember { mutableStateOf<ExerciseItem?>(null) }
    var showCreateCustomModal by remember { mutableStateOf(false) }
    var pendingDeleteExercise by remember { mutableStateOf<ExerciseItem?>(null) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                top = contentPadding.calculateTopPadding() + 16.dp,
                bottom = contentPadding.calculateBottomPadding() + 92.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .testTag("exercises_list")
        ) {
            // Minimalist Unified Day Card
            item(key = "exercises_header", contentType = "header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .staggeredCardEntrance(0, active = tabActive, disabledByPerf = noAnim)
                        .animateContentSize(animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS))
                        .tutorialSpotlightTarget(TutorialSpotlightTarget.EXERCISES_HEADER)
                        .ironGlassSurface(tokens)
                        .padding(18.dp)
                        .testTag("exercises_day_card"),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = lang.t("PROGRAM HARI", "ACTIVE SPLIT"),
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.9.sp,
                                color = tokens.accentTextColor
                            )
                            Text(
                                text = schedule?.focusTitle?.ifBlank { selectedDay.label(lang) } ?: selectedDay.label(lang),
                                fontFamily = tokens.fontPack.displayFont,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = tokens.palette.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (schedule?.isGymDay == true) {
                                    "${selectedDay.label(lang)} · ${lang.t("Hari Latihan", "Gym Day")}"
                                } else {
                                    "${selectedDay.label(lang)} · ${lang.t("Pemulihan", "Rest Day")}"
                                },
                                fontFamily = tokens.fontPack.bodyFont,
                                fontSize = 12.sp,
                                color = tokens.palette.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IronPulseTonalSurface(
                            shape = tokens.buttonShape,
                            baseColor = if (exercises.size >= 30) Color(0x2EF59E0B) else tokens.accentColor.copy(alpha = 0.14f),
                            border = BorderStroke(
                                1.dp,
                                if (exercises.size >= 30) Color(0x80F59E0B) else tokens.accentColor.copy(alpha = 0.35f)
                            )
                        ) {
                            Text(
                                text = "${exercises.size}/30",
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (exercises.size >= 30) tokens.warningColor else tokens.accentTextColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IronPulseButton(
                            onClick = openLibrary,
                            shape = tokens.buttonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tokens.accentColor,
                                contentColor = tokens.onAccentColor
                            ),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(48.dp)
                                .testTag("open_exercise_library_button"),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            ThemedIcon(IronPulseIcon.LIBRARY_ADD, contentDescription = null, size = 17.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = lang.t(
                                    "Pustaka (${GymPresets.EXERCISE_LIBRARY.size})",
                                    "Library (${GymPresets.EXERCISE_LIBRARY.size})"
                                ),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IronPulseOutlinedButton(
                            onClick = { showCreateCustomModal = true },
                            shape = tokens.buttonShape,
                            border = BorderStroke(0.85.dp, tokens.subtleBorderColor),
                            modifier = Modifier
                                .weight(0.9f)
                                .height(48.dp)
                                .testTag("open_custom_exercise_button"),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            ThemedIcon(IronPulseIcon.ADD, contentDescription = null, tint = tokens.accentTextColor, size = 17.dp)
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = lang.t("Buat Baru", "Custom"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = tokens.palette.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Minimalist 7-Day Selector Rail
            item(key = "day_rail", contentType = "day_rail") {
                LazyRow(
                    state = dayRailListState,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredCardEntrance(1, active = tabActive, disabledByPerf = noAnim)
                        .testTag("exercises_day_rail")
                ) {
                    items(DayKey.entries, key = { it.key }, contentType = { "day_chip" }) { day ->
                        val daySched = state.schedules[day]
                        val count = daySched?.exercises?.size ?: 0
                        val isSelected = day == selectedDay
                        val isToday = day == state.todayDayKey
                        val chipBaseColor by animateColorAsState(
                            targetValue = if (isSelected) tokens.accentColor else tokens.controlBg,
                            animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                            label = "exDayBg_${day.key}"
                        )
                        val chipBorderColor by animateColorAsState(
                            targetValue = when {
                                isSelected -> tokens.accentColor
                                isToday -> tokens.accentColor.copy(alpha = 0.45f)
                                else -> Color.Transparent
                            },
                            animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                            label = "exDayBorder_${day.key}"
                        )
                        val chipTextColor by animateColorAsState(
                            targetValue = if (isSelected) tokens.onAccentColor else tokens.palette.onSurface,
                            animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                            label = "exDayText_${day.key}"
                        )
                        IronPulseTonalSurface(
                            onClick = { viewModel.setSelectedExerciseDay(day) },
                            shape = tokens.buttonShape,
                            baseColor = chipBaseColor,
                            isAccent = isSelected,
                            pressedScale = 0.94f,
                            border = if (chipBorderColor.alpha > 0.01f) BorderStroke(1.dp, chipBorderColor) else null,
                            modifier = Modifier.testTag("exercises_day_chip_${day.key}"),
                            visualModifier = Modifier.heightIn(min = 42.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = day.label(lang),
                                    fontFamily = tokens.fontPack.displayFont,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = chipTextColor
                                )
                                Text(
                                    text = "$count",
                                    fontFamily = tokens.fontPack.monoFont,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) tokens.onAccentColor.copy(alpha = 0.85f) else tokens.mutedTextColor
                                )
                            }
                        }
                    }
                }
            }

            // Empty State or Minimalist Exercise Cards
            if (exercises.isEmpty()) {
                item(key = "exercises_empty", contentType = "empty") {
                    PolishedEmptyStateCard(
                        icon = IronPulseIcon.EXERCISES,
                        title = lang.t(
                            "Belum Ada Gerakan di ${selectedDay.label(lang)}",
                            "No Movements on ${selectedDay.label(lang)}"
                        ),
                        description = lang.t(
                            "Pilih dari ${GymPresets.EXERCISE_LIBRARY.size}+ gerakan lengkap dengan diagram otot atau buat kustom.",
                            "Pick from ${GymPresets.EXERCISE_LIBRARY.size}+ movements with muscle maps or create your own."
                        ),
                        accentTint = tokens.accentTextColor,
                        actionLabel = lang.t("Buka Pustaka Gerakan", "Open Exercise Library"),
                        actionIcon = IronPulseIcon.LIBRARY_ADD,
                        actionTestTag = "exercises_open_library_button",
                        onAction = openLibrary,
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .staggeredCardEntrance(2, active = tabActive, disabledByPerf = noAnim)
                            .testTag("exercises_empty")
                    )
                }
            } else {
                itemsIndexed(
                    items = exercises,
                    key = { _, item -> item.id },
                    contentType = { _, _ -> "exercise_manage_card" }
                ) { idx, ex ->
                    ScheduledExerciseManageCard(
                        index = idx,
                        total = exercises.size,
                        exercise = ex,
                        lang = lang,
                        onInspect = { inspectingExercise = ex },
                        onMoveUp = { viewModel.moveExerciseInDay(selectedDay, ex.id, moveUp = true) },
                        onMoveDown = { viewModel.moveExerciseInDay(selectedDay, ex.id, moveUp = false) },
                        onEdit = { editingExercise = ex },
                        onDelete = { pendingDeleteExercise = ex },
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .then(if (noAnim) Modifier else Modifier.animateItem())
                            .then(
                                if (idx < 3) {
                                    Modifier.staggeredCardEntrance(idx + 2, active = tabActive, disabledByPerf = noAnim)
                                } else {
                                    Modifier
                                }
                            )
                    )
                }
            }
        }
    }

    if (onOpenLibrary == null) {
        AnimatedVisibility(
            visible = localShowLibrary,
            enter = if (noAnim) EnterTransition.None else slideInVertically(tween(260)) { it / 8 } + fadeIn(tween(220)),
            exit = if (noAnim) ExitTransition.None else slideOutVertically(tween(200)) { it / 10 } + fadeOut(tween(180))
        ) {
            ExerciseLibraryFullScreen(
                lang = lang,
                selectedDayLabel = selectedDay.label(lang),
                existingNames = exercises.map { it.name.lowercase(Locale.ROOT) }.toSet(),
                remainingSlots = (30 - exercises.size).coerceAtLeast(0),
                onAddSingle = { tmpl ->
                    viewModel.addTemplatesToDay(selectedDay, listOf(tmpl))
                },
                onAddBatch = { tmpls ->
                    viewModel.addTemplatesToDay(selectedDay, tmpls)
                    localShowLibrary = false
                },
                onDismiss = { localShowLibrary = false }
            )
        }
    }

    val inspected = inspectingExercise
    if (inspected != null) {
        ExerciseAnatomyDetailDialog(
            name = inspected.name,
            muscleGroup = inspected.muscleGroup,
            equipment = inspected.equipment,
            targetSets = inspected.targetSets,
            targetReps = inspected.targetReps,
            targetWeightKg = inspected.targetWeightKg,
            restSeconds = inspected.restSeconds,
            notes = inspected.notes,
            trackingMode = inspected.trackingMode,
            usesWeight = inspected.usesWeight,
            timerDirection = inspected.timerDirection,
            targetDurationSeconds = inspected.targetDurationSeconds,
            lang = lang,
            primaryActionLabel = lang.t("Ubah Gerakan", "Edit Movement"),
            onPrimaryAction = {
                editingExercise = inspected
                inspectingExercise = null
            },
            secondaryActionLabel = lang.t("Tutup", "Close"),
            onSecondaryAction = { inspectingExercise = null },
            onDismiss = { inspectingExercise = null }
        )
    }

    if (showCreateCustomModal || editingExercise != null) {
        ExerciseFormModal(
            lang = lang,
            initial = editingExercise,
            onSave = { item ->
                if (editingExercise != null) {
                    viewModel.updateExerciseInDay(selectedDay, item)
                } else {
                    viewModel.addCustomExerciseToDay(selectedDay, item)
                }
                editingExercise = null
                showCreateCustomModal = false
            },
            onDismiss = {
                editingExercise = null
                showCreateCustomModal = false
            }
        )
    }

    val toDelete = pendingDeleteExercise
    if (toDelete != null) {
        ConfirmDeleteDialog(
            title = lang.t("Hapus Gerakan?", "Delete Movement?"),
            message = lang.t(
                "Hapus \"${toDelete.name}\" dari jadwal ${selectedDay.label(lang)}?",
                "Remove \"${toDelete.name}\" from ${selectedDay.label(lang)}'s schedule?"
            ),
            confirmLabel = lang.t("Hapus", "Delete"),
            cancelLabel = lang.t("Batal", "Cancel"),
            onConfirm = {
                viewModel.removeExerciseFromDay(selectedDay, toDelete.id)
                pendingDeleteExercise = null
            },
            onDismiss = { pendingDeleteExercise = null }
        )
    }
}

@Composable
private fun ScheduledExerciseManageCard(
    index: Int,
    total: Int,
    exercise: ExerciseItem,
    lang: AppLanguage,
    onInspect: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val isTimer = exercise.trackingMode == ExerciseTrackingMode.TIMER
    val anatomy = remember(exercise.name, exercise.muscleGroup, exercise.equipment) {
        MuscleAnatomyResolver.resolve(exercise.name, exercise.muscleGroup, exercise.equipment)
    }
    var menuExpanded by remember { mutableStateOf(false) }

    val summaryText = remember(exercise, lang) {
        buildString {
            append(exercise.muscleGroup.label(lang))
            append(" · ")
            append(exercise.equipment)
            append(" · ")
            append("${exercise.targetSets}×")
            if (isTimer) {
                append(GymModelHelpers.formatCompactDuration(exercise.targetDurationSeconds, lang))
            } else {
                append(exercise.targetReps)
            }
            if (exercise.usesWeight && exercise.targetWeightKg > 0.0) {
                append(" · ${GymModelHelpers.formatWeight(exercise.targetWeightKg)}kg")
            }
        }
    }

    IronPulseTonalSurface(
        onClick = onInspect,
        shape = tokens.cardShape,
        baseColor = tokens.palette.surfaceContainer,
        border = BorderStroke(0.75.dp, tokens.subtleBorderColor),
        modifier = modifier
            .fillMaxWidth()
            .testTag("exercise_card_${exercise.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            MuscleAnatomyThumbnail(
                anatomy = anatomy,
                width = 56.dp,
                height = 48.dp,
                modifier = Modifier.testTag("exercise_anatomy_thumb_${exercise.id}")
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "#${index + 1}",
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.accentTextColor
                    )
                    Text(
                        text = exercise.name,
                        fontFamily = tokens.fontPack.displayFont,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.palette.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = summaryText,
                    fontFamily = tokens.fontPack.bodyFont,
                    fontSize = 12.sp,
                    color = tokens.palette.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("exercise_more_${exercise.id}")
                ) {
                    ThemedIcon(
                        icon = IronPulseIcon.MORE_VERT,
                        contentDescription = lang.t("Opsi gerakan", "Movement options"),
                        tint = tokens.palette.onSurfaceVariant,
                        size = 18.dp
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(lang.t("Lihat Otot & Detail", "View Muscles & Detail")) },
                        leadingIcon = {
                            ThemedIcon(IronPulseIcon.INFO, contentDescription = null, tint = tokens.accentTextColor, size = 18.dp)
                        },
                        onClick = {
                            menuExpanded = false
                            onInspect()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(lang.t("Ubah Gerakan", "Edit Movement")) },
                        leadingIcon = {
                            ThemedIcon(IronPulseIcon.EDIT, contentDescription = null, tint = tokens.palette.onSurface, size = 18.dp)
                        },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        }
                    )
                    if (index > 0) {
                        DropdownMenuItem(
                            text = { Text(lang.t("Naikkan Urutan", "Move Up")) },
                            leadingIcon = {
                                ThemedIcon(IronPulseIcon.EXPAND_LESS, contentDescription = null, tint = tokens.palette.onSurface, size = 18.dp)
                            },
                            onClick = {
                                menuExpanded = false
                                onMoveUp()
                            }
                        )
                    }
                    if (index < total - 1) {
                        DropdownMenuItem(
                            text = { Text(lang.t("Turunkan Urutan", "Move Down")) },
                            leadingIcon = {
                                ThemedIcon(IronPulseIcon.EXPAND_MORE, contentDescription = null, tint = tokens.palette.onSurface, size = 18.dp)
                            },
                            onClick = {
                                menuExpanded = false
                                onMoveDown()
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(lang.t("Hapus", "Delete"), color = tokens.dangerColor) },
                        leadingIcon = {
                            ThemedIcon(IronPulseIcon.DELETE, contentDescription = null, tint = tokens.dangerColor, size = 18.dp)
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SmallMetaBadge(
    text: String,
    color: Color,
    fill: Color
) {
    val tokens = LocalIronPulseTokens.current
    Box(
        modifier = Modifier
            .clip(tokens.buttonShape)
            .background(fill)
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseLibraryFullScreen(
    lang: AppLanguage,
    selectedDayLabel: String,
    existingNames: Set<String>,
    remainingSlots: Int,
    onAddSingle: (PresetExerciseTemplate) -> Unit,
    onAddBatch: (List<PresetExerciseTemplate>) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations
    var query by remember { mutableStateOf("") }
    var activeFilterTab by remember { mutableStateOf(LibraryFilterTab.MUSCLE) }
    var selectedMuscle by remember { mutableStateOf<MuscleGroup?>(null) }
    var selectedBucket by remember { mutableStateOf(EquipmentBucket.ALL) }
    var multiSelectMode by remember { mutableStateOf(true) }
    val selectedNames = remember { mutableStateListOf<String>() }
    var previewTemplate by remember { mutableStateOf<PresetExerciseTemplate?>(null) }

    BackHandler(onBack = onDismiss)

    val filtered by remember(lang) {
        derivedStateOf {
            val q = query.trim().lowercase(Locale.ROOT)
            GymPresets.EXERCISE_SEARCH_INDEX.filter { entry ->
                val item = entry.template
                val matchMuscle = selectedMuscle == null || item.muscleGroup == selectedMuscle
                val matchBucket = selectedBucket.matches(item.equipment)
                val matchQuery = entry.matchesQuery(q, lang)
                matchMuscle && matchBucket && matchQuery
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("exercise_library_fullscreen")
    ) {
        AmbientPhaseBackdrop()

        Column(modifier = Modifier.fillMaxSize()) {
            // Full-Screen Pinned Top App Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .ironGlassBar(tokens, bottomHairlineColor = tokens.surfaceBorderColor)
                    .statusBarsPadding(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .tactilePress(disabledByPerf = noAnim)
                            .testTag("exercise_library_back_button")
                    ) {
                        ThemedIcon(
                            icon = IronPulseIcon.BACK,
                            contentDescription = lang.t("Kembali", "Back"),
                            tint = tokens.palette.onSurface,
                            size = 22.dp
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lang.t(
                                "Pustaka Gerakan (${GymPresets.EXERCISE_LIBRARY.size})",
                                "Exercise Library (${GymPresets.EXERCISE_LIBRARY.size})"
                            ),
                            fontFamily = tokens.fontPack.displayFont,
                            fontSize = 18.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tokens.palette.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$selectedDayLabel · ${lang.t("Menampilkan ${filtered.size} gerakan", "Showing ${filtered.size} movements")}",
                            fontFamily = tokens.fontPack.bodyFont,
                            fontSize = 12.sp,
                            color = tokens.palette.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IronPulseTonalSurface(
                        shape = tokens.buttonShape,
                        baseColor = if (remainingSlots <= 0) Color(0x2EF59E0B) else tokens.accentColor.copy(alpha = 0.14f),
                        border = BorderStroke(
                            1.dp,
                            if (remainingSlots <= 0) Color(0x80F59E0B) else tokens.accentColor.copy(alpha = 0.35f)
                        )
                    ) {
                        Text(
                            text = lang.t("$remainingSlots slot", "$remainingSlots left"),
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (remainingSlots <= 0) tokens.warningColor else tokens.accentTextColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Centered Responsive Catalog Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 720.dp)
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Search Input
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = {
                            Text(lang.t("Cari gerakan, sub-otot, atau alat...", "Search movement, muscle, or gear..."))
                        },
                        leadingIcon = {
                            ThemedIcon(IronPulseIcon.SEARCH, contentDescription = null, tint = tokens.accentColor, size = 18.dp)
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(
                                    onClick = { query = "" },
                                    modifier = Modifier.tactilePress(disabledByPerf = noAnim)
                                ) {
                                    ThemedIcon(IronPulseIcon.CLOSE, contentDescription = "Clear", size = 18.dp)
                                }
                            }
                        },
                        singleLine = true,
                        shape = tokens.inputShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = tokens.accentColor,
                            unfocusedBorderColor = tokens.surfaceBorderColor,
                            focusedTextColor = tokens.palette.onSurface,
                            unfocusedTextColor = tokens.palette.onSurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("exercise_library_search")
                    )

                    // Reworked Segmented Glass Filter Tab Switcher (Muscles vs Equipment) + Single Active Chip Strip
                    val hasAnyFilter = selectedMuscle != null || selectedBucket != EquipmentBucket.ALL
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .ironGlassSurface(tokens, subtle = true)
                            .padding(5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LibraryFilterTab.entries.forEach { tab ->
                            val isTabSelected = activeFilterTab == tab
                            val activeFilterSummary = when (tab) {
                                LibraryFilterTab.MUSCLE -> selectedMuscle?.label(lang)
                                LibraryFilterTab.EQUIPMENT -> if (selectedBucket != EquipmentBucket.ALL) selectedBucket.label(lang) else null
                            }
                            val tabLabel = when (tab) {
                                LibraryFilterTab.MUSCLE -> lang.t("Otot", "Muscles")
                                LibraryFilterTab.EQUIPMENT -> lang.t("Alat", "Equipment")
                            }
                            val tabTag = when (tab) {
                                LibraryFilterTab.MUSCLE -> "library_filter_tab_muscle"
                                LibraryFilterTab.EQUIPMENT -> "library_filter_tab_equipment"
                            }
                            val tabBg by animateColorAsState(
                                targetValue = if (isTabSelected) tokens.accentColor else tokens.wellBg,
                                animationSpec = tween(if (noAnim) 0 else 180),
                                label = "libTabBg_${tab.name}"
                            )
                            val tabFg by animateColorAsState(
                                targetValue = if (isTabSelected) tokens.onAccentColor else tokens.palette.onSurfaceVariant,
                                animationSpec = tween(if (noAnim) 0 else 180),
                                label = "libTabFg_${tab.name}"
                            )
                            val tabShape = RoundedCornerShape(12.dp)
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .tactilePress(disabledByPerf = noAnim)
                                    .ironTonalControl(
                                        tokens = tokens,
                                        shape = tabShape,
                                        baseColor = tabBg,
                                        isAccent = isTabSelected
                                    )
                                    .border(
                                        width = if (isTabSelected) 1.dp else 0.75.dp,
                                        color = if (isTabSelected) {
                                            tokens.accentColor.copy(alpha = 0.55f)
                                        } else {
                                            tokens.subtleBorderColor.copy(alpha = 0.45f)
                                        },
                                        shape = tabShape
                                    )
                                    .clip(tabShape)
                                    .clickable(role = Role.Tab) { activeFilterTab = tab }
                                    .padding(horizontal = 10.dp, vertical = 10.dp)
                                    .testTag(tabTag),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (activeFilterSummary != null) "$tabLabel · $activeFilterSummary" else tabLabel,
                                    fontFamily = tokens.fontPack.displayFont,
                                    fontSize = 12.sp,
                                    fontWeight = if (isTabSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = tabFg,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (hasAnyFilter) {
                            IronPulseTonalSurface(
                                onClick = {
                                    selectedMuscle = null
                                    selectedBucket = EquipmentBucket.ALL
                                },
                                shape = RoundedCornerShape(12.dp),
                                baseColor = tokens.wellBg,
                                border = BorderStroke(0.85.dp, tokens.subtleBorderColor),
                                modifier = Modifier.testTag("library_filter_reset_button"),
                                visualModifier = Modifier.heightIn(min = 44.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    ThemedIcon(
                                        icon = IronPulseIcon.CLOSE,
                                        contentDescription = lang.t("Reset filter", "Reset filters"),
                                        tint = tokens.accentTextColor,
                                        size = 14.dp
                                    )
                                    Text(
                                        text = lang.t("Reset", "Reset"),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tokens.accentTextColor,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    AnimatedContent(
                        targetState = activeFilterTab,
                        transitionSpec = {
                            if (noAnim) {
                                EnterTransition.None togetherWith ExitTransition.None
                            } else {
                                val forward = targetState.ordinal >= initialState.ordinal
                                (slideInHorizontally(tween(200)) { if (forward) it / 8 else -it / 8 } + fadeIn(tween(170))) togetherWith
                                    (slideOutHorizontally(tween(150)) { if (forward) -it / 10 else it / 10 } + fadeOut(tween(130)))
                            }
                        },
                        label = "libraryFilterChipStrip"
                    ) { filterTab ->
                        when (filterTab) {
                            LibraryFilterTab.MUSCLE -> {
                                LazyRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    item(key = "muscle_all", contentType = "filter_pill") {
                                        FilterPill(
                                            label = lang.t("Semua Otot", "All Muscles"),
                                            selected = selectedMuscle == null,
                                            onClick = { selectedMuscle = null }
                                        )
                                    }
                                    items(MuscleGroup.entries, key = { it.name }, contentType = { "filter_pill" }) { mg ->
                                        FilterPill(
                                            label = mg.label(lang),
                                            selected = selectedMuscle == mg,
                                            onClick = { selectedMuscle = if (selectedMuscle == mg) null else mg }
                                        )
                                    }
                                }
                            }

                            LibraryFilterTab.EQUIPMENT -> {
                                LazyRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    items(EquipmentBucket.entries, key = { it.name }, contentType = { "filter_pill" }) { bucket ->
                                        FilterPill(
                                            label = bucket.label(lang),
                                            selected = selectedBucket == bucket,
                                            onClick = { selectedBucket = bucket }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Slimmer Inline Multi-select Toggle Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .ironGlassSurface(tokens, subtle = true)
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lang.t("Mode Pilih Banyak", "Multi-select mode"),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = tokens.palette.onSurface
                            )
                            Text(
                                text = if (multiSelectMode) {
                                    lang.t(
                                        "${selectedNames.size} dipilih · maks $remainingSlots",
                                        "${selectedNames.size} selected · max $remainingSlots"
                                    )
                                } else {
                                    lang.t("Ketuk gerakan untuk langsung menambahkan", "Tap any movement to add immediately")
                                },
                                fontSize = 11.sp,
                                color = tokens.palette.onSurfaceVariant
                            )
                        }
                        if (multiSelectMode && selectedNames.isNotEmpty()) {
                            TextButton(
                                onClick = { selectedNames.clear() },
                                modifier = Modifier.tactilePress(disabledByPerf = noAnim)
                            ) {
                                Text(
                                    text = lang.t("Reset", "Clear"),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tokens.accentTextColor
                                )
                            }
                        }
                        Switch(
                            checked = multiSelectMode,
                            onCheckedChange = {
                                multiSelectMode = it
                                if (!it) selectedNames.clear()
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = tokens.onAccentColor,
                                checkedTrackColor = tokens.accentColor
                            )
                        )
                    }
                }

                // Full-Height Scrollable Catalog
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("exercise_library_list"),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 2.dp,
                        bottom = if (multiSelectMode) 16.dp else 28.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (filtered.isEmpty()) {
                        item(key = "library_empty") {
                            PolishedEmptyStateCard(
                                icon = IronPulseIcon.SEARCH,
                                title = lang.t("Tidak ada gerakan yang cocok.", "No matching exercises found."),
                                description = lang.t(
                                    "Coba ubah kata kunci atau filter otot/alat di atas.",
                                    "Try adjusting your search or muscle/equipment filters above."
                                ),
                                accentTint = tokens.infoColor,
                                subtleSurface = true,
                                modifier = Modifier.testTag("library_empty")
                            )
                        }
                    } else {
                        itemsIndexed(
                            items = filtered,
                            key = { _, entry -> entry.template.name },
                            contentType = { _, _ -> "library_exercise_row" }
                        ) { _, entry ->
                            val tmpl = entry.template
                            val isAlreadyInDay = existingNames.contains(entry.normalizedName)
                            val isChecked = selectedNames.contains(tmpl.name)
                            val anatomy = entry.anatomy

                            IronPulseTonalSurface(
                                onClick = {
                                    if (multiSelectMode) {
                                        if (isChecked) selectedNames.remove(tmpl.name)
                                        else if (selectedNames.size < remainingSlots) selectedNames.add(tmpl.name)
                                    } else {
                                        onAddSingle(tmpl)
                                    }
                                },
                                shape = tokens.cardShape,
                                baseColor = if (isChecked) tokens.accentColor.copy(alpha = 0.14f) else tokens.palette.surfaceContainerLow,
                                border = BorderStroke(
                                    if (isChecked) 1.4.dp else 1.dp,
                                    if (isChecked) tokens.accentColor else tokens.surfaceBorderColor
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (multiSelectMode) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(tokens.subtleCardShape)
                                                .background(if (isChecked) tokens.accentColor else Color.Transparent)
                                                .border(
                                                    1.5.dp,
                                                    if (isChecked) tokens.accentColor else tokens.palette.onSurfaceVariant,
                                                    tokens.subtleCardShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isChecked) {
                                                ThemedIcon(
                                                    icon = IronPulseIcon.CHECK,
                                                    contentDescription = null,
                                                    tint = tokens.onAccentColor,
                                                    size = 15.dp
                                                )
                                            }
                                        }
                                    }

                                    MuscleAnatomyThumbnail(
                                        anatomy = anatomy,
                                        width = 50.dp,
                                        height = 44.dp,
                                        modifier = Modifier
                                            .clickable { previewTemplate = tmpl }
                                            .testTag("library_anatomy_thumb_${tmpl.name}")
                                    )

                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = tmpl.name,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = tokens.palette.onSurface,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (isAlreadyInDay) {
                                                SmallMetaBadge(
                                                    text = lang.t("Terpasang", "Added"),
                                                    color = tokens.successColor,
                                                    fill = tokens.successColor.copy(alpha = 0.14f)
                                                )
                                            }
                                        }
                                        Text(
                                            text = buildString {
                                                append(tmpl.muscleGroup.label(lang))
                                                append(" · ")
                                                append(tmpl.equipment)
                                                append(" · ")
                                                append("${tmpl.targetSets}×${tmpl.targetReps}")
                                                if (tmpl.usesWeight && tmpl.targetWeightKg > 0.0) {
                                                    append(" · ${GymModelHelpers.formatWeight(tmpl.targetWeightKg)}kg")
                                                }
                                            },
                                            fontSize = 11.5.sp,
                                            color = tokens.palette.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    IconButton(
                                        onClick = { previewTemplate = tmpl },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .tactilePress(disabledByPerf = noAnim)
                                            .testTag("library_detail_btn_${tmpl.name}")
                                    ) {
                                        ThemedIcon(
                                            icon = IronPulseIcon.INFO,
                                            contentDescription = lang.t("Lihat otot dilatih", "View target muscles"),
                                            tint = tokens.accentTextColor,
                                            size = 18.dp
                                        )
                                    }

                                    if (!multiSelectMode) {
                                        IconButton(
                                            onClick = { onAddSingle(tmpl) },
                                            enabled = remainingSlots > 0,
                                            modifier = Modifier
                                                .size(40.dp)
                                                .tactilePress(enabled = remainingSlots > 0, disabledByPerf = noAnim)
                                        ) {
                                            ThemedIcon(
                                                icon = IronPulseIcon.ADD,
                                                contentDescription = lang.t("Tambah", "Add"),
                                                tint = if (remainingSlots > 0) tokens.accentColor else tokens.palette.onSurfaceVariant,
                                                size = 20.dp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (!multiSelectMode) {
                        item(key = "library_nav_spacer") {
                            Spacer(modifier = Modifier.navigationBarsPadding())
                        }
                    }
                }
            }

            // Sticky Full-Width Bottom Confirm Bar
            if (multiSelectMode) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .ironGlassBar(tokens, topHairlineColor = tokens.surfaceBorderColor)
                        .navigationBarsPadding(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        IronPulseButton(
                            onClick = {
                                val chosen = GymPresets.EXERCISE_LIBRARY.filter { selectedNames.contains(it.name) }
                                onAddBatch(chosen)
                            },
                            enabled = selectedNames.isNotEmpty() && remainingSlots > 0,
                            shape = tokens.buttonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tokens.accentColor,
                                contentColor = tokens.onAccentColor
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("exercise_library_confirm_button")
                        ) {
                            ThemedIcon(IronPulseIcon.ADD, contentDescription = null, size = 18.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = lang.t(
                                    "Tambahkan Terpilih (${selectedNames.size})",
                                    "Add Selected (${selectedNames.size})"
                                ),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    val preview = previewTemplate
    if (preview != null) {
        val isPreviewChecked = selectedNames.contains(preview.name)
        ExerciseAnatomyDetailDialog(
            name = preview.name,
            muscleGroup = preview.muscleGroup,
            equipment = preview.equipment,
            targetSets = preview.targetSets,
            targetReps = preview.targetReps,
            targetWeightKg = preview.targetWeightKg,
            restSeconds = preview.restSeconds,
            notes = preview.notes,
            trackingMode = preview.trackingMode,
            usesWeight = preview.usesWeight,
            timerDirection = preview.timerDirection,
            targetDurationSeconds = preview.targetDurationSeconds,
            lang = lang,
            primaryActionLabel = when {
                multiSelectMode && isPreviewChecked -> lang.t("Batalkan Pilihan", "Deselect")
                multiSelectMode && remainingSlots > selectedNames.size -> lang.t("Pilih Gerakan", "Select Movement")
                !multiSelectMode && remainingSlots > 0 -> lang.t("Tambah ke Hari", "Add to Day")
                else -> null
            },
            onPrimaryAction = {
                if (multiSelectMode) {
                    if (isPreviewChecked) {
                        selectedNames.remove(preview.name)
                    } else if (selectedNames.size < remainingSlots) {
                        selectedNames.add(preview.name)
                    }
                } else if (remainingSlots > 0) {
                    onAddSingle(preview)
                }
                previewTemplate = null
            },
            secondaryActionLabel = lang.t("Tutup", "Close"),
            onSecondaryAction = { previewTemplate = null },
            onDismiss = { previewTemplate = null }
        )
    }
}

private enum class LibraryFilterTab {
    MUSCLE,
    EQUIPMENT
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations
    val pillBg by animateColorAsState(
        targetValue = if (selected) tokens.accentColor else tokens.wellBg,
        animationSpec = tween(if (noAnim) 0 else 180),
        label = "filterPillBg"
    )
    val pillFg by animateColorAsState(
        targetValue = if (selected) tokens.onAccentColor else tokens.palette.onSurfaceVariant,
        animationSpec = tween(if (noAnim) 0 else 180),
        label = "filterPillFg"
    )
    val pillBorder by animateColorAsState(
        targetValue = if (selected) tokens.accentColor.copy(alpha = 0.65f) else tokens.subtleBorderColor,
        animationSpec = tween(if (noAnim) 0 else 180),
        label = "filterPillBorder"
    )
    IronPulseTonalSurface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        baseColor = pillBg,
        isAccent = selected,
        pressedScale = 0.95f,
        border = BorderStroke(if (selected) 1.1.dp else 0.85.dp, pillBorder)
    ) {
        Text(
            text = label,
            fontFamily = tokens.fontPack.bodyFont,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = pillFg,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExerciseFormModal(
    lang: AppLanguage,
    initial: ExerciseItem?,
    onSave: (ExerciseItem) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var muscleGroup by remember(initial) { mutableStateOf(initial?.muscleGroup ?: MuscleGroup.DADA) }
    var trackingMode by remember(initial) { mutableStateOf(initial?.trackingMode ?: ExerciseTrackingMode.REPS) }
    var usesWeight by remember(initial) { mutableStateOf(initial?.usesWeight ?: true) }
    var equipment by remember(initial) { mutableStateOf(initial?.equipment ?: "Barbel / Dumbbell") }
    var setsText by remember(initial) { mutableStateOf((initial?.targetSets ?: 3).toString()) }
    var repsText by remember(initial) { mutableStateOf(initial?.targetReps ?: "10-12") }
    var durationMinText by remember(initial) {
        val secs = initial?.targetDurationSeconds ?: 60
        mutableStateOf((secs / 60).toString())
    }
    var durationSecText by remember(initial) {
        val secs = initial?.targetDurationSeconds ?: 60
        mutableStateOf((secs % 60).toString())
    }
    var timerDirection by remember(initial) { mutableStateOf(initial?.timerDirection ?: TimerDirection.COUNTDOWN) }
    var weightText by remember(initial) {
        mutableStateOf(GymModelHelpers.formatWeight(initial?.targetWeightKg ?: 20.0))
    }
    var restText by remember(initial) { mutableStateOf((initial?.restSeconds ?: 90).toString()) }
    var notes by remember(initial) { mutableStateOf(initial?.notes ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .fillMaxWidth()
                .heightIn(max = 720.dp)
                .fluidModalEntrance(disabledByPerf = tokens.performance.noAnimations)
                .ironGlassSurface(tokens)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (initial == null) {
                        lang.t("Buat Gerakan Kustom", "Create Custom Movement")
                    } else {
                        lang.t("Ubah Gerakan", "Edit Movement")
                    },
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.palette.onSurface
                )
                IconButton(onClick = onDismiss) {
                    ThemedIcon(IronPulseIcon.CLOSE, contentDescription = "Close", tint = tokens.palette.onSurfaceVariant, size = 18.dp)
                }
            }

            // Tracking Mode Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple(ExerciseTrackingMode.REPS, lang.t("Repetisi & Set", "Reps & Sets"), IronPulseIcon.EXERCISES),
                    Triple(ExerciseTrackingMode.TIMER, lang.t("Timer / Durasi", "Timer / Duration"), IronPulseIcon.TIMER)
                ).forEach { (mode, label, icon) ->
                    val active = trackingMode == mode
                    IronPulseTonalSurface(
                        onClick = {
                            trackingMode = mode
                            if (mode == ExerciseTrackingMode.TIMER && initial == null) {
                                usesWeight = false
                                equipment = lang.t("Tanpa Alat", "Bodyweight")
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        baseColor = if (active) tokens.accentColor.copy(alpha = 0.16f) else tokens.palette.surfaceContainerLow,
                        isAccent = active,
                        border = BorderStroke(1.dp, if (active) tokens.accentColor else tokens.surfaceBorderColor),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            ThemedIcon(
                                icon = icon,
                                contentDescription = null,
                                tint = if (active) tokens.accentTextColor else tokens.palette.onSurfaceVariant,
                                size = 16.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) tokens.accentTextColor else tokens.palette.onSurface
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it.take(60)
                    errorMsg = null
                },
                label = { Text(lang.t("Nama Gerakan", "Movement Name")) },
                placeholder = { Text(lang.t("Contoh: Incline Bench Press", "e.g. Incline Bench Press")) },
                singleLine = true,
                shape = tokens.inputShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = tokens.accentColor,
                    unfocusedBorderColor = tokens.surfaceBorderColor,
                    focusedTextColor = tokens.palette.onSurface,
                    unfocusedTextColor = tokens.palette.onSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = lang.t("Kelompok Otot", "Muscle Group"),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MuscleGroup.entries.forEach { mg ->
                    FilterPill(
                        label = mg.label(lang),
                        selected = muscleGroup == mg,
                        onClick = { muscleGroup = mg }
                    )
                }
            }

            // Bodyweight Switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .ironGlassSurface(tokens, subtle = true)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lang.t("Tanpa Beban (Bodyweight)", "Bodyweight (No Load)"),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = tokens.palette.onSurface
                    )
                    Text(
                        text = lang.t("Sembunyikan input kilogram saat mencatat set.", "Hide kg load input during set logging."),
                        fontSize = 11.5.sp,
                        color = tokens.palette.onSurfaceVariant
                    )
                }
                Switch(
                    checked = !usesWeight,
                    onCheckedChange = { bodyweight ->
                        usesWeight = !bodyweight
                        if (bodyweight && (equipment.isBlank() || equipment.contains("Barbel"))) {
                            equipment = lang.t("Tanpa Alat", "Bodyweight")
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = tokens.onAccentColor,
                        checkedTrackColor = tokens.accentColor
                    )
                )
            }

            OutlinedTextField(
                value = equipment,
                onValueChange = { equipment = it.take(40) },
                label = { Text(lang.t("Alat / Equipment", "Equipment")) },
                singleLine = true,
                shape = tokens.inputShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = tokens.accentColor,
                    unfocusedBorderColor = tokens.surfaceBorderColor,
                    focusedTextColor = tokens.palette.onSurface,
                    unfocusedTextColor = tokens.palette.onSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = setsText,
                    onValueChange = { setsText = it.filter { ch -> ch.isDigit() }.take(2) },
                    label = { Text(lang.t("Target Set", "Target Sets")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = tokens.inputShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tokens.accentColor,
                        unfocusedBorderColor = tokens.surfaceBorderColor,
                        focusedTextColor = tokens.palette.onSurface,
                        unfocusedTextColor = tokens.palette.onSurface
                    ),
                    modifier = Modifier.weight(1f)
                )

                if (trackingMode == ExerciseTrackingMode.REPS) {
                    OutlinedTextField(
                        value = repsText,
                        onValueChange = { repsText = it.take(20) },
                        label = { Text(lang.t("Target Repetisi", "Target Reps")) },
                        singleLine = true,
                        shape = tokens.inputShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = tokens.accentColor,
                            unfocusedBorderColor = tokens.surfaceBorderColor,
                            focusedTextColor = tokens.palette.onSurface,
                            unfocusedTextColor = tokens.palette.onSurface
                        ),
                        modifier = Modifier.weight(1.3f)
                    )
                } else {
                    OutlinedTextField(
                        value = durationMinText,
                        onValueChange = { durationMinText = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text(lang.t("Menit", "Min")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = tokens.inputShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = tokens.accentColor,
                            unfocusedBorderColor = tokens.surfaceBorderColor,
                            focusedTextColor = tokens.palette.onSurface,
                            unfocusedTextColor = tokens.palette.onSurface
                        ),
                        modifier = Modifier.weight(0.75f)
                    )
                    OutlinedTextField(
                        value = durationSecText,
                        onValueChange = { durationSecText = it.filter { ch -> ch.isDigit() }.take(2) },
                        label = { Text(lang.t("Detik", "Sec")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = tokens.inputShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = tokens.accentColor,
                            unfocusedBorderColor = tokens.surfaceBorderColor,
                            focusedTextColor = tokens.palette.onSurface,
                            unfocusedTextColor = tokens.palette.onSurface
                        ),
                        modifier = Modifier.weight(0.75f)
                    )
                }
            }

            if (trackingMode == ExerciseTrackingMode.TIMER) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterPill(
                        label = lang.t("Hitung Mundur (Countdown)", "Countdown"),
                        selected = timerDirection == TimerDirection.COUNTDOWN,
                        onClick = { timerDirection = TimerDirection.COUNTDOWN }
                    )
                    FilterPill(
                        label = lang.t("Stopwatch (Count-up)", "Count-up"),
                        selected = timerDirection == TimerDirection.COUNTUP,
                        onClick = { timerDirection = TimerDirection.COUNTUP }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (usesWeight) {
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it.take(6) },
                        label = { Text(lang.t("Beban Awal (kg)", "Start Load (kg)")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = tokens.inputShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = tokens.accentColor,
                            unfocusedBorderColor = tokens.surfaceBorderColor,
                            focusedTextColor = tokens.palette.onSurface,
                            unfocusedTextColor = tokens.palette.onSurface
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = restText,
                    onValueChange = { restText = it.filter { ch -> ch.isDigit() }.take(3) },
                    label = { Text(lang.t("Istirahat (detik)", "Rest (sec)")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = tokens.inputShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tokens.accentColor,
                        unfocusedBorderColor = tokens.surfaceBorderColor,
                        focusedTextColor = tokens.palette.onSurface,
                        unfocusedTextColor = tokens.palette.onSurface
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it.take(200) },
                label = { Text(lang.t("Catatan Teknik / Form", "Technique / Form Notes")) },
                minLines = 2,
                maxLines = 3,
                shape = tokens.inputShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = tokens.accentColor,
                    unfocusedBorderColor = tokens.surfaceBorderColor,
                    focusedTextColor = tokens.palette.onSurface,
                    unfocusedTextColor = tokens.palette.onSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (errorMsg != null) {
                Text(text = errorMsg ?: "", fontSize = 12.sp, color = tokens.dangerColor)
            }

            HorizontalDivider(color = tokens.dividerColor)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).height(46.dp)
                ) {
                    Text(lang.t("Batal", "Cancel"), color = tokens.palette.onSurfaceVariant)
                }
                IronPulseButton(
                    onClick = {
                        val cleanedName = name.trim()
                        if (cleanedName.isEmpty()) {
                            errorMsg = lang.t("Nama gerakan tidak boleh kosong.", "Movement name is required.")
                            return@IronPulseButton
                        }
                        val sets = (setsText.toIntOrNull() ?: 3).coerceIn(1, 12)
                        val rest = (restText.toIntOrNull() ?: 90).coerceIn(15, 600)
                        val weight = if (usesWeight) {
                            (weightText.replace(",", ".").toDoubleOrNull() ?: 0.0).coerceIn(0.0, 999.0)
                        } else {
                            0.0
                        }
                        val mins = (durationMinText.toIntOrNull() ?: 0).coerceIn(0, 180)
                        val secs = (durationSecText.toIntOrNull() ?: 0).coerceIn(0, 59)
                        val totalDuration = (mins * 60 + secs).coerceIn(5, 10800)
                        val resolvedTargetReps = if (trackingMode == ExerciseTrackingMode.TIMER) {
                            GymModelHelpers.formatCompactDuration(totalDuration, lang)
                        } else {
                            repsText.trim().ifEmpty { "10" }
                        }

                        onSave(
                            ExerciseItem(
                                id = initial?.id ?: "custom_${System.currentTimeMillis()}",
                                name = cleanedName,
                                muscleGroup = muscleGroup,
                                equipment = equipment.trim().ifEmpty {
                                    if (usesWeight) "Bebas" else lang.t("Tanpa Alat", "Bodyweight")
                                },
                                targetSets = sets,
                                targetReps = resolvedTargetReps,
                                targetWeightKg = weight,
                                restSeconds = rest,
                                notes = notes.trim(),
                                trackingMode = trackingMode,
                                usesWeight = usesWeight,
                                timerDirection = timerDirection,
                                targetDurationSeconds = totalDuration
                            )
                        )
                    },
                    shape = tokens.buttonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.accentColor,
                        contentColor = tokens.onAccentColor
                    ),
                    modifier = Modifier.weight(1.4f).height(46.dp)
                ) {
                    ThemedIcon(IronPulseIcon.CHECK, contentDescription = null, size = 18.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(lang.t("Simpan Gerakan", "Save Movement"), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
