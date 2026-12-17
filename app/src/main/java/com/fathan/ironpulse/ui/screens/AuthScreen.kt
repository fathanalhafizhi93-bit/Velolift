package com.fathan.ironpulse.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.MascotExpression
import com.fathan.ironpulse.model.MascotMood
import com.fathan.ironpulse.model.MascotSpeechLine
import com.fathan.ironpulse.model.TimePhasePose
import com.fathan.ironpulse.ui.components.AuthAutoFeatureShowcasePane
import com.fathan.ironpulse.ui.components.AuthKineticStatusBadge
import com.fathan.ironpulse.ui.components.AuthLivingAuraBackdrop
import com.fathan.ironpulse.ui.components.AuthMascotMotionStage
import com.fathan.ironpulse.ui.components.GpuSheenOverlay
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.IronPulseMotion
import com.fathan.ironpulse.ui.components.ThemeBrandLockup
import com.fathan.ironpulse.ui.components.ThemedIcon
import com.fathan.ironpulse.ui.components.authFloatingMotion
import com.fathan.ironpulse.ui.components.authStaggeredFloatReveal
import com.fathan.ironpulse.ui.components.tactilePress
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseOutlinedButton
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.theme.ironTonalControl
import com.fathan.ironpulse.ui.viewmodel.GymViewModel
import com.fathan.ironpulse.ui.viewmodel.MascotEyeState
import com.fathan.ironpulse.ui.viewmodel.MascotUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun AuthScreen(
    authLoading: Boolean,
    authError: String?,
    onSelectLang: (AppLanguage) -> Unit,
    onSignInClick: () -> Unit,
    onUseLocalStorageClick: () -> Unit = {},
    mascot: MascotUiState? = null,
    mascotEyeFlow: StateFlow<MascotEyeState>? = null
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val noGlow = tokens.performance.noAmbientGlow

    var mascotTapCount by remember { mutableIntStateOf(0) }
    var isCoolingDown by remember { mutableStateOf(false) }
    var selectedPreviewTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(mascotTapCount) {
        if (mascotTapCount > 0) {
            isCoolingDown = true
            delay(GymViewModel.MASCOT_SPEECH_COOLDOWN_MS)
            isCoolingDown = false
        }
    }

    // Shared motion phases: living backdrop glow, pulse waves, and subtle card floating
    val infinite = if (!noAnim) rememberInfiniteTransition(label = "authMasterMotion") else null
    val ambientPhaseRad = if (infinite != null && !noGlow) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI.toFloat()),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 8200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "authAmbientPhase"
        ).value
    } else {
        0.4f
    }

    val pulseWavePhaseRad = if (infinite != null) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI.toFloat()),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "authPulseWavePhase"
        ).value
    } else {
        0f
    }

    val floatPhaseRad = if (infinite != null) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI.toFloat()),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "authFloatPhase"
        ).value
    } else {
        0f
    }

    val loginPoses = remember {
        listOf(
            TimePhasePose.SALUTE,
            TimePhasePose.PERK,
            TimePhasePose.WINK,
            TimePhasePose.SPARKLE
        )
    }
    val loginExpressions = remember {
        listOf(
            MascotExpression.EXCITED,
            MascotExpression.PLAYFUL,
            MascotExpression.PROUD,
            MascotExpression.ENERGETIC
        )
    }

    val greetingLine = remember(lang, mascotTapCount) {
        when (mascotTapCount % 3) {
            0 -> MascotSpeechLine(
                id = "auth_welcome_0",
                headline = lang.t("Halo! Saya Pulse", "Hey! I'm Pulse"),
                subline = lang.t(
                    "Mulai langsung dengan Simpan Lokal di perangkatmu—cepat, privat, dan stabil 100%.",
                    "Start instantly with Local Storage on your device—fast, private, and 100% reliable."
                ),
                expression = loginExpressions[mascotTapCount % loginExpressions.size]
            )
            1 -> MascotSpeechLine(
                id = "auth_welcome_1",
                headline = lang.t("Siap Bangun Kebiasaan!", "Ready to Build Consistency!"),
                subline = lang.t(
                    "Panduan 300+ gerakan anatomi, timer istirahat otomatis, dan medali bulanan menunggumu.",
                    "300+ anatomical exercises, automatic rest timers, and monthly medals are waiting for you."
                ),
                expression = loginExpressions[mascotTapCount % loginExpressions.size]
            )
            else -> MascotSpeechLine(
                id = "auth_welcome_2",
                headline = lang.t("Fokus Satu Ketukan!", "Focused From Day One!"),
                subline = lang.t(
                    "Atur jadwal gym, pilih ringtone alarm favorit, dan raih targetmu setiap minggu.",
                    "Set your training schedule, pick your alarm ringtone, and hit every weekly goal."
                ),
                expression = loginExpressions[mascotTapCount % loginExpressions.size]
            )
        }
    }

    var displayedGreeting by remember { mutableStateOf(greetingLine) }
    var lastRenderedTapCount by remember { mutableIntStateOf(0) }
    var lastRenderedLang by remember { mutableStateOf(lang) }
    val greetingAlpha = remember { Animatable(1f) }
    var isTalkingGreeting by remember { mutableStateOf(false) }

    LaunchedEffect(greetingLine, mascotTapCount, lang, noAnim) {
        val tapChanged = mascotTapCount != lastRenderedTapCount
        val langChanged = lang != lastRenderedLang
        if (!tapChanged && !langChanged) {
            displayedGreeting = greetingLine
            greetingAlpha.snapTo(1f)
            isTalkingGreeting = false
            return@LaunchedEffect
        }
        if (noAnim || langChanged) {
            displayedGreeting = greetingLine
            greetingAlpha.snapTo(1f)
            lastRenderedTapCount = mascotTapCount
            lastRenderedLang = lang
            isTalkingGreeting = false
            return@LaunchedEffect
        }
        isTalkingGreeting = true
        greetingAlpha.animateTo(0f, tween(durationMillis = 110, easing = FastOutSlowInEasing))
        displayedGreeting = greetingLine
        greetingAlpha.animateTo(1f, tween(durationMillis = 160, easing = FastOutSlowInEasing))
        lastRenderedTapCount = mascotTapCount
        lastRenderedLang = lang
        delay(380L)
        isTalkingGreeting = false
    }

    val displayMascot = remember(mascot, tokens.timePhase, mascotTapCount, displayedGreeting) {
        (mascot ?: MascotUiState()).copy(
            mood = MascotMood.READY,
            timePhase = tokens.timePhase,
            urgentMood = null,
            activeTimePose = loginPoses[mascotTapCount % loginPoses.size],
            phaseColorHex = tokens.phaseTokens.accentBrightHex,
            activeLine = displayedGreeting
        )
    }

    val featureHighlights = remember(lang) {
        listOf(
            IronPulseIcon.EXERCISES to lang.t("300+ Gerakan & Anatomi", "300+ Moves & Anatomy"),
            IronPulseIcon.SPARKLE to lang.t("Medali Bulanan", "Monthly Medals"),
            IronPulseIcon.ALARM to lang.t("Alarm & Ringtone", "Alarm & Ringtone")
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Layer 0: Living gradient aura backdrop + rhythmic pulse lines + drifting particles
        AuthLivingAuraBackdrop(
            tokens = tokens,
            ambientPhaseRad = ambientPhaseRad,
            pulseWavePhaseRad = pulseWavePhaseRad,
            noAnim = noAnim,
            noGlow = noGlow
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            val isWideSplit = maxWidth >= 660.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Step 0: Top Brand Lockup + Animated ID/EN Pill
                Row(
                    modifier = Modifier
                        .widthIn(max = 820.dp)
                        .fillMaxWidth()
                        .authStaggeredFloatReveal(stepIndex = 0, disabledByPerf = noAnim),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ThemeBrandLockup(
                        theme = tokens.uiTheme,
                        accentColor = tokens.accentColor,
                        emblemSize = 30.dp,
                        fontSize = 21.sp
                    )

                    val toggleContainerShape = tokens.adaptiveShape(12.dp)
                    val toggleOptionShape = tokens.adaptiveShape(8.dp)
                    IronPulseTonalSurface(
                        shape = toggleContainerShape,
                        baseColor = tokens.wellBg.copy(alpha = 0.90f),
                        border = BorderStroke(1.dp, tokens.surfaceBorderColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(AppLanguage.ID to "ID", AppLanguage.EN to "EN").forEach { (option, label) ->
                                val selected = lang == option
                                val pillBg by animateColorAsState(
                                    targetValue = if (selected) tokens.accentColor else Color.Transparent,
                                    animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                                    label = "authLangBg_${option.wireValue}"
                                )
                                val pillText by animateColorAsState(
                                    targetValue = if (selected) tokens.onAccentColor else tokens.mutedTextColor,
                                    animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                                    label = "authLangText_${option.wireValue}"
                                )
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .defaultMinSize(minWidth = 42.dp, minHeight = 36.dp)
                                        .testTag("lang_toggle_${option.wireValue}")
                                        .tactilePress(pressedScale = 0.94f, disabledByPerf = noAnim)
                                        .ironTonalControl(
                                            tokens = tokens,
                                            shape = toggleOptionShape,
                                            baseColor = pillBg,
                                            isAccent = selected
                                        )
                                        .clickable { onSelectLang(option) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = pillText
                                    )
                                }
                            }
                        }
                    }
                }

                // Main Content Stage
                Column(
                    modifier = Modifier
                        .widthIn(max = if (isWideSplit) 820.dp else 540.dp)
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Step 1: Kinetic Status Badge + Display Headline
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .authStaggeredFloatReveal(stepIndex = 1, disabledByPerf = noAnim),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        AuthKineticStatusBadge(
                            text = lang.t("SIAP LATIHAN · OFFLINE-FIRST", "TRAINING READY · OFFLINE-FIRST"),
                            tokens = tokens,
                            noAnim = noAnim,
                            modifier = Modifier.authFloatingMotion(
                                phaseRad = floatPhaseRad,
                                amplitudeDp = 2.5.dp,
                                phaseOffsetRad = 0f,
                                disabled = noAnim
                            )
                        )

                        Text(
                            text = lang.t(
                                "Latihan Terjadwal.\nProgres Terukur.",
                                "Scheduled Training.\nMeasured Progress."
                            ),
                            fontFamily = tokens.fontPack.displayFont,
                            fontSize = 27.sp,
                            lineHeight = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.6).sp,
                            color = tokens.palette.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Step 2: Floating Split Card (Mascot Stage + Auto-Cycling Touch Showcase)
                    if (isWideSplit) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .authStaggeredFloatReveal(stepIndex = 2, disabledByPerf = noAnim)
                                .testTag("auth_split_showcase_card"),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            AuthMascotMotionStage(
                                displayMascot = displayMascot,
                                mascotEyeFlow = mascotEyeFlow,
                                displayedGreeting = displayedGreeting,
                                greetingAlpha = greetingAlpha.value,
                                tapCount = mascotTapCount,
                                isTalking = isTalkingGreeting,
                                isCoolingDown = isCoolingDown,
                                floatPhaseRad = floatPhaseRad,
                                noAnim = noAnim,
                                tokens = tokens,
                                onTapMascot = { if (!isCoolingDown) mascotTapCount += 1 },
                                modifier = Modifier
                                    .weight(1f)
                                    .authFloatingMotion(
                                        phaseRad = floatPhaseRad,
                                        amplitudeDp = 3.5.dp,
                                        phaseOffsetRad = 0.6f,
                                        disabled = noAnim
                                    )
                            )
                            AuthAutoFeatureShowcasePane(
                                featureHighlights = featureHighlights,
                                selectedTab = selectedPreviewTab,
                                onSelectTab = { nextTab, _ -> selectedPreviewTab = nextTab },
                                floatPhaseRad = floatPhaseRad,
                                noAnim = noAnim,
                                tokens = tokens,
                                modifier = Modifier
                                    .weight(1.08f)
                                    .authFloatingMotion(
                                        phaseRad = floatPhaseRad,
                                        amplitudeDp = 3.5.dp,
                                        phaseOffsetRad = 2.0f,
                                        disabled = noAnim
                                    )
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .authStaggeredFloatReveal(stepIndex = 2, disabledByPerf = noAnim)
                                .authFloatingMotion(
                                    phaseRad = floatPhaseRad,
                                    amplitudeDp = 3.dp,
                                    phaseOffsetRad = 0.8f,
                                    disabled = noAnim
                                )
                                .testTag("auth_split_showcase_card")
                                .ironGlassSurface(
                                    tokens = tokens,
                                    subtle = false,
                                    borderOverride = tokens.surfaceBorderColor,
                                    radiusOverride = 24.dp
                                ),
                            verticalArrangement = Arrangement.spacedBy(0.dp)
                        ) {
                            AuthMascotMotionStage(
                                displayMascot = displayMascot,
                                mascotEyeFlow = mascotEyeFlow,
                                displayedGreeting = displayedGreeting,
                                greetingAlpha = greetingAlpha.value,
                                tapCount = mascotTapCount,
                                isTalking = isTalkingGreeting,
                                isCoolingDown = isCoolingDown,
                                floatPhaseRad = floatPhaseRad,
                                noAnim = noAnim,
                                tokens = tokens,
                                embeddedInUnifiedCard = true,
                                onTapMascot = { if (!isCoolingDown) mascotTapCount += 1 }
                            )
                            HorizontalDivider(color = tokens.subtleBorderColor.copy(alpha = 0.72f))
                            AuthAutoFeatureShowcasePane(
                                featureHighlights = featureHighlights,
                                selectedTab = selectedPreviewTab,
                                onSelectTab = { nextTab, _ -> selectedPreviewTab = nextTab },
                                floatPhaseRad = floatPhaseRad,
                                noAnim = noAnim,
                                tokens = tokens,
                                embeddedInUnifiedCard = true
                            )
                        }
                    }

                    // Step 3: Local-First Hero CTA Dock (Prominent Local Save + Shimmer + Cloud Sign-In)
                    Column(
                        modifier = Modifier
                            .widthIn(max = 540.dp)
                            .fillMaxWidth()
                            .authStaggeredFloatReveal(stepIndex = 3, disabledByPerf = noAnim),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(tokens.buttonShape)
                        ) {
                            IronPulseButton(
                                onClick = onUseLocalStorageClick,
                                enabled = !authLoading,
                                shape = tokens.buttonShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = tokens.accentColor,
                                    contentColor = tokens.onAccentColor
                                ),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 64.dp)
                                    .testTag("local_storage_mode_button")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(tokens.onAccentColor.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        ThemedIcon(
                                            icon = IronPulseIcon.LOCK,
                                            contentDescription = null,
                                            tint = tokens.onAccentColor,
                                            size = 19.dp
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = lang.t("Simpan Lokal di Perangkat", "Store Locally on Device"),
                                                fontFamily = tokens.fontPack.displayFont,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 15.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(tokens.onAccentColor.copy(alpha = 0.22f))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = lang.t("INSTAN", "INSTANT"),
                                                    fontFamily = tokens.fontPack.monoFont,
                                                    fontSize = 8.5.sp,
                                                    fontWeight = FontWeight.Black,
                                                    letterSpacing = 0.5.sp,
                                                    color = tokens.onAccentColor
                                                )
                                            }
                                        }
                                        Text(
                                            text = lang.t(
                                                "Langsung masuk tanpa kendala · Data tersimpan privat 100%",
                                                "Jump straight in · 100% private & offline ready"
                                            ),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = tokens.onAccentColor.copy(alpha = 0.86f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    val arrowOffsetPx = if (noAnim) 0f else sin(floatPhaseRad * 2f) * 3.5f
                                    ThemedIcon(
                                        icon = IronPulseIcon.FORWARD,
                                        contentDescription = null,
                                        tint = tokens.onAccentColor,
                                        size = 18.dp,
                                        modifier = Modifier.graphicsLayer { translationX = arrowOffsetPx }
                                    )
                                }
                            }

                            GpuSheenOverlay(
                                active = !authLoading && !noAnim,
                                tint = tokens.onAccentColor,
                                modifier = Modifier.matchParentSize()
                            )
                        }

                        // Quiet Divider separating Primary Local Action vs Secondary Cloud Login
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HorizontalDivider(modifier = Modifier.weight(1f), color = tokens.subtleBorderColor)
                            Text(
                                text = lang.t("atau sinkronisasi Cloud", "or Cloud sync"),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = tokens.mutedTextColor
                            )
                            HorizontalDivider(modifier = Modifier.weight(1f), color = tokens.subtleBorderColor)
                        }

                        // Secondary Google Sign-In CTA
                        IronPulseOutlinedButton(
                            onClick = onSignInClick,
                            enabled = !authLoading,
                            shape = tokens.buttonShape,
                            border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("google_sign_in_button")
                        ) {
                            if (authLoading) {
                                CircularProgressIndicator(
                                    color = tokens.accentColor,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = lang.t("Menghubungkan Akun...", "Connecting Account..."),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = tokens.palette.onSurface
                                )
                            } else {
                                ThemedIcon(
                                    icon = IronPulseIcon.PERSON,
                                    contentDescription = null,
                                    tint = tokens.mutedTextColor,
                                    size = 18.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = lang.t("Masuk dengan Akun Google", "Sign in with Google"),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    color = tokens.palette.onSurface
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = !authError.isNullOrBlank(),
                            enter = if (noAnim) EnterTransition.None else expandVertically(tween(200)) + fadeIn(tween(180)),
                            exit = if (noAnim) ExitTransition.None else shrinkVertically(tween(160)) + fadeOut(tween(140))
                        ) {
                            IronPulseTonalSurface(
                                shape = tokens.subtleCardShape,
                                baseColor = Color(0x26F87171),
                                border = BorderStroke(1.dp, Color(0x88F87171)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = authError.orEmpty(),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (tokens.isLightTheme) Color(0xFF991B1B) else Color(0xFFFCA5A5),
                                        textAlign = TextAlign.Center
                                    )
                                    IronPulseTonalSurface(
                                        onClick = onUseLocalStorageClick,
                                        shape = tokens.buttonShape,
                                        baseColor = tokens.accentColor.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, tokens.accentColor.copy(alpha = 0.55f)),
                                        modifier = Modifier.testTag("auth_error_local_fallback_btn"),
                                        visualModifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text(
                                            text = lang.t("Lanjut Pakai Simpan Lokal", "Continue with Local Storage"),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = tokens.accentTextColor,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Text(
                    text = lang.t(
                        "Mode Lokal bekerja penuh tanpa internet dan tetap bisa ditautkan ke Google kapan saja lewat Pengaturan.",
                        "Local Mode works completely offline and can be linked to Google anytime in Settings."
                    ),
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = tokens.mutedTextColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .widthIn(max = 460.dp)
                        .padding(top = 4.dp)
                )
            }
        }
    }
}
