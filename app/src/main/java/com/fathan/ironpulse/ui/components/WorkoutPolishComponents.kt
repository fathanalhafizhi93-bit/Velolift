package com.fathan.ironpulse.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.model.UiTheme
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.viewmodel.WorkoutCelebrationEvent
import com.fathan.ironpulse.ui.viewmodel.WorkoutCelebrationKind
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated numeric/metric text with vertical digit slide + fade transition.
 * Honors [noAnimations] by switching cleanly without lag or overhead.
 */
@Composable
fun AnimatedMetricText(
    text: String,
    color: Color,
    fontSize: TextUnit,
    fontWeight: FontWeight = FontWeight.ExtraBold,
    fontFamily: FontFamily? = LocalIronPulseTokens.current.fontPack.monoFont,
    modifier: Modifier = Modifier,
    textAlign: TextAlign? = null,
    maxLines: Int = 1,
    slideUp: Boolean = true
) {
    val noAnim = LocalIronPulseTokens.current.performance.noAnimations
    if (noAnim) {
        Text(
            text = text,
            fontFamily = fontFamily,
            fontSize = fontSize,
            fontWeight = fontWeight,
            color = color,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = modifier
        )
        return
    }

    AnimatedContent(
        targetState = text,
        transitionSpec = {
            val dir = if (slideUp) 1 else -1
            (slideInVertically(tween(190, easing = FastOutSlowInEasing)) { h -> (h / 2) * dir } +
                fadeIn(tween(160)) +
                scaleIn(initialScale = 0.92f, animationSpec = tween(190, easing = FastOutSlowInEasing))) togetherWith
                (slideOutVertically(tween(130, easing = FastOutSlowInEasing)) { h -> -(h / 2) * dir } +
                    fadeOut(tween(110)) +
                    scaleOut(targetScale = 0.94f, animationSpec = tween(120)))
        },
        modifier = modifier,
        label = "animatedMetricText"
    ) { value ->
        Text(
            text = value,
            fontFamily = fontFamily,
            fontSize = fontSize,
            fontWeight = fontWeight,
            color = color,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private data class CelebrationParticle(
    val angleRad: Float,
    val distanceFactor: Float,
    val radiusDp: Float,
    val colorIndex: Int,
    val speedFactor: Float
)

/**
 * Non-blocking real-time workout celebration overlay for Set Completion, New Personal Records,
 * and 100% Session Completion. Particles never intercept touch input so the athlete can
 * keep logging or adjust rest timers seamlessly.
 */
@Composable
fun WorkoutCelebrationOverlay(
    event: WorkoutCelebrationEvent?,
    onDismiss: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations

    val particleProgress = remember { Animatable(0f) }
    val bannerScale = remember { Animatable(1f) }

    LaunchedEffect(event?.id, noAnim) {
        if (event == null) return@LaunchedEffect
        if (!noAnim) {
            particleProgress.snapTo(0f)
            bannerScale.snapTo(0.88f)
            bannerScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 620f)
            )
            particleProgress.animateTo(
                1f,
                tween(
                    durationMillis = when (event.kind) {
                        WorkoutCelebrationKind.SET_DONE -> 680
                        WorkoutCelebrationKind.NEW_PR -> 1250
                        WorkoutCelebrationKind.SESSION_COMPLETE -> 1500
                    },
                    easing = LinearOutSlowInEasing
                )
            )
        }
        val holdMs = when (event.kind) {
            WorkoutCelebrationKind.SET_DONE -> 1500L
            WorkoutCelebrationKind.NEW_PR -> 2600L
            WorkoutCelebrationKind.SESSION_COMPLETE -> 3000L
        }
        delay(holdMs)
        onDismiss(event.id)
    }

    val particles = remember(event?.id) {
        val count = when (event?.kind) {
            WorkoutCelebrationKind.SESSION_COMPLETE -> 28
            WorkoutCelebrationKind.NEW_PR -> 20
            WorkoutCelebrationKind.SET_DONE -> 10
            null -> 0
        }
        List(count) { idx ->
            val angle = ((idx.toFloat() / count.coerceAtLeast(1)) * 2f * PI.toFloat()) + ((idx % 3) * 0.14f)
            CelebrationParticle(
                angleRad = angle,
                distanceFactor = 0.52f + ((idx * 37) % 48) / 100f,
                radiusDp = 3f + ((idx * 17) % 5),
                colorIndex = idx % 4,
                speedFactor = 0.82f + ((idx * 19) % 30) / 100f
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (event != null && !noAnim && particles.isNotEmpty() && particleProgress.value < 0.99f) {
            val paletteColors = when (event.kind) {
                WorkoutCelebrationKind.NEW_PR -> listOf(
                    Color(0xFFFBBF24),
                    Color(0xFFF59E0B),
                    tokens.accentColor,
                    Color(0xFFFEF08A)
                )
                WorkoutCelebrationKind.SESSION_COMPLETE -> listOf(
                    tokens.successColor,
                    tokens.accentColor,
                    Color(0xFF38BDF8),
                    Color(0xFFFBBF24)
                )
                WorkoutCelebrationKind.SET_DONE -> listOf(
                    tokens.successColor,
                    tokens.accentColor,
                    tokens.infoColor,
                    tokens.successColor.copy(alpha = 0.8f)
                )
            }
            val p = particleProgress.value
            val alpha = (1f - (p * p)).coerceIn(0f, 1f)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val origin = Offset(size.width * 0.5f, 118.dp.toPx())
                val maxSpread = minOf(size.width * 0.44f, 190.dp.toPx())
                val gravity = 46.dp.toPx() * p * p
                if (event.kind == WorkoutCelebrationKind.SET_DONE) {
                    drawCircle(
                        color = paletteColors.first().copy(alpha = alpha * 0.35f),
                        radius = 28.dp.toPx() + maxSpread * 0.45f * p,
                        center = origin,
                        style = Stroke(width = (3.5.dp.toPx() * (1f - p)).coerceAtLeast(1f))
                    )
                }
                particles.forEach { pt ->
                    val travel = maxSpread * pt.distanceFactor * (p * pt.speedFactor).coerceAtMost(1f)
                    val cx = origin.x + cos(pt.angleRad) * travel
                    val cy = origin.y + sin(pt.angleRad) * travel * 0.68f + gravity
                    drawCircle(
                        color = paletteColors[pt.colorIndex].copy(alpha = alpha),
                        radius = pt.radiusDp.dp.toPx() * (1f - p * 0.35f),
                        center = Offset(cx, cy)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = event != null,
            enter = if (noAnim) {
                EnterTransition.None
            } else {
                slideInVertically(
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 620f)
                ) { -it } + scaleIn(initialScale = 0.92f) + fadeIn(tween(150))
            },
            exit = if (noAnim) {
                ExitTransition.None
            } else {
                slideOutVertically(tween(180)) { -it } + scaleOut(targetScale = 0.95f) + fadeOut(tween(150))
            },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 520.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            if (event != null) {
                val accent = when (event.kind) {
                    WorkoutCelebrationKind.NEW_PR -> Color(0xFFF59E0B)
                    WorkoutCelebrationKind.SESSION_COMPLETE -> tokens.successColor
                    WorkoutCelebrationKind.SET_DONE -> tokens.accentColor
                }
                val icon = when (event.kind) {
                    WorkoutCelebrationKind.NEW_PR -> IronPulseIcon.SPARKLE
                    WorkoutCelebrationKind.SESSION_COMPLETE -> IronPulseIcon.FLAME
                    WorkoutCelebrationKind.SET_DONE -> IronPulseIcon.CHECK_CIRCLE
                }
                val bgColor = when (event.kind) {
                    WorkoutCelebrationKind.NEW_PR ->
                        if (tokens.isLightTheme) Color(0xFFFFFBEB) else Color(0xEE1F1909)
                    WorkoutCelebrationKind.SESSION_COMPLETE ->
                        if (tokens.isLightTheme) Color(0xFFECFDF5) else Color(0xEE0B2217)
                    WorkoutCelebrationKind.SET_DONE ->
                        if (tokens.isLightTheme) Color(0xFFF0F9FF) else Color(0xEE101926)
                }

                Surface(
                    shape = tokens.adaptiveShape(18.dp),
                    color = bgColor,
                    border = BorderStroke(1.25.dp, accent.copy(alpha = 0.65f)),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            if (!noAnim) {
                                scaleX = bannerScale.value
                                scaleY = bannerScale.value
                            }
                        }
                        .testTag("workout_celebration_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(tokens.adaptiveCircleOrBoxShape())
                                .background(accent.copy(alpha = 0.18f))
                                .border(1.dp, accent.copy(alpha = 0.45f), tokens.adaptiveCircleOrBoxShape()),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                icon = icon,
                                contentDescription = null,
                                tint = accent,
                                size = 20.dp
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = event.title,
                                fontFamily = tokens.fontPack.displayFont,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = tokens.palette.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("workout_celebration_title")
                            )
                            Text(
                                text = event.subtitle,
                                fontSize = 12.sp,
                                color = tokens.mutedTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("workout_celebration_subtitle")
                            )
                        }
                        if (event.badgeText.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(tokens.adaptiveShape(999.dp))
                                    .background(accent.copy(alpha = 0.20f))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = event.badgeText,
                                    fontFamily = tokens.fontPack.monoFont,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (tokens.isLightTheme) tokens.palette.onSurface else accent,
                                    modifier = Modifier.testTag("workout_celebration_badge")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Consistent, atmospheric empty-state card used across Today, Workout, Exercises, and History tabs.
 */
@Composable
fun PolishedEmptyStateCard(
    icon: IronPulseIcon,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    accentTint: Color = LocalIronPulseTokens.current.accentTextColor,
    subtleSurface: Boolean = false,
    actionLabel: String? = null,
    actionIcon: IronPulseIcon? = null,
    actionTestTag: String? = null,
    onAction: (() -> Unit)? = null
) {
    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens, subtle = subtleSurface)
            .padding(horizontal = 22.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val iconBadgeShape = tokens.adaptiveShape(8.dp)
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(iconBadgeShape)
                .background(tokens.wellBg)
                .border(1.dp, tokens.dividerColor, iconBadgeShape),
            contentAlignment = Alignment.Center
        ) {
            ThemedIcon(
                icon = icon,
                contentDescription = null,
                tint = accentTint,
                size = 24.dp
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = title,
            fontFamily = tokens.fontPack.displayFont,
            fontSize = 17.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = tokens.palette.onSurface,
            textAlign = TextAlign.Center
        )

        Text(
            text = description,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = tokens.mutedTextColor,
            textAlign = TextAlign.Center
        )

        if (!actionLabel.isNullOrBlank() && onAction != null) {
            Spacer(modifier = Modifier.height(4.dp))
            if (tokens.uiTheme == UiTheme.GALAXY) {
                IronPulseTonalSurface(
                    onClick = onAction,
                    shape = tokens.buttonShape,
                    baseColor = Color(0xFF020614),
                    isAccent = true,
                    contentColor = Color(0xFFF5F7FF),
                    border = BorderStroke(1.1.dp, Color(0xC222D3EE)),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .let { base ->
                            if (actionTestTag != null) base.testTag(actionTestTag) else base
                        }
                ) {
                    GalaxySpaceButtonAtmosphere(
                        active = !noAnim,
                        calmCompleted = false,
                        suppressGlow = tokens.performance.noAmbientGlow,
                        modifier = Modifier.matchParentSize()
                    )
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (actionIcon != null) {
                            ThemedIcon(
                                icon = actionIcon,
                                contentDescription = null,
                                tint = Color(0xFF22D3EE),
                                size = 18.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = actionLabel,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            color = Color(0xFFF5F7FF)
                        )
                    }
                }
            } else {
                IronPulseButton(
                    onClick = onAction,
                    shape = tokens.buttonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.accentColor,
                        contentColor = tokens.onAccentColor
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .tactilePress(pressedScale = 0.965f, disabledByPerf = noAnim)
                        .let { base ->
                            if (actionTestTag != null) base.testTag(actionTestTag) else base
                        }
                ) {
                    if (actionIcon != null) {
                        ThemedIcon(
                            icon = actionIcon,
                            contentDescription = null,
                            tint = tokens.onAccentColor,
                            size = 18.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = actionLabel,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    )
                }
            }
        }
    }
}
