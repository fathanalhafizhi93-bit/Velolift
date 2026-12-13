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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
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
import com.fathan.ironpulse.ui.components.AmbientPhaseBackdrop
import com.fathan.ironpulse.ui.components.LiveFluidClockSlot
import com.fathan.ironpulse.ui.components.MascotOrbFace
import com.fathan.ironpulse.ui.components.ThemeBrandEmblem
import com.fathan.ironpulse.ui.components.UnifiedAppLogoCanvas
import com.fathan.ironpulse.ui.screens.HeroAnimatedAtmosphereLayer
import com.fathan.ironpulse.ui.screens.SettingsCategory
import com.fathan.ironpulse.ui.screens.SettingsScreen
import com.fathan.ironpulse.ui.screens.ThemeSettingsSubTab
import com.fathan.ironpulse.ui.theme.IronPulseTheme
import com.fathan.ironpulse.ui.theme.IronPulseThemeTokens
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.LocalTabActive
import com.fathan.ironpulse.ui.theme.MaterialYouColorEngine
import com.fathan.ironpulse.ui.viewmodel.GymViewModel
import com.fathan.ironpulse.ui.viewmodel.MascotUiState
import com.fathan.ironpulse.util.LauncherIconManager
import com.google.firebase.FirebaseApp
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

        assertEquals(14, AppIconStyle.entries.size)
        assertEquals(14, AppIconStyle.entries.map { it.wireValue }.toSet().size)
        assertEquals(14, AppIconStyle.entries.map { it.aliasClassName }.toSet().size)

        // Every launcher alias must resolve in the manifest
        AppIconStyle.entries.forEach { style ->
            val cn = ComponentName(ctx.packageName, style.aliasClassName)
            val info = pm.getActivityInfo(cn, PackageManager.GET_META_DATA or PackageManager.MATCH_DISABLED_COMPONENTS)
            assertEquals(style.aliasClassName, info.name)
            if (style == AppIconStyle.STEALTH_OBSIDIAN) {
                assertTrue("Default launcher alias should be enabled", info.enabled)
            }
        }

        // Switching across all 14 styles enables only the target alias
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
    fun clockStyle_persistenceBackupRoundTripAndLiveRenderingAcrossAllNineStyles() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        assertEquals(9, ClockStyle.entries.size)
        assertEquals(9, ClockStyle.entries.map { it.wireValue }.toSet().size)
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
                clockStyle = ClockStyle.CHRONO_DUAL,
                clockAnimation = ClockAnimation.ZOOM_BURST
            ),
            schedules = emptyMap(),
            workoutHistory = emptyList()
        )
        val encoded = VeloliftBackupCodec.encodeBackup(payload)
        assertTrue(encoded.contains("\"clockStyle\"") && encoded.contains("\"chrono_dual\""))
        assertTrue(encoded.contains("\"clockAnimation\"") && encoded.contains("\"zoom_burst\""))
        val decoded = VeloliftBackupCodec.decodeBackup(encoded, targetUid = "u_clock_test")
        assertEquals(ClockStyle.CHRONO_DUAL, decoded.preferences?.clockStyle)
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
                                heroShowcase = true,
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
    fun settingsTheme_clockStylePickerCardSwitchesAllNineStylesEndToEnd() {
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
        assertEquals(6, UiTheme.entries.size)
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
}
