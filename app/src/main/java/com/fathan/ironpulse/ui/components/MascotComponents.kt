package com.fathan.ironpulse.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.sin
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fathan.ironpulse.model.DayTimePhase
import com.fathan.ironpulse.model.MascotExpression
import com.fathan.ironpulse.model.MascotMood
import com.fathan.ironpulse.model.MascotPersonality
import com.fathan.ironpulse.model.TimePhasePose
import com.fathan.ironpulse.model.UiTheme
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.LocalTabActive
import com.fathan.ironpulse.ui.theme.LocalTabSettled
import com.fathan.ironpulse.ui.theme.MaterialYouColorEngine
import com.fathan.ironpulse.ui.theme.MaterialYouPalette
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.viewmodel.MascotEyeState
import com.fathan.ironpulse.ui.viewmodel.MascotReaction
import com.fathan.ironpulse.ui.viewmodel.MascotUiState
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class OrbBoundsHolder {
    var rect: Rect? = null
}

private class DockOriginHolder {
    var origin: Offset = Offset.Zero
}

private enum class MascotLiveMotionState {
    STATIC,
    IDLE,
    TALKING
}

internal fun isClosedEyeExpression(mascot: MascotUiState, isPetting: Boolean): Boolean {
    if (isPetting) return true
    if (mascot.activeLine.expression == MascotExpression.SULKING) return true
    val urgent = mascot.urgentMood
    if (urgent != null) {
        return urgent == MascotMood.REST ||
            urgent == MascotMood.CLAP ||
            urgent == MascotMood.CELEBRATE ||
            urgent == MascotMood.MILESTONE
    }
    val pose = mascot.activeTimePose
    return pose == TimePhasePose.SLEEP ||
        pose == TimePhasePose.ZEN ||
        pose == TimePhasePose.COZY ||
        pose == TimePhasePose.DREAM ||
        pose == TimePhasePose.TEA ||
        pose == TimePhasePose.SUNRISE ||
        pose == TimePhasePose.MUSIC ||
        pose == TimePhasePose.SWEAT ||
        pose == TimePhasePose.RECHARGE ||
        pose == TimePhasePose.YAWN
}

@Immutable
data class MascotOrbPalette(
    val coreStart: Color,
    val coreMid: Color,
    val coreEnd: Color,
    val lowerBounce: Color,
    val haloPrimary: Color,
    val haloSecondary: Color,
    val borderColor: Color,
    val expressionAccent: Color,
    val cardAccent: Color
)

/**
 * Resolves a harmonious 3-OS-Theme × 3-Day-Phase color palette for Pulse Mascot,
 * keeping each theme's unmistakable OS character while adapting smoothly across Morning, Afternoon, and Night.
 */
fun resolveMascotOrbPalette(
    theme: UiTheme,
    phase: DayTimePhase,
    accentColor: Color,
    palette: MaterialYouPalette,
    isLightTheme: Boolean
): MascotOrbPalette = when (theme) {
    UiTheme.FRUTIGER_AERO -> when (phase) {
        DayTimePhase.MORNING -> MascotOrbPalette(
            coreStart = Color(0xFF0EA5E9),
            coreMid = Color(0xFF0269A4),
            coreEnd = Color(0xFF003B66),
            lowerBounce = Color(0x88FDE047),
            haloPrimary = Color(0x5CFDE68A),
            haloSecondary = Color(0x4038BDF8),
            borderColor = Color.White.copy(alpha = 0.94f),
            expressionAccent = Color(0xFFFDE68A),
            cardAccent = if (isLightTheme) Color(0xFFB45309) else Color(0xFFFBBF24)
        )
        DayTimePhase.AFTERNOON -> MascotOrbPalette(
            coreStart = Color(0xFF0B6BB8),
            coreMid = Color(0xFF004C8C),
            coreEnd = Color(0xFF00244A),
            lowerBounce = Color(0x8834D399),
            haloPrimary = Color(0x557CE8FF),
            haloSecondary = Color(0x364ADE80),
            borderColor = Color.White.copy(alpha = 0.92f),
            expressionAccent = Color(0xFF7DD3FC),
            cardAccent = if (isLightTheme) Color(0xFF006EB8) else Color(0xFF38BDF8)
        )
        DayTimePhase.NIGHT -> MascotOrbPalette(
            coreStart = Color(0xFF1D4E89),
            coreMid = Color(0xFF143566),
            coreEnd = Color(0xFF0D2044),
            lowerBounce = Color(0x882DD4BF),
            haloPrimary = Color(0x505BC6FA),
            haloSecondary = Color(0x382DD4BF),
            borderColor = Color(0xE8BAE6FD),
            expressionAccent = Color(0xFFA5F3FC),
            cardAccent = Color(0xFF7DD3FC)
        )
    }

    UiTheme.MATERIAL_YOU -> when (phase) {
        DayTimePhase.MORNING -> MascotOrbPalette(
            coreStart = Color(0xFF34271B),
            coreMid = Color(0xFF1E191B),
            coreEnd = Color(0xFF13131A),
            lowerBounce = Color(0x50FBBF24),
            haloPrimary = Color(0xFFFBBF24),
            haloSecondary = Color(0xFFF59E0B),
            borderColor = Color(0xFFFBBF24),
            expressionAccent = Color(0xFFFCD34D),
            cardAccent = Color(0xFFFBBF24)
        )
        DayTimePhase.AFTERNOON -> MascotOrbPalette(
            coreStart = palette.surfaceContainerHighest,
            coreMid = palette.surfaceContainer,
            coreEnd = Color(0xF5141824),
            lowerBounce = accentColor.copy(alpha = 0.30f),
            haloPrimary = Color(0xFF7DD3FC),
            haloSecondary = accentColor,
            borderColor = Color(0xFF7DD3FC),
            expressionAccent = Color(0xFF7DD3FC),
            cardAccent = Color(0xFF7DD3FC)
        )
        DayTimePhase.NIGHT -> MascotOrbPalette(
            coreStart = Color(0xFF231E3C),
            coreMid = Color(0xFF17162A),
            coreEnd = Color(0xFF0E101B),
            lowerBounce = Color(0x4D818CF8),
            haloPrimary = Color(0xFFA5B4FC),
            haloSecondary = Color(0xFF818CF8),
            borderColor = Color(0xFFA5B4FC),
            expressionAccent = Color(0xFFC7D2FE),
            cardAccent = Color(0xFFA5B4FC)
        )
    }

    UiTheme.STUDIO_SLATE -> when (phase) {
        DayTimePhase.MORNING -> MascotOrbPalette(
            coreStart = Color(0xFF3B475C),
            coreMid = Color(0xFF253247),
            coreEnd = Color(0xFF131D2E),
            lowerBounce = accentColor.copy(alpha = 0.24f),
            haloPrimary = accentColor,
            haloSecondary = Color(0xFF93C5FD),
            borderColor = Color(0xFFD5DEE9),
            expressionAccent = Color(0xFFBFDBFE),
            cardAccent = accentColor
        )
        DayTimePhase.AFTERNOON -> MascotOrbPalette(
            coreStart = Color(0xFF334155),
            coreMid = Color(0xFF1E293B),
            coreEnd = Color(0xFF0F172A),
            lowerBounce = accentColor.copy(alpha = 0.28f),
            haloPrimary = accentColor,
            haloSecondary = Color(0xFF818CF8),
            borderColor = Color(0xFFCBD5E1),
            expressionAccent = Color(0xFF93C5FD),
            cardAccent = accentColor
        )
        DayTimePhase.NIGHT -> MascotOrbPalette(
            coreStart = Color(0xFF282B34),
            coreMid = Color(0xFF1B1D23),
            coreEnd = Color(0xFF111216),
            lowerBounce = accentColor.copy(alpha = 0.26f),
            haloPrimary = accentColor,
            haloSecondary = Color(0xFF818CF8),
            borderColor = Color(0xFF3A3F4B),
            expressionAccent = Color(0xFFA5B4FC),
            cardAccent = accentColor
        )
    }

    UiTheme.AMOLED_STEALTH -> when (phase) {
        DayTimePhase.MORNING -> MascotOrbPalette(
            coreStart = Color(0xFF141820),
            coreMid = Color(0xFF070A0F),
            coreEnd = Color(0xFF000000),
            lowerBounce = Color(0x4AFBBF24),
            haloPrimary = Color(0xFFFBBF24),
            haloSecondary = accentColor,
            borderColor = Color(0xFFFBBF24),
            expressionAccent = Color(0xFFFCD34D),
            cardAccent = Color(0xFFFBBF24)
        )
        DayTimePhase.AFTERNOON -> MascotOrbPalette(
            coreStart = Color(0xFF0E1824),
            coreMid = Color(0xFF050A10),
            coreEnd = Color(0xFF000000),
            lowerBounce = accentColor.copy(alpha = 0.34f),
            haloPrimary = accentColor,
            haloSecondary = accentColor,
            borderColor = accentColor,
            expressionAccent = accentColor,
            cardAccent = accentColor
        )
        DayTimePhase.NIGHT -> MascotOrbPalette(
            coreStart = Color(0xFF121628),
            coreMid = Color(0xFF060912),
            coreEnd = Color(0xFF000000),
            lowerBounce = Color(0x42818CF8),
            haloPrimary = Color(0xFF818CF8),
            haloSecondary = Color(0xFF38BDF8),
            borderColor = Color(0xFF818CF8),
            expressionAccent = Color(0xFFA5B4FC),
            cardAccent = Color(0xFFA5B4FC)
        )
    }

    UiTheme.GTA_VI -> when (phase) {
        DayTimePhase.MORNING -> MascotOrbPalette(
            coreStart = Color(0xFF422F52),
            coreMid = Color(0xFF28223C),
            coreEnd = Color(0xFF141526),
            lowerBounce = Color(0x60E8B590),
            haloPrimary = Color(0xFFE8B590),
            haloSecondary = Color(0xFFE58FA9),
            borderColor = Color(0xFFE8B590),
            expressionAccent = Color(0xFFF3CFAF),
            cardAccent = Color(0xFFE8B590)
        )
        DayTimePhase.AFTERNOON -> MascotOrbPalette(
            coreStart = Color(0xFF2D304D),
            coreMid = Color(0xFF1D2036),
            coreEnd = Color(0xFF101220),
            lowerBounce = Color(0x5886CBD6),
            haloPrimary = Color(0xFF86CBD6),
            haloSecondary = Color(0xFFE58FA9),
            borderColor = Color(0xFF86CBD6),
            expressionAccent = Color(0xFFAADDE5),
            cardAccent = Color(0xFF86CBD6)
        )
        DayTimePhase.NIGHT -> MascotOrbPalette(
            coreStart = Color(0xFF392B4A),
            coreMid = Color(0xFF211E35),
            coreEnd = Color(0xFF101220),
            lowerBounce = Color(0x5586CBD6),
            haloPrimary = Color(0xFFE58FA9),
            haloSecondary = Color(0xFF86CBD6),
            borderColor = Color(0xFFE58FA9),
            expressionAccent = Color(0xFF86CBD6),
            cardAccent = Color(0xFFF1ABC0)
        )
    }

    UiTheme.CHRISTMAS_PINE -> when (phase) {
        DayTimePhase.MORNING -> MascotOrbPalette(
            coreStart = Color(0xFF1A4B35),
            coreMid = Color(0xFF0E2C1E),
            coreEnd = Color(0xFF05140D),
            lowerBounce = Color(0x66F4C452),
            haloPrimary = Color(0xFFF4C452),
            haloSecondary = Color(0xFFE05A66),
            borderColor = Color(0xFFF4C452),
            expressionAccent = Color(0xFFFDE68A),
            cardAccent = Color(0xFFF4C452)
        )
        DayTimePhase.AFTERNOON -> MascotOrbPalette(
            coreStart = Color(0xFF1D543C),
            coreMid = Color(0xFF0E3022),
            coreEnd = Color(0xFF06160F),
            lowerBounce = Color(0x5CD7F3EC),
            haloPrimary = Color(0xFFF4C452),
            haloSecondary = Color(0xFF4ADE80),
            borderColor = Color(0xFFFAD77B),
            expressionAccent = Color(0xFFF4C452),
            cardAccent = Color(0xFFF4C452)
        )
        DayTimePhase.NIGHT -> MascotOrbPalette(
            coreStart = Color(0xFF153D2C),
            coreMid = Color(0xFF0B241A),
            coreEnd = Color(0xFF04100B),
            lowerBounce = Color(0x5AE05A66),
            haloPrimary = Color(0xFFFAD77B),
            haloSecondary = Color(0xFFD7F3EC),
            borderColor = Color(0xFFD7F3EC),
            expressionAccent = Color(0xFFFAD77B),
            cardAccent = Color(0xFFF4C452)
        )
    }

    UiTheme.MATCHDAY_PITCH -> when (phase) {
        DayTimePhase.MORNING -> MascotOrbPalette(
            coreStart = Color(0xFF153F35),
            coreMid = Color(0xFF0B232B),
            coreEnd = Color(0xFF050E15),
            lowerBounce = Color(0x5E22FF7A),
            haloPrimary = Color(0xFF22FF7A),
            haloSecondary = Color(0xFF00E5FF),
            borderColor = Color(0xFF22FF7A),
            expressionAccent = Color(0xFF7CFFB2),
            cardAccent = Color(0xFF22FF7A)
        )
        DayTimePhase.AFTERNOON -> MascotOrbPalette(
            coreStart = Color(0xFF113542),
            coreMid = Color(0xFF091E29),
            coreEnd = Color(0xFF040D14),
            lowerBounce = Color(0x6400E5FF),
            haloPrimary = Color(0xFF22FF7A),
            haloSecondary = Color(0xFF00E5FF),
            borderColor = Color(0xFF00E5FF),
            expressionAccent = Color(0xFF22FF7A),
            cardAccent = Color(0xFF22FF7A)
        )
        DayTimePhase.NIGHT -> MascotOrbPalette(
            coreStart = Color(0xFF142B3E),
            coreMid = Color(0xFF091826),
            coreEnd = Color(0xFF040A11),
            lowerBounce = Color(0x5822FF7A),
            haloPrimary = Color(0xFF00E5FF),
            haloSecondary = Color(0xFF22FF7A),
            borderColor = Color(0xFF22FF7A),
            expressionAccent = Color(0xFF00E5FF),
            cardAccent = Color(0xFF00E5FF)
        )
    }
}

@Composable
fun MascotOrbFace(
    mascot: MascotUiState,
    eyeStateFlow: StateFlow<MascotEyeState>? = null,
    size: Dp = 64.dp,
    animActive: Boolean = true,
    isTalking: Boolean = false,
    showGroundShadow: Boolean = true,
    switchPulseKey: Any? = null,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val tabActive = LocalTabActive.current
    val tabSettled = LocalTabSettled.current
    val staticMode = tokens.performance.staticMascot || tokens.performance.noAnimations
    val noGlow = tokens.performance.noAmbientGlow
    val runAnim = !staticMode && animActive && tabActive && tabSettled
    val eyeState = if (eyeStateFlow != null && runAnim) {
        eyeStateFlow.collectAsStateWithLifecycle().value
    } else {
        remember { MascotEyeState() }
    }
    val orbPalette = remember(tokens.uiTheme, tokens.timePhase, tokens.accentColor, tokens.palette, tokens.isLightTheme) {
        resolveMascotOrbPalette(
            theme = tokens.uiTheme,
            phase = tokens.timePhase,
            accentColor = tokens.accentColor,
            palette = tokens.palette,
            isLightTheme = tokens.isLightTheme
        )
    }
    val phaseColor = orbPalette.expressionAccent
    val ringBorderColor = remember(orbPalette.haloPrimary, staticMode) {
        orbPalette.haloPrimary.copy(alpha = if (staticMode) 0.45f else 0.58f)
    }

    val urgent = mascot.urgentMood
    val pose = mascot.activeTimePose
    val isCelebration = urgent == MascotMood.CLAP || urgent == MascotMood.CELEBRATE || urgent == MascotMood.MILESTONE
    val isCalmEyes = urgent == MascotMood.REST
    val isFocusedEyes = urgent == MascotMood.TIMER_ACTIVE

    val isSleepPose = urgent == null && pose == TimePhasePose.SLEEP
    val isYawnPose = urgent == null && pose == TimePhasePose.YAWN
    val isTeaPose = urgent == null && pose == TimePhasePose.TEA
    val isCoffeePose = urgent == null && pose == TimePhasePose.COFFEE
    val isStretchPose = urgent == null && pose == TimePhasePose.STRETCH
    val isPerkPose = urgent == null && pose == TimePhasePose.PERK
    val isWinkPose = urgent == null && pose == TimePhasePose.WINK
    val isSunrisePose = urgent == null && pose == TimePhasePose.SUNRISE
    val isProteinPose = urgent == null && pose == TimePhasePose.PROTEIN
    val isSalutePose = urgent == null && pose == TimePhasePose.SALUTE
    val isSparklePose = urgent == null && pose == TimePhasePose.SPARKLE

    val isHydratePose = urgent == null && pose == TimePhasePose.HYDRATE
    val isShadesPose = urgent == null && pose == TimePhasePose.SHADES
    val isFlexPose = urgent == null && pose == TimePhasePose.FLEX
    val isMusicPose = urgent == null && pose == TimePhasePose.MUSIC
    val isCuriousPose = urgent == null && pose == TimePhasePose.CURIOUS
    val isBeastPose = urgent == null && pose == TimePhasePose.BEAST
    val isSweatPose = urgent == null && pose == TimePhasePose.SWEAT
    val isSmirkPose = urgent == null && pose == TimePhasePose.SMIRK
    val isWhistlePose = urgent == null && pose == TimePhasePose.WHISTLE

    val isNightChillPose = urgent == null && pose == TimePhasePose.NIGHT_CHILL
    val isStargazePose = urgent == null && pose == TimePhasePose.STARGAZE
    val isZenPose = urgent == null && pose == TimePhasePose.ZEN
    val isCozyPose = urgent == null && pose == TimePhasePose.COZY
    val isDreamPose = urgent == null && pose == TimePhasePose.DREAM
    val isMoonlitPose = urgent == null && pose == TimePhasePose.MOONLIT
    val isRechargePose = urgent == null && pose == TimePhasePose.RECHARGE

    val isClosedCalmPose = isSleepPose || isZenPose || isCozyPose || isDreamPose
    val isClosedEyeExpression = isClosedEyeExpression(mascot, eyeState.isPetting)
    val isCoach = mascot.personality == MascotPersonality.COACH
    val density = LocalDensity.current

    val staticOne = remember { mutableFloatStateOf(1f) }
    val staticZero = remember { mutableFloatStateOf(0f) }

    val breathPhaseState: State<Float>
    val idleSwayPhaseState: State<Float>
    if (runAnim) {
        val infinite = rememberInfiniteTransition(label = "orbInfinite")
        val breathDurationMs = when {
            isClosedCalmPose || isCalmEyes -> 4200
            isCoach -> 3100
            else -> 3500
        }
        val swayDurationMs = if (isMusicPose || isWhistlePose || isProteinPose) 4200 else 6400
        breathPhaseState = infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(breathDurationMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "breathPhase"
        )
        idleSwayPhaseState = infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(swayDurationMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "idleSwayPhase"
        )
    } else {
        breathPhaseState = staticZero
        idleSwayPhaseState = staticZero
    }

    val tapScaleState = if (runAnim) {
        animateFloatAsState(
            targetValue = if (eyeState.tapBounce) 1.12f else 1f,
            animationSpec = IronPulseMotion.OrbSnapSpring,
            label = "tapScale"
        )
    } else {
        staticOne
    }

    val expr = mascot.activeLine.expression
    val isGuardedExpr = expr == MascotExpression.GUARDED
    val isAnnoyedExpr = expr == MascotExpression.ANNOYED
    val isGrumpyExpr = expr == MascotExpression.GRUMPY
    val isSulkingExpr = expr == MascotExpression.SULKING
    val isImpressedExpr = expr == MascotExpression.IMPRESSED && !isSleepPose

    // Natural bouncy squash-and-stretch impulse + radial ripple ring on tap / combo / pet
    val squashX = remember { Animatable(1f) }
    val squashY = remember { Animatable(1f) }
    val reactionRingProgress = remember { Animatable(0f) }
    val exprKickScale = remember { Animatable(1f) }
    var lastExprSeen by remember { mutableStateOf(expr) }
    LaunchedEffect(expr, runAnim) {
        if (!runAnim) {
            lastExprSeen = expr
            exprKickScale.snapTo(1f)
            return@LaunchedEffect
        }
        if (expr != lastExprSeen) {
            lastExprSeen = expr
            exprKickScale.snapTo(1.07f)
            exprKickScale.animateTo(1f, spring(dampingRatio = 0.54f, stiffness = 460f))
        }
    }
    LaunchedEffect(eyeState.reactionTick, runAnim, noGlow) {
        if (!runAnim || eyeState.reactionTick == 0) {
            squashX.snapTo(1f)
            squashY.snapTo(1f)
            reactionRingProgress.snapTo(0f)
            return@LaunchedEffect
        }
        val intense = eyeState.reactionKind == MascotReaction.COMBO_EXCITED ||
            eyeState.reactionKind == MascotReaction.PR_IMPRESSED
        val wide = if (intense) 1.18f else 1.13f
        val flat = if (intense) 0.84f else 0.89f
        launch {
            squashX.snapTo(wide)
            squashX.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 440f))
        }
        launch {
            squashY.snapTo(flat)
            squashY.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 440f))
        }
        if (!noGlow) {
            launch {
                reactionRingProgress.snapTo(0f)
                reactionRingProgress.animateTo(1f, tween(durationMillis = 380, easing = FastOutSlowInEasing))
                reactionRingProgress.snapTo(0f)
            }
        } else {
            reactionRingProgress.snapTo(0f)
        }
    }

    // Rhythmic mouth-opening, subtle head-nod, & updateTransition state between Idle breathing and Talk state
    val talkAnimActive = isTalking && runAnim && !isSleepPose
    val liveMotionState = when {
        !runAnim -> MascotLiveMotionState.STATIC
        talkAnimActive -> MascotLiveMotionState.TALKING
        else -> MascotLiveMotionState.IDLE
    }
    val motionTransition = updateTransition(
        targetState = liveMotionState,
        label = "mascotLiveMotion"
    )
    val idleBreathWeight by motionTransition.animateFloat(
        transitionSpec = { tween(durationMillis = 260, easing = FastOutSlowInEasing) },
        label = "idleBreathWeight"
    ) { state ->
        when (state) {
            MascotLiveMotionState.STATIC -> 0f
            MascotLiveMotionState.IDLE -> 1f
            MascotLiveMotionState.TALKING -> 0.55f
        }
    }
    val talkStateWeight by motionTransition.animateFloat(
        transitionSpec = {
            if (targetState == MascotLiveMotionState.TALKING) {
                spring(dampingRatio = 0.60f, stiffness = 460f)
            } else {
                tween(durationMillis = 220, easing = FastOutSlowInEasing)
            }
        },
        label = "talkStateWeight"
    ) { state ->
        if (state == MascotLiveMotionState.TALKING) 1f else 0f
    }
    val talkOrbLiftScale by motionTransition.animateFloat(
        transitionSpec = {
            if (targetState == MascotLiveMotionState.TALKING) {
                spring(dampingRatio = 0.58f, stiffness = 480f)
            } else {
                tween(durationMillis = 240, easing = FastOutSlowInEasing)
            }
        },
        label = "talkOrbLiftScale"
    ) { state ->
        if (state == MascotLiveMotionState.TALKING) 1.036f else 1f
    }

    val talkApertureAnim = remember { Animatable(0f) }
    val talkHeadNodAnim = remember { Animatable(0f) }
    LaunchedEffect(talkAnimActive, mascot.speechEventId) {
        if (!talkAnimActive) {
            talkApertureAnim.animateTo(0f, tween(80))
            talkHeadNodAnim.animateTo(0f, tween(80))
            return@LaunchedEffect
        }
        var step = 0
        val pattern = floatArrayOf(0.75f, 0.28f, 0.92f, 0.18f, 0.65f, 0.35f)
        while (true) {
            val target = pattern[step % pattern.size]
            val dur = if (isCoach) 150 else 135
            coroutineScope {
                launch {
                    talkApertureAnim.animateTo(target, tween(dur, easing = FastOutSlowInEasing))
                }
                launch {
                    val nodTarget = if (step % 2 == 0) 0.6f else -0.35f
                    talkHeadNodAnim.animateTo(nodTarget, tween(dur, easing = FastOutSlowInEasing))
                }
            }
            step += 1
        }
    }

    val headTiltState = if (runAnim) {
        animateFloatAsState(
            targetValue = if (isClosedEyeExpression) 0f else eyeState.headTiltDeg,
            animationSpec = IronPulseMotion.MascotHeadTiltSpring,
            label = "headTilt"
        )
    } else {
        staticZero
    }

    val smoothBlinkState = if (runAnim) {
        animateFloatAsState(
            targetValue = if (isClosedEyeExpression) 0f else eyeState.blinkProgress.coerceIn(0f, 1f),
            animationSpec = IronPulseMotion.MascotBlinkSpring,
            label = "smoothBlink"
        )
    } else {
        staticZero
    }

    val glanceXState = if (runAnim) {
        animateFloatAsState(
            targetValue = if (isClosedEyeExpression || isSparklePose) 0f else eyeState.glanceX,
            animationSpec = IronPulseMotion.MascotGazeSpring,
            label = "glanceX"
        )
    } else {
        staticZero
    }
    val glanceYState = if (runAnim) {
        animateFloatAsState(
            targetValue = if (isClosedEyeExpression || isSparklePose) 0f else eyeState.glanceY,
            animationSpec = IronPulseMotion.MascotGazeSpring,
            label = "glanceY"
        )
    } else {
        staticZero
    }

    // Personality switch 360° spin + accent aura burst
    val switchSpinDeg = remember { Animatable(0f) }
    val switchPopScale = remember { Animatable(1f) }
    val switchAuraProgress = remember { Animatable(0f) }
    var lastPersonalitySeen by remember { mutableStateOf(mascot.personality) }
    var lastSwitchKeySeen by remember { mutableStateOf(switchPulseKey) }

    LaunchedEffect(mascot.personality, switchPulseKey, animActive, tabActive, staticMode) {
        val personalityChanged = mascot.personality != lastPersonalitySeen
        val keyTriggered = switchPulseKey != null && switchPulseKey != 0 && switchPulseKey != lastSwitchKeySeen
        if (personalityChanged || keyTriggered) {
            if (staticMode || (!animActive && !keyTriggered)) {
                lastPersonalitySeen = mascot.personality
                lastSwitchKeySeen = switchPulseKey
                switchSpinDeg.snapTo(0f)
                switchPopScale.snapTo(1f)
                switchAuraProgress.snapTo(0f)
            } else if (tabActive || keyTriggered) {
                lastPersonalitySeen = mascot.personality
                lastSwitchKeySeen = switchPulseKey
                launch {
                    switchSpinDeg.snapTo(0f)
                    switchSpinDeg.animateTo(360f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
                    switchSpinDeg.snapTo(0f)
                }
                launch {
                    switchPopScale.snapTo(1f)
                    switchPopScale.animateTo(0.88f, tween(50, easing = FastOutSlowInEasing))
                    switchPopScale.animateTo(1.14f, tween(115, easing = FastOutSlowInEasing))
                    switchPopScale.animateTo(1f, spring(dampingRatio = 0.56f, stiffness = 520f))
                }
                launch {
                    switchAuraProgress.snapTo(0f)
                    switchAuraProgress.animateTo(1f, tween(durationMillis = 360, easing = FastOutSlowInEasing))
                    switchAuraProgress.snapTo(0f)
                }
            }
        }
    }

    val pathA = remember { Path() }
    val pathB = remember { Path() }

    val theme = tokens.uiTheme
    val accent = tokens.accentColor

    Box(
        modifier = modifier
            .size(size)
            .testTag("mascot_orb_${theme.wireValue}")
            .graphicsLayer { },
        contentAlignment = Alignment.Center
    ) {
        if (showGroundShadow) {
            // 2.5D breathing elliptical ground shadow anchored subtly beneath the docked sphere
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val phase = breathPhaseState.value
                        val liftWave = if (runAnim) sin(phase - 0.28f) * idleBreathWeight else 0f
                        val shadowScale = (1f - liftWave * 0.08f).coerceIn(0.88f, 1.08f)
                        scaleX = shadowScale
                        scaleY = shadowScale
                        alpha = (1f - liftWave * 0.14f).coerceIn(0.75f, 1.0f)
                    }
            ) {
                val shadowW = this.size.width * 0.66f
                val shadowH = this.size.height * 0.14f
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = if (tokens.isLightTheme) 0.22f else 0.48f),
                            Color.Transparent
                        ),
                        center = Offset(this.size.width * 0.5f, this.size.height * 0.94f),
                        radius = shadowW * 0.58f
                    ),
                    topLeft = Offset((this.size.width - shadowW) * 0.5f, this.size.height * 0.87f),
                    size = Size(shadowW, shadowH)
                )
            }
        }

        // OS-distinct outer breathing halo / bezel ring (follows breath wave with organic phase lag)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val s = if (!runAnim) {
                        1f
                    } else {
                        val ringWave = sin(breathPhaseState.value - 0.55f) * 0.5f + 0.5f
                        val ringPeak = if (isCelebration || eyeState.tapBounce) 1.24f else if (isCoach) 1.11f else 1.15f
                        val idleRingScale = lerp(0.96f, ringPeak, ringWave)
                        val talkHaloPulse = 1f + talkStateWeight * (0.04f + talkApertureAnim.value * 0.08f)
                        lerp(1f, idleRingScale, idleBreathWeight.coerceAtLeast(0.65f)) * talkHaloPulse
                    }
                    scaleX = s
                    scaleY = s
                }
        ) {
            val cx = this.size.width * 0.5f
            val cy = this.size.height * 0.5f
            val maxSafeR = this.size.minDimension * 0.49f
            val r = this.size.minDimension * 0.46f
            val haloR = minOf(r * 1.06f, maxSafeR)
            val sw = 2.dp.toPx()
            when (theme) {
                UiTheme.FRUTIGER_AERO -> {
                    // Luminous Y2K crystal water bubble aura harmonized with Morning / Afternoon / Twilight Night
                    if (!noGlow) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(orbPalette.haloPrimary, orbPalette.haloSecondary, Color.Transparent),
                                center = Offset(cx, cy),
                                radius = haloR
                            ),
                            radius = haloR,
                            center = Offset(cx, cy)
                        )
                    }
                    drawCircle(
                        color = orbPalette.borderColor.copy(alpha = 0.88f),
                        radius = r * 0.96f,
                        center = Offset(cx, cy),
                        style = Stroke(sw * 0.9f)
                    )
                }
                UiTheme.AMOLED_STEALTH -> {
                    // Tactical HUD segmented holographic scan arcs + ambient halo harmonized for dawn / day / night-vision
                    if (!noGlow) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    orbPalette.haloPrimary.copy(alpha = 0.24f),
                                    orbPalette.haloSecondary.copy(alpha = 0.08f),
                                    Color.Transparent
                                ),
                                center = Offset(cx, cy),
                                radius = haloR
                            ),
                            radius = haloR,
                            center = Offset(cx, cy)
                        )
                    }
                    val hudColor = orbPalette.haloPrimary.copy(alpha = 0.90f)
                    for (start in listOf(-32f, 58f, 148f, 238f)) {
                        drawArc(
                            color = hudColor,
                            startAngle = start,
                            sweepAngle = 54f,
                            useCenter = false,
                            topLeft = Offset(cx - r * 0.97f, cy - r * 0.97f),
                            size = Size(r * 1.94f, r * 1.94f),
                            style = Stroke(sw * 0.85f, cap = StrokeCap.Square)
                        )
                    }
                }
                UiTheme.MATERIAL_YOU -> {
                    // Expressive M3 tonal breathing aura glow + crisp ring
                    if (!noGlow) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    orbPalette.haloPrimary.copy(alpha = if (tokens.isLightTheme) 0.20f else 0.28f),
                                    orbPalette.haloSecondary.copy(alpha = 0.08f),
                                    Color.Transparent
                                ),
                                center = Offset(cx, cy),
                                radius = haloR
                            ),
                            radius = haloR,
                            center = Offset(cx, cy)
                        )
                    }
                    drawCircle(
                        color = ringBorderColor,
                        radius = r * 0.96f,
                        center = Offset(cx, cy),
                        style = Stroke(sw)
                    )
                }
                UiTheme.GTA_VI -> {
                    if (!noGlow) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0x3EE58FA9),
                                    Color(0x2486CBD6),
                                    Color.Transparent
                                ),
                                center = Offset(cx, cy),
                                radius = haloR
                            ),
                            radius = haloR,
                            center = Offset(cx, cy)
                        )
                    }
                    drawArc(
                        color = Color(0xFFE58FA9).copy(alpha = 0.80f),
                        startAngle = -20f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(cx - r * 0.97f, cy - r * 0.97f),
                        size = Size(r * 1.94f, r * 1.94f),
                        style = Stroke(sw * 0.95f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFF86CBD6).copy(alpha = 0.80f),
                        startAngle = 160f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(cx - r * 0.97f, cy - r * 0.97f),
                        size = Size(r * 1.94f, r * 1.94f),
                        style = Stroke(sw * 0.95f, cap = StrokeCap.Round)
                    )
                }
                UiTheme.CHRISTMAS_PINE -> {
                    if (!noGlow) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0x46F4C452),
                                    Color(0x22E05A66),
                                    Color.Transparent
                                ),
                                center = Offset(cx, cy),
                                radius = haloR
                            ),
                            radius = haloR,
                            center = Offset(cx, cy)
                        )
                    }
                    drawCircle(
                        color = orbPalette.borderColor.copy(alpha = 0.84f),
                        radius = r * 0.96f,
                        center = Offset(cx, cy),
                        style = Stroke(sw * 0.92f)
                    )
                    // Subtle golden ornament glints at corners
                    drawCircle(Color(0xFFF4C452).copy(alpha = 0.88f), sw * 0.85f, Offset(cx - r * 0.72f, cy - r * 0.72f))
                    drawCircle(Color(0xFFD7F3EC).copy(alpha = 0.82f), sw * 0.75f, Offset(cx + r * 0.74f, cy + r * 0.70f))
                }
                UiTheme.MATCHDAY_PITCH -> {
                    if (!noGlow) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0x4022FF7A),
                                    Color(0x2400E5FF),
                                    Color.Transparent
                                ),
                                center = Offset(cx, cy),
                                radius = haloR
                            ),
                            radius = haloR,
                            center = Offset(cx, cy)
                        )
                    }
                    drawArc(
                        color = Color(0xFF22FF7A).copy(alpha = 0.88f),
                        startAngle = -24f,
                        sweepAngle = 144f,
                        useCenter = false,
                        topLeft = Offset(cx - r * 0.97f, cy - r * 0.97f),
                        size = Size(r * 1.94f, r * 1.94f),
                        style = Stroke(sw * 0.95f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFF00E5FF).copy(alpha = 0.86f),
                        startAngle = 156f,
                        sweepAngle = 144f,
                        useCenter = false,
                        topLeft = Offset(cx - r * 0.97f, cy - r * 0.97f),
                        size = Size(r * 1.94f, r * 1.94f),
                        style = Stroke(sw * 0.95f, cap = StrokeCap.Round)
                    )
                }
                UiTheme.STUDIO_SLATE -> {
                    // Calm minimalist thin ring with whisper-soft accent tint (no heavy neon halo)
                    if (!noGlow) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    orbPalette.haloPrimary.copy(alpha = if (tokens.isLightTheme) 0.10f else 0.14f),
                                    Color.Transparent
                                ),
                                center = Offset(cx, cy),
                                radius = haloR
                            ),
                            radius = haloR,
                            center = Offset(cx, cy)
                        )
                    }
                    drawCircle(
                        color = orbPalette.borderColor.copy(alpha = 0.82f),
                        radius = r * 0.96f,
                        center = Offset(cx, cy),
                        style = Stroke(sw * 0.72f)
                    )
                }
            }
            val rp = reactionRingProgress.value
            if (!noGlow && rp > 0.005f && rp < 0.995f) {
                val rFade = (1f - rp).coerceIn(0f, 1f)
                val rRad = r * lerp(0.92f, 1.36f, rp)
                drawCircle(
                    color = orbPalette.expressionAccent.copy(alpha = rFade * 0.68f),
                    radius = rRad,
                    center = Offset(cx, cy),
                    style = Stroke(width = sw * lerp(1.5f, 0.5f, rp))
                )
            }
            val talkW = talkStateWeight
            if (talkW > 0.02f) {
                val voicePulse = talkApertureAnim.value.coerceIn(0f, 1f)
                val waveRadius = r * lerp(0.96f, 1.20f, voicePulse)
                val waveAlpha = talkW * lerp(0.18f, 0.54f, voicePulse)
                drawCircle(
                    color = orbPalette.expressionAccent.copy(alpha = waveAlpha),
                    radius = waveRadius,
                    center = Offset(cx, cy),
                    style = Stroke(width = sw * lerp(0.8f, 1.55f, voicePulse))
                )
            }
            val auraP = switchAuraProgress.value
            if (auraP > 0.005f && auraP < 0.995f) {
                val fade = (1f - auraP).coerceIn(0f, 1f)
                val auraRadius = r * lerp(0.76f, 1.34f, auraP)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            orbPalette.expressionAccent.copy(alpha = fade * 0.44f),
                            orbPalette.haloPrimary.copy(alpha = fade * 0.24f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = auraRadius
                    ),
                    radius = auraRadius,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = orbPalette.expressionAccent.copy(alpha = fade * 0.92f),
                    radius = r * lerp(0.88f, 1.24f, auraP),
                    center = Offset(cx, cy),
                    style = Stroke(width = sw * lerp(1.9f, 0.55f, auraP))
                )
            }
        }

        // Core 2.5D glass-sphere orb chassis (GPU graphicsLayer: bob + organic breath + talk pulse + squash/stretch + switch spin + head tilt)
        Box(
            modifier = Modifier
                .size(size * 0.875f)
                .graphicsLayer {
                    val phase = breathPhaseState.value
                    val breathW = idleBreathWeight
                    val inhaleWave = if (runAnim) sin(phase) * breathW else 0f
                    val crossWave = if (runAnim) sin(phase - 0.42f) * breathW else 0f
                    val breathAmpX = if (isClosedCalmPose) 0.022f else if (isCoach) 0.014f else 0.019f
                    val breathAmpY = if (isClosedCalmPose) 0.030f else if (isCoach) 0.020f else 0.027f
                    val blinkSquash = if (runAnim && !isClosedEyeExpression) smoothBlinkState.value.coerceIn(0f, 1f) else 0f
                    val breathScaleX = (1f + crossWave * breathAmpX) * (1f + blinkSquash * 0.024f)
                    val breathScaleY = (1f + inhaleWave * breathAmpY) * (1f - blinkSquash * 0.028f)
                    val bobAmpDp = if (isCoach) 1.8f else 2.4f
                    val bobDp = if (runAnim) sin(phase - 0.28f) * bobAmpDp * breathW else 0f
                    val swayAmp = if (isCoach) 0.55f else 1.1f
                    val sway = if (isClosedEyeExpression || !runAnim) 0f else sin(idleSwayPhaseState.value) * swayAmp * breathW
                    val talkBounceScale = 1f + talkApertureAnim.value * 0.020f * talkStateWeight
                    translationY = (bobDp + talkHeadNodAnim.value) * density.density
                    val ts = tapScaleState.value
                    val swScale = switchPopScale.value
                    val exprScale = exprKickScale.value
                    scaleX = ts * squashX.value * breathScaleX * swScale * exprScale * talkOrbLiftScale * talkBounceScale
                    scaleY = ts * squashY.value * breathScaleY * swScale * exprScale * talkOrbLiftScale * talkBounceScale
                    rotationZ = headTiltState.value + sway + switchSpinDeg.value + (talkHeadNodAnim.value * 0.85f * talkStateWeight)
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .drawBehind {
                        val cx = this.size.width * 0.5f
                        val cy = this.size.height * 0.5f
                        val r = this.size.minDimension * 0.5f
                        when (theme) {
                            UiTheme.FRUTIGER_AERO -> {
                                // 2.5D Glossy Aqua Crystal Water-Droplet Sphere
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colorStops = arrayOf(
                                            0.0f to orbPalette.coreStart,
                                            0.56f to orbPalette.coreMid,
                                            1.0f to orbPalette.coreEnd
                                        ),
                                        center = Offset(cx * 0.78f, cy * 0.68f),
                                        radius = r * 1.18f
                                    ),
                                    radius = r,
                                    center = Offset(cx, cy)
                                )
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(orbPalette.lowerBounce, Color.Transparent),
                                        center = Offset(cx * 1.04f, cy * 1.62f),
                                        radius = r * 0.88f
                                    ),
                                    radius = r,
                                    center = Offset(cx, cy)
                                )
                            }
                            UiTheme.AMOLED_STEALTH -> {
                                // 2.5D Obsidian Tactical Glass Sphere with subtle internal depth & cyan/phase caustic
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colorStops = arrayOf(
                                            0.0f to orbPalette.coreStart,
                                            0.52f to orbPalette.coreMid,
                                            1.0f to orbPalette.coreEnd
                                        ),
                                        center = Offset(cx * 0.76f, cy * 0.66f),
                                        radius = r * 1.18f
                                    ),
                                    radius = r,
                                    center = Offset(cx, cy)
                                )
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(orbPalette.lowerBounce, Color.Transparent),
                                        center = Offset(cx * 1.05f, cy * 1.56f),
                                        radius = r * 0.90f
                                    ),
                                    radius = r,
                                    center = Offset(cx, cy)
                                )
                            }
                            UiTheme.MATERIAL_YOU -> {
                                // 2.5D Expressive M3 frosted crystal sphere tuned to Morning / Afternoon / Night
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colorStops = arrayOf(
                                            0.0f to orbPalette.coreStart,
                                            0.58f to orbPalette.coreMid,
                                            1.0f to orbPalette.coreEnd
                                        ),
                                        center = Offset(cx * 0.78f, cy * 0.66f),
                                        radius = r * 1.18f
                                    ),
                                    radius = r,
                                    center = Offset(cx, cy)
                                )
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(orbPalette.lowerBounce, Color.Transparent),
                                        center = Offset(cx * 1.04f, cy * 1.56f),
                                        radius = r * 0.88f
                                    ),
                                    radius = r,
                                    center = Offset(cx, cy)
                                )
                            }
                            UiTheme.GTA_VI,
                            UiTheme.CHRISTMAS_PINE,
                            UiTheme.MATCHDAY_PITCH,
                            UiTheme.STUDIO_SLATE -> {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colorStops = arrayOf(
                                            0.0f to orbPalette.coreStart,
                                            0.56f to orbPalette.coreMid,
                                            1.0f to orbPalette.coreEnd
                                        ),
                                        center = Offset(cx * 0.78f, cy * 0.66f),
                                        radius = r * 1.18f
                                    ),
                                    radius = r,
                                    center = Offset(cx, cy)
                                )
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(orbPalette.lowerBounce, Color.Transparent),
                                        center = Offset(cx * 1.06f, cy * 1.55f),
                                        radius = r * 0.92f
                                    ),
                                    radius = r,
                                    center = Offset(cx, cy)
                                )
                            }
                        }
                        // Spherical limb darkening + Fresnel rim light for convincing 3D curvature
                        drawCircle(
                            brush = Brush.radialGradient(
                                colorStops = arrayOf(
                                    0.62f to Color.Transparent,
                                    0.90f to Color.Black.copy(alpha = 0.28f),
                                    1.0f to orbPalette.borderColor.copy(alpha = 0.36f)
                                ),
                                center = Offset(cx, cy),
                                radius = r
                            ),
                            radius = r,
                            center = Offset(cx, cy)
                        )
                    }
                    .border(
                        width = if (theme == UiTheme.FRUTIGER_AERO) 2.2.dp else 2.dp,
                        color = orbPalette.borderColor,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
            Canvas(
                modifier = Modifier
                    .size(size * 0.72f)
                    .graphicsLayer {
                        val parallaxPx = this.size.width * 0.048f
                        translationX = (glanceXState.value * parallaxPx) + (headTiltState.value * 0.14f * this.density)
                        translationY = glanceYState.value * parallaxPx * 0.85f
                        scaleX = 1f - kotlin.math.abs(glanceXState.value) * 0.03f
                    }
            ) {
                val u = this.size.width / 64f
                fun px(v: Float) = v * u
                fun pt(x: Float, y: Float) = Offset(px(x), px(y))

                // Headphones for Music pose
                if (isMusicPose) {
                    pathA.reset()
                    pathA.moveTo(px(11f), px(31f))
                    pathA.cubicTo(px(11f), px(18.5f), px(20.5f), px(10.5f), px(32f), px(10.5f))
                    pathA.cubicTo(px(43.5f), px(10.5f), px(53f), px(18.5f), px(53f), px(31f))
                    drawPath(pathA, phaseColor, style = Stroke(px(2.6f), cap = StrokeCap.Round))
                    drawRoundRect(phaseColor, pt(7.5f, 26.5f), Size(px(5.5f), px(11f)), CornerRadius(px(2.7f)))
                    drawRoundRect(phaseColor, pt(51f, 26.5f), Size(px(5.5f), px(11f)), CornerRadius(px(2.7f)))
                }

                // Cozy Blanket
                if (isCozyPose) {
                    pathA.reset()
                    pathA.moveTo(px(13f), px(47.5f))
                    pathA.cubicTo(px(20f), px(53f), px(44f), px(53f), px(51f), px(47.5f))
                    drawPath(pathA, phaseColor.copy(alpha = 0.85f), style = Stroke(px(4.5f), cap = StrokeCap.Round))
                }

                // Eyebrows — Emotional overrides + Coach sharp angled brows
                when {
                    isSulkingExpr -> {
                        drawLine(Color(0xFF9CA3AF), pt(15.5f, 20.4f), pt(24.5f, 24.4f), px(2.4f), cap = StrokeCap.Round)
                        drawLine(Color(0xFF9CA3AF), pt(44.5f, 20.4f), pt(35.5f, 24.4f), px(2.4f), cap = StrokeCap.Round)
                    }
                    isGrumpyExpr -> {
                        val browTone = Color(0xFFFB7185)
                        drawLine(browTone, pt(15.2f, 18.8f), pt(26.2f, 24.2f), px(2.8f), cap = StrokeCap.Round)
                        drawLine(browTone, pt(48.8f, 18.8f), pt(37.8f, 24.2f), px(2.8f), cap = StrokeCap.Round)
                    }
                    isAnnoyedExpr -> {
                        drawLine(Color(0xFFD1D5DB), pt(16.8f, 23.0f), pt(26.0f, 23.8f), px(2.4f), cap = StrokeCap.Round)
                        drawLine(Color(0xFFD1D5DB), pt(38.0f, 22.8f), pt(47.0f, 20.2f), px(2.4f), cap = StrokeCap.Round)
                    }
                    isGuardedExpr -> {
                        drawLine(Color(0xFFD1D5DB), pt(17.5f, 22.4f), pt(25.8f, 22.4f), px(2.2f), cap = StrokeCap.Round)
                        drawLine(Color(0xFFD1D5DB), pt(38.2f, 22.4f), pt(46.5f, 21.8f), px(2.2f), cap = StrokeCap.Round)
                    }
                    isImpressedExpr -> {
                        pathA.reset()
                        pathA.moveTo(px(17.2f), px(21.2f))
                        pathA.cubicTo(px(19.8f), px(17.6f), px(23.8f), px(17.6f), px(26.2f), px(20.8f))
                        pathB.reset()
                        pathB.moveTo(px(37.8f), px(20.8f))
                        pathB.cubicTo(px(40.2f), px(17.6f), px(44.2f), px(17.6f), px(46.8f), px(21.2f))
                        drawPath(pathA, phaseColor, style = Stroke(px(2.4f), cap = StrokeCap.Round))
                        drawPath(pathB, phaseColor, style = Stroke(px(2.4f), cap = StrokeCap.Round))
                    }
                    isCoach && eyeState.isPetting -> {
                        // Stoic Coach accepts a pat with composed, slightly softened brows
                        drawLine(Color(0xFFE5E7EB), pt(17f, 22.0f), pt(25.8f, 23.2f), px(2.4f), cap = StrokeCap.Round)
                        drawLine(Color(0xFFE5E7EB), pt(47f, 22.0f), pt(38.2f, 23.2f), px(2.4f), cap = StrokeCap.Round)
                    }
                    isCoach && (isSleepPose || isDreamPose) -> {
                        drawLine(Color(0xFF9CA3AF), pt(18f, 22.4f), pt(25.8f, 23.0f), px(2.1f), cap = StrokeCap.Round)
                        drawLine(Color(0xFF9CA3AF), pt(46f, 22.4f), pt(38.2f, 23.0f), px(2.1f), cap = StrokeCap.Round)
                    }
                    isCoach && (isBeastPose || isFocusedEyes || isFlexPose || isSalutePose) -> {
                        drawLine(phaseColor, pt(14.8f, 18.8f), pt(26.5f, 24.4f), px(2.85f), cap = StrokeCap.Round)
                        drawLine(phaseColor, pt(49.2f, 18.8f), pt(37.5f, 24.4f), px(2.85f), cap = StrokeCap.Round)
                    }
                    isCoach && (isCuriousPose || isSmirkPose) -> {
                        drawLine(Color(0xFFE5E7EB), pt(16f, 20.6f), pt(26f, 24.0f), px(2.55f), cap = StrokeCap.Round)
                        drawLine(Color(0xFFE5E7EB), pt(38f, 22.6f), pt(47.8f, 19.2f), px(2.55f), cap = StrokeCap.Round)
                    }
                    isCoach -> {
                        // Signature Coach sharp downward-angled brows
                        drawLine(Color(0xFFE5E7EB), pt(15.6f, 19.8f), pt(26.2f, 23.8f), px(2.6f), cap = StrokeCap.Round)
                        drawLine(Color(0xFFE5E7EB), pt(48.4f, 19.8f), pt(37.8f, 23.8f), px(2.6f), cap = StrokeCap.Round)
                    }
                    isBeastPose -> {
                        drawLine(phaseColor, pt(16.5f, 20f), pt(26.2f, 24.4f), px(2.7f), cap = StrokeCap.Round)
                        drawLine(phaseColor, pt(47.5f, 20f), pt(37.8f, 24.4f), px(2.7f), cap = StrokeCap.Round)
                    }
                    isFocusedEyes || isFlexPose || isSalutePose ||
                        expr == MascotExpression.FOCUSED || expr == MascotExpression.DETERMINED || expr == MascotExpression.SERIOUS -> {
                        drawLine(Color(0xFFD1D5DB), pt(17.5f, 21.5f), pt(25.5f, 23.8f), px(2.3f), cap = StrokeCap.Round)
                        drawLine(Color(0xFFD1D5DB), pt(46.5f, 21.5f), pt(38.5f, 23.8f), px(2.3f), cap = StrokeCap.Round)
                    }
                    isSmirkPose || expr == MascotExpression.SMIRK || expr == MascotExpression.TEASING -> {
                        drawLine(Color(0xFFD1D5DB), pt(17.5f, 22.8f), pt(25.5f, 22.8f), px(2.1f), cap = StrokeCap.Round)
                        pathA.reset()
                        pathA.moveTo(px(38.5f), px(20.6f))
                        pathA.cubicTo(px(41f), px(18.2f), px(44.5f), px(18.4f), px(46.8f), px(20.8f))
                        drawPath(pathA, Color(0xFFD1D5DB), style = Stroke(px(2.2f), cap = StrokeCap.Round))
                    }
                    isCuriousPose || expr == MascotExpression.CURIOUS -> {
                        pathA.reset()
                        pathA.moveTo(px(18f), px(22.5f))
                        pathA.cubicTo(px(20f), px(20.5f), px(23f), px(20.5f), px(25f), px(22.5f))
                        pathB.reset()
                        pathB.moveTo(px(39f), px(20f))
                        pathB.cubicTo(px(41f), px(17.8f), px(44f), px(17.8f), px(46f), px(20f))
                        drawPath(pathA, Color(0xFFD1D5DB), style = Stroke(px(2f), cap = StrokeCap.Round))
                        drawPath(pathB, Color(0xFFD1D5DB), style = Stroke(px(2.1f), cap = StrokeCap.Round))
                    }
                    isWinkPose || isWhistlePose || expr == MascotExpression.PLAYFUL -> {
                        pathA.reset()
                        pathA.moveTo(px(18f), px(21.5f))
                        pathA.cubicTo(px(20f), px(19.6f), px(23.5f), px(19.6f), px(25.5f), px(21.5f))
                        pathB.reset()
                        pathB.moveTo(px(39f), px(22.8f))
                        pathB.cubicTo(px(41f), px(21.5f), px(44f), px(21.5f), px(46f), px(22.8f))
                        drawPath(pathA, Color(0xFFD1D5DB), style = Stroke(px(2f), cap = StrokeCap.Round))
                        drawPath(pathB, Color(0xFFD1D5DB), style = Stroke(px(2f), cap = StrokeCap.Round))
                    }
                    isYawnPose || isSweatPose || expr == MascotExpression.SLEEPY -> {
                        pathA.reset()
                        pathA.moveTo(px(18f), px(22f))
                        pathA.cubicTo(px(20f), px(20.5f), px(23.5f), px(21f), px(25f), px(22.5f))
                        pathB.reset()
                        pathB.moveTo(px(39f), px(22.5f))
                        pathB.cubicTo(px(40.5f), px(21f), px(44f), px(20.5f), px(46f), px(22f))
                        drawPath(pathA, Color(0xFF9CA3AF), style = Stroke(px(1.9f), cap = StrokeCap.Round))
                        drawPath(pathB, Color(0xFF9CA3AF), style = Stroke(px(1.9f), cap = StrokeCap.Round))
                    }
                }

                // Eyes (with glance offset strictly locked to zero when eyes are closed)
                val gx = if (isClosedEyeExpression) 0f else px(glanceXState.value)
                val gy = if (isClosedEyeExpression) 0f else px(glanceYState.value)
                val pgx = gx * 1.18f
                val pgy = gy * 1.18f
                fun gpt(x: Float, y: Float) = Offset(px(x) + gx, px(y) + gy)
                fun ppt(x: Float, y: Float) = Offset(px(x) + pgx, px(y) + pgy)

                when {
                    isSulkingExpr -> {
                        // Averted tight closed pouting eyes (shifted left, looking away)
                        pathA.reset()
                        pathA.moveTo(px(15.5f), px(25.5f))
                        pathA.lineTo(px(22.8f), px(28.0f))
                        pathA.lineTo(px(15.5f), px(30.5f))
                        pathB.reset()
                        pathB.moveTo(px(43.5f), px(25.5f))
                        pathB.lineTo(px(36.2f), px(28.0f))
                        pathB.lineTo(px(43.5f), px(30.5f))
                        drawPath(pathA, Color(0xFFD1D5DB), style = Stroke(px(2.5f), cap = StrokeCap.Round, join = StrokeJoin.Round))
                        drawPath(pathB, Color(0xFFD1D5DB), style = Stroke(px(2.5f), cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                    isGrumpyExpr -> {
                        // Furious narrowed crescent-slit eyes with sharp iris glare
                        drawLine(Color(0xFFF4F5F7), pt(16.5f, 25.6f), pt(26.2f, 28.4f), px(2.7f), cap = StrokeCap.Round)
                        drawCircle(Color(0xFFFB7185), px(2.1f), pt(22.0f, 28.5f))
                        drawLine(Color(0xFFF4F5F7), pt(47.5f, 25.6f), pt(37.8f, 28.4f), px(2.7f), cap = StrokeCap.Round)
                        drawCircle(Color(0xFFFB7185), px(2.1f), pt(42.0f, 28.5f))
                    }
                    isAnnoyedExpr -> {
                        // Half-lidded side-glare eyes
                        drawArc(
                            color = Color(0xFFF4F5F7),
                            startAngle = 0f,
                            sweepAngle = 180f,
                            useCenter = true,
                            topLeft = Offset(px(18.6f) + gx, px(24.6f) + gy),
                            size = Size(px(6.8f), px(5.8f))
                        )
                        drawArc(
                            color = Color(0xFFF4F5F7),
                            startAngle = 0f,
                            sweepAngle = 180f,
                            useCenter = true,
                            topLeft = Offset(px(38.6f) + gx, px(24.6f) + gy),
                            size = Size(px(6.8f), px(5.8f))
                        )
                        drawCircle(phaseColor, px(1.1f), Offset(px(23.1f) + gx, px(28.4f) + gy))
                        drawCircle(phaseColor, px(1.1f), Offset(px(43.1f) + gx, px(28.4f) + gy))
                        drawLine(Color(0xFFD1D5DB), Offset(px(17.6f) + gx, px(27.2f) + gy), Offset(px(26.2f) + gx, px(27.2f) + gy), px(2.4f), cap = StrokeCap.Round)
                        drawLine(Color(0xFFD1D5DB), Offset(px(37.8f) + gx, px(27.2f) + gy), Offset(px(46.4f) + gx, px(27.2f) + gy), px(2.4f), cap = StrokeCap.Round)
                    }
                    isGuardedExpr -> {
                        // Steady composed cautious eyes (slightly smaller neutral pupils)
                        val rW = px(2.7f)
                        val rH = px(2.3f)
                        drawOval(Color(0xFFE2E8F0), Offset(px(22f) + gx - rW, px(27.6f) + gy - rH), Size(rW * 2f, rH * 2f))
                        drawOval(Color(0xFFE2E8F0), Offset(px(42f) + gx - rW, px(27.6f) + gy - rH), Size(rW * 2f, rH * 2f))
                        drawCircle(phaseColor.copy(alpha = 0.65f), px(1.15f), ppt(22.3f, 27.6f))
                        drawCircle(phaseColor.copy(alpha = 0.65f), px(1.15f), ppt(42.3f, 27.6f))
                    }
                    isImpressedExpr -> {
                        // Star-struck diamond eyes for PR breakthroughs
                        for (cx in listOf(22f, 42f)) {
                            pathA.reset()
                            pathA.moveTo(px(cx), px(22.6f))
                            pathA.lineTo(px(cx + 1.5f), px(26.1f))
                            pathA.lineTo(px(cx + 4.9f), px(27.6f))
                            pathA.lineTo(px(cx + 1.5f), px(29.1f))
                            pathA.lineTo(px(cx), px(32.6f))
                            pathA.lineTo(px(cx - 1.5f), px(29.1f))
                            pathA.lineTo(px(cx - 4.9f), px(27.6f))
                            pathA.lineTo(px(cx - 1.5f), px(26.1f))
                            pathA.close()
                            drawPath(pathA, Color(0xFFF8FAFC))
                            drawCircle(phaseColor, px(1.2f), pt(cx, 27.6f))
                        }
                    }
                    isCoach && eyeState.isPetting -> {
                        // Dignified calm nod eyes
                        drawLine(Color(0xFFE5E7EB), pt(17.5f, 28.0f), pt(26.2f, 28.6f), px(2.55f), cap = StrokeCap.Round)
                        drawLine(Color(0xFFE5E7EB), pt(46.5f, 28.0f), pt(37.8f, 28.6f), px(2.55f), cap = StrokeCap.Round)
                    }
                    isCoach && isCelebration -> {
                        // Sharp confident athletic celebratory squint
                        pathA.reset()
                        pathA.moveTo(px(17.5f), px(28.5f))
                        pathA.lineTo(px(22f), px(25.0f))
                        pathA.lineTo(px(26.2f), px(28.0f))
                        pathB.reset()
                        pathB.moveTo(px(46.5f), px(28.5f))
                        pathB.lineTo(px(42f), px(25.0f))
                        pathB.lineTo(px(37.8f), px(28.0f))
                        drawPath(pathA, Color(0xFFF4F5F7), style = Stroke(px(2.7f), cap = StrokeCap.Round, join = StrokeJoin.Round))
                        drawPath(pathB, Color(0xFFF4F5F7), style = Stroke(px(2.7f), cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                    isCelebration || isMusicPose || isSunrisePose || isSweatPose -> {
                        pathA.reset()
                        pathA.moveTo(px(18f) + gx, px(28f) + gy)
                        pathA.cubicTo(px(19.8f) + gx, px(24.4f) + gy, px(24.2f) + gx, px(24.4f) + gy, px(26f) + gx, px(28f) + gy)
                        pathB.reset()
                        pathB.moveTo(px(38f) + gx, px(28f) + gy)
                        pathB.cubicTo(px(39.8f) + gx, px(24.4f) + gy, px(44.2f) + gx, px(24.4f) + gy, px(46f) + gx, px(28f) + gy)
                        drawPath(pathA, Color(0xFFF4F5F7), style = Stroke(px(2.8f), cap = StrokeCap.Round))
                        drawPath(pathB, Color(0xFFF4F5F7), style = Stroke(px(2.8f), cap = StrokeCap.Round))
                    }
                    isCoach && !isShadesPose && !isSleepPose && !isZenPose && !isCozyPose &&
                        !isDreamPose && !isYawnPose && !isTeaPose && !isCalmEyes && !isRechargePose -> {
                        // Clean plain white round eyes framed by Coach's sharp slanted brows (no pupils)
                        val blinkT = smoothBlinkState.value
                        if (blinkT > 0.72f) {
                            drawLine(Color(0xFFE5E7EB), gpt(18.2f, 27.8f), gpt(25.8f, 27.8f), px(2.45f), cap = StrokeCap.Round)
                            drawLine(Color(0xFFE5E7EB), gpt(38.2f, 27.8f), gpt(45.8f, 27.8f), px(2.45f), cap = StrokeCap.Round)
                        } else {
                            val rBase = px(3.15f)
                            val openY = (1f - blinkT * 0.85f).coerceIn(0.20f, 1f)
                            val rH = rBase * openY
                            drawOval(
                                color = Color(0xFFF8FAFC),
                                topLeft = Offset(px(22f) + gx - rBase, px(27.6f) + gy - rH),
                                size = Size(rBase * 2f, rH * 2f)
                            )
                            drawOval(
                                color = Color(0xFFF8FAFC),
                                topLeft = Offset(px(42f) + gx - rBase, px(27.6f) + gy - rH),
                                size = Size(rBase * 2f, rH * 2f)
                            )
                        }
                    }
                    isSparklePose && !isCoach -> {
                        for (cx in listOf(22f, 42f)) {
                            pathA.reset()
                            pathA.moveTo(px(cx), px(23.2f))
                            pathA.lineTo(px(cx + 1.3f), px(26.2f))
                            pathA.lineTo(px(cx + 4.3f), px(27.5f))
                            pathA.lineTo(px(cx + 1.3f), px(28.8f))
                            pathA.lineTo(px(cx), px(31.8f))
                            pathA.lineTo(px(cx - 1.3f), px(28.8f))
                            pathA.lineTo(px(cx - 4.3f), px(27.5f))
                            pathA.lineTo(px(cx - 1.3f), px(26.2f))
                            pathA.close()
                            drawPath(pathA, Color(0xFFF4F5F7))
                            drawCircle(phaseColor, px(1.1f), pt(cx, 27.5f))
                        }
                    }
                    isBeastPose -> {
                        drawLine(Color(0xFFF4F5F7), gpt(17.5f, 26.2f), gpt(25.8f, 29.0f), px(2.5f), cap = StrokeCap.Round)
                        drawCircle(phaseColor, px(2.5f), ppt(22.3f, 28.2f))
                        drawLine(Color(0xFFF4F5F7), gpt(46.5f, 26.2f), gpt(38.2f, 29.0f), px(2.5f), cap = StrokeCap.Round)
                        drawCircle(phaseColor, px(2.5f), ppt(41.7f, 28.2f))
                    }
                    isSmirkPose -> {
                        drawLine(Color(0xFFF4F5F7), gpt(17.5f, 27.5f), gpt(26f, 27.5f), px(2.5f), cap = StrokeCap.Round)
                        drawCircle(Color(0xFFF4F5F7), px(1.9f), ppt(22f, 28.6f))
                        drawCircle(Color(0xFFF4F5F7), px(3.1f), gpt(42f, 27.2f))
                        drawCircle(phaseColor, px(1.15f), ppt(41.2f, 26.5f))
                    }
                    (isWinkPose || isWhistlePose) && !isCoach -> {
                        drawCircle(Color(0xFFF4F5F7), px(3.2f), gpt(22f, 27.5f))
                        drawCircle(phaseColor, px(1.15f), ppt(21.2f, 26.5f))
                        pathA.reset()
                        pathA.moveTo(px(38f) + gx, px(27.6f) + gy)
                        pathA.cubicTo(px(40f) + gx, px(24.8f) + gy, px(44f) + gx, px(24.8f) + gy, px(46f) + gx, px(27.6f) + gy)
                        drawPath(pathA, Color(0xFFF4F5F7), style = Stroke(px(2.7f), cap = StrokeCap.Round))
                    }
                    isShadesPose -> {
                        drawRoundRect(Color(0xFF0B0E14), gpt(14.5f, 23f), Size(px(14.5f), px(9.2f)), CornerRadius(px(3f)))
                        drawRoundRect(phaseColor, gpt(14.5f, 23f), Size(px(14.5f), px(9.2f)), CornerRadius(px(3f)), style = Stroke(px(2f)))
                        drawRoundRect(Color(0xFF0B0E14), gpt(35f, 23f), Size(px(14.5f), px(9.2f)), CornerRadius(px(3f)))
                        drawRoundRect(phaseColor, gpt(35f, 23f), Size(px(14.5f), px(9.2f)), CornerRadius(px(3f)), style = Stroke(px(2f)))
                        drawLine(phaseColor, gpt(29f, 26.5f), gpt(35f, 26.5f), px(2f), cap = StrokeCap.Round)
                        drawLine(Color.White.copy(alpha = 0.45f), gpt(17.5f, 25.5f), gpt(21f, 29.2f), px(1.5f), cap = StrokeCap.Round)
                        drawLine(Color.White.copy(alpha = 0.45f), gpt(38f, 25.5f), gpt(41.5f, 29.2f), px(1.5f), cap = StrokeCap.Round)
                    }
                    isSleepPose || isZenPose || isCozyPose || isDreamPose -> {
                        pathA.reset()
                        pathA.moveTo(px(17.5f) + gx, px(28.2f) + gy)
                        pathA.cubicTo(px(19.8f) + gx, px(31.2f) + gy, px(24.2f) + gx, px(31.2f) + gy, px(26.5f) + gx, px(28.2f) + gy)
                        pathB.reset()
                        pathB.moveTo(px(37.5f) + gx, px(28.2f) + gy)
                        pathB.cubicTo(px(39.8f) + gx, px(31.2f) + gy, px(44.2f) + gx, px(31.2f) + gy, px(46.5f) + gx, px(28.2f) + gy)
                        drawPath(pathA, Color(0xFFD1D5DB), style = Stroke(px(2.6f), cap = StrokeCap.Round))
                        drawPath(pathB, Color(0xFFD1D5DB), style = Stroke(px(2.6f), cap = StrokeCap.Round))
                    }
                    isYawnPose -> {
                        drawLine(Color(0xFFD1D5DB), gpt(17.5f, 27.8f), gpt(26.5f, 27.8f), px(2.5f), cap = StrokeCap.Round)
                        drawCircle(Color(0xFFF4F5F7), px(1.8f), gpt(22f, 29.4f))
                        pathA.reset()
                        pathA.moveTo(px(38f) + gx, px(28.4f) + gy)
                        pathA.cubicTo(px(40f) + gx, px(30.8f) + gy, px(44f) + gx, px(30.8f) + gy, px(46f) + gx, px(28.4f) + gy)
                        drawPath(pathA, Color(0xFFD1D5DB), style = Stroke(px(2.5f), cap = StrokeCap.Round))
                    }
                    isTeaPose -> {
                        pathA.reset()
                        pathA.moveTo(px(18f) + gx, px(28.2f) + gy)
                        pathA.cubicTo(px(19.8f) + gx, px(25.2f) + gy, px(24.2f) + gx, px(25.2f) + gy, px(26f) + gx, px(28.2f) + gy)
                        pathB.reset()
                        pathB.moveTo(px(38f) + gx, px(28.2f) + gy)
                        pathB.cubicTo(px(39.8f) + gx, px(25.2f) + gy, px(44.2f) + gx, px(25.2f) + gy, px(46f) + gx, px(28.2f) + gy)
                        drawPath(pathA, Color(0xFFF4F5F7), style = Stroke(px(2.6f), cap = StrokeCap.Round))
                        drawPath(pathB, Color(0xFFF4F5F7), style = Stroke(px(2.6f), cap = StrokeCap.Round))
                    }
                    isStargazePose || isMoonlitPose -> {
                        drawCircle(Color(0xFFF4F5F7), px(3.4f), gpt(22f, 27.2f))
                        drawCircle(Color(0xFFF4F5F7), px(3.4f), gpt(42f, 27.2f))
                        drawLine(phaseColor, ppt(22f, 25f), ppt(22f, 27.6f), px(1.25f), cap = StrokeCap.Round)
                        drawLine(phaseColor, ppt(20.7f, 26.3f), ppt(23.3f, 26.3f), px(1.25f), cap = StrokeCap.Round)
                        drawLine(phaseColor, ppt(42f, 25f), ppt(42f, 27.6f), px(1.25f), cap = StrokeCap.Round)
                        drawLine(phaseColor, ppt(40.7f, 26.3f), ppt(43.3f, 26.3f), px(1.25f), cap = StrokeCap.Round)
                    }
                    (isCoffeePose || isProteinPose) && !isCoach -> {
                        drawCircle(Color(0xFFF4F5F7), px(3.5f), gpt(22f, 27.2f))
                        drawCircle(Color(0xFFF4F5F7), px(3.5f), gpt(42f, 27.2f))
                        drawCircle(phaseColor, px(1.25f), ppt(21.2f, 26.1f))
                        drawCircle(phaseColor, px(1.25f), ppt(41.2f, 26.1f))
                    }
                    isCalmEyes || isRechargePose || eyeState.isPetting -> {
                        pathA.reset()
                        pathA.moveTo(px(18f) + gx, px(28.2f) + gy)
                        pathA.cubicTo(px(20f) + gx, px(30.8f) + gy, px(24f) + gx, px(30.8f) + gy, px(26f) + gx, px(28.2f) + gy)
                        pathB.reset()
                        pathB.moveTo(px(38f) + gx, px(28.2f) + gy)
                        pathB.cubicTo(px(40f) + gx, px(30.8f) + gy, px(44f) + gx, px(30.8f) + gy, px(46f) + gx, px(28.2f) + gy)
                        drawPath(pathA, Color(0xFFD1D5DB), style = Stroke(px(2.6f), cap = StrokeCap.Round))
                        drawPath(pathB, Color(0xFFD1D5DB), style = Stroke(px(2.6f), cap = StrokeCap.Round))
                    }
                    else -> {
                        val blinkT = smoothBlinkState.value
                        if (blinkT > 0.72f) {
                            pathA.reset()
                            pathA.moveTo(px(18f) + gx, px(27.8f) + gy)
                            pathA.cubicTo(px(20f) + gx, px(30.3f) + gy, px(24f) + gx, px(30.3f) + gy, px(26f) + gx, px(27.8f) + gy)
                            pathB.reset()
                            pathB.moveTo(px(38f) + gx, px(27.8f) + gy)
                            pathB.cubicTo(px(40f) + gx, px(30.3f) + gy, px(44f) + gx, px(30.3f) + gy, px(46f) + gx, px(27.8f) + gy)
                            drawPath(pathA, Color(0xFFD1D5DB), style = Stroke(px(2.5f), cap = StrokeCap.Round))
                            drawPath(pathB, Color(0xFFD1D5DB), style = Stroke(px(2.5f), cap = StrokeCap.Round))
                        } else {
                            val rBase = if (isPerkPose || isStretchPose || isFlexPose || isSalutePose) px(3.25f) else px(2.95f)
                            val openY = (1f - blinkT * 0.85f).coerceIn(0.18f, 1f)
                            val rH = rBase * openY
                            drawOval(
                                color = Color(0xFFF4F5F7),
                                topLeft = Offset(px(22f) + gx - rBase, px(27.5f) + gy - rH),
                                size = Size(rBase * 2f, rH * 2f)
                            )
                            drawOval(
                                color = Color(0xFFF4F5F7),
                                topLeft = Offset(px(42f) + gx - rBase, px(27.5f) + gy - rH),
                                size = Size(rBase * 2f, rH * 2f)
                            )
                            if (openY > 0.45f) {
                                // Living parallax iris + bright dual catchlight
                                drawCircle(phaseColor.copy(alpha = 0.38f), px(1.75f), ppt(22f, 27.6f))
                                drawCircle(phaseColor.copy(alpha = 0.38f), px(1.75f), ppt(42f, 27.6f))
                                drawCircle(phaseColor, px(1.0f), ppt(21.1f, 26.4f))
                                drawCircle(phaseColor, px(1.0f), ppt(41.1f, 26.4f))
                            }
                        }
                    }
                }

                // Cheek warmth + Cozy Petting Blush (Coach keeps dignified subtle tint vs Partner rosy blush)
                if (isImpressedExpr) {
                    drawCircle(phaseColor.copy(alpha = 0.34f), px(2.9f), pt(16.2f, 34f))
                    drawCircle(phaseColor.copy(alpha = 0.34f), px(2.9f), pt(47.8f, 34f))
                } else if (isCoach) {
                    if (eyeState.isPetting || isCelebration) {
                        drawCircle(phaseColor.copy(alpha = 0.16f), px(2.2f), pt(16.2f, 34f))
                        drawCircle(phaseColor.copy(alpha = 0.16f), px(2.2f), pt(47.8f, 34f))
                    }
                } else if (isCelebration || isTeaPose || isCoffeePose || isWinkPose || isStretchPose ||
                    isZenPose || isMusicPose || isSunrisePose || isSparklePose || isCozyPose ||
                    isDreamPose || isSweatPose || isPerkPose || eyeState.isPetting ||
                    eyeState.reactionKind == MascotReaction.COMBO_EXCITED
                ) {
                    val blushR = if (isCozyPose || isSparklePose || eyeState.isPetting) px(3.1f) else px(2.5f)
                    val blushAlpha = if (eyeState.isPetting) 0.44f else if (isCozyPose) 0.34f else 0.22f
                    val blushColor = if (eyeState.isPetting) Color(0xFFFB7185) else phaseColor
                    drawCircle(blushColor.copy(alpha = blushAlpha), blushR, pt(16.2f, 34f))
                    drawCircle(blushColor.copy(alpha = blushAlpha), blushR, pt(47.8f, 34f))
                }

                // Dynamic Mouth (animated speech aperture when typing or TTS speaking + rich expression mapping)
                val talkAperture = talkApertureAnim.value
                when {
                    talkAperture > 0.06f && !isSleepPose && !isSulkingExpr -> {
                        val cornerXOffset = if (isCoach) 6.6f else 7.8f
                        val leftX = px(32f - cornerXOffset)
                        val rightX = px(32f + cornerXOffset)
                        val cornerY = px(36.6f)
                        val upperBowY = px(37.6f + talkAperture * 0.4f)
                        val lowerDipY = px(38.2f + talkAperture * (if (isCoach) 4.4f else 5.8f))
                        pathA.reset()
                        pathA.moveTo(leftX, cornerY)
                        pathA.cubicTo(
                            px(28.0f), upperBowY,
                            px(36.0f), upperBowY,
                            rightX, cornerY
                        )
                        pathA.cubicTo(
                            px(36.8f), lowerDipY,
                            px(27.2f), lowerDipY,
                            leftX, cornerY
                        )
                        pathA.close()
                        val interiorColor = Color(0xFF0C121C).copy(alpha = 0.74f)
                        drawPath(pathA, interiorColor)
                        if (talkAperture > 0.36f && !isCoach) {
                            pathB.reset()
                            val innerLeft = px(27.4f)
                            val innerRight = px(36.6f)
                            val innerMidY = (upperBowY + lowerDipY) * 0.56f
                            pathB.moveTo(innerLeft, innerMidY)
                            pathB.cubicTo(
                                px(30.2f), lowerDipY - px(0.6f),
                                px(33.8f), lowerDipY - px(0.6f),
                                innerRight, innerMidY
                            )
                            drawPath(
                                pathB,
                                phaseColor.copy(alpha = 0.32f),
                                style = Stroke(px(1.5f), cap = StrokeCap.Round)
                            )
                        }
                        drawPath(
                            pathA,
                            phaseColor,
                            style = Stroke(
                                width = px(if (isCoach) 2.2f else 2.4f),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                    isSulkingExpr -> {
                        // Tight pouting inverted arc shifted toward the averted side
                        pathA.reset()
                        pathA.moveTo(px(24.8f), px(39.4f))
                        pathA.cubicTo(px(27.5f), px(36.8f), px(31.8f), px(36.8f), px(34.5f), px(39.4f))
                        drawPath(pathA, Color(0xFF94A3B8), style = Stroke(px(2.4f), cap = StrokeCap.Round))
                    }
                    isGrumpyExpr -> {
                        // Sharp downturned angry scowl
                        pathA.reset()
                        pathA.moveTo(px(24.2f), px(40.4f))
                        pathA.cubicTo(px(28.5f), px(36.4f), px(35.5f), px(36.4f), px(39.8f), px(40.4f))
                        drawPath(pathA, Color(0xFFFB7185), style = Stroke(px(2.6f), cap = StrokeCap.Round))
                    }
                    isAnnoyedExpr -> {
                        // Crooked flat annoyed line
                        drawLine(Color(0xFFD1D5DB), pt(25.5f, 38.8f), pt(38.2f, 37.4f), px(2.4f), cap = StrokeCap.Round)
                    }
                    isGuardedExpr -> {
                        // Short polite/cautious neutral line
                        drawLine(phaseColor.copy(alpha = 0.9f), pt(27.2f, 38.4f), pt(36.8f, 38.4f), px(2.3f), cap = StrokeCap.Round)
                    }
                    isImpressedExpr -> {
                        // Amazed joyful open D grin
                        pathA.reset()
                        pathA.moveTo(px(22.2f), px(36.2f))
                        pathA.cubicTo(px(25.5f), px(43.2f), px(38.5f), px(43.2f), px(41.8f), px(36.2f))
                        pathA.close()
                        drawPath(pathA, phaseColor.copy(alpha = 0.28f))
                        drawPath(pathA, phaseColor, style = Stroke(px(2.6f), cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                    isCoach && eyeState.isPetting -> {
                        // Subtle stoic half-smile nod
                        pathA.reset()
                        pathA.moveTo(px(26f), px(38.4f))
                        pathA.cubicTo(px(29.5f), px(39.6f), px(34.5f), px(39.2f), px(38.2f), px(37.4f))
                        drawPath(pathA, phaseColor, style = Stroke(px(2.4f), cap = StrokeCap.Round))
                    }
                    isCoach && (isCelebration || isFlexPose || isBeastPose || expr == MascotExpression.PROUD || expr == MascotExpression.EXCITED) -> {
                        // Determined athletic grin
                        pathA.reset()
                        pathA.moveTo(px(24.5f), px(38.2f))
                        pathA.cubicTo(px(29f), px(40.8f), px(36.2f), px(39.8f), px(40.2f), px(36.0f))
                        drawPath(pathA, phaseColor, style = Stroke(px(2.6f), cap = StrokeCap.Round))
                    }
                    isCoach && !isWhistlePose && !isYawnPose && !isSleepPose -> {
                        // Serious firm straight-set Coach line
                        drawLine(phaseColor, pt(25.2f, 38.4f), pt(38.8f, 38.0f), px(2.5f), cap = StrokeCap.Round)
                    }
                    isCelebration || isFlexPose || isBeastPose || isSparklePose ||
                        expr == MascotExpression.EXCITED || expr == MascotExpression.ENERGETIC || expr == MascotExpression.PROUD -> {
                        pathA.reset()
                        pathA.moveTo(px(22.5f), px(36.5f))
                        pathA.cubicTo(px(25.5f), px(42.5f), px(38.5f), px(42.5f), px(41.5f), px(36.5f))
                        pathA.close()
                        drawPath(pathA, phaseColor.copy(alpha = 0.22f))
                        drawPath(pathA, phaseColor, style = Stroke(px(2.6f), cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                    isWhistlePose -> {
                        drawCircle(phaseColor.copy(alpha = 0.2f), px(2.4f), pt(34f, 38.2f))
                        drawCircle(phaseColor, px(2.4f), pt(34f, 38.2f), style = Stroke(px(2.3f)))
                    }
                    isSmirkPose || expr == MascotExpression.SMIRK || expr == MascotExpression.TEASING -> {
                        pathA.reset()
                        pathA.moveTo(px(25f), px(38.6f))
                        pathA.cubicTo(px(29.5f), px(40f), px(35.8f), px(39f), px(40.5f), px(35.4f))
                        drawPath(pathA, phaseColor, style = Stroke(px(2.6f), cap = StrokeCap.Round))
                    }
                    isYawnPose -> {
                        drawOval(phaseColor.copy(alpha = 0.18f), pt(28.9f, 35.2f), Size(px(6.2f), px(8f)))
                        drawOval(phaseColor, pt(28.9f, 35.2f), Size(px(6.2f), px(8f)), style = Stroke(px(2.3f)))
                    }
                    isSleepPose || expr == MascotExpression.SLEEPY -> {
                        drawCircle(phaseColor.copy(alpha = 0.2f), px(2.1f), pt(32f, 38.5f))
                        drawCircle(phaseColor, px(2.1f), pt(32f, 38.5f), style = Stroke(px(2.1f)))
                    }
                    isCuriousPose || isStargazePose || expr == MascotExpression.CURIOUS -> {
                        drawCircle(phaseColor, px(2.4f), pt(32f, 38.5f), style = Stroke(px(2.4f)))
                    }
                    isFocusedEyes || expr == MascotExpression.FOCUSED || expr == MascotExpression.SERIOUS || expr == MascotExpression.DETERMINED -> {
                        drawLine(phaseColor, pt(25.5f, 38.5f), pt(38.5f, 38.5f), px(2.6f), cap = StrokeCap.Round)
                    }
                    isTeaPose || isCoffeePose || isProteinPose -> {
                        pathA.reset()
                        pathA.moveTo(px(24.5f), px(36.5f))
                        pathA.cubicTo(px(27.2f), px(39.5f), px(33.2f), px(39.5f), px(36f), px(36.5f))
                        drawPath(pathA, phaseColor, style = Stroke(px(2.5f), cap = StrokeCap.Round))
                    }
                    isShadesPose || isWinkPose || isSalutePose || expr == MascotExpression.PLAYFUL -> {
                        pathA.reset()
                        pathA.moveTo(px(24.5f), px(37.5f))
                        pathA.cubicTo(px(28.5f), px(40.8f), px(36f), px(40.2f), px(40f), px(36f))
                        drawPath(pathA, phaseColor, style = Stroke(px(2.7f), cap = StrokeCap.Round))
                    }
                    isNightChillPose || isZenPose || isCalmEyes || isCozyPose || isDreamPose || isMoonlitPose || isRechargePose ||
                        expr == MascotExpression.COZY || expr == MascotExpression.CALM -> {
                        pathA.reset()
                        pathA.moveTo(px(26.5f), px(37.5f))
                        pathA.cubicTo(px(29f), px(39.8f), px(35f), px(39.8f), px(37.5f), px(37.5f))
                        drawPath(pathA, phaseColor, style = Stroke(px(2.5f), cap = StrokeCap.Round))
                    }
                    else -> {
                        pathA.reset()
                        pathA.moveTo(px(23.5f), px(36.5f))
                        pathA.cubicTo(px(27f), px(40.8f), px(37f), px(40.8f), px(40.5f), px(36.5f))
                        drawPath(pathA, phaseColor, style = Stroke(px(2.8f), cap = StrokeCap.Round))
                    }
                }

                // Contextual Props
                if (isAnnoyedExpr || isGrumpyExpr) {
                    // Subtle anime-style irritation tick emblem at upper right
                    val markColor = if (isGrumpyExpr) Color(0xFFFB7185) else Color(0xFFFBBF24)
                    pathA.reset()
                    pathA.moveTo(px(47.0f), px(13.8f)); pathA.lineTo(px(49.5f), px(16.2f)); pathA.lineTo(px(47.0f), px(18.6f))
                    pathB.reset()
                    pathB.moveTo(px(52.8f), px(13.8f)); pathB.lineTo(px(50.3f), px(16.2f)); pathB.lineTo(px(52.8f), px(18.6f))
                    drawPath(pathA, markColor, style = Stroke(px(1.8f), cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawPath(pathB, markColor, style = Stroke(px(1.8f), cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
                if (isSulkingExpr) {
                    // Subtle pouting cloud puff at upper-right
                    drawCircle(Color(0xFF94A3B8).copy(alpha = 0.45f), px(2.4f), pt(48.5f, 16.0f))
                    drawCircle(Color(0xFF94A3B8).copy(alpha = 0.35f), px(1.6f), pt(51.4f, 17.0f))
                }
                if (isImpressedExpr) {
                    drawLine(Color(0xFFFDE68A), pt(12f, 15f), pt(12f, 19.8f), px(1.9f), cap = StrokeCap.Round)
                    drawLine(Color(0xFFFDE68A), pt(9.6f, 17.4f), pt(14.4f, 17.4f), px(1.9f), cap = StrokeCap.Round)
                    drawLine(phaseColor, pt(52f, 14f), pt(52f, 19f), px(1.9f), cap = StrokeCap.Round)
                    drawLine(phaseColor, pt(49.5f, 16.5f), pt(54.5f, 16.5f), px(1.9f), cap = StrokeCap.Round)
                }
                if (isCelebration) {
                    drawLine(phaseColor, pt(11f, 18f), pt(15.5f, 20.5f), px(2.4f), cap = StrokeCap.Round)
                    drawLine(phaseColor, pt(53f, 18f), pt(48.5f, 20.5f), px(2.4f), cap = StrokeCap.Round)
                    drawLine(phaseColor, pt(32f, 9f), pt(32f, 14f), px(2.4f), cap = StrokeCap.Round)
                }
                if (isCoach && (isSalutePose || isFocusedEyes || isFlexPose)) {
                    // Subtle Coach tactical visor corner chevrons
                    drawLine(phaseColor, pt(10.5f, 22f), pt(13.5f, 25f), px(1.9f), cap = StrokeCap.Round)
                    drawLine(phaseColor, pt(10.5f, 28f), pt(13.5f, 25f), px(1.9f), cap = StrokeCap.Round)
                    drawLine(phaseColor, pt(53.5f, 22f), pt(50.5f, 25f), px(1.9f), cap = StrokeCap.Round)
                    drawLine(phaseColor, pt(53.5f, 28f), pt(50.5f, 25f), px(1.9f), cap = StrokeCap.Round)
                }
                if (isCoach && isWhistlePose) {
                    // Coach whistle emblem
                    drawCircle(phaseColor, px(3.1f), pt(46.5f, 38.5f), style = Stroke(px(1.8f)))
                    drawLine(phaseColor, pt(39f, 38.5f), pt(44f, 38.5f), px(2.0f), cap = StrokeCap.Round)
                }
                if (isTeaPose) {
                    drawRoundRect(Color(0xFF1F2937), pt(41f, 38.5f), Size(px(11f), px(9f)), CornerRadius(px(2.5f)))
                    drawRoundRect(phaseColor, pt(41f, 38.5f), Size(px(11f), px(9f)), CornerRadius(px(2.5f)), style = Stroke(px(2f)))
                    drawLine(phaseColor, pt(44.8f, 35.5f), pt(44.8f, 31f), px(1.5f), cap = StrokeCap.Round)
                    drawLine(phaseColor, pt(49.2f, 35.5f), pt(49.2f, 31f), px(1.5f), cap = StrokeCap.Round)
                }
                if (isCoffeePose) {
                    val amber = Color(0xFFFBBF24)
                    drawRoundRect(Color(0xFF291B12), pt(40.5f, 38f), Size(px(11.5f), px(9.5f)), CornerRadius(px(2.2f)))
                    drawRoundRect(amber, pt(40.5f, 38f), Size(px(11.5f), px(9.5f)), CornerRadius(px(2.2f)), style = Stroke(px(2f)))
                    drawLine(amber, pt(45.5f, 35f), pt(45.5f, 30f), px(1.7f), cap = StrokeCap.Round)
                    drawLine(phaseColor, pt(14f, 14f), pt(14f, 18f), px(1.8f), cap = StrokeCap.Round)
                    drawLine(phaseColor, pt(12f, 16f), pt(16f, 16f), px(1.8f), cap = StrokeCap.Round)
                }
                if (isSunrisePose) {
                    pathA.reset()
                    pathA.moveTo(px(24f), px(16.5f))
                    pathA.cubicTo(px(25.5f), px(12.2f), px(38.5f), px(12.2f), px(40f), px(16.5f))
                    drawPath(pathA, Color(0x59FBBF24))
                    drawPath(pathA, Color(0xFFFBBF24), style = Stroke(px(1.8f), cap = StrokeCap.Round))
                    drawLine(Color(0xFFFBBF24), pt(32f, 8f), pt(32f, 10.8f), px(1.8f), cap = StrokeCap.Round)
                }
                if (isProteinPose) {
                    drawRoundRect(Color(0xFF18202C), pt(42.5f, 36.5f), Size(px(9f), px(12f)), CornerRadius(px(2.2f)))
                    drawRoundRect(phaseColor, pt(42.5f, 36.5f), Size(px(9f), px(12f)), CornerRadius(px(2.2f)), style = Stroke(px(1.9f)))
                    drawLine(Color(0xFFF4F5F7), pt(41.5f, 36.5f), pt(52.5f, 36.5f), px(2.2f), cap = StrokeCap.Round)
                    drawLine(phaseColor, pt(45f, 34f), pt(49f, 34f), px(2f), cap = StrokeCap.Round)
                }
                if (isSalutePose) {
                    drawLine(phaseColor, pt(44f, 15.5f), pt(48.5f, 11.5f), px(2.2f), cap = StrokeCap.Round)
                    drawLine(phaseColor, pt(48.5f, 11.5f), pt(53f, 15.5f), px(2.2f), cap = StrokeCap.Round)
                }
                if (isSparklePose) {
                    drawLine(phaseColor, pt(14f, 13f), pt(14f, 18f), px(1.9f), cap = StrokeCap.Round)
                    drawLine(phaseColor, pt(11.5f, 15.5f), pt(16.5f, 15.5f), px(1.9f), cap = StrokeCap.Round)
                    drawLine(Color(0xFFFDE68A), pt(50f, 13.5f), pt(50f, 18.5f), px(1.9f), cap = StrokeCap.Round)
                    drawLine(Color(0xFFFDE68A), pt(47.5f, 16f), pt(52.5f, 16f), px(1.9f), cap = StrokeCap.Round)
                }
                if (isBeastPose) {
                    pathA.reset()
                    pathA.moveTo(px(32f), px(7.5f))
                    pathA.cubicTo(px(34.8f), px(11f), px(36.2f), px(13.2f), px(35.4f), px(15.8f))
                    pathA.cubicTo(px(34.8f), px(17.5f), px(33.4f), px(18.4f), px(32f), px(18.4f))
                    pathA.cubicTo(px(30.6f), px(18.4f), px(29.2f), px(17.5f), px(28.6f), px(15.8f))
                    pathA.cubicTo(px(27.8f), px(13.2f), px(29.2f), px(11f), px(32f), px(7.5f))
                    pathA.close()
                    drawPath(pathA, phaseColor.copy(alpha = 0.9f))
                    drawPath(pathA, Color(0xFFFDE68A), style = Stroke(px(1.2f)))
                }
                if (isSweatPose || isHydratePose || isFocusedEyes) {
                    drawCircle(Color(0xFF38BDF8), px(3.2f), pt(50f, 20f))
                    drawCircle(Color(0xFFE0F2FE), px(1f), pt(49f, 18.8f))
                }
                if (isSmirkPose) {
                    drawLine(phaseColor, pt(48f, 13f), pt(48f, 23f), px(1.8f), cap = StrokeCap.Round)
                    drawLine(phaseColor, pt(43f, 18f), pt(53f, 18f), px(1.8f), cap = StrokeCap.Round)
                }
                if (isWhistlePose || isMusicPose) {
                    drawLine(phaseColor, pt(48f, 18f), pt(48f, 11.5f), px(1.9f), cap = StrokeCap.Round)
                    drawLine(phaseColor, pt(48f, 11.5f), pt(53.5f, 10.2f), px(1.9f), cap = StrokeCap.Round)
                    drawCircle(phaseColor, px(1.7f), pt(46.5f, 18.2f))
                }
                if (isDreamPose) {
                    drawCircle(phaseColor.copy(alpha = 0.7f), px(1.3f), pt(43.5f, 21f))
                    drawRoundRect(Color(0xFF1E293B), pt(43f, 10f), Size(px(11f), px(7f)), CornerRadius(px(3.5f)))
                    drawRoundRect(phaseColor, pt(43f, 10f), Size(px(11f), px(7f)), CornerRadius(px(3.5f)), style = Stroke(px(1.5f)))
                }
                if (isMoonlitPose || isYawnPose || isNightChillPose || isStargazePose) {
                    drawCircle(phaseColor, px(3.5f), pt(48f, 15.5f))
                    drawCircle(Color(0xFF121620), px(2.8f), pt(50f, 14f))
                    drawCircle(Color(0xFFE0E7FF), px(1.2f), pt(20f, 14f))
                }
                if (isRechargePose) {
                    drawRoundRect(phaseColor, pt(25f, 10f), Size(px(13f), px(6.8f)), CornerRadius(px(1.8f)), style = Stroke(px(1.6f)))
                    drawRect(phaseColor, pt(27f, 11.8f), Size(px(9f), px(3.2f)))
                }
                if (isWinkPose) {
                    drawLine(phaseColor, pt(49f, 14f), pt(49f, 19f), px(2f), cap = StrokeCap.Round)
                    drawLine(phaseColor, pt(46.5f, 16.5f), pt(51.5f, 16.5f), px(2f), cap = StrokeCap.Round)
                }
                if (isFlexPose) {
                    drawLine(phaseColor, pt(48f, 11f), pt(44.5f, 17.5f), px(2.1f), cap = StrokeCap.Round)
                    drawLine(phaseColor, pt(44.5f, 17.5f), pt(48.5f, 17.5f), px(2.1f), cap = StrokeCap.Round)
                    drawLine(phaseColor, pt(48.5f, 17.5f), pt(45.5f, 23.5f), px(2.1f), cap = StrokeCap.Round)
                }
                if (isStretchPose) {
                    drawLine(phaseColor, pt(32f, 7.5f), pt(32f, 12.5f), px(2.3f), cap = StrokeCap.Round)
                    drawLine(phaseColor, pt(21f, 10.5f), pt(24f, 14.5f), px(2.1f), cap = StrokeCap.Round)
                    drawLine(phaseColor, pt(43f, 10.5f), pt(40f, 14.5f), px(2.1f), cap = StrokeCap.Round)
                }
                if (isSleepPose) {
                    drawLine(phaseColor, pt(44f, 17f), pt(50f, 17f), px(1.9f), cap = StrokeCap.Round)
                    drawLine(phaseColor, pt(50f, 17f), pt(44f, 23f), px(1.9f), cap = StrokeCap.Round)
                    drawLine(phaseColor, pt(44f, 23f), pt(50f, 23f), px(1.9f), cap = StrokeCap.Round)
                }
                if (isZenPose && !isCoach) {
                    drawCircle(phaseColor, px(3.2f), pt(32f, 14f), style = Stroke(px(1.7f)))
                }
                // Extra reaction micro-overlays for Combo Poke, Petting, and Quick Tips
                if (eyeState.reactionKind == MascotReaction.COMBO_EXCITED) {
                    drawLine(phaseColor, pt(12.5f, 13f), pt(12.5f, 18.5f), px(2f), cap = StrokeCap.Round)
                    drawLine(phaseColor, pt(9.8f, 15.8f), pt(15.2f, 15.8f), px(2f), cap = StrokeCap.Round)
                    drawLine(Color(0xFFFDE68A), pt(51.5f, 13f), pt(51.5f, 18.5f), px(2f), cap = StrokeCap.Round)
                    drawLine(Color(0xFFFDE68A), pt(48.8f, 15.8f), pt(54.2f, 15.8f), px(2f), cap = StrokeCap.Round)
                }
                if (eyeState.isPetting || eyeState.reactionKind == MascotReaction.PET_COZY) {
                    if (isCoach) {
                        // Coach shows a composed gold/accent respect star instead of pink cute hearts
                        drawLine(phaseColor, pt(49f, 12.5f), pt(49f, 18.5f), px(2.0f), cap = StrokeCap.Round)
                        drawLine(phaseColor, pt(46f, 15.5f), pt(52f, 15.5f), px(2.0f), cap = StrokeCap.Round)
                    } else {
                        val warmHeart = Color(0xFFFB7185)
                        drawCircle(warmHeart, px(2.1f), pt(47.5f, 15.5f))
                        drawCircle(warmHeart, px(2.1f), pt(51f, 15.5f))
                        pathA.reset()
                        pathA.moveTo(px(45.5f), px(16.5f))
                        pathA.lineTo(px(49.25f), px(20.6f))
                        pathA.lineTo(px(53f), px(16.5f))
                        pathA.close()
                        drawPath(pathA, warmHeart)
                    }
                }
                if (eyeState.reactionKind == MascotReaction.TIP) {
                    drawCircle(Color(0xFFFBBF24), px(2.6f), pt(49.5f, 15.5f))
                    drawLine(Color(0xFFFDE68A), pt(49.5f, 10.5f), pt(49.5f, 12.2f), px(1.6f), cap = StrokeCap.Round)
                    drawLine(Color(0xFFFDE68A), pt(54f, 15.5f), pt(52.4f, 15.5f), px(1.6f), cap = StrokeCap.Round)
                }
            }
            // Foreground curved glass dome specular & rim glint drawn OVER the recessed face Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = this.size.width * 0.5f
                val cy = this.size.height * 0.5f
                val r = this.size.minDimension * 0.5f
                val domeAlpha = when (theme) {
                    UiTheme.FRUTIGER_AERO -> if (tokens.isAeroNight) 0.36f else 0.48f
                    UiTheme.MATERIAL_YOU -> 0.20f
                    UiTheme.AMOLED_STEALTH -> 0.14f
                    UiTheme.GTA_VI -> 0.28f
                    UiTheme.CHRISTMAS_PINE -> 0.28f
                    UiTheme.MATCHDAY_PITCH -> 0.24f
                    UiTheme.STUDIO_SLATE -> 0.12f
                }
                // Upper curved glass crescent highlight
                drawOval(
                    brush = Brush.verticalGradient(
                        0.0f to Color.White.copy(alpha = domeAlpha),
                        0.65f to Color.White.copy(alpha = domeAlpha * 0.18f),
                        1.0f to Color.Transparent
                    ),
                    topLeft = Offset(cx - r * 0.64f, cy - r * 0.88f),
                    size = Size(r * 1.28f, r * 0.46f)
                )
                // Crisp catchlight dot at top-left quadrant
                drawCircle(
                    color = Color.White.copy(alpha = (domeAlpha * 1.15f).coerceAtMost(0.65f)),
                    radius = r * 0.085f,
                    center = Offset(cx - r * 0.38f, cy - r * 0.48f)
                )
                // Subtle lower rim internal caustic reflection arc
                drawArc(
                    color = orbPalette.expressionAccent.copy(alpha = 0.24f),
                    startAngle = 32f,
                    sweepAngle = 116f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 0.84f, cy - r * 0.84f),
                    size = Size(r * 1.68f, r * 1.68f),
                    style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            }

            // Exclusive theme mascot costumes (rendered unclipped atop the sphere, matching its exact breath/bob motion)
            if (theme == UiTheme.CHRISTMAS_PINE || theme == UiTheme.MATCHDAY_PITCH) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    val h = this.size.height
                    when (theme) {
                        UiTheme.CHRISTMAS_PINE -> {
                            // Festive Crimson Santa / Winter Knit Hat crowning the orb above eyebrows
                            pathA.reset()
                            pathA.moveTo(w * 0.16f, h * 0.20f)
                            pathA.cubicTo(
                                w * 0.26f, -h * 0.06f,
                                w * 0.56f, -h * 0.14f,
                                w * 0.78f, -h * 0.02f
                            )
                            pathA.cubicTo(
                                w * 0.87f, h * 0.03f,
                                w * 0.88f, h * 0.11f,
                                w * 0.84f, h * 0.20f
                            )
                            pathA.close()
                            drawPath(
                                path = pathA,
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFFE63946), Color(0xFFB91C1C)),
                                    start = Offset(w * 0.25f, -h * 0.05f),
                                    end = Offset(w * 0.78f, h * 0.20f)
                                )
                            )
                            drawPath(
                                path = pathA,
                                color = Color(0xFFF4C452).copy(alpha = 0.55f),
                                style = Stroke(width = w * 0.022f, join = StrokeJoin.Round)
                            )

                            // Fluffy Snow Trim Band across upper forehead
                            pathB.reset()
                            pathB.moveTo(w * 0.12f, h * 0.21f)
                            pathB.quadraticTo(w * 0.50f, h * 0.13f, w * 0.88f, h * 0.21f)
                            drawPath(
                                path = pathB,
                                color = Color(0xFFEAFBF6),
                                style = Stroke(width = h * 0.105f, cap = StrokeCap.Round)
                            )
                            drawPath(
                                path = pathB,
                                color = Color(0xFFB7E4D8).copy(alpha = 0.75f),
                                style = Stroke(width = h * 0.024f, cap = StrokeCap.Round)
                            )

                            // Fluffy White Pom-Pom + tiny warm gold holly star
                            drawCircle(
                                color = Color(0xFFF7FFFC),
                                radius = w * 0.088f,
                                center = Offset(w * 0.86f, h * 0.03f)
                            )
                            drawCircle(
                                color = Color(0xFFD7F3EC),
                                radius = w * 0.088f,
                                center = Offset(w * 0.86f, h * 0.03f),
                                style = Stroke(width = w * 0.018f)
                            )
                            drawCircle(
                                color = Color(0xFFF4C452),
                                radius = w * 0.034f,
                                center = Offset(w * 0.72f, h * 0.16f)
                            )
                        }
                        UiTheme.MATCHDAY_PITCH -> {
                            // Sleek Stadium Night Athletic Sweatband + Glowing Hex Crest above eyebrows
                            pathA.reset()
                            pathA.moveTo(w * 0.13f, h * 0.21f)
                            pathA.quadraticTo(w * 0.50f, h * 0.135f, w * 0.87f, h * 0.21f)
                            drawPath(
                                path = pathA,
                                color = Color(0xFF0A2029),
                                style = Stroke(width = h * 0.10f, cap = StrokeCap.Round)
                            )
                            // Upper Neon-Green Trim
                            pathB.reset()
                            pathB.moveTo(w * 0.15f, h * 0.175f)
                            pathB.quadraticTo(w * 0.50f, h * 0.105f, w * 0.85f, h * 0.175f)
                            drawPath(
                                path = pathB,
                                color = Color(0xFF22FF7A),
                                style = Stroke(width = h * 0.024f, cap = StrokeCap.Round)
                            )
                            // Lower Tactical Cyan Trim
                            pathB.reset()
                            pathB.moveTo(w * 0.15f, h * 0.242f)
                            pathB.quadraticTo(w * 0.50f, h * 0.172f, w * 0.85f, h * 0.242f)
                            drawPath(
                                path = pathB,
                                color = Color(0xFF00E5FF),
                                style = Stroke(width = h * 0.020f, cap = StrokeCap.Round)
                            )
                            // Central Forehead Pitch Shield Emblem
                            val emblemCx = w * 0.50f
                            val emblemCy = h * 0.172f
                            val er = w * 0.068f
                            pathA.reset()
                            pathA.moveTo(emblemCx, emblemCy - er)
                            pathA.lineTo(emblemCx + er * 0.9f, emblemCy - er * 0.25f)
                            pathA.lineTo(emblemCx + er * 0.65f, emblemCy + er * 0.85f)
                            pathA.lineTo(emblemCx, emblemCy + er * 1.1f)
                            pathA.lineTo(emblemCx - er * 0.65f, emblemCy + er * 0.85f)
                            pathA.lineTo(emblemCx - er * 0.9f, emblemCy - er * 0.25f)
                            pathA.close()
                            drawPath(pathA, color = Color(0xFF081A22))
                            drawPath(
                                pathA,
                                brush = Brush.linearGradient(listOf(Color(0xFF22FF7A), Color(0xFF00E5FF))),
                                style = Stroke(width = w * 0.024f, join = StrokeJoin.Round)
                            )
                            drawCircle(
                                color = Color(0xFF22FF7A),
                                radius = er * 0.34f,
                                center = Offset(emblemCx, emblemCy + er * 0.15f)
                            )
                        }
                        else -> Unit
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TodayMascot(
    mascot: MascotUiState,
    eyeStateFlow: StateFlow<MascotEyeState>,
    voiceEnabled: Boolean,
    isVoiceSpeaking: Boolean = false,
    orbVisibleAlpha: () -> Float = { 1f },
    orbAnimActive: Boolean = true,
    orbAnimActiveProvider: (() -> Boolean)? = null,
    hideForTutorial: Boolean = false,
    homeOrbBoundsHolder: OrbBoundsHolder? = null,
    landingPulseTick: Int = 0,
    landingPulseTickState: State<Int>? = null,
    onSpeechRevealFinished: (Int) -> Unit = {},
    onTapMascot: () -> Unit,
    onPetMascot: () -> Unit = {},
    onReplayVoice: () -> Unit,
    compact: Boolean = false,
    bentoTile: Boolean = false,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val orbPalette = remember(tokens.uiTheme, tokens.timePhase, tokens.accentColor, tokens.palette, tokens.isLightTheme) {
        resolveMascotOrbPalette(
            theme = tokens.uiTheme,
            phase = tokens.timePhase,
            accentColor = tokens.accentColor,
            palette = tokens.palette,
            isLightTheme = tokens.isLightTheme
        )
    }
    val phaseColor = orbPalette.cardAccent
    val noAnim = tokens.performance.noAnimations
    val tabActive = LocalTabActive.current
    val effectiveLandingTick = landingPulseTickState?.value ?: landingPulseTick
    val currentOnSpeechRevealFinished by rememberUpdatedState(onSpeechRevealFinished)

    val landScaleX = remember { Animatable(1f) }
    val landScaleY = remember { Animatable(1f) }
    val landOffsetY = remember { Animatable(0f) }
    val landRingProgress = remember { Animatable(0f) }
    LaunchedEffect(effectiveLandingTick, noAnim) {
        if (effectiveLandingTick <= 0 || noAnim) {
            landScaleX.snapTo(1f)
            landScaleY.snapTo(1f)
            landOffsetY.snapTo(0f)
            landRingProgress.snapTo(0f)
            return@LaunchedEffect
        }
        launch {
            landScaleX.snapTo(1.13f)
            landScaleX.animateTo(1f, spring(dampingRatio = 0.50f, stiffness = 520f))
        }
        launch {
            landScaleY.snapTo(0.88f)
            landScaleY.animateTo(1f, spring(dampingRatio = 0.50f, stiffness = 520f))
        }
        launch {
            landOffsetY.snapTo(2.5f)
            landOffsetY.animateTo(0f, spring(dampingRatio = 0.54f, stiffness = 520f))
        }
        launch {
            landRingProgress.snapTo(0f)
            landRingProgress.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
            landRingProgress.snapTo(0f)
        }
    }

    // Smooth fade-out old line -> sequential per-letter fade-in reveal (no cursor, no pause indicator)
    val featherChars = 2.8f
    var displayedLine by remember { mutableStateOf(mascot.activeLine) }
    var lastRevealedEventId by remember { mutableIntStateOf(0) }
    val textAlphaAnim = remember { Animatable(1f) }
    val headlineRevealAnim = remember { Animatable(mascot.activeLine.headline.length + featherChars) }
    val sublineRevealAnim = remember { Animatable(mascot.activeLine.subline.length + featherChars) }
    var isRevealingSpeech by remember { mutableStateOf(false) }

    LaunchedEffect(mascot.speechEventId, tabActive, hideForTutorial, noAnim) {
        val nextLine = mascot.activeLine
        val eventId = mascot.speechEventId
        val activeHere = tabActive && !hideForTutorial && orbVisibleAlpha() > 0.15f
        if (!activeHere || eventId <= 0) {
            displayedLine = nextLine
            lastRevealedEventId = eventId
            headlineRevealAnim.snapTo(nextLine.headline.length + featherChars)
            sublineRevealAnim.snapTo(nextLine.subline.length + featherChars)
            textAlphaAnim.snapTo(1f)
            isRevealingSpeech = false
            return@LaunchedEffect
        }
        if (noAnim) {
            val isNewEvent = eventId != lastRevealedEventId
            displayedLine = nextLine
            lastRevealedEventId = eventId
            headlineRevealAnim.snapTo(nextLine.headline.length + featherChars)
            sublineRevealAnim.snapTo(nextLine.subline.length + featherChars)
            textAlphaAnim.snapTo(1f)
            isRevealingSpeech = false
            if (isNewEvent) {
                currentOnSpeechRevealFinished(eventId)
            }
            return@LaunchedEffect
        }
        if (eventId != lastRevealedEventId || displayedLine != nextLine) {
            isRevealingSpeech = true
            if (lastRevealedEventId != 0) {
                textAlphaAnim.animateTo(0f, tween(durationMillis = 115, easing = FastOutSlowInEasing))
            }
            displayedLine = nextLine
            headlineRevealAnim.snapTo(0f)
            sublineRevealAnim.snapTo(0f)
            textAlphaAnim.snapTo(1f)

            val hLen = nextLine.headline.length
            if (hLen > 0) {
                headlineRevealAnim.animateTo(
                    targetValue = hLen + featherChars,
                    animationSpec = tween(durationMillis = (hLen * 16).coerceAtLeast(120), easing = LinearEasing)
                )
            }
            val sLen = nextLine.subline.length
            if (sLen > 0) {
                delay(36L)
                sublineRevealAnim.animateTo(
                    targetValue = sLen + featherChars,
                    animationSpec = tween(durationMillis = (sLen * 11).coerceAtLeast(110), easing = LinearEasing)
                )
            }
            lastRevealedEventId = eventId
            isRevealingSpeech = false
            currentOnSpeechRevealFinished(eventId)
        } else {
            headlineRevealAnim.snapTo(nextLine.headline.length + featherChars)
            sublineRevealAnim.snapTo(nextLine.subline.length + featherChars)
            textAlphaAnim.snapTo(1f)
            isRevealingSpeech = false
        }
    }

    val mascotIsTalking = (isRevealingSpeech || (isVoiceSpeaking && orbVisibleAlpha() > 0.15f)) && !hideForTutorial

    val orbSize = when {
        bentoTile -> 38.dp
        compact -> 44.dp
        else -> 52.dp
    }
    val cardRadius = if (tokens.isBoxyTheme) {
        tokens.cardRadius
    } else if (compact || bentoTile) {
        (tokens.cardRadius * 0.88f).coerceAtLeast(14.dp)
    } else {
        tokens.bubbleRadius
    }

    var orbCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val tabSettled = LocalTabSettled.current
    LaunchedEffect(tabSettled) {
        val coords = orbCoords
        if (tabSettled && coords != null && coords.isAttached) {
            val rect = coords.boundsInRoot()
            if (rect.width > 10f) {
                homeOrbBoundsHolder?.rect = rect
            }
        }
    }

    val orbContent: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .size(orbSize)
                .onGloballyPositioned { coords ->
                    orbCoords = coords
                    if (coords.isAttached) {
                        val rect = coords.boundsInRoot()
                        if (rect.width > 10f) {
                            homeOrbBoundsHolder?.rect = rect
                        }
                    }
                }
                .graphicsLayer {
                    alpha = orbVisibleAlpha()
                    scaleX = landScaleX.value
                    scaleY = landScaleY.value
                    translationY = landOffsetY.value * density
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = landRingProgress.value
                if (p > 0.01f && p < 0.99f) {
                    val fade = (1f - p).coerceIn(0f, 1f)
                    val radius = (this.size.minDimension * 0.5f) * lerp(0.84f, 1.32f, p)
                    drawCircle(
                        color = phaseColor.copy(alpha = fade * 0.72f),
                        radius = radius,
                        center = Offset(this.size.width * 0.5f, this.size.height * 0.5f),
                        style = Stroke(width = 2.2.dp.toPx() * fade)
                    )
                }
            }
            MascotOrbFace(
                mascot = mascot,
                eyeStateFlow = eyeStateFlow,
                size = orbSize,
                animActive = orbAnimActiveProvider?.invoke() ?: orbAnimActive,
                isTalking = mascotIsTalking
            )
        }
    }

    val shownHeadline = buildPerLetterFadeText(
        source = displayedLine.headline,
        revealCursor = headlineRevealAnim.value,
        baseColor = tokens.palette.onSurface,
        featherWidth = featherChars
    )
    val shownSubline = buildPerLetterFadeText(
        source = displayedLine.subline,
        revealCursor = sublineRevealAnim.value,
        baseColor = tokens.mutedTextColor,
        featherWidth = featherChars
    )

    val containerModifier = modifier
        .fillMaxWidth()
        .graphicsLayer { alpha = if (hideForTutorial) 0f else 1f }
        .tactilePress(pressedScale = 0.985f, disabledByPerf = noAnim || hideForTutorial)
        .ironGlassSurface(
            tokens = tokens,
            subtle = compact || bentoTile,
            elevated = !compact && !bentoTile,
            ambientGlowColor = if (tokens.performance.noAmbientGlow) null else phaseColor,
            borderOverride = phaseColor.copy(alpha = if (tokens.isLightTheme) 0.40f else 0.34f),
            radiusOverride = cardRadius
        )
        .combinedClickable(
            enabled = !hideForTutorial,
            onClick = onTapMascot,
            onLongClick = onPetMascot
        )

    if (bentoTile) {
        Column(
            modifier = containerModifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                orbContent()
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = if (mascot.personality == MascotPersonality.COACH) "COACH" else "PULSE",
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.85.sp,
                        color = phaseColor,
                        maxLines = 1
                    )
                    Text(
                        text = if (mascot.personality == MascotPersonality.COACH) {
                            tokens.lang.t("FOKUS", "FOCUS")
                        } else {
                            tokens.lang.t("AKTIF", "READY")
                        },
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = tokens.mutedTextColor,
                        maxLines = 1
                    )
                }
                if (voiceEnabled) {
                    IconButton(
                        onClick = { onReplayVoice() },
                        modifier = Modifier
                            .size(48.dp)
                            .tactilePress(disabledByPerf = tokens.performance.noAnimations)
                            .testTag("mascot_replay_voice_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(tokens.adaptiveCircleOrBoxShape())
                                .background(phaseColor.copy(alpha = 0.13f))
                                .border(0.9.dp, phaseColor.copy(alpha = 0.34f), tokens.adaptiveCircleOrBoxShape()),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                icon = IronPulseIcon.VOLUME,
                                contentDescription = "Speak mascot line",
                                tint = phaseColor,
                                size = 14.dp
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .graphicsLayer { alpha = textAlphaAnim.value },
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = shownHeadline,
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurface,
                    lineHeight = 16.5.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("mascot_speech_headline")
                )
                if (displayedLine.subline.isNotEmpty() && (shownSubline.isNotEmpty() || !isRevealingSpeech)) {
                    Text(
                        text = shownSubline,
                        fontFamily = tokens.fontPack.bodyFont,
                        fontSize = 11.sp,
                        color = tokens.mutedTextColor,
                        lineHeight = 14.5.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("mascot_speech_subline")
                    )
                }
            }
        }
    } else {
        Row(
            modifier = containerModifier.padding(
                horizontal = if (compact) 12.dp else 14.dp,
                vertical = if (compact) 9.dp else 12.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 12.dp)
        ) {
            orbContent()

            Column(
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer { alpha = textAlphaAnim.value }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (mascot.personality == MascotPersonality.COACH) {
                            tokens.lang.t("COACH · FOKUS", "COACH · FOCUS")
                        } else {
                            tokens.lang.t("PULSE · PENDAMPING", "PULSE · COMPANION")
                        },
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = if (compact) 9.sp else 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.85.sp,
                        color = phaseColor
                    )
                }
                Spacer(modifier = Modifier.height(if (compact) 1.dp else 2.dp))
                Text(
                    text = shownHeadline,
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = if (compact) 13.5.sp else 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurface,
                    lineHeight = if (compact) 17.5.sp else 19.sp,
                    maxLines = if (compact) 2 else Int.MAX_VALUE,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("mascot_speech_headline")
                )
                if (displayedLine.subline.isNotEmpty() && (shownSubline.isNotEmpty() || !isRevealingSpeech)) {
                    Spacer(modifier = Modifier.height(if (compact) 2.dp else 3.dp))
                    Text(
                        text = shownSubline,
                        fontFamily = tokens.fontPack.bodyFont,
                        fontSize = if (compact) 11.5.sp else 12.sp,
                        color = tokens.mutedTextColor,
                        lineHeight = if (compact) 15.sp else 16.5.sp,
                        maxLines = if (compact) 2 else Int.MAX_VALUE,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("mascot_speech_subline")
                    )
                }
            }

            if (voiceEnabled) {
                IconButton(
                    onClick = { onReplayVoice() },
                    modifier = Modifier
                        .size(48.dp)
                        .tactilePress(disabledByPerf = tokens.performance.noAnimations)
                        .testTag("mascot_replay_voice_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (compact) 30.dp else 34.dp)
                            .clip(tokens.adaptiveCircleOrBoxShape())
                            .background(phaseColor.copy(alpha = 0.13f))
                            .border(0.9.dp, phaseColor.copy(alpha = 0.34f), tokens.adaptiveCircleOrBoxShape()),
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            icon = IronPulseIcon.VOLUME,
                            contentDescription = "Speak mascot line",
                            tint = phaseColor,
                            size = if (compact) 15.dp else 16.dp
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FloatingMascotDock(
    mascot: MascotUiState,
    eyeStateFlow: StateFlow<MascotEyeState>,
    isVoiceSpeaking: Boolean = false,
    anchorSideRight: Boolean,
    anchorYRatio: Float,
    shouldFloat: Boolean,
    morphProgressState: State<Float>,
    homeOrbBoundsHolder: OrbBoundsHolder,
    animActive: Boolean = true,
    onSpeechRevealFinished: (Int) -> Unit = {},
    onTapOrb: () -> Unit,
    onPetOrb: () -> Unit = {},
    onSaveAnchor: (sideRight: Boolean, yRatio: Float) -> Unit
) {
    val isDockActive by remember(shouldFloat) {
        derivedStateOf { shouldFloat || morphProgressState.value > 0.01f }
    }
    if (!isDockActive) return

    val tokens = LocalIronPulseTokens.current
    val noAnim = tokens.performance.noAnimations
    val density = LocalDensity.current
    val currentOnSpeechRevealFinished by rememberUpdatedState(onSpeechRevealFinished)
    val phaseColor = remember(tokens.uiTheme, tokens.timePhase, tokens.accentColor, tokens.palette, tokens.isLightTheme) {
        resolveMascotOrbPalette(
            theme = tokens.uiTheme,
            phase = tokens.timePhase,
            accentColor = tokens.accentColor,
            palette = tokens.palette,
            isLightTheme = tokens.isLightTheme
        ).cardAccent
    }

    var bubbleOpen by remember { mutableStateOf(false) }
    val dockOriginHolder = remember { DockOriginHolder() }

    androidx.compose.runtime.SideEffect {
        if (!shouldFloat && bubbleOpen) {
            bubbleOpen = false
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                if (coords.isAttached) {
                    dockOriginHolder.origin = coords.positionInRoot()
                }
            }
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val orbSizePx = with(density) { 56.dp.toPx() }
        val marginPx = with(density) { 14.dp.toPx() }
        val topSafePx = with(density) { 80.dp.toPx() }
        val bottomSafePx = with(density) { 110.dp.toPx() }
        val isReturning = !shouldFloat
        val arcLoftPx = with(density) { (if (isReturning) 56.dp else 28.dp).toPx() }

        val targetX = if (anchorSideRight) (widthPx - orbSizePx - marginPx) else marginPx
        val targetY = (heightPx * anchorYRatio).coerceIn(topSafePx, (heightPx - orbSizePx - bottomSafePx).coerceAtLeast(topSafePx))

        var dragging by remember { mutableStateOf(false) }
        var dragX by remember(targetX, dragging) { mutableFloatStateOf(targetX) }
        var dragY by remember(targetY, dragging) { mutableFloatStateOf(targetY) }

        val edgeDisplayXState = animateFloatAsState(
            targetValue = if (dragging) dragX else targetX,
            animationSpec = if (dragging || noAnim) tween(0) else IronPulseMotion.OrbSnapSpring,
            label = "orbX"
        )
        val edgeDisplayYState = animateFloatAsState(
            targetValue = if (dragging) dragY else targetY,
            animationSpec = if (dragging || noAnim) tween(0) else IronPulseMotion.OrbSnapSpring,
            label = "orbY"
        )
        val dragScaleState = animateFloatAsState(
            targetValue = if (dragging && !noAnim) 1.09f else 1f,
            animationSpec = IronPulseMotion.OrbSnapSpring,
            label = "orbDragScale"
        )

        val bubbleW = with(density) { 252.dp.toPx() }
        var measuredBubbleH by remember { mutableIntStateOf(with(density) { 92.dp.toPx().toInt() }) }
        val bubbleVisible by remember(shouldFloat) {
            derivedStateOf { bubbleOpen && shouldFloat && !dragging && morphProgressState.value > 0.72f }
        }
        val orbInteractive by remember(shouldFloat) {
            derivedStateOf { shouldFloat && morphProgressState.value > 0.4f }
        }
        val bubbleOrigin = remember(anchorSideRight) {
            TransformOrigin(pivotFractionX = if (anchorSideRight) 1f else 0f, pivotFractionY = 0.5f)
        }

        // Smooth fade-out old line -> sequential per-letter fade-in reveal for FloatingMascotDock bubble + voice handoff
        val bubbleFeatherChars = 2.8f
        var displayedBubbleLine by remember { mutableStateOf(mascot.activeLine) }
        var lastRevealedBubbleEventId by remember { mutableIntStateOf(mascot.speechEventId) }
        val bubbleTextAlphaAnim = remember { Animatable(1f) }
        val bubbleHeadlineRevealAnim = remember { Animatable(mascot.activeLine.headline.length + bubbleFeatherChars) }
        val bubbleSublineRevealAnim = remember { Animatable(mascot.activeLine.subline.length + bubbleFeatherChars) }
        var isRevealingBubble by remember { mutableStateOf(false) }
        LaunchedEffect(mascot.speechEventId, bubbleVisible, shouldFloat, noAnim) {
            val nextLine = mascot.activeLine
            val eventId = mascot.speechEventId
            if (!shouldFloat || eventId <= 0) {
                displayedBubbleLine = nextLine
                lastRevealedBubbleEventId = eventId
                bubbleHeadlineRevealAnim.snapTo(nextLine.headline.length + bubbleFeatherChars)
                bubbleSublineRevealAnim.snapTo(nextLine.subline.length + bubbleFeatherChars)
                bubbleTextAlphaAnim.snapTo(1f)
                isRevealingBubble = false
                return@LaunchedEffect
            }
            if (!bubbleVisible) {
                displayedBubbleLine = nextLine
                lastRevealedBubbleEventId = eventId
                bubbleHeadlineRevealAnim.snapTo(nextLine.headline.length + bubbleFeatherChars)
                bubbleSublineRevealAnim.snapTo(nextLine.subline.length + bubbleFeatherChars)
                bubbleTextAlphaAnim.snapTo(1f)
                if (mascot.shouldSpeakAfterReveal) {
                    if (!noAnim) {
                        isRevealingBubble = true
                        delay(200L)
                        isRevealingBubble = false
                    }
                    currentOnSpeechRevealFinished(eventId)
                } else {
                    isRevealingBubble = false
                }
                return@LaunchedEffect
            }
            if (noAnim) {
                displayedBubbleLine = nextLine
                lastRevealedBubbleEventId = eventId
                bubbleHeadlineRevealAnim.snapTo(nextLine.headline.length + bubbleFeatherChars)
                bubbleSublineRevealAnim.snapTo(nextLine.subline.length + bubbleFeatherChars)
                bubbleTextAlphaAnim.snapTo(1f)
                isRevealingBubble = false
                currentOnSpeechRevealFinished(eventId)
                return@LaunchedEffect
            }
            if (eventId != lastRevealedBubbleEventId || displayedBubbleLine != nextLine) {
                isRevealingBubble = true
                bubbleTextAlphaAnim.animateTo(0f, tween(durationMillis = 115, easing = FastOutSlowInEasing))
                displayedBubbleLine = nextLine
                bubbleHeadlineRevealAnim.snapTo(0f)
                bubbleSublineRevealAnim.snapTo(0f)
                bubbleTextAlphaAnim.snapTo(1f)

                val hLen = nextLine.headline.length
                if (hLen > 0) {
                    bubbleHeadlineRevealAnim.animateTo(
                        targetValue = hLen + bubbleFeatherChars,
                        animationSpec = tween(durationMillis = (hLen * 16).coerceAtLeast(120), easing = LinearEasing)
                    )
                }
                val sLen = nextLine.subline.length
                if (sLen > 0) {
                    delay(36L)
                    bubbleSublineRevealAnim.animateTo(
                        targetValue = sLen + bubbleFeatherChars,
                        animationSpec = tween(durationMillis = (sLen * 11).coerceAtLeast(110), easing = LinearEasing)
                    )
                }
                lastRevealedBubbleEventId = eventId
                isRevealingBubble = false
                currentOnSpeechRevealFinished(eventId)
            } else {
                bubbleHeadlineRevealAnim.snapTo(nextLine.headline.length + bubbleFeatherChars)
                bubbleSublineRevealAnim.snapTo(nextLine.subline.length + bubbleFeatherChars)
                bubbleTextAlphaAnim.snapTo(1f)
                isRevealingBubble = false
            }
        }

        fun computeBezierControlX(p0x: Float, p1x: Float): Float {
            val midX = (p0x + p1x) * 0.5f
            val centerX = (widthPx - orbSizePx) * 0.48f
            return lerp(midX, centerX, if (isReturning) 0.40f else 0.18f)
                .coerceIn(marginPx, (widthPx - orbSizePx - marginPx).coerceAtLeast(marginPx))
        }

        fun computeBezierControlY(p0y: Float, p1y: Float): Float {
            return (minOf(p0y, p1y) - arcLoftPx).coerceAtLeast(topSafePx * 0.35f)
        }

        fun computeOrbX(): Float {
            val edgeX = edgeDisplayXState.value
            if (dragging) return edgeX
            val bounds = homeOrbBoundsHolder.rect
            val hasBounds = bounds != null && !bounds.isEmpty && bounds.width > 10f
            if (!hasBounds) return edgeX
            val t = morphProgressState.value.coerceIn(0f, 1f)
            val p0x = bounds!!.left - dockOriginHolder.origin.x
            if (noAnim) return lerp(p0x, edgeX, t)
            val ctrlX = computeBezierControlX(p0x, edgeX)
            val invT = 1f - t
            return invT * invT * p0x + 2f * invT * t * ctrlX + t * t * edgeX
        }

        fun computeOrbY(): Float {
            val edgeY = edgeDisplayYState.value
            if (dragging) return edgeY
            val bounds = homeOrbBoundsHolder.rect
            val hasBounds = bounds != null && !bounds.isEmpty && bounds.width > 10f
            if (!hasBounds) return edgeY
            val t = morphProgressState.value.coerceIn(0f, 1f)
            val p0y = bounds!!.top - dockOriginHolder.origin.y
            if (noAnim) return lerp(p0y, edgeY, t)
            val ctrlY = computeBezierControlY(p0y, edgeY)
            val invT = 1f - t
            return invT * invT * p0y + 2f * invT * t * ctrlY + t * t * edgeY
        }

        fun computeBankDeg(): Float {
            if (noAnim || dragging) return 0f
            val bounds = homeOrbBoundsHolder.rect
            val hasBounds = bounds != null && !bounds.isEmpty && bounds.width > 10f
            if (!hasBounds) return 0f
            val t = morphProgressState.value.coerceIn(0f, 1f)
            val p0x = bounds!!.left - dockOriginHolder.origin.x
            val p1x = edgeDisplayXState.value
            val ctrlX = computeBezierControlX(p0x, p1x)
            val invT = 1f - t
            val tangentX = 2f * invT * (ctrlX - p0x) + 2f * t * (p1x - ctrlX)
            val travelDx = if (isReturning) -tangentX else tangentX
            val envelope = sin(t * PI).toFloat().coerceIn(0f, 1f)
            val bankNorm = (travelDx / (widthPx * 0.52f).coerceAtLeast(1f)).coerceIn(-1f, 1f)
            return bankNorm * 16f * envelope
        }

        // Anchored, crisp spring speech bubble next to floating orb
        AnimatedVisibility(
            visible = bubbleVisible,
            enter = if (noAnim) {
                EnterTransition.None
            } else {
                fadeIn(tween(120)) +
                    scaleIn(animationSpec = IronPulseMotion.BubbleSpring, initialScale = 0.78f, transformOrigin = bubbleOrigin) +
                    slideInHorizontally(tween(130)) { if (anchorSideRight) 14 else -14 }
            },
            exit = if (noAnim) {
                ExitTransition.None
            } else {
                fadeOut(tween(90)) +
                    scaleOut(animationSpec = tween(95), targetScale = 0.82f, transformOrigin = bubbleOrigin) +
                    slideOutHorizontally(tween(90)) { if (anchorSideRight) 12 else -12 }
            },
            modifier = Modifier.graphicsLayer {
                val orbX = computeOrbX()
                val orbY = computeOrbY()
                val bx = if (anchorSideRight) {
                    (orbX - bubbleW - 10f).coerceAtLeast(marginPx)
                } else {
                    (orbX + orbSizePx + 10f).coerceAtMost((widthPx - bubbleW - marginPx).coerceAtLeast(marginPx))
                }
                val centeredBy = orbY + (orbSizePx - measuredBubbleH.toFloat()) * 0.5f
                val maxBy = (heightPx - measuredBubbleH.toFloat() - bottomSafePx).coerceAtLeast(topSafePx)
                translationX = bx
                translationY = centeredBy.coerceIn(topSafePx, maxBy)
            }
        ) {
            Column(
                modifier = Modifier
                    .widthIn(min = 200.dp, max = 252.dp)
                    .onSizeChanged { measuredBubbleH = it.height }
                    .ironGlassSurface(
                        tokens = tokens,
                        elevated = true,
                        ambientGlowColor = if (tokens.performance.noAmbientGlow) null else phaseColor,
                        borderOverride = phaseColor.copy(alpha = 0.48f),
                        radiusOverride = tokens.bubbleRadius
                    )
                    .then(if (noAnim) Modifier else Modifier.animateContentSize(IronPulseMotion.BubbleSizeSpring))
                    .padding(13.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer { alpha = bubbleTextAlphaAnim.value }
                    ) {
                        val shownBubbleHeadline = buildPerLetterFadeText(
                            source = displayedBubbleLine.headline,
                            revealCursor = bubbleHeadlineRevealAnim.value,
                            baseColor = tokens.palette.onSurface,
                            featherWidth = bubbleFeatherChars
                        )
                        val shownBubbleSubline = buildPerLetterFadeText(
                            source = displayedBubbleLine.subline,
                            revealCursor = bubbleSublineRevealAnim.value,
                            baseColor = tokens.mutedTextColor,
                            featherWidth = bubbleFeatherChars
                        )
                        Text(
                            text = shownBubbleHeadline,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.palette.onSurface,
                            lineHeight = 17.sp
                        )
                        if (displayedBubbleLine.subline.isNotEmpty() && (shownBubbleSubline.isNotEmpty() || !isRevealingBubble)) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = shownBubbleSubline,
                                fontSize = 11.5.sp,
                                lineHeight = 15.5.sp,
                                color = tokens.mutedTextColor
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .size(32.dp)
                            .clip(tokens.adaptiveCircleOrBoxShape())
                            .clickable { bubbleOpen = false },
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            icon = IronPulseIcon.CLOSE,
                            contentDescription = "Tutup",
                            tint = tokens.mutedTextColor,
                            size = 18.dp
                        )
                    }
                }
            }
        }

        // Draggable Floating Orb (GPU Bezier arc + centered banking tilt + velocity snap)
        Box(
            modifier = Modifier
                .graphicsLayer {
                    val t = morphProgressState.value.coerceIn(0f, 1f)
                    val bounds = homeOrbBoundsHolder.rect
                    val hasBounds = bounds != null && !bounds.isEmpty && bounds.width > 10f
                    val homeScale = if (hasBounds) (bounds!!.width / orbSizePx).coerceIn(0.85f, 1.35f) else 0.72f
                    val envelope = sin(t * PI).toFloat().coerceIn(0f, 1f)
                    val arcLiftScale = if (noAnim || dragging || !hasBounds) 1f else (1f + 0.10f * envelope)
                    val scale = lerp(homeScale, dragScaleState.value, t) * arcLiftScale
                    val flightStretchX = if (noAnim || dragging || !hasBounds) 1f else (1f - 0.045f * envelope)
                    val flightStretchY = if (noAnim || dragging || !hasBounds) 1f else (1f + 0.075f * envelope)
                    translationX = computeOrbX()
                    translationY = computeOrbY()
                    scaleX = scale * flightStretchX
                    scaleY = scale * flightStretchY
                    alpha = if (hasBounds) 1f else t.coerceIn(0f, 1f)
                    transformOrigin = TransformOrigin(0f, 0f)
                }
                .size(56.dp)
                .tactilePress(pressedScale = 0.92f, disabledByPerf = noAnim || !shouldFloat)
                .then(
                    if (orbInteractive) {
                        Modifier
                            .pointerInput(widthPx, heightPx) {
                                val velocityTracker = VelocityTracker()
                                detectDragGestures(
                                    onDragStart = {
                                        dragging = true
                                        bubbleOpen = false
                                        velocityTracker.resetTracking()
                                    },
                                    onDragEnd = {
                                        dragging = false
                                        val velocity = velocityTracker.calculateVelocity()
                                        val projectedX = dragX + velocity.x * 0.16f + orbSizePx / 2f
                                        val projectedY = (dragY + velocity.y * 0.10f)
                                            .coerceIn(topSafePx, (heightPx - orbSizePx - bottomSafePx).coerceAtLeast(topSafePx))
                                        val snapRight = projectedX >= widthPx / 2f
                                        val yRatio = (projectedY / heightPx).coerceIn(0.14f, 0.82f)
                                        onSaveAnchor(snapRight, yRatio)
                                    },
                                    onDragCancel = { dragging = false },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        velocityTracker.addPosition(change.uptimeMillis, change.position)
                                        dragX = (dragX + dragAmount.x).coerceIn(marginPx, (widthPx - orbSizePx - marginPx).coerceAtLeast(marginPx))
                                        dragY = (dragY + dragAmount.y).coerceIn(topSafePx, (heightPx - orbSizePx - bottomSafePx).coerceAtLeast(topSafePx))
                                    }
                                )
                            }
                            .combinedClickable(
                                onClick = {
                                    bubbleOpen = true
                                    onTapOrb()
                                },
                                onLongClick = {
                                    onPetOrb()
                                    bubbleOpen = true
                                }
                            )
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier.graphicsLayer {
                    rotationZ = computeBankDeg()
                },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(56.dp)) {
                    val t = morphProgressState.value.coerceIn(0f, 1f)
                    val envelope = sin(t * PI).toFloat().coerceIn(0f, 1f)
                    if (!noAnim && !dragging && envelope > 0.04f) {
                        val safeR = this.size.minDimension * 0.48f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    phaseColor.copy(alpha = 0.26f * envelope),
                                    Color.Transparent
                                ),
                                center = Offset(this.size.width * 0.5f, this.size.height * 0.5f),
                                radius = safeR
                            ),
                            radius = safeR,
                            center = Offset(this.size.width * 0.5f, this.size.height * 0.5f)
                        )
                    }
                }
                MascotOrbFace(
                    mascot = mascot,
                    eyeStateFlow = eyeStateFlow,
                    size = 54.dp,
                    animActive = animActive,
                    isTalking = isRevealingBubble || (isVoiceSpeaking && shouldFloat),
                    showGroundShadow = false
                )
            }
        }
    }
}

internal fun buildPerLetterFadeText(
    source: String,
    revealCursor: Float,
    baseColor: Color,
    featherWidth: Float = 2.8f
): AnnotatedString {
    if (source.isEmpty()) return AnnotatedString("")
    val count = ceil(revealCursor.toDouble()).toInt().coerceIn(0, source.length)
    if (count == 0) return AnnotatedString("")
    if (revealCursor >= source.length + featherWidth) {
        return AnnotatedString(source)
    }
    return buildAnnotatedString {
        for (i in 0 until count) {
            val charAlpha = ((revealCursor - i) / featherWidth).coerceIn(0.04f, 1f)
            withStyle(SpanStyle(color = baseColor.copy(alpha = baseColor.alpha * charAlpha))) {
                append(source[i])
            }
        }
    }
}
