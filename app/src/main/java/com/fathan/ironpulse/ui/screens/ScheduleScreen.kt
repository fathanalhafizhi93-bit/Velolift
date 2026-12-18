package com.fathan.ironpulse.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.data.ProgramTemplatePresets
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.ClockFormat
import com.fathan.ironpulse.model.CustomRingtone
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.DaySchedule
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.SavedCustomSchedule
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.IronPulseMotion
import com.fathan.ironpulse.ui.components.SaveCustomScheduleDialog
import com.fathan.ironpulse.ui.components.SchedulePreviewTarget
import com.fathan.ironpulse.ui.components.ScheduleProgramPreviewSheet
import com.fathan.ironpulse.ui.components.ScheduleTopProgramStrip
import com.fathan.ironpulse.ui.components.ThemedIcon
import com.fathan.ironpulse.ui.components.ThemedIronDialog
import com.fathan.ironpulse.ui.components.TutorialSpotlightTarget
import com.fathan.ironpulse.ui.components.staggeredCardEntrance
import com.fathan.ironpulse.ui.components.tactilePress
import com.fathan.ironpulse.ui.components.tutorialSpotlightTarget
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseOutlinedButton
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.LocalTabActive
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.viewmodel.GymViewModel
import com.fathan.ironpulse.ui.viewmodel.IronPulseUiState
import kotlinx.coroutines.launch
import java.util.Locale

private data class FocusPresetOption(
    val id: String,
    val shortId: String,
    val shortEn: String,
    val fullId: String,
    val fullEn: String
)

private val FOCUS_PRESETS = listOf(
    FocusPresetOption("push", "Push", "Push", "Push — Dada & Bahu", "Push — Chest & Shoulders"),
    FocusPresetOption("pull", "Pull", "Pull", "Pull — Punggung & Biceps", "Pull — Back & Biceps"),
    FocusPresetOption("legs", "Legs", "Legs", "Legs — Kaki & Glutes", "Legs — Quads & Glutes"),
    FocusPresetOption("upper", "Upper", "Upper", "Upper Body", "Upper Body"),
    FocusPresetOption("lower", "Lower", "Lower", "Lower Body", "Lower Body"),
    FocusPresetOption("full", "Full Body", "Full Body", "Full Body", "Full Body"),
    FocusPresetOption("cardio", "Kardio", "Cardio", "Kardio & Core", "Cardio & Core")
)

private val TIME_PRESETS = listOf("05:30", "06:00", "07:00", "16:30", "17:30", "19:00")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    state: IronPulseUiState,
    viewModel: GymViewModel,
    contentPadding: PaddingValues,
    onOpenExercisesForDay: (DayKey) -> Unit,
    listState: LazyListState = rememberLazyListState()
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val tabActive = LocalTabActive.current
    val scope = rememberCoroutineScope()

    var selectedDayRaw by rememberSaveable { mutableStateOf(state.todayDayKey.key) }
    val selectedDay = remember(selectedDayRaw) { DayKey.fromKey(selectedDayRaw) }
    val daySelectorRowState = rememberLazyListState()

    LaunchedEffect(selectedDay, noAnim) {
        val targetIdx = DayKey.entries.indexOf(selectedDay).coerceAtLeast(0)
        if (noAnim) {
            daySelectorRowState.scrollToItem(targetIdx)
        } else {
            daySelectorRowState.animateScrollToItem(targetIdx)
        }
    }

    val activeGymDaysCount = remember(state.schedules) {
        DayKey.entries.count { state.schedules[it]?.isGymDay == true }
    }
    val activeAlarmsCount = remember(state.schedules) {
        DayKey.entries.count { state.schedules[it]?.let { s -> s.isGymDay && s.alarmEnabled } == true }
    }

    var timePickerDay by remember { mutableStateOf<DayKey?>(null) }
    var editingFocusDay by remember { mutableStateOf<DayKey?>(null) }
    var showSaveScheduleDialog by remember { mutableStateOf(false) }
    var renamingCustomSchedule by remember { mutableStateOf<SavedCustomSchedule?>(null) }
    var previewTarget by remember { mutableStateOf<SchedulePreviewTarget?>(null) }
    var copyDialogDirection by remember { mutableStateOf<ScheduleCopyDirection?>(null) }

    val selectedSchedule = state.schedules[selectedDay]
        ?: GymPresetsFallbackSchedule(selectedDay, state.userUid.orEmpty())

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWideSchedule = maxWidth >= 760.dp
        val contentMaxWidth = if (isWideSchedule) 1040.dp else 640.dp

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                start = if (isWideSchedule) 24.dp else 16.dp,
                end = if (isWideSchedule) 24.dp else 16.dp,
                top = contentPadding.calculateTopPadding() + 16.dp,
                bottom = contentPadding.calculateBottomPadding() + 92.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .widthIn(max = contentMaxWidth)
                .fillMaxSize()
                .testTag("schedule_list")
        ) {
            // 1. Saved Custom Schedules & Official Program Switcher
            item(key = "schedule_program_strip", contentType = "program_strip") {
                ScheduleTopProgramStrip(
                    savedSchedules = state.savedCustomSchedules,
                    officialTemplates = ProgramTemplatePresets.OFFICIAL_TEMPLATES,
                    activeProfileId = state.activeScheduleProfileId,
                    applyingSchedule = state.applyingScheduleProfile,
                    onOpenSaveDialog = { showSaveScheduleDialog = true },
                    onSelectSaved = { saved -> previewTarget = SchedulePreviewTarget.Saved(saved) },
                    onSelectOfficial = { template -> previewTarget = SchedulePreviewTarget.Official(template) },
                    modifier = Modifier
                        .staggeredCardEntrance(0, active = tabActive, disabledByPerf = noAnim)
                        .tutorialSpotlightTarget(TutorialSpotlightTarget.SCHEDULE_PROGRAM_STRIP)
                )
            }

            // 2. Weekly Header + Top 7-Day Selector Strip
            item(key = "schedule_day_selector", contentType = "day_selector") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredCardEntrance(1, active = tabActive, disabledByPerf = noAnim),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = lang.t("Atur Jadwal Harian", "Daily Schedule"),
                                fontFamily = tokens.fontPack.displayFont,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = tokens.palette.onSurface
                            )
                            val summaryLine = buildString {
                                append("$activeGymDaysCount/7 ${lang.t("Hari Gym", "Gym Days")}")
                                append(" · ")
                                append("$activeAlarmsCount ${lang.t("Alarm", "Alarms")}")
                                if (!state.activeScheduleProfileName.isNullOrBlank()) {
                                    append(" · ")
                                    append(state.activeScheduleProfileName)
                                }
                            }
                            Text(
                                text = summaryLine,
                                fontFamily = tokens.fontPack.bodyFont,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = tokens.mutedTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    LazyRow(
                        state = daySelectorRowState,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("schedule_day_selector_strip")
                    ) {
                        itemsIndexed(DayKey.entries, key = { _, d -> d.key }) { _, day ->
                            val sched = state.schedules[day]
                            val isSelected = day == selectedDay
                            val isToday = day == state.todayDayKey
                            val isGym = sched?.isGymDay == true
                            DaySelectorPill(
                                day = day,
                                isSelected = isSelected,
                                isToday = isToday,
                                isGymDay = isGym,
                                exerciseCount = sched?.exercises?.size ?: 0,
                                lang = lang,
                                noAnim = noAnim,
                                onClick = {
                                    if (editingFocusDay != null && editingFocusDay != day) {
                                        editingFocusDay = null
                                    }
                                    selectedDayRaw = day.key
                                }
                            )
                        }
                    }
                }
            }

            if (isWideSchedule) {
                item(key = "schedule_wide_master_detail", contentType = "wide_master_detail") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        AnimatedContent(
                            targetState = selectedDay,
                            transitionSpec = {
                                if (noAnim) {
                                    EnterTransition.None togetherWith ExitTransition.None
                                } else {
                                    val forward = targetState.ordinal >= initialState.ordinal
                                    (slideInHorizontally(tween(210)) { if (forward) it / 8 else -it / 8 } +
                                        fadeIn(tween(180))) togetherWith
                                        (slideOutHorizontally(tween(160)) { if (forward) -it / 10 else it / 10 } +
                                            fadeOut(tween(130)))
                                }
                            },
                            modifier = Modifier
                                .weight(1.25f)
                                .testTag("schedule_focused_editor")
                                .staggeredCardEntrance(2, active = tabActive, disabledByPerf = noAnim),
                            label = "focusedDayEditorTransitionWide"
                        ) { activeDay ->
                            val sched = state.schedules[activeDay] ?: selectedSchedule
                            FocusedDayScheduleEditor(
                                day = activeDay,
                                sched = sched,
                                isToday = activeDay == state.todayDayKey,
                                isEditingFocus = editingFocusDay == activeDay,
                                defaultRingtoneId = state.profile?.defaultRingtoneId ?: "builtin_athletic_bell",
                                customRingtones = state.customRingtones,
                                onStartEditingFocus = { editingFocusDay = activeDay },
                                onStopEditingFocus = { if (editingFocusDay == activeDay) editingFocusDay = null },
                                onToggleGymDay = {
                                    val nextGym = !sched.isGymDay
                                    if (!nextGym && editingFocusDay == activeDay) editingFocusDay = null
                                    viewModel.updateScheduleFields(
                                        dayKey = activeDay,
                                        isGymDay = nextGym,
                                        alarmEnabled = nextGym
                                    )
                                },
                                onOpenExercises = { onOpenExercisesForDay(activeDay) },
                                onSaveFocusTitle = { nextTitle ->
                                    viewModel.updateScheduleFields(dayKey = activeDay, focusTitle = nextTitle)
                                    editingFocusDay = null
                                },
                                onOpenTimePicker = { timePickerDay = activeDay },
                                onApplyQuickTime = { hhmm ->
                                    viewModel.updateScheduleFields(
                                        dayKey = activeDay,
                                        alarmTime = hhmm,
                                        alarmEnabled = true
                                    )
                                },
                                onToggleAlarmEnabled = {
                                    viewModel.updateScheduleFields(dayKey = activeDay, alarmEnabled = !sched.alarmEnabled)
                                },
                                onSelectRingtone = { nextId ->
                                    viewModel.updateScheduleFields(dayKey = activeDay, ringtoneId = nextId)
                                },
                                onOpenCopyFrom = { copyDialogDirection = ScheduleCopyDirection.FROM_OTHER_DAY },
                                onOpenCopyTo = { copyDialogDirection = ScheduleCopyDirection.TO_OTHER_DAYS }
                            )
                        }

                        WeeklyScheduleOverviewCard(
                            schedules = state.schedules,
                            selectedDay = selectedDay,
                            todayDayKey = state.todayDayKey,
                            onSelectDay = { targetDay ->
                                editingFocusDay = null
                                selectedDayRaw = targetDay.key
                            },
                            modifier = Modifier
                                .weight(0.85f)
                                .staggeredCardEntrance(3, active = tabActive, disabledByPerf = noAnim)
                        )
                    }
                }
            } else {
                // 3. Focused Single-Day Editor Panel
                item(key = "schedule_focused_editor", contentType = "focused_editor") {
                    AnimatedContent(
                        targetState = selectedDay,
                        transitionSpec = {
                            if (noAnim) {
                                EnterTransition.None togetherWith ExitTransition.None
                            } else {
                                val forward = targetState.ordinal >= initialState.ordinal
                                (slideInHorizontally(tween(210)) { if (forward) it / 8 else -it / 8 } +
                                    fadeIn(tween(180))) togetherWith
                                    (slideOutHorizontally(tween(160)) { if (forward) -it / 10 else it / 10 } +
                                        fadeOut(tween(130)))
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("schedule_focused_editor")
                            .staggeredCardEntrance(2, active = tabActive, disabledByPerf = noAnim),
                        label = "focusedDayEditorTransition"
                    ) { activeDay ->
                        val sched = state.schedules[activeDay] ?: selectedSchedule
                        FocusedDayScheduleEditor(
                            day = activeDay,
                            sched = sched,
                            isToday = activeDay == state.todayDayKey,
                            isEditingFocus = editingFocusDay == activeDay,
                            defaultRingtoneId = state.profile?.defaultRingtoneId ?: "builtin_athletic_bell",
                            customRingtones = state.customRingtones,
                            onStartEditingFocus = { editingFocusDay = activeDay },
                            onStopEditingFocus = { if (editingFocusDay == activeDay) editingFocusDay = null },
                            onToggleGymDay = {
                                val nextGym = !sched.isGymDay
                                if (!nextGym && editingFocusDay == activeDay) editingFocusDay = null
                                viewModel.updateScheduleFields(
                                    dayKey = activeDay,
                                    isGymDay = nextGym,
                                    alarmEnabled = nextGym
                                )
                            },
                            onOpenExercises = { onOpenExercisesForDay(activeDay) },
                            onSaveFocusTitle = { nextTitle ->
                                viewModel.updateScheduleFields(dayKey = activeDay, focusTitle = nextTitle)
                                editingFocusDay = null
                            },
                            onOpenTimePicker = { timePickerDay = activeDay },
                            onApplyQuickTime = { hhmm ->
                                viewModel.updateScheduleFields(
                                    dayKey = activeDay,
                                    alarmTime = hhmm,
                                    alarmEnabled = true
                                )
                            },
                            onToggleAlarmEnabled = {
                                viewModel.updateScheduleFields(dayKey = activeDay, alarmEnabled = !sched.alarmEnabled)
                            },
                            onSelectRingtone = { nextId ->
                                viewModel.updateScheduleFields(dayKey = activeDay, ringtoneId = nextId)
                            },
                            onOpenCopyFrom = { copyDialogDirection = ScheduleCopyDirection.FROM_OTHER_DAY },
                            onOpenCopyTo = { copyDialogDirection = ScheduleCopyDirection.TO_OTHER_DAYS }
                        )
                    }
                }

                // 4. Compact 7-Day Weekly Overview Card (tap any day to jump to editor)
                item(key = "schedule_weekly_overview", contentType = "weekly_overview") {
                    WeeklyScheduleOverviewCard(
                        schedules = state.schedules,
                        selectedDay = selectedDay,
                        todayDayKey = state.todayDayKey,
                        onSelectDay = { targetDay ->
                            editingFocusDay = null
                            selectedDayRaw = targetDay.key
                            scope.launch {
                                if (noAnim) {
                                    listState.scrollToItem(1)
                                } else {
                                    listState.animateScrollToItem(1)
                                }
                            }
                        },
                        modifier = Modifier.staggeredCardEntrance(3, active = tabActive, disabledByPerf = noAnim)
                    )
                }
            }
        }
    }

    // Dialog: TimePicker
    val editingDay = timePickerDay
    val editingSchedule = editingDay?.let { state.schedules[it] }
    if (editingDay != null && editingSchedule != null) {
        val parts = editingSchedule.alarmTime.split(":")
        val initHour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 6
        val initMinute = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 30
        val pickerState = rememberTimePickerState(
            initialHour = initHour,
            initialMinute = initMinute,
            is24Hour = tokens.clockFormat == ClockFormat.H24
        )

        ThemedIronDialog(
            onDismissRequest = { timePickerDay = null },
            maxWidth = 440.dp,
            scrollable = true,
            modifier = Modifier.testTag("schedule_time_picker_dialog"),
            title = {
                Text(
                    text = "${lang.t("Jam Alarm", "Alarm Time")} — ${editingDay.label(lang)}",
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
                        onClick = { timePickerDay = null },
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
                            val hhmm = String.format(Locale.US, "%02d:%02d", pickerState.hour, pickerState.minute)
                            viewModel.updateScheduleFields(dayKey = editingDay, alarmTime = hhmm)
                            timePickerDay = null
                        },
                        shape = tokens.buttonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.accentColor,
                            contentColor = tokens.onAccentColor
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(lang.t("Simpan", "Save"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TimePicker(
                    state = pickerState,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = tokens.wellBg,
                        clockDialSelectedContentColor = tokens.onAccentColor,
                        clockDialUnselectedContentColor = tokens.palette.onSurface,
                        selectorColor = tokens.accentColor,
                        containerColor = Color.Transparent,
                        periodSelectorBorderColor = tokens.surfaceBorderColor,
                        periodSelectorSelectedContainerColor = tokens.accentColor,
                        periodSelectorUnselectedContainerColor = tokens.controlBg,
                        periodSelectorSelectedContentColor = tokens.onAccentColor,
                        periodSelectorUnselectedContentColor = tokens.palette.onSurface,
                        timeSelectorSelectedContainerColor = tokens.accentColor.copy(alpha = 0.22f),
                        timeSelectorUnselectedContainerColor = tokens.wellBg,
                        timeSelectorSelectedContentColor = tokens.accentTextColor,
                        timeSelectorUnselectedContentColor = tokens.palette.onSurface
                    )
                )
            }
        }
    }

    val activeCopyDirection = copyDialogDirection
    if (activeCopyDirection != null) {
        ScheduleCopyDialog(
            activeDay = selectedDay,
            initialDirection = activeCopyDirection,
            schedules = state.schedules,
            onDismiss = { copyDialogDirection = null },
            onConfirmCopy = { source, targets, copyFocus, copyAlarm, copyExercises ->
                viewModel.copyDaySchedule(
                    sourceDay = source,
                    targetDays = targets,
                    copyFocusAndType = copyFocus,
                    copyAlarmSettings = copyAlarm,
                    copyExercises = copyExercises
                )
            }
        )
    }

    if (showSaveScheduleDialog) {
        SaveCustomScheduleDialog(
            initialName = "",
            isRename = false,
            onDismiss = { showSaveScheduleDialog = false },
            onConfirm = { name ->
                viewModel.saveCurrentScheduleAsCustom(name)
                showSaveScheduleDialog = false
            }
        )
    }

    val targetToRename = renamingCustomSchedule
    if (targetToRename != null) {
        SaveCustomScheduleDialog(
            initialName = targetToRename.name,
            isRename = true,
            onDismiss = { renamingCustomSchedule = null },
            onConfirm = { newName ->
                viewModel.renameCustomSchedule(targetToRename.id, newName)
                renamingCustomSchedule = null
            }
        )
    }

    val activePreview = previewTarget
    if (activePreview != null) {
        val targetId = when (activePreview) {
            is SchedulePreviewTarget.Official -> activePreview.template.id
            is SchedulePreviewTarget.Saved -> activePreview.profile.id
        }
        ScheduleProgramPreviewSheet(
            target = activePreview,
            isCurrentlyActive = state.activeScheduleProfileId == targetId,
            applying = state.applyingScheduleProfile,
            onDismiss = { previewTarget = null },
            onApply = { preserveAlarms ->
                when (activePreview) {
                    is SchedulePreviewTarget.Official -> {
                        viewModel.applyOfficialProgramTemplate(
                            templateId = activePreview.template.id,
                            preserveAlarmsAndRingtones = preserveAlarms
                        )
                    }
                    is SchedulePreviewTarget.Saved -> {
                        viewModel.applySavedCustomSchedule(
                            profileId = activePreview.profile.id,
                            preserveAlarmsAndRingtones = preserveAlarms
                        )
                    }
                }
                previewTarget = null
            },
            onRequestRename = { saved ->
                previewTarget = null
                renamingCustomSchedule = saved
            },
            onDeleteSaved = { saved ->
                viewModel.deleteCustomSchedule(saved.id)
                previewTarget = null
            }
        )
    }
}

private fun GymPresetsFallbackSchedule(day: DayKey, userId: String): DaySchedule {
    val gym = day != DayKey.WED && day != DayKey.SUN
    return DaySchedule(
        userId = userId,
        dayKey = day,
        isGymDay = gym,
        alarmEnabled = gym,
        alarmTime = "06:30",
        focusTitle = if (gym) "Sesi Latihan" else "Rest Day"
    )
}

@Composable
private fun DaySelectorPill(
    day: DayKey,
    isSelected: Boolean,
    isToday: Boolean,
    isGymDay: Boolean,
    exerciseCount: Int,
    lang: AppLanguage,
    noAnim: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val bgColor by animateColorAsState(
        targetValue = when {
            isSelected -> tokens.accentColor
            isToday -> tokens.controlBg
            else -> tokens.wellBg
        },
        animationSpec = tween(if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
        label = "daySelectorBg_${day.key}"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isSelected -> tokens.accentColor
            isToday -> tokens.accentColor.copy(alpha = 0.55f)
            else -> tokens.subtleBorderColor
        },
        animationSpec = tween(if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
        label = "daySelectorBorder_${day.key}"
    )
    val labelColor = if (isSelected) tokens.onAccentColor else tokens.palette.onSurface
    val subColor = if (isSelected) tokens.onAccentColor.copy(alpha = 0.86f) else tokens.mutedTextColor

    IronPulseTonalSurface(
        onClick = onClick,
        shape = tokens.adaptiveShape(8.dp),
        baseColor = bgColor,
        isAccent = isSelected,
        pressedScale = 0.94f,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.testTag("schedule_day_selector_${day.key}"),
        visualModifier = Modifier.defaultMinSize(minWidth = 54.dp, minHeight = 56.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = day.shortLabel(lang),
                fontFamily = tokens.fontPack.displayFont,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = labelColor,
                maxLines = 1
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isSelected -> tokens.onAccentColor
                                isGymDay -> tokens.accentColor
                                else -> tokens.mutedTextColor.copy(alpha = 0.42f)
                            }
                        )
                )
                Text(
                    text = if (isGymDay) "$exerciseCount" else "R",
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = subColor,
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FocusedDayScheduleEditor(
    day: DayKey,
    sched: DaySchedule,
    isToday: Boolean,
    isEditingFocus: Boolean,
    defaultRingtoneId: String,
    customRingtones: List<CustomRingtone>,
    onStartEditingFocus: () -> Unit,
    onStopEditingFocus: () -> Unit,
    onToggleGymDay: () -> Unit,
    onOpenExercises: () -> Unit,
    onSaveFocusTitle: (String) -> Unit,
    onOpenTimePicker: () -> Unit,
    onApplyQuickTime: (String) -> Unit,
    onToggleAlarmEnabled: () -> Unit,
    onSelectRingtone: (String) -> Unit,
    onOpenCopyFrom: () -> Unit,
    onOpenCopyTo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    var focusDraft by remember(day, sched.focusTitle, isEditingFocus) { mutableStateOf(sched.focusTitle) }
    var ringtoneMenuOpen by remember { mutableStateOf(false) }

    val totalSetsCount = remember(sched.exercises) {
        sched.exercises.sumOf { it.targetSets.coerceAtLeast(1) }
    }
    val toneDisplayName = remember(sched.ringtoneId, defaultRingtoneId, customRingtones, lang) {
        if (sched.ringtoneId == "default" || sched.ringtoneId.isBlank()) {
            lang.t("Ikuti Ringtone Utama", "Use Default Ringtone")
        } else {
            GymModelHelpers.resolveRingtoneName(sched.ringtoneId, defaultRingtoneId, customRingtones).second
        }
    }
    val dayTitleColor by animateColorAsState(
        targetValue = if (sched.isGymDay) tokens.palette.onSurface else tokens.palette.onSurfaceVariant,
        animationSpec = tween(durationMillis = if (noAnim) 0 else 200),
        label = "focusedEditorDayTitle_${day.key}"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("schedule_day_card_${day.key}")
            .ironGlassSurface(tokens, subtle = !sched.isGymDay)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Row: Day Name + Status Subtitle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = day.label(lang),
                        fontFamily = tokens.fontPack.displayFont,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = dayTitleColor
                    )
                    if (isToday) {
                        Box(
                            modifier = Modifier
                                .clip(tokens.adaptiveShape(999.dp))
                                .background(tokens.accentColor.copy(alpha = 0.16f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = lang.t("Hari Ini", "Today"),
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = tokens.accentTextColor
                            )
                        }
                    }
                }
                Text(
                    text = if (sched.isGymDay) {
                        "${sched.exercises.size} ${lang.t("gerakan", "exercises")} · $totalSetsCount set"
                    } else {
                        lang.t("Hari Istirahat · Pemulihan otot & alarm nonaktif", "Rest Day · Muscle recovery & alarm off")
                    },
                    fontFamily = tokens.fontPack.bodyFont,
                    fontSize = 12.sp,
                    color = tokens.mutedTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Direct 1-Tap Workout / Rest Toggle + Exercises CTA Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val gymPillBg by animateColorAsState(
                targetValue = if (sched.isGymDay) tokens.accentColor else tokens.wellBg,
                animationSpec = tween(durationMillis = if (noAnim) 0 else 200, easing = FastOutSlowInEasing),
                label = "focusedGymToggleBg_${day.key}"
            )
            val gymPillText by animateColorAsState(
                targetValue = if (sched.isGymDay) tokens.onAccentColor else tokens.palette.onSurface,
                animationSpec = tween(durationMillis = if (noAnim) 0 else 200, easing = FastOutSlowInEasing),
                label = "focusedGymToggleFg_${day.key}"
            )
            IronPulseTonalSurface(
                onClick = onToggleGymDay,
                shape = tokens.adaptiveShape(12.dp),
                baseColor = gymPillBg,
                isAccent = sched.isGymDay,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (sched.isGymDay) tokens.accentColor else tokens.subtleBorderColor
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("schedule_toggle_gym_day_${day.key}"),
                visualModifier = Modifier.heightIn(min = 48.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemedIcon(
                        icon = if (sched.isGymDay) IronPulseIcon.EXERCISES else IronPulseIcon.SNOOZE,
                        contentDescription = null,
                        tint = gymPillText,
                        size = 17.dp
                    )
                    Text(
                        text = if (sched.isGymDay) lang.t("Hari Gym", "Gym Day") else "Rest Day",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = gymPillText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            AnimatedVisibility(visible = sched.isGymDay) {
                IronPulseTonalSurface(
                    onClick = onOpenExercises,
                    shape = tokens.adaptiveShape(12.dp),
                    baseColor = tokens.controlBg,
                    border = BorderStroke(1.dp, tokens.subtleBorderColor),
                    modifier = Modifier.testTag("schedule_open_exercises_${day.key}"),
                    visualModifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = lang.t("Gerakan (${sched.exercises.size})", "Exercises (${sched.exercises.size})"),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = tokens.palette.onSurface,
                            maxLines = 1
                        )
                        ThemedIcon(
                            icon = IronPulseIcon.CHEVRON_RIGHT,
                            contentDescription = null,
                            tint = tokens.accentTextColor,
                            size = 16.dp
                        )
                    }
                }
            }
        }

        // Editable Gym Day Details
        AnimatedVisibility(
            visible = sched.isGymDay,
            enter = if (noAnim) {
                EnterTransition.None
            } else {
                expandVertically(
                    animationSpec = spring<IntSize>(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow)
                ) + fadeIn(tween(200))
            },
            exit = if (noAnim) {
                ExitTransition.None
            } else {
                shrinkVertically(
                    animationSpec = spring<IntSize>(dampingRatio = 0.92f, stiffness = Spring.StiffnessMediumLow)
                ) + fadeOut(tween(140))
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                HorizontalDivider(color = tokens.subtleBorderColor)

                // Focus Title + Quick Presets
                Column(
                    modifier = Modifier.animateContentSize(
                        animationSpec = if (noAnim) tween(0) else spring(dampingRatio = 0.88f, stiffness = 400f)
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = lang.t("Fokus Latihan", "Workout Focus"),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = tokens.mutedTextColor
                    )

                    if (isEditingFocus) {
                        OutlinedTextField(
                            value = focusDraft,
                            onValueChange = { focusDraft = it.take(80) },
                            singleLine = true,
                            placeholder = {
                                Text(lang.t("Misal: Push — Dada & Bahu", "e.g. Push — Chest & Shoulders"))
                            },
                            trailingIcon = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val trimmed = focusDraft.trim()
                                    if (trimmed.isNotEmpty()) {
                                        com.fathan.ironpulse.ui.theme.IronPulseIconButton(onClick = { onSaveFocusTitle(trimmed) }) {
                                            ThemedIcon(IronPulseIcon.CHECK, contentDescription = null, tint = tokens.accentColor, size = 18.dp)
                                        }
                                    }
                                    com.fathan.ironpulse.ui.theme.IronPulseIconButton(onClick = onStopEditingFocus) {
                                        ThemedIcon(IronPulseIcon.CLOSE, contentDescription = null, tint = tokens.mutedTextColor, size = 18.dp)
                                    }
                                }
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = {
                                val trimmed = focusDraft.trim()
                                if (trimmed.isNotEmpty() && trimmed != sched.focusTitle) {
                                    onSaveFocusTitle(trimmed)
                                } else {
                                    onStopEditingFocus()
                                }
                            }),
                            shape = tokens.inputShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = tokens.accentColor,
                                unfocusedBorderColor = tokens.subtleBorderColor,
                                focusedTextColor = tokens.palette.onSurface,
                                unfocusedTextColor = tokens.palette.onSurface,
                                focusedContainerColor = tokens.wellBg,
                                unfocusedContainerColor = tokens.wellBg
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        IronPulseTonalSurface(
                            onClick = onStartEditingFocus,
                            shape = tokens.inputShape,
                            baseColor = tokens.wellBg.copy(alpha = if (tokens.isLightTheme) 0.72f else 0.78f),
                            pressedScale = 0.985f,
                            border = BorderStroke(0.8.dp, tokens.subtleBorderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("schedule_focus_edit_${day.key}"),
                            visualModifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = sched.focusTitle.ifBlank {
                                        lang.t("Ketuk untuk atur fokus latihan...", "Tap to set workout focus...")
                                    },
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (sched.focusTitle.isBlank()) tokens.mutedTextColor else tokens.palette.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                ThemedIcon(
                                    icon = IronPulseIcon.EDIT,
                                    contentDescription = null,
                                    tint = tokens.accentTextColor,
                                    size = 16.dp
                                )
                            }
                        }
                    }

                    // Ready-to-use Focus Presets
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        FOCUS_PRESETS.forEach { preset ->
                            val targetTitle = lang.t(preset.fullId, preset.fullEn)
                            val active = sched.focusTitle.equals(targetTitle, ignoreCase = true)
                            IronPulseTonalSurface(
                                onClick = { onSaveFocusTitle(targetTitle) },
                                shape = tokens.adaptiveShape(6.dp),
                                baseColor = if (active) tokens.accentColor.copy(alpha = 0.16f) else tokens.controlBg,
                                isAccent = false,
                                border = BorderStroke(
                                    1.dp,
                                    if (active) tokens.accentColor else tokens.subtleBorderColor
                                ),
                                modifier = Modifier.testTag("schedule_focus_preset_${preset.id}"),
                                visualModifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = lang.t(preset.shortId, preset.shortEn),
                                        fontSize = 11.5.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) tokens.accentTextColor else tokens.palette.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // Alarm Time + Bell + Ringtone + Quick Time Presets
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = lang.t("Jam Alarm", "Alarm Time"),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = tokens.mutedTextColor
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IronPulseTonalSurface(
                                    onClick = onOpenTimePicker,
                                    shape = tokens.inputShape,
                                    baseColor = tokens.wellBg.copy(alpha = if (tokens.isLightTheme) 0.72f else 0.78f),
                                    border = BorderStroke(0.8.dp, tokens.subtleBorderColor),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("schedule_alarm_time_${day.key}"),
                                    visualModifier = Modifier.height(48.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        ThemedIcon(
                                            icon = IronPulseIcon.TIMER,
                                            contentDescription = null,
                                            tint = tokens.accentTextColor,
                                            size = 16.dp
                                        )
                                        Text(
                                            text = GymModelHelpers.formatAlarmTime(sched.alarmTime, tokens.clockFormat, lang),
                                            fontFamily = tokens.fontPack.monoFont,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = tokens.palette.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                IronPulseTonalSurface(
                                    onClick = onToggleAlarmEnabled,
                                    shape = tokens.inputShape,
                                    baseColor = if (sched.alarmEnabled) tokens.accentColor.copy(alpha = 0.16f) else tokens.controlBg,
                                    isAccent = false,
                                    border = if (sched.alarmEnabled) {
                                        BorderStroke(1.dp, tokens.accentColor.copy(alpha = 0.50f))
                                    } else {
                                        BorderStroke(0.8.dp, tokens.subtleBorderColor)
                                    },
                                    modifier = Modifier.testTag("schedule_alarm_toggle_${day.key}"),
                                    visualModifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        ThemedIcon(
                                            icon = if (sched.alarmEnabled) {
                                                IronPulseIcon.NOTIFICATIONS
                                            } else {
                                                IronPulseIcon.NOTIFICATIONS_OFF
                                            },
                                            contentDescription = null,
                                            tint = if (sched.alarmEnabled) tokens.accentTextColor else tokens.mutedTextColor,
                                            size = 18.dp
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = lang.t("Nada Alarm", "Alarm Tone"),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = tokens.mutedTextColor
                            )
                            Box {
                                IronPulseTonalSurface(
                                    onClick = { ringtoneMenuOpen = true },
                                    shape = tokens.inputShape,
                                    baseColor = tokens.wellBg.copy(alpha = if (tokens.isLightTheme) 0.72f else 0.78f),
                                    border = BorderStroke(0.8.dp, tokens.subtleBorderColor),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("schedule_ringtone_${day.key}"),
                                    visualModifier = Modifier.height(48.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = toneDisplayName,
                                            fontSize = 12.5.sp,
                                            color = tokens.palette.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        ThemedIcon(
                                            icon = IronPulseIcon.EXPAND_MORE,
                                            contentDescription = null,
                                            tint = tokens.mutedTextColor,
                                            size = 18.dp
                                        )
                                    }
                                }

                                com.fathan.ironpulse.ui.components.IronPulsePopover(
                                    expanded = ringtoneMenuOpen,
                                    onDismissRequest = { ringtoneMenuOpen = false },
                                    minWidth = 220.dp,
                                    maxWidth = 300.dp
                                ) {
                                    com.fathan.ironpulse.ui.components.IronPulsePopoverItem(
                                        label = lang.t("Ikuti Ringtone Utama", "Use Default Ringtone"),
                                        selected = sched.ringtoneId.isNullOrBlank() || sched.ringtoneId == "default",
                                        onClick = {
                                            onSelectRingtone("default")
                                            ringtoneMenuOpen = false
                                        }
                                    )
                                    HorizontalDivider(color = tokens.dividerColor)
                                    GymModelHelpers.BUILTIN_RINGTONES.forEach { rt ->
                                        com.fathan.ironpulse.ui.components.IronPulsePopoverItem(
                                            label = rt.name,
                                            selected = sched.ringtoneId == rt.id,
                                            onClick = {
                                                onSelectRingtone(rt.id)
                                                ringtoneMenuOpen = false
                                            }
                                        )
                                    }
                                    if (customRingtones.isNotEmpty()) {
                                        HorizontalDivider(color = tokens.dividerColor)
                                        customRingtones.forEach { rt ->
                                            com.fathan.ironpulse.ui.components.IronPulsePopoverItem(
                                                label = rt.name,
                                                selected = sched.ringtoneId == rt.id,
                                                onClick = {
                                                    onSelectRingtone(rt.id)
                                                    ringtoneMenuOpen = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Quick Time Presets
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        TIME_PRESETS.forEach { hhmm ->
                            val active = sched.alarmTime == hhmm
                            IronPulseTonalSurface(
                                onClick = { onApplyQuickTime(hhmm) },
                                shape = tokens.adaptiveShape(6.dp),
                                baseColor = if (active) tokens.accentColor.copy(alpha = 0.16f) else tokens.controlBg,
                                isAccent = false,
                                border = BorderStroke(
                                    1.dp,
                                    if (active) tokens.accentColor else tokens.subtleBorderColor
                                ),
                                modifier = Modifier.testTag("schedule_time_preset_${hhmm.replace(":", "")}"),
                                visualModifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = GymModelHelpers.formatAlarmTime(hhmm, tokens.clockFormat, lang),
                                        fontFamily = tokens.fontPack.monoFont,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) tokens.accentTextColor else tokens.palette.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Copy Bar (always visible so users can copy a Gym Day into a Rest Day or vice versa)
        HorizontalDivider(color = tokens.subtleBorderColor)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IronPulseTonalSurface(
                onClick = onOpenCopyFrom,
                shape = tokens.inputShape,
                baseColor = tokens.controlBg,
                border = BorderStroke(0.9.dp, tokens.subtleBorderColor),
                modifier = Modifier
                    .weight(1f)
                    .testTag("schedule_copy_from_btn"),
                visualModifier = Modifier.heightIn(min = 48.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ThemedIcon(
                        icon = IronPulseIcon.SCHEDULE,
                        contentDescription = null,
                        tint = tokens.accentTextColor,
                        size = 15.dp
                    )
                    Text(
                        text = lang.t("Salin Dari...", "Copy From..."),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = tokens.palette.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IronPulseTonalSurface(
                onClick = onOpenCopyTo,
                shape = tokens.inputShape,
                baseColor = tokens.controlBg,
                border = BorderStroke(0.9.dp, tokens.subtleBorderColor),
                modifier = Modifier
                    .weight(1f)
                    .testTag("schedule_copy_to_btn"),
                visualModifier = Modifier.heightIn(min = 48.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ThemedIcon(
                        icon = IronPulseIcon.BOOKMARK,
                        contentDescription = null,
                        tint = tokens.accentTextColor,
                        size = 15.dp
                    )
                    Text(
                        text = lang.t("Terapkan Ke...", "Apply To..."),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = tokens.palette.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun WeeklyScheduleOverviewCard(
    schedules: Map<DayKey, DaySchedule>,
    selectedDay: DayKey,
    todayDayKey: DayKey,
    onSelectDay: (DayKey) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("schedule_weekly_overview")
            .ironGlassSurface(tokens, subtle = true)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = lang.t("Ringkasan Mingguan", "Weekly Overview"),
                fontFamily = tokens.fontPack.displayFont,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurface
            )
            Text(
                text = lang.t("Ketuk untuk edit", "Tap to edit"),
                fontSize = 11.sp,
                color = tokens.mutedTextColor
            )
        }

        HorizontalDivider(color = tokens.dividerColor)

        Column(modifier = Modifier.fillMaxWidth()) {
            DayKey.entries.forEachIndexed { idx, day ->
                val sched = schedules[day]
                val isSelected = day == selectedDay
                val isToday = day == todayDayKey
                val isGym = sched?.isGymDay == true
                IronPulseTonalSurface(
                    onClick = { onSelectDay(day) },
                    shape = tokens.adaptiveShape(0.dp),
                    baseColor = if (isSelected) tokens.accentColor.copy(alpha = 0.10f) else Color.Transparent,
                    isAccent = false,
                    border = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("schedule_overview_row_${day.key}"),
                    visualModifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(32.dp)
                                .background(if (isSelected) tokens.accentColor else Color.Transparent)
                        )
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(tokens.adaptiveCircleOrBoxShape())
                                .background(
                                    if (isGym) tokens.accentColor else tokens.mutedTextColor.copy(alpha = 0.36f)
                                )
                        )
                        Text(
                            text = day.shortLabel(lang),
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) tokens.accentTextColor else tokens.palette.onSurface,
                            modifier = Modifier.widthIn(min = 34.dp)
                        )
                        Text(
                            text = when {
                                !isGym -> lang.t("Hari Istirahat", "Rest Day")
                                !sched?.focusTitle.isNullOrBlank() -> sched!!.focusTitle
                                else -> lang.t("Sesi Latihan", "Workout Session")
                            },
                            fontSize = 12.5.sp,
                            fontWeight = if (isGym) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isGym) tokens.palette.onSurface else tokens.mutedTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 12.dp)
                        )
                        if (isToday) {
                            Text(
                                text = lang.t("Hari ini", "Today"),
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = tokens.accentTextColor
                            )
                        }
                        if (isGym && sched != null) {
                            Text(
                                text = "${GymModelHelpers.formatAlarmTime(sched.alarmTime, tokens.clockFormat, lang)} · ${sched.exercises.size}",
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 11.sp,
                                color = tokens.mutedTextColor,
                                maxLines = 1
                            )
                        }
                    }
                }
                if (idx < DayKey.entries.lastIndex) {
                    HorizontalDivider(color = tokens.dividerColor)
                }
            }
        }
    }
}
