package com.fathan.ironpulse.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.ClockFormat
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.WorkoutAnalyticsEvaluator
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.ThemedIcon
import com.fathan.ironpulse.ui.components.ThemedIronDialog
import com.fathan.ironpulse.ui.components.tactilePress
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseOutlinedButton
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.LocalTabActive
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.theme.ironTonalControl
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.fathan.ironpulse.ui.components.localizedUpdateErrorMessage
import com.fathan.ironpulse.ui.viewmodel.AppUpdateState
import com.fathan.ironpulse.ui.viewmodel.IronPulseUiState
import com.fathan.ironpulse.ui.viewmodel.PendingBackupImport
import com.fathan.ironpulse.update.GitHubAppUpdater
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun ProfileHeroCard(
    state: IronPulseUiState,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val profile = state.profile
    val rawName = profile?.displayName?.takeIf { it.isNotBlank() }
        ?: (profile?.email ?: state.userEmail)?.takeIf { !state.isLocalMode }?.substringBefore("@")
        ?: lang.t("Atlet", "Athlete")
    val avatarInitial = rawName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "A"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(tokens.adaptiveCircleOrBoxShape())
                    .background(
                        Brush.linearGradient(
                            listOf(tokens.accentColor, tokens.palette.tertiary)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = avatarInitial,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.onAccentColor
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = rawName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.palette.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (state.isLocalMode) {
                        lang.t("Penyimpanan lokal perangkat", "Stored on device")
                    } else {
                        profile?.email ?: state.userEmail ?: "-"
                    },
                    fontSize = 12.sp,
                    color = tokens.mutedTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val syncBadgeShape = tokens.buttonShape
            val badgeTint = when {
                state.isLocalMode -> tokens.accentTextColor
                state.isOffline -> tokens.warningColor
                else -> tokens.successColor
            }
            IronPulseTonalSurface(
                shape = syncBadgeShape,
                baseColor = badgeTint.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, badgeTint.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ThemedIcon(
                        icon = when {
                            state.isLocalMode -> IronPulseIcon.LOCK
                            state.isOffline -> IronPulseIcon.CLOUD_OFF
                            else -> IronPulseIcon.CLOUD_DONE
                        },
                        contentDescription = null,
                        tint = badgeTint,
                        size = 13.dp
                    )
                    Text(
                        text = when {
                            state.isLocalMode -> lang.t("Lokal HP", "On Device")
                            state.isOffline -> lang.t("Offline", "Offline")
                            else -> lang.t("Sinkron", "Synced")
                        },
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeTint
                    )
                }
            }
        }

        HorizontalDivider(color = tokens.dividerColor)

        Text(
            text = when {
                state.isLocalMode -> lang.t(
                    "Mode Lokal — data tersimpan privat di perangkat.",
                    "Local Mode — data stays private on this device."
                )
                state.isOffline -> lang.t(
                    "Mode Offline — sinkron otomatis saat online.",
                    "Offline Mode — auto-syncs once online."
                )
                else -> lang.t(
                    "Sinkronisasi Cloud Firestore aktif.",
                    "Real-time Cloud sync active."
                )
            },
            fontSize = 11.5.sp,
            color = tokens.mutedTextColor
        )
    }
}

@Composable
internal fun ProfileDisplayNameCard(
    state: IronPulseUiState,
    onSaveName: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val profile = state.profile
    var nameDraft by remember(profile?.displayName) { mutableStateOf(profile?.displayName ?: "") }
    var savedFeedback by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = lang.t("Nama Panggilan Atlet", "Athlete Display Name"),
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurface
            )
            Text(
                text = lang.t(
                    "Ditampilkan di halaman Hari Ini.",
                    "Shown on the Today screen."
                ),
                fontSize = 12.sp,
                color = tokens.mutedTextColor
            )
        }
        OutlinedTextField(
            value = nameDraft,
            onValueChange = {
                nameDraft = it.take(100)
                savedFeedback = false
            },
            label = { Text(lang.t("Nama Panggilan", "Display Name")) },
            singleLine = true,
            shape = tokens.inputShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = tokens.accentColor,
                unfocusedBorderColor = tokens.surfaceBorderColor,
                focusedTextColor = tokens.palette.onSurface,
                unfocusedTextColor = tokens.palette.onSurface
            ),
            modifier = Modifier.fillMaxWidth()
        )
        IronPulseButton(
            onClick = {
                val cleaned = nameDraft.trim()
                if (cleaned.isNotEmpty()) {
                    onSaveName(cleaned)
                    savedFeedback = true
                }
            },
            enabled = nameDraft.trim().isNotEmpty(),
            shape = tokens.buttonShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = tokens.accentColor,
                contentColor = tokens.onAccentColor
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
        ) {
            ThemedIcon(IronPulseIcon.CHECK, contentDescription = null, size = 18.dp)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (savedFeedback) lang.t("Nama Tersimpan", "Name Saved") else lang.t("Simpan Nama", "Save Name"),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
internal fun ProfileSignOutCard(
    isLocalMode: Boolean,
    authLoading: Boolean,
    onRequestGoogleSignIn: () -> Unit,
    onRequestSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang

    Column(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens, subtle = true)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (isLocalMode) {
            Text(
                text = lang.t(
                    "Simpan progresmu di beberapa perangkat dengan menghubungkan akun Google.",
                    "Sync your progress across devices by linking a Google account."
                ),
                fontSize = 12.sp,
                color = tokens.mutedTextColor
            )
            IronPulseButton(
                onClick = onRequestGoogleSignIn,
                enabled = !authLoading,
                shape = tokens.buttonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = tokens.accentColor,
                    contentColor = tokens.onAccentColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("settings_link_cloud_button")
            ) {
                if (authLoading) {
                    CircularProgressIndicator(
                        color = tokens.onAccentColor,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = lang.t("Menghubungkan ke Cloud...", "Linking to Cloud..."),
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    ThemedIcon(IronPulseIcon.CLOUD_DONE, contentDescription = null, size = 18.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = lang.t("Hubungkan ke Cloud (Google)", "Link to Cloud (Google)"),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            IronPulseOutlinedButton(
                onClick = onRequestSignOut,
                enabled = !authLoading,
                shape = tokens.buttonShape,
                border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("settings_exit_local_button")
            ) {
                ThemedIcon(IronPulseIcon.LOGOUT, contentDescription = null, tint = tokens.palette.onSurface, size = 18.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = lang.t("Ganti Mode / Keluar", "Switch Mode / Exit"),
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurface
                )
            }
        } else {
            IronPulseOutlinedButton(
                onClick = onRequestSignOut,
                shape = tokens.buttonShape,
                border = BorderStroke(1.dp, tokens.dangerColor.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("settings_sign_out_button")
            ) {
                ThemedIcon(IronPulseIcon.LOGOUT, contentDescription = null, tint = tokens.dangerColor, size = 18.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = lang.t("Keluar Akun", "Sign Out"),
                    fontWeight = FontWeight.Bold,
                    color = tokens.dangerColor
                )
            }
        }
    }
}

@Composable
private fun LiveClockPreviewBadge(
    clockSecondsFlow: StateFlow<Long>,
    clockFormat: ClockFormat,
    lang: AppLanguage,
    accentColor: Color
) {
    val tabActive = LocalTabActive.current
    val minuteBucketFlow = remember(clockSecondsFlow) {
        clockSecondsFlow.map { it / 60L }.distinctUntilChanged()
    }
    val minuteBucket = if (tabActive) {
        minuteBucketFlow.collectAsStateWithLifecycle(initialValue = clockSecondsFlow.value / 60L).value
    } else {
        remember(clockSecondsFlow) { clockSecondsFlow.value / 60L }
    }
    val livePreviewTime = remember(minuteBucket, clockFormat, lang) {
        GymModelHelpers.formatAlarmTime(
            GymModelHelpers.formatHHMM(Date(minuteBucket * 60_000L)),
            clockFormat,
            lang
        )
    }
    val tokens = LocalIronPulseTokens.current
    Text(
        text = livePreviewTime,
        fontFamily = tokens.fontPack.monoFont,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = accentColor
    )
}

@Composable
internal fun SystemLocalizationAndClockCard(
    selectedLang: AppLanguage,
    onSelectLang: (AppLanguage) -> Unit,
    clockFormat: ClockFormat,
    clockSecondsFlow: StateFlow<Long>,
    onSelectFormat: (ClockFormat) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("system_localization_clock_card")
            .ironGlassSurface(tokens)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ThemedIcon(IronPulseIcon.SETTINGS, contentDescription = null, tint = tokens.accentTextColor, size = 18.dp)
            Text(
                text = lang.t("Bahasa & Format Jam", "Language & Clock Format"),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurface
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = lang.t("Bahasa Aplikasi", "Application Language"),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = tokens.palette.onSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppLanguage.entries.forEach { option ->
                    val active = selectedLang == option
                    IronPulseTonalSurface(
                        onClick = { onSelectLang(option) },
                        shape = tokens.subtleCardShape,
                        baseColor = if (active) tokens.accentColor.copy(alpha = 0.18f) else tokens.palette.surfaceContainerLow,
                        isAccent = active,
                        pressedScale = 0.95f,
                        border = BorderStroke(1.dp, if (active) tokens.accentColor else tokens.surfaceBorderColor),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_lang_${option.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = option.displayName,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) tokens.accentTextColor else tokens.palette.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (active) {
                                ThemedIcon(IronPulseIcon.CHECK_CIRCLE, contentDescription = null, tint = tokens.accentTextColor, size = 16.dp)
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = tokens.dividerColor)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = lang.t("Format Jam", "Clock Format"),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.palette.onSurface
                )
                LiveClockPreviewBadge(
                    clockSecondsFlow = clockSecondsFlow,
                    clockFormat = clockFormat,
                    lang = lang,
                    accentColor = tokens.accentTextColor
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    ClockFormat.H24 to lang.t("24 Jam (18:30)", "24-Hour (18:30)"),
                    ClockFormat.H12 to lang.t("12 Jam (6:30 Sore)", "12-Hour (6:30 PM)")
                ).forEach { (fmt, label) ->
                    val active = clockFormat == fmt
                    IronPulseTonalSurface(
                        onClick = { onSelectFormat(fmt) },
                        shape = tokens.subtleCardShape,
                        baseColor = if (active) tokens.accentColor.copy(alpha = 0.18f) else tokens.palette.surfaceContainerLow,
                        isAccent = active,
                        pressedScale = 0.95f,
                        border = BorderStroke(1.dp, if (active) tokens.accentColor else tokens.surfaceBorderColor),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_clock_${fmt.name.lowercase()}")
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) tokens.accentTextColor else tokens.palette.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SystemDisplayAndGuideCard(
    keepScreenOnWorkout: Boolean,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onOpenBodyWizard: () -> Unit,
    onOpenTutorial: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("system_display_guide_card")
            .ironGlassSurface(tokens)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ThemedIcon(IronPulseIcon.SCHOOL, contentDescription = null, tint = tokens.accentTextColor, size = 18.dp)
            Text(
                text = lang.t("Layar & Panduan", "Display & Guide"),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurface
            )
        }

        PerformanceSwitchRow(
            title = lang.t("Layar Tetap Menyala di Tab Latihan", "Keep Screen On in Workout"),
            subtitle = lang.t(
                "Cegah layar mati selama latihan.",
                "Prevent screen sleep while training."
            ),
            checked = keepScreenOnWorkout,
            onCheckedChange = onToggleKeepScreenOn,
            switchModifier = Modifier.testTag("settings_keep_screen_on_switch")
        )

        HorizontalDivider(color = tokens.dividerColor)

        SystemActionRow(
            icon = IronPulseIcon.SPARKLE,
            title = lang.t("Kalkulator BB/TB & Jadwal Cerdas", "Body Calculator & Smart Plan"),
            subtitle = lang.t(
                "Atur BB, TB & rekomendasi beban.",
                "Update weight, height & plan."
            ),
            onClick = onOpenBodyWizard,
            modifier = Modifier.testTag("settings_open_body_wizard_button")
        )

        SystemActionRow(
            icon = IronPulseIcon.SCHOOL,
            title = lang.t("Tur Interaktif Bersama Pulse", "Interactive Tour with Pulse"),
            subtitle = lang.t(
                "Panduan singkat fitur & tab.",
                "Quick guide to tabs & tools."
            ),
            onClick = onOpenTutorial,
            modifier = Modifier.testTag("settings_open_tour_button")
        )
    }
}

@Composable
private fun SystemActionRow(
    icon: IronPulseIcon,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val rowShape = tokens.subtleCardShape
    IronPulseTonalSurface(
        onClick = onClick,
        shape = rowShape,
        baseColor = tokens.wellBg,
        pressedScale = 0.97f,
        border = BorderStroke(1.dp, tokens.subtleBorderColor),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .ironTonalControl(
                        tokens = tokens,
                        shape = tokens.buttonShape,
                        baseColor = tokens.accentColor.copy(alpha = 0.16f),
                        isAccent = false
                    ),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(
                    icon = icon,
                    contentDescription = null,
                    tint = tokens.accentTextColor,
                    size = 18.dp
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = tokens.mutedTextColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            ThemedIcon(
                icon = IronPulseIcon.CHEVRON_RIGHT,
                contentDescription = null,
                tint = tokens.mutedTextColor,
                size = 20.dp
            )
        }
    }
}

@Composable
internal fun BackupAndRestoreCard(
    state: IronPulseUiState,
    busy: Boolean,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations

    val mergedLogs = remember(state.workoutHistory, state.todayLog) {
        WorkoutAnalyticsEvaluator.mergeWorkoutLogs(state.workoutHistory, state.todayLog)
    }
    val gymDaysCount = remember(state.schedules) {
        state.schedules.values.count { it.isGymDay }
    }
    val totalExercises = remember(state.schedules) {
        state.schedules.values.sumOf { it.exercises.size }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_backup_card")
            .ironGlassSurface(tokens)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .ironTonalControl(
                        tokens = tokens,
                        shape = tokens.buttonShape,
                        baseColor = tokens.accentColor.copy(alpha = 0.16f),
                        isAccent = false
                    ),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(
                    icon = IronPulseIcon.BOOKMARK,
                    contentDescription = null,
                    tint = tokens.accentTextColor,
                    size = 18.dp
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = lang.t("Cadangan & Pulihkan Data", "Backup & Restore Data"),
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurface
                )
                Text(
                    text = lang.t(
                        "Ekspor atau gabung cadangan JSON.",
                        "Export or merge JSON backup."
                    ),
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = tokens.mutedTextColor
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(tokens.adaptiveShape(12.dp))
                .background(tokens.wellBg)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BackupSnapshotStat(
                label = lang.t("Sesi", "Sessions"),
                value = "${mergedLogs.size}",
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(24.dp)
                    .background(tokens.dividerColor)
            )
            BackupSnapshotStat(
                label = lang.t("Hari Gym", "Gym Days"),
                value = "$gymDaysCount",
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(24.dp)
                    .background(tokens.dividerColor)
            )
            BackupSnapshotStat(
                label = lang.t("Gerakan", "Exercises"),
                value = "$totalExercises",
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IronPulseButton(
                onClick = onExportBackup,
                enabled = !busy,
                shape = tokens.buttonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = tokens.accentColor,
                    contentColor = tokens.onAccentColor
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .tactilePress(enabled = !busy, pressedScale = 0.97f, disabledByPerf = noAnim)
                    .testTag("settings_export_backup_button")
            ) {
                if (busy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = tokens.onAccentColor
                    )
                } else {
                    ThemedIcon(
                        icon = IronPulseIcon.CLOUD_DONE,
                        contentDescription = null,
                        tint = tokens.onAccentColor,
                        size = 16.dp
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = lang.t("Ekspor JSON", "Export JSON"),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IronPulseOutlinedButton(
                onClick = onImportBackup,
                enabled = !busy,
                shape = tokens.buttonShape,
                border = BorderStroke(1.dp, tokens.accentColor.copy(alpha = 0.55f)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .tactilePress(enabled = !busy, pressedScale = 0.97f, disabledByPerf = noAnim)
                    .testTag("settings_import_backup_button")
            ) {
                ThemedIcon(
                    icon = IronPulseIcon.LIBRARY_ADD,
                    contentDescription = null,
                    tint = tokens.accentTextColor,
                    size = 16.dp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = lang.t("Impor & Gabung", "Import & Merge"),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.accentTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun BackupSnapshotStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            fontFamily = tokens.fontPack.monoFont,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = tokens.palette.onSurface
        )
        Text(
            text = label,
            fontSize = 10.5.sp,
            color = tokens.mutedTextColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun BackupImportPreviewDialog(
    pending: PendingBackupImport,
    busy: Boolean,
    onConfirmMerge: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val summary = pending.summary
    val exportedDateText = remember(summary.exportedAtMs, lang) {
        if (summary.exportedAtMs <= 0L) {
            lang.t("Tidak tercatat", "Not recorded")
        } else {
            val locale = if (lang == AppLanguage.EN) Locale.US else Locale.forLanguageTag("id-ID")
            SimpleDateFormat("dd MMM yyyy · HH:mm", locale).format(Date(summary.exportedAtMs))
        }
    }

    ThemedIronDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        maxWidth = 440.dp,
        borderOverride = tokens.accentColor.copy(alpha = 0.45f),
        modifier = Modifier.testTag("backup_import_preview_dialog"),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(tokens.adaptiveCircleOrBoxShape())
                        .background(tokens.accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        icon = IronPulseIcon.BOOKMARK,
                        contentDescription = null,
                        tint = tokens.accentTextColor,
                        size = 20.dp
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = lang.t("Pratinjau File Cadangan", "Backup File Preview"),
                        fontFamily = tokens.fontPack.displayFont,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.palette.onSurface
                    )
                    Text(
                        text = "${summary.profileDisplayName} · $exportedDateText",
                        fontSize = 11.5.sp,
                        color = tokens.mutedTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        actions = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IronPulseOutlinedButton(
                    onClick = onDismiss,
                    enabled = !busy,
                    shape = tokens.buttonShape,
                    border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("backup_cancel_merge_button")
                ) {
                    Text(
                        text = lang.t("Batal", "Cancel"),
                        fontWeight = FontWeight.SemiBold,
                        color = tokens.palette.onSurface
                    )
                }
                IronPulseButton(
                    onClick = onConfirmMerge,
                    enabled = !busy,
                    shape = tokens.buttonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.accentColor,
                        contentColor = tokens.onAccentColor
                    ),
                    modifier = Modifier
                        .weight(1.3f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("backup_confirm_merge_button")
                ) {
                    if (busy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = tokens.onAccentColor
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = lang.t("Gabungkan Sekarang", "Merge Now"),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(tokens.adaptiveShape(12.dp))
                    .background(tokens.wellBg)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BackupSnapshotStat(
                    label = lang.t("Sesi Latihan", "Sessions"),
                    value = "${summary.workoutLogsCount}",
                    modifier = Modifier.weight(1f)
                )
                BackupSnapshotStat(
                    label = lang.t("Hari Gym", "Gym Days"),
                    value = "${summary.gymDaysCount}",
                    modifier = Modifier.weight(1f)
                )
                BackupSnapshotStat(
                    label = lang.t("Gerakan", "Exercises"),
                    value = "${summary.totalExercisesCount}",
                    modifier = Modifier.weight(1f)
                )
                BackupSnapshotStat(
                    label = lang.t("Program", "Saved"),
                    value = "${summary.savedSchedulesCount}",
                    modifier = Modifier.weight(1f)
                )
            }

            if (summary.bodyMetricsCount > 0) {
                Text(
                    text = lang.t(
                        "Termasuk ${summary.bodyMetricsCount} catatan berat & ukuran tubuh.",
                        "Includes ${summary.bodyMetricsCount} body weight & measurement check-in(s)."
                    ),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.accentTextColor
                )
            }

            Surface(
                shape = tokens.adaptiveShape(12.dp),
                color = tokens.successColor.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, tokens.successColor.copy(alpha = 0.30f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemedIcon(
                        icon = IronPulseIcon.CHECK_CIRCLE,
                        contentDescription = null,
                        tint = tokens.successColor,
                        size = 16.dp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    Text(
                        text = lang.t(
                            "Mode Gabung (Merge) mempertahankan catatan latihan hari ini serta jadwal aktifmu, sambil menambahkan sesi dan gerakan yang belum ada.",
                            "Merge mode preserves today's workout log and active schedule while safely adding missing sessions and exercises."
                        ),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = tokens.palette.onSurface
                    )
                }
            }
        }
    }
}

@Composable
internal fun AppUpdateSettingsCard(
    installedVersion: String,
    configuredRepoSlug: String,
    autoCheckEnabled: Boolean,
    lastCheckAtMs: Long,
    updateState: AppUpdateState,
    onSaveRepoSlug: (String) -> Boolean,
    onToggleAutoCheck: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenUpdateDialog: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstallOrRequestPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations

    var repoDraft by remember(configuredRepoSlug) { mutableStateOf(configuredRepoSlug) }
    var repoFormatError by remember(configuredRepoSlug) { mutableStateOf(false) }

    val cleanInstalled = remember(installedVersion) {
        "v${GitHubAppUpdater.normalizeVersionLabel(installedVersion).ifBlank { "1.0.0" }}"
    }
    val hasValidRepo = remember(configuredRepoSlug) {
        GitHubAppUpdater.normalizeGitHubRepoSlug(configuredRepoSlug) != null
    }
    val repoDirty = remember(repoDraft, configuredRepoSlug) {
        repoDraft.trim() != configuredRepoSlug.trim()
    }
    val lastCheckedLabel = remember(lastCheckAtMs, lang) {
        if (lastCheckAtMs <= 0L) {
            lang.t("Belum pernah dicek", "Never checked")
        } else {
            val locale = if (lang == AppLanguage.EN) Locale.US else Locale.forLanguageTag("id-ID")
            SimpleDateFormat("dd MMM · HH:mm", locale).format(Date(lastCheckAtMs))
        }
    }

    val (badgeLabel, badgeTint) = when (updateState) {
        is AppUpdateState.Checking -> lang.t("Mengecek...", "Checking...") to tokens.accentTextColor
        is AppUpdateState.Available -> "v${updateState.release.versionName}" to tokens.accentTextColor
        is AppUpdateState.Downloading -> {
            val pct = if (updateState.totalBytes > 0L) {
                ((updateState.bytesDownloaded * 100L) / updateState.totalBytes).toInt().coerceIn(0, 100)
            } else 0
            "$pct%" to tokens.accentTextColor
        }
        is AppUpdateState.ReadyToInstall -> lang.t("Siap Pasang", "Ready") to tokens.successColor
        is AppUpdateState.NeedsInstallPermission -> lang.t("Perlu Izin", "Permission") to tokens.warningColor
        is AppUpdateState.UpToDate -> lang.t("Terbaru", "Up to Date") to tokens.successColor
        is AppUpdateState.Error -> lang.t("Perhatian", "Notice") to tokens.dangerColor
        AppUpdateState.Idle -> cleanInstalled to tokens.mutedTextColor
    }

    val commitRepoSave = {
        val raw = repoDraft.trim()
        if (raw.isEmpty()) {
            repoFormatError = false
            onSaveRepoSlug("")
        } else {
            val ok = onSaveRepoSlug(raw)
            repoFormatError = !ok
            if (ok) {
                repoDraft = GitHubAppUpdater.normalizeGitHubRepoSlug(raw) ?: raw
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_app_update_card")
            .ironGlassSurface(tokens)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .ironTonalControl(
                        tokens = tokens,
                        shape = tokens.buttonShape,
                        baseColor = tokens.accentColor.copy(alpha = 0.16f),
                        isAccent = false
                    ),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(
                    icon = IronPulseIcon.UPDATE_DOWNLOAD,
                    contentDescription = null,
                    tint = tokens.accentTextColor,
                    size = 18.dp
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = lang.t("Pembaruan Aplikasi", "App Updates"),
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurface
                )
                Text(
                    text = "$cleanInstalled · GitHub Releases",
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 11.5.sp,
                    color = tokens.mutedTextColor
                )
            }
            IronPulseTonalSurface(
                shape = tokens.buttonShape,
                baseColor = badgeTint.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, badgeTint.copy(alpha = 0.36f))
            ) {
                Text(
                    text = badgeLabel,
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeTint,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = lang.t("Repositori Publik GitHub", "Public GitHub Repository"),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = tokens.palette.onSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = repoDraft,
                    onValueChange = {
                        repoDraft = it.take(120)
                        repoFormatError = false
                    },
                    placeholder = {
                        Text(
                            text = "owner/repo",
                            fontSize = 12.5.sp,
                            color = tokens.mutedTextColor.copy(alpha = 0.7f)
                        )
                    },
                    singleLine = true,
                    isError = repoFormatError,
                    shape = tokens.inputShape,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { commitRepoSave() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tokens.accentColor,
                        unfocusedBorderColor = tokens.surfaceBorderColor,
                        focusedTextColor = tokens.palette.onSurface,
                        unfocusedTextColor = tokens.palette.onSurface,
                        errorBorderColor = tokens.dangerColor
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_update_repo_input")
                )
                IronPulseOutlinedButton(
                    onClick = { commitRepoSave() },
                    enabled = repoDirty || repoFormatError,
                    shape = tokens.buttonShape,
                    border = BorderStroke(
                        1.dp,
                        if (repoDirty) tokens.accentColor else tokens.surfaceBorderColor
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("settings_update_save_repo_button")
                ) {
                    Text(
                        text = lang.t("Simpan", "Save"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (repoDirty) tokens.accentTextColor else tokens.mutedTextColor
                    )
                }
            }
            Text(
                text = when {
                    repoFormatError -> lang.t(
                        "Masukkan format pemilik/nama-repo atau tautan github.com/pemilik/repo.",
                        "Enter owner/repo or a github.com/owner/repo URL."
                    )
                    hasValidRepo -> lang.t(
                        "Menarik APK rilis terbaru dari github.com/$configuredRepoSlug/releases.",
                        "Pulls latest release APKs from github.com/$configuredRepoSlug/releases."
                    )
                    else -> lang.t(
                        "Isi repo GitHub publik Anda untuk mengaktifkan cek & pasang update di aplikasi.",
                        "Enter your public GitHub repo to enable direct in-app updates."
                    )
                },
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = if (repoFormatError) tokens.dangerColor else tokens.mutedTextColor
            )
        }

        HorizontalDivider(color = tokens.dividerColor)

        PerformanceSwitchRow(
            title = lang.t("Cek Otomatis Saat Buka Aplikasi", "Auto-Check on Launch"),
            subtitle = lang.t(
                "Periksa rilis baru secara senyap saat app dibuka.",
                "Quietly check for new releases when opening the app."
            ),
            checked = autoCheckEnabled,
            onCheckedChange = onToggleAutoCheck,
            switchModifier = Modifier.testTag("settings_update_auto_check_switch")
        )

        when (updateState) {
            is AppUpdateState.Downloading -> {
                val total = updateState.totalBytes
                val downloaded = updateState.bytesDownloaded
                val frac = if (total > 0L) (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
                val pct = (frac * 100f).toInt().coerceIn(0, 100)
                val barShape = tokens.adaptiveShape(999.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(tokens.adaptiveShape(10.dp))
                        .background(tokens.wellBg)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = lang.t(
                                "Mengunduh v${updateState.release.versionName}",
                                "Downloading v${updateState.release.versionName}"
                            ),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.palette.onSurface
                        )
                        Text(
                            text = if (total > 0L) "$pct%" else GitHubAppUpdater.formatSizeMb(downloaded),
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tokens.accentTextColor
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(barShape)
                            .background(tokens.palette.surfaceContainerLow)
                    ) {
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .fillMaxWidth(fraction = if (total > 0L) frac else 0.35f)
                                .background(tokens.accentColor)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IronPulseOutlinedButton(
                            onClick = onCancelDownload,
                            shape = tokens.buttonShape,
                            border = BorderStroke(1.dp, tokens.dangerColor.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("settings_update_cancel_download_button")
                        ) {
                            Text(
                                text = lang.t("Batalkan", "Cancel"),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = tokens.dangerColor
                            )
                        }
                        IronPulseButton(
                            onClick = onOpenUpdateDialog,
                            shape = tokens.buttonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tokens.accentColor,
                                contentColor = tokens.onAccentColor
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("settings_update_open_dialog_button")
                        ) {
                            Text(
                                text = lang.t("Lihat Progres", "View Progress"),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            is AppUpdateState.Available,
            is AppUpdateState.ReadyToInstall,
            is AppUpdateState.NeedsInstallPermission -> {
                val releaseVer = when (updateState) {
                    is AppUpdateState.Available -> updateState.release.versionName
                    is AppUpdateState.ReadyToInstall -> updateState.release.versionName
                    is AppUpdateState.NeedsInstallPermission -> updateState.release.versionName
                    else -> ""
                }
                val actionLabel = when (updateState) {
                    is AppUpdateState.ReadyToInstall -> lang.t("Pasang v$releaseVer", "Install v$releaseVer")
                    is AppUpdateState.NeedsInstallPermission -> lang.t("Izinkan & Pasang", "Allow & Install")
                    else -> lang.t("Lihat & Unduh v$releaseVer", "View & Download v$releaseVer")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IronPulseButton(
                        onClick = {
                            if (updateState is AppUpdateState.ReadyToInstall ||
                                updateState is AppUpdateState.NeedsInstallPermission
                            ) {
                                onInstallOrRequestPermission()
                            } else {
                                onOpenUpdateDialog()
                            }
                        },
                        shape = tokens.buttonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.accentColor,
                            contentColor = tokens.onAccentColor
                        ),
                        modifier = Modifier
                            .weight(1.25f)
                            .defaultMinSize(minHeight = 48.dp)
                            .tactilePress(pressedScale = 0.97f, disabledByPerf = noAnim)
                            .testTag("settings_update_primary_action_button")
                    ) {
                        ThemedIcon(
                            icon = IronPulseIcon.UPDATE_DOWNLOAD,
                            contentDescription = null,
                            tint = tokens.onAccentColor,
                            size = 16.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = actionLabel,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IronPulseOutlinedButton(
                        onClick = onCheckUpdates,
                        shape = tokens.buttonShape,
                        border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                        modifier = Modifier
                            .weight(0.75f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("settings_update_check_now_button")
                    ) {
                        ThemedIcon(
                            icon = IronPulseIcon.REFRESH,
                            contentDescription = lang.t("Cek Ulang", "Recheck"),
                            tint = tokens.palette.onSurface,
                            size = 16.dp
                        )
                    }
                }
            }

            else -> {
                if (updateState is AppUpdateState.Error) {
                    Text(
                        text = localizedUpdateErrorMessage(
                            kind = updateState.kind,
                            detail = updateState.detailMessage,
                            lang = lang
                        ),
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = tokens.dangerColor,
                        modifier = Modifier.testTag("settings_update_error_text")
                    )
                }
                val isChecking = updateState is AppUpdateState.Checking
                IronPulseButton(
                    onClick = {
                        if (repoDirty) {
                            val savedOk = onSaveRepoSlug(repoDraft.trim())
                            if (!savedOk) {
                                repoFormatError = true
                                return@IronPulseButton
                            }
                        }
                        onCheckUpdates()
                    },
                    enabled = !isChecking,
                    shape = tokens.buttonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.accentColor,
                        contentColor = tokens.onAccentColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .tactilePress(enabled = !isChecking, pressedScale = 0.97f, disabledByPerf = noAnim)
                        .testTag("settings_update_check_now_button")
                ) {
                    if (isChecking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = tokens.onAccentColor
                        )
                    } else {
                        ThemedIcon(
                            icon = IronPulseIcon.REFRESH,
                            contentDescription = null,
                            tint = tokens.onAccentColor,
                            size = 16.dp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isChecking) {
                            lang.t("Memeriksa Rilis...", "Checking Releases...")
                        } else {
                            lang.t("Cek Pembaruan Sekarang", "Check for Updates")
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        Text(
            text = lang.t("Terakhir dicek: $lastCheckedLabel", "Last checked: $lastCheckedLabel"),
            fontFamily = tokens.fontPack.monoFont,
            fontSize = 10.5.sp,
            color = tokens.mutedTextColor
        )
    }
}

