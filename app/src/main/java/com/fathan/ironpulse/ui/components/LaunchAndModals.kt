package com.fathan.ironpulse.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.MascotMood
import com.fathan.ironpulse.model.TimePhasePose
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseOutlinedButton
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.viewmodel.ActiveTestAlarmState
import com.fathan.ironpulse.ui.viewmodel.AppTab
import com.fathan.ironpulse.ui.viewmodel.AppUpdateState
import com.fathan.ironpulse.ui.viewmodel.MascotEyeState
import com.fathan.ironpulse.ui.viewmodel.MascotUiState
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@Composable
fun VeloliftLaunchSplash(
    isLoadingStatus: Boolean = false,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations

    val emblemScale = remember { Animatable(if (noAnim) 1f else 0.84f) }
    val emblemAlpha = remember { Animatable(if (noAnim) 1f else 0f) }
    val textAlpha = remember { Animatable(if (noAnim) 1f else 0f) }
    val textOffsetDp = remember { Animatable(if (noAnim) 0f else 10f) }
    val barProgress = remember { Animatable(if (noAnim) 1f else 0f) }

    LaunchedEffect(noAnim) {
        if (noAnim) {
            emblemScale.snapTo(1f)
            emblemAlpha.snapTo(1f)
            textAlpha.snapTo(1f)
            textOffsetDp.snapTo(0f)
            barProgress.snapTo(1f)
        } else {
            coroutineScope {
                launch {
                    emblemAlpha.animateTo(1f, tween(240, easing = FastOutSlowInEasing))
                }
                launch {
                    emblemScale.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
                }
                launch {
                    textAlpha.animateTo(1f, tween(280, delayMillis = 80, easing = FastOutSlowInEasing))
                }
                launch {
                    textOffsetDp.animateTo(0f, tween(300, delayMillis = 80, easing = FastOutSlowInEasing))
                }
                launch {
                    barProgress.animateTo(1f, tween(880, easing = FastOutSlowInEasing))
                }
            }
        }
    }

    val haloAccent = remember(tokens.accentColor) {
        if (tokens.accentColor.luminance() > 0.24f) tokens.accentColor else Color(0xFF60A5FA)
    }
    val wordmarkTitle = remember(haloAccent, tokens.fontPack.displayFont) {
        buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = Color(0xFFF5F7FA),
                    fontFamily = tokens.fontPack.displayFont,
                    fontWeight = FontWeight.Bold
                )
            ) {
                append("Velo")
            }
            withStyle(
                SpanStyle(
                    color = haloAccent,
                    fontFamily = tokens.fontPack.displayFont,
                    fontWeight = FontWeight.ExtraBold
                )
            ) {
                append("lift")
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF111318),
                        Color(0xFF0D1016),
                        Color(0xFF090B10)
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("velolift_splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        // Subtle ambient radial halo behind logo matching #111318 launch window
        Box(
            modifier = Modifier
                .size(280.dp)
                .graphicsLayer { alpha = emblemAlpha.value }
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            haloAccent.copy(alpha = 0.22f),
                            haloAccent.copy(alpha = 0.06f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = emblemScale.value
                        scaleY = emblemScale.value
                        alpha = emblemAlpha.value
                    }
                    .testTag("velolift_splash_emblem"),
                contentAlignment = Alignment.Center
            ) {
                ThemeBrandEmblem(
                    theme = tokens.uiTheme,
                    accentOverride = haloAccent,
                    size = 88.dp,
                    iconStyleOverride = tokens.appIconStyle
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.graphicsLayer {
                    alpha = textAlpha.value
                    translationY = textOffsetDp.value.dp.toPx()
                }
            ) {
                Text(
                    text = wordmarkTitle,
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 32.sp,
                    letterSpacing = (-0.5).sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("velolift_splash_title")
                )
                Text(
                    text = if (isLoadingStatus) {
                        lang.t("Menyiapkan Velolift...", "Preparing Velolift...")
                    } else {
                        lang.t("Fokus · Progres · Konsisten", "Focus · Progress · Consistency")
                    },
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.8.sp,
                    color = Color(0xFF9CA3AF),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(3.dp)
                    .clip(tokens.adaptiveShape(999.dp))
                    .background(Color.White.copy(alpha = 0.10f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = barProgress.value.coerceIn(0f, 1f)
                            transformOrigin = TransformOrigin(0f, 0.5f)
                        }
                        .clip(tokens.adaptiveShape(999.dp))
                        .background(haloAccent)
                )
            }
        }
    }
}

@Composable
fun NamePromptModal(
    initialName: String,
    mascot: MascotUiState,
    mascotEyeFlow: StateFlow<MascotEyeState>? = null,
    onSelectLanguage: ((AppLanguage) -> Unit)? = null,
    onTapMascotFeedback: (() -> Unit)? = null,
    onSaveName: (String) -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    var nameInput by remember(initialName) { mutableStateOf(initialName) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var tapBounce by remember { mutableStateOf(false) }

    LaunchedEffect(tapBounce) {
        if (tapBounce) {
            delay(220L)
            tapBounce = false
        }
    }

    val mascotScale by animateFloatAsState(
        targetValue = if (tapBounce) 1.12f else 1f,
        animationSpec = if (noAnim) tween(0) else spring(dampingRatio = 0.45f, stiffness = 420f),
        label = "nameIntroMascotScale"
    )
    val introMascot = remember(mascot) {
        mascot.copy(
            mood = MascotMood.WELCOME,
            urgentMood = null,
            activeTimePose = TimePhasePose.SPARKLE
        )
    }

    val submitName = {
        val cleaned = nameInput.trim()
        if (cleaned.isEmpty()) {
            errorMsg = lang.t("Masukkan nama panggilanmu terlebih dahulu.", "Please enter your name first.")
        } else {
            onSaveName(cleaned)
        }
    }

    BackHandler { /* Name prompt requires entry */ }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF06080F),
                        Color(0xFF0A0E19),
                        Color(0xFF0D1220)
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .testTag("name_prompt_fullscreen")
    ) {
        // Subtle focused dark studio accent halo behind Pulse (cached Brush)
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val haloCenter = Offset(size.width * 0.5f, size.height * 0.27f)
                    val haloRadius = size.minDimension.coerceAtLeast(320f) * 0.62f
                    val haloBrush = Brush.radialGradient(
                        colors = listOf(
                            tokens.accentColor.copy(alpha = 0.19f),
                            tokens.accentColor.copy(alpha = 0.05f),
                            Color.Transparent
                        ),
                        center = haloCenter,
                        radius = haloRadius
                    )
                    onDrawBehind {
                        drawCircle(
                            brush = haloBrush,
                            center = haloCenter,
                            radius = haloRadius
                        )
                    }
                }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 22.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Brand mark + ID/EN toggle pills
            Row(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(tokens.adaptiveCircleOrBoxShape())
                            .background(tokens.accentColor)
                    )
                    Text(
                        text = "VELOLIFT · PULSE",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = Color(0xFF9FB0CC)
                    )
                }

                if (onSelectLanguage != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            Triple(AppLanguage.ID, "ID", "name_prompt_lang_id"),
                            Triple(AppLanguage.EN, "EN", "name_prompt_lang_en")
                        ).forEach { (option, shortCode, tag) ->
                            val selected = lang == option
                            Box(
                                modifier = Modifier
                                    .clip(tokens.adaptiveShape(999.dp))
                                    .background(
                                        if (selected) tokens.accentColor.copy(alpha = 0.22f)
                                        else Color(0xFF131A2B)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) tokens.accentColor else Color(0xFF28334D),
                                        shape = tokens.adaptiveShape(999.dp)
                                    )
                                    .clickable { onSelectLanguage(option) }
                                    .padding(horizontal = 13.dp, vertical = 7.dp)
                                    .testTag(tag),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = shortCode,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) tokens.accentColor else Color(0xFFB5C2D9)
                                )
                            }
                        }
                    }
                }
            }

            // Center Focused Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = mascotScale
                            scaleY = mascotScale
                        }
                        .clip(CircleShape)
                        .clickable {
                            tapBounce = true
                            onTapMascotFeedback?.invoke()
                        }
                        .testTag("name_prompt_mascot"),
                    contentAlignment = Alignment.Center
                ) {
                    MascotOrbFace(
                        mascot = introMascot,
                        eyeStateFlow = mascotEyeFlow,
                        size = 90.dp,
                        animActive = true
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Box(
                    modifier = Modifier
                        .clip(tokens.adaptiveShape(999.dp))
                        .background(tokens.accentColor.copy(alpha = 0.14f))
                        .border(1.dp, tokens.accentColor.copy(alpha = 0.36f), tokens.adaptiveShape(999.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = lang.t("PERKENALAN PERTAMA · PULSE", "FIRST INTRODUCTION · PULSE"),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = tokens.accentColor
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = lang.t("Hai! Siapa nama panggilanmu?", "Hi there! What should I call you?"),
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 26.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    color = Color(0xFFF4F7FF)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = lang.t(
                        "Sebelum kita menghitung jadwal latihan, gerakan, dan beban awal yang paling cocok buat tubuhmu, kenalan dulu yuk!",
                        "Before Pulse calculates your tailored split, exercises, and starting weights, let's get to know your name!"
                    ),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center,
                    color = Color(0xFFAAB7CF),
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(26.dp))

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = {
                        nameInput = it.take(100)
                        errorMsg = null
                    },
                    label = { Text(lang.t("Nama Panggilan", "Nickname / Display Name")) },
                    placeholder = { Text(lang.t("Contoh: Fathan", "e.g. Alex")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { submitName() }),
                    shape = tokens.inputShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tokens.accentColor,
                        unfocusedBorderColor = Color(0xFF2B3752),
                        focusedContainerColor = Color(0xFF0E1424),
                        unfocusedContainerColor = Color(0xFF0B101D),
                        focusedTextColor = Color(0xFFF4F7FF),
                        unfocusedTextColor = Color(0xFFF4F7FF),
                        focusedLabelColor = tokens.accentColor,
                        unfocusedLabelColor = Color(0xFF8FA0BE),
                        focusedPlaceholderColor = Color(0xFF5F6E8B),
                        unfocusedPlaceholderColor = Color(0xFF5F6E8B)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("name_prompt_input")
                )

                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMsg ?: "",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = tokens.dangerColor,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Sticky bottom primary action button
            Column(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IronPulseButton(
                    onClick = submitName,
                    shape = tokens.buttonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.accentColor,
                        contentColor = tokens.onAccentColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("name_prompt_submit_button")
                ) {
                    ThemedIcon(IronPulseIcon.CHECK, contentDescription = null, tint = tokens.onAccentColor, size = 19.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = lang.t("Mulai Kenalan & Hitung Jadwal", "Continue to Profile Setup"),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
fun CooldownAlertModal(
    cooldownSecondsFlow: StateFlow<Int>,
    exerciseName: String,
    setNumber: Int,
    bypassesRemaining: Int = 2,
    onBypass: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val cooldownRemaining by cooldownSecondsFlow.collectAsStateWithLifecycle()
    val progress = (cooldownRemaining.coerceIn(0, 30) / 30f)

    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .fluidModalEntrance(tokens.performance.noAnimations)
                .ironGlassSurface(
                    tokens = tokens,
                    borderOverride = tokens.warningColor.copy(alpha = 0.48f)
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ThemedIcon(IronPulseIcon.WARNING, contentDescription = null, tint = tokens.warningColor, size = 16.dp)
                Text(
                    text = lang.t("PENGAMAN SALAH KLIK · 30 DETIK", "ANTI-MISCLICK GUARD · 30S"),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.9.sp,
                    color = tokens.warningColor
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
            Box(modifier = Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 7.dp.toPx()
                    val inset = stroke * 0.5f
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    val arcTopLeft = Offset(inset, inset)
                    drawArc(
                        color = tokens.dividerColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(stroke)
                    )
                    drawArc(
                        color = tokens.warningColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$cooldownRemaining",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 40.sp,
                        color = tokens.accentTextColor
                    )
                    Text(
                        text = lang.t("d", "s"),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 15.sp,
                        color = tokens.palette.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = lang.t("Cegah Salah Klik Set!", "Hold On — Avoid Misclicks!"),
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = tokens.palette.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (bypassesRemaining > 0) {
                    lang.t(
                        "Jeda 30 detik menjaga keaslian set untuk Medali Bulanan pada \"$exerciseName\" Set #$setNumber. Sisa lewati sah sesi ini: $bypassesRemaining×.",
                        "This 30s guard keeps sets authentic for Monthly Medals on \"$exerciseName\" Set #$setNumber. Valid bypasses left this session: $bypassesRemaining×."
                    )
                } else {
                    lang.t(
                        "Kuota lewati sah sesi ini sudah habis. Set tetap tersimpan di catatan pribadi, namun tidak dihitung ke kuota Medali Bulanan.",
                        "Valid bypass quota reached for this session. This set still saves to your log, but won't count toward Monthly Medals."
                    )
                },
                fontSize = 13.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center,
                color = tokens.palette.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                IronPulseOutlinedButton(
                    onClick = onDismiss,
                    shape = tokens.buttonShape,
                    border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    ThemedIcon(IronPulseIcon.TIMER, contentDescription = null, tint = tokens.infoColor, size = 18.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(lang.t("Tunggu ($cooldownRemaining d)", "Wait (${cooldownRemaining}s)"), color = tokens.palette.onSurface)
                }

                IronPulseButton(
                    onClick = onBypass,
                    shape = tokens.buttonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (bypassesRemaining > 0) tokens.accentColor else tokens.warningColor,
                        contentColor = tokens.onAccentColor
                    ),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    ThemedIcon(IronPulseIcon.CHECK, contentDescription = null, tint = tokens.onAccentColor, size = 18.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (bypassesRemaining > 0) {
                            lang.t("Tetap Centang (Sisa $bypassesRemaining×)", "Confirm Anyway ($bypassesRemaining left)")
                        } else {
                            lang.t("Catat Saja (Non-Medali)", "Log Only (No Medal Credit)")
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun AboutDialog(onDismiss: () -> Unit) {
    val tokens = LocalIronPulseTokens.current

    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        AboutContentCards(
            wrapHeaderInCard = false,
            headerTrailing = {
                IconButton(onClick = onDismiss) {
                    ThemedIcon(IronPulseIcon.CLOSE, contentDescription = "Close", tint = tokens.palette.onSurfaceVariant, size = 20.dp)
                }
            },
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .fluidModalEntrance(tokens.performance.noAnimations)
                .ironGlassSurface(tokens)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        )
    }
}

@Composable
fun AboutContentCards(
    modifier: Modifier = Modifier,
    wrapHeaderInCard: Boolean = true,
    headerTrailing: (@Composable () -> Unit)? = null,
    updateState: AppUpdateState = AppUpdateState.Idle,
    onCheckOrOpenUpdate: (() -> Unit)? = null
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val context = LocalContext.current
    val appVersionLabel = remember(context) {
        val raw = runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull().orEmpty().ifBlank { "1.0.0" }
        "v${raw.replace('-', ' ')}"
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(if (wrapHeaderInCard) 12.dp else 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (wrapHeaderInCard) {
                        Modifier
                            .ironGlassSurface(tokens)
                            .padding(16.dp)
                    } else {
                        Modifier
                    }
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                ThemeBrandEmblem(
                    theme = tokens.uiTheme,
                    accentOverride = tokens.accentColor,
                    size = 44.dp,
                    iconStyleOverride = tokens.appIconStyle
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    ThemeBrandWordmark(
                        theme = tokens.uiTheme,
                        accentColor = tokens.accentColor,
                        fontSize = 19.sp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "About Velolift",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.palette.onSurfaceVariant
                        )
                        Text(
                            text = appVersionLabel,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Monospace,
                            color = tokens.accentColor
                        )
                    }
                }
            }
            headerTrailing?.invoke()
        }

        if (onCheckOrOpenUpdate != null) {
            val statusLabel = when (updateState) {
                is AppUpdateState.Checking -> lang.t("Memeriksa Pembaruan...", "Checking for Updates...")
                is AppUpdateState.Available -> lang.t(
                    "Update v${updateState.release.versionName} Tersedia",
                    "Update v${updateState.release.versionName} Available"
                )
                is AppUpdateState.Downloading -> lang.t("Mengunduh Update...", "Downloading Update...")
                is AppUpdateState.ReadyToInstall -> lang.t(
                    "Siap Pasang v${updateState.release.versionName}",
                    "Ready to Install v${updateState.release.versionName}"
                )
                is AppUpdateState.NeedsInstallPermission -> lang.t(
                    "Izinkan & Pasang Update",
                    "Allow & Install Update"
                )
                is AppUpdateState.UpToDate -> lang.t("Versi Sudah Terbaru", "Up to Date")
                else -> lang.t("Cek Pembaruan Aplikasi", "Check for App Updates")
            }
            val highlightUpdate = updateState is AppUpdateState.Available ||
                updateState is AppUpdateState.ReadyToInstall ||
                updateState is AppUpdateState.NeedsInstallPermission
            IronPulseTonalSurface(
                onClick = onCheckOrOpenUpdate,
                shape = tokens.buttonShape,
                baseColor = if (highlightUpdate) tokens.accentColor.copy(alpha = 0.18f) else tokens.wellBg,
                border = BorderStroke(
                    1.dp,
                    if (highlightUpdate) tokens.accentColor else tokens.subtleBorderColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("about_check_update_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ThemedIcon(
                            icon = IronPulseIcon.UPDATE_DOWNLOAD,
                            contentDescription = null,
                            tint = if (highlightUpdate) tokens.accentTextColor else tokens.palette.onSurfaceVariant,
                            size = 18.dp
                        )
                        Text(
                            text = statusLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (highlightUpdate) tokens.accentTextColor else tokens.palette.onSurface
                        )
                    }
                    ThemedIcon(
                        icon = IronPulseIcon.CHEVRON_RIGHT,
                        contentDescription = null,
                        tint = tokens.mutedTextColor,
                        size = 18.dp
                    )
                }
            }
        }

        // Credits Hero Box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .ironGlassSurface(tokens, subtle = !wrapHeaderInCard, borderOverride = tokens.accentColor.copy(alpha = 0.3f))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = lang.t("KREDIT & PEMBUAT", "CREDITS & CREATORS"),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp,
                color = tokens.accentColor
            )
            HorizontalDivider(color = tokens.subtleBorderColor)
            AboutCreditRow(
                label = "scripter",
                value = "Fathan, and Artificial intelligence",
                valueColor = tokens.palette.onSurface
            )
            AboutCreditRow(
                label = "concept",
                value = "fathan.",
                valueColor = tokens.accentColor,
                mono = true
            )
        }

        // About the App Box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .ironGlassSurface(tokens, subtle = !wrapHeaderInCard)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = lang.t("Tentang Aplikasi", "About the App"),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurface
            )
            Text(
                text = lang.t(
                    "Velolift dirancang untuk membantu konsistensi jadwal latihan gym Anda setiap minggu, lengkap dengan alarm hari aktif, unggahan ringtone kustom, panduan daftar gerakan harian, catatan beban/set/repetisi, riwayat kalender sesi, serta timer istirahat antar set yang tersinkronisasi ke Cloud.",
                    "Velolift is built to keep your weekly gym schedule consistent—featuring daily workout alarms, custom ringtones, daily movement plans, weight/set/rep logging, a workout history calendar, and cloud-synced rest timers."
                ),
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = tokens.palette.onSurfaceVariant
            )
            HorizontalDivider(color = tokens.subtleBorderColor)
            Text(
                text = listOf(
                    lang.t("Jadwal Mingguan", "Weekly Schedule"),
                    lang.t("Kalender Riwayat", "History Calendar"),
                    lang.t("Ringtone Kustom", "Custom Ringtones"),
                    lang.t("Alarm Background Android", "Android Background Alarms")
                ).joinToString(" · "),
                fontSize = 11.5.sp,
                color = tokens.palette.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AboutCreditRow(
    label: String,
    value: String,
    valueColor: Color,
    mono: Boolean = false
) {
    val tokens = LocalIronPulseTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = tokens.palette.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = if (mono) FontFamily.Monospace else FontFamily.SansSerif,
            color = valueColor,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun ActiveAlarmOverlay(
    alarm: ActiveTestAlarmState,
    snoozeMinutes: Int,
    onStartWorkout: () -> Unit,
    onSnooze: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val infinite = rememberInfiniteTransition(label = "inAppAlarm")
    val pulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "pulse"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .fluidModalEntrance(disabledByPerf = tokens.performance.noAnimations)
                .background(tokens.canvasBg.copy(alpha = 0.96f))
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = lang.t("SIMULASI ALARM LATIHAN", "WORKOUT ALARM PREVIEW"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.8.sp,
                        color = tokens.accentColor
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = alarm.timeLabel,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 44.sp,
                        color = tokens.palette.onSurface
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(144.dp)
                            .scale(if (tokens.performance.noAnimations) 1f else pulse)
                            .background(tokens.accentColor.copy(alpha = 0.16f), tokens.adaptiveCircleOrBoxShape()),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(98.dp)
                                .background(tokens.accentColor, tokens.adaptiveCircleOrBoxShape()),
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                icon = IronPulseIcon.ALARM,
                                contentDescription = null,
                                tint = tokens.onAccentColor,
                                size = 46.dp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = alarm.focusTitle,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.palette.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    IronPulseTonalSurface(
                        shape = tokens.adaptiveShape(999.dp),
                        baseColor = tokens.palette.surfaceContainerHigh,
                        border = BorderStroke(1.dp, tokens.surfaceBorderColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ThemedIcon(IronPulseIcon.MUSIC, contentDescription = null, tint = tokens.accentColor, size = 14.dp)
                            Text(alarm.ringtoneName, fontSize = 12.sp, color = tokens.palette.onSurface)
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IronPulseButton(
                        onClick = onStartWorkout,
                        shape = tokens.buttonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.accentColor,
                            contentColor = tokens.onAccentColor
                        ),
                        modifier = Modifier.fillMaxWidth().height(54.dp)
                    ) {
                        ThemedIcon(IronPulseIcon.EXERCISES, contentDescription = null, tint = tokens.onAccentColor, size = 20.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(lang.t("Matikan & Mulai Latihan", "Dismiss & Start Workout"), fontWeight = FontWeight.Bold)
                    }
                    IronPulseOutlinedButton(
                        onClick = onSnooze,
                        shape = tokens.buttonShape,
                        border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        ThemedIcon(IronPulseIcon.SNOOZE, contentDescription = null, tint = tokens.palette.onSurface, size = 18.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (lang == AppLanguage.EN) "Snooze $snoozeMinutes Min" else "Tunda $snoozeMinutes Menit",
                            color = tokens.palette.onSurface
                        )
                    }
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(lang.t("Tutup", "Dismiss"), color = tokens.palette.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
