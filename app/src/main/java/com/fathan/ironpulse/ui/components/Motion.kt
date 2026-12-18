package com.fathan.ironpulse.ui.components

import android.content.Context
import android.content.res.Resources
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.produceState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.fathan.ironpulse.model.ThemeAnimationStyle
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.LocalSuppressTabCardFade
import com.fathan.ironpulse.ui.theme.LocalTabSettled
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.hypot

@Immutable
object IronPulseMotion {
    const val DURATION_FAST_MS: Int = 160
    const val DURATION_STANDARD_MS: Int = 220

    val PressSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.68f,
        stiffness = 780f
    )

    val MorphSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.72f,
        stiffness = 560f
    )

    val ReturnMorphSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.78f,
        stiffness = 500f
    )

    val OrbSnapSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.72f,
        stiffness = 580f
    )

    val BubbleSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.72f,
        stiffness = 640f
    )

    val BubbleSizeSpring: SpringSpec<IntSize> = spring(
        dampingRatio = 0.78f,
        stiffness = 660f
    )

    val FluidCardSpring: SpringSpec<IntSize> = spring(
        dampingRatio = 0.78f,
        stiffness = 640f
    )

    val TabSlideSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.86f,
        stiffness = 780f
    )

    val ModalEntranceSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.78f,
        stiffness = 720f
    )

    val StaggerCardSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.80f,
        stiffness = 680f
    )

    val MascotBlinkSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.66f,
        stiffness = 740f
    )

    val MascotGazeSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.66f,
        stiffness = 280f
    )

    val MascotHeadTiltSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.66f,
        stiffness = 290f
    )

    val IndicatorDpSpring: SpringSpec<Dp> = spring(
        dampingRatio = 0.76f,
        stiffness = 680f
    )

    val IndicatorFloatSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.76f,
        stiffness = 700f
    )

    val ShortFadeSpec: FiniteAnimationSpec<Float> = tween(durationMillis = 115, easing = FastOutSlowInEasing)
}

@Immutable
enum class TabChoreography {
    HORIZONTAL_GLIDE
}

@Immutable
data class ThemeMotionSpec(
    val style: ThemeAnimationStyle,
    val tabChoreography: TabChoreography,
    // 1. Tab transitions
    val tabSlideSpring: SpringSpec<Float>,
    val tabSlideFraction: Float,
    val tabEnterScale: Float,
    val tabExitScale: Float,
    val tabPerspectiveDeg: Float,
    // 2. Card entrance
    val cardRevealSpring: SpringSpec<Float>,
    val cardFadeMs: Int,
    val cardSlideYDp: Float,
    val cardSlideXDp: Float,
    val cardStartScale: Float,
    // 3. Tactile press
    val pressSpring: SpringSpec<Float>,
    val pressDepthFactor: Float,
    // 4. Bottom nav indicator & icon
    val navIndicatorSpring: SpringSpec<Float>,
    val navIconSpring: SpringSpec<Float>,
    val navActiveScale: Float,
    // 5. CTA sheen (exclusively for active incomplete Start Workout CTA)
    val sheenPeakAlpha: Float,
    val sheenDurationMs: Int,
    // 6. Hero atmosphere & clock orbital ring
    val heroBreathMs: Int,
    val heroOrbitMs: Int,
    val heroAuraSwing: Float,
    // 7. Focus card surface rim highlight
    val surfaceRimAlpha: Float,
    // 8. Modal & dialog entrance
    val modalSpring: SpringSpec<Float>,
    val modalFadeMs: Int,
    val modalStartScale: Float,
    // 9. Backdrop cadence & ambient breathing
    val backdropCadenceScale: Float,
    val backdropBreathAlpha: Float,
    // 10. Mascot flight & progress fill
    val mascotMorphSpring: SpringSpec<Float>,
    val mascotReturnSpring: SpringSpec<Float>,
    val progressFillMs: Int
)

object MotionStyleCatalog {
    val fluidSpec: ThemeMotionSpec = ThemeMotionSpec(
        style = ThemeAnimationStyle.SILK_GLIDE,
        tabChoreography = TabChoreography.HORIZONTAL_GLIDE,
        tabSlideSpring = spring(dampingRatio = 0.84f, stiffness = 680f),
        tabSlideFraction = 0.30f,
        tabEnterScale = 0.990f,
        tabExitScale = 0.988f,
        tabPerspectiveDeg = 0f,
        cardRevealSpring = spring(dampingRatio = 0.86f, stiffness = 720f),
        cardFadeMs = 130,
        cardSlideYDp = 4f,
        cardSlideXDp = 14f,
        cardStartScale = 0.982f,
        pressSpring = spring(dampingRatio = 0.76f, stiffness = 860f),
        pressDepthFactor = 0.92f,
        navIndicatorSpring = spring(dampingRatio = 0.70f, stiffness = 520f),
        navIconSpring = spring(dampingRatio = 0.64f, stiffness = 580f),
        navActiveScale = 1.10f,
        sheenPeakAlpha = 0.42f,
        sheenDurationMs = 2400,
        heroBreathMs = 4600,
        heroOrbitMs = 15000,
        heroAuraSwing = 0.055f,
        surfaceRimAlpha = 0.14f,
        modalSpring = spring(dampingRatio = 0.88f, stiffness = 780f),
        modalFadeMs = 105,
        modalStartScale = 0.965f,
        backdropCadenceScale = 1.12f,
        backdropBreathAlpha = 0.05f,
        mascotMorphSpring = spring(dampingRatio = 0.84f, stiffness = 680f),
        mascotReturnSpring = IronPulseMotion.ReturnMorphSpring,
        progressFillMs = 160
    )

    fun resolve(@Suppress("UNUSED_PARAMETER") style: ThemeAnimationStyle = ThemeAnimationStyle.SILK_GLIDE): ThemeMotionSpec =
        fluidSpec
}

val LocalThemeMotionSpec = staticCompositionLocalOf {
    MotionStyleCatalog.fluidSpec
}

/**
 * Pure GPU-layer sheen sweep rendered once via [drawWithCache] and translated exclusively in
 * [graphicsLayer] so active CTAs shimmer clearly at 60–120 FPS even while scrolling.
 */
@Composable
fun GpuSheenOverlay(
    active: Boolean,
    tint: Color = Color.White,
    peakAlpha: Float = LocalThemeMotionSpec.current.sheenPeakAlpha,
    durationMs: Int = LocalThemeMotionSpec.current.sheenDurationMs,
    modifier: Modifier = Modifier
) {
    val shouldSweep = active &&
        peakAlpha > 0.005f &&
        LocalTabSettled.current
    if (!shouldSweep) return

    val infinite = rememberInfiniteTransition(label = "gpuSheenInfinite")
    val safeDuration = durationMs.coerceIn(1400, 6000)
    val sweepStartMs = (safeDuration * 0.36f).toInt()
    val progress = infinite.animateFloat(
        initialValue = -0.55f,
        targetValue = 1.55f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = safeDuration
                -0.55f at 0 using LinearEasing
                -0.55f at sweepStartMs using FastOutSlowInEasing
                1.55f at safeDuration
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "gpuSheenProgress"
    )

    Box(modifier = modifier.clipToBounds()) {
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = (progress.value - 0.5f) * size.width * 1.18f
                }
                .drawWithCache {
                    if (size.width <= 2f || size.height <= 2f) {
                        return@drawWithCache onDrawBehind {}
                    }
                    val bandWidth = (size.width * 0.48f).coerceAtLeast(48f)
                    val cx = size.width * 0.5f
                    val sweepBrush = Brush.linearGradient(
                        0.0f to Color.Transparent,
                        0.26f to tint.copy(alpha = (peakAlpha * 0.42f).coerceIn(0f, 1f)),
                        0.50f to tint.copy(alpha = peakAlpha.coerceIn(0f, 1f)),
                        0.74f to tint.copy(alpha = (peakAlpha * 0.42f).coerceIn(0f, 1f)),
                        1.0f to Color.Transparent,
                        start = Offset(cx - bandWidth * 0.56f, 0f),
                        end = Offset(cx + bandWidth * 0.56f, size.height)
                    )
                    onDrawBehind {
                        drawRect(sweepBrush)
                    }
                }
        )
    }
}

/**
 * Zero-recomposition GPU-only staggered spring entrance for screen cards & list rows.
 * Waits while [active] is false (e.g. pre-warmed inactive tabs) and cascades in when [active] becomes true.
 * Automatically honors [LocalThemeMotionSpec].
 */
fun Modifier.staggeredCardEntrance(
    index: Int,
    active: Boolean = true,
    disabledByPerf: Boolean = false
): Modifier = if (disabledByPerf) {
    this
} else {
    this then StaggeredCardEntranceElement(index = index, active = active)
}

private data class StaggeredCardEntranceElement(
    val index: Int,
    val active: Boolean
) : ModifierNodeElement<StaggeredCardEntranceNode>() {
    override fun create(): StaggeredCardEntranceNode = StaggeredCardEntranceNode(index, active)
    override fun update(node: StaggeredCardEntranceNode) {
        node.updateState(index, active)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "staggeredCardEntrance"
        properties["index"] = index
        properties["active"] = active
    }
}

private class StaggeredCardEntranceNode(
    private var index: Int,
    private var active: Boolean
) : Modifier.Node(), LayoutModifierNode, CompositionLocalConsumerModifierNode {

    private val alphaAnim = Animatable(1f)
    private val offsetFractionAnim = Animatable(0f)
    private val scaleAnim = Animatable(1f)
    private var animJob: Job? = null
    private var revealedForActiveSession = false
    private var activeSlideYDp = 20f
    private var activeSlideXDp = 0f
    private var initializedOnAttach = false

    private fun snapRevealedNow() {
        animJob?.cancel()
        animJob = null
        revealedForActiveSession = true
        coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) {
            alphaAnim.snapTo(1f)
            offsetFractionAnim.snapTo(0f)
            scaleAnim.snapTo(1f)
        }
    }

    private fun triggerReveal() {
        if (!isAttached) return
        if (currentValueOf(LocalSuppressTabCardFade)) {
            snapRevealedNow()
            return
        }
        val spec = currentValueOf(LocalThemeMotionSpec)
        activeSlideYDp = spec.cardSlideYDp
        activeSlideXDp = spec.cardSlideXDp
        animJob?.cancel()
        revealedForActiveSession = true
        animJob = coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) {
            alphaAnim.snapTo(0f)
            offsetFractionAnim.snapTo(1f)
            scaleAnim.snapTo(spec.cardStartScale)
            launch(start = CoroutineStart.UNDISPATCHED) {
                alphaAnim.animateTo(1f, tween(spec.cardFadeMs, easing = FastOutSlowInEasing))
            }
            launch(start = CoroutineStart.UNDISPATCHED) {
                offsetFractionAnim.animateTo(0f, spec.cardRevealSpring)
            }
            launch(start = CoroutineStart.UNDISPATCHED) {
                scaleAnim.animateTo(1f, spec.cardRevealSpring)
            }
        }
    }

    fun updateState(nextIndex: Int, nextActive: Boolean) {
        val suppressFade = if (isAttached) currentValueOf(LocalSuppressTabCardFade) else false
        val becameActive = !active && nextActive
        index = nextIndex
        active = nextActive
        if (suppressFade) {
            if (!revealedForActiveSession) {
                snapRevealedNow()
            }
            return
        }
        if (becameActive || (nextActive && !revealedForActiveSession)) {
            triggerReveal()
        } else if (!nextActive) {
            revealedForActiveSession = false
        }
    }

    override fun onAttach() {
        initializedOnAttach = false
    }

    override fun onDetach() {
        animJob?.cancel()
        animJob = null
        initializedOnAttach = false
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        if (!initializedOnAttach) {
            initializedOnAttach = true
            if (currentValueOf(LocalSuppressTabCardFade)) {
                snapRevealedNow()
            } else if (active && !revealedForActiveSession) {
                triggerReveal()
            } else if (!active) {
                coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) {
                    alphaAnim.snapTo(0f)
                    offsetFractionAnim.snapTo(1f)
                }
            }
        }
        val placeable = measurable.measure(constraints)
        val a = alphaAnim.value.coerceIn(0f, 1f)
        val tFrac = offsetFractionAnim.value
        val s = scaleAnim.value
        val settled = !alphaAnim.isRunning &&
            !offsetFractionAnim.isRunning &&
            !scaleAnim.isRunning &&
            abs(a - 1f) < 0.002f &&
            abs(tFrac) < 0.002f &&
            abs(s - 1f) < 0.002f
        val density = if (settled) 1f else currentValueOf(LocalDensity).density
        val slideYPx = activeSlideYDp * density
        val slideXPx = activeSlideXDp * density
        return layout(placeable.width, placeable.height) {
            if (settled) {
                placeable.place(0, 0)
            } else {
                placeable.placeWithLayer(0, 0) {
                    alpha = a
                    translationY = tFrac * slideYPx
                    translationX = tFrac * slideXPx
                    scaleX = s
                    scaleY = s
                    transformOrigin = TransformOrigin(0.5f, 0.35f)
                }
            }
        }
    }
}

/**
 * Zero-recomposition GPU-only fluid spring entrance for modal cards and dialogs.
 * Automatically honors [LocalThemeMotionSpec].
 */
fun Modifier.fluidModalEntrance(
    disabledByPerf: Boolean = false
): Modifier = if (disabledByPerf) {
    this
} else {
    this then FluidModalEntranceElement
}

private data object FluidModalEntranceElement : ModifierNodeElement<FluidModalEntranceNode>() {
    override fun create(): FluidModalEntranceNode = FluidModalEntranceNode()
    override fun update(node: FluidModalEntranceNode) {}
    override fun InspectorInfo.inspectableProperties() {
        name = "fluidModalEntrance"
    }
}

private class FluidModalEntranceNode :
    Modifier.Node(),
    LayoutModifierNode,
    CompositionLocalConsumerModifierNode {
    private val scaleAnim = Animatable(0.955f)
    private val alphaAnim = Animatable(0f)
    private val slideYFractionAnim = Animatable(1f)
    private var entranceStarted = false

    override fun onAttach() {
        entranceStarted = false
    }

    override fun onDetach() {
        entranceStarted = false
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        if (!entranceStarted) {
            entranceStarted = true
            val spec = currentValueOf(LocalThemeMotionSpec)
            coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) {
                scaleAnim.snapTo(spec.modalStartScale)
                alphaAnim.snapTo(0f)
                slideYFractionAnim.snapTo(1f)
                launch(start = CoroutineStart.UNDISPATCHED) {
                    scaleAnim.animateTo(1f, spec.modalSpring)
                }
                launch(start = CoroutineStart.UNDISPATCHED) {
                    slideYFractionAnim.animateTo(0f, spec.modalSpring)
                }
                launch(start = CoroutineStart.UNDISPATCHED) {
                    alphaAnim.animateTo(1f, tween(spec.modalFadeMs, easing = FastOutSlowInEasing))
                }
            }
        }
        val placeable = measurable.measure(constraints)
        val s = scaleAnim.value
        val a = alphaAnim.value
        val slideFrac = slideYFractionAnim.value
        val settled = !scaleAnim.isRunning &&
            !alphaAnim.isRunning &&
            !slideYFractionAnim.isRunning &&
            abs(s - 1f) < 0.001f &&
            abs(a - 1f) < 0.002f &&
            abs(slideFrac) < 0.002f
        val slidePx = if (settled) 0f else 18.dp.toPx() * slideFrac
        return layout(placeable.width, placeable.height) {
            if (settled) {
                placeable.place(0, 0)
            } else {
                placeable.placeWithLayer(0, 0) {
                    scaleX = s
                    scaleY = s
                    translationY = slidePx
                    alpha = a
                    transformOrigin = TransformOrigin(0.5f, 0.52f)
                }
            }
        }
    }
}

/**
 * Zero-allocation, zero-recomposition Modifier.Node implementation of tactile spring press with
 * a shape-exact clipped touch-origin sheen and crisp inner rim highlight (replacing Android ripples).
 */
fun Modifier.tactilePress(
    enabled: Boolean = true,
    pressedScale: Float = 0.968f,
    disabledByPerf: Boolean = false,
    cornerRadius: Dp = Dp.Unspecified,
    highlightColor: Color = Color.Unspecified,
    flashAlpha: Float = 0.11f,
    shape: Shape? = null
): Modifier = if (!enabled) {
    this
} else {
    this then TactilePressElement(
        pressedScale = pressedScale,
        disabledByPerf = disabledByPerf,
        cornerRadius = cornerRadius,
        highlightColor = highlightColor,
        flashAlpha = flashAlpha,
        shape = shape
    )
}

private data class TactilePressElement(
    val pressedScale: Float,
    val disabledByPerf: Boolean,
    val cornerRadius: Dp,
    val highlightColor: Color,
    val flashAlpha: Float,
    val shape: Shape?
) : ModifierNodeElement<TactilePressNode>() {
    override fun create(): TactilePressNode = TactilePressNode(
        pressedScale = pressedScale,
        disabledByPerf = disabledByPerf,
        cornerRadius = cornerRadius,
        highlightColor = highlightColor,
        flashAlpha = flashAlpha,
        shape = shape
    )

    override fun update(node: TactilePressNode) {
        node.pressedScale = pressedScale
        node.disabledByPerf = disabledByPerf
        node.cornerRadius = cornerRadius
        node.highlightColor = highlightColor
        node.flashAlpha = flashAlpha
        node.shape = shape
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "tactilePress"
        properties["pressedScale"] = pressedScale
        properties["disabledByPerf"] = disabledByPerf
        properties["cornerRadius"] = cornerRadius
        properties["highlightColor"] = highlightColor
        properties["flashAlpha"] = flashAlpha
        properties["shape"] = shape
    }
}

private class TactilePressNode(
    var pressedScale: Float,
    var disabledByPerf: Boolean,
    var cornerRadius: Dp,
    var highlightColor: Color,
    var flashAlpha: Float,
    var shape: Shape?
) : Modifier.Node(),
    PointerInputModifierNode,
    LayoutModifierNode,
    DrawModifierNode,
    CompositionLocalConsumerModifierNode {

    private val scaleAnim = Animatable(1f)
    private val highlightAnim = Animatable(0f)
    private var animJob: Job? = null
    private var isPressed = false
    private var downX = 0f
    private var downY = 0f
    private var hasTouchOrigin = false
    private var pressStartNanos = 0L

    // Cached shape outline & clip path so draw() stays allocation-free during animations
    private var cachedOutline: Outline? = null
    private val cachedClipPath = Path()
    private var cachedSize = Size.Unspecified
    private var cachedShape: Shape? = null
    private var cachedLayoutDir: androidx.compose.ui.unit.LayoutDirection? = null
    private var cachedDensity = -1f

    private fun setPressed(next: Boolean) {
        if (isPressed == next) return
        isPressed = next
        if (!isAttached) return
        val spec = currentValueOf(LocalThemeMotionSpec)
        val depth = (1f - pressedScale) * spec.pressDepthFactor
        val targetScale = if (next && !disabledByPerf) (1f - depth).coerceIn(0.84f, 0.992f) else 1f
        if (next) {
            pressStartNanos = System.nanoTime()
        }
        val elapsedMs = if (!next && pressStartNanos > 0L) {
            (System.nanoTime() - pressStartNanos) / 1_000_000L
        } else {
            999L
        }
        animJob?.cancel()
        animJob = coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) {
            if (disabledByPerf) {
                scaleAnim.snapTo(1f)
                highlightAnim.snapTo(if (next) 1f else 0f)
                invalidateDraw()
            } else if (next) {
                launch(start = CoroutineStart.UNDISPATCHED) {
                    scaleAnim.animateTo(targetScale, spec.pressSpring)
                }
                launch(start = CoroutineStart.UNDISPATCHED) {
                    highlightAnim.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 70, easing = FastOutSlowInEasing)
                    )
                }
            } else {
                launch(start = CoroutineStart.UNDISPATCHED) {
                    // Brief settle on ultra-quick taps so feedback reads cleanly without feeling sluggish
                    if (elapsedMs < 75L && highlightAnim.value < 0.88f) {
                        highlightAnim.animateTo(
                            targetValue = 0.94f,
                            animationSpec = tween(durationMillis = 50, easing = LinearEasing)
                        )
                        delay(28L)
                    }
                    highlightAnim.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 210, easing = FastOutSlowInEasing)
                    )
                }
                launch(start = CoroutineStart.UNDISPATCHED) {
                    scaleAnim.animateTo(1f, spec.pressSpring)
                }
            }
        }
    }

    override fun onPointerEvent(
        pointerEvent: PointerEvent,
        pass: PointerEventPass,
        bounds: IntSize
    ) {
        if (pass != PointerEventPass.Initial) return
        when (pointerEvent.type) {
            PointerEventType.Press -> {
                val first = pointerEvent.changes.firstOrNull()
                if (first != null) {
                    downX = first.position.x
                    downY = first.position.y
                    hasTouchOrigin = true
                    setPressed(true)
                }
            }
            PointerEventType.Move -> {
                if (isPressed) {
                    val touchSlop = currentValueOf(LocalViewConfiguration).touchSlop
                    val first = pointerEvent.changes.firstOrNull()
                    if (first == null ||
                        abs(first.position.x - downX) > touchSlop ||
                        abs(first.position.y - downY) > touchSlop
                    ) {
                        setPressed(false)
                    }
                }
            }
            PointerEventType.Release, PointerEventType.Exit -> {
                setPressed(false)
            }
            else -> {
                if (!pointerEvent.changes.any { it.pressed }) {
                    setPressed(false)
                }
            }
        }
    }

    override fun onCancelPointerInput() {
        setPressed(false)
    }

    override fun onDetach() {
        isPressed = false
        hasTouchOrigin = false
        animJob?.cancel()
        animJob = null
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        val p = highlightAnim.value
        if (p <= 0.005f || size.width <= 1f || size.height <= 1f) return
        val tokens = currentValueOf(LocalIronPulseTokens)
        val resolvedHighlight = if (highlightColor != Color.Unspecified) {
            highlightColor
        } else {
            tokens.accentTextColor
        }

        val originX = if (hasTouchOrigin) downX.coerceIn(0f, size.width) else size.width * 0.5f
        val originY = if (hasTouchOrigin) downY.coerceIn(0f, size.height) else size.height * 0.5f
        val maxDist = hypot(
            maxOf(originX, size.width - originX),
            maxOf(originY, size.height - originY)
        ).coerceAtLeast(18.dp.toPx())
        val sheenRadius = (maxDist * (0.48f + 0.52f * p)).coerceAtLeast(24.dp.toPx())
        val washAlpha = (flashAlpha * p).coerceIn(0f, 0.24f)
        val sheenAlpha = ((flashAlpha * 1.45f) * p).coerceIn(0f, 0.28f)
        val rimStrokePx = 1.3.dp.toPx()
        val rimColor = resolvedHighlight.copy(alpha = (0.78f * p).coerceIn(0f, 0.90f))

        val activeShape = shape
        if (activeShape != null) {
            val outline = if (
                cachedOutline != null &&
                cachedSize == size &&
                cachedShape === activeShape &&
                cachedLayoutDir == layoutDirection &&
                cachedDensity == density
            ) {
                cachedOutline!!
            } else {
                activeShape.createOutline(size, layoutDirection, this).also {
                    cachedOutline = it
                    cachedSize = size
                    cachedShape = activeShape
                    cachedLayoutDir = layoutDirection
                    cachedDensity = density
                    cachedClipPath.reset()
                    cachedClipPath.addOutline(it)
                }
            }
            clipPath(cachedClipPath) {
                if (washAlpha > 0.002f) {
                    drawRect(color = resolvedHighlight.copy(alpha = washAlpha))
                }
                if (sheenAlpha > 0.002f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to resolvedHighlight.copy(alpha = sheenAlpha),
                            0.62f to resolvedHighlight.copy(alpha = sheenAlpha * 0.34f),
                            1.0f to Color.Transparent,
                            center = Offset(originX, originY),
                            radius = sheenRadius
                        ),
                        radius = sheenRadius,
                        center = Offset(originX, originY)
                    )
                }
                // Draw doubled stroke clipped inside shape so exact inner edge is a crisp 1.3.dp rim with zero overflow
                drawOutline(
                    outline = outline,
                    color = rimColor,
                    style = Stroke(width = rimStrokePx * 2f)
                )
            }
        } else {
            val radiusDp = if (cornerRadius == Dp.Unspecified) tokens.buttonRadius else cornerRadius
            val maxRadius = minOf(size.width, size.height) * 0.5f
            val radiusPx = if (radiusDp >= 500.dp) maxRadius else radiusDp.toPx().coerceIn(0f, maxRadius)
            val corner = CornerRadius(radiusPx, radiusPx)
            val inset = rimStrokePx * 0.5f
            if (washAlpha > 0.002f) {
                drawRoundRect(
                    color = resolvedHighlight.copy(alpha = washAlpha),
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = corner
                )
            }
            if (sheenAlpha > 0.002f) {
                cachedClipPath.reset()
                cachedClipPath.addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        left = 0f,
                        top = 0f,
                        right = size.width,
                        bottom = size.height,
                        cornerRadius = corner
                    )
                )
                clipPath(cachedClipPath) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to resolvedHighlight.copy(alpha = sheenAlpha),
                            0.62f to resolvedHighlight.copy(alpha = sheenAlpha * 0.34f),
                            1.0f to Color.Transparent,
                            center = Offset(originX, originY),
                            radius = sheenRadius
                        ),
                        radius = sheenRadius,
                        center = Offset(originX, originY)
                    )
                }
            }
            drawRoundRect(
                color = rimColor,
                topLeft = Offset(inset, inset),
                size = Size((size.width - rimStrokePx).coerceAtLeast(1f), (size.height - rimStrokePx).coerceAtLeast(1f)),
                cornerRadius = CornerRadius(
                    (radiusPx - inset).coerceAtLeast(0f),
                    (radiusPx - inset).coerceAtLeast(0f)
                ),
                style = Stroke(width = rimStrokePx)
            )
        }
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        val s = scaleAnim.value
        val settled = !scaleAnim.isRunning && abs(s - 1f) < 0.001f
        return layout(placeable.width, placeable.height) {
            if (settled) {
                placeable.place(0, 0)
            } else {
                placeable.placeWithLayer(0, 0) {
                    scaleX = s
                    scaleY = s
                }
            }
        }
    }
}

object ScaledBackdropCache {
    val bitmaps = ConcurrentHashMap<Long, ImageBitmap>()

    private fun keyFor(@DrawableRes resId: Int, targetMaxDimPx: Int): Long =
        (resId.toLong() shl 20) or targetMaxDimPx.toLong()

    fun getCached(@DrawableRes resId: Int, targetMaxDimPx: Int = 1024): ImageBitmap? =
        bitmaps[keyFor(resId, targetMaxDimPx)]

    fun preload(context: Context, @DrawableRes resId: Int, targetMaxDimPx: Int = 1024) {
        val key = keyFor(resId, targetMaxDimPx)
        if (bitmaps.containsKey(key)) return
        decodeSampledBitmap(context.resources, resId, targetMaxDimPx)?.let { img ->
            bitmaps.putIfAbsent(key, img)
        }
    }
}

/**
 * Decodes and downsamples large drawable backdrops once on Dispatchers.IO and keeps
 * a process-wide memory cache so cold start & tab switches render on Frame 1 without pop-in.
 */
@Composable
fun rememberScaledResourceBitmap(
    @DrawableRes resId: Int,
    targetMaxDimPx: Int = 1024
): ImageBitmap? {
    val context = LocalContext.current
    val cacheKey = (resId.toLong() shl 20) or targetMaxDimPx.toLong()
    val cached = ScaledBackdropCache.bitmaps[cacheKey]
    if (cached != null) return cached

    val bitmapState = produceState<ImageBitmap?>(initialValue = null, resId, targetMaxDimPx) {
        value = ScaledBackdropCache.bitmaps[cacheKey] ?: withContext(Dispatchers.IO) {
            decodeSampledBitmap(context.resources, resId, targetMaxDimPx)?.also { img ->
                ScaledBackdropCache.bitmaps[cacheKey] = img
            }
        }
    }
    return bitmapState.value
}

private fun decodeSampledBitmap(
    res: Resources,
    @DrawableRes resId: Int,
    targetMaxDimPx: Int
): ImageBitmap? {
    return runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(res, resId, bounds)
        var inSampleSize = 1
        val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
        if (maxSide > targetMaxDimPx) {
            while (maxSide / (inSampleSize * 2) >= targetMaxDimPx) {
                inSampleSize *= 2
            }
        }
        val decodeOpts = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
        }
        BitmapFactory.decodeResource(res, resId, decodeOpts)?.asImageBitmap()
    }.getOrNull()
}
