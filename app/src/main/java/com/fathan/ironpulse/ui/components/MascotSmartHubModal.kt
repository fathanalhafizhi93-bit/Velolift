package com.fathan.ironpulse.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fathan.ironpulse.model.ActiveSetReminderTarget
import com.fathan.ironpulse.model.DaySchedule
import com.fathan.ironpulse.model.ExerciseTrackingMode
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.MascotProgressionSuggestion
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseOutlinedButton
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.viewmodel.MascotEyeState
import com.fathan.ironpulse.ui.viewmodel.MascotUiState
import com.fathan.ironpulse.ui.viewmodel.RestTimerDisplayState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MascotSmartHubModal(
    mascot: MascotUiState,
    eyeStateFlow: StateFlow<MascotEyeState>,
    restTimerFlow: StateFlow<RestTimerDisplayState>,
    todaySchedule: DaySchedule?,
    suggestions: List<MascotProgressionSuggestion>,
    nextPendingSet: ActiveSetReminderTarget?,
    mascotVoiceEnabled: Boolean,
    restCountdownVoiceEnabled: Boolean,
    activeSetReminderEnabled: Boolean,
    isVoiceSpeaking: Boolean,
    onPokeChat: () -> Unit,
    onReplayVoice: () -> Unit,
    onApplySuggestion: (String) -> Unit,
    onStartRestPreset: (Int, String) -> Unit,
    onStopRest: () -> Unit,
    onOpenWorkoutExercise: (String?) -> Unit,
    onToggleRestCountdownVoice: (Boolean) -> Unit,
    onToggleActiveSetReminder: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val restTimer by restTimerFlow.collectAsStateWithLifecycle()
    val phaseColor = remember(tokens.uiTheme, tokens.timePhase, tokens.accentColor, tokens.palette, tokens.isLightTheme) {
        resolveMascotOrbPalette(
            theme = tokens.uiTheme,
            phase = tokens.timePhase,
            accentColor = tokens.accentColor,
            palette = tokens.palette,
            isLightTheme = tokens.isLightTheme
        ).cardAccent
    }

    val featherChars = 2.8f
    var displayedLine by remember { mutableStateOf(mascot.activeLine) }
    var lastRevealedEventId by remember { mutableIntStateOf(mascot.speechEventId) }
    val textAlphaAnim = remember { Animatable(1f) }
    val headlineRevealAnim = remember { Animatable(mascot.activeLine.headline.length + featherChars) }
    val sublineRevealAnim = remember { Animatable(mascot.activeLine.subline.length + featherChars) }
    var isRevealingHubSpeech by remember { mutableStateOf(false) }

    LaunchedEffect(mascot.speechEventId, noAnim) {
        val nextLine = mascot.activeLine
        val eventId = mascot.speechEventId
        if (noAnim || eventId <= 0) {
            displayedLine = nextLine
            lastRevealedEventId = eventId
            headlineRevealAnim.snapTo(nextLine.headline.length + featherChars)
            sublineRevealAnim.snapTo(nextLine.subline.length + featherChars)
            textAlphaAnim.snapTo(1f)
            isRevealingHubSpeech = false
            return@LaunchedEffect
        }
        if (eventId != lastRevealedEventId || displayedLine != nextLine) {
            isRevealingHubSpeech = true
            textAlphaAnim.animateTo(0f, tween(durationMillis = 100, easing = FastOutSlowInEasing))
            displayedLine = nextLine
            headlineRevealAnim.snapTo(0f)
            sublineRevealAnim.snapTo(0f)
            textAlphaAnim.snapTo(1f)
            val hLen = nextLine.headline.length
            if (hLen > 0) {
                headlineRevealAnim.animateTo(
                    targetValue = hLen + featherChars,
                    animationSpec = tween(durationMillis = (hLen * 16).coerceAtLeast(180), easing = LinearEasing)
                )
            }
            val sLen = nextLine.subline.length
            if (sLen > 0) {
                delay(32L)
                sublineRevealAnim.animateTo(
                    targetValue = sLen + featherChars,
                    animationSpec = tween(durationMillis = (sLen * 11).coerceAtLeast(160), easing = LinearEasing)
                )
            }
            lastRevealedEventId = eventId
            isRevealingHubSpeech = false
        }
    }

    val hubMascotIsTalking = (isVoiceSpeaking || isRevealingHubSpeech) && !noAnim

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.56f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 20.dp)
                    .navigationBarsPadding(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .fluidModalEntrance(disabledByPerf = noAnim)
                        .ironGlassSurface(
                            tokens = tokens,
                            borderOverride = phaseColor.copy(alpha = 0.45f)
                        )
                        .pointerInput(Unit) { detectTapGestures { /* keep card clicks inside modal */ } }
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp)
                        .testTag("mascot_smart_hub"),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                // 1. Living Mascot Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MascotOrbFace(
                        mascot = mascot,
                        eyeStateFlow = eyeStateFlow,
                        size = 54.dp,
                        animActive = true,
                        isTalking = hubMascotIsTalking
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = lang.t("Asisten Velolift", "Velolift Coach"),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = tokens.palette.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            IronPulseTonalSurface(
                                shape = tokens.adaptiveShape(999.dp),
                                baseColor = phaseColor.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, phaseColor.copy(alpha = 0.36f))
                            ) {
                                Text(
                                    text = mascot.personality.label(lang),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = phaseColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = lang.t(
                                "Progres beban lokal & pemandu suara sesi aktif",
                                "Local progressive overload & live session audio guide"
                            ),
                            fontSize = 11.5.sp,
                            color = tokens.mutedTextColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IronPulseTonalSurface(
                        onClick = onDismiss,
                        shape = tokens.adaptiveCircleOrBoxShape(),
                        baseColor = tokens.controlBg,
                        border = BorderStroke(1.dp, tokens.subtleBorderColor),
                        modifier = Modifier.testTag("mascot_hub_close"),
                        visualModifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            ThemedIcon(
                                icon = IronPulseIcon.CLOSE,
                                contentDescription = lang.t("Tutup panel maskot", "Close mascot panel"),
                                tint = tokens.palette.onSurface,
                                size = 18.dp
                            )
                        }
                    }
                }

                // Live mascot bubble + Chat/Voice quick actions
                IronPulseTonalSurface(
                    shape = tokens.subtleCardShape,
                    baseColor = tokens.wellBg,
                    border = BorderStroke(1.dp, phaseColor.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(13.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .graphicsLayer { alpha = textAlphaAnim.value },
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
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
                                Text(
                                    text = shownHeadline,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tokens.palette.onSurface
                                )
                                if (displayedLine.subline.isNotBlank() && (shownSubline.isNotEmpty() || !isRevealingHubSpeech)) {
                                    Text(
                                        text = shownSubline,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        color = tokens.mutedTextColor
                                    )
                                }
                            }
                            AnimatedVisibility(
                                visible = hubMascotIsTalking,
                                enter = fadeIn(tween(150)),
                                exit = fadeOut(tween(180))
                            ) {
                                MascotTalkWavePill(
                                    accentColor = phaseColor,
                                    label = lang.t("Berbicara", "Talking"),
                                    modifier = Modifier
                                        .padding(start = 8.dp)
                                        .testTag("mascot_hub_talking_indicator")
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IronPulseOutlinedButton(
                                onClick = onPokeChat,
                                shape = tokens.buttonShape,
                                border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("mascot_hub_chat_button")
                            ) {
                                ThemedIcon(
                                    icon = IronPulseIcon.SPARKLE,
                                    contentDescription = null,
                                    tint = phaseColor,
                                    size = 15.dp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = lang.t("Sapa / Obrolan", "Chat"),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tokens.palette.onSurface,
                                    maxLines = 1
                                )
                            }
                            IronPulseOutlinedButton(
                                onClick = onReplayVoice,
                                shape = tokens.buttonShape,
                                border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("mascot_hub_speak_button")
                            ) {
                                ThemedIcon(
                                    icon = IronPulseIcon.VOLUME,
                                    contentDescription = null,
                                    tint = phaseColor,
                                    size = 15.dp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = lang.t("Putar Suara", "Speak"),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tokens.palette.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = tokens.subtleBorderColor)

                // 2. Automatic Local Progressive Overload Suggestions
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mascot_hub_progression_section"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lang.t("Saran Progres Beban Hari Ini", "Today's Overload Suggestions"),
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = tokens.palette.onSurface
                            )
                            Text(
                                text = lang.t(
                                    "Dihitung otomatis dari ketuntasan set pada sesi latihan terakhirmu.",
                                    "Calculated locally from completed sets in your recent history."
                                ),
                                fontSize = 11.sp,
                                color = tokens.mutedTextColor
                            )
                        }
                        if (suggestions.isNotEmpty()) {
                            IronPulseTonalSurface(
                                shape = tokens.adaptiveCircleOrBoxShape(),
                                baseColor = tokens.accentColor.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, tokens.accentColor.copy(alpha = 0.34f))
                            ) {
                                Text(
                                    text = "${suggestions.size}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tokens.accentTextColor,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    if (suggestions.isEmpty()) {
                        IronPulseTonalSurface(
                            shape = tokens.subtleCardShape,
                            baseColor = tokens.wellBg,
                            border = BorderStroke(1.dp, tokens.subtleBorderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mascot_hub_progression_empty")
                        ) {
                            Text(
                                text = if (todaySchedule == null || !todaySchedule.isGymDay) {
                                    lang.t(
                                        "Hari ini adalah Rest Day. Pilih hari gym atau nikmati pemulihan otot!",
                                        "Today is a Rest Day. Enjoy recovery or review your schedule!"
                                    )
                                } else {
                                    lang.t(
                                        "Belum ada saran kenaikan beban — selesaikan seluruh target set gerakan hari ini dulu agar maskot bisa menghitung target berikutnya.",
                                        "No overload bumps yet — complete all target sets for today's exercises so your coach can recommend the next jump."
                                    )
                                },
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = tokens.mutedTextColor,
                                modifier = Modifier.padding(13.dp)
                            )
                        }
                    } else {
                        suggestions.forEach { suggestion ->
                            ProgressionSuggestionCard(
                                suggestion = suggestion,
                                onApply = { onApplySuggestion(suggestion.exerciseId) }
                            )
                        }
                    }
                }

                HorizontalDivider(color = tokens.subtleBorderColor)

                // 3. Rest Timer & Active Set Reminder Controls
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mascot_hub_timer_section"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = lang.t("Timer Istirahat & Pemandu Set", "Rest Timer & Set Guide"),
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.palette.onSurface
                    )

                    // Live Rest or Next Pending Set Card
                    IronPulseTonalSurface(
                        shape = tokens.subtleCardShape,
                        baseColor = if (restTimer.isActive) {
                            lerp(tokens.wellBg, tokens.infoColor, 0.14f)
                        } else {
                            tokens.wellBg
                        },
                        border = BorderStroke(
                            1.dp,
                            if (restTimer.isActive) tokens.infoColor.copy(alpha = 0.45f) else tokens.subtleBorderColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(tokens.buttonShape)
                                    .background(
                                        if (restTimer.isActive) tokens.infoColor.copy(alpha = 0.18f)
                                        else tokens.accentColor.copy(alpha = 0.14f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                ThemedIcon(
                                    icon = if (restTimer.isActive) IronPulseIcon.TIMER else IronPulseIcon.FLAME,
                                    contentDescription = null,
                                    tint = if (restTimer.isActive) tokens.infoColor else tokens.accentTextColor,
                                    size = 20.dp
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                if (restTimer.isActive) {
                                    Text(
                                        text = "${lang.t("Istirahat", "Resting")} · ${GymModelHelpers.formatRestDuration(restTimer.remainingSeconds)}",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = tokens.palette.onSurface
                                    )
                                    Text(
                                        text = restTimer.exerciseName.ifBlank {
                                            lang.t("Bersiap untuk set berikutnya", "Get ready for next set")
                                        },
                                        fontSize = 11.5.sp,
                                        color = tokens.mutedTextColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                } else if (nextPendingSet != null) {
                                    Text(
                                        text = lang.t(
                                            "Set ${nextPendingSet.nextSetNumber}/${nextPendingSet.totalSets} · ${nextPendingSet.exerciseName}",
                                            "Set ${nextPendingSet.nextSetNumber}/${nextPendingSet.totalSets} · ${nextPendingSet.exerciseName}"
                                        ),
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tokens.palette.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = lang.t(
                                            "Siap dilanjutkan di layar Latihan",
                                            "Ready to resume in Workout"
                                        ),
                                        fontSize = 11.5.sp,
                                        color = tokens.mutedTextColor
                                    )
                                } else {
                                    Text(
                                        text = lang.t("Timer Istirahat Siap", "Rest Timer Ready"),
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tokens.palette.onSurface
                                    )
                                    Text(
                                        text = lang.t(
                                            "Mulai timer cepat di bawah ini kapan saja.",
                                            "Start a quick rest timer below anytime."
                                        ),
                                        fontSize = 11.5.sp,
                                        color = tokens.mutedTextColor
                                    )
                                }
                            }
                            if (nextPendingSet != null && !restTimer.isActive) {
                                IronPulseButton(
                                    onClick = { onOpenWorkoutExercise(nextPendingSet.exerciseId) },
                                    shape = tokens.buttonShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = tokens.accentColor,
                                        contentColor = tokens.onAccentColor
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("mascot_hub_open_workout")
                                ) {
                                    Text(
                                        text = lang.t("Buka Set", "Open Set"),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Quick Rest Presets
                    val secUnit = lang.t("d", "s")
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val activeExerciseLabel = nextPendingSet?.exerciseName
                            ?: todaySchedule?.exercises?.firstOrNull()?.name
                            ?: ""
                        listOf(60, 90, 120).forEach { secs ->
                            IronPulseTonalSurface(
                                onClick = { onStartRestPreset(secs, activeExerciseLabel) },
                                shape = tokens.buttonShape,
                                baseColor = tokens.controlBg,
                                border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                                modifier = Modifier.testTag("mascot_hub_rest_$secs"),
                                visualModifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    ThemedIcon(
                                        icon = IronPulseIcon.PLAY,
                                        contentDescription = null,
                                        tint = tokens.accentTextColor,
                                        size = 14.dp
                                    )
                                    Text(
                                        text = "$secs$secUnit",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tokens.palette.onSurface
                                    )
                                }
                            }
                        }

                        if (restTimer.isActive) {
                            IronPulseTonalSurface(
                                onClick = onStopRest,
                                shape = tokens.buttonShape,
                                baseColor = tokens.dangerColor.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, tokens.dangerColor.copy(alpha = 0.42f)),
                                modifier = Modifier.testTag("mascot_hub_rest_stop"),
                                visualModifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    ThemedIcon(
                                        icon = IronPulseIcon.STOP,
                                        contentDescription = null,
                                        tint = tokens.dangerColor,
                                        size = 14.dp
                                    )
                                    Text(
                                        text = lang.t("Hentikan", "Stop"),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tokens.dangerColor
                                    )
                                }
                            }
                        }
                    }

                    // Voice Countdown & Active Set Reminder Switches (Strictly inside Smart Mascot Hub)
                    MascotToggleRow(
                        title = lang.t("Hitungan Suara Rest Timer", "Rest Timer Voice Countdown"),
                        subtitle = if (mascotVoiceEnabled) {
                            lang.t(
                                "Maskot membacakan 10 detik terakhir lalu 5, 4, 3, 2, 1, Lanjut!",
                                "Mascot calls out 10 seconds left then 5, 4, 3, 2, 1, Go!"
                            )
                        } else {
                            lang.t(
                                "Suara utama maskot sedang nonaktif — aktifkan suara di Alarm untuk mendengar hitungan.",
                                "Main mascot voice is off — enable voice in Alarm settings to hear audio cues."
                            )
                        },
                        checked = restCountdownVoiceEnabled,
                        onCheckedChange = onToggleRestCountdownVoice,
                        switchTag = "mascot_hub_voice_countdown_switch"
                    )

                    MascotToggleRow(
                        title = lang.t("Pengingat Set Aktif", "Active Set Reminder"),
                        subtitle = lang.t(
                            "Mengingatkan otomatis jika jeda antar set terlalu lama saat latihan berjalan.",
                            "Automatically nudges you if you pause too long between sets."
                        ),
                        checked = activeSetReminderEnabled,
                        onCheckedChange = onToggleActiveSetReminder,
                        switchTag = "mascot_hub_set_reminder_switch"
                    )
                }
            }
            }
        }
    }
}

@Composable
private fun ProgressionSuggestionCard(
    suggestion: MascotProgressionSuggestion,
    onApply: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val fromLabel = when {
        suggestion.trackingMode == ExerciseTrackingMode.TIMER -> "${suggestion.currentDurationSeconds}${lang.t("d", "s")}"
        suggestion.usesWeight -> "${GymModelHelpers.formatWeight(suggestion.currentWeightKg)} kg"
        else -> "${suggestion.currentReps} rep"
    }
    val toLabel = when {
        suggestion.trackingMode == ExerciseTrackingMode.TIMER -> "${suggestion.suggestedDurationSeconds}${lang.t("d", "s")}"
        suggestion.usesWeight -> "${GymModelHelpers.formatWeight(suggestion.suggestedWeightKg)} kg"
        else -> "${suggestion.suggestedReps} rep"
    }

    IronPulseTonalSurface(
        shape = tokens.subtleCardShape,
        baseColor = if (suggestion.isApplied) {
            lerp(tokens.wellBg, tokens.successColor, 0.12f)
        } else {
            tokens.wellBg
        },
        border = BorderStroke(
            1.dp,
            if (suggestion.isApplied) tokens.successColor.copy(alpha = 0.45f) else tokens.accentColor.copy(alpha = 0.30f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mascot_suggestion_card_${suggestion.exerciseId}")
    ) {
        Column(
            modifier = Modifier.padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = suggestion.exerciseName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.palette.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = lang.t(suggestion.lastSummaryId, suggestion.lastSummaryEn),
                        fontSize = 11.5.sp,
                        color = tokens.mutedTextColor
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                IronPulseTonalSurface(
                    shape = tokens.buttonShape,
                    baseColor = tokens.accentColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, tokens.accentColor.copy(alpha = 0.34f))
                ) {
                    Text(
                        text = "$fromLabel → $toLabel",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.accentTextColor,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = lang.t(suggestion.reasonId, suggestion.reasonEn),
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                color = tokens.palette.onSurfaceVariant
            )

            if (suggestion.isApplied) {
                IronPulseTonalSurface(
                    shape = tokens.buttonShape,
                    baseColor = tokens.successColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, tokens.successColor.copy(alpha = 0.44f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mascot_applied_badge_${suggestion.exerciseId}"),
                    visualModifier = Modifier.defaultMinSize(minHeight = 44.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ThemedIcon(
                            icon = IronPulseIcon.CHECK_CIRCLE,
                            contentDescription = null,
                            tint = tokens.successColor,
                            size = 16.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = lang.t("Diterapkan ke Jadwal & Hari Ini", "Applied to Schedule & Today"),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.successColor
                        )
                    }
                }
            } else {
                IronPulseButton(
                    onClick = onApply,
                    shape = tokens.buttonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.accentColor,
                        contentColor = tokens.onAccentColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("mascot_apply_suggestion_${suggestion.exerciseId}")
                ) {
                    ThemedIcon(
                        icon = IronPulseIcon.CHECK,
                        contentDescription = null,
                        tint = tokens.onAccentColor,
                        size = 16.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = lang.t("Terapkan $toLabel", "Apply $toLabel"),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun MascotToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchTag: String
) {
    val tokens = LocalIronPulseTokens.current
    IronPulseTonalSurface(
        shape = tokens.subtleCardShape,
        baseColor = tokens.wellBg,
        border = BorderStroke(1.dp, tokens.subtleBorderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .padding(horizontal = 13.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onCheckedChange(!checked) },
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = tokens.mutedTextColor
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = tokens.onAccentColor,
                    checkedTrackColor = tokens.accentColor,
                    uncheckedThumbColor = tokens.mutedTextColor,
                    uncheckedTrackColor = tokens.controlBg
                ),
                modifier = Modifier.testTag(switchTag)
            )
        }
    }
}

@Composable
private fun MascotTalkWavePill(
    accentColor: Color,
    label: String,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "talkWaveBars")
    val bar1 by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(260, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar1"
    )
    val bar2 by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 0.32f,
        animationSpec = infiniteRepeatable(
            animation = tween(210, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar2"
    )
    val bar3 by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(290, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar3"
    )

    val tokens = LocalIronPulseTokens.current
    IronPulseTonalSurface(
        shape = tokens.adaptiveShape(999.dp),
        baseColor = accentColor.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.38f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.height(12.dp)
            ) {
                listOf(bar1, bar2, bar3).forEach { frac ->
                    Box(
                        modifier = Modifier
                            .width(2.5.dp)
                            .height((11f * frac).dp.coerceAtLeast(3.dp))
                            .clip(tokens.adaptiveShape(999.dp))
                            .background(accentColor)
                    )
                }
            }
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
        }
    }
}

