package com.fathan.ironpulse.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fathan.ironpulse.model.ExerciseItem
import com.fathan.ironpulse.model.ExerciseTrackingMode
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.PulseLoadSuggestion
import com.fathan.ironpulse.model.TimerDirection
import com.fathan.ironpulse.model.WorkoutLogEntry
import com.fathan.ironpulse.model.WorkoutSetLog
import com.fathan.ironpulse.ui.components.AnimatedMetricText
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.IronPulseMotion
import com.fathan.ironpulse.ui.components.PulseLoadSuggestionPill
import com.fathan.ironpulse.ui.components.ThemedIcon
import com.fathan.ironpulse.ui.components.tactilePress
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.theme.ironTonalControl
import com.fathan.ironpulse.ui.viewmodel.ExerciseTimerUiState
import com.fathan.ironpulse.ui.viewmodel.RestTimerDisplayState
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GymFocusHudStage(
    index: Int,
    totalExercises: Int,
    entry: WorkoutLogEntry,
    spec: ExerciseItem?,
    notesExpanded: Boolean,
    onToggleNotes: () -> Unit,
    restBarDismissed: Boolean,
    restTimerFlow: StateFlow<RestTimerDisplayState>,
    exerciseTimersFlow: StateFlow<Map<String, ExerciseTimerUiState>>,
    cooldownSecondsFlow: StateFlow<Int>,
    onPrevExercise: () -> Unit,
    onNextExercise: () -> Unit,
    onStartRest: (Int) -> Unit,
    onAdjustRest: (Int) -> Unit,
    onToggleRestPause: () -> Unit,
    onDismissRest: () -> Unit,
    onUndismissRest: () -> Unit,
    onToggleSetComplete: (Int) -> Unit,
    onUpdateSetMetrics: (Int, Double, Int) -> Unit,
    onUpdateSetDuration: (Int, Int) -> Unit,
    onToggleExerciseTimer: (Int) -> Unit,
    onResetExerciseTimer: () -> Unit,
    onSelectExerciseTimerSet: (Int) -> Unit,
    onChangeTimerDirection: (TimerDirection) -> Unit,
    onSaveExerciseTimer: () -> Unit,
    onAddSet: () -> Unit,
    onRemoveSet: () -> Unit,
    secUnit: String,
    modifier: Modifier = Modifier,
    onOpenPlateCalculator: ((Double, Int) -> Unit)? = null,
    coachSuggestion: PulseLoadSuggestion? = null,
    onApplyCoachSuggestion: ((PulseLoadSuggestion) -> Unit)? = null,
    showInlineRestCard: Boolean = true,
    allowRepAndDurationEdit: Boolean = false
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations

    val mode = spec?.trackingMode ?: entry.trackingMode
    val usesWeight = GymModelHelpers.resolveUsesWeight(
        usesWeight = entry.usesWeight,
        trackingMode = mode,
        targetWeightKg = spec?.targetWeightKg ?: entry.sets.firstOrNull()?.weightKg ?: 0.0,
        equipment = spec?.equipment
    )
    val defaultTargetDur = GymModelHelpers.resolveTargetDurationSeconds(
        spec?.targetDurationSeconds ?: entry.targetDurationSeconds,
        spec?.targetReps
    )
    val doneCount = entry.sets.count { it.completed }
    val allDone = entry.sets.isNotEmpty() && doneCount == entry.sets.size
    val firstIncompleteSet = entry.sets.firstOrNull { !it.completed }?.setNumber
        ?: entry.sets.firstOrNull()?.setNumber ?: 1

    var selectedSetNumber by remember(entry.exerciseId) {
        mutableIntStateOf(firstIncompleteSet)
    }
    var lastAutoTargetSet by remember(entry.exerciseId) {
        mutableIntStateOf(firstIncompleteSet)
    }
    LaunchedEffect(entry.exerciseId, firstIncompleteSet, entry.sets.size) {
        if (entry.sets.none { it.setNumber == selectedSetNumber }) {
            selectedSetNumber = firstIncompleteSet
        } else if (firstIncompleteSet != lastAutoTargetSet) {
            selectedSetNumber = firstIncompleteSet
        }
        lastAutoTargetSet = firstIncompleteSet
    }

    val activeSet = entry.sets.firstOrNull { it.setNumber == selectedSetNumber }
        ?: entry.sets.firstOrNull()
        ?: WorkoutSetLog(setNumber = 1, weightKg = 0.0, reps = 10, completed = false)

    val summaryParts = remember(entry, spec, mode, usesWeight, defaultTargetDur, lang) {
        buildList {
            add(entry.muscleGroup.label(lang))
            if (spec != null) {
                if (mode == ExerciseTrackingMode.TIMER) {
                    add("${lang.t("Target", "Target")} ${spec.targetSets}×${GymModelHelpers.formatCompactDuration(defaultTargetDur, lang)}")
                } else {
                    add("${lang.t("Target", "Target")} ${spec.targetSets}×${spec.targetReps}")
                }
            }
            if (!spec?.equipment.isNullOrBlank()) {
                add(spec!!.equipment)
            } else if (!usesWeight) {
                add(lang.t("Tanpa Beban", "Bodyweight"))
            }
        }.joinToString(" · ")
    }

    val doneGreen = if (tokens.isLightTheme) Color(0xFF15803D) else Color(0xFF4ADE80)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .testTag("gym_focus_hud_stage")
    ) {
        val isWideStage = maxWidth >= 700.dp

        @Composable
        fun HeaderSection() {
            // 1. CLEAN EXERCISE HEADER CARD (Prev/Next + Title + Summary & Form Drawer)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .ironGlassSurface(
                        tokens = tokens,
                        elevated = true,
                        radiusOverride = tokens.cardRadius,
                        ambientGlowColor = null,
                        borderOverride = if (allDone) doneGreen.copy(alpha = 0.45f) else tokens.dividerColor
                    )
                    .then(if (noAnim) Modifier else Modifier.animateContentSize(IronPulseMotion.FluidCardSpring))
                    .padding(16.dp)
                    .testTag("hud_exercise_header_card"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val hasPrev = index > 0 && totalExercises > 1
                    IronPulseTonalSurface(
                        onClick = onPrevExercise,
                        enabled = hasPrev,
                        shape = tokens.buttonShape,
                        baseColor = if (hasPrev) tokens.controlBg else tokens.wellBg.copy(alpha = 0.45f),
                        glossAlphaMultiplier = if (hasPrev) 1f else 0.35f,
                        border = BorderStroke(1.dp, tokens.dividerColor),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("hud_prev_exercise")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            ThemedIcon(
                                icon = IronPulseIcon.CHEVRON_LEFT,
                                contentDescription = lang.t("Latihan sebelumnya", "Previous exercise"),
                                tint = if (hasPrev) tokens.palette.onSurface else tokens.mutedTextColor.copy(alpha = 0.35f),
                                size = 22.dp
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        val statusTint by animateColorAsState(
                            targetValue = if (allDone) doneGreen else tokens.accentTextColor,
                            animationSpec = if (noAnim) tween(0) else tween(220),
                            label = "hudHeaderStatusTint"
                        )
                        Text(
                            text = "${(index + 1).toString().padStart(2, '0')} / ${totalExercises.toString().padStart(2, '0')} · $doneCount/${entry.sets.size} ${lang.t("Set", "Sets")}",
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusTint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = entry.name,
                            fontFamily = tokens.fontPack.displayFont,
                            fontSize = 22.sp,
                            lineHeight = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.3).sp,
                            color = tokens.palette.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hud_exercise_title")
                        )
                    }

                    val hasNext = index < totalExercises - 1 && totalExercises > 1
                    IronPulseTonalSurface(
                        onClick = onNextExercise,
                        enabled = hasNext,
                        shape = tokens.buttonShape,
                        baseColor = if (hasNext) tokens.controlBg else tokens.wellBg.copy(alpha = 0.45f),
                        glossAlphaMultiplier = if (hasNext) 1f else 0.35f,
                        border = BorderStroke(1.dp, tokens.dividerColor),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("hud_next_exercise")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            ThemedIcon(
                                icon = IronPulseIcon.CHEVRON_RIGHT,
                                contentDescription = lang.t("Latihan berikutnya", "Next exercise"),
                                tint = if (hasNext) tokens.palette.onSurface else tokens.mutedTextColor.copy(alpha = 0.35f),
                                size = 22.dp
                            )
                        }
                    }
                }

                // Crisp progress rule for active exercise sets
                val targetSetFraction = if (entry.sets.isEmpty()) 0f else (doneCount.toFloat() / entry.sets.size.toFloat()).coerceIn(0f, 1f)
                val animSetFraction by androidx.compose.animation.core.animateFloatAsState(
                    targetValue = targetSetFraction,
                    animationSpec = if (noAnim) tween(0) else spring(dampingRatio = 0.72f, stiffness = 460f),
                    label = "hudSetProgress"
                )
                val hudBarShape = tokens.adaptiveShape(2.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(hudBarShape)
                        .background(tokens.dividerColor)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animSetFraction.coerceAtLeast(0.02f))
                            .height(4.dp)
                            .clip(hudBarShape)
                            .background(if (allDone) doneGreen else tokens.accentColor)
                    )
                }

                // Merged compact summary strip + 48.dp form cue toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(tokens.cardShape)
                        .background(tokens.wellBg)
                        .border(1.dp, tokens.dividerColor, tokens.cardShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("hud_summary_line"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = summaryParts,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = tokens.palette.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (!spec?.notes.isNullOrBlank()) {
                        IronPulseTonalSurface(
                            onClick = onToggleNotes,
                            shape = tokens.buttonShape,
                            baseColor = tokens.controlBg,
                            border = BorderStroke(1.dp, tokens.dividerColor),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("hud_notes_toggle"),
                            visualModifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = lang.t("Teknik", "Form"),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tokens.palette.onSurface
                                )
                                ThemedIcon(
                                    icon = if (notesExpanded) IronPulseIcon.EXPAND_LESS else IronPulseIcon.EXPAND_MORE,
                                    contentDescription = null,
                                    tint = tokens.mutedTextColor,
                                    size = 14.dp
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = notesExpanded && !spec?.notes.isNullOrBlank(),
                    enter = if (noAnim) EnterTransition.None else expandVertically(IronPulseMotion.FluidCardSpring) + fadeIn(tween(180)),
                    exit = if (noAnim) ExitTransition.None else shrinkVertically(IronPulseMotion.FluidCardSpring) + fadeOut(tween(140))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(tokens.cardShape)
                            .background(tokens.wellBg)
                            .border(1.dp, tokens.dividerColor, tokens.cardShape)
                            .padding(12.dp)
                            .testTag("hud_notes_drawer")
                    ) {
                        Text(
                            text = spec?.notes ?: "",
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            color = tokens.palette.onSurface.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        @Composable
        fun InlineSetTableSection() {
            // 2. DENSE INLINE SET LEDGER TABLE + ADD / REMOVE SET
            val targetCellText = remember(spec, mode, usesWeight, defaultTargetDur, lang) {
                when {
                    spec == null -> "--"
                    mode == ExerciseTrackingMode.TIMER -> GymModelHelpers.formatCompactDuration(defaultTargetDur, lang)
                    usesWeight && spec.targetWeightKg > 0.0 -> "${GymModelHelpers.formatWeight(spec.targetWeightKg)}×${spec.targetReps}"
                    else -> "${spec.targetReps} ${lang.t("rep", "reps")}"
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .ironGlassSurface(
                        tokens = tokens,
                        radiusOverride = tokens.cardRadius,
                        borderOverride = tokens.dividerColor
                    )
                    .testTag("hud_set_selector_row")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = lang.t("DAFTAR SET", "SET LEDGER"),
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.9.sp,
                            color = tokens.accentTextColor
                        )
                        Text(
                            text = lang.t(
                                "$doneCount dari ${entry.sets.size} set selesai · ketuk baris untuk pilih",
                                "$doneCount of ${entry.sets.size} sets done · tap row to select"
                            ),
                            fontSize = 11.5.sp,
                            color = tokens.mutedTextColor
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IronPulseTonalSurface(
                            onClick = onRemoveSet,
                            enabled = entry.sets.size > 1,
                            shape = tokens.buttonShape,
                            baseColor = if (entry.sets.size > 1) tokens.controlBg else tokens.wellBg.copy(alpha = 0.45f),
                            glossAlphaMultiplier = if (entry.sets.size > 1) 1f else 0.35f,
                            border = BorderStroke(1.dp, tokens.dividerColor),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("hud_remove_set")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                ThemedIcon(
                                    icon = IronPulseIcon.REMOVE,
                                    contentDescription = lang.t("Kurangi Set", "Remove Set"),
                                    tint = if (entry.sets.size > 1) tokens.palette.onSurface else tokens.mutedTextColor.copy(alpha = 0.35f),
                                    size = 20.dp
                                )
                            }
                        }

                        IronPulseTonalSurface(
                            onClick = onAddSet,
                            enabled = entry.sets.size < 12,
                            shape = tokens.buttonShape,
                            baseColor = if (entry.sets.size < 12) tokens.accentColor.copy(alpha = 0.14f) else tokens.wellBg.copy(alpha = 0.45f),
                            glossAlphaMultiplier = if (entry.sets.size < 12) 1f else 0.35f,
                            border = BorderStroke(
                                1.dp,
                                if (entry.sets.size < 12) tokens.accentColor.copy(alpha = 0.40f) else tokens.dividerColor
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("hud_add_set")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                ThemedIcon(
                                    icon = IronPulseIcon.ADD,
                                    contentDescription = lang.t("Tambah Set", "Add Set"),
                                    tint = if (entry.sets.size < 12) tokens.accentTextColor else tokens.mutedTextColor.copy(alpha = 0.35f),
                                    size = 20.dp
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = tokens.dividerColor)

                // Column Headers
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(tokens.wellBg)
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SET",
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.mutedTextColor,
                        modifier = Modifier.width(44.dp)
                    )
                    Text(
                        text = lang.t("TARGET", "TARGET"),
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.mutedTextColor,
                        modifier = Modifier.weight(1f)
                    )
                    if (usesWeight) {
                        Text(
                            text = lang.t("BEBAN", "LOAD"),
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.mutedTextColor,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(0.9f)
                        )
                    }
                    Text(
                        text = if (mode == ExerciseTrackingMode.TIMER) lang.t("WAKTU", "TIME") else lang.t("REP", "REPS"),
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.mutedTextColor,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.8f)
                    )
                    Box(modifier = Modifier.width(34.dp), contentAlignment = Alignment.CenterEnd) {
                        Text(
                            text = lang.t("CEK", "OK"),
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.mutedTextColor
                        )
                    }
                }

                // Inline Set Rows
                entry.sets.forEach { s ->
                    val isSelected = s.setNumber == activeSet.setNumber
                    val rowBg by animateColorAsState(
                        targetValue = when {
                            isSelected -> tokens.accentColor.copy(alpha = 0.11f)
                            s.completed -> Color(0x1016A34A)
                            else -> Color.Transparent
                        },
                        animationSpec = if (noAnim) tween(0) else tween(180),
                        label = "hudSetRowBg"
                    )
                    val indicatorColor = when {
                        isSelected && s.completed -> doneGreen
                        isSelected -> tokens.accentColor
                        s.completed -> doneGreen.copy(alpha = 0.55f)
                        else -> Color.Transparent
                    }
                    val rowDur = if (s.durationSeconds > 0) s.durationSeconds else defaultTargetDur

                    HorizontalDivider(color = tokens.dividerColor.copy(alpha = 0.7f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .heightIn(min = 48.dp)
                            .background(rowBg)
                            .clickable {
                                selectedSetNumber = s.setNumber
                                if (mode == ExerciseTrackingMode.TIMER) {
                                    onSelectExerciseTimerSet(s.setNumber)
                                }
                            }
                            .testTag("hud_set_pill_${s.setNumber}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .fillMaxHeight()
                                .background(indicatorColor)
                        )
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 11.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(44.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    text = "S${s.setNumber}",
                                    fontFamily = tokens.fontPack.monoFont,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = when {
                                        isSelected -> tokens.accentTextColor
                                        s.completed -> doneGreen
                                        else -> tokens.palette.onSurface
                                    }
                                )
                            }
                            Text(
                                text = targetCellText,
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = tokens.mutedTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (usesWeight) {
                                Text(
                                    text = "${GymModelHelpers.formatWeight(s.weightKg)} kg",
                                    fontFamily = tokens.fontPack.monoFont,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = tokens.palette.onSurface,
                                    textAlign = TextAlign.End,
                                    maxLines = 1,
                                    modifier = Modifier.weight(0.9f)
                                )
                            }
                            Text(
                                text = if (mode == ExerciseTrackingMode.TIMER) {
                                    GymModelHelpers.formatTimerClock(rowDur)
                                } else {
                                    "${s.reps} ${lang.t("rep", "rep")}"
                                },
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = tokens.palette.onSurface,
                                textAlign = TextAlign.End,
                                maxLines = 1,
                                modifier = Modifier.weight(0.8f)
                            )
                            Box(
                                modifier = Modifier.width(34.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                if (s.completed) {
                                    ThemedIcon(
                                        icon = IronPulseIcon.CHECK_CIRCLE,
                                        contentDescription = lang.t("Selesai", "Done"),
                                        tint = doneGreen,
                                        size = 18.dp
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(tokens.adaptiveShape(4.dp))
                                            .border(
                                                1.5.dp,
                                                if (isSelected) tokens.accentColor else tokens.dividerColor,
                                                tokens.adaptiveShape(4.dp)
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        @Composable
        fun ActiveSetSection() {
            // 3. FOCUSED ACTIVE SET CARD (CLEAN TONAL STEPPERS + PRIMARY CTA)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .ironGlassSurface(
                        tokens = tokens,
                        elevated = true,
                        radiusOverride = tokens.cardRadius,
                        ambientGlowColor = null,
                        borderOverride = if (activeSet.completed) doneGreen.copy(alpha = 0.45f) else tokens.dividerColor
                    )
                    .padding(16.dp)
                    .testTag("hud_active_set_card"),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "SET #${activeSet.setNumber}",
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (activeSet.completed) doneGreen else tokens.accentTextColor
                        )
                        Text(
                            text = "/ ${entry.sets.size}",
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 13.sp,
                            color = tokens.mutedTextColor
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val targetChipText = if (spec != null) {
                            if (mode == ExerciseTrackingMode.TIMER) {
                                "${lang.t("Target", "Target")} ${GymModelHelpers.formatCompactDuration(defaultTargetDur, lang)}"
                            } else if (usesWeight && spec.targetWeightKg > 0.0) {
                                "${lang.t("Target", "Target")} ${GymModelHelpers.formatWeight(spec.targetWeightKg)} kg × ${spec.targetReps}"
                            } else {
                                "${lang.t("Target", "Target")} ${spec.targetReps} ${lang.t("rep", "reps")}"
                            }
                        } else null
                        if (targetChipText != null) {
                            Box(
                                modifier = Modifier
                                    .clip(tokens.adaptiveShape(6.dp))
                                    .background(tokens.controlBg)
                                    .border(1.dp, tokens.dividerColor, tokens.adaptiveShape(6.dp))
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                                    .testTag("hud_active_target_pill")
                            ) {
                                Text(
                                    text = targetChipText,
                                    fontFamily = tokens.fontPack.monoFont,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tokens.mutedTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(tokens.adaptiveShape(6.dp))
                                .background(
                                    if (activeSet.completed) Color(0x1E16A34A)
                                    else tokens.accentColor.copy(alpha = 0.14f)
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (activeSet.completed) {
                                    lang.t("Selesai", "Completed")
                                } else if (activeSet.setNumber == firstIncompleteSet) {
                                    lang.t("Set Aktif", "Active Set")
                                } else {
                                    lang.t("Berikutnya", "Queued")
                                },
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (activeSet.completed) doneGreen else tokens.accentTextColor
                            )
                        }
                    }
                }

            if (mode == ExerciseTrackingMode.TIMER) {
                HudExerciseTimerStage(
                    entry = entry,
                    spec = spec,
                    activeSet = activeSet,
                    defaultTargetDur = defaultTargetDur,
                    exerciseTimersFlow = exerciseTimersFlow,
                    onToggleExerciseTimer = onToggleExerciseTimer,
                    onResetExerciseTimer = onResetExerciseTimer,
                    onChangeTimerDirection = onChangeTimerDirection,
                    onSaveExerciseTimer = onSaveExerciseTimer
                )

                val rowDur = if (activeSet.durationSeconds > 0) activeSet.durationSeconds else defaultTargetDur
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (usesWeight) {
                        HudGiantStepper(
                            label = "${lang.t("Beban", "Weight")} (kg)",
                            valueText = GymModelHelpers.formatWeight(activeSet.weightKg),
                            decrementLabel = "-2.5",
                            incrementLabel = "+2.5",
                            onDecrement = {
                                val next = ((activeSet.weightKg - 2.5) * 10.0).roundToInt() / 10.0
                                onUpdateSetMetrics(activeSet.setNumber, next.coerceAtLeast(0.0), activeSet.reps)
                            },
                            onIncrement = {
                                val next = ((activeSet.weightKg + 2.5) * 10.0).roundToInt() / 10.0
                                onUpdateSetMetrics(activeSet.setNumber, next.coerceAtMost(999.0), activeSet.reps)
                            },
                            quickSteps = listOf(
                                HudQuickStep("-5", "hud_weight_quick_m5") {
                                    val next = ((activeSet.weightKg - 5.0) * 10.0).roundToInt() / 10.0
                                    onUpdateSetMetrics(activeSet.setNumber, next.coerceAtLeast(0.0), activeSet.reps)
                                },
                                HudQuickStep("+1.25", "hud_weight_quick_p1_25", isAccent = true) {
                                    val next = ((activeSet.weightKg + 1.25) * 100.0).roundToInt() / 100.0
                                    onUpdateSetMetrics(activeSet.setNumber, next.coerceAtMost(999.0), activeSet.reps)
                                },
                                HudQuickStep("+5", "hud_weight_quick_p5", isAccent = true) {
                                    val next = ((activeSet.weightKg + 5.0) * 10.0).roundToInt() / 10.0
                                    onUpdateSetMetrics(activeSet.setNumber, next.coerceAtMost(999.0), activeSet.reps)
                                }
                            ),
                            onDirectEdit = { raw ->
                                val parsed = raw.replace(',', '.').toDoubleOrNull()
                                if (parsed != null) {
                                    onUpdateSetMetrics(activeSet.setNumber, parsed.coerceIn(0.0, 999.0), activeSet.reps)
                                }
                            },
                            cardTag = "hud_weight_stepper",
                            decTag = "hud_weight_dec",
                            incTag = "hud_weight_inc",
                            valueTag = "hud_weight_value",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (allowRepAndDurationEdit) {
                        HudGiantStepper(
                            label = lang.t("Durasi Target", "Target Duration"),
                            valueText = GymModelHelpers.formatTimerClock(rowDur),
                            decrementLabel = "-10$secUnit",
                            incrementLabel = "+10$secUnit",
                            onDecrement = {
                                onUpdateSetDuration(activeSet.setNumber, (rowDur - 10).coerceAtLeast(5))
                            },
                            onIncrement = {
                                onUpdateSetDuration(activeSet.setNumber, (rowDur + 10).coerceAtMost(10800))
                            },
                            quickSteps = listOf(
                                HudQuickStep("-30$secUnit", "hud_duration_quick_m30") {
                                    onUpdateSetDuration(activeSet.setNumber, (rowDur - 30).coerceAtLeast(5))
                                },
                                HudQuickStep("+30$secUnit", "hud_duration_quick_p30", isAccent = true) {
                                    onUpdateSetDuration(activeSet.setNumber, (rowDur + 30).coerceAtMost(10800))
                                }
                            ),
                            cardTag = "hud_duration_stepper",
                            decTag = "hud_duration_dec",
                            incTag = "hud_duration_inc",
                            valueTag = "hud_duration_value",
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        HudLockedTargetCard(
                            label = lang.t("Durasi Target", "Target Duration"),
                            valueText = GymModelHelpers.formatTimerClock(rowDur),
                            lockBadgeText = lang.t("Terkunci", "Locked"),
                            helperText = lang.t("Ikut jadwal", "Locked to plan"),
                            cardTag = "hud_duration_locked_card",
                            valueTag = "hud_duration_value",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (usesWeight) {
                        HudGiantStepper(
                            label = "${lang.t("Beban", "Weight")} (kg)",
                            valueText = GymModelHelpers.formatWeight(activeSet.weightKg),
                            decrementLabel = "-2.5",
                            incrementLabel = "+2.5",
                            onDecrement = {
                                val next = ((activeSet.weightKg - 2.5) * 10.0).roundToInt() / 10.0
                                onUpdateSetMetrics(activeSet.setNumber, next.coerceAtLeast(0.0), activeSet.reps)
                            },
                            onIncrement = {
                                val next = ((activeSet.weightKg + 2.5) * 10.0).roundToInt() / 10.0
                                onUpdateSetMetrics(activeSet.setNumber, next.coerceAtMost(999.0), activeSet.reps)
                            },
                            quickSteps = listOf(
                                HudQuickStep("-5", "hud_weight_quick_m5") {
                                    val next = ((activeSet.weightKg - 5.0) * 10.0).roundToInt() / 10.0
                                    onUpdateSetMetrics(activeSet.setNumber, next.coerceAtLeast(0.0), activeSet.reps)
                                },
                                HudQuickStep("+1.25", "hud_weight_quick_p1_25", isAccent = true) {
                                    val next = ((activeSet.weightKg + 1.25) * 100.0).roundToInt() / 100.0
                                    onUpdateSetMetrics(activeSet.setNumber, next.coerceAtMost(999.0), activeSet.reps)
                                },
                                HudQuickStep("+5", "hud_weight_quick_p5", isAccent = true) {
                                    val next = ((activeSet.weightKg + 5.0) * 10.0).roundToInt() / 10.0
                                    onUpdateSetMetrics(activeSet.setNumber, next.coerceAtMost(999.0), activeSet.reps)
                                }
                            ),
                            onDirectEdit = { raw ->
                                val parsed = raw.replace(',', '.').toDoubleOrNull()
                                if (parsed != null) {
                                    onUpdateSetMetrics(activeSet.setNumber, parsed.coerceIn(0.0, 999.0), activeSet.reps)
                                }
                            },
                            cardTag = "hud_weight_stepper",
                            decTag = "hud_weight_dec",
                            incTag = "hud_weight_inc",
                            valueTag = "hud_weight_value",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (allowRepAndDurationEdit) {
                        HudGiantStepper(
                            label = lang.t("Repetisi", "Reps"),
                            valueText = activeSet.reps.toString(),
                            decrementLabel = "-1",
                            incrementLabel = "+1",
                            onDecrement = {
                                onUpdateSetMetrics(activeSet.setNumber, activeSet.weightKg, (activeSet.reps - 1).coerceAtLeast(0))
                            },
                            onIncrement = {
                                onUpdateSetMetrics(activeSet.setNumber, activeSet.weightKg, (activeSet.reps + 1).coerceAtMost(999))
                            },
                            quickSteps = listOf(
                                HudQuickStep("-2", "hud_reps_quick_m2") {
                                    onUpdateSetMetrics(activeSet.setNumber, activeSet.weightKg, (activeSet.reps - 2).coerceAtLeast(0))
                                },
                                HudQuickStep("+2", "hud_reps_quick_p2", isAccent = true) {
                                    onUpdateSetMetrics(activeSet.setNumber, activeSet.weightKg, (activeSet.reps + 2).coerceAtMost(999))
                                }
                            ),
                            onDirectEdit = { raw ->
                                val parsed = raw.toIntOrNull()
                                if (parsed != null) {
                                    onUpdateSetMetrics(activeSet.setNumber, activeSet.weightKg, parsed.coerceIn(0, 999))
                                }
                            },
                            cardTag = "hud_reps_stepper",
                            decTag = "hud_reps_dec",
                            incTag = "hud_reps_inc",
                            valueTag = "hud_reps_value",
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        HudLockedTargetCard(
                            label = lang.t("Repetisi", "Reps"),
                            valueText = activeSet.reps.toString(),
                            lockBadgeText = lang.t("Terkunci", "Locked"),
                            helperText = lang.t("Ikut jadwal", "Locked to plan"),
                            cardTag = "hud_reps_locked_card",
                            valueTag = "hud_reps_value",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (usesWeight && onOpenPlateCalculator != null) {
                IronPulseTonalSurface(
                    onClick = { onOpenPlateCalculator(activeSet.weightKg, activeSet.reps) },
                    shape = tokens.buttonShape,
                    baseColor = tokens.controlBg,
                    border = BorderStroke(1.dp, tokens.dividerColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("hud_plate_calc_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemedIcon(
                                icon = IronPulseIcon.EXERCISES,
                                contentDescription = null,
                                tint = tokens.accentTextColor,
                                size = 16.dp
                            )
                            Text(
                                text = lang.t("Kalkulator Pelat Barbel & 1RM", "Barbell Plate & 1RM Calculator"),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = tokens.palette.onSurface
                            )
                        }
                        ThemedIcon(
                            icon = IronPulseIcon.FORWARD,
                            contentDescription = null,
                            tint = tokens.mutedTextColor,
                            size = 16.dp
                        )
                    }
                }
            }

            if (usesWeight && coachSuggestion != null && onApplyCoachSuggestion != null) {
                PulseLoadSuggestionPill(
                    suggestion = coachSuggestion,
                    currentWeightKg = activeSet.weightKg,
                    currentReps = activeSet.reps,
                    onApply = { onApplyCoachSuggestion(coachSuggestion) }
                )
            }

            if ((usesWeight && onOpenPlateCalculator != null) || (usesWeight && coachSuggestion != null && onApplyCoachSuggestion != null)) {
                HorizontalDivider(color = tokens.dividerColor.copy(alpha = 0.7f))
            }

            HudCompleteSetButton(
                setNumber = activeSet.setNumber,
                completed = activeSet.completed,
                cooldownSecondsFlow = cooldownSecondsFlow,
                secUnit = secUnit,
                onClick = { onToggleSetComplete(activeSet.setNumber) }
            )

            if (allDone && index < totalExercises - 1) {
                IronPulseTonalSurface(
                    onClick = onNextExercise,
                    shape = tokens.buttonShape,
                    baseColor = doneGreen.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, doneGreen.copy(alpha = 0.40f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("hud_quick_next_exercise")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = lang.t("Lanjut ke Gerakan Berikutnya", "Next Exercise"),
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = doneGreen
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        ThemedIcon(
                            icon = IronPulseIcon.FORWARD,
                            contentDescription = null,
                            tint = doneGreen,
                            size = 16.dp
                        )
                    }
                }
            }
        }
    }

        if (isWideStage) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                HeaderSection()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1.05f),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        InlineSetTableSection()
                        if (showInlineRestCard) {
                            HudRestTimerRingCard(
                                restTimerFlow = restTimerFlow,
                                restBarDismissed = restBarDismissed,
                                recommendedRestSeconds = spec?.restSeconds ?: 60,
                                secUnit = secUnit,
                                onStartRest = onStartRest,
                                onAdjustRest = onAdjustRest,
                                onToggleRestPause = onToggleRestPause,
                                onDismissRest = onDismissRest,
                                onUndismissRest = onUndismissRest
                            )
                        }
                    }
                    Box(modifier = Modifier.weight(0.95f)) {
                        ActiveSetSection()
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                HeaderSection()
                InlineSetTableSection()
                ActiveSetSection()
                if (showInlineRestCard) {
                    HudRestTimerRingCard(
                        restTimerFlow = restTimerFlow,
                        restBarDismissed = restBarDismissed,
                        recommendedRestSeconds = spec?.restSeconds ?: 60,
                        secUnit = secUnit,
                        onStartRest = onStartRest,
                        onAdjustRest = onAdjustRest,
                        onToggleRestPause = onToggleRestPause,
                        onDismissRest = onDismissRest,
                        onUndismissRest = onUndismissRest
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HudRestTimerRingCard(
    restTimerFlow: StateFlow<RestTimerDisplayState>,
    restBarDismissed: Boolean,
    recommendedRestSeconds: Int,
    secUnit: String,
    onStartRest: (Int) -> Unit,
    onAdjustRest: (Int) -> Unit,
    onToggleRestPause: () -> Unit,
    onDismissRest: () -> Unit,
    onUndismissRest: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val rest by restTimerFlow.collectAsStateWithLifecycle()

    LaunchedEffect(rest.isActive) {
        if (rest.isActive) onUndismissRest()
    }

    val restRunning = rest.isActive
    val restRemaining = rest.remainingSeconds
    val restTotal = rest.totalSeconds.coerceAtLeast(1)
    val showLargeRing = !restBarDismissed && (restRunning || (restRemaining in 1 until restTotal))

    if (showLargeRing) {
        val doneGreen = if (tokens.isLightTheme) Color(0xFF15803D) else Color(0xFF4ADE80)
        val ringColor = if (restRemaining == 0) doneGreen else tokens.accentColor
        val frac by animateFloatAsState(
            targetValue = (restRemaining.toFloat() / restTotal.toFloat()).coerceIn(0f, 1f),
            animationSpec = if (noAnim) tween(0) else tween(220),
            label = "hudRestCountdownArc"
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .ironGlassSurface(
                    tokens = tokens,
                    elevated = restRunning,
                    radiusOverride = tokens.cardRadius,
                    ambientGlowColor = null,
                    borderOverride = if (restRunning) ringColor.copy(alpha = 0.55f) else tokens.dividerColor
                )
                .padding(16.dp)
                .testTag("hud_rest_ring_card"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ThemedIcon(
                        icon = IronPulseIcon.TIMER,
                        contentDescription = null,
                        tint = ringColor,
                        size = 18.dp
                    )
                    Text(
                        text = rest.exerciseName.ifBlank { lang.t("Waktu Istirahat", "Rest Timer") },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.palette.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(tokens.adaptiveShape(6.dp))
                        .background(ringColor.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = when {
                            restRemaining == 0 -> lang.t("Selesai!", "Done!")
                            restRunning -> lang.t("Berjalan", "Active")
                            else -> lang.t("Dijeda", "Paused")
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ringColor
                    )
                }
            }

            // Clean Circular Countdown Ring (crisp flat stroke)
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .testTag("hud_rest_ring_visual"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 9.dp.toPx()
                    val inset = strokePx * 0.5f
                    val arcSize = Size(size.width - strokePx, size.height - strokePx)
                    val arcTopLeft = Offset(inset, inset)
                    drawArc(
                        color = tokens.dividerColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx)
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = 360f * frac,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = GymModelHelpers.formatRestDuration(restRemaining),
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (restRemaining == 0) tokens.successColor else tokens.palette.onSurface,
                        modifier = Modifier.testTag("hud_rest_time_text")
                    )
                    Text(
                        text = "/ ${GymModelHelpers.formatRestDuration(restTotal)}",
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 11.5.sp,
                        color = tokens.mutedTextColor
                    )
                }
            }

            // Quick Adjustment & Pause Controls: [-15d] [Jeda/Lanjut] [+15d]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IronPulseTonalSurface(
                    onClick = { onAdjustRest(-15) },
                    shape = tokens.buttonShape,
                    baseColor = tokens.controlBg,
                    border = null,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("hud_rest_minus_15")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "-15$secUnit",
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tokens.palette.onSurface
                        )
                    }
                }

                IronPulseButton(
                    onClick = onToggleRestPause,
                    shape = tokens.buttonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ringColor,
                        contentColor = if (restRemaining == 0) Color(0xFF0A0B0E) else tokens.onAccentColor
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(1.25f)
                        .height(48.dp)
                        .tactilePress(disabledByPerf = noAnim)
                        .testTag("hud_rest_toggle")
                ) {
                    ThemedIcon(
                        icon = if (restRunning) IronPulseIcon.PAUSE else IronPulseIcon.PLAY,
                        contentDescription = null,
                        size = 18.dp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (restRunning) lang.t("Jeda", "Pause") else lang.t("Lanjut", "Resume"),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp,
                        maxLines = 1
                    )
                }

                IronPulseTonalSurface(
                    onClick = { onAdjustRest(15) },
                    shape = tokens.buttonShape,
                    baseColor = tokens.controlBg,
                    border = null,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("hud_rest_plus_15")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "+15$secUnit",
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tokens.palette.onSurface
                        )
                    }
                }
            }

            IronPulseTonalSurface(
                onClick = onDismissRest,
                shape = tokens.buttonShape,
                baseColor = tokens.wellBg,
                border = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("hud_rest_skip")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    ThemedIcon(
                        icon = IronPulseIcon.CLOSE,
                        contentDescription = null,
                        tint = tokens.mutedTextColor,
                        size = 17.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = lang.t("Lewati Istirahat", "Skip Rest"),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.palette.onSurfaceVariant
                    )
                }
            }
        }
    } else {
        // Compact Idle Quick Rest Trigger Strip (Borderless Tonal)
        val presets = remember(recommendedRestSeconds) {
            listOf(recommendedRestSeconds, 45, 60, 90, 120).distinct()
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .ironGlassSurface(
                    tokens = tokens,
                    radiusOverride = tokens.cardRadius,
                    borderOverride = tokens.dividerColor
                )
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("hud_rest_idle_strip"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ThemedIcon(
                    icon = IronPulseIcon.TIMER,
                    contentDescription = null,
                    tint = tokens.accentColor,
                    size = 16.dp
                )
                Text(
                    text = lang.t("Istirahat Cepat", "Quick Rest"),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurface
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                presets.forEach { secs ->
                    val isRecommended = secs == recommendedRestSeconds
                    IronPulseTonalSurface(
                        onClick = { onStartRest(secs) },
                        shape = tokens.buttonShape,
                        baseColor = if (isRecommended) tokens.accentColor.copy(alpha = 0.16f) else tokens.controlBg,
                        isAccent = isRecommended,
                        border = BorderStroke(
                            1.dp,
                            if (isRecommended) tokens.accentColor.copy(alpha = 0.45f) else tokens.dividerColor
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("hud_rest_preset_$secs")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$secs$secUnit",
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isRecommended) tokens.accentTextColor else tokens.palette.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class HudQuickStep(
    val label: String,
    val tag: String,
    val isAccent: Boolean = false,
    val onClick: () -> Unit
)

@Composable
private fun HudGiantStepper(
    label: String,
    valueText: String,
    decrementLabel: String,
    incrementLabel: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    quickSteps: List<HudQuickStep> = emptyList(),
    onDirectEdit: ((String) -> Unit)? = null,
    cardTag: String,
    decTag: String,
    incTag: String,
    valueTag: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations
    val focusManager = LocalFocusManager.current
    var editing by remember { mutableStateOf(false) }
    var draft by remember(valueText) { mutableStateOf(valueText) }
    val valuePopScale = remember { Animatable(1f) }
    var lastPoppedValue by remember { mutableStateOf(valueText) }
    LaunchedEffect(valueText, noAnim) {
        if (!noAnim && valueText != lastPoppedValue) {
            lastPoppedValue = valueText
            valuePopScale.snapTo(1.10f)
            valuePopScale.animateTo(
                1f,
                spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium)
            )
        } else {
            lastPoppedValue = valueText
        }
    }

    val stepperShape = tokens.cardShape
    Column(
        modifier = modifier
            .ironTonalControl(
                tokens = tokens,
                shape = stepperShape,
                baseColor = tokens.wellBg,
                isAccent = false
            )
            .border(
                width = 1.dp,
                color = tokens.dividerColor,
                shape = stepperShape
            )
            .padding(12.dp)
            .testTag(cardTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = tokens.mutedTextColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(tokens.adaptiveShape(10.dp))
                .clickable(enabled = onDirectEdit != null) {
                    draft = valueText
                    editing = true
                }
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            if (editing && onDirectEdit != null) {
                BasicTextField(
                    value = draft,
                    onValueChange = { next ->
                        draft = next
                        onDirectEdit(next)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            editing = false
                            focusManager.clearFocus()
                        }
                    ),
                    textStyle = TextStyle(
                        color = tokens.accentColor,
                        fontFamily = tokens.fontPack.monoFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 28.sp,
                        textAlign = TextAlign.Center
                    ),
                    cursorBrush = SolidColor(tokens.accentColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("${valueTag}_input")
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.graphicsLayer {
                        if (!noAnim) {
                            scaleX = valuePopScale.value
                            scaleY = valuePopScale.value
                        }
                    }
                ) {
                    AnimatedMetricText(
                        text = valueText,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.palette.onSurface,
                        modifier = Modifier.testTag(valueTag)
                    )
                    if (onDirectEdit != null) {
                        ThemedIcon(
                            icon = IronPulseIcon.EDIT,
                            contentDescription = null,
                            tint = tokens.mutedTextColor.copy(alpha = 0.6f),
                            size = 14.dp
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IronPulseTonalSurface(
                onClick = {
                    editing = false
                    onDecrement()
                },
                shape = tokens.adaptiveShape(12.dp),
                baseColor = tokens.controlBg,
                pressedScale = 0.92f,
                border = null,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag(decTag)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = decrementLabel,
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.palette.onSurface
                    )
                }
            }

            IronPulseTonalSurface(
                onClick = {
                    editing = false
                    onIncrement()
                },
                shape = tokens.adaptiveShape(12.dp),
                baseColor = tokens.accentColor.copy(alpha = 0.16f),
                pressedScale = 0.92f,
                border = null,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag(incTag)
            ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = incrementLabel,
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tokens.accentTextColor
                        )
                    }
                }
            }

            if (quickSteps.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    quickSteps.forEach { step ->
                        IronPulseTonalSurface(
                            onClick = {
                                editing = false
                                step.onClick()
                            },
                            shape = tokens.buttonShape,
                            baseColor = if (step.isAccent) {
                                tokens.accentColor.copy(alpha = 0.14f)
                            } else {
                                tokens.controlBg
                            },
                            pressedScale = 0.94f,
                            border = BorderStroke(
                                1.dp,
                                if (step.isAccent) tokens.accentColor.copy(alpha = 0.35f)
                                else tokens.dividerColor
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag(step.tag),
                            visualModifier = Modifier.height(48.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = step.label,
                                    fontFamily = tokens.fontPack.monoFont,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (step.isAccent) tokens.accentTextColor else tokens.mutedTextColor,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }

@Composable
private fun HudLockedTargetCard(
    label: String,
    valueText: String,
    lockBadgeText: String,
    helperText: String,
    cardTag: String,
    valueTag: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val cardShape = tokens.cardShape
    Column(
        modifier = modifier
            .ironTonalControl(
                tokens = tokens,
                shape = cardShape,
                baseColor = tokens.wellBg,
                isAccent = false
            )
            .border(
                width = 1.dp,
                color = tokens.dividerColor,
                shape = cardShape
            )
            .padding(12.dp)
            .testTag(cardTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = tokens.mutedTextColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedMetricText(
                text = valueText,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = tokens.palette.onSurface,
                modifier = Modifier.testTag(valueTag)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(tokens.buttonShape)
                .background(tokens.controlBg)
                .border(1.dp, tokens.dividerColor, tokens.buttonShape)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            ThemedIcon(
                icon = IronPulseIcon.LOCK,
                contentDescription = lockBadgeText,
                tint = tokens.mutedTextColor,
                size = 14.dp
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = helperText,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = tokens.mutedTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HudExerciseTimerStage(
    entry: WorkoutLogEntry,
    spec: ExerciseItem?,
    activeSet: WorkoutSetLog,
    defaultTargetDur: Int,
    exerciseTimersFlow: StateFlow<Map<String, ExerciseTimerUiState>>,
    onToggleExerciseTimer: (Int) -> Unit,
    onResetExerciseTimer: () -> Unit,
    onChangeTimerDirection: (TimerDirection) -> Unit,
    onSaveExerciseTimer: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations

    val timerMap by exerciseTimersFlow.collectAsStateWithLifecycle()
    val timerState = timerMap[entry.exerciseId]
    val timerRunning = timerState?.running == true
    val timerDirection = timerState?.direction ?: spec?.timerDirection ?: entry.timerDirection
    val activeTargetSeconds = (activeSet.durationSeconds.takeIf { it > 0 } ?: defaultTargetDur).coerceAtLeast(5)
    val elapsedSeconds = timerState?.elapsedSeconds ?: 0
    val displayClockSeconds = if (timerDirection == TimerDirection.COUNTDOWN) {
        (activeTargetSeconds - elapsedSeconds).coerceAtLeast(0)
    } else {
        elapsedSeconds
    }
    val timerProgress = if (activeTargetSeconds > 0) {
        (elapsedSeconds.toFloat() / activeTargetSeconds.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val stageBgColor by animateColorAsState(
        targetValue = if (timerRunning) {
            if (tokens.isLightTheme) Color(0xFFE0F2FE) else Color(0xFF0E1D2B)
        } else {
            tokens.wellBg
        },
        animationSpec = if (noAnim) tween(0) else tween(220),
        label = "hudTimerStageBg"
    )

    val timerStageShape = tokens.cardShape
    val timerPillShape = tokens.buttonShape
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .ironTonalControl(
                tokens = tokens,
                shape = timerStageShape,
                baseColor = stageBgColor,
                isAccent = false
            )
            .border(1.dp, tokens.dividerColor, timerStageShape)
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .ironTonalControl(
                    tokens = tokens,
                    shape = timerPillShape,
                    baseColor = tokens.controlBg,
                    isAccent = false
                )
                .border(1.dp, tokens.dividerColor, timerPillShape)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(
                TimerDirection.COUNTDOWN to lang.t("Hitung Mundur", "Countdown"),
                TimerDirection.COUNTUP to lang.t("Hitung Maju", "Count-Up")
            ).forEach { (dir, label) ->
                val active = timerDirection == dir
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .tactilePress(pressedScale = 0.96f, disabledByPerf = noAnim)
                        .then(
                            if (active) {
                                Modifier.ironTonalControl(
                                    tokens = tokens,
                                    shape = timerPillShape,
                                    baseColor = Color(0xFF38BDF8),
                                    isAccent = true
                                )
                            } else {
                                Modifier.clip(timerPillShape)
                            }
                        )
                        .clickable { onChangeTimerDirection(dir) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color(0xFF0A0B0E) else tokens.mutedTextColor
                    )
                }
            }
        }

        Text(
            text = GymModelHelpers.formatTimerClock(displayClockSeconds),
            fontFamily = tokens.fontPack.monoFont,
            fontSize = 42.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (timerRunning) tokens.infoColor else tokens.palette.onSurface,
            modifier = Modifier.testTag("hud_exercise_timer_clock")
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(tokens.adaptiveShape(2.dp))
                .background(tokens.dividerColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .graphicsLayer {
                        scaleX = timerProgress
                        transformOrigin = TransformOrigin(0f, 0.5f)
                    }
                    .clip(timerPillShape)
                    .background(if (timerDirection == TimerDirection.COUNTDOWN) Color(0xFF38BDF8) else tokens.accentColor)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IronPulseButton(
                onClick = { onToggleExerciseTimer(activeSet.setNumber) },
                shape = tokens.buttonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (timerRunning) Color(0xFFF59E0B) else Color(0xFF38BDF8),
                    contentColor = Color(0xFF0A0B0E)
                ),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier
                    .weight(1.4f)
                    .height(50.dp)
                    .tactilePress(disabledByPerf = noAnim)
                    .testTag("hud_exercise_timer_toggle")
            ) {
                ThemedIcon(
                    icon = if (timerRunning) IronPulseIcon.PAUSE else IronPulseIcon.PLAY,
                    contentDescription = null,
                    size = 20.dp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when {
                        timerRunning -> lang.t("Jeda", "Pause")
                        elapsedSeconds > 0 -> lang.t("Lanjut", "Resume")
                        else -> lang.t("Mulai Timer", "Start")
                    },
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IronPulseTonalSurface(
                onClick = onResetExerciseTimer,
                shape = tokens.buttonShape,
                baseColor = tokens.controlBg,
                border = null,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("hud_exercise_timer_reset")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    ThemedIcon(
                        icon = IronPulseIcon.REFRESH,
                        contentDescription = null,
                        tint = tokens.palette.onSurface,
                        size = 18.dp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = lang.t("Reset", "Reset"),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = tokens.palette.onSurface,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        if (elapsedSeconds > 0 || timerRunning) {
            IronPulseButton(
                onClick = onSaveExerciseTimer,
                shape = tokens.buttonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF16A34A),
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .tactilePress(disabledByPerf = noAnim)
                    .testTag("hud_exercise_timer_save")
            ) {
                ThemedIcon(IronPulseIcon.CHECK, contentDescription = null, tint = Color.White, size = 18.dp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = lang.t("Simpan Set #${activeSet.setNumber}", "Save Set #${activeSet.setNumber}"),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HudCompleteSetButton(
    setNumber: Int,
    completed: Boolean,
    cooldownSecondsFlow: StateFlow<Int>,
    secUnit: String,
    onClick: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val cooldownRemaining = if (!completed) {
        cooldownSecondsFlow.collectAsStateWithLifecycle().value
    } else {
        0
    }
    val isBlockedByCooldown = !completed && cooldownRemaining > 0
    val doneGreen = if (tokens.isLightTheme) Color(0xFF15803D) else Color(0xFF4ADE80)
    val noAnim = tokens.performance.noAnimations

    val ctaBaseColor by animateColorAsState(
        targetValue = when {
            completed -> Color(0x1E16A34A)
            isBlockedByCooldown -> tokens.wellBg
            else -> tokens.accentColor
        },
        animationSpec = if (noAnim) tween(0) else tween(220),
        label = "hudCompleteBtnBg"
    )

    IronPulseTonalSurface(
        onClick = onClick,
        shape = tokens.buttonShape,
        baseColor = ctaBaseColor,
        isAccent = !completed && !isBlockedByCooldown,
        pressedScale = 0.965f,
        border = null,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .testTag("hud_complete_set_button")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isBlockedByCooldown) {
                ThemedIcon(
                    icon = IronPulseIcon.TIMER,
                    contentDescription = null,
                    tint = tokens.infoColor,
                    size = 20.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = lang.t("Tunggu $cooldownRemaining$secUnit", "Wait $cooldownRemaining$secUnit"),
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.infoColor
                )
            } else {
                ThemedIcon(
                    icon = if (completed) IronPulseIcon.CHECK_CIRCLE else IronPulseIcon.CHECK,
                    contentDescription = null,
                    tint = if (completed) doneGreen else tokens.onAccentColor,
                    size = 20.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (completed) {
                        lang.t("Set #$setNumber Selesai · Batal", "Set #$setNumber Done · Undo")
                    } else {
                        lang.t("Selesaikan Set #$setNumber", "Complete Set #$setNumber")
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (completed) doneGreen else tokens.onAccentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
