package com.fathan.ironpulse.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.fathan.ironpulse.data.GymPresets
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.BodyTrainingProfile
import com.fathan.ironpulse.model.CalculatedProgramPlan
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.DaySchedule
import com.fathan.ironpulse.model.EquipmentAccessProfile
import com.fathan.ironpulse.model.ExerciseItem
import com.fathan.ironpulse.model.FitnessGoal
import com.fathan.ironpulse.model.GymExperienceLevel
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.MuscleGroup
import com.fathan.ironpulse.model.WorkoutRecommendationCalculator
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseOutlinedButton
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.theme.ironTonalControl
import com.fathan.ironpulse.ui.viewmodel.MascotEyeState
import com.fathan.ironpulse.ui.viewmodel.MascotUiState
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale
import kotlin.math.roundToInt

private enum class WizardSubStep {
    BODY_STATS,
    GYM_QUIZ,
    SCHEDULE_PLAN
}

@Composable
fun TutorialBodyWizard(
    userName: String,
    userId: String,
    initialProfile: BodyTrainingProfile,
    mascot: MascotUiState,
    mascotEyeFlow: StateFlow<MascotEyeState>?,
    pulseScale: Float,
    onSelectLanguage: (AppLanguage) -> Unit,
    onTapPulse: () -> Unit,
    onRequestSkipAll: () -> Unit,
    onSkipWizardToTour: () -> Unit,
    onApplyAndStartTour: (CalculatedProgramPlan, Map<DayKey, DaySchedule>) -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations

    var subStep by remember { mutableStateOf(WizardSubStep.BODY_STATS) }
    var workingProfile by remember(initialProfile) { mutableStateOf(initialProfile) }
    var weightText by remember(initialProfile) { mutableStateOf(initialProfile.safeWeightKg.roundToInt().toString()) }
    var heightText by remember(initialProfile) { mutableStateOf(initialProfile.safeHeightCm.roundToInt().toString()) }
    var freqManuallyChosen by remember(initialProfile) { mutableStateOf(initialProfile.isConfigured) }

    val calculatedPlan = remember(workingProfile, userId, lang) {
        WorkoutRecommendationCalculator.calculateRecommendation(
            rawProfile = workingProfile,
            userId = userId.ifBlank { "local" },
            lang = lang
        )
    }

    var editableSchedules by remember(calculatedPlan) {
        mutableStateOf(calculatedPlan.schedules)
    }
    var selectedPlanDay by remember {
        mutableStateOf(
            DayKey.entries.firstOrNull { it in calculatedPlan.gymDays } ?: DayKey.MON
        )
    }
    var showExercisePickerForDay by remember { mutableStateOf<DayKey?>(null) }

    val friendlyName = remember(userName, lang) {
        userName.trim().split(Regex("\\s+")).firstOrNull().orEmpty().ifEmpty { lang.t("Juara", "Champ") }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("tutorial_body_wizard")
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top bar: Step counter + Skip button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WizardSubStep.entries.forEachIndexed { idx, step ->
                        val active = idx <= subStep.ordinal
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (step == subStep) 28.dp else 14.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (active) tokens.accentColor
                                    else tokens.surfaceBorderColor.copy(alpha = 0.55f)
                                )
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${subStep.ordinal + 1}/3",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.accentColor
                    )
                }

                IronPulseTonalSurface(
                    onClick = onRequestSkipAll,
                    shape = RoundedCornerShape(999.dp),
                    baseColor = tokens.palette.surfaceContainer.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                    modifier = Modifier.testTag("pulse_tutorial_skip_button"),
                    visualModifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = lang.t("Lewati", "Skip"),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = tokens.palette.onSurfaceVariant
                        )
                    }
                }
            }

            // Pulse Coach Mini Header Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .ironGlassSurface(tokens)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = pulseScale
                            scaleY = pulseScale
                        }
                        .clip(CircleShape)
                        .clickable(onClick = onTapPulse)
                        .testTag("pulse_tutorial_mascot")
                ) {
                    MascotOrbFace(
                        mascot = mascot,
                        eyeStateFlow = mascotEyeFlow,
                        size = 54.dp,
                        animActive = true
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = when (subStep) {
                            WizardSubStep.BODY_STATS -> lang.t(
                                "Hai $friendlyName! Yuk Kenalan Tubuhmu",
                                "Hi $friendlyName! Body Profile Setup"
                            )
                            WizardSubStep.GYM_QUIZ -> lang.t(
                                "Kebiasaan & Target Latihanmu",
                                "Your Training Habits & Goal"
                            )
                            WizardSubStep.SCHEDULE_PLAN -> lang.t(
                                "Jadwal & Beban Rekomendasi Siap!",
                                "Your Personalized Plan Is Ready!"
                            )
                        },
                        fontFamily = tokens.fontPack.displayFont,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.palette.onSurface
                    )
                    Text(
                        text = when (subStep) {
                            WizardSubStep.BODY_STATS -> lang.t(
                                "Isi BB & TB agar beban awal dan program split akurat.",
                                "Enter weight & height so starting loads and split fit you."
                            )
                            WizardSubStep.GYM_QUIZ -> lang.t(
                                "Pilih pernyataan yang paling sesuai dengan kondisimu.",
                                "Pick the statements that best describe your training."
                            )
                            WizardSubStep.SCHEDULE_PLAN -> lang.t(
                                "Atur hari, gerakan, atau beban kg sesuai selera lalu lanjut tur.",
                                "Tweak days, lifts, or kg weights if you like, then start tour."
                            )
                        },
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = tokens.mutedTextColor
                    )
                }
            }

            // Main Scrollable Step Content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = subStep,
                    transitionSpec = {
                        if (noAnim) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        else fadeIn(tween(200)) togetherWith fadeOut(tween(140))
                    },
                    label = "wizardSubStep"
                ) { activeSub ->
                    when (activeSub) {
                        WizardSubStep.BODY_STATS -> WizardBodyStatsStep(
                            lang = lang,
                            profile = workingProfile,
                            weightText = weightText,
                            heightText = heightText,
                            onSelectLanguage = onSelectLanguage,
                            onWeightTextChange = { txt ->
                                weightText = txt.filter { it.isDigit() || it == '.' }.take(5)
                                txt.toDoubleOrNull()?.let { parsed ->
                                    workingProfile = workingProfile.copy(weightKg = parsed.coerceIn(30.0, 220.0))
                                }
                            },
                            onWeightDelta = { delta ->
                                val next = (workingProfile.safeWeightKg + delta).coerceIn(30.0, 220.0)
                                workingProfile = workingProfile.copy(weightKg = next)
                                weightText = next.roundToInt().toString()
                            },
                            onHeightTextChange = { txt ->
                                heightText = txt.filter { it.isDigit() }.take(3)
                                txt.toDoubleOrNull()?.let { parsed ->
                                    workingProfile = workingProfile.copy(heightCm = parsed.coerceIn(120.0, 230.0))
                                }
                            },
                            onHeightDelta = { delta ->
                                val next = (workingProfile.safeHeightCm + delta).coerceIn(120.0, 230.0)
                                workingProfile = workingProfile.copy(heightCm = next)
                                heightText = next.roundToInt().toString()
                            }
                        )

                        WizardSubStep.GYM_QUIZ -> WizardGymQuizStep(
                            lang = lang,
                            profile = workingProfile,
                            onSelectExperience = { exp ->
                                val nextFreq = if (freqManuallyChosen) {
                                    workingProfile.weeklyFrequency
                                } else {
                                    WorkoutRecommendationCalculator.recommendedFrequencyForExperience(exp)
                                }
                                val nextDays = if (freqManuallyChosen) {
                                    workingProfile.preferredGymDays
                                } else {
                                    WorkoutRecommendationCalculator.defaultDaysForFrequency(nextFreq)
                                }
                                workingProfile = workingProfile.copy(
                                    experience = exp,
                                    weeklyFrequency = nextFreq,
                                    preferredGymDays = nextDays
                                )
                            },
                            onSelectGoal = { goal ->
                                workingProfile = workingProfile.copy(goal = goal)
                            },
                            onSelectFrequency = { daysCount ->
                                freqManuallyChosen = true
                                val nextDays = WorkoutRecommendationCalculator.defaultDaysForFrequency(daysCount)
                                workingProfile = workingProfile.copy(
                                    weeklyFrequency = daysCount,
                                    preferredGymDays = nextDays
                                )
                            },
                            onToggleDay = { day ->
                                freqManuallyChosen = true
                                val cur = workingProfile.preferredGymDays.toMutableSet()
                                if (day in cur && cur.size > 2) {
                                    cur.remove(day)
                                } else {
                                    cur.add(day)
                                }
                                workingProfile = workingProfile.copy(
                                    preferredGymDays = cur,
                                    weeklyFrequency = cur.size.coerceIn(2, 6)
                                )
                            },
                            onSelectEquipment = { eq ->
                                workingProfile = workingProfile.copy(equipmentAccess = eq)
                            }
                        )

                        WizardSubStep.SCHEDULE_PLAN -> WizardSchedulePlanStep(
                            lang = lang,
                            plan = calculatedPlan,
                            schedules = editableSchedules,
                            selectedDay = selectedPlanDay,
                            onSelectDay = { selectedPlanDay = it },
                            onToggleDayIsGym = { day ->
                                val cur = editableSchedules[day] ?: return@WizardSchedulePlanStep
                                val nextIsGym = !cur.isGymDay
                                val nextExercises = if (nextIsGym && cur.exercises.isEmpty()) {
                                    WorkoutRecommendationCalculator.calculateRecommendation(
                                        workingProfile.copy(preferredGymDays = setOf(day)),
                                        userId,
                                        lang
                                    ).schedules[day]?.exercises.orEmpty()
                                } else {
                                    cur.exercises
                                }
                                editableSchedules = editableSchedules.toMutableMap().apply {
                                    put(
                                        day,
                                        cur.copy(
                                            isGymDay = nextIsGym,
                                            alarmEnabled = nextIsGym,
                                            focusTitle = if (nextIsGym) {
                                                cur.focusTitle.takeUnless { it.startsWith("Rest Day") }
                                                    ?: lang.t("Sesi Kustom", "Custom Session")
                                            } else {
                                                lang.t("Rest Day — Pemulihan Aktif", "Rest Day — Active Recovery")
                                            },
                                            exercises = nextExercises
                                        )
                                    )
                                }
                            },
                            onAdjustWeight = { day, exId, deltaKg ->
                                val sched = editableSchedules[day] ?: return@WizardSchedulePlanStep
                                val updated = sched.exercises.map { ex ->
                                    if (ex.id == exId && ex.usesWeight) {
                                        ex.copy(targetWeightKg = (ex.targetWeightKg + deltaKg).coerceIn(2.5, 400.0))
                                    } else ex
                                }
                                editableSchedules = editableSchedules.toMutableMap().apply {
                                    put(day, sched.copy(exercises = updated))
                                }
                            },
                            onAdjustSets = { day, exId, deltaSets ->
                                val sched = editableSchedules[day] ?: return@WizardSchedulePlanStep
                                val updated = sched.exercises.map { ex ->
                                    if (ex.id == exId) {
                                        ex.copy(targetSets = (ex.targetSets + deltaSets).coerceIn(1, 10))
                                    } else ex
                                }
                                editableSchedules = editableSchedules.toMutableMap().apply {
                                    put(day, sched.copy(exercises = updated))
                                }
                            },
                            onRemoveExercise = { day, exId ->
                                val sched = editableSchedules[day] ?: return@WizardSchedulePlanStep
                                editableSchedules = editableSchedules.toMutableMap().apply {
                                    put(day, sched.copy(exercises = sched.exercises.filterNot { it.id == exId }))
                                }
                            },
                            onOpenExercisePicker = { day -> showExercisePickerForDay = day }
                        )
                    }
                }
            }

            // Bottom Action Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .ironGlassSurface(tokens)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (subStep != WizardSubStep.BODY_STATS) {
                        IronPulseOutlinedButton(
                            onClick = {
                                subStep = when (subStep) {
                                    WizardSubStep.SCHEDULE_PLAN -> WizardSubStep.GYM_QUIZ
                                    else -> WizardSubStep.BODY_STATS
                                }
                            },
                            shape = tokens.buttonShape,
                            border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                            modifier = Modifier
                                .weight(0.42f)
                                .height(48.dp)
                                .testTag("wizard_back_button")
                        ) {
                            Text(
                                text = lang.t("Kembali", "Back"),
                                fontWeight = FontWeight.SemiBold,
                                color = tokens.palette.onSurface
                            )
                        }
                    }

                    IronPulseButton(
                        onClick = {
                            when (subStep) {
                                WizardSubStep.BODY_STATS -> subStep = WizardSubStep.GYM_QUIZ
                                WizardSubStep.GYM_QUIZ -> {
                                    selectedPlanDay = DayKey.entries.firstOrNull {
                                        it in workingProfile.preferredGymDays
                                    } ?: DayKey.MON
                                    subStep = WizardSubStep.SCHEDULE_PLAN
                                }
                                WizardSubStep.SCHEDULE_PLAN -> {
                                    onApplyAndStartTour(calculatedPlan, editableSchedules)
                                }
                            }
                        },
                        shape = tokens.buttonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.accentColor,
                            contentColor = tokens.onAccentColor
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag(
                                if (subStep == WizardSubStep.SCHEDULE_PLAN) {
                                    "wizard_apply_schedule_button"
                                } else {
                                    "wizard_next_button"
                                }
                            )
                    ) {
                        Text(
                            text = when (subStep) {
                                WizardSubStep.BODY_STATS -> lang.t("Lanjut ke Kuis Gym", "Next: Gym Quiz")
                                WizardSubStep.GYM_QUIZ -> lang.t("Hitung Jadwal Cocok", "Calculate My Plan")
                                WizardSubStep.SCHEDULE_PLAN -> lang.t("Terapkan & Mulai Tur", "Apply Plan & Tour")
                            },
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                if (subStep == WizardSubStep.BODY_STATS || subStep == WizardSubStep.SCHEDULE_PLAN) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 36.dp)
                            .clip(tokens.buttonShape)
                            .clickable(onClick = onSkipWizardToTour)
                            .testTag("wizard_skip_to_tour_button"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = lang.t(
                                "Lewati kalkulasi & langsung tur fitur →",
                                "Skip calculator & jump straight to tour →"
                            ),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = tokens.accentTextColor
                        )
                    }
                }
            }
        }
    }

    val pickerDay = showExercisePickerForDay
    if (pickerDay != null) {
        val currentSched = editableSchedules[pickerDay]
        val existingNames = currentSched?.exercises?.map { it.name.lowercase(Locale.ROOT) }?.toSet().orEmpty()
        WizardExercisePickerDialog(
            lang = lang,
            profile = workingProfile,
            dayLabel = pickerDay.label(lang),
            existingNames = existingNames,
            onAddTemplate = { tmpl ->
                val sched = editableSchedules[pickerDay] ?: return@WizardExercisePickerDialog
                val newItem = WorkoutRecommendationCalculator.createPersonalizedExerciseItem(
                    template = tmpl,
                    profile = workingProfile,
                    itemId = "wiz_${pickerDay.key}_${System.currentTimeMillis()}"
                )
                editableSchedules = editableSchedules.toMutableMap().apply {
                    put(
                        pickerDay,
                        sched.copy(
                            isGymDay = true,
                            alarmEnabled = true,
                            exercises = sched.exercises + newItem
                        )
                    )
                }
                showExercisePickerForDay = null
            },
            onDismiss = { showExercisePickerForDay = null }
        )
    }
}

@Composable
private fun WizardBodyStatsStep(
    lang: AppLanguage,
    profile: BodyTrainingProfile,
    weightText: String,
    heightText: String,
    onSelectLanguage: (AppLanguage) -> Unit,
    onWeightTextChange: (String) -> Unit,
    onWeightDelta: (Double) -> Unit,
    onHeightTextChange: (String) -> Unit,
    onHeightDelta: (Double) -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val bmiProgress by animateFloatAsState(
        targetValue = ((profile.bmi - 14.0) / 22.0).toFloat().coerceIn(0.05f, 1f),
        animationSpec = tween(if (tokens.performance.noAnimations) 0 else 280),
        label = "bmiGauge"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Language Selector Pills
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .ironGlassSurface(tokens)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = lang.t("Bahasa Aplikasi", "App Language"),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    Triple(AppLanguage.ID, "Indonesia", "pulse_tutorial_lang_id"),
                    Triple(AppLanguage.EN, "English", "pulse_tutorial_lang_en")
                ).forEach { (option, label, tag) ->
                    val selected = lang == option
                    IronPulseTonalSurface(
                        onClick = { onSelectLanguage(option) },
                        shape = RoundedCornerShape(999.dp),
                        baseColor = if (selected) tokens.accentColor.copy(alpha = 0.22f) else tokens.wellBg,
                        isAccent = selected,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) tokens.accentColor else tokens.surfaceBorderColor
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag(tag),
                        visualModifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (selected) {
                                ThemedIcon(IronPulseIcon.CHECK_CIRCLE, null, tint = tokens.accentColor, size = 15.dp)
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = tokens.palette.onSurface
                            )
                        }
                    }
                }
            }
        }

        // BB & TB Input Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .ironGlassSurface(tokens)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricStepperField(
                label = lang.t("Berat Badan (BB)", "Body Weight"),
                unit = "kg",
                valueText = weightText,
                onTextChange = onWeightTextChange,
                onMinus = { onWeightDelta(-2.0) },
                onPlus = { onWeightDelta(2.0) },
                testTag = "wizard_weight_input"
            )
            MetricStepperField(
                label = lang.t("Tinggi Badan (TB)", "Body Height"),
                unit = "cm",
                valueText = heightText,
                onTextChange = onHeightTextChange,
                onMinus = { onHeightDelta(-2.0) },
                onPlus = { onHeightDelta(2.0) },
                testTag = "wizard_height_input"
            )

            HorizontalDivider(color = tokens.dividerColor)

            // Live BMI Summary
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = lang.t("Indeks Massa Tubuh (BMI)", "Body Mass Index (BMI)"),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = tokens.mutedTextColor
                    )
                    Text(
                        text = String.format(Locale.US, "%.1f", profile.bmi),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.accentTextColor,
                        modifier = Modifier.testTag("wizard_bmi_value")
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(tokens.wellBg)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(bmiProgress)
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(tokens.accentColor)
                    )
                }
                Text(
                    text = profile.bmiCategory(lang),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurface
                )
            }
        }
    }
}

@Composable
private fun MetricStepperField(
    label: String,
    unit: String,
    valueText: String,
    onTextChange: (String) -> Unit,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    testTag: String
) {
    val tokens = LocalIronPulseTokens.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "$label ($unit)",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = tokens.palette.onSurface
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IronPulseTonalSurface(
                onClick = onMinus,
                shape = tokens.buttonShape,
                baseColor = tokens.wellBg,
                border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                visualModifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    ThemedIcon(IronPulseIcon.REMOVE, contentDescription = "-", tint = tokens.palette.onSurface, size = 18.dp)
                }
            }
            OutlinedTextField(
                value = valueText,
                onValueChange = onTextChange,
                singleLine = true,
                suffix = { Text(unit, color = tokens.mutedTextColor, fontSize = 12.sp) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = tokens.accentColor,
                    unfocusedBorderColor = tokens.surfaceBorderColor,
                    focusedTextColor = tokens.palette.onSurface,
                    unfocusedTextColor = tokens.palette.onSurface
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag(testTag)
            )
            IronPulseTonalSurface(
                onClick = onPlus,
                shape = tokens.buttonShape,
                baseColor = tokens.wellBg,
                border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                visualModifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    ThemedIcon(IronPulseIcon.ADD, contentDescription = "+", tint = tokens.palette.onSurface, size = 18.dp)
                }
            }
        }
    }
}

@Composable
private fun WizardGymQuizStep(
    lang: AppLanguage,
    profile: BodyTrainingProfile,
    onSelectExperience: (GymExperienceLevel) -> Unit,
    onSelectGoal: (FitnessGoal) -> Unit,
    onSelectFrequency: (Int) -> Unit,
    onToggleDay: (DayKey) -> Unit,
    onSelectEquipment: (EquipmentAccessProfile) -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Experience Statements
        QuizSectionCard(title = lang.t("1. Seberapa sering kamu nge-gym?", "1. How experienced are you with gym training?")) {
            GymExperienceLevel.entries.forEach { level ->
                QuizStatementOption(
                    title = level.title(lang),
                    subtitle = level.subtitle(lang),
                    selected = profile.experience == level,
                    onClick = { onSelectExperience(level) },
                    testTag = "wizard_exp_${level.wireValue}"
                )
            }
        }

        // 2. Goal Statements
        QuizSectionCard(title = lang.t("2. Fokus utama latihanmu?", "2. What is your primary training focus?")) {
            FitnessGoal.entries.forEach { goal ->
                QuizStatementOption(
                    title = goal.title(lang),
                    subtitle = goal.subtitle(lang),
                    selected = profile.goal == goal,
                    onClick = { onSelectGoal(goal) },
                    testTag = "wizard_goal_${goal.wireValue}"
                )
            }
        }

        // 3. Weekly Frequency & Preferred Days
        QuizSectionCard(title = lang.t("3. Pilih jumlah & hari latihan (min 2 hari)", "3. Pick training frequency & days (min 2)")) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (2..6).forEach { count ->
                    val selected = profile.preferredGymDays.size == count
                    IronPulseTonalSurface(
                        onClick = { onSelectFrequency(count) },
                        shape = RoundedCornerShape(10.dp),
                        baseColor = if (selected) tokens.accentColor else tokens.wellBg,
                        isAccent = selected,
                        border = BorderStroke(1.dp, if (selected) tokens.accentColor else tokens.surfaceBorderColor),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("wizard_freq_$count"),
                        visualModifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                            Text(
                                text = "${count}×",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selected) tokens.onAccentColor else tokens.palette.onSurface
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                DayKey.entries.forEach { day ->
                    val active = day in profile.preferredGymDays
                    IronPulseTonalSurface(
                        onClick = { onToggleDay(day) },
                        shape = RoundedCornerShape(10.dp),
                        baseColor = if (active) tokens.accentColor.copy(alpha = 0.24f) else tokens.wellBg,
                        isAccent = active,
                        border = BorderStroke(1.dp, if (active) tokens.accentColor else tokens.surfaceBorderColor),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("wizard_day_${day.key}"),
                        visualModifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = day.shortLabel(lang),
                                fontSize = 11.sp,
                                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (active) tokens.accentTextColor else tokens.mutedTextColor
                            )
                        }
                    }
                }
            }
        }

        // 4. Equipment Access
        QuizSectionCard(title = lang.t("4. Peralatan yang tersedia?", "4. What equipment do you have access to?")) {
            EquipmentAccessProfile.entries.forEach { eq ->
                QuizStatementOption(
                    title = eq.title(lang),
                    subtitle = eq.subtitle(lang),
                    selected = profile.equipmentAccess == eq,
                    onClick = { onSelectEquipment(eq) },
                    testTag = "wizard_eq_${eq.wireValue}"
                )
            }
        }
    }
}

@Composable
private fun QuizSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = tokens.palette.onSurface
        )
        content()
    }
}

@Composable
private fun QuizStatementOption(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val tokens = LocalIronPulseTokens.current
    IronPulseTonalSurface(
        onClick = onClick,
        shape = tokens.subtleCardShape,
        baseColor = if (selected) tokens.accentColor.copy(alpha = 0.18f) else tokens.wellBg,
        isAccent = selected,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) tokens.accentColor else tokens.subtleBorderColor
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        visualModifier = Modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ThemedIcon(
                icon = if (selected) IronPulseIcon.CHECK_CIRCLE else IronPulseIcon.SPARKLE,
                contentDescription = null,
                tint = if (selected) tokens.accentColor else tokens.mutedTextColor,
                size = 18.dp
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp,
                    color = tokens.mutedTextColor
                )
            }
        }
    }
}

@Composable
private fun WizardSchedulePlanStep(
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Plan Summary Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .ironGlassSurface(tokens, borderOverride = tokens.accentColor.copy(alpha = 0.55f))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                    text = "BMI ${String.format(Locale.US, "%.1f", plan.bmiValue)} · ${plan.weightMultiplierUsed}×",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurfaceVariant
                )
            }
            Text(
                text = plan.programName(lang),
                fontFamily = tokens.fontPack.displayFont,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = tokens.palette.onSurface,
                modifier = Modifier.testTag("wizard_recommended_program_title")
            )
            Text(
                text = plan.reason(lang),
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = tokens.mutedTextColor
            )
        }

        // Day Selector Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DayKey.entries.forEach { day ->
                val sched = schedules[day]
                val isGym = sched?.isGymDay == true
                val selected = day == selectedDay
                IronPulseTonalSurface(
                    onClick = { onSelectDay(day) },
                    shape = RoundedCornerShape(12.dp),
                    baseColor = when {
                        selected -> tokens.accentColor
                        isGym -> tokens.accentColor.copy(alpha = 0.14f)
                        else -> tokens.wellBg
                    },
                    isAccent = selected,
                    border = BorderStroke(
                        1.dp,
                        if (selected || isGym) tokens.accentColor.copy(alpha = 0.65f) else tokens.surfaceBorderColor
                    ),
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
                            color = if (selected) tokens.onAccentColor else tokens.palette.onSurface
                        )
                        Text(
                            text = if (isGym) "${sched?.exercises?.size ?: 0}" else "Rest",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = if (selected) tokens.onAccentColor.copy(alpha = 0.85f) else tokens.mutedTextColor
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
                    .ironGlassSurface(tokens)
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
                            text = "${selectedDay.label(lang)} · ${if (daySchedule.isGymDay) lang.t("Hari Latihan", "Training Day") else lang.t("Rest Day", "Rest Day")}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tokens.palette.onSurface
                        )
                        Text(
                            text = daySchedule.focusTitle,
                            fontSize = 12.sp,
                            color = tokens.accentTextColor,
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
                        shape = tokens.buttonShape,
                        border = BorderStroke(1.dp, tokens.accentColor.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("wizard_add_exercise_button")
                    ) {
                        ThemedIcon(IronPulseIcon.LIBRARY_ADD, null, tint = tokens.accentTextColor, size = 16.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = lang.t("Tambah / Pilih Gerakan Lain", "Add / Pick Another Exercise"),
                            fontWeight = FontWeight.Bold,
                            color = tokens.accentTextColor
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
            .ironTonalControl(tokens, tokens.subtleCardShape, tokens.wellBg, isAccent = false)
            .border(1.dp, tokens.subtleBorderColor, tokens.subtleCardShape)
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
                    color = tokens.palette.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${exercise.muscleGroup.label(lang)} · ${exercise.equipment}",
                    fontSize = 11.sp,
                    color = tokens.mutedTextColor
                )
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onRemove),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(IronPulseIcon.CLOSE, lang.t("Hapus", "Remove"), tint = tokens.mutedTextColor, size = 16.dp)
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
            .heightIn(min = 42.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(tokens.palette.surfaceContainer.copy(alpha = 0.72f))
            .border(1.dp, tokens.surfaceBorderColor.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onMinus),
            contentAlignment = Alignment.Center
        ) {
            ThemedIcon(IronPulseIcon.REMOVE, "-", tint = tokens.palette.onSurface, size = 14.dp)
        }
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = tokens.accentTextColor
        )
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onPlus),
            contentAlignment = Alignment.Center
        ) {
            ThemedIcon(IronPulseIcon.ADD, "+", tint = tokens.palette.onSurface, size = 14.dp)
        }
    }
}

@Composable
private fun WizardExercisePickerDialog(
    lang: AppLanguage,
    profile: BodyTrainingProfile,
    dayLabel: String,
    existingNames: Set<String>,
    onAddTemplate: (com.fathan.ironpulse.data.PresetExerciseTemplate) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    var query by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf<MuscleGroup?>(null) }

    val filtered = remember(query, selectedGroup, profile.equipmentAccess) {
        val normQ = query.trim().lowercase(Locale.ROOT)
        GymPresets.EXERCISE_LIBRARY.filter { tmpl ->
            (selectedGroup == null || tmpl.muscleGroup == selectedGroup) &&
                (normQ.isEmpty() || tmpl.name.lowercase(Locale.ROOT).contains(normQ) || tmpl.equipment.lowercase(Locale.ROOT).contains(normQ))
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .ironGlassSurface(tokens, elevated = true)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = lang.t("Pilih Gerakan ($dayLabel)", "Pick Exercise ($dayLabel)"),
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.palette.onSurface
                )
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(IronPulseIcon.CLOSE, lang.t("Tutup", "Close"), tint = tokens.mutedTextColor, size = 18.dp)
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(lang.t("Cari gerakan atau alat...", "Search movement or equipment..."), fontSize = 12.5.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val allSelected = selectedGroup == null
                IronPulseTonalSurface(
                    onClick = { selectedGroup = null },
                    shape = RoundedCornerShape(999.dp),
                    baseColor = if (allSelected) tokens.accentColor else tokens.wellBg,
                    isAccent = allSelected
                ) {
                    Text(
                        text = lang.t("Semua", "All"),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (allSelected) tokens.onAccentColor else tokens.palette.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                MuscleGroup.entries.forEach { mg ->
                    val sel = selectedGroup == mg
                    IronPulseTonalSurface(
                        onClick = { selectedGroup = mg },
                        shape = RoundedCornerShape(999.dp),
                        baseColor = if (sel) tokens.accentColor else tokens.wellBg,
                        isAccent = sel
                    ) {
                        Text(
                            text = mg.label(lang),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (sel) tokens.onAccentColor else tokens.palette.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.name }) { tmpl ->
                    val alreadyAdded = tmpl.name.lowercase(Locale.ROOT) in existingNames
                    val recKg = WorkoutRecommendationCalculator.computeRecommendedWeightKg(tmpl, profile)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(tokens.subtleCardShape)
                            .background(tokens.wellBg)
                            .border(1.dp, tokens.subtleBorderColor, tokens.subtleCardShape)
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
                                color = if (alreadyAdded) tokens.mutedTextColor else tokens.palette.onSurface
                            )
                            Text(
                                text = "${tmpl.muscleGroup.label(lang)} · ${tmpl.equipment}" +
                                    if (tmpl.usesWeight) " · ~${GymModelHelpers.formatWeight(recKg)} kg" else "",
                                fontSize = 11.sp,
                                color = tokens.mutedTextColor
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
