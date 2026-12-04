package com.fathan.ironpulse.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fathan.ironpulse.model.AppIconStyle
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.ClockFormat
import com.fathan.ironpulse.model.CustomRingtone
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.PerformancePreferences
import com.fathan.ironpulse.model.PerformancePresetId
import com.fathan.ironpulse.model.UiTheme
import com.fathan.ironpulse.ui.components.AboutContentCards
import com.fathan.ironpulse.ui.components.ConfirmDeleteDialog
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.IronPulseMotion
import com.fathan.ironpulse.ui.components.ThemedIcon
import com.fathan.ironpulse.ui.components.TutorialSpotlightTarget
import com.fathan.ironpulse.ui.components.UnifiedAppLogoCanvas
import com.fathan.ironpulse.ui.components.VisualColorPickerDialog
import com.fathan.ironpulse.ui.components.VisualColorPickerMode
import com.fathan.ironpulse.ui.components.resolvePreviewAccentForTheme
import com.fathan.ironpulse.ui.components.staggeredCardEntrance
import com.fathan.ironpulse.ui.components.tactilePress
import com.fathan.ironpulse.ui.components.tutorialSpotlightTarget
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.LocalTabActive
import com.fathan.ironpulse.ui.theme.MaterialYouColorEngine
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.theme.ironTonalControl
import com.fathan.ironpulse.ui.viewmodel.GymViewModel
import com.fathan.ironpulse.ui.viewmodel.IronPulseUiState

enum class SettingsCategory(val testTag: String) {
    PROFILE("settings_menu_profile"),
    THEME("settings_menu_theme"),
    CONFIGURATION("settings_menu_configuration"),
    ALARM("settings_menu_alarm"),
    SYSTEM("settings_menu_system"),
    ABOUT("settings_menu_about")
}

@Composable
fun SettingsScreen(
    state: IronPulseUiState,
    viewModel: GymViewModel,
    contentPadding: PaddingValues,
    onBack: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onPickCustomRingtone: () -> Unit,
    onRequestGoogleSignIn: () -> Unit = {},
    onExportBackup: () -> Unit = {},
    onImportBackup: () -> Unit = {},
    activeCategory: SettingsCategory? = null,
    onSelectCategory: ((SettingsCategory?) -> Unit)? = null,
    subTabListStates: Map<String, LazyListState> = remember {
        (listOf("HUB") + SettingsCategory.entries.map { it.name }).associateWith { LazyListState() }
    }
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    var localCategory by remember { mutableStateOf(activeCategory) }
    val currentCategory = if (onSelectCategory != null) activeCategory else localCategory
    val selectCategory: (SettingsCategory?) -> Unit = { next ->
        if (onSelectCategory != null) {
            onSelectCategory(next)
        } else {
            localCategory = next
        }
    }

    val tabActive = LocalTabActive.current
    BackHandler(enabled = onSelectCategory == null && tabActive && currentCategory != null) {
        selectCategory(null)
    }

    var confirmSignOut by remember { mutableStateOf(false) }
    var activeColorPickerMode by remember { mutableStateOf<VisualColorPickerMode?>(null) }
    var pendingDeleteTone by remember { mutableStateOf<CustomRingtone?>(null) }
    val pendingBackupImport by viewModel.pendingBackupImportFlow.collectAsStateWithLifecycle()
    val backupBusy by viewModel.backupBusyFlow.collectAsStateWithLifecycle()

    val fallbackListState = rememberLazyListState()
    var headerHeightPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val headerHeightDp = with(density) { headerHeightPx.toDp() }

    val itemAnimMod: Modifier = Modifier

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = currentCategory,
            transitionSpec = {
                if (noAnim) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else if (targetState != null) {
                    (slideInHorizontally(tween(240)) { it / 5 } + fadeIn(tween(200))) togetherWith
                        (slideOutHorizontally(tween(190)) { -it / 7 } + fadeOut(tween(160)))
                } else {
                    (slideInHorizontally(tween(240)) { -it / 5 } + fadeIn(tween(200))) togetherWith
                        (slideOutHorizontally(tween(190)) { it / 7 } + fadeOut(tween(160)))
                }
            },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            label = "settingsCategoryTransition"
        ) { category ->
            val listState = subTabListStates[category?.name ?: "HUB"] ?: fallbackListState
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = contentPadding.calculateTopPadding() + headerHeightDp + 18.dp,
                    bottom = contentPadding.calculateBottomPadding() + 40.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("settings_list")
            ) {
                when (category) {
                    null -> {
                        item(key = "settings_overview_hero", contentType = "settings_overview_hero") {
                            SettingsOverviewHeroCard(
                                state = state,
                                onSelectCategory = selectCategory,
                                modifier = Modifier
                                    .staggeredCardEntrance(0, active = tabActive, disabledByPerf = noAnim)
                                    .then(if (noAnim) itemAnimMod else Modifier.animateItem())
                            )
                        }
                        item(key = "settings_quick_controls", contentType = "settings_quick_controls") {
                            SettingsQuickControlsCard(
                                state = state,
                                onSelectTheme = { viewModel.setUiTheme(it) },
                                onSelectAppIcon = { viewModel.setAppIconStyle(it) },
                                onToggleLanguage = {
                                    val next = if (state.appPrefs.lang == AppLanguage.ID) AppLanguage.EN else AppLanguage.ID
                                    viewModel.setLang(next)
                                },
                                onToggleClock = {
                                    val next = if (state.appPrefs.clockFormat == ClockFormat.H24) ClockFormat.H12 else ClockFormat.H24
                                    viewModel.setClockFormat(next)
                                },
                                onCyclePerformance = {
                                    val nextPreset = when (state.appPrefs.performance) {
                                        PerformancePreferences() -> PerformancePresetId.BATTERY
                                        PerformancePreferences(noAnimations = false, noAmbientGlow = true, staticMascot = false) -> PerformancePresetId.ULTRA
                                        else -> PerformancePresetId.BALANCED
                                    }
                                    viewModel.applyPerformancePreset(nextPreset)
                                },
                                modifier = Modifier
                                    .staggeredCardEntrance(1, active = tabActive, disabledByPerf = noAnim)
                                    .then(if (noAnim) itemAnimMod else Modifier.animateItem())
                            )
                        }
                        val hubSections = listOf(
                            Triple(
                                "account_appearance",
                                lang.t("AKUN & TAMPILAN", "ACCOUNT & LOOK"),
                                listOf(SettingsCategory.PROFILE, SettingsCategory.THEME)
                            ),
                            Triple(
                                "training_experience",
                                lang.t("LATIHAN & PENGALAMAN", "TRAINING & EXPERIENCE"),
                                listOf(SettingsCategory.CONFIGURATION, SettingsCategory.ALARM)
                            ),
                            Triple(
                                "system_info",
                                lang.t("SISTEM & INFO", "SYSTEM & INFO"),
                                listOf(SettingsCategory.SYSTEM, SettingsCategory.ABOUT)
                            )
                        )
                        hubSections.forEachIndexed { sectionIndex, (sectionKey, sectionTitle, cats) ->
                            item(
                                key = "hub_section_card_$sectionKey",
                                contentType = "settings_hub_group_card"
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .staggeredCardEntrance(
                                            sectionIndex + 2,
                                            active = tabActive,
                                            disabledByPerf = noAnim
                                        )
                                        .then(if (noAnim) itemAnimMod else Modifier.animateItem()),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SettingsHubSectionHeader(
                                        title = sectionTitle,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .testTag("settings_section_$sectionKey")
                                    )
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .ironGlassSurface(tokens)
                                            .clip(tokens.cardShape)
                                    ) {
                                        cats.forEachIndexed { rowIdx, cat ->
                                            if (rowIdx > 0) {
                                                HorizontalDivider(
                                                    modifier = Modifier.padding(start = 74.dp, end = 16.dp),
                                                    color = tokens.dividerColor
                                                )
                                            }
                                            SettingsCategoryRow(
                                                category = cat,
                                                state = state,
                                                onClick = { selectCategory(cat) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    SettingsCategory.PROFILE -> {
                        item(key = "profile_hero", contentType = "profile_hero") {
                            ProfileHeroCard(
                                state = state,
                                modifier = Modifier
                                    .staggeredCardEntrance(0, active = tabActive, disabledByPerf = noAnim)
                                    .then(if (noAnim) itemAnimMod else Modifier.animateItem())
                            )
                        }
                        item(key = "profile_name", contentType = "profile_name") {
                            ProfileDisplayNameCard(
                                state = state,
                                onSaveName = { viewModel.updateProfile(displayName = it) },
                                modifier = Modifier
                                    .staggeredCardEntrance(1, active = tabActive, disabledByPerf = noAnim)
                                    .then(if (noAnim) itemAnimMod else Modifier.animateItem())
                            )
                        }
                        item(key = "profile_signout", contentType = "profile_signout") {
                            ProfileSignOutCard(
                                isLocalMode = state.isLocalMode,
                                authLoading = state.authLoading,
                                onRequestGoogleSignIn = onRequestGoogleSignIn,
                                onRequestSignOut = { confirmSignOut = true },
                                modifier = Modifier
                                    .staggeredCardEntrance(2, active = tabActive, disabledByPerf = noAnim)
                                    .then(if (noAnim) itemAnimMod else Modifier.animateItem())
                            )
                        }
                    }

                    SettingsCategory.THEME -> {
                        item(key = "themes_grid", contentType = "themes_grid") {
                            ThemesGridCard(
                                selectedTheme = state.appPrefs.uiTheme,
                                onSelectTheme = { viewModel.setUiTheme(it) },
                                onResetTheme = { viewModel.resetThemeCustomization() },
                                modifier = Modifier
                                    .staggeredCardEntrance(0, active = tabActive, disabledByPerf = noAnim)
                                    .then(if (noAnim) itemAnimMod else Modifier.animateItem())
                            )
                        }
                        item(key = "app_icon_picker", contentType = "app_icon_picker") {
                            AppIconPickerCard(
                                selectedStyle = state.appPrefs.appIconStyle,
                                onSelectStyle = { viewModel.setAppIconStyle(it) },
                                modifier = Modifier
                                    .staggeredCardEntrance(1, active = tabActive, disabledByPerf = noAnim)
                                    .then(if (noAnim) itemAnimMod else Modifier.animateItem())
                            )
                        }
                        item(key = "color_pair_templates", contentType = "color_pair_templates") {
                            ColorPairTemplatesCard(
                                accentColorHex = state.appPrefs.accentColorHex,
                                materialTintColorHex = state.appPrefs.materialTintColorHex,
                                onSelectTemplate = { viewModel.applyColorTemplate(it) },
                                modifier = Modifier
                                    .staggeredCardEntrance(2, active = tabActive, disabledByPerf = noAnim)
                                    .then(if (noAnim) itemAnimMod else Modifier.animateItem())
                            )
                        }
                        item(key = "accent_tint", contentType = "accent_tint") {
                            AccentAndTintSettingsCard(
                                accentColorHex = state.appPrefs.accentColorHex,
                                materialTintColorHex = state.appPrefs.materialTintColorHex,
                                onSelectAccent = { viewModel.setAccentColor(it) },
                                onOpenAccentPicker = { activeColorPickerMode = VisualColorPickerMode.ACCENT },
                                onOpenTintPicker = { activeColorPickerMode = VisualColorPickerMode.SURFACE_TINT },
                                onSelectMaterialTint = { viewModel.setMaterialTintColor(it) },
                                selectedDayTimeMode = state.appPrefs.todayThemeMode,
                                onSelectDayTimeMode = { viewModel.setTodayThemeMode(it) },
                                modifier = Modifier
                                    .staggeredCardEntrance(3, active = tabActive, disabledByPerf = noAnim)
                                    .then(if (noAnim) itemAnimMod else Modifier.animateItem())
                            )
                        }
                        item(key = "day_phase_mood", contentType = "day_phase_mood") {
                            TodayPhaseMoodCard(
                                selectedMode = state.appPrefs.todayThemeMode,
                                onSelectMode = { viewModel.setTodayThemeMode(it) },
                                modifier = Modifier
                                    .staggeredCardEntrance(4, active = tabActive, disabledByPerf = noAnim)
                                    .then(if (noAnim) itemAnimMod else Modifier.animateItem())
                            )
                        }
                    }

                    SettingsCategory.CONFIGURATION -> {
                        item(key = "mascot_personality_card", contentType = "mascot_personality_card") {
                            MascotPersonalitySettingsCard(
                                selected = state.appPrefs.mascotPersonality,
                                eyeStateFlow = viewModel.mascotEyeFlow,
                                onSelect = { viewModel.setMascotPersonality(it) },
                                modifier = Modifier
                                    .staggeredCardEntrance(0, active = tabActive, disabledByPerf = noAnim)
                                    .then(if (noAnim) itemAnimMod else Modifier.animateItem())
                            )
                        }
                        item(key = "performance_card", contentType = "performance_card") {
                            PerformanceSettingsCard(
                                perf = state.appPrefs.performance,
                                onApplyPreset = { viewModel.applyPerformancePreset(it) },
                                onUpdatePerf = { noAnimations, noAmbientGlow, staticMascot ->
                                    viewModel.setPerformance(
                                        noAnimations = noAnimations,
                                        noAmbientGlow = noAmbientGlow,
                                        staticMascot = staticMascot
                                    )
                                },
                                modifier = Modifier
                                    .staggeredCardEntrance(1, active = tabActive, disabledByPerf = noAnim)
                                    .then(if (noAnim) itemAnimMod else Modifier.animateItem())
                            )
                        }
                    }

                    SettingsCategory.ALARM -> {
                        item(key = "alarm_audio", contentType = "alarm_audio") {
                            AlarmAudioSettingsCard(
                                state = state,
                                viewModel = viewModel,
                                modifier = Modifier
                                    .staggeredCardEntrance(0, active = tabActive, disabledByPerf = noAnim)
                                    .then(if (noAnim) itemAnimMod else Modifier.animateItem())
                            )
                        }
                        item(key = "alarm_feedback", contentType = "alarm_feedback") {
                            AlarmFeedbackSettingsCard(
                                state = state,
                                viewModel = viewModel,
                                modifier = Modifier
                                    .staggeredCardEntrance(1, active = tabActive, disabledByPerf = noAnim)
                                    .then(if (noAnim) itemAnimMod else Modifier.animateItem())
                            )
                        }
                        item(key = "alarm_diagnostics", contentType = "alarm_diagnostics") {
                            AlarmDiagnosticsCard(
                                state = state,
                                viewModel = viewModel,
                                onRequestNotificationPermission = onRequestNotificationPermission,
                                onOpenExactAlarmSettings = onOpenExactAlarmSettings,
                                modifier = Modifier
                                    .staggeredCardEntrance(2, active = tabActive, disabledByPerf = noAnim)
                                    .then(if (noAnim) itemAnimMod else Modifier.animateItem())
                            )
                        }
                        item(key = "ringtone_header", contentType = "ringtone_header") {
                            RingtoneManagerHeaderCard(
                                uploading = state.uploadingRingtone,
                                onPickCustomRingtone = onPickCustomRingtone,
                                modifier = Modifier
                                    .staggeredCardEntrance(3, active = tabActive, disabledByPerf = noAnim)
                                    .then(if (noAnim) itemAnimMod else Modifier.animateItem())
                            )
                        }
                        if (state.customRingtones.isNotEmpty()) {
                            item(key = "custom_ringtones_label", contentType = "section_label") {
                                Text(
                                    text = lang.t(
                                        "Nada Kustom Saya (${state.customRingtones.size})",
                                        "My Custom Ringtones (${state.customRingtones.size})"
                                    ),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tokens.palette.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                            itemsIndexed(
                                items = state.customRingtones,
                                key = { _, it -> "custom_tone_${it.id}" },
                                contentType = { _, _ -> "ringtone_row" }
                            ) { idx, tone ->
                                val defaultAlarmId = state.profile?.defaultRingtoneId ?: "builtin_athletic_bell"
                                val restRingtoneId = state.profile?.restRingtoneId ?: "builtin_kettlebell_chime"
                                CustomRingtoneItemCard(
                                    tone = tone,
                                    isPreviewing = state.previewingRingtoneId == tone.id,
                                    isAlarmDefault = defaultAlarmId == tone.id,
                                    isRestDefault = restRingtoneId == tone.id,
                                    onPreview = { viewModel.previewRingtone(tone.id) },
                                    onDelete = { pendingDeleteTone = tone },
                                    onAssignAlarm = { viewModel.updateProfile(defaultRingtoneId = tone.id) },
                                    onAssignRest = { viewModel.updateProfile(restRingtoneId = tone.id) },
                                    modifier = Modifier
                                        .staggeredCardEntrance(idx + 4, active = tabActive, disabledByPerf = noAnim)
                                        .then(if (noAnim) itemAnimMod else Modifier.animateItem())
                                )
                            }
                        }
                        item(key = "builtin_ringtones_label", contentType = "section_label") {
                            Text(
                                text = lang.t("Nada Bawaan Velolift (5 Synth)", "Built-in Synth Ringtones (5)"),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = tokens.palette.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                        itemsIndexed(
                            items = GymModelHelpers.BUILTIN_RINGTONES,
                            key = { _, it -> "builtin_tone_${it.id}" },
                            contentType = { _, _ -> "ringtone_row" }
                        ) { idx, spec ->
                            val defaultAlarmId = state.profile?.defaultRingtoneId ?: "builtin_athletic_bell"
                            val restRingtoneId = state.profile?.restRingtoneId ?: "builtin_kettlebell_chime"
                            BuiltinRingtoneItemCard(
                                spec = spec,
                                isPreviewing = state.previewingRingtoneId == spec.id,
                                isAlarmDefault = defaultAlarmId == spec.id,
                                isRestDefault = restRingtoneId == spec.id,
                                onPreview = { viewModel.previewRingtone(spec.id) },
                                onAssignAlarm = { viewModel.updateProfile(defaultRingtoneId = spec.id) },
                                onAssignRest = { viewModel.updateProfile(restRingtoneId = spec.id) },
                                modifier = Modifier
                                    .staggeredCardEntrance(idx + 4, active = tabActive, disabledByPerf = noAnim)
                                    .then(if (noAnim) itemAnimMod else Modifier.animateItem())
                            )
                        }
                    }

                    SettingsCategory.SYSTEM -> {
                        item(key = "system_localization_clock", contentType = "system_localization_clock") {
                            SystemLocalizationAndClockCard(
                                selectedLang = state.appPrefs.lang,
                                onSelectLang = { viewModel.setLang(it) },
                                clockFormat = state.appPrefs.clockFormat,
                                clockSecondsFlow = viewModel.clockSecondsFlow,
                                onSelectFormat = { viewModel.setClockFormat(it) },
                                modifier = Modifier
                                    .staggeredCardEntrance(0, active = tabActive, disabledByPerf = noAnim)
                                    .then(if (noAnim) itemAnimMod else Modifier.animateItem())
                            )
                        }
                        item(key = "system_display_guide", contentType = "system_display_guide") {
                            SystemDisplayAndGuideCard(
                                keepScreenOnWorkout = state.appPrefs.keepScreenOnWorkout,
                                onToggleKeepScreenOn = { viewModel.setKeepScreenOnWorkout(it) },
                                onOpenBodyWizard = { viewModel.openBodyWizardFromSettings() },
                                onOpenTutorial = { viewModel.openTutorial(startWithLang = false) },
                                modifier = Modifier
                                    .staggeredCardEntrance(1, active = tabActive, disabledByPerf = noAnim)
                                    .then(if (noAnim) itemAnimMod else Modifier.animateItem())
                            )
                        }
                        item(key = "system_backup_restore", contentType = "system_backup_restore") {
                            BackupAndRestoreCard(
                                state = state,
                                busy = backupBusy,
                                onExportBackup = onExportBackup,
                                onImportBackup = onImportBackup,
                                modifier = Modifier
                                    .staggeredCardEntrance(2, active = tabActive, disabledByPerf = noAnim)
                                    .then(if (noAnim) itemAnimMod else Modifier.animateItem())
                            )
                        }
                    }

                    SettingsCategory.ABOUT -> {
                        item(key = "about_full_page", contentType = "about_full_page") {
                            AboutContentCards(
                                wrapHeaderInCard = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .staggeredCardEntrance(0, active = tabActive, disabledByPerf = noAnim)
                                    .then(if (noAnim) Modifier else Modifier.animateItem())
                            )
                        }
                    }
                }
            }
        }

        SettingsPinnedHeader(
            activeCategory = currentCategory,
            onBack = {
                if (currentCategory != null) {
                    selectCategory(null)
                } else {
                    onBack()
                }
            },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 640.dp)
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = contentPadding.calculateTopPadding() + 12.dp
                )
                .tutorialSpotlightTarget(TutorialSpotlightTarget.SETTINGS_HEADER)
                .onSizeChanged { headerHeightPx = it.height }
        )
    }

    val pickerMode = activeColorPickerMode
    if (pickerMode != null) {
        val isAccent = pickerMode == VisualColorPickerMode.ACCENT
        val startHex = if (isAccent) {
            MaterialYouColorEngine.colorToHex(tokens.accentColor)
        } else {
            state.appPrefs.materialTintColorHex
                ?: MaterialYouColorEngine.defaultTintForTheme(state.appPrefs.uiTheme)
        }
        VisualColorPickerDialog(
            mode = pickerMode,
            initialHex = startHex,
            quickPresets = if (isAccent) {
                GymModelHelpers.ACCENT_COLOR_PRESETS
            } else {
                GymModelHelpers.MATERIAL_TINT_PRESETS
            },
            lang = lang,
            onApplyHex = { chosenHex ->
                if (isAccent) {
                    viewModel.setAccentColor(chosenHex)
                } else {
                    viewModel.setMaterialTintColor(chosenHex)
                }
                activeColorPickerMode = null
            },
            onDismiss = { activeColorPickerMode = null }
        )
    }

    val toDelete = pendingDeleteTone
    if (toDelete != null) {
        ConfirmDeleteDialog(
            title = lang.t("Hapus Nada Dering?", "Delete Ringtone?"),
            message = lang.t(
                "Hapus nada kustom \"${toDelete.name}\"? Hari yang memakainya akan kembali ke nada bawaan.",
                "Remove custom ringtone \"${toDelete.name}\"? Days using it will revert to default."
            ),
            confirmLabel = lang.t("Hapus", "Delete"),
            cancelLabel = lang.t("Batal", "Cancel"),
            onConfirm = {
                viewModel.deleteCustomRingtone(toDelete.id)
                pendingDeleteTone = null
            },
            onDismiss = { pendingDeleteTone = null }
        )
    }

    if (confirmSignOut) {
        ConfirmDeleteDialog(
            title = if (state.isLocalMode) {
                lang.t("Ganti Mode Penyimpanan?", "Switch Storage Mode?")
            } else {
                lang.t("Keluar dari Akun?", "Sign Out?")
            },
            message = if (state.isLocalMode) {
                lang.t(
                    "Data lokalmu tetap tersimpan aman di perangkat ini dan bisa dibuka lagi kapan saja atau disinkronkan ke Google.",
                    "Your local data stays safely saved on this device and can be reopened anytime or synced to Google later."
                )
            } else {
                lang.t(
                    "Data latihanmu tetap aman tersimpan di Cloud dan akan disinkronkan kembali saat kamu masuk lagi.",
                    "Your workout data stays safely backed up in the Cloud and will resync when you sign back in."
                )
            },
            confirmLabel = if (state.isLocalMode) lang.t("Ganti Mode", "Switch Mode") else lang.t("Keluar", "Sign Out"),
            cancelLabel = lang.t("Batal", "Cancel"),
            onConfirm = {
                confirmSignOut = false
                viewModel.signOut()
            },
            onDismiss = { confirmSignOut = false }
        )
    }

    val pendingBackup = pendingBackupImport
    if (pendingBackup != null) {
        BackupImportPreviewDialog(
            pending = pendingBackup,
            busy = backupBusy,
            onConfirmMerge = { viewModel.confirmMergeBackupImport() },
            onDismiss = { viewModel.dismissBackupImportPreview() }
        )
    }
}

private fun settingsCategoryTitle(category: SettingsCategory, lang: AppLanguage): String =
    when (category) {
        SettingsCategory.PROFILE -> lang.t("Profil", "Profile")
        SettingsCategory.THEME -> lang.t("Tema", "Themes")
        SettingsCategory.CONFIGURATION -> lang.t("Konfigurasi", "Configuration")
        SettingsCategory.ALARM -> lang.t("Alarm", "Alarm")
        SettingsCategory.SYSTEM -> lang.t("Sistem", "System")
        SettingsCategory.ABOUT -> lang.t("Tentang", "About")
    }

@Composable
private fun SettingsOverviewHeroCard(
    state: IronPulseUiState,
    onSelectCategory: (SettingsCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val profile = state.profile
    val rawName = profile?.displayName?.takeIf { it.isNotBlank() }
        ?: (profile?.email ?: state.userEmail)?.substringBefore("@")
        ?: lang.t("Atlet Velolift", "Velolift Athlete")
    val nextAlarm = remember(state.schedules, lang) {
        GymModelHelpers.computeNextAlarm(state.schedules, lang)
    }
    val clockLabel = if (state.appPrefs.clockFormat == ClockFormat.H24) "24H" else "12H"
    val themeTitle = lang.t(state.appPrefs.uiTheme.titleId, state.appPrefs.uiTheme.titleEn)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_overview_hero")
            .ironGlassSurface(
                tokens = tokens,
                elevated = true,
                ambientGlowColor = tokens.accentColor
            )
            .then(
                if (!tokens.performance.noAmbientGlow) {
                    Modifier.drawWithCache {
                        val glow = Brush.radialGradient(
                            colors = listOf(
                                tokens.accentColor.copy(alpha = if (tokens.isLightTheme) 0.14f else 0.16f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.92f, size.height * 0.12f),
                            radius = (size.width * 0.65f).coerceAtLeast(160f)
                        )
                        onDrawBehind {
                            drawRect(glow)
                        }
                    }
                } else {
                    Modifier
                }
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(tokens.subtleCardShape)
                .tactilePress(pressedScale = 0.985f, disabledByPerf = noAnim)
                .clickable { onSelectCategory(SettingsCategory.PROFILE) }
                .padding(2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            UnifiedAppLogoCanvas(
                style = state.appPrefs.appIconStyle,
                size = 46.dp
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = rawName,
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tokens.palette.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (state.isLocalMode) {
                        lang.t("Penyimpanan Lokal Perangkat", "Local Device Storage")
                    } else {
                        profile?.email ?: state.userEmail
                            ?: lang.t("Kelola profil & preferensi aplikasi", "Manage profile & app preferences")
                    },
                    fontFamily = tokens.fontPack.bodyFont,
                    fontSize = 11.5.sp,
                    color = tokens.mutedTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val heroBadgeTint = when {
                state.isLocalMode -> tokens.accentTextColor
                state.isOffline -> tokens.warningColor
                else -> tokens.successColor
            }
            IronPulseTonalSurface(
                shape = RoundedCornerShape(999.dp),
                baseColor = heroBadgeTint.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, heroBadgeTint.copy(alpha = 0.35f))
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
                        tint = heroBadgeTint,
                        size = 12.dp
                    )
                    Text(
                        text = when {
                            state.isLocalMode -> lang.t("Lokal HP", "Local")
                            state.isOffline -> lang.t("Offline", "Offline")
                            else -> lang.t("Sinkron", "Synced")
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = heroBadgeTint
                    )
                }
            }
        }

        HorizontalDivider(color = tokens.dividerColor)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(tokens.wellBg)
                .padding(vertical = 6.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 52.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .tactilePress(pressedScale = 0.96f, disabledByPerf = noAnim)
                    .clickable { onSelectCategory(SettingsCategory.THEME) }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("settings_hero_theme_chip"),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(tokens.accentColor)
                    )
                    Text(
                        text = lang.t("GAYA TEMA", "THEME LOOK"),
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        color = tokens.mutedTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = themeTitle,
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(30.dp)
                    .background(tokens.dividerColor)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 52.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .tactilePress(pressedScale = 0.96f, disabledByPerf = noAnim)
                    .clickable { onSelectCategory(SettingsCategory.SYSTEM) }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("settings_hero_system_chip"),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = lang.t("BAHASA & JAM", "LANG & CLOCK"),
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    color = tokens.mutedTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${state.appPrefs.lang.name} · $clockLabel",
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(30.dp)
                    .background(tokens.dividerColor)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 52.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .tactilePress(pressedScale = 0.96f, disabledByPerf = noAnim)
                    .clickable { onSelectCategory(SettingsCategory.ALARM) }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("settings_hero_alarm_chip"),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = lang.t("JADWAL ALARM", "NEXT ALARM"),
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    color = tokens.mutedTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = nextAlarm?.let { "${it.dayLabel.take(3)} ${it.alarmTime}" }
                        ?: lang.t("Nonaktif", "Off"),
                    fontFamily = tokens.fontPack.monoFont,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (nextAlarm != null) tokens.accentTextColor else tokens.palette.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SettingsQuickControlsCard(
    state: IronPulseUiState,
    onSelectTheme: (UiTheme) -> Unit,
    onSelectAppIcon: (AppIconStyle) -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleClock: () -> Unit,
    onCyclePerformance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations

    val perfLabel = when (state.appPrefs.performance) {
        PerformancePreferences() -> lang.t("Seimbang", "Balanced")
        PerformancePreferences(noAnimations = false, noAmbientGlow = true, staticMascot = false) ->
            lang.t("Hemat", "Battery")
        PerformancePreferences(noAnimations = true, noAmbientGlow = true, staticMascot = true) ->
            lang.t("Ultra", "Ultra")
        else -> lang.t("Kustom", "Custom")
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_quick_controls_card")
            .ironGlassSurface(tokens)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = lang.t("PINTASAN CEPAT", "QUICK CONTROLS"),
                fontFamily = tokens.fontPack.monoFont,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = tokens.accentTextColor
            )
            Text(
                text = lang.t(
                    state.appPrefs.appIconStyle.titleId,
                    state.appPrefs.appIconStyle.titleEn
                ),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = tokens.mutedTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Row 1: 4 Instant Theme Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            UiTheme.entries.forEach { theme ->
                val active = state.appPrefs.uiTheme == theme
                val previewAccent = resolvePreviewAccentForTheme(theme, tokens.accentColor, tokens.timePhase)
                val pillBg by animateColorAsState(
                    targetValue = if (active) {
                        lerp(tokens.wellBg, previewAccent, if (tokens.isLightTheme) 0.20f else 0.22f)
                    } else {
                        tokens.wellBg
                    },
                    animationSpec = tween(durationMillis = if (noAnim) 0 else IronPulseMotion.DURATION_FAST_MS),
                    label = "quickThemeBg_${theme.wireValue}"
                )
                val shortName = when (theme) {
                    UiTheme.AMOLED_STEALTH -> "Stealth"
                    UiTheme.MATERIAL_YOU -> "Material"
                    UiTheme.FRUTIGER_AERO -> "Aero"
                    UiTheme.GTA_VI -> "Vice"
                }
                IronPulseTonalSurface(
                    onClick = { onSelectTheme(theme) },
                    shape = tokens.buttonShape,
                    baseColor = pillBg,
                    isAccent = false,
                    pressedScale = 0.95f,
                    border = BorderStroke(
                        width = if (active) 1.4.dp else 1.dp,
                        color = if (active) previewAccent else tokens.subtleBorderColor
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_quick_theme_${theme.wireValue}"),
                    visualModifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(previewAccent)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = shortName,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (active) tokens.palette.onSurface else tokens.mutedTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Row 2: 5 Unified App Logo Variations
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AppIconStyle.entries.forEach { style ->
                val active = state.appPrefs.appIconStyle == style
                IronPulseTonalSurface(
                    onClick = { onSelectAppIcon(style) },
                    shape = RoundedCornerShape(12.dp),
                    baseColor = if (active) {
                        lerp(tokens.wellBg, tokens.accentColor, 0.18f)
                    } else {
                        tokens.wellBg
                    },
                    isAccent = false,
                    pressedScale = 0.94f,
                    border = BorderStroke(
                        width = if (active) 1.5.dp else 1.dp,
                        color = if (active) tokens.accentColor else tokens.subtleBorderColor
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_quick_icon_${style.wireValue}"),
                    visualModifier = Modifier.defaultMinSize(minHeight = 52.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        UnifiedAppLogoCanvas(
                            style = style,
                            size = 26.dp
                        )
                        Text(
                            text = style.badgeLabel,
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 8.5.sp,
                            fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (active) tokens.accentTextColor else tokens.mutedTextColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Row 3: 1-Tap Utility Toggles (Language, Clock, Performance)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IronPulseTonalSurface(
                onClick = onToggleLanguage,
                shape = tokens.buttonShape,
                baseColor = tokens.wellBg,
                pressedScale = 0.95f,
                border = BorderStroke(1.dp, tokens.subtleBorderColor),
                modifier = Modifier
                    .weight(1f)
                    .testTag("settings_quick_lang_toggle"),
                visualModifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = state.appPrefs.lang.name,
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.accentTextColor
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = lang.t("Bahasa", "Lang"),
                        fontSize = 10.5.sp,
                        color = tokens.mutedTextColor,
                        maxLines = 1
                    )
                }
            }

            IronPulseTonalSurface(
                onClick = onToggleClock,
                shape = tokens.buttonShape,
                baseColor = tokens.wellBg,
                pressedScale = 0.95f,
                border = BorderStroke(1.dp, tokens.subtleBorderColor),
                modifier = Modifier
                    .weight(1f)
                    .testTag("settings_quick_clock_toggle"),
                visualModifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (state.appPrefs.clockFormat == ClockFormat.H24) "24H" else "12H",
                        fontFamily = tokens.fontPack.monoFont,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.accentTextColor
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = lang.t("Jam", "Clock"),
                        fontSize = 10.5.sp,
                        color = tokens.mutedTextColor,
                        maxLines = 1
                    )
                }
            }

            IronPulseTonalSurface(
                onClick = onCyclePerformance,
                shape = tokens.buttonShape,
                baseColor = tokens.wellBg,
                pressedScale = 0.95f,
                border = BorderStroke(1.dp, tokens.subtleBorderColor),
                modifier = Modifier
                    .weight(1f)
                    .testTag("settings_quick_perf_cycle"),
                visualModifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ThemedIcon(
                        icon = IronPulseIcon.SPEED,
                        contentDescription = null,
                        tint = tokens.accentTextColor,
                        size = 13.dp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = perfLabel,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = tokens.palette.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsHubSectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            fontFamily = tokens.fontPack.monoFont,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.9.sp,
            color = tokens.accentTextColor.copy(alpha = 0.90f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun settingsCategoryIcon(category: SettingsCategory): IronPulseIcon =
    when (category) {
        SettingsCategory.PROFILE -> IronPulseIcon.PERSON
        SettingsCategory.THEME -> IronPulseIcon.PALETTE
        SettingsCategory.CONFIGURATION -> IronPulseIcon.SPEED
        SettingsCategory.ALARM -> IronPulseIcon.ALARM
        SettingsCategory.SYSTEM -> IronPulseIcon.SETTINGS
        SettingsCategory.ABOUT -> IronPulseIcon.INFO
    }

@Composable
private fun SettingsCategoryRow(
    category: SettingsCategory,
    state: IronPulseUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val title = settingsCategoryTitle(category, lang)
    val icon = settingsCategoryIcon(category)
    val context = LocalContext.current
    val appVersionLabel = remember(context) {
        val raw = runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull().orEmpty().ifBlank { "1.0.0" }
        "v${raw.replace('-', ' ')}"
    }
    val summary = remember(category, state, lang, appVersionLabel) {
        when (category) {
            SettingsCategory.PROFILE -> {
                val name = state.profile?.displayName?.takeIf { it.isNotBlank() }
                    ?: (state.profile?.email ?: state.userEmail)?.takeIf { !state.isLocalMode }?.substringBefore("@")
                    ?: lang.t("Atlet", "Athlete")
                val syncTag = when {
                    state.isLocalMode -> lang.t("Lokal HP", "Local Device")
                    state.isOffline -> lang.t("Offline", "Offline")
                    else -> lang.t("Sinkron Cloud", "Cloud Synced")
                }
                "$name · $syncTag"
            }
            SettingsCategory.THEME -> {
                val tTitle = lang.t(state.appPrefs.uiTheme.titleId, state.appPrefs.uiTheme.titleEn)
                val lTitle = lang.t(state.appPrefs.appIconStyle.titleId, state.appPrefs.appIconStyle.titleEn)
                "$tTitle · $lTitle"
            }
            SettingsCategory.CONFIGURATION -> {
                val perf = state.appPrefs.performance
                val perfLabel = when (perf) {
                    PerformancePreferences() -> lang.t("Seimbang", "Balanced")
                    PerformancePreferences(noAnimations = false, noAmbientGlow = true, staticMascot = false) ->
                        lang.t("Hemat Daya", "Battery Saver")
                    PerformancePreferences(noAnimations = true, noAmbientGlow = true, staticMascot = true) ->
                        lang.t("Ultra Ringan", "Ultra Light")
                    else -> lang.t("Kustom", "Custom")
                }
                val personaLabel = state.appPrefs.mascotPersonality.label(lang)
                "$personaLabel · $perfLabel"
            }
            SettingsCategory.ALARM -> {
                val vol = ((state.profile?.volume ?: 0.85) * 100).toInt()
                val snooze = state.profile?.snoozeMinutes ?: 5
                lang.t("Volume $vol% · Tunda $snooze mnt", "Volume $vol% · Snooze ${snooze}m")
            }
            SettingsCategory.SYSTEM -> {
                val clockLabel = if (state.appPrefs.clockFormat == ClockFormat.H24) "24H" else "12H"
                "${state.appPrefs.lang.displayName} · $clockLabel · ${lang.t("Cadangan", "Backup")}"
            }
            SettingsCategory.ABOUT -> "Velolift $appVersionLabel"
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 68.dp)
            .testTag(category.testTag)
            .tactilePress(pressedScale = 0.985f, disabledByPerf = noAnim)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .ironTonalControl(
                    tokens = tokens,
                    shape = tokens.buttonShape,
                    baseColor = tokens.accentColor.copy(alpha = if (tokens.isLightTheme) 0.13f else 0.15f),
                    isAccent = false
                )
                .border(
                    width = 1.dp,
                    color = tokens.accentColor.copy(alpha = if (tokens.isLightTheme) 0.28f else 0.24f),
                    shape = tokens.buttonShape
                ),
            contentAlignment = Alignment.Center
        ) {
            ThemedIcon(
                icon = icon,
                contentDescription = null,
                tint = tokens.accentTextColor,
                size = 20.dp
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                fontFamily = tokens.fontPack.displayFont,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = tokens.palette.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = summary,
                fontFamily = tokens.fontPack.bodyFont,
                fontSize = 12.sp,
                color = tokens.mutedTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        when (category) {
            SettingsCategory.THEME -> {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UnifiedAppLogoCanvas(
                        style = state.appPrefs.appIconStyle,
                        size = 20.dp
                    )
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(tokens.accentColor)
                    )
                }
            }
            SettingsCategory.PROFILE -> {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (state.isOffline) tokens.warningColor else tokens.successColor)
                )
            }
            else -> Unit
        }

        ThemedIcon(
            icon = IronPulseIcon.CHEVRON_RIGHT,
            contentDescription = null,
            tint = tokens.mutedTextColor.copy(alpha = 0.8f),
            size = 20.dp
        )
    }
}

@Composable
private fun SettingsPinnedHeader(
    activeCategory: SettingsCategory?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val headerTitle = if (activeCategory == null) {
        lang.t("Pengaturan", "Settings")
    } else {
        settingsCategoryTitle(activeCategory, lang)
    }
    val backButtonTag = if (activeCategory == null) "settings_hub_back_button" else "settings_subpage_back_button"

    Row(
        modifier = modifier
            .fillMaxWidth()
            .ironGlassSurface(tokens = tokens)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IronPulseTonalSurface(
            onClick = onBack,
            shape = tokens.buttonShape,
            baseColor = tokens.controlBg,
            border = BorderStroke(1.dp, tokens.surfaceBorderColor),
            modifier = Modifier.testTag(backButtonTag),
            visualModifier = Modifier.defaultMinSize(minHeight = 48.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                ThemedIcon(
                    icon = IronPulseIcon.BACK,
                    contentDescription = lang.t("Kembali", "Back"),
                    tint = tokens.palette.onSurface,
                    size = 16.dp
                )
                Text(
                    text = lang.t("Kembali", "Back"),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurface
                )
            }
        }

        Text(
            text = headerTitle,
            fontFamily = tokens.fontPack.displayFont,
            fontSize = 19.sp,
            fontWeight = FontWeight.ExtraBold,
            color = tokens.palette.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        IronPulseTonalSurface(
            shape = tokens.buttonShape,
            baseColor = tokens.accentColor.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, tokens.accentColor.copy(alpha = 0.28f))
        ) {
            Text(
                text = if (activeCategory == null) tokens.fontPack.osBadgeLabel else lang.t("Pengaturan", "Settings"),
                fontFamily = if (activeCategory == null) tokens.fontPack.monoFont else tokens.fontPack.bodyFont,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = tokens.accentTextColor,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
            )
        }
    }
}
