package com.fathan.ironpulse.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.BarbellLoadPlan
import com.fathan.ironpulse.model.BarbellPlateCalculator
import com.fathan.ironpulse.model.BarbellToolPreferences
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.PlateAllocation
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseIconButton
import com.fathan.ironpulse.ui.theme.IronPulseOutlinedButton
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.ironTonalControl
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BarbellPlateAndOneRmSheet(
    exerciseName: String,
    initialWeightKg: Double,
    initialReps: Int,
    barbellPrefs: BarbellToolPreferences,
    onUpdatePrefs: (BarbellToolPreferences) -> Unit,
    onApplyToSet: (Double, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val focusManager = LocalFocusManager.current

    var selectedTab by remember { mutableIntStateOf(0) }
    var targetWeightKg by remember(initialWeightKg, barbellPrefs.barWeightKg) {
        mutableStateOf(
            if (initialWeightKg > 0.0) initialWeightKg else barbellPrefs.barWeightKg
        )
    }
    var weightInputText by remember(targetWeightKg) {
        mutableStateOf(GymModelHelpers.formatWeight(targetWeightKg))
    }
    var targetReps by remember(initialReps) {
        mutableIntStateOf(initialReps.coerceIn(1, 30))
    }

    val loadPlan = remember(targetWeightKg, barbellPrefs) {
        BarbellPlateCalculator.solveLoad(
            targetWeightKg = targetWeightKg,
            barWeightKg = barbellPrefs.barWeightKg,
            enabledPlatesKg = barbellPrefs.enabledPlatesKg
        )
    }
    val oneRmEstimate = remember(targetWeightKg, targetReps, barbellPrefs) {
        BarbellPlateCalculator.estimateOneRm(
            weightKg = targetWeightKg,
            reps = targetReps,
            barWeightKg = barbellPrefs.barWeightKg,
            enabledPlatesKg = barbellPrefs.enabledPlatesKg
        )
    }

    val applyWeightKg = if (selectedTab == 0) loadPlan.achievedWeightKg else targetWeightKg

    ThemedIronDialog(
        onDismissRequest = onDismiss,
        maxWidth = 500.dp,
        scrollable = true,
        borderOverride = tokens.dividerColor,
        modifier = Modifier.testTag("barbell_plate_sheet"),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(tokens.adaptiveShape(8.dp))
                        .background(tokens.accentColor.copy(alpha = 0.14f))
                        .border(1.dp, tokens.accentColor.copy(alpha = 0.35f), tokens.adaptiveShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        icon = IronPulseIcon.EXERCISES,
                        contentDescription = null,
                        tint = tokens.accentTextColor,
                        size = 20.dp
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = lang.t("Kalkulator Pelat & 1RM", "Barbell Plates & 1RM"),
                        fontFamily = tokens.fontPack.displayFont,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.palette.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (exerciseName.isNotBlank()) {
                        Text(
                            text = exerciseName,
                            fontSize = 12.sp,
                            color = tokens.mutedTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IronPulseIconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("plate_calc_close_btn")
                ) {
                    ThemedIcon(
                        icon = IronPulseIcon.CLOSE,
                        contentDescription = lang.t("Tutup", "Close"),
                        tint = tokens.palette.onSurfaceVariant,
                        size = 20.dp
                    )
                }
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
                        .weight(0.85f)
                        .heightIn(min = 48.dp)
                        .tactilePress(disabledByPerf = noAnim)
                ) {
                    Text(
                        text = lang.t("Batal", "Cancel"),
                        fontWeight = FontWeight.SemiBold,
                        color = tokens.palette.onSurface
                    )
                }
                IronPulseButton(
                    onClick = {
                        onApplyToSet(applyWeightKg, targetReps)
                    },
                    enabled = applyWeightKg > 0.0,
                    shape = tokens.buttonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.accentColor,
                        contentColor = tokens.onAccentColor
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1.45f)
                        .heightIn(min = 48.dp)
                        .tactilePress(disabledByPerf = noAnim)
                        .testTag("plate_calc_apply_btn")
                ) {
                    ThemedIcon(
                        icon = IronPulseIcon.CHECK,
                        contentDescription = null,
                        tint = tokens.onAccentColor,
                        size = 17.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = lang.t(
                            "Pakai ${GymModelHelpers.formatWeight(applyWeightKg)} kg × $targetReps",
                            "Apply ${GymModelHelpers.formatWeight(applyWeightKg)} kg × $targetReps"
                        ),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Mode Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(tokens.cardShape)
                    .background(tokens.wellBg)
                    .border(1.dp, tokens.dividerColor, tokens.cardShape)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    0 to lang.t("Pelat Barbel", "Barbell Plates"),
                    1 to lang.t("Estimasi 1RM", "1RM Estimator")
                ).forEach { (idx, label) ->
                    val active = selectedTab == idx
                    val bg by animateColorAsState(
                        targetValue = if (active) tokens.accentColor else Color.Transparent,
                        animationSpec = tween(if (noAnim) 0 else 180),
                        label = "plateTabBg"
                    )
                    val fg by animateColorAsState(
                        targetValue = if (active) tokens.onAccentColor else tokens.palette.onSurfaceVariant,
                        animationSpec = tween(if (noAnim) 0 else 180),
                        label = "plateTabFg"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(tokens.buttonShape)
                            .background(bg)
                            .clickable(role = Role.Tab) { selectedTab = idx }
                            .testTag(if (idx == 0) "plate_calc_tab_plates" else "plate_calc_tab_onerm"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontFamily = tokens.fontPack.displayFont,
                            fontSize = 13.sp,
                            fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Shared Target Weight Stepper
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(tokens.cardShape)
                    .background(tokens.wellBg)
                    .border(1.dp, tokens.dividerColor, tokens.cardShape)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedTab == 0) {
                            lang.t("Target Beban Total (kg)", "Target Total Weight (kg)")
                        } else {
                            lang.t("Beban Angkatan Referensi (kg)", "Reference Set Weight (kg)")
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.palette.onSurfaceVariant
                    )
                    Text(
                        text = "${lang.t("Bar", "Bar")}: ${BarbellPlateCalculator.formatPlateWeight(barbellPrefs.barWeightKg)} kg",
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 11.5.sp,
                        color = tokens.accentTextColor,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IronPulseTonalSurface(
                        onClick = {
                            focusManager.clearFocus()
                            val next = ((targetWeightKg - 2.5) * 100.0).roundToInt() / 100.0
                            targetWeightKg = next.coerceAtLeast(barbellPrefs.barWeightKg)
                        },
                        shape = tokens.adaptiveShape(12.dp),
                        baseColor = tokens.controlBg,
                        border = null,
                        modifier = Modifier
                            .height(48.dp)
                            .width(64.dp)
                            .testTag("plate_calc_target_dec")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "-2.5",
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = tokens.palette.onSurface
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(tokens.adaptiveShape(12.dp))
                            .background(tokens.palette.surface)
                            .border(1.dp, tokens.subtleBorderColor, tokens.adaptiveShape(12.dp))
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        BasicTextField(
                            value = weightInputText,
                            onValueChange = { raw ->
                                weightInputText = raw
                                raw.replace(',', '.').toDoubleOrNull()?.let { v ->
                                    targetWeightKg = v.coerceIn(0.0, 999.0)
                                }
                            },
                            singleLine = true,
                            textStyle = TextStyle(
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = tokens.palette.onSurface,
                                textAlign = TextAlign.Center
                            ),
                            cursorBrush = SolidColor(tokens.accentColor),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { focusManager.clearFocus() }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("plate_calc_weight_input")
                        )
                    }

                    IronPulseTonalSurface(
                        onClick = {
                            focusManager.clearFocus()
                            val next = ((targetWeightKg + 2.5) * 100.0).roundToInt() / 100.0
                            targetWeightKg = next.coerceAtMost(999.0)
                        },
                        shape = tokens.adaptiveShape(12.dp),
                        baseColor = tokens.accentColor.copy(alpha = 0.16f),
                        isAccent = false,
                        border = null,
                        modifier = Modifier
                            .height(48.dp)
                            .width(64.dp)
                            .testTag("plate_calc_target_inc")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "+2.5",
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = tokens.accentTextColor
                            )
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                BarbellPlatesBreakdownPanel(
                    plan = loadPlan,
                    barbellPrefs = barbellPrefs,
                    onUpdatePrefs = onUpdatePrefs,
                    lang = lang
                )
            } else {
                OneRmEstimatorPanel(
                    reps = targetReps,
                    onChangeReps = { targetReps = it.coerceIn(1, 30) },
                    estimate = oneRmEstimate,
                    onPickZone = { zoneWeight, startRep ->
                        targetWeightKg = zoneWeight
                        targetReps = startRep
                        selectedTab = 0
                    },
                    lang = lang
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BarbellPlatesBreakdownPanel(
    plan: BarbellLoadPlan,
    barbellPrefs: BarbellToolPreferences,
    onUpdatePrefs: (BarbellToolPreferences) -> Unit,
    lang: AppLanguage
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Barbell Diagram Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(tokens.cardShape)
                .background(tokens.wellBg)
                .border(1.dp, tokens.dividerColor, tokens.cardShape)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = lang.t("Visual Pelat per Sisi", "Plates Per Side"),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurfaceVariant
                )
                Text(
                    text = "${BarbellPlateCalculator.formatPlateWeight(plan.achievedWeightKg)} kg",
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.accentTextColor,
                    modifier = Modifier.testTag("plate_calc_achieved_text")
                )
            }

            BarbellVisualCanvas(
                perSidePlates = plan.perSidePlates,
                barColor = tokens.mutedTextColor,
                collarColor = tokens.palette.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp)
                    .testTag("plate_calc_barbell_canvas")
            )

            if (plan.perSidePlates.isEmpty()) {
                Text(
                    text = lang.t(
                        "Gunakan bar kosong (${BarbellPlateCalculator.formatPlateWeight(plan.barWeightKg)} kg) tanpa tambahan pelat.",
                        "Empty bar only (${BarbellPlateCalculator.formatPlateWeight(plan.barWeightKg)} kg) with no extra plates."
                    ),
                    fontSize = 12.sp,
                    color = tokens.mutedTextColor
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    plan.perSidePlates.forEach { alloc ->
                        val chipColor = plateColorForWeight(alloc.plateKg)
                        Row(
                            modifier = Modifier
                                .clip(tokens.adaptiveShape(10.dp))
                                .background(chipColor.copy(alpha = 0.16f))
                                .border(1.dp, chipColor.copy(alpha = 0.45f), tokens.adaptiveShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(tokens.adaptiveCircleOrBoxShape())
                                    .background(chipColor)
                            )
                            Text(
                                text = "${alloc.countPerSide}× ${BarbellPlateCalculator.formatPlateWeight(alloc.plateKg)} kg",
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = tokens.palette.onSurface
                            )
                        }
                    }
                }
            }

            if (!plan.isExactMatch) {
                val sign = if (plan.remainderDeltaKg > 0) "+" else ""
                Text(
                    text = lang.t(
                        "Terdekat dari pelat tersedia: ${BarbellPlateCalculator.formatPlateWeight(plan.achievedWeightKg)} kg ($sign${BarbellPlateCalculator.formatPlateWeight(plan.remainderDeltaKg)} kg).",
                        "Nearest achievable with enabled plates: ${BarbellPlateCalculator.formatPlateWeight(plan.achievedWeightKg)} kg ($sign${BarbellPlateCalculator.formatPlateWeight(plan.remainderDeltaKg)} kg)."
                    ),
                    fontSize = 11.5.sp,
                    color = tokens.warningColor
                )
            }
        }

        // Bar Weight Presets
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = lang.t("Berat Batang Barbel", "Barbell Bar Weight"),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BarbellPlateCalculator.BAR_PRESETS_KG.forEach { barKg ->
                    val selected = abs(barbellPrefs.barWeightKg - barKg) < 0.1
                    IronPulseTonalSurface(
                        onClick = {
                            onUpdatePrefs(barbellPrefs.copy(barWeightKg = barKg))
                        },
                        shape = tokens.buttonShape,
                        baseColor = if (selected) tokens.accentColor else tokens.controlBg,
                        isAccent = selected,
                        border = null,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("plate_calc_bar_${barKg.toInt()}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${barKg.toInt()} kg",
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selected) tokens.onAccentColor else tokens.palette.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Available Plates Inventory Toggles
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = lang.t("Pelat Tersedia di Gym", "Available Plates"),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BarbellPlateCalculator.ALL_STANDARD_PLATES.forEach { plateKg ->
                    val enabled = barbellPrefs.enabledPlatesKg.any { abs(it - plateKg) < 0.01 }
                    val chipColor = plateColorForWeight(plateKg)
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .tactilePress(disabledByPerf = noAnim)
                            .ironTonalControl(
                                tokens = tokens,
                                shape = tokens.adaptiveShape(12.dp),
                                baseColor = if (enabled) chipColor.copy(alpha = 0.18f) else tokens.wellBg,
                                isAccent = enabled
                            )
                            .border(
                                width = 1.dp,
                                color = if (enabled) chipColor.copy(alpha = 0.55f) else tokens.subtleBorderColor.copy(alpha = 0.4f),
                                shape = tokens.adaptiveShape(12.dp)
                            )
                            .clip(tokens.adaptiveShape(12.dp))
                            .clickable(role = Role.Checkbox) {
                                val next = barbellPrefs.enabledPlatesKg.toMutableSet()
                                val existing = next.firstOrNull { abs(it - plateKg) < 0.01 }
                                if (existing != null) {
                                    if (next.size > 1) next.remove(existing)
                                } else {
                                    next.add(plateKg)
                                }
                                onUpdatePrefs(barbellPrefs.copy(enabledPlatesKg = next))
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("plate_toggle_${BarbellPlateCalculator.formatPlateWeight(plateKg)}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${BarbellPlateCalculator.formatPlateWeight(plateKg)} kg",
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 12.sp,
                            fontWeight = if (enabled) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (enabled) tokens.palette.onSurface else tokens.mutedTextColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OneRmEstimatorPanel(
    reps: Int,
    onChangeReps: (Int) -> Unit,
    estimate: com.fathan.ironpulse.model.OneRmEstimateResult,
    onPickZone: (Double, Int) -> Unit,
    lang: AppLanguage
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Reps Stepper
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(tokens.adaptiveShape(14.dp))
                .background(tokens.wellBg)
                .border(1.dp, tokens.subtleBorderColor.copy(alpha = 0.6f), tokens.adaptiveShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = lang.t("Repetisi Berhasil", "Reps Completed"),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurfaceVariant
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IronPulseTonalSurface(
                    onClick = { onChangeReps((reps - 1).coerceAtLeast(1)) },
                    shape = tokens.adaptiveShape(10.dp),
                    baseColor = tokens.controlBg,
                    border = null,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("onerm_reps_dec")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "-1",
                            fontFamily = tokens.fontPack.monoFont,
                            fontWeight = FontWeight.ExtraBold,
                            color = tokens.palette.onSurface
                        )
                    }
                }
                Text(
                    text = "$reps",
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.palette.onSurface,
                    modifier = Modifier.width(34.dp),
                    textAlign = TextAlign.Center
                )
                IronPulseTonalSurface(
                    onClick = { onChangeReps((reps + 1).coerceAtMost(30)) },
                    shape = tokens.adaptiveShape(10.dp),
                    baseColor = tokens.accentColor.copy(alpha = 0.16f),
                    border = null,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("onerm_reps_inc")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "+1",
                            fontFamily = tokens.fontPack.monoFont,
                            fontWeight = FontWeight.ExtraBold,
                            color = tokens.accentTextColor
                        )
                    }
                }
            }
        }

        // Estimated 1RM Hero Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(tokens.cardShape)
                .background(tokens.accentColor.copy(alpha = 0.11f))
                .border(1.dp, tokens.accentColor.copy(alpha = 0.35f), tokens.cardShape)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = lang.t("ESTIMASI 1 REP MAKSIMAL (1RM)", "ESTIMATED 1-REP MAX (1RM)"),
                fontFamily = tokens.fontPack.monoFont,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = tokens.accentTextColor
            )
            Text(
                text = "${BarbellPlateCalculator.formatPlateWeight(estimate.estimated1RmKg)} kg",
                fontFamily = tokens.fontPack.monoFont,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = tokens.palette.onSurface,
                modifier = Modifier.testTag("onerm_result_value")
            )
            Text(
                text = "Epley ${BarbellPlateCalculator.formatPlateWeight(estimate.epleyKg)} kg · Brzycki ${BarbellPlateCalculator.formatPlateWeight(estimate.brzyckiKg)} kg",
                fontFamily = tokens.fontPack.monoFont,
                fontSize = 11.5.sp,
                color = tokens.mutedTextColor
            )
        }

        // Training Zone Table
        if (estimate.zones.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = lang.t(
                        "Zona Latihan (%1RM) — Ketuk untuk Muat Pelat",
                        "Training Zones (%1RM) — Tap to Load Plates"
                    ),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurfaceVariant
                )
                estimate.zones.forEach { zone ->
                    val startRep = Regex("\\d+").find(zone.targetRepsLabel)?.value?.toIntOrNull() ?: 8
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .tactilePress(disabledByPerf = noAnim)
                            .clip(tokens.adaptiveShape(12.dp))
                            .background(tokens.wellBg)
                            .border(1.dp, tokens.subtleBorderColor.copy(alpha = 0.55f), tokens.adaptiveShape(12.dp))
                            .clickable {
                                onPickZone(zone.nearestAchievableWeightKg, startRep)
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("onerm_zone_${zone.percent}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(tokens.adaptiveShape(8.dp))
                                .background(tokens.accentColor.copy(alpha = 0.14f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${zone.percent}%",
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = tokens.accentTextColor
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${zone.targetRepsLabel} · ${lang.t(zone.focusId, zone.focusEn)}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = tokens.palette.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "${BarbellPlateCalculator.formatPlateWeight(zone.nearestAchievableWeightKg)} kg",
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tokens.accentTextColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BarbellVisualCanvas(
    perSidePlates: List<PlateAllocation>,
    barColor: Color,
    collarColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val centerY = size.height * 0.5f
        val barThickness = 8.dp.toPx()
        val shaftLeft = 10.dp.toPx()
        val shaftRight = size.width - 10.dp.toPx()

        // Main bar shaft
        drawRoundRect(
            color = barColor.copy(alpha = 0.55f),
            topLeft = Offset(shaftLeft, centerY - barThickness / 2f),
            size = Size(shaftRight - shaftLeft, barThickness),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )

        val centerSpanHalf = (size.width * 0.19f).coerceAtLeast(36.dp.toPx())
        val leftCollarX = size.width * 0.5f - centerSpanHalf
        val rightCollarX = size.width * 0.5f + centerSpanHalf
        val collarW = 6.dp.toPx()
        val collarH = 22.dp.toPx()

        drawRoundRect(
            color = collarColor,
            topLeft = Offset(leftCollarX - collarW, centerY - collarH / 2f),
            size = Size(collarW, collarH),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        drawRoundRect(
            color = collarColor,
            topLeft = Offset(rightCollarX, centerY - collarH / 2f),
            size = Size(collarW, collarH),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )

        // Expand plates sequentially from inner collar outward (heaviest closest to center)
        val expanded = buildList {
            for (alloc in perSidePlates) {
                repeat(alloc.countPerSide.coerceAtMost(8)) {
                    add(alloc.plateKg)
                }
            }
        }
        val gap = 2.5.dp.toPx()
        val maxSleeveSpace = (leftCollarX - collarW - shaftLeft - 6.dp.toPx()).coerceAtLeast(16.dp.toPx())
        val totalRawWidth = expanded.sumOf { plateThicknessDp(it).toDouble() }.toFloat().dp.toPx() +
            (expanded.size - 1).coerceAtLeast(0) * gap
        val widthScale = if (totalRawWidth > maxSleeveSpace && totalRawWidth > 0f) {
            maxSleeveSpace / totalRawWidth
        } else {
            1f
        }

        var cursorLeft = leftCollarX - collarW - gap
        var cursorRight = rightCollarX + collarW + gap
        for (plateKg in expanded) {
            val w = plateThicknessDp(plateKg).dp.toPx() * widthScale
            val h = (size.height * plateHeightFraction(plateKg)).coerceAtMost(size.height - 6.dp.toPx())
            val color = plateColorForWeight(plateKg)
            val corner = CornerRadius(3.dp.toPx(), 3.dp.toPx())

            // Left sleeve plate
            val lx = cursorLeft - w
            drawRoundRect(
                color = color,
                topLeft = Offset(lx, centerY - h / 2f),
                size = Size(w, h),
                cornerRadius = corner
            )
            cursorLeft = lx - gap

            // Right sleeve plate
            drawRoundRect(
                color = color,
                topLeft = Offset(cursorRight, centerY - h / 2f),
                size = Size(w, h),
                cornerRadius = corner
            )
            cursorRight += w + gap
        }
    }
}

private fun plateColorForWeight(plateKg: Double): Color = when {
    plateKg >= 24.0 -> Color(0xFFDC2626)
    plateKg >= 19.0 -> Color(0xFF2563EB)
    plateKg >= 14.0 -> Color(0xFFEAB308)
    plateKg >= 9.0 -> Color(0xFF16A34A)
    plateKg >= 4.5 -> Color(0xFFE2E8F0)
    plateKg >= 2.0 -> Color(0xFF64748B)
    else -> Color(0xFF94A3B8)
}

private fun plateHeightFraction(plateKg: Double): Float = when {
    plateKg >= 24.0 -> 0.90f
    plateKg >= 19.0 -> 0.84f
    plateKg >= 14.0 -> 0.76f
    plateKg >= 9.0 -> 0.68f
    plateKg >= 4.5 -> 0.56f
    plateKg >= 2.0 -> 0.45f
    else -> 0.36f
}

private fun plateThicknessDp(plateKg: Double): Float = when {
    plateKg >= 24.0 -> 13f
    plateKg >= 19.0 -> 11f
    plateKg >= 14.0 -> 10f
    plateKg >= 9.0 -> 9f
    plateKg >= 4.5 -> 7f
    plateKg >= 2.0 -> 6f
    else -> 5f
}
