package com.fathan.ironpulse.model

import androidx.compose.runtime.Immutable
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

@Immutable
data class BodyMetricEntry(
    val userId: String = "",
    val dateKey: String,
    val weightKg: Double,
    val waistCm: Double? = null,
    val chestCm: Double? = null,
    val armCm: Double? = null,
    val thighCm: Double? = null,
    val bodyFatPct: Double? = null,
    val note: String = "",
    val serverCreatedAtMs: Long = 0L,
    val serverUpdatedAtMs: Long = 0L
)

enum class BodyMetricKind(
    val wireValue: String,
    val unit: String,
    val labelId: String,
    val labelEn: String
) {
    WEIGHT("weight", "kg", "Berat", "Weight"),
    WAIST("waist", "cm", "Pinggang", "Waist"),
    CHEST("chest", "cm", "Dada", "Chest"),
    ARM("arm", "cm", "Lengan", "Arm"),
    THIGH("thigh", "cm", "Paha", "Thigh"),
    BODY_FAT("body_fat", "%", "% Lemak", "Body Fat");

    fun label(lang: AppLanguage): String = lang.t(labelId, labelEn)

    fun extract(entry: BodyMetricEntry): Double? = when (this) {
        WEIGHT -> entry.weightKg
        WAIST -> entry.waistCm
        CHEST -> entry.chestCm
        ARM -> entry.armCm
        THIGH -> entry.thighCm
        BODY_FAT -> entry.bodyFatPct
    }
}

@Immutable
data class BodyMetricTrendPoint(
    val dateKey: String,
    val label: String,
    val rawValue: Double,
    val emaValue: Double
)

@Immutable
data class BodyMetricSummary(
    val kind: BodyMetricKind,
    val points: List<BodyMetricTrendPoint>,
    val latestEntry: BodyMetricEntry?,
    val latestValue: Double?,
    val periodDelta: Double?,
    val bmi: Double?,
    val bmiCategoryId: String?,
    val bmiCategoryEn: String?,
    val daysSinceLastLog: Int?,
    val totalEntries: Int
)

/**
 * Pure deterministic evaluator for periodic body weight & circumference tracking,
 * EMA smoothing, BMI calculation, and period-filtered deltas.
 */
object BodyMetricsEvaluator {

    private val DATE_KEY_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    private val dateParser = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
    }

    private val shortLabelFormat = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat = SimpleDateFormat("dd/MM", Locale.US)
    }

    fun isValidDateKey(dateKey: String): Boolean = DATE_KEY_REGEX.matches(dateKey)

    fun sanitizeEntry(entry: BodyMetricEntry): BodyMetricEntry = entry.copy(
        dateKey = entry.dateKey.trim(),
        weightKg = roundOneDecimal(entry.weightKg.coerceIn(25.0, 300.0)),
        waistCm = entry.waistCm?.let { roundOneDecimal(it.coerceIn(15.0, 250.0)) },
        chestCm = entry.chestCm?.let { roundOneDecimal(it.coerceIn(15.0, 250.0)) },
        armCm = entry.armCm?.let { roundOneDecimal(it.coerceIn(15.0, 250.0)) },
        thighCm = entry.thighCm?.let { roundOneDecimal(it.coerceIn(15.0, 250.0)) },
        bodyFatPct = entry.bodyFatPct?.let { roundOneDecimal(it.coerceIn(2.0, 70.0)) },
        note = entry.note.trim().take(200)
    )

    fun sortedDescending(entries: List<BodyMetricEntry>): List<BodyMetricEntry> =
        entries
            .filter { isValidDateKey(it.dateKey) && it.weightKg in 25.0..300.0 }
            .distinctBy { it.dateKey }
            .sortedByDescending { it.dateKey }

    fun evaluateSummary(
        entries: List<BodyMetricEntry>,
        kind: BodyMetricKind,
        period: AnalyticsPeriod,
        profileHeightCm: Double,
        todayDateKey: String = GymModelHelpers.formatLocalDateKey()
    ): BodyMetricSummary {
        val sortedAsc = entries
            .filter { isValidDateKey(it.dateKey) && it.weightKg in 25.0..300.0 }
            .sortedBy { it.dateKey }
        val latestAny = sortedAsc.lastOrNull()
        val scoped = filterEntriesForPeriod(sortedAsc, period, todayDateKey)

        val alpha = 0.35
        var runningEma: Double? = null
        val points = mutableListOf<BodyMetricTrendPoint>()
        for (entry in scoped) {
            val raw = kind.extract(entry) ?: continue
            val nextEma = runningEma?.let { prev -> prev * (1.0 - alpha) + raw * alpha } ?: raw
            runningEma = nextEma
            points += BodyMetricTrendPoint(
                dateKey = entry.dateKey,
                label = formatShortLabel(entry.dateKey),
                rawValue = roundOneDecimal(raw),
                emaValue = roundOneDecimal(nextEma)
            )
        }

        val latestPointValue = points.lastOrNull()?.rawValue
            ?: sortedAsc.mapNotNull { kind.extract(it) }.lastOrNull()?.let { roundOneDecimal(it) }
        val delta = if (points.size >= 2) {
            roundOneDecimal(points.last().rawValue - points.first().rawValue)
        } else {
            null
        }

        val latestWeight = latestAny?.weightKg
        val bmi = latestWeight?.let { WorkoutRecommendationCalculator.computeBmi(it, profileHeightCm) }
        val bmiCategoryPair = bmi?.let { classifyBmi(it) }

        val daysSince = latestAny?.let { latest ->
            val todayMs = parseDateMs(todayDateKey)
            val latestMs = parseDateMs(latest.dateKey)
            if (todayMs != null && latestMs != null) {
                ((todayMs - latestMs) / 86_400_000L).toInt().coerceAtLeast(0)
            } else {
                null
            }
        }

        return BodyMetricSummary(
            kind = kind,
            points = points,
            latestEntry = latestAny,
            latestValue = latestPointValue,
            periodDelta = delta,
            bmi = bmi,
            bmiCategoryId = bmiCategoryPair?.first,
            bmiCategoryEn = bmiCategoryPair?.second,
            daysSinceLastLog = daysSince,
            totalEntries = sortedAsc.size
        )
    }

    fun formatValueWithUnit(value: Double, unit: String): String {
        val r = roundOneDecimal(value)
        val numText = if (r % 1.0 == 0.0) r.toInt().toString() else String.format(Locale.US, "%.1f", r)
        return if (unit == "%") "$numText%" else "$numText $unit"
    }

    private fun classifyBmi(bmi: Double): Pair<String, String> = when {
        bmi < 18.5 -> "Kurus" to "Underweight"
        bmi < 25.0 -> "Ideal" to "Balanced"
        bmi < 30.0 -> "Sedikit Berisi" to "Overweight"
        else -> "Tinggi" to "High BMI"
    }

    private fun filterEntriesForPeriod(
        entriesAsc: List<BodyMetricEntry>,
        period: AnalyticsPeriod,
        todayDateKey: String
    ): List<BodyMetricEntry> {
        val days = period.days ?: return entriesAsc
        val refMs = parseDateMs(todayDateKey) ?: return entriesAsc
        val cal = Calendar.getInstance().apply {
            timeInMillis = refMs
            add(Calendar.DAY_OF_YEAR, -(days - 1))
        }
        val startMs = cal.timeInMillis
        return entriesAsc.filter { e ->
            val ms = parseDateMs(e.dateKey) ?: return@filter false
            ms in startMs..refMs
        }
    }

    private fun parseDateMs(dateKey: String): Long? {
        if (dateKey.isBlank()) return null
        val sdf = dateParser.get() ?: return null
        return runCatching { sdf.parse(dateKey)?.time }.getOrNull()
    }

    private fun formatShortLabel(dateKey: String): String {
        val ms = parseDateMs(dateKey) ?: return dateKey.takeLast(5)
        val fmt = shortLabelFormat.get() ?: return dateKey.takeLast(5)
        return fmt.format(ms)
    }

    private fun roundOneDecimal(value: Double): Double = (value * 10.0).roundToInt() / 10.0
}
