package com.fathan.ironpulse.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.fathan.ironpulse.data.PresetExerciseTemplate
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.BodyAtlasFilterResolver
import com.fathan.ironpulse.model.BodyViewSide
import com.fathan.ironpulse.model.ExerciseTrackingMode
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.MuscleAnatomySpec
import com.fathan.ironpulse.model.MuscleGroup
import com.fathan.ironpulse.model.MuscleRegion
import com.fathan.ironpulse.model.TimerDirection
import com.fathan.ironpulse.model.muscleGroup
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseIconButton
import com.fathan.ironpulse.ui.theme.IronPulseOutlinedButton
import com.fathan.ironpulse.ui.theme.IronPulseTextButton
import com.fathan.ironpulse.ui.theme.IronPulseThemeTokens
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.theme.ironTonalControl
import kotlin.math.abs
import kotlin.math.hypot

/**
 * Maps a tap coordinate inside the dual Anterior/Posterior body atlas Canvas
 * to the closest anatomical [MuscleRegion]. Supports both left/right symmetry.
 */
internal fun detectBodyAtlasRegionTap(
    tapOffset: Offset,
    canvasWidth: Float,
    canvasHeight: Float,
    gapPx: Float
): MuscleRegion? {
    if (canvasWidth <= 0f || canvasHeight <= 0f) return null
    val eachW = (canvasWidth - gapPx) * 0.5f
    if (eachW <= 0f) return null

    val side: BodyViewSide
    val offsetX: Float
    if (tapOffset.x <= canvasWidth * 0.5f) {
        side = BodyViewSide.ANTERIOR
        offsetX = 0f
    } else {
        side = BodyViewSide.POSTERIOR
        offsetX = eachW + gapPx
    }

    val scaleX = eachW / AnatomyVectorCache.FIG_W
    val scaleY = canvasHeight / AnatomyVectorCache.FIG_H
    val s = minOf(scaleX, scaleY).coerceAtLeast(0.01f)
    val dx = offsetX + (eachW - AnatomyVectorCache.FIG_W * s) * 0.5f
    val dy = (canvasHeight - AnatomyVectorCache.FIG_H * s) * 0.5f

    val normX = (tapOffset.x - dx) / s
    val normY = (tapOffset.y - dy) / s
    if (normX < 0f || normX > 100f || normY < 0f || normY > 176f) return null

    val mirroredX = if (normX > 50f) 100f - normX else normX

    val hitZones: List<Pair<MuscleRegion, android.graphics.RectF>> = if (side == BodyViewSide.ANTERIOR) {
        listOf(
            MuscleRegion.FRONT_DELTS to android.graphics.RectF(21f, 32f, 32f, 45f),
            MuscleRegion.SIDE_DELTS to android.graphics.RectF(16f, 32f, 22.5f, 46f),
            MuscleRegion.UPPER_CHEST to android.graphics.RectF(31f, 32f, 50f, 41f),
            MuscleRegion.MID_CHEST to android.graphics.RectF(29f, 40f, 50f, 52f),
            MuscleRegion.BICEPS to android.graphics.RectF(17f, 45f, 28f, 62.5f),
            MuscleRegion.FOREARMS to android.graphics.RectF(10f, 62f, 23f, 86f),
            MuscleRegion.ABS to android.graphics.RectF(41f, 52f, 50f, 91f),
            MuscleRegion.OBLIQUES to android.graphics.RectF(30f, 52f, 41.5f, 79f),
            MuscleRegion.ADDUCTORS to android.graphics.RectF(40.5f, 95f, 50f, 120f),
            MuscleRegion.QUADS to android.graphics.RectF(28f, 94f, 42.5f, 127f),
            MuscleRegion.TIBIALIS to android.graphics.RectF(32f, 130f, 42f, 162f)
        )
    } else {
        listOf(
            MuscleRegion.TRAPS to android.graphics.RectF(34f, 25f, 50f, 49f),
            MuscleRegion.REAR_DELTS to android.graphics.RectF(21.5f, 33f, 33f, 45f),
            MuscleRegion.SIDE_DELTS to android.graphics.RectF(16f, 33f, 22.5f, 46f),
            MuscleRegion.MID_BACK to android.graphics.RectF(39f, 39f, 50f, 59f),
            MuscleRegion.LATS to android.graphics.RectF(28f, 44f, 43f, 72f),
            MuscleRegion.LOWER_BACK to android.graphics.RectF(37f, 60f, 50f, 81f),
            MuscleRegion.TRICEPS to android.graphics.RectF(16f, 45f, 27.5f, 62.5f),
            MuscleRegion.FOREARMS to android.graphics.RectF(10f, 62f, 23f, 86f),
            MuscleRegion.GLUTES to android.graphics.RectF(29f, 80f, 50f, 99f),
            MuscleRegion.HAMSTRINGS to android.graphics.RectF(30f, 99.5f, 47f, 127f),
            MuscleRegion.CALVES to android.graphics.RectF(32f, 129f, 45f, 156f)
        )
    }

    val directMatch = hitZones.firstOrNull { (_, r) ->
        mirroredX >= r.left - 2.5f && mirroredX <= r.right + 2.5f &&
            normY >= r.top - 2.5f && normY <= r.bottom + 2.5f
    }
    if (directMatch != null) return directMatch.first

    // Fallback nearest zone within generous touch radius
    return hitZones.minByOrNull { (_, r) ->
        val cx = r.centerX()
        val cy = r.centerY()
        hypot(mirroredX - cx, normY - cy)
    }?.takeIf { (_, r) ->
        hypot(mirroredX - r.centerX(), normY - r.centerY()) <= 16f
    }?.first
}

/**
 * Interactive dual Front/Back Body Atlas selector allowing users to tap muscles directly
 * on the human silhouette or select MuscleGroup quick-pills.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveBodyAtlasSelector(
    selectedMuscleGroup: MuscleGroup?,
    selectedRegion: MuscleRegion?,
    recommendedGroups: Set<MuscleGroup>,
    onSelectMuscleGroup: (MuscleGroup?) -> Unit,
    onSelectRegion: (MuscleRegion?) -> Unit,
    onResetAll: () -> Unit,
    lang: AppLanguage,
    tokens: IronPulseThemeTokens,
    modifier: Modifier = Modifier
) {
    val noAnim = tokens.performance.noAnimations
    val highlightedRegions = remember(selectedRegion, selectedMuscleGroup) {
        when {
            selectedRegion != null -> setOf(selectedRegion)
            selectedMuscleGroup != null -> BodyAtlasFilterResolver.regionsForMuscleGroup(selectedMuscleGroup).toSet()
            else -> emptySet()
        }
    }

    val pulseAlpha = if (!noAnim && highlightedRegions.isNotEmpty()) {
        val inf = rememberInfiniteTransition(label = "atlasRegionPulse")
        inf.animateFloat(
            initialValue = 0.72f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "atlasAlpha"
        ).value
    } else {
        0.92f
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("interactive_body_atlas")
            .ironGlassSurface(tokens, subtle = false, radiusOverride = tokens.cardRadius)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header + Active Selection Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = lang.t("ATLAS OTOT INTERAKTIF", "INTERACTIVE MUSCLE ATLAS"),
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    color = tokens.accentTextColor
                )
                Text(
                    text = when {
                        selectedRegion != null -> lang.t(
                            "Fokus: ${selectedRegion.label(lang)} (${selectedRegion.muscleGroup().label(lang)})",
                            "Focus: ${selectedRegion.label(lang)} (${selectedRegion.muscleGroup().label(lang)})"
                        )
                        selectedMuscleGroup != null -> lang.t(
                            "Grup: ${selectedMuscleGroup.label(lang)} · ketuk otot tubuh untuk detail",
                            "Group: ${selectedMuscleGroup.label(lang)} · tap body muscle to narrow"
                        )
                        else -> lang.t(
                            "Ketuk otot di tubuh atau pilih kelompok otot di bawah",
                            "Tap any muscle on the body or choose a group below"
                        )
                    },
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = tokens.palette.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (selectedRegion != null || selectedMuscleGroup != null) {
                IronPulseTonalSurface(
                    onClick = onResetAll,
                    shape = tokens.adaptiveShape(8.dp),
                    baseColor = tokens.wellBg,
                    border = BorderStroke(0.9.dp, tokens.subtleBorderColor),
                    modifier = Modifier.testTag("atlas_reset_button"),
                    visualModifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = lang.t("Semua", "All"),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.accentTextColor
                        )
                    }
                }
            }
        }

        // Interactive Tappable Dual-View Body Canvas + Synchronized Muscle Group Pills
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(tokens.subtleCardShape)
                .background(tokens.wellBg.copy(alpha = 0.85f))
                .border(1.dp, tokens.subtleBorderColor, tokens.subtleCardShape)
                .padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(
                        text = lang.t("DEPAN (KETUK OTOT)", "FRONT (TAP MUSCLE)"),
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = if (selectedRegion?.side == BodyViewSide.ANTERIOR) tokens.accentTextColor else tokens.mutedTextColor
                    )
                    Text(
                        text = lang.t("BELAKANG (KETUK OTOT)", "BACK (TAP MUSCLE)"),
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = if (selectedRegion?.side == BodyViewSide.POSTERIOR) tokens.accentTextColor else tokens.mutedTextColor
                    )
                }

                val onSurfaceVar = tokens.palette.onSurfaceVariant
                val silhouetteFill = onSurfaceVar.copy(alpha = 0.13f)
                val silhouetteStroke = onSurfaceVar.copy(alpha = 0.36f)
                val idleFill = onSurfaceVar.copy(alpha = 0.10f)
                val idleStroke = onSurfaceVar.copy(alpha = 0.24f)
                val recommendedFill = tokens.accentColor.copy(alpha = 0.20f)
                val activeFill = tokens.accentColor.copy(alpha = pulseAlpha)
                val activeGlow = tokens.accentColor.copy(alpha = 0.32f * pulseAlpha)
                val recommendedRegions = remember(recommendedGroups) {
                    recommendedGroups.flatMap { BodyAtlasFilterResolver.regionsForMuscleGroup(it) }.toSet()
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                        .testTag("body_atlas_interactive_canvas")
                        .pointerInput(selectedRegion) {
                            val gapPx = 12.dp.toPx()
                            detectTapGestures { offset ->
                                val tapped = detectBodyAtlasRegionTap(
                                    tapOffset = offset,
                                    canvasWidth = size.width.toFloat(),
                                    canvasHeight = size.height.toFloat(),
                                    gapPx = gapPx
                                )
                                if (tapped != null) {
                                    onSelectRegion(if (tapped == selectedRegion) null else tapped)
                                }
                            }
                        }
                ) {
                    val gap = 12.dp.toPx()
                    val eachW = (size.width - gap) * 0.5f

                    drawLine(
                        color = silhouetteStroke.copy(alpha = 0.22f),
                        start = Offset(size.width * 0.5f, 6f),
                        end = Offset(size.width * 0.5f, size.height - 6f),
                        strokeWidth = 1.dp.toPx()
                    )

                    drawInteractiveAtlasFigure(
                        side = BodyViewSide.ANTERIOR,
                        highlightedRegions = highlightedRegions,
                        recommendedRegions = recommendedRegions,
                        offsetX = 0f,
                        figureWidth = eachW,
                        figureHeight = size.height,
                        silhouetteFill = silhouetteFill,
                        silhouetteStroke = silhouetteStroke,
                        idleFill = idleFill,
                        idleStroke = idleStroke,
                        recommendedFill = recommendedFill,
                        activeFill = activeFill,
                        activeGlow = activeGlow
                    )
                    drawInteractiveAtlasFigure(
                        side = BodyViewSide.POSTERIOR,
                        highlightedRegions = highlightedRegions,
                        recommendedRegions = recommendedRegions,
                        offsetX = eachW + gap,
                        figureWidth = eachW,
                        figureHeight = size.height,
                        silhouetteFill = silhouetteFill,
                        silhouetteStroke = silhouetteStroke,
                        idleFill = idleFill,
                        idleStroke = idleStroke,
                        recommendedFill = recommendedFill,
                        activeFill = activeFill,
                        activeGlow = activeGlow
                    )
                }

                // Active Sub-Region Chips when a MuscleGroup is chosen (lets user refine precisely without guessing)
                val groupForSubChips = selectedRegion?.muscleGroup() ?: selectedMuscleGroup
                if (groupForSubChips != null && groupForSubChips != MuscleGroup.KARDIO) {
                    val subRegions = BodyAtlasFilterResolver.regionsForMuscleGroup(groupForSubChips)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        subRegions.forEach { reg ->
                            val isActiveReg = selectedRegion == reg
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isActiveReg) tokens.accentColor else tokens.palette.surfaceContainerLow)
                                    .border(
                                        width = 1.dp,
                                        color = if (isActiveReg) tokens.accentColor else tokens.subtleBorderColor,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        onSelectRegion(if (isActiveReg) null else reg)
                                    }
                                    .padding(horizontal = 9.dp, vertical = 5.dp)
                                    .testTag("atlas_region_chip_${reg.name}")
                            ) {
                                Text(
                                    text = reg.label(lang),
                                    fontSize = 10.5.sp,
                                    fontWeight = if (isActiveReg) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (isActiveReg) tokens.onAccentColor else tokens.palette.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Muscle Group Chips Row
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item(key = "atlas_mg_all") {
                val active = selectedMuscleGroup == null && selectedRegion == null
                AtlasMuscleGroupPill(
                    label = lang.t("Semua Otot", "All Muscles"),
                    selected = active,
                    isTodayRecommended = false,
                    onClick = { onResetAll() },
                    tokens = tokens,
                    testTag = "atlas_muscle_chip_ALL"
                )
            }
            items(MuscleGroup.entries, key = { it.name }) { mg ->
                val active = selectedMuscleGroup == mg && selectedRegion == null
                val isRec = mg in recommendedGroups
                AtlasMuscleGroupPill(
                    label = mg.label(lang),
                    selected = active,
                    isTodayRecommended = isRec,
                    onClick = {
                        if (selectedRegion != null && selectedRegion.muscleGroup() == mg) {
                            onSelectRegion(null)
                            onSelectMuscleGroup(null)
                        } else {
                            onSelectRegion(null)
                            onSelectMuscleGroup(if (active) null else mg)
                        }
                    },
                    tokens = tokens,
                    testTag = "atlas_muscle_chip_${mg.name}"
                )
            }
        }
    }
}

private fun DrawScope.drawInteractiveAtlasFigure(
    side: BodyViewSide,
    highlightedRegions: Set<MuscleRegion>,
    recommendedRegions: Set<MuscleRegion>,
    offsetX: Float,
    figureWidth: Float,
    figureHeight: Float,
    silhouetteFill: Color,
    silhouetteStroke: Color,
    idleFill: Color,
    idleStroke: Color,
    recommendedFill: Color,
    activeFill: Color,
    activeGlow: Color
) {
    val scaleX = figureWidth / AnatomyVectorCache.FIG_W
    val scaleY = figureHeight / AnatomyVectorCache.FIG_H
    val s = minOf(scaleX, scaleY)
    val dx = offsetX + (figureWidth - AnatomyVectorCache.FIG_W * s) * 0.5f
    val dy = (figureHeight - AnatomyVectorCache.FIG_H * s) * 0.5f

    val regionMap = if (side == BodyViewSide.ANTERIOR) {
        AnatomyVectorCache.anteriorPaths
    } else {
        AnatomyVectorCache.posteriorPaths
    }

    withTransform({
        translate(left = dx, top = dy)
        scale(scaleX = s, scaleY = s, pivot = Offset.Zero)
    }) {
        drawPath(AnatomyVectorCache.bodySilhouette, silhouetteFill, style = Fill)
        drawPath(AnatomyVectorCache.bodySilhouette, silhouetteStroke, style = AnatomyVectorCache.detailSilhouetteStroke)

        regionMap.forEach { (region, path) ->
            if (region !in highlightedRegions) {
                val baseFill = if (highlightedRegions.isEmpty() && region in recommendedRegions) {
                    recommendedFill
                } else {
                    idleFill
                }
                drawPath(path, baseFill, style = Fill)
                drawPath(path, idleStroke, style = AnatomyVectorCache.detailSecondaryStroke)
            }
        }

        regionMap.forEach { (region, path) ->
            if (region in highlightedRegions) {
                drawPath(path, activeGlow, style = AnatomyVectorCache.primaryHaloStroke)
                drawPath(path, activeFill, style = Fill)
                drawPath(path, activeFill, style = AnatomyVectorCache.primaryDetailStroke)
            }
        }
    }
}

@Composable
private fun AtlasMuscleGroupPill(
    label: String,
    selected: Boolean,
    isTodayRecommended: Boolean,
    onClick: () -> Unit,
    tokens: IronPulseThemeTokens,
    testTag: String
) {
    val noAnim = tokens.performance.noAnimations
    val bg by animateColorAsState(
        targetValue = when {
            selected -> tokens.accentColor
            isTodayRecommended -> tokens.accentColor.copy(alpha = 0.13f)
            else -> tokens.wellBg
        },
        animationSpec = tween(if (noAnim) 0 else 160),
        label = "atlasMgBg"
    )
    val fg by animateColorAsState(
        targetValue = when {
            selected -> tokens.onAccentColor
            isTodayRecommended -> tokens.accentTextColor
            else -> tokens.palette.onSurfaceVariant
        },
        animationSpec = tween(if (noAnim) 0 else 160),
        label = "atlasMgFg"
    )

    IronPulseTonalSurface(
        onClick = onClick,
        shape = tokens.adaptiveShape(8.dp),
        baseColor = bg,
        isAccent = selected,
        border = BorderStroke(
            width = 1.dp,
            color = when {
                selected -> tokens.accentColor
                isTodayRecommended -> tokens.accentColor.copy(alpha = 0.42f)
                else -> tokens.subtleBorderColor
            }
        ),
        modifier = Modifier.testTag(testTag),
        visualModifier = Modifier.heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (isTodayRecommended && !selected) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(tokens.accentColor)
                )
            }
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = if (selected || isTodayRecommended) FontWeight.Bold else FontWeight.SemiBold,
                color = fg,
                maxLines = 1
            )
        }
    }
}

/**
 * Rich Exercise Atlas Card featuring:
 * - Select checkbox + Card click to queue/unqueue into Floating Multi-Select Dock
 * - Clickable anatomical thumbnail -> opens detail & live target editor
 * - Bookmark favorite toggle (48.dp touch target)
 * - Primary & Secondary Muscle Badges directly visible
 * - 1-Tap Instant Add (+) button alongside Detail button
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseAtlasCard(
    template: PresetExerciseTemplate,
    anatomy: MuscleAnatomySpec,
    isAlreadyInDay: Boolean,
    isCheckedInQueue: Boolean,
    isFavorite: Boolean,
    isRecommendedForToday: Boolean,
    remainingSlots: Int,
    lang: AppLanguage,
    tokens: IronPulseThemeTokens,
    onToggleQueue: () -> Unit,
    onInstantAdd: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenDetail: () -> Unit,
    modifier: Modifier = Modifier
) {
    val noAnim = tokens.performance.noAnimations
    val isTimer = template.trackingMode == ExerciseTrackingMode.TIMER

    IronPulseTonalSurface(
        onClick = onToggleQueue,
        shape = tokens.cardShape,
        baseColor = if (isCheckedInQueue) {
            tokens.accentColor.copy(alpha = 0.14f)
        } else {
            tokens.palette.surfaceContainerLow
        },
        border = BorderStroke(
            width = if (isCheckedInQueue) 1.5.dp else 1.dp,
            color = when {
                isCheckedInQueue -> tokens.accentColor
                isRecommendedForToday -> tokens.accentColor.copy(alpha = 0.34f)
                else -> tokens.surfaceBorderColor
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("atlas_exercise_card_${template.name}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // Top Row: Checkbox + Enlarged Anatomy Thumbnail + Title/Meta + Favorite Bookmark
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Queue Selection Indicator
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(tokens.subtleCardShape)
                        .background(if (isCheckedInQueue) tokens.accentColor else Color.Transparent)
                        .border(
                            width = 1.5.dp,
                            color = if (isCheckedInQueue) tokens.accentColor else tokens.palette.onSurfaceVariant,
                            shape = tokens.subtleCardShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCheckedInQueue) {
                        ThemedIcon(
                            icon = IronPulseIcon.CHECK,
                            contentDescription = null,
                            tint = tokens.onAccentColor,
                            size = 14.dp
                        )
                    }
                }

                // Enlarged Anatomy Thumbnail (tap -> opens detail panel)
                MuscleAnatomyThumbnail(
                    anatomy = anatomy,
                    width = 58.dp,
                    height = 52.dp,
                    modifier = Modifier
                        .clickable { onOpenDetail() }
                        .testTag("library_anatomy_thumb_${template.name}")
                )

                // Title & Status Row
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = template.name,
                            fontFamily = tokens.fontPack.displayFont,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tokens.palette.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${template.muscleGroup.label(lang)} · ${template.equipment}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = tokens.palette.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isAlreadyInDay) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(tokens.successColor.copy(alpha = 0.16f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = lang.t("Terpasang", "Added"),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tokens.successColor
                                )
                            }
                        } else if (isRecommendedForToday) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(tokens.accentColor.copy(alpha = 0.14f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = lang.t("Cocok", "Match"),
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tokens.accentTextColor
                                )
                            }
                        }
                    }
                }

                // Favorite Bookmark Button (48.dp touch target)
                IronPulseIconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("library_favorite_btn_${template.name}")
                ) {
                    ThemedIcon(
                        icon = IronPulseIcon.BOOKMARK,
                        contentDescription = lang.t(
                            if (isFavorite) "Hapus dari Favorit" else "Simpan ke Favorit",
                            if (isFavorite) "Remove from Favorites" else "Save to Favorites"
                        ),
                        tint = if (isFavorite) tokens.warningColor else tokens.mutedTextColor,
                        size = 20.dp
                    )
                }
            }

            // Middle Row: Primary & Secondary Muscle Region Badges
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                anatomy.primary.take(2).forEach { reg ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(tokens.accentColor.copy(alpha = 0.15f))
                            .border(0.8.dp, tokens.accentColor.copy(alpha = 0.42f), RoundedCornerShape(7.dp))
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(tokens.accentColor)
                        )
                        Text(
                            text = reg.label(lang),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.accentTextColor,
                            maxLines = 1
                        )
                    }
                }
                anatomy.secondary.take(2).forEach { reg ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(tokens.wellBg)
                            .border(0.8.dp, tokens.subtleBorderColor, RoundedCornerShape(7.dp))
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = reg.label(lang),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = tokens.palette.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }

            // Bottom Row: Structured Telemetry Strip + Detail & 1-Tap Instant Add (+)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val targetValue = if (isTimer) {
                    "${template.targetSets}×${GymModelHelpers.formatCompactDuration(template.targetDurationSeconds, lang)}"
                } else {
                    "${template.targetSets}×${template.targetReps}"
                }
                val metricsText = buildString {
                    append(targetValue)
                    if (template.usesWeight && template.targetWeightKg > 0.0) {
                        append(" · ${GymModelHelpers.formatWeight(template.targetWeightKg)} kg")
                    }
                    append(" · ${template.restSeconds}${lang.t("d", "s")}")
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(tokens.wellBg.copy(alpha = 0.72f))
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = metricsText,
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.palette.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Detail & Target Editor Trigger (48.dp touch target)
                IronPulseIconButton(
                    onClick = onOpenDetail,
                    modifier = Modifier.testTag("library_detail_btn_${template.name}")
                ) {
                    ThemedIcon(
                        icon = IronPulseIcon.INFO,
                        contentDescription = lang.t("Detail & atur target", "Details & edit target"),
                        tint = tokens.accentTextColor,
                        size = 19.dp
                    )
                }

                // 1-Tap Instant Add Button (48.dp touch target)
                IronPulseTonalSurface(
                    onClick = onInstantAdd,
                    enabled = remainingSlots > 0,
                    shape = tokens.adaptiveShape(8.dp),
                    baseColor = if (remainingSlots > 0) tokens.accentColor else tokens.wellBg,
                    isAccent = remainingSlots > 0,
                    modifier = Modifier.testTag("library_instant_add_${template.name}"),
                    visualModifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        ThemedIcon(
                            icon = IronPulseIcon.ADD,
                            contentDescription = lang.t("Tambah langsung", "Quick add"),
                            tint = if (remainingSlots > 0) tokens.onAccentColor else tokens.mutedTextColor,
                            size = 16.dp
                        )
                        Text(
                            text = lang.t("Tambah", "Add"),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (remainingSlots > 0) tokens.onAccentColor else tokens.mutedTextColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * Interactive Movement Detail & Live Target Editor Modal.
 * Lets users inspect front/back anatomy, toggle favorites, and customize Sets,
 * Reps/Duration, Weight, and Rest before adding or queueing into the schedule.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseAtlasDetailSheetDialog(
    template: PresetExerciseTemplate,
    anatomy: MuscleAnatomySpec,
    isFavorite: Boolean,
    isInQueue: Boolean,
    remainingSlots: Int,
    lang: AppLanguage,
    onToggleFavorite: () -> Unit,
    onAddInstantWithTargets: (PresetExerciseTemplate) -> Unit,
    onQueueWithTargets: (PresetExerciseTemplate) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations
    val isTimer = template.trackingMode == ExerciseTrackingMode.TIMER

    var sets by remember(template.name) { mutableIntStateOf(template.targetSets.coerceIn(1, 12)) }
    var repsText by remember(template.name) { mutableStateOf(template.targetReps) }
    var durationSec by remember(template.name) { mutableIntStateOf(template.targetDurationSeconds.coerceIn(15, 3600)) }
    var weightKg by remember(template.name) { mutableDoubleStateOf(template.targetWeightKg.coerceAtLeast(0.0)) }
    var restSec by remember(template.name) { mutableIntStateOf(template.restSeconds.coerceIn(15, 300)) }

    val customizedTemplate = remember(template, sets, repsText, durationSec, weightKg, restSec) {
        template.copy(
            targetSets = sets,
            targetReps = repsText,
            targetDurationSeconds = durationSec,
            targetWeightKg = if (template.usesWeight) weightKg else 0.0,
            restSeconds = restSec
        )
    }
    val hasModified = sets != template.targetSets ||
        repsText != template.targetReps ||
        durationSec != template.targetDurationSeconds ||
        (template.usesWeight && abs(weightKg - template.targetWeightKg) > 0.01) ||
        restSec != template.restSeconds

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 18.dp)
                .fillMaxWidth()
                .heightIn(max = 760.dp)
                .fluidModalEntrance(disabledByPerf = noAnim)
                .ironGlassSurface(tokens)
                .padding(16.dp)
                .testTag("exercise_anatomy_detail_dialog"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Pinned Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = template.name,
                        fontFamily = tokens.fontPack.displayFont,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.palette.onSurface
                    )
                    Text(
                        text = "${template.muscleGroup.label(lang)} · ${template.equipment}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = tokens.accentTextColor
                    )
                }
                IronPulseIconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("detail_favorite_toggle")
                ) {
                    ThemedIcon(
                        icon = IronPulseIcon.BOOKMARK,
                        contentDescription = lang.t("Favorit", "Favorite"),
                        tint = if (isFavorite) tokens.warningColor else tokens.palette.onSurfaceVariant,
                        size = 20.dp
                    )
                }
                IronPulseIconButton(onClick = onDismiss) {
                    ThemedIcon(
                        icon = IronPulseIcon.CLOSE,
                        contentDescription = lang.t("Tutup", "Close"),
                        tint = tokens.palette.onSurfaceVariant,
                        size = 18.dp
                    )
                }
            }

            // Scrollable Anatomy + Muscle Breakdown + Live Target Customizer + Form Cues
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                // Full Anterior/Posterior Anatomy Diagram
                MuscleAnatomyDualView(anatomy = anatomy, lang = lang, diagramHeight = 164.dp)

            // Primary & Secondary Muscle Breakdown
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = lang.t("Otot Utama & Pendukung", "Primary & Secondary Muscles"),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    anatomy.primary.forEach { region ->
                        Box(
                            modifier = Modifier
                                .clip(tokens.buttonShape)
                                .background(tokens.accentColor.copy(alpha = 0.16f))
                                .border(1.dp, tokens.accentColor.copy(alpha = 0.45f), tokens.buttonShape)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "${region.label(lang)} · ${lang.t("Utama", "Primary")}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = tokens.accentTextColor
                            )
                        }
                    }
                    anatomy.secondary.forEach { region ->
                        Box(
                            modifier = Modifier
                                .clip(tokens.buttonShape)
                                .background(tokens.wellBg)
                                .border(1.dp, tokens.subtleBorderColor, tokens.buttonShape)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = region.label(lang),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = tokens.palette.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Live Target Customizer Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("detail_target_customizer")
                    .ironTonalControl(tokens, tokens.subtleCardShape, tokens.wellBg, isAccent = false)
                    .border(1.dp, tokens.subtleBorderColor, tokens.subtleCardShape)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = lang.t("ATUR TARGET LANGSUNG", "LIVE TARGET EDITOR"),
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.7.sp,
                        color = tokens.accentTextColor
                    )
                    if (hasModified) {
                        IronPulseTextButton(
                            onClick = {
                                sets = template.targetSets.coerceIn(1, 12)
                                repsText = template.targetReps
                                durationSec = template.targetDurationSeconds.coerceIn(15, 3600)
                                weightKg = template.targetWeightKg.coerceAtLeast(0.0)
                                restSec = template.restSeconds.coerceIn(15, 300)
                            }
                        ) {
                            Text(
                                text = lang.t("Reset", "Reset"),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = tokens.accentTextColor
                            )
                        }
                    }
                }

                // Sets Stepper + Rest Stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DetailStepperCell(
                        label = "SET",
                        valueText = "$sets",
                        onDecrement = { if (sets > 1) sets -= 1 },
                        onIncrement = { if (sets < 12) sets += 1 },
                        decTag = "detail_sets_minus",
                        incTag = "detail_sets_plus",
                        tokens = tokens,
                        modifier = Modifier.weight(1f)
                    )
                    DetailStepperCell(
                        label = lang.t("ISTIRAHAT", "REST"),
                        valueText = "${restSec}s",
                        onDecrement = { restSec = (restSec - 15).coerceAtLeast(15) },
                        onIncrement = { restSec = (restSec + 15).coerceAtMost(300) },
                        decTag = "detail_rest_minus",
                        incTag = "detail_rest_plus",
                        tokens = tokens,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Reps Preset Row OR Duration Stepper + Weight Stepper
                if (isTimer) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DetailStepperCell(
                            label = lang.t("DURASI", "DURATION"),
                            valueText = GymModelHelpers.formatCompactDuration(durationSec, lang),
                            onDecrement = { durationSec = (durationSec - 15).coerceAtLeast(15) },
                            onIncrement = { durationSec = (durationSec + 15).coerceAtMost(3600) },
                            decTag = "detail_duration_minus",
                            incTag = "detail_duration_plus",
                            tokens = tokens,
                            modifier = Modifier.weight(1f)
                        )
                        if (template.usesWeight) {
                            DetailStepperCell(
                                label = lang.t("BEBAN", "LOAD"),
                                valueText = "${GymModelHelpers.formatWeight(weightKg)}kg",
                                onDecrement = { weightKg = (weightKg - 2.5).coerceAtLeast(0.0) },
                                onIncrement = { weightKg = (weightKg + 2.5).coerceAtMost(400.0) },
                                decTag = "detail_weight_minus",
                                incTag = "detail_weight_plus",
                                tokens = tokens,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    if (template.usesWeight) {
                        DetailStepperCell(
                            label = lang.t("BEBAN TARGET", "TARGET LOAD"),
                            valueText = "${GymModelHelpers.formatWeight(weightKg)} kg",
                            onDecrement = { weightKg = (weightKg - 2.5).coerceAtLeast(0.0) },
                            onIncrement = { weightKg = (weightKg + 2.5).coerceAtMost(400.0) },
                            decTag = "detail_weight_minus",
                            incTag = "detail_weight_plus",
                            tokens = tokens,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = lang.t("TARGET REPETISI", "REP TARGET"),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                            color = tokens.mutedTextColor
                        )
                        val repPresets = remember(template.targetReps) {
                            (listOf(template.targetReps, "6-8", "8-10", "10-12", "12-15", "15-20")).distinct()
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(repPresets, key = { it }) { preset ->
                                val active = repsText == preset
                                IronPulseTonalSurface(
                                    onClick = { repsText = preset },
                                    shape = RoundedCornerShape(6.dp),
                                    baseColor = if (active) tokens.accentColor else tokens.palette.surfaceContainerLow,
                                    isAccent = active,
                                    border = BorderStroke(
                                        1.dp,
                                        if (active) tokens.accentColor else tokens.subtleBorderColor
                                    ),
                                    modifier = Modifier.testTag("detail_rep_preset_$preset"),
                                    visualModifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$preset rep",
                                            fontFamily = tokens.fontPack.monoFont,
                                            fontSize = 11.5.sp,
                                            fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            color = if (active) tokens.onAccentColor else tokens.palette.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (template.notes.isNotBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .ironTonalControl(tokens, tokens.subtleCardShape, tokens.wellBg, isAccent = false)
                        .border(1.dp, tokens.subtleBorderColor, tokens.subtleCardShape)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = lang.t("Panduan Teknik", "Form Cues"),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.mutedTextColor
                    )
                    Text(
                        text = template.notes,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = tokens.palette.onSurface
                    )
                }
            }

            } // End scrollable body

            HorizontalDivider(color = tokens.dividerColor)

            // Pinned Bottom Actions: Queue or Instant Add with Edited Targets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IronPulseOutlinedButton(
                    onClick = { onQueueWithTargets(customizedTemplate) },
                    enabled = remainingSlots > 0 || isInQueue,
                    shape = tokens.buttonShape,
                    border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("detail_queue_action_btn"),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = when {
                            isInQueue && hasModified -> lang.t("Perbarui Antrean", "Update Queue")
                            isInQueue -> lang.t("Hapus Antrean", "Remove Queue")
                            else -> lang.t("Ke Antrean", "Add to Queue")
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.palette.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IronPulseButton(
                    onClick = { onAddInstantWithTargets(customizedTemplate) },
                    enabled = remainingSlots > 0,
                    shape = tokens.buttonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.accentColor,
                        contentColor = tokens.onAccentColor
                    ),
                    modifier = Modifier
                        .weight(1.25f)
                        .heightIn(min = 48.dp)
                        .testTag("detail_instant_add_btn"),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    ThemedIcon(IronPulseIcon.ADD, contentDescription = null, size = 17.dp)
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = lang.t("Tambahkan Sekarang", "Add to Day Now"),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailStepperCell(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    decTag: String,
    incTag: String,
    tokens: IronPulseThemeTokens,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(tokens.palette.surfaceContainerLow)
            .border(1.dp, tokens.subtleBorderColor, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
            color = tokens.mutedTextColor
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IronPulseIconButton(
                onClick = onDecrement,
                modifier = Modifier.testTag(decTag)
            ) {
                ThemedIcon(
                    icon = IronPulseIcon.REMOVE,
                    contentDescription = "$label -",
                    tint = tokens.palette.onSurface,
                    size = 17.dp
                )
            }
            Text(
                text = valueText,
                fontFamily = tokens.fontPack.monoFont,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = tokens.palette.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            IronPulseIconButton(
                onClick = onIncrement,
                modifier = Modifier.testTag(incTag)
            ) {
                ThemedIcon(
                    icon = IronPulseIcon.ADD,
                    contentDescription = "$label +",
                    tint = tokens.accentTextColor,
                    size = 17.dp
                )
            }
        }
    }
}
