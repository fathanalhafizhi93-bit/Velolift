package com.fathan.ironpulse.model

import androidx.compose.runtime.Immutable
import com.fathan.ironpulse.data.GymPresets
import com.fathan.ironpulse.data.PresetExerciseTemplate
import com.fathan.ironpulse.data.ProgramTemplatePresets
import kotlin.math.pow
import kotlin.math.roundToInt

enum class AthleteGender(
    val wireValue: String,
    val titleId: String,
    val titleEn: String,
    val subtitleId: String,
    val subtitleEn: String,
    val loadFactor: Double
) {
    MALE(
        wireValue = "male",
        titleId = "Pria",
        titleEn = "Male",
        subtitleId = "Baseline kekuatan tubuh atas & bawah standar pria.",
        subtitleEn = "Standard male upper & lower body baseline strength ratio.",
        loadFactor = 1.0
    ),
    FEMALE(
        wireValue = "female",
        titleId = "Wanita",
        titleEn = "Female",
        subtitleId = "Kalibrasi beban awal tubuh atas lebih presisi & progresif untuk kaki/glutes.",
        subtitleEn = "Calibrated upper-body starting weights & balanced lower/glute progression.",
        loadFactor = 0.74
    ),
    NEUTRAL(
        wireValue = "neutral",
        titleId = "Pilih Netral",
        titleEn = "Prefer Neutral",
        subtitleId = "Menggunakan baseline aman seimbang untuk semua postur tubuh.",
        subtitleEn = "Uses a balanced, conservative baseline suitable for any frame.",
        loadFactor = 0.88
    );

    fun title(lang: AppLanguage): String = lang.t(titleId, titleEn)
    fun subtitle(lang: AppLanguage): String = lang.t(subtitleId, subtitleEn)

    companion object {
        fun fromWire(raw: String?): AthleteGender =
            entries.firstOrNull { it.wireValue == raw } ?: NEUTRAL
    }
}

enum class JointComfortPreference(
    val wireValue: String,
    val titleId: String,
    val titleEn: String,
    val subtitleId: String,
    val subtitleEn: String,
    val loadFactor: Double
) {
    STANDARD(
        wireValue = "standard",
        titleId = "Sendi Sehat · Beban Progresif",
        titleEn = "Healthy Joints · Progressive",
        subtitleId = "Semua gerakan bebas (squat barbel, deadlift, press) dengan beban optimal.",
        subtitleEn = "All free-weight & machine lifts included at full recommended loads.",
        loadFactor = 1.0
    ),
    JOINT_FRIENDLY(
        wireValue = "joint_friendly",
        titleId = "Ramah Sendi (Lutut / Punggung)",
        titleEn = "Joint-Friendly (Knees / Back)",
        subtitleId = "Memprioritaskan gerakan mesin/dumbbell stabil yang minim tekanan tulang belakang & lutut.",
        subtitleEn = "Prioritizes stable machines & controlled dumbbell paths gentle on knees and spine.",
        loadFactor = 0.86
    ),
    LIGHT_TECHNIQUE(
        wireValue = "light_technique",
        titleId = "Beban Awal Ringan · Fokus Teknik",
        titleEn = "Light Start · Form First",
        subtitleId = "Mulai lebih ringan sekitar 25% untuk membangun kontrol gerak & mencegah pegal ekstrem.",
        subtitleEn = "Starts ~25% lighter to build crisp movement control and steady confidence.",
        loadFactor = 0.72
    );

    fun title(lang: AppLanguage): String = lang.t(titleId, titleEn)
    fun subtitle(lang: AppLanguage): String = lang.t(subtitleId, subtitleEn)

    companion object {
        fun fromWire(raw: String?): JointComfortPreference =
            entries.firstOrNull { it.wireValue == raw } ?: STANDARD
    }
}

enum class GymExperienceLevel(
    val wireValue: String,
    val titleId: String,
    val titleEn: String,
    val subtitleId: String,
    val subtitleEn: String,
    val strengthFactor: Double
) {
    BEGINNER(
        wireValue = "beginner",
        titleId = "Belum Pernah / Pemula (< 3 Bln)",
        titleEn = "Never / Beginner (< 3 mos)",
        subtitleId = "Fokus teknik gerak dasar, beban aman & konsistensi 3–4 hari/minggu.",
        subtitleEn = "Focus on form fundamentals, safe starting loads & steady 3–4 day rhythm.",
        strengthFactor = 0.62
    ),
    INTERMEDIATE(
        wireValue = "intermediate",
        titleId = "Rutin Nge-Gym (3–12 Bln)",
        titleEn = "Intermediate (3–12 mos)",
        subtitleId = "Sudah terbiasa dengan compound lift dan siap progressive overload terstruktur.",
        subtitleEn = "Comfortable with compound lifts and ready for structured overload.",
        strengthFactor = 0.96
    ),
    EXPERIENCED(
        wireValue = "experienced",
        titleId = "Sudah Sering (> 1 Tahun)",
        titleEn = "Experienced (> 1 yr)",
        subtitleId = "Beban awal lebih menantang dengan volume split PPL / Upper-Lower penuh.",
        subtitleEn = "Higher starting working weights across full PPL / Upper-Lower splits.",
        strengthFactor = 1.28
    );

    fun title(lang: AppLanguage): String = lang.t(titleId, titleEn)
    fun subtitle(lang: AppLanguage): String = lang.t(subtitleId, subtitleEn)

    companion object {
        fun fromWire(raw: String?): GymExperienceLevel =
            entries.firstOrNull { it.wireValue == raw } ?: BEGINNER
    }
}

enum class FitnessGoal(
    val wireValue: String,
    val titleId: String,
    val titleEn: String,
    val subtitleId: String,
    val subtitleEn: String,
    val loadFactor: Double,
    val compoundReps: String,
    val isoReps: String,
    val compoundSetsDelta: Int,
    val restModifierSeconds: Int
) {
    MUSCLE_HYPERTROPHY(
        wireValue = "hypertrophy",
        titleId = "Bangun Massa Otot",
        titleEn = "Build Muscle Mass",
        subtitleId = "Rentang 8–12 repetisi seimbang untuk volume dan hipertrofi optimal.",
        subtitleEn = "Balanced 8–12 rep ranges tuned for muscular hypertrophy.",
        loadFactor = 1.0,
        compoundReps = "8-10",
        isoReps = "10-12",
        compoundSetsDelta = 0,
        restModifierSeconds = 0
    ),
    STRENGTH(
        wireValue = "strength",
        titleId = "Kekuatan Maksimal",
        titleEn = "Max Strength",
        subtitleId = "Beban lebih berat, repetisi 5–6 lebih padat & jeda pemulihan ekstra.",
        subtitleEn = "Heavier working loads, crisp 5–6 rep sets & longer recovery.",
        loadFactor = 1.12,
        compoundReps = "5-6",
        isoReps = "8-10",
        compoundSetsDelta = 1,
        restModifierSeconds = 30
    ),
    FAT_LOSS_RECOMP(
        wireValue = "recomp",
        titleId = "Bakar Lemak & Bentuk Badan",
        titleEn = "Lean Recomp & Tone",
        subtitleId = "Tempo dinamis 12–15 repetisi + kardio terpadu dengan istirahat ringkas.",
        subtitleEn = "Energetic 12–15 rep cadence + conditioning with brisk rests.",
        loadFactor = 0.85,
        compoundReps = "10-12",
        isoReps = "12-15",
        compoundSetsDelta = 0,
        restModifierSeconds = -15
    );

    fun title(lang: AppLanguage): String = lang.t(titleId, titleEn)
    fun subtitle(lang: AppLanguage): String = lang.t(subtitleId, subtitleEn)

    companion object {
        fun fromWire(raw: String?): FitnessGoal =
            entries.firstOrNull { it.wireValue == raw } ?: MUSCLE_HYPERTROPHY
    }
}

enum class EquipmentAccessProfile(
    val wireValue: String,
    val titleId: String,
    val titleEn: String,
    val subtitleId: String,
    val subtitleEn: String
) {
    FULL_GYM(
        wireValue = "full_gym",
        titleId = "Gym Lengkap",
        titleEn = "Full Commercial Gym",
        subtitleId = "Barbel, dumbbell, kabel, dan berbagai mesin lengkap.",
        subtitleEn = "Barbells, dumbbells, cables, and full selectorized machines."
    ),
    DUMBBELL_HOME(
        wireValue = "dumbbell_home",
        titleId = "Dumbbell & Bench",
        titleEn = "Dumbbell & Bench",
        subtitleId = "Latihan efektif di rumah/studio dengan dumbbell & beban tubuh.",
        subtitleEn = "Effective home/studio routine built around dumbbells & bodyweight."
    ),
    BODYWEIGHT_ONLY(
        wireValue = "bodyweight",
        titleId = "Tanpa Alat / Calisthenics",
        titleEn = "Bodyweight / Calisthenics",
        subtitleId = "Gerakan fungsional bebas alat, pull-up bar, dan penguatan core.",
        subtitleEn = "Equipment-free functional progressions, pull-ups, and core."
    );

    fun title(lang: AppLanguage): String = lang.t(titleId, titleEn)
    fun subtitle(lang: AppLanguage): String = lang.t(subtitleId, subtitleEn)

    companion object {
        fun fromWire(raw: String?): EquipmentAccessProfile =
            entries.firstOrNull { it.wireValue == raw } ?: FULL_GYM
    }
}

@Immutable
data class BodyTrainingProfile(
    val weightKg: Double = 68.0,
    val heightCm: Double = 172.0,
    val experience: GymExperienceLevel = GymExperienceLevel.BEGINNER,
    val goal: FitnessGoal = FitnessGoal.MUSCLE_HYPERTROPHY,
    val weeklyFrequency: Int = 4,
    val preferredGymDays: Set<DayKey> = WorkoutRecommendationCalculator.defaultDaysForFrequency(4),
    val equipmentAccess: EquipmentAccessProfile = EquipmentAccessProfile.FULL_GYM,
    val isConfigured: Boolean = false,
    val gender: AthleteGender = AthleteGender.NEUTRAL,
    val ageYears: Int = 24,
    val focusMuscles: Set<MuscleGroup> = emptySet(),
    val jointComfort: JointComfortPreference = JointComfortPreference.STANDARD
) {
    val safeWeightKg: Double get() = weightKg.coerceIn(30.0, 220.0)
    val safeHeightCm: Double get() = heightCm.coerceIn(120.0, 230.0)
    val safeAgeYears: Int get() = ageYears.coerceIn(14, 75)
    val bmi: Double get() = WorkoutRecommendationCalculator.computeBmi(safeWeightKg, safeHeightCm)

    fun bmiCategory(lang: AppLanguage): String = when {
        bmi < 18.5 -> lang.t("Kurus (Surplus Kalori Disarankan)", "Underweight (Lean Surplus)")
        bmi < 25.0 -> lang.t("Ideal & Proporsional", "Healthy / Balanced")
        bmi < 30.0 -> lang.t("Sedikit Berisi (Fokus Recomp)", "Slightly Over (Recomp Focus)")
        else -> lang.t("Obesitas (Defisit + Low Impact)", "High BMI (Steady Conditioning)")
    }
}

@Immutable
data class CalculatedProgramPlan(
    val profile: BodyTrainingProfile,
    val programId: String,
    val programNameId: String,
    val programNameEn: String,
    val splitTagId: String,
    val splitTagEn: String,
    val reasonId: String,
    val reasonEn: String,
    val bmiValue: Double,
    val weightMultiplierUsed: Double,
    val gymDays: Set<DayKey>,
    val schedules: Map<DayKey, DaySchedule>
) {
    fun programName(lang: AppLanguage): String = lang.t(programNameId, programNameEn)
    fun splitTag(lang: AppLanguage): String = lang.t(splitTagId, splitTagEn)
    fun reason(lang: AppLanguage): String = lang.t(reasonId, reasonEn)
    fun recommendedToolsText(lang: AppLanguage): String {
        val eqs = schedules.values
            .filter { it.isGymDay }
            .flatMap { it.exercises }
            .map { it.equipment.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(5)
        return if (eqs.isEmpty()) {
            profile.equipmentAccess.title(lang)
        } else {
            eqs.joinToString(" · ")
        }
    }
}

object WorkoutRecommendationCalculator {

    fun computeBmi(weightKg: Double, heightCm: Double): Double {
        val safeW = weightKg.coerceIn(30.0, 220.0)
        val safeHm = (heightCm.coerceIn(120.0, 230.0)) / 100.0
        val raw = safeW / (safeHm * safeHm)
        return (raw * 10.0).roundToInt() / 10.0
    }

    fun defaultDaysForFrequency(days: Int): Set<DayKey> = when (days.coerceIn(2, 6)) {
        2 -> setOf(DayKey.MON, DayKey.THU)
        3 -> setOf(DayKey.MON, DayKey.WED, DayKey.FRI)
        4 -> setOf(DayKey.MON, DayKey.TUE, DayKey.THU, DayKey.FRI)
        5 -> setOf(DayKey.MON, DayKey.TUE, DayKey.WED, DayKey.FRI, DayKey.SAT)
        else -> setOf(DayKey.MON, DayKey.TUE, DayKey.WED, DayKey.THU, DayKey.FRI, DayKey.SAT)
    }

    fun recommendedFrequencyForExperience(exp: GymExperienceLevel): Int = when (exp) {
        GymExperienceLevel.BEGINNER -> 3
        GymExperienceLevel.INTERMEDIATE -> 4
        GymExperienceLevel.EXPERIENCED -> 5
    }

    fun roundToQuarterPlate(kg: Double, minKg: Double = 2.5): Double {
        val rounded = (kg / 2.5).roundToInt() * 2.5
        return rounded.coerceAtLeast(minKg)
    }

    fun ageSafetyFactor(ageYears: Int): Double = when {
        ageYears < 18 -> 0.80
        ageYears <= 40 -> 1.00
        ageYears <= 55 -> 0.88
        else -> 0.74
    }

    fun computeRecommendedWeightKg(
        exercise: PresetExerciseTemplate,
        profile: BodyTrainingProfile
    ): Double {
        if (!exercise.usesWeight) return 0.0
        // High BMI leverage cap prevents unrealistic initial weights for heavier beginners
        val effectiveBw = profile.safeWeightKg.coerceAtMost(98.0 + (profile.safeWeightKg - 98.0).coerceAtLeast(0.0) * 0.35)
        val lowerName = exercise.name.lowercase()
        val lowerEq = exercise.equipment.lowercase()

        val baseRatio = when {
            lowerName.contains("leg press") -> 1.35
            lowerName.contains("deadlift") || lowerName.contains("rack pull") -> 1.05
            lowerName.contains("hip thrust") -> 1.00
            lowerName.contains("back squat") || lowerName.contains("hack squat") || lowerName.contains("pendulum squat") || lowerName.contains("smith machine back squat") -> 0.92
            lowerName.contains("front squat") -> 0.74
            lowerName.contains("romanian deadlift (rdl)") && !lowerEq.contains("dumbbell") -> 0.85
            lowerName.contains("bench press") && (lowerEq.contains("barbel") || lowerEq.contains("smith")) -> 0.72
            lowerName.contains("bent-over row") || lowerName.contains("pendlay") || lowerName.contains("t-bar") -> 0.68
            lowerName.contains("overhead barbell") || lowerName.contains("upright row") -> 0.46
            lowerName.contains("lat pulldown") || lowerName.contains("cable row") || lowerEq.contains("mesin") -> 0.56
            lowerEq.contains("dumbbell") && (lowerName.contains("press") || lowerName.contains("row") || lowerName.contains("squat") || lowerName.contains("lunge") || lowerName.contains("rdl") || lowerName.contains("romanian")) -> 0.24
            lowerName.contains("lateral raise") || lowerName.contains("rear delt") || lowerName.contains("front raise") || lowerName.contains("y-raise") -> 0.10
            lowerEq.contains("dumbbell") && (lowerName.contains("curl") || lowerName.contains("extension") || lowerName.contains("fly") || lowerName.contains("kickback") || lowerName.contains("skull")) -> 0.16
            else -> 0.28
        }

        val minFloor = when {
            lowerEq.contains("barbel") -> 15.0
            lowerEq.contains("ez-bar") -> 10.0
            lowerEq.contains("mesin") -> 10.0
            else -> 2.5
        }
        val combinedFactor = profile.experience.strengthFactor *
            profile.goal.loadFactor *
            profile.gender.loadFactor *
            ageSafetyFactor(profile.safeAgeYears) *
            profile.jointComfort.loadFactor
        val raw = effectiveBw * baseRatio * combinedFactor
        return roundToQuarterPlate(raw, minKg = minFloor)
    }

    fun calculateRecommendation(
        rawProfile: BodyTrainingProfile,
        userId: String,
        lang: AppLanguage
    ): CalculatedProgramPlan {
        val activeDays = rawProfile.preferredGymDays.ifEmpty {
            defaultDaysForFrequency(rawProfile.weeklyFrequency)
        }
        val dayCount = activeDays.size.coerceIn(1, 7)
        val profile = rawProfile.copy(
            weeklyFrequency = dayCount.coerceIn(2, 6),
            preferredGymDays = activeDays
        )
        val bmi = profile.bmi

        val (programId, nameId, nameEn, tagId, tagEn, reasonId, reasonEn) = when {
            dayCount <= 3 -> SplitMetadata(
                id = "calc_full_body_${dayCount}d",
                nameId = "Full Body Cerdas ($dayCount Hari)",
                nameEn = "Smart Full Body ($dayCount Days)",
                tagId = "$dayCount Hari · Full Body",
                tagEn = "$dayCount Days · Full Body",
                reasonId = "Frekuensi $dayCount hari/minggu paling efektif dengan stimulasi seluruh tubuh tiap sesi plus pemulihan penuh.",
                reasonEn = "$dayCount days/week maximizes recovery and whole-body strength stimulus per session."
            )
            dayCount == 4 -> SplitMetadata(
                id = ProgramTemplatePresets.ID_UPPER_LOWER_4_DAYS,
                nameId = "Upper-Lower Personal (4 Hari)",
                nameEn = "Personalized Upper-Lower (4 Days)",
                tagId = "4 Hari · Upper-Lower",
                tagEn = "4 Days · Upper-Lower",
                reasonId = "Membagi tubuh atas & bawah 2× seminggu—ideal untuk progres beban & pemulihan sendi yang seimbang.",
                reasonEn = "Splits upper & lower body 2× weekly for steady progression and balanced joint recovery."
            )
            dayCount == 5 -> SplitMetadata(
                id = ProgramTemplatePresets.ID_PPL_UPPER_LOWER,
                nameId = "PPL × Upper-Lower (5 Hari)",
                nameEn = "PPL × Upper-Lower (5 Days)",
                tagId = "5 Hari · Hybrid Split",
                tagEn = "5 Days · Hybrid Split",
                reasonId = "Kombinasi Push-Pull-Legs + Upper-Lower memberi volume hipertrofi tinggi dengan 2 hari pemulihan.",
                reasonEn = "Combines Push-Pull-Legs with Upper-Lower for high volume and 2 full recovery days."
            )
            else -> SplitMetadata(
                id = ProgramTemplatePresets.ID_PPL_6_DAYS,
                nameId = "Push-Pull-Legs Pro ($dayCount Hari)",
                nameEn = "Push-Pull-Legs Pro ($dayCount Days)",
                tagId = "$dayCount Hari · High Volume",
                tagEn = "$dayCount Days · High Volume",
                reasonId = "Frekuensi 2× rotasi Push-Pull-Legs mengoptimalkan volume tiap grup otot untuk lifter berpengalaman.",
                reasonEn = "Twice-weekly Push-Pull-Legs rotation maximizes muscular volume per muscle group."
            )
        }

        val orderedGymDays = DayKey.entries.filter { it in activeDays }
        val dayBlueprints = buildDayBlueprintsForCount(orderedGymDays.size, profile.goal)

        val daySchedules = linkedMapOf<DayKey, DaySchedule>()
        var gymCursor = 0
        DayKey.entries.forEach { day ->
            if (day in activeDays) {
                val bp = dayBlueprints[gymCursor % dayBlueprints.size]
                val exercises = buildExercisesForSession(
                    exerciseNames = bp.exerciseNames,
                    profile = profile,
                    idPrefix = "calc_${day.key}",
                    includeFinisherCardio = profile.goal == FitnessGoal.FAT_LOSS_RECOMP
                )
                daySchedules[day] = DaySchedule(
                    userId = userId,
                    dayKey = day,
                    isGymDay = true,
                    alarmEnabled = true,
                    alarmTime = if (day == DayKey.SAT || day == DayKey.SUN) "08:00" else "06:30",
                    focusTitle = lang.t(bp.focusId, bp.focusEn),
                    ringtoneId = "default",
                    exercises = exercises
                )
                gymCursor++
            } else {
                daySchedules[day] = DaySchedule(
                    userId = userId,
                    dayKey = day,
                    isGymDay = false,
                    alarmEnabled = false,
                    alarmTime = "07:30",
                    focusTitle = lang.t("Rest Day — Pemulihan Aktif", "Rest Day — Active Recovery"),
                    ringtoneId = "default",
                    exercises = emptyList()
                )
            }
        }

        val mult = ((profile.experience.strengthFactor * profile.goal.loadFactor) * 100.0).roundToInt() / 100.0

        return CalculatedProgramPlan(
            profile = profile,
            programId = programId,
            programNameId = nameId,
            programNameEn = nameEn,
            splitTagId = tagId,
            splitTagEn = tagEn,
            reasonId = reasonId,
            reasonEn = reasonEn,
            bmiValue = bmi,
            weightMultiplierUsed = mult,
            gymDays = activeDays,
            schedules = daySchedules
        )
    }

    fun libraryForEquipment(
        equipmentAccess: EquipmentAccessProfile,
        muscleGroup: MuscleGroup? = null,
        jointComfort: JointComfortPreference = JointComfortPreference.STANDARD
    ): List<PresetExerciseTemplate> {
        return GymPresets.EXERCISE_LIBRARY.filter { tmpl ->
            val groupMatch = muscleGroup == null || tmpl.muscleGroup == muscleGroup
            val eqMatch = when (equipmentAccess) {
                EquipmentAccessProfile.FULL_GYM -> true
                EquipmentAccessProfile.DUMBBELL_HOME -> {
                    val eq = tmpl.equipment.lowercase()
                    eq.contains("dumbbell") || eq.contains("tanpa alat") || eq.contains("pull-up") || eq.contains("dip") || eq.contains("kettlebell") || eq.contains("kardio")
                }
                EquipmentAccessProfile.BODYWEIGHT_ONLY -> {
                    val eq = tmpl.equipment.lowercase()
                    eq.contains("tanpa alat") || eq.contains("pull-up") || eq.contains("dip") || eq.contains("tali")
                }
            }
            val jointMatch = if (jointComfort == JointComfortPreference.JOINT_FRIENDLY) {
                tmpl.name !in jointFriendlySubstitutes.keys
            } else {
                true
            }
            groupMatch && eqMatch && jointMatch
        }
    }

    fun createPersonalizedExerciseItem(
        template: PresetExerciseTemplate,
        profile: BodyTrainingProfile,
        itemId: String
    ): ExerciseItem {
        val base = template.toExerciseItem(itemId)
        val isCompound = isCompoundMovement(template.name)
        val weightKg = computeRecommendedWeightKg(template, profile)
        val sets = (template.targetSets + if (isCompound) profile.goal.compoundSetsDelta else 0).coerceIn(2, 6)
        val reps = if (template.trackingMode == ExerciseTrackingMode.TIMER) {
            template.targetReps
        } else if (isCompound) {
            profile.goal.compoundReps
        } else {
            profile.goal.isoReps
        }
        val rest = (template.restSeconds + profile.goal.restModifierSeconds).coerceIn(45, 240)
        return base.copy(
            targetSets = sets,
            targetReps = reps,
            targetWeightKg = weightKg,
            restSeconds = rest
        )
    }

    private fun isCompoundMovement(name: String): Boolean {
        val n = name.lowercase()
        return n.contains("bench press") ||
            n.contains("squat") ||
            n.contains("deadlift") ||
            n.contains("row") ||
            n.contains("overhead") ||
            n.contains("pull-up") ||
            n.contains("chin-up") ||
            n.contains("lat pulldown") ||
            n.contains("leg press") ||
            n.contains("hip thrust") ||
            n.contains("dips") ||
            n.contains("push-up")
    }

    private val libraryByName: Map<String, PresetExerciseTemplate> by lazy {
        GymPresets.EXERCISE_LIBRARY.associateBy { it.name }
    }

    private val jointFriendlySubstitutes: Map<String, String> = mapOf(
        "Barbell Back Squat" to "Leg Press",
        "Hack Squat Machine" to "Leg Press",
        "Barbell Bench Press" to "Flat Dumbbell Bench Press",
        "Overhead Barbell Press" to "Seated Dumbbell Shoulder Press",
        "Romanian Deadlift (RDL)" to "Seated Leg Curl Machine",
        "Barbell Bent-Over Row" to "Seated Cable Row",
        "Bulgarian Split Squat" to "Leg Extension Machine",
        "Walking Lunges" to "Seated Leg Curl Machine",
        "Weighted Dips" to "Cable Chest Fly",
        "Burpees Conditioning" to "Plank"
    )

    private val dumbbellSubstitutes: Map<String, String> = mapOf(
        "Barbell Bench Press" to "Flat Dumbbell Bench Press",
        "Incline Barbell Bench Press" to "Incline Dumbbell Press",
        "Overhead Barbell Press" to "Seated Dumbbell Shoulder Press",
        "Cable Chest Fly" to "Flat Dumbbell Fly",
        "Tricep Rope Pushdown" to "Overhead Dumbbell Extension",
        "Overhead Cable Tricep Extension" to "Overhead Dumbbell Extension",
        "EZ-Bar Skull Crusher" to "Incline Dumbbell Skull Crusher",
        "Barbell Bent-Over Row" to "Single-Arm Dumbbell Row",
        "Lat Pulldown" to "Dumbbell Pullover",
        "Close-Grip Neutral Lat Pulldown" to "Dumbbell Pullover",
        "Seated Cable Row" to "Chest-Supported Dumbbell Row",
        "Chest-Supported T-Bar Row" to "Chest-Supported Dumbbell Row",
        "Face Pull" to "Bent-Over Rear Delt Fly",
        "Reverse Pec Deck Rear Delt Fly" to "Bent-Over Rear Delt Fly",
        "EZ-Bar Bicep Curl" to "Alternating Dumbbell Curl",
        "Cable Lateral Raise" to "Single-Arm Dumbbell Lateral Raise",
        "Barbell Back Squat" to "Goblet Squat",
        "Hack Squat Machine" to "Bulgarian Split Squat",
        "Leg Press" to "Walking Lunges",
        "Romanian Deadlift (RDL)" to "Dumbbell Romanian Deadlift",
        "Lying Leg Curl Machine" to "Dumbbell Romanian Deadlift",
        "Seated Leg Curl Machine" to "Nordic Hamstring Curl",
        "Leg Extension Machine" to "Bulgarian Split Squat",
        "Standing Calf Raise" to "Reverse Dumbbell Lunge",
        "Seated Calf Raise" to "Dumbbell Step-Up",
        "Barbell Hip Thrust" to "Bulgarian Split Squat",
        "Cable Rope Crunch" to "Ab Wheel Rollout",
        "Hanging Leg Raise" to "Hollow Body Hold"
    )

    private val bodyweightSubstitutes: Map<String, String> = mapOf(
        "Barbell Bench Press" to "Push-Up",
        "Incline Dumbbell Press" to "Diamond Push-Up",
        "Incline Barbell Bench Press" to "Diamond Push-Up",
        "Flat Dumbbell Bench Press" to "Push-Up",
        "Overhead Barbell Press" to "Push-Up",
        "Seated Dumbbell Shoulder Press" to "Push-Up",
        "Dumbbell Lateral Raise" to "Side Plank",
        "Cable Lateral Raise" to "Side Plank",
        "Cable Chest Fly" to "Push-Up",
        "Tricep Rope Pushdown" to "Diamond Push-Up",
        "Overhead Cable Tricep Extension" to "Diamond Push-Up",
        "EZ-Bar Skull Crusher" to "Diamond Push-Up",
        "Barbell Bent-Over Row" to "Inverted Row (Bodyweight Row)",
        "Single-Arm Dumbbell Row" to "Inverted Row (Bodyweight Row)",
        "Lat Pulldown" to "Pull-Up",
        "Close-Grip Neutral Lat Pulldown" to "Chin-Up",
        "Seated Cable Row" to "Inverted Row (Bodyweight Row)",
        "Chest-Supported T-Bar Row" to "Inverted Row (Bodyweight Row)",
        "Face Pull" to "Inverted Row (Bodyweight Row)",
        "Reverse Pec Deck Rear Delt Fly" to "Inverted Row (Bodyweight Row)",
        "EZ-Bar Bicep Curl" to "Chin-Up",
        "Hammer Curl" to "Chin-Up",
        "Barbell Back Squat" to "Wall Sit",
        "Hack Squat Machine" to "Mountain Climbers",
        "Leg Press" to "Wall Sit",
        "Romanian Deadlift (RDL)" to "Nordic Hamstring Curl",
        "Barbell Hip Thrust" to "Nordic Hamstring Curl",
        "Bulgarian Split Squat" to "Mountain Climbers",
        "Lying Leg Curl Machine" to "Nordic Hamstring Curl",
        "Seated Leg Curl Machine" to "Nordic Hamstring Curl",
        "Leg Extension Machine" to "Wall Sit",
        "Standing Calf Raise" to "Jump Rope (Skipping)",
        "Seated Calf Raise" to "Wall Sit",
        "Cable Rope Crunch" to "Bicycle Crunch",
        "Hanging Leg Raise" to "Hanging Leg Raise"
    )

    private fun resolveTemplateForProfile(
        desiredName: String,
        profile: BodyTrainingProfile
    ): PresetExerciseTemplate? {
        val jointPassName = if (profile.jointComfort == JointComfortPreference.JOINT_FRIENDLY) {
            jointFriendlySubstitutes[desiredName] ?: desiredName
        } else {
            desiredName
        }
        val mappedName = when (profile.equipmentAccess) {
            EquipmentAccessProfile.FULL_GYM -> jointPassName
            EquipmentAccessProfile.DUMBBELL_HOME -> {
                dumbbellSubstitutes[jointPassName] ?: dumbbellSubstitutes[desiredName] ?: jointPassName
            }
            EquipmentAccessProfile.BODYWEIGHT_ONLY -> {
                bodyweightSubstitutes[jointPassName] ?: bodyweightSubstitutes[desiredName] ?: jointPassName
            }
        }
        val candidate = libraryByName[mappedName] ?: libraryByName[desiredName] ?: return null
        val allowed = libraryForEquipment(
            equipmentAccess = profile.equipmentAccess,
            jointComfort = profile.jointComfort
        ).ifEmpty { libraryForEquipment(profile.equipmentAccess) }
        if (candidate in allowed) return candidate
        return allowed.firstOrNull { it.muscleGroup == candidate.muscleGroup } ?: candidate
    }

    private fun buildExercisesForSession(
        exerciseNames: List<String>,
        profile: BodyTrainingProfile,
        idPrefix: String,
        includeFinisherCardio: Boolean
    ): List<ExerciseItem> {
        val seenNames = HashSet<String>()
        val result = mutableListOf<ExerciseItem>()
        exerciseNames.forEachIndexed { idx, rawName ->
            val tmpl = resolveTemplateForProfile(rawName, profile) ?: return@forEachIndexed
            if (seenNames.add(tmpl.name)) {
                result += createPersonalizedExerciseItem(tmpl, profile, "${idPrefix}_$idx")
            }
        }
        // Emphasize user's chosen favorite muscle groups by adding up to 1 extra matching lift if absent
        if (profile.focusMuscles.isNotEmpty() && result.size < 7) {
            val missingFocus = profile.focusMuscles.firstOrNull { mg ->
                result.none { it.muscleGroup == mg }
            }
            if (missingFocus != null) {
                val focusCandidate = libraryForEquipment(
                    equipmentAccess = profile.equipmentAccess,
                    muscleGroup = missingFocus,
                    jointComfort = profile.jointComfort
                ).ifEmpty {
                    libraryForEquipment(profile.equipmentAccess, muscleGroup = missingFocus)
                }.firstOrNull { it.name !in seenNames }
                if (focusCandidate != null && seenNames.add(focusCandidate.name)) {
                    result += createPersonalizedExerciseItem(focusCandidate, profile, "${idPrefix}_focus")
                }
            }
        }
        if (includeFinisherCardio && result.none { it.muscleGroup == MuscleGroup.KARDIO }) {
            val cardioName = when (profile.equipmentAccess) {
                EquipmentAccessProfile.FULL_GYM -> "Incline Treadmill Walk"
                EquipmentAccessProfile.DUMBBELL_HOME ->
                    if (profile.jointComfort == JointComfortPreference.JOINT_FRIENDLY) "Plank" else "Jump Rope (Skipping)"
                EquipmentAccessProfile.BODYWEIGHT_ONLY ->
                    if (profile.jointComfort == JointComfortPreference.JOINT_FRIENDLY) "Plank" else "Mountain Climbers"
            }
            libraryByName[cardioName]?.let { tmpl ->
                result += createPersonalizedExerciseItem(tmpl, profile, "${idPrefix}_cardio")
            }
        }
        return result
    }

    private data class SplitMetadata(
        val id: String,
        val nameId: String,
        val nameEn: String,
        val tagId: String,
        val tagEn: String,
        val reasonId: String,
        val reasonEn: String
    )

    private data class SessionBlueprint(
        val focusId: String,
        val focusEn: String,
        val exerciseNames: List<String>
    )

    private fun buildDayBlueprintsForCount(
        count: Int,
        goal: FitnessGoal
    ): List<SessionBlueprint> = when (count) {
        1, 2 -> listOf(
            SessionBlueprint(
                focusId = "Full Body A — Dorong, Tarik & Kaki",
                focusEn = "Full Body A — Push, Pull & Legs",
                exerciseNames = listOf(
                    "Barbell Bench Press",
                    "Barbell Bent-Over Row",
                    "Barbell Back Squat",
                    "Overhead Barbell Press",
                    "Hanging Leg Raise"
                )
            ),
            SessionBlueprint(
                focusId = "Full Body B — Posterior & Tubuh Atas",
                focusEn = "Full Body B — Posterior & Upper",
                exerciseNames = listOf(
                    "Incline Dumbbell Press",
                    "Lat Pulldown",
                    "Romanian Deadlift (RDL)",
                    "Dumbbell Lateral Raise",
                    "Plank"
                )
            )
        )
        3 -> listOf(
            SessionBlueprint(
                focusId = "Full Body A — Kekuatan Utama",
                focusEn = "Full Body A — Primary Strength",
                exerciseNames = listOf(
                    "Barbell Bench Press",
                    "Lat Pulldown",
                    "Barbell Back Squat",
                    "Dumbbell Lateral Raise",
                    "Tricep Rope Pushdown"
                )
            ),
            SessionBlueprint(
                focusId = "Full Body B — Posterior & Bahu",
                focusEn = "Full Body B — Posterior & Shoulders",
                exerciseNames = listOf(
                    "Overhead Barbell Press",
                    "Barbell Bent-Over Row",
                    "Romanian Deadlift (RDL)",
                    "EZ-Bar Bicep Curl",
                    "Hanging Leg Raise"
                )
            ),
            SessionBlueprint(
                focusId = "Full Body C — Hipertrofi & Core",
                focusEn = "Full Body C — Hypertrophy & Core",
                exerciseNames = listOf(
                    "Incline Dumbbell Press",
                    "Seated Cable Row",
                    "Bulgarian Split Squat",
                    "Face Pull",
                    "Plank"
                )
            )
        )
        4 -> listOf(
            SessionBlueprint(
                focusId = "Upper A — Kekuatan Tubuh Atas",
                focusEn = "Upper A — Upper Body Strength",
                exerciseNames = listOf(
                    "Barbell Bench Press",
                    "Barbell Bent-Over Row",
                    "Overhead Barbell Press",
                    "Lat Pulldown",
                    "EZ-Bar Bicep Curl",
                    "Tricep Rope Pushdown"
                )
            ),
            SessionBlueprint(
                focusId = "Lower A — Fokus Squat & Core",
                focusEn = "Lower A — Squat & Core",
                exerciseNames = listOf(
                    "Barbell Back Squat",
                    "Romanian Deadlift (RDL)",
                    "Leg Press",
                    "Standing Calf Raise",
                    "Plank"
                )
            ),
            SessionBlueprint(
                focusId = "Upper B — Hipertrofi Tubuh Atas",
                focusEn = "Upper B — Upper Hypertrophy",
                exerciseNames = listOf(
                    "Incline Dumbbell Press",
                    "Seated Cable Row",
                    "Seated Dumbbell Shoulder Press",
                    "Cable Chest Fly",
                    "Dumbbell Lateral Raise",
                    "Hammer Curl"
                )
            ),
            SessionBlueprint(
                focusId = "Lower B — Hamstring, Glutes & Core",
                focusEn = "Lower B — Hamstrings, Glutes & Core",
                exerciseNames = listOf(
                    "Hack Squat Machine",
                    "Barbell Hip Thrust",
                    "Bulgarian Split Squat",
                    "Seated Leg Curl Machine",
                    "Hanging Leg Raise"
                )
            )
        )
        5 -> listOf(
            SessionBlueprint(
                focusId = "Push — Dada, Bahu & Trisep",
                focusEn = "Push — Chest, Shoulders & Triceps",
                exerciseNames = listOf(
                    "Barbell Bench Press",
                    "Incline Dumbbell Press",
                    "Overhead Barbell Press",
                    "Dumbbell Lateral Raise",
                    "Cable Chest Fly",
                    "Tricep Rope Pushdown"
                )
            ),
            SessionBlueprint(
                focusId = "Pull — Punggung & Bisep",
                focusEn = "Pull — Back & Biceps",
                exerciseNames = listOf(
                    "Pull-Up",
                    "Barbell Bent-Over Row",
                    "Lat Pulldown",
                    "Seated Cable Row",
                    "Face Pull",
                    "EZ-Bar Bicep Curl"
                )
            ),
            SessionBlueprint(
                focusId = "Legs — Kaki & Glutes",
                focusEn = "Legs — Quads, Hamstrings & Glutes",
                exerciseNames = listOf(
                    "Barbell Back Squat",
                    "Romanian Deadlift (RDL)",
                    "Leg Press",
                    "Lying Leg Curl Machine",
                    "Standing Calf Raise",
                    "Hanging Leg Raise"
                )
            ),
            SessionBlueprint(
                focusId = "Upper Body — Dada, Punggung & Lengan",
                focusEn = "Upper Body — Chest, Back & Arms",
                exerciseNames = listOf(
                    "Incline Barbell Bench Press",
                    "Single-Arm Dumbbell Row",
                    "Seated Dumbbell Shoulder Press",
                    "Close-Grip Neutral Lat Pulldown",
                    "Cable Lateral Raise",
                    "Hammer Curl"
                )
            ),
            SessionBlueprint(
                focusId = "Lower Body — Kaki, Glutes & Core",
                focusEn = "Lower Body — Glutes, Quads & Core",
                exerciseNames = listOf(
                    "Hack Squat Machine",
                    "Barbell Hip Thrust",
                    "Bulgarian Split Squat",
                    "Seated Leg Curl Machine",
                    "Cable Rope Crunch"
                )
            )
        )
        else -> listOf(
            SessionBlueprint(
                focusId = "Push A — Dada & Bahu Depan",
                focusEn = "Push A — Chest & Front Delts",
                exerciseNames = listOf(
                    "Barbell Bench Press",
                    "Incline Dumbbell Press",
                    "Overhead Barbell Press",
                    "Dumbbell Lateral Raise",
                    "Tricep Rope Pushdown"
                )
            ),
            SessionBlueprint(
                focusId = "Pull A — Punggung & Bisep",
                focusEn = "Pull A — Back & Biceps",
                exerciseNames = listOf(
                    "Pull-Up",
                    "Barbell Bent-Over Row",
                    "Seated Cable Row",
                    "Face Pull",
                    "EZ-Bar Bicep Curl"
                )
            ),
            SessionBlueprint(
                focusId = "Legs A — Fokus Paha Depan",
                focusEn = "Legs A — Quad Focus",
                exerciseNames = listOf(
                    "Barbell Back Squat",
                    "Leg Press",
                    "Leg Extension Machine",
                    "Lying Leg Curl Machine",
                    "Standing Calf Raise"
                )
            ),
            SessionBlueprint(
                focusId = "Push B — Dada Atas & Bahu",
                focusEn = "Push B — Upper Chest & Shoulders",
                exerciseNames = listOf(
                    "Incline Barbell Bench Press",
                    "Flat Dumbbell Bench Press",
                    "Seated Dumbbell Shoulder Press",
                    "Cable Lateral Raise",
                    "EZ-Bar Skull Crusher"
                )
            ),
            SessionBlueprint(
                focusId = "Pull B — Lebar Punggung & Lengan",
                focusEn = "Pull B — Lat Width & Arms",
                exerciseNames = listOf(
                    "Lat Pulldown",
                    "Chest-Supported T-Bar Row",
                    "Single-Arm Dumbbell Row",
                    "Reverse Pec Deck Rear Delt Fly",
                    "Hammer Curl"
                )
            ),
            SessionBlueprint(
                focusId = "Legs B — Hamstring, Glutes & Core",
                focusEn = "Legs B — Hamstrings, Glutes & Core",
                exerciseNames = listOf(
                    "Romanian Deadlift (RDL)",
                    "Bulgarian Split Squat",
                    "Barbell Hip Thrust",
                    "Seated Leg Curl Machine",
                    "Hanging Leg Raise"
                )
            )
        )
    }
}
