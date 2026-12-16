package com.fathan.ironpulse.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.R
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.MascotExpression
import com.fathan.ironpulse.model.MascotMood
import com.fathan.ironpulse.model.MascotSpeechLine
import com.fathan.ironpulse.model.TimePhasePose
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.IronPulseMotion
import com.fathan.ironpulse.ui.components.MascotOrbFace
import com.fathan.ironpulse.ui.components.ThemeBrandLockup
import com.fathan.ironpulse.ui.components.ThemedIcon
import com.fathan.ironpulse.ui.components.rememberScaledResourceBitmap
import com.fathan.ironpulse.ui.components.staggeredCardEntrance
import com.fathan.ironpulse.ui.components.tactilePress
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseOutlinedButton
import com.fathan.ironpulse.ui.theme.IronPulseThemeTokens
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

@OptIn(ExperimentalLayoutApi::class)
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
    val backdropBitmap = rememberScaledResourceBitmap(R.drawable.gym_arena_backdrop, 1024)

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

    val ambientPhase = if (!noAnim && !noGlow) {
        val inf = rememberInfiniteTransition(label = "authAmbient")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI.toFloat()),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "authGlowPhase"
        ).value
    } else {
        0.4f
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
        greetingAlpha.animateTo(1f, tween(durationMillis = 150, easing = FastOutSlowInEasing))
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.canvasBg)
    ) {
        if (backdropBitmap != null) {
            Image(
                bitmap = backdropBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (tokens.isLightTheme) 0.08f else 0.28f)
            )
        }

        // Layered Theme Atmosphere Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                Brush.verticalGradient(
                    colors = listOf(
                        tokens.canvasBg.copy(alpha = 0.72f),
                        tokens.canvasBg.copy(alpha = 0.90f),
                        tokens.canvasBg.copy(alpha = 0.98f)
                    )
                )
            )
            if (!noGlow) {
                val drift = sin(ambientPhase) * w * 0.05f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            tokens.accentColor.copy(alpha = if (tokens.isLightTheme) 0.14f else 0.24f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.22f + drift, h * 0.22f),
                        radius = w * 0.65f
                    ),
                    radius = w * 0.65f,
                    center = Offset(w * 0.22f + drift, h * 0.22f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            tokens.phaseTokens.accentBright.copy(alpha = if (tokens.isLightTheme) 0.11f else 0.18f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.82f - drift, h * 0.72f),
                        radius = w * 0.58f
                    ),
                    radius = w * 0.58f,
                    center = Offset(w * 0.82f - drift, h * 0.72f)
                )
            }
            val gridColor = tokens.subtleBorderColor.copy(alpha = if (tokens.isLightTheme) 0.22f else 0.14f)
            val step = 42.dp.toPx()
            var x = step * 0.5f
            while (x < w) {
                drawLine(gridColor, Offset(x, 0f), Offset(x, h * 0.45f), 0.6.dp.toPx())
                x += step
            }
        }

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
                // Top Brand Header + ID/EN Toggle
                Row(
                    modifier = Modifier
                        .widthIn(max = 820.dp)
                        .fillMaxWidth(),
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
                    // Editorial Hero Headline + Live Phase Tag
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredCardEntrance(0, active = true, disabledByPerf = noAnim),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(tokens.accentColor.copy(alpha = 0.14f))
                                .border(1.dp, tokens.accentColor.copy(alpha = 0.34f), CircleShape)
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = lang.t("SIAP LATIHAN · OFFLINE-FIRST", "TRAINING READY · OFFLINE-FIRST"),
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = tokens.accentTextColor
                            )
                        }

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

                    // Modern Interactive Split Card (Mascot Greeting + Interactive Feature Showcase)
                    if (isWideSplit) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_split_showcase_card"),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            AuthMascotSplitPane(
                                displayMascot = displayMascot,
                                mascotEyeFlow = mascotEyeFlow,
                                displayedGreeting = displayedGreeting,
                                greetingAlpha = greetingAlpha.value,
                                isTalking = isTalkingGreeting,
                                isCoolingDown = isCoolingDown,
                                noAnim = noAnim,
                                tokens = tokens,
                                onTapMascot = { if (!isCoolingDown) mascotTapCount += 1 },
                                modifier = Modifier
                                    .weight(1f)
                                    .staggeredCardEntrance(1, active = true, disabledByPerf = noAnim)
                            )
                            AuthInteractiveFeatureSplitPane(
                                featureHighlights = featureHighlights,
                                selectedTab = selectedPreviewTab,
                                onSelectTab = { selectedPreviewTab = it },
                                noAnim = noAnim,
                                tokens = tokens,
                                modifier = Modifier
                                    .weight(1.08f)
                                    .staggeredCardEntrance(2, active = true, disabledByPerf = noAnim)
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_split_showcase_card")
                                .ironGlassSurface(
                                    tokens = tokens,
                                    subtle = false,
                                    borderOverride = tokens.surfaceBorderColor,
                                    radiusOverride = 24.dp
                                ),
                            verticalArrangement = Arrangement.spacedBy(0.dp)
                        ) {
                            AuthMascotSplitPane(
                                displayMascot = displayMascot,
                                mascotEyeFlow = mascotEyeFlow,
                                displayedGreeting = displayedGreeting,
                                greetingAlpha = greetingAlpha.value,
                                isTalking = isTalkingGreeting,
                                isCoolingDown = isCoolingDown,
                                noAnim = noAnim,
                                tokens = tokens,
                                embeddedInUnifiedCard = true,
                                onTapMascot = { if (!isCoolingDown) mascotTapCount += 1 },
                                modifier = Modifier.staggeredCardEntrance(1, active = true, disabledByPerf = noAnim)
                            )
                            HorizontalDivider(color = tokens.subtleBorderColor.copy(alpha = 0.72f))
                            AuthInteractiveFeatureSplitPane(
                                featureHighlights = featureHighlights,
                                selectedTab = selectedPreviewTab,
                                onSelectTab = { selectedPreviewTab = it },
                                noAnim = noAnim,
                                tokens = tokens,
                                embeddedInUnifiedCard = true,
                                modifier = Modifier.staggeredCardEntrance(2, active = true, disabledByPerf = noAnim)
                            )
                        }
                    }

                    // Primary Hero Action Deck: SAVE ON LOCAL FIRST (Most Prominent!)
                    Column(
                        modifier = Modifier
                            .widthIn(max = 540.dp)
                            .fillMaxWidth()
                            .staggeredCardEntrance(3, active = true, disabledByPerf = noAnim),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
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
                                ThemedIcon(
                                    icon = IronPulseIcon.FORWARD,
                                    contentDescription = null,
                                    tint = tokens.onAccentColor,
                                    size = 18.dp
                                )
                            }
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

                        if (!authError.isNullOrBlank()) {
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
                                        text = authError,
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

@Composable
private fun AuthMascotSplitPane(
    displayMascot: MascotUiState,
    mascotEyeFlow: StateFlow<MascotEyeState>?,
    displayedGreeting: MascotSpeechLine,
    greetingAlpha: Float,
    isTalking: Boolean,
    isCoolingDown: Boolean,
    noAnim: Boolean,
    tokens: IronPulseThemeTokens,
    embeddedInUnifiedCard: Boolean = false,
    onTapMascot: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = tokens.lang
    val cardModifier = if (embeddedInUnifiedCard) {
        modifier
            .fillMaxWidth()
            .testTag("auth_mascot_greeting_card")
            .tactilePress(pressedScale = 0.985f, disabledByPerf = noAnim)
            .clickable(onClick = onTapMascot)
            .padding(horizontal = 16.dp, vertical = 16.dp)
    } else {
        modifier
            .fillMaxWidth()
            .testTag("auth_mascot_greeting_card")
            .tactilePress(pressedScale = 0.985f, disabledByPerf = noAnim)
            .ironGlassSurface(
                tokens = tokens,
                subtle = false,
                borderOverride = tokens.phaseTokens.accent.copy(alpha = 0.40f),
                radiusOverride = 22.dp
            )
            .clickable(onClick = onTapMascot)
            .padding(horizontal = 18.dp, vertical = 18.dp)
    }

    Row(
        modifier = cardModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        MascotOrbFace(
            mascot = displayMascot,
            eyeStateFlow = mascotEyeFlow,
            size = 76.dp,
            animActive = !noAnim,
            isTalking = isTalking && !noAnim,
            modifier = Modifier.testTag("auth_mascot_orb")
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .graphicsLayer { alpha = greetingAlpha },
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = displayedGreeting.headline,
                fontFamily = tokens.fontPack.displayFont,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = tokens.phaseTokens.accentBright
            )
            Text(
                text = displayedGreeting.subline,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = tokens.palette.onSurfaceVariant
            )
            Text(
                text = if (isCoolingDown) {
                    lang.t("• • jeda sejenak", "• • pausing")
                } else {
                    lang.t("Ketuk maskot untuk sapaan lain", "Tap mascot for another greeting")
                },
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isCoolingDown) tokens.phaseTokens.accentBright.copy(alpha = 0.85f) else tokens.mutedTextColor,
                modifier = Modifier.testTag("auth_mascot_cooldown_hint")
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AuthInteractiveFeatureSplitPane(
    featureHighlights: List<Pair<IronPulseIcon, String>>,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    noAnim: Boolean,
    tokens: IronPulseThemeTokens,
    embeddedInUnifiedCard: Boolean = false,
    modifier: Modifier = Modifier
) {
    val lang = tokens.lang
    val containerMod = if (embeddedInUnifiedCard) {
        modifier
            .fillMaxWidth()
            .testTag("auth_feature_preview_card")
            .padding(horizontal = 16.dp, vertical = 14.dp)
    } else {
        modifier
            .fillMaxWidth()
            .testTag("auth_feature_preview_card")
            .ironGlassSurface(
                tokens = tokens,
                subtle = true,
                borderOverride = tokens.surfaceBorderColor,
                radiusOverride = 22.dp
            )
            .padding(horizontal = 16.dp, vertical = 16.dp)
    }

    Column(
        modifier = containerMod,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Clickable Feature Selector Pills (all 3 labels stay cleanly visible)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            featureHighlights.forEachIndexed { idx, (icon, label) ->
                val active = selectedTab == idx
                IronPulseTonalSurface(
                    onClick = { onSelectTab(idx) },
                    shape = tokens.adaptiveShape(999.dp),
                    baseColor = if (active) tokens.accentColor.copy(alpha = 0.16f) else tokens.wellBg,
                    isAccent = false,
                    border = BorderStroke(
                        1.dp,
                        if (active) tokens.accentColor else tokens.subtleBorderColor
                    ),
                    modifier = Modifier.testTag("auth_feature_tab_$idx"),
                    visualModifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ThemedIcon(
                            icon = icon,
                            contentDescription = null,
                            tint = if (active) tokens.accentTextColor else tokens.mutedTextColor,
                            size = 14.dp
                        )
                        Text(
                            text = label,
                            fontSize = 11.5.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (active) tokens.accentTextColor else tokens.palette.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Interactive Feature Preview Viewport
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                if (noAnim) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                }
            },
            label = "authFeaturePreviewStage"
        ) { tab ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(tokens.adaptiveShape(14.dp))
                    .background(tokens.wellBg.copy(alpha = if (tokens.isLightTheme) 0.72f else 0.78f))
                    .border(0.9.dp, tokens.subtleBorderColor, tokens.adaptiveShape(14.dp))
                    .padding(12.dp)
            ) {
                when (tab) {
                    0 -> AuthFeatureExercisesPreview(lang, tokens)
                    1 -> AuthFeatureMedalsPreview(lang, tokens)
                    else -> AuthFeatureAlarmPreview(lang, tokens)
                }
            }
        }
    }
}

@Composable
private fun AuthFeatureExercisesPreview(lang: AppLanguage, tokens: IronPulseThemeTokens) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Canvas(modifier = Modifier.size(46.dp)) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                color = tokens.accentColor.copy(alpha = 0.16f),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
            )
            val bars = listOf(0.82f, 0.58f, 0.92f)
            bars.forEachIndexed { idx, frac ->
                val y = h * (0.28f + idx * 0.22f)
                drawLine(
                    color = Color.White.copy(alpha = 0.14f),
                    start = Offset(w * 0.18f, y),
                    end = Offset(w * 0.82f, y),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tokens.accentColor,
                    start = Offset(w * 0.18f, y),
                    end = Offset(w * (0.18f + 0.64f * frac), y),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = lang.t("Peta Otot & Target Set Presisi", "Precision Muscle Map & Set Targets"),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = lang.t(
                    "Pilih otot primer/sekunder, catat beban & timer istirahat otomatis.",
                    "Browse primary/secondary muscles, log weights & auto rest timers."
                ),
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = tokens.mutedTextColor
            )
        }
    }
}

@Composable
private fun AuthFeatureMedalsPreview(lang: AppLanguage, tokens: IronPulseThemeTokens) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Canvas(modifier = Modifier.size(46.dp)) {
            val c = center
            val r = size.minDimension * 0.42f
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFFDE047), Color(0xFFD97706))),
                radius = r,
                center = c
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.45f),
                radius = r * 0.72f,
                center = c,
                style = Stroke(1.5.dp.toPx())
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = lang.t("Streak Mingguan & Medali Bulanan", "Weekly Streaks & Monthly Medals"),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = lang.t(
                    "Raih medali perunggu, perak, hingga emas dari konsistensi jadwalmu.",
                    "Unlock bronze, silver, and gold tiers from consistent training days."
                ),
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = tokens.mutedTextColor
            )
        }
    }
}

@Composable
private fun AuthFeatureAlarmPreview(lang: AppLanguage, tokens: IronPulseThemeTokens) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tokens.accentColor.copy(alpha = 0.16f))
                .border(1.dp, tokens.accentColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "06:30",
                fontFamily = tokens.fontPack.monoFont,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = tokens.accentTextColor
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = lang.t("Pengingat Hari Gym Otomatis", "Automated Gym Day Alarms"),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = lang.t(
                    "Jam berbeda per hari dengan nada alarm bawaan maupun MP3 pilihanmu.",
                    "Per-day alarm times paired with built-in chimes or custom audio."
                ),
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = tokens.mutedTextColor
            )
        }
    }
}
