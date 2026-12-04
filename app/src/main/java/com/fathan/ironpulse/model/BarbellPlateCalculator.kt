package com.fathan.ironpulse.model

import androidx.compose.runtime.Immutable
import kotlin.math.abs
import kotlin.math.roundToInt

@Immutable
data class BarbellToolPreferences(
    val barWeightKg: Double = 20.0,
    val enabledPlatesKg: Set<Double> = BarbellPlateCalculator.DEFAULT_AVAILABLE_PLATES
)

@Immutable
data class PlateAllocation(
    val plateKg: Double,
    val countPerSide: Int
)

@Immutable
data class BarbellLoadPlan(
    val targetWeightKg: Double,
    val achievedWeightKg: Double,
    val barWeightKg: Double,
    val perSidePlates: List<PlateAllocation>,
    val remainderDeltaKg: Double,
    val isExactMatch: Boolean
)

@Immutable
data class OneRmZoneRow(
    val percent: Int,
    val targetRepsLabel: String,
    val targetWeightKg: Double,
    val nearestAchievableWeightKg: Double,
    val focusId: String,
    val focusEn: String
)

@Immutable
data class OneRmEstimateResult(
    val inputWeightKg: Double,
    val inputReps: Int,
    val estimated1RmKg: Double,
    val epleyKg: Double,
    val brzyckiKg: Double,
    val zones: List<OneRmZoneRow>
)

/**
 * Pure deterministic barbell plate loader & blended Epley/Brzycki 1RM estimator.
 * Uses integer hundredths of kg internally so 1.25 kg microplates never suffer float drift.
 */
object BarbellPlateCalculator {

    val ALL_STANDARD_PLATES: List<Double> = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)
    val DEFAULT_AVAILABLE_PLATES: Set<Double> = ALL_STANDARD_PLATES.toSet()
    val BAR_PRESETS_KG: List<Double> = listOf(20.0, 15.0, 10.0)

    fun encodePlatesCsv(plates: Set<Double>): String =
        ALL_STANDARD_PLATES
            .filter { p -> plates.any { abs(it - p) < 0.01 } }
            .joinToString(",") { formatPlateWeight(it) }
            .ifBlank { ALL_STANDARD_PLATES.joinToString(",") { formatPlateWeight(it) } }

    fun decodePlatesCsv(raw: String?): Set<Double> {
        if (raw.isNullOrBlank()) return DEFAULT_AVAILABLE_PLATES
        val parsed = raw.split(',')
            .mapNotNull { token -> token.trim().toDoubleOrNull() }
            .mapNotNull { v -> ALL_STANDARD_PLATES.firstOrNull { abs(it - v) < 0.05 } }
            .toSet()
        return parsed.ifEmpty { DEFAULT_AVAILABLE_PLATES }
    }

    fun formatPlateWeight(plateKg: Double): String {
        val rounded = (plateKg * 100.0).roundToInt()
        return when {
            rounded % 100 == 0 -> (rounded / 100).toString()
            rounded % 10 == 0 -> String.format(java.util.Locale.US, "%.1f", plateKg)
            else -> String.format(java.util.Locale.US, "%.2f", plateKg)
        }
    }

    fun solveLoad(
        targetWeightKg: Double,
        barWeightKg: Double = 20.0,
        enabledPlatesKg: Set<Double> = DEFAULT_AVAILABLE_PLATES
    ): BarbellLoadPlan {
        val safeBar = barWeightKg.coerceIn(5.0, 50.0)
        val safeTarget = targetWeightKg.coerceIn(0.0, 999.0)
        val sortedPlates = ALL_STANDARD_PLATES
            .filter { p -> enabledPlatesKg.any { abs(it - p) < 0.01 } }
            .sortedDescending()
            .ifEmpty { listOf(2.5) }

        if (safeTarget <= safeBar) {
            val delta = roundToTwoDecimals(safeTarget - safeBar)
            return BarbellLoadPlan(
                targetWeightKg = safeTarget,
                achievedWeightKg = safeBar,
                barWeightKg = safeBar,
                perSidePlates = emptyList(),
                remainderDeltaKg = delta,
                isExactMatch = abs(delta) < 0.01
            )
        }

        val desiredPerSideUnits = (((safeTarget - safeBar) / 2.0) * 100.0).roundToInt()
        val floorAlloc = allocateGreedyUnits(desiredPerSideUnits, sortedPlates)
        val floorPerSideUnits = floorAlloc.sumOf { (it.plateKg * 100.0).roundToInt() * it.countPerSide }
        val floorDiff = abs(desiredPerSideUnits - floorPerSideUnits)

        // Check if bumping up by 1 smallest plate gets closer to the requested weight
        val smallestPlate = sortedPlates.last()
        val smallestUnits = (smallestPlate * 100.0).roundToInt()
        val ceilTargetUnits = floorPerSideUnits + smallestUnits
        val ceilAlloc = allocateGreedyUnits(ceilTargetUnits, sortedPlates)
        val ceilPerSideUnits = ceilAlloc.sumOf { (it.plateKg * 100.0).roundToInt() * it.countPerSide }
        val ceilDiff = abs(desiredPerSideUnits - ceilPerSideUnits)

        val chosenAlloc = if (floorDiff > 0 && ceilDiff < floorDiff) ceilAlloc else floorAlloc
        val achievedPerSideKg = chosenAlloc.sumOf { it.plateKg * it.countPerSide }
        val achievedTotalKg = roundToTwoDecimals(safeBar + achievedPerSideKg * 2.0)
        val delta = roundToTwoDecimals(achievedTotalKg - safeTarget)

        return BarbellLoadPlan(
            targetWeightKg = safeTarget,
            achievedWeightKg = achievedTotalKg,
            barWeightKg = safeBar,
            perSidePlates = chosenAlloc,
            remainderDeltaKg = delta,
            isExactMatch = abs(delta) < 0.01
        )
    }

    fun estimateOneRm(
        weightKg: Double,
        reps: Int,
        barWeightKg: Double = 20.0,
        enabledPlatesKg: Set<Double> = DEFAULT_AVAILABLE_PLATES
    ): OneRmEstimateResult {
        val safeW = weightKg.coerceIn(0.0, 999.0)
        val safeR = reps.coerceIn(0, 99)
        if (safeW <= 0.0 || safeR <= 0) {
            return OneRmEstimateResult(
                inputWeightKg = safeW,
                inputReps = safeR,
                estimated1RmKg = 0.0,
                epleyKg = 0.0,
                brzyckiKg = 0.0,
                zones = emptyList()
            )
        }
        val epley = if (safeR == 1) safeW else safeW * (1.0 + safeR.coerceAtMost(30) / 30.0)
        val brzycki = if (safeR == 1) safeW else safeW * (36.0 / (37.0 - safeR.coerceAtMost(35)))
        val blended = when {
            safeR == 1 -> safeW
            safeR <= 12 -> (epley + brzycki) / 2.0
            else -> epley
        }
        val roundedEst = roundToOneDecimal(blended)

        val zoneSpecs = listOf(
            Triple(100, "1 RM", "Maksimal Tunggal" to "Single Peak"),
            Triple(95, "2 RM", "Kekuatan Puncak" to "Peak Strength"),
            Triple(90, "3–4 RM", "Kekuatan Berat" to "Heavy Strength"),
            Triple(85, "5–6 RM", "Kekuatan & Massa" to "Strength & Density"),
            Triple(80, "7–8 RM", "Hipertrofi Padat" to "Power Hypertrophy"),
            Triple(75, "9–10 RM", "Hipertrofi Standar" to "Classic Hypertrophy"),
            Triple(70, "11–12 RM", "Volume & Kontrol" to "Volume & Control"),
            Triple(65, "14–15 RM", "Teknik & Pemanasan" to "Technique & Warm-Up")
        )

        val zones = zoneSpecs.map { (pct, repLabel, focusPair) ->
            val rawTarget = roundToOneDecimal(roundedEst * (pct / 100.0))
            val nearest = if (rawTarget >= barWeightKg) {
                solveLoad(rawTarget, barWeightKg, enabledPlatesKg).achievedWeightKg
            } else {
                roundToQuarterKg(rawTarget)
            }
            OneRmZoneRow(
                percent = pct,
                targetRepsLabel = repLabel,
                targetWeightKg = rawTarget,
                nearestAchievableWeightKg = nearest,
                focusId = focusPair.first,
                focusEn = focusPair.second
            )
        }

        return OneRmEstimateResult(
            inputWeightKg = safeW,
            inputReps = safeR,
            estimated1RmKg = roundedEst,
            epleyKg = roundToOneDecimal(epley),
            brzyckiKg = roundToOneDecimal(brzycki),
            zones = zones
        )
    }

    private fun allocateGreedyUnits(
        targetPerSideUnits: Int,
        sortedPlatesDesc: List<Double>
    ): List<PlateAllocation> {
        var remaining = targetPerSideUnits.coerceAtLeast(0)
        val out = mutableListOf<PlateAllocation>()
        for (plate in sortedPlatesDesc) {
            val units = (plate * 100.0).roundToInt()
            if (units <= 0 || remaining < units) continue
            val count = remaining / units
            if (count > 0) {
                out += PlateAllocation(plateKg = plate, countPerSide = count)
                remaining -= count * units
            }
        }
        return out
    }

    private fun roundToOneDecimal(v: Double): Double = (v * 10.0).roundToInt() / 10.0

    private fun roundToTwoDecimals(v: Double): Double = (v * 100.0).roundToInt() / 100.0

    private fun roundToQuarterKg(v: Double): Double = ((v / 2.5).roundToInt() * 2.5).coerceAtLeast(0.0)
}
