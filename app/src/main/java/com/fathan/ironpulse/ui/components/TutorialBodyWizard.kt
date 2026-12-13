package com.fathan.ironpulse.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.BodyTrainingProfile
import com.fathan.ironpulse.model.CalculatedProgramPlan
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.DaySchedule
import com.fathan.ironpulse.model.MascotMood
import com.fathan.ironpulse.model.TimePhasePose
import com.fathan.ironpulse.model.WorkoutRecommendationCalculator
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseOutlinedButton
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.viewmodel.MascotEyeState
import com.fathan.ironpulse.ui.viewmodel.MascotUiState
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

private enum class WizardSubStep(
    val pose: TimePhasePose,
    val mood: MascotMood
) {
    Q1_GENDER(TimePhasePose.SPARKLE, MascotMood.WELCOME),
    Q2_AGE(TimePhasePose.CURIOUS, MascotMood.READY),
    Q3_BODY_METRICS(TimePhasePose.PERK, MascotMood.READY),
    Q4_EXPERIENCE(TimePhasePose.FLEX, MascotMood.READY),
    Q5_GOAL_MUSCLES(TimePhasePose.SHADES, MascotMood.READY),
    Q6_EQUIPMENT_DAYS(TimePhasePose.SALUTE, MascotMood.READY),
    Q7_JOINT_COMFORT(TimePhasePose.MUSIC, MascotMood.READY),
    RESULTS(TimePhasePose.SPARKLE, MascotMood.CELEBRATE)
}

@Composable
fun TutorialBodyWizard(
    userName: String,
    userId: String,
    initialProfile: BodyTrainingProfile,
    mascot: MascotUiState,
    mascotEyeFlow: StateFlow<MascotEyeState>?,
    pulseScale: Float,
    standaloneMode: Boolean = false,
    onSelectLanguage: (AppLanguage) -> Unit,
    onTapPulse: () -> Unit,
    onRequestSkipAll: () -> Unit,
    onSkipWizardToTour: () -> Unit,
    onApplyAndStartTour: (CalculatedProgramPlan, Map<DayKey, DaySchedule>) -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations

    var subStep by remember { mutableStateOf(WizardSubStep.Q1_GENDER) }
    var workingProfile by remember(initialProfile) { mutableStateOf(initialProfile) }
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

    val questionMascot = remember(mascot, subStep) {
        mascot.copy(
            mood = subStep.mood,
            urgentMood = if (subStep == WizardSubStep.RESULTS) MascotMood.CELEBRATE else null,
            activeTimePose = subStep.pose
        )
    }

    val totalQuestions = 7
    val stepTitle = when (subStep) {
        WizardSubStep.Q1_GENDER -> lang.t(
            "Hai $friendlyName! Biar hitungan beban awalmu akurat, profil gender mana yang paling sesuai?",
            "Hey $friendlyName! To calibrate your starting loads accurately, which gender baseline fits you best?"
        )
        WizardSubStep.Q2_AGE -> lang.t(
            "Oke, sekarang geser slider usia kamu saat ini ya!",
            "Got it! Slide to set your current age for safer recovery pacing."
        )
        WizardSubStep.Q3_BODY_METRICS -> lang.t(
            "Berapa tinggi badan & berat badanmu? Geser slider atau pakai tombol - / + biar pas.",
            "What are your current height & weight? Use the sliders or - / + buttons for precision."
        )
        WizardSubStep.Q4_EXPERIENCE -> lang.t(
            "Apakah kamu pernah nge-gym sebelumnya? Pulse akan menyesuaikan kompleksitas gerakan & bebanmu.",
            "Have you trained at a gym before? Pulse will scale movement complexity & working loads."
        )
        WizardSubStep.Q5_GOAL_MUSCLES -> lang.t(
            "Apa target utamamu & area otot mana yang paling ingin kamu fokuskan?",
            "What is your main goal, and which muscle groups would you love to emphasize?"
        )
        WizardSubStep.Q6_EQUIPMENT_DAYS -> lang.t(
            "Alat apa yang tersedia & berapa hari per minggu kamu siap latihan?",
            "What equipment can you access & how many days per week can you train?"
        )
        WizardSubStep.Q7_JOINT_COMFORT -> lang.t(
            "Terakhir! Bagaimana kondisi sendi lutut/punggungmu & gaya beban awal yang paling nyaman?",
            "Last question! How do your knees/back feel, and how light should we start?"
        )
        WizardSubStep.RESULTS -> lang.t(
            "Beres, $friendlyName! Ini split latihan, alat, & target beban kg yang paling pas buatmu.",
            "All set, $friendlyName! Here are your personalized split, tools, and target kg loads."
        )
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
                .padding(vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top bar: 7-question progress + ID/EN toggle + Skip/Close pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    repeat(totalQuestions) { idx ->
                        val active = idx <= subStep.ordinal
                        val current = idx == subStep.ordinal
                        val pillWidth by animateDpAsState(
                            targetValue = if (current) 22.dp else 11.dp,
                            animationSpec = tween(if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                            label = "wizStepWidth_$idx"
                        )
                        val pillColor by animateColorAsState(
                            targetValue = if (active) tokens.accentColor else Color(0xFF283552),
                            animationSpec = tween(if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                            label = "wizStepColor_$idx"
                        )
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(pillWidth)
                                .clip(tokens.adaptiveShape(999.dp))
                                .background(pillColor)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (subStep == WizardSubStep.RESULTS) {
                            lang.t("HASIL", "PLAN")
                        } else {
                            "${subStep.ordinal + 1}/$totalQuestions"
                        },
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.accentColor,
                        modifier = Modifier.testTag("wizard_step_counter")
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        Triple(AppLanguage.ID, "ID", "pulse_tutorial_lang_id"),
                        Triple(AppLanguage.EN, "EN", "pulse_tutorial_lang_en")
                    ).forEach { (option, shortCode, tag) ->
                        val selected = lang == option
                        Box(
                            modifier = Modifier
                                .clip(tokens.adaptiveShape(999.dp))
                                .background(
                                    if (selected) tokens.accentColor.copy(alpha = 0.22f)
                                    else Color(0xFF131B2E)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (selected) tokens.accentColor else Color(0xFF2A3654),
                                    shape = tokens.adaptiveShape(999.dp)
                                )
                                .clickable { onSelectLanguage(option) }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                                .testTag(tag),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = shortCode,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) tokens.accentColor else Color(0xFFAEC0DE)
                            )
                        }
                    }

                    IronPulseTonalSurface(
                        onClick = onRequestSkipAll,
                        shape = tokens.adaptiveShape(999.dp),
                        baseColor = Color(0xFF131B2E),
                        border = BorderStroke(1.dp, Color(0xFF2A3654)),
                        modifier = Modifier.testTag("pulse_tutorial_skip_button"),
                        visualModifier = Modifier.heightIn(min = 38.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (standaloneMode) lang.t("Tutup", "Close") else lang.t("Lewati", "Skip"),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFBAC8E0)
                            )
                        }
                    }
                }
            }

            // Conversational Mascot Asking the Question
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("wizard_mascot_question_bubble"),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 4.dp)
                        .graphicsLayer {
                            scaleX = pulseScale
                            scaleY = pulseScale
                        }
                        .clip(CircleShape)
                        .clickable(onClick = onTapPulse)
                        .testTag("pulse_tutorial_mascot")
                ) {
                    MascotOrbFace(
                        mascot = questionMascot,
                        eyeStateFlow = mascotEyeFlow,
                        size = 62.dp,
                        animActive = true
                    )
                }

                // Speech Tail + Conversational Card
                val bubbleFill = Color(0xFF0F172A)
                val bubbleBorder = tokens.accentColor.copy(alpha = 0.55f)
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Canvas(
                        modifier = Modifier
                            .padding(bottom = 18.dp)
                            .size(width = 9.dp, height = 14.dp)
                    ) {
                        val path = Path().apply {
                            moveTo(0f, size.height * 0.5f)
                            lineTo(size.width, 0f)
                            lineTo(size.width, size.height)
                            close()
                        }
                        drawPath(path, color = bubbleFill)
                        drawLine(bubbleBorder, Offset(0f, size.height * 0.5f), Offset(size.width, 0f), strokeWidth = 1.2.dp.toPx())
                        drawLine(bubbleBorder, Offset(0f, size.height * 0.5f), Offset(size.width, size.height), strokeWidth = 1.2.dp.toPx())
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(tokens.adaptiveShape(18.dp))
                            .background(bubbleFill)
                            .border(1.2.dp, bubbleBorder, tokens.adaptiveShape(18.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (subStep == WizardSubStep.RESULTS) {
                                lang.t("PULSE · REKOMENDASI PERSONAL", "PULSE · PERSONAL PLAN")
                            } else {
                                lang.t("PULSE BERTANYA · PERTANYAAN ${subStep.ordinal + 1}", "PULSE ASKS · QUESTION ${subStep.ordinal + 1}")
                            },
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.accentColor
                        )
                        Text(
                            text = stepTitle,
                            fontSize = 14.sp,
                            lineHeight = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF4F7FF)
                        )
                    }
                }
            }

            // Main Single-Question / Results Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = subStep,
                    transitionSpec = {
                        if (noAnim) {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        } else {
                            val forward = targetState.ordinal >= initialState.ordinal
                            val inShift = if (forward) { w: Int -> w / 5 } else { w: Int -> -w / 5 }
                            val outShift = if (forward) { w: Int -> -w / 6 } else { w: Int -> w / 6 }
                            (fadeIn(tween(220)) + slideInHorizontally(tween(240), inShift)) togetherWith
                                (fadeOut(tween(150)) + slideOutHorizontally(tween(180), outShift))
                        }
                    },
                    label = "wizardQuestionStep"
                ) { activeSub ->
                    Box(
                        modifier = if (activeSub == WizardSubStep.RESULTS) {
                            Modifier.fillMaxSize()
                        } else {
                            Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp)
                        }
                    ) {
                        when (activeSub) {
                            WizardSubStep.Q1_GENDER -> WizardGenderQuestion(
                                lang = lang,
                                selected = workingProfile.gender,
                                onSelect = { workingProfile = workingProfile.copy(gender = it) }
                            )

                        WizardSubStep.Q2_AGE -> WizardAgeQuestion(
                            lang = lang,
                            ageYears = workingProfile.ageYears,
                            onAgeChange = { workingProfile = workingProfile.copy(ageYears = it) }
                        )

                        WizardSubStep.Q3_BODY_METRICS -> WizardBodyMetricsQuestion(
                            lang = lang,
                            profile = workingProfile,
                            onHeightChange = { workingProfile = workingProfile.copy(heightCm = it) },
                            onWeightChange = { workingProfile = workingProfile.copy(weightKg = it) }
                        )

                        WizardSubStep.Q4_EXPERIENCE -> WizardExperienceQuestion(
                            lang = lang,
                            selected = workingProfile.experience,
                            onSelect = { exp ->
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
                            }
                        )

                        WizardSubStep.Q5_GOAL_MUSCLES -> WizardGoalAndMusclesQuestion(
                            lang = lang,
                            selectedGoal = workingProfile.goal,
                            selectedMuscles = workingProfile.focusMuscles,
                            onSelectGoal = { workingProfile = workingProfile.copy(goal = it) },
                            onToggleMuscle = { mg ->
                                val next = workingProfile.focusMuscles.toMutableSet()
                                if (mg in next) {
                                    next.remove(mg)
                                } else if (next.size < 3) {
                                    next.add(mg)
                                }
                                workingProfile = workingProfile.copy(focusMuscles = next)
                            }
                        )

                        WizardSubStep.Q6_EQUIPMENT_DAYS -> WizardEquipmentAndDaysQuestion(
                            lang = lang,
                            profile = workingProfile,
                            onSelectEquipment = { workingProfile = workingProfile.copy(equipmentAccess = it) },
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
                                if (day in cur && cur.size > 2) cur.remove(day) else cur.add(day)
                                workingProfile = workingProfile.copy(
                                    preferredGymDays = cur,
                                    weeklyFrequency = cur.size.coerceIn(2, 6)
                                )
                            }
                        )

                        WizardSubStep.Q7_JOINT_COMFORT -> WizardJointComfortQuestion(
                            lang = lang,
                            selected = workingProfile.jointComfort,
                            onSelect = { workingProfile = workingProfile.copy(jointComfort = it) }
                        )

                        WizardSubStep.RESULTS -> WizardSchedulePlanStep(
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
            }

            // Sticky Bottom Navigation Dock
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(tokens.adaptiveShape(20.dp))
                    .background(Color(0xFF0E1525))
                    .border(1.dp, Color(0xFF25324E), tokens.adaptiveShape(20.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (subStep != WizardSubStep.Q1_GENDER) {
                        IronPulseOutlinedButton(
                            onClick = {
                                val entries = WizardSubStep.entries
                                subStep = entries[(subStep.ordinal - 1).coerceAtLeast(0)]
                            },
                            shape = tokens.adaptiveShape(14.dp),
                            border = BorderStroke(1.dp, Color(0xFF334366)),
                            modifier = Modifier
                                .weight(0.42f)
                                .height(50.dp)
                                .testTag("wizard_back_button")
                        ) {
                            Text(
                                text = lang.t("Kembali", "Back"),
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFE6EEFF)
                            )
                        }
                    }

                    IronPulseButton(
                        onClick = {
                            if (subStep == WizardSubStep.RESULTS) {
                                onApplyAndStartTour(calculatedPlan, editableSchedules)
                            } else {
                                val nextStep = WizardSubStep.entries[subStep.ordinal + 1]
                                if (nextStep == WizardSubStep.RESULTS) {
                                    selectedPlanDay = DayKey.entries.firstOrNull {
                                        it in workingProfile.preferredGymDays
                                    } ?: DayKey.MON
                                }
                                subStep = nextStep
                            }
                        },
                        shape = tokens.adaptiveShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.accentColor,
                            contentColor = tokens.onAccentColor
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag(
                                if (subStep == WizardSubStep.RESULTS) {
                                    "wizard_apply_schedule_button"
                                } else {
                                    "wizard_next_button"
                                }
                            )
                    ) {
                        Text(
                            text = when (subStep) {
                                WizardSubStep.Q7_JOINT_COMFORT -> lang.t(
                                    "Hitung Gerakan & Alat",
                                    "Calculate Plan & Tools"
                                )
                                WizardSubStep.RESULTS -> if (standaloneMode) {
                                    lang.t("Simpan Jadwal Baru", "Save New Schedule")
                                } else {
                                    lang.t("Terapkan & Mulai Tur", "Apply Plan & Start Tour")
                                }
                                else -> lang.t("Lanjut", "Next")
                            },
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                if (!standaloneMode && (subStep == WizardSubStep.Q1_GENDER || subStep == WizardSubStep.RESULTS)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 36.dp)
                            .clip(tokens.adaptiveShape(10.dp))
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
                            color = tokens.accentColor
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
