package com.fathan.ironpulse.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.AthleteGender
import com.fathan.ironpulse.model.BodyTrainingProfile
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.EquipmentAccessProfile
import com.fathan.ironpulse.model.FitnessGoal
import com.fathan.ironpulse.model.GymExperienceLevel
import com.fathan.ironpulse.model.JointComfortPreference
import com.fathan.ironpulse.model.MuscleGroup
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import java.util.Locale
import kotlin.math.roundToInt

@Composable
internal fun WizardGenderQuestion(
    lang: AppLanguage,
    selected: AthleteGender,
    onSelect: (AthleteGender) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AthleteGender.entries.forEach { option ->
            QuizStatementOption(
                title = option.title(lang),
                subtitle = option.subtitle(lang),
                selected = selected == option,
                onClick = { onSelect(option) },
                testTag = "wizard_gender_${option.wireValue}"
            )
        }
    }
}

@Composable
internal fun WizardAgeQuestion(
    lang: AppLanguage,
    ageYears: Int,
    onAgeChange: (Int) -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val safeAge = ageYears.coerceIn(14, 75)
    val ageHint = when {
        safeAge < 18 -> lang.t(
            "Rentang remaja: fokus teknik gerak sempurna & progresi beban aman.",
            "Teen range: prioritizes crisp form mastery & safe progressive overload."
        )
        safeAge <= 40 -> lang.t(
            "Rentang prima: kapasitas pemulihan & progres beban optimal.",
            "Prime range: optimal recovery capacity and progressive loading."
        )
        safeAge <= 55 -> lang.t(
            "Rentang dewasa aktif: kalibrasi beban stabil untuk menjaga konsistensi sendi.",
            "Active adult range: steady calibrated weights for long-term joint health."
        )
        else -> lang.t(
            "Rentang senior bugar: beban awal lembut & kontrol gerak terkendali.",
            "Fit senior range: gentle starting load and smooth controlled reps."
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PulseSliderMetricCard(
            title = lang.t("Usia Saat Ini", "Current Age"),
            value = safeAge.toFloat(),
            valueRange = 14f..75f,
            steps = 0,
            formattedValue = "$safeAge",
            unit = lang.t("tahun", "yrs"),
            onValueChange = { onAgeChange(it.roundToInt().coerceIn(14, 75)) },
            onMinus = { onAgeChange((safeAge - 1).coerceIn(14, 75)) },
            onPlus = { onAgeChange((safeAge + 1).coerceIn(14, 75)) },
            sliderTag = "wizard_age_slider",
            minusTag = "wizard_age_minus",
            plusTag = "wizard_age_plus",
            valueTag = "wizard_age_value"
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(tokens.adaptiveShape(16.dp))
                .background(Color(0xFF0E1525))
                .border(1.dp, tokens.accentColor.copy(alpha = 0.28f), tokens.adaptiveShape(16.dp))
                .padding(14.dp)
        ) {
            Text(
                text = ageHint,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = Color(0xFFB5C4DD)
            )
        }
    }
}

@Composable
internal fun WizardBodyMetricsQuestion(
    lang: AppLanguage,
    profile: BodyTrainingProfile,
    onHeightChange: (Double) -> Unit,
    onWeightChange: (Double) -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val heightCm = profile.safeHeightCm.roundToInt().coerceIn(130, 220)
    val weightKg = profile.safeWeightKg.roundToInt().coerceIn(35, 180)
    val bmiProgress by animateFloatAsState(
        targetValue = ((profile.bmi - 14.0) / 22.0).toFloat().coerceIn(0.05f, 1f),
        animationSpec = tween(if (tokens.performance.noAnimations) 0 else 240),
        label = "bmiGaugeBar"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PulseSliderMetricCard(
            title = lang.t("Tinggi Badan (TB)", "Body Height"),
            value = heightCm.toFloat(),
            valueRange = 130f..220f,
            steps = 0,
            formattedValue = "$heightCm",
            unit = "cm",
            onValueChange = { onHeightChange(it.roundToInt().coerceIn(130, 220).toDouble()) },
            onMinus = { onHeightChange((heightCm - 1).coerceIn(130, 220).toDouble()) },
            onPlus = { onHeightChange((heightCm + 1).coerceIn(130, 220).toDouble()) },
            sliderTag = "wizard_height_slider",
            minusTag = "wizard_height_minus",
            plusTag = "wizard_height_plus",
            valueTag = "wizard_height_value"
        )

        PulseSliderMetricCard(
            title = lang.t("Berat Badan (BB)", "Body Weight"),
            value = weightKg.toFloat(),
            valueRange = 35f..180f,
            steps = 0,
            formattedValue = "$weightKg",
            unit = "kg",
            onValueChange = { onWeightChange(it.roundToInt().coerceIn(35, 180).toDouble()) },
            onMinus = { onWeightChange((weightKg - 1).coerceIn(35, 180).toDouble()) },
            onPlus = { onWeightChange((weightKg + 1).coerceIn(35, 180).toDouble()) },
            sliderTag = "wizard_weight_slider",
            minusTag = "wizard_weight_minus",
            plusTag = "wizard_weight_plus",
            valueTag = "wizard_weight_value"
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(tokens.adaptiveShape(18.dp))
                .background(Color(0xFF0E1525))
                .border(1.dp, Color(0xFF25324E), tokens.adaptiveShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = lang.t("Indeks Massa Tubuh (BMI)", "Body Mass Index (BMI)"),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF9FB0CC)
                )
                Text(
                    text = String.format(Locale.US, "%.1f", profile.bmi),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.accentColor,
                    modifier = Modifier.testTag("wizard_bmi_value")
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(tokens.adaptiveShape(999.dp))
                    .background(Color(0xFF1A2338))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(bmiProgress)
                        .height(8.dp)
                        .clip(tokens.adaptiveShape(999.dp))
                        .background(tokens.accentColor)
                )
            }
            Text(
                text = profile.bmiCategory(lang),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF2F6FF)
            )
        }
    }
}

@Composable
internal fun WizardExperienceQuestion(
    lang: AppLanguage,
    selected: GymExperienceLevel,
    onSelect: (GymExperienceLevel) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        GymExperienceLevel.entries.forEach { level ->
            QuizStatementOption(
                title = level.title(lang),
                subtitle = level.subtitle(lang),
                selected = selected == level,
                onClick = { onSelect(level) },
                testTag = "wizard_exp_${level.wireValue}"
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WizardGoalAndMusclesQuestion(
    lang: AppLanguage,
    selectedGoal: FitnessGoal,
    selectedMuscles: Set<MuscleGroup>,
    onSelectGoal: (FitnessGoal) -> Unit,
    onToggleMuscle: (MuscleGroup) -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FitnessGoal.entries.forEach { goal ->
            QuizStatementOption(
                title = goal.title(lang),
                subtitle = goal.subtitle(lang),
                selected = selectedGoal == goal,
                onClick = { onSelectGoal(goal) },
                testTag = "wizard_goal_${goal.wireValue}"
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(tokens.adaptiveShape(18.dp))
                .background(Color(0xFF0E1525))
                .border(1.dp, Color(0xFF25324E), tokens.adaptiveShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = lang.t(
                    "Area otot favorit untuk diprioritaskan (opsional, pilih 1–3):",
                    "Favorite muscle focus to prioritize (optional, pick 1–3):"
                ),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF2F6FF)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MuscleGroup.entries.forEach { mg ->
                    val active = mg in selectedMuscles
                    IronPulseTonalSurface(
                        onClick = { onToggleMuscle(mg) },
                        shape = tokens.adaptiveShape(999.dp),
                        baseColor = if (active) tokens.accentColor.copy(alpha = 0.24f) else Color(0xFF151E33),
                        isAccent = active,
                        border = BorderStroke(
                            1.dp,
                            if (active) tokens.accentColor else Color(0xFF2B3856)
                        ),
                        modifier = Modifier.testTag("wizard_focus_${mg.name}"),
                        visualModifier = Modifier.heightIn(min = 42.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (active) {
                                ThemedIcon(IronPulseIcon.CHECK_CIRCLE, null, tint = tokens.accentColor, size = 15.dp)
                            }
                            Text(
                                text = mg.label(lang),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) tokens.accentColor else Color(0xFFD5E0F5)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun WizardEquipmentAndDaysQuestion(
    lang: AppLanguage,
    profile: BodyTrainingProfile,
    onSelectEquipment: (EquipmentAccessProfile) -> Unit,
    onSelectFrequency: (Int) -> Unit,
    onToggleDay: (DayKey) -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        EquipmentAccessProfile.entries.forEach { eq ->
            QuizStatementOption(
                title = eq.title(lang),
                subtitle = eq.subtitle(lang),
                selected = profile.equipmentAccess == eq,
                onClick = { onSelectEquipment(eq) },
                testTag = "wizard_eq_${eq.wireValue}"
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(tokens.adaptiveShape(18.dp))
                .background(Color(0xFF0E1525))
                .border(1.dp, Color(0xFF25324E), tokens.adaptiveShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = lang.t(
                    "Frekuensi & hari latihan per minggu (min 2 hari):",
                    "Training days per week (min 2 days):"
                ),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF2F6FF)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (2..6).forEach { count ->
                    val selected = profile.preferredGymDays.size == count
                    IronPulseTonalSurface(
                        onClick = { onSelectFrequency(count) },
                        shape = tokens.adaptiveShape(12.dp),
                        baseColor = if (selected) tokens.accentColor else Color(0xFF151E33),
                        isAccent = selected,
                        border = BorderStroke(1.dp, if (selected) tokens.accentColor else Color(0xFF2B3856)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("wizard_freq_$count"),
                        visualModifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                            Text(
                                text = "${count}×",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selected) tokens.onAccentColor else Color(0xFFEBF1FF)
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = Color(0xFF212C45))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                DayKey.entries.forEach { day ->
                    val active = day in profile.preferredGymDays
                    IronPulseTonalSurface(
                        onClick = { onToggleDay(day) },
                        shape = tokens.adaptiveShape(10.dp),
                        baseColor = if (active) tokens.accentColor.copy(alpha = 0.24f) else Color(0xFF151E33),
                        isAccent = active,
                        border = BorderStroke(1.dp, if (active) tokens.accentColor else Color(0xFF2B3856)),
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
                                color = if (active) tokens.accentColor else Color(0xFF8FA1BF)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun WizardJointComfortQuestion(
    lang: AppLanguage,
    selected: JointComfortPreference,
    onSelect: (JointComfortPreference) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        JointComfortPreference.entries.forEach { pref ->
            QuizStatementOption(
                title = pref.title(lang),
                subtitle = pref.subtitle(lang),
                selected = selected == pref,
                onClick = { onSelect(pref) },
                testTag = "wizard_joint_${pref.wireValue}"
            )
        }
    }
}

@Composable
internal fun PulseSliderMetricCard(
    title: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    formattedValue: String,
    unit: String,
    onValueChange: (Float) -> Unit,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    sliderTag: String,
    minusTag: String,
    plusTag: String,
    valueTag: String
) {
    val tokens = LocalIronPulseTokens.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(tokens.adaptiveShape(20.dp))
            .background(Color(0xFF0E1525))
            .border(1.dp, Color(0xFF25324E), tokens.adaptiveShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = title,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFB5C4DD)
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = formattedValue,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFF6F9FF),
                    modifier = Modifier.testTag(valueTag)
                )
                Text(
                    text = unit,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.accentColor,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IronPulseTonalSurface(
                onClick = onMinus,
                shape = tokens.adaptiveShape(14.dp),
                baseColor = Color(0xFF162036),
                border = BorderStroke(1.dp, Color(0xFF2F3E60)),
                modifier = Modifier.testTag(minusTag),
                visualModifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    ThemedIcon(IronPulseIcon.REMOVE, contentDescription = "-", tint = Color(0xFFF2F6FF), size = 18.dp)
                }
            }

            Slider(
                value = value.coerceIn(valueRange.start, valueRange.endInclusive),
                onValueChange = onValueChange,
                valueRange = valueRange,
                steps = steps,
                colors = SliderDefaults.colors(
                    thumbColor = tokens.accentColor,
                    activeTrackColor = tokens.accentColor,
                    inactiveTrackColor = Color(0xFF222E48),
                    activeTickColor = Color.Transparent,
                    inactiveTickColor = Color.Transparent
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag(sliderTag)
            )

            IronPulseTonalSurface(
                onClick = onPlus,
                shape = tokens.adaptiveShape(14.dp),
                baseColor = Color(0xFF162036),
                border = BorderStroke(1.dp, Color(0xFF2F3E60)),
                modifier = Modifier.testTag(plusTag),
                visualModifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    ThemedIcon(IronPulseIcon.ADD, contentDescription = "+", tint = Color(0xFFF2F6FF), size = 18.dp)
                }
            }
        }
    }
}

@Composable
internal fun QuizStatementOption(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val tokens = LocalIronPulseTokens.current
    IronPulseTonalSurface(
        onClick = onClick,
        shape = tokens.adaptiveShape(18.dp),
        baseColor = if (selected) tokens.accentColor.copy(alpha = 0.20f) else Color(0xFF0E1525),
        isAccent = selected,
        border = BorderStroke(
            width = if (selected) 1.6.dp else 1.dp,
            color = if (selected) tokens.accentColor else Color(0xFF25324E)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        visualModifier = Modifier.defaultMinSize(minHeight = 56.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ThemedIcon(
                icon = if (selected) IronPulseIcon.CHECK_CIRCLE else IronPulseIcon.SPARKLE,
                contentDescription = null,
                tint = if (selected) tokens.accentColor else Color(0xFF7D90B2),
                size = 20.dp
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF4F7FF)
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = Color(0xFFA2B2CE)
                )
            }
        }
    }
}
