package com.fathan.ironpulse

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.click
import androidx.compose.ui.test.down
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.moveTo
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.printToString
import androidx.compose.ui.test.up
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.fathan.ironpulse.data.AppPreferences
import com.fathan.ironpulse.data.FirestoreGymRepository
import com.fathan.ironpulse.data.GymCachedSnapshot
import com.fathan.ironpulse.data.GymPresets
import com.fathan.ironpulse.data.LocalGymCacheStore
import com.fathan.ironpulse.data.PreferencesStore
import com.fathan.ironpulse.data.ProgramTemplatePresets
import com.fathan.ironpulse.data.PulseBioState
import com.fathan.ironpulse.data.PulseMindEngine
import com.fathan.ironpulse.data.PulseSituation
import com.fathan.ironpulse.data.ScheduleProfileStore
import com.google.firebase.firestore.MemoryCacheSettings
import com.google.firebase.firestore.MemoryEagerGcSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.AthleteGender
import com.fathan.ironpulse.model.BodyTrainingProfile
import com.fathan.ironpulse.model.CalculatedProgramPlan
import com.fathan.ironpulse.model.ClockFormat
import com.fathan.ironpulse.model.CustomRingtone
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.DaySchedule
import com.fathan.ironpulse.model.DayTimeMode
import com.fathan.ironpulse.model.DayTimePhase
import com.fathan.ironpulse.model.EquipmentAccessProfile
import com.fathan.ironpulse.model.ExerciseTrackingMode
import com.fathan.ironpulse.model.FitnessGoal
import com.fathan.ironpulse.model.GymExperienceLevel
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.JointComfortPreference
import com.fathan.ironpulse.model.MedalTier
import com.fathan.ironpulse.model.MedalUnlockEvent
import com.fathan.ironpulse.model.MonthlyMedalEvaluator
import com.fathan.ironpulse.data.PresetExerciseTemplate
import com.fathan.ironpulse.model.BodyAtlasFilterResolver
import com.fathan.ironpulse.model.MuscleAnatomyResolver
import com.fathan.ironpulse.model.MuscleGroup
import com.fathan.ironpulse.model.MuscleRegion
import com.fathan.ironpulse.model.muscleGroup
import com.fathan.ironpulse.model.PerformancePreferences
import com.fathan.ironpulse.model.PerformancePresetId
import com.fathan.ironpulse.model.RingtoneStorageMode
import com.fathan.ironpulse.model.SavedCustomSchedule
import com.fathan.ironpulse.model.ScheduleLibraryState
import com.fathan.ironpulse.model.ScheduleProgramMerger
import com.fathan.ironpulse.model.LOCAL_OFFLINE_UID
import com.fathan.ironpulse.model.StorageMode
import com.fathan.ironpulse.model.ThemeAnimationStyle
import com.fathan.ironpulse.model.UiTheme
import com.fathan.ironpulse.model.UserProfile
import com.fathan.ironpulse.model.VerificationRejectReason
import com.fathan.ironpulse.model.WorkoutIntegrityEvaluator
import com.fathan.ironpulse.model.WorkoutLog
import com.fathan.ironpulse.model.WorkoutLogEntry
import com.fathan.ironpulse.model.WorkoutRecommendationCalculator
import com.fathan.ironpulse.model.WorkoutSetLog
import com.fathan.ironpulse.data.MascotDialogueContext
import com.fathan.ironpulse.data.MascotDialogues
import com.fathan.ironpulse.timer.RestTimerService
import com.fathan.ironpulse.model.MascotExpression
import com.fathan.ironpulse.model.MascotMood
import com.fathan.ironpulse.model.MascotPersonality
import com.fathan.ironpulse.model.MascotSpeechLine
import com.fathan.ironpulse.model.TimePhasePose
import com.fathan.ironpulse.ui.components.AboutDialog
import com.fathan.ironpulse.ui.components.AmbientPhaseBackdrop
import com.fathan.ironpulse.ui.components.ConfirmDeleteDialog
import com.fathan.ironpulse.ui.components.FloatingMascotDock
import com.fathan.ironpulse.ui.components.GpuSheenOverlay
import com.fathan.ironpulse.ui.components.Interactive3DMedalEmblem
import com.fathan.ironpulse.ui.components.IronPulseBottomNav
import com.fathan.ironpulse.ui.components.IronPulseMotion
import com.fathan.ironpulse.ui.components.IronPulseTopBar
import com.fathan.ironpulse.ui.components.LiveFluidClockSlot
import com.fathan.ironpulse.ui.components.LocalThemeMotionSpec
import com.fathan.ironpulse.ui.components.MedalUnlockCelebrationOverlay
import com.fathan.ironpulse.ui.components.MotionStyleCatalog
import com.fathan.ironpulse.ui.components.OrbBoundsHolder
import com.fathan.ironpulse.ui.components.ProceduralMedalEmblem
import com.fathan.ironpulse.ui.components.PulseMascotTutorialOverlay
import com.fathan.ironpulse.ui.components.TabChoreography
import com.fathan.ironpulse.ui.components.MascotOrbFace
import com.fathan.ironpulse.ui.components.NamePromptModal
import com.fathan.ironpulse.ui.components.PhaseLogoEmblem
import com.fathan.ironpulse.ui.components.SaveCustomScheduleDialog
import com.fathan.ironpulse.ui.components.ScheduleTopProgramStrip
import com.fathan.ironpulse.ui.components.ThemeBrandLockup
import com.fathan.ironpulse.ui.components.TodayMascot
import com.fathan.ironpulse.ui.components.TutorialSpotlightRegistry
import com.fathan.ironpulse.ui.components.VisualColorPickerDialog
import com.fathan.ironpulse.ui.components.VisualColorPickerMode
import com.fathan.ironpulse.ui.components.detectBodyAtlasRegionTap
import com.fathan.ironpulse.ui.components.isClosedEyeExpression
import com.fathan.ironpulse.ui.components.resolveMascotOrbPalette
import com.fathan.ironpulse.ui.components.staggeredCardEntrance
import com.fathan.ironpulse.ui.IronPulseRoot
import com.fathan.ironpulse.ui.PersistedTabStage
import com.fathan.ironpulse.ui.screens.AccentAndTintSettingsCard
import com.fathan.ironpulse.ui.screens.AuthScreen
import com.fathan.ironpulse.ui.screens.ClockCornerOrbPalette
import com.fathan.ironpulse.ui.screens.ColorPairTemplatesCard
import com.fathan.ironpulse.ui.screens.ExerciseLibraryFullScreen
import com.fathan.ironpulse.ui.screens.ExercisesScreen
import com.fathan.ironpulse.ui.screens.HeroAnimatedAtmosphereLayer
import com.fathan.ironpulse.ui.screens.HistoryScreen
import com.fathan.ironpulse.ui.screens.ScheduleScreen
import com.fathan.ironpulse.ui.screens.SettingsCategory
import com.fathan.ironpulse.ui.screens.SettingsScreen
import com.fathan.ironpulse.ui.screens.TodayScreen
import com.fathan.ironpulse.ui.screens.WorkoutSessionSummaryCard
import com.fathan.ironpulse.ui.screens.resolveClockCornerOrbPalette
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseOutlinedButton
import com.fathan.ironpulse.ui.theme.IronPulseTheme
import com.fathan.ironpulse.ui.theme.JetBrainsMonoFamily
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.LocalScrollActiveState
import com.fathan.ironpulse.ui.theme.LocalTabActive
import com.fathan.ironpulse.ui.theme.LocalTabSettled
import com.fathan.ironpulse.ui.theme.MaterialYouColorEngine
import com.fathan.ironpulse.ui.theme.ironGlassSurface
import com.fathan.ironpulse.ui.theme.ironTonalControl
import com.fathan.ironpulse.ui.theme.resolveThemeFontPack
import com.fathan.ironpulse.ui.viewmodel.AppTab
import com.fathan.ironpulse.ui.viewmodel.GymViewModel
import com.fathan.ironpulse.ui.viewmodel.IronPulseUiState
import com.fathan.ironpulse.ui.viewmodel.MascotEyeState
import com.fathan.ironpulse.ui.viewmodel.MascotReaction
import com.fathan.ironpulse.ui.viewmodel.MascotUiState
import com.fathan.ironpulse.ui.viewmodel.RestTimerDisplayState
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StartupSmokeTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun installedVersionName(): String {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        return runCatching {
            ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName
        }.getOrNull().orEmpty().ifBlank { "1.0.0" }
    }

    @Test
    fun authScreen_composesWithMascotGreetingAndSignInButton() {
        val eyeFlow = MutableStateFlow(MascotEyeState())
        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.MATERIAL_YOU,
                    lang = AppLanguage.ID
                )
            ) {
                AuthScreen(
                    authLoading = false,
                    authError = null,
                    onSelectLang = {},
                    onSignInClick = {},
                    mascot = MascotUiState(),
                    mascotEyeFlow = eyeFlow
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("auth_split_showcase_card").assertIsDisplayed()
        composeRule.onNodeWithTag("auth_mascot_greeting_card").assertIsDisplayed()
        composeRule.onNodeWithTag("auth_mascot_orb", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("Halo! Saya Pulse").assertIsDisplayed()
        composeRule.onNodeWithText("300+ Gerakan & Anatomi").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Medali Bulanan").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Alarm & Ringtone").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Peta Otot & Target Set Presisi").performScrollTo().assertIsDisplayed()

        // Interactive feature preview tabs switch live preview content
        composeRule.onNodeWithTag("auth_feature_tab_1").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Streak Mingguan & Medali Bulanan").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("auth_feature_tab_2").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Pengingat Hari Gym Otomatis").performScrollTo().assertIsDisplayed()

        val installedVer = installedVersionName()
        composeRule.onNodeWithText("v$installedVer").assertDoesNotExist()
        composeRule.onNodeWithText(installedVer).assertDoesNotExist()

        composeRule.onNodeWithTag("auth_mascot_greeting_card").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Siap Bangun Kebiasaan!").assertIsDisplayed()

        // Immediate second tap is blocked by 2s cooldown
        composeRule.onNodeWithTag("auth_mascot_greeting_card").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Siap Bangun Kebiasaan!").assertIsDisplayed()

        composeRule.onNodeWithTag("local_storage_mode_button")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("google_sign_in_button")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @OptIn(ExperimentalLayoutApi::class)
    @Test
    fun chromeAndAllThreeThemes_composeWithoutBlurAndRenderCleanly() {
        val restFlow = MutableStateFlow(RestTimerDisplayState())
        var themeSetter: ((UiTheme) -> Unit)? = null

        composeRule.setContent {
            var activeTheme by remember { mutableStateOf(UiTheme.MATERIAL_YOU) }
            themeSetter = { activeTheme = it }

            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = activeTheme,
                    lang = AppLanguage.ID
                )
            ) {
                val tokens = LocalIronPulseTokens.current
                Box(modifier = Modifier.fillMaxSize()) {
                    AmbientPhaseBackdrop()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                            .ironGlassSurface(tokens)
                            .padding(16.dp)
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Set 1", modifier = Modifier.testTag("smoke_chip_1"))
                            Text("Set 2")
                        }
                    }
                    IronPulseTopBar(
                        activeTab = AppTab.TODAY,
                        onLogoClick = {},
                        onOpenSettings = {},
                        onTestAlarm = {}
                    )
                    IronPulseBottomNav(
                        activeTab = AppTab.TODAY,
                        restTimerFlow = restFlow,
                        onSelectTab = {}
                    )
                }
            }
        }

        composeRule.waitForIdle()
        UiTheme.entries.forEach { theme ->
            composeRule.runOnUiThread { themeSetter?.invoke(theme) }
            composeRule.waitForIdle()
        }

        composeRule.onNodeWithTag("smoke_chip_1").assertIsDisplayed()
    }

    @Test
    fun phaseLogoEmblemAndHeroAtmosphere_composeAcrossAllDayPhases() {
        var phaseSetter: ((DayTimePhase) -> Unit)? = null
        composeRule.setContent {
            var phase by remember { mutableStateOf(DayTimePhase.MORNING) }
            phaseSetter = { phase = it }

            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.AMOLED_STEALTH,
                    lang = AppLanguage.ID
                ),
                timePhase = phase
            ) {
                CompositionLocalProvider(LocalTabActive provides true) {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        HeroAnimatedAtmosphereLayer(
                            modifier = Modifier.fillMaxWidth().padding(0.dp),
                            noAnim = false
                        )
                        PhaseLogoEmblem(
                            timePhase = phase,
                            modifier = Modifier.testTag("phase_logo_emblem_smoke")
                        )
                    }
                }
            }
        }

        composeRule.waitForIdle()
        DayTimePhase.entries.forEach { phase ->
            composeRule.runOnUiThread { phaseSetter?.invoke(phase) }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("phase_logo_emblem_smoke").assertIsDisplayed()
        }
    }

    @Test
    fun renderIsolatedClockAndMascot_toggleTabActiveCleanly() {
        val clockFlow = MutableStateFlow(1_730_000_000L)
        val eyeFlow = MutableStateFlow(MascotEyeState())
        var tabActiveSetter: ((Boolean) -> Unit)? = null

        composeRule.setContent {
            var tabActive by remember { mutableStateOf(true) }
            tabActiveSetter = { tabActive = it }

            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.MATERIAL_YOU,
                    lang = AppLanguage.ID
                )
            ) {
                CompositionLocalProvider(LocalTabActive provides tabActive) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LiveFluidClockSlot(
                            clockSecondsFlow = clockFlow,
                            clockFormat = ClockFormat.H24,
                            lang = AppLanguage.ID
                        )
                        MascotOrbFace(
                            mascot = MascotUiState(),
                            eyeStateFlow = eyeFlow,
                            modifier = Modifier.testTag("mascot_orb_smoke")
                        )
                    }
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mascot_orb_smoke").assertIsDisplayed()

        composeRule.runOnUiThread {
            tabActiveSetter?.invoke(false)
            clockFlow.value = 1_730_000_001L
            eyeFlow.value = MascotEyeState(blinkProgress = 1f)
        }
        composeRule.waitForIdle()

        composeRule.runOnUiThread {
            tabActiveSetter?.invoke(true)
            clockFlow.value = 1_730_000_002L
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mascot_orb_smoke").assertIsDisplayed()
    }

    @Test
    fun aboutDialog_rendersVersionAlphaAndCleanCredits() {
        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.MATERIAL_YOU,
                    lang = AppLanguage.ID
                )
            ) {
                AboutDialog(onDismiss = {})
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("About Velolift").assertIsDisplayed()
        composeRule.onNodeWithText("v${installedVersionName()}").assertIsDisplayed()
        composeRule.onNodeWithText("scripter").assertIsDisplayed()
        composeRule.onNodeWithText("Fathan, and Artificial intelligence").assertIsDisplayed()
        composeRule.onNodeWithText("concept").assertIsDisplayed()
        composeRule.onNodeWithText("fathan.").assertIsDisplayed()
        composeRule.onNodeWithText("Tentang Aplikasi").assertIsDisplayed()
        composeRule.onNodeWithText("Hello world").assertDoesNotExist()
    }

    @Test
    fun uiTheme_hasSevenCuratedThemesWithStudioSlateDefaultAndLegacyFallback() {
        assertEquals(7, UiTheme.entries.size)
        assertEquals(UiTheme.STUDIO_SLATE, AppPreferences().uiTheme)
        assertEquals(UiTheme.MATERIAL_YOU, UiTheme.fromWire("material-you"))
        assertEquals(UiTheme.AMOLED_STEALTH, UiTheme.fromWire("amoled-stealth"))
        assertEquals(UiTheme.STUDIO_SLATE, UiTheme.fromWire("studio-slate"))
        assertEquals(UiTheme.FRUTIGER_AERO, UiTheme.fromWire("frutiger-aero"))
        assertEquals(UiTheme.GTA_VI, UiTheme.fromWire("gta-vi"))
        assertEquals(UiTheme.CHRISTMAS_PINE, UiTheme.fromWire("christmas-pine"))
        assertEquals(UiTheme.GALAXY, UiTheme.fromWire("galaxy"))
        assertEquals(UiTheme.STUDIO_SLATE, UiTheme.fromWire("matchday-pitch"))
        assertEquals(UiTheme.STUDIO_SLATE, UiTheme.fromWire("unknown-theme"))
        assertEquals(UiTheme.STUDIO_SLATE, UiTheme.fromWire("carbon-forge"))
        assertEquals(UiTheme.STUDIO_SLATE, UiTheme.fromWire("ubuntu-yaru"))
        assertEquals(UiTheme.STUDIO_SLATE, UiTheme.fromWire("xmaterial-you"))
        assertEquals(UiTheme.STUDIO_SLATE, UiTheme.fromWire("android-nougat"))
        assertEquals(UiTheme.STUDIO_SLATE, UiTheme.fromWire("terminal-cli"))
    }

    @Test
    fun amoledStealthTheme_usesPitchBlackCanvasStealthCyanDefaultAndSupportsCustomAccent() {
        var defaultCanvasBg: Color? = null
        var defaultAccent: Color? = null
        var customAccent: Color? = null

        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.AMOLED_STEALTH,
                    accentColorHex = "#C8FF2E"
                )
            ) {
                val t = LocalIronPulseTokens.current
                defaultCanvasBg = t.canvasBg
                defaultAccent = t.accentColor
            }
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.AMOLED_STEALTH,
                    accentColorHex = "#FF4D8D"
                )
            ) {
                customAccent = LocalIronPulseTokens.current.accentColor
            }
        }

        composeRule.waitForIdle()
        assertEquals(Color(0xFF000000), defaultCanvasBg)
        assertEquals(Color(0xFF00E5FF), defaultAccent)
        assertEquals(Color(0xFFFF4D8D), customAccent)
    }

    @Test
    fun preferencesStore_persistsPerformanceFlagsAndPresetsWithoutBlur() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val store = PreferencesStore(context)

        store.applyPerformancePreset(PerformancePresetId.ULTRA)
        assertEquals(
            PerformancePreferences(noAnimations = true, noAmbientGlow = true, staticMascot = true),
            store.state.value.performance
        )

        store.applyPerformancePreset(PerformancePresetId.BATTERY)
        assertEquals(
            PerformancePreferences(noAnimations = false, noAmbientGlow = true, staticMascot = false),
            store.state.value.performance
        )

        store.applyPerformancePreset(PerformancePresetId.BALANCED)
        assertEquals(
            PerformancePreferences(noAnimations = false, noAmbientGlow = false, staticMascot = false),
            store.state.value.performance
        )

        store.setPerformance(noAnimations = true, staticMascot = true)
        assertTrue(store.state.value.performance.noAnimations)
        assertFalse(store.state.value.performance.noAmbientGlow)
        assertTrue(store.state.value.performance.staticMascot)

        store.applyPerformancePreset(PerformancePresetId.BALANCED)
    }

    @Test
    fun restTimerService_stopClearsActiveState() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        RestTimerService.stop(context)
        assertFalse(RestTimerService.state.value.isActive)
    }

    @Test
    fun exerciseLibrary_hasExpandedUniqueMovementsAcrossAllGroups() {
        val lib = GymPresets.EXERCISE_LIBRARY
        assertTrue("Expected at least 300 exercises, was ${lib.size}", lib.size >= 300)

        val uniqueNames = lib.map { it.name.trim().lowercase(Locale.ROOT) }.toSet()
        assertEquals("Exercise names must be unique", lib.size, uniqueNames.size)

        MuscleGroup.entries.forEach { group ->
            val count = lib.count { it.muscleGroup == group }
            assertTrue("Expected at least 35 exercises in $group, found $count", count >= 35)
        }

        // Every single exercise in the 300+ library must resolve to valid primary muscle regions
        lib.forEach { ex ->
            val anatomy = MuscleAnatomyResolver.resolve(ex.name, ex.muscleGroup, ex.equipment)
            assertTrue("Primary muscle regions empty for ${ex.name}", anatomy.primary.isNotEmpty())
        }

        // Biomechanical accuracy spot checks across anterior & posterior views
        val inclinePress = MuscleAnatomyResolver.resolve("Incline Dumbbell Press", MuscleGroup.DADA, "Dumbbell")
        assertTrue(inclinePress.primary.contains(MuscleRegion.UPPER_CHEST))
        assertTrue(inclinePress.secondary.contains(MuscleRegion.TRICEPS))

        val facePull = MuscleAnatomyResolver.resolve("Face Pull", MuscleGroup.BAHU, "Kabel Tali")
        assertTrue(facePull.primary.contains(MuscleRegion.REAR_DELTS))

        val rdl = MuscleAnatomyResolver.resolve("Romanian Deadlift (RDL)", MuscleGroup.KAKI, "Barbel")
        assertTrue(rdl.primary.contains(MuscleRegion.HAMSTRINGS))
        assertTrue(rdl.primary.contains(MuscleRegion.GLUTES))

        val calf = MuscleAnatomyResolver.resolve("Standing Calf Raise", MuscleGroup.KAKI, "Mesin")
        assertTrue(calf.primary.contains(MuscleRegion.CALVES))
    }

    @Test
    fun localGymCacheStore_savesAndHydratesSnapshotInstantly() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val cacheStore = LocalGymCacheStore(context)
        val uid = "cache_test_user_001"
        cacheStore.clearUser(uid)

        val defaults = GymPresets.createDefaultSchedules(uid)
        val sampleLog = WorkoutLog(
            userId = uid,
            dateKey = "2026-11-21",
            dayKey = DayKey.SAT,
            focusTitle = "Full Body",
            entries = listOf(
                WorkoutLogEntry(
                    exerciseId = "ex_1",
                    name = "Bench Press",
                    muscleGroup = MuscleGroup.DADA,
                    sets = listOf(WorkoutSetLog(setNumber = 1, weightKg = 60.0, reps = 10, completed = true))
                )
            ),
            completed = true
        )
        val snapshot = GymCachedSnapshot(
            userInitialized = true,
            profile = UserProfile(userId = uid, displayName = "Fathan", email = "fathan@example.com"),
            schedules = defaults,
            customRingtones = listOf(
                CustomRingtone(
                    id = "tone_1",
                    userId = uid,
                    name = "Bell",
                    mimeType = "audio/mpeg",
                    sizeBytes = 1024L,
                    durationSeconds = 5,
                    storageMode = RingtoneStorageMode.CLOUD
                )
            ),
            todayDateKey = "2026-11-21",
            todayLog = sampleLog,
            workoutHistory = listOf(sampleLog),
            weeklyStreak = 4
        )

        cacheStore.saveSnapshot(uid, snapshot)
        val loaded = cacheStore.loadSnapshot(uid)
        assertNotNull(loaded)
        assertEquals(true, loaded!!.userInitialized)
        assertEquals("Fathan", loaded.profile?.displayName)
        assertEquals(7, loaded.schedules.size)
        assertEquals(1, loaded.customRingtones.size)
        assertEquals("2026-11-21", loaded.todayDateKey)
        assertEquals(1, loaded.workoutHistory.size)
        assertEquals(4, loaded.weeklyStreak)

        cacheStore.clearUser(uid)
        assertNull(cacheStore.loadSnapshot(uid))
    }

    @Test
    fun authScreen_displaysSignInErrorMessageWhenAuthErrorProvided() {
        val eyeFlow = MutableStateFlow(MascotEyeState())
        val errorMessage = "Pemilihan akun Google terhenti. Pastikan koneksi & Google Play Services aktif."
        var localFallbackTapped = false
        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.MATERIAL_YOU,
                    lang = AppLanguage.ID
                )
            ) {
                AuthScreen(
                    authLoading = false,
                    authError = errorMessage,
                    onSelectLang = {},
                    onSignInClick = {},
                    onUseLocalStorageClick = { localFallbackTapped = true },
                    mascot = MascotUiState(),
                    mascotEyeFlow = eyeFlow
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText(errorMessage)
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("auth_error_local_fallback_btn")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeRule.waitForIdle()
        assertTrue(localFallbackTapped)
    }

    @Test
    fun firestoreRepository_usesMemoryOnlyCacheWithoutDiskPersistence() {
        val settings = FirestoreGymRepository.buildMemoryOnlySettings()
        val cacheSettings = settings.cacheSettings
        assertTrue(
            "Expected FirestoreGymRepository to configure MemoryCacheSettings",
            cacheSettings is MemoryCacheSettings
        )
        assertFalse(cacheSettings is PersistentCacheSettings)
        val memorySettings = cacheSettings as MemoryCacheSettings
        assertTrue(
            "Expected eager memory GC to minimize Firestore RAM footprint",
            memorySettings.garbageCollectorSettings is MemoryEagerGcSettings
        )
    }

    @Test
    fun officialProgramTemplates_areValidAndRespectFirestoreRules() {
        val templates = ProgramTemplatePresets.OFFICIAL_TEMPLATES
        assertEquals(3, templates.size)
        val libraryNames = GymPresets.EXERCISE_LIBRARY.map { it.name }.toSet()
        val timeRegex = Regex("^([01]\\d|2[0-3]):([0-5]\\d)$")

        templates.forEach { tmpl ->
            val map = tmpl.buildSchedules("test_uid")
            assertEquals("Template ${tmpl.id} must define all 7 days", 7, map.size)
            val gymDays = map.values.count { it.isGymDay }
            assertEquals("Template ${tmpl.id} gym day count mismatch", tmpl.daysPerWeek, gymDays)
            map.values.forEach { sched ->
                assertTrue(sched.focusTitle.length in 1..80)
                assertTrue(timeRegex.matches(sched.alarmTime))
                assertTrue(sched.exercises.size <= 30)
                if (!sched.isGymDay) {
                    assertFalse("Rest day alarm must be disabled", sched.alarmEnabled)
                }
                sched.exercises.forEach { ex ->
                    assertTrue(
                        "Exercise '${ex.name}' in ${tmpl.id} must exist in EXERCISE_LIBRARY",
                        ex.name in libraryNames
                    )
                }
            }
        }
    }

    @Test
    fun scheduleProgramMerger_preservesUserAlarmsOnGymDaysAndDisablesOnRestDays() {
        val uid = "merge_uid"
        val existing = GymPresets.createDefaultSchedules(uid).mapValues { (_, sched) ->
            sched.copy(alarmTime = "18:15", ringtoneId = "custom_tone_99", alarmEnabled = true)
        }
        val pplUl = ProgramTemplatePresets.findById(ProgramTemplatePresets.ID_PPL_UPPER_LOWER)!!
            .buildSchedules(uid)

        val merged = ScheduleProgramMerger.mergeWithExistingAlarms(
            target = pplUl,
            existing = existing,
            preserveAlarmsAndRingtones = true,
            userId = uid
        )

        assertEquals("18:15", merged[DayKey.MON]?.alarmTime)
        assertEquals("custom_tone_99", merged[DayKey.MON]?.ringtoneId)
        assertTrue(merged[DayKey.MON]?.alarmEnabled == true)
        // Thursday is a rest day in PPL x Upper-Lower -> alarm must be auto-disabled
        assertFalse(merged[DayKey.THU]?.isGymDay == true)
        assertFalse(merged[DayKey.THU]?.alarmEnabled == true)
    }

    @Test
    fun scheduleProfileStore_persistsSavedSchedulesAndActiveSelectionPerUid() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val store = ScheduleProfileStore(context)
        val uid = "profile_store_test_uid"
        store.clearUser(uid)

        val customSchedules = GymPresets.createDefaultSchedules(uid)
        val saved = SavedCustomSchedule(
            id = "custom_1",
            name = "Jadwal Pribadi",
            isAutoBackup = false,
            updatedAtMs = 1_730_000_000_000L,
            schedules = customSchedules
        )
        store.save(
            uid,
            ScheduleLibraryState(
                savedSchedules = listOf(saved),
                activeProfileId = "custom_1",
                activeProfileName = "Jadwal Pribadi"
            )
        )

        val loaded = store.load(uid)
        assertEquals(1, loaded.savedSchedules.size)
        assertEquals("Jadwal Pribadi", loaded.savedSchedules.first().name)
        assertEquals(7, loaded.savedSchedules.first().schedules.size)
        assertEquals("custom_1", loaded.activeProfileId)
        assertEquals("Jadwal Pribadi", loaded.activeProfileName)

        store.clearUser(uid)
        assertTrue(store.load(uid).savedSchedules.isEmpty())
    }

    @Test
    fun scheduleTopProgramStrip_displaysSavedAndOfficialTemplatesAndHandlesClicks() {
        var clickedOfficialId: String? = null
        var clickedSavedId: String? = null
        var saveDialogOpened = false

        val savedBackup = SavedCustomSchedule(
            id = ScheduleProfileStore.AUTO_BACKUP_ID,
            name = "Jadwal Sebelumnya",
            isAutoBackup = true,
            schedules = GymPresets.createDefaultSchedules("u1")
        )

        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.MATERIAL_YOU,
                    lang = AppLanguage.ID
                )
            ) {
                ScheduleTopProgramStrip(
                    savedSchedules = listOf(savedBackup),
                    officialTemplates = ProgramTemplatePresets.OFFICIAL_TEMPLATES,
                    activeProfileId = ProgramTemplatePresets.ID_PPL_UPPER_LOWER,
                    applyingSchedule = false,
                    onOpenSaveDialog = { saveDialogOpened = true },
                    onSelectSaved = { clickedSavedId = it.id },
                    onSelectOfficial = { clickedOfficialId = it.id }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("schedule_top_program_strip").assertIsDisplayed()
        composeRule.onNodeWithTag("schedule_card_${ScheduleProfileStore.AUTO_BACKUP_ID}")
            .assertIsDisplayed()
            .performClick()
        assertEquals(ScheduleProfileStore.AUTO_BACKUP_ID, clickedSavedId)

        composeRule.onNodeWithTag("schedule_card_${ProgramTemplatePresets.ID_PPL_UPPER_LOWER}")
            .assertIsDisplayed()
            .performClick()
        assertEquals(ProgramTemplatePresets.ID_PPL_UPPER_LOWER, clickedOfficialId)

        composeRule.onNodeWithTag("save_custom_schedule_button")
            .assertIsDisplayed()
            .performClick()
        assertTrue(saveDialogOpened)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun pulseMascotTutorial_greetsUserSelectsLanguageAndToursAllFiveTabs() {
        val visitedTabs = mutableListOf<AppTab>()
        val chirpsPlayed = mutableListOf<String>()
        var mascotTappedCount = 0
        var completed = false
        val spotlightRegistry = TutorialSpotlightRegistry().apply { active = true }

        composeRule.setContent {
            var activeLang by remember { mutableStateOf(AppLanguage.ID) }
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.AMOLED_STEALTH,
                    lang = activeLang,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                )
            ) {
                PulseMascotTutorialOverlay(
                    userName = "Fathan Pratama",
                    baseMascot = MascotUiState(),
                    mascotEyeFlow = null,
                    startAtWelcomeLanguageStep = true,
                    spotlightRegistry = spotlightRegistry,
                    onSelectLanguage = { activeLang = it },
                    onNavigateToStepTab = { visitedTabs.add(it) },
                    onPlayChirp = { chirpsPlayed.add(it) },
                    onTapMascotFeedback = { mascotTappedCount += 1 },
                    onComplete = { completed = true }
                )
            }
        }

        composeRule.waitForIdle()
        // Welcome bubble stage greets by first name and allows selecting language
        composeRule.onNodeWithTag("pulse_tutorial_welcome_card").assertIsDisplayed()
        composeRule.onNodeWithText("Hai, Fathan! Aku Pulse").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("pulse_tutorial_start_hint").performScrollTo().assertIsDisplayed()

        // Tap Pulse mascot on welcome stage
        composeRule.onNodeWithTag("pulse_tutorial_mascot").performScrollTo().performClick()
        assertEquals(1, mascotTappedCount)

        // Switch language to English and back to Indonesian without advancing step
        composeRule.onNodeWithTag("pulse_tutorial_lang_en").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Hi, Fathan! I'm Pulse").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("pulse_tutorial_lang_id").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Hai, Fathan! Aku Pulse").performScrollTo().assertIsDisplayed()

        val tapScreen = {
            composeRule.onNodeWithTag("pulse_tutorial_tap_area")
                .performTouchInput { click(Offset(14f, 14f)) }
            composeRule.waitForIdle()
        }

        // Tap anywhere on screen -> Step 1: Today tab Rest Timer spotlight
        tapScreen()
        assertEquals(AppTab.TODAY, visitedTabs.last())
        composeRule.onNodeWithTag("pulse_tutorial_bubble_dock").assertIsDisplayed()
        composeRule.onNodeWithText("Tab Hari Ini · Timer Istirahat").assertIsDisplayed()

        // Step 2: Schedule tab (Template Program PPL Upper-Lower + Saved)
        tapScreen()
        assertEquals(AppTab.SCHEDULE, visitedTabs.last())
        composeRule.onNodeWithText("Tab Jadwal · Template & Tersimpan").assertIsDisplayed()

        // Step 3: Exercises tab
        tapScreen()
        assertEquals(AppTab.EXERCISES, visitedTabs.last())

        // Step 4: History tab
        tapScreen()
        assertEquals(AppTab.HISTORY, visitedTabs.last())

        // Step 5: Stats tab
        tapScreen()
        assertEquals(AppTab.STATS, visitedTabs.last())

        // Step 6: Settings finale
        tapScreen()
        assertEquals(AppTab.SETTINGS, visitedTabs.last())

        // Final tap returns Pulse back to Today tab and finishes tutorial
        tapScreen()
        assertEquals("Expected tutorial to return to Today tab on finish", AppTab.TODAY, visitedTabs.last())
        assertTrue("Expected tutorial onComplete to fire after final tap", completed)
        assertTrue("Expected soft chirps to play during tour", chirpsPlayed.contains("celebrate"))
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun pulseMascotTutorial_skipShowsPulseConfirmationAndSupportsResumeOrSkip() {
        val visitedTabs = mutableListOf<AppTab>()
        var completed = false

        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.MATERIAL_YOU,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                )
            ) {
                PulseMascotTutorialOverlay(
                    userName = "Raka",
                    baseMascot = MascotUiState(),
                    mascotEyeFlow = null,
                    startAtWelcomeLanguageStep = false,
                    onSelectLanguage = {},
                    onNavigateToStepTab = { visitedTabs.add(it) },
                    onPlayChirp = {},
                    onTapMascotFeedback = {},
                    onComplete = { completed = true }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pulse_tutorial_bubble_dock").assertIsDisplayed()

        // Advance to Schedule tab before testing skip return-to-Today
        composeRule.onNodeWithTag("pulse_tutorial_tap_area")
            .performTouchInput { click(Offset(14f, 14f)) }
        composeRule.waitForIdle()
        assertEquals(AppTab.SCHEDULE, visitedTabs.last())

        // Tap Skip -> Pulse shows confirmation bubble card
        composeRule.onNodeWithTag("pulse_tutorial_skip_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pulse_tutorial_skip_confirm_card").assertIsDisplayed()
        assertFalse(completed)

        // Resume tour returns to bubble dock
        composeRule.onNodeWithTag("pulse_tutorial_resume_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pulse_tutorial_bubble_dock").assertIsDisplayed()
        assertFalse(completed)

        // Confirm skip returns to Today tab and finishes tutorial
        composeRule.onNodeWithTag("pulse_tutorial_skip_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pulse_tutorial_confirm_skip_button").performClick()
        composeRule.waitForIdle()
        assertEquals(AppTab.TODAY, visitedTabs.last())
        assertTrue(completed)
    }

    @Test
    fun materialYouColorEngine_hsvRoundTripAndFriendlyNames() {
        val sampleColor = Color(0xFF00E5FF)
        val hsv = MaterialYouColorEngine.colorToHsv(sampleColor)
        assertEquals(186f, hsv[0], 2f)
        assertEquals(1f, hsv[1], 0.02f)
        assertEquals(1f, hsv[2], 0.02f)
        assertEquals("#00E5FF", MaterialYouColorEngine.colorToHex(Color.hsv(hsv[0], hsv[1], hsv[2])))

        val presetName = MaterialYouColorEngine.friendlyColorName(
            hex = "#C8FF2E",
            presets = GymModelHelpers.ACCENT_COLOR_PRESETS,
            lang = AppLanguage.ID
        )
        assertEquals("Hijau Limau", presetName)

        val customName = MaterialYouColorEngine.friendlyColorName(
            hex = "#4F46E5",
            presets = GymModelHelpers.ACCENT_COLOR_PRESETS,
            lang = AppLanguage.ID
        )
        assertFalse(customName.contains("#"))
        assertTrue(customName.contains("Kustom"))
    }

    @Test
    fun visualColorPicker_hidesHexCodesAndAppliesVisualAccentAndTint() {
        var appliedAccentHex: String? = null
        var appliedTintHex: String? = null

        composeRule.setContent {
            var activeMode by remember { mutableStateOf<VisualColorPickerMode?>(null) }
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.MATERIAL_YOU,
                    accentColorHex = "#C8FF2E",
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true)
                )
            ) {
                Box(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    AccentAndTintSettingsCard(
                        accentColorHex = appliedAccentHex ?: "#C8FF2E",
                        materialTintColorHex = appliedTintHex,
                        onSelectAccent = { appliedAccentHex = it },
                        onOpenAccentPicker = { activeMode = VisualColorPickerMode.ACCENT },
                        onOpenTintPicker = { activeMode = VisualColorPickerMode.SURFACE_TINT },
                        onSelectMaterialTint = { appliedTintHex = it }
                    )
                }

                val mode = activeMode
                if (mode != null) {
                    VisualColorPickerDialog(
                        mode = mode,
                        initialHex = if (mode == VisualColorPickerMode.ACCENT) "#C8FF2E" else "#1C1B22",
                        quickPresets = if (mode == VisualColorPickerMode.ACCENT) {
                            GymModelHelpers.ACCENT_COLOR_PRESETS
                        } else {
                            GymModelHelpers.MATERIAL_TINT_PRESETS
                        },
                        lang = AppLanguage.ID,
                        onApplyHex = { chosen ->
                            if (mode == VisualColorPickerMode.ACCENT) {
                                appliedAccentHex = chosen
                            } else {
                                appliedTintHex = chosen
                            }
                            activeMode = null
                        },
                        onDismiss = { activeMode = null }
                    )
                }
            }
        }

        composeRule.waitForIdle()
        // Zero raw HEX codes or "# Kustom" in settings UI
        composeRule.onNodeWithText("#C8FF2E").assertDoesNotExist()
        composeRule.onNodeWithText("# Kustom").assertDoesNotExist()
        composeRule.onNodeWithTag("accent_active_visual_badge").assertIsDisplayed()
        composeRule.onNodeWithText("Hijau Limau").assertIsDisplayed()

        // Open visual Accent Color Picker
        composeRule.onNodeWithTag("accent_pick_color_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("visual_color_picker_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("color_picker_sv_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("color_picker_hue_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("color_picker_live_preview").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("#RRGGBB").assertDoesNotExist()

        // Drag across hue spectrum bar & SV canvas visually, then Apply
        composeRule.onNodeWithTag("color_picker_hue_bar").performScrollTo().performTouchInput {
            click(Offset(width * 0.55f, height * 0.5f))
        }
        composeRule.onNodeWithTag("color_picker_sv_canvas").performScrollTo().performTouchInput {
            click(Offset(width * 0.78f, height * 0.25f))
        }
        composeRule.onNodeWithTag("color_picker_apply_button").performClick()
        composeRule.waitForIdle()
        assertNotNull(appliedAccentHex)

        // Open visual Material Tint picker and apply
        composeRule.onNodeWithTag("tint_pick_color_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("visual_color_picker_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("color_picker_apply_button").performClick()
        composeRule.waitForIdle()
        assertNotNull(appliedTintHex)
    }

    @Test
    fun pulseMascot_omitsQuickActionButtonsAndSupportsTapAndPetting() {
        var tappedCount = 0
        var pettedCount = 0
        val eyeFlow = MutableStateFlow(
            MascotEyeState(
                blinkProgress = 0.85f,
                glanceX = 1.6f,
                headTiltDeg = 4.2f,
                reactionKind = MascotReaction.COMBO_EXCITED,
                reactionTick = 1,
                isPetting = false,
                comboCount = 3
            )
        )

        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.AMOLED_STEALTH,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true)
                )
            ) {
                TodayMascot(
                    mascot = MascotUiState(),
                    eyeStateFlow = eyeFlow,
                    voiceEnabled = false,
                    onTapMascot = { tappedCount += 1 },
                    onPetMascot = { pettedCount += 1 },
                    onReplayVoice = {},
                    modifier = Modifier.testTag("today_mascot_card")
                )
            }
        }

        composeRule.waitForIdle()
        // Quick action pills (Hype, Tip, Pose) must be completely removed
        composeRule.onNodeWithTag("mascot_quick_hype").assertDoesNotExist()
        composeRule.onNodeWithTag("mascot_quick_tip").assertDoesNotExist()
        composeRule.onNodeWithTag("mascot_quick_pose").assertDoesNotExist()
        composeRule.onNodeWithText("Semangati").assertDoesNotExist()
        composeRule.onNodeWithText("Tips").assertDoesNotExist()
        composeRule.onNodeWithText("Gaya").assertDoesNotExist()

        composeRule.onNodeWithTag("today_mascot_card").performClick()
        assertEquals(1, tappedCount)

        composeRule.onNodeWithTag("today_mascot_card").performTouchInput { longClick() }
        composeRule.waitForIdle()
        assertEquals(1, pettedCount)
    }

    @Test
    fun pulseMascot_closedEyeStillnessAndDayNightAutoBehaviorRules() {
        // Every closed-eye pose & mood must lock glance & tilt off
        val closedPoses = listOf(
            TimePhasePose.SLEEP,
            TimePhasePose.ZEN,
            TimePhasePose.COZY,
            TimePhasePose.DREAM,
            TimePhasePose.TEA,
            TimePhasePose.SUNRISE,
            TimePhasePose.MUSIC,
            TimePhasePose.SWEAT,
            TimePhasePose.RECHARGE,
            TimePhasePose.YAWN
        )
        for (pose in closedPoses) {
            val mascot = MascotUiState(urgentMood = null, activeTimePose = pose)
            assertTrue("Expected $pose to count as closed-eye", GymViewModel.isMascotClosedEyeState(mascot, MascotEyeState()))
            assertTrue("Expected UI $pose to lock closed-eye stillness", isClosedEyeExpression(mascot, isPetting = false))
        }

        val closedMoods = listOf(
            MascotMood.REST,
            MascotMood.CLAP,
            MascotMood.CELEBRATE,
            MascotMood.MILESTONE
        )
        for (mood in closedMoods) {
            val mascot = MascotUiState(urgentMood = mood, activeTimePose = TimePhasePose.FLEX)
            assertTrue("Expected mood $mood to count as closed-eye", GymViewModel.isMascotClosedEyeState(mascot, MascotEyeState()))
            assertTrue("Expected UI mood $mood to lock closed-eye stillness", isClosedEyeExpression(mascot, isPetting = false))
        }

        // Open-eye daytime poses allow glance/tilt
        val openPoses = listOf(TimePhasePose.FLEX, TimePhasePose.BEAST, TimePhasePose.CURIOUS, TimePhasePose.COFFEE)
        for (pose in openPoses) {
            val mascot = MascotUiState(urgentMood = null, activeTimePose = pose)
            assertFalse("Expected $pose to allow open-eye glance", GymViewModel.isMascotClosedEyeState(mascot, MascotEyeState()))
            assertFalse("Expected UI $pose to allow open-eye glance", isClosedEyeExpression(mascot, isPetting = false))
            // Petting overrides any pose into closed-eye cozy state
            assertTrue(GymViewModel.isMascotClosedEyeState(mascot, MascotEyeState(isPetting = true)))
            assertTrue(isClosedEyeExpression(mascot, isPetting = true))
        }

        // Automatic Tip triggers only in Morning & Afternoon (never Night)
        assertTrue(GymViewModel.shouldTriggerAutoDaytimeTip(DayTimePhase.MORNING, null))
        assertTrue(GymViewModel.shouldTriggerAutoDaytimeTip(DayTimePhase.AFTERNOON, null))
        assertFalse(GymViewModel.shouldTriggerAutoDaytimeTip(DayTimePhase.NIGHT, null))
        assertFalse(GymViewModel.shouldTriggerAutoDaytimeTip(DayTimePhase.MORNING, MascotMood.TIMER_ACTIVE))

        // Nighttime sleep chat gap is much longer (rare) than daytime
        assertTrue(GymViewModel.mascotAutoChatIntervalMs(DayTimePhase.NIGHT) >= 240_000L)
        assertTrue(GymViewModel.mascotAutoChatIntervalMs(DayTimePhase.MORNING) < GymViewModel.mascotAutoChatIntervalMs(DayTimePhase.NIGHT))
    }

    @Test
    fun preferencesStore_persistsWorkoutFocusHudEnabled() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val store = PreferencesStore(context)
        store.setWorkoutFocusHudEnabled(false)
        assertFalse(store.state.value.workoutFocusHudEnabled)

        store.setWorkoutFocusHudEnabled(true)
        assertTrue(store.state.value.workoutFocusHudEnabled)

        val reloaded = PreferencesStore(context)
        assertTrue(reloaded.state.value.workoutFocusHudEnabled)

        store.setWorkoutFocusHudEnabled(false)
        assertFalse(PreferencesStore(context).state.value.workoutFocusHudEnabled)

        // Restore default Focus HUD enabled
        store.setWorkoutFocusHudEnabled(true)
        assertTrue(PreferencesStore(context).state.value.workoutFocusHudEnabled)
    }

    @Test
    fun gymFocusHudStage_switchesExercisesAdjustsMetricsAndControlsRestRing() {
        val restFlow = MutableStateFlow(RestTimerDisplayState())
        val timersFlow = MutableStateFlow(emptyMap<String, com.fathan.ironpulse.ui.viewmodel.ExerciseTimerUiState>())
        val cooldownFlow = MutableStateFlow(0)

        val entries = listOf(
            WorkoutLogEntry(
                exerciseId = "ex_bench",
                name = "Bench Press",
                muscleGroup = MuscleGroup.DADA,
                usesWeight = true,
                sets = listOf(
                    WorkoutSetLog(setNumber = 1, weightKg = 60.0, reps = 10, completed = false),
                    WorkoutSetLog(setNumber = 2, weightKg = 60.0, reps = 10, completed = false)
                )
            ),
            WorkoutLogEntry(
                exerciseId = "ex_plank",
                name = "Plank Hold",
                muscleGroup = MuscleGroup.CORE,
                trackingMode = com.fathan.ironpulse.model.ExerciseTrackingMode.TIMER,
                usesWeight = false,
                targetDurationSeconds = 45,
                sets = listOf(
                    WorkoutSetLog(setNumber = 1, weightKg = 0.0, reps = 1, durationSeconds = 45, completed = false)
                )
            )
        )
        val specs = listOf(
            com.fathan.ironpulse.model.ExerciseItem(
                id = "ex_bench",
                name = "Bench Press",
                muscleGroup = MuscleGroup.DADA,
                targetSets = 2,
                targetReps = "8-10",
                targetWeightKg = 60.0,
                restSeconds = 90,
                equipment = "Barbell",
                notes = "Kunci bahu ke belakang"
            ),
            com.fathan.ironpulse.model.ExerciseItem(
                id = "ex_plank",
                name = "Plank Hold",
                muscleGroup = MuscleGroup.CORE,
                equipment = "Bodyweight",
                targetSets = 1,
                targetReps = "45d",
                targetWeightKg = 0.0,
                restSeconds = 45,
                notes = "Pertahankan pinggul sejajar",
                trackingMode = com.fathan.ironpulse.model.ExerciseTrackingMode.TIMER,
                usesWeight = false,
                targetDurationSeconds = 45
            )
        )

        var activeIdx by mutableStateOf(0)
        var currentEntries by mutableStateOf(entries)
        var completedTriggerCount = 0
        val adjustDeltas = mutableListOf<Int>()
        var restToggledCount = 0
        var restSkippedCount = 0
        var restDismissed by mutableStateOf(false)

        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.AMOLED_STEALTH,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true)
                )
            ) {
                Box(modifier = Modifier.verticalScroll(rememberScrollState()).padding(12.dp)) {
                    val entry = currentEntries[activeIdx]
                    com.fathan.ironpulse.ui.screens.GymFocusHudStage(
                        index = activeIdx,
                        totalExercises = currentEntries.size,
                        entry = entry,
                        spec = specs[activeIdx],
                        notesExpanded = false,
                        onToggleNotes = {},
                        restBarDismissed = restDismissed,
                        restTimerFlow = restFlow,
                        exerciseTimersFlow = timersFlow,
                        cooldownSecondsFlow = cooldownFlow,
                        onPrevExercise = { if (activeIdx > 0) activeIdx -= 1 },
                        onNextExercise = { if (activeIdx < currentEntries.lastIndex) activeIdx += 1 },
                        onStartRest = { secs ->
                            restDismissed = false
                            restFlow.value = RestTimerDisplayState(
                                isActive = true,
                                remainingSeconds = secs,
                                totalSeconds = secs,
                                exerciseName = entry.name
                            )
                        },
                        onAdjustRest = { delta -> adjustDeltas.add(delta) },
                        onToggleRestPause = { restToggledCount += 1 },
                        onDismissRest = {
                            restDismissed = true
                            restSkippedCount += 1
                        },
                        onUndismissRest = { restDismissed = false },
                        onToggleSetComplete = { setNum ->
                            completedTriggerCount += 1
                            currentEntries = currentEntries.map { e ->
                                if (e.exerciseId == entry.exerciseId) {
                                    e.copy(sets = e.sets.map { s ->
                                        if (s.setNumber == setNum) s.copy(completed = !s.completed) else s
                                    })
                                } else e
                            }
                        },
                        onUpdateSetMetrics = { setNum, w, r ->
                            currentEntries = currentEntries.map { e ->
                                if (e.exerciseId == entry.exerciseId) {
                                    e.copy(sets = e.sets.map { s ->
                                        if (s.setNumber == setNum) s.copy(weightKg = w, reps = r) else s
                                    })
                                } else e
                            }
                        },
                        onUpdateSetDuration = { _, _ -> },
                        onToggleExerciseTimer = {},
                        onResetExerciseTimer = {},
                        onSelectExerciseTimerSet = {},
                        onChangeTimerDirection = {},
                        onSaveExerciseTimer = {},
                        onAddSet = {},
                        onRemoveSet = {},
                        allowRepAndDurationEdit = true,
                        secUnit = "d"
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("gym_focus_hud_stage").assertIsDisplayed()
        composeRule.onNodeWithTag("hud_exercise_title").assertIsDisplayed()
        composeRule.onNodeWithText("Bench Press").assertIsDisplayed()
        composeRule.onNodeWithTag("hud_summary_line").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("hud_notes_toggle").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("hud_rest_idle_strip").performScrollTo().assertIsDisplayed()

        // Adjust weight (+2.5 kg) and reps (+1) via giant steppers
        composeRule.onNodeWithTag("hud_weight_inc").performScrollTo().performClick()
        composeRule.onNodeWithTag("hud_reps_inc").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("62.5").assertIsDisplayed()
        composeRule.onNodeWithText("11").assertIsDisplayed()

        // Complete Set #1 via oversized full-width CTA
        composeRule.onNodeWithTag("hud_complete_set_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(1, completedTriggerCount)

        // Start Rest Timer via recommended preset pill (90d) -> large countdown ring appears with -15d / +15d
        composeRule.onNodeWithTag("hud_rest_preset_90").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hud_rest_ring_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("hud_rest_ring_visual").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("01:30").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("hud_rest_minus_15").performScrollTo().performClick()
        composeRule.onNodeWithTag("hud_rest_plus_15").performScrollTo().performClick()
        composeRule.onNodeWithTag("hud_rest_toggle").performScrollTo().performClick()
        assertEquals(listOf(-15, 15), adjustDeltas)
        assertEquals(1, restToggledCount)

        composeRule.onNodeWithTag("hud_rest_skip").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(1, restSkippedCount)
        composeRule.onNodeWithTag("hud_rest_idle_strip").performScrollTo().assertIsDisplayed()

        // Switch to Next Exercise (Plank Hold - Timer Mode) and verify timer clock + Prev back
        composeRule.onNodeWithTag("hud_next_exercise").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Plank Hold").assertIsDisplayed()
        composeRule.onNodeWithTag("hud_exercise_timer_clock").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("hud_prev_exercise").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Bench Press").assertIsDisplayed()
    }

    @Test
    fun frutigerAeroTheme_usesLightSchemeLocksBlueAccentAndShowsLockedBanner() {
        var resolvedIsLight = false
        var resolvedAccentLocked = false
        var resolvedAccent: Color? = null
        var resolvedOnSurface: Color? = null

        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.FRUTIGER_AERO,
                    accentColorHex = "#FF4D8D",
                    materialTintColorHex = "#24192E",
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true)
                )
            ) {
                val t = LocalIronPulseTokens.current
                resolvedIsLight = t.isLightTheme
                resolvedAccentLocked = t.accentLocked
                resolvedAccent = t.accentColor
                resolvedOnSurface = t.palette.onSurface

                Box(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    AccentAndTintSettingsCard(
                        accentColorHex = "#FF4D8D",
                        materialTintColorHex = "#24192E",
                        onSelectAccent = {},
                        onOpenAccentPicker = {},
                        onOpenTintPicker = {},
                        onSelectMaterialTint = {}
                    )
                }
            }
        }

        composeRule.waitForIdle()
        assertTrue("Frutiger Aero must use light theme tokens", resolvedIsLight)
        assertTrue("Frutiger Aero must lock accent customization", resolvedAccentLocked)
        assertEquals(
            "Frutiger Aero accent must stay permanently locked to Aero Sky Blue",
            Color(0xFF0099E5),
            resolvedAccent
        )
        assertEquals(
            "Frutiger Aero must use deep oceanic dark text on bright glass",
            Color(0xFF071E36),
            resolvedOnSurface
        )
        composeRule.onNodeWithTag("accent_locked_banner").assertIsDisplayed()
        composeRule.onNodeWithText("Palet Sky Glass Terkunci").assertIsDisplayed()
        composeRule.onNodeWithTag("accent_pick_color_button").assertDoesNotExist()
        composeRule.onNodeWithTag("tint_pick_color_button").assertDoesNotExist()
    }

    @Test
    fun allSixThemes_renderUniqueBrandLockupsEmblemsAndPhaseLogos() {
        var themeSetter: ((UiTheme) -> Unit)? = null
        var phaseSetter: ((DayTimePhase) -> Unit)? = null

        composeRule.setContent {
            var activeTheme by remember { mutableStateOf(UiTheme.MATERIAL_YOU) }
            var activePhase by remember { mutableStateOf(DayTimePhase.MORNING) }
            themeSetter = { activeTheme = it }
            phaseSetter = { activePhase = it }

            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = activeTheme,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true)
                ),
                timePhase = activePhase
            ) {
                val t = LocalIronPulseTokens.current
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ThemeBrandLockup(
                        theme = t.uiTheme,
                        accentColor = t.accentColor
                    )
                    PhaseLogoEmblem(timePhase = activePhase)
                }
            }
        }

        composeRule.waitForIdle()
        UiTheme.entries.forEach { theme ->
            composeRule.runOnUiThread { themeSetter?.invoke(theme) }
            DayTimePhase.entries.forEach { phase ->
                composeRule.runOnUiThread { phaseSetter?.invoke(phase) }
                composeRule.waitForIdle()
                composeRule.onNodeWithTag("theme_brand_lockup_${theme.wireValue}").assertIsDisplayed()
                composeRule.onNodeWithTag("theme_brand_emblem_${theme.wireValue}", useUnmergedTree = true).assertIsDisplayed()
                composeRule.onNodeWithTag("theme_brand_wordmark_${theme.wireValue}", useUnmergedTree = true).assertIsDisplayed()
                composeRule.onNodeWithTag("phase_emblem_${theme.wireValue}_${phase.name.lowercase(Locale.US)}").assertIsDisplayed()
            }
        }
    }

    @Test
    fun allSixOsThemes_provideUniqueBundledFontPacksAndBadges() {
        val packs = UiTheme.entries.map { resolveThemeFontPack(it) }
        val expectedCount = UiTheme.entries.size
        assertEquals(expectedCount, packs.size)
        assertEquals(
            "Every theme must have a unique bundled display/body font pair",
            expectedCount,
            packs.map { it.displayFont to it.bodyFont }.distinct().size
        )
        assertEquals(
            "Every theme must have a unique font display name",
            expectedCount,
            packs.map { it.fontDisplayName }.distinct().size
        )
        assertEquals(
            "Every theme must have a unique OS badge label",
            expectedCount,
            packs.map { it.osBadgeLabel }.distinct().size
        )
    }

    @Test
    fun allSixOsThemes_renderDistinctChromeBackdropsCustomIconsAndMascotOrbs() {
        var themeSetter: ((UiTheme) -> Unit)? = null
        val restFlow = MutableStateFlow(RestTimerDisplayState())

        composeRule.setContent {
            var activeTheme by remember { mutableStateOf(UiTheme.MATERIAL_YOU) }
            themeSetter = { activeTheme = it }

            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = activeTheme,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                ),
                timePhase = DayTimePhase.MORNING
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AmbientPhaseBackdrop()
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        IronPulseTopBar(
                            activeTab = AppTab.TODAY,
                            onLogoClick = {},
                            onOpenSettings = {},
                            onTestAlarm = {}
                        )
                        MascotOrbFace(
                            mascot = MascotUiState(),
                            size = 64.dp
                        )
                        IronPulseBottomNav(
                            activeTab = AppTab.TODAY,
                            restTimerFlow = restFlow,
                            onSelectTab = {}
                        )
                    }
                }
            }
        }

        composeRule.waitForIdle()
        UiTheme.entries.forEach { theme ->
            composeRule.runOnUiThread { themeSetter?.invoke(theme) }
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("os_backdrop_${theme.wireValue}").assertIsDisplayed()
            composeRule.onNodeWithTag("os_top_bar_${theme.wireValue}").assertIsDisplayed()
            composeRule.onNodeWithTag("topbar_settings_button").assertIsDisplayed()
            composeRule.onNodeWithTag("topbar_test_alarm_button").assertIsDisplayed()
            composeRule.onNodeWithContentDescription("Tentang Velolift").assertDoesNotExist()
            composeRule.onNodeWithTag("os_bottom_nav_${theme.wireValue}").assertIsDisplayed()
            composeRule.onNodeWithTag("mascot_orb_${theme.wireValue}", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithTag("themed_icon_${theme.wireValue}_settings", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithTag("themed_icon_${theme.wireValue}_today", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithTag("themed_icon_${theme.wireValue}_schedule", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithTag("themed_icon_${theme.wireValue}_history", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithTag("themed_icon_${theme.wireValue}_exercises", useUnmergedTree = true).assertIsDisplayed()
        }
    }

    @Test
    fun frutigerAeroAndAllThemes_exposeHighContrastSemanticTokensAndReadableLightAccents() {
        fun linearChannel(c: Float): Double {
            val d = c.toDouble()
            return if (d <= 0.03928) d / 12.92 else Math.pow((d + 0.055) / 1.055, 2.4)
        }
        fun wcagContrastOnAeroLight(color: Color): Double {
            val lumInk = 0.2126 * linearChannel(color.red) +
                0.7152 * linearChannel(color.green) +
                0.0722 * linearChannel(color.blue)
            val aeroGlass = Color(0xFFF5FBFF)
            val lumBg = 0.2126 * linearChannel(aeroGlass.red) +
                0.7152 * linearChannel(aeroGlass.green) +
                0.0722 * linearChannel(aeroGlass.blue)
            return (lumBg + 0.05) / (lumInk + 0.05)
        }

        // Bright neon accents must darken to WCAG AA (>= 4.6:1) on light Aero surfaces
        val limeLightInk = MaterialYouColorEngine.readableAccentOnLight(Color(0xFFC8FF2E))
        val cyanLightInk = MaterialYouColorEngine.readableAccentOnLight(Color(0xFF00E5FF))
        val limeRatio = wcagContrastOnAeroLight(limeLightInk)
        val cyanRatio = wcagContrastOnAeroLight(cyanLightInk)
        assertTrue("Expected lime ink WCAG contrast >= 4.6 on Aero light glass, was $limeRatio", limeRatio >= 4.6)
        assertTrue("Expected cyan ink WCAG contrast >= 4.6 on Aero light glass, was $cyanRatio", cyanRatio >= 4.6)

        var aeroAccentLocked = false
        var aeroAccentColor: Color? = null
        var aeroAccentTextColor: Color? = null
        var aeroWarningColor: Color? = null
        var aeroDangerColor: Color? = null
        var aeroSuccessColor: Color? = null
        var aeroDividerColor: Color? = null

        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.FRUTIGER_AERO,
                    accentColorHex = "#C8FF2E",
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                )
            ) {
                val t = LocalIronPulseTokens.current
                aeroAccentLocked = t.accentLocked
                aeroAccentColor = t.accentColor
                aeroAccentTextColor = t.accentTextColor
                aeroWarningColor = t.warningColor
                aeroDangerColor = t.dangerColor
                aeroSuccessColor = t.successColor
                aeroDividerColor = t.dividerColor
            }
        }

        composeRule.waitForIdle()
        assertTrue("Frutiger Aero accent must remain locked", aeroAccentLocked)
        assertEquals(Color(0xFF0099E5), aeroAccentColor)
        assertEquals(Color(0xFF005F9E), aeroAccentTextColor)
        assertEquals(Color(0xFFB45309), aeroWarningColor)
        assertEquals(Color(0xFFB91C1C), aeroDangerColor)
        assertEquals(Color(0xFF15803D), aeroSuccessColor)
        assertTrue(wcagContrastOnAeroLight(aeroAccentTextColor!!) >= 4.5)
        assertTrue(wcagContrastOnAeroLight(aeroWarningColor!!) >= 4.5)
        assertTrue(wcagContrastOnAeroLight(aeroDangerColor!!) >= 4.5)
        assertTrue(wcagContrastOnAeroLight(aeroSuccessColor!!) >= 4.5)
        assertNotNull(aeroDividerColor)
        assertTrue("Frutiger Aero divider must be tinted dark-sky, not white", aeroDividerColor!!.red < 0.2f)
    }

    @Test
    fun frutigerAeroNightPhase_switchesToSoftTwilightDarkAeroAndSyncsPreviewStrip() {
        fun linearChannel(c: Float): Double {
            val d = c.toDouble()
            return if (d <= 0.03928) d / 12.92 else Math.pow((d + 0.055) / 1.055, 2.4)
        }
        fun wcagContrastOnTwilightAeroGlass(foreground: Color): Double {
            val lumFg = 0.2126 * linearChannel(foreground.red) +
                0.7152 * linearChannel(foreground.green) +
                0.0722 * linearChannel(foreground.blue)
            val darkAeroGlass = Color(0xFF183259)
            val lumBg = 0.2126 * linearChannel(darkAeroGlass.red) +
                0.7152 * linearChannel(darkAeroGlass.green) +
                0.0722 * linearChannel(darkAeroGlass.blue)
            val lighter = maxOf(lumFg, lumBg)
            val darker = minOf(lumFg, lumBg)
            return (lighter + 0.05) / (darker + 0.05)
        }

        val restFlow = MutableStateFlow(RestTimerDisplayState())
        var isLightTheme = true
        var isAeroNight = false
        var accentLocked = false
        var accentColor: Color? = null
        var onSurfaceColor: Color? = null
        var accentTextColor: Color? = null
        var canvasBg: Color? = null
        val selectedModes = mutableListOf<DayTimeMode>()

        composeRule.setContent {
            var activeMode by remember { mutableStateOf(DayTimeMode.AUTO) }
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.FRUTIGER_AERO,
                    accentColorHex = "#C8FF2E",
                    lang = AppLanguage.ID,
                    todayThemeMode = activeMode,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                ),
                timePhase = DayTimePhase.NIGHT
            ) {
                val t = LocalIronPulseTokens.current
                isLightTheme = t.isLightTheme
                isAeroNight = t.isAeroNight
                accentLocked = t.accentLocked
                accentColor = t.accentColor
                onSurfaceColor = t.palette.onSurface
                accentTextColor = t.accentTextColor
                canvasBg = t.canvasBg

                Box(modifier = Modifier.fillMaxSize()) {
                    AmbientPhaseBackdrop()
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IronPulseTopBar(
                            activeTab = AppTab.SETTINGS,
                            onLogoClick = {},
                            onOpenSettings = {},
                            onTestAlarm = {}
                        )
                        ThemeBrandLockup(theme = UiTheme.FRUTIGER_AERO, accentColor = t.accentColor)
                        AccentAndTintSettingsCard(
                            accentColorHex = "#0099E5",
                            materialTintColorHex = null,
                            onSelectAccent = {},
                            onOpenAccentPicker = {},
                            onOpenTintPicker = {},
                            onSelectMaterialTint = {},
                            selectedDayTimeMode = activeMode,
                            onSelectDayTimeMode = { mode ->
                                activeMode = mode
                                selectedModes.add(mode)
                            }
                        )
                        IronPulseBottomNav(
                            activeTab = AppTab.SETTINGS,
                            restTimerFlow = restFlow,
                            onSelectTab = {}
                        )
                    }
                }
            }
        }

        composeRule.waitForIdle()
        assertFalse("Frutiger Aero Night must switch off light theme flag", isLightTheme)
        assertTrue("Frutiger Aero Night must activate isAeroNight", isAeroNight)
        assertTrue("Frutiger Aero Night must keep accent permanently locked", accentLocked)
        assertEquals(Color(0xFF0099E5), accentColor)
        assertEquals(Color(0xFFF0F8FF), onSurfaceColor)
        assertEquals(Color(0xFF7DD3FC), accentTextColor)
        assertEquals(Color(0xFF162A52), canvasBg)
        assertTrue(
            "Ice-white onSurface must exceed WCAG AA on twilight Aero glass",
            wcagContrastOnTwilightAeroGlass(onSurfaceColor!!) >= 4.5
        )
        assertTrue(
            "Sky-blue accentTextColor must exceed WCAG AA on twilight Aero glass",
            wcagContrastOnTwilightAeroGlass(accentTextColor!!) >= 4.5
        )

        composeRule.onNodeWithTag("os_backdrop_frutiger-aero").assertIsDisplayed()
        composeRule.onNodeWithTag("accent_locked_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("aero_phase_preview_strip").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Senja Malam").assertIsDisplayed()

        composeRule.onNodeWithTag("aero_phase_btn_night").performScrollTo().performClick()
        composeRule.onNodeWithTag("aero_phase_btn_day").performScrollTo().performClick()
        composeRule.onNodeWithTag("aero_phase_btn_auto").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals(
            listOf(DayTimeMode.NIGHT, DayTimeMode.AFTERNOON, DayTimeMode.AUTO),
            selectedModes
        )
    }

    @Test
    fun pulseMascot_allSixThemesHaveDistinctHarmoniousPalettesAcrossDayPhases() {
        var themeSetter: ((UiTheme) -> Unit)? = null
        var phaseSetter: ((DayTimePhase) -> Unit)? = null
        val capturedPalettes = linkedMapOf<Pair<UiTheme, DayTimePhase>, List<Color>>()

        composeRule.setContent {
            var activeTheme by remember { mutableStateOf(UiTheme.MATERIAL_YOU) }
            var activePhase by remember { mutableStateOf(DayTimePhase.MORNING) }
            themeSetter = { activeTheme = it }
            phaseSetter = { activePhase = it }

            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = activeTheme,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                ),
                timePhase = activePhase
            ) {
                val tokens = LocalIronPulseTokens.current
                val orbPalette = resolveMascotOrbPalette(
                    theme = tokens.uiTheme,
                    phase = tokens.timePhase,
                    accentColor = tokens.accentColor,
                    palette = tokens.palette,
                    isLightTheme = tokens.isLightTheme
                )
                capturedPalettes[activeTheme to activePhase] = listOf(
                    orbPalette.coreStart,
                    orbPalette.coreEnd,
                    orbPalette.lowerBounce,
                    orbPalette.haloPrimary,
                    orbPalette.expressionAccent
                )

                Box(modifier = Modifier.padding(16.dp)) {
                    MascotOrbFace(
                        mascot = MascotUiState(),
                        size = 72.dp
                    )
                }
            }
        }

        composeRule.waitForIdle()
        UiTheme.entries.forEach { theme ->
            composeRule.runOnUiThread { themeSetter?.invoke(theme) }
            DayTimePhase.entries.forEach { phase ->
                composeRule.runOnUiThread { phaseSetter?.invoke(phase) }
                composeRule.waitForIdle()
                composeRule.onNodeWithTag("mascot_orb_${theme.wireValue}", useUnmergedTree = true)
                    .assertIsDisplayed()
            }
        }

        // Every one of the 6 OS themes must adapt Pulse's palette distinctly across Morning, Afternoon, and Night
        UiTheme.entries.forEach { theme ->
            val morning = capturedPalettes[theme to DayTimePhase.MORNING]
            val afternoon = capturedPalettes[theme to DayTimePhase.AFTERNOON]
            val night = capturedPalettes[theme to DayTimePhase.NIGHT]
            assertNotNull("Missing morning mascot palette for $theme", morning)
            assertNotNull("Missing afternoon mascot palette for $theme", afternoon)
            assertNotNull("Missing night mascot palette for $theme", night)
            assertEquals(
                "Theme $theme must produce 3 distinct harmonious Pulse palettes for Morning, Afternoon, and Night",
                3,
                setOf(morning, afternoon, night).size
            )
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun todayScreen_elevatesStartWorkoutCtaAboveRestTimerAndMascotAcrossAllThemes() {
        val defaultSchedules = GymPresets.createDefaultSchedules("u_today").toMutableMap()
        val mondayExercises = GymPresets.createDefaultSchedules("u_today")[DayKey.MON]?.exercises ?: emptyList()
        val activeDay = DayKey.MON
        val activeSched = (defaultSchedules[activeDay] ?: return).copy(
            isGymDay = true,
            focusTitle = "Push Day",
            exercises = mondayExercises.ifEmpty {
                listOf(
                    com.fathan.ironpulse.model.ExerciseItem(
                        id = "ex_bench",
                        name = "Barbell Bench Press",
                        muscleGroup = MuscleGroup.DADA,
                        equipment = "Barbell",
                        targetSets = 3,
                        targetReps = "10",
                        targetWeightKg = 60.0,
                        restSeconds = 90,
                        notes = ""
                    )
                )
            }
        )
        defaultSchedules[activeDay] = activeSched
        val entries = activeSched.exercises.map { ex ->
            WorkoutLogEntry(
                exerciseId = ex.id,
                name = ex.name,
                muscleGroup = ex.muscleGroup,
                sets = listOf(WorkoutSetLog(setNumber = 1, weightKg = 60.0, reps = 10, completed = false))
            )
        }
        val uiState = IronPulseUiState(
            authReady = true,
            userUid = "u_today",
            dataLoading = false,
            historyLoading = false,
            schedules = defaultSchedules,
            todayDayKey = activeDay,
            effectiveTodayEntries = entries
        )
        val clockFlow = MutableStateFlow(1_730_000_000L)
        val restFlow = MutableStateFlow(RestTimerDisplayState())
        val eyeFlow = MutableStateFlow(MascotEyeState())
        var themeSetter: ((UiTheme) -> Unit)? = null
        var openWorkoutCalls = 0

        val listState = androidx.compose.foundation.lazy.LazyListState()

        composeRule.setContent {
            var activeTheme by remember { mutableStateOf(UiTheme.MATERIAL_YOU) }
            themeSetter = { activeTheme = it }
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = activeTheme,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                )
            ) {
                CompositionLocalProvider(LocalTabActive provides true) {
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
            }
        }

        composeRule.waitForIdle()
        UiTheme.entries.forEach { theme ->
            composeRule.runOnUiThread { themeSetter?.invoke(theme) }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("start_workout_cta").assertIsDisplayed()
            val visibleKeys = listState.layoutInfo.visibleItemsInfo.map { it.key }
            assertEquals("hero_banner", visibleKeys.getOrNull(0))
            assertEquals("bento_focus_row", visibleKeys.getOrNull(1))
            assertEquals("start_workout_cta", visibleKeys.getOrNull(2))
            val heroItem = listState.layoutInfo.visibleItemsInfo[0]
            val focusItem = listState.layoutInfo.visibleItemsInfo[1]
            val ctaItem = listState.layoutInfo.visibleItemsInfo[2]
            assertTrue(
                "Expected Hero (${heroItem.offset}) above Bento Focus (${focusItem.offset}) in $theme",
                heroItem.offset < focusItem.offset
            )
            assertTrue(
                "Expected Bento Focus (${focusItem.offset}) above Start Workout CTA (${ctaItem.offset}) in $theme",
                focusItem.offset < ctaItem.offset
            )
            composeRule.onNodeWithTag("today_list")
                .performScrollToNode(hasTestTag("today_mascot_card"))
            composeRule.onNodeWithTag("today_mascot_card").assertIsDisplayed()
            composeRule.onNodeWithTag("today_list")
                .performScrollToNode(hasTestTag("today_rest_timer_card"))
            composeRule.onNodeWithTag("today_rest_timer_card").assertIsDisplayed()
            composeRule.runOnUiThread { listState.requestScrollToItem(0) }
            composeRule.waitForIdle()
        }

        composeRule.onNodeWithTag("start_workout_cta").performClick()
        assertEquals(1, openWorkoutCalls)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun todayScreen_completedSetsSwitchesCtaToCalmTonalAndDisablesSheen() {
        val defaultSchedules = GymPresets.createDefaultSchedules("u_today_done").toMutableMap()
        val mondayExercises = GymPresets.createDefaultSchedules("u_today_done")[DayKey.MON]?.exercises ?: emptyList()
        val activeDay = DayKey.MON
        val activeSched = (defaultSchedules[activeDay] ?: return).copy(
            isGymDay = true,
            focusTitle = "Push Day",
            exercises = mondayExercises.ifEmpty {
                listOf(
                    com.fathan.ironpulse.model.ExerciseItem(
                        id = "ex_bench",
                        name = "Barbell Bench Press",
                        muscleGroup = MuscleGroup.DADA,
                        equipment = "Barbell",
                        targetSets = 1,
                        targetReps = "10",
                        targetWeightKg = 60.0,
                        restSeconds = 90,
                        notes = ""
                    )
                )
            }
        )
        defaultSchedules[activeDay] = activeSched
        val completedEntries = activeSched.exercises.map { ex ->
            WorkoutLogEntry(
                exerciseId = ex.id,
                name = ex.name,
                muscleGroup = ex.muscleGroup,
                sets = listOf(WorkoutSetLog(setNumber = 1, weightKg = 60.0, reps = 10, completed = true))
            )
        }
        val uiState = IronPulseUiState(
            authReady = true,
            userUid = "u_today_done",
            dataLoading = false,
            historyLoading = false,
            schedules = defaultSchedules,
            todayDayKey = activeDay,
            effectiveTodayEntries = completedEntries
        )
        val clockFlow = MutableStateFlow(1_730_000_000L)
        val restFlow = MutableStateFlow(RestTimerDisplayState())
        val eyeFlow = MutableStateFlow(MascotEyeState())
        var openWorkoutCalls = 0
        val listState = androidx.compose.foundation.lazy.LazyListState()

        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.MATERIAL_YOU,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = false, staticMascot = true)
                )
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
                        onOpenWorkout = { openWorkoutCalls += 1 },
                        onOpenSchedule = {},
                        onOpenExercisesForDay = {}
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("start_workout_cta").assertIsDisplayed()
        composeRule.onNode(
            hasText("Semua set hari ini selesai") and hasAnyAncestor(hasTestTag("start_workout_cta")),
            useUnmergedTree = true
        ).assertIsDisplayed()
        composeRule.onNode(
            hasText("Catat set, beban & repetisi"),
            useUnmergedTree = true
        ).assertDoesNotExist()

        composeRule.onNodeWithTag("start_workout_cta").performClick()
        assertEquals(1, openWorkoutCalls)
    }

    @Test
    fun preferencesStore_keepScreenOnWorkoutDefaultsTrueAndPersistsToggle() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val store = PreferencesStore(context)
        assertTrue(store.state.value.keepScreenOnWorkout)

        store.setKeepScreenOnWorkout(false)
        assertFalse(store.state.value.keepScreenOnWorkout)
        assertFalse(PreferencesStore(context).state.value.keepScreenOnWorkout)

        store.setKeepScreenOnWorkout(true)
        assertTrue(PreferencesStore(context).state.value.keepScreenOnWorkout)
    }

    @Test
    fun themedDialogs_composeCleanlyAcrossAllSixThemes() {
        var themeSetter: ((UiTheme) -> Unit)? = null
        var showConfirm by mutableStateOf(true)
        var showSave by mutableStateOf(false)

        composeRule.setContent {
            var activeTheme by remember { mutableStateOf(UiTheme.MATERIAL_YOU) }
            themeSetter = { activeTheme = it }
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = activeTheme,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                )
            ) {
                if (showConfirm) {
                    ConfirmDeleteDialog(
                        title = "Hapus Gerakan?",
                        message = "Konfirmasi penghapusan gerakan.",
                        confirmLabel = "Hapus",
                        cancelLabel = "Batal",
                        onConfirm = {},
                        onDismiss = {}
                    )
                }
                if (showSave) {
                    SaveCustomScheduleDialog(
                        initialName = "",
                        isRename = false,
                        onDismiss = {},
                        onConfirm = {}
                    )
                }
            }
        }

        composeRule.waitForIdle()
        UiTheme.entries.forEach { theme ->
            composeRule.runOnUiThread { themeSetter?.invoke(theme) }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("confirm_delete_dialog").assertIsDisplayed()
        }

        composeRule.runOnUiThread {
            showConfirm = false
            showSave = true
        }
        composeRule.waitForIdle()
        UiTheme.entries.forEach { theme ->
            composeRule.runOnUiThread { themeSetter?.invoke(theme) }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("save_custom_schedule_dialog").assertIsDisplayed()
        }
    }

    @Test
    fun workoutSessionSummaryCard_rendersStatsAndActionsAcrossAllThemes() {
        var themeSetter: ((UiTheme) -> Unit)? = null
        var historyClicks = 0
        var todayClicks = 0

        composeRule.setContent {
            var activeTheme by remember { mutableStateOf(UiTheme.MATERIAL_YOU) }
            themeSetter = { activeTheme = it }
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = activeTheme,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                )
            ) {
                WorkoutSessionSummaryCard(
                    focusTitle = "Push Day · Dada & Bahu",
                    doneExercises = 4,
                    totalExercises = 4,
                    completedSets = 12,
                    totalVolumeKg = 3450.0,
                    totalTimedSeconds = 0,
                    onOpenHistory = { historyClicks += 1 },
                    onBackToToday = { todayClicks += 1 }
                )
            }
        }

        composeRule.waitForIdle()
        UiTheme.entries.forEach { theme ->
            composeRule.runOnUiThread { themeSetter?.invoke(theme) }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("workout_session_summary_card").assertIsDisplayed()
            composeRule.onNodeWithText("SESI SELESAI!").assertIsDisplayed()
            composeRule.onNodeWithText("3450 kg").assertIsDisplayed()
        }

        composeRule.onNodeWithTag("summary_open_history_button").performClick()
        composeRule.onNodeWithTag("summary_back_today_button").performClick()
        assertEquals(1, historyClicks)
        assertEquals(1, todayClicks)
    }

    @Test
    fun amoledStealthDefault_usesTruePitchBlackCanvasWithHighContrastObsidianSurfaces() {
        fun linearChannel(c: Float): Double {
            val d = c.toDouble()
            return if (d <= 0.03928) d / 12.92 else Math.pow((d + 0.055) / 1.055, 2.4)
        }
        fun wcagContrast(foreground: Color, background: Color): Double {
            val lumFg = 0.2126 * linearChannel(foreground.red) +
                0.7152 * linearChannel(foreground.green) +
                0.0722 * linearChannel(foreground.blue)
            val lumBg = 0.2126 * linearChannel(background.red) +
                0.7152 * linearChannel(background.green) +
                0.0722 * linearChannel(background.blue)
            val lighter = maxOf(lumFg, lumBg)
            val darker = minOf(lumFg, lumBg)
            return (lighter + 0.05) / (darker + 0.05)
        }

        val restFlow = MutableStateFlow(RestTimerDisplayState())
        var phaseSetter: ((DayTimePhase) -> Unit)? = null
        var isLightTheme = true
        var accentLocked = true
        var accentColor: Color? = null
        var onSurfaceColor: Color? = null
        var accentTextColor: Color? = null
        var canvasBg: Color? = null
        var cardSurface: Color? = null
        var buttonHasGloss = true
        var surfaceBorderColor: Color? = null

        composeRule.setContent {
            var activePhase by remember { mutableStateOf(DayTimePhase.MORNING) }
            phaseSetter = { activePhase = it }
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.AMOLED_STEALTH,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                ),
                timePhase = activePhase
            ) {
                val t = LocalIronPulseTokens.current
                isLightTheme = t.isLightTheme
                accentLocked = t.accentLocked
                accentColor = t.accentColor
                onSurfaceColor = t.palette.onSurface
                accentTextColor = t.accentTextColor
                canvasBg = t.canvasBg
                cardSurface = t.palette.surface
                buttonHasGloss = t.buttonHasGloss
                surfaceBorderColor = t.surfaceBorderColor

                Box(modifier = Modifier.fillMaxSize()) {
                    AmbientPhaseBackdrop()
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IronPulseTopBar(
                            activeTab = AppTab.SETTINGS,
                            onLogoClick = {},
                            onOpenSettings = {},
                            onTestAlarm = {}
                        )
                        ThemeBrandLockup(theme = UiTheme.AMOLED_STEALTH, accentColor = t.accentColor)
                        AccentAndTintSettingsCard(
                            accentColorHex = t.accentColor.let { MaterialYouColorEngine.colorToHex(it) },
                            materialTintColorHex = null,
                            onSelectAccent = {},
                            onOpenAccentPicker = {},
                            onOpenTintPicker = {},
                            onSelectMaterialTint = {}
                        )
                        IronPulseBottomNav(
                            activeTab = AppTab.SETTINGS,
                            restTimerFlow = restFlow,
                            onSelectTab = {}
                        )
                    }
                }
            }
        }

        DayTimePhase.entries.forEach { phase ->
            composeRule.runOnUiThread { phaseSetter?.invoke(phase) }
            composeRule.waitForIdle()
            assertFalse("AMOLED Stealth must stay pitch-dark across phases", isLightTheme)
            assertFalse("AMOLED Stealth must allow custom accent colors", accentLocked)
            assertFalse("AMOLED Stealth must avoid Aero gloss", buttonHasGloss)
            assertEquals(Color(0xFF000000), canvasBg)
            assertNotNull(surfaceBorderColor)
            assertTrue(wcagContrast(onSurfaceColor!!, cardSurface!!) >= 7.0)
            assertTrue(wcagContrast(accentTextColor!!, cardSurface!!) >= 4.5)
            composeRule.onNodeWithTag("os_backdrop_amoled-stealth").assertIsDisplayed()
            assertNotNull(accentColor)
        }
    }

    @Test
    fun clockCardTopRightOrb_rendersAndAdaptsPalettesAcrossAllDayPhasesAndThemes() {
        var themeSetter: ((UiTheme) -> Unit)? = null
        var phaseSetter: ((DayTimePhase) -> Unit)? = null
        val capturedOrbs = linkedMapOf<Pair<UiTheme, DayTimePhase>, ClockCornerOrbPalette>()

        composeRule.setContent {
            var activeTheme by remember { mutableStateOf(UiTheme.MATERIAL_YOU) }
            var activePhase by remember { mutableStateOf(DayTimePhase.MORNING) }
            themeSetter = { activeTheme = it }
            phaseSetter = { activePhase = it }

            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = activeTheme,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = false, noAmbientGlow = false)
                ),
                timePhase = activePhase
            ) {
                val t = LocalIronPulseTokens.current
                capturedOrbs[activeTheme to activePhase] = resolveClockCornerOrbPalette(t)

                CompositionLocalProvider(LocalTabActive provides true) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        HeroAnimatedAtmosphereLayer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(0.dp)
                                .matchParentSize(),
                            noAnim = false
                        )
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("14:32:08")
                        }
                    }
                }
            }
        }

        composeRule.waitForIdle()
        UiTheme.entries.forEach { theme ->
            composeRule.runOnUiThread { themeSetter?.invoke(theme) }
            DayTimePhase.entries.forEach { phase ->
                composeRule.runOnUiThread { phaseSetter?.invoke(phase) }
                composeRule.waitForIdle()
                composeRule.onNodeWithTag("hero_atmosphere_layer").assertIsDisplayed()
                when (phase) {
                    DayTimePhase.MORNING -> {
                        composeRule.onNodeWithTag("hero_atmosphere_morning", useUnmergedTree = true).assertIsDisplayed()
                        composeRule.onNodeWithTag("hero_atmosphere_afternoon_sunrays", useUnmergedTree = true).assertDoesNotExist()
                        composeRule.onNodeWithTag("hero_atmosphere_night_pulse", useUnmergedTree = true).assertDoesNotExist()
                    }
                    DayTimePhase.AFTERNOON -> {
                        composeRule.onNodeWithTag("hero_atmosphere_afternoon_sunrays", useUnmergedTree = true).assertIsDisplayed()
                        composeRule.onNodeWithTag("hero_atmosphere_morning", useUnmergedTree = true).assertDoesNotExist()
                        composeRule.onNodeWithTag("hero_atmosphere_night_pulse", useUnmergedTree = true).assertDoesNotExist()
                    }
                    DayTimePhase.NIGHT -> {
                        composeRule.onNodeWithTag("hero_atmosphere_night_pulse", useUnmergedTree = true).assertIsDisplayed()
                        composeRule.onNodeWithTag("hero_atmosphere_morning", useUnmergedTree = true).assertDoesNotExist()
                        composeRule.onNodeWithTag("hero_atmosphere_afternoon_sunrays", useUnmergedTree = true).assertDoesNotExist()
                    }
                }
            }
        }

        UiTheme.entries.forEach { theme ->
            val morning = capturedOrbs[theme to DayTimePhase.MORNING]
            val afternoon = capturedOrbs[theme to DayTimePhase.AFTERNOON]
            val night = capturedOrbs[theme to DayTimePhase.NIGHT]
            assertNotNull("Missing morning orb palette for $theme", morning)
            assertNotNull("Missing afternoon orb palette for $theme", afternoon)
            assertNotNull("Missing night orb palette for $theme", night)
            assertEquals(
                "Clock card top-right orb must produce 3 distinct phase palettes for $theme",
                3,
                setOf(morning, afternoon, night).size
            )
            listOf(morning!!, afternoon!!, night!!).forEach { orb ->
                assertTrue(
                    "Expected soft 30-35% core alpha in $theme, was ${orb.orbCoreCenter.alpha}",
                    orb.orbCoreCenter.alpha in 0.30f..0.38f
                )
            }
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun settingsHub_rendersOrderedVerticalListAndNavigatesToAboutSubpageWithBack() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (com.google.firebase.FirebaseApp.getApps(context).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(context)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(context)
            )[GymViewModel::class.java]
            val uiState = IronPulseUiState(
                authReady = true,
                userUid = "u_settings",
                userDisplayName = "Fathan",
                userEmail = "fathan@ironpulse.app",
                appPrefs = AppPreferences(
                    uiTheme = UiTheme.AMOLED_STEALTH,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                )
            )
            var hubBackCalls = 0

            composeRule.setContent {
                IronPulseTheme(prefs = uiState.appPrefs) {
                    CompositionLocalProvider(LocalTabActive provides true) {
                        SettingsScreen(
                            state = uiState,
                            viewModel = viewModel,
                            contentPadding = PaddingValues(0.dp),
                            onBack = { hubBackCalls += 1 },
                            onRequestNotificationPermission = {},
                            onOpenExactAlarmSettings = {},
                            onPickCustomRingtone = {}
                        )
                    }
                }
            }

            composeRule.waitForIdle()
            // Verify exact category order in top-to-bottom hub list
            assertEquals(
                listOf(
                    SettingsCategory.PROFILE,
                    SettingsCategory.THEME,
                    SettingsCategory.CONFIGURATION,
                    SettingsCategory.ALARM,
                    SettingsCategory.SYSTEM,
                    SettingsCategory.ABOUT
                ),
                SettingsCategory.entries
            )
            SettingsCategory.entries.forEach { cat ->
                composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag(cat.testTag))
                composeRule.onNodeWithTag(cat.testTag).assertIsDisplayed()
            }

            // Open About full sub-page inside Settings
            composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag(SettingsCategory.ABOUT.testTag))
            composeRule.onNodeWithTag(SettingsCategory.ABOUT.testTag).performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithText("About Velolift").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText("v${installedVersionName()}").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText("Fathan, and Artificial intelligence").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText("fathan.").performScrollTo().assertIsDisplayed()

            // Press subpage Back button -> returns to 6-item vertical hub list
            composeRule.onNodeWithTag("settings_subpage_back_button").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag(SettingsCategory.PROFILE.testTag))
            composeRule.onNodeWithTag(SettingsCategory.PROFILE.testTag).assertIsDisplayed()
            composeRule.onNodeWithTag("settings_hub_back_button").performClick()
            assertEquals(1, hubBackCalls)
        } finally {
            vmStore.clear()
        }
    }

    @Test
    fun uiTheme_exclusiveSplitAndVisualOnlyDescriptionsHaveNoTechnicalJargon() {
        val standard = UiTheme.entries.filter { !it.isExclusive }
        val exclusive = UiTheme.entries.filter { it.isExclusive }

        assertEquals(
            listOf(UiTheme.AMOLED_STEALTH, UiTheme.MATERIAL_YOU, UiTheme.STUDIO_SLATE),
            standard
        )
        assertEquals(
            listOf(UiTheme.FRUTIGER_AERO, UiTheme.GTA_VI, UiTheme.CHRISTMAS_PINE, UiTheme.GALAXY),
            exclusive
        )

        val bannedTokens = listOf("120 fps", "shader", "gtk4", "baterai", "battery", "terkunci", "locked", "ringan", "lightweight", "mikro-dot")
        UiTheme.entries.forEach { theme ->
            assertTrue("subtitleId blank for $theme", theme.subtitleId.isNotBlank())
            assertTrue("subtitleEn blank for $theme", theme.subtitleEn.isNotBlank())
            val combined = "${theme.subtitleId} ${theme.subtitleEn}".lowercase(Locale.ROOT)
            bannedTokens.forEach { token ->
                assertFalse("Theme $theme description must not contain '$token': $combined", combined.contains(token))
            }
        }
    }

    @Test
    fun frutigerAeroTheme_locksSkyAndTwilightPaletteAndPreservesSavedCustomColors() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val store = PreferencesStore(context)
        store.resetThemeCustomization()
        store.setUiTheme(UiTheme.MATERIAL_YOU)
        store.setAccentColor("#FF4D8D")
        store.setMaterialTintColor("#112922")

        // Switching to Frutiger Aero and back must NOT clobber the user's saved custom colors
        store.setUiTheme(UiTheme.FRUTIGER_AERO)
        assertEquals(UiTheme.FRUTIGER_AERO, store.state.value.uiTheme)
        assertEquals("#FF4D8D", store.state.value.accentColorHex)
        assertEquals("#112922", store.state.value.materialTintColorHex)

        store.setUiTheme(UiTheme.AMOLED_STEALTH)
        assertEquals("#FF4D8D", store.state.value.accentColorHex)
        assertEquals("#112922", store.state.value.materialTintColorHex)
        store.resetThemeCustomization()

        var resolvedAccentLocked = false
        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.FRUTIGER_AERO,
                    accentColorHex = "#FF4D8D",
                    materialTintColorHex = "#112922",
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true)
                )
            ) {
                val t = LocalIronPulseTokens.current
                resolvedAccentLocked = t.accentLocked

                Box(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    AccentAndTintSettingsCard(
                        accentColorHex = "#FF4D8D",
                        materialTintColorHex = "#112922",
                        onSelectAccent = {},
                        onOpenAccentPicker = {},
                        onOpenTintPicker = {},
                        onSelectMaterialTint = {}
                    )
                }
            }
        }

        composeRule.waitForIdle()
        assertTrue("Frutiger Aero must lock accent & tint customization", resolvedAccentLocked)
        composeRule.onNodeWithTag("accent_locked_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("aero_phase_preview_strip").assertIsDisplayed()
        composeRule.onNodeWithTag("accent_pick_color_button").assertDoesNotExist()
        composeRule.onNodeWithTag("tint_pick_color_button").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun settingsThemeSubpage_groupsStandardAndExclusiveThemesWithoutPerCardBadges() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (com.google.firebase.FirebaseApp.getApps(context).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(context)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(context)
            )[GymViewModel::class.java]
            val uiState = IronPulseUiState(
                authReady = true,
                userUid = "u_theme_groups",
                appPrefs = AppPreferences(
                    uiTheme = UiTheme.MATERIAL_YOU,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                )
            )

            composeRule.setContent {
                IronPulseTheme(prefs = uiState.appPrefs) {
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

            composeRule.waitForIdle()
            composeRule.onNodeWithTag(SettingsCategory.THEME.testTag).performClick()
            composeRule.waitForIdle()

            // Both groups rendered cleanly inside ThemesGridCard on modern phone viewport
            composeRule.onNodeWithTag("themes_group_standard").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText("Tema Standar").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("theme_card_amoled-stealth").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("theme_card_material-you").performScrollTo().assertIsDisplayed()

            composeRule.onNodeWithTag("themes_group_exclusive").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText("Tema Eksklusif").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("theme_card_frutiger-aero").performScrollTo().assertIsDisplayed()

            // Ensure separation is by group ONLY (no extra "Eksklusif" pills on individual cards)
            composeRule.onAllNodesWithText("Eksklusif").fetchSemanticsNodes().let { nodes ->
                assertEquals(0, nodes.size)
            }
        } finally {
            vmStore.clear()
        }
    }

    @Test
    fun frutigerAeroTheme_rendersGlossyButtonsTonalControlsAndSubtleCardsCleanly() {
        var phaseSetter: ((DayTimePhase) -> Unit)? = null
        var primaryClicks = 0
        var secondaryClicks = 0
        var tonalClicks = 0
        var buttonHasGloss = false

        composeRule.setContent {
            var activePhase by remember { mutableStateOf(DayTimePhase.MORNING) }
            phaseSetter = { activePhase = it }

            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.FRUTIGER_AERO,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                ),
                timePhase = activePhase
            ) {
                val t = LocalIronPulseTokens.current
                buttonHasGloss = t.buttonHasGloss
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .ironGlassSurface(t, subtle = false)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .ironGlassSurface(t, subtle = true)
                            .padding(12.dp)
                    ) {
                        Text("Subtle Aero Glass Panel", color = t.palette.onSurface)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IronPulseButton(
                            onClick = { primaryClicks++ },
                            shape = t.buttonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = t.accentColor,
                                contentColor = t.onAccentColor
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("aero_primary_gloss_btn")
                        ) {
                            Text("Primary Gel")
                        }
                        IronPulseOutlinedButton(
                            onClick = { secondaryClicks++ },
                            shape = t.buttonShape,
                            border = BorderStroke(1.dp, t.surfaceBorderColor),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("aero_outlined_gloss_btn")
                        ) {
                            Text("Frosted Gel", color = t.palette.onSurface)
                        }
                    }
                    Surface(
                        onClick = { tonalClicks++ },
                        shape = RoundedCornerShape(999.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, t.surfaceBorderColor),
                        modifier = Modifier
                            .ironTonalControl(
                                tokens = t,
                                shape = RoundedCornerShape(999.dp),
                                baseColor = t.controlBg,
                                isAccent = false
                            )
                            .testTag("aero_tonal_pill")
                    ) {
                        Text(
                            text = "Tonal Aqua Pill",
                            color = t.palette.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        composeRule.waitForIdle()
        assertTrue("Frutiger Aero must keep buttonHasGloss enabled", buttonHasGloss)
        composeRule.onNodeWithText("Subtle Aero Glass Panel").assertIsDisplayed()
        composeRule.onNodeWithTag("aero_primary_gloss_btn").performClick()
        composeRule.onNodeWithTag("aero_outlined_gloss_btn").performClick()
        composeRule.onNodeWithTag("aero_tonal_pill").performClick()
        composeRule.waitForIdle()

        // Verify Night Aero twilight gloss renders & responds cleanly as well
        composeRule.runOnUiThread { phaseSetter?.invoke(DayTimePhase.NIGHT) }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Subtle Aero Glass Panel").assertIsDisplayed()
        composeRule.onNodeWithTag("aero_primary_gloss_btn").performClick()
        composeRule.onNodeWithTag("aero_outlined_gloss_btn").performClick()
        composeRule.onNodeWithTag("aero_tonal_pill").performClick()
        composeRule.waitForIdle()

        assertEquals(2, primaryClicks)
        assertEquals(2, secondaryClicks)
        assertEquals(2, tonalClicks)
    }

    private fun buildTestWorkoutLog(
        dateKey: String,
        exerciseCount: Int = 2,
        setsPerExercise: Int = 3,
        durationSeconds: Int = 960,
        medalVerifiedSets: Boolean = true,
        serverCreatedAtMs: Long = 0L
    ): WorkoutLog {
        val entries = (1..exerciseCount).map { idx ->
            WorkoutLogEntry(
                exerciseId = "ex_$idx",
                name = "Exercise $idx",
                muscleGroup = MuscleGroup.DADA,
                trackingMode = ExerciseTrackingMode.REPS,
                usesWeight = true,
                sets = (1..setsPerExercise).map { s ->
                    WorkoutSetLog(
                        setNumber = s,
                        weightKg = 40.0,
                        reps = 10,
                        completed = true,
                        medalVerified = medalVerifiedSets
                    )
                }
            )
        }
        return WorkoutLog(
            userId = "u1",
            dateKey = dateKey,
            dayKey = DayKey.MON,
            focusTitle = "Upper Body",
            entries = entries,
            completed = true,
            activeDurationSeconds = durationSeconds,
            serverCreatedAtMs = serverCreatedAtMs
        )
    }

    @Test
    fun workoutIntegrityEvaluator_blocksFastTapTimeTravelAndShortSessions() {
        // 1. Spam-tapping sets (<20s / over bypass limit) -> not verified even with 15+ min
        val spammedLog = buildTestWorkoutLog(
            dateKey = "2026-11-10",
            exerciseCount = 2,
            setsPerExercise = 3,
            durationSeconds = 1200,
            medalVerifiedSets = false
        )
        val spammedRes = WorkoutIntegrityEvaluator.evaluate(spammedLog)
        assertFalse(spammedRes.isVerified)
        assertEquals(VerificationRejectReason.INSUFFICIENT_VOLUME, spammedRes.rejectReason)
        assertEquals(6, spammedRes.fastTappedSets)

        // 2. Real volume but rushed under 15 minutes -> rejected
        val rushedLog = buildTestWorkoutLog(
            dateKey = "2026-11-10",
            exerciseCount = 2,
            setsPerExercise = 3,
            durationSeconds = 420,
            medalVerifiedSets = true
        )
        val rushedRes = WorkoutIntegrityEvaluator.evaluate(rushedLog)
        assertFalse(rushedRes.isVerified)
        assertEquals(VerificationRejectReason.INSUFFICIENT_DURATION, rushedRes.rejectReason)

        // 3. Backdated device clock vs Firestore server createdAt -> rejected
        val cal = java.util.Calendar.getInstance().apply { set(2026, 10, 20, 12, 0, 0) }
        val spoofedLog = buildTestWorkoutLog(
            dateKey = "2026-11-01",
            exerciseCount = 2,
            setsPerExercise = 3,
            durationSeconds = 1200,
            medalVerifiedSets = true,
            serverCreatedAtMs = cal.timeInMillis
        )
        val spoofedRes = WorkoutIntegrityEvaluator.evaluate(spoofedLog)
        assertFalse(spoofedRes.isVerified)
        assertEquals(VerificationRejectReason.SERVER_DATE_MISMATCH, spoofedRes.rejectReason)

        // 4. Legit >= 2 exercises, >= 6 paced sets, >= 15 min -> verified
        val validLog = buildTestWorkoutLog(
            dateKey = "2026-11-20",
            exerciseCount = 2,
            setsPerExercise = 3,
            durationSeconds = 960,
            medalVerifiedSets = true,
            serverCreatedAtMs = cal.timeInMillis
        )
        assertTrue(WorkoutIntegrityEvaluator.evaluate(validLog).isVerified)

        // 5. Legit 15+ min timer cardio session -> verified
        val cardioLog = WorkoutLog(
            userId = "u1",
            dateKey = "2026-11-21",
            dayKey = DayKey.SAT,
            focusTitle = "Cardio",
            entries = listOf(
                WorkoutLogEntry(
                    exerciseId = "treadmill_run",
                    name = "Treadmill",
                    muscleGroup = MuscleGroup.KARDIO,
                    trackingMode = ExerciseTrackingMode.TIMER,
                    usesWeight = false,
                    sets = listOf(
                        WorkoutSetLog(
                            setNumber = 1,
                            weightKg = 0.0,
                            reps = 0,
                            durationSeconds = 950,
                            completed = true,
                            medalVerified = true
                        )
                    )
                )
            ),
            completed = true,
            activeDurationSeconds = 950
        )
        assertTrue(WorkoutIntegrityEvaluator.evaluate(cardioLog).isVerified)
    }

    @Test
    fun monthlyMedalEvaluator_computesBronze12Silver16Gold20AndArchive() {
        val novLogs = (1..12).map { d ->
            buildTestWorkoutLog(String.format(java.util.Locale.US, "2026-11-%02d", d))
        } + listOf(
            // Add a short/unverified log on day 13 — must NOT count as verified day
            buildTestWorkoutLog("2026-11-13", durationSeconds = 120)
        )
        val novSummary = MonthlyMedalEvaluator.summarizeMonth("2026-11", novLogs)
        assertEquals(12, novSummary.verifiedDays)
        assertEquals(1, novSummary.shortLogDays)
        assertEquals(MedalTier.BRONZE, novSummary.tier)
        assertEquals(MedalTier.SILVER, novSummary.nextTier)
        assertEquals(4, novSummary.daysToNextTier)

        val silverLogs = (1..16).map { d ->
            buildTestWorkoutLog(String.format(java.util.Locale.US, "2026-10-%02d", d))
        }
        assertEquals(MedalTier.SILVER, MonthlyMedalEvaluator.summarizeMonth("2026-10", silverLogs).tier)

        val goldLogs = (1..20).map { d ->
            buildTestWorkoutLog(String.format(java.util.Locale.US, "2026-09-%02d", d))
        }
        val goldSummary = MonthlyMedalEvaluator.summarizeMonth("2026-09", goldLogs)
        assertEquals(MedalTier.GOLD, goldSummary.tier)
        assertEquals(null, goldSummary.nextTier)

        val archive = MonthlyMedalEvaluator.earnedMonthlyMedalsArchive(novLogs + silverLogs + goldLogs)
        assertEquals(listOf("2026-11", "2026-10", "2026-09"), archive.map { it.monthKey })
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun historyScreen_displaysTopMonthlyMedalShowcaseAndCelebrationOverlayFlowsToHistory() {
        val silverLogs = (1..16).map { d ->
            buildTestWorkoutLog(String.format(java.util.Locale.US, "2026-11-%02d", d))
        }
        val summary = MonthlyMedalEvaluator.summarizeMonth("2026-11", silverLogs)
        var flightTriggeredSource: Offset? = null
        val eyeFlow = MutableStateFlow(MascotEyeState())

        composeRule.mainClock.autoAdvance = false
        try {
            composeRule.setContent {
                var showUnlock by remember { mutableStateOf(true) }
                IronPulseTheme(
                    prefs = AppPreferences(
                        uiTheme = UiTheme.MATERIAL_YOU,
                        lang = AppLanguage.ID,
                        performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                    )
                ) {
                    CompositionLocalProvider(LocalTabActive provides true) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            HistoryScreen(
                                state = IronPulseUiState(
                                    userUid = "u1",
                                    authReady = true,
                                    historyLoading = false,
                                    todayDateKey = "2026-11-16",
                                    workoutHistory = silverLogs,
                                    currentMonthMedal = summary
                                ),
                                contentPadding = PaddingValues(0.dp),
                                onStartTodayWorkout = {}
                            )
                            if (showUnlock) {
                                MedalUnlockCelebrationOverlay(
                                    event = MedalUnlockEvent(
                                        monthKey = "2026-11",
                                        tier = MedalTier.SILVER,
                                        verifiedDays = 16
                                    ),
                                    mascot = MascotUiState(urgentMood = MascotMood.CELEBRATE),
                                    mascotEyeFlow = eyeFlow,
                                    onStartFlightToHistory = { src ->
                                        flightTriggeredSource = src
                                        showUnlock = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            composeRule.mainClock.advanceTimeBy(120L)
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("medal_unlock_celebration_overlay").assertIsDisplayed()
            composeRule.onNodeWithTag("medal_3d_spinning_emblem", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithTag("medal_countdown_text", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNode(
                hasText("Medali Perak") and hasAnyAncestor(hasTestTag("medal_unlock_celebration_overlay")),
                useUnmergedTree = true
            ).assertIsDisplayed()
            composeRule.onNodeWithText("Pulse ikut bersorak!", useUnmergedTree = true).assertIsDisplayed()

            // Tapping anywhere dismisses the medal overlay immediately without any 5-second lock
            composeRule.onNodeWithTag("medal_unlock_celebration_overlay").performClick()
            composeRule.mainClock.advanceTimeBy(80L)
            composeRule.waitForIdle()
            assertNotNull(flightTriggeredSource)
            composeRule.onNodeWithTag("medal_unlock_celebration_overlay").assertDoesNotExist()
            composeRule.onNodeWithTag("history_monthly_medal_card").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("history_medal_emblem_slot").performScrollTo().assertIsDisplayed()
        } finally {
            composeRule.mainClock.autoAdvance = true
        }
    }

    @Test
    fun preferencesStore_persistsMascotPersonalityAndDefaultsToPartner() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val store = PreferencesStore(context)
        store.setMascotPersonality(MascotPersonality.PARTNER)
        assertEquals(MascotPersonality.PARTNER, store.state.value.mascotPersonality)

        store.setMascotPersonality(MascotPersonality.COACH)
        assertEquals(MascotPersonality.COACH, store.state.value.mascotPersonality)
        assertEquals(MascotPersonality.COACH, PreferencesStore(context).state.value.mascotPersonality)

        // Restore default for test isolation
        store.setMascotPersonality(MascotPersonality.PARTNER)
        assertEquals(MascotPersonality.PARTNER, PreferencesStore(context).state.value.mascotPersonality)
    }

    @Test
    fun pulseMascot_twoPersonalitiesHaveDistinctExpandedMorningAfternoonNightDialogues() {
        DayTimePhase.entries.forEach { phase ->
            val partnerLines = MascotDialogues.buildMascotSpeechPool(
                MascotDialogueContext(
                    lang = AppLanguage.ID,
                    mood = MascotMood.READY,
                    timePhase = phase,
                    activeTimePose = TimePhasePose.FLEX,
                    n = ", Fathan",
                    completedSets = 2,
                    totalSets = 6,
                    progressPct = 33,
                    dayLabel = "Senin",
                    personality = MascotPersonality.PARTNER
                )
            )
            val coachLines = MascotDialogues.buildMascotSpeechPool(
                MascotDialogueContext(
                    lang = AppLanguage.ID,
                    mood = MascotMood.READY,
                    timePhase = phase,
                    activeTimePose = TimePhasePose.SALUTE,
                    n = ", Fathan",
                    completedSets = 2,
                    totalSets = 6,
                    progressPct = 33,
                    dayLabel = "Senin",
                    personality = MascotPersonality.COACH
                )
            )

            assertTrue("Expected >= 12 Partner dialogues in $phase, got ${partnerLines.size}", partnerLines.size >= 12)
            assertTrue("Expected >= 12 Coach dialogues in $phase, got ${coachLines.size}", coachLines.size >= 12)
            assertEquals(partnerLines.size, partnerLines.map { it.id }.distinct().size)
            assertEquals(coachLines.size, coachLines.map { it.id }.distinct().size)

            val partnerTitles = partnerLines.map { it.headline }.toSet()
            val coachTitles = coachLines.map { it.headline }.toSet()
            assertTrue("Partner and Coach headlines in $phase must stay distinct", partnerTitles.intersect(coachTitles).isEmpty())
        }

        val partnerPet = MascotDialogues.buildPettingPool(AppLanguage.EN, ", Alex", MascotPersonality.PARTNER)
        val coachPet = MascotDialogues.buildPettingPool(AppLanguage.EN, ", Alex", MascotPersonality.COACH)
        assertTrue(partnerPet.isNotEmpty() && coachPet.isNotEmpty())
        assertTrue(partnerPet.map { it.headline }.toSet().intersect(coachPet.map { it.headline }.toSet()).isEmpty())

        val partnerCombo = MascotDialogues.buildComboPokePool(AppLanguage.ID, ", Raka", 4, MascotPersonality.PARTNER)
        val coachCombo = MascotDialogues.buildComboPokePool(AppLanguage.ID, ", Raka", 4, MascotPersonality.COACH)
        assertTrue(partnerCombo.map { it.headline }.toSet().intersect(coachCombo.map { it.headline }.toSet()).isEmpty())

        val partnerTip = MascotDialogues.buildQuickTipPool(AppLanguage.ID, ", Raka", MascotPersonality.PARTNER)
        val coachTip = MascotDialogues.buildQuickTipPool(AppLanguage.ID, ", Raka", MascotPersonality.COACH)
        assertTrue(partnerTip.map { it.headline }.toSet().intersect(coachTip.map { it.headline }.toSet()).isEmpty())
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun settingsConfigurationSubpage_selectsMascotPersonalityAndPersistsChoice() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (com.google.firebase.FirebaseApp.getApps(context).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(context)
        }
        PreferencesStore(context).setMascotPersonality(MascotPersonality.PARTNER)
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(context)
            )[GymViewModel::class.java]

            composeRule.setContent {
                val vmState by viewModel.uiState.collectAsStateWithLifecycle()
                IronPulseTheme(
                    prefs = vmState.appPrefs.copy(
                        performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                    )
                ) {
                    CompositionLocalProvider(LocalTabActive provides true) {
                        SettingsScreen(
                            state = vmState,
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

            composeRule.waitForIdle()
            composeRule.onNodeWithTag(SettingsCategory.CONFIGURATION.testTag).performClick()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("mascot_personality_card").assertIsDisplayed()
            composeRule.onNodeWithTag("personality_card_partner").assertIsDisplayed()
            composeRule.onNodeWithTag("personality_card_coach").assertIsDisplayed()

            composeRule.onNodeWithTag("personality_card_coach").performClick()
            composeRule.waitForIdle()
            assertEquals(MascotPersonality.COACH, viewModel.uiState.value.appPrefs.mascotPersonality)

            composeRule.onNodeWithTag("personality_card_partner").performClick()
            composeRule.waitForIdle()
            assertEquals(MascotPersonality.PARTNER, viewModel.uiState.value.appPrefs.mascotPersonality)
        } finally {
            PreferencesStore(context).setMascotPersonality(MascotPersonality.PARTNER)
            vmStore.clear()
        }
    }

    @Test
    fun todayMascot_rendersCoachAndPartnerAcrossAllThemesWithoutQuickButtons() {
        var themeSetter: ((UiTheme) -> Unit)? = null
        var personalitySetter: ((MascotPersonality) -> Unit)? = null
        val eyeFlow = MutableStateFlow(MascotEyeState(glanceX = 1.2f, headTiltDeg = 2.0f))

        composeRule.setContent {
            var activeTheme by remember { mutableStateOf(UiTheme.MATERIAL_YOU) }
            var activePersonality by remember { mutableStateOf(MascotPersonality.COACH) }
            themeSetter = { activeTheme = it }
            personalitySetter = { activePersonality = it }

            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = activeTheme,
                    lang = AppLanguage.ID,
                    mascotPersonality = activePersonality,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                )
            ) {
                TodayMascot(
                    mascot = MascotUiState(
                        personality = activePersonality,
                        activeTimePose = TimePhasePose.SALUTE
                    ),
                    eyeStateFlow = eyeFlow,
                    voiceEnabled = false,
                    onTapMascot = {},
                    onPetMascot = {},
                    onReplayVoice = {},
                    modifier = Modifier.testTag("today_mascot_card")
                )
            }
        }

        composeRule.waitForIdle()
        UiTheme.entries.forEach { theme ->
            composeRule.runOnUiThread { themeSetter?.invoke(theme) }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("mascot_orb_${theme.wireValue}", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithText("COACH · FOKUS").assertIsDisplayed()
            composeRule.onNodeWithTag("mascot_quick_hype").assertDoesNotExist()
            composeRule.onNodeWithTag("personality_card_coach").assertDoesNotExist()
        }

        composeRule.runOnUiThread { personalitySetter?.invoke(MascotPersonality.PARTNER) }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("COACH · FOKUS").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun coachRoundEyes_personalitySwitchSpinAndCurvedReturnFlight_animateCleanly() {
        val eyeFlow = MutableStateFlow(MascotEyeState(blinkProgress = 0f, glanceX = 1.0f, glanceY = 0.5f))
        var shouldFloatSetter: ((Boolean) -> Unit)? = null
        var personalitySetter: ((MascotPersonality) -> Unit)? = null
        var poseSetter: ((TimePhasePose) -> Unit)? = null
        var morphStateRef: androidx.compose.runtime.State<Float>? = null
        var landingTicks = 0

        composeRule.mainClock.autoAdvance = false
        try {
            composeRule.setContent {
                var shouldFloat by remember { mutableStateOf(true) }
                var activePersonality by remember { mutableStateOf(MascotPersonality.COACH) }
                var activePose by remember { mutableStateOf(TimePhasePose.SALUTE) }
                var switchTick by remember { mutableIntStateOf(0) }
                var landingTick by remember { mutableIntStateOf(0) }
                val homeBoundsHolder = remember {
                    OrbBoundsHolder().apply {
                        rect = androidx.compose.ui.geometry.Rect(32f, 220f, 132f, 320f)
                    }
                }
                shouldFloatSetter = { shouldFloat = it }
                personalitySetter = { next ->
                    if (next != activePersonality) {
                        activePersonality = next
                        switchTick += 1
                    }
                }
                poseSetter = { activePose = it }

                var prevShouldFloat by remember { mutableStateOf(shouldFloat) }
                var isReturning by remember { mutableStateOf(false) }
                val resolvedReturning = if (prevShouldFloat != shouldFloat) {
                    prevShouldFloat && !shouldFloat
                } else {
                    isReturning
                }
                LaunchedEffect(shouldFloat) {
                    isReturning = resolvedReturning
                    prevShouldFloat = shouldFloat
                }

                val morphProgressState = animateFloatAsState(
                    targetValue = if (shouldFloat) 1f else 0f,
                    animationSpec = if (resolvedReturning) IronPulseMotion.ReturnMorphSpring else IronPulseMotion.MorphSpring,
                    finishedListener = { finalVal ->
                        if (!shouldFloat && isReturning && finalVal <= 0.02f) {
                            isReturning = false
                            landingTick += 1
                            landingTicks = landingTick
                        }
                    },
                    label = "testMorph"
                )
                morphStateRef = morphProgressState

                IronPulseTheme(
                    prefs = AppPreferences(
                        uiTheme = UiTheme.AMOLED_STEALTH,
                        lang = AppLanguage.ID,
                        mascotPersonality = activePersonality,
                        performance = PerformancePreferences(noAnimations = false, staticMascot = false)
                    )
                ) {
                    CompositionLocalProvider(LocalTabActive provides true) {
                        val mascot = MascotUiState(
                            personality = activePersonality,
                            activeTimePose = activePose
                        )
                        Box(modifier = Modifier.fillMaxSize()) {
                            TodayMascot(
                                mascot = mascot,
                                eyeStateFlow = eyeFlow,
                                voiceEnabled = false,
                                orbVisibleAlpha = { if (shouldFloat || morphProgressState.value > 0.02f) 0f else 1f },
                                homeOrbBoundsHolder = homeBoundsHolder,
                                landingPulseTick = landingTick,
                                onTapMascot = {},
                                onReplayVoice = {},
                                modifier = Modifier
                                    .padding(16.dp)
                                    .testTag("today_mascot_card")
                            )
                            MascotOrbFace(
                                mascot = mascot,
                                eyeStateFlow = eyeFlow,
                                size = 54.dp,
                                animActive = true,
                                switchPulseKey = switchTick
                            )
                            FloatingMascotDock(
                                mascot = mascot,
                                eyeStateFlow = eyeFlow,
                                anchorSideRight = true,
                                anchorYRatio = 0.62f,
                                shouldFloat = shouldFloat,
                                morphProgressState = morphProgressState,
                                homeOrbBoundsHolder = homeBoundsHolder,
                                animActive = true,
                                onTapOrb = {},
                                onSaveAnchor = { _, _ -> }
                            )
                        }
                    }
                }
            }

            composeRule.mainClock.advanceTimeBy(64)
            composeRule.onNodeWithTag("today_mascot_card").assertIsDisplayed()

            // Exercise Coach round eyes across open, blink, beast, smirk, and night poses
            listOf(TimePhasePose.SALUTE, TimePhasePose.BEAST, TimePhasePose.SMIRK, TimePhasePose.MOONLIT).forEach { pose ->
                composeRule.runOnUiThread { poseSetter?.invoke(pose) }
                composeRule.mainClock.advanceTimeBy(48)
            }
            eyeFlow.value = MascotEyeState(blinkProgress = 1f)
            composeRule.mainClock.advanceTimeBy(64)
            eyeFlow.value = MascotEyeState(blinkProgress = 0f, glanceX = 1.3f)

            // Switch personality Partner <-> Coach (360° spin + accent aura burst)
            composeRule.runOnUiThread { personalitySetter?.invoke(MascotPersonality.PARTNER) }
            composeRule.mainClock.advanceTimeBy(240)
            composeRule.runOnUiThread { personalitySetter?.invoke(MascotPersonality.COACH) }
            composeRule.mainClock.advanceTimeBy(600)

            // Trigger return-to-origin curved banked flight and verify landing settle completes
            composeRule.runOnUiThread { shouldFloatSetter?.invoke(false) }
            composeRule.mainClock.advanceTimeBy(180)
            val midMorph = morphStateRef!!.value
            assertTrue("Expected mascot mid-return flight (0 < morph < 1), got $midMorph", midMorph > 0.02f && midMorph < 0.99f)

            composeRule.mainClock.advanceTimeBy(1200)
            val settledMorph = morphStateRef!!.value
            assertTrue("Expected return morph to settle home, got $settledMorph", settledMorph <= 0.02f)
            assertTrue("Expected landing cushion tick to trigger on touchdown", landingTicks >= 1)
        } finally {
            composeRule.mainClock.autoAdvance = true
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun exerciseLibraryFullScreen_filtersBatchSelectsAndCustomModalRemainsDialog() {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (com.google.firebase.FirebaseApp.getApps(ctx).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val vm = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]
            var addedBatchNames by mutableStateOf<List<String>>(emptyList())

            composeRule.setContent {
                var showLibrary by remember { mutableStateOf(false) }
                val uiState = IronPulseUiState(
                    authReady = true,
                    userUid = "u_ex_lib",
                    selectedExerciseDayKey = DayKey.MON,
                    schedules = GymPresets.createDefaultSchedules("u_ex_lib")
                )
                IronPulseTheme(
                    prefs = AppPreferences(
                        uiTheme = UiTheme.AMOLED_STEALTH,
                        lang = AppLanguage.ID,
                        performance = PerformancePreferences(noAnimations = false, staticMascot = false)
                    )
                ) {
                    CompositionLocalProvider(LocalTabActive provides true) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            ExercisesScreen(
                                state = uiState,
                                viewModel = vm,
                                contentPadding = PaddingValues(0.dp),
                                onOpenLibrary = { showLibrary = true }
                            )
                            if (showLibrary) {
                                ExerciseLibraryFullScreen(
                                    lang = AppLanguage.ID,
                                    selectedDayLabel = "Senin",
                                    existingNames = emptySet(),
                                    remainingSlots = 20,
                                    onAddSingle = {},
                                    onAddBatch = { batch ->
                                        addedBatchNames = batch.map { it.name }
                                        showLibrary = false
                                    },
                                    onDismiss = { showLibrary = false }
                                )
                            }
                        }
                    }
                }
            }

            composeRule.waitForIdle()
            // Open full-screen exercise library
            composeRule.onNodeWithTag("open_exercise_library_button").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("exercise_library_fullscreen").assertIsDisplayed()
            composeRule.onNodeWithTag("exercise_library_back_button").assertIsDisplayed()

            // Search, select movement in multi-select mode, and confirm batch add
            composeRule.onNodeWithTag("exercise_library_search").performTextInput("Barbell Bench")
            composeRule.waitForIdle()
            composeRule.onNode(
                hasAnyAncestor(hasTestTag("exercise_library_fullscreen")) and
                    hasText("Barbell Bench Press") and
                    hasClickAction()
            ).performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("exercise_library_confirm_button").assertIsDisplayed().performClick()
            composeRule.waitForIdle()

            assertTrue("Expected Barbell Bench Press added via batch confirm, got $addedBatchNames", addedBatchNames.any { it.contains("Barbell Bench Press") })
            composeRule.onNodeWithTag("exercise_library_fullscreen").assertDoesNotExist()

            // Verify custom movement creation still opens modal dialog (not full-screen library)
            composeRule.onNodeWithTag("open_custom_exercise_button").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithText("Buat Gerakan Kustom").assertIsDisplayed()
            composeRule.onNodeWithTag("exercise_library_fullscreen").assertDoesNotExist()
        } finally {
            vmStore.clear()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun appWideAnimations_staggeredRevealAndTactileButtons_workWithAndWithoutPerfDisable() {
        var tabActiveSetter: ((Boolean) -> Unit)? = null
        var themeSetter: ((UiTheme) -> Unit)? = null
        var noAnimSetter: ((Boolean) -> Unit)? = null
        var primaryClicks = 0
        var secondaryClicks = 0

        composeRule.setContent {
            var tabActive by remember { mutableStateOf(false) }
            var theme by remember { mutableStateOf(UiTheme.AMOLED_STEALTH) }
            var noAnim by remember { mutableStateOf(false) }
            tabActiveSetter = { tabActive = it }
            themeSetter = { theme = it }
            noAnimSetter = { noAnim = it }

            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = theme,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = noAnim, staticMascot = noAnim)
                )
            ) {
                CompositionLocalProvider(LocalTabActive provides tabActive) {
                    val active = LocalTabActive.current
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .staggeredCardEntrance(0, active = active, disabledByPerf = noAnim)
                                .testTag("stagger_card_0")
                        ) {
                            Text("Card Zero")
                        }
                        IronPulseButton(
                            onClick = { primaryClicks += 1 },
                            modifier = Modifier
                                .staggeredCardEntrance(1, active = active, disabledByPerf = noAnim)
                                .testTag("tactile_primary_btn")
                        ) {
                            Text("Primary Action")
                        }
                        IronPulseOutlinedButton(
                            onClick = { secondaryClicks += 1 },
                            modifier = Modifier
                                .staggeredCardEntrance(2, active = active, disabledByPerf = noAnim)
                                .testTag("tactile_secondary_btn")
                        ) {
                            Text("Secondary Action")
                        }
                    }
                }
            }
        }

        // Activate pre-warmed tab and trigger staggered reveals
        composeRule.runOnUiThread { tabActiveSetter?.invoke(true) }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stagger_card_0").assertIsDisplayed()
        composeRule.onNodeWithTag("tactile_primary_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("tactile_secondary_btn").assertIsDisplayed().performClick()
        assertEquals(1, primaryClicks)
        assertEquals(1, secondaryClicks)

        // Verify Frutiger Aero + noAnimations performance bypass
        composeRule.runOnUiThread {
            themeSetter?.invoke(UiTheme.FRUTIGER_AERO)
            noAnimSetter?.invoke(true)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tactile_primary_btn").performClick()
        composeRule.onNodeWithTag("tactile_secondary_btn").performClick()
        assertEquals(2, primaryClicks)
        assertEquals(2, secondaryClicks)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun frameZeroMotion_staggeredRevealAndTransitions_startAtFrameZeroWithoutDispatchLag() {
        val restFlow = MutableStateFlow(RestTimerDisplayState())
        var activeTabSetter: ((AppTab) -> Unit)? = null
        var shouldFloatSetter: ((Boolean) -> Unit)? = null
        var scheduleWeightRef: androidx.compose.runtime.State<Float>? = null
        var morphStateRef: androidx.compose.runtime.State<Float>? = null

        composeRule.mainClock.autoAdvance = false
        try {
            composeRule.setContent {
                var activeTab by remember { mutableStateOf(AppTab.TODAY) }
                var shouldFloat by remember { mutableStateOf(false) }
                activeTabSetter = { activeTab = it }
                shouldFloatSetter = { shouldFloat = it }

                val tabTransition = updateTransition(
                    targetState = activeTab,
                    label = "testTabTransition"
                )
                val scheduleWeight = tabTransition.animateFloat(
                    transitionSpec = { IronPulseMotion.TabSlideSpring },
                    label = "testScheduleWeight"
                ) { tab -> if (tab == AppTab.SCHEDULE) 1f else 0f }
                scheduleWeightRef = scheduleWeight

                val morphTransition = updateTransition(
                    targetState = shouldFloat,
                    label = "testMorphTransition"
                )
                val morphProgress = morphTransition.animateFloat(
                    transitionSpec = {
                        if (initialState && !targetState) IronPulseMotion.ReturnMorphSpring else IronPulseMotion.MorphSpring
                    },
                    label = "testMorphProgress"
                ) { floating -> if (floating) 1f else 0f }
                morphStateRef = morphProgress

                IronPulseTheme(
                    prefs = AppPreferences(
                        uiTheme = UiTheme.AMOLED_STEALTH,
                        lang = AppLanguage.ID,
                        performance = PerformancePreferences(noAnimations = false, staticMascot = false)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .staggeredCardEntrance(index = 4, active = true, disabledByPerf = false)
                                .testTag("frame0_stagger_card_4")
                        ) {
                            Text("Stagger Card 4")
                        }
                        IronPulseBottomNav(
                            activeTab = activeTab,
                            restTimerFlow = restFlow,
                            onSelectTab = {}
                        )
                    }
                }
            }

            composeRule.mainClock.advanceTimeBy(32)
            composeRule.onNodeWithTag("frame0_stagger_card_4").assertIsDisplayed()

            // Trigger tab switch and mascot float-out synchronously
            composeRule.runOnUiThread {
                activeTabSetter?.invoke(AppTab.SCHEDULE)
                shouldFloatSetter?.invoke(true)
                androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
            }
            composeRule.mainClock.advanceTimeBy(48)
            val earlyTabWeight = scheduleWeightRef!!.value
            val earlyMorphOut = morphStateRef!!.value
            assertTrue("Expected Frame-0 tab transition progress > 0.01f within 48ms, got $earlyTabWeight", earlyTabWeight > 0.01f)
            assertTrue("Expected Frame-0 mascot morph-out > 0.01f within 48ms, got $earlyMorphOut", earlyMorphOut > 0.01f)

            // Let float settle near 1f, then trigger return flight and confirm immediate departure
            composeRule.mainClock.advanceTimeBy(960)
            composeRule.waitForIdle()
            assertTrue("Expected mascot morph settled near 1f, got ${morphStateRef!!.value}", morphStateRef!!.value > 0.95f)

            composeRule.runOnUiThread {
                shouldFloatSetter?.invoke(false)
                androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
            }
            composeRule.mainClock.advanceTimeBy(64)
            val earlyReturnMorph = morphStateRef!!.value
            assertTrue("Expected mascot return flight to begin immediately (< 0.99f within 64ms), got $earlyReturnMorph", earlyReturnMorph < 0.99f)

            composeRule.mainClock.advanceTimeBy(1200)
            assertTrue("Expected mascot return flight to settle near 0f, got ${morphStateRef!!.value}", morphStateRef!!.value <= 0.02f)
        } finally {
            composeRule.mainClock.autoAdvance = true
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun allSixThemes_withShadersAndSettingsPreviewCards_renderCleanlyAcrossPhasesAndGlowToggles() {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (com.google.firebase.FirebaseApp.getApps(ctx).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]
            val restFlow = MutableStateFlow(RestTimerDisplayState())
            var themeSetter: ((UiTheme) -> Unit)? = null
            var phaseSetter: ((DayTimePhase) -> Unit)? = null
            var glowOffSetter: ((Boolean) -> Unit)? = null

            composeRule.setContent {
                var activeTheme by remember { mutableStateOf(UiTheme.MATERIAL_YOU) }
                var activePhase by remember { mutableStateOf(DayTimePhase.MORNING) }
                var noAmbientGlow by remember { mutableStateOf(false) }
                themeSetter = { activeTheme = it }
                phaseSetter = { activePhase = it }
                glowOffSetter = { noAmbientGlow = it }

                val prefs = AppPreferences(
                    uiTheme = activeTheme,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(
                        noAnimations = true,
                        noAmbientGlow = noAmbientGlow,
                        staticMascot = true
                    )
                )
                val uiState = IronPulseUiState(
                    authReady = true,
                    userUid = "u_theme_craft",
                    appPrefs = prefs
                )

                IronPulseTheme(prefs = prefs, timePhase = activePhase) {
                    val tokens = LocalIronPulseTokens.current
                    CompositionLocalProvider(LocalTabActive provides true) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            AmbientPhaseBackdrop()
                            Column(modifier = Modifier.fillMaxSize()) {
                                IronPulseTopBar(
                                    activeTab = AppTab.SETTINGS,
                                    onLogoClick = {},
                                    onOpenSettings = {},
                                    onTestAlarm = {}
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .ironGlassSurface(tokens)
                                            .padding(10.dp)
                                            .testTag("theme_primary_surface")
                                    ) {
                                        Text("Primary Card", color = tokens.palette.onSurface)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .ironGlassSurface(tokens, subtle = true)
                                            .padding(10.dp)
                                            .testTag("theme_subtle_surface")
                                    ) {
                                        Text("Subtle Card", color = tokens.palette.onSurface)
                                    }
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    SettingsScreen(
                                        state = uiState,
                                        viewModel = viewModel,
                                        contentPadding = PaddingValues(0.dp),
                                        onBack = {},
                                        onRequestNotificationPermission = {},
                                        onOpenExactAlarmSettings = {},
                                        onPickCustomRingtone = {},
                                        activeCategory = SettingsCategory.THEME
                                    )
                                }
                                IronPulseBottomNav(
                                    activeTab = AppTab.TODAY,
                                    restTimerFlow = restFlow,
                                    onSelectTab = {}
                                )
                            }
                        }
                    }
                }
            }

            composeRule.waitForIdle()
            listOf(
                Triple(UiTheme.AMOLED_STEALTH, DayTimePhase.MORNING, false),
                Triple(UiTheme.AMOLED_STEALTH, DayTimePhase.NIGHT, false),
                Triple(UiTheme.AMOLED_STEALTH, DayTimePhase.NIGHT, true),
                Triple(UiTheme.MATERIAL_YOU, DayTimePhase.MORNING, false),
                Triple(UiTheme.MATERIAL_YOU, DayTimePhase.AFTERNOON, true),
                Triple(UiTheme.FRUTIGER_AERO, DayTimePhase.MORNING, false),
                Triple(UiTheme.FRUTIGER_AERO, DayTimePhase.NIGHT, false),
                Triple(UiTheme.FRUTIGER_AERO, DayTimePhase.NIGHT, true)
            ).forEach { (theme, phase, noGlow) ->
                composeRule.runOnUiThread {
                    themeSetter?.invoke(theme)
                    phaseSetter?.invoke(phase)
                    glowOffSetter?.invoke(noGlow)
                }
                composeRule.waitForIdle()
                composeRule.onNodeWithTag("os_backdrop_${theme.wireValue}").assertIsDisplayed()
                composeRule.onNodeWithTag("os_top_bar_${theme.wireValue}").assertIsDisplayed()
                composeRule.onNodeWithTag("os_bottom_nav_${theme.wireValue}").assertIsDisplayed()
                composeRule.onNodeWithTag("theme_primary_surface").assertIsDisplayed()
                composeRule.onNodeWithTag("theme_subtle_surface").assertIsDisplayed()
                UiTheme.entries.forEach { cardTheme ->
                    composeRule.onNodeWithTag("theme_card_${cardTheme.wireValue}").performScrollTo().assertIsDisplayed()
                }
            }
        } finally {
            vmStore.clear()
        }
    }

    @Test
    fun unifiedFluidAnimationStyle_resolvesHorizontalGlideAndMigratesAllLegacyWireValues() {
        assertEquals(1, ThemeAnimationStyle.entries.size)
        assertEquals(TabChoreography.HORIZONTAL_GLIDE, MotionStyleCatalog.resolve(ThemeAnimationStyle.SILK_GLIDE).tabChoreography)
        assertEquals(IronPulseMotion.ReturnMorphSpring, MotionStyleCatalog.resolve(ThemeAnimationStyle.SILK_GLIDE).mascotReturnSpring)

        // All legacy wire values migrate cleanly to the unified Fluid Horizontal style
        listOf(
            "fluid", "silk-glide", "fluid-silk", "zen-breath", "depth-zoom",
            "prismatic-bloom", "tactical-radar", "instant-snap", "hyper-snap",
            "carbon-mech", "elastic-pop", "elastic-bounce", "ubuntu-dock",
            "flip-3d", "velocity-flip", "aero-crystal", "unknown-wire"
        ).forEach { legacy ->
            assertEquals(ThemeAnimationStyle.SILK_GLIDE, ThemeAnimationStyle.fromWire(legacy))
        }

        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        val store = PreferencesStore(ctx)
        store.setThemeAnimationStyle(ThemeAnimationStyle.SILK_GLIDE)
        assertEquals(ThemeAnimationStyle.SILK_GLIDE, store.state.value.themeAnimationStyle)
        val freshStore = PreferencesStore(ctx)
        assertEquals(ThemeAnimationStyle.SILK_GLIDE, freshStore.state.value.themeAnimationStyle)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun settingsConfigurationSubpage_excludesRemovedAnimationStylePickerAndKeepsPerformanceAndMedalPreview() {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (com.google.firebase.FirebaseApp.getApps(ctx).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]
            viewModel.setThemeAnimationStyle(ThemeAnimationStyle.SILK_GLIDE)
            var activeCatSetter: ((SettingsCategory) -> Unit)? = null

            composeRule.setContent {
                var activeCat by remember { mutableStateOf<SettingsCategory?>(SettingsCategory.CONFIGURATION) }
                activeCatSetter = { activeCat = it }
                val vmState by viewModel.uiState.collectAsStateWithLifecycle()
                val uiState = remember(vmState.appPrefs) {
                    vmState.copy(
                        authReady = true,
                        userUid = "u_anim_styles",
                        appPrefs = vmState.appPrefs.copy(
                            performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                        )
                    )
                }
                IronPulseTheme(prefs = uiState.appPrefs) {
                    val spec = LocalThemeMotionSpec.current
                    assertEquals(ThemeAnimationStyle.SILK_GLIDE, spec.style)
                    assertEquals(TabChoreography.HORIZONTAL_GLIDE, spec.tabChoreography)
                    CompositionLocalProvider(LocalTabActive provides true) {
                        SettingsScreen(
                            state = uiState,
                            viewModel = viewModel,
                            contentPadding = PaddingValues(0.dp),
                            onBack = {},
                            onRequestNotificationPermission = {},
                            onOpenExactAlarmSettings = {},
                            onPickCustomRingtone = {},
                            activeCategory = activeCat,
                            onSelectCategory = { activeCat = it }
                        )
                    }
                }
            }

            composeRule.waitForIdle()
            composeRule.onNodeWithTag("theme_animation_style_card").assertDoesNotExist()
            composeRule.onNodeWithTag("anim_style_live_preview").assertDoesNotExist()
            composeRule.onNodeWithTag("anim_styles_grid").assertDoesNotExist()
            composeRule.onNodeWithTag("anim_style_card_elastic-pop").assertDoesNotExist()
            composeRule.onNodeWithTag("anim_style_card_silk-glide").assertDoesNotExist()

            composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("settings_disable_animations_switch"))
            composeRule.onNodeWithTag("settings_disable_animations_switch").assertIsDisplayed()
            composeRule.onNodeWithTag("medal_animation_preview_card").assertDoesNotExist()
            composeRule.onNodeWithTag("settings_medal_preview_button").assertDoesNotExist()

            // Switching to THEME category must NOT duplicate motion/animation controls
            composeRule.runOnUiThread { activeCatSetter?.invoke(SettingsCategory.THEME) }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("theme_animation_style_card").assertDoesNotExist()
            composeRule.onNodeWithTag("settings_theme_anim_quick_toggle").assertDoesNotExist()
            composeRule.onNodeWithTag("settings_theme_medal_preview_shortcut").assertDoesNotExist()
        } finally {
            vmStore.clear()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun persistedTabStage_fluidHorizontalSlide_neverFadesOutAndHandlesRapidReversal() {
        var activeTabSetter: ((AppTab) -> Unit)? = null
        var scheduleLeftPx = Float.NaN
        var todayOffset = Float.NaN
        var scheduleOffset = Float.NaN
        var todayTabActive = false
        var scheduleTabActive = false

        composeRule.mainClock.autoAdvance = false
        try {
            composeRule.setContent {
                var activeTab by remember { mutableStateOf(AppTab.TODAY) }
                activeTabSetter = { activeTab = it }
                val saveableStateHolder = rememberSaveableStateHolder()
                val uiState = IronPulseUiState(
                    authReady = true,
                    userUid = "u_stage_fluid",
                    activeTab = activeTab,
                    appPrefs = AppPreferences(
                        uiTheme = UiTheme.MATERIAL_YOU,
                        themeAnimationStyle = ThemeAnimationStyle.SILK_GLIDE,
                        lang = AppLanguage.ID,
                        performance = PerformancePreferences(noAnimations = false, staticMascot = false)
                    )
                )

                IronPulseTheme(prefs = uiState.appPrefs) {
                    PersistedTabStage(
                        activeTab = activeTab,
                        state = uiState,
                        noAnim = false,
                        saveableStateHolder = saveableStateHolder,
                        prewarmInBackground = false,
                        onTabOffsetChanged = { tab, off ->
                            when (tab) {
                                AppTab.TODAY -> todayOffset = off
                                AppTab.SCHEDULE -> scheduleOffset = off
                                else -> Unit
                            }
                        }
                    ) { tab, _ ->
                        val active = LocalTabActive.current
                        when (tab) {
                            AppTab.TODAY -> {
                                todayTabActive = active
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .staggeredCardEntrance(0, active = active, disabledByPerf = false)
                                        .testTag("stage_tab_today")
                                ) {
                                    Text("Tab Today")
                                }
                            }
                            AppTab.SCHEDULE -> {
                                scheduleTabActive = active
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .onGloballyPositioned { coords ->
                                            if (coords.isAttached) {
                                                scheduleLeftPx = coords.boundsInRoot().left
                                            }
                                        }
                                        .staggeredCardEntrance(0, active = active, disabledByPerf = false)
                                        .testTag("stage_tab_schedule")
                                ) {
                                    Text("Tab Schedule")
                                }
                            }
                            else -> Box(Modifier.fillMaxSize())
                        }
                    }
                }
            }

            composeRule.mainClock.advanceTimeBy(32)
            composeRule.onNodeWithTag("stage_tab_today").assertIsDisplayed()
            assertTrue(todayTabActive)
            assertEquals(0f, todayOffset, 0.001f)

            // Switch TODAY -> SCHEDULE
            composeRule.runOnUiThread {
                activeTabSetter?.invoke(AppTab.SCHEDULE)
                androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
            }
            composeRule.mainClock.advanceTimeBy(64)

            assertFalse(todayTabActive)
            assertTrue(scheduleTabActive)
            // Schedule must be gliding in from the right (0 < offset < 1), Today gliding left (-1 < offset < 0)
            assertTrue("Expected SCHEDULE mid-slide offset in (0.05, 0.99), got $scheduleOffset", scheduleOffset in 0.05f..0.99f)
            assertTrue("Expected TODAY sliding out offset in (-0.99, -0.05), got $todayOffset", todayOffset in -0.99f..-0.05f)
            assertTrue("Expected SCHEDULE mid-slide positive X > 20f, got $scheduleLeftPx", scheduleLeftPx > 20f)
            composeRule.onNodeWithTag("stage_tab_schedule").assertIsDisplayed()

            // Rapidly reverse back SCHEDULE -> TODAY mid-flight
            composeRule.runOnUiThread {
                activeTabSetter?.invoke(AppTab.TODAY)
                androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
            }
            composeRule.mainClock.advanceTimeBy(1200)
            composeRule.waitForIdle()

            assertTrue(todayTabActive)
            assertFalse(scheduleTabActive)
            assertEquals(0f, todayOffset, 0.01f)
            assertEquals(1f, scheduleOffset, 0.02f)
            composeRule.onNodeWithTag("stage_tab_today").assertIsDisplayed()
        } finally {
            composeRule.mainClock.autoAdvance = true
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun persistedTabStage_unifiedFluidGlide_alwaysGlidesHorizontallyWithZeroVerticalDrift() {
        var activeTabSetter: ((AppTab) -> Unit)? = null
        var scheduleTopPx = Float.NaN
        var scheduleLeftPx = Float.NaN

        composeRule.mainClock.autoAdvance = false
        try {
            composeRule.setContent {
                var activeTab by remember { mutableStateOf(AppTab.TODAY) }
                activeTabSetter = { activeTab = it }
                val saveableStateHolder = rememberSaveableStateHolder()
                val uiState = IronPulseUiState(
                    authReady = true,
                    userUid = "u_stage_horizontal",
                    activeTab = activeTab,
                    appPrefs = AppPreferences(
                        uiTheme = UiTheme.MATERIAL_YOU,
                        themeAnimationStyle = ThemeAnimationStyle.fromWire("elastic-pop"),
                        lang = AppLanguage.ID,
                        performance = PerformancePreferences(noAnimations = false, staticMascot = false)
                    )
                )

                IronPulseTheme(prefs = uiState.appPrefs) {
                    PersistedTabStage(
                        activeTab = activeTab,
                        state = uiState,
                        noAnim = false,
                        saveableStateHolder = saveableStateHolder,
                        prewarmInBackground = false
                    ) { tab, _ ->
                        when (tab) {
                            AppTab.TODAY -> Box(Modifier.fillMaxSize().testTag("horiz_tab_today")) { Text("Today") }
                            AppTab.SCHEDULE -> Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .onGloballyPositioned { coords ->
                                        if (coords.isAttached) {
                                            val rect = coords.boundsInRoot()
                                            scheduleTopPx = rect.top
                                            scheduleLeftPx = rect.left
                                        }
                                    }
                                    .testTag("horiz_tab_schedule")
                            ) { Text("Schedule") }
                            else -> Box(Modifier.fillMaxSize())
                        }
                    }
                }
            }

            composeRule.mainClock.advanceTimeBy(32)
            composeRule.runOnUiThread {
                activeTabSetter?.invoke(AppTab.SCHEDULE)
                androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
            }
            composeRule.mainClock.advanceTimeBy(64)

            assertTrue("Expected horizontal fluid slide left > 20f, got $scheduleLeftPx", scheduleLeftPx > 20f)
            assertTrue("Expected horizontal-only glide with minimal vertical scale shift < 20f, got $scheduleTopPx", kotlin.math.abs(scheduleTopPx) < 20f)
            composeRule.onNodeWithTag("horiz_tab_schedule").assertIsDisplayed()
        } finally {
            composeRule.mainClock.autoAdvance = true
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun authScreenAndViewModel_supportLocalDeviceStorageModeAndNonDestructiveExit() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (com.google.firebase.FirebaseApp.getApps(context).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(context)
        }
        PreferencesStore(context).setStorageMode(StorageMode.UNSELECTED)
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(context)
            )[GymViewModel::class.java]
            var localClicks = 0
            var cloudClicks = 0

            composeRule.setContent {
                val vmState by viewModel.uiState.collectAsStateWithLifecycle()
                IronPulseTheme(prefs = vmState.appPrefs) {
                    if (!vmState.isSignedIn) {
                        AuthScreen(
                            authLoading = vmState.authLoading,
                            authError = vmState.authError,
                            onSelectLang = { lang -> viewModel.setLang(lang) },
                            onSignInClick = { cloudClicks += 1 },
                            onUseLocalStorageClick = {
                                localClicks += 1
                                viewModel.chooseLocalStorageMode()
                            }
                        )
                    } else {
                        Box(modifier = Modifier.testTag("local_session_signed_in")) {
                            Text(vmState.userUid ?: "")
                        }
                    }
                }
            }

            composeRule.waitForIdle()
            composeRule.onNodeWithTag("google_sign_in_button").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("local_storage_mode_button").performScrollTo().assertIsDisplayed().performClick()
            composeRule.waitForIdle()

            assertEquals(1, localClicks)
            assertEquals(0, cloudClicks)
            assertTrue(viewModel.uiState.value.isSignedIn)
            assertTrue(viewModel.uiState.value.isLocalMode)
            assertEquals(StorageMode.LOCAL, viewModel.uiState.value.storageMode)
            assertEquals(LOCAL_OFFLINE_UID, viewModel.uiState.value.userUid)
            composeRule.onNodeWithTag("local_session_signed_in").assertIsDisplayed()

            // Confirm local name & mutate schedule without Firebase
            composeRule.runOnUiThread {
                viewModel.confirmDisplayNameOnboarding("Atlet Lokal")
                viewModel.updateScheduleFields(dayKey = DayKey.WED, isGymDay = true)
            }
            composeRule.waitForIdle()
            assertEquals("Atlet Lokal", viewModel.uiState.value.userDisplayName)
            assertTrue(viewModel.uiState.value.schedules[DayKey.WED]?.isGymDay == true)

            // Sign out from local mode must keep local cache intact while returning to AuthScreen
            composeRule.runOnUiThread { viewModel.signOut() }
            composeRule.waitForIdle()
            assertFalse(viewModel.uiState.value.isSignedIn)
            assertEquals(StorageMode.UNSELECTED, viewModel.uiState.value.storageMode)
            val cacheFile = java.io.File(context.filesDir, "ironpulse_cache_v1_${LOCAL_OFFLINE_UID}.json")
            val cachedSnapshot = LocalGymCacheStore(context).loadSnapshot(LOCAL_OFFLINE_UID)
            assertNotNull(
                "Expected local snapshot to persist on signOut (fileExists=${cacheFile.exists()}, size=${cacheFile.length()}, dir=${context.filesDir.list()?.toList()})",
                cachedSnapshot
            )
        } finally {
            PreferencesStore(context).setStorageMode(StorageMode.UNSELECTED)
            vmStore.clear()
        }
    }

    @Test
    fun pulseMindEngine_adaptsReasoningToTimePhasePettingBurstAndAvoidsImmediateRepeats() {
        val initialBio = PulseBioState()
        val baseSituation = PulseSituation(
            lang = AppLanguage.ID,
            personality = MascotPersonality.PARTNER,
            timePhase = DayTimePhase.MORNING,
            userName = "Fathan",
            activeTab = AppTab.TODAY,
            todayDayKey = DayKey.MON,
            todaySchedule = GymPresets.createDefaultSchedules("u_mind")[DayKey.MON],
            completedSets = 0,
            totalSets = 6,
            workoutHistory = emptyList(),
            weeklyStreak = 3,
            restRemainingSec = 0,
            runningExerciseName = null,
            nowMs = 1_730_000_000_000L
        )

        val d1 = PulseMindEngine.evaluateInteraction(initialBio, baseSituation, roll = 0)
        assertTrue(d1.line.headline.isNotBlank())
        assertTrue(d1.nextBioState.recentMemoryTags.contains(d1.reasonTag))

        // Immediate follow-up tap avoids repeating the same reasonTag
        val d2 = PulseMindEngine.evaluateInteraction(
            d1.nextBioState,
            baseSituation.copy(nowMs = baseSituation.nowMs + 3_000L),
            roll = 0
        )
        assertNotEquals(d1.reasonTag, d2.reasonTag)

        // Petting boosts bond and lowers annoyance with cozy calm mood
        val annoyedBio = d2.nextBioState.copy(annoyance = 0.7f, bond = 0.4f)
        val petDecision = PulseMindEngine.evaluateInteraction(
            annoyedBio,
            baseSituation.copy(isPetting = true, nowMs = baseSituation.nowMs + 6_000L),
            roll = 0
        )
        assertTrue(petDecision.nextBioState.bond > annoyedBio.bond)
        assertTrue(petDecision.nextBioState.annoyance < annoyedBio.annoyance)
        assertEquals(MascotExpression.COZY, petDecision.line.expression)

        // Rapid burst >= 4 raises annoyance and reacts playfully/teasingly
        val burstDecision = PulseMindEngine.evaluateInteraction(
            petDecision.nextBioState,
            baseSituation.copy(tapBurstCount = 5, nowMs = baseSituation.nowMs + 7_000L),
            roll = 0
        )
        assertTrue(burstDecision.nextBioState.annoyance > petDecision.nextBioState.annoyance)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun settingsHubAndSystem_renderGroupedSectionsAndConsolidatedSystemCards() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (com.google.firebase.FirebaseApp.getApps(context).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(context)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(context)
            )[GymViewModel::class.java]
            val uiState = IronPulseUiState(
                authReady = true,
                userUid = "u_settings_sections",
                userDisplayName = "Fathan",
                userEmail = "fathan@ironpulse.app",
                appPrefs = AppPreferences(
                    uiTheme = UiTheme.AMOLED_STEALTH,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                )
            )

            composeRule.setContent {
                IronPulseTheme(prefs = uiState.appPrefs) {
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

            composeRule.waitForIdle()
            listOf(
                "settings_section_account_appearance",
                "settings_section_training_experience",
                "settings_section_system_info"
            ).forEach { sectionTag ->
                composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag(sectionTag))
                composeRule.onNodeWithTag(sectionTag).assertIsDisplayed()
            }

            composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag(SettingsCategory.ABOUT.testTag))
            composeRule.onNodeWithTag(SettingsCategory.ABOUT.testTag).assertIsDisplayed()
            composeRule.onNodeWithText("Tentang").assertIsDisplayed()

            composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag(SettingsCategory.SYSTEM.testTag))
            composeRule.onNodeWithTag(SettingsCategory.SYSTEM.testTag).performClick()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("system_localization_clock_card"))
            composeRule.onNodeWithTag("system_localization_clock_card").assertIsDisplayed()
            composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("system_display_guide_card"))
            composeRule.onNodeWithTag("system_display_guide_card").assertIsDisplayed()
            composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("settings_keep_screen_on_switch"))
            composeRule.onNodeWithTag("settings_keep_screen_on_switch").assertIsDisplayed()
        } finally {
            vmStore.clear()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun exercisesScreen_minimalistCardsShowMiniAnatomyAndTapOpensDetailDialog() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (com.google.firebase.FirebaseApp.getApps(context).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(context)
        }
        val vmStore = ViewModelStore()
        try {
            val vm = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(context)
            )[GymViewModel::class.java]
            val schedules = GymPresets.createDefaultSchedules("u_ex_minimal")
            val uiState = IronPulseUiState(
                authReady = true,
                userUid = "u_ex_minimal",
                schedules = schedules,
                selectedExerciseDayKey = DayKey.MON,
                todayDayKey = DayKey.MON,
                appPrefs = AppPreferences(
                    uiTheme = UiTheme.MATERIAL_YOU,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                )
            )

            composeRule.setContent {
                IronPulseTheme(prefs = uiState.appPrefs) {
                    CompositionLocalProvider(LocalTabActive provides true) {
                        ExercisesScreen(
                            state = uiState,
                            viewModel = vm,
                            contentPadding = PaddingValues(0.dp)
                        )
                    }
                }
            }

            composeRule.waitForIdle()
            composeRule.onNodeWithTag("exercises_day_card").assertIsDisplayed()
            composeRule.onNodeWithTag("open_exercise_library_button").assertIsDisplayed()
            composeRule.onNodeWithTag("open_custom_exercise_button").assertIsDisplayed()
            composeRule.onNodeWithTag("exercise_anatomy_thumb_mon_0", useUnmergedTree = true).assertIsDisplayed()

            composeRule.onNodeWithTag("exercise_card_mon_0").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("exercise_anatomy_detail_dialog").assertIsDisplayed()
            composeRule.onNodeWithTag("muscle_anatomy_canvas").assertIsDisplayed()
            composeRule.onNodeWithText("Target Otot Utama").assertIsDisplayed()
        } finally {
            vmStore.clear()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun exerciseLibrary_displaysOver300MovementsWithAnatomyPreviewDialog() {
        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.AMOLED_STEALTH,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                )
            ) {
                ExerciseLibraryFullScreen(
                    lang = AppLanguage.ID,
                    selectedDayLabel = "Senin",
                    existingNames = emptySet(),
                    remainingSlots = 20,
                    onAddSingle = {},
                    onAddBatch = {},
                    onDismiss = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("Pustaka Gerakan (${GymPresets.EXERCISE_LIBRARY.size})").assertIsDisplayed()
        composeRule.onNodeWithTag("library_anatomy_thumb_Barbell Bench Press", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("library_detail_btn_Barbell Bench Press", useUnmergedTree = true).performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("exercise_anatomy_detail_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("muscle_anatomy_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_instant_add_btn").assertIsDisplayed()
        composeRule.onNodeWithText("Tambahkan Sekarang").assertIsDisplayed()
    }

    @Test
    fun mascotCatalogue_providesOver100DialoguesAndRichExpressionsForCoachAndPartner() {
        listOf(AppLanguage.ID, AppLanguage.EN).forEach { lang ->
            val partnerLines = MascotDialogues.allCatalogEntries(lang, MascotPersonality.PARTNER)
            val coachLines = MascotDialogues.allCatalogEntries(lang, MascotPersonality.COACH)

            assertTrue(
                "Partner catalogue ($lang) must have >= 100 unique dialogues, found ${partnerLines.map { it.id }.distinct().size}",
                partnerLines.map { it.id }.distinct().size >= 100
            )
            assertTrue(
                "Coach catalogue ($lang) must have >= 100 unique dialogues, found ${coachLines.map { it.id }.distinct().size}",
                coachLines.map { it.id }.distinct().size >= 100
            )
            assertTrue(
                "Partner catalogue ($lang) must cover >= 10 expressions",
                partnerLines.map { it.expression }.distinct().size >= 10
            )
            assertTrue(
                "Coach catalogue ($lang) must cover >= 10 expressions",
                coachLines.map { it.expression }.distinct().size >= 10
            )
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun todayMascot_fadesOutAndInWithoutTypewriterCursorBeforeVoiceSpeech() {
        val eyeFlow = MutableStateFlow(MascotEyeState())
        val finishedEvents = mutableListOf<Int>()
        var mascotSetter: ((MascotUiState) -> Unit)? = null
        val initialMascotState = MascotUiState(
            mood = MascotMood.READY,
            timePhase = DayTimePhase.MORNING,
            activeTimePose = TimePhasePose.SPARKLE,
            personality = MascotPersonality.PARTNER,
            activeLine = MascotSpeechLine(
                id = "fade_test_1",
                headline = "Siap gas!",
                subline = "Ayo mulai pemanasan singkat.",
                expression = MascotExpression.EXCITED
            ),
            speechEventId = 1,
            speechCooldownUntilMs = System.currentTimeMillis() + 5000L,
            shouldSpeakAfterReveal = true
        )

        composeRule.mainClock.autoAdvance = false
        try {
            composeRule.setContent {
                var mascotState by remember { mutableStateOf(initialMascotState) }
                mascotSetter = { mascotState = it }
                IronPulseTheme(
                    prefs = AppPreferences(
                        uiTheme = UiTheme.MATERIAL_YOU,
                        lang = AppLanguage.ID,
                        performance = PerformancePreferences(noAnimations = false, staticMascot = false)
                    )
                ) {
                    CompositionLocalProvider(LocalTabActive provides true) {
                        TodayMascot(
                            mascot = mascotState,
                            eyeStateFlow = eyeFlow,
                            voiceEnabled = true,
                            isVoiceSpeaking = false,
                            onSpeechRevealFinished = { eventId -> finishedEvents += eventId },
                            onTapMascot = {},
                            onReplayVoice = {}
                        )
                    }
                }
            }

            // Mid per-letter reveal (80ms < 9*16ms + 40ms + 28*11ms), TTS trigger must NOT have fired yet
            composeRule.mainClock.advanceTimeBy(80)
            assertTrue("Expected voice reveal callback to wait until per-letter reveal completes", finishedEvents.isEmpty())
            composeRule.onNodeWithText("Siap gas!", useUnmergedTree = true).assertDoesNotExist()
            composeRule.onNodeWithTag("mascot_cooldown_indicator", useUnmergedTree = true).assertDoesNotExist()
            composeRule.onNodeWithText("• • jeda", useUnmergedTree = true).assertDoesNotExist()

            // Advance past full headline (144ms) + gap (40ms) + subline (308ms)
            composeRule.mainClock.advanceTimeBy(650)
            composeRule.waitForIdle()

            assertEquals("Expected speech reveal callback to fire once after per-letter reveal ends", listOf(1), finishedEvents)
            composeRule.onNodeWithTag("mascot_speech_headline", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithTag("mascot_speech_subline", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithText("Siap gas!", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithText("Ayo mulai pemanasan singkat.", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithText("Siap gas!|", useUnmergedTree = true).assertDoesNotExist()
            composeRule.onNodeWithText("Siap gas!▌", useUnmergedTree = true).assertDoesNotExist()
            composeRule.onNodeWithTag("mascot_cooldown_indicator", useUnmergedTree = true).assertDoesNotExist()
            composeRule.onNodeWithText("• • jeda", useUnmergedTree = true).assertDoesNotExist()

            // Next speech line runs 115ms fade-out then fast per-letter reveal
            composeRule.runOnUiThread {
                mascotSetter?.invoke(
                    initialMascotState.copy(
                        activeLine = MascotSpeechLine(
                            id = "fade_test_2",
                            headline = "Fokus!",
                            subline = "Tarik napas dan atur tempo.",
                            expression = MascotExpression.FOCUSED
                        ),
                        speechEventId = 2
                    )
                )
            }
            composeRule.mainClock.advanceTimeBy(90)
            assertEquals("Expected fade-out before typing next line", listOf(1), finishedEvents)

            composeRule.mainClock.advanceTimeBy(650)
            composeRule.waitForIdle()
            assertEquals(listOf(1, 2), finishedEvents)
            composeRule.onNodeWithText("Fokus!", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithText("Tarik napas dan atur tempo.", useUnmergedTree = true).assertIsDisplayed()
        } finally {
            composeRule.mainClock.autoAdvance = true
        }
    }

    @Test
    fun gymViewModel_tapMascot_enforcesTwoSecondSpeechCooldownAgainstSpam() {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (com.google.firebase.FirebaseApp.getApps(ctx).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]
            var latestState: IronPulseUiState? = null
            composeRule.setContent {
                val vmState by viewModel.uiState.collectAsStateWithLifecycle()
                latestState = vmState
            }
            composeRule.waitForIdle()

            val initialEventId = latestState?.mascot?.speechEventId ?: 0
            composeRule.runOnUiThread {
                viewModel.tapMascot()
            }
            composeRule.waitForIdle()

            val afterFirstTap = latestState?.mascot
            assertNotNull(afterFirstTap)
            assertTrue(afterFirstTap!!.speechEventId > initialEventId)
            assertTrue(afterFirstTap.speechCooldownUntilMs > System.currentTimeMillis())

            val firstEventId = afterFirstTap.speechEventId
            // Immediate spam tap within 2000ms must not emit a new speech event
            composeRule.runOnUiThread {
                viewModel.tapMascot()
            }
            composeRule.waitForIdle()
            assertEquals(firstEventId, latestState?.mascot?.speechEventId)
        } finally {
            vmStore.clear()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun animationsContinueRunningWhileScrollingIsActive() {
        val eyeFlow = MutableStateFlow(MascotEyeState())
        val scrollActive = mutableStateOf(true)
        composeRule.mainClock.autoAdvance = false
        try {
            composeRule.setContent {
                IronPulseTheme(
                    prefs = AppPreferences(
                        uiTheme = UiTheme.MATERIAL_YOU,
                        lang = AppLanguage.ID,
                        performance = PerformancePreferences(noAnimations = false, staticMascot = false)
                    )
                ) {
                    CompositionLocalProvider(
                        LocalTabActive provides true,
                        LocalScrollActiveState provides scrollActive
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            AmbientPhaseBackdrop()
                            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                                Box(modifier = Modifier.fillMaxWidth().height(72.dp)) {
                                    HeroAnimatedAtmosphereLayer(
                                        modifier = Modifier.fillMaxSize(),
                                        noAnim = false
                                    )
                                }
                                MascotOrbFace(
                                    mascot = MascotUiState(),
                                    eyeStateFlow = eyeFlow,
                                    isTalking = true,
                                    modifier = Modifier.testTag("scroll_anim_mascot")
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .padding(top = 8.dp)
                                        .testTag("scroll_anim_sheen")
                                ) {
                                    GpuSheenOverlay(active = true)
                                }
                                ProceduralMedalEmblem(
                                    tier = MedalTier.GOLD,
                                    size = 64.dp,
                                    shineEnabled = true,
                                    yawDegrees = 0f,
                                    pitchDegrees = 10f,
                                    rollDegrees = -4f,
                                    ambientFloat3D = true,
                                    modifier = Modifier.testTag("scroll_anim_medal")
                                )
                                ProceduralMedalEmblem(
                                    tier = MedalTier.SILVER,
                                    size = 64.dp,
                                    shineEnabled = true,
                                    yawDegrees = 85f,
                                    pitchDegrees = 16f,
                                    rollDegrees = 6f,
                                    modifier = Modifier.testTag("scroll_anim_medal_edge")
                                )
                                Interactive3DMedalEmblem(
                                    tier = MedalTier.BRONZE,
                                    size = 64.dp,
                                    shineEnabled = true,
                                    modifier = Modifier.testTag("scroll_anim_medal_back")
                                )
                            }
                        }
                    }
                }
            }
            composeRule.mainClock.advanceTimeBy(480)
            composeRule.onNodeWithTag("scroll_anim_mascot").assertIsDisplayed()
            composeRule.onNodeWithTag("scroll_anim_medal").assertIsDisplayed()
            composeRule.onNodeWithTag("scroll_anim_medal_edge").assertIsDisplayed()
            composeRule.onNodeWithTag("scroll_anim_medal_back").assertIsDisplayed()
        } finally {
            composeRule.mainClock.autoAdvance = true
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun amoledStealthChrome_rendersBrandHeaderAndBottomTabs() {
        val restFlow = MutableStateFlow(RestTimerDisplayState())
        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.AMOLED_STEALTH,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                )
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    IronPulseTopBar(
                        activeTab = AppTab.EXERCISES,
                        onLogoClick = {},
                        onOpenSettings = {},
                        onTestAlarm = {}
                    )
                    IronPulseBottomNav(
                        activeTab = AppTab.EXERCISES,
                        restTimerFlow = restFlow,
                        onSelectTab = {}
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("theme_brand_lockup_${UiTheme.AMOLED_STEALTH.wireValue}").assertIsDisplayed()
        composeRule.onNodeWithTag("theme_brand_wordmark_${UiTheme.AMOLED_STEALTH.wireValue}", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("HARI INI", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("JADWAL", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("RIWAYAT", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("GERAKAN", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun gymViewModel_previewMedalUnlock_isNonDestructiveAndClearsCleanly() {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (com.google.firebase.FirebaseApp.getApps(ctx).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]
            var latestState: IronPulseUiState? = null
            composeRule.setContent {
                val vmState by viewModel.uiState.collectAsStateWithLifecycle()
                latestState = vmState
            }
            composeRule.waitForIdle()

            composeRule.runOnUiThread {
                viewModel.previewMedalUnlock(MedalTier.GOLD)
            }
            composeRule.waitForIdle()
            val goldPreview = latestState?.pendingMedalUnlock
            assertNotNull(goldPreview)
            assertEquals(MedalTier.GOLD, goldPreview!!.tier)
            assertEquals(MedalTier.GOLD.thresholdDays, goldPreview.verifiedDays)
            assertTrue(goldPreview.isPreview)

            composeRule.runOnUiThread {
                viewModel.dismissMedalUnlockPreview()
            }
            composeRule.waitForIdle()
            assertNull(latestState?.pendingMedalUnlock)

            composeRule.runOnUiThread {
                viewModel.previewMedalUnlock(MedalTier.SILVER)
            }
            composeRule.waitForIdle()
            val silverPreview = latestState?.pendingMedalUnlock
            assertNotNull(silverPreview)
            assertEquals(MedalTier.SILVER, silverPreview!!.tier)
            assertTrue(silverPreview.isPreview)

            composeRule.runOnUiThread {
                viewModel.confirmMedalUnlockAndFlyToHistory()
            }
            composeRule.waitForIdle()
            assertNull(latestState?.pendingMedalUnlock)
            assertEquals(
                MedalTier.NONE,
                PreferencesStore(ctx).getSeenMedalTier("unauthenticated_preview_test", silverPreview.monthKey)
            )
        } finally {
            vmStore.clear()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun settingsConfigurationSubpage_singleAnimationToggleSyncsAndMedalPreviewIsRemoved() {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (com.google.firebase.FirebaseApp.getApps(ctx).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]
            viewModel.setPerformance(noAnimations = false, noAmbientGlow = false, staticMascot = false)

            composeRule.setContent {
                val vmState by viewModel.uiState.collectAsStateWithLifecycle()
                IronPulseTheme(prefs = vmState.appPrefs) {
                    CompositionLocalProvider(LocalTabActive provides true) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            SettingsScreen(
                                state = vmState.copy(authReady = true, userUid = "u_medal_preview"),
                                viewModel = viewModel,
                                contentPadding = PaddingValues(0.dp),
                                onBack = {},
                                onRequestNotificationPermission = {},
                                onOpenExactAlarmSettings = {},
                                onPickCustomRingtone = {},
                                activeCategory = SettingsCategory.CONFIGURATION
                            )
                        }
                    }
                }
            }

            composeRule.waitForIdle()
            composeRule.onNodeWithTag("medal_animation_preview_card").assertDoesNotExist()
            composeRule.onNodeWithTag("settings_medal_preview_button").assertDoesNotExist()
            composeRule.onNodeWithTag("settings_anim_quick_toggle").assertDoesNotExist()

            // Single performance animation disable toggle lives in PerformanceSettingsCard
            composeRule.onNodeWithTag("settings_list")
                .performScrollToNode(hasTestTag("settings_disable_animations_switch"))
            composeRule.onNodeWithTag("settings_disable_animations_switch")
                .performScrollTo()
                .assertIsOff()
                .performClick()
            composeRule.waitForIdle()
            assertTrue(viewModel.uiState.value.appPrefs.performance.noAnimations)
            composeRule.onNodeWithTag("settings_disable_animations_switch").assertIsOn()

            // Re-enable animations via the same switch
            composeRule.onNodeWithTag("settings_disable_animations_switch").performClick()
            composeRule.waitForIdle()
            assertFalse(viewModel.uiState.value.appPrefs.performance.noAnimations)
            composeRule.onNodeWithTag("settings_disable_animations_switch").assertIsOff()
        } finally {
            vmStore.clear()
        }
    }

    @Test
    fun exerciseSearchIndex_coversAllLibraryMovementsAndFiltersFast() {
        assertTrue(GymPresets.EXERCISE_LIBRARY.size >= 300)
        assertEquals(GymPresets.EXERCISE_LIBRARY.size, GymPresets.EXERCISE_SEARCH_INDEX.size)
        assertTrue(GymPresets.EXERCISE_SEARCH_INDEX.all { entry ->
            entry.searchTextId.isNotBlank() &&
                entry.searchTextEn.isNotBlank() &&
                entry.anatomy.primary.isNotEmpty()
        })

        val benchMatches = GymPresets.EXERCISE_SEARCH_INDEX.filter {
            it.matchesQuery("bench", AppLanguage.EN)
        }
        assertTrue(benchMatches.any { it.template.name == "Barbell Bench Press" })

        val chestMatchesId = GymPresets.EXERCISE_SEARCH_INDEX.filter {
            it.matchesQuery("dada", AppLanguage.ID)
        }
        assertTrue(chestMatchesId.isNotEmpty())
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun scheduleTab_toggleGymDayAndRestDay_updatesStateImmediatelyWithoutCloudAck() {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (com.google.firebase.FirebaseApp.getApps(ctx).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]
            viewModel.setUiTheme(UiTheme.FRUTIGER_AERO)
            viewModel.setLang(AppLanguage.ID)
            viewModel.setPerformance(noAnimations = false, noAmbientGlow = false, staticMascot = false)
            viewModel.seedSchedulesForTesting(
                uid = "u_sched_toggle",
                schedules = GymPresets.createDefaultSchedules("u_sched_toggle")
            )
            viewModel.selectTab(AppTab.SCHEDULE)

            composeRule.setContent {
                val vmState by viewModel.uiState.collectAsStateWithLifecycle()
                val renderedState = vmState.copy(authReady = true, userUid = "u_sched_toggle")
                val saveableStateHolder = rememberSaveableStateHolder()
                val scrollActiveState = remember { mutableStateOf(false) }
                val scheduleListState = rememberLazyListState()
                IronPulseTheme(prefs = renderedState.appPrefs) {
                    CompositionLocalProvider(LocalScrollActiveState provides scrollActiveState) {
                        PersistedTabStage(
                            activeTab = renderedState.activeTab,
                            state = renderedState,
                            noAnim = renderedState.appPrefs.performance.noAnimations,
                            saveableStateHolder = saveableStateHolder,
                            prewarmInBackground = false
                        ) { tab, tabState ->
                            when (tab) {
                                AppTab.SCHEDULE -> ScheduleScreen(
                                    state = tabState,
                                    viewModel = viewModel,
                                    contentPadding = PaddingValues(0.dp),
                                    onOpenExercisesForDay = { day -> viewModel.openExercisesForDay(day) },
                                    listState = scheduleListState
                                )
                                else -> Box(modifier = Modifier.fillMaxSize())
                            }
                        }
                    }
                }
            }

            composeRule.waitForIdle()
            composeRule.onNodeWithTag("schedule_day_selector_strip")
                .performScrollToNode(hasTestTag("schedule_day_selector_mon"))
            composeRule.onNodeWithTag("schedule_day_selector_mon").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("schedule_day_card_mon")
                .performScrollTo()
                .assertIsDisplayed()
            composeRule.onNodeWithTag("schedule_toggle_gym_day_mon")
                .performScrollTo()
                .assertIsDisplayed()
            composeRule.onNodeWithTag("schedule_open_exercises_mon")
                .performScrollTo()
                .assertIsDisplayed()
            assertTrue(viewModel.uiState.value.schedules[DayKey.MON]?.isGymDay == true)

            // Toggle Monday Gym Day -> Rest Day
            composeRule.onNodeWithTag("schedule_toggle_gym_day_mon").performClick()
            composeRule.waitForIdle()
            assertFalse(viewModel.uiState.value.schedules[DayKey.MON]?.isGymDay ?: true)
            assertFalse(viewModel.uiState.value.schedules[DayKey.MON]?.alarmEnabled ?: true)
            composeRule.onNode(
                hasText("Rest Day") and hasAnyAncestor(hasTestTag("schedule_toggle_gym_day_mon")),
                useUnmergedTree = true
            ).assertIsDisplayed()
            composeRule.onNodeWithTag("schedule_open_exercises_mon").assertDoesNotExist()

            // Toggle Monday Rest Day -> Hari Gym
            composeRule.onNodeWithTag("schedule_toggle_gym_day_mon").performClick()
            composeRule.waitForIdle()
            assertTrue(viewModel.uiState.value.schedules[DayKey.MON]?.isGymDay == true)
            composeRule.onNodeWithTag("schedule_open_exercises_mon").assertIsDisplayed()

            // Select Wednesday (default Rest Day) via top selector strip and toggle it to Hari Gym
            composeRule.onNodeWithTag("schedule_day_selector_strip")
                .performScrollToNode(hasTestTag("schedule_day_selector_wed"))
            composeRule.onNodeWithTag("schedule_day_selector_wed").performClick()
            composeRule.waitForIdle()
            assertFalse(viewModel.uiState.value.schedules[DayKey.WED]?.isGymDay ?: true)
            composeRule.onNodeWithTag("schedule_toggle_gym_day_wed")
                .performScrollTo()
                .performClick()
            composeRule.waitForIdle()
            assertTrue(viewModel.uiState.value.schedules[DayKey.WED]?.isGymDay == true)
            composeRule.onNodeWithTag("schedule_open_exercises_wed").assertIsDisplayed()
        } finally {
            vmStore.clear()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun scheduleTab_tapGerakanButton_switchesToExercisesTabWithTargetDaySelectedAndVisible() {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (com.google.firebase.FirebaseApp.getApps(ctx).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]
            viewModel.setUiTheme(UiTheme.MATERIAL_YOU)
            viewModel.setLang(AppLanguage.ID)
            viewModel.setPerformance(noAnimations = false, noAmbientGlow = false, staticMascot = false)
            viewModel.seedSchedulesForTesting(
                uid = "u_sched_nav",
                schedules = GymPresets.createDefaultSchedules("u_sched_nav")
            )
            viewModel.selectTab(AppTab.SCHEDULE)

            composeRule.setContent {
                val vmState by viewModel.uiState.collectAsStateWithLifecycle()
                val renderedState = vmState.copy(authReady = true, userUid = "u_sched_nav")
                val saveableStateHolder = rememberSaveableStateHolder()
                val scrollActiveState = remember { mutableStateOf(false) }
                val scheduleListState = rememberLazyListState()
                val exercisesListState = rememberLazyListState()
                var lastTab by remember { mutableStateOf(renderedState.activeTab) }
                LaunchedEffect(renderedState.activeTab, renderedState.selectedExerciseDayKey) {
                    if (renderedState.activeTab == AppTab.EXERCISES && lastTab != AppTab.EXERCISES) {
                        exercisesListState.scrollToItem(0)
                    }
                    lastTab = renderedState.activeTab
                }
                IronPulseTheme(prefs = renderedState.appPrefs) {
                    CompositionLocalProvider(LocalScrollActiveState provides scrollActiveState) {
                        PersistedTabStage(
                            activeTab = renderedState.activeTab,
                            state = renderedState,
                            noAnim = renderedState.appPrefs.performance.noAnimations,
                            saveableStateHolder = saveableStateHolder,
                            prewarmInBackground = false
                        ) { tab, tabState ->
                            when (tab) {
                                AppTab.SCHEDULE -> ScheduleScreen(
                                    state = tabState,
                                    viewModel = viewModel,
                                    contentPadding = PaddingValues(0.dp),
                                    onOpenExercisesForDay = { day -> viewModel.openExercisesForDay(day) },
                                    listState = scheduleListState
                                )
                                AppTab.EXERCISES -> ExercisesScreen(
                                    state = tabState,
                                    viewModel = viewModel,
                                    contentPadding = PaddingValues(0.dp),
                                    listState = exercisesListState
                                )
                                else -> Box(modifier = Modifier.fillMaxSize())
                            }
                        }
                    }
                }
            }

            composeRule.waitForIdle()
            composeRule.onNodeWithTag("schedule_day_selector_strip")
                .performScrollToNode(hasTestTag("schedule_day_selector_fri"))
            composeRule.onNodeWithTag("schedule_day_selector_fri").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("schedule_open_exercises_fri")
                .performScrollTo()
                .assertIsDisplayed()
                .performClick()
            composeRule.waitForIdle()

            assertEquals(AppTab.EXERCISES, viewModel.uiState.value.activeTab)
            assertEquals(DayKey.FRI, viewModel.uiState.value.selectedExerciseDayKey)
            composeRule.onNodeWithTag("exercises_day_card").assertIsDisplayed()
            composeRule.onNodeWithTag("exercises_day_chip_fri").assertIsDisplayed()
        } finally {
            vmStore.clear()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun scheduleTab_quickPresetsAndCopySchedule_workCleanly() {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (com.google.firebase.FirebaseApp.getApps(ctx).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]
            viewModel.setUiTheme(UiTheme.STUDIO_SLATE)
            viewModel.setLang(AppLanguage.ID)
            viewModel.setPerformance(noAnimations = true, noAmbientGlow = true, staticMascot = true)
            viewModel.seedSchedulesForTesting(
                uid = "u_sched_copy",
                schedules = GymPresets.createDefaultSchedules("u_sched_copy")
            )
            viewModel.selectTab(AppTab.SCHEDULE)

            composeRule.setContent {
                val vmState by viewModel.uiState.collectAsStateWithLifecycle()
                val renderedState = vmState.copy(authReady = true, userUid = "u_sched_copy")
                IronPulseTheme(prefs = renderedState.appPrefs) {
                    ScheduleScreen(
                        state = renderedState,
                        viewModel = viewModel,
                        contentPadding = PaddingValues(0.dp),
                        onOpenExercisesForDay = {}
                    )
                }
            }

            composeRule.waitForIdle()
            composeRule.onNodeWithTag("schedule_day_selector_strip")
                .performScrollToNode(hasTestTag("schedule_day_selector_mon"))
            composeRule.onNodeWithTag("schedule_day_selector_mon").performClick()
            composeRule.waitForIdle()

            // Tap quick focus preset & quick time preset
            composeRule.onNodeWithTag("schedule_focus_preset_upper")
                .performScrollTo()
                .performClick()
            composeRule.onNodeWithTag("schedule_time_preset_0530")
                .performScrollTo()
                .performClick()
            composeRule.waitForIdle()

            assertEquals("Upper Body", viewModel.uiState.value.schedules[DayKey.MON]?.focusTitle)
            assertEquals("05:30", viewModel.uiState.value.schedules[DayKey.MON]?.alarmTime)

            // Copy Monday configuration to Wednesday
            composeRule.onNodeWithTag("schedule_copy_to_btn")
                .performScrollTo()
                .performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("schedule_copy_dialog").assertIsDisplayed()
            composeRule.onNodeWithTag("schedule_copy_target_wed")
                .performScrollTo()
                .performClick()
            composeRule.onNodeWithTag("schedule_copy_confirm_btn").performClick()
            composeRule.waitForIdle()

            val wedAfterCopy = viewModel.uiState.value.schedules[DayKey.WED]
            assertTrue(wedAfterCopy?.isGymDay == true)
            assertEquals("Upper Body", wedAfterCopy?.focusTitle)
            assertEquals("05:30", wedAfterCopy?.alarmTime)
        } finally {
            vmStore.clear()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun workoutScreen_usesSingleFocusHudWithExerciseStripAndNoToggle() {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (com.google.firebase.FirebaseApp.getApps(ctx).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]
            viewModel.setUiTheme(UiTheme.MATERIAL_YOU)
            viewModel.setLang(AppLanguage.ID)
            viewModel.setPerformance(noAnimations = true, noAmbientGlow = true, staticMascot = true)
            viewModel.setWorkoutFocusHudEnabled(false)
            val schedules = GymPresets.createDefaultSchedules("u_workout_hud")
            val activeDay = viewModel.uiState.value.todayDayKey
            val dayExercises = schedules[activeDay]?.exercises.orEmpty()
            val seededSchedules = if (schedules[activeDay]?.isGymDay == true && dayExercises.size >= 2) {
                schedules
            } else {
                val mon = schedules[DayKey.MON]!!
                schedules + (activeDay to mon.copy(dayKey = activeDay))
            }
            val expectedExercises = seededSchedules[activeDay]!!.exercises
            viewModel.seedSchedulesForTesting(
                uid = "u_workout_hud",
                schedules = seededSchedules
            )

            composeRule.setContent {
                val vmState by viewModel.uiState.collectAsStateWithLifecycle()
                val renderedState = vmState.copy(authReady = true, userUid = "u_workout_hud")
                IronPulseTheme(prefs = renderedState.appPrefs) {
                    com.fathan.ironpulse.ui.screens.WorkoutScreen(
                        state = renderedState,
                        viewModel = viewModel,
                        contentPadding = PaddingValues(0.dp),
                        onBackToToday = {},
                        onOpenSchedule = {},
                        onOpenExercisesForDay = {},
                        onOpenHistory = {}
                    )
                }
            }

            composeRule.waitForIdle()
            composeRule.onNodeWithTag("gym_focus_hud_stage").assertIsDisplayed()
            composeRule.onNodeWithTag("hud_exercise_switcher").assertIsDisplayed()
            val switcherBounds = composeRule.onNodeWithTag("hud_exercise_switcher").fetchSemanticsNode().boundsInRoot
            val stageBounds = composeRule.onNodeWithTag("gym_focus_hud_stage").fetchSemanticsNode().boundsInRoot
            assertTrue(
                "Expected hud_exercise_switcher to span edge-to-edge (${switcherBounds.width} > ${stageBounds.width})",
                switcherBounds.left <= 1f && switcherBounds.width > stageBounds.width
            )
            composeRule.onNode(hasTestTag("hud_exercise_title") and hasText(expectedExercises[0].name)).assertIsDisplayed()
            assertEquals(0, composeRule.onAllNodes(hasTestTag("workout_hud_toggle")).fetchSemanticsNodes().size)

            // Switch to second exercise via compact exercise strip
            composeRule.onNodeWithTag("hud_exercise_chip_1").performClick()
            composeRule.waitForIdle()
            composeRule.onNode(hasTestTag("hud_exercise_title") and hasText(expectedExercises[1].name)).assertIsDisplayed()

            // Switch back via Prev button
            composeRule.onNodeWithTag("hud_prev_exercise").performClick()
            composeRule.waitForIdle()
            composeRule.onNode(hasTestTag("hud_exercise_title") and hasText(expectedExercises[0].name)).assertIsDisplayed()
        } finally {
            vmStore.clear()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun exercisesDayRail_spansFullViewportWidthWithoutEdgeClipping() {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (com.google.firebase.FirebaseApp.getApps(ctx).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(ctx)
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
            viewModel.seedSchedulesForTesting(
                uid = "u_ex_rail",
                schedules = GymPresets.createDefaultSchedules("u_ex_rail")
            )

            composeRule.setContent {
                val vmState by viewModel.uiState.collectAsStateWithLifecycle()
                val renderedState = vmState.copy(authReady = true, userUid = "u_ex_rail")
                IronPulseTheme(prefs = renderedState.appPrefs) {
                    ExercisesScreen(
                        state = renderedState,
                        viewModel = viewModel,
                        contentPadding = PaddingValues(0.dp)
                    )
                }
            }

            composeRule.waitForIdle()
            val cardBounds = composeRule.onNodeWithTag("exercises_day_card").fetchSemanticsNode().boundsInRoot
            val railBounds = composeRule.onNodeWithTag("exercises_day_rail").fetchSemanticsNode().boundsInRoot
            assertTrue(
                "Expected exercises_day_rail to span full width (${railBounds.width} > ${cardBounds.width})",
                railBounds.left <= 1f && railBounds.width > cardBounds.width
            )
        } finally {
            vmStore.clear()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun todayScreen_restTimerPresetSelectionCentersLabelsAndWaitsForStart() {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (com.google.firebase.FirebaseApp.getApps(ctx).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(ctx)
        }
        RestTimerService.stop(ctx)
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]
            viewModel.setUiTheme(UiTheme.MATERIAL_YOU)
            viewModel.setLang(AppLanguage.ID)
            viewModel.setPerformance(noAnimations = true, noAmbientGlow = true, staticMascot = true)
            viewModel.seedSchedulesForTesting(
                uid = "u_today_rest",
                schedules = GymPresets.createDefaultSchedules("u_today_rest")
            )

            composeRule.setContent {
                val vmState by viewModel.uiState.collectAsStateWithLifecycle()
                val renderedState = vmState.copy(authReady = true, userUid = "u_today_rest")
                val listState = rememberLazyListState()
                IronPulseTheme(prefs = renderedState.appPrefs) {
                    CompositionLocalProvider(
                        LocalTabActive provides true,
                        LocalTabSettled provides true
                    ) {
                        TodayScreen(
                            state = renderedState,
                            listState = listState,
                            contentPadding = PaddingValues(0.dp),
                            clockSecondsFlow = viewModel.clockSecondsFlow,
                            restTimerFlow = viewModel.restTimerDisplayFlow,
                            mascotEyeFlow = viewModel.mascotEyeFlow,
                            onTapMascot = {},
                            onReplayMascotVoice = {},
                            onSelectRestPreset = { secs, ex -> viewModel.selectRestDurationPreset(secs, ex) },
                            onToggleRestPauseOrStart = { viewModel.toggleRestPauseOrStart() },
                            onAdjustRest = { viewModel.adjustRestTimer(it) },
                            onResetRest = { viewModel.resetRestTimer() },
                            onOpenWorkout = {},
                            onOpenSchedule = {},
                            onOpenExercisesForDay = {}
                        )
                    }
                }
            }

            composeRule.waitForIdle()
            composeRule.onNodeWithTag("today_list")
                .performScrollToNode(hasTestTag("today_rest_timer_card"))
            composeRule.onNodeWithTag("today_rest_timer_card").assertIsDisplayed()
            composeRule.onNodeWithTag("today_rest_toggle_button").performScrollTo().assertIsDisplayed()

            listOf(45, 60, 90, 120).forEach { sec ->
                val chipBounds = composeRule.onNodeWithTag("today_rest_preset_$sec").fetchSemanticsNode().boundsInRoot
                val textBounds = composeRule.onNodeWithTag("today_rest_preset_text_$sec", useUnmergedTree = true)
                    .fetchSemanticsNode().boundsInRoot
                val chipCenter = chipBounds.center
                val textCenter = textBounds.center
                assertTrue(
                    "Expected preset $sec text horizontally centered (chip=${chipCenter.x}, text=${textCenter.x})",
                    abs(chipCenter.x - textCenter.x) <= 4f
                )
                assertTrue(
                    "Expected preset $sec text vertically centered (chip=${chipCenter.y}, text=${textCenter.y})",
                    abs(chipCenter.y - textCenter.y) <= 4f
                )
            }

            val shadowApp = org.robolectric.Shadows.shadowOf(ctx)
            shadowApp.clearStartedServices()

            // Selecting 90s updates Ready duration without starting countdown yet
            composeRule.onNodeWithTag("today_rest_preset_90").performClick()
            composeRule.waitForIdle()
            assertNull("Preset tap must not start RestTimerService", shadowApp.nextStartedService)
            assertFalse(viewModel.restTimerDisplayFlow.value.isActive)
            assertEquals(90, viewModel.restTimerDisplayFlow.value.remainingSeconds)
            composeRule.onNode(
                hasTestTag("today_rest_time_text") and hasText(GymModelHelpers.formatRestDuration(90))
            ).assertIsDisplayed()

            // Pressing Start begins the countdown from the chosen 90s duration
            composeRule.onNodeWithTag("today_rest_toggle_button").performClick()
            composeRule.waitForIdle()
            val startIntent = shadowApp.nextStartedService
            assertNotNull("Start button must start RestTimerService", startIntent)
            assertEquals("com.fathan.ironpulse.timer.START", startIntent!!.action)
            assertEquals(90, startIntent.getIntExtra("extra_seconds", -1))
        } finally {
            RestTimerService.stop(ctx)
            vmStore.clear()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun veloliftSplash_displaysDarkBrandedLaunchAndDismissesAfterTimeout() {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (com.google.firebase.FirebaseApp.getApps(ctx).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]
            viewModel.setUiTheme(UiTheme.FRUTIGER_AERO)
            viewModel.setLang(AppLanguage.ID)
            viewModel.setPerformance(noAnimations = false, noAmbientGlow = false, staticMascot = false)

            val authReadyFlow = MutableStateFlow(false)
            var latestSplashVisible: Boolean? = null

            composeRule.mainClock.autoAdvance = false
            composeRule.setContent {
                val vmState by viewModel.uiState.collectAsStateWithLifecycle()
                val authReady by authReadyFlow.collectAsStateWithLifecycle()
                val renderedState = vmState.copy(authReady = authReady, userUid = null)

                IronPulseTheme(prefs = renderedState.appPrefs) {
                    IronPulseRoot(
                        state = renderedState,
                        viewModel = viewModel,
                        onRequestGoogleSignIn = {},
                        onRequestNotificationPermission = {},
                        onOpenExactAlarmSettings = {},
                        onPickCustomRingtone = {},
                        onSplashVisibleChanged = { latestSplashVisible = it }
                    )
                }
            }

            composeRule.mainClock.advanceTimeByFrame()
            composeRule.waitForIdle()
            composeRule.mainClock.advanceTimeBy(120L)
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("velolift_splash_screen").assertIsDisplayed()
            composeRule.onNodeWithTag("velolift_splash_theme_stage_${UiTheme.FRUTIGER_AERO.wireValue}", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithTag("velolift_splash_emblem", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithTag("velolift_splash_title", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithTag("velolift_splash_skip_button", useUnmergedTree = true).assertIsDisplayed()
            assertEquals(true, latestSplashVisible)

            // Even after >2s, keep splash visible while auth state is still initializing
            composeRule.mainClock.advanceTimeBy(2100L)
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("velolift_splash_screen").assertIsDisplayed()

            // Once auth is ready, splash smoothly exits into AuthScreen
            authReadyFlow.value = true
            composeRule.mainClock.advanceTimeBy(600L)
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("velolift_splash_screen").assertDoesNotExist()
            assertEquals(false, latestSplashVisible)
            composeRule.onNodeWithTag("auth_mascot_greeting_card").assertIsDisplayed()
        } finally {
            composeRule.mainClock.autoAdvance = true
            vmStore.clear()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun veloliftSplash_rendersThemeBackdropAndSkipButtonDismissesIntroImmediately() {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (com.google.firebase.FirebaseApp.getApps(ctx).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]
            viewModel.setUiTheme(UiTheme.GALAXY)
            viewModel.setLang(AppLanguage.ID)
            viewModel.setPerformance(noAnimations = false, noAmbientGlow = false, staticMascot = false)

            var latestSplashVisible: Boolean? = null

            composeRule.mainClock.autoAdvance = false
            composeRule.setContent {
                val vmState by viewModel.uiState.collectAsStateWithLifecycle()
                val renderedState = vmState.copy(authReady = true, userUid = null)

                IronPulseTheme(prefs = renderedState.appPrefs) {
                    IronPulseRoot(
                        state = renderedState,
                        viewModel = viewModel,
                        onRequestGoogleSignIn = {},
                        onRequestNotificationPermission = {},
                        onOpenExactAlarmSettings = {},
                        onPickCustomRingtone = {},
                        onSplashVisibleChanged = { latestSplashVisible = it }
                    )
                }
            }

            composeRule.mainClock.advanceTimeByFrame()
            composeRule.waitForIdle()
            composeRule.mainClock.advanceTimeBy(320L)
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("velolift_splash_screen").assertIsDisplayed()
            composeRule.onNodeWithTag("velolift_splash_theme_stage_${UiTheme.GALAXY.wireValue}", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithTag("velolift_splash_skip_button").assertIsDisplayed().performClick()

            composeRule.mainClock.advanceTimeBy(400L)
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("velolift_splash_screen").assertDoesNotExist()
            assertEquals(false, latestSplashVisible)
        } finally {
            composeRule.mainClock.autoAdvance = true
            vmStore.clear()
        }
    }

    @Test
    fun veloliftSignatureTemplate_appliesOnAmoledStealthAndPersistsExplicitAccent() {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (com.google.firebase.FirebaseApp.getApps(ctx).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]
            viewModel.setUiTheme(UiTheme.AMOLED_STEALTH)
            viewModel.resetThemeCustomization()

            var resolvedAccent: Color? = null

            composeRule.setContent {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                IronPulseTheme(prefs = uiState.appPrefs) {
                    resolvedAccent = LocalIronPulseTokens.current.accentColor
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        ColorPairTemplatesCard(
                            accentColorHex = uiState.appPrefs.accentColorHex,
                            materialTintColorHex = uiState.appPrefs.materialTintColorHex,
                            onSelectTemplate = { viewModel.applyColorTemplate(it) }
                        )
                    }
                }
            }

            composeRule.waitForIdle()
            assertEquals(Color(0xFF00E5FF), resolvedAccent)

            composeRule.onNodeWithTag("color_template_velolift-signature")
                .performScrollTo()
                .performClick()
            composeRule.waitForIdle()

            val prefsAfterTap = viewModel.uiState.value.appPrefs
            assertEquals(UiTheme.AMOLED_STEALTH, prefsAfterTap.uiTheme)
            assertEquals("#C8FF2E", prefsAfterTap.accentColorHex)
            assertEquals("#161A23", prefsAfterTap.materialTintColorHex)
            assertTrue(prefsAfterTap.hasExplicitAccent)
            assertEquals(Color(0xFFC8FF2E), resolvedAccent)

            // Verify persistence across a fresh PreferencesStore instance
            val reloadedPrefs = PreferencesStore(ctx).state.value
            assertEquals("#C8FF2E", reloadedPrefs.accentColorHex)
            assertEquals("#161A23", reloadedPrefs.materialTintColorHex)
            assertTrue(reloadedPrefs.hasExplicitAccent)
        } finally {
            vmStore.clear()
        }
    }

    @Test
    fun bottomNavFuturisticSelector_rendersAndTransitionsAcrossAllThemes() {
        val restFlow = MutableStateFlow(RestTimerDisplayState())
        var themeSetter: ((UiTheme) -> Unit)? = null
        var activeTabState by mutableStateOf(AppTab.TODAY)

        composeRule.mainClock.autoAdvance = false
        try {
            composeRule.setContent {
                var currentTheme by remember { mutableStateOf(UiTheme.AMOLED_STEALTH) }
                themeSetter = { currentTheme = it }
                IronPulseTheme(
                    prefs = AppPreferences(
                        lang = AppLanguage.ID,
                        uiTheme = currentTheme
                    )
                ) {
                    IronPulseBottomNav(
                        activeTab = activeTabState,
                        restTimerFlow = restFlow,
                        onSelectTab = { activeTabState = it }
                    )
                }
            }

            UiTheme.entries.forEach { theme ->
                composeRule.runOnUiThread {
                    activeTabState = AppTab.TODAY
                    themeSetter?.invoke(theme)
                }
                composeRule.waitForIdle()
                composeRule.mainClock.advanceTimeByFrame()
                composeRule.mainClock.advanceTimeBy(120L)
                composeRule.waitForIdle()

                composeRule.onNodeWithTag("os_bottom_nav_${theme.wireValue}").assertIsDisplayed()

                composeRule.onNodeWithText("Jadwal", ignoreCase = true).performClick()
                composeRule.mainClock.advanceTimeBy(160L)
                composeRule.waitForIdle()
                assertEquals(AppTab.SCHEDULE, activeTabState)

                composeRule.onNodeWithText("Statistik", ignoreCase = true).performClick()
                composeRule.mainClock.advanceTimeBy(280L)
                composeRule.waitForIdle()
                assertEquals(AppTab.STATS, activeTabState)

                composeRule.onNodeWithText("Gerakan", ignoreCase = true).performClick()
                composeRule.mainClock.advanceTimeBy(450L)
                composeRule.waitForIdle()
                assertEquals(AppTab.EXERCISES, activeTabState)
            }
        } finally {
            composeRule.mainClock.autoAdvance = true
        }
    }

    @Test
    fun gtaViTheme_locksViceNeonPaletteAndPreservesSavedCustomColors() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val store = PreferencesStore(context)
        store.resetThemeCustomization()
        store.setUiTheme(UiTheme.MATERIAL_YOU)
        store.setAccentColor("#38BDF8")
        store.setMaterialTintColor("#122436")

        store.setUiTheme(UiTheme.GTA_VI)
        assertEquals(UiTheme.GTA_VI, store.state.value.uiTheme)
        assertEquals("#38BDF8", store.state.value.accentColorHex)
        assertEquals("#122436", store.state.value.materialTintColorHex)

        var resolvedAccentLocked = false
        var resolvedFontBadge = ""
        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.GTA_VI,
                    accentColorHex = "#00FF00",
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                ),
                timePhase = DayTimePhase.NIGHT
            ) {
                val t = LocalIronPulseTokens.current
                resolvedAccentLocked = t.accentLocked
                resolvedFontBadge = t.fontPack.osBadgeLabel
                AmbientPhaseBackdrop()
            }
        }
        composeRule.waitForIdle()
        assertTrue("GTA_VI must lock its Dusk Pastel signature palette", resolvedAccentLocked)
        assertEquals("DUSK", resolvedFontBadge)
        composeRule.onNodeWithTag("os_backdrop_gta-vi").assertIsDisplayed()
        store.resetThemeCustomization()
    }

    @Test
    fun workoutRecommendationCalculator_scalesWeightsAndSplitsByBmiExperienceGoalAndEquipment() {
        val bmi = WorkoutRecommendationCalculator.computeBmi(weightKg = 75.0, heightCm = 175.0)
        assertEquals(24.5, bmi, 0.2)

        val beginnerProfile = BodyTrainingProfile(
            weightKg = 65.0,
            heightCm = 170.0,
            experience = GymExperienceLevel.BEGINNER,
            goal = FitnessGoal.MUSCLE_HYPERTROPHY,
            weeklyFrequency = 3,
            preferredGymDays = WorkoutRecommendationCalculator.defaultDaysForFrequency(3),
            equipmentAccess = EquipmentAccessProfile.FULL_GYM
        )
        val experiencedProfile = beginnerProfile.copy(
            weightKg = 88.0,
            experience = GymExperienceLevel.EXPERIENCED,
            goal = FitnessGoal.STRENGTH,
            weeklyFrequency = 5,
            preferredGymDays = WorkoutRecommendationCalculator.defaultDaysForFrequency(5)
        )

        val beginnerPlan = WorkoutRecommendationCalculator.calculateRecommendation(beginnerProfile, "u1", AppLanguage.ID)
        val expPlan = WorkoutRecommendationCalculator.calculateRecommendation(experiencedProfile, "u1", AppLanguage.ID)

        assertEquals(3, beginnerPlan.schedules.values.count { it.isGymDay })
        assertEquals(5, expPlan.schedules.values.count { it.isGymDay })
        assertTrue(expPlan.weightMultiplierUsed > beginnerPlan.weightMultiplierUsed)

        val benchTmpl = GymPresets.EXERCISE_LIBRARY.first { it.name == "Barbell Bench Press" }
        val begBench = WorkoutRecommendationCalculator.computeRecommendedWeightKg(benchTmpl, beginnerProfile)
        val expBench = WorkoutRecommendationCalculator.computeRecommendedWeightKg(benchTmpl, experiencedProfile)
        assertTrue("Experienced strength bench ($expBench) must exceed beginner ($begBench)", expBench > begBench)
        assertEquals(0.0, expBench % 2.5, 0.01)

        val bwProfile = beginnerProfile.copy(
            equipmentAccess = EquipmentAccessProfile.BODYWEIGHT_ONLY,
            weeklyFrequency = 4,
            preferredGymDays = WorkoutRecommendationCalculator.defaultDaysForFrequency(4)
        )
        val bwPlan = WorkoutRecommendationCalculator.calculateRecommendation(bwProfile, "u1", AppLanguage.EN)
        val bwExercises = bwPlan.schedules.values.filter { it.isGymDay }.flatMap { it.exercises }
        assertTrue("Bodyweight plan should substitute barbell lifts", bwExercises.none { it.name.contains("Barbell") })
    }

    @Test
    fun workoutRecommendationCalculator_scalesByGenderAgeJointAndFocusMuscles() {
        val malePrime = BodyTrainingProfile(
            gender = AthleteGender.MALE,
            ageYears = 25,
            weightKg = 78.0,
            heightCm = 178.0,
            experience = GymExperienceLevel.INTERMEDIATE,
            goal = FitnessGoal.MUSCLE_HYPERTROPHY,
            weeklyFrequency = 4,
            preferredGymDays = WorkoutRecommendationCalculator.defaultDaysForFrequency(4),
            equipmentAccess = EquipmentAccessProfile.FULL_GYM,
            jointComfort = JointComfortPreference.STANDARD
        )
        val femalePrime = malePrime.copy(gender = AthleteGender.FEMALE)
        val seniorJointFriendly = malePrime.copy(
            ageYears = 60,
            jointComfort = JointComfortPreference.JOINT_FRIENDLY,
            focusMuscles = setOf(MuscleGroup.LENGAN)
        )

        val benchTmpl = GymPresets.EXERCISE_LIBRARY.first { it.name == "Barbell Bench Press" }
        val maleWeight = WorkoutRecommendationCalculator.computeRecommendedWeightKg(benchTmpl, malePrime)
        val femaleWeight = WorkoutRecommendationCalculator.computeRecommendedWeightKg(benchTmpl, femalePrime)
        val seniorWeight = WorkoutRecommendationCalculator.computeRecommendedWeightKg(benchTmpl, seniorJointFriendly)

        assertTrue("Female starting load ($femaleWeight) should be calibrated below male ($maleWeight)", femaleWeight < maleWeight)
        assertTrue("Senior + joint-friendly load ($seniorWeight) should be lighter than prime standard ($maleWeight)", seniorWeight < maleWeight)

        val jointPlan = WorkoutRecommendationCalculator.calculateRecommendation(seniorJointFriendly, "u_joint", AppLanguage.ID)
        val jointExercises = jointPlan.schedules.values.filter { it.isGymDay }.flatMap { it.exercises }
        assertTrue("Joint-friendly plan should avoid Barbell Back Squat", jointExercises.none { it.name == "Barbell Back Squat" })
        assertTrue("Joint-friendly plan should substitute Leg Press", jointExercises.any { it.name == "Leg Press" })
        assertTrue("Tools text should not be blank", jointPlan.recommendedToolsText(AppLanguage.ID).isNotBlank())
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun tutorialBodyWizard_walks7MascotQuestionsAndCustomizesScheduleBeforeTour() {
        var appliedPlan: CalculatedProgramPlan? = null
        var appliedCustomMap: Map<DayKey, DaySchedule>? = null
        val visitedTabs = mutableListOf<AppTab>()

        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.GTA_VI,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                )
            ) {
                PulseMascotTutorialOverlay(
                    userName = "Fathan",
                    baseMascot = MascotUiState(),
                    mascotEyeFlow = null,
                    startAtWelcomeLanguageStep = true,
                    userId = "u_wiz",
                    initialBodyProfile = BodyTrainingProfile(weightKg = 76.0, heightCm = 176.0),
                    showBodyWizardFirst = true,
                    onApplyPersonalizedSchedule = { plan, custom ->
                        appliedPlan = plan
                        appliedCustomMap = custom
                    },
                    onSelectLanguage = {},
                    onNavigateToStepTab = { visitedTabs.add(it) },
                    onPlayChirp = {},
                    onTapMascotFeedback = {},
                    onComplete = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tutorial_body_wizard").assertIsDisplayed()
        composeRule.onNodeWithTag("wizard_mascot_question_bubble").assertIsDisplayed()

        // Q1: Gender -> Male -> Next
        composeRule.onNodeWithTag("wizard_gender_male").performScrollTo().performClick()
        composeRule.onNodeWithTag("wizard_next_button").performClick()
        composeRule.waitForIdle()

        // Q2: Age -> +1 button + Slider -> Next
        composeRule.onNodeWithTag("wizard_age_slider").assertIsDisplayed()
        composeRule.onNodeWithTag("wizard_age_plus").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("wizard_age_value").assertIsDisplayed()
        composeRule.onNodeWithTag("wizard_next_button").performClick()
        composeRule.waitForIdle()

        // Q3: Height & Weight Sliders + BMI -> Next
        composeRule.onNodeWithTag("wizard_height_slider").assertIsDisplayed()
        composeRule.onNodeWithTag("wizard_weight_slider").assertIsDisplayed()
        composeRule.onNodeWithTag("wizard_bmi_value").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("wizard_next_button").performClick()
        composeRule.waitForIdle()

        // Q4: Gym Experience -> Experienced -> Next
        composeRule.onNodeWithTag("wizard_exp_experienced").performScrollTo().performClick()
        composeRule.onNodeWithTag("wizard_next_button").performClick()
        composeRule.waitForIdle()

        // Q5: Goal & Muscle Focus -> Strength + Chest -> Next
        composeRule.onNodeWithTag("wizard_goal_strength").performScrollTo().performClick()
        composeRule.onNodeWithTag("wizard_focus_DADA").performScrollTo().performClick()
        composeRule.onNodeWithTag("wizard_next_button").performClick()
        composeRule.waitForIdle()

        // Q6: Equipment & Days -> Full Gym + 5x -> Next
        composeRule.onNodeWithTag("wizard_eq_full_gym").performScrollTo().performClick()
        composeRule.onNodeWithTag("wizard_freq_5").performScrollTo().performClick()
        composeRule.onNodeWithTag("wizard_next_button").performClick()
        composeRule.waitForIdle()

        // Q7: Joint Comfort -> Joint Friendly -> Calculate
        composeRule.onNodeWithTag("wizard_joint_joint_friendly").performScrollTo().performClick()
        composeRule.onNodeWithTag("wizard_next_button").performClick()
        composeRule.waitForIdle()

        // Results: Program title & recommended tools visible -> Apply Plan & Start Tour
        composeRule.onNodeWithTag("wizard_recommended_program_title").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("wizard_recommended_tools").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("wizard_apply_schedule_button").performClick()
        composeRule.waitForIdle()

        assertNotNull("Personalized plan should be applied", appliedPlan)
        assertNotNull("Customized schedule map should be passed", appliedCustomMap)
        assertEquals(AthleteGender.MALE, appliedPlan?.profile?.gender)
        assertEquals(25, appliedPlan?.profile?.ageYears)
        assertEquals(GymExperienceLevel.EXPERIENCED, appliedPlan?.profile?.experience)
        assertEquals(FitnessGoal.STRENGTH, appliedPlan?.profile?.goal)
        assertEquals(JointComfortPreference.JOINT_FRIENDLY, appliedPlan?.profile?.jointComfort)
        assertTrue(MuscleGroup.DADA in (appliedPlan?.profile?.focusMuscles ?: emptySet()))
        assertEquals(5, appliedCustomMap?.values?.count { it.isGymDay })

        // Transitions cleanly into 6-step spotlight tour (Today tab)
        composeRule.onNodeWithTag("pulse_tutorial_bubble_dock").assertIsDisplayed()
        composeRule.onNodeWithTag("pulse_tutorial_next_step_button").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun tutorialBodyWizard_standaloneModeAppliesScheduleAndClosesWithoutForcingTour() {
        var appliedCount = 0
        var completedCount = 0
        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.AMOLED_STEALTH,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                )
            ) {
                PulseMascotTutorialOverlay(
                    userName = "Fathan",
                    baseMascot = MascotUiState(),
                    mascotEyeFlow = null,
                    startAtWelcomeLanguageStep = true,
                    userId = "u_standalone",
                    initialBodyProfile = BodyTrainingProfile(isConfigured = true),
                    showBodyWizardFirst = true,
                    standaloneBodyWizard = true,
                    onApplyPersonalizedSchedule = { _, _ -> appliedCount++ },
                    onSelectLanguage = {},
                    onNavigateToStepTab = {},
                    onPlayChirp = {},
                    onTapMascotFeedback = {},
                    onComplete = { completedCount++ }
                )
            }
        }
        composeRule.waitForIdle()
        repeat(7) {
            composeRule.onNodeWithTag("wizard_next_button").performClick()
            composeRule.waitForIdle()
        }
        composeRule.onNodeWithTag("wizard_apply_schedule_button").performClick()
        composeRule.waitForIdle()
        assertEquals(1, appliedCount)
        assertEquals(1, completedCount)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun namePromptModal_rendersFullscreenWithLanguageSwitchAndSubmitsName() {
        var savedName = ""
        var selectedLang = AppLanguage.ID
        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.GTA_VI,
                    lang = selectedLang,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                )
            ) {
                NamePromptModal(
                    initialName = "",
                    mascot = MascotUiState(),
                    onSelectLanguage = { selectedLang = it },
                    onSaveName = { savedName = it }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("name_prompt_fullscreen").assertIsDisplayed()
        composeRule.onNodeWithTag("name_prompt_lang_en").performClick()
        composeRule.waitForIdle()
        assertEquals(AppLanguage.EN, selectedLang)
        composeRule.onNodeWithTag("name_prompt_input").performTextInput("  Raka  ")
        composeRule.onNodeWithTag("name_prompt_submit_button").performClick()
        composeRule.waitForIdle()
        assertEquals("Raka", savedName)
    }

    @Test
    fun preferencesStore_savesExpandedBodyProfileAndFourThemesRenderSurface() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val store = PreferencesStore(context)
        val profile = BodyTrainingProfile(
            weightKg = 74.0,
            heightCm = 175.0,
            experience = GymExperienceLevel.INTERMEDIATE,
            goal = FitnessGoal.STRENGTH,
            weeklyFrequency = 4,
            equipmentAccess = EquipmentAccessProfile.DUMBBELL_HOME,
            isConfigured = true,
            gender = AthleteGender.FEMALE,
            ageYears = 31,
            focusMuscles = setOf(MuscleGroup.KAKI, MuscleGroup.PUNGGUNG),
            jointComfort = JointComfortPreference.JOINT_FRIENDLY
        )
        store.saveBodyProfile("u_prof_roundtrip", profile)
        val loaded = store.loadBodyProfile("u_prof_roundtrip")
        assertEquals(AthleteGender.FEMALE, loaded.gender)
        assertEquals(31, loaded.ageYears)
        assertEquals(setOf(MuscleGroup.KAKI, MuscleGroup.PUNGGUNG), loaded.focusMuscles)
        assertEquals(JointComfortPreference.JOINT_FRIENDLY, loaded.jointComfort)

        var activeTheme by mutableStateOf(UiTheme.AMOLED_STEALTH)
        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = activeTheme,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                ),
                timePhase = DayTimePhase.NIGHT
            ) {
                val t = LocalIronPulseTokens.current
                Box(modifier = Modifier.fillMaxSize().ironGlassSurface(t)) {
                    AmbientPhaseBackdrop()
                }
            }
        }
        UiTheme.entries.forEach { uiTheme ->
            composeRule.runOnIdle { activeTheme = uiTheme }
            composeRule.waitForIdle()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun todayScreen_reimaginedCockpitWeekStripRadialRingAndExpandableRestTimer() {
        val defaultSchedules = GymPresets.createDefaultSchedules("u_cockpit")
        val monSched = defaultSchedules[DayKey.MON] ?: return
        val entries = GymModelHelpers.buildEntriesFromSchedule(monSched.exercises)
        val uiState = IronPulseUiState(
            authReady = true,
            userUid = "u_cockpit",
            dataLoading = false,
            historyLoading = false,
            schedules = defaultSchedules,
            todayDayKey = DayKey.MON,
            todayDateKey = "2026-12-07",
            weeklyStreak = 3,
            effectiveTodayEntries = entries
        )
        val clockFlow = MutableStateFlow(1_733_560_000L)
        val restFlow = MutableStateFlow(RestTimerDisplayState(totalSeconds = 60, remainingSeconds = 60, isActive = false))
        val eyeFlow = MutableStateFlow(MascotEyeState())
        val listState = androidx.compose.foundation.lazy.LazyListState()

        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.AMOLED_STEALTH,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                )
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
                        onSelectRestPreset = { secs, name ->
                            restFlow.value = restFlow.value.copy(
                                totalSeconds = secs,
                                remainingSeconds = secs,
                                exerciseName = name ?: ""
                            )
                        },
                        onToggleRestPauseOrStart = {
                            restFlow.value = restFlow.value.copy(isActive = !restFlow.value.isActive)
                        },
                        onAdjustRest = {},
                        onResetRest = {
                            restFlow.value = restFlow.value.copy(
                                isActive = false,
                                remainingSeconds = restFlow.value.totalSeconds
                            )
                        },
                        onOpenWorkout = {},
                        onOpenSchedule = {},
                        onOpenExercisesForDay = {}
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hero_atmosphere_layer", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("today_hero_clock", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("today_hero_seconds_badge", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("today_weekly_streak_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("today_week_strip").assertDoesNotExist()
        composeRule.onNodeWithTag("today_cockpit_progress_ring").assertIsDisplayed()
        composeRule.onNodeWithTag("start_workout_cta").assertIsDisplayed()

        // Scroll to full-width stacked Mascot (above) and Compact Rest Timer (below)
        composeRule.onNodeWithTag("today_list")
            .performScrollToNode(hasTestTag("today_mascot_card"))
        composeRule.onNodeWithTag("today_mascot_card").assertIsDisplayed()
        val mascotBounds = composeRule.onNodeWithTag("today_mascot_card").fetchSemanticsNode().boundsInRoot
        composeRule.onNodeWithTag("today_list")
            .performScrollToNode(hasTestTag("today_rest_timer_card"))
        composeRule.onNodeWithTag("today_rest_timer_card").assertIsDisplayed()
        val restBounds = composeRule.onNodeWithTag("today_rest_timer_card").fetchSemanticsNode().boundsInRoot
        assertTrue(
            "Expected Rest Timer (${restBounds.top}) stacked below Mascot (${mascotBounds.bottom})",
            restBounds.top >= mascotBounds.bottom - 4f
        )

        composeRule.onNodeWithTag("today_rest_expand_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Expanded idle keeps full-width Rest Timer with collapse button and -15d/+15d controls
        composeRule.onNodeWithTag("today_rest_collapse_button").assertIsDisplayed()
        composeRule.onNodeWithText("-15d").assertIsDisplayed()

        composeRule.onNodeWithTag("today_rest_collapse_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("today_rest_expand_button").assertIsDisplayed()

        // Starting timer auto-expands without manual expand button
        composeRule.onNodeWithTag("today_rest_toggle_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("-15d").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun workoutFocusMode_hidesBottomNavAndTopLeftBackReturnsToPreviousTab() {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (com.google.firebase.FirebaseApp.getApps(ctx).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]
            viewModel.setUiTheme(UiTheme.MATERIAL_YOU)
            viewModel.setLang(AppLanguage.ID)
            viewModel.setPerformance(noAnimations = true, noAmbientGlow = true, staticMascot = true)
            viewModel.chooseLocalStorageMode()

            var latestTab: AppTab? = null
            composeRule.mainClock.autoAdvance = false
            composeRule.setContent {
                val vmState by viewModel.uiState.collectAsStateWithLifecycle()
                val renderedState = vmState.copy(
                    authReady = true,
                    storageMode = StorageMode.LOCAL,
                    dataLoading = false,
                    historyLoading = false,
                    showNamePrompt = false,
                    tutorialOpen = false
                )
                latestTab = renderedState.activeTab

                IronPulseTheme(prefs = renderedState.appPrefs) {
                    IronPulseRoot(
                        state = renderedState,
                        viewModel = viewModel,
                        onRequestGoogleSignIn = {},
                        onRequestNotificationPermission = {},
                        onOpenExactAlarmSettings = {},
                        onPickCustomRingtone = {}
                    )
                }
            }

            // Dismiss launch splash hold (noAnim fast path 180ms < 1100ms)
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.waitForIdle()
            composeRule.mainClock.advanceTimeBy(1100L)
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("velolift_splash_screen").assertDoesNotExist()

            // Start on Today with bottom bar visible
            composeRule.onNodeWithTag("os_bottom_nav_${UiTheme.MATERIAL_YOU.wireValue}").assertIsDisplayed()

            // Switch to History first so we also test returning to the originating tab
            composeRule.runOnUiThread { viewModel.selectTab(AppTab.HISTORY) }
            composeRule.mainClock.advanceTimeBy(120L)
            composeRule.waitForIdle()
            assertEquals(AppTab.HISTORY, latestTab)
            composeRule.onNodeWithTag("os_bottom_nav_${UiTheme.MATERIAL_YOU.wireValue}").assertIsDisplayed()

            // Enter Workout Focus Mode
            composeRule.runOnUiThread { viewModel.openWorkout() }
            composeRule.mainClock.advanceTimeBy(180L)
            composeRule.waitForIdle()
            assertEquals(AppTab.WORKOUT, latestTab)
            composeRule.onNodeWithTag("os_bottom_nav_${UiTheme.MATERIAL_YOU.wireValue}").assertDoesNotExist()
            composeRule.onNodeWithTag("workout_header").assertIsDisplayed()
            composeRule.onNodeWithTag("workout_back_today").assertIsDisplayed().performClick()

            // Top-left back restores previous tab (History) and brings back bottom navigation
            composeRule.mainClock.advanceTimeBy(180L)
            composeRule.waitForIdle()
            assertEquals(AppTab.HISTORY, latestTab)
            composeRule.onNodeWithTag("os_bottom_nav_${UiTheme.MATERIAL_YOU.wireValue}").assertIsDisplayed()
        } finally {
            composeRule.mainClock.autoAdvance = true
            vmStore.clear()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun namePromptModal_preservesEditsOnAsyncInitialNameAndShowsErrorAboveSubmitAcrossThemes() {
        var initialName by mutableStateOf("")
        var activeTheme by mutableStateOf(UiTheme.FRUTIGER_AERO)
        val savedNames = mutableListOf<String>()

        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = activeTheme,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                )
            ) {
                NamePromptModal(
                    initialName = initialName,
                    mascot = MascotUiState(),
                    onSelectLanguage = {},
                    onSaveName = { savedNames += it }
                )
            }
        }
        composeRule.waitForIdle()

        // Blank submit displays error directly above the pinned submit button
        composeRule.onNodeWithTag("name_prompt_submit_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("name_prompt_error").assertIsDisplayed()
        assertTrue(savedNames.isEmpty())

        // User types name, then async profile snapshot arrives with fallback name -> must NOT overwrite input
        composeRule.onNodeWithTag("name_prompt_input").performTextInput("Budi")
        composeRule.runOnIdle {
            initialName = "Atlet Velolift"
        }
        composeRule.waitForIdle()

        // Verify Frutiger Aero IronPulseButton (IronPulseTonalSurface path) submits cleanly
        composeRule.onNodeWithTag("name_prompt_submit_button").performClick()
        composeRule.waitForIdle()
        assertEquals(listOf("Budi"), savedNames)

        // Also verify Material/Studio button path
        composeRule.runOnIdle { activeTheme = UiTheme.AMOLED_STEALTH }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("name_prompt_submit_button").performClick()
        composeRule.waitForIdle()
        assertEquals(listOf("Budi", "Budi"), savedNames)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun googleOnboarding_confirmNameInIronPulseRoot_opensScheduleWizardWithoutGettingStuck() {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        if (com.google.firebase.FirebaseApp.getApps(ctx).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(ctx)
        }
        val vmStore = ViewModelStore()
        try {
            val viewModel = ViewModelProvider(
                vmStore,
                ViewModelProvider.AndroidViewModelFactory(ctx)
            )[GymViewModel::class.java]
            viewModel.setUiTheme(UiTheme.AMOLED_STEALTH)
            viewModel.setLang(AppLanguage.ID)
            viewModel.setPerformance(noAnimations = true, noAmbientGlow = true, staticMascot = true)
            viewModel.seedCloudOnboardingSessionForTesting(
                uid = "u_google_onboarding_repro",
                email = "budi@gmail.com",
                defaultDisplayName = ""
            )

            var latestState: IronPulseUiState? = null
            composeRule.mainClock.autoAdvance = false
            composeRule.setContent {
                val vmState by viewModel.uiState.collectAsStateWithLifecycle()
                latestState = vmState
                IronPulseTheme(prefs = vmState.appPrefs) {
                    IronPulseRoot(
                        state = vmState,
                        viewModel = viewModel,
                        onRequestGoogleSignIn = {},
                        onRequestNotificationPermission = {},
                        onOpenExactAlarmSettings = {},
                        onPickCustomRingtone = {}
                    )
                }
            }

            // Dismiss fast launch splash
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.waitForIdle()
            composeRule.mainClock.advanceTimeBy(1100L)
            composeRule.waitForIdle()

            // User is on NamePromptModal after Google Sign-In
            composeRule.onNodeWithTag("name_prompt_fullscreen").assertIsDisplayed()
            composeRule.onNodeWithTag("name_prompt_input").performTextInput("Budi")
            composeRule.onNodeWithTag("name_prompt_submit_button").assertIsDisplayed().performClick()

            composeRule.mainClock.advanceTimeByFrame()
            composeRule.waitForIdle()
            composeRule.mainClock.advanceTimeBy(250L)
            composeRule.waitForIdle()

            // Must advance immediately to TutorialBodyWizard without getting stuck on NamePromptModal
            composeRule.onNodeWithTag("name_prompt_fullscreen").assertDoesNotExist()
            composeRule.onNodeWithTag("tutorial_body_wizard").assertIsDisplayed()
            assertEquals("Budi", latestState?.profile?.displayName)
            assertEquals(false, latestState?.showNamePrompt)
            assertEquals(true, latestState?.tutorialOpen)
        } finally {
            composeRule.mainClock.autoAdvance = true
            vmStore.clear()
        }
    }

    @Test
    fun bodyAtlasFilterResolver_andHitDetection_mapFocusKeywordsAndBodyZones() {
        val pushGroups = BodyAtlasFilterResolver.resolveRecommendedGroups("Push (Dada & Bahu)", emptyList())
        assertTrue(MuscleGroup.DADA in pushGroups)
        assertTrue(MuscleGroup.BAHU in pushGroups)
        assertTrue(MuscleGroup.LENGAN in pushGroups)

        val legGroups = BodyAtlasFilterResolver.resolveRecommendedGroups("Leg Day & Glutes", emptyList())
        assertTrue(MuscleGroup.KAKI in legGroups)

        val idBackGroups = BodyAtlasFilterResolver.resolveRecommendedGroups("Punggung & Bicep", emptyList())
        assertTrue(MuscleGroup.PUNGGUNG in idBackGroups)
        assertTrue(MuscleGroup.LENGAN in idBackGroups)

        val fallbackGroups = BodyAtlasFilterResolver.resolveRecommendedGroups("Custom Day", listOf(MuscleGroup.CORE))
        assertEquals(setOf(MuscleGroup.CORE), fallbackGroups)

        // Check dual-side symmetric hit-testing on 400x300 canvas with 24px gap
        val canvasW = 400f
        val canvasH = 300f
        val gap = 24f
        val chestTapLeftSide = detectBodyAtlasRegionTap(Offset(94f, 78f), canvasW, canvasH, gap)
        assertTrue("Expected chest region from anterior tap, got $chestTapLeftSide", chestTapLeftSide == MuscleRegion.MID_CHEST || chestTapLeftSide == MuscleRegion.UPPER_CHEST)

        val rearBackTapRightSide = detectBodyAtlasRegionTap(Offset(306f, 96f), canvasW, canvasH, gap)
        assertTrue("Expected back region from posterior tap, got $rearBackTapRightSide", rearBackTapRightSide == MuscleRegion.MID_BACK || rearBackTapRightSide == MuscleRegion.LATS || rearBackTapRightSide == MuscleRegion.TRAPS)
    }

    @Test
    fun preferencesStore_toggleFavoriteExercise_persistsNormalizedNames() {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        val store = PreferencesStore(ctx)
        store.applyBackupPreferences(AppPreferences())

        store.toggleFavoriteExercise("  Barbell Bench Press ")
        assertTrue("barbell bench press" in store.state.value.favoriteExerciseNames)
        assertTrue("barbell bench press" in PreferencesStore(ctx).state.value.favoriteExerciseNames)

        store.toggleFavoriteExercise("Barbell Bench Press")
        assertTrue("barbell bench press" !in store.state.value.favoriteExerciseNames)
        assertTrue("barbell bench press" !in PreferencesStore(ctx).state.value.favoriteExerciseNames)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun exerciseAtlasScreen_supportsAtlasFiltersFavoritesInstantAddAndLiveTargetEditor() {
        var singleAdded by mutableStateOf<PresetExerciseTemplate?>(null)
        var favorites by mutableStateOf(setOf<String>())

        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.STUDIO_SLATE,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                )
            ) {
                ExerciseLibraryFullScreen(
                    lang = AppLanguage.ID,
                    selectedDayLabel = "Senin",
                    existingNames = emptySet(),
                    remainingSlots = 12,
                    selectedDayFocusTitle = "Push",
                    selectedDayMuscleGroups = listOf(MuscleGroup.DADA, MuscleGroup.BAHU),
                    favoriteExerciseNames = favorites,
                    onToggleFavorite = { name ->
                        val norm = name.trim().lowercase()
                        favorites = if (norm in favorites) favorites - norm else favorites + norm
                    },
                    onAddSingle = { singleAdded = it },
                    onAddBatch = {},
                    onDismiss = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("interactive_body_atlas").assertIsDisplayed()
        composeRule.onNodeWithTag("body_atlas_interactive_canvas").assertIsDisplayed()

        // Tap MuscleGroup chip for Legs inside Atlas -> verify Leg sub-region chips appear and leg movement shows
        composeRule.onNodeWithTag("atlas_muscle_chip_KAKI").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("atlas_region_chip_QUADS").assertIsDisplayed()
        composeRule.onNodeWithTag("atlas_reset_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Toggle Today's Focus collection
        composeRule.onNodeWithTag("library_collection_today_focus").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("library_collection_all").performClick()
        composeRule.waitForIdle()

        // Search for Barbell Bench Press, bookmark favorite, and check Favorites collection
        composeRule.onNodeWithTag("exercise_library_search").performTextInput("Barbell Bench Press")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("library_favorite_btn_Barbell Bench Press").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertTrue("barbell bench press" in favorites)

        composeRule.onNodeWithTag("library_collection_favorites").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("atlas_exercise_card_Barbell Bench Press").assertIsDisplayed()

        // Open detail modal, tweak sets & load, then instant add with modified targets
        composeRule.onNodeWithTag("library_detail_btn_Barbell Bench Press").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("exercise_anatomy_detail_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_target_customizer").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_sets_plus").performClick()
        composeRule.onNodeWithTag("detail_weight_plus").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("detail_instant_add_btn").performClick()
        composeRule.waitForIdle()

        val added = singleAdded
        assertTrue("Expected modified Barbell Bench Press via detail instant add", added != null && added.name == "Barbell Bench Press")
        assertEquals(5, added!!.targetSets)
        assertEquals(62.5, added.targetWeightKg, 0.01)
    }

    @Test
    @Config(qualifiers = "w840dp-h1000dp-xxhdpi")
    fun motionLoginScreen_rendersLivingAuraAutoCyclingAndWideSplitLayout() {
        var localClicked = false
        composeRule.mainClock.autoAdvance = false
        try {
            composeRule.setContent {
                IronPulseTheme(
                    prefs = AppPreferences(
                        uiTheme = UiTheme.GALAXY,
                        lang = AppLanguage.ID,
                        performance = PerformancePreferences(noAnimations = false, noAmbientGlow = false, staticMascot = false)
                    )
                ) {
                    AuthScreen(
                        authLoading = false,
                        authError = null,
                        onSelectLang = {},
                        onSignInClick = {},
                        onUseLocalStorageClick = { localClicked = true },
                        mascot = MascotUiState()
                    )
                }
            }

            // Advance past staggered entrance choreography (~600ms)
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.mainClock.advanceTimeBy(750L)
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("auth_living_aura_backdrop").assertIsDisplayed()
            composeRule.onNodeWithTag("auth_split_showcase_card").assertIsDisplayed()
            composeRule.onNodeWithTag("auth_feature_cycle_progress").assertIsDisplayed()
            composeRule.onNodeWithText("Peta Otot & Target Set Presisi").assertIsDisplayed()

            // Advance clock beyond 4.4s auto-cycle interval -> should auto-advance to Tab 1
            composeRule.mainClock.advanceTimeBy(4600L)
            composeRule.waitForIdle()
            composeRule.onNodeWithText("Streak Mingguan & Medali Bulanan").assertIsDisplayed()

            // Manual tap on Tab 2 jumps directly and pauses auto-cycle cleanly
            composeRule.onNodeWithTag("auth_feature_tab_2").performClick()
            composeRule.mainClock.advanceTimeBy(400L)
            composeRule.waitForIdle()
            composeRule.onNodeWithText("Pengingat Hari Gym Otomatis").assertIsDisplayed()

            // Primary Local CTA triggers cleanly
            composeRule.onNodeWithTag("local_storage_mode_button").assertIsDisplayed().performClick()
            assertTrue(localClicked)
        } finally {
            composeRule.mainClock.autoAdvance = true
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun motionLoginScreen_respectsNoAnimationsAndShowsAnimatedErrorFallback() {
        var fallbackClicked = false
        composeRule.setContent {
            IronPulseTheme(
                prefs = AppPreferences(
                    uiTheme = UiTheme.STUDIO_SLATE,
                    studioSlateDarkMode = false,
                    lang = AppLanguage.ID,
                    performance = PerformancePreferences(noAnimations = true, noAmbientGlow = true, staticMascot = true)
                )
            ) {
                AuthScreen(
                    authLoading = false,
                    authError = "Login Google dibatalkan sementara.",
                    onSelectLang = {},
                    onSignInClick = {},
                    onUseLocalStorageClick = { fallbackClicked = true },
                    mascot = MascotUiState()
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("auth_living_aura_backdrop").assertIsDisplayed()
        composeRule.onNodeWithTag("auth_mascot_greeting_card").assertIsDisplayed()
        composeRule.onNodeWithTag("auth_feature_tab_1").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Streak Mingguan & Medali Bulanan").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("auth_error_local_fallback_btn").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(fallbackClicked)
    }
}



