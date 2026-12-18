package com.fathan.ironpulse.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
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
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.ClockFormat
import com.fathan.ironpulse.model.CustomRingtone
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.PerformancePreferences
import com.fathan.ironpulse.ui.components.AboutContentCards
import com.fathan.ironpulse.ui.components.ConfirmDeleteDialog
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.IronPulseMotion
import com.fathan.ironpulse.ui.components.ThemeBrandEmblem
import com.fathan.ironpulse.ui.components.ThemedIcon
import com.fathan.ironpulse.ui.components.TutorialSpotlightTarget
import com.fathan.ironpulse.ui.components.VisualColorPickerDialog
import com.fathan.ironpulse.ui.components.VisualColorPickerMode
import com.fathan.ironpulse.ui.components.staggeredCardEntrance
import com.fathan.ironpulse.ui.components.tactilePress
import com.fathan.ironpulse.ui.components.tutorialSpotlightTarget
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.LocalTabActive
import com.fathan.ironpulse.ui.theme.MaterialYouColorEngine
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.theme.ironTonalControl
import com.fathan.ironpulse.ui.viewmodel.AppUpdateState
import com.fathan.ironpulse.ui.viewmodel.GymViewModel
import com.fathan.ironpulse.ui.viewmodel.IronPulseUiState
import java.util.Locale

enum class SettingsCategory(val testTag: String) {
    PROFILE("settings_menu_profile"),
    THEME("settings_menu_theme"),
    CONFIGURATION("settings_menu_configuration"),
    ALARM("settings_menu_alarm"),
    SYSTEM("settings_menu_system"),
    ABOUT("settings_menu_about")
}

enum class ThemeSettingsSubTab(
    val testTag: String,
    val labelId: String,
    val labelEn: String
) {
    THEME("theme_subtab_theme", "Tema", "Theme"),
    COLOR("theme_subtab_color", "Warna", "Color"),
    CLOCK("theme_subtab_clock", "Jam", "Clock"),
    CTA_BUTTON("theme_subtab_cta", "Tombol", "Button"),
    APP_ICON("theme_subtab_icon", "Ikon", "Icon")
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
    var selectedThemeTab by rememberSaveable { mutableStateOf(ThemeSettingsSubTab.THEME) }
    var activeColorPickerMode by remember { mutableStateOf<VisualColorPickerMode?>(null) }
    var pendingDeleteTone by remember { mutableStateOf<CustomRingtone?>(null) }
    val pendingBackupImport by viewModel.pendingBackupImportFlow.collectAsStateWithLifecycle()
    val backupBusy by viewModel.backupBusyFlow.collectAsStateWithLifecycle()
    val appUpdateState by viewModel.appUpdateStateFlow.collectAsStateWithLifecycle()

    val fallbackListState = rememberLazyListState()
    val themeSubTabListStates = remember {
        ThemeSettingsSubTab.entries.associateWith { LazyListState() }
    }
    var headerHeightPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val headerHeightDp = with(density) { headerHeightPx.toDp() }

    val itemAnimMod: Modifier = Modifier

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideSettings = maxWidth >= 760.dp
        val settingsMaxWidth = if (isWideSettings) 880.dp else 640.dp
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
                .widthIn(max = settingsMaxWidth)
                .fillMaxSize(),
            label = "settingsCategoryTransition"
        ) { category ->
            val listState = if (category == SettingsCategory.THEME) {
                themeSubTabListStates[selectedThemeTab] ?: fallbackListState
            } else {
                subTabListStates[category?.name ?: "HUB"] ?: fallbackListState
            }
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
                                            sectionIndex + 1,
                                            active = tabActive,
                                            disabledByPerf = noAnim
                                        )
                                        .then(if (noAnim) itemAnimMod else Modifier.animateItem()),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    SettingsHubSectionHeader(
                                        title = sectionTitle,
                                        modifier = Modifier
                                            .padding(top = 4.dp)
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
                                                    modifier = Modifier.padding(start = 54.dp, end = 16.dp),
                                                    color = tokens.dividerColor
                                                )
                                            }
                                            SettingsCategoryRow(
                                                category = cat,
                                                state = state,
                                                hasPendingAppUpdate = cat == SettingsCategory.SYSTEM && (
                                                    appUpdateState is AppUpdateState.Available ||
                                                        appUpdateState is AppUpdateState.ReadyToInstall ||
                                                        appUpdateState is AppUpdateState.NeedsInstallPermission
                                                    ),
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
                        item(key = "theme_subtab_body", contentType = "theme_subtab_body") {
                            AnimatedContent(
                                targetState = selectedThemeTab,
                                transitionSpec = {
                                    if (noAnim) {
                                        EnterTransition.None togetherWith ExitTransition.None
                                    } else {
                                        val forward = targetState.ordinal >= initialState.ordinal
                                        (slideInHorizontally(tween(220)) { if (forward) it / 8 else -it / 8 } +
                                            fadeIn(tween(180))) togetherWith
                                            (slideOutHorizontally(tween(170)) { if (forward) -it / 10 else it / 10 } +
                                                fadeOut(tween(140)))
                                    }
                                },
                                label = "themeSubtabTransition"
                            ) { activeSubTab ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .staggeredCardEntrance(1, active = tabActive, disabledByPerf = noAnim),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    when (activeSubTab) {
                                        ThemeSettingsSubTab.THEME -> {
                                            ThemesGridCard(
                                                selectedTheme = state.appPrefs.uiTheme,
                                                studioSlateDarkMode = state.appPrefs.studioSlateDarkMode,
                                                onSelectTheme = { viewModel.setUiTheme(it) },
                                                onSelectStudioSlateTheme = { darkMode ->
                                                    viewModel.selectStudioSlateTheme(darkMode)
                                                },
                                                onResetTheme = { viewModel.resetThemeCustomization() }
                                            )
                                        }
                                        ThemeSettingsSubTab.COLOR -> {
                                            ColorPairTemplatesCard(
                                                accentColorHex = state.appPrefs.accentColorHex,
                                                materialTintColorHex = state.appPrefs.materialTintColorHex,
                                                onSelectTemplate = { viewModel.applyColorTemplate(it) }
                                            )
                                            AccentAndTintSettingsCard(
                                                accentColorHex = state.appPrefs.accentColorHex,
                                                materialTintColorHex = state.appPrefs.materialTintColorHex,
                                                onSelectAccent = { viewModel.setAccentColor(it) },
                                                onOpenAccentPicker = { activeColorPickerMode = VisualColorPickerMode.ACCENT },
                                                onOpenTintPicker = { activeColorPickerMode = VisualColorPickerMode.SURFACE_TINT },
                                                onSelectMaterialTint = { viewModel.setMaterialTintColor(it) },
                                                selectedDayTimeMode = state.appPrefs.todayThemeMode,
                                                onSelectDayTimeMode = { viewModel.setTodayThemeMode(it) }
                                            )
                                            TodayPhaseMoodCard(
                                                selectedMode = state.appPrefs.todayThemeMode,
                                                onSelectMode = { viewModel.setTodayThemeMode(it) }
                                            )
                                        }
                                        ThemeSettingsSubTab.CLOCK -> {
                                            ClockStylePickerCard(
                                                selectedStyle = state.appPrefs.clockStyle,
                                                selectedAnimation = state.appPrefs.clockAnimation,
                                                clockSecondsFlow = viewModel.clockSecondsFlow,
                                                clockFormat = state.appPrefs.clockFormat,
                                                onSelectStyle = { viewModel.setClockStyle(it) },
                                                onSelectAnimation = { viewModel.setClockAnimation(it) }
                                            )
                                        }
                                        ThemeSettingsSubTab.CTA_BUTTON -> {
                                            WorkoutCtaThemePickerCard(
                                                selectedVariant = state.appPrefs.workoutCtaVariant,
                                                currentUiTheme = state.appPrefs.uiTheme,
                                                onSelectVariant = { viewModel.setWorkoutCtaVariant(it) }
                                            )
                                        }
                                        ThemeSettingsSubTab.APP_ICON -> {
                                            AppIconPickerCard(
                                                selectedStyle = state.appPrefs.appIconStyle,
                                                onSelectStyle = { viewModel.setAppIconStyle(it) }
                                            )
                                        }
                                    }
                                }
                            }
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
                                allowWorkoutRepAndTimeEdit = state.appPrefs.allowWorkoutRepAndTimeEdit,
                                onToggleAllowRepTimeEdit = { viewModel.setAllowWorkoutRepAndTimeEdit(it) },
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
                        item(key = "system_app_update", contentType = "system_app_update") {
                            AppUpdateSettingsCard(
                                installedVersion = viewModel.currentAppVersionName(),
                                configuredRepoSlug = state.appPrefs.updateRepoSlug,
                                autoCheckEnabled = state.appPrefs.autoCheckUpdates,
                                lastCheckAtMs = state.appPrefs.lastUpdateCheckAtMs,
                                updateState = appUpdateState,
                                onSaveRepoSlug = { viewModel.setUpdateRepoSlug(it) },
                                onToggleAutoCheck = { viewModel.setAutoCheckUpdates(it) },
                                onCheckUpdates = { viewModel.checkForAppUpdates(manual = true) },
                                onOpenUpdateDialog = { viewModel.openUpdateDialog() },
                                onCancelDownload = { viewModel.cancelAppUpdateDownload() },
                                onInstallOrRequestPermission = { viewModel.triggerOrRetryApkInstall() },
                                modifier = Modifier
                                    .staggeredCardEntrance(3, active = tabActive, disabledByPerf = noAnim)
                                    .then(if (noAnim) itemAnimMod else Modifier.animateItem())
                            )
                        }
                    }

                    SettingsCategory.ABOUT -> {
                        item(key = "about_full_page", contentType = "about_full_page") {
                            AboutContentCards(
                                wrapHeaderInCard = true,
                                updateState = appUpdateState,
                                onCheckOrOpenUpdate = {
                                    when (appUpdateState) {
                                        is AppUpdateState.Available,
                                        is AppUpdateState.Downloading,
                                        is AppUpdateState.ReadyToInstall,
                                        is AppUpdateState.NeedsInstallPermission -> viewModel.openUpdateDialog()
                                        else -> {
                                            if (state.appPrefs.updateRepoSlug.isBlank()) {
                                                selectCategory(SettingsCategory.SYSTEM)
                                            }
                                            viewModel.checkForAppUpdates(manual = true)
                                        }
                                    }
                                },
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

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = settingsMaxWidth)
                .background(tokens.canvasBg)
                .padding(
                    top = contentPadding.calculateTopPadding() + 4.dp
                )
                .onSizeChanged { headerHeightPx = it.height },
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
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
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .tutorialSpotlightTarget(TutorialSpotlightTarget.SETTINGS_HEADER)
            )
            if (currentCategory == SettingsCategory.THEME) {
                ThemeSettingsSubTabBar(
                    selectedTab = selectedThemeTab,
                    onSelectTab = { selectedThemeTab = it },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            HorizontalDivider(color = tokens.dividerColor)
        }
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

    val subtitleText = when {
        state.isLocalMode -> lang.t("Penyimpanan lokal di perangkat", "Stored locally on device")
        state.isOffline -> "${profile?.email ?: state.userEmail ?: lang.t("Akun", "Account")} · ${lang.t("Offline", "Offline")}"
        else -> "${profile?.email ?: state.userEmail ?: lang.t("Kelola profil", "Manage profile")} · ${lang.t("Sinkron", "Synced")}"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_overview_hero")
            .ironGlassSurface(tokens = tokens)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(tokens.subtleCardShape)
                .tactilePress(pressedScale = 0.985f, disabledByPerf = noAnim)
                .clickable { onSelectCategory(SettingsCategory.PROFILE) }
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ThemeBrandEmblem(
                theme = tokens.uiTheme,
                accentOverride = tokens.accentColor,
                size = 42.dp
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = rawName,
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.palette.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitleText,
                    fontFamily = tokens.fontPack.bodyFont,
                    fontSize = 12.sp,
                    color = tokens.mutedTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            ThemedIcon(
                icon = IronPulseIcon.CHEVRON_RIGHT,
                contentDescription = null,
                tint = tokens.mutedTextColor.copy(alpha = 0.72f),
                size = 18.dp
            )
        }

        HorizontalDivider(color = tokens.dividerColor)

        val heroChipShape = tokens.buttonShape
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(heroChipShape)
                    .tactilePress(pressedScale = 0.97f, disabledByPerf = noAnim)
                    .clickable { onSelectCategory(SettingsCategory.THEME) }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .testTag("settings_hero_theme_chip"),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = lang.t("Tema", "Theme"),
                    fontFamily = tokens.fontPack.bodyFont,
                    fontSize = 11.sp,
                    color = tokens.mutedTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = themeTitle,
                    fontFamily = tokens.fontPack.displayFont,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.palette.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(28.dp)
                    .background(tokens.dividerColor)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(heroChipShape)
                    .tactilePress(pressedScale = 0.97f, disabledByPerf = noAnim)
                    .clickable { onSelectCategory(SettingsCategory.SYSTEM) }
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .testTag("settings_hero_system_chip"),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = lang.t("Bahasa & Jam", "Lang & Clock"),
                    fontFamily = tokens.fontPack.bodyFont,
                    fontSize = 11.sp,
                    color = tokens.mutedTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${state.appPrefs.lang.name} · $clockLabel",
                    fontFamily = tokens.fontPack.bodyFont,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.palette.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(28.dp)
                    .background(tokens.dividerColor)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(heroChipShape)
                    .tactilePress(pressedScale = 0.97f, disabledByPerf = noAnim)
                    .clickable { onSelectCategory(SettingsCategory.ALARM) }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .testTag("settings_hero_alarm_chip"),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = lang.t("Alarm", "Alarm"),
                    fontFamily = tokens.fontPack.bodyFont,
                    fontSize = 11.sp,
                    color = tokens.mutedTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = nextAlarm?.let { "${it.dayLabel.take(3)} ${it.alarmTime}" }
                        ?: lang.t("Nonaktif", "Off"),
                    fontFamily = tokens.fontPack.bodyFont,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (nextAlarm != null) tokens.accentTextColor else tokens.palette.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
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
    Text(
        text = title.uppercase(Locale.getDefault()),
        fontFamily = tokens.fontPack.monoFont,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        color = tokens.mutedTextColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp)
    )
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
    hasPendingAppUpdate: Boolean = false,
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
        }.getOrNull().orEmpty().ifBlank { "1.1.0" }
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
            .defaultMinSize(minHeight = 62.dp)
            .testTag(category.testTag)
            .tactilePress(pressedScale = 0.985f, disabledByPerf = noAnim)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ThemedIcon(
            icon = icon,
            contentDescription = null,
            tint = tokens.palette.onSurfaceVariant,
            size = 22.dp
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                fontFamily = tokens.fontPack.displayFont,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = tokens.palette.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = summary,
                fontFamily = tokens.fontPack.bodyFont,
                fontSize = 12.5.sp,
                color = tokens.mutedTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        when (category) {
            SettingsCategory.THEME -> {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(tokens.adaptiveCircleOrBoxShape())
                        .background(tokens.accentColor)
                )
            }
            SettingsCategory.PROFILE -> if (state.isOffline) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(tokens.adaptiveCircleOrBoxShape())
                        .background(tokens.warningColor)
                )
            }
            SettingsCategory.SYSTEM -> if (hasPendingAppUpdate) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(tokens.adaptiveCircleOrBoxShape())
                        .background(tokens.accentColor)
                        .testTag("settings_system_update_dot")
                )
            }
            else -> Unit
        }

        ThemedIcon(
            icon = IronPulseIcon.CHEVRON_RIGHT,
            contentDescription = null,
            tint = tokens.mutedTextColor.copy(alpha = 0.7f),
            size = 18.dp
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
            .defaultMinSize(minHeight = 48.dp)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        com.fathan.ironpulse.ui.theme.IronPulseIconButton(
            onClick = onBack,
            modifier = Modifier.testTag(backButtonTag)
        ) {
            ThemedIcon(
                icon = IronPulseIcon.BACK,
                contentDescription = lang.t("Kembali", "Back"),
                tint = tokens.palette.onSurface,
                size = 22.dp
            )
        }

        Text(
            text = headerTitle,
            fontFamily = tokens.fontPack.displayFont,
            fontSize = if (activeCategory == null) 21.sp else 19.sp,
            fontWeight = FontWeight.Bold,
            color = tokens.palette.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}
