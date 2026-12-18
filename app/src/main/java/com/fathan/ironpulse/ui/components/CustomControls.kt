package com.fathan.ironpulse.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.fathan.ironpulse.ui.theme.LocalIronPulseHaptics
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Custom machined capsule toggle replacing stock Material3 Switch.
 * Uses native Modifier.toggleable(Role.Switch) for accessibility & Robolectric test compatibility,
 * rendering a hairline track, recessed latch thumb, and zero Android ripple.
 */
@Composable
fun IronPulseToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    activeTrackColor: Color? = null
) {
    val tokens = LocalIronPulseTokens.current
    val haptics = LocalIronPulseHaptics.current
    val noAnim = tokens.performance.noAnimations
    val interactionSource = remember { MutableInteractionSource() }

    val resolvedAccent = activeTrackColor ?: tokens.accentColor
    val targetTrackBg = when {
        !enabled && checked -> resolvedAccent.copy(alpha = 0.42f)
        !enabled -> tokens.wellBg.copy(alpha = 0.55f)
        checked -> resolvedAccent
        else -> tokens.wellBg
    }
    val targetBorderColor = when {
        !enabled -> tokens.subtleBorderColor
        checked -> resolvedAccent
        else -> tokens.surfaceBorderColor
    }
    val targetThumbColor = when {
        checked -> tokens.onAccentColor
        tokens.isLightTheme -> tokens.palette.onSurfaceVariant
        else -> Color(0xFFDCE2EC)
    }

    val trackBg by animateColorAsState(
        targetValue = targetTrackBg,
        animationSpec = tween(if (noAnim) 0 else 160),
        label = "ironToggleBg"
    )
    val borderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = tween(if (noAnim) 0 else 160),
        label = "ironToggleBorder"
    )
    val thumbColor by animateColorAsState(
        targetValue = targetThumbColor,
        animationSpec = tween(if (noAnim) 0 else 160),
        label = "ironToggleThumb"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 24.dp else 3.dp,
        animationSpec = if (noAnim) tween(0) else spring(dampingRatio = 0.72f, stiffness = 780f),
        label = "ironToggleOffset"
    )
    val thumbWidth by animateDpAsState(
        targetValue = if (checked) 23.dp else 21.dp,
        animationSpec = if (noAnim) tween(0) else spring(dampingRatio = 0.72f, stiffness = 780f),
        label = "ironToggleWidth"
    )

    val trackShape = RoundedCornerShape(999.dp)
    val thumbShape = RoundedCornerShape(999.dp)

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 52.dp, minHeight = 48.dp)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = null,
                onValueChange = { next ->
                    haptics?.toggle()
                    onCheckedChange(next)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(50.dp)
                .height(28.dp)
                .tactilePress(
                    enabled = enabled,
                    pressedScale = 0.94f,
                    disabledByPerf = noAnim,
                    cornerRadius = 999.dp,
                    highlightColor = if (checked) tokens.onAccentColor else tokens.accentTextColor,
                    flashAlpha = 0.12f
                )
                .clip(trackShape)
                .background(trackBg, trackShape)
                .border(1.dp, borderColor, trackShape),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .width(thumbWidth)
                    .height(22.dp)
                    .clip(thumbShape)
                    .background(thumbColor, thumbShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(if (checked) 8.dp else 5.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(
                            if (checked) resolvedAccent.copy(alpha = 0.85f)
                            else tokens.wellBg.copy(alpha = 0.72f)
                        )
                )
            }
        }
    }
}

/**
 * Calibrated precision instrument slider replacing stock Material3 Slider.
 * Draws a hairline recessed bar, graduated calibration ticks, active progress fill,
 * and a tactile capsule/lozenge thumb with detent haptics.
 */
@Composable
fun IronPulseSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    activeColor: Color? = null,
    trackColor: Color? = null,
    tickCount: Int = if (steps > 0) (steps + 2).coerceAtMost(11) else 9
) {
    val tokens = LocalIronPulseTokens.current
    val haptics = LocalIronPulseHaptics.current
    val noAnim = tokens.performance.noAnimations

    val minVal = valueRange.start
    val maxVal = valueRange.endInclusive.coerceAtLeast(minVal + 0.0001f)
    val clamped = value.coerceIn(minVal, maxVal)
    val fraction = ((clamped - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)

    var widthPx by remember { mutableIntStateOf(1) }
    var isDragging by remember { mutableStateOf(false) }
    var lastHapticTickIdx by remember { mutableIntStateOf(-1) }

    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val resolvedAccent = activeColor ?: tokens.accentColor
    val resolvedTrack = trackColor ?: tokens.wellBg
    val borderCol = tokens.surfaceBorderColor

    val thumbScale by animateFloatAsState(
        targetValue = if (isDragging) 1.14f else 1.0f,
        animationSpec = if (noAnim) tween(0) else spring(dampingRatio = 0.70f, stiffness = 820f),
        label = "ironSliderThumbScale"
    )

    fun quantize(rawFraction: Float): Float {
        val f = rawFraction.coerceIn(0f, 1f)
        if (steps <= 0) return minVal + f * (maxVal - minVal)
        val segments = (steps + 1).coerceAtLeast(1)
        val stepIdx = (f * segments).roundToInt().coerceIn(0, segments)
        return minVal + (stepIdx.toFloat() / segments.toFloat()) * (maxVal - minVal)
    }

    fun emitFromFraction(rawFraction: Float, isDragEvent: Boolean) {
        val f = rawFraction.coerceIn(0f, 1f)
        val quantized = quantize(f)
        val segments = if (steps > 0) steps + 1 else 16
        val tickIdx = ((quantized - minVal) / (maxVal - minVal) * segments).roundToInt()
        if (!isDragEvent || tickIdx != lastHapticTickIdx) {
            lastHapticTickIdx = tickIdx
            haptics?.timerAdjust()
        }
        latestOnValueChange(quantized)
    }

    val density = LocalDensity.current
    val thumbHalfPx = with(density) { 10.dp.toPx() }

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .onSizeChanged { widthPx = it.width.coerceAtLeast(1) }
            .semantics(mergeDescendants = true) {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = clamped,
                    range = minVal..maxVal,
                    steps = steps
                )
                setProgress { target ->
                    val next = target.coerceIn(minVal, maxVal)
                    latestOnValueChange(next)
                    true
                }
            }
            .pointerInput(enabled, minVal, maxVal, steps) {
                if (!enabled) return@pointerInput
                detectTapGestures { pos ->
                    val usable = (widthPx - thumbHalfPx * 2f).coerceAtLeast(1f)
                    val f = ((pos.x - thumbHalfPx) / usable).coerceIn(0f, 1f)
                    emitFromFraction(f, isDragEvent = false)
                }
            }
            .pointerInput(enabled, minVal, maxVal, steps) {
                if (!enabled) return@pointerInput
                var currentFrac = fraction
                detectHorizontalDragGestures(
                    onDragStart = { startOffset ->
                        isDragging = true
                        val usable = (widthPx - thumbHalfPx * 2f).coerceAtLeast(1f)
                        currentFrac = ((startOffset.x - thumbHalfPx) / usable).coerceIn(0f, 1f)
                        emitFromFraction(currentFrac, isDragEvent = false)
                    },
                    onDragEnd = { isDragging = false },
                    onDragCancel = { isDragging = false },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        val usable = (widthPx - thumbHalfPx * 2f).coerceAtLeast(1f)
                        currentFrac = (currentFrac + dragAmount / usable).coerceIn(0f, 1f)
                        emitFromFraction(currentFrac, isDragEvent = true)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
        ) {
            val padX = 10.dp.toPx()
            val trackW = (size.width - padX * 2f).coerceAtLeast(4f)
            val trackH = 6.dp.toPx()
            val trackTop = (size.height - trackH) * 0.5f
            val corner = CornerRadius(trackH * 0.5f, trackH * 0.5f)
            val strokePx = 1.dp.toPx()

            // Base recessed track
            drawRoundRect(
                color = resolvedTrack,
                topLeft = Offset(padX, trackTop),
                size = Size(trackW, trackH),
                cornerRadius = corner
            )
            drawRoundRect(
                color = borderCol,
                topLeft = Offset(padX, trackTop),
                size = Size(trackW, trackH),
                cornerRadius = corner,
                style = Stroke(width = strokePx)
            )

            // Active fill bar
            val activeW = (trackW * fraction).coerceAtLeast(0f)
            if (activeW > 1f) {
                drawRoundRect(
                    color = if (enabled) resolvedAccent else resolvedAccent.copy(alpha = 0.45f),
                    topLeft = Offset(padX, trackTop),
                    size = Size(activeW, trackH),
                    cornerRadius = corner
                )
            }

            // Graduated tick marks below/above track center
            val safeTicks = tickCount.coerceIn(3, 17)
            for (i in 0 until safeTicks) {
                val tf = i.toFloat() / (safeTicks - 1).toFloat()
                val tx = padX + tf * trackW
                val activeTick = tf <= fraction + 0.005f
                val tickCol = if (activeTick) {
                    tokens.onAccentColor.copy(alpha = 0.55f)
                } else {
                    tokens.mutedTextColor.copy(alpha = 0.35f)
                }
                drawLine(
                    color = tickCol,
                    start = Offset(tx, trackTop + trackH * 0.25f),
                    end = Offset(tx, trackTop + trackH * 0.75f),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Machined lozenge thumb
            val thumbCenterX = padX + trackW * fraction
            val thumbW = 16.dp.toPx() * thumbScale
            val thumbH = 24.dp.toPx() * thumbScale
            val thumbTop = (size.height - thumbH) * 0.5f
            val thumbLeft = thumbCenterX - thumbW * 0.5f
            val thumbCorner = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            val thumbFill = if (isDragging) resolvedAccent else tokens.controlBg
            val thumbRim = if (isDragging) tokens.onAccentColor else resolvedAccent

            drawRoundRect(
                color = thumbFill,
                topLeft = Offset(thumbLeft, thumbTop),
                size = Size(thumbW, thumbH),
                cornerRadius = thumbCorner
            )
            drawRoundRect(
                color = thumbRim,
                topLeft = Offset(thumbLeft, thumbTop),
                size = Size(thumbW, thumbH),
                cornerRadius = thumbCorner,
                style = Stroke(width = if (isDragging) 1.6.dp.toPx() else 1.25.dp.toPx())
            )
            // Engraved center grip notch
            drawLine(
                color = if (isDragging) tokens.onAccentColor else resolvedAccent,
                start = Offset(thumbCenterX, thumbTop + thumbH * 0.30f),
                end = Offset(thumbCenterX, thumbTop + thumbH * 0.70f),
                strokeWidth = 1.5.dp.toPx()
            )
        }
    }
}

/**
 * Custom anchored hairline popover replacing stock Android DropdownMenu.
 * Renders a crisp bordered panel with smooth scale-slide entrance and zero grey Android shadows.
 */
@Composable
fun IronPulsePopover(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 4.dp),
    minWidth: Dp = 196.dp,
    maxWidth: Dp = 280.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    if (!expanded) return
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations
    val density = LocalDensity.current
    val offsetPx = with(density) {
        IntOffset(offset.x.roundToPx(), offset.y.roundToPx())
    }

    val scaleAnim = remember { Animatable(if (noAnim) 1f else 0.92f) }
    val alphaAnim = remember { Animatable(if (noAnim) 1f else 0f) }
    val slideAnim = remember { Animatable(if (noAnim) 0f else -8f) }

    LaunchedEffect(expanded) {
        if (noAnim) {
            scaleAnim.snapTo(1f)
            alphaAnim.snapTo(1f)
            slideAnim.snapTo(0f)
        } else {
            launch { scaleAnim.animateTo(1f, spring(dampingRatio = 0.80f, stiffness = 780f)) }
            launch { slideAnim.animateTo(0f, spring(dampingRatio = 0.80f, stiffness = 780f)) }
            launch { alphaAnim.animateTo(1f, tween(110, easing = FastOutSlowInEasing)) }
        }
    }

    Popup(
        alignment = Alignment.TopEnd,
        offset = offsetPx,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true)
    ) {
        Column(
            modifier = modifier
                .widthIn(min = minWidth, max = maxWidth)
                .graphicsLayer {
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                    translationY = slideAnim.value * density.density
                    alpha = alphaAnim.value
                    transformOrigin = TransformOrigin(0.85f, 0f)
                }
                .clip(tokens.cardShape)
                .background(tokens.controlBg, tokens.cardShape)
                .border(1.dp, tokens.surfaceBorderColor, tokens.cardShape)
                .padding(vertical = 4.dp),
            content = content
        )
    }
}

@Composable
fun IronPulsePopoverItem(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: IronPulseIcon? = null,
    selected: Boolean = false,
    destructive: Boolean = false
) {
    val tokens = LocalIronPulseTokens.current
    val haptics = LocalIronPulseHaptics.current
    val noAnim = tokens.performance.noAnimations
    val interactionSource = remember { MutableInteractionSource() }
    val fgColor = when {
        destructive -> tokens.dangerColor
        selected -> tokens.accentTextColor
        else -> tokens.palette.onSurface
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .tactilePress(
                pressedScale = 0.975f,
                disabledByPerf = noAnim,
                cornerRadius = tokens.buttonRadius,
                highlightColor = fgColor,
                flashAlpha = 0.08f
            )
            .background(if (selected) tokens.accentColor.copy(alpha = 0.12f) else Color.Transparent)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    haptics?.buttonTap()
                    onClick()
                }
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (leadingIcon != null) {
            ThemedIcon(
                icon = leadingIcon,
                contentDescription = null,
                tint = fgColor,
                size = 18.dp
            )
        }
        Text(
            text = label,
            fontFamily = tokens.fontPack.bodyFont,
            fontSize = 13.sp,
            fontWeight = if (selected || destructive) FontWeight.Bold else FontWeight.SemiBold,
            color = fgColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (selected) {
            ThemedIcon(
                icon = IronPulseIcon.CHECK,
                contentDescription = null,
                tint = tokens.accentTextColor,
                size = 16.dp
            )
        }
    }
}

/**
 * Custom edge-to-edge slide-scale drawer sheet replacing stock Material3 ModalBottomSheet.
 * Uses a dimmed scrim, machined top grip handle, crisp hairline rim, and unified spring physics.
 */
@Composable
fun IronPulseSheetDrawer(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    shape: Shape? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations
    val density = LocalDensity.current
    val resolvedBg = containerColor ?: tokens.canvasSecondaryBg
    val resolvedShape = shape ?: tokens.sheetTopShape

    val slideAnim = remember { Animatable(if (noAnim) 0f else 1f) }
    val alphaAnim = remember { Animatable(if (noAnim) 1f else 0f) }

    LaunchedEffect(Unit) {
        if (!noAnim) {
            launch { slideAnim.animateTo(0f, spring(dampingRatio = 0.84f, stiffness = 620f)) }
            launch { alphaAnim.animateTo(1f, tween(140, easing = FastOutSlowInEasing)) }
        }
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.62f * alphaAnim.value))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .graphicsLayer {
                        val s = slideAnim.value
                        translationY = s * 160.dp.toPx()
                        val sc = 1f - 0.03f * s
                        scaleX = sc
                        scaleY = sc
                        alpha = alphaAnim.value
                        transformOrigin = TransformOrigin(0.5f, 1f)
                    }
                    .clip(resolvedShape)
                    .background(resolvedBg, resolvedShape)
                    .border(
                        BorderStroke(
                            1.dp,
                            lerp(tokens.surfaceBorderColor, tokens.accentColor, 0.16f)
                        ),
                        resolvedShape
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .navigationBarsPadding()
                    .imePadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 10.dp)
                        .width(38.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(tokens.accentColor.copy(alpha = 0.62f))
                )
                CompositionLocalProvider(LocalContentColor provides tokens.palette.onSurface) {
                    content()
                }
            }
        }
    }
}
