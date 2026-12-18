package com.fathan.ironpulse.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.DaySchedule
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.ThemedIcon
import com.fathan.ironpulse.ui.components.ThemedIronDialog
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseOutlinedButton
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens

enum class ScheduleCopyDirection {
    FROM_OTHER_DAY,
    TO_OTHER_DAYS
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScheduleCopyDialog(
    activeDay: DayKey,
    initialDirection: ScheduleCopyDirection,
    schedules: Map<DayKey, DaySchedule>,
    onDismiss: () -> Unit,
    onConfirmCopy: (
        sourceDay: DayKey,
        targetDays: Set<DayKey>,
        copyFocusAndType: Boolean,
        copyAlarmSettings: Boolean,
        copyExercises: Boolean
    ) -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val otherDays = remember(activeDay) { DayKey.entries.filter { it != activeDay } }

    var direction by remember(initialDirection) { mutableStateOf(initialDirection) }
    var selectedSource by remember(activeDay) {
        mutableStateOf(
            otherDays.firstOrNull { schedules[it]?.isGymDay == true } ?: otherDays.first()
        )
    }
    var selectedTargets by remember(activeDay) { mutableStateOf(emptySet<DayKey>()) }
    var copyFocusAndType by remember { mutableStateOf(true) }
    var copyAlarmSettings by remember { mutableStateOf(true) }
    var copyExercises by remember { mutableStateOf(true) }

    val canConfirm = (copyFocusAndType || copyAlarmSettings || copyExercises) && when (direction) {
        ScheduleCopyDirection.FROM_OTHER_DAY -> selectedSource != activeDay
        ScheduleCopyDirection.TO_OTHER_DAYS -> selectedTargets.isNotEmpty()
    }

    ThemedIronDialog(
        onDismissRequest = onDismiss,
        maxWidth = 460.dp,
        scrollable = true,
        modifier = Modifier.testTag("schedule_copy_dialog"),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = lang.t("Salin Konfigurasi Hari", "Copy Day Schedule"),
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.palette.onSurface
                )
                Text(
                    text = lang.t(
                        "Hari aktif: ${activeDay.label(lang)}",
                        "Active day: ${activeDay.label(lang)}"
                    ),
                    fontSize = 12.sp,
                    color = tokens.accentTextColor,
                    fontWeight = FontWeight.SemiBold
                )
            }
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
                        when (direction) {
                            ScheduleCopyDirection.FROM_OTHER_DAY -> onConfirmCopy(
                                selectedSource,
                                setOf(activeDay),
                                copyFocusAndType,
                                copyAlarmSettings,
                                copyExercises
                            )
                            ScheduleCopyDirection.TO_OTHER_DAYS -> onConfirmCopy(
                                activeDay,
                                selectedTargets,
                                copyFocusAndType,
                                copyAlarmSettings,
                                copyExercises
                            )
                        }
                        onDismiss()
                    },
                    enabled = canConfirm,
                    shape = tokens.buttonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.accentColor,
                        contentColor = tokens.onAccentColor
                    ),
                    modifier = Modifier
                        .weight(1.4f)
                        .heightIn(min = 48.dp)
                        .testTag("schedule_copy_confirm_btn")
                ) {
                    Text(
                        text = when (direction) {
                            ScheduleCopyDirection.FROM_OTHER_DAY -> lang.t(
                                "Salin ke ${activeDay.shortLabel(lang)}",
                                "Copy to ${activeDay.shortLabel(lang)}"
                            )
                            ScheduleCopyDirection.TO_OTHER_DAYS -> lang.t(
                                "Terapkan (${selectedTargets.size} hari)",
                                "Apply (${selectedTargets.size} days)"
                            )
                        },
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Mode Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(tokens.inputShape)
                    .background(tokens.wellBg)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CopyDirectionTab(
                    label = lang.t("Ambil dari Hari", "Copy from Day"),
                    selected = direction == ScheduleCopyDirection.FROM_OTHER_DAY,
                    onClick = { direction = ScheduleCopyDirection.FROM_OTHER_DAY },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("schedule_copy_mode_from")
                )
                CopyDirectionTab(
                    label = lang.t("Terapkan ke Hari", "Apply to Days"),
                    selected = direction == ScheduleCopyDirection.TO_OTHER_DAYS,
                    onClick = { direction = ScheduleCopyDirection.TO_OTHER_DAYS },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("schedule_copy_mode_to")
                )
            }

            if (direction == ScheduleCopyDirection.FROM_OTHER_DAY) {
                Text(
                    text = lang.t("Pilih hari sumber:", "Select source day:"),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.mutedTextColor
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    otherDays.forEach { candidate ->
                        val sched = schedules[candidate]
                        val isSelected = selectedSource == candidate
                        IronPulseTonalSurface(
                            onClick = { selectedSource = candidate },
                            shape = tokens.inputShape,
                            baseColor = if (isSelected) tokens.accentColor.copy(alpha = 0.16f) else tokens.wellBg,
                            isAccent = isSelected,
                            border = BorderStroke(
                                width = if (isSelected) 1.3.dp else 0.8.dp,
                                color = if (isSelected) tokens.accentColor else tokens.subtleBorderColor
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("schedule_copy_source_${candidate.key}"),
                            visualModifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = candidate.label(lang),
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tokens.palette.onSurface
                                    )
                                    val desc = if (sched?.isGymDay == true) {
                                        val timeTxt = GymModelHelpers.formatAlarmTime(sched.alarmTime, tokens.clockFormat, lang)
                                        "${sched.focusTitle.ifBlank { lang.t("Sesi Gym", "Gym Session") }} · $timeTxt · ${sched.exercises.size} ${lang.t("gerakan", "ex")}"
                                    } else {
                                        lang.t("Hari Istirahat", "Rest Day")
                                    }
                                    Text(
                                        text = desc,
                                        fontSize = 11.5.sp,
                                        color = tokens.mutedTextColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (isSelected) {
                                    ThemedIcon(
                                        icon = IronPulseIcon.CHECK_CIRCLE,
                                        contentDescription = null,
                                        tint = tokens.accentTextColor,
                                        size = 18.dp
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = lang.t("Pilih hari tujuan:", "Select target days:"),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = tokens.mutedTextColor
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            QuickTargetPill(
                                label = lang.t("Sen-Jum", "Mon-Fri"),
                                onClick = {
                                    selectedTargets = setOf(
                                        DayKey.MON, DayKey.TUE, DayKey.WED, DayKey.THU, DayKey.FRI
                                    ) - activeDay
                                }
                            )
                            QuickTargetPill(
                                label = lang.t("Semua", "All"),
                                onClick = { selectedTargets = otherDays.toSet() }
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        otherDays.forEach { candidate ->
                            val isChecked = candidate in selectedTargets
                            val sched = schedules[candidate]
                            IronPulseTonalSurface(
                                onClick = {
                                    selectedTargets = if (isChecked) {
                                        selectedTargets - candidate
                                    } else {
                                        selectedTargets + candidate
                                    }
                                },
                                shape = tokens.buttonShape,
                                baseColor = if (isChecked) tokens.accentColor else tokens.wellBg,
                                isAccent = isChecked,
                                border = BorderStroke(
                                    1.dp,
                                    if (isChecked) tokens.accentColor else tokens.subtleBorderColor
                                ),
                                modifier = Modifier.testTag("schedule_copy_target_${candidate.key}"),
                                visualModifier = Modifier.defaultMinSize(minWidth = 76.dp, minHeight = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(tokens.adaptiveCircleOrBoxShape())
                                            .background(
                                                if (isChecked) tokens.onAccentColor
                                                else if (sched?.isGymDay == true) tokens.accentColor
                                                else tokens.mutedTextColor.copy(alpha = 0.45f)
                                            )
                                    )
                                    Text(
                                        text = candidate.shortLabel(lang),
                                        fontFamily = tokens.fontPack.displayFont,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isChecked) tokens.onAccentColor else tokens.palette.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = tokens.subtleBorderColor)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = lang.t("Bagian yang disalin:", "What to copy:"),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.mutedTextColor
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CopyScopeChip(
                        label = lang.t("Status & Fokus", "Status & Focus"),
                        selected = copyFocusAndType,
                        onClick = { copyFocusAndType = !copyFocusAndType }
                    )
                    CopyScopeChip(
                        label = lang.t("Jam & Alarm", "Time & Alarm"),
                        selected = copyAlarmSettings,
                        onClick = { copyAlarmSettings = !copyAlarmSettings }
                    )
                    CopyScopeChip(
                        label = lang.t("Daftar Gerakan", "Exercises"),
                        selected = copyExercises,
                        onClick = { copyExercises = !copyExercises }
                    )
                }
            }
        }
    }
}

@Composable
private fun CopyDirectionTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    IronPulseTonalSurface(
        onClick = onClick,
        shape = tokens.adaptiveShape(8.dp),
        baseColor = if (selected) tokens.accentColor else tokens.wellBg,
        isAccent = selected,
        border = null,
        modifier = modifier,
        visualModifier = Modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) tokens.onAccentColor else tokens.mutedTextColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
        )
    }
}

@Composable
private fun QuickTargetPill(
    label: String,
    onClick: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    IronPulseTonalSurface(
        onClick = onClick,
        shape = tokens.buttonShape,
        baseColor = tokens.controlBg,
        border = BorderStroke(0.8.dp, tokens.subtleBorderColor),
        visualModifier = Modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = tokens.accentTextColor
            )
        }
    }
}

@Composable
private fun CopyScopeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    IronPulseTonalSurface(
        onClick = onClick,
        shape = tokens.buttonShape,
        baseColor = if (selected) tokens.accentColor.copy(alpha = 0.16f) else tokens.wellBg,
        isAccent = false,
        border = BorderStroke(1.dp, if (selected) tokens.accentColor else tokens.subtleBorderColor),
        visualModifier = Modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ThemedIcon(
                icon = if (selected) IronPulseIcon.CHECK else IronPulseIcon.ADD,
                contentDescription = null,
                tint = if (selected) tokens.accentTextColor else tokens.mutedTextColor,
                size = 14.dp
            )
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) tokens.accentTextColor else tokens.palette.onSurface
            )
        }
    }
}
