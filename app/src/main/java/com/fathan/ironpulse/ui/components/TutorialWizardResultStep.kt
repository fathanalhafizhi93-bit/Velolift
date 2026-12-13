package com.fathan.ironpulse.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.fathan.ironpulse.data.PresetExerciseTemplate
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.BodyTrainingProfile
import com.fathan.ironpulse.model.CalculatedProgramPlan
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.DaySchedule
import com.fathan.ironpulse.model.ExerciseItem
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.MuscleGroup
import com.fathan.ironpulse.model.WorkoutRecommendationCalculator
import com.fathan.ironpulse.ui.theme.IronPulseOutlinedButton
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import java.util.Locale

@Composable
internal fun WizardSchedulePlanStep(
    lang: AppLanguage,
    plan: CalculatedProgramPlan,
    schedules: Map<DayKey, DaySchedule>,
    selectedDay: DayKey,
    onSelectDay: (DayKey) -> Unit,
    onToggleDayIsGym: (DayKey) -> Unit,
    onAdjustWeight: (DayKey, String, Double) -> Unit,
    onAdjustSets: (DayKey, String, Int) -> Unit,
    onRemoveExercise: (DayKey, String) -> Unit,
    onOpenExercisePicker: (DayKey) -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val daySchedule = schedules[selectedDay]
    val p = plan.profile

    val noAnim = tokens.performance.noAnimations

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Personalized Result Summary + Recommended Tools Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(tokens.adaptiveShape(20.dp))
                .background(Color(0xFF0E1627))
                .border(1.4.dp, tokens.accentColor.copy(alpha = 0.58f), tokens.adaptiveShape(20.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = plan.splitTag(lang),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.accentColor
                )
                Text(
                    text = "BMI ${String.format(Locale.US, "%.1f", plan.bmiValue)} · ${p.safeAgeYears} ${lang.t("th", "yo")} · ${plan.weightMultiplierUsed}×",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFB5C4DD)
                )
            }
            Text(
                text = plan.programName(lang),
                fontFamily = tokens.fontPack.displayFont,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFF6F9FF),
                modifier = Modifier.testTag("wizard_recommended_program_title")
            )
            Text(
                text = plan.reason(lang),
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = Color(0xFFA7B7D3)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(tokens.adaptiveShape(12.dp))
                    .background(Color(0xFF141E34))
                    .border(1.dp, Color(0xFF283654), tokens.adaptiveShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = lang.t("ALAT & GERAKAN REKOMENDASI", "RECOMMENDED TOOLS & SETUP"),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.accentColor
                )
                Text(
                    text = plan.recommendedToolsText(lang),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFEBF1FF),
                    modifier = Modifier.testTag("wizard_recommended_tools")
                )
                if (p.focusMuscles.isNotEmpty() || p.jointComfort.wireValue != "standard") {
                    val extras = buildList {
                        if (p.focusMuscles.isNotEmpty()) {
                            add(
                                lang.t("Fokus: ", "Focus: ") +
                                    p.focusMuscles.joinToString(", ") { it.label(lang) }
                            )
                        }
                        if (p.jointComfort.wireValue != "standard") {
                            add(p.jointComfort.title(lang))
                        }
                    }
                    Text(
                        text = extras.joinToString(" · "),
                        fontSize = 11.sp,
                        color = Color(0xFF9FB0CC)
                    )
                }
            }
        }

        // Day Selector Tabs
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(DayKey.entries, key = { it.name }) { day ->
                val sched = schedules[day]
                val isGym = sched?.isGymDay == true
                val selected = day == selectedDay
                val tabBg by animateColorAsState(
                    targetValue = when {
                        selected -> tokens.accentColor
                        isGym -> tokens.accentColor.copy(alpha = 0.16f)
                        else -> Color(0xFF0E1525)
                    },
                    animationSpec = tween(if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                    label = "wizDayBg_${day.name}"
                )
                val tabBorder by animateColorAsState(
                    targetValue = if (selected || isGym) tokens.accentColor.copy(alpha = 0.72f) else Color(0xFF25324E),
                    animationSpec = tween(if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                    label = "wizDayBorder_${day.name}"
                )
                IronPulseTonalSurface(
                    onClick = { onSelectDay(day) },
                    shape = tokens.adaptiveShape(12.dp),
                    baseColor = tabBg,
                    isAccent = selected,
                    border = BorderStroke(1.dp, tabBorder),
                    visualModifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = day.shortLabel(lang),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) tokens.onAccentColor else Color(0xFFF2F6FF)
                        )
                        Text(
                            text = if (isGym) "${sched?.exercises?.size ?: 0}" else "Rest",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = if (selected) tokens.onAccentColor.copy(alpha = 0.85f) else Color(0xFF93A5C4)
                        )
                    }
                }
            }
        }

        // Selected Day Editor Card
        if (daySchedule != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(tokens.adaptiveShape(18.dp))
                    .background(Color(0xFF0E1525))
                    .border(1.dp, Color(0xFF25324E), tokens.adaptiveShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${selectedDay.label(lang)} · ${if (daySchedule.isGymDay) lang.t("Hari Latihan", "Training Day") else "Rest Day"}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFF4F7FF)
                        )
                        Text(
                            text = daySchedule.focusTitle,
                            fontSize = 12.sp,
                            color = tokens.accentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Switch(
                        checked = daySchedule.isGymDay,
                        onCheckedChange = { onToggleDayIsGym(selectedDay) },
                        modifier = Modifier.testTag("wizard_toggle_day_gym")
                    )
                }

                if (daySchedule.isGymDay) {
                    daySchedule.exercises.forEach { ex ->
                        WizardExerciseEditableRow(
                            lang = lang,
                            exercise = ex,
                            onMinusWeight = { onAdjustWeight(selectedDay, ex.id, -2.5) },
                            onPlusWeight = { onAdjustWeight(selectedDay, ex.id, 2.5) },
                            onMinusSets = { onAdjustSets(selectedDay, ex.id, -1) },
                            onPlusSets = { onAdjustSets(selectedDay, ex.id, 1) },
                            onRemove = { onRemoveExercise(selectedDay, ex.id) }
                        )
                    }

                    IronPulseOutlinedButton(
                        onClick = { onOpenExercisePicker(selectedDay) },
                        shape = tokens.adaptiveShape(14.dp),
                        border = BorderStroke(1.dp, tokens.accentColor.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("wizard_add_exercise_button")
                    ) {
                        ThemedIcon(IronPulseIcon.LIBRARY_ADD, null, tint = tokens.accentColor, size = 16.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = lang.t("Tambah / Pilih Gerakan Lain", "Add / Pick Another Exercise"),
                            fontWeight = FontWeight.Bold,
                            color = tokens.accentColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WizardExerciseEditableRow(
    lang: AppLanguage,
    exercise: ExerciseItem,
    onMinusWeight: () -> Unit,
    onPlusWeight: () -> Unit,
    onMinusSets: () -> Unit,
    onPlusSets: () -> Unit,
    onRemove: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(tokens.adaptiveShape(14.dp))
            .background(Color(0xFF141D32))
            .border(1.dp, Color(0xFF283552), tokens.adaptiveShape(14.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.name,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF4F7FF),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${exercise.muscleGroup.label(lang)} · ${exercise.equipment}",
                    fontSize = 11.sp,
                    color = Color(0xFF96A7C6)
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(tokens.adaptiveCircleOrBoxShape())
                    .clickable(onClick = onRemove),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(IronPulseIcon.CLOSE, lang.t("Hapus", "Remove"), tint = Color(0xFF8C9DBC), size = 16.dp)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (exercise.usesWeight) {
                CompactStepControl(
                    label = "${GymModelHelpers.formatWeight(exercise.targetWeightKg)} kg",
                    onMinus = onMinusWeight,
                    onPlus = onPlusWeight,
                    modifier = Modifier.weight(1f)
                )
            }
            CompactStepControl(
                label = "${exercise.targetSets}×${exercise.targetReps}",
                onMinus = onMinusSets,
                onPlus = onPlusSets,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CompactStepControl(
    label: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    Row(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(tokens.adaptiveShape(10.dp))
            .background(Color(0xFF0D1424))
            .border(1.dp, Color(0xFF283552), tokens.adaptiveShape(10.dp))
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(tokens.adaptiveShape(8.dp))
                .clickable(onClick = onMinus),
            contentAlignment = Alignment.Center
        ) {
            ThemedIcon(IronPulseIcon.REMOVE, "-", tint = Color(0xFFF2F6FF), size = 14.dp)
        }
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = tokens.accentColor
        )
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(tokens.adaptiveShape(8.dp))
                .clickable(onClick = onPlus),
            contentAlignment = Alignment.Center
        ) {
            ThemedIcon(IronPulseIcon.ADD, "+", tint = Color(0xFFF2F6FF), size = 14.dp)
        }
    }
}

@Composable
internal fun WizardExercisePickerDialog(
    lang: AppLanguage,
    profile: BodyTrainingProfile,
    dayLabel: String,
    existingNames: Set<String>,
    onAddTemplate: (PresetExerciseTemplate) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    var query by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf<MuscleGroup?>(null) }

    val filtered = remember(query, selectedGroup, profile.equipmentAccess, profile.jointComfort) {
        val normQ = query.trim().lowercase(Locale.ROOT)
        WorkoutRecommendationCalculator.libraryForEquipment(
            equipmentAccess = profile.equipmentAccess,
            muscleGroup = selectedGroup,
            jointComfort = profile.jointComfort
        ).filter { tmpl ->
            normQ.isEmpty() ||
                tmpl.name.lowercase(Locale.ROOT).contains(normQ) ||
                tmpl.equipment.lowercase(Locale.ROOT).contains(normQ)
        }
    }

    val noAnim = tokens.performance.noAnimations
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .clip(tokens.adaptiveShape(22.dp))
                .background(Color(0xFF0C1221))
                .border(1.2.dp, Color(0xFF2B3856), tokens.adaptiveShape(22.dp))
                .padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = lang.t("Pilih Gerakan ($dayLabel)", "Pick Exercise ($dayLabel)"),
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFF4F7FF)
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(tokens.adaptiveCircleOrBoxShape())
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(IronPulseIcon.CLOSE, lang.t("Tutup", "Close"), tint = Color(0xFF9FB0CC), size = 18.dp)
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(lang.t("Cari gerakan atau alat...", "Search movement or equipment..."), fontSize = 12.5.sp) },
                singleLine = true,
                shape = tokens.inputShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = tokens.accentColor,
                    unfocusedBorderColor = Color(0xFF2B3856),
                    focusedTextColor = Color(0xFFF4F7FF),
                    unfocusedTextColor = Color(0xFFF4F7FF)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item(key = "wiz_picker_all") {
                    val allSelected = selectedGroup == null
                    val allBg by animateColorAsState(
                        targetValue = if (allSelected) tokens.accentColor else Color(0xFF151E33),
                        animationSpec = tween(if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                        label = "wizPickerAllBg"
                    )
                    IronPulseTonalSurface(
                        onClick = { selectedGroup = null },
                        shape = tokens.adaptiveShape(999.dp),
                        baseColor = allBg,
                        isAccent = allSelected
                    ) {
                        Text(
                            text = lang.t("Semua", "All"),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (allSelected) tokens.onAccentColor else Color(0xFFE6EEFF),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
                items(MuscleGroup.entries, key = { it.name }) { mg ->
                    val sel = selectedGroup == mg
                    val mgBg by animateColorAsState(
                        targetValue = if (sel) tokens.accentColor else Color(0xFF151E33),
                        animationSpec = tween(if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                        label = "wizPickerMgBg_${mg.name}"
                    )
                    IronPulseTonalSurface(
                        onClick = { selectedGroup = mg },
                        shape = tokens.adaptiveShape(999.dp),
                        baseColor = mgBg,
                        isAccent = sel
                    ) {
                        Text(
                            text = mg.label(lang),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (sel) tokens.onAccentColor else Color(0xFFE6EEFF),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.name }) { tmpl ->
                    val alreadyAdded = tmpl.name.lowercase(Locale.ROOT) in existingNames
                    val recKg = WorkoutRecommendationCalculator.computeRecommendedWeightKg(tmpl, profile)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(tokens.adaptiveShape(14.dp))
                            .background(Color(0xFF141D32))
                            .border(1.dp, Color(0xFF283552), tokens.adaptiveShape(14.dp))
                            .clickable(enabled = !alreadyAdded) { onAddTemplate(tmpl) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tmpl.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (alreadyAdded) Color(0xFF7B8CAC) else Color(0xFFF4F7FF)
                            )
                            Text(
                                text = "${tmpl.muscleGroup.label(lang)} · ${tmpl.equipment}" +
                                    if (tmpl.usesWeight) " · ~${GymModelHelpers.formatWeight(recKg)} kg" else "",
                                fontSize = 11.sp,
                                color = Color(0xFF96A7C6)
                            )
                        }
                        if (alreadyAdded) {
                            ThemedIcon(IronPulseIcon.CHECK_CIRCLE, null, tint = tokens.successColor, size = 18.dp)
                        } else {
                            ThemedIcon(IronPulseIcon.ADD, lang.t("Tambah", "Add"), tint = tokens.accentColor, size = 18.dp)
                        }
                    }
                }
            }
        }
    }
}
