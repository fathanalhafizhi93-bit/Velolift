package com.fathan.ironpulse

import android.app.Application
import android.content.ComponentName
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.fathan.ironpulse.data.AppPreferences
import com.fathan.ironpulse.data.PreferencesStore
import com.fathan.ironpulse.data.VeloliftBackupCodec
import com.fathan.ironpulse.data.VeloliftBackupPayload
import com.fathan.ironpulse.model.AppIconStyle
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.ClockAnimation
import com.fathan.ironpulse.model.ClockFormat
import com.fathan.ironpulse.model.ClockStyle
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.DayTimePhase
import com.fathan.ironpulse.model.PerformancePreferences
import com.fathan.ironpulse.model.ScheduleLibraryState
import com.fathan.ironpulse.model.UiTheme
import com.fathan.ironpulse.model.UserProfile
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import com.fathan.ironpulse.data.GymPresets
import com.fathan.ironpulse.model.ExerciseItem
import com.fathan.ironpulse.model.MuscleGroup
import com.fathan.ironpulse.model.ResolvedWorkoutCtaVisual
import com.fathan.ironpulse.model.WorkoutCtaTheme
import com.fathan.ironpulse.model.WorkoutCtaVariant
import com.fathan.ironpulse.model.WorkoutLogEntry
import com.fathan.ironpulse.model.WorkoutSetLog
import com.fathan.ironpulse.ui.components.AmbientPhaseBackdrop
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.IronPulseTopBar
import com.fathan.ironpulse.ui.components.LiveFluidClockSlot
import com.fathan.ironpulse.ui.components.MascotOrbFace
import com.fathan.ironpulse.ui.components.PolishedEmptyStateCard
import com.fathan.ironpulse.ui.components.ThemeBrandEmblem
import com.fathan.ironpulse.ui.components.ThemedPhaseLogoEmblem
import com.fathan.ironpulse.ui.components.UnifiedAppLogoCanvas
import com.fathan.ironpulse.ui.screens.HeroAnimatedAtmosphereLayer
import com.fathan.ironpulse.ui.screens.SettingsCategory
import com.fathan.ironpulse.ui.screens.SettingsScreen
import com.fathan.ironpulse.ui.screens.ThemeSettingsSubTab
import com.fathan.ironpulse.ui.screens.TodayScreen
import com.fathan.ironpulse.ui.screens.WorkoutScreen
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseTheme
import com.fathan.ironpulse.ui.theme.IronPulseThemeTokens
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.LocalTabActive
import com.fathan.ironpulse.ui.theme.LocalTabSettled
import com.fathan.ironpulse.ui.theme.MaterialYouColorEngine
import com.fathan.ironpulse.ui.viewmodel.AppTab
import com.fathan.ironpulse.ui.viewmodel.GymViewModel
import com.fathan.ironpulse.ui.viewmodel.IronPulseUiState
import com.fathan.ironpulse.ui.viewmodel.MascotEyeState
import com.fathan.ironpulse.ui.viewmodel.MascotUiState
import com.fathan.ironpulse.ui.viewmodel.RestTimerDisplayState
import com.fathan.ironpulse.util.LauncherIconManager
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SettingsRevampAndAppLogosTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun appIconStyle_eightUnifiedAliasesRegisteredAndSwitchCleanly() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        val pm = ctx.packageManager

        assertEquals(15, AppIconStyle.entries.size)
        assertEquals(15, AppIconStyle.entries.map { it.wireValue }.toSet().size)
        assertEquals(15, AppIconStyle.entries.map { it.aliasClassName }.toSet().size)

        // Every launcher alias must resolve in the manifest
        AppIconStyle.entries.forEach { style ->
            val cn = ComponentName(ctx.packageName, style.aliasClassName)
            val info = pm.getActivityInfo(cn, PackageManager.GET_META_DATA or PackageManager.MATCH_DISABLED_COMPONENTS)
            assertEquals(style.aliasClassName, info.name)
            if (style == AppIconStyle.STEALTH_OBSIDIAN) {
                assertTrue("Default launcher alias should be enabled", info.enabled)
            }
        }

        // Switching across all 15 styles enables only the target alias
        AppIconStyle.entries.forEach { target ->
            assertTrue(LauncherIconManager.applyLauncherIcon(ctx, target))
            assertEquals(target, LauncherIconManager.resolveEnabledStyle(ctx))
            AppIconStyle.entries.forEach { candidate ->
                val state = pm.getComponentEnabledSetting(ComponentName(ctx.packageName, candidate.aliasClassName))
                if (candidate == target) {
                    assertEquals(PackageManager.COMPONENT_ENABLED_STATE_ENABLED, state)
                } else {
                    assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DISABLED, state)
                }
            }
        }
    }

    @Test
    fun preferencesAndBackupCodec_roundTripAppIconStyle() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        val prefsStore = PreferencesStore(ctx)
        prefsStore.setAppIconStyle(AppIconStyle.VICE_PASTEL)
        assertEquals(AppIconStyle.VICE_PASTEL, prefsStore.state.value.appIconStyle)

        val reloadedStore = PreferencesStore(ctx)
        assertEquals(AppIconStyle.VICE_PASTEL, reloadedStore.state.value.appIconStyle)

        val payload = VeloliftBackupPayload(
            exportedAtMs = 1_700_000_000_000L,
            profile = UserProfile(userId = "u_icon_test", email = "raka@velolift.app", displayName = "Raka"),
            preferences = AppPreferences(
                uiTheme = UiTheme.GTA_VI,
                appIconStyle = AppIconStyle.VICE_PASTEL
            ),
            schedules = emptyMap(),
            workoutHistory = emptyList()
        )
        val encoded = VeloliftBackupCodec.encodeBackup(payload)
        assertTrue(encoded.contains("\"appIconStyle\"") && encoded.contains("\"vice-pastel\""))
        val decoded = VeloliftBackupCodec.decodeBackup(encoded, targetUid = "u_icon_test")
        assertEquals(UiTheme.GTA_VI, decoded.preferences?.uiTheme)
        assertEquals(AppIconStyle.VICE_PASTEL, decoded.preferences?.appIconStyle)
    }

    @Test
    fun unifiedLogoAndVicePastelEmblems_renderAcrossAllStylesAndThemes() {
        var gtaTokens: IronPulseThemeTokens? = null
        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.GTA_VI,
                    appIconStyle = AppIconStyle.VICE_PASTEL,
                    performance = PerformancePreferences(noAnimations = false, staticMascot = true)
                ),
                timePhase = DayTimePhase.NIGHT
            ) {
                gtaTokens = LocalIronPulseTokens.current
                AmbientPhaseBackdrop()
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppIconStyle.entries.forEach { style ->
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            UnifiedAppLogoCanvas(style = style, size = 40.dp)
                            ThemeBrandEmblem(
                                theme = UiTheme.GTA_VI,
                                size = 28.dp,
                                iconStyleOverride = style
                            )
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()
        val resolvedGta = gtaTokens!!
        assertEquals(Color(0xFFFF5E97), resolvedGta.palette.primary)
        assertEquals(Color(0xFF22D3EE), resolvedGta.palette.secondary)
        assertEquals(Color(0xFFFFB067), resolvedGta.palette.tertiary)
        assertEquals(Color(0xFF130D24), resolvedGta.canvasBg)
        composeRule.onNodeWithTag("os_backdrop_gta-vi").assertIsDisplayed()
        AppIconStyle.entries.forEach { style ->
            composeRule.onNodeWithTag("unified_app_logo_${style.wireValue}").assertIsDisplayed()
        }
    }

    @Test
    fun settingsHub_noQuickControlsAndThemeLogoPickerWorkEndToEnd() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        if (FirebaseApp.getApps(ctx).isEmpty()) {
            FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]

            composeRule.setContent {
                val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
                IronPulseTheme(
                    prefs = uiState.appPrefs.copy(
                        performance = uiState.appPrefs.performance.copy(noAnimations = true)
                    ),
                    timePhase = uiState.timePhase
                ) {
                    CompositionLocalProvider(LocalTabActive provides true) {
                        SettingsScreen(
                            state = uiState,
                            viewModel = viewModel,
                            contentPadding = PaddingValues(0.dp),
                            onBack = {},
                            onRequestNotificationPermission = {},
                            onOpenExactAlarmSettings = {},
                            onPickCustomRingtone = {}
                        )
                    }
                }
            }

            composeRule.runOnUiThread {
                viewModel.chooseLocalStorageMode()
                viewModel.setLang(AppLanguage.ID)
                viewModel.setClockFormat(ClockFormat.H24)
                viewModel.setUiTheme(UiTheme.AMOLED_STEALTH)
                viewModel.setAppIconStyle(AppIconStyle.STEALTH_OBSIDIAN)
            }
            composeRule.waitForIdle()

            // Verify Hub renders Overview Hero + sections and Quick Settings card is completely removed
            composeRule.onNodeWithTag("settings_overview_hero").assertIsDisplayed()
            composeRule.onNodeWithTag("settings_quick_controls_card").assertDoesNotExist()
            composeRule.onNodeWithTag("settings_section_account_appearance").assertIsDisplayed()

            // Open Theme sub-menu, verify 4 Theme tabs, select Dusk Pastel (GTA_VI), verify AppIcon tab + Color locked banner
            composeRule.onNodeWithTag("settings_list")
                .performScrollToNode(hasTestTag(SettingsCategory.THEME.testTag))
            composeRule.onNodeWithTag(SettingsCategory.THEME.testTag).performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("theme_settings_tab_bar").assertIsDisplayed()
            ThemeSettingsSubTab.entries.forEach { subTab ->
                composeRule.onNodeWithTag(subTab.testTag).assertIsDisplayed()
            }

            composeRule.onNodeWithTag("settings_list")
                .performScrollToNode(hasTestTag("theme_card_${UiTheme.GTA_VI.wireValue}"))
            composeRule.onNodeWithTag("theme_card_${UiTheme.GTA_VI.wireValue}").performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()
            assertEquals(UiTheme.GTA_VI, viewModel.uiState.value.appPrefs.uiTheme)

            // Switch to Ikon Aplikasi tab and test all 14 icons
            composeRule.onNodeWithTag(ThemeSettingsSubTab.APP_ICON.testTag).performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("settings_list")
                .performScrollToNode(hasTestTag("app_icon_picker_card"))
            composeRule.onNodeWithTag("app_icon_picker_card").assertIsDisplayed()

            AppIconStyle.entries.forEach { style ->
                composeRule.onNodeWithTag("app_icon_card_${style.wireValue}")
                    .performScrollTo()
                    .assertIsDisplayed()
            }

            composeRule.onNodeWithTag("app_icon_card_${AppIconStyle.ROYAL_GOLD.wireValue}")
                .performScrollTo()
                .performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()
            assertEquals(AppIconStyle.ROYAL_GOLD, viewModel.uiState.value.appPrefs.appIconStyle)
            assertEquals(AppIconStyle.ROYAL_GOLD, LauncherIconManager.resolveEnabledStyle(ctx))

            // Switch to Warna tab and verify Dusk Pastel locked banner
            composeRule.onNodeWithTag(ThemeSettingsSubTab.COLOR.testTag).performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("settings_list")
                .performScrollToNode(hasTestTag("accent_locked_banner"))
            composeRule.onNodeWithText("Palet Dusk Pastel Terkunci")
                .performScrollTo()
                .assertIsDisplayed()

            // Return to Hub and open System sub-menu to verify language & clock format controls
            composeRule.onNodeWithTag("settings_subpage_back_button").performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("settings_list")
                .performScrollToNode(hasTestTag(SettingsCategory.SYSTEM.testTag))
            composeRule.onNodeWithTag(SettingsCategory.SYSTEM.testTag).performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("settings_lang_en").performScrollTo().performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()
            assertEquals(AppLanguage.EN, viewModel.uiState.value.appPrefs.lang)

            composeRule.onNodeWithTag("settings_clock_h12").performScrollTo().performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()
            assertEquals(ClockFormat.H12, viewModel.uiState.value.appPrefs.clockFormat)

            composeRule.onNodeWithTag("settings_subpage_back_button").performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("settings_list")
                .performScrollToNode(hasTestTag("settings_overview_hero"))
            composeRule.onNodeWithTag("settings_overview_hero").assertIsDisplayed()
        } finally {
            vmStore.clear()
        }
    }

    @Test
    fun clockStyle_persistenceBackupRoundTripAndLiveRenderingAcrossAllFourteenStyles() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        assertEquals(14, ClockStyle.entries.size)
        assertEquals(14, ClockStyle.entries.map { it.wireValue }.toSet().size)
        assertEquals(ClockStyle.MODERN, ClockStyle.entries.first())
        assertEquals(ClockStyle.MODERN, AppPreferences().clockStyle)
        assertEquals(8, ClockAnimation.entries.size)
        assertEquals(8, ClockAnimation.entries.map { it.wireValue }.toSet().size)

        // Wire value mapping and legacy compatibility
        assertEquals(ClockStyle.MODERN, ClockStyle.fromWire("modern"))
        assertEquals(ClockStyle.MODERN, ClockStyle.fromWire("unknown_wire"))
        assertEquals(ClockStyle.DIGITAL_LED, ClockStyle.fromWire("digital_led"))
        assertEquals(ClockStyle.FLIP_3D, ClockStyle.fromWire("flip"))
        assertEquals(ClockStyle.SERIF_EDITORIAL, ClockStyle.fromWire("minimal"))
        assertEquals(ClockStyle.CYBER_NEON, ClockStyle.fromWire("neon"))
        assertEquals(ClockStyle.SPORTY_STACKED, ClockStyle.fromWire("sporty"))
        assertEquals(ClockStyle.DOT_MATRIX, ClockStyle.fromWire("dot_matrix"))
        assertEquals(ClockStyle.OUTLINE_STENCIL, ClockStyle.fromWire("outline_stencil"))
        assertEquals(ClockStyle.CHRONO_DUAL, ClockStyle.fromWire("chrono_dual"))
        assertEquals(ClockStyle.RETRO_NIXIE, ClockStyle.fromWire("retro_nixie"))
        assertEquals(ClockStyle.CLASSIC_MINIMAL, ClockStyle.fromWire("classic_minimal"))
        assertEquals(ClockStyle.SPRINT_LAP, ClockStyle.fromWire("sprint_lap"))
        assertEquals(ClockStyle.RADIAL_ORBIT, ClockStyle.fromWire("radial_orbit"))
        assertEquals(ClockStyle.TERMINAL_MONO, ClockStyle.fromWire("terminal_mono"))

        val prefsStore = PreferencesStore(ctx)
        ClockStyle.entries.forEach { style ->
            prefsStore.setClockStyle(style)
            assertEquals(style, prefsStore.state.value.clockStyle)
            val reloaded = PreferencesStore(ctx)
            assertEquals(style, reloaded.state.value.clockStyle)
        }
        ClockAnimation.entries.forEach { anim ->
            prefsStore.setClockAnimation(anim)
            assertEquals(anim, prefsStore.state.value.clockAnimation)
            val reloaded = PreferencesStore(ctx)
            assertEquals(anim, reloaded.state.value.clockAnimation)
        }

        val payload = VeloliftBackupPayload(
            exportedAtMs = 1_700_000_000_000L,
            profile = UserProfile(userId = "u_clock_test", email = "raka@velolift.app", displayName = "Raka"),
            preferences = AppPreferences(
                clockStyle = ClockStyle.RADIAL_ORBIT,
                clockAnimation = ClockAnimation.ZOOM_BURST
            ),
            schedules = emptyMap(),
            workoutHistory = emptyList()
        )
        val encoded = VeloliftBackupCodec.encodeBackup(payload)
        assertTrue(encoded.contains("\"clockStyle\"") && encoded.contains("\"radial_orbit\""))
        assertTrue(encoded.contains("\"clockAnimation\"") && encoded.contains("\"zoom_burst\""))
        val decoded = VeloliftBackupCodec.decodeBackup(encoded, targetUid = "u_clock_test")
        assertEquals(ClockStyle.RADIAL_ORBIT, decoded.preferences?.clockStyle)
        assertEquals(ClockAnimation.ZOOM_BURST, decoded.preferences?.clockAnimation)

        val clockFlow = kotlinx.coroutines.flow.MutableStateFlow(1_733_644_800L)
        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    performance = PerformancePreferences(noAnimations = false, staticMascot = true)
                ),
                timePhase = DayTimePhase.MORNING
            ) {
                CompositionLocalProvider(LocalTabActive provides true) {
                    Column {
                        ClockStyle.entries.forEachIndexed { idx, style ->
                            LiveFluidClockSlot(
                                clockSecondsFlow = clockFlow,
                                clockFormat = ClockFormat.H24,
                                lang = AppLanguage.ID,
                                heroShowcase = idx % 2 == 0,
                                heroScale = if (idx == 0) 1.14f else 1f,
                                clockStyleOverride = style,
                                clockAnimationOverride = ClockAnimation.entries[idx % ClockAnimation.entries.size]
                            )
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.runOnUiThread { clockFlow.value = 1_733_644_801L }
        composeRule.waitForIdle()
    }

    @Test
    fun settingsTheme_clockStylePickerCardSwitchesAllFourteenStylesEndToEnd() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        if (FirebaseApp.getApps(ctx).isEmpty()) {
            FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]

            composeRule.setContent {
                val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
                IronPulseTheme(
                    prefs = uiState.appPrefs.copy(
                        performance = uiState.appPrefs.performance.copy(noAnimations = true)
                    ),
                    timePhase = uiState.timePhase
                ) {
                    CompositionLocalProvider(LocalTabActive provides true) {
                        SettingsScreen(
                            state = uiState,
                            viewModel = viewModel,
                            contentPadding = PaddingValues(0.dp),
                            onBack = {},
                            onRequestNotificationPermission = {},
                            onOpenExactAlarmSettings = {},
                            onPickCustomRingtone = {}
                        )
                    }
                }
            }

            composeRule.runOnUiThread {
                viewModel.chooseLocalStorageMode()
                viewModel.setLang(AppLanguage.ID)
            }
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("settings_list")
                .performScrollToNode(hasTestTag(SettingsCategory.THEME.testTag))
            composeRule.onNodeWithTag(SettingsCategory.THEME.testTag).performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag(ThemeSettingsSubTab.CLOCK.testTag).performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("settings_list")
                .performScrollToNode(hasTestTag("clock_style_picker_card"))
            composeRule.onNodeWithTag("clock_style_picker_card").assertIsDisplayed()
            composeRule.onNodeWithTag("clock_style_live_preview").assertIsDisplayed()

            ClockStyle.entries.forEach { style ->
                composeRule.onNodeWithTag("clock_style_card_${style.wireValue}")
                    .performScrollTo()
                    .assertIsDisplayed()
                    .performClick()
                org.robolectric.shadows.ShadowLooper.idleMainLooper()
                composeRule.waitForIdle()
                assertEquals(style, viewModel.uiState.value.appPrefs.clockStyle)
            }

            composeRule.onNodeWithTag("clock_animation_selector_row").performScrollTo()
            ClockAnimation.entries.forEach { anim ->
                composeRule.onNodeWithTag("clock_anim_chip_${anim.wireValue}")
                    .performScrollTo()
                    .assertIsDisplayed()
                    .performClick()
                org.robolectric.shadows.ShadowLooper.idleMainLooper()
                composeRule.waitForIdle()
                assertEquals(anim, viewModel.uiState.value.appPrefs.clockAnimation)
            }
        } finally {
            vmStore.clear()
        }
    }

    @Test
    fun exclusiveChristmasAndStudioSlateThemes_persistenceBackdropAndToggleRenderCleanly() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()

        // 1. Metadata, wire mapping, default theme, and exclusive icon syncing
        assertEquals(7, UiTheme.entries.size)
        assertTrue(!UiTheme.STUDIO_SLATE.isExclusive)
        assertTrue(UiTheme.CHRISTMAS_PINE.isExclusive)
        assertEquals(UiTheme.STUDIO_SLATE, AppPreferences().uiTheme)
        assertTrue(AppPreferences().studioSlateDarkMode)
        assertEquals(UiTheme.CHRISTMAS_PINE, UiTheme.fromWire("christmas-pine"))
        assertEquals(UiTheme.STUDIO_SLATE, UiTheme.fromWire("matchday-pitch"))
        assertEquals(AppIconStyle.EMERALD_CARBON, AppIconStyle.forTheme(UiTheme.CHRISTMAS_PINE))
        assertEquals(AppIconStyle.TITANIUM_SILVER, AppIconStyle.forTheme(UiTheme.STUDIO_SLATE))

        // 2. PreferencesStore & backup codec round-trip for Studio Slate dark/light + Christmas
        val prefsStore = PreferencesStore(ctx)
        prefsStore.selectStudioSlateTheme(darkMode = false)
        assertEquals(UiTheme.STUDIO_SLATE, prefsStore.state.value.uiTheme)
        assertFalse(prefsStore.state.value.studioSlateDarkMode)
        assertFalse(PreferencesStore(ctx).state.value.studioSlateDarkMode)

        prefsStore.selectStudioSlateTheme(darkMode = true)
        assertTrue(PreferencesStore(ctx).state.value.studioSlateDarkMode)

        listOf(UiTheme.CHRISTMAS_PINE, UiTheme.STUDIO_SLATE).forEach { theme ->
            prefsStore.setUiTheme(theme)
            assertEquals(theme, prefsStore.state.value.uiTheme)
            val reloaded = PreferencesStore(ctx)
            assertEquals(theme, reloaded.state.value.uiTheme)

            val payload = VeloliftBackupPayload(
                exportedAtMs = 1_700_000_000_000L,
                profile = UserProfile(userId = "u_theme_test", email = "raka@velolift.app", displayName = "Raka"),
                preferences = AppPreferences(uiTheme = theme, studioSlateDarkMode = false),
                schedules = emptyMap(),
                workoutHistory = emptyList()
            )
            val encoded = VeloliftBackupCodec.encodeBackup(payload)
            assertTrue(encoded.contains("\"${theme.wireValue}\""))
            val decoded = VeloliftBackupCodec.decodeBackup(encoded, targetUid = "u_theme_test")
            assertEquals(theme, decoded.preferences?.uiTheme)
            assertEquals(false, decoded.preferences?.studioSlateDarkMode)
        }

        // 3. Render backdrops + confirm Studio Slate light/dark is decoupled from DayTimePhase
        var slateDarkUnderMorning = false
        var slateLightUnderNight = false
        composeRule.setContent {
            Column(modifier = Modifier.fillMaxWidth()) {
                listOf(UiTheme.CHRISTMAS_PINE, UiTheme.STUDIO_SLATE).forEach { theme ->
                    IronPulseTheme(
                        prefs = AppPreferences(
                            uiTheme = theme,
                            studioSlateDarkMode = true,
                            performance = PerformancePreferences(noAnimations = false, staticMascot = false)
                        ),
                        timePhase = DayTimePhase.MORNING
                    ) {
                        if (theme == UiTheme.STUDIO_SLATE) {
                            slateDarkUnderMorning = !LocalIronPulseTokens.current.isLightTheme
                        }
                        CompositionLocalProvider(LocalTabActive provides true) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                            ) {
                                AmbientPhaseBackdrop()
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ThemeBrandEmblem(theme = theme, size = 32.dp)
                                    MascotOrbFace(mascot = MascotUiState(), size = 64.dp, animActive = false)
                                }
                            }
                        }
                    }
                }
                IronPulseTheme(
                    prefs = AppPreferences(
                        uiTheme = UiTheme.STUDIO_SLATE,
                        studioSlateDarkMode = false,
                        performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                    ),
                    timePhase = DayTimePhase.NIGHT
                ) {
                    slateLightUnderNight = LocalIronPulseTokens.current.isLightTheme
                }
            }
        }
        composeRule.waitForIdle()
        assertTrue(slateDarkUnderMorning)
        assertTrue(slateLightUnderNight)
        composeRule.onNodeWithTag("os_backdrop_${UiTheme.CHRISTMAS_PINE.wireValue}").assertIsDisplayed()
        composeRule.onNodeWithTag("os_backdrop_${UiTheme.STUDIO_SLATE.wireValue}").assertIsDisplayed()
    }

    @Test
    fun exclusiveChristmasAndStudioSlateThemes_settingsThemePickerAndSplitToggleEndToEnd() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        if (FirebaseApp.getApps(ctx).isEmpty()) {
            FirebaseApp.initializeApp(ctx)
        }

        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]

            composeRule.setContent {
                val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
                IronPulseTheme(
                    prefs = uiState.appPrefs.copy(
                        performance = uiState.appPrefs.performance.copy(noAnimations = true)
                    ),
                    timePhase = uiState.timePhase
                ) {
                    CompositionLocalProvider(LocalTabActive provides true) {
                        SettingsScreen(
                            state = uiState,
                            viewModel = viewModel,
                            contentPadding = PaddingValues(0.dp),
                            onBack = {},
                            onRequestNotificationPermission = {},
                            onOpenExactAlarmSettings = {},
                            onPickCustomRingtone = {}
                        )
                    }
                }
            }

            composeRule.runOnUiThread {
                viewModel.chooseLocalStorageMode()
                viewModel.setLang(AppLanguage.ID)
                viewModel.setUiTheme(UiTheme.AMOLED_STEALTH)
            }
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("settings_list")
                .performScrollToNode(hasTestTag(SettingsCategory.THEME.testTag))
            composeRule.onNodeWithTag(SettingsCategory.THEME.testTag).performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()

            // Select Winter Pine (Christmas)
            composeRule.onNodeWithTag("settings_list")
                .performScrollToNode(hasTestTag("theme_card_${UiTheme.CHRISTMAS_PINE.wireValue}"))
            composeRule.onNodeWithTag("theme_card_${UiTheme.CHRISTMAS_PINE.wireValue}")
                .performScrollTo()
                .performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()
            assertEquals(UiTheme.CHRISTMAS_PINE, viewModel.uiState.value.appPrefs.uiTheme)

            composeRule.onNodeWithTag(ThemeSettingsSubTab.COLOR.testTag).performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("settings_list")
                .performScrollToNode(hasTestTag("accent_locked_banner"))
            composeRule.onNodeWithText("Palet Winter Pine Terkunci")
                .performScrollTo()
                .assertIsDisplayed()

            // Select Studio Slate via its 50/50 split Light & Dark toggles
            composeRule.onNodeWithTag(ThemeSettingsSubTab.THEME.testTag).performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("settings_list")
                .performScrollToNode(hasTestTag("theme_card_studio_slate_light"))
            composeRule.onNodeWithTag("theme_card_studio_slate_light")
                .performScrollTo()
                .performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()
            assertEquals(UiTheme.STUDIO_SLATE, viewModel.uiState.value.appPrefs.uiTheme)
            assertFalse(viewModel.uiState.value.appPrefs.studioSlateDarkMode)

            composeRule.onNodeWithTag("theme_card_studio_slate_dark")
                .performScrollTo()
                .performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()
            assertEquals(UiTheme.STUDIO_SLATE, viewModel.uiState.value.appPrefs.uiTheme)
            assertTrue(viewModel.uiState.value.appPrefs.studioSlateDarkMode)

            composeRule.onNodeWithTag(ThemeSettingsSubTab.COLOR.testTag).performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("accent_locked_banner").assertDoesNotExist()
            composeRule.onNodeWithTag("accent_pick_color_button").performScrollTo().assertIsDisplayed()
        } finally {
            vmStore.clear()
        }
    }

    @Test
    fun studioSlateLight_surfaceContrastCobaltAccentAndPhaseAtmosphere_verified() {
        var activePhase by mutableStateOf(DayTimePhase.MORNING)
        var capturedTokens: IronPulseThemeTokens? = null

        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.STUDIO_SLATE,
                    studioSlateDarkMode = false,
                    accentColorHex = MaterialYouColorEngine.STUDIO_SLATE_LIGHT_ACCENT,
                    performance = PerformancePreferences(noAnimations = false, staticMascot = false)
                ),
                timePhase = activePhase
            ) {
                capturedTokens = LocalIronPulseTokens.current
                CompositionLocalProvider(LocalTabActive provides true) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(256.dp)
                    ) {
                        HeroAnimatedAtmosphereLayer(
                            modifier = Modifier.matchParentSize(),
                            noAnim = false,
                            fadeBottomEdge = true
                        )
                    }
                }
            }
        }

        composeRule.waitForIdle()
        val tokens = capturedTokens!!
        assertTrue(tokens.isLightTheme)
        assertEquals(Color(0xFFEEF1F5), tokens.canvasBg)
        assertEquals(Color(0xFFFFFFFF), tokens.canvasSecondaryBg)
        assertEquals(Color(0xFFFFFFFF), tokens.palette.surfaceContainer)
        assertEquals(Color(0xFFE6EBF1), tokens.wellBg)
        assertEquals(Color(0xFFCBD5E1), tokens.surfaceBorderColor)
        assertEquals(Color(0xFF0B1220), tokens.palette.onSurface)
        assertEquals(Color(0xFF1D4ED8), tokens.palette.primary)
        assertEquals(0.72f, tokens.heroScrimAlpha, 0.001f)
        assertTrue(tokens.canvasBg != tokens.canvasSecondaryBg)
        assertTrue(tokens.canvasSecondaryBg != tokens.wellBg)

        composeRule.onNodeWithTag("hero_atmosphere_layer").assertIsDisplayed()
        composeRule.onNodeWithTag("hero_atmosphere_morning", useUnmergedTree = true).assertIsDisplayed()

        composeRule.runOnUiThread { activePhase = DayTimePhase.AFTERNOON }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hero_atmosphere_afternoon_sunrays", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("hero_atmosphere_morning", useUnmergedTree = true).assertDoesNotExist()

        composeRule.runOnUiThread { activePhase = DayTimePhase.NIGHT }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hero_atmosphere_night_pulse", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("hero_atmosphere_afternoon_sunrays", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun galaxyTheme_cosmicPaletteAndDynamicBackdropRenderCleanly() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()

        // 1. Metadata, wire mapping, exclusive lock, and Cosmic Nebula icon pairing
        assertTrue(UiTheme.GALAXY.isExclusive)
        assertEquals("galaxy", UiTheme.GALAXY.wireValue)
        assertEquals(UiTheme.GALAXY, UiTheme.fromWire("galaxy"))
        assertEquals(AppIconStyle.COSMIC_NEBULA, AppIconStyle.forTheme(UiTheme.GALAXY))
        assertEquals("cosmic-nebula", AppIconStyle.COSMIC_NEBULA.wireValue)
        assertEquals(AppIconStyle.COSMIC_NEBULA, AppIconStyle.fromWire("cosmic-nebula"))

        // 2. Preferences & backup round-trip
        val prefsStore = PreferencesStore(ctx)
        prefsStore.setUiTheme(UiTheme.GALAXY)
        prefsStore.setAppIconStyle(AppIconStyle.COSMIC_NEBULA)
        assertEquals(UiTheme.GALAXY, prefsStore.state.value.uiTheme)
        assertEquals(AppIconStyle.COSMIC_NEBULA, prefsStore.state.value.appIconStyle)
        val reloaded = PreferencesStore(ctx)
        assertEquals(UiTheme.GALAXY, reloaded.state.value.uiTheme)
        assertEquals(AppIconStyle.COSMIC_NEBULA, reloaded.state.value.appIconStyle)

        val payload = VeloliftBackupPayload(
            exportedAtMs = 1_700_000_000_000L,
            profile = UserProfile(userId = "u_galaxy_test", email = "raka@velolift.app", displayName = "Raka"),
            preferences = AppPreferences(
                uiTheme = UiTheme.GALAXY,
                appIconStyle = AppIconStyle.COSMIC_NEBULA
            ),
            schedules = emptyMap(),
            workoutHistory = emptyList()
        )
        val encoded = VeloliftBackupCodec.encodeBackup(payload)
        assertTrue(encoded.contains("\"galaxy\"") && encoded.contains("\"cosmic-nebula\""))
        val decoded = VeloliftBackupCodec.decodeBackup(encoded, targetUid = "u_galaxy_test")
        assertEquals(UiTheme.GALAXY, decoded.preferences?.uiTheme)
        assertEquals(AppIconStyle.COSMIC_NEBULA, decoded.preferences?.appIconStyle)

        // 3. Dynamic backdrop, palette tokens, emblem, and mascot in both animated and reduced-motion states
        var animatedTokens: IronPulseThemeTokens? = null
        var rootContentColor: Color = Color.Black
        var staticMode by mutableStateOf(false)
        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.GALAXY,
                    appIconStyle = AppIconStyle.COSMIC_NEBULA,
                    performance = PerformancePreferences(
                        noAnimations = staticMode,
                        noAmbientGlow = staticMode,
                        staticMascot = staticMode
                    )
                ),
                timePhase = DayTimePhase.MORNING
            ) {
                animatedTokens = LocalIronPulseTokens.current
                rootContentColor = LocalContentColor.current
                CompositionLocalProvider(LocalTabActive provides true, LocalTabSettled provides true) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    ) {
                        AmbientPhaseBackdrop()
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeBrandEmblem(theme = UiTheme.GALAXY, size = 36.dp)
                            UnifiedAppLogoCanvas(style = AppIconStyle.COSMIC_NEBULA, size = 40.dp)
                            MascotOrbFace(mascot = MascotUiState(), size = 64.dp, animActive = !staticMode)
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()
        val galaxyTokens = animatedTokens!!
        assertFalse(galaxyTokens.isLightTheme)
        assertTrue(rootContentColor.luminance() > 0.7f)
        assertTrue(galaxyTokens.onAccentColor.luminance() > 0.7f)
        assertEquals(Color(0xFF020308), galaxyTokens.canvasBg)
        assertEquals(Color(0xFF07173D), galaxyTokens.canvasSecondaryBg)
        assertEquals(Color(0xFF0284C7), galaxyTokens.palette.primary)
        assertEquals(Color(0xFF22D3EE), galaxyTokens.palette.secondary)
        assertEquals(Color(0xFF60A5FA), galaxyTokens.palette.tertiary)
        composeRule.onNodeWithTag("os_backdrop_${UiTheme.GALAXY.wireValue}").assertIsDisplayed()
        composeRule.onNodeWithTag("unified_app_logo_${AppIconStyle.COSMIC_NEBULA.wireValue}").assertIsDisplayed()

        // Verify frozen/reduced-motion render path also succeeds cleanly
        composeRule.runOnUiThread { staticMode = true }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("os_backdrop_${UiTheme.GALAXY.wireValue}").assertIsDisplayed()
    }

    @Test
    fun galaxyTheme_settingsPickerIconSyncAndLockedBannerEndToEnd() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        if (FirebaseApp.getApps(ctx).isEmpty()) {
            FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]

            composeRule.setContent {
                val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
                IronPulseTheme(
                    prefs = uiState.appPrefs.copy(
                        performance = uiState.appPrefs.performance.copy(noAnimations = true)
                    ),
                    timePhase = uiState.timePhase
                ) {
                    CompositionLocalProvider(LocalTabActive provides true) {
                        SettingsScreen(
                            state = uiState,
                            viewModel = viewModel,
                            contentPadding = PaddingValues(0.dp),
                            onBack = {},
                            onRequestNotificationPermission = {},
                            onOpenExactAlarmSettings = {},
                            onPickCustomRingtone = {}
                        )
                    }
                }
            }

            composeRule.runOnUiThread {
                viewModel.chooseLocalStorageMode()
                viewModel.setLang(AppLanguage.ID)
                viewModel.setUiTheme(UiTheme.AMOLED_STEALTH)
                viewModel.setAppIconStyle(AppIconStyle.STEALTH_OBSIDIAN)
            }
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("settings_list")
                .performScrollToNode(hasTestTag(SettingsCategory.THEME.testTag))
            composeRule.onNodeWithTag(SettingsCategory.THEME.testTag).performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("settings_list")
                .performScrollToNode(hasTestTag("theme_card_${UiTheme.GALAXY.wireValue}"))
            composeRule.onNodeWithTag("theme_card_${UiTheme.GALAXY.wireValue}")
                .performScrollTo()
                .performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()

            assertEquals(UiTheme.GALAXY, viewModel.uiState.value.appPrefs.uiTheme)

            composeRule.onNodeWithTag(ThemeSettingsSubTab.APP_ICON.testTag).performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("app_icon_card_${AppIconStyle.COSMIC_NEBULA.wireValue}")
                .performScrollTo()
                .performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()

            assertEquals(AppIconStyle.COSMIC_NEBULA, viewModel.uiState.value.appPrefs.appIconStyle)
            assertEquals(AppIconStyle.COSMIC_NEBULA, LauncherIconManager.resolveEnabledStyle(ctx))

            composeRule.onNodeWithTag(ThemeSettingsSubTab.COLOR.testTag).performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("settings_list")
                .performScrollToNode(hasTestTag("accent_locked_banner"))
            composeRule.onNodeWithText("Palet Galaxy Terkunci")
                .performScrollTo()
                .assertIsDisplayed()
        } finally {
            vmStore.clear()
        }
    }

    @Test
    fun allThemes_morningAfternoonNightPhaseEmblemsRenderDistinctlyAcrossAllTwentyOneVariants() {
        composeRule.setContent {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                UiTheme.entries.forEach { theme ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DayTimePhase.entries.forEach { phase ->
                            IronPulseTheme(
                                prefs = AppPreferences(
                                    uiTheme = theme,
                                    studioSlateDarkMode = false,
                                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                                ),
                                timePhase = phase
                            ) {
                                ThemedPhaseLogoEmblem(
                                    timePhase = phase,
                                    theme = theme,
                                    size = 44.dp
                                )
                            }
                        }
                    }
                }
            }
        }

        composeRule.waitForIdle()
        UiTheme.entries.forEach { theme ->
            DayTimePhase.entries.forEach { phase ->
                composeRule.onNodeWithTag("phase_emblem_${theme.wireValue}_${phase.name.lowercase()}")
                    .performScrollTo()
                    .assertIsDisplayed()
            }
        }
    }

    @Test
    fun studioSlateDark_morningAfternoonNightPhaseEmblemsRenderCleanly() {
        composeRule.setContent {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DayTimePhase.entries.forEach { phase ->
                    IronPulseTheme(
                        prefs = AppPreferences(
                            uiTheme = UiTheme.STUDIO_SLATE,
                            studioSlateDarkMode = true,
                            performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                        ),
                        timePhase = phase
                    ) {
                        Box(modifier = Modifier.testTag("studio_dark_wrap_${phase.name.lowercase()}")) {
                            ThemedPhaseLogoEmblem(
                                timePhase = phase,
                                theme = UiTheme.STUDIO_SLATE,
                                size = 44.dp
                            )
                        }
                    }
                }
            }
        }

        composeRule.waitForIdle()
        DayTimePhase.entries.forEach { phase ->
            composeRule.onNodeWithTag("studio_dark_wrap_${phase.name.lowercase()}").assertIsDisplayed()
            composeRule.onNodeWithTag("phase_emblem_studio-slate_${phase.name.lowercase()}").assertIsDisplayed()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun galaxyTheme_spaceStartWorkoutCtaAndEmptyStateCtaRenderAndTriggerClick() {
        val defaultSchedules = GymPresets.createDefaultSchedules("u_galaxy_active").toMutableMap()
        val activeDay = DayKey.MON
        val activeSched = (defaultSchedules[activeDay] ?: return).copy(
            isGymDay = true,
            focusTitle = "Cosmic Pull",
            exercises = listOf(
                ExerciseItem(
                    id = "ex_pull",
                    name = "Weighted Pull Up",
                    muscleGroup = MuscleGroup.PUNGGUNG,
                    equipment = "Pull-Up Bar",
                    targetSets = 3,
                    targetReps = "8",
                    targetWeightKg = 15.0,
                    restSeconds = 90,
                    notes = ""
                )
            )
        )
        defaultSchedules[activeDay] = activeSched
        val pendingEntries = activeSched.exercises.map { ex ->
            WorkoutLogEntry(
                exerciseId = ex.id,
                name = ex.name,
                muscleGroup = ex.muscleGroup,
                sets = listOf(WorkoutSetLog(setNumber = 1, weightKg = 15.0, reps = 8, completed = false))
            )
        }
        val uiState = IronPulseUiState(
            authReady = true,
            userUid = "u_galaxy_active",
            dataLoading = false,
            historyLoading = false,
            schedules = defaultSchedules,
            todayDayKey = activeDay,
            effectiveTodayEntries = pendingEntries
        )
        val clockFlow = MutableStateFlow(1_730_000_000L)
        val restFlow = MutableStateFlow(RestTimerDisplayState())
        val eyeFlow = MutableStateFlow(MascotEyeState())
        val listState = LazyListState()
        var openWorkoutCalls = 0
        var emptyActionCalls = 0

        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.GALAXY,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = false, staticMascot = true)
                ),
                timePhase = DayTimePhase.NIGHT
            ) {
                CompositionLocalProvider(LocalTabActive provides true, LocalTabSettled provides true) {
                    Column {
                        Box(modifier = Modifier.weight(1f)) {
                            AmbientPhaseBackdrop()
                            TodayScreen(
                                state = uiState,
                                listState = listState,
                                contentPadding = PaddingValues(0.dp),
                                clockSecondsFlow = clockFlow,
                                restTimerFlow = restFlow,
                                mascotEyeFlow = eyeFlow,
                                onTapMascot = {},
                                onReplayMascotVoice = {},
                                onStartRestPreset = { _, _ -> },
                                onToggleRestPauseOrStart = {},
                                onAdjustRest = {},
                                onResetRest = {},
                                onOpenWorkout = { openWorkoutCalls += 1 },
                                onOpenSchedule = {},
                                onOpenExercisesForDay = {}
                            )
                        }
                        PolishedEmptyStateCard(
                            icon = IronPulseIcon.HISTORY,
                            title = "Belum Ada Riwayat",
                            description = "Catat sesi pertama Anda di mode Galaxy.",
                            actionLabel = "Mulai Latihan",
                            actionIcon = IronPulseIcon.EXERCISES,
                            onAction = { emptyActionCalls += 1 },
                            actionTestTag = "empty_state_galaxy_cta"
                        )
                    }
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("os_backdrop_galaxy").assertIsDisplayed()
        composeRule.onNodeWithTag("start_workout_cta").assertIsDisplayed()
        composeRule.onNodeWithTag("start_workout_cta_galaxy_space", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("start_workout_cta").performClick()
        assertEquals(1, openWorkoutCalls)

        composeRule.onNodeWithTag("empty_state_galaxy_cta").assertIsDisplayed()
        composeRule.onNodeWithTag("empty_state_galaxy_cta").performClick()
        assertEquals(1, emptyActionCalls)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun galaxyTheme_spaceStartWorkoutCtaRendersCalmCompletedState() {
        val defaultSchedules = GymPresets.createDefaultSchedules("u_galaxy_done").toMutableMap()
        val activeDay = DayKey.MON
        val activeSched = (defaultSchedules[activeDay] ?: return).copy(
            isGymDay = true,
            focusTitle = "Cosmic Push",
            exercises = listOf(
                ExerciseItem(
                    id = "ex_bench_galaxy",
                    name = "Incline Dumbbell Press",
                    muscleGroup = MuscleGroup.DADA,
                    equipment = "Dumbbell",
                    targetSets = 1,
                    targetReps = "10",
                    targetWeightKg = 30.0,
                    restSeconds = 90,
                    notes = ""
                )
            )
        )
        defaultSchedules[activeDay] = activeSched
        val completedEntries = activeSched.exercises.map { ex ->
            WorkoutLogEntry(
                exerciseId = ex.id,
                name = ex.name,
                muscleGroup = ex.muscleGroup,
                sets = listOf(WorkoutSetLog(setNumber = 1, weightKg = 30.0, reps = 10, completed = true))
            )
        }
        val uiState = IronPulseUiState(
            authReady = true,
            userUid = "u_galaxy_done",
            dataLoading = false,
            historyLoading = false,
            schedules = defaultSchedules,
            todayDayKey = activeDay,
            effectiveTodayEntries = completedEntries
        )
        val clockFlow = MutableStateFlow(1_730_000_000L)
        val restFlow = MutableStateFlow(RestTimerDisplayState())
        val eyeFlow = MutableStateFlow(MascotEyeState())
        val listState = LazyListState()

        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.GALAXY,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                ),
                timePhase = DayTimePhase.MORNING
            ) {
                CompositionLocalProvider(LocalTabActive provides true, LocalTabSettled provides true) {
                    TodayScreen(
                        state = uiState,
                        listState = listState,
                        contentPadding = PaddingValues(0.dp),
                        clockSecondsFlow = clockFlow,
                        restTimerFlow = restFlow,
                        mascotEyeFlow = eyeFlow,
                        onTapMascot = {},
                        onReplayMascotVoice = {},
                        onStartRestPreset = { _, _ -> },
                        onToggleRestPauseOrStart = {},
                        onAdjustRest = {},
                        onResetRest = {},
                        onOpenWorkout = {},
                        onOpenSchedule = {},
                        onOpenExercisesForDay = {}
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("start_workout_cta").assertIsDisplayed()
        composeRule.onNodeWithTag("start_workout_cta_galaxy_space", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNode(
            hasText("Semua set hari ini selesai") and hasAnyAncestor(hasTestTag("start_workout_cta")),
            useUnmergedTree = true
        ).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun galaxyTheme_textContentColorAndAccentButtonsHaveLightHighContrastInk() {
        var resolvedContentColor: Color = Color.Black
        var resolvedAccentColor: Color = Color.Black
        var resolvedOnAccentColor: Color = Color.Black
        var resolvedTonalContentColor: Color = Color.Black
        var currentPhase by mutableStateOf(DayTimePhase.MORNING)

        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.GALAXY,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                ),
                timePhase = currentPhase
            ) {
                val tokens = LocalIronPulseTokens.current
                resolvedContentColor = LocalContentColor.current
                resolvedAccentColor = tokens.accentColor
                resolvedOnAccentColor = tokens.onAccentColor
                CompositionLocalProvider(LocalTabActive provides true, LocalTabSettled provides true) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        AmbientPhaseBackdrop()
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                            ) {
                                HeroAnimatedAtmosphereLayer(
                                    modifier = Modifier.matchParentSize(),
                                    noAnim = true,
                                    fadeBottomEdge = true
                                )
                            }
                            IronPulseTopBar(
                                activeTab = AppTab.TODAY,
                                onLogoClick = {},
                                onOpenSettings = {},
                                onTestAlarm = {}
                            )
                            Text(
                                text = "Teks Tanpa Warna Eksplisit",
                                modifier = Modifier.testTag("galaxy_default_content_text")
                            )
                            IronPulseTonalSurface(
                                onClick = {},
                                shape = tokens.buttonShape,
                                baseColor = tokens.accentColor,
                                isAccent = true,
                                modifier = Modifier.testTag("galaxy_tonal_accent_pill")
                            ) {
                                resolvedTonalContentColor = LocalContentColor.current
                                Text(text = "Pil Aksen")
                            }
                            IronPulseButton(
                                onClick = {},
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = tokens.accentColor,
                                    contentColor = tokens.onAccentColor
                                ),
                                modifier = Modifier.testTag("galaxy_primary_button")
                            ) {
                                Text(text = "Tombol Utama")
                            }
                        }
                    }
                }
            }
        }

        composeRule.waitForIdle()
        assertTrue(resolvedContentColor.luminance() > 0.7f)
        assertTrue(resolvedOnAccentColor.luminance() > 0.7f)
        assertTrue(resolvedTonalContentColor.luminance() > 0.7f)
        assertTrue(resolvedAccentColor.luminance() > 0.15f)
        composeRule.onNodeWithTag("os_backdrop_galaxy").assertIsDisplayed()
        composeRule.onNodeWithTag("hero_atmosphere_morning", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("topbar_test_alarm_button").assertIsDisplayed()
        composeRule.onNodeWithTag("galaxy_default_content_text").assertIsDisplayed()
        composeRule.onNodeWithTag("galaxy_tonal_accent_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("galaxy_primary_button").assertIsDisplayed()

        composeRule.runOnUiThread { currentPhase = DayTimePhase.AFTERNOON }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hero_atmosphere_afternoon_sunrays", useUnmergedTree = true).assertIsDisplayed()

        composeRule.runOnUiThread { currentPhase = DayTimePhase.NIGHT }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hero_atmosphere_night_pulse", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun appIconStyle_appliesOnlyToLauncherIconWhileInAppLogosFollowTheme() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        if (FirebaseApp.getApps(ctx).isEmpty()) {
            FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]

            composeRule.setContent {
                val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
                IronPulseTheme(
                    prefs = uiState.appPrefs.copy(
                        performance = uiState.appPrefs.performance.copy(noAnimations = true)
                    ),
                    timePhase = uiState.timePhase
                ) {
                    CompositionLocalProvider(LocalTabActive provides true) {
                        Column {
                            IronPulseTopBar(
                                activeTab = AppTab.TODAY,
                                onLogoClick = {},
                                onOpenSettings = {},
                                onTestAlarm = {}
                            )
                            SettingsScreen(
                                state = uiState,
                                viewModel = viewModel,
                                contentPadding = PaddingValues(0.dp),
                                onBack = {},
                                onRequestNotificationPermission = {},
                                onOpenExactAlarmSettings = {},
                                onPickCustomRingtone = {}
                            )
                        }
                    }
                }
            }

            composeRule.runOnUiThread {
                viewModel.chooseLocalStorageMode()
                viewModel.setLang(AppLanguage.ID)
                viewModel.setUiTheme(UiTheme.GTA_VI)
                viewModel.setAppIconStyle(AppIconStyle.ROYAL_GOLD)
            }
            composeRule.waitForIdle()

            // Launcher icon updated to Royal Gold
            assertEquals(AppIconStyle.ROYAL_GOLD, LauncherIconManager.resolveEnabledStyle(ctx))
            // In-app top bar & settings hero still show the GTA_VI theme emblem, NOT unified_app_logo_royal-gold
            composeRule.onNodeWithTag("theme_brand_emblem_${UiTheme.GTA_VI.wireValue}").let {
                // Both top bar lockup and settings hero render theme_brand_emblem_gta-vi; check top bar + hero explicitly
                composeRule.onNode(
                    hasTestTag("theme_brand_emblem_${UiTheme.GTA_VI.wireValue}") and
                        hasAnyAncestor(hasTestTag("os_top_bar_${UiTheme.GTA_VI.wireValue}")),
                    useUnmergedTree = true
                ).assertIsDisplayed()
                composeRule.onNode(
                    hasTestTag("theme_brand_emblem_${UiTheme.GTA_VI.wireValue}") and
                        hasAnyAncestor(hasTestTag("settings_overview_hero")),
                    useUnmergedTree = true
                ).assertIsDisplayed()
            }
            composeRule.onNode(
                hasTestTag("unified_app_logo_${AppIconStyle.ROYAL_GOLD.wireValue}"),
                useUnmergedTree = true
            ).assertDoesNotExist()
        } finally {
            vmStore.clear()
        }
    }

    @Test
    fun workoutCtaVariant_resolvesDistinctNativeVisualsPerThemeAndTenVariants_withBackupRoundTrip() {
        val nativeVisuals = UiTheme.entries.map { WorkoutCtaTheme.AUTO.resolveVisual(it) }
        assertEquals(UiTheme.entries.size, nativeVisuals.distinct().size)
        assertEquals(1, WorkoutCtaTheme.entries.size)
        assertEquals(15, WorkoutCtaVariant.entries.size)
        assertEquals(7, ResolvedWorkoutCtaVisual.entries.size)

        // Legacy custom wire values gracefully resolve back to AUTO
        assertEquals(WorkoutCtaTheme.AUTO, WorkoutCtaTheme.fromWire("sport-kinetic"))
        assertEquals(WorkoutCtaTheme.AUTO, WorkoutCtaTheme.fromWire("luxe-gold"))

        val ctx = ApplicationProvider.getApplicationContext<Application>()
        val prefsStore = PreferencesStore(ctx)
        WorkoutCtaVariant.entries.forEach { variant ->
            prefsStore.setWorkoutCtaVariant(variant)
            assertEquals(variant, prefsStore.state.value.workoutCtaVariant)
            val reloaded = PreferencesStore(ctx).state.value
            assertEquals(variant, reloaded.workoutCtaVariant)
        }

        val encoded = VeloliftBackupCodec.encodeBackup(
            VeloliftBackupPayload(
                exportedAtMs = 1_700_000_000_000L,
                profile = UserProfile(userId = "u_cta_test", email = "cta@velolift.app", displayName = "Raka"),
                preferences = prefsStore.state.value.copy(
                    workoutCtaTheme = WorkoutCtaTheme.AUTO,
                    workoutCtaVariant = WorkoutCtaVariant.SPLIT_DOCK
                ),
                schedules = emptyMap(),
                workoutHistory = emptyList()
            )
        )
        val decoded = VeloliftBackupCodec.decodeBackup(encoded, targetUid = "u_cta_test")
        assertEquals(WorkoutCtaTheme.AUTO, decoded.preferences?.workoutCtaTheme)
        assertEquals(WorkoutCtaVariant.SPLIT_DOCK, decoded.preferences?.workoutCtaVariant)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun todayScreen_rendersDistinctNativeCtaForAllSevenThemesAndTenVariants() {
        val defaultSchedules = GymPresets.createDefaultSchedules("u_cta_matrix").toMutableMap()
        val activeDay = DayKey.MON
        val activeSched = (defaultSchedules[activeDay] ?: return).copy(
            isGymDay = true,
            focusTitle = "Upper Power",
            exercises = listOf(
                ExerciseItem(
                    id = "ex_press_matrix",
                    name = "Bench Press",
                    muscleGroup = MuscleGroup.DADA,
                    equipment = "Barbell",
                    targetSets = 2,
                    targetReps = "8",
                    targetWeightKg = 60.0,
                    restSeconds = 90,
                    notes = ""
                )
            )
        )
        defaultSchedules[activeDay] = activeSched
        val entries = activeSched.exercises.map { ex ->
            WorkoutLogEntry(
                exerciseId = ex.id,
                name = ex.name,
                muscleGroup = ex.muscleGroup,
                sets = listOf(
                    WorkoutSetLog(setNumber = 1, weightKg = 60.0, reps = 8, completed = false),
                    WorkoutSetLog(setNumber = 2, weightKg = 60.0, reps = 8, completed = false)
                )
            )
        }
        val uiState = IronPulseUiState(
            authReady = true,
            userUid = "u_cta_matrix",
            dataLoading = false,
            historyLoading = false,
            schedules = defaultSchedules,
            todayDayKey = activeDay,
            effectiveTodayEntries = entries
        )
        val clockFlow = MutableStateFlow(1_730_000_000L)
        val restFlow = MutableStateFlow(RestTimerDisplayState())
        val eyeFlow = MutableStateFlow(MascotEyeState())
        val listState = LazyListState()

        var currentTheme by mutableStateOf(UiTheme.STUDIO_SLATE)
        var currentCtaVariant by mutableStateOf(WorkoutCtaVariant.CLASSIC)

        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = currentTheme,
                    workoutCtaTheme = WorkoutCtaTheme.AUTO,
                    workoutCtaVariant = currentCtaVariant,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                ),
                timePhase = DayTimePhase.NIGHT
            ) {
                CompositionLocalProvider(LocalTabActive provides true, LocalTabSettled provides true) {
                    TodayScreen(
                        state = uiState,
                        listState = listState,
                        contentPadding = PaddingValues(0.dp),
                        clockSecondsFlow = clockFlow,
                        restTimerFlow = restFlow,
                        mascotEyeFlow = eyeFlow,
                        onTapMascot = {},
                        onReplayMascotVoice = {},
                        onStartRestPreset = { _, _ -> },
                        onToggleRestPauseOrStart = {},
                        onAdjustRest = {},
                        onResetRest = {},
                        onOpenWorkout = {},
                        onOpenSchedule = {},
                        onOpenExercisesForDay = {}
                    )
                }
            }
        }

        // Verify all 7 themes render distinct native CTA visuals
        UiTheme.entries.forEach { uiTheme ->
            composeRule.runOnUiThread {
                currentTheme = uiTheme
            }
            composeRule.waitForIdle()
            val expectedVisual = WorkoutCtaTheme.AUTO.resolveVisual(uiTheme)
            composeRule.onNodeWithTag("start_workout_cta").assertIsDisplayed()
            composeRule.onNodeWithTag("start_workout_cta_visual_${expectedVisual.wireValue}", useUnmergedTree = true)
                .assertIsDisplayed()
        }

        // Verify all 10 CTA layout/animation variants render cleanly
        WorkoutCtaVariant.entries.forEach { ctaVariant ->
            composeRule.runOnUiThread {
                currentTheme = UiTheme.FRUTIGER_AERO
                currentCtaVariant = ctaVariant
            }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("start_workout_cta").assertIsDisplayed()
            composeRule.onNodeWithTag("start_workout_cta_variant_${ctaVariant.wireValue}", useUnmergedTree = true)
                .assertIsDisplayed()
        }
        composeRule.runOnUiThread {
            currentCtaVariant = WorkoutCtaVariant.SPLIT_DOCK
        }
        composeRule.waitForIdle()
        composeRule.onNode(
            hasText("Bench Press") and hasAnyAncestor(hasTestTag("start_workout_cta")),
            useUnmergedTree = true
        ).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun settingsThemeCtaTab_displaysLivePreviewAndAppliesTenCtaVariantsWithoutButtonThemeSection() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        if (FirebaseApp.getApps(ctx).isEmpty()) {
            FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]

            composeRule.setContent {
                val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
                IronPulseTheme(
                    prefs = uiState.appPrefs.copy(
                        performance = uiState.appPrefs.performance.copy(noAnimations = true)
                    ),
                    timePhase = uiState.timePhase
                ) {
                    CompositionLocalProvider(LocalTabActive provides true) {
                        SettingsScreen(
                            state = uiState,
                            viewModel = viewModel,
                            contentPadding = PaddingValues(0.dp),
                            onBack = {},
                            onRequestNotificationPermission = {},
                            onOpenExactAlarmSettings = {},
                            onPickCustomRingtone = {}
                        )
                    }
                }
            }

            composeRule.runOnUiThread {
                viewModel.chooseLocalStorageMode()
                viewModel.setLang(AppLanguage.ID)
                viewModel.setUiTheme(UiTheme.GALAXY)
                viewModel.setWorkoutCtaVariant(WorkoutCtaVariant.CLASSIC)
            }
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("settings_list")
                .performScrollToNode(hasTestTag(SettingsCategory.THEME.testTag))
            composeRule.onNodeWithTag(SettingsCategory.THEME.testTag).performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()

            // Verify all 5 Theme sub-tabs (including Tombol) fit and display
            ThemeSettingsSubTab.entries.forEach { subTab ->
                composeRule.onNodeWithTag(subTab.testTag).assertIsDisplayed()
            }

            composeRule.onNodeWithTag(ThemeSettingsSubTab.CTA_BUTTON.testTag).performClick()
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("workout_cta_picker_card").assertIsDisplayed()
            composeRule.onNodeWithTag("workout_cta_live_preview").assertIsDisplayed()
            composeRule.onNodeWithTag("workout_cta_preview_button").assertIsDisplayed()
            composeRule.onNodeWithTag("workout_cta_variant_section").assertIsDisplayed()
            // Custom 5 button surface themes section must be removed
            composeRule.onNodeWithTag("workout_cta_theme_section").assertDoesNotExist()
            composeRule.onNodeWithTag(
                "workout_cta_preview_button_visual_${ResolvedWorkoutCtaVisual.GALAXY_NATIVE.wireValue}",
                useUnmergedTree = true
            ).assertIsDisplayed()

            // Verify all 10 CTA layout/animation variants update ViewModel & Live Preview
            WorkoutCtaVariant.entries.forEach { ctaVariant ->
                composeRule.onNodeWithTag("workout_cta_variant_card_${ctaVariant.wireValue}")
                    .performScrollTo()
                    .performClick()
                org.robolectric.shadows.ShadowLooper.idleMainLooper()
                composeRule.waitForIdle()
                assertEquals(ctaVariant, viewModel.uiState.value.appPrefs.workoutCtaVariant)

                composeRule.onNodeWithTag("workout_cta_live_preview").performScrollTo()
                composeRule.onNodeWithTag(
                    "workout_cta_preview_button_variant_${ctaVariant.wireValue}",
                    useUnmergedTree = true
                ).assertIsDisplayed()
            }

            // Toggle preview to Completed mode
            composeRule.onNodeWithTag("workout_cta_preview_state_toggle").performClick()
            composeRule.waitForIdle()
            composeRule.onNode(
                hasText("Semua set hari ini selesai") and hasAnyAncestor(hasTestTag("workout_cta_preview_button")),
                useUnmergedTree = true
            ).assertIsDisplayed()
        } finally {
            vmStore.clear()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun workoutScreen_cockpitTelemetryQuickSteppersAndStickyRestBar_workEndToEnd() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        if (FirebaseApp.getApps(ctx).isEmpty()) {
            FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]
            viewModel.setUiTheme(UiTheme.FRUTIGER_AERO)
            viewModel.setLang(AppLanguage.ID)
            viewModel.setPerformance(noAnimations = true, noAmbientGlow = true, staticMascot = true)
            val schedules = GymPresets.createDefaultSchedules("u_workout_cockpit")
            val activeDay = viewModel.uiState.value.todayDayKey
            val mon = schedules[DayKey.MON]!!
            val seededSchedules = if (schedules[activeDay]?.isGymDay == true && schedules[activeDay]?.exercises?.isNotEmpty() == true) {
                schedules
            } else {
                schedules + (activeDay to mon.copy(dayKey = activeDay))
            }
            viewModel.seedSchedulesForTesting(
                uid = "u_workout_cockpit",
                schedules = seededSchedules
            )

            composeRule.setContent {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val renderedState = uiState.copy(authReady = true, userUid = "u_workout_cockpit")
                IronPulseTheme(
                    prefs = renderedState.appPrefs.copy(
                        uiTheme = UiTheme.FRUTIGER_AERO,
                        lang = AppLanguage.ID,
                        performance = renderedState.appPrefs.performance.copy(noAnimations = true)
                    ),
                    timePhase = DayTimePhase.AFTERNOON
                ) {
                    CompositionLocalProvider(LocalTabActive provides true) {
                        WorkoutScreen(
                            state = renderedState,
                            viewModel = viewModel,
                            contentPadding = PaddingValues(0.dp),
                            onBackToToday = {},
                            onOpenSchedule = {},
                            onOpenExercisesForDay = {}
                        )
                    }
                }
            }

            composeRule.waitForIdle()
            val initialSet = viewModel.uiState.value.effectiveTodayEntries.first().sets.first()
            val expectedWeightText = com.fathan.ironpulse.model.GymModelHelpers.formatWeight(
                ((initialSet.weightKg + 5.0) * 10.0).let { kotlin.math.round(it) } / 10.0
            )
            val expectedRepsText = (initialSet.reps + 2).coerceAtMost(999).toString()

            // Cockpit telemetry & sticky rest bar should be visible without needing inline rest card
            composeRule.onNodeWithTag("workout_cockpit_telemetry").assertIsDisplayed()
            composeRule.onNodeWithTag("workout_sticky_rest_bar").assertIsDisplayed()
            composeRule.onNodeWithTag("workout_sticky_rest_preset_90").assertIsDisplayed()
            composeRule.onNodeWithTag("hud_rest_idle_strip").assertDoesNotExist()
            composeRule.onNodeWithTag("hud_active_target_pill").assertIsDisplayed()

            // Rep & duration editing is locked by default; reps card shows read-only plan target while weight steppers remain active
            assertEquals(false, viewModel.uiState.value.appPrefs.allowWorkoutRepAndTimeEdit)
            composeRule.onNodeWithTag("hud_reps_locked_card").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("hud_reps_quick_p2").assertDoesNotExist()

            // Weight quick +/- steppers remain editable even when reps/duration are locked
            composeRule.onNodeWithTag("hud_weight_quick_p5").performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("hud_weight_value", useUnmergedTree = true).assertTextContains(expectedWeightText)

            // Unlock reps & duration via Settings preference -> quick +/- rep steppers appear and adjust reps cleanly
            composeRule.runOnUiThread { viewModel.setAllowWorkoutRepAndTimeEdit(true) }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("hud_reps_locked_card").assertDoesNotExist()
            composeRule.onNodeWithTag("hud_reps_quick_p2").performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("hud_reps_value", useUnmergedTree = true).assertTextContains(expectedRepsText)

            // Sticky rest bar starts, adjusts, pauses, and skips without scrolling
            val restServiceController = org.robolectric.Robolectric.buildService(
                com.fathan.ironpulse.timer.RestTimerService::class.java
            ).create()
            try {
                fun pumpPendingRestServiceIntents() {
                    val appShadow = org.robolectric.Shadows.shadowOf(ctx)
                    while (true) {
                        val nextIntent = appShadow.nextStartedService ?: break
                        if (nextIntent.component?.className == com.fathan.ironpulse.timer.RestTimerService::class.java.name) {
                            restServiceController.get().onStartCommand(nextIntent, 0, 1)
                        }
                    }
                    org.robolectric.shadows.ShadowLooper.idleMainLooper()
                    composeRule.waitForIdle()
                }

                composeRule.onNodeWithTag("workout_sticky_rest_preset_90").performClick()
                pumpPendingRestServiceIntents()

                composeRule.onNodeWithTag("workout_sticky_rest_time").assertIsDisplayed()
                composeRule.onNodeWithTag("workout_sticky_rest_plus_15").performClick()
                pumpPendingRestServiceIntents()
                composeRule.onNodeWithTag("workout_sticky_rest_minus_15").performClick()
                pumpPendingRestServiceIntents()
                composeRule.onNodeWithTag("workout_sticky_rest_toggle").performClick()
                pumpPendingRestServiceIntents()
                composeRule.onNodeWithTag("workout_sticky_rest_skip").performClick()
                pumpPendingRestServiceIntents()

                composeRule.onNodeWithTag("workout_sticky_rest_preset_90").assertIsDisplayed()
            } finally {
                com.fathan.ironpulse.timer.RestTimerService.stop(ctx)
                restServiceController.destroy()
            }
        } finally {
            vmStore.clear()
        }
    }

    @Test
    fun workoutRepAndTimeLockToggle_persistsPreferenceBackupAndLocksTimerDuration() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        if (FirebaseApp.getApps(ctx).isEmpty()) {
            FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]
            viewModel.setLang(AppLanguage.ID)
            viewModel.setPerformance(noAnimations = true, noAmbientGlow = true, staticMascot = true)
            viewModel.chooseLocalStorageMode()

            // Default preference is false (locked to schedule)
            assertEquals(false, viewModel.uiState.value.appPrefs.allowWorkoutRepAndTimeEdit)

            composeRule.setContent {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                IronPulseTheme(
                    prefs = uiState.appPrefs.copy(
                        uiTheme = UiTheme.AMOLED_STEALTH,
                        lang = AppLanguage.ID,
                        performance = PerformancePreferences(noAnimations = true)
                    )
                ) {
                    CompositionLocalProvider(LocalTabActive provides true) {
                        SettingsScreen(
                            state = uiState,
                            viewModel = viewModel,
                            contentPadding = PaddingValues(0.dp),
                            onBack = {},
                            onRequestNotificationPermission = {},
                            onOpenExactAlarmSettings = {},
                            onPickCustomRingtone = {},
                            activeCategory = SettingsCategory.SYSTEM
                        )
                    }
                }
            }

            composeRule.waitForIdle()
            composeRule.onNodeWithTag("settings_list")
                .performScrollToNode(hasTestTag("settings_allow_rep_time_edit_switch"))
            composeRule.onNodeWithTag("settings_allow_rep_time_edit_switch")
                .assertIsDisplayed()
                .performClick()
            composeRule.waitForIdle()

            assertEquals(true, viewModel.uiState.value.appPrefs.allowWorkoutRepAndTimeEdit)
            assertEquals(true, PreferencesStore(ctx).state.value.allowWorkoutRepAndTimeEdit)

            // Verify backup round-trip preserves allowWorkoutRepAndTimeEdit
            val encoded = VeloliftBackupCodec.encodeBackup(
                VeloliftBackupPayload(
                    exportedAtMs = 123456L,
                    profile = UserProfile(userId = "u_lock", displayName = "Test", email = "test@example.com"),
                    preferences = viewModel.uiState.value.appPrefs
                )
            )
            val decoded = VeloliftBackupCodec.decodeBackup(encoded, targetUid = "u_lock")
            assertEquals(true, decoded.preferences?.allowWorkoutRepAndTimeEdit)
        } finally {
            vmStore.clear()
        }
    }
}
