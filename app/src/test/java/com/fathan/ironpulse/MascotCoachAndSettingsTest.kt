package com.fathan.ironpulse

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.fathan.ironpulse.data.AppPreferences
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.MascotPersonality
import com.fathan.ironpulse.model.PerformancePreferences
import com.fathan.ironpulse.model.UiTheme
import com.fathan.ironpulse.ui.components.TodayMascot
import com.fathan.ironpulse.ui.theme.IronPulseTheme
import com.fathan.ironpulse.ui.theme.LocalTabActive
import com.fathan.ironpulse.ui.viewmodel.GymViewModel
import com.fathan.ironpulse.ui.viewmodel.IronPulseUiState
import com.fathan.ironpulse.ui.viewmodel.MascotEyeState
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MascotCoachAndSettingsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun mascotPreferences_toggleVoiceAndPersonalityCleanly() {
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
            var latestState: IronPulseUiState? = null

            composeRule.setContent {
                latestState = viewModel.uiState.collectAsStateWithLifecycle().value
            }
            composeRule.waitForIdle()

            composeRule.runOnUiThread { viewModel.setMascotVoiceEnabled(false) }
            composeRule.waitForIdle()
            assertFalse(latestState!!.appPrefs.mascotVoiceEnabled)

            composeRule.runOnUiThread { viewModel.setMascotVoiceEnabled(true) }
            composeRule.waitForIdle()
            assertTrue(latestState!!.appPrefs.mascotVoiceEnabled)

            composeRule.runOnUiThread { viewModel.setMascotPersonality(MascotPersonality.COACH) }
            composeRule.waitForIdle()
            assertEquals(MascotPersonality.COACH, latestState!!.appPrefs.mascotPersonality)

            composeRule.runOnUiThread { viewModel.setMascotPersonality(MascotPersonality.PARTNER) }
            composeRule.waitForIdle()
            assertEquals(MascotPersonality.PARTNER, latestState!!.appPrefs.mascotPersonality)
        } finally {
            vmStore.clear()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun todayMascot_tapInvokesDirectGreetingCycleWithoutHubModal() {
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
            val eyeFlow = MutableStateFlow(MascotEyeState())
            var tapCount = 0
            var latestState: IronPulseUiState? = null

            composeRule.setContent {
                val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
                latestState = uiState
                IronPulseTheme(
                    prefs = AppPreferences(
                        uiTheme = UiTheme.AMOLED_STEALTH,
                        lang = AppLanguage.ID,
                        performance = PerformancePreferences(
                            noAnimations = true,
                            staticMascot = true
                        )
                    )
                ) {
                    CompositionLocalProvider(LocalTabActive provides true) {
                        TodayMascot(
                            mascot = uiState.mascot,
                            eyeStateFlow = eyeFlow,
                            voiceEnabled = uiState.appPrefs.mascotVoiceEnabled,
                            onTapMascot = {
                                tapCount += 1
                                viewModel.pokeMascotForChat()
                            },
                            onPetMascot = { viewModel.petMascot(true) },
                            onReplayVoice = { viewModel.replayMascotVoice() },
                            onSpeechRevealFinished = { id ->
                                viewModel.onMascotSpeechRevealFinished(id)
                            },
                            modifier = Modifier.testTag("today_mascot_card")
                        )
                    }
                }
            }

            composeRule.waitForIdle()
            val initialEventId = latestState!!.mascot.speechEventId
            composeRule.onNodeWithTag("mascot_orb_${UiTheme.AMOLED_STEALTH.wireValue}", useUnmergedTree = true)
                .assertIsDisplayed()
            composeRule.onNodeWithTag("today_mascot_card").performClick()
            composeRule.waitForIdle()

            assertEquals(1, tapCount)
            assertNotEquals(initialEventId, latestState!!.mascot.speechEventId)
            assertTrue(latestState!!.mascot.activeLine.headline.isNotBlank())
        } finally {
            vmStore.clear()
        }
    }
}
