package com.fathan.ironpulse.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fathan.ironpulse.model.StatsViewMode
import com.fathan.ironpulse.model.StorageMode
import com.fathan.ironpulse.ui.components.ActiveAlarmOverlay
import com.fathan.ironpulse.ui.components.AmbientPhaseBackdrop
import com.fathan.ironpulse.ui.components.AppUpdateDialog
import com.fathan.ironpulse.ui.components.CooldownAlertModal
import com.fathan.ironpulse.ui.components.FloatingMascotDock
import com.fathan.ironpulse.ui.components.IronPulseBottomNav
import com.fathan.ironpulse.ui.components.IronPulseIcon
import com.fathan.ironpulse.ui.components.IronPulseNavigationRail
import com.fathan.ironpulse.ui.components.IronPulseTopBar
import com.fathan.ironpulse.ui.theme.IronPulseTextButton
import com.fathan.ironpulse.ui.components.LocalThemeMotionSpec
import com.fathan.ironpulse.ui.components.LocalTutorialSpotlightRegistry
import com.fathan.ironpulse.ui.components.MedalUnlockCelebrationOverlay
import com.fathan.ironpulse.ui.components.NamePromptModal
import com.fathan.ironpulse.ui.components.OrbBoundsHolder
import com.fathan.ironpulse.ui.components.PulseMascotTutorialOverlay
import com.fathan.ironpulse.ui.components.ThemedIcon
import com.fathan.ironpulse.ui.components.TutorialSpotlightRegistry
import com.fathan.ironpulse.ui.components.VeloliftLaunchSplash
import com.fathan.ironpulse.ui.screens.AuthScreen
import com.fathan.ironpulse.ui.screens.ExerciseLibraryFullScreen
import com.fathan.ironpulse.ui.screens.ExercisesScreen
import com.fathan.ironpulse.ui.screens.HistoryScreen
import com.fathan.ironpulse.ui.screens.ScheduleScreen
import com.fathan.ironpulse.ui.screens.SettingsCategory
import com.fathan.ironpulse.ui.screens.SettingsScreen
import com.fathan.ironpulse.ui.screens.StatsScreen
import com.fathan.ironpulse.ui.screens.TodayScreen
import com.fathan.ironpulse.ui.screens.WorkoutScreen
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.theme.LocalScrollActiveState
import com.fathan.ironpulse.ui.theme.LocalSuppressTabCardFade
import com.fathan.ironpulse.ui.theme.LocalTabActive
import com.fathan.ironpulse.ui.theme.LocalTabSettled
import com.fathan.ironpulse.ui.viewmodel.AppTab
import com.fathan.ironpulse.ui.viewmodel.GymViewModel
import com.fathan.ironpulse.ui.viewmodel.IronPulseUiState
import com.fathan.ironpulse.ui.viewmodel.MascotEyeState
import com.fathan.ironpulse.ui.viewmodel.MascotUiState
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

@Composable
fun IronPulseRoot(
    state: IronPulseUiState,
    viewModel: GymViewModel,
    onRequestGoogleSignIn: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onPickCustomRingtone: () -> Unit,
    onExportBackup: () -> Unit = {},
    onImportBackup: () -> Unit = {},
    onOpenInstallPermissionSettings: () -> Unit = {},
    onSplashVisibleChanged: (Boolean) -> Unit = {}
) {
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations
    val snackbarHostState = remember { SnackbarHostState() }
    val saveableStateHolder = rememberSaveableStateHolder()
    var tabBeforeSettings by remember { mutableStateOf(AppTab.TODAY) }
    var tabBeforeWorkout by remember { mutableStateOf(AppTab.TODAY) }
    var lastObservedTab by remember { mutableStateOf(state.activeTab) }
    var activeSettingsCategory by remember { mutableStateOf<SettingsCategory?>(null) }
    var splashHoldActive by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(state.activeTab) {
        val prev = lastObservedTab
        if (prev != state.activeTab) {
            if (state.activeTab == AppTab.WORKOUT && prev != AppTab.WORKOUT && prev != AppTab.SETTINGS) {
                tabBeforeWorkout = prev
            } else if (state.activeTab == AppTab.SETTINGS && prev != AppTab.SETTINGS) {
                tabBeforeSettings = prev
            }
            lastObservedTab = state.activeTab
        }
    }

    val latestNoAnim by rememberUpdatedState(noAnim)
    LaunchedEffect(Unit) {
        if (splashHoldActive) {
            val startNs = withFrameNanos { it }
            while (splashHoldActive) {
                val nowNs = withFrameNanos { it }
                val holdNs = if (latestNoAnim) 180_000_000L else 2_000_000_000L
                if (nowNs - startNs >= holdNs) break
            }
            splashHoldActive = false
        }
    }

    val showBrandedSplash = splashHoldActive || !state.authReady
    LaunchedEffect(showBrandedSplash) {
        onSplashVisibleChanged(showBrandedSplash)
    }

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(
        state.isSignedIn,
        showBrandedSplash,
        state.showNamePrompt,
        state.tutorialOpen
    ) {
        if (state.isSignedIn && !showBrandedSplash && !state.showNamePrompt && !state.tutorialOpen) {
            delay(650L)
            viewModel.maybeAutoCheckUpdatesAtLaunch()
        }
    }

    val navigateToTab: (AppTab) -> Unit = remember(viewModel, state.activeTab) {
        { target ->
            if (target == AppTab.SETTINGS) {
                if (state.activeTab != AppTab.SETTINGS) {
                    tabBeforeSettings = state.activeTab
                    activeSettingsCategory = null
                }
                viewModel.selectTab(AppTab.SETTINGS)
            } else if (target == AppTab.WORKOUT) {
                if (state.activeTab != AppTab.WORKOUT && state.activeTab != AppTab.SETTINGS) {
                    tabBeforeWorkout = state.activeTab
                }
                viewModel.selectTab(AppTab.WORKOUT)
            } else {
                viewModel.selectTab(target)
            }
        }
    }

    val exitWorkout: () -> Unit = remember(viewModel) {
        {
            val origin = tabBeforeWorkout
            val fallback = if (origin == AppTab.WORKOUT || origin == AppTab.SETTINGS) {
                AppTab.TODAY
            } else {
                origin
            }
            viewModel.selectTab(fallback)
        }
    }

    BackHandler(enabled = state.isSignedIn && state.activeTab != AppTab.TODAY) {
        if (state.activeTab == AppTab.SETTINGS) {
            if (activeSettingsCategory != null) {
                activeSettingsCategory = null
            } else {
                val fallback = if (tabBeforeSettings == AppTab.SETTINGS) AppTab.TODAY else tabBeforeSettings
                viewModel.selectTab(fallback)
            }
        } else if (state.activeTab == AppTab.WORKOUT) {
            exitWorkout()
        } else {
            viewModel.selectTab(AppTab.TODAY)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (!state.authReady) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF111318))
            )
        } else if (!state.isSignedIn) {
            AuthScreen(
                authLoading = state.authLoading,
                authError = state.authError,
                onSelectLang = { viewModel.setLang(it) },
                onSignInClick = onRequestGoogleSignIn,
                onUseLocalStorageClick = { viewModel.chooseLocalStorageMode() },
                mascot = state.mascot,
                mascotEyeFlow = viewModel.mascotEyeFlow
            )
        } else {
                key(state.userUid) {
                    val todayListState = rememberLazyListState()
                    val workoutListState = rememberLazyListState()
                    val scheduleListState = rememberLazyListState()
                    val historyListState = rememberLazyListState()
                    val statsListState = rememberLazyListState()
                    val exercisesListState = rememberLazyListState()
                    val settingsSubTabListStates = remember {
                        (listOf("HUB") + SettingsCategory.entries.map { it.name }).associateWith { LazyListState() }
                    }
                    val homeOrbBoundsHolder = remember { OrbBoundsHolder() }
                    val spotlightRegistry = remember { TutorialSpotlightRegistry() }
                    spotlightRegistry.active = state.tutorialOpen
                    val tourScrollScope = rememberCoroutineScope()
                    var showExerciseLibraryScreen by remember { mutableStateOf(false) }
                    var activeStatsMode by remember { mutableStateOf(StatsViewMode.CHARTS_AND_PR) }
                    var requestedStatsMode by remember { mutableStateOf<StatsViewMode?>(null) }

                    var lastActiveTabForExercisesReset by remember { mutableStateOf(state.activeTab) }
                    LaunchedEffect(state.activeTab, state.selectedExerciseDayKey) {
                        if (state.activeTab != AppTab.EXERCISES) {
                            showExerciseLibraryScreen = false
                        } else if (lastActiveTabForExercisesReset != AppTab.EXERCISES) {
                            exercisesListState.scrollToItem(0)
                        }
                        lastActiveTabForExercisesReset = state.activeTab
                    }

                    LaunchedEffect(
                        state.activeTab,
                        showExerciseLibraryScreen,
                        activeSettingsCategory,
                        activeStatsMode
                    ) {
                        val subView = when (state.activeTab) {
                            AppTab.HISTORY -> "calendar"
                            AppTab.STATS -> activeStatsMode.wireValue
                            AppTab.EXERCISES -> if (showExerciseLibraryScreen) "library" else "day_exercises"
                            AppTab.SETTINGS -> activeSettingsCategory?.name ?: "HUB"
                            else -> null
                        }
                        viewModel.reportMascotScreenContext(state.activeTab, subViewTag = subView)
                    }

                    val modalBlocking = state.showNamePrompt ||
                        state.tutorialOpen ||
                        state.cooldownAlertTarget != null ||
                        state.activeTestAlarm != null ||
                        state.pendingMedalUnlock != null ||
                        showExerciseLibraryScreen

                    val showFloatingMascotState = remember(
                        state.activeTab,
                        state.showNamePrompt,
                        state.tutorialOpen,
                        state.activeTestAlarm,
                        state.pendingMedalUnlock,
                        showExerciseLibraryScreen,
                        todayListState
                    ) {
                        derivedStateOf {
                            val hiddenByModal = state.showNamePrompt ||
                                state.tutorialOpen ||
                                state.activeTestAlarm != null ||
                                state.pendingMedalUnlock != null ||
                                showExerciseLibraryScreen
                            if (hiddenByModal) {
                                false
                            } else if (state.activeTab != AppTab.TODAY) {
                                false
                            } else {
                                todayListState.firstVisibleItemIndex > 0 || todayListState.firstVisibleItemScrollOffset > 460
                            }
                        }
                    }

                    val morphProgressSource = remember { MorphProgressSource() }
                    val homeLandingTickState = remember { mutableIntStateOf(0) }
                    val mascotVoiceSpeaking by viewModel.mascotTtsSpeakingFlow.collectAsStateWithLifecycle()

                    val activeScrollState = when (state.activeTab) {
                        AppTab.TODAY -> todayListState
                        AppTab.WORKOUT -> workoutListState
                        AppTab.SCHEDULE -> scheduleListState
                        AppTab.HISTORY -> historyListState
                        AppTab.STATS -> statsListState
                        AppTab.EXERCISES -> exercisesListState
                        AppTab.SETTINGS -> settingsSubTabListStates[activeSettingsCategory?.name ?: "HUB"]
                    }
                    val isActiveListScrollingState = remember(activeScrollState) {
                        derivedStateOf { activeScrollState?.isScrollInProgress == true }
                    }

                    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

                    CompositionLocalProvider(
                        LocalTutorialSpotlightRegistry provides spotlightRegistry,
                        LocalScrollActiveState provides isActiveListScrollingState
                    ) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isTabletOrWide = maxWidth >= 600.dp
                        val isExpandedSidebar = maxWidth >= 840.dp
                        val showBottomNavOnCompact = !isTabletOrWide &&
                            state.activeTab != AppTab.SETTINGS &&
                            state.activeTab != AppTab.WORKOUT &&
                            !showExerciseLibraryScreen
                        val showSideRailOnWide = isTabletOrWide &&
                            state.activeTab != AppTab.WORKOUT &&
                            !showExerciseLibraryScreen
                        val bottomBarContentHeight = if (showBottomNavOnCompact) 64.dp else 0.dp
                        val innerPadding = remember(statusBarTop, navBarBottom, bottomBarContentHeight) {
                            PaddingValues(
                                top = statusBarTop + 56.dp,
                                bottom = navBarBottom + bottomBarContentHeight
                            )
                        }

                        // LAYER 1: Ambient backdrop + optional left NavigationRail + active/outgoing tab stage
                        Box(modifier = Modifier.fillMaxSize()) {
                            AmbientPhaseBackdrop()

                            Row(modifier = Modifier.fillMaxSize()) {
                                if (showSideRailOnWide) {
                                    IronPulseNavigationRail(
                                        activeTab = state.activeTab,
                                        expandedLabels = isExpandedSidebar,
                                        restTimerFlow = viewModel.restTimerDisplayFlow,
                                        onSelectTab = { navigateToTab(it) },
                                        onOpenSettings = {
                                            if (state.activeTab == AppTab.SETTINGS) {
                                                activeSettingsCategory = null
                                                val fallback = if (tabBeforeSettings == AppTab.SETTINGS) AppTab.TODAY else tabBeforeSettings
                                                viewModel.selectTab(fallback)
                                            } else {
                                                navigateToTab(AppTab.SETTINGS)
                                            }
                                        }
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                ) {
                                    PersistedTabStage(
                                activeTab = state.activeTab,
                                state = state,
                                noAnim = noAnim,
                                saveableStateHolder = saveableStateHolder,
                                renderTab = { tab, tabState ->
                                    when (tab) {
                                        AppTab.TODAY -> TodayScreen(
                                            state = tabState,
                                            listState = todayListState,
                                            contentPadding = innerPadding,
                                            clockSecondsFlow = viewModel.clockSecondsFlow,
                                            restTimerFlow = viewModel.restTimerDisplayFlow,
                                            mascotEyeFlow = viewModel.mascotEyeFlow,
                                            homeOrbAlphaProvider = {
                                                if (state.tutorialOpen || showFloatingMascotState.value || morphProgressSource.state.value > 0.02f) 0f else 1f
                                            },
                                            homeOrbAnimActive = state.activeTab == AppTab.TODAY && !modalBlocking,
                                            homeOrbAnimActiveProvider = {
                                                state.activeTab == AppTab.TODAY &&
                                                    !showFloatingMascotState.value &&
                                                    !modalBlocking
                                            },
                                            homeOrbBoundsHolder = homeOrbBoundsHolder,
                                            homeLandingTick = 0,
                                            homeLandingTickState = homeLandingTickState,
                                            isMascotVoiceSpeaking = mascotVoiceSpeaking,
                                            onMascotSpeechRevealFinished = { eventId -> viewModel.onMascotSpeechRevealFinished(eventId) },
                                            onTapMascot = { viewModel.tapMascot() },
                                            onPetMascot = { viewModel.petMascot(true) },
                                            onReplayMascotVoice = { viewModel.replayMascotVoice() },
                                            onStartRestPreset = { secs, exName ->
                                                viewModel.startManualRestTimer(secs, exName ?: "")
                                            },
                                            onSelectRestPreset = { secs, exName ->
                                                viewModel.selectRestDurationPreset(secs, exName)
                                            },
                                            onToggleRestPauseOrStart = { viewModel.toggleRestPauseOrStart() },
                                            onAdjustRest = { delta -> viewModel.adjustRestTimer(delta) },
                                            onResetRest = { viewModel.resetRestTimer() },
                                            onOpenWorkout = { exId -> viewModel.openWorkout(exId) },
                                            onOpenSchedule = { navigateToTab(AppTab.SCHEDULE) },
                                            onOpenExercisesForDay = { day -> viewModel.openExercisesForDay(day) },
                                            onOpenBodyTracker = {
                                                requestedStatsMode = StatsViewMode.BODY_METRICS
                                                navigateToTab(AppTab.STATS)
                                            }
                                        )

                                        AppTab.WORKOUT -> WorkoutScreen(
                                            state = tabState,
                                            viewModel = viewModel,
                                            contentPadding = innerPadding,
                                            onBackToToday = exitWorkout,
                                            onOpenSchedule = { navigateToTab(AppTab.SCHEDULE) },
                                            onOpenExercisesForDay = { day -> viewModel.openExercisesForDay(day) },
                                            onOpenHistory = { navigateToTab(AppTab.HISTORY) },
                                            listState = workoutListState
                                        )

                                        AppTab.SCHEDULE -> ScheduleScreen(
                                            state = tabState,
                                            viewModel = viewModel,
                                            contentPadding = innerPadding,
                                            onOpenExercisesForDay = { day -> viewModel.openExercisesForDay(day) },
                                            listState = scheduleListState
                                        )

                                        AppTab.HISTORY -> HistoryScreen(
                                            state = tabState,
                                            contentPadding = innerPadding,
                                            onStartTodayWorkout = { viewModel.openWorkout(null) },
                                            listState = historyListState,
                                            landingBurstTick = state.medalLandingBurstTick,
                                            liveSessionElapsedSecondsFlow = viewModel.liveSessionElapsedSecondsFlow,
                                            onMedalSlotPositioned = {}
                                        )

                                        AppTab.STATS -> StatsScreen(
                                            state = tabState,
                                            contentPadding = innerPadding,
                                            listState = statsListState,
                                            onSubModeChanged = { mode ->
                                                activeStatsMode = mode
                                                if (state.activeTab == AppTab.STATS) {
                                                    viewModel.reportMascotScreenContext(
                                                        tab = AppTab.STATS,
                                                        subViewTag = mode.wireValue
                                                    )
                                                }
                                            },
                                            requestedMode = requestedStatsMode,
                                            onConsumeRequestedMode = { requestedStatsMode = null },
                                            onSaveBodyMetric = { entry -> viewModel.saveBodyMetric(entry) },
                                            onDeleteBodyMetric = { dateKey -> viewModel.deleteBodyMetric(dateKey) }
                                        )

                                        AppTab.EXERCISES -> ExercisesScreen(
                                            state = tabState,
                                            viewModel = viewModel,
                                            contentPadding = innerPadding,
                                            listState = exercisesListState,
                                            onOpenLibrary = { showExerciseLibraryScreen = true }
                                        )

                                        AppTab.SETTINGS -> SettingsScreen(
                                            state = tabState,
                                            viewModel = viewModel,
                                            contentPadding = innerPadding,
                                            onBack = {
                                                if (activeSettingsCategory != null) {
                                                    activeSettingsCategory = null
                                                } else {
                                                    val fallback = if (tabBeforeSettings == AppTab.SETTINGS) AppTab.TODAY else tabBeforeSettings
                                                    viewModel.selectTab(fallback)
                                                }
                                            },
                                            onRequestNotificationPermission = onRequestNotificationPermission,
                                            onOpenExactAlarmSettings = onOpenExactAlarmSettings,
                                            onPickCustomRingtone = onPickCustomRingtone,
                                            onRequestGoogleSignIn = onRequestGoogleSignIn,
                                            onExportBackup = onExportBackup,
                                            onImportBackup = onImportBackup,
                                            activeCategory = activeSettingsCategory,
                                            onSelectCategory = { activeSettingsCategory = it },
                                            subTabListStates = settingsSubTabListStates
                                        )
                                    }
                                }
                                    )
                                }
                            }
                        }

                        // LAYER 2: TopBar Chrome
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                        ) {
                            IronPulseTopBar(
                                activeTab = state.activeTab,
                                onLogoClick = { navigateToTab(AppTab.TODAY) },
                                onOpenSettings = {
                                    if (state.activeTab == AppTab.SETTINGS) {
                                        activeSettingsCategory = null
                                        val fallback = if (tabBeforeSettings == AppTab.SETTINGS) AppTab.TODAY else tabBeforeSettings
                                        viewModel.selectTab(fallback)
                                    } else {
                                        navigateToTab(AppTab.SETTINGS)
                                    }
                                },
                                onTestAlarm = { viewModel.triggerInAppTestAlarm() }
                            )
                        }

                        // Floating Offline & Sync Error Banners anchored below TopBar
                        val showOfflineBanner = state.storageMode == StorageMode.CLOUD && state.isOffline
                        AnimatedVisibility(
                            visible = showOfflineBanner || !state.syncError.isNullOrBlank(),
                            enter = if (noAnim) EnterTransition.None else expandVertically(tween(140)) + fadeIn(tween(120)),
                            exit = if (noAnim) ExitTransition.None else shrinkVertically(tween(110)) + fadeOut(tween(100)),
                            modifier = Modifier
                                .widthIn(max = 640.dp)
                                .fillMaxWidth()
                                .align(Alignment.TopCenter)
                                .padding(top = innerPadding.calculateTopPadding() + 8.dp, start = 16.dp, end = 16.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val bannerShape = tokens.adaptiveShape(8.dp)
                                if (showOfflineBanner) {
                                    Surface(
                                        color = Color(0xF01F180A),
                                        border = BorderStroke(1.dp, Color(0x88F59E0B)),
                                        shape = bannerShape,
                                        shadowElevation = 0.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            ThemedIcon(
                                                icon = IronPulseIcon.CLOUD_OFF,
                                                contentDescription = null,
                                                tint = Color(0xFFFBBF24),
                                                size = 16.dp
                                            )
                                            Text(
                                                text = lang.t(
                                                    "Mode Offline — catatan disimpan lokal & akan tersinkronisasi saat online.",
                                                    "Offline mode — logs save locally and sync once connected."
                                                ),
                                                fontSize = 11.5.sp,
                                                color = Color(0xFFFDE68A),
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }

                                val syncErr = state.syncError
                                if (!syncErr.isNullOrBlank()) {
                                    Surface(
                                        color = Color(0xF0220D0E),
                                        border = BorderStroke(1.dp, Color(0x88EF4444)),
                                        shape = bannerShape,
                                        shadowElevation = 0.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            ThemedIcon(
                                                icon = IronPulseIcon.WARNING,
                                                contentDescription = null,
                                                tint = Color(0xFFFCA5A5),
                                                size = 16.dp
                                            )
                                            Text(
                                                text = syncErr,
                                                fontSize = 11.5.sp,
                                                color = Color(0xFFFECACA),
                                                modifier = Modifier.weight(1f)
                                            )
                                            IronPulseTextButton(
                                                onClick = { viewModel.retrySync() },
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                ThemedIcon(IronPulseIcon.REFRESH, contentDescription = null, tint = Color.White, size = 14.dp)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(lang.t("Coba Lagi", "Retry"), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // LAYER 3: Bottom Navigation Bar (Compact screens only; Tablet/Desktop uses Left Navigation Rail)
                        AnimatedVisibility(
                            visible = showBottomNavOnCompact,
                            enter = if (noAnim) EnterTransition.None else slideInVertically(tween(150)) { it } + fadeIn(tween(120)),
                            exit = if (noAnim) ExitTransition.None else slideOutVertically(tween(120)) { it } + fadeOut(tween(100)),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                        ) {
                            IronPulseBottomNav(
                                activeTab = state.activeTab,
                                restTimerFlow = viewModel.restTimerDisplayFlow,
                                onSelectTab = { navigateToTab(it) }
                            )
                        }

                        // LAYER 4: Draggable Floating Mascot Companion Orb (isolated from root recomposition)
                        MascotDockCoordinator(
                            mascot = state.mascot,
                            eyeStateFlow = viewModel.mascotEyeFlow,
                            isVoiceSpeaking = mascotVoiceSpeaking,
                            anchorSideRight = state.appPrefs.floatingOrbSideRight,
                            anchorYRatio = state.appPrefs.floatingOrbYRatio,
                            showFloatingMascotState = showFloatingMascotState,
                            noAnim = noAnim,
                            modalBlocking = modalBlocking,
                            homeOrbBoundsHolder = homeOrbBoundsHolder,
                            morphProgressSource = morphProgressSource,
                            homeLandingTickState = homeLandingTickState,
                            onSpeechRevealFinished = { eventId -> viewModel.onMascotSpeechRevealFinished(eventId) },
                            onTapOrb = { viewModel.tapMascot() },
                            onPetOrb = { viewModel.petMascot(true) },
                            onSaveAnchor = { sideRight, yRatio -> viewModel.setFloatingOrbAnchor(sideRight, yRatio) }
                        )

                        // LAYER 5: Full-Screen Routes & In-Window Modals
                        val rootMotionSpec = LocalThemeMotionSpec.current
                        AnimatedVisibility(
                            visible = showExerciseLibraryScreen,
                            enter = if (noAnim) {
                                EnterTransition.None
                            } else {
                                slideInVertically(tween(rootMotionSpec.modalFadeMs + 40)) { it / 8 } +
                                    scaleIn(initialScale = rootMotionSpec.modalStartScale.coerceAtLeast(0.955f), animationSpec = rootMotionSpec.modalSpring) +
                                    fadeIn(tween(rootMotionSpec.modalFadeMs))
                            },
                            exit = if (noAnim) {
                                ExitTransition.None
                            } else {
                                slideOutVertically(tween(rootMotionSpec.modalFadeMs)) { it / 10 } +
                                    scaleOut(targetScale = 0.975f, animationSpec = tween(rootMotionSpec.modalFadeMs)) +
                                    fadeOut(tween((rootMotionSpec.modalFadeMs - 15).coerceAtLeast(80)))
                            }
                        ) {
                            val selectedDay = state.selectedExerciseDayKey
                            val daySchedule = state.schedules[selectedDay]
                            val dayExercises = daySchedule?.exercises ?: emptyList()
                            ExerciseLibraryFullScreen(
                                lang = lang,
                                selectedDayLabel = selectedDay.label(lang),
                                existingNames = dayExercises.map { it.name.lowercase(Locale.ROOT) }.toSet(),
                                remainingSlots = (30 - dayExercises.size).coerceAtLeast(0),
                                onAddSingle = { tmpl ->
                                    viewModel.addTemplatesToDay(selectedDay, listOf(tmpl))
                                },
                                onAddBatch = { tmpls ->
                                    viewModel.addTemplatesToDay(selectedDay, tmpls)
                                    showExerciseLibraryScreen = false
                                },
                                onDismiss = { showExerciseLibraryScreen = false },
                                selectedDayFocusTitle = daySchedule?.focusTitle.orEmpty(),
                                selectedDayMuscleGroups = dayExercises.map { it.muscleGroup },
                                favoriteExerciseNames = state.appPrefs.favoriteExerciseNames,
                                onToggleFavorite = { name -> viewModel.toggleFavoriteExercise(name) }
                            )
                        }

                        if (state.showNamePrompt) {
                            NamePromptModal(
                                initialName = state.profile?.displayName ?: state.userDisplayName ?: "",
                                mascot = state.mascot,
                                mascotEyeFlow = viewModel.mascotEyeFlow,
                                onSelectLanguage = { viewModel.setLang(it) },
                                onTapMascotFeedback = { viewModel.tapTutorialMascot() },
                                onSaveName = { viewModel.confirmDisplayNameOnboarding(it) }
                            )
                        }

                        if (!state.showNamePrompt && state.tutorialOpen) {
                            PulseMascotTutorialOverlay(
                                userName = state.profile?.displayName?.takeIf { it.isNotBlank() }
                                    ?: state.userDisplayName
                                    ?: "",
                                baseMascot = state.mascot,
                                mascotEyeFlow = viewModel.mascotEyeFlow,
                                startAtWelcomeLanguageStep = state.tutorialStartWithLang,
                                homeOrbBoundsHolder = homeOrbBoundsHolder,
                                spotlightRegistry = spotlightRegistry,
                                userId = state.userUid.orEmpty(),
                                initialBodyProfile = state.bodyProfile,
                                showBodyWizardFirst = state.tutorialStartWithLang,
                                standaloneBodyWizard = state.calculatorStandaloneMode,
                                onApplyPersonalizedSchedule = { plan, customSchedules ->
                                    viewModel.applyPersonalizedSchedule(plan, customSchedules)
                                },
                                onSelectLanguage = { viewModel.setLang(it) },
                                onNavigateToStepTab = { tab ->
                                    navigateToTab(tab)
                                    tourScrollScope.launch {
                                        when (tab) {
                                            AppTab.TODAY -> todayListState.scrollToItem(0)
                                            AppTab.SCHEDULE -> scheduleListState.scrollToItem(0)
                                            AppTab.EXERCISES -> exercisesListState.scrollToItem(0)
                                            AppTab.HISTORY -> historyListState.scrollToItem(0)
                                            AppTab.STATS -> statsListState.scrollToItem(0)
                                            AppTab.SETTINGS -> {
                                                activeSettingsCategory = null
                                                settingsSubTabListStates["HUB"]?.scrollToItem(0)
                                            }
                                            AppTab.WORKOUT -> workoutListState.scrollToItem(0)
                                        }
                                    }
                                },
                                onPlayChirp = { variant -> viewModel.playTutorialChirp(variant) },
                                onTapMascotFeedback = { viewModel.tapTutorialMascot() },
                                onComplete = { viewModel.closeTutorial() }
                            )
                        }

                        val cooldownTarget = state.cooldownAlertTarget
                        if (cooldownTarget != null) {
                            CooldownAlertModal(
                                cooldownSecondsFlow = viewModel.cooldownSecondsFlow,
                                exerciseName = cooldownTarget.exerciseName,
                                setNumber = cooldownTarget.setNumber,
                                bypassesRemaining = cooldownTarget.bypassesRemaining,
                                onBypass = { viewModel.bypassCooldownAndComplete() },
                                onDismiss = { viewModel.dismissCooldownAlert() }
                            )
                        }

                        // Full-Screen In-App Test Alarm Overlay
                        val testAlarm = state.activeTestAlarm
                        if (testAlarm != null) {
                            ActiveAlarmOverlay(
                                alarm = testAlarm,
                                snoozeMinutes = state.profile?.snoozeMinutes ?: 5,
                                onStartWorkout = { viewModel.dismissInAppTestAlarm(openWorkoutAfter = true) },
                                onSnooze = { viewModel.snoozeInAppTestAlarm() },
                                onDismiss = { viewModel.dismissInAppTestAlarm(openWorkoutAfter = false) }
                            )
                        }

                        // Monthly Medal Unlock Overlay -> smooth transition to History Showcase
                        val unlockEvent = state.pendingMedalUnlock
                        if (unlockEvent != null) {
                            MedalUnlockCelebrationOverlay(
                                event = unlockEvent,
                                mascot = state.mascot,
                                mascotEyeFlow = viewModel.mascotEyeFlow,
                                onStartFlightToHistory = { _ ->
                                    viewModel.confirmMedalUnlockAndFlyToHistory()
                                    navigateToTab(AppTab.HISTORY)
                                    tourScrollScope.launch {
                                        historyListState.scrollToItem(0)
                                        viewModel.triggerMedalLandingBurst()
                                    }
                                },
                                onDismissPreview = if (unlockEvent.isPreview) {
                                    { viewModel.dismissMedalUnlockPreview() }
                                } else null
                            )
                        }

                        // In-App Update Modal (GitHub Releases)
                        val appUpdateState by viewModel.appUpdateStateFlow.collectAsStateWithLifecycle()
                        val updateDialogVisible by viewModel.updateDialogVisibleFlow.collectAsStateWithLifecycle()
                        val safeToPresentUpdateModal = !state.showNamePrompt &&
                            !state.tutorialOpen &&
                            state.activeTestAlarm == null &&
                            state.cooldownAlertTarget == null &&
                            state.pendingMedalUnlock == null
                        if (updateDialogVisible && safeToPresentUpdateModal) {
                            AppUpdateDialog(
                                updateState = appUpdateState,
                                installedVersion = viewModel.currentAppVersionName(),
                                onStartDownload = { viewModel.startAppUpdateDownload() },
                                onCancelDownload = { viewModel.cancelAppUpdateDownload() },
                                onRetryCheckOrDownload = {
                                    when (appUpdateState) {
                                        is com.fathan.ironpulse.ui.viewmodel.AppUpdateState.Error -> {
                                            val err = appUpdateState as com.fathan.ironpulse.ui.viewmodel.AppUpdateState.Error
                                            if (err.kind == com.fathan.ironpulse.update.UpdateErrorKind.DOWNLOAD_FAILED) {
                                                viewModel.startAppUpdateDownload()
                                            } else if (err.kind == com.fathan.ironpulse.update.UpdateErrorKind.INSTALL_FAILED) {
                                                viewModel.triggerOrRetryApkInstall()
                                            } else {
                                                viewModel.checkForAppUpdates(manual = true)
                                            }
                                        }
                                        else -> viewModel.checkForAppUpdates(manual = true)
                                    }
                                },
                                onInstallNow = { viewModel.triggerOrRetryApkInstall() },
                                onOpenInstallPermissionSettings = onOpenInstallPermissionSettings,
                                onSkipVersion = { viewModel.skipAvailableUpdateVersion() },
                                onDismiss = { viewModel.dismissUpdateDialog() }
                            )
                        }

                        // Snackbar Host rendered above modals so cloud sync / validation messages remain visible
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(bottom = bottomBarContentHeight + 10.dp)
                                .zIndex(90f)
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showBrandedSplash,
            enter = EnterTransition.None,
            exit = if (noAnim) {
                ExitTransition.None
            } else {
                fadeOut(tween(240)) + scaleOut(targetScale = 1.03f, animationSpec = tween(240))
            },
            modifier = Modifier
                .fillMaxSize()
                .zIndex(100f)
        ) {
            VeloliftLaunchSplash(
                isLoadingStatus = !state.authReady,
                onSkip = { splashHoldActive = false }
            )
        }
    }
}

private class MorphProgressSource {
    var state: State<Float> = mutableFloatStateOf(0f)
}

@Composable
private fun MascotDockCoordinator(
    mascot: MascotUiState,
    eyeStateFlow: StateFlow<MascotEyeState>,
    isVoiceSpeaking: Boolean,
    anchorSideRight: Boolean,
    anchorYRatio: Float,
    showFloatingMascotState: State<Boolean>,
    noAnim: Boolean,
    modalBlocking: Boolean,
    homeOrbBoundsHolder: OrbBoundsHolder,
    morphProgressSource: MorphProgressSource,
    homeLandingTickState: MutableIntState,
    onSpeechRevealFinished: (Int) -> Unit,
    onTapOrb: () -> Unit,
    onPetOrb: () -> Unit,
    onSaveAnchor: (sideRight: Boolean, yRatio: Float) -> Unit
) {
    val showFloatingMascot = showFloatingMascotState.value
    val prevFloatStateRef = remember { booleanArrayOf(showFloatingMascot) }
    var hadStartedReturn by remember { mutableStateOf(false) }

    SideEffect {
        val prev = prevFloatStateRef[0]
        if (prev != showFloatingMascot) {
            if (prev && !showFloatingMascot) {
                hadStartedReturn = true
            } else if (showFloatingMascot) {
                hadStartedReturn = false
            }
            prevFloatStateRef[0] = showFloatingMascot
        }
    }

    val morphTransition = updateTransition(
        targetState = showFloatingMascot,
        label = "mascotMorphTransition"
    )
    LaunchedEffect(
        morphTransition.currentState,
        morphTransition.targetState,
        morphTransition.isRunning,
        noAnim
    ) {
        if (!morphTransition.isRunning &&
            !morphTransition.currentState &&
            !morphTransition.targetState &&
            hadStartedReturn
        ) {
            hadStartedReturn = false
            if (!noAnim) {
                homeLandingTickState.intValue += 1
            }
        }
    }

    val motionSpec = LocalThemeMotionSpec.current
    val morphProgressState = morphTransition.animateFloat(
        transitionSpec = {
            when {
                noAnim -> snap()
                initialState && !targetState -> motionSpec.mascotReturnSpring
                else -> motionSpec.mascotMorphSpring
            }
        },
        label = "mascotMorphProgress"
    ) { floating ->
        if (floating) 1f else 0f
    }
    morphProgressSource.state = morphProgressState

    FloatingMascotDock(
        mascot = mascot,
        eyeStateFlow = eyeStateFlow,
        isVoiceSpeaking = isVoiceSpeaking,
        anchorSideRight = anchorSideRight,
        anchorYRatio = anchorYRatio,
        shouldFloat = showFloatingMascot,
        morphProgressState = morphProgressState,
        homeOrbBoundsHolder = homeOrbBoundsHolder,
        animActive = !modalBlocking,
        onSpeechRevealFinished = onSpeechRevealFinished,
        onTapOrb = onTapOrb,
        onPetOrb = onPetOrb,
        onSaveAnchor = onSaveAnchor
    )
}

private class TabSlotController(initialOffset: Float) {
    val offsetFraction: Animatable<Float, AnimationVector1D> = Animatable(initialOffset)
}

/**
 * Fluid continuous tab stage:
 * - Keeps visited & primary tabs warm in composition so switching tabs never stalls on cold
 *   LazyColumn inflation and never drops frames of the slide animation.
 * - Never fades tabs to alpha=0f or triggers conflicting card opacity wipes; the fluid
 *   side-by-side GPU slide + subtle theme scale/tilt drives the entire transition.
 * - Unplaced when settled offscreen, frozen state when inactive, and excluded from semantics
 *   so hidden tabs burn zero GPU/animation CPU and zero TalkBack/test interference.
 */
@Composable
internal fun PersistedTabStage(
    activeTab: AppTab,
    state: IronPulseUiState,
    noAnim: Boolean,
    saveableStateHolder: SaveableStateHolder,
    prewarmInBackground: Boolean = true,
    onTabOffsetChanged: ((AppTab, Float) -> Unit)? = null,
    renderTab: @Composable (AppTab, IronPulseUiState) -> Unit
) {
    val motionSpec = LocalThemeMotionSpec.current
    val scope = rememberCoroutineScope()
    val slotControllers = remember {
        AppTab.entries.associateWith { tab ->
            TabSlotController(
                initialOffset = when {
                    tab == activeTab -> 0f
                    tab.ordinal > activeTab.ordinal -> 1f
                    else -> -1f
                }
            )
        }
    }
    val warmedTabs = remember { mutableStateListOf<AppTab>().apply { add(activeTab) } }
    if (activeTab !in warmedTabs) {
        warmedTabs.add(activeTab)
    }

    if (prewarmInBackground) {
        val scrollActiveState = LocalScrollActiveState.current
        LaunchedEffect(Unit) {
            delay(if (noAnim) 50L else 180L)
            val warmOrder = listOf(
                AppTab.SCHEDULE,
                AppTab.HISTORY,
                AppTab.STATS,
                AppTab.EXERCISES,
                AppTab.WORKOUT,
                AppTab.SETTINGS
            )
            for (candidate in warmOrder) {
                while (scrollActiveState.value) {
                    delay(60L)
                }
                if (candidate !in warmedTabs) {
                    warmedTabs.add(candidate)
                    withFrameNanos { }
                    delay(28L)
                }
            }
        }
    }

    var lastActiveTab by remember { mutableStateOf(activeTab) }
    var transitionSettled by remember { mutableStateOf(true) }
    var transitionJob by remember { mutableStateOf<Job?>(null) }

    SideEffect {
        if (lastActiveTab != activeTab) {
            val fromTab = lastActiveTab
            lastActiveTab = activeTab
            val dir = if (activeTab.ordinal >= fromTab.ordinal) 1f else -1f
            transitionJob?.cancel()
            if (noAnim) {
                transitionSettled = true
                transitionJob = scope.launch(start = CoroutineStart.UNDISPATCHED) {
                    slotControllers.forEach { (tab, ctrl) ->
                        ctrl.offsetFraction.snapTo(
                            when {
                                tab == activeTab -> 0f
                                tab.ordinal > activeTab.ordinal -> 1f
                                else -> -1f
                            }
                        )
                    }
                }
            } else {
                transitionSettled = false
                transitionJob = scope.launch(start = CoroutineStart.UNDISPATCHED) {
                    val incoming = slotControllers.getValue(activeTab)
                    // Snap incoming to the entry edge only if it was settled offscreen;
                    // if interrupted mid-flight, continue smoothly from its live position.
                    if (!incoming.offsetFraction.isRunning && abs(incoming.offsetFraction.value) >= 0.99f) {
                        incoming.offsetFraction.snapTo(dir)
                    }
                    coroutineScope {
                        slotControllers.forEach { (tab, ctrl) ->
                            when {
                                tab == activeTab -> launch(start = CoroutineStart.UNDISPATCHED) {
                                    ctrl.offsetFraction.animateTo(0f, motionSpec.tabSlideSpring)
                                }
                                tab == fromTab || ctrl.offsetFraction.isRunning || abs(ctrl.offsetFraction.value) < 0.995f -> {
                                    launch(start = CoroutineStart.UNDISPATCHED) {
                                        ctrl.offsetFraction.animateTo(-dir, motionSpec.tabSlideSpring)
                                    }
                                }
                            }
                        }
                    }
                    transitionSettled = true
                }
            }
        }
    }

    CompositionLocalProvider(LocalSuppressTabCardFade provides true) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
        ) {
            warmedTabs.forEach { tab ->
                key(tab) {
                    val isCurrent = tab == activeTab
                    val slot = slotControllers.getValue(tab)
                    var cachedTabState by remember { mutableStateOf(state) }
                    if (isCurrent) {
                        cachedTabState = state
                    }
                    val z = if (isCurrent) 1f else 0.7f
                    val slotModifier = Modifier
                        .fillMaxSize()
                        .zIndex(z)
                        .then(
                            if (isCurrent) {
                                Modifier
                            } else {
                                Modifier
                                    .clearAndSetSemantics {}
                                    .pointerInput(Unit) {
                                        awaitPointerEventScope {
                                            while (true) {
                                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                                event.changes.forEach { it.consume() }
                                            }
                                        }
                                    }
                            }
                        )
                        .layout { measurable, constraints ->
                            val placeable = measurable.measure(constraints)
                            val gapPx = 12.dp.toPx()
                            layout(placeable.width, placeable.height) {
                                val off = slot.offsetFraction.value
                                val running = slot.offsetFraction.isRunning
                                onTabOffsetChanged?.invoke(tab, off)
                                val settledHidden = !isCurrent && !running && abs(off) >= 0.995f
                                if (!settledHidden) {
                                    val w = placeable.width.toFloat().coerceAtLeast(1f)
                                    val h = placeable.height.toFloat().coerceAtLeast(1f)
                                    val absOff = abs(off).coerceIn(0f, 1f)
                                    val scaleTarget = if (isCurrent) {
                                        motionSpec.tabEnterScale
                                    } else {
                                        motionSpec.tabExitScale
                                    }
                                    val s = lerp(1f, scaleTarget, absOff)
                                    val depthAlpha = if (noAnim) 1f else lerp(1f, 0.42f, (absOff * 1.15f).coerceIn(0f, 1f))
                                    val settledAtRest = isCurrent &&
                                        !running &&
                                        abs(off) < 0.001f &&
                                        abs(s - 1f) < 0.001f
                                    if (settledAtRest) {
                                        placeable.place(0, 0)
                                    } else {
                                        placeable.placeWithLayer(0, 0) {
                                            alpha = depthAlpha
                                            translationX = off * (w + gapPx)
                                            translationY = 0f
                                            scaleX = s
                                            scaleY = s
                                            rotationY = 0f
                                            transformOrigin = if (off >= 0f) {
                                                TransformOrigin(0f, 0.5f)
                                            } else {
                                                TransformOrigin(1f, 0.5f)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                    Box(modifier = slotModifier) {
                        CompositionLocalProvider(
                            LocalTabActive provides isCurrent,
                            LocalTabSettled provides (isCurrent && transitionSettled)
                        ) {
                            saveableStateHolder.SaveableStateProvider(key = tab) {
                                renderTab(tab, cachedTabState)
                            }
                        }
                    }
                }
            }
        }
    }
}

