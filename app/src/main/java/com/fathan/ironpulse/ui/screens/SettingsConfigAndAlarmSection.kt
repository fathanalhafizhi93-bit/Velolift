package com.fathan.ironpulse.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.BuiltinRingtoneSpec
import com.fathan.ironpulse.model.CustomRingtone
import com.fathan.ironpulse.model.MascotPersonality
import com.fathan.ironpulse.model.PerformancePreferences
import com.fathan.ironpulse.model.PerformancePresetId
import com.fathan.ironpulse.model.RingtoneStorageMode
import com.fathan.ironpulse.model.TimePhasePose
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.IronPulseMotion
import com.fathan.ironpulse.ui.components.IronPulseSlider
import com.fathan.ironpulse.ui.components.IronPulseToggle
import com.fathan.ironpulse.ui.components.MascotOrbFace
import com.fathan.ironpulse.ui.components.ThemedIcon
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseIconButton
import com.fathan.ironpulse.ui.theme.IronPulseOutlinedButton
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.viewmodel.GymViewModel
import com.fathan.ironpulse.ui.viewmodel.IronPulseUiState
import com.fathan.ironpulse.ui.viewmodel.MascotEyeState
import com.fathan.ironpulse.ui.viewmodel.MascotUiState
import kotlinx.coroutines.flow.StateFlow

@Composable
internal fun MascotPersonalitySettingsCard(
    selected: MascotPersonality,
    eyeStateFlow: StateFlow<MascotEyeState>?,
    onSelect: (MascotPersonality) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    var switchBurstTick by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mascot_personality_card")
            .ironGlassSurface(tokens)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = lang.t("Kepribadian Maskot Pulse", "Pulse Mascot Personality"),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurface
            )
            Text(
                text = lang.t(
                    "Karakter, ekspresi & suara maskot Pulse",
                    "Pulse voice, mood & dialogue style"
                ),
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = tokens.mutedTextColor
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MascotPersonality.entries.forEach { personality ->
                val isSelected = selected == personality
                val previewPose = if (personality == MascotPersonality.COACH) {
                    TimePhasePose.SALUTE
                } else {
                    TimePhasePose.PERK
                }
                val previewMascot = remember(personality, previewPose) {
                    MascotUiState(
                        personality = personality,
                        activeTimePose = previewPose,
                        urgentMood = null
                    )
                }
                val cardBg by animateColorAsState(
                    targetValue = if (isSelected) {
                        lerp(tokens.controlBg, tokens.accentColor, if (tokens.isLightTheme) 0.14f else 0.16f)
                    } else {
                        tokens.palette.surfaceContainerLow
                    },
                    animationSpec = tween(if (noAnim) 0 else 220),
                    label = "personaCardBg_${personality.wireValue}"
                )
                val cardBorderColor by animateColorAsState(
                    targetValue = if (isSelected) tokens.accentColor else tokens.dividerColor,
                    animationSpec = tween(if (noAnim) 0 else 220),
                    label = "personaCardBorder_${personality.wireValue}"
                )

                IronPulseTonalSurface(
                    onClick = {
                        if (selected != personality) {
                            switchBurstTick += 1
                        }
                        onSelect(personality)
                    },
                    shape = tokens.cardShape,
                    baseColor = cardBg,
                    isAccent = false,
                    pressedScale = 0.96f,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = cardBorderColor
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("personality_card_${personality.wireValue}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            MascotOrbFace(
                                mascot = previewMascot,
                                eyeStateFlow = if (isSelected) eyeStateFlow else null,
                                size = 54.dp,
                                animActive = isSelected,
                                switchPulseKey = if (isSelected) switchBurstTick else 0
                            )
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(22.dp)
                                        .clip(tokens.adaptiveShape(4.dp))
                                        .background(tokens.accentColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    ThemedIcon(
                                        icon = IronPulseIcon.CHECK,
                                        contentDescription = lang.t("Aktif", "Active"),
                                        tint = tokens.onAccentColor,
                                        size = 13.dp
                                    )
                                }
                            }
                        }

                        Text(
                            text = personality.label(lang),
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) tokens.accentTextColor else tokens.palette.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = personality.tagline(lang),
                            fontSize = 11.sp,
                            lineHeight = 14.5.sp,
                            color = tokens.mutedTextColor,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun PerformanceSettingsCard(
    perf: PerformancePreferences,
    onApplyPreset: (PerformancePresetId) -> Unit,
    onUpdatePerf: (Boolean?, Boolean?, Boolean?) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations

    val activePreset: PerformancePresetId? = when (perf) {
        PerformancePreferences() -> PerformancePresetId.BALANCED
        PerformancePreferences(noAnimations = false, noAmbientGlow = true, staticMascot = false) -> PerformancePresetId.BATTERY
        PerformancePreferences(noAnimations = true, noAmbientGlow = true, staticMascot = true) -> PerformancePresetId.ULTRA
        else -> null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = lang.t("Profil Performa Cepat", "Quick Performance Profiles"),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurface,
                modifier = Modifier.weight(1f)
            )
            if (activePreset == null) {
                Text(
                    text = lang.t("Kustom", "Custom"),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.mutedTextColor
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                PerformancePresetId.BALANCED to lang.t("Seimbang", "Balanced"),
                PerformancePresetId.BATTERY to lang.t("Hemat Daya", "Battery"),
                PerformancePresetId.ULTRA to lang.t("Ultra Ringan", "Ultra Light")
            ).forEach { (preset, label) ->
                val isSelected = activePreset == preset
                val presetBaseColor by animateColorAsState(
                    targetValue = if (isSelected) lerp(tokens.controlBg, tokens.accentColor, 0.16f) else tokens.wellBg,
                    animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                    label = "perfPresetBg_${preset.name}"
                )
                val presetBorderColor by animateColorAsState(
                    targetValue = if (isSelected) tokens.accentColor else tokens.dividerColor,
                    animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                    label = "perfPresetBorder_${preset.name}"
                )
                IronPulseTonalSurface(
                    onClick = { onApplyPreset(preset) },
                    shape = tokens.buttonShape,
                    baseColor = presetBaseColor,
                    isAccent = false,
                    pressedScale = 0.96f,
                    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, presetBorderColor),
                    modifier = Modifier.weight(1f),
                    visualModifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (isSelected) {
                            ThemedIcon(
                                icon = IronPulseIcon.CHECK,
                                contentDescription = null,
                                tint = tokens.accentTextColor,
                                size = 14.dp
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) tokens.accentTextColor else tokens.palette.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = tokens.dividerColor)

        PerformanceSwitchRow(
            title = lang.t("Tanpa Animasi Gerak", "Disable Animations"),
            subtitle = lang.t("Transisi layar instan", "Instant screen transitions"),
            checked = perf.noAnimations,
            onCheckedChange = { onUpdatePerf(it, null, null) },
            switchModifier = Modifier.testTag("settings_disable_animations_switch")
        )
        PerformanceSwitchRow(
            title = lang.t("Tanpa Cahaya Ambient", "Disable Ambient Glow"),
            subtitle = lang.t("Tanpa sorot radial", "Clean solid background"),
            checked = perf.noAmbientGlow,
            onCheckedChange = { onUpdatePerf(null, it, null) },
            switchModifier = Modifier.testTag("settings_disable_ambient_glow_switch")
        )
        PerformanceSwitchRow(
            title = lang.t("Maskot Statis", "Static Mascot"),
            subtitle = lang.t("Hentikan gerak maskot", "Pause mascot motion"),
            checked = perf.staticMascot,
            onCheckedChange = { onUpdatePerf(null, null, it) },
            switchModifier = Modifier.testTag("settings_static_mascot_switch")
        )
    }
}

@Composable
internal fun PerformanceSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchModifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(text = title, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = tokens.palette.onSurface)
            Text(text = subtitle, fontSize = 11.5.sp, color = tokens.palette.onSurfaceVariant)
        }
        IronPulseToggle(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = switchModifier
        )
    }
}

@Composable
internal fun AlarmAudioSettingsCard(
    state: IronPulseUiState,
    viewModel: GymViewModel,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val profile = state.profile
    val volumeFloat = (profile?.volume ?: 0.85).toFloat().coerceIn(0.1f, 1.0f)
    val snoozeMinutes = profile?.snoozeMinutes ?: 5
    val autoStartRest = profile?.autoStartRestTimer ?: true

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = lang.t("Volume & Pengatur Waktu", "Volume & Timing"),
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurface
            )
            Text(
                text = "${(volumeFloat * 100).toInt()}%",
                fontFamily = tokens.fontPack.monoFont,
                fontWeight = FontWeight.Bold,
                color = tokens.accentTextColor
            )
        }

        IronPulseSlider(
            value = volumeFloat,
            onValueChange = { viewModel.updateProfile(volume = it.toDouble()) },
            valueRange = 0.1f..1.0f,
            modifier = Modifier.fillMaxWidth()
        )

        HorizontalDivider(color = tokens.dividerColor)

        Text(
            text = lang.t("Durasi Tunda (Snooze)", "Snooze Duration"),
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = tokens.palette.onSurface
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val noAnim = tokens.performance.noAnimations
            listOf(5, 10, 15).forEach { mins ->
                val active = snoozeMinutes == mins
                val chipBg by animateColorAsState(
                    targetValue = if (active) tokens.accentColor else tokens.wellBg,
                    animationSpec = tween(if (noAnim) 0 else 180),
                    label = "snoozeChipBg_$mins"
                )
                val chipText by animateColorAsState(
                    targetValue = if (active) tokens.onAccentColor else tokens.palette.onSurface,
                    animationSpec = tween(if (noAnim) 0 else 180),
                    label = "snoozeChipText_$mins"
                )
                IronPulseTonalSurface(
                    onClick = { viewModel.updateProfile(snoozeMinutes = mins) },
                    shape = tokens.buttonShape,
                    baseColor = chipBg,
                    isAccent = active,
                    pressedScale = 0.96f,
                    border = BorderStroke(1.dp, if (active) tokens.accentColor else tokens.dividerColor),
                    modifier = Modifier.weight(1f),
                    visualModifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = if (lang == AppLanguage.EN) "$mins Min" else "$mins Menit",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = chipText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        HorizontalDivider(color = tokens.dividerColor)

        PerformanceSwitchRow(
            title = lang.t("Timer Istirahat Otomatis", "Auto-Start Rest Timer"),
            subtitle = lang.t("Mulai otomatis tiap set selesai", "Auto-start on set completion"),
            checked = autoStartRest,
            onCheckedChange = { viewModel.updateProfile(autoStartRestTimer = it) }
        )
    }
}

@Composable
internal fun AlarmFeedbackSettingsCard(
    state: IronPulseUiState,
    viewModel: GymViewModel,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = lang.t("Umpan Balik & Suara", "Feedback & Voice"),
            fontSize = 15.5.sp,
            fontWeight = FontWeight.Bold,
            color = tokens.palette.onSurface
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = lang.t("Haptik Taktil", "Tactile Haptics"),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.palette.onSurface
                )
                Text(
                    text = lang.t("Getaran tombol & timer", "Set & timer pulses"),
                    fontSize = 11.5.sp,
                    color = tokens.palette.onSurfaceVariant
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IronPulseTonalSurface(
                    onClick = { viewModel.testHapticPattern() },
                    shape = tokens.buttonShape,
                    baseColor = tokens.wellBg,
                    pressedScale = 0.94f,
                    border = BorderStroke(1.dp, tokens.dividerColor),
                    visualModifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                ) {
                    Text(
                        text = lang.t("Uji", "Test"),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.accentTextColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
                IronPulseToggle(
                    checked = state.appPrefs.hapticsEnabled,
                    onCheckedChange = { viewModel.setHapticsEnabled(it) }
                )
            }
        }

        HorizontalDivider(color = tokens.dividerColor)

        PerformanceSwitchRow(
            title = lang.t("Suara Maskot Pulse (TTS)", "Pulse Mascot Voice (TTS)"),
            subtitle = lang.t("Bacakan dialog penyemangat", "Speak companion lines"),
            checked = state.appPrefs.mascotVoiceEnabled,
            onCheckedChange = { viewModel.setMascotVoiceEnabled(it) }
        )
    }
}

@Composable
internal fun AlarmDiagnosticsCard(
    state: IronPulseUiState,
    viewModel: GymViewModel,
    onRequestNotificationPermission: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val notificationsEnabled = state.profile?.notificationsEnabled ?: true

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = lang.t("Diagnostik Alarm Android", "Android Alarm Diagnostics"),
            fontSize = 15.5.sp,
            fontWeight = FontWeight.Bold,
            color = tokens.palette.onSurface
        )

        PerformanceSwitchRow(
            title = lang.t("Aktifkan Alarm Terjadwal", "Enable Scheduled Alarms"),
            subtitle = lang.t("Sinkron ke alarm perangkat", "Sync to Android alarms"),
            checked = notificationsEnabled,
            onCheckedChange = { enabled ->
                if (enabled && !state.hasNotificationPermission) {
                    onRequestNotificationPermission()
                } else {
                    viewModel.updateProfile(notificationsEnabled = enabled)
                }
            }
        )

        HorizontalDivider(color = tokens.dividerColor)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lang.t("Izin Notifikasi", "Notification Permission"),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.palette.onSurface
                )
                Text(
                    text = if (state.hasNotificationPermission) lang.t("Diizinkan", "Granted") else lang.t("Belum diizinkan", "Missing"),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (state.hasNotificationPermission) tokens.successColor else tokens.warningColor
                )
            }
            if (!state.hasNotificationPermission) {
                IronPulseButton(
                    onClick = onRequestNotificationPermission,
                    shape = tokens.buttonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.accentColor,
                        contentColor = tokens.onAccentColor
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Text(lang.t("Izinkan", "Allow"), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                ThemedIcon(IronPulseIcon.CHECK_CIRCLE, contentDescription = null, tint = tokens.successColor, size = 20.dp)
            }
        }

        HorizontalDivider(color = tokens.dividerColor)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lang.t("Exact Alarm Android", "Android Exact Alarm"),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.palette.onSurface
                )
                Text(
                    text = if (state.canScheduleExactAlarms) lang.t("Aktif (Presisi)", "Active (Exact)") else lang.t("Perlu izin sistem", "Needs system permission"),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (state.canScheduleExactAlarms) tokens.successColor else tokens.warningColor
                )
            }
            IronPulseOutlinedButton(
                onClick = onOpenExactAlarmSettings,
                shape = tokens.buttonShape,
                border = BorderStroke(1.dp, tokens.dividerColor),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text(lang.t("Atur", "Manage"), fontSize = 12.sp, color = tokens.palette.onSurface)
            }
        }

        IronPulseButton(
            onClick = { viewModel.schedule5SecondNativeTestAlarm() },
            shape = tokens.buttonShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = tokens.accentColor,
                contentColor = tokens.onAccentColor
            ),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            ThemedIcon(IronPulseIcon.ALARM, contentDescription = null, size = 18.dp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(lang.t("Uji Alarm Latar Belakang (5 Detik)", "Test Background Alarm (5s)"), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun RingtoneManagerHeaderCard(
    uploading: Boolean,
    onPickCustomRingtone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = lang.t("Pengelola Nada Dering", "Ringtone Manager"),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = tokens.palette.onSurface
        )
        Text(
            text = lang.t(
                "Pilih nada bawaan atau unggah file MP3/WAV/OGG/M4A dari penyimpanan HP untuk Alarm Gym maupun Nada Timer Istirahat.",
                "Pick built-in synth tones or upload MP3/WAV/OGG/M4A audio from your phone for Gym Alarms and Rest Timers."
            ),
            fontSize = 12.5.sp,
            color = tokens.palette.onSurfaceVariant
        )

        IronPulseOutlinedButton(
            onClick = onPickCustomRingtone,
            enabled = !uploading,
            shape = tokens.buttonShape,
            border = BorderStroke(1.dp, tokens.accentTextColor.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            if (uploading) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = tokens.accentTextColor)
                Spacer(modifier = Modifier.width(8.dp))
                Text(lang.t("Mengimpor Audio...", "Importing Audio..."), color = tokens.accentTextColor, fontWeight = FontWeight.Bold)
            } else {
                ThemedIcon(IronPulseIcon.ADD, contentDescription = null, tint = tokens.accentTextColor, size = 18.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(lang.t("Pilih File Audio dari HP", "Pick Audio File from Phone"), color = tokens.accentTextColor, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun CustomRingtoneItemCard(
    tone: CustomRingtone,
    isPreviewing: Boolean,
    isAlarmDefault: Boolean,
    isRestDefault: Boolean,
    onPreview: () -> Unit,
    onDelete: () -> Unit,
    onAssignAlarm: () -> Unit,
    onAssignRest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val sizeKb = (tone.sizeBytes / 1024L).coerceAtLeast(1L)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens, subtle = true)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IronPulseTonalSurface(
                onClick = onPreview,
                shape = tokens.buttonShape,
                baseColor = if (isPreviewing) tokens.accentColor else tokens.wellBg,
                isAccent = isPreviewing,
                border = BorderStroke(1.dp, if (isPreviewing) tokens.accentColor else tokens.dividerColor),
                visualModifier = Modifier.size(38.dp)
            ) {
                ThemedIcon(
                    icon = if (isPreviewing) IronPulseIcon.STOP else IronPulseIcon.PLAY,
                    contentDescription = "Preview",
                    tint = if (isPreviewing) tokens.onAccentColor else tokens.accentTextColor,
                    size = 18.dp
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tone.name,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${sizeKb} KB · ${if (tone.storageMode == RingtoneStorageMode.CLOUD) "Cloud Sync" else lang.t("Lokal HP", "Local File")}",
                    fontSize = 11.sp,
                    color = tokens.palette.onSurfaceVariant
                )
            }

            IronPulseIconButton(
                onClick = onDelete
            ) {
                ThemedIcon(
                    icon = IronPulseIcon.DELETE,
                    contentDescription = "Delete",
                    tint = tokens.dangerColor,
                    size = 18.dp
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RingtoneAssignChip(
                label = lang.t("Alarm Gym", "Gym Alarm"),
                active = isAlarmDefault,
                onClick = onAssignAlarm,
                modifier = Modifier.weight(1f)
            )
            RingtoneAssignChip(
                label = lang.t("Nada Istirahat", "Rest Chime"),
                active = isRestDefault,
                onClick = onAssignRest,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
internal fun BuiltinRingtoneItemCard(
    spec: BuiltinRingtoneSpec,
    isPreviewing: Boolean,
    isAlarmDefault: Boolean,
    isRestDefault: Boolean,
    onPreview: () -> Unit,
    onAssignAlarm: () -> Unit,
    onAssignRest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens, subtle = true)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IronPulseTonalSurface(
                onClick = onPreview,
                shape = tokens.buttonShape,
                baseColor = if (isPreviewing) tokens.accentColor else tokens.wellBg,
                isAccent = isPreviewing,
                border = BorderStroke(1.dp, if (isPreviewing) tokens.accentColor else tokens.dividerColor),
                visualModifier = Modifier.size(38.dp)
            ) {
                ThemedIcon(
                    icon = if (isPreviewing) IronPulseIcon.STOP else IronPulseIcon.PLAY,
                    contentDescription = "Preview",
                    tint = tokens.accentTextColor,
                    size = 18.dp
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = spec.name,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.palette.onSurface
                    )
                    Text(
                        text = lang.t(spec.patternLabelId, spec.patternLabelEn),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = tokens.accentTextColor
                    )
                }
                Text(
                    text = lang.t(spec.descriptionId, spec.descriptionEn),
                    fontSize = 11.5.sp,
                    color = tokens.palette.onSurfaceVariant
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RingtoneAssignChip(
                label = lang.t("Alarm Gym", "Gym Alarm"),
                active = isAlarmDefault,
                onClick = onAssignAlarm,
                modifier = Modifier.weight(1f)
            )
            RingtoneAssignChip(
                label = lang.t("Nada Istirahat", "Rest Chime"),
                active = isRestDefault,
                onClick = onAssignRest,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun RingtoneAssignChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val chipShape = tokens.buttonShape
    IronPulseTonalSurface(
        onClick = onClick,
        shape = chipShape,
        baseColor = if (active) lerp(tokens.wellBg, tokens.accentColor, 0.16f) else tokens.wellBg,
        isAccent = false,
        pressedScale = 0.95f,
        border = BorderStroke(1.dp, if (active) tokens.accentColor else tokens.dividerColor),
        modifier = modifier,
        visualModifier = Modifier.defaultMinSize(minHeight = 44.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (active) {
                ThemedIcon(IronPulseIcon.CHECK, contentDescription = null, tint = tokens.accentTextColor, size = 14.dp)
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (active) tokens.accentTextColor else tokens.mutedTextColor,
                maxLines = 1
            )
        }
    }
}
