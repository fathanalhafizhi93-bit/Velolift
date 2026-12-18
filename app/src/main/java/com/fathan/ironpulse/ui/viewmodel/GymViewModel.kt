package com.fathan.ironpulse.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import android.os.SystemClock
import androidx.compose.runtime.Immutable
import androidx.core.content.pm.PackageInfoCompat
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fathan.ironpulse.alarm.AlarmScheduler
import com.fathan.ironpulse.audio.MascotTtsSpeaker
import com.fathan.ironpulse.audio.NativeAudioEngine
import com.fathan.ironpulse.data.AppPreferences
import com.fathan.ironpulse.data.BackupCodecErrorReason
import com.fathan.ironpulse.data.BackupPreviewSummary
import com.fathan.ironpulse.data.FirestoreGymRepository
import com.fathan.ironpulse.data.GymCachedSnapshot
import com.fathan.ironpulse.data.GymPresets
import com.fathan.ironpulse.data.LocalGymCacheStore
import com.fathan.ironpulse.data.MascotDialogueContext
import com.fathan.ironpulse.data.MascotDialogues
import com.fathan.ironpulse.data.PreferencesStore
import com.fathan.ironpulse.data.PresetExerciseTemplate
import com.fathan.ironpulse.data.ProgramTemplatePresets
import com.fathan.ironpulse.data.PulseBioState
import com.fathan.ironpulse.data.PulseCoachEngine
import com.fathan.ironpulse.data.PulseMindDecision
import com.fathan.ironpulse.data.PulseMindEngine
import com.fathan.ironpulse.data.PulseSituation
import com.fathan.ironpulse.data.ScheduleProfileStore
import com.fathan.ironpulse.data.VeloliftBackupCodec
import com.fathan.ironpulse.data.VeloliftBackupException
import com.fathan.ironpulse.data.VeloliftBackupPayload
import com.fathan.ironpulse.lib.HapticFeedbackHelper
import com.fathan.ironpulse.model.AnalyticsPeriod
import com.fathan.ironpulse.model.AppIconStyle
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.BarbellToolPreferences
import com.fathan.ironpulse.model.BodyMetricEntry
import com.fathan.ironpulse.model.ClockStyle
import com.fathan.ironpulse.model.BodyMetricsEvaluator
import com.fathan.ironpulse.model.BodyTrainingProfile
import com.fathan.ironpulse.model.BondStage
import com.fathan.ironpulse.model.CalculatedProgramPlan
import com.fathan.ironpulse.model.ClockAnimation
import com.fathan.ironpulse.model.ClockFormat
import com.fathan.ironpulse.model.ColorPairTemplate
import com.fathan.ironpulse.model.CustomRingtone
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.DaySchedule
import com.fathan.ironpulse.model.DayTimeMode
import com.fathan.ironpulse.model.DayTimePhase
import com.fathan.ironpulse.model.ExerciseItem
import com.fathan.ironpulse.model.ExerciseTrackingMode
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.LOCAL_OFFLINE_UID
import com.fathan.ironpulse.model.MascotExpression
import com.fathan.ironpulse.model.MascotMood
import com.fathan.ironpulse.model.MascotPersonality
import com.fathan.ironpulse.model.MascotSpeechLine
import com.fathan.ironpulse.model.StorageMode
import com.fathan.ironpulse.model.MedalTier
import com.fathan.ironpulse.model.MedalUnlockEvent
import com.fathan.ironpulse.model.MonthlyMedalEvaluator
import com.fathan.ironpulse.model.MonthlyMedalSummary
import com.fathan.ironpulse.model.NewPrAchievement
import com.fathan.ironpulse.model.PerformancePresetId
import com.fathan.ironpulse.model.PulseCoachReport
import com.fathan.ironpulse.model.PulseLoadSuggestion
import com.fathan.ironpulse.model.SavedCustomSchedule
import com.fathan.ironpulse.model.ScheduleLibraryState
import com.fathan.ironpulse.model.ScheduleProgramMerger
import com.fathan.ironpulse.model.SessionVerificationResult
import com.fathan.ironpulse.model.ThemeAnimationStyle
import com.fathan.ironpulse.model.TimePhasePose
import com.fathan.ironpulse.model.TimerDirection
import com.fathan.ironpulse.model.UiTheme
import com.fathan.ironpulse.model.UserProfile
import com.fathan.ironpulse.model.VerificationRejectReason
import com.fathan.ironpulse.model.WorkoutAnalyticsEvaluator
import com.fathan.ironpulse.model.WorkoutCtaTheme
import com.fathan.ironpulse.model.WorkoutCtaVariant
import com.fathan.ironpulse.model.WorkoutIntegrityEvaluator
import com.fathan.ironpulse.model.WorkoutLog
import com.fathan.ironpulse.model.WorkoutLogEntry
import com.fathan.ironpulse.model.WorkoutSetLog
import com.fathan.ironpulse.timer.RestTimerService
import com.fathan.ironpulse.timer.RestTimerState
import androidx.annotation.VisibleForTesting
import com.fathan.ironpulse.ui.theme.resolvePhaseThemeTokens
import com.fathan.ironpulse.update.AppUpdateInstaller
import com.fathan.ironpulse.update.AppUpdateReleaseInfo
import com.fathan.ironpulse.update.GitHubAppUpdater
import com.fathan.ironpulse.update.ReleaseFetchOutcome
import com.fathan.ironpulse.update.UpdateErrorKind
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar
import java.util.Date
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.abs

enum class AppTab {
    TODAY,
    WORKOUT,
    SCHEDULE,
    HISTORY,
    STATS,
    EXERCISES,
    SETTINGS
}

@Immutable
data class ExerciseTimerUiState(
    val activeSetNumber: Int = 1,
    val running: Boolean = false,
    val elapsedSeconds: Int = 0,
    val targetSeconds: Int = 60,
    val direction: TimerDirection = TimerDirection.COUNTDOWN,
    val lastStartedEpochMs: Long = 0L
)

@Immutable
data class RestTimerDisplayState(
    val isActive: Boolean = false,
    val remainingSeconds: Int = 60,
    val totalSeconds: Int = 60,
    val exerciseName: String = ""
)

@Immutable
data class CooldownTarget(
    val exerciseId: String,
    val exerciseName: String,
    val setNumber: Int,
    val bypassesRemaining: Int = WorkoutIntegrityEvaluator.MAX_COOLDOWN_BYPASSES_PER_SESSION
)

@Immutable
data class ActiveTestAlarmState(
    val timeLabel: String,
    val focusTitle: String,
    val ringtoneId: String,
    val ringtoneName: String
)

enum class WorkoutCelebrationKind {
    SET_DONE,
    NEW_PR,
    SESSION_COMPLETE
}

@Immutable
data class WorkoutCelebrationEvent(
    val id: Long,
    val kind: WorkoutCelebrationKind,
    val title: String,
    val subtitle: String,
    val badgeText: String = ""
)

@Immutable
data class PendingBackupImport(
    val payload: VeloliftBackupPayload,
    val summary: BackupPreviewSummary
)

sealed interface AppUpdateState {
    data object Idle : AppUpdateState
    data class Checking(val isManual: Boolean) : AppUpdateState
    data class UpToDate(val currentVersion: String, val checkedAtMs: Long) : AppUpdateState
    data class Available(val release: AppUpdateReleaseInfo, val currentVersion: String) : AppUpdateState
    data class Downloading(
        val release: AppUpdateReleaseInfo,
        val bytesDownloaded: Long,
        val totalBytes: Long
    ) : AppUpdateState
    data class ReadyToInstall(val release: AppUpdateReleaseInfo, val apkFilePath: String) : AppUpdateState
    data class NeedsInstallPermission(val release: AppUpdateReleaseInfo, val apkFilePath: String) : AppUpdateState
    data class Error(
        val kind: UpdateErrorKind,
        val detailMessage: String?,
        val isManual: Boolean
    ) : AppUpdateState
}

enum class MascotReaction {
    NONE,
    TAP_BOUNCE,
    COMBO_EXCITED,
    PET_COZY,
    TIP,
    ANNOYED_SHAKE,
    SULK_TURN,
    PR_IMPRESSED
}

@Immutable
data class MascotEyeState(
    val blinkProgress: Float = 0f,
    val glanceX: Float = 0f,
    val glanceY: Float = 0f,
    val headTiltDeg: Float = 0f,
    val reactionKind: MascotReaction = MascotReaction.NONE,
    val reactionTick: Int = 0,
    val isPetting: Boolean = false,
    val comboCount: Int = 0
) {
    val isBlinking: Boolean get() = blinkProgress > 0.52f
    val tapBounce: Boolean get() = reactionKind != MascotReaction.NONE
}

@Immutable
data class MascotUiState(
    val mood: MascotMood = MascotMood.READY,
    val timePhase: DayTimePhase = DayTimePhase.MORNING,
    val urgentMood: MascotMood? = null,
    val activeTimePose: TimePhasePose = TimePhasePose.PERK,
    val personality: MascotPersonality = MascotPersonality.PARTNER,
    val phaseColorHex: String = "#FBBF24",
    val activeLine: MascotSpeechLine = MascotSpeechLine("init", "Siap Latihan!", "Ayo bangun momentum hari ini."),
    val speechEventId: Int = 0,
    val isDialogueLocked: Boolean = false,
    val shouldSpeakAfterReveal: Boolean = false,
    val speechCooldownUntilMs: Long = 0L
)

@Immutable
data class ThemeUiSpec(
    val prefs: AppPreferences = AppPreferences(),
    val timePhase: DayTimePhase = DayTimePhase.MORNING
)

@Immutable
data class IronPulseUiState(
    val authReady: Boolean = false,
    val userUid: String? = null,
    val userEmail: String? = null,
    val userDisplayName: String? = null,
    val dataLoading: Boolean = true,
    val historyLoading: Boolean = true,
    val authLoading: Boolean = false,
    val authError: String? = null,
    val syncError: String? = null,
    val isOffline: Boolean = false,
    val storageMode: StorageMode = StorageMode.UNSELECTED,
    val profile: UserProfile? = null,
    val schedules: Map<DayKey, DaySchedule> = emptyMap(),
    val customRingtones: List<CustomRingtone> = emptyList(),
    val todayDayKey: DayKey = GymModelHelpers.getTodayDayKey(),
    val todayDateKey: String = GymModelHelpers.formatLocalDateKey(),
    val timePhase: DayTimePhase = DayTimePhase.MORNING,
    val todayLog: WorkoutLog? = null,
    val effectiveTodayEntries: List<WorkoutLogEntry> = emptyList(),
    val workoutHistory: List<WorkoutLog> = emptyList(),
    val weeklyStreak: Int = 0,
    val appPrefs: AppPreferences = AppPreferences(),
    val activeTab: AppTab = AppTab.TODAY,
    val focusedWorkoutExerciseId: String? = null,
    val selectedExerciseDayKey: DayKey = GymModelHelpers.getTodayDayKey(),
    val showNamePrompt: Boolean = false,
    val tutorialOpen: Boolean = false,
    val tutorialStartWithLang: Boolean = true,
    val calculatorStandaloneMode: Boolean = false,
    val showAboutDialog: Boolean = false,
    val activeTestAlarm: ActiveTestAlarmState? = null,
    val cooldownAlertTarget: CooldownTarget? = null,
    val previewingRingtoneId: String? = null,
    val uploadingRingtone: Boolean = false,
    val hasNotificationPermission: Boolean = true,
    val canScheduleExactAlarms: Boolean = true,
    val mascot: MascotUiState = MascotUiState(),
    val savedCustomSchedules: List<SavedCustomSchedule> = emptyList(),
    val activeScheduleProfileId: String? = null,
    val activeScheduleProfileName: String? = null,
    val applyingScheduleProfile: Boolean = false,
    val todayVerification: SessionVerificationResult = SessionVerificationResult(
        isVerified = false,
        verifiedExercises = 0,
        verifiedSets = 0,
        totalCompletedSets = 0,
        fastTappedSets = 0,
        verifiedTimerSeconds = 0,
        effectiveDurationSeconds = 0,
        serverDateValid = true,
        rejectReason = VerificationRejectReason.NO_COMPLETED_SETS
    ),
    val currentMonthMedal: MonthlyMedalSummary? = null,
    val pendingMedalUnlock: MedalUnlockEvent? = null,
    val medalLandingBurstTick: Int = 0,
    val liveSessionElapsedSeconds: Int = 0,
    val bodyProfile: BodyTrainingProfile = BodyTrainingProfile(),
    val bodyMetrics: List<BodyMetricEntry> = emptyList(),
    val pulseCoachReport: PulseCoachReport = PulseCoachReport(
        momentumScore = 0,
        momentumLabelId = "Belum Aktif",
        momentumLabelEn = "No Sessions Yet",
        sessionsLast30Days = 0,
        topProgressLift = null,
        topProgressDeltaPct = null,
        plateauLifts = emptyList(),
        pushPullRatio = null,
        strengthToBodyweightRatio = null,
        bodyWeightTrendKg = null,
        primaryHeadlineId = "Siap Mulai Pelacakan",
        primaryHeadlineEn = "Ready to Track Progress",
        primaryDetailId = "Catat sesi latihanmu untuk membuka analisis Pulse.",
        primaryDetailEn = "Log a workout session to unlock Pulse analysis."
    )
) {
    val isSignedIn: Boolean get() = userUid != null
    val isLocalMode: Boolean get() = storageMode == StorageMode.LOCAL
}

class GymViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = FirestoreGymRepository(application)
    private val prefsStore = PreferencesStore(application)
    private val localCacheStore = LocalGymCacheStore(application)
    private val scheduleProfileStore = ScheduleProfileStore(application)
    private val audioEngine = NativeAudioEngine(application)
    private val ttsSpeaker = MascotTtsSpeaker(application)
    val haptics = HapticFeedbackHelper(application)
    private val writeMutex = Mutex()

    private val _authReady = MutableStateFlow(false)
    private val _user = MutableStateFlow<FirebaseUser?>(null)
    private val _dataLoading = MutableStateFlow(true)
    private val _historyLoading = MutableStateFlow(true)
    private val _authLoading = MutableStateFlow(false)
    private val _authError = MutableStateFlow<String?>(null)
    private val _syncError = MutableStateFlow<String?>(null)
    private val _isOffline = MutableStateFlow(false)

    private val _profile = MutableStateFlow<UserProfile?>(null)
    private val _schedules = MutableStateFlow<Map<DayKey, DaySchedule>>(emptyMap())
    private val _customRingtones = MutableStateFlow<List<CustomRingtone>>(emptyList())
    private val _todayDayKey = MutableStateFlow(GymModelHelpers.getTodayDayKey())
    private val _todayDateKey = MutableStateFlow(GymModelHelpers.formatLocalDateKey())
    private val _timePhase = MutableStateFlow(
        GymModelHelpers.resolveDayTimePhase(prefsStore.state.value.todayThemeMode, Calendar.getInstance())
    )
    private val _clockSeconds = MutableStateFlow(System.currentTimeMillis() / 1000L)
    private val _todayLog = MutableStateFlow<WorkoutLog?>(null)
    private val _workoutHistory = MutableStateFlow<List<WorkoutLog>>(emptyList())
    private val _weeklyStreak = MutableStateFlow(0)
    private val _exerciseTimers = MutableStateFlow<Map<String, ExerciseTimerUiState>>(emptyMap())

    private val _restIdleRemaining = MutableStateFlow(60)
    private val _restIdleTotal = MutableStateFlow(60)
    private val _restIdleExercise = MutableStateFlow("")

    private val _activeTab = MutableStateFlow(AppTab.TODAY)
    private val _focusedWorkoutExerciseId = MutableStateFlow<String?>(null)
    private val _selectedExerciseDayKey = MutableStateFlow(GymModelHelpers.getTodayDayKey())
    private val _showNamePrompt = MutableStateFlow(false)
    private val _tutorialOpen = MutableStateFlow(false)
    private val _tutorialStartWithLang = MutableStateFlow(true)
    private val _calculatorStandaloneMode = MutableStateFlow(false)
    private val _showAboutDialog = MutableStateFlow(false)
    private val _activeTestAlarm = MutableStateFlow<ActiveTestAlarmState?>(null)
    private val _cooldownUntilMs = MutableStateFlow(0L)
    private val _cooldownSeconds = MutableStateFlow(0)
    private val _cooldownAlertTarget = MutableStateFlow<CooldownTarget?>(null)
    private val _previewingRingtoneId = MutableStateFlow<String?>(null)
    private val _uploadingRingtone = MutableStateFlow(false)
    private val _hasNotifPerm = MutableStateFlow(true)
    private val _canExactAlarm = MutableStateFlow(true)

    private val _mascotState = MutableStateFlow(
        MascotUiState(personality = prefsStore.state.value.mascotPersonality)
    )
    private val _mascotEyeState = MutableStateFlow(MascotEyeState())
    private val _pulseBioState = MutableStateFlow(PulseBioState())
    private val _scheduleLibrary = MutableStateFlow(ScheduleLibraryState())
    private val _applyingScheduleProfile = MutableStateFlow(false)
    private val _bodyProfile = MutableStateFlow(BodyTrainingProfile())
    private val _bodyMetrics = MutableStateFlow<List<BodyMetricEntry>>(emptyList())
    private val _liveSessionElapsedSeconds = MutableStateFlow(0)
    private val _pendingMedalUnlock = MutableStateFlow<MedalUnlockEvent?>(null)
    private val _medalLandingBurstTick = MutableStateFlow(0)
    private val _workoutCelebration = MutableStateFlow<WorkoutCelebrationEvent?>(null)
    private val _pendingBackupImport = MutableStateFlow<PendingBackupImport?>(null)
    private val _backupBusy = MutableStateFlow(false)
    private val _appUpdateState = MutableStateFlow<AppUpdateState>(AppUpdateState.Idle)
    private val _updateDialogVisible = MutableStateFlow(false)
    private val _installApkEvents = MutableSharedFlow<File>(extraBufferCapacity = 2)
    private val celebrationSeq = AtomicLong(0L)

    private var updateCheckJob: Job? = null
    private var updateDownloadJob: Job? = null
    private var autoUpdateCheckedThisLaunch = false
    private var lastCandidateRelease: AppUpdateReleaseInfo? = null

    @VisibleForTesting
    internal var releaseFetcherOverride: (suspend (repoSlug: String, currentVersion: String) -> ReleaseFetchOutcome)? = null

    @VisibleForTesting
    internal var currentTimeMsProvider: () -> Long = { System.currentTimeMillis() }

    private var sessionGuardDateKey: String = ""
    private var sessionFirstSetElapsedMs: Long = 0L
    private var sessionLastVerifiedSetElapsedMs: Long = 0L
    private var sessionBypassesUsed: Int = 0
    private var lastAutoVerifySaveDateKey: String = ""

    val clockSecondsFlow: StateFlow<Long> = _clockSeconds.asStateFlow()
    val exerciseTimersFlow: StateFlow<Map<String, ExerciseTimerUiState>> = _exerciseTimers.asStateFlow()
    val cooldownSecondsFlow: StateFlow<Int> = _cooldownSeconds.asStateFlow()
    val liveSessionElapsedSecondsFlow: StateFlow<Int> = _liveSessionElapsedSeconds.asStateFlow()
    val mascotEyeFlow: StateFlow<MascotEyeState> = _mascotEyeState.asStateFlow()
    val mascotTtsSpeakingFlow: StateFlow<Boolean> = ttsSpeaker.isSpeakingFlow
    val workoutCelebrationFlow: StateFlow<WorkoutCelebrationEvent?> = _workoutCelebration.asStateFlow()
    val pendingBackupImportFlow: StateFlow<PendingBackupImport?> = _pendingBackupImport.asStateFlow()
    val backupBusyFlow: StateFlow<Boolean> = _backupBusy.asStateFlow()
    val appUpdateStateFlow: StateFlow<AppUpdateState> = _appUpdateState.asStateFlow()
    val updateDialogVisibleFlow: StateFlow<Boolean> = _updateDialogVisible.asStateFlow()
    val installApkEvents: SharedFlow<File> = _installApkEvents.asSharedFlow()

    val themeUiFlow: StateFlow<ThemeUiSpec> = combine(prefsStore.state, _timePhase) { prefs, phase ->
        ThemeUiSpec(prefs = prefs, timePhase = phase)
    }.distinctUntilChanged().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ThemeUiSpec(prefs = prefsStore.state.value, timePhase = _timePhase.value)
    )

    val restTimerDisplayFlow: StateFlow<RestTimerDisplayState> = combine(
        RestTimerService.state,
        _restIdleRemaining,
        _restIdleTotal,
        _restIdleExercise
    ) { rest, idleRem, idleTotal, idleLabel ->
        if (rest.isActive) {
            RestTimerDisplayState(
                isActive = true,
                remainingSeconds = rest.remainingSeconds,
                totalSeconds = rest.totalSeconds.coerceAtLeast(1),
                exerciseName = rest.exerciseName
            )
        } else {
            RestTimerDisplayState(
                isActive = false,
                remainingSeconds = idleRem,
                totalSeconds = idleTotal.coerceAtLeast(1),
                exerciseName = idleLabel
            )
        }
    }.distinctUntilChanged().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RestTimerDisplayState()
    )

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 10)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private var userSyncJob: Job? = null
    private var cacheSaveJob: Job? = null
    private var signInJob: Job? = null
    private var activeSyncedUid: String? = null
    private var lastRestCompletionTick: Long = 0L
    private var preHydratedUid: String? = null
    private var preHydratedCached: GymCachedSnapshot? = null
    private val pendingScheduleEdits = ConcurrentHashMap<DayKey, Pair<Long, DaySchedule>>()
    private val pendingConfirmedNames = ConcurrentHashMap<String, String>()
    private val scheduleEditSeq = AtomicLong(0L)
    private var testUserUidOverride: String? = null
    private var testCloudSessionUidOverride: String? = null

    private fun resolveActiveUid(): String? =
        _user.value?.uid
            ?: (if (prefsStore.state.value.storageMode == StorageMode.LOCAL) LOCAL_OFFLINE_UID else null)
            ?: testUserUidOverride
            ?: testCloudSessionUidOverride

    private fun isLocalOnlySession(uid: String? = resolveActiveUid()): Boolean =
        _user.value == null &&
            testCloudSessionUidOverride == null &&
            (uid == LOCAL_OFFLINE_UID || testUserUidOverride != null)

    @VisibleForTesting
    internal fun seedSchedulesForTesting(
        uid: String,
        schedules: Map<DayKey, DaySchedule>
    ) {
        testCloudSessionUidOverride = null
        testUserUidOverride = uid
        pendingScheduleEdits.clear()
        _schedules.value = schedules
        _dataLoading.value = false
    }

    @VisibleForTesting
    internal fun seedCloudOnboardingSessionForTesting(
        uid: String,
        email: String = "athlete@example.com",
        defaultDisplayName: String = ""
    ) {
        testUserUidOverride = null
        testCloudSessionUidOverride = uid
        prefsStore.setStorageMode(StorageMode.CLOUD)
        prefsStore.setNameConfirmed(uid, false)
        prefsStore.setTutorialSeen(uid, false)
        pendingConfirmedNames.clear()
        _authReady.value = true
        _profile.value = UserProfile(
            userId = uid,
            displayName = defaultDisplayName,
            email = email
        )
        _schedules.value = GymPresets.createDefaultSchedules(uid)
        _showNamePrompt.value = true
        _tutorialOpen.value = false
        _dataLoading.value = false
        _historyLoading.value = false
    }

    // Mascot internal timers & pools
    private var mascotPhasePoseIdx: Int = 0
    private var mascotQuoteRoll: Int = (0..96).random()
    private val recentPoseIndices = ArrayDeque<Int>()
    private val recentLineIds = ArrayDeque<String>()
    private val tapTimestampsMs = ArrayDeque<Long>()
    private var dialogueLockedUntilMs: Long = 0L
    private var lastAutoChatAtMs: Long = 0L
    private var lastSilentPoseAtMs: Long = 0L
    private var nightWakeReturnJob: Job? = null
    private var mascotReactionClearJob: Job? = null
    private var lastObservedTimePhase: DayTimePhase? = null
    private var initialGreetingFired = false
    private var lastMascotTapAtMs: Long = 0L
    private var mascotComboCount: Int = 0
    private var speechCooldownUntilMs: Long = 0L
    private var pendingSpeakEventId: Int = -1
    private var lastSpokenEventId: Int = -1
    private var currentSubViewTag: String? = null
    private var currentScreenDetailLabel: String? = null
    private var lastReportedContextKey: String = ""
    private var lastContextRemarkAtMs: Long = 0L
    private var loadedRelationshipUid: String? = null

    private fun ensureMascotRelationshipLoaded(uid: String) {
        if (uid.isBlank() || loadedRelationshipUid == uid) return
        loadedRelationshipUid = uid
        val snap = prefsStore.loadMascotRelationship(uid)
        _pulseBioState.value = _pulseBioState.value.copy(
            bond = snap.bondScore,
            interactionCount = snap.interactionCount,
            lastMetDayKey = snap.lastMetDayKey
        )
    }

    private fun persistMascotRelationship(bio: PulseBioState) {
        val uid = resolveActiveUid() ?: return
        prefsStore.saveMascotRelationship(
            uid = uid,
            bondScore = bio.bond,
            interactionCount = bio.interactionCount,
            lastMetDayKey = bio.lastMetDayKey
        )
    }

    private data class CoreCloudState(
        val authReady: Boolean,
        val user: FirebaseUser?,
        val dataLoading: Boolean,
        val historyLoading: Boolean,
        val authLoading: Boolean,
        val authError: String?,
        val syncError: String?,
        val isOffline: Boolean,
        val profile: UserProfile?,
        val schedules: Map<DayKey, DaySchedule>,
        val customRingtones: List<CustomRingtone>
    )

    private data class WorkoutRuntimeState(
        val todayDayKey: DayKey,
        val todayDateKey: String,
        val timePhase: DayTimePhase,
        val todayLog: WorkoutLog?,
        val workoutHistory: List<WorkoutLog>,
        val weeklyStreak: Int
    )

    private data class ShellUiState(
        val appPrefs: AppPreferences,
        val activeTab: AppTab,
        val focusedExerciseId: String?,
        val selectedExerciseDayKey: DayKey,
        val showNamePrompt: Boolean,
        val tutorialOpen: Boolean,
        val tutorialStartWithLang: Boolean,
        val calculatorStandaloneMode: Boolean,
        val showAboutDialog: Boolean,
        val activeTestAlarm: ActiveTestAlarmState?,
        val cooldownAlertTarget: CooldownTarget?,
        val previewingRingtoneId: String?,
        val uploadingRingtone: Boolean,
        val hasNotifPerm: Boolean,
        val canExactAlarm: Boolean,
        val mascot: MascotUiState,
        val pendingMedalUnlock: MedalUnlockEvent?,
        val medalLandingBurstTick: Int
    )

    private val cloudFlow = combine(
        combine(_authReady, _user, _dataLoading, _historyLoading, _authLoading) { r, u, d, h, a ->
            listOf(r, u, d, h, a)
        },
        combine(_authError, _syncError, _isOffline, _profile, _schedules) { ae, se, off, p, s ->
            listOf(ae, se, off, p, s)
        },
        _customRingtones
    ) { g1, g2, tones ->
        @Suppress("UNCHECKED_CAST")
        CoreCloudState(
            authReady = g1[0] as Boolean,
            user = g1[1] as FirebaseUser?,
            dataLoading = g1[2] as Boolean,
            historyLoading = g1[3] as Boolean,
            authLoading = g1[4] as Boolean,
            authError = g2[0] as String?,
            syncError = g2[1] as String?,
            isOffline = g2[2] as Boolean,
            profile = g2[3] as UserProfile?,
            schedules = g2[4] as Map<DayKey, DaySchedule>,
            customRingtones = tones
        )
    }

    private val runtimeFlow = combine(
        _todayDayKey,
        _todayDateKey,
        _timePhase,
        _todayLog,
        _workoutHistory
    ) { d, dt, phase, tl, wh ->
        arrayOf(d, dt, phase, tl, wh)
    }.combine(_weeklyStreak) { arr, streak ->
        @Suppress("UNCHECKED_CAST")
        WorkoutRuntimeState(
            todayDayKey = arr[0] as DayKey,
            todayDateKey = arr[1] as String,
            timePhase = arr[2] as DayTimePhase,
            todayLog = arr[3] as WorkoutLog?,
            workoutHistory = arr[4] as List<WorkoutLog>,
            weeklyStreak = streak
        )
    }

    private val shellFlow = combine(
        combine(prefsStore.state, _activeTab, _focusedWorkoutExerciseId, _selectedExerciseDayKey) { pr, tab, foc, eday ->
            listOf(pr, tab, foc, eday)
        },
        combine(_showNamePrompt, _tutorialOpen, _tutorialStartWithLang, _calculatorStandaloneMode, _showAboutDialog) { np, to, tl, cs, ab ->
            listOf(np, to, tl, cs, ab)
        },
        combine(_activeTestAlarm, _cooldownAlertTarget, _previewingRingtoneId, _uploadingRingtone) { ta, ca, pr, up ->
            listOf(ta, ca, pr, up)
        },
        combine(_hasNotifPerm, _canExactAlarm, _mascotState) { hn, ce, ms ->
            Triple(hn, ce, ms)
        },
        combine(_pendingMedalUnlock, _medalLandingBurstTick) { pm, lb ->
            pm to lb
        }
    ) { g1, g2, g3, g4, g5 ->
        @Suppress("UNCHECKED_CAST")
        ShellUiState(
            appPrefs = g1[0] as AppPreferences,
            activeTab = g1[1] as AppTab,
            focusedExerciseId = g1[2] as String?,
            selectedExerciseDayKey = g1[3] as DayKey,
            showNamePrompt = g2[0] as Boolean,
            tutorialOpen = g2[1] as Boolean,
            tutorialStartWithLang = g2[2] as Boolean,
            calculatorStandaloneMode = g2[3] as Boolean,
            showAboutDialog = g2[4] as Boolean,
            activeTestAlarm = g3[0] as ActiveTestAlarmState?,
            cooldownAlertTarget = g3[1] as CooldownTarget?,
            previewingRingtoneId = g3[2] as String?,
            uploadingRingtone = g3[3] as Boolean,
            hasNotifPerm = g4.first,
            canExactAlarm = g4.second,
            mascot = g4.third,
            pendingMedalUnlock = g5.first,
            medalLandingBurstTick = g5.second
        )
    }

    init {
        haptics.enabled = prefsStore.state.value.hapticsEnabled
        initializeInitialPose()
        hydrateSyncAtLaunch()
    }

    private fun hydrateSyncAtLaunch() {
        val syncUser = runCatching { repo.auth.currentUser }.getOrNull()
        _user.value = syncUser
        _authReady.value = true
        if (syncUser == null) {
            if (prefsStore.state.value.storageMode == StorageMode.LOCAL) {
                hydrateLocalOfflineSessionSync()
            } else {
                _dataLoading.value = false
                _historyLoading.value = false
            }
            return
        }
        if (prefsStore.state.value.storageMode != StorageMode.CLOUD) {
            prefsStore.setStorageMode(StorageMode.CLOUD)
        }
        val uid = syncUser.uid
        ensureMascotRelationshipLoaded(uid)
        val nameConfirmed = prefsStore.isNameConfirmed(uid)
        val tutorialSeen = prefsStore.isTutorialSeen(uid)
        _showNamePrompt.value = !nameConfirmed
        if (nameConfirmed && !tutorialSeen) {
            _tutorialStartWithLang.value = true
            _tutorialOpen.value = true
        }
        val cached = runCatching { localCacheStore.loadSnapshot(uid) }.getOrNull()
        _scheduleLibrary.value = runCatching { scheduleProfileStore.load(uid) }
            .getOrDefault(ScheduleLibraryState())
        _bodyProfile.value = runCatching { prefsStore.loadBodyProfile(uid) }
            .getOrDefault(BodyTrainingProfile())
        preHydratedUid = uid
        preHydratedCached = cached
        val hasWarmCache = cached != null && (
            cached.schedules.isNotEmpty() ||
                cached.profile != null ||
                cached.workoutHistory.isNotEmpty()
            )
        if (hasWarmCache && cached != null) {
            if (cached.profile != null) _profile.value = cached.profile
            _schedules.value = if (cached.schedules.size == DayKey.entries.size) {
                cached.schedules
            } else {
                GymPresets.createDefaultSchedules(uid) + cached.schedules
            }
            _customRingtones.value = cached.customRingtones
            _workoutHistory.value = cached.workoutHistory
            _weeklyStreak.value = cached.weeklyStreak
            _bodyMetrics.value = cached.bodyMetrics
            if (cached.todayDateKey == _todayDateKey.value) {
                _todayLog.value = cached.todayLog
            }
            _dataLoading.value = false
            _historyLoading.value = false
            syncNativeAlarmsIfReady()
            refreshMascotDialogueOnly()
            if (cached.profile != null && !_showNamePrompt.value && !_tutorialOpen.value) {
                initialGreetingFired = true
                updateMascotSpeech(playChirp = false, speakTts = false, lockDialogue = false)
            }
        } else {
            _schedules.value = GymPresets.createDefaultSchedules(uid)
            _dataLoading.value = false
            _historyLoading.value = true
            refreshMascotDialogueOnly()
        }
    }

    private fun hydrateLocalOfflineSessionSync() {
        val uid = LOCAL_OFFLINE_UID
        activeSyncedUid = uid
        ensureMascotRelationshipLoaded(uid)
        _syncError.value = null
        _authError.value = null
        val nameConfirmed = prefsStore.isNameConfirmed(uid)
        val tutorialSeen = prefsStore.isTutorialSeen(uid)
        _showNamePrompt.value = !nameConfirmed
        if (nameConfirmed && !tutorialSeen) {
            _tutorialStartWithLang.value = true
            _tutorialOpen.value = true
        } else {
            _tutorialOpen.value = false
        }
        _scheduleLibrary.value = runCatching { scheduleProfileStore.load(uid) }
            .getOrDefault(ScheduleLibraryState())
        _bodyProfile.value = runCatching { prefsStore.loadBodyProfile(uid) }
            .getOrDefault(BodyTrainingProfile())
        val cached = runCatching { localCacheStore.loadSnapshot(uid) }.getOrNull()
        if (cached != null) {
            _profile.value = cached.profile ?: UserProfile(
                userId = uid,
                displayName = "",
                email = "local@device"
            )
            _schedules.value = if (cached.schedules.size == DayKey.entries.size) {
                cached.schedules
            } else {
                GymPresets.createDefaultSchedules(uid) + cached.schedules
            }
            _customRingtones.value = cached.customRingtones
            _workoutHistory.value = cached.workoutHistory
            _weeklyStreak.value = if (cached.weeklyStreak > 0) {
                cached.weeklyStreak
            } else {
                GymModelHelpers.computeWeeklyStreak(cached.workoutHistory)
            }
            _bodyMetrics.value = cached.bodyMetrics
            _todayLog.value = if (cached.todayDateKey == _todayDateKey.value) cached.todayLog else null
        } else {
            _profile.value = UserProfile(
                userId = uid,
                displayName = "",
                email = "local@device"
            )
            _schedules.value = GymPresets.createDefaultSchedules(uid)
            _customRingtones.value = emptyList()
            _workoutHistory.value = emptyList()
            _weeklyStreak.value = 0
            _bodyMetrics.value = emptyList()
            _todayLog.value = null
            scheduleCachePersist(uid, markInitialized = true)
        }
        _dataLoading.value = false
        _historyLoading.value = false
        syncNativeAlarmsIfReady()
        refreshMascotDialogueOnly()
        if (!_showNamePrompt.value && !_tutorialOpen.value) {
            initialGreetingFired = true
            updateMascotSpeech(playChirp = false, speakTts = false, lockDialogue = false)
        }
    }

    private fun buildInitialUiState(): IronPulseUiState {
        val u = _user.value
        val mode = prefsStore.state.value.storageMode
        val activeUid = u?.uid
            ?: (if (mode == StorageMode.LOCAL) LOCAL_OFFLINE_UID else null)
            ?: testUserUidOverride
            ?: testCloudSessionUidOverride
        val scheds = _schedules.value
        val todaySched = scheds[_todayDayKey.value]
        val entries = if (todaySched != null) {
            GymModelHelpers.buildEntriesFromSchedule(
                exercises = todaySched.exercises,
                existingEntries = _todayLog.value?.entries ?: emptyList()
            )
        } else {
            emptyList()
        }
        return IronPulseUiState(
            authReady = _authReady.value,
            userUid = activeUid,
            userEmail = u?.email ?: if (mode == StorageMode.LOCAL) "local@device" else null,
            userDisplayName = u?.displayName ?: _profile.value?.displayName,
            dataLoading = _dataLoading.value,
            historyLoading = _historyLoading.value,
            storageMode = mode,
            profile = _profile.value,
            schedules = scheds,
            customRingtones = _customRingtones.value,
            todayDayKey = _todayDayKey.value,
            todayDateKey = _todayDateKey.value,
            timePhase = _timePhase.value,
            todayLog = _todayLog.value,
            effectiveTodayEntries = entries,
            workoutHistory = _workoutHistory.value,
            weeklyStreak = _weeklyStreak.value,
            appPrefs = prefsStore.state.value,
            activeTab = AppTab.TODAY,
            selectedExerciseDayKey = _selectedExerciseDayKey.value,
            showNamePrompt = _showNamePrompt.value,
            tutorialOpen = _tutorialOpen.value,
            tutorialStartWithLang = _tutorialStartWithLang.value,
            calculatorStandaloneMode = _calculatorStandaloneMode.value,
            mascot = _mascotState.value,
            savedCustomSchedules = _scheduleLibrary.value.savedSchedules,
            activeScheduleProfileId = _scheduleLibrary.value.activeProfileId,
            activeScheduleProfileName = _scheduleLibrary.value.activeProfileName,
            applyingScheduleProfile = _applyingScheduleProfile.value,
            bodyProfile = _bodyProfile.value,
            bodyMetrics = _bodyMetrics.value
        )
    }

    private data class LibAndBodyBundle(
        val library: ScheduleLibraryState,
        val applying: Boolean,
        val bodyProfile: BodyTrainingProfile,
        val bodyMetrics: List<BodyMetricEntry>
    )

    val uiState: StateFlow<IronPulseUiState> = combine(
        cloudFlow,
        runtimeFlow,
        shellFlow,
        combine(_scheduleLibrary, _applyingScheduleProfile, _bodyProfile, _bodyMetrics) { lib, applying, bodyProf, metrics ->
            LibAndBodyBundle(lib, applying, bodyProf, metrics)
        }
    ) { cloud, run, shell, libBundle ->
        val schedLib = libBundle.library
        val applyingSched = libBundle.applying
        val bodyProfile = libBundle.bodyProfile
        val bodyMetrics = libBundle.bodyMetrics
        haptics.enabled = shell.appPrefs.hapticsEnabled
        val mode = shell.appPrefs.storageMode
        val activeUid = cloud.user?.uid
            ?: (if (mode == StorageMode.LOCAL) LOCAL_OFFLINE_UID else null)
            ?: testUserUidOverride
            ?: testCloudSessionUidOverride
        val todaySched = cloud.schedules[run.todayDayKey]
        val entries = if (todaySched != null) {
            GymModelHelpers.buildEntriesFromSchedule(
                exercises = todaySched.exercises,
                existingEntries = run.todayLog?.entries ?: emptyList()
            )
        } else {
            emptyList()
        }
        val syntheticTodayLog = WorkoutLog(
            userId = activeUid.orEmpty(),
            dateKey = run.todayDateKey,
            dayKey = run.todayDayKey,
            focusTitle = todaySched?.focusTitle ?: run.todayLog?.focusTitle ?: "Latihan",
            entries = entries,
            completed = run.todayLog?.completed ?: false,
            activeDurationSeconds = run.todayLog?.activeDurationSeconds ?: 0,
            firstSetElapsedMs = run.todayLog?.firstSetElapsedMs ?: 0L,
            serverCreatedAtMs = run.todayLog?.serverCreatedAtMs ?: 0L,
            serverUpdatedAtMs = run.todayLog?.serverUpdatedAtMs ?: 0L
        )
        val todayVerif = WorkoutIntegrityEvaluator.evaluate(
            syntheticTodayLog,
            liveElapsedSecondsOverride = 0
        )
        val currentMonthKey = run.todayDateKey.takeIf { it.length >= 7 }?.substring(0, 7) ?: ""
        val mergedLogsForMedal = rememberMergedLogsForMedal(run.workoutHistory, run.todayLog, run.todayDateKey)
        val monthMedalSummary = if (currentMonthKey.isNotEmpty()) {
            MonthlyMedalEvaluator.summarizeMonth(
                monthKey = currentMonthKey,
                logs = mergedLogsForMedal,
                todayDateKey = run.todayDateKey,
                liveTodayElapsedSec = 0
            )
        } else null

        val coachReport = PulseCoachEngine.evaluateReport(
            logs = mergedLogsForMedal,
            bodyMetrics = bodyMetrics,
            bodyProfile = bodyProfile,
            todayDateKey = run.todayDateKey,
            personality = shell.appPrefs.mascotPersonality
        )

        IronPulseUiState(
            authReady = cloud.authReady,
            userUid = activeUid,
            userEmail = cloud.user?.email ?: if (mode == StorageMode.LOCAL) "local@device" else null,
            userDisplayName = cloud.user?.displayName ?: cloud.profile?.displayName,
            dataLoading = cloud.dataLoading,
            historyLoading = cloud.historyLoading,
            authLoading = cloud.authLoading,
            authError = cloud.authError,
            syncError = cloud.syncError,
            isOffline = cloud.isOffline,
            storageMode = mode,
            profile = cloud.profile,
            schedules = cloud.schedules,
            customRingtones = cloud.customRingtones,
            todayDayKey = run.todayDayKey,
            todayDateKey = run.todayDateKey,
            timePhase = run.timePhase,
            todayLog = run.todayLog,
            effectiveTodayEntries = entries,
            workoutHistory = run.workoutHistory,
            weeklyStreak = run.weeklyStreak,
            appPrefs = shell.appPrefs,
            activeTab = shell.activeTab,
            focusedWorkoutExerciseId = shell.focusedExerciseId,
            selectedExerciseDayKey = shell.selectedExerciseDayKey,
            showNamePrompt = shell.showNamePrompt,
            tutorialOpen = shell.tutorialOpen,
            tutorialStartWithLang = shell.tutorialStartWithLang,
            calculatorStandaloneMode = shell.calculatorStandaloneMode,
            showAboutDialog = shell.showAboutDialog,
            activeTestAlarm = shell.activeTestAlarm,
            cooldownAlertTarget = shell.cooldownAlertTarget,
            previewingRingtoneId = shell.previewingRingtoneId,
            uploadingRingtone = shell.uploadingRingtone,
            hasNotificationPermission = shell.hasNotifPerm,
            canScheduleExactAlarms = shell.canExactAlarm,
            mascot = shell.mascot,
            savedCustomSchedules = schedLib.savedSchedules,
            activeScheduleProfileId = schedLib.activeProfileId,
            activeScheduleProfileName = schedLib.activeProfileName,
            applyingScheduleProfile = applyingSched,
            todayVerification = todayVerif,
            currentMonthMedal = monthMedalSummary,
            pendingMedalUnlock = shell.pendingMedalUnlock,
            medalLandingBurstTick = shell.medalLandingBurstTick,
            liveSessionElapsedSeconds = 0,
            bodyProfile = bodyProfile,
            bodyMetrics = bodyMetrics,
            pulseCoachReport = coachReport
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = buildInitialUiState()
    )

    init {
        observeConnectivity()
        observeAuthAndData()
        observeRestCompletionHaptics()
        startClockAndExerciseLoop()
        startMascotLifeLoops()
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { GitHubAppUpdater.cleanupOldUpdateFiles(getApplication()) }
        }
    }

    private fun observeConnectivity() {
        runCatching {
            val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return
            val activeCaps = cm.getNetworkCapabilities(cm.activeNetwork)
            _isOffline.value = activeCaps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) != true

            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            cm.registerNetworkCallback(request, object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    _isOffline.value = false
                }

                override fun onLost(network: Network) {
                    runCatching {
                        val currentCaps = cm.getNetworkCapabilities(cm.activeNetwork)
                        _isOffline.value = currentCaps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) != true
                    }
                }
            })
        }
    }

    private fun observeAuthAndData() {
        viewModelScope.launch {
            repo.observeAuthUser().collect { firebaseUser ->
                _user.value = firebaseUser
                _authReady.value = true
                if (firebaseUser == null) {
                    if (testUserUidOverride != null || testCloudSessionUidOverride != null) return@collect
                    if (prefsStore.state.value.storageMode == StorageMode.LOCAL) {
                        userSyncJob?.cancel()
                        if (activeSyncedUid != LOCAL_OFFLINE_UID) {
                            hydrateLocalOfflineSessionSync()
                        }
                        return@collect
                    }
                    activeSyncedUid = null
                    pendingScheduleEdits.clear()
                    pendingConfirmedNames.clear()
                    userSyncJob?.cancel()
                    _profile.value = null
                    _schedules.value = emptyMap()
                    _customRingtones.value = emptyList()
                    _todayLog.value = null
                    _workoutHistory.value = emptyList()
                    _weeklyStreak.value = 0
                    _dataLoading.value = false
                    _historyLoading.value = false
                    _showNamePrompt.value = false
                    _tutorialOpen.value = false
                    _scheduleLibrary.value = ScheduleLibraryState()
                    _applyingScheduleProfile.value = false
                    _bodyProfile.value = BodyTrainingProfile()
                    _bodyMetrics.value = emptyList()
                    _liveSessionElapsedSeconds.value = 0
                    _pendingMedalUnlock.value = null
                    _workoutCelebration.value = null
                    _pendingBackupImport.value = null
                    _backupBusy.value = false
                    sessionGuardDateKey = ""
                    sessionFirstSetElapsedMs = 0L
                    sessionLastVerifiedSetElapsedMs = 0L
                    sessionBypassesUsed = 0
                    lastAutoVerifySaveDateKey = ""
                    initialGreetingFired = false
                } else {
                    if (prefsStore.state.value.storageMode != StorageMode.CLOUD) {
                        prefsStore.setStorageMode(StorageMode.CLOUD)
                    }
                    if (activeSyncedUid != firebaseUser.uid || userSyncJob?.isActive != true) {
                        userSyncJob?.cancel()
                        startUserFirestoreSync(firebaseUser)
                    }
                }
            }
        }
    }

    private fun observeRestCompletionHaptics() {
        viewModelScope.launch {
            RestTimerService.state.collect { rest ->
                if (rest.completedEventTick > lastRestCompletionTick) {
                    lastRestCompletionTick = rest.completedEventTick
                    _restIdleRemaining.value = _restIdleTotal.value
                    returnMascotToTimePhaseImmediately()
                }
            }
        }
    }

    fun retrySync() {
        val current = _user.value ?: return
        activeSyncedUid = null
        userSyncJob?.cancel()
        startUserFirestoreSync(current)
    }

    private fun persistSnapshotNow(uid: String, markInitialized: Boolean = false) {
        if (uid.isBlank()) return
        localCacheStore.updateSnapshot(uid) { existing ->
            val activeScheds = _schedules.value
            val activeHist = _workoutHistory.value
            val activeTones = _customRingtones.value
            val activeMetrics = _bodyMetrics.value
            GymCachedSnapshot(
                userInitialized = existing.userInitialized || markInitialized || (_profile.value != null && activeScheds.size == DayKey.entries.size),
                profile = _profile.value ?: existing.profile,
                schedules = if (activeScheds.isNotEmpty()) activeScheds else existing.schedules,
                customRingtones = if (activeTones.isNotEmpty() || existing.userInitialized) activeTones else existing.customRingtones,
                todayDateKey = _todayDateKey.value,
                todayLog = _todayLog.value,
                workoutHistory = if (activeHist.isNotEmpty() || existing.userInitialized) activeHist else existing.workoutHistory,
                weeklyStreak = _weeklyStreak.value,
                bodyMetrics = if (activeMetrics.isNotEmpty() || existing.userInitialized) activeMetrics else existing.bodyMetrics
            )
        }
    }

    private fun scheduleCachePersist(uid: String, markInitialized: Boolean = false) {
        if (uid.isBlank() || resolveActiveUid() != uid) return
        cacheSaveJob?.cancel()
        cacheSaveJob = viewModelScope.launch(Dispatchers.IO) {
            delay(220L)
            if (resolveActiveUid() != uid) return@launch
            persistSnapshotNow(uid, markInitialized)
        }
    }

    private fun startUserFirestoreSync(firebaseUser: FirebaseUser) {
        _syncError.value = null
        val uid = firebaseUser.uid
        activeSyncedUid = uid
        ensureMascotRelationshipLoaded(uid)

        val consumedPreHydration = preHydratedUid == uid
        val preCachedSnapshot = if (consumedPreHydration) preHydratedCached else null
        preHydratedUid = null
        preHydratedCached = null

        if (!consumedPreHydration) {
            val nameConfirmed = prefsStore.isNameConfirmed(uid)
            val tutorialSeen = prefsStore.isTutorialSeen(uid)
            _showNamePrompt.value = !nameConfirmed
            if (nameConfirmed && !tutorialSeen) {
                _tutorialStartWithLang.value = true
                _tutorialOpen.value = true
            }
        }

        _bodyProfile.value = runCatching { prefsStore.loadBodyProfile(uid) }
            .getOrDefault(BodyTrainingProfile())

        userSyncJob = viewModelScope.launch {
            val loadedLib = withContext(Dispatchers.IO) {
                scheduleProfileStore.load(uid)
            }
            _scheduleLibrary.value = loadedLib

            val cached = if (consumedPreHydration) {
                preCachedSnapshot
            } else {
                withContext(Dispatchers.IO) {
                    localCacheStore.loadSnapshot(uid)
                }
            }
            val hasWarmCache = cached != null && (
                cached.schedules.isNotEmpty() ||
                    cached.profile != null ||
                    cached.workoutHistory.isNotEmpty()
                )

            if (!consumedPreHydration) {
                if (hasWarmCache && cached != null) {
                    if (cached.profile != null) _profile.value = cached.profile
                    _schedules.value = if (cached.schedules.size == DayKey.entries.size) {
                        cached.schedules
                    } else {
                        GymPresets.createDefaultSchedules(uid) + cached.schedules
                    }
                    _customRingtones.value = cached.customRingtones
                    _workoutHistory.value = cached.workoutHistory
                    _weeklyStreak.value = cached.weeklyStreak
                    _bodyMetrics.value = cached.bodyMetrics
                    if (cached.todayDateKey == _todayDateKey.value) {
                        _todayLog.value = cached.todayLog
                    }
                    _dataLoading.value = false
                    _historyLoading.value = false
                    syncNativeAlarmsIfReady()
                    refreshMascotDialogueOnly()
                    if (!initialGreetingFired && cached.profile != null && !_showNamePrompt.value && !_tutorialOpen.value) {
                        initialGreetingFired = true
                        updateMascotSpeech(playChirp = true, speakTts = false)
                    }
                } else {
                    // Render default schedule immediately instead of blocking behind network initialization
                    _schedules.value = GymPresets.createDefaultSchedules(uid)
                    _dataLoading.value = false
                    _historyLoading.value = true
                }
            }

            // Start all Firestore listeners immediately; disk cache + network stream will keep UI synchronized
            launch {
                repo.observeProfile(uid) { err ->
                    _syncError.value = "Gagal memuat profil: ${err.localizedMessage ?: "Coba lagi."}"
                }.collect { prof ->
                    val pendingName = pendingConfirmedNames[uid]
                    val effectiveProf = if (prof != null && pendingName != null) {
                        if (prof.displayName == pendingName) {
                            pendingConfirmedNames.remove(uid, pendingName)
                            prof
                        } else {
                            prof.copy(displayName = pendingName)
                        }
                    } else {
                        prof
                    }
                    _profile.value = effectiveProf
                    syncNativeAlarmsIfReady()
                    scheduleCachePersist(uid)
                    if (!initialGreetingFired && effectiveProf != null && !_showNamePrompt.value && !_tutorialOpen.value) {
                        initialGreetingFired = true
                        updateMascotSpeech(playChirp = true, speakTts = true)
                    }
                }
            }
            launch {
                repo.observeSchedules(uid) { err ->
                    _syncError.value = "Gagal memuat jadwal: ${err.localizedMessage ?: "Coba lagi."}"
                    _dataLoading.value = false
                }.collect { scheds ->
                    val merged = if (pendingScheduleEdits.isEmpty()) {
                        scheds
                    } else {
                        scheds.toMutableMap().apply {
                            pendingScheduleEdits.forEach { (day, entry) ->
                                put(day, entry.second)
                            }
                        }.toMap()
                    }
                    _schedules.value = merged
                    _dataLoading.value = false
                    syncNativeAlarmsIfReady()
                    refreshMascotDialogueOnly()
                    scheduleCachePersist(uid)
                    if (!_applyingScheduleProfile.value) {
                        syncActiveCustomScheduleSnapshot(uid, merged)
                    }
                }
            }
            launch {
                repo.observeRingtones(uid) { err ->
                    _syncError.value = "Gagal memuat ringtone: ${err.localizedMessage ?: "Coba lagi."}"
                }.collect { tones ->
                    _customRingtones.value = tones
                    scheduleCachePersist(uid)
                }
            }
            launch {
                repo.observeWorkoutHistory(uid) { err ->
                    _syncError.value = "Gagal memuat riwayat: ${err.localizedMessage ?: "Coba lagi."}"
                    _historyLoading.value = false
                }.collect { hist ->
                    _workoutHistory.value = hist
                    _weeklyStreak.value = withContext(Dispatchers.Default) {
                        GymModelHelpers.computeWeeklyStreak(hist)
                    }
                    _historyLoading.value = false
                    evaluateAndTriggerMedalUnlock()
                    scheduleCachePersist(uid)
                }
            }
            launch {
                _todayDateKey.collectLatest { dateKey ->
                    repo.observeTodayLog(uid, dateKey).collect { log ->
                        _todayLog.value = log
                        refreshMascotDialogueOnly()
                        evaluateAndTriggerMedalUnlock()
                        scheduleCachePersist(uid)
                    }
                }
            }
            launch {
                repo.observeBodyMetrics(uid) { err ->
                    _syncError.value = "Gagal memuat metrik tubuh: ${err.localizedMessage ?: "Coba lagi."}"
                }.collect { metrics ->
                    _bodyMetrics.value = metrics
                    scheduleCachePersist(uid)
                }
            }

            // Background user initialization without blocking listeners or warm cache startup
            val needsRemoteInit = cached == null ||
                !cached.userInitialized ||
                cached.profile == null ||
                cached.schedules.size < DayKey.entries.size
            if (needsRemoteInit) {
                launch {
                    try {
                        repo.ensureUserInitialized(firebaseUser)
                        scheduleCachePersist(uid, markInitialized = true)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        _syncError.value = "Sinkronisasi cloud tertunda: ${e.localizedMessage ?: "Periksa koneksi internet."}"
                    }
                }
            }
        }
    }

    private fun syncNativeAlarmsIfReady() {
        val scheds = _schedules.value
        if (scheds.isEmpty()) return
        val prof = _profile.value
        runCatching {
            AlarmScheduler.syncWeeklyAlarms(
                context = getApplication(),
                schedules = scheds,
                masterEnabled = prof?.notificationsEnabled ?: true,
                snoozeMinutes = prof?.snoozeMinutes ?: 5,
                volume = prof?.volume ?: 0.85,
                defaultRingtoneId = prof?.defaultRingtoneId ?: "builtin_athletic_bell",
                restRingtoneId = prof?.restRingtoneId ?: "builtin_kettlebell_chime"
            )
        }
    }

    private fun startClockAndExerciseLoop() {
        viewModelScope.launch {
            var rolloverTicks = 0
            val cal = Calendar.getInstance()
            while (true) {
                val nowBeforeDelay = System.currentTimeMillis()
                val sleepMs = (1000L - (nowBeforeDelay % 1000L)).coerceIn(120L, 1000L)
                delay(sleepMs)
                val now = System.currentTimeMillis()
                _clockSeconds.value = now / 1000L

                // Update timePhase ONLY when resolved phase transitions (morning/afternoon/night)
                cal.timeInMillis = now
                val phase = GymModelHelpers.resolveDayTimePhase(prefsStore.state.value.todayThemeMode, cal)
                if (_timePhase.value != phase) {
                    _timePhase.value = phase
                }
                if (lastObservedTimePhase != phase) {
                    lastObservedTimePhase = phase
                    recentPoseIndices.clear()
                    val hour = cal.get(Calendar.HOUR_OF_DAY)
                    mascotPhasePoseIdx = initialPhasePoseIndex(phase, hour)
                    pushRecentPose(mascotPhasePoseIdx)
                    updateMascotSpeech(playChirp = true, speakTts = false)
                }

                // Cooldown countdown updates ONLY its isolated StateFlow while active
                val untilMs = _cooldownUntilMs.value
                val nextCooldownSec = if (untilMs > now) {
                    ((untilMs - now + 999L) / 1000L).toInt().coerceAtLeast(0)
                } else {
                    0
                }
                if (_cooldownSeconds.value != nextCooldownSec) {
                    _cooldownSeconds.value = nextCooldownSec
                }

                // Exercise timer ticker (1Hz while at least one timer is running)
                val currentTimers = _exerciseTimers.value
                if (currentTimers.values.any { it.running }) {
                    val completedQueue = mutableListOf<Triple<String, Int, Int>>()
                    var anyChanged = false
                    val updated = currentTimers.mapValues { (exId, st) ->
                        if (!st.running) {
                            st
                        } else {
                            val deltaSec = ((now - st.lastStartedEpochMs) / 1000L).toInt().coerceAtLeast(0)
                            if (deltaSec == 0) {
                                st
                            } else {
                                anyChanged = true
                                val newElapsed = st.elapsedSeconds + deltaSec
                                if (st.direction == TimerDirection.COUNTDOWN && newElapsed >= st.targetSeconds) {
                                    completedQueue += Triple(exId, st.activeSetNumber, st.targetSeconds)
                                    st.copy(running = false, elapsedSeconds = 0, lastStartedEpochMs = now)
                                } else {
                                    st.copy(elapsedSeconds = newElapsed, lastStartedEpochMs = now)
                                }
                            }
                        }
                    }
                    if (anyChanged) {
                        _exerciseTimers.value = updated
                    }
                    for ((exId, setNum, secs) in completedQueue) {
                        haptics.timerFinished()
                        val restTone = _profile.value?.restRingtoneId ?: "builtin_kettlebell_chime"
                        val vol = (_profile.value?.volume ?: 0.85).toFloat()
                        audioEngine.play(restTone, vol, loop = false, customRingtones = _customRingtones.value)
                        completeTimerSet(exId, setNum, secs)
                    }
                }

                // Live monotonic workout session elapsed timer + automatic 15-min verification sync
                val uid = resolveActiveUid()
                val curDate = _todayDateKey.value
                if (uid != null) {
                    ensureSessionGuardLoadedFor(uid, curDate)
                    val curTodayLog = _todayLog.value
                    val hasAnyDoneToday = curTodayLog?.dateKey == curDate &&
                        curTodayLog.entries.any { e -> e.sets.any { s -> s.completed } }
                    if (hasAnyDoneToday && sessionFirstSetElapsedMs > 0L) {
                        val monoSec = ((SystemClock.elapsedRealtime() - sessionFirstSetElapsedMs) / 1000L)
                            .toInt()
                            .coerceAtLeast(0)
                        val bestSec = maxOf(curTodayLog?.activeDurationSeconds ?: 0, monoSec)
                        if (_liveSessionElapsedSeconds.value != bestSec) {
                            _liveSessionElapsedSeconds.value = bestSec
                        }
                        if (bestSec >= WorkoutIntegrityEvaluator.MIN_SESSION_DURATION_SECONDS &&
                            (curTodayLog?.activeDurationSeconds ?: 0) < WorkoutIntegrityEvaluator.MIN_SESSION_DURATION_SECONDS &&
                            lastAutoVerifySaveDateKey != curDate
                        ) {
                            val preCheck = WorkoutIntegrityEvaluator.evaluate(curTodayLog!!, liveElapsedSecondsOverride = bestSec)
                            if (preCheck.isVerified) {
                                lastAutoVerifySaveDateKey = curDate
                                launch {
                                    mutateTodayEntries { it }
                                }
                            }
                        }
                    } else if (_liveSessionElapsedSeconds.value != 0) {
                        _liveSessionElapsedSeconds.value = 0
                    }
                }

                rolloverTicks++
                if (rolloverTicks >= 20) {
                    rolloverTicks = 0
                    refreshDateClock()
                }
            }
        }
    }

    fun refreshDateClock() {
        val now = System.currentTimeMillis()
        _clockSeconds.value = now / 1000L
        val nextDate = GymModelHelpers.formatLocalDateKey()
        val nextDay = GymModelHelpers.getTodayDayKey()
        val changed = _todayDayKey.value != nextDay
        if (_todayDateKey.value != nextDate) _todayDateKey.value = nextDate
        if (changed) {
            _todayDayKey.value = nextDay
            updateMascotSpeech(dayJustChanged = true, playChirp = false, speakTts = false)
        }
    }

    fun refreshDiagnostics(hasNotificationPermission: Boolean, canScheduleExactAlarms: Boolean) {
        _hasNotifPerm.value = hasNotificationPermission
        _canExactAlarm.value = canScheduleExactAlarms
    }

    // --- Navigation & Modals ---

    fun selectTab(tab: AppTab) {
        if (_activeTab.value != tab) {
            haptics.tabSwitch()
        }
        _activeTab.value = tab
        if (tab != AppTab.HISTORY && tab != AppTab.STATS && tab != AppTab.SETTINGS && tab != AppTab.EXERCISES) {
            reportMascotScreenContext(tab, subViewTag = null)
        }
    }

    fun openWorkout(focusExerciseId: String? = null) {
        haptics.buttonTap()
        _focusedWorkoutExerciseId.value = focusExerciseId
        _activeTab.value = AppTab.WORKOUT
        reportMascotScreenContext(AppTab.WORKOUT, subViewTag = null)
    }

    fun openExercisesForDay(dayKey: DayKey) {
        haptics.buttonTap()
        _selectedExerciseDayKey.value = dayKey
        _activeTab.value = AppTab.EXERCISES
        reportMascotScreenContext(AppTab.EXERCISES, subViewTag = "day_exercises")
    }

    fun reportMascotScreenContext(
        tab: AppTab,
        subViewTag: String? = null,
        detailLabel: String? = null
    ) {
        currentSubViewTag = subViewTag
        currentScreenDetailLabel = detailLabel
        val contextKey = "${tab.name}|${subViewTag.orEmpty()}"
        if (contextKey == lastReportedContextKey) return
        lastReportedContextKey = contextKey

        val now = System.currentTimeMillis()
        val bio = _pulseBioState.value
        val curMascot = _mascotState.value
        if (!initialGreetingFired || _showNamePrompt.value || _tutorialOpen.value) return
        if (bio.isSulking(now) || curMascot.urgentMood != null) return
        if (curMascot.timePhase == DayTimePhase.NIGHT) return
        if (now < speechCooldownUntilMs || now - lastContextRemarkAtMs < 7500L) return

        val prefs = prefsStore.state.value
        lastContextRemarkAtMs = now
        mascotQuoteRoll = (mascotQuoteRoll + 1) % 97
        val decision = PulseMindEngine.evaluateTabContext(
            prevBio = bio,
            situation = buildPulseSituation(
                isPetting = false,
                tapBurstCount = 0,
                nowMs = now,
                isAutoContextEvent = true
            ),
            roll = mascotQuoteRoll
        )
        val reaction = if (decision.line.expression == MascotExpression.IMPRESSED) {
            MascotReaction.PR_IMPRESSED
        } else {
            MascotReaction.TIP
        }
        triggerMascotReactionPulse(
            kind = reaction,
            durationMs = 950L,
            tiltDeg = if (prefs.mascotPersonality == MascotPersonality.COACH) 2.4f else 4.2f
        )
        applyPulseMindDecision(
            decision = decision,
            playChirp = true,
            speakTts = false,
            lockDialogue = false,
            chirpVolumeScale = 0.70f
        )
    }

    fun setSelectedExerciseDay(dayKey: DayKey) {
        haptics.tabSwitch()
        _selectedExerciseDayKey.value = dayKey
    }

    fun openAboutDialog() {
        haptics.buttonTap()
        _showAboutDialog.value = true
    }

    fun closeAboutDialog() {
        _showAboutDialog.value = false
    }

    fun openTutorial(startWithLang: Boolean = false) {
        haptics.buttonTap()
        _calculatorStandaloneMode.value = false
        _tutorialStartWithLang.value = startWithLang
        _tutorialOpen.value = true
    }

    fun openBodyWizardFromSettings() {
        haptics.buttonTap()
        _calculatorStandaloneMode.value = true
        _tutorialStartWithLang.value = true
        _tutorialOpen.value = true
    }

    fun playTutorialChirp(variant: String = "ready") {
        val vol = ((_profile.value?.volume ?: 0.85) * 0.72).toFloat().coerceIn(0.22f, 0.78f)
        audioEngine.playMascotChirp(variant, vol)
    }

    fun tapTutorialMascot() {
        haptics.buttonTap()
        mascotReactionClearJob?.cancel()
        val nextTick = _mascotEyeState.value.reactionTick + 1
        _mascotEyeState.value = _mascotEyeState.value.copy(
            reactionKind = MascotReaction.TAP_BOUNCE,
            reactionTick = nextTick,
            headTiltDeg = listOf(-4.5f, 4.5f).random()
        )
        mascotReactionClearJob = viewModelScope.launch {
            delay(360L)
            _mascotEyeState.value = _mascotEyeState.value.copy(
                reactionKind = MascotReaction.NONE,
                headTiltDeg = 0f
            )
        }
        playTutorialChirp("clap")
    }

    fun closeTutorial() {
        val wasStandalone = _calculatorStandaloneMode.value
        _calculatorStandaloneMode.value = false
        _tutorialOpen.value = false
        resolveActiveUid()?.let { uid -> prefsStore.setTutorialSeen(uid, true) }
        if (!wasStandalone && _activeTab.value != AppTab.TODAY) {
            _activeTab.value = AppTab.TODAY
        }
        if (!initialGreetingFired && _profile.value != null && !_showNamePrompt.value) {
            initialGreetingFired = true
            updateMascotSpeech(playChirp = true, speakTts = false)
        }
    }

    fun confirmDisplayNameOnboarding(name: String) {
        val cleaned = name.trim().take(100)
        val uid = resolveActiveUid() ?: return
        if (cleaned.isEmpty()) return

        val isLocal = isLocalOnlySession(uid)
        val fallbackEmail = if (isLocal) "local@device" else (_user.value?.email ?: _profile.value?.email ?: "")
        val baseProf = _profile.value ?: UserProfile(userId = uid, displayName = cleaned, email = fallbackEmail)
        _profile.value = baseProf.copy(displayName = cleaned)
        prefsStore.setNameConfirmed(uid, true)
        if (!prefsStore.isTutorialSeen(uid)) {
            _calculatorStandaloneMode.value = false
            _tutorialStartWithLang.value = true
            _tutorialOpen.value = true
        } else if (!initialGreetingFired) {
            initialGreetingFired = true
            updateMascotSpeech(playChirp = true, speakTts = true)
        }
        _showNamePrompt.value = false
        scheduleCachePersist(uid, markInitialized = true)

        if (isLocal) return

        pendingConfirmedNames[uid] = cleaned
        viewModelScope.launch {
            try {
                repo.updateProfile(uid = uid, displayName = cleaned)
                if (pendingConfirmedNames[uid] == cleaned && _profile.value?.displayName == cleaned) {
                    pendingConfirmedNames.remove(uid, cleaned)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _snackbarEvents.tryEmit(
                    prefsStore.state.value.lang.t(
                        "Nama disimpan di perangkat, sinkronisasi cloud tertunda: ${e.localizedMessage ?: "Coba lagi"}",
                        "Name saved locally; cloud sync pending: ${e.localizedMessage ?: "Retry"}"
                    )
                )
            }
        }
    }

    // --- Preferences & Theme Controls ---

    fun setLang(lang: AppLanguage) {
        haptics.toggle()
        prefsStore.setLang(lang)
        refreshMascotDialogueOnly()
    }

    fun setClockFormat(format: ClockFormat) {
        haptics.toggle()
        prefsStore.setClockFormat(format)
    }

    fun setClockStyle(style: ClockStyle) {
        haptics.toggle()
        prefsStore.setClockStyle(style)
    }

    fun setClockAnimation(animation: ClockAnimation) {
        haptics.toggle()
        prefsStore.setClockAnimation(animation)
    }

    fun setTodayThemeMode(mode: DayTimeMode) {
        haptics.toggle()
        prefsStore.setTodayThemeMode(mode)
        val cal = Calendar.getInstance()
        val nextPhase = GymModelHelpers.resolveDayTimePhase(mode, cal)
        _timePhase.value = nextPhase
        lastObservedTimePhase = nextPhase
        mascotPhasePoseIdx = initialPhasePoseIndex(nextPhase, cal.get(Calendar.HOUR_OF_DAY))
        updateMascotSpeech(playChirp = true, speakTts = false)
    }

    fun setUiTheme(theme: UiTheme) {
        haptics.toggle()
        prefsStore.setUiTheme(theme)
    }

    fun setStudioSlateDarkMode(darkMode: Boolean) {
        haptics.toggle()
        prefsStore.setStudioSlateDarkMode(darkMode)
    }

    fun selectStudioSlateTheme(darkMode: Boolean) {
        haptics.toggle()
        prefsStore.selectStudioSlateTheme(darkMode)
    }

    fun setAppIconStyle(style: AppIconStyle) {
        haptics.toggle()
        prefsStore.setAppIconStyle(style)
        com.fathan.ironpulse.util.LauncherIconManager.applyLauncherIcon(getApplication(), style)
    }

    fun setWorkoutCtaTheme(style: WorkoutCtaTheme) {
        haptics.toggle()
        prefsStore.setWorkoutCtaTheme(style)
    }

    fun setWorkoutCtaVariant(variant: WorkoutCtaVariant) {
        haptics.toggle()
        prefsStore.setWorkoutCtaVariant(variant)
    }

    fun setThemeAnimationStyle(style: ThemeAnimationStyle) {
        haptics.toggle()
        prefsStore.setThemeAnimationStyle(style)
    }

    fun setAccentColor(hex: String) {
        haptics.buttonTap()
        prefsStore.setAccentColor(hex)
    }

    fun setMaterialTintColor(hex: String?) {
        haptics.buttonTap()
        prefsStore.setMaterialTintColor(hex)
    }

    fun resetThemeCustomization() {
        haptics.timerReset()
        prefsStore.resetThemeCustomization()
    }

    fun applyColorTemplate(template: ColorPairTemplate) {
        haptics.buttonTap()
        val currentTheme = prefsStore.state.value.uiTheme
        if (currentTheme.isExclusive) {
            prefsStore.setUiTheme(UiTheme.MATERIAL_YOU)
        }
        prefsStore.setAccentColor(template.accentHex)
        prefsStore.setMaterialTintColor(template.tintHex)
        val lang = prefsStore.state.value.lang
        val title = lang.t(template.titleId, template.titleEn)
        _snackbarEvents.tryEmit(
            lang.t("Paket warna $title diterapkan.", "$title color template applied.")
        )
    }

    fun setPerformance(
        noAnimations: Boolean? = null,
        noAmbientGlow: Boolean? = null,
        staticMascot: Boolean? = null
    ) {
        haptics.toggle()
        prefsStore.setPerformance(noAnimations, noAmbientGlow, staticMascot)
    }

    fun applyPerformancePreset(preset: PerformancePresetId) {
        haptics.toggle()
        prefsStore.applyPerformancePreset(preset)
    }

    fun setHapticsEnabled(enabled: Boolean) {
        prefsStore.setHapticsEnabled(enabled)
        haptics.enabled = enabled
        if (enabled) haptics.toggle()
    }

    fun testHapticPattern() {
        haptics.testPattern()
    }

    fun setMascotVoiceEnabled(enabled: Boolean) {
        haptics.toggle()
        prefsStore.setMascotVoiceEnabled(enabled)
        if (!enabled) {
            pendingSpeakEventId = -1
            if (_mascotState.value.shouldSpeakAfterReveal) {
                _mascotState.value = _mascotState.value.copy(shouldSpeakAfterReveal = false)
            }
            ttsSpeaker.stop()
        }
    }

    fun pokeMascotForChat() {
        speechCooldownUntilMs = 0L
        tapMascot()
    }

    fun setMascotPersonality(personality: MascotPersonality) {
        if (prefsStore.state.value.mascotPersonality == personality) return
        haptics.toggle()
        prefsStore.setMascotPersonality(personality)
        val vol = ((_profile.value?.volume ?: 0.85) * 0.88).toFloat().coerceIn(0.25f, 0.92f)
        audioEngine.playMascotChirp("ready", vol, personality)
        updateMascotSpeech(
            playChirp = false,
            speakTts = false,
            bypassLock = true
        )
    }

    fun setFloatingOrbAnchor(sideRight: Boolean, yRatio: Float) {
        haptics.orbSnap()
        prefsStore.setFloatingOrbAnchor(sideRight, yRatio)
    }

    fun setWorkoutFocusHudEnabled(enabled: Boolean) {
        haptics.toggle()
        prefsStore.setWorkoutFocusHudEnabled(enabled)
    }

    fun setKeepScreenOnWorkout(enabled: Boolean) {
        haptics.toggle()
        prefsStore.setKeepScreenOnWorkout(enabled)
    }

    fun setAllowWorkoutRepAndTimeEdit(enabled: Boolean) {
        haptics.toggle()
        prefsStore.setAllowWorkoutRepAndTimeEdit(enabled)
    }

    fun setBarbellToolPreferences(barbellPrefs: BarbellToolPreferences) {
        haptics.toggle()
        prefsStore.setBarbellPreferences(barbellPrefs)
    }

    fun toggleFavoriteExercise(exerciseName: String) {
        haptics.buttonTap()
        prefsStore.toggleFavoriteExercise(exerciseName)
    }

    // --- In-App Updates (GitHub Releases) ---

    fun currentAppVersionName(): String {
        val ctx = getApplication<Application>()
        return runCatching {
            ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName
        }.getOrNull().orEmpty().ifBlank { "1.1.0" }
    }

    fun currentAppVersionCode(): Long {
        val ctx = getApplication<Application>()
        return runCatching {
            PackageInfoCompat.getLongVersionCode(
                ctx.packageManager.getPackageInfo(ctx.packageName, 0)
            )
        }.getOrDefault(0L)
    }

    fun setUpdateRepoSlug(rawInput: String): Boolean {
        haptics.buttonTap()
        val lang = prefsStore.state.value.lang
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) {
            prefsStore.setUpdateRepoSlug("")
            prefsStore.setSkippedUpdateTag(null)
            lastCandidateRelease = null
            _updateDialogVisible.value = false
            _appUpdateState.value = AppUpdateState.Idle
            return true
        }
        val normalized = GitHubAppUpdater.normalizeGitHubRepoSlug(trimmed)
        if (normalized == null) {
            _snackbarEvents.tryEmit(
                lang.t(
                    "Format repo tidak valid. Gunakan format pemilik/nama-repo.",
                    "Invalid repo format. Use owner/repo."
                )
            )
            return false
        }
        prefsStore.setUpdateRepoSlug(normalized)
        prefsStore.setSkippedUpdateTag(null)
        lastCandidateRelease = null
        _appUpdateState.value = AppUpdateState.Idle
        _snackbarEvents.tryEmit(
            lang.t(
                "Repositori update disimpan: $normalized",
                "Update repository saved: $normalized"
            )
        )
        return true
    }

    fun setAutoCheckUpdates(enabled: Boolean) {
        haptics.toggle()
        prefsStore.setAutoCheckUpdates(enabled)
    }

    fun maybeAutoCheckUpdatesAtLaunch() {
        if (autoUpdateCheckedThisLaunch) return
        val prefs = prefsStore.state.value
        if (!prefs.autoCheckUpdates) return
        if (GitHubAppUpdater.normalizeGitHubRepoSlug(prefs.updateRepoSlug) == null) return
        if (_isOffline.value) return
        val now = currentTimeMsProvider()
        if (prefs.lastUpdateCheckAtMs > 0L && now - prefs.lastUpdateCheckAtMs < AUTO_UPDATE_CHECK_COOLDOWN_MS) {
            return
        }
        autoUpdateCheckedThisLaunch = true
        checkForAppUpdates(manual = false)
    }

    fun checkForAppUpdates(manual: Boolean = true) {
        val current = _appUpdateState.value
        if (current is AppUpdateState.Checking || current is AppUpdateState.Downloading) {
            if (manual && current is AppUpdateState.Downloading) {
                _updateDialogVisible.value = true
            }
            return
        }
        val prefs = prefsStore.state.value
        val lang = prefs.lang
        val normalizedSlug = GitHubAppUpdater.normalizeGitHubRepoSlug(prefs.updateRepoSlug)
        if (normalizedSlug == null) {
            if (manual) {
                haptics.buttonTap()
                _appUpdateState.value = AppUpdateState.Error(
                    kind = UpdateErrorKind.REPO_NOT_CONFIGURED,
                    detailMessage = null,
                    isManual = true
                )
                _snackbarEvents.tryEmit(
                    lang.t(
                        "Atur repositori GitHub (owner/repo) terlebih dahulu.",
                        "Set your GitHub repository (owner/repo) first."
                    )
                )
            }
            return
        }
        if (_isOffline.value) {
            if (manual) {
                haptics.buttonTap()
                _appUpdateState.value = AppUpdateState.Error(
                    kind = UpdateErrorKind.NETWORK_ERROR,
                    detailMessage = null,
                    isManual = true
                )
            }
            return
        }

        if (manual) haptics.buttonTap()
        val installedVer = currentAppVersionName()
        val installedCode = currentAppVersionCode()
        updateCheckJob?.cancel()
        updateCheckJob = viewModelScope.launch {
            _appUpdateState.value = AppUpdateState.Checking(isManual = manual)
            val outcome = try {
                releaseFetcherOverride?.invoke(normalizedSlug, installedVer)
                    ?: GitHubAppUpdater.fetchLatestRelease(normalizedSlug, installedVer)
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                ReleaseFetchOutcome.Failure(UpdateErrorKind.NETWORK_ERROR, t.localizedMessage)
            }

            val now = currentTimeMsProvider()
            when (outcome) {
                is ReleaseFetchOutcome.Success -> {
                    prefsStore.setLastUpdateCheckAtMs(now)
                    val release = outcome.release
                    if (GitHubAppUpdater.isUpdateAvailable(release, installedVer, installedCode)) {
                        lastCandidateRelease = release
                        _appUpdateState.value = AppUpdateState.Available(release, installedVer)
                        val isSkipped = release.tagName.equals(
                            prefsStore.state.value.skippedUpdateTag,
                            ignoreCase = true
                        )
                        if (manual || !isSkipped) {
                            _updateDialogVisible.value = true
                        }
                    } else {
                        lastCandidateRelease = null
                        _appUpdateState.value = AppUpdateState.UpToDate(installedVer, now)
                        if (manual) {
                            _snackbarEvents.tryEmit(
                                lang.t(
                                    "Velolift sudah versi terbaru (v$installedVer).",
                                    "Velolift is up to date (v$installedVer)."
                                )
                            )
                        }
                    }
                }
                is ReleaseFetchOutcome.Failure -> {
                    if (manual) {
                        _appUpdateState.value = AppUpdateState.Error(
                            kind = outcome.kind,
                            detailMessage = outcome.detail,
                            isManual = true
                        )
                        if (outcome.kind != UpdateErrorKind.REPO_NOT_CONFIGURED) {
                            _updateDialogVisible.value = true
                        }
                    } else {
                        _appUpdateState.value = AppUpdateState.Idle
                    }
                }
            }
        }
    }

    fun startAppUpdateDownload() {
        val current = _appUpdateState.value
        val release = when (current) {
            is AppUpdateState.Available -> current.release
            is AppUpdateState.Error -> lastCandidateRelease
            is AppUpdateState.ReadyToInstall -> {
                triggerOrRetryApkInstall()
                return
            }
            is AppUpdateState.NeedsInstallPermission -> {
                triggerOrRetryApkInstall()
                return
            }
            is AppUpdateState.Downloading -> {
                _updateDialogVisible.value = true
                return
            }
            else -> lastCandidateRelease
        }
        if (release == null) {
            checkForAppUpdates(manual = true)
            return
        }
        haptics.buttonTap()
        val installedVer = currentAppVersionName()
        lastCandidateRelease = release
        _updateDialogVisible.value = true
        updateDownloadJob?.cancel()
        updateDownloadJob = viewModelScope.launch {
            val app = getApplication<Application>()
            val totalInit = release.assetSizeBytes.coerceAtLeast(0L)
            _appUpdateState.value = AppUpdateState.Downloading(release, 0L, totalInit)
            try {
                val apkFile = GitHubAppUpdater.downloadReleaseApk(
                    context = app,
                    release = release,
                    currentVersion = installedVer
                ) { downloaded, total ->
                    _appUpdateState.value = AppUpdateState.Downloading(
                        release = release,
                        bytesDownloaded = downloaded,
                        totalBytes = total
                    )
                }
                if (AppUpdateInstaller.canRequestPackageInstalls(app)) {
                    _appUpdateState.value = AppUpdateState.ReadyToInstall(release, apkFile.absolutePath)
                    _installApkEvents.tryEmit(apkFile)
                } else {
                    _appUpdateState.value = AppUpdateState.NeedsInstallPermission(release, apkFile.absolutePath)
                }
            } catch (ce: CancellationException) {
                val cur = _appUpdateState.value
                if (cur is AppUpdateState.Downloading) {
                    _appUpdateState.value = AppUpdateState.Available(release, installedVer)
                }
                throw ce
            } catch (t: Throwable) {
                _appUpdateState.value = AppUpdateState.Error(
                    kind = UpdateErrorKind.DOWNLOAD_FAILED,
                    detailMessage = t.localizedMessage,
                    isManual = true
                )
            }
        }
    }

    fun cancelAppUpdateDownload() {
        haptics.buttonTap()
        updateDownloadJob?.cancel()
        updateDownloadJob = null
        val release = lastCandidateRelease
        if (release != null) {
            _appUpdateState.value = AppUpdateState.Available(release, currentAppVersionName())
        } else {
            _appUpdateState.value = AppUpdateState.Idle
        }
    }

    fun skipAvailableUpdateVersion() {
        haptics.buttonTap()
        val release = when (val cur = _appUpdateState.value) {
            is AppUpdateState.Available -> cur.release
            is AppUpdateState.ReadyToInstall -> cur.release
            is AppUpdateState.NeedsInstallPermission -> cur.release
            else -> lastCandidateRelease
        }
        if (release != null) {
            prefsStore.setSkippedUpdateTag(release.tagName)
        }
        _updateDialogVisible.value = false
        _appUpdateState.value = AppUpdateState.Idle
    }

    fun openUpdateDialog() {
        haptics.buttonTap()
        _updateDialogVisible.value = true
    }

    fun dismissUpdateDialog() {
        _updateDialogVisible.value = false
        if (_appUpdateState.value is AppUpdateState.Error) {
            _appUpdateState.value = lastCandidateRelease?.let {
                AppUpdateState.Available(it, currentAppVersionName())
            } ?: AppUpdateState.Idle
        }
    }

    fun triggerOrRetryApkInstall() {
        val app = getApplication<Application>()
        val (release, path) = when (val cur = _appUpdateState.value) {
            is AppUpdateState.ReadyToInstall -> cur.release to cur.apkFilePath
            is AppUpdateState.NeedsInstallPermission -> cur.release to cur.apkFilePath
            else -> return
        }
        val apkFile = File(path)
        if (!apkFile.exists() || apkFile.length() <= 0L) {
            _appUpdateState.value = AppUpdateState.Available(release, currentAppVersionName())
            startAppUpdateDownload()
            return
        }
        if (AppUpdateInstaller.canRequestPackageInstalls(app)) {
            _appUpdateState.value = AppUpdateState.ReadyToInstall(release, apkFile.absolutePath)
            _installApkEvents.tryEmit(apkFile)
        } else {
            _appUpdateState.value = AppUpdateState.NeedsInstallPermission(release, apkFile.absolutePath)
            _updateDialogVisible.value = true
        }
    }

    fun onInstallPermissionReturned() {
        val cur = _appUpdateState.value
        if (cur !is AppUpdateState.NeedsInstallPermission) return
        val app = getApplication<Application>()
        if (AppUpdateInstaller.canRequestPackageInstalls(app)) {
            val apkFile = File(cur.apkFilePath)
            if (apkFile.exists() && apkFile.length() > 0L) {
                _appUpdateState.value = AppUpdateState.ReadyToInstall(cur.release, apkFile.absolutePath)
                _installApkEvents.tryEmit(apkFile)
            } else {
                _appUpdateState.value = AppUpdateState.Available(cur.release, currentAppVersionName())
                startAppUpdateDownload()
            }
        }
    }

    fun reportInstallLaunchFailure(detail: String?) {
        _appUpdateState.value = AppUpdateState.Error(
            kind = UpdateErrorKind.INSTALL_FAILED,
            detailMessage = detail,
            isManual = true
        )
        _updateDialogVisible.value = true
    }

    @VisibleForTesting
    internal fun seedAppUpdateStateForTesting(state: AppUpdateState, showDialog: Boolean = true) {
        if (state is AppUpdateState.Available) lastCandidateRelease = state.release
        _appUpdateState.value = state
        _updateDialogVisible.value = showDialog
    }

    @VisibleForTesting
    internal fun setOfflineForTesting(offline: Boolean) {
        _isOffline.value = offline
    }

    // --- Auth & Storage Mode (Local vs Cloud) ---

    fun chooseLocalStorageMode() {
        haptics.buttonTap()
        _authError.value = null
        _syncError.value = null
        _authLoading.value = false
        prefsStore.setStorageMode(StorageMode.LOCAL)
        hydrateLocalOfflineSessionSync()
    }

    fun signInWithGoogleToken(idToken: String) {
        if (signInJob?.isActive == true) return
        signInJob = viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            val hadLocalMode = prefsStore.state.value.storageMode == StorageMode.LOCAL
            val localSnap = if (hadLocalMode) {
                withContext(Dispatchers.IO) { localCacheStore.loadSnapshot(LOCAL_OFFLINE_UID) }
            } else null
            val localSchedLib = if (hadLocalMode) {
                withContext(Dispatchers.IO) { scheduleProfileStore.load(LOCAL_OFFLINE_UID) }
            } else null
            val localProfile = if (hadLocalMode) (_profile.value ?: localSnap?.profile) else null
            val localSchedules = if (hadLocalMode) (_schedules.value.ifEmpty { localSnap?.schedules.orEmpty() }) else emptyMap()
            val localRingtones = if (hadLocalMode) (_customRingtones.value.ifEmpty { localSnap?.customRingtones.orEmpty() }) else emptyList()
            val localToday = if (hadLocalMode) (_todayLog.value ?: localSnap?.todayLog) else null
            val localHistory = if (hadLocalMode) (_workoutHistory.value.ifEmpty { localSnap?.workoutHistory.orEmpty() }) else emptyList()
            val localBodyMetrics = if (hadLocalMode) (_bodyMetrics.value.ifEmpty { localSnap?.bodyMetrics.orEmpty() }) else emptyList()
            val localLogsToMigrate = buildList {
                addAll(localHistory)
                if (localToday != null && none { it.dateKey == localToday.dateKey }) {
                    add(localToday)
                }
            }
            val localNameConfirmed = hadLocalMode && prefsStore.isNameConfirmed(LOCAL_OFFLINE_UID)
            val localTutorialSeen = hadLocalMode && prefsStore.isTutorialSeen(LOCAL_OFFLINE_UID)

            try {
                val signedInUser = repo.signInWithGoogleIdToken(idToken)
                val cloudUid = signedInUser.uid
                prefsStore.setStorageMode(StorageMode.CLOUD)
                if (hadLocalMode) {
                    if (localNameConfirmed) prefsStore.setNameConfirmed(cloudUid, true)
                    if (localTutorialSeen) prefsStore.setTutorialSeen(cloudUid, true)
                    if (localSchedLib != null && (localSchedLib.savedSchedules.isNotEmpty() || localSchedLib.activeProfileId != null)) {
                        withContext(Dispatchers.IO) {
                            scheduleProfileStore.save(cloudUid, localSchedLib)
                        }
                    }
                    runCatching {
                        repo.ensureUserInitialized(signedInUser)
                        repo.migrateLocalDataToCloud(
                            uid = cloudUid,
                            profile = localProfile,
                            schedules = localSchedules,
                            logs = localLogsToMigrate,
                            customRingtones = localRingtones,
                            bodyMetrics = localBodyMetrics
                        )
                    }.onSuccess {
                        val lang = prefsStore.state.value.lang
                        _snackbarEvents.tryEmit(
                            lang.t(
                                "Data lokal berhasil disinkronkan ke akun Google!",
                                "Local data synced to your Google account!"
                            )
                        )
                    }.onFailure { err ->
                        _syncError.value = prefsStore.state.value.lang.t(
                            "Masuk berhasil, sebagian migrasi lokal tertunda: ${err.localizedMessage ?: "Coba lagi"}",
                            "Signed in; some local migration pending: ${err.localizedMessage ?: "Retry"}"
                        )
                    }
                }
                _authReady.value = true
                _user.value = signedInUser
                activeSyncedUid = null
                userSyncJob?.cancel()
                startUserFirestoreSync(signedInUser)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val lang = prefsStore.state.value.lang
                _authError.value = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: lang.t(
                        "Gagal masuk dengan akun Google (${e.javaClass.simpleName}). Coba lagi.",
                        "Failed to sign in with Google (${e.javaClass.simpleName}). Please try again."
                    )
            } finally {
                _authLoading.value = false
            }
        }
    }

    fun setAuthLoading(loading: Boolean) {
        _authLoading.value = loading
    }

    fun setAuthError(message: String?) {
        _authError.value = message
    }

    fun signOut() {
        val signedOutUser = _user.value
        val signedOutUid = signedOutUser?.uid
        val wasLocalMode = signedOutUser == null && prefsStore.state.value.storageMode == StorageMode.LOCAL
        haptics.destructive()
        audioEngine.stop()
        pendingSpeakEventId = -1
        lastSpokenEventId = -1
        ttsSpeaker.stop()
        RestTimerService.stop(getApplication())
        signInJob?.cancel()
        cacheSaveJob?.cancel()
        userSyncJob?.cancel()
        if (wasLocalMode) {
            persistSnapshotNow(LOCAL_OFFLINE_UID, markInitialized = true)
        }
        activeSyncedUid = null
        preHydratedUid = null
        preHydratedCached = null
        pendingScheduleEdits.clear()
        pendingConfirmedNames.clear()
        _profile.value = null
        _schedules.value = emptyMap()
        _customRingtones.value = emptyList()
        _todayLog.value = null
        _workoutHistory.value = emptyList()
        _weeklyStreak.value = 0
        _bodyMetrics.value = emptyList()
        _scheduleLibrary.value = ScheduleLibraryState()
        _applyingScheduleProfile.value = false
        _showNamePrompt.value = false
        _tutorialOpen.value = false
        _pendingMedalUnlock.value = null
        _workoutCelebration.value = null
        _pendingBackupImport.value = null
        _backupBusy.value = false
        _syncError.value = null
        _authError.value = null
        prefsStore.setStorageMode(StorageMode.UNSELECTED)
        if (signedOutUser == null) {
            return
        }
        viewModelScope.launch {
            withContext(NonCancellable) {
                if (!signedOutUid.isNullOrBlank()) {
                    withContext(Dispatchers.IO) {
                        localCacheStore.clearUser(signedOutUid)
                    }
                }
                repo.signOut()
                runCatching {
                    CredentialManager.create(getApplication())
                        .clearCredentialState(ClearCredentialStateRequest())
                }
            }
        }
    }

    // --- Workout & Exercise Timers + 30s Cooldown Guard ---

    private fun rememberMergedLogsForMedal(
        history: List<WorkoutLog>,
        todayLog: WorkoutLog?,
        todayDateKey: String
    ): List<WorkoutLog> {
        if (todayLog == null || todayLog.dateKey != todayDateKey) return history
        val existingToday = history.firstOrNull { it.dateKey == todayDateKey }
        val mergedToday = if (existingToday != null) {
            todayLog.copy(
                activeDurationSeconds = maxOf(todayLog.activeDurationSeconds, existingToday.activeDurationSeconds),
                serverCreatedAtMs = if (todayLog.serverCreatedAtMs > 0L) todayLog.serverCreatedAtMs else existingToday.serverCreatedAtMs,
                serverUpdatedAtMs = maxOf(todayLog.serverUpdatedAtMs, existingToday.serverUpdatedAtMs)
            )
        } else todayLog
        return history.filterNot { it.dateKey == todayDateKey } + mergedToday
    }

    private fun ensureSessionGuardLoadedFor(uid: String, dateKey: String) {
        if (sessionGuardDateKey == dateKey) return
        val snap = prefsStore.loadSessionGuard(uid, dateKey)
        val nowElapsed = SystemClock.elapsedRealtime()
        sessionGuardDateKey = dateKey
        // Handle device reboot safely where monotonic elapsedRealtime resets below saved anchor
        sessionFirstSetElapsedMs = if (snap.firstSetElapsedMs in 1L..nowElapsed) snap.firstSetElapsedMs else 0L
        sessionLastVerifiedSetElapsedMs = if (snap.lastVerifiedSetElapsedMs in 1L..nowElapsed) snap.lastVerifiedSetElapsedMs else 0L
        sessionBypassesUsed = snap.bypassesUsed.coerceAtLeast(0)
    }

    private fun evaluateAndTriggerMedalUnlock() {
        val uid = resolveActiveUid() ?: return
        val curDate = _todayDateKey.value
        if (curDate.length < 7) return
        val monthKey = curDate.substring(0, 7)
        val mergedLogs = rememberMergedLogsForMedal(_workoutHistory.value, _todayLog.value, curDate)
        val summary = MonthlyMedalEvaluator.summarizeMonth(
            monthKey = monthKey,
            logs = mergedLogs,
            todayDateKey = curDate,
            liveTodayElapsedSec = _liveSessionElapsedSeconds.value
        )
        val todayVerif = summary.dayVerifications[curDate]
        if (todayVerif?.isVerified == true && summary.tier != MedalTier.NONE) {
            val seenTier = prefsStore.getSeenMedalTier(uid, monthKey)
            if (summary.tier.thresholdDays > seenTier.thresholdDays) {
                val pending = _pendingMedalUnlock.value
                if (pending == null || pending.monthKey != monthKey || summary.tier.thresholdDays > pending.tier.thresholdDays) {
                    _pendingMedalUnlock.value = MedalUnlockEvent(
                        monthKey = monthKey,
                        tier = summary.tier,
                        verifiedDays = summary.verifiedDays
                    )
                }
            }
        }
    }

    fun previewMedalUnlock(tier: MedalTier) {
        val safeTier = if (tier == MedalTier.NONE) MedalTier.BRONZE else tier
        val curDate = _todayDateKey.value
        val monthKey = curDate.takeIf { it.length >= 7 }?.substring(0, 7) ?: "2026-11"
        _pendingMedalUnlock.value = MedalUnlockEvent(
            monthKey = monthKey,
            tier = safeTier,
            verifiedDays = safeTier.thresholdDays,
            isPreview = true
        )
        haptics.workoutComplete()
    }

    fun dismissMedalUnlockPreview() {
        val event = _pendingMedalUnlock.value ?: return
        if (event.isPreview) {
            _pendingMedalUnlock.value = null
        }
    }

    fun confirmMedalUnlockAndFlyToHistory() {
        val uid = resolveActiveUid()
        val event = _pendingMedalUnlock.value ?: return
        if (!event.isPreview && uid != null) {
            prefsStore.setSeenMedalTier(uid, event.monthKey, event.tier)
        }
        _pendingMedalUnlock.value = null
        haptics.workoutComplete()
        if (!event.isPreview) {
            updateMascotSpeech(forceMood = MascotMood.CELEBRATE, playChirp = true, speakTts = false, bypassLock = true)
        }
    }

    fun triggerMedalLandingBurst() {
        _medalLandingBurstTick.value += 1
        haptics.setComplete()
    }

    fun requestToggleSetComplete(exerciseId: String, setNumber: Int) {
        val entries = currentTodayEntriesSnapshot()
        val entry = entries.firstOrNull { it.exerciseId == exerciseId } ?: return
        val targetSet = entry.sets.firstOrNull { it.setNumber == setNumber } ?: return

        if (targetSet.completed) {
            // Unchecking does not require cooldown
            haptics.setUncheck()
            performToggleSetComplete(exerciseId, setNumber, enforceCooldown = false, medalVerifiedSet = true)
            return
        }

        val uid = resolveActiveUid()
        if (uid != null) ensureSessionGuardLoadedFor(uid, _todayDateKey.value)

        val now = System.currentTimeMillis()
        if (now < _cooldownUntilMs.value) {
            haptics.cooldownBlocked()
            val bypassLeft = (WorkoutIntegrityEvaluator.MAX_COOLDOWN_BYPASSES_PER_SESSION - sessionBypassesUsed)
                .coerceAtLeast(0)
            _cooldownAlertTarget.value = CooldownTarget(
                exerciseId = exerciseId,
                exerciseName = entry.name,
                setNumber = setNumber,
                bypassesRemaining = bypassLeft
            )
            return
        }

        performToggleSetComplete(exerciseId, setNumber, enforceCooldown = true, medalVerifiedSet = true)
    }

    fun dismissCooldownAlert() {
        _cooldownAlertTarget.value = null
    }

    fun bypassCooldownAndComplete() {
        val target = _cooldownAlertTarget.value ?: return
        _cooldownAlertTarget.value = null
        val uid = resolveActiveUid()
        val curDate = _todayDateKey.value
        if (uid != null) ensureSessionGuardLoadedFor(uid, curDate)

        val nowElapsed = SystemClock.elapsedRealtime()
        val gapSec = if (sessionLastVerifiedSetElapsedMs > 0L) {
            (nowElapsed - sessionLastVerifiedSetElapsedMs) / 1000L
        } else 999L

        val isMedalVerified = when {
            gapSec >= WorkoutIntegrityEvaluator.FAST_TAP_MIN_GAP_SECONDS -> true
            sessionBypassesUsed < WorkoutIntegrityEvaluator.MAX_COOLDOWN_BYPASSES_PER_SESSION -> {
                sessionBypassesUsed += 1
                true
            }
            else -> false
        }

        performToggleSetComplete(
            target.exerciseId,
            target.setNumber,
            enforceCooldown = true,
            medalVerifiedSet = isMedalVerified
        )
    }

    private fun performToggleSetComplete(
        exerciseId: String,
        setNumber: Int,
        enforceCooldown: Boolean,
        medalVerifiedSet: Boolean = true
    ) {
        viewModelScope.launch {
            val uid = resolveActiveUid()
            val curDate = _todayDateKey.value
            if (uid != null) ensureSessionGuardLoadedFor(uid, curDate)

            val nowElapsed = SystemClock.elapsedRealtime()
            val nowEpoch = System.currentTimeMillis()
            val priorLogsSnapshot = _workoutHistory.value
            val todayEntriesBefore = currentTodayEntriesSnapshot()
            var targetEntryAfter: WorkoutLogEntry? = null
            var targetSetAfter: WorkoutSetLog? = null
            var becameCompleted = false
            var nextCompletedCount = 0
            var nextTotalCount = 0
            mutateTodayEntries { entries ->
                val mapped = entries.map { entry ->
                    if (entry.exerciseId != exerciseId) entry
                    else {
                        val updatedEntry = entry.copy(
                            sets = entry.sets.map { s ->
                                if (s.setNumber != setNumber) s
                                else {
                                    val nextDone = !s.completed
                                    if (nextDone) becameCompleted = true
                                    val nextSet = s.copy(
                                        completed = nextDone,
                                        medalVerified = if (nextDone) medalVerifiedSet else true,
                                        completedAtEpochMs = if (nextDone) nowEpoch else 0L
                                    )
                                    targetSetAfter = nextSet
                                    nextSet
                                }
                            }
                        )
                        targetEntryAfter = updatedEntry
                        updatedEntry
                    }
                }
                nextTotalCount = mapped.sumOf { it.sets.size }
                nextCompletedCount = mapped.sumOf { e -> e.sets.count { it.completed } }
                mapped
            }

            if (becameCompleted) {
                if (sessionFirstSetElapsedMs == 0L) {
                    sessionFirstSetElapsedMs = nowElapsed
                }
                if (medalVerifiedSet) {
                    sessionLastVerifiedSetElapsedMs = nowElapsed
                }
                if (uid != null) {
                    prefsStore.saveSessionGuard(
                        uid = uid,
                        dateKey = curDate,
                        firstSetElapsedMs = sessionFirstSetElapsedMs,
                        lastVerifiedSetElapsedMs = sessionLastVerifiedSetElapsedMs,
                        bypassesUsed = sessionBypassesUsed
                    )
                }
                if (enforceCooldown) {
                    _cooldownUntilMs.value = System.currentTimeMillis() + (WorkoutIntegrityEvaluator.SET_COOLDOWN_SECONDS * 1000L)
                    _cooldownSeconds.value = WorkoutIntegrityEvaluator.SET_COOLDOWN_SECONDS
                }

                val newPr = if (targetEntryAfter != null && targetSetAfter != null) {
                    WorkoutAnalyticsEvaluator.detectNewPrsInSet(
                        exerciseName = targetEntryAfter!!.name,
                        completedSet = targetSetAfter!!,
                        trackingMode = targetEntryAfter!!.trackingMode,
                        usesWeight = targetEntryAfter!!.usesWeight,
                        priorLogs = priorLogsSnapshot,
                        todayEntriesBeforeSet = todayEntriesBefore,
                        todayDateKey = curDate
                    )
                } else null

                val updatedBio = PulseMindEngine.recordSetCompleted(
                    prevBio = _pulseBioState.value,
                    todayDateKey = curDate,
                    isNewPr = newPr != null
                )
                _pulseBioState.value = updatedBio
                persistMascotRelationship(updatedBio)

                val pct = if (nextTotalCount > 0) (nextCompletedCount * 100) / nextTotalCount else 0
                val isAllDone = nextTotalCount > 0 && nextCompletedCount == nextTotalCount
                val mood = when {
                    newPr != null || isAllDone -> {
                        haptics.workoutComplete()
                        MascotMood.CELEBRATE
                    }
                    pct >= 50 -> {
                        haptics.setComplete()
                        MascotMood.MILESTONE
                    }
                    else -> {
                        haptics.setComplete()
                        MascotMood.CLAP
                    }
                }
                triggerAutoRestIfEnabled(exerciseId)
                if (newPr != null) {
                    triggerMascotReactionPulse(
                        kind = MascotReaction.PR_IMPRESSED,
                        durationMs = 1300L,
                        tiltDeg = 0f
                    )
                    val decision = PulseMindEngine.evaluateInteraction(
                        prevBio = updatedBio,
                        situation = buildPulseSituation(
                            isPetting = false,
                            tapBurstCount = 0,
                            nowMs = nowEpoch,
                            justAchievedPr = newPr
                        ),
                        roll = mascotQuoteRoll
                    )
                    applyPulseMindDecision(
                        decision = decision,
                        playChirp = true,
                        speakTts = true,
                        lockDialogue = true
                    )
                } else {
                    updateMascotSpeech(forceMood = mood, playChirp = true, speakTts = true, bypassLock = isAllDone)
                }
                emitWorkoutCelebration(
                    entry = targetEntryAfter,
                    completedSet = targetSetAfter,
                    newPr = newPr,
                    isAllDone = isAllDone,
                    completedCount = nextCompletedCount,
                    totalCount = nextTotalCount
                )
                evaluateAndTriggerMedalUnlock()
            } else {
                refreshMascotDialogueOnly()
            }
        }
    }

    fun completeTimerSet(exerciseId: String, setNumber: Int, durationSeconds: Int) {
        val safeDuration = durationSeconds.coerceIn(1, 10800)
        viewModelScope.launch {
            val uid = resolveActiveUid()
            val curDate = _todayDateKey.value
            if (uid != null) ensureSessionGuardLoadedFor(uid, curDate)

            val nowElapsed = SystemClock.elapsedRealtime()
            val nowEpoch = System.currentTimeMillis()
            if (sessionFirstSetElapsedMs == 0L) {
                sessionFirstSetElapsedMs = (nowElapsed - safeDuration * 1000L).coerceAtLeast(1L)
            }
            sessionLastVerifiedSetElapsedMs = nowElapsed
            if (uid != null) {
                prefsStore.saveSessionGuard(
                    uid = uid,
                    dateKey = curDate,
                    firstSetElapsedMs = sessionFirstSetElapsedMs,
                    lastVerifiedSetElapsedMs = sessionLastVerifiedSetElapsedMs,
                    bypassesUsed = sessionBypassesUsed
                )
            }

            val priorLogsSnapshot = _workoutHistory.value
            val todayEntriesBefore = currentTodayEntriesSnapshot()
            var targetEntryAfter: WorkoutLogEntry? = null
            var targetSetAfter: WorkoutSetLog? = null
            var becameCompleted = false
            var nextCompletedCount = 0
            var nextTotalCount = 0
            mutateTodayEntries { entries ->
                val mapped = entries.map { entry ->
                    if (entry.exerciseId != exerciseId) entry
                    else {
                        val updatedEntry = entry.copy(
                            sets = entry.sets.map { s ->
                                if (s.setNumber != setNumber) s
                                else {
                                    if (!s.completed) becameCompleted = true
                                    val nextSet = s.copy(
                                        durationSeconds = safeDuration,
                                        completed = true,
                                        medalVerified = true,
                                        completedAtEpochMs = nowEpoch
                                    )
                                    targetSetAfter = nextSet
                                    nextSet
                                }
                            }
                        )
                        targetEntryAfter = updatedEntry
                        updatedEntry
                    }
                }
                nextTotalCount = mapped.sumOf { it.sets.size }
                nextCompletedCount = mapped.sumOf { e -> e.sets.count { it.completed } }
                mapped
            }
            if (becameCompleted) {
                _cooldownUntilMs.value = System.currentTimeMillis() + (WorkoutIntegrityEvaluator.SET_COOLDOWN_SECONDS * 1000L)
                _cooldownSeconds.value = WorkoutIntegrityEvaluator.SET_COOLDOWN_SECONDS
                val newPr = if (targetEntryAfter != null && targetSetAfter != null) {
                    WorkoutAnalyticsEvaluator.detectNewPrsInSet(
                        exerciseName = targetEntryAfter!!.name,
                        completedSet = targetSetAfter!!,
                        trackingMode = targetEntryAfter!!.trackingMode,
                        usesWeight = targetEntryAfter!!.usesWeight,
                        priorLogs = priorLogsSnapshot,
                        todayEntriesBeforeSet = todayEntriesBefore,
                        todayDateKey = curDate
                    )
                } else null

                val updatedBio = PulseMindEngine.recordSetCompleted(
                    prevBio = _pulseBioState.value,
                    todayDateKey = curDate,
                    isNewPr = newPr != null
                )
                _pulseBioState.value = updatedBio
                persistMascotRelationship(updatedBio)

                val isAllDone = nextTotalCount > 0 && nextCompletedCount == nextTotalCount
                val mood = if (newPr != null || isAllDone) MascotMood.CELEBRATE else MascotMood.CLAP
                triggerAutoRestIfEnabled(exerciseId)
                if (newPr != null) {
                    triggerMascotReactionPulse(
                        kind = MascotReaction.PR_IMPRESSED,
                        durationMs = 1300L,
                        tiltDeg = 0f
                    )
                    val decision = PulseMindEngine.evaluateInteraction(
                        prevBio = updatedBio,
                        situation = buildPulseSituation(
                            isPetting = false,
                            tapBurstCount = 0,
                            nowMs = nowEpoch,
                            justAchievedPr = newPr
                        ),
                        roll = mascotQuoteRoll
                    )
                    applyPulseMindDecision(
                        decision = decision,
                        playChirp = true,
                        speakTts = true,
                        lockDialogue = true
                    )
                } else {
                    updateMascotSpeech(forceMood = mood, playChirp = true, speakTts = true, bypassLock = isAllDone)
                }
                emitWorkoutCelebration(
                    entry = targetEntryAfter,
                    completedSet = targetSetAfter,
                    newPr = newPr,
                    isAllDone = isAllDone,
                    completedCount = nextCompletedCount,
                    totalCount = nextTotalCount
                )
                evaluateAndTriggerMedalUnlock()
            }
        }
    }

    private fun triggerAutoRestIfEnabled(exerciseId: String) {
        val autoStart = _profile.value?.autoStartRestTimer ?: true
        if (!autoStart) return
        val sched = _schedules.value[_todayDayKey.value] ?: return
        val ex = sched.exercises.firstOrNull { it.id == exerciseId } ?: return
        val secs = ex.restSeconds.coerceIn(15, 600)
        _restIdleTotal.value = secs
        _restIdleRemaining.value = secs
        _restIdleExercise.value = ex.name
        RestTimerService.start(
            context = getApplication(),
            seconds = secs,
            exerciseName = ex.name
        )
    }

    fun toggleExerciseTimer(entry: WorkoutLogEntry, setNumber: Int) {
        val currentMap = _exerciseTimers.value.toMutableMap()
        val existing = currentMap[entry.exerciseId]
        val now = System.currentTimeMillis()
        val nextRunning: Boolean
        if (existing != null && existing.activeSetNumber == setNumber) {
            nextRunning = !existing.running
            currentMap[entry.exerciseId] = existing.copy(
                running = nextRunning,
                lastStartedEpochMs = now
            )
        } else {
            nextRunning = true
            currentMap[entry.exerciseId] = ExerciseTimerUiState(
                activeSetNumber = setNumber,
                running = true,
                elapsedSeconds = 0,
                targetSeconds = entry.targetDurationSeconds.coerceIn(5, 10800),
                direction = entry.timerDirection,
                lastStartedEpochMs = now
            )
        }
        if (nextRunning) haptics.timerStart() else haptics.timerPause()
        _exerciseTimers.value = currentMap
        updateMascotSpeech(
            forceMood = if (nextRunning) MascotMood.TIMER_ACTIVE else null,
            activeTimerExerciseName = if (nextRunning) entry.name else null,
            playChirp = nextRunning,
            speakTts = false
        )
    }

    fun resetExerciseTimer(entry: WorkoutLogEntry) {
        haptics.timerReset()
        val currentMap = _exerciseTimers.value.toMutableMap()
        val existing = currentMap[entry.exerciseId]
        currentMap[entry.exerciseId] = ExerciseTimerUiState(
            activeSetNumber = existing?.activeSetNumber ?: 1,
            running = false,
            elapsedSeconds = 0,
            targetSeconds = entry.targetDurationSeconds,
            direction = entry.timerDirection,
            lastStartedEpochMs = System.currentTimeMillis()
        )
        _exerciseTimers.value = currentMap
    }

    fun selectExerciseTimerSet(entry: WorkoutLogEntry, setNumber: Int) {
        haptics.buttonTap()
        val currentMap = _exerciseTimers.value.toMutableMap()
        currentMap[entry.exerciseId] = ExerciseTimerUiState(
            activeSetNumber = setNumber,
            running = false,
            elapsedSeconds = 0,
            targetSeconds = entry.targetDurationSeconds,
            direction = entry.timerDirection,
            lastStartedEpochMs = System.currentTimeMillis()
        )
        _exerciseTimers.value = currentMap
    }

    fun changeExerciseTimerDirection(entry: WorkoutLogEntry, direction: TimerDirection) {
        haptics.toggle()
        val currentMap = _exerciseTimers.value.toMutableMap()
        val existing = currentMap[entry.exerciseId]
        currentMap[entry.exerciseId] = (existing ?: ExerciseTimerUiState(
            targetSeconds = entry.targetDurationSeconds
        )).copy(
            running = false,
            elapsedSeconds = 0,
            direction = direction,
            lastStartedEpochMs = System.currentTimeMillis()
        )
        _exerciseTimers.value = currentMap
    }

    fun finishAndSaveExerciseTimer(entry: WorkoutLogEntry) {
        val st = _exerciseTimers.value[entry.exerciseId] ?: return
        val secs = st.elapsedSeconds.coerceAtLeast(1)
        val currentMap = _exerciseTimers.value.toMutableMap()
        currentMap[entry.exerciseId] = st.copy(running = false, elapsedSeconds = 0)
        _exerciseTimers.value = currentMap
        haptics.setComplete()
        completeTimerSet(entry.exerciseId, st.activeSetNumber, secs)
    }

    fun updateSetMetrics(exerciseId: String, setNumber: Int, weightKg: Double, reps: Int) {
        val safeWeight = weightKg.coerceIn(0.0, 999.0)
        val safeReps = reps.coerceIn(0, 999)
        val allowRepEdit = prefsStore.state.value.allowWorkoutRepAndTimeEdit
        viewModelScope.launch {
            mutateTodayEntries { entries ->
                entries.map { entry ->
                    if (entry.exerciseId != exerciseId) entry
                    else entry.copy(
                        sets = entry.sets.map { s ->
                            if (s.setNumber == setNumber) {
                                s.copy(
                                    weightKg = safeWeight,
                                    reps = if (allowRepEdit) safeReps else s.reps
                                )
                            } else s
                        }
                    )
                }
            }
        }
    }

    fun applyBarbellLoadToSet(
        exerciseId: String,
        setNumber: Int,
        weightKg: Double,
        reps: Int? = null
    ) {
        haptics.setComplete()
        val entries = currentTodayEntriesSnapshot()
        val targetEntry = entries.firstOrNull { it.exerciseId == exerciseId } ?: return
        val existingSet = targetEntry.sets.firstOrNull { it.setNumber == setNumber } ?: return
        val allowRepEdit = prefsStore.state.value.allowWorkoutRepAndTimeEdit
        updateSetMetrics(
            exerciseId = exerciseId,
            setNumber = setNumber,
            weightKg = weightKg,
            reps = if (allowRepEdit) (reps ?: existingSet.reps) else existingSet.reps
        )
        val lang = prefsStore.state.value.lang
        _snackbarEvents.tryEmit(
            lang.t(
                "Beban ${GymModelHelpers.formatWeight(weightKg)} kg diterapkan ke Set #$setNumber.",
                "Applied ${GymModelHelpers.formatWeight(weightKg)} kg to Set #$setNumber."
            )
        )
    }

    fun applyPulseLoadSuggestion(
        exerciseId: String,
        setNumber: Int,
        suggestion: PulseLoadSuggestion
    ) {
        haptics.setComplete()
        val allowRepEdit = prefsStore.state.value.allowWorkoutRepAndTimeEdit
        updateSetMetrics(
            exerciseId = exerciseId,
            setNumber = setNumber,
            weightKg = suggestion.suggestedWeightKg,
            reps = suggestion.suggestedReps
        )
        val lang = prefsStore.state.value.lang
        _snackbarEvents.tryEmit(
            if (allowRepEdit) {
                lang.t(
                    "Saran Pulse diterapkan: ${GymModelHelpers.formatWeight(suggestion.suggestedWeightKg)} kg × ${suggestion.suggestedReps}.",
                    "Pulse advice applied: ${GymModelHelpers.formatWeight(suggestion.suggestedWeightKg)} kg × ${suggestion.suggestedReps}."
                )
            } else {
                lang.t(
                    "Saran beban diterapkan: ${GymModelHelpers.formatWeight(suggestion.suggestedWeightKg)} kg.",
                    "Pulse load applied: ${GymModelHelpers.formatWeight(suggestion.suggestedWeightKg)} kg."
                )
            }
        )
    }

    fun suggestLoadForActiveExercise(
        entry: WorkoutLogEntry,
        spec: ExerciseItem?
    ): PulseLoadSuggestion? {
        return PulseCoachEngine.suggestLoadForExercise(
            exerciseName = entry.name,
            targetRepsSpec = spec?.targetReps ?: "8-12",
            equipment = spec?.equipment ?: "Barbell",
            usesWeight = entry.usesWeight,
            priorLogs = _workoutHistory.value,
            todayDateKey = _todayDateKey.value,
            personality = prefsStore.state.value.mascotPersonality
        )
    }

    fun updateSetDuration(exerciseId: String, setNumber: Int, durationSeconds: Int) {
        if (!prefsStore.state.value.allowWorkoutRepAndTimeEdit) return
        val safeDuration = durationSeconds.coerceIn(5, 10800)
        viewModelScope.launch {
            mutateTodayEntries { entries ->
                entries.map { entry ->
                    if (entry.exerciseId != exerciseId) entry
                    else entry.copy(
                        sets = entry.sets.map { s ->
                            if (s.setNumber == setNumber) s.copy(durationSeconds = safeDuration) else s
                        }
                    )
                }
            }
        }
    }

    fun addSetToExercise(exerciseId: String) {
        haptics.buttonTap()
        viewModelScope.launch {
            mutateTodayEntries { entries ->
                entries.map { entry ->
                    if (entry.exerciseId != exerciseId || entry.sets.size >= 12) entry
                    else {
                        val last = entry.sets.lastOrNull()
                        val fallbackDuration =
                            if (entry.trackingMode == ExerciseTrackingMode.TIMER) entry.targetDurationSeconds else 0
                        entry.copy(
                            sets = entry.sets + WorkoutSetLog(
                                setNumber = entry.sets.size + 1,
                                weightKg = if (!entry.usesWeight) 0.0 else (last?.weightKg ?: 0.0),
                                reps = last?.reps ?: 10,
                                durationSeconds = last?.durationSeconds ?: fallbackDuration,
                                completed = false
                            )
                        )
                    }
                }
            }
        }
    }

    fun removeSetFromExercise(exerciseId: String) {
        haptics.buttonTap()
        viewModelScope.launch {
            mutateTodayEntries { entries ->
                entries.map { entry ->
                    if (entry.exerciseId != exerciseId || entry.sets.size <= 1) entry
                    else entry.copy(sets = entry.sets.dropLast(1))
                }
            }
        }
    }

    private fun currentTodayEntriesSnapshot(): List<WorkoutLogEntry> {
        val sched = _schedules.value[_todayDayKey.value] ?: return emptyList()
        return GymModelHelpers.buildEntriesFromSchedule(sched.exercises, _todayLog.value?.entries ?: emptyList())
    }

    private suspend fun mutateTodayEntries(
        mutator: (List<WorkoutLogEntry>) -> List<WorkoutLogEntry>
    ) {
        val uid = resolveActiveUid() ?: return
        writeMutex.withLock {
            val curDay = _todayDayKey.value
            val curDate = _todayDateKey.value
            val curLog = _todayLog.value
            val sched = _schedules.value[curDay]
            val baseEntries = if (sched != null) {
                GymModelHelpers.buildEntriesFromSchedule(sched.exercises, curLog?.entries ?: emptyList())
            } else {
                emptyList()
            }
            val nextEntries = mutator(baseEntries).take(30)
            val allSets = nextEntries.flatMap { it.sets }
            val allDone = allSets.isNotEmpty() && allSets.all { it.completed }
            val focusTitle = (sched?.focusTitle ?: curLog?.focusTitle ?: "Latihan Hari Ini").trim().take(80)
                .ifEmpty { "Latihan Hari Ini" }
            val existedBefore = curLog != null && curLog.dateKey == curDate

            val monoElapsedSec = if (sessionGuardDateKey == curDate && sessionFirstSetElapsedMs > 0L) {
                ((SystemClock.elapsedRealtime() - sessionFirstSetElapsedMs) / 1000L).toInt().coerceAtLeast(0)
            } else 0
            val activeDurSec = maxOf(curLog?.activeDurationSeconds ?: 0, monoElapsedSec)
            if (_liveSessionElapsedSeconds.value != activeDurSec) {
                _liveSessionElapsedSeconds.value = activeDurSec
            }

            val optimistic = WorkoutLog(
                userId = uid,
                dateKey = curDate,
                dayKey = curDay,
                focusTitle = focusTitle,
                entries = nextEntries,
                completed = allDone,
                activeDurationSeconds = activeDurSec,
                firstSetElapsedMs = sessionFirstSetElapsedMs,
                serverCreatedAtMs = curLog?.serverCreatedAtMs ?: 0L,
                serverUpdatedAtMs = curLog?.serverUpdatedAtMs ?: 0L
            )
            _todayLog.value = optimistic
            if (isLocalOnlySession(uid)) {
                val updatedHist = (_workoutHistory.value.filterNot { it.dateKey == curDate } + optimistic)
                    .sortedByDescending { it.dateKey }
                _workoutHistory.value = updatedHist
                _weeklyStreak.value = GymModelHelpers.computeWeeklyStreak(updatedHist)
                scheduleCachePersist(uid, markInitialized = true)
            } else {
                try {
                    repo.saveWorkoutLog(uid, optimistic, existedBefore)
                } catch (e: Exception) {
                    _snackbarEvents.tryEmit("Gagal menyimpan log: ${e.localizedMessage ?: "Coba lagi."}")
                }
            }
            evaluateAndTriggerMedalUnlock()
        }
    }

    // --- Rest Timer Controls ---

    fun selectRestDurationPreset(seconds: Int, exerciseName: String? = null) {
        haptics.timerAdjust()
        val safeSec = seconds.coerceIn(5, 600)
        _restIdleTotal.value = safeSec
        _restIdleRemaining.value = safeSec
        val cleanedName = exerciseName?.trim().orEmpty()
        if (cleanedName.isNotEmpty()) {
            _restIdleExercise.value = cleanedName
        }
        if (RestTimerService.state.value.isActive) {
            RestTimerService.stop(getApplication())
            returnMascotToTimePhaseImmediately()
        }
    }

    fun startManualRestTimer(seconds: Int, exerciseName: String = "") {
        haptics.timerStart()
        val safeSec = seconds.coerceIn(5, 600)
        _restIdleTotal.value = safeSec
        _restIdleRemaining.value = safeSec
        _restIdleExercise.value = exerciseName
        RestTimerService.start(getApplication(), safeSec, exerciseName)
        updateMascotSpeech(forceMood = MascotMood.REST, playChirp = true, speakTts = false)
    }

    fun toggleRestPauseOrStart() {
        val rest = RestTimerService.state.value
        if (rest.isActive) {
            haptics.timerPause()
            _restIdleRemaining.value = rest.remainingSeconds.coerceAtLeast(1)
            _restIdleTotal.value = rest.totalSeconds.coerceAtLeast(1)
            _restIdleExercise.value = rest.exerciseName
            RestTimerService.stop(getApplication())
            returnMascotToTimePhaseImmediately()
        } else {
            val sec = if (_restIdleRemaining.value > 0) _restIdleRemaining.value else _restIdleTotal.value.coerceAtLeast(45)
            haptics.timerStart()
            _restIdleRemaining.value = sec
            RestTimerService.start(getApplication(), sec, _restIdleExercise.value)
            updateMascotSpeech(forceMood = MascotMood.REST, playChirp = true, speakTts = false, bypassLock = true)
        }
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        haptics.timerAdjust()
        val rest = RestTimerService.state.value
        if (rest.isActive) {
            RestTimerService.adjust(getApplication(), deltaSeconds)
        } else {
            val base = if (_restIdleRemaining.value > 0) _restIdleRemaining.value else _restIdleTotal.value
            val next = (base + deltaSeconds).coerceIn(5, 600)
            _restIdleRemaining.value = next
            _restIdleTotal.value = next.coerceAtLeast(_restIdleTotal.value)
        }
    }

    fun resetRestTimer() {
        haptics.timerReset()
        RestTimerService.stop(getApplication())
        _restIdleRemaining.value = _restIdleTotal.value.coerceIn(15, 600)
        returnMascotToTimePhaseImmediately()
    }

    fun add15SecondsRest() {
        adjustRestTimer(15)
    }

    fun stopRestTimer() {
        haptics.timerPause()
        RestTimerService.stop(getApplication())
        _restIdleRemaining.value = _restIdleTotal.value
        returnMascotToTimePhaseImmediately()
    }

    private fun returnMascotToTimePhaseImmediately() {
        dialogueLockedUntilMs = 0L
        _mascotState.value = _mascotState.value.copy(
            urgentMood = null,
            isDialogueLocked = false
        )
        updateMascotSpeech(
            forceMood = null,
            playChirp = false,
            speakTts = false,
            bypassLock = true,
            lockDialogue = false
        )
    }

    // --- Schedules & Exercise CRUD ---

    private fun applyOptimisticScheduleEdit(
        uid: String,
        dayKey: DayKey,
        nextSchedule: DaySchedule,
        errorMessagePrefix: String,
        onPersistSuccess: (() -> Unit)? = null,
        persistRemote: suspend () -> Unit
    ) {
        val seq = scheduleEditSeq.incrementAndGet()
        pendingScheduleEdits[dayKey] = seq to nextSchedule
        val nextMap = _schedules.value.toMutableMap().apply {
            put(dayKey, nextSchedule)
        }.toMap()
        _schedules.value = nextMap
        syncNativeAlarmsIfReady()
        refreshMascotDialogueOnly()
        scheduleCachePersist(uid)
        if (!_applyingScheduleProfile.value) {
            syncActiveCustomScheduleSnapshot(uid, nextMap)
        }

        if (isLocalOnlySession(uid)) {
            onPersistSuccess?.invoke()
            return
        }

        viewModelScope.launch {
            try {
                writeMutex.withLock {
                    persistRemote()
                }
                if (pendingScheduleEdits[dayKey]?.first == seq) {
                    pendingScheduleEdits.remove(dayKey)
                }
                onPersistSuccess?.invoke()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val isNetworkPending = _isOffline.value || (
                    e is FirebaseFirestoreException && (
                        e.code == FirebaseFirestoreException.Code.UNAVAILABLE ||
                            e.code == FirebaseFirestoreException.Code.DEADLINE_EXCEEDED
                        )
                    )
                if (isNetworkPending) {
                    val lang = prefsStore.state.value.lang
                    _snackbarEvents.tryEmit(
                        lang.t(
                            "Tersimpan di perangkat; sinkronisasi cloud tertunda.",
                            "Saved locally; cloud sync pending."
                        )
                    )
                } else {
                    if (pendingScheduleEdits[dayKey]?.first == seq) {
                        pendingScheduleEdits.remove(dayKey)
                    }
                    _snackbarEvents.tryEmit("$errorMessagePrefix: ${e.localizedMessage ?: "Error"}")
                }
            }
        }
    }

    fun updateScheduleFields(
        dayKey: DayKey,
        isGymDay: Boolean? = null,
        alarmEnabled: Boolean? = null,
        alarmTime: String? = null,
        focusTitle: String? = null,
        ringtoneId: String? = null
    ) {
        val uid = resolveActiveUid() ?: return
        haptics.buttonTap()
        val current = _schedules.value[dayKey] ?: GymPresets.createDefaultSchedules(uid)[dayKey] ?: return
        val nextIsGymDay = isGymDay ?: current.isGymDay
        val nextAlarmEnabled = alarmEnabled ?: current.alarmEnabled
        val safeAlarmTime = alarmTime?.takeIf { Regex("^([01]\\d|2[0-3]):([0-5]\\d)$").matches(it) }
        val safeFocus = focusTitle?.trim()?.take(80)?.ifEmpty {
            if (nextIsGymDay) "Sesi Latihan" else "Rest Day"
        }
        val safeRingtone = ringtoneId?.trim()?.take(128)?.ifEmpty { "default" }
        val updated = current.copy(
            userId = uid,
            isGymDay = nextIsGymDay,
            alarmEnabled = nextAlarmEnabled,
            alarmTime = safeAlarmTime ?: current.alarmTime,
            focusTitle = safeFocus ?: current.focusTitle,
            ringtoneId = safeRingtone ?: current.ringtoneId
        )
        applyOptimisticScheduleEdit(
            uid = uid,
            dayKey = dayKey,
            nextSchedule = updated,
            errorMessagePrefix = "Gagal memperbarui jadwal"
        ) {
            repo.updateSchedule(
                uid = uid,
                dayKey = dayKey,
                isGymDay = isGymDay,
                alarmEnabled = alarmEnabled,
                alarmTime = safeAlarmTime,
                focusTitle = safeFocus,
                ringtoneId = safeRingtone,
                fallbackSchedule = updated
            )
        }
    }

    fun copyDaySchedule(
        sourceDay: DayKey,
        targetDays: Set<DayKey>,
        copyFocusAndType: Boolean = true,
        copyAlarmSettings: Boolean = true,
        copyExercises: Boolean = true
    ) {
        val uid = resolveActiveUid() ?: return
        val targets = targetDays.filter { it != sourceDay }
        if (targets.isEmpty()) return
        if (!copyFocusAndType && !copyAlarmSettings && !copyExercises) return

        val defaults = GymPresets.createDefaultSchedules(uid)
        val source = _schedules.value[sourceDay] ?: defaults[sourceDay] ?: return
        haptics.buttonTap()

        val currentMap = _schedules.value
        val updatedEntries = mutableMapOf<DayKey, DaySchedule>()
        targets.forEach { targetDay ->
            val current = currentMap[targetDay] ?: defaults[targetDay] ?: DaySchedule(
                userId = uid,
                dayKey = targetDay,
                isGymDay = source.isGymDay,
                alarmEnabled = source.alarmEnabled,
                alarmTime = source.alarmTime,
                focusTitle = source.focusTitle
            )
            val clonedExercises = if (copyExercises) {
                source.exercises.mapIndexed { idx, ex ->
                    ex.copy(id = "copy_${targetDay.key}_${idx}_${ex.id.takeLast(12)}")
                }
            } else {
                current.exercises
            }
            val next = current.copy(
                userId = uid,
                isGymDay = if (copyFocusAndType) source.isGymDay else current.isGymDay,
                focusTitle = if (copyFocusAndType) source.focusTitle else current.focusTitle,
                alarmEnabled = if (copyAlarmSettings) source.alarmEnabled else current.alarmEnabled,
                alarmTime = if (copyAlarmSettings) source.alarmTime else current.alarmTime,
                ringtoneId = if (copyAlarmSettings) source.ringtoneId else current.ringtoneId,
                exercises = clonedExercises
            )
            updatedEntries[targetDay] = next
        }

        val seqs = updatedEntries.mapValues { (day, sched) ->
            val seq = scheduleEditSeq.incrementAndGet()
            pendingScheduleEdits[day] = seq to sched
            seq
        }
        val nextMap = currentMap.toMutableMap().apply {
            putAll(updatedEntries)
        }.toMap()
        _schedules.value = nextMap
        syncNativeAlarmsIfReady()
        refreshMascotDialogueOnly()
        scheduleCachePersist(uid)
        if (!_applyingScheduleProfile.value) {
            syncActiveCustomScheduleSnapshot(uid, nextMap)
        }

        val lang = prefsStore.state.value.lang
        if (isLocalOnlySession(uid)) {
            _snackbarEvents.tryEmit(
                lang.t(
                    "Jadwal berhasil disalin ke ${targets.size} hari.",
                    "Copied schedule to ${targets.size} day(s)."
                )
            )
            return
        }

        viewModelScope.launch {
            try {
                writeMutex.withLock {
                    if (updatedEntries.size == 1) {
                        val (day, next) = updatedEntries.entries.first()
                        repo.updateSchedule(
                            uid = uid,
                            dayKey = day,
                            isGymDay = next.isGymDay,
                            alarmEnabled = next.alarmEnabled,
                            alarmTime = next.alarmTime,
                            focusTitle = next.focusTitle,
                            ringtoneId = next.ringtoneId,
                            exercises = next.exercises,
                            fallbackSchedule = next
                        )
                    } else {
                        repo.replaceAllSchedules(uid, nextMap)
                    }
                }
                seqs.forEach { (day, seq) ->
                    if (pendingScheduleEdits[day]?.first == seq) {
                        pendingScheduleEdits.remove(day)
                    }
                }
                _snackbarEvents.tryEmit(
                    lang.t(
                        "Jadwal berhasil disalin ke ${targets.size} hari.",
                        "Copied schedule to ${targets.size} day(s)."
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val isNetworkPending = _isOffline.value || (
                    e is FirebaseFirestoreException && (
                        e.code == FirebaseFirestoreException.Code.UNAVAILABLE ||
                            e.code == FirebaseFirestoreException.Code.DEADLINE_EXCEEDED
                        )
                    )
                if (isNetworkPending) {
                    _snackbarEvents.tryEmit(
                        lang.t(
                            "Disalin di perangkat; sinkronisasi cloud tertunda.",
                            "Copied locally; cloud sync pending."
                        )
                    )
                } else {
                    seqs.forEach { (day, seq) ->
                        if (pendingScheduleEdits[day]?.first == seq) {
                            pendingScheduleEdits.remove(day)
                        }
                    }
                    _snackbarEvents.tryEmit(
                        "${lang.t("Gagal menyalin jadwal", "Failed to copy schedule")}: ${e.localizedMessage ?: "Error"}"
                    )
                }
            }
        }
    }

    fun addTemplatesToDay(dayKey: DayKey, templates: List<PresetExerciseTemplate>) {
        val uid = resolveActiveUid() ?: return
        val current = _schedules.value[dayKey] ?: return
        if (templates.isEmpty()) return
        if (current.exercises.size + templates.size > 30) {
            val remaining = (30 - current.exercises.size).coerceAtLeast(0)
            _snackbarEvents.tryEmit(
                prefsStore.state.value.lang.t(
                    if (remaining == 0) "Jadwal hari ini sudah penuh (maks 30 gerakan)." else "Maksimal 30 gerakan per hari. Tersisa $remaining slot.",
                    if (remaining == 0) "Today's list is full (max 30 exercises)." else "Max 30 exercises per day. $remaining slots remaining."
                )
            )
            return
        }
        val newItems = templates.mapIndexed { idx, tmpl ->
            GymModelHelpers.sanitizeExerciseItem(
                tmpl.toExerciseItem("ex_${System.currentTimeMillis()}_${idx}_${UUID.randomUUID().toString().take(4)}")
            )
        }
        val nextExercises = current.exercises + newItems
        val updated = current.copy(exercises = nextExercises)
        val lang = prefsStore.state.value.lang
        val successMsg = lang.t(
            "${newItems.size} gerakan ditambahkan ke ${dayKey.label(lang)}.",
            "Added ${newItems.size} exercises to ${dayKey.label(lang)}."
        )
        haptics.setComplete()
        _snackbarEvents.tryEmit(successMsg)
        applyOptimisticScheduleEdit(
            uid = uid,
            dayKey = dayKey,
            nextSchedule = updated,
            errorMessagePrefix = "Gagal menambah gerakan"
        ) {
            repo.updateSchedule(
                uid = uid,
                dayKey = dayKey,
                exercises = nextExercises,
                fallbackSchedule = updated
            )
        }
    }

    fun addCustomExerciseToDay(dayKey: DayKey, exercise: ExerciseItem) {
        val uid = resolveActiveUid() ?: return
        val current = _schedules.value[dayKey] ?: return
        if (current.exercises.size >= 30) {
            _snackbarEvents.tryEmit(
                prefsStore.state.value.lang.t(
                    "Maksimal 30 gerakan per hari latihan.",
                    "Maximum 30 exercises per workout day."
                )
            )
            return
        }
        val sanitized = GymModelHelpers.sanitizeExerciseItem(
            exercise.copy(id = "ex_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}")
        )
        val nextExercises = current.exercises + sanitized
        val updated = current.copy(exercises = nextExercises)
        haptics.setComplete()
        _snackbarEvents.tryEmit(
            prefsStore.state.value.lang.t(
                "${sanitized.name} ditambahkan.",
                "${sanitized.name} added."
            )
        )
        applyOptimisticScheduleEdit(
            uid = uid,
            dayKey = dayKey,
            nextSchedule = updated,
            errorMessagePrefix = "Gagal menyimpan gerakan"
        ) {
            repo.updateSchedule(
                uid = uid,
                dayKey = dayKey,
                exercises = nextExercises,
                fallbackSchedule = updated
            )
        }
    }

    fun updateExerciseInDay(dayKey: DayKey, updated: ExerciseItem) {
        val uid = resolveActiveUid() ?: return
        val current = _schedules.value[dayKey] ?: return
        val sanitized = GymModelHelpers.sanitizeExerciseItem(updated)
        val nextExercises = current.exercises.map { if (it.id == sanitized.id) sanitized else it }
        val nextSched = current.copy(exercises = nextExercises)
        haptics.buttonTap()
        _snackbarEvents.tryEmit(
            prefsStore.state.value.lang.t(
                "${sanitized.name} diperbarui.",
                "${sanitized.name} updated."
            )
        )
        applyOptimisticScheduleEdit(
            uid = uid,
            dayKey = dayKey,
            nextSchedule = nextSched,
            errorMessagePrefix = "Gagal memperbarui gerakan"
        ) {
            repo.updateSchedule(
                uid = uid,
                dayKey = dayKey,
                exercises = nextExercises,
                fallbackSchedule = nextSched
            )
        }
    }

    fun removeExerciseFromDay(dayKey: DayKey, exerciseId: String) {
        haptics.destructive()
        val uid = resolveActiveUid() ?: return
        val current = _schedules.value[dayKey] ?: return
        val nextExercises = current.exercises.filterNot { it.id == exerciseId }
        val nextSched = current.copy(exercises = nextExercises)
        applyOptimisticScheduleEdit(
            uid = uid,
            dayKey = dayKey,
            nextSchedule = nextSched,
            errorMessagePrefix = "Gagal menghapus gerakan"
        ) {
            repo.updateSchedule(
                uid = uid,
                dayKey = dayKey,
                exercises = nextExercises,
                fallbackSchedule = nextSched
            )
        }
    }

    fun moveExerciseInDay(dayKey: DayKey, exerciseId: String, moveUp: Boolean) {
        haptics.buttonTap()
        val uid = resolveActiveUid() ?: return
        val current = _schedules.value[dayKey] ?: return
        val list = current.exercises.toMutableList()
        val idx = list.indexOfFirst { it.id == exerciseId }
        if (idx == -1) return
        val target = if (moveUp) idx - 1 else idx + 1
        if (target !in list.indices) return
        val item = list.removeAt(idx)
        list.add(target, item)
        val nextSched = current.copy(exercises = list)
        applyOptimisticScheduleEdit(
            uid = uid,
            dayKey = dayKey,
            nextSchedule = nextSched,
            errorMessagePrefix = "Gagal mengurutkan gerakan"
        ) {
            repo.updateSchedule(
                uid = uid,
                dayKey = dayKey,
                exercises = list,
                fallbackSchedule = nextSched
            )
        }
    }

    // --- Saved Custom Schedules & Official Program Templates ---

    private fun persistScheduleLibrary(uid: String, updated: ScheduleLibraryState) {
        _scheduleLibrary.value = updated
        viewModelScope.launch(Dispatchers.IO) {
            scheduleProfileStore.save(uid, updated)
        }
    }

    private fun syncActiveCustomScheduleSnapshot(
        uid: String,
        latestSchedules: Map<DayKey, DaySchedule>
    ) {
        if (latestSchedules.size < DayKey.entries.size) return
        val lib = _scheduleLibrary.value
        val activeId = lib.activeProfileId ?: return
        val idx = lib.savedSchedules.indexOfFirst { it.id == activeId }
        if (idx == -1) return
        val existingProfile = lib.savedSchedules[idx]
        if (ScheduleProgramMerger.schedulesStructurallyEqual(existingProfile.schedules, latestSchedules)) {
            return
        }
        val updatedList = lib.savedSchedules.toMutableList()
        updatedList[idx] = existingProfile.copy(
            updatedAtMs = System.currentTimeMillis(),
            schedules = latestSchedules
        )
        persistScheduleLibrary(uid, lib.copy(savedSchedules = updatedList))
    }

    private fun buildLibraryWithPreviousBackup(
        lib: ScheduleLibraryState,
        currentSchedules: Map<DayKey, DaySchedule>,
        targetProfileId: String,
        targetProfileName: String,
        lang: AppLanguage
    ): Pair<ScheduleLibraryState, Boolean> {
        if (currentSchedules.size < DayKey.entries.size) {
            return lib.copy(
                activeProfileId = targetProfileId,
                activeProfileName = targetProfileName
            ) to false
        }

        val currentActiveId = lib.activeProfileId
        val updatedList = lib.savedSchedules.toMutableList()
        var createdBackup = false

        // 1) If currently on a saved custom schedule, refresh its snapshot before leaving
        val activeSavedIdx = updatedList.indexOfFirst { it.id == currentActiveId }
        if (activeSavedIdx != -1) {
            updatedList[activeSavedIdx] = updatedList[activeSavedIdx].copy(
                updatedAtMs = System.currentTimeMillis(),
                schedules = currentSchedules
            )
            return lib.copy(
                savedSchedules = updatedList,
                activeProfileId = targetProfileId,
                activeProfileName = targetProfileName
            ) to false
        }

        // 2) Check if current schedule already matches any existing saved slot
        val alreadySaved = updatedList.any { saved ->
            ScheduleProgramMerger.schedulesStructurallyEqual(saved.schedules, currentSchedules)
        }
        // 3) Check if current schedule is an unmodified official template (no need to overwrite previous backup)
        val matchesOfficialTemplate = ProgramTemplatePresets.OFFICIAL_TEMPLATES.any { tmpl ->
            ScheduleProgramMerger.schedulesStructurallyEqual(
                tmpl.buildSchedules("cmp"),
                currentSchedules,
                ignoreAlarms = true
            )
        }

        if (!alreadySaved && !matchesOfficialTemplate) {
            val backupIdx = updatedList.indexOfFirst { it.id == ScheduleProfileStore.AUTO_BACKUP_ID }
            val backupProfile = SavedCustomSchedule(
                id = ScheduleProfileStore.AUTO_BACKUP_ID,
                name = lang.t("Jadwal Sebelumnya", "Previous Schedule"),
                isAutoBackup = true,
                updatedAtMs = System.currentTimeMillis(),
                schedules = currentSchedules
            )
            if (backupIdx != -1) {
                updatedList[backupIdx] = backupProfile
            } else {
                updatedList.add(0, backupProfile)
            }
            createdBackup = true
        }

        return lib.copy(
            savedSchedules = updatedList.take(ScheduleProfileStore.MAX_SAVED_PROFILES),
            activeProfileId = targetProfileId,
            activeProfileName = targetProfileName
        ) to createdBackup
    }

    fun saveCurrentScheduleAsCustom(rawName: String) {
        val uid = resolveActiveUid() ?: return
        val current = _schedules.value
        if (current.isEmpty()) return
        val lang = prefsStore.state.value.lang
        val cleanedName = rawName.trim().take(48).ifEmpty {
            lang.t("Jadwal Kustom", "Custom Schedule")
        }
        val lib = _scheduleLibrary.value
        val newProfile = SavedCustomSchedule(
            id = "custom_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}",
            name = cleanedName,
            isAutoBackup = false,
            updatedAtMs = System.currentTimeMillis(),
            schedules = current
        )
        val nextList = (listOf(newProfile) + lib.savedSchedules)
            .take(ScheduleProfileStore.MAX_SAVED_PROFILES)
        haptics.setComplete()
        persistScheduleLibrary(
            uid,
            lib.copy(
                savedSchedules = nextList,
                activeProfileId = newProfile.id,
                activeProfileName = newProfile.name
            )
        )
        _snackbarEvents.tryEmit(
            lang.t(
                "\"$cleanedName\" tersimpan di bagian atas tab Jadwal.",
                "\"$cleanedName\" saved at the top of the Schedule tab."
            )
        )
    }

    fun renameCustomSchedule(profileId: String, rawNewName: String) {
        val uid = resolveActiveUid() ?: return
        val lang = prefsStore.state.value.lang
        val cleaned = rawNewName.trim().take(48)
        if (cleaned.isEmpty()) return
        val lib = _scheduleLibrary.value
        val idx = lib.savedSchedules.indexOfFirst { it.id == profileId }
        if (idx == -1) return
        val updatedList = lib.savedSchedules.toMutableList()
        updatedList[idx] = updatedList[idx].copy(
            name = cleaned,
            isAutoBackup = false,
            updatedAtMs = System.currentTimeMillis()
        )
        val nextActiveName = if (lib.activeProfileId == profileId) cleaned else lib.activeProfileName
        haptics.buttonTap()
        persistScheduleLibrary(
            uid,
            lib.copy(
                savedSchedules = updatedList,
                activeProfileName = nextActiveName
            )
        )
        _snackbarEvents.tryEmit(
            lang.t("Nama jadwal diubah menjadi \"$cleaned\".", "Renamed schedule to \"$cleaned\".")
        )
    }

    fun deleteCustomSchedule(profileId: String) {
        val uid = resolveActiveUid() ?: return
        val lang = prefsStore.state.value.lang
        val lib = _scheduleLibrary.value
        val target = lib.savedSchedules.firstOrNull { it.id == profileId } ?: return
        val nextList = lib.savedSchedules.filterNot { it.id == profileId }
        val clearActive = lib.activeProfileId == profileId
        haptics.destructive()
        persistScheduleLibrary(
            uid,
            lib.copy(
                savedSchedules = nextList,
                activeProfileId = if (clearActive) null else lib.activeProfileId,
                activeProfileName = if (clearActive) null else lib.activeProfileName
            )
        )
        _snackbarEvents.tryEmit(
            lang.t("\"${target.name}\" dihapus dari daftar tersimpan.", "Removed \"${target.name}\" from saved schedules.")
        )
    }

    fun applyOfficialProgramTemplate(
        templateId: String,
        preserveAlarmsAndRingtones: Boolean
    ) {
        val template = ProgramTemplatePresets.findById(templateId) ?: return
        val uid = resolveActiveUid() ?: return
        val lang = prefsStore.state.value.lang
        applyScheduleProfileInternal(
            uid = uid,
            targetProfileId = template.id,
            targetProfileName = template.title(lang),
            targetSchedules = template.buildSchedules(uid),
            preserveAlarmsAndRingtones = preserveAlarmsAndRingtones
        )
    }

    fun applySavedCustomSchedule(
        profileId: String,
        preserveAlarmsAndRingtones: Boolean
    ) {
        val uid = resolveActiveUid() ?: return
        val saved = _scheduleLibrary.value.savedSchedules.firstOrNull { it.id == profileId } ?: return
        applyScheduleProfileInternal(
            uid = uid,
            targetProfileId = saved.id,
            targetProfileName = saved.name,
            targetSchedules = saved.schedules,
            preserveAlarmsAndRingtones = preserveAlarmsAndRingtones
        )
    }

    fun saveBodyTrainingProfile(profile: BodyTrainingProfile) {
        val uid = resolveActiveUid() ?: return
        val normalized = profile.copy(isConfigured = true)
        _bodyProfile.value = normalized
        prefsStore.saveBodyProfile(uid, normalized)
    }

    fun saveBodyMetric(entry: BodyMetricEntry) {
        val uid = resolveActiveUid() ?: return
        val lang = prefsStore.state.value.lang
        val clean = BodyMetricsEvaluator.sanitizeEntry(entry.copy(userId = uid))
        if (!BodyMetricsEvaluator.isValidDateKey(clean.dateKey)) return
        val nowMs = System.currentTimeMillis()
        val stamped = clean.copy(
            serverCreatedAtMs = if (clean.serverCreatedAtMs > 0L) clean.serverCreatedAtMs else nowMs,
            serverUpdatedAtMs = nowMs
        )
        val updatedList = BodyMetricsEvaluator.sortedDescending(
            _bodyMetrics.value.filterNot { it.dateKey == stamped.dateKey } + stamped
        )
        _bodyMetrics.value = updatedList
        val newest = updatedList.firstOrNull()
        if (newest != null && newest.dateKey == stamped.dateKey) {
            val nextProfile = _bodyProfile.value.copy(weightKg = stamped.weightKg)
            _bodyProfile.value = nextProfile
            prefsStore.saveBodyProfile(uid, nextProfile)
        }
        haptics.setComplete()
        scheduleCachePersist(uid, markInitialized = true)
        _snackbarEvents.tryEmit(
            lang.t(
                "Catatan tubuh ${stamped.dateKey} tersimpan (${GymModelHelpers.formatWeight(stamped.weightKg)} kg).",
                "Body check-in saved for ${stamped.dateKey} (${GymModelHelpers.formatWeight(stamped.weightKg)} kg)."
            )
        )
        if (!isLocalOnlySession(uid)) {
            viewModelScope.launch {
                runCatching {
                    repo.saveBodyMetric(uid, stamped)
                }.onFailure { err ->
                    _snackbarEvents.tryEmit(
                        lang.t(
                            "Tersimpan lokal; sinkronisasi cloud tertunda: ${err.localizedMessage ?: "Coba lagi"}",
                            "Saved locally; cloud sync pending: ${err.localizedMessage ?: "Retry"}"
                        )
                    )
                }
            }
        }
    }

    fun deleteBodyMetric(dateKey: String) {
        val uid = resolveActiveUid() ?: return
        if (!BodyMetricsEvaluator.isValidDateKey(dateKey)) return
        val lang = prefsStore.state.value.lang
        haptics.destructive()
        _bodyMetrics.value = _bodyMetrics.value.filterNot { it.dateKey == dateKey }
        scheduleCachePersist(uid, markInitialized = true)
        _snackbarEvents.tryEmit(
            lang.t("Catatan tanggal $dateKey dihapus.", "Deleted check-in for $dateKey.")
        )
        if (!isLocalOnlySession(uid)) {
            viewModelScope.launch {
                runCatching { repo.deleteBodyMetric(uid, dateKey) }
            }
        }
    }

    fun applyPersonalizedSchedule(
        plan: CalculatedProgramPlan,
        customSchedules: Map<DayKey, DaySchedule>,
        preserveAlarmsAndRingtones: Boolean = true
    ) {
        val uid = resolveActiveUid() ?: return
        val lang = prefsStore.state.value.lang
        val savedProfile = plan.profile.copy(isConfigured = true)
        _bodyProfile.value = savedProfile
        prefsStore.saveBodyProfile(uid, savedProfile)
        applyScheduleProfileInternal(
            uid = uid,
            targetProfileId = plan.programId,
            targetProfileName = plan.programName(lang),
            targetSchedules = customSchedules,
            preserveAlarmsAndRingtones = preserveAlarmsAndRingtones
        )
    }

    private fun applyScheduleProfileInternal(
        uid: String,
        targetProfileId: String,
        targetProfileName: String,
        targetSchedules: Map<DayKey, DaySchedule>,
        preserveAlarmsAndRingtones: Boolean
    ) {
        if (_applyingScheduleProfile.value) return
        val lang = prefsStore.state.value.lang
        val currentSchedules = _schedules.value
        val merged = ScheduleProgramMerger.mergeWithExistingAlarms(
            target = targetSchedules,
            existing = currentSchedules,
            preserveAlarmsAndRingtones = preserveAlarmsAndRingtones,
            userId = uid
        )

        val (nextLib, createdBackup) = buildLibraryWithPreviousBackup(
            lib = _scheduleLibrary.value,
            currentSchedules = currentSchedules,
            targetProfileId = targetProfileId,
            targetProfileName = targetProfileName,
            lang = lang
        )

        viewModelScope.launch {
            _applyingScheduleProfile.value = true
            try {
                writeMutex.withLock {
                    haptics.workoutComplete()
                    val profileSeqs = merged.mapValues { (day, sched) ->
                        val seq = scheduleEditSeq.incrementAndGet()
                        pendingScheduleEdits[day] = seq to sched
                        seq
                    }
                    _schedules.value = merged
                    persistScheduleLibrary(uid, nextLib)
                    syncNativeAlarmsIfReady()
                    refreshMascotDialogueOnly()
                    scheduleCachePersist(uid, markInitialized = true)
                    if (!isLocalOnlySession(uid)) {
                        repo.replaceAllSchedules(uid, merged)
                    }
                    profileSeqs.forEach { (day, seq) ->
                        if (pendingScheduleEdits[day]?.first == seq) {
                            pendingScheduleEdits.remove(day)
                        }
                    }
                }
                val msg = if (createdBackup) {
                    lang.t(
                        "Jadwal \"$targetProfileName\" aktif! Jadwal lama diamankan di \"Jadwal Sebelumnya\".",
                        "\"$targetProfileName\" active! Old schedule saved under \"Previous Schedule\"."
                    )
                } else {
                    lang.t(
                        "Jadwal \"$targetProfileName\" diterapkan.",
                        "\"$targetProfileName\" schedule applied."
                    )
                }
                _snackbarEvents.tryEmit(msg)
                updateMascotSpeech(playChirp = true, speakTts = false, lockDialogue = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _snackbarEvents.tryEmit(
                    lang.t(
                        "Jadwal diterapkan di perangkat, sinkronisasi cloud tertunda: ${e.localizedMessage ?: "Coba lagi"}",
                        "Applied locally; cloud sync pending: ${e.localizedMessage ?: "Retry"}"
                    )
                )
            } finally {
                _applyingScheduleProfile.value = false
            }
        }
    }

    // --- Profile & Ringtone Settings ---

    fun updateProfile(
        displayName: String? = null,
        defaultRingtoneId: String? = null,
        restRingtoneId: String? = null,
        volume: Double? = null,
        notificationsEnabled: Boolean? = null,
        snoozeMinutes: Int? = null,
        autoStartRestTimer: Boolean? = null
    ) {
        val uid = resolveActiveUid() ?: return
        val isLocal = isLocalOnlySession(uid)
        val cleanedName = displayName?.trim()?.take(100)?.ifEmpty { null }
        if (!isLocal && cleanedName != null) {
            pendingConfirmedNames[uid] = cleanedName
        }
        val current = _profile.value ?: UserProfile(
            userId = uid,
            displayName = cleanedName ?: "",
            email = if (isLocal) "local@device" else (_user.value?.email ?: "")
        )
        _profile.value = current.copy(
            displayName = cleanedName ?: current.displayName,
            defaultRingtoneId = defaultRingtoneId?.takeIf { it.isNotBlank() } ?: current.defaultRingtoneId,
            restRingtoneId = restRingtoneId?.takeIf { it.isNotBlank() } ?: current.restRingtoneId,
            volume = volume?.coerceIn(0.0, 1.0) ?: current.volume,
            notificationsEnabled = notificationsEnabled ?: current.notificationsEnabled,
            snoozeMinutes = snoozeMinutes?.coerceIn(1, 60) ?: current.snoozeMinutes,
            autoStartRestTimer = autoStartRestTimer ?: current.autoStartRestTimer
        )
        syncNativeAlarmsIfReady()
        refreshMascotDialogueOnly()
        scheduleCachePersist(uid, markInitialized = true)
        if (isLocal) return
        viewModelScope.launch {
            try {
                repo.updateProfile(
                    uid = uid,
                    displayName = displayName,
                    defaultRingtoneId = defaultRingtoneId,
                    restRingtoneId = restRingtoneId,
                    volume = volume,
                    notificationsEnabled = notificationsEnabled,
                    snoozeMinutes = snoozeMinutes,
                    autoStartRestTimer = autoStartRestTimer
                )
                refreshMascotDialogueOnly()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _snackbarEvents.tryEmit("Gagal menyimpan pengaturan: ${e.localizedMessage ?: "Error"}")
            }
        }
    }

    fun previewRingtone(ringtoneId: String) {
        if (_previewingRingtoneId.value == ringtoneId) {
            stopRingtonePreview()
            return
        }
        haptics.buttonTap()
        _previewingRingtoneId.value = ringtoneId
        val vol = (_profile.value?.volume ?: 0.85).toFloat()
        audioEngine.play(
            ringtoneId = ringtoneId,
            volume = vol,
            loop = false,
            useAlarmStream = false,
            customRingtones = _customRingtones.value
        ) {
            if (_previewingRingtoneId.value == ringtoneId) {
                _previewingRingtoneId.value = null
            }
        }
    }

    fun stopRingtonePreview() {
        audioEngine.stop()
        _previewingRingtoneId.value = null
    }

    fun importCustomRingtone(uri: Uri) {
        val uid = resolveActiveUid() ?: return
        viewModelScope.launch {
            _uploadingRingtone.value = true
            val id = "tone_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}"
            val res = NativeAudioEngine.importAudioFromUri(
                context = getApplication(),
                uri = uri,
                userId = uid,
                ringtoneId = id
            )
            res.fold(
                onSuccess = { tone ->
                    if (isLocalOnlySession(uid)) {
                        _customRingtones.value = _customRingtones.value.filterNot { it.id == tone.id } + tone
                        scheduleCachePersist(uid, markInitialized = true)
                        haptics.setComplete()
                        val lang = prefsStore.state.value.lang
                        _snackbarEvents.tryEmit(
                            lang.t(
                                "Ringtone \"${tone.name}\" siap dipakai di perangkat!",
                                "Ringtone \"${tone.name}\" is ready on device!"
                            )
                        )
                    } else {
                        try {
                            repo.addCustomRingtone(uid, tone)
                            haptics.setComplete()
                            val lang = prefsStore.state.value.lang
                            _snackbarEvents.tryEmit(
                                lang.t(
                                    "Ringtone \"${tone.name}\" siap dipakai!",
                                    "Ringtone \"${tone.name}\" is ready!"
                                )
                            )
                        } catch (e: Exception) {
                            _snackbarEvents.tryEmit("Gagal menyimpan ringtone ke Cloud: ${e.localizedMessage ?: "Error"}")
                        }
                    }
                },
                onFailure = { err ->
                    _snackbarEvents.tryEmit(err.localizedMessage ?: "Gagal mengimpor file audio.")
                }
            )
            _uploadingRingtone.value = false
        }
    }

    fun deleteCustomRingtone(ringtoneId: String) {
        val uid = resolveActiveUid() ?: return
        haptics.destructive()
        if (_previewingRingtoneId.value == ringtoneId) {
            stopRingtonePreview()
        }
        if (isLocalOnlySession(uid)) {
            _customRingtones.value = _customRingtones.value.filterNot { it.id == ringtoneId }
            NativeAudioEngine.deleteLocalRingtoneFile(getApplication(), ringtoneId)
            val prof = _profile.value
            if (prof != null && (prof.defaultRingtoneId == ringtoneId || prof.restRingtoneId == ringtoneId)) {
                _profile.value = prof.copy(
                    defaultRingtoneId = if (prof.defaultRingtoneId == ringtoneId) "builtin_athletic_bell" else prof.defaultRingtoneId,
                    restRingtoneId = if (prof.restRingtoneId == ringtoneId) "builtin_kettlebell_chime" else prof.restRingtoneId
                )
            }
            val updatedScheds = _schedules.value.mapValues { (_, sched) ->
                if (sched.ringtoneId == ringtoneId) sched.copy(ringtoneId = "default") else sched
            }
            _schedules.value = updatedScheds
            syncNativeAlarmsIfReady()
            scheduleCachePersist(uid, markInitialized = true)
            return
        }
        viewModelScope.launch {
            try {
                repo.deleteCustomRingtone(uid, ringtoneId)
                NativeAudioEngine.deleteLocalRingtoneFile(getApplication(), ringtoneId)

                val prof = _profile.value
                if (prof?.defaultRingtoneId == ringtoneId) {
                    repo.updateProfile(uid, defaultRingtoneId = "builtin_athletic_bell")
                }
                if (prof?.restRingtoneId == ringtoneId) {
                    repo.updateProfile(uid, restRingtoneId = "builtin_kettlebell_chime")
                }
                _schedules.value.values
                    .filter { it.ringtoneId == ringtoneId }
                    .forEach { sched ->
                        val resetSched = sched.copy(ringtoneId = "default")
                        repo.updateSchedule(
                            uid = uid,
                            dayKey = sched.dayKey,
                            ringtoneId = "default",
                            fallbackSchedule = resetSched
                        )
                    }
            } catch (e: Exception) {
                _snackbarEvents.tryEmit("Gagal menghapus ringtone: ${e.localizedMessage ?: "Error"}")
            }
        }
    }

    // --- Workout Celebrations & Full Backup Export / Import (Merge) ---

    private fun emitWorkoutCelebration(
        entry: WorkoutLogEntry?,
        completedSet: WorkoutSetLog?,
        newPr: NewPrAchievement?,
        isAllDone: Boolean,
        completedCount: Int,
        totalCount: Int
    ) {
        val lang = prefsStore.state.value.lang
        val id = celebrationSeq.incrementAndGet()
        val event = when {
            isAllDone -> {
                val prNote = newPr?.let { " · PR ${it.exerciseName}!" }.orEmpty()
                WorkoutCelebrationEvent(
                    id = id,
                    kind = WorkoutCelebrationKind.SESSION_COMPLETE,
                    title = lang.t("SESI LATIHAN TUNTAS!", "SESSION COMPLETE!"),
                    subtitle = lang.t(
                        "$completedCount/$totalCount set selesai hari ini$prNote",
                        "$completedCount/$totalCount sets crushed today$prNote"
                    ),
                    badgeText = "100%"
                )
            }
            newPr != null -> {
                val prDetail = when {
                    newPr.isDurationPr && newPr.newDurationSeconds > 0 ->
                        "${newPr.exerciseName} · ${GymModelHelpers.formatCompactDuration(newPr.newDurationSeconds, lang)}"
                    newPr.isWeightPr && newPr.newWeightKg > 0.0 ->
                        "${newPr.exerciseName} · ${GymModelHelpers.formatWeight(newPr.newWeightKg)} kg"
                    newPr.newEst1RmKg > 0.0 ->
                        "${newPr.exerciseName} · 1RM ${GymModelHelpers.formatWeight(newPr.newEst1RmKg)} kg"
                    else -> newPr.exerciseName
                }
                WorkoutCelebrationEvent(
                    id = id,
                    kind = WorkoutCelebrationKind.NEW_PR,
                    title = lang.t("REKOR PRIBADI BARU!", "NEW PERSONAL RECORD!"),
                    subtitle = prDetail,
                    badgeText = "NEW PR"
                )
            }
            else -> {
                val setNum = completedSet?.setNumber ?: 1
                val exName = entry?.name ?: lang.t("Gerakan", "Exercise")
                WorkoutCelebrationEvent(
                    id = id,
                    kind = WorkoutCelebrationKind.SET_DONE,
                    title = lang.t("Set #$setNum Selesai", "Set #$setNum Complete"),
                    subtitle = exName,
                    badgeText = "$completedCount/$totalCount"
                )
            }
        }
        _workoutCelebration.value = event
    }

    fun dismissWorkoutCelebration(id: Long) {
        if (_workoutCelebration.value?.id == id) {
            _workoutCelebration.value = null
        }
    }

    @VisibleForTesting
    internal fun triggerCelebrationForTesting(event: WorkoutCelebrationEvent) {
        _workoutCelebration.value = event
    }

    fun suggestedBackupFileName(): String = "velolift-backup-${_todayDateKey.value}.json"

    fun exportBackupToUri(uri: Uri) {
        if (_backupBusy.value) return
        val lang = prefsStore.state.value.lang
        val payload = VeloliftBackupPayload(
            exportedAtMs = System.currentTimeMillis(),
            profile = _profile.value,
            preferences = prefsStore.state.value,
            schedules = _schedules.value,
            savedCustomSchedules = _scheduleLibrary.value.savedSchedules,
            activeScheduleProfileId = _scheduleLibrary.value.activeProfileId,
            activeScheduleProfileName = _scheduleLibrary.value.activeProfileName,
            workoutHistory = _workoutHistory.value,
            todayLog = _todayLog.value,
            weeklyStreak = _weeklyStreak.value,
            bodyProfile = _bodyProfile.value.takeIf { it.isConfigured },
            bodyMetrics = _bodyMetrics.value
        )
        viewModelScope.launch {
            _backupBusy.value = true
            try {
                val json = withContext(Dispatchers.Default) {
                    VeloliftBackupCodec.encodeBackup(payload)
                }
                withContext(Dispatchers.IO) {
                    val resolver = getApplication<Application>().contentResolver
                    resolver.openOutputStream(uri, "wt")?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                        out.flush()
                    } ?: resolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                        out.flush()
                    } ?: throw IllegalStateException("OutputStream unavailable")
                }
                val summary = VeloliftBackupCodec.summarize(payload)
                haptics.setComplete()
                _snackbarEvents.tryEmit(
                    lang.t(
                        "Cadangan berhasil diekspor (${summary.workoutLogsCount} sesi, ${summary.gymDaysCount} hari latihan).",
                        "Backup exported (${summary.workoutLogsCount} sessions, ${summary.gymDaysCount} training days)."
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _snackbarEvents.tryEmit(
                    lang.t(
                        "Gagal mengekspor cadangan: ${e.localizedMessage ?: "Coba lokasi lain."}",
                        "Failed to export backup: ${e.localizedMessage ?: "Try another location."}"
                    )
                )
            } finally {
                _backupBusy.value = false
            }
        }
    }

    fun inspectBackupFromUri(uri: Uri) {
        if (_backupBusy.value) return
        val uid = resolveActiveUid() ?: return
        val lang = prefsStore.state.value.lang
        viewModelScope.launch {
            _backupBusy.value = true
            try {
                val raw = withContext(Dispatchers.IO) {
                    val resolver = getApplication<Application>().contentResolver
                    resolver.openInputStream(uri)?.use { input ->
                        val maxBytes = 12 * 1024 * 1024
                        val bytes = input.readBytes()
                        if (bytes.size > maxBytes) {
                            throw IllegalArgumentException("File too large")
                        }
                        bytes.toString(Charsets.UTF_8)
                    } ?: throw IllegalStateException("InputStream unavailable")
                }
                val payload = withContext(Dispatchers.Default) {
                    VeloliftBackupCodec.decodeBackup(raw, uid)
                }
                val summary = withContext(Dispatchers.Default) {
                    VeloliftBackupCodec.summarize(payload)
                }
                haptics.buttonTap()
                _pendingBackupImport.value = PendingBackupImport(payload = payload, summary = summary)
            } catch (e: CancellationException) {
                throw e
            } catch (e: VeloliftBackupException) {
                val errMsg = when (e.reason) {
                    BackupCodecErrorReason.EMPTY -> lang.t("File cadangan kosong.", "Backup file is empty.")
                    BackupCodecErrorReason.INVALID_JSON -> lang.t("Format JSON cadangan tidak valid.", "Invalid backup JSON format.")
                    BackupCodecErrorReason.UNSUPPORTED_FORMAT -> lang.t("File ini bukan cadangan Velolift yang valid.", "This file is not a valid Velolift backup.")
                    BackupCodecErrorReason.UNSUPPORTED_VERSION -> lang.t("Versi skema cadangan belum didukung.", "Backup schema version is not supported.")
                    BackupCodecErrorReason.NO_RECOGNIZED_DATA -> lang.t("Tidak ada data yang bisa dipulihkan dari file ini.", "No restorable data found in this file.")
                }
                _snackbarEvents.tryEmit(errMsg)
            } catch (e: Exception) {
                _snackbarEvents.tryEmit(
                    lang.t(
                        "Gagal membaca file cadangan: ${e.localizedMessage ?: "File rusak."}",
                        "Failed to read backup file: ${e.localizedMessage ?: "Corrupted file."}"
                    )
                )
            } finally {
                _backupBusy.value = false
            }
        }
    }

    fun dismissBackupImportPreview() {
        _pendingBackupImport.value = null
    }

    fun confirmMergeBackupImport() {
        val pending = _pendingBackupImport.value ?: return
        val uid = resolveActiveUid() ?: return
        if (_backupBusy.value) return
        viewModelScope.launch {
            _backupBusy.value = true
            try {
                val outcome = withContext(Dispatchers.Default) {
                    VeloliftBackupCodec.mergeBackup(
                        payload = pending.payload,
                        targetUid = uid,
                        todayDateKey = _todayDateKey.value,
                        existingProfile = _profile.value,
                        existingPreferences = prefsStore.state.value,
                        existingSchedules = _schedules.value,
                        existingScheduleLibrary = _scheduleLibrary.value,
                        existingWorkoutHistory = _workoutHistory.value,
                        existingTodayLog = _todayLog.value,
                        availableCustomRingtoneIds = _customRingtones.value.map { it.id }.toSet(),
                        existingBodyProfile = _bodyProfile.value,
                        existingBodyMetrics = _bodyMetrics.value
                    )
                }

                writeMutex.withLock {
                    _profile.value = outcome.mergedProfile
                    val latestMetricWeight = outcome.mergedBodyMetrics.firstOrNull()?.weightKg
                    val mergedBp = outcome.mergedBodyProfile?.let { bp ->
                        if (latestMetricWeight != null) bp.copy(weightKg = latestMetricWeight) else bp
                    }
                    mergedBp?.let { bp ->
                        _bodyProfile.value = bp
                        prefsStore.saveBodyProfile(uid, bp)
                    }
                    _bodyMetrics.value = outcome.mergedBodyMetrics
                    prefsStore.applyBackupPreferences(outcome.mergedPreferences)
                    com.fathan.ironpulse.util.LauncherIconManager.applyLauncherIcon(
                        getApplication(),
                        outcome.mergedPreferences.appIconStyle
                    )
                    haptics.enabled = outcome.mergedPreferences.hapticsEnabled
                    _timePhase.value = GymModelHelpers.resolveDayTimePhase(
                        outcome.mergedPreferences.todayThemeMode,
                        Calendar.getInstance()
                    )
                    if (outcome.mergedProfile.displayName.isNotBlank() &&
                        outcome.mergedProfile.displayName != "Atlet Velolift"
                    ) {
                        prefsStore.setNameConfirmed(uid, true)
                    }

                    val mergeSeqs = outcome.mergedSchedules.mapValues { (day, sched) ->
                        val seq = scheduleEditSeq.incrementAndGet()
                        pendingScheduleEdits[day] = seq to sched
                        seq
                    }
                    _schedules.value = outcome.mergedSchedules
                    persistScheduleLibrary(uid, outcome.mergedScheduleLibrary)
                    _workoutHistory.value = outcome.mergedWorkoutHistory
                    _todayLog.value = outcome.mergedTodayLog
                    _weeklyStreak.value = outcome.mergedWeeklyStreak

                    withContext(Dispatchers.IO) {
                        persistSnapshotNow(uid, markInitialized = true)
                    }

                    if (!isLocalOnlySession(uid)) {
                        runCatching {
                            repo.migrateLocalDataToCloud(
                                uid = uid,
                                profile = outcome.mergedProfile,
                                schedules = outcome.mergedSchedules,
                                logs = outcome.mergedWorkoutHistory,
                                customRingtones = emptyList(),
                                bodyMetrics = outcome.mergedBodyMetrics
                            )
                        }
                    }

                    mergeSeqs.forEach { (day, seq) ->
                        if (pendingScheduleEdits[day]?.first == seq) {
                            pendingScheduleEdits.remove(day)
                        }
                    }
                }

                _pendingBackupImport.value = null
                syncNativeAlarmsIfReady()
                refreshMascotDialogueOnly()
                evaluateAndTriggerMedalUnlock()
                haptics.workoutComplete()
                val lang = prefsStore.state.value.lang
                _snackbarEvents.tryEmit(
                    lang.t(
                        "Berhasil digabung: +${outcome.addedWorkoutsCount} sesi baru, ${outcome.updatedWorkoutsCount} sesi diperkaya, +${outcome.addedExercisesCount} gerakan.",
                        "Merged cleanly: +${outcome.addedWorkoutsCount} new sessions, ${outcome.updatedWorkoutsCount} enriched, +${outcome.addedExercisesCount} exercises."
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val lang = prefsStore.state.value.lang
                _snackbarEvents.tryEmit(
                    lang.t(
                        "Gagal menggabungkan cadangan: ${e.localizedMessage ?: "Coba lagi."}",
                        "Failed to merge backup: ${e.localizedMessage ?: "Retry."}"
                    )
                )
            } finally {
                _backupBusy.value = false
            }
        }
    }

    // --- Test Alarms (In-App + Native 5s) ---

    fun triggerInAppTestAlarm() {
        haptics.alarmAlert()
        val lang = prefsStore.state.value.lang
        val todaySched = _schedules.value[_todayDayKey.value]
        val prof = _profile.value
        val (resolvedId, resolvedName) = GymModelHelpers.resolveRingtoneName(
            ringtoneId = todaySched?.ringtoneId,
            defaultRingtoneId = prof?.defaultRingtoneId ?: "builtin_athletic_bell",
            customRingtones = _customRingtones.value
        )
        val vol = (prof?.volume ?: 0.85).toFloat()
        audioEngine.play(
            ringtoneId = resolvedId,
            volume = vol,
            loop = true,
            useAlarmStream = true,
            customRingtones = _customRingtones.value
        )
        _activeTestAlarm.value = ActiveTestAlarmState(
            timeLabel = GymModelHelpers.formatAlarmTime(
                GymModelHelpers.formatHHMM(Date()),
                prefsStore.state.value.clockFormat,
                lang
            ),
            focusTitle = todaySched?.focusTitle ?: lang.t("Simulasi Alarm Latihan", "Workout Alarm Test"),
            ringtoneId = resolvedId,
            ringtoneName = resolvedName
        )
    }

    fun dismissInAppTestAlarm(openWorkoutAfter: Boolean = false) {
        audioEngine.stop()
        _activeTestAlarm.value = null
        if (openWorkoutAfter) {
            selectTab(AppTab.WORKOUT)
        }
    }

    fun snoozeInAppTestAlarm() {
        val current = _activeTestAlarm.value
        val snoozeMin = _profile.value?.snoozeMinutes ?: 5
        val vol = (_profile.value?.volume ?: 0.85).toFloat()
        audioEngine.stop()
        _activeTestAlarm.value = null
        if (current != null) {
            AlarmScheduler.scheduleSnooze(
                context = getApplication(),
                dayKey = _todayDayKey.value.key,
                focusTitle = current.focusTitle,
                snoozeMinutes = snoozeMin,
                volume = vol,
                ringtoneId = current.ringtoneId
            )
            val lang = prefsStore.state.value.lang
            _snackbarEvents.tryEmit(
                lang.t(
                    "Alarm ditunda $snoozeMin menit di latar belakang Android.",
                    "Alarm snoozed for $snoozeMin min in Android background."
                )
            )
        }
    }

    fun schedule5SecondNativeTestAlarm() {
        haptics.buttonTap()
        val lang = prefsStore.state.value.lang
        val todaySched = _schedules.value[_todayDayKey.value]
        val prof = _profile.value
        val (resolvedId, _) = GymModelHelpers.resolveRingtoneName(
            ringtoneId = todaySched?.ringtoneId,
            defaultRingtoneId = prof?.defaultRingtoneId ?: "builtin_athletic_bell",
            customRingtones = _customRingtones.value
        )
        val exact = AlarmScheduler.scheduleTestAlarm5Seconds(
            context = getApplication(),
            focusTitle = todaySched?.focusTitle ?: "Tes Alarm Velolift",
            ringtoneId = resolvedId,
            volume = (prof?.volume ?: 0.85).toFloat()
        )
        _snackbarEvents.tryEmit(
            if (exact) {
                lang.t(
                    "Alarm uji Android dijadwalkan 5 detik lagi (Exact Alarm aktif).",
                    "Android test alarm scheduled in 5 seconds (Exact Alarm active)."
                )
            } else {
                lang.t(
                    "Notifikasi uji dijadwalkan 5 detik lagi. Izinkan Exact Alarm agar presisi.",
                    "Test notification scheduled in 5 seconds. Enable Exact Alarm for precision."
                )
            }
        )
    }

    // --- Mascot Companion State Machine ---

    private fun initializeInitialPose() {
        val cal = Calendar.getInstance()
        val phase = GymModelHelpers.resolveDayTimePhase(prefsStore.state.value.todayThemeMode, cal)
        lastObservedTimePhase = phase
        mascotPhasePoseIdx = initialPhasePoseIndex(phase, cal.get(Calendar.HOUR_OF_DAY))
        pushRecentPose(mascotPhasePoseIdx)
    }

    private fun startMascotLifeLoops() {
        // 1. Organic Eye Blinking + occasional Double Blink — tailored by personality & time phase
        viewModelScope.launch {
            while (true) {
                val prefs = prefsStore.state.value
                val current = _mascotState.value
                val isCoach = prefs.mascotPersonality == MascotPersonality.COACH
                val isNight = current.timePhase == DayTimePhase.NIGHT
                val waitRange = when {
                    isNight -> 3200L..5200L
                    isCoach -> 3000L..4800L
                    else -> 2300L..4000L
                }
                delay(waitRange.random())
                val staticMode = prefsStore.state.value.performance.staticMascot ||
                    prefsStore.state.value.performance.noAnimations
                val refreshed = _mascotState.value
                val eye = _mascotEyeState.value
                val closedEye = isMascotClosedEyeState(refreshed, eye)
                if (!staticMode && !closedEye) {
                    val holdMs = when {
                        isNight -> 105L
                        isCoach -> 62L
                        else -> 76L
                    }
                    suspend fun performSingleBlink() {
                        _mascotEyeState.value = _mascotEyeState.value.copy(blinkProgress = 0.48f)
                        delay(34L)
                        _mascotEyeState.value = _mascotEyeState.value.copy(blinkProgress = 1f)
                        delay(holdMs)
                        _mascotEyeState.value = _mascotEyeState.value.copy(blinkProgress = 0.42f)
                        delay(34L)
                        _mascotEyeState.value = _mascotEyeState.value.copy(blinkProgress = 0f)
                    }
                    performSingleBlink()
                    val doubleChance = if (isCoach) 14 else if (isNight) 18 else 28
                    if ((0..99).random() < doubleChance) {
                        delay(115L)
                        performSingleBlink()
                    }
                }
            }
        }

        // 2. Coupled Glance + Natural Head Tilt + Automatic Daytime Hype/Tips + Rare Night Sleep Checks
        viewModelScope.launch {
            while (true) {
                val isCoachLoop = prefsStore.state.value.mascotPersonality == MascotPersonality.COACH
                delay((if (isCoachLoop) 2500L..3900L else 1900L..3200L).random())
                val now = System.currentTimeMillis()
                val staticMode = prefsStore.state.value.performance.staticMascot ||
                    prefsStore.state.value.performance.noAnimations
                val current = _mascotState.value
                val eye = _mascotEyeState.value
                val lockActive = now < dialogueLockedUntilMs
                val closedEye = isMascotClosedEyeState(current, eye)

                if (staticMode || current.urgentMood != null || closedEye) {
                    if (eye.glanceX != 0f || eye.glanceY != 0f || eye.headTiltDeg != 0f) {
                        _mascotEyeState.value = eye.copy(glanceX = 0f, glanceY = 0f, headTiltDeg = 0f)
                    }
                } else {
                    val returnCenter = (0..99).random() < 36
                    val targets = if (isCoachLoop) GLANCE_TARGETS_COACH else GLANCE_TARGETS
                    val (gx, gy) = if (returnCenter) (0f to 0f) else targets.random()
                    val maxTilt = if (isCoachLoop) 3.2f else 6.2f
                    val tiltScale = if (isCoachLoop) 1.25f else 2.15f
                    val tilt = (gx * tiltScale + (-0.9f..0.9f).let { r ->
                        r.start + Math.random().toFloat() * (r.endInclusive - r.start)
                    }).coerceIn(-maxTilt, maxTilt)
                    if (eye.glanceX != gx || eye.glanceY != gy || eye.headTiltDeg != tilt) {
                        _mascotEyeState.value = eye.copy(
                            glanceX = gx,
                            glanceY = gy,
                            headTiltDeg = tilt
                        )
                    }
                }
                if (current.isDialogueLocked != lockActive) {
                    _mascotState.value = current.copy(isDialogueLocked = lockActive)
                }

                // Silent ambient expression shifts every ~24s during daytime only
                if (!staticMode && current.urgentMood == null && current.timePhase != DayTimePhase.NIGHT &&
                    now - lastSilentPoseAtMs >= 24_000L
                ) {
                    lastSilentPoseAtMs = now
                    rotateTimePoseOnly()
                }

                // Autonomous interaction (~64s day with automatic Tips; rare ~300s @ 30% chance at night)
                val chatGap = mascotAutoChatIntervalMs(current.timePhase)
                if (!lockActive && initialGreetingFired &&
                    now - lastAutoChatAtMs >= chatGap
                ) {
                    lastAutoChatAtMs = now
                    val phase = current.timePhase
                    if (phase == DayTimePhase.NIGHT) {
                        if (current.urgentMood == null && (0..99).random() < 30) {
                            val sleepyPose = NIGHT_AUTONOMOUS_CHECKIN_POSES.random()
                            val sleepIdx = NIGHT_POSES.indexOf(sleepyPose).takeIf { it >= 0 } ?: 0
                            mascotPhasePoseIdx = sleepIdx
                            pushRecentPose(sleepIdx)
                            updateMascotSpeech(playChirp = false, speakTts = false)
                            scheduleNightReturnToSleep(5500L)
                        }
                    } else if (shouldTriggerAutoDaytimeTip(phase, current.urgentMood)) {
                        if ((0..99).random() < 34) {
                            triggerAutomaticDaytimeTip(phase, speakTts = false)
                        } else {
                            val pool = posesForPhase(phase)
                            mascotPhasePoseIdx = pickFreshPoseIndex(pool.size, mascotPhasePoseIdx)
                            pushRecentPose(mascotPhasePoseIdx)
                            updateMascotSpeech(playChirp = true, speakTts = false)
                        }
                    } else {
                        updateMascotSpeech(playChirp = true, speakTts = false)
                    }
                }
            }
        }
    }

    private fun scheduleNightReturnToSleep(delayMs: Long) {
        nightWakeReturnJob?.cancel()
        nightWakeReturnJob = viewModelScope.launch {
            delay(delayMs)
            val current = _mascotState.value
            if (current.timePhase == DayTimePhase.NIGHT && current.urgentMood == null) {
                mascotPhasePoseIdx = 0
                val eye = _mascotEyeState.value
                if (eye.glanceX != 0f || eye.glanceY != 0f || eye.headTiltDeg != 0f) {
                    _mascotEyeState.value = eye.copy(glanceX = 0f, glanceY = 0f, headTiltDeg = 0f)
                }
                refreshMascotDialogueOnly()
            }
        }
    }

    private fun triggerMascotReactionPulse(
        kind: MascotReaction,
        durationMs: Long = 760L,
        combo: Int = 0,
        tiltDeg: Float = listOf(-5.2f, 5.2f).random()
    ) {
        mascotReactionClearJob?.cancel()
        val nextTick = _mascotEyeState.value.reactionTick + 1
        _mascotEyeState.value = _mascotEyeState.value.copy(
            reactionKind = kind,
            reactionTick = nextTick,
            comboCount = combo,
            headTiltDeg = tiltDeg
        )
        mascotReactionClearJob = viewModelScope.launch {
            delay(durationMs)
            val current = _mascotEyeState.value
            if (!current.isPetting) {
                _mascotEyeState.value = current.copy(
                    reactionKind = MascotReaction.NONE,
                    headTiltDeg = 0f,
                    comboCount = 0
                )
            }
        }
    }

    private fun triggerAutomaticDaytimeTip(
        phase: DayTimePhase,
        speakTts: Boolean
    ) {
        if (!shouldTriggerAutoDaytimeTip(phase, _mascotState.value.urgentMood)) return
        val prefs = prefsStore.state.value
        val cleanName = (_profile.value?.displayName ?: "").trim()
        val n = if (cleanName.isNotEmpty()) ", $cleanName" else ""
        val vol = (_profile.value?.volume ?: 0.85).toFloat()
        val now = System.currentTimeMillis()
        dialogueLockedUntilMs = now + 14_000L
        lastAutoChatAtMs = now

        val personality = prefs.mascotPersonality
        triggerMascotReactionPulse(
            kind = MascotReaction.TIP,
            durationMs = 1000L,
            tiltDeg = if (personality == MascotPersonality.COACH) 2.8f else 5.0f
        )
        val pool = MascotDialogues.buildQuickTipPool(prefs.lang, n, personality)
        mascotQuoteRoll = (mascotQuoteRoll + 1) % pool.size
        val picked = pool[mascotQuoteRoll]
        ttsSpeaker.stop()
        val nextEventId = _mascotState.value.speechEventId + 1
        val willSpeak = speakTts && prefs.mascotVoiceEnabled
        pendingSpeakEventId = if (willSpeak) nextEventId else -1
        val cooldownUntil = now + MASCOT_SPEECH_COOLDOWN_MS
        speechCooldownUntilMs = cooldownUntil
        _mascotState.value = _mascotState.value.copy(
            mood = MascotMood.READY,
            timePhase = phase,
            activeTimePose = TimePhasePose.CURIOUS,
            personality = personality,
            phaseColorHex = resolvePhaseThemeTokens(phase).accentBrightHex,
            activeLine = picked,
            speechEventId = nextEventId,
            isDialogueLocked = true,
            shouldSpeakAfterReveal = willSpeak,
            speechCooldownUntilMs = cooldownUntil
        )
        audioEngine.playMascotChirp("ready", vol, personality)
    }

    private fun buildPulseSituation(
        isPetting: Boolean,
        tapBurstCount: Int,
        nowMs: Long = System.currentTimeMillis(),
        justAchievedPr: NewPrAchievement? = null,
        isAutoContextEvent: Boolean = false
    ): PulseSituation {
        val prefs = prefsStore.state.value
        val phase = GymModelHelpers.resolveDayTimePhase(prefs.todayThemeMode)
        val entries = currentTodayEntriesSnapshot()
        val completedSets = entries.sumOf { e -> e.sets.count { it.completed } }
        val totalSets = entries.sumOf { it.sets.size }
        val rest = RestTimerService.state.value
        val runningExId = _exerciseTimers.value.entries.firstOrNull { it.value.running }?.key
        val runningName = runningExId?.let { id -> entries.firstOrNull { it.exerciseId == id }?.name }

        val mergedLogs = WorkoutAnalyticsEvaluator.mergeWorkoutLogs(_workoutHistory.value, _todayLog.value)
        val prs = WorkoutAnalyticsEvaluator.computePersonalRecords(mergedLogs, _todayDateKey.value)
        val muscleSummary = WorkoutAnalyticsEvaluator.computeMuscleAnalytics(
            logs = mergedLogs,
            period = AnalyticsPeriod.DAYS_30,
            todayDateKey = _todayDateKey.value
        )
        val pushPullRatio = if (muscleSummary.pullSets > 0) {
            muscleSummary.pushSets.toFloat() / muscleSummary.pullSets.toFloat()
        } else null

        return PulseSituation(
            lang = prefs.lang,
            personality = prefs.mascotPersonality,
            timePhase = phase,
            userName = (_profile.value?.displayName ?: "").trim(),
            activeTab = _activeTab.value,
            todayDayKey = _todayDayKey.value,
            todaySchedule = _schedules.value[_todayDayKey.value],
            completedSets = completedSets,
            totalSets = totalSets,
            workoutHistory = _workoutHistory.value,
            weeklyStreak = _weeklyStreak.value,
            restRemainingSec = if (rest.isActive) rest.remainingSeconds else 0,
            runningExerciseName = runningName,
            isPetting = isPetting,
            tapBurstCount = tapBurstCount,
            nowMs = nowMs,
            subViewTag = currentSubViewTag,
            screenDetailLabel = currentScreenDetailLabel,
            topPr = prs.firstOrNull(),
            recentPrName = prs.firstOrNull { it.isRecentPr }?.name,
            dominantMuscle = muscleSummary.dominantMuscle,
            undertrainedMuscle = muscleSummary.undertrainedMuscle,
            pushPullRatio = pushPullRatio,
            justAchievedPr = justAchievedPr,
            isAutoContextEvent = isAutoContextEvent
        )
    }

    private fun applyPulseMindDecision(
        decision: PulseMindDecision,
        playChirp: Boolean,
        speakTts: Boolean,
        lockDialogue: Boolean = true,
        chirpVolumeScale: Float = 1f
    ) {
        _pulseBioState.value = decision.nextBioState
        persistMascotRelationship(decision.nextBioState)
        val prefs = prefsStore.state.value
        val cal = Calendar.getInstance()
        val phase = GymModelHelpers.resolveDayTimePhase(prefs.todayThemeMode, cal)
        val pool = posesForPhase(phase)
        val pose = decision.suggestedPose ?: pool[mascotPhasePoseIdx % pool.size]
        val poseIdx = pool.indexOf(pose)
        if (poseIdx >= 0) {
            mascotPhasePoseIdx = poseIdx
            pushRecentPose(poseIdx)
        }
        val now = System.currentTimeMillis()
        dialogueLockedUntilMs = if (lockDialogue) now + 14_000L else 0L
        lastAutoChatAtMs = now
        val cooldownUntil = now + MASCOT_SPEECH_COOLDOWN_MS
        speechCooldownUntilMs = cooldownUntil

        val urgent = if (decision.mood in URGENT_MOODS) decision.mood else null
        val colorHex = resolveMascotColorHex(decision.mood, phase, prefs)
        ttsSpeaker.stop()
        val nextEventId = _mascotState.value.speechEventId + 1
        val willSpeak = speakTts && prefs.mascotVoiceEnabled
        pendingSpeakEventId = if (willSpeak) nextEventId else -1

        val nextState = _mascotState.value.copy(
            mood = decision.mood,
            timePhase = phase,
            urgentMood = urgent,
            activeTimePose = pose,
            personality = prefs.mascotPersonality,
            phaseColorHex = colorHex,
            activeLine = decision.line,
            speechEventId = nextEventId,
            isDialogueLocked = lockDialogue,
            shouldSpeakAfterReveal = willSpeak,
            speechCooldownUntilMs = cooldownUntil
        )
        _mascotState.value = nextState

        if (isMascotClosedEyeState(nextState, _mascotEyeState.value)) {
            val eye = _mascotEyeState.value
            if (eye.glanceX != 0f || eye.glanceY != 0f || eye.headTiltDeg != 0f) {
                _mascotEyeState.value = eye.copy(glanceX = 0f, glanceY = 0f, headTiltDeg = 0f)
            }
        }

        if (playChirp) {
            val baseVol = ((_profile.value?.volume ?: 0.85) * chirpVolumeScale).toFloat()
            val vol = if (phase == DayTimePhase.NIGHT && urgent == null) {
                (baseVol * 0.45f).coerceIn(0.15f, 0.5f)
            } else {
                baseVol.coerceIn(0.15f, 1.0f)
            }
            audioEngine.playMascotChirp(decision.chirpVariant, vol, prefs.mascotPersonality)
        }
    }

    fun tapMascot() {
        val now = System.currentTimeMillis()
        val prevBio = _pulseBioState.value
        val wasSulking = prevBio.isSulking(now)
        if (now < speechCooldownUntilMs && !wasSulking) {
            return
        }
        haptics.buttonTap()
        val cal = Calendar.getInstance()
        val prefs = prefsStore.state.value
        val personality = prefs.mascotPersonality
        val phase = GymModelHelpers.resolveDayTimePhase(prefs.todayThemeMode, cal)

        while (tapTimestampsMs.isNotEmpty() && now - tapTimestampsMs.first() > 6500L) {
            tapTimestampsMs.removeFirst()
        }
        tapTimestampsMs.addLast(now)
        val burstCount = tapTimestampsMs.size

        mascotComboCount = if (now - lastMascotTapAtMs <= 3800L) {
            (mascotComboCount + 1).coerceAtMost(99)
        } else {
            1
        }
        lastMascotTapAtMs = now
        mascotQuoteRoll = (mascotQuoteRoll + 1 + (0..9).random()) % 97

        val decision = PulseMindEngine.evaluateInteraction(
            prevBio = prevBio,
            situation = buildPulseSituation(
                isPetting = false,
                tapBurstCount = burstCount,
                nowMs = now
            ),
            roll = mascotQuoteRoll
        )

        if (phase == DayTimePhase.NIGHT) {
            mascotComboCount = 0
            val nextPose = decision.suggestedPose ?: TimePhasePose.YAWN
            val sleepyTilt = if (nextPose in CLOSED_EYE_POSES) 0f else if (personality == MascotPersonality.COACH) 1.4f else 2.2f
            triggerMascotReactionPulse(
                kind = MascotReaction.TAP_BOUNCE,
                durationMs = 540L,
                combo = 0,
                tiltDeg = sleepyTilt
            )
            applyPulseMindDecision(
                decision = decision,
                playChirp = true,
                speakTts = false,
                lockDialogue = true
            )
            scheduleNightReturnToSleep(5500L)
            return
        }

        val expr = decision.line.expression
        val nextPose = decision.suggestedPose ?: _mascotState.value.activeTimePose
        val isNextClosed = decision.mood in CLOSED_EYE_MOODS ||
            nextPose in CLOSED_EYE_POSES ||
            expr == MascotExpression.SULKING

        when {
            expr == MascotExpression.SULKING -> {
                triggerMascotReactionPulse(
                    kind = MascotReaction.SULK_TURN,
                    durationMs = 960L,
                    combo = burstCount,
                    tiltDeg = 0f
                )
            }
            expr == MascotExpression.ANNOYED || expr == MascotExpression.GRUMPY -> {
                triggerMascotReactionPulse(
                    kind = MascotReaction.ANNOYED_SHAKE,
                    durationMs = 740L,
                    combo = burstCount,
                    tiltDeg = if (mascotComboCount % 2 == 0) 4.4f else -4.4f
                )
            }
            expr == MascotExpression.IMPRESSED -> {
                triggerMascotReactionPulse(
                    kind = MascotReaction.PR_IMPRESSED,
                    durationMs = 1100L,
                    combo = burstCount,
                    tiltDeg = 0f
                )
            }
            burstCount >= 3 || mascotComboCount >= 3 -> {
                val comboTilt = if (isNextClosed) 0f else if (personality == MascotPersonality.COACH) {
                    if (mascotComboCount % 2 == 0) 3.4f else -3.4f
                } else {
                    if (mascotComboCount % 2 == 0) 6.5f else -6.5f
                }
                triggerMascotReactionPulse(
                    kind = MascotReaction.COMBO_EXCITED,
                    durationMs = 1100L,
                    combo = maxOf(burstCount, mascotComboCount),
                    tiltDeg = comboTilt
                )
            }
            else -> {
                val tiltStep = if (isNextClosed) 0f else if (personality == MascotPersonality.COACH) {
                    listOf(-2.8f, 2.8f).random()
                } else {
                    listOf(-5.2f, 5.2f).random()
                }
                triggerMascotReactionPulse(
                    kind = MascotReaction.TAP_BOUNCE,
                    durationMs = 740L,
                    combo = burstCount,
                    tiltDeg = tiltStep
                )
            }
        }

        val sulkQuiet = expr == MascotExpression.SULKING && wasSulking
        applyPulseMindDecision(
            decision = decision,
            playChirp = !sulkQuiet || burstCount % 2 == 1,
            speakTts = !sulkQuiet,
            lockDialogue = true,
            chirpVolumeScale = if (expr == MascotExpression.SULKING) 0.58f else 1f
        )
    }

    fun petMascot(active: Boolean) {
        if (!active) {
            if (_mascotEyeState.value.isPetting) {
                _mascotEyeState.value = _mascotEyeState.value.copy(
                    isPetting = false,
                    reactionKind = MascotReaction.NONE,
                    headTiltDeg = 0f
                )
            }
            return
        }
        val now = System.currentTimeMillis()
        if (now < speechCooldownUntilMs) {
            return
        }
        haptics.buttonTap()
        mascotReactionClearJob?.cancel()
        mascotQuoteRoll = (mascotQuoteRoll + 1) % 97
        val decision = PulseMindEngine.evaluateInteraction(
            prevBio = _pulseBioState.value,
            situation = buildPulseSituation(
                isPetting = true,
                tapBurstCount = 0,
                nowMs = now
            ),
            roll = mascotQuoteRoll
        )
        val expr = decision.line.expression
        val cozyPetAllowed = expr != MascotExpression.GUARDED && expr != MascotExpression.SULKING
        val nextTick = _mascotEyeState.value.reactionTick + 1
        _mascotEyeState.value = _mascotEyeState.value.copy(
            isPetting = cozyPetAllowed,
            reactionKind = if (cozyPetAllowed) MascotReaction.PET_COZY else MascotReaction.TAP_BOUNCE,
            reactionTick = nextTick,
            headTiltDeg = if (cozyPetAllowed) 0f else 3.2f,
            glanceX = 0f,
            glanceY = 0f
        )
        applyPulseMindDecision(
            decision = decision,
            playChirp = true,
            speakTts = true,
            lockDialogue = true,
            chirpVolumeScale = 0.65f
        )
        mascotReactionClearJob = viewModelScope.launch {
            delay(2200L)
            if (_mascotEyeState.value.isPetting || _mascotEyeState.value.reactionKind != MascotReaction.NONE) {
                _mascotEyeState.value = _mascotEyeState.value.copy(
                    isPetting = false,
                    reactionKind = MascotReaction.NONE,
                    headTiltDeg = 0f
                )
            }
        }
    }

    fun onMascotSpeechRevealFinished(eventId: Int) {
        val cur = _mascotState.value
        if (eventId != cur.speechEventId || eventId != pendingSpeakEventId || lastSpokenEventId == eventId) {
            return
        }
        pendingSpeakEventId = -1
        lastSpokenEventId = eventId
        _mascotState.value = cur.copy(shouldSpeakAfterReveal = false)
        val prefs = prefsStore.state.value
        if (prefs.mascotVoiceEnabled) {
            val text = "${cur.activeLine.headline}. ${cur.activeLine.subline}"
            ttsSpeaker.speak(text, prefs.lang, enabled = true, personality = prefs.mascotPersonality)
        }
    }

    fun replayMascotVoice() {
        val now = System.currentTimeMillis()
        if (now < speechCooldownUntilMs) {
            return
        }
        haptics.buttonTap()
        val prefs = prefsStore.state.value
        val cur = _mascotState.value
        pendingSpeakEventId = -1
        lastSpokenEventId = cur.speechEventId
        val cooldownUntil = now + MASCOT_SPEECH_COOLDOWN_MS
        speechCooldownUntilMs = cooldownUntil
        _mascotState.value = cur.copy(
            shouldSpeakAfterReveal = false,
            speechCooldownUntilMs = cooldownUntil
        )
        ttsSpeaker.stop()
        val line = cur.activeLine
        val text = "${line.headline}. ${line.subline}"
        ttsSpeaker.speak(text, prefs.lang, enabled = true, personality = prefs.mascotPersonality)
    }

    private fun rotateTimePoseOnly() {
        val phase = GymModelHelpers.resolveDayTimePhase(prefsStore.state.value.todayThemeMode)
        val pool = posesForPhase(phase)
        mascotPhasePoseIdx = pickFreshPoseIndex(pool.size, mascotPhasePoseIdx)
        pushRecentPose(mascotPhasePoseIdx)
        val activePose = pool[mascotPhasePoseIdx % pool.size]
        _mascotState.value = _mascotState.value.copy(activeTimePose = activePose)
        if (_mascotState.value.urgentMood == null && activePose in CLOSED_EYE_POSES) {
            val eye = _mascotEyeState.value
            if (eye.glanceX != 0f || eye.glanceY != 0f || eye.headTiltDeg != 0f) {
                _mascotEyeState.value = eye.copy(glanceX = 0f, glanceY = 0f, headTiltDeg = 0f)
            }
        }
    }

    private fun refreshMascotDialogueOnly() {
        val prefs = prefsStore.state.value
        val cal = Calendar.getInstance()
        val phase = GymModelHelpers.resolveDayTimePhase(prefs.todayThemeMode, cal)
        val pool = posesForPhase(phase)
        val activePose = pool[mascotPhasePoseIdx % pool.size]
        val contextInfo = buildMascotContext(phase, activePose, forceMood = null)
        val lines = MascotDialogues.buildMascotSpeechPool(contextInfo)
        val chosen = lines.firstOrNull { it.id == _mascotState.value.activeLine.id }
            ?: pickLineFromPool(lines, mascotQuoteRoll)
        val colorHex = resolveMascotColorHex(contextInfo.mood, phase, prefs)
        _mascotState.value = _mascotState.value.copy(
            mood = contextInfo.mood,
            timePhase = phase,
            activeTimePose = activePose,
            personality = prefs.mascotPersonality,
            phaseColorHex = colorHex,
            activeLine = chosen
        )
    }

    private fun updateMascotSpeech(
        forceMood: MascotMood? = null,
        activeTimerExerciseName: String? = null,
        dayJustChanged: Boolean = false,
        playChirp: Boolean = true,
        speakTts: Boolean = false,
        bypassLock: Boolean = false,
        lockDialogue: Boolean = true
    ) {
        val now = System.currentTimeMillis()
        if (!bypassLock && now < dialogueLockedUntilMs && forceMood == null) {
            return
        }
        val prefs = prefsStore.state.value
        val cal = Calendar.getInstance()
        val phase = GymModelHelpers.resolveDayTimePhase(prefs.todayThemeMode, cal)
        val pool = posesForPhase(phase)
        val activePose = pool[mascotPhasePoseIdx % pool.size]
        val ctx = buildMascotContext(
            phase = phase,
            activePose = activePose,
            forceMood = forceMood,
            activeTimerExerciseName = activeTimerExerciseName,
            dayJustChanged = dayJustChanged
        )
        val lines = MascotDialogues.buildMascotSpeechPool(ctx)
        mascotQuoteRoll = (mascotQuoteRoll + 1 + (0..7).random()) % 97
        val picked = pickLineFromPool(lines, mascotQuoteRoll)

        if (recentLineIds.lastOrNull() != picked.id) {
            recentLineIds.remove(picked.id)
            recentLineIds.addLast(picked.id)
            while (recentLineIds.size > 18) recentLineIds.removeFirst()
        }

        val urgent = if (ctx.mood in URGENT_MOODS) ctx.mood else null
        val colorHex = resolveMascotColorHex(ctx.mood, phase, prefs)

        dialogueLockedUntilMs = if (lockDialogue) now + 14_000L else 0L
        lastAutoChatAtMs = now
        val cooldownUntil = if (playChirp || speakTts || bypassLock) now + MASCOT_SPEECH_COOLDOWN_MS else speechCooldownUntilMs
        speechCooldownUntilMs = cooldownUntil

        ttsSpeaker.stop()
        val nextEventId = _mascotState.value.speechEventId + 1
        val willSpeak = speakTts && prefs.mascotVoiceEnabled
        pendingSpeakEventId = if (willSpeak) nextEventId else -1

        val nextState = _mascotState.value.copy(
            mood = ctx.mood,
            timePhase = phase,
            urgentMood = urgent,
            activeTimePose = activePose,
            personality = prefs.mascotPersonality,
            phaseColorHex = colorHex,
            activeLine = picked,
            speechEventId = nextEventId,
            isDialogueLocked = lockDialogue,
            shouldSpeakAfterReveal = willSpeak,
            speechCooldownUntilMs = cooldownUntil
        )
        _mascotState.value = nextState

        if (isMascotClosedEyeState(nextState, _mascotEyeState.value)) {
            val eye = _mascotEyeState.value
            if (eye.glanceX != 0f || eye.glanceY != 0f || eye.headTiltDeg != 0f) {
                _mascotEyeState.value = eye.copy(glanceX = 0f, glanceY = 0f, headTiltDeg = 0f)
            }
        }

        if (playChirp) {
            val baseVol = (_profile.value?.volume ?: 0.85).toFloat()
            val vol = if (phase == DayTimePhase.NIGHT && urgent == null) {
                (baseVol * 0.45f).coerceIn(0.15f, 0.5f)
            } else {
                baseVol
            }
            val variant = if (phase == DayTimePhase.NIGHT && urgent == null) "night" else ctx.mood.wireValue
            audioEngine.playMascotChirp(variant, vol, prefs.mascotPersonality)
        }
    }

    private fun buildMascotContext(
        phase: DayTimePhase,
        activePose: TimePhasePose,
        forceMood: MascotMood?,
        activeTimerExerciseName: String? = null,
        dayJustChanged: Boolean = false
    ): MascotDialogueContext {
        val prefs = prefsStore.state.value
        val today = _todayDayKey.value
        val sched = _schedules.value[today]
        val entries = currentTodayEntriesSnapshot()
        val totalSets = entries.sumOf { it.sets.size }
        val completedSets = entries.sumOf { e -> e.sets.count { it.completed } }
        val pct = if (totalSets > 0) (completedSets * 100) / totalSets else 0
        val allDone = totalSets > 0 && completedSets == totalSets

        val rest = RestTimerService.state.value
        val runningExTimer = _exerciseTimers.value.entries.firstOrNull { it.value.running }
        val runningExName = activeTimerExerciseName
            ?: runningExTimer?.key?.let { id -> entries.firstOrNull { it.exerciseId == id }?.name }

        val derivedMood = forceMood ?: when {
            allDone -> MascotMood.CELEBRATE
            runningExTimer != null -> MascotMood.TIMER_ACTIVE
            rest.isActive -> MascotMood.REST
            sched != null && !sched.isGymDay -> MascotMood.RESTDAY
            else -> MascotMood.READY
        }

        val cleanName = (_profile.value?.displayName ?: "").trim()
        val n = if (cleanName.isNotEmpty()) ", $cleanName" else ""

        return MascotDialogueContext(
            lang = prefs.lang,
            mood = derivedMood,
            timePhase = phase,
            activeTimePose = activePose,
            n = n,
            completedSets = completedSets,
            totalSets = totalSets,
            progressPct = pct,
            dayLabel = today.label(prefs.lang),
            personality = prefs.mascotPersonality,
            activeTimerExerciseName = runningExName,
            restRemainingFormatted = if (rest.isActive) GymModelHelpers.formatRestDuration(rest.remainingSeconds) else null,
            allCompleted = allDone,
            dayJustChanged = dayJustChanged
        )
    }

    private fun resolveMascotColorHex(mood: MascotMood, phase: DayTimePhase, prefs: AppPreferences): String {
        return when (mood) {
            MascotMood.CELEBRATE, MascotMood.CLAP, MascotMood.MILESTONE -> prefs.accentColorHex
            MascotMood.TIMER_ACTIVE, MascotMood.REST -> "#38BDF8"
            else -> resolvePhaseThemeTokens(phase).accentBrightHex
        }
    }

    private fun pushRecentPose(idx: Int) {
        recentPoseIndices.remove(idx)
        recentPoseIndices.addLast(idx)
        while (recentPoseIndices.size > 5) recentPoseIndices.removeFirst()
    }

    private fun pickFreshPoseIndex(poolSize: Int, prevIdx: Int): Int {
        if (poolSize <= 1) return 0
        val fresh = (0 until poolSize).filter { it != prevIdx && it !in recentPoseIndices }
        if (fresh.isNotEmpty()) return fresh.random()
        val alt = (0 until poolSize).filter { it != prevIdx }
        return alt.ifEmpty { listOf(0) }.random()
    }

    private fun pickLineFromPool(pool: List<MascotSpeechLine>, roll: Int): MascotSpeechLine {
        if (pool.isEmpty()) return MascotSpeechLine("fallback", "Velolift", "")
        val unseen = pool.filter { it.id !in recentLineIds }
        val candidates = unseen.ifEmpty { pool }
        return candidates[abs(roll) % candidates.size]
    }

    private fun initialPhasePoseIndex(phase: DayTimePhase, hour: Int): Int = when (phase) {
        DayTimePhase.MORNING -> when {
            hour < 6 -> 5 // SUNRISE
            hour < 7 -> 0 // TEA
            hour < 9 -> 1 // COFFEE
            hour < 10 -> 6 // PROTEIN
            else -> 2 // STRETCH
        }
        DayTimePhase.AFTERNOON -> when {
            hour < 13 -> 0 // HYDRATE
            hour < 15 -> 1 // SHADES
            hour < 17 -> 2 // FLEX
            else -> 3 // MUSIC
        }
        DayTimePhase.NIGHT -> 0 // SLEEP — always starts tucked asleep at night
    }

    private fun posesForPhase(phase: DayTimePhase): List<TimePhasePose> = when (phase) {
        DayTimePhase.MORNING -> MORNING_POSES
        DayTimePhase.AFTERNOON -> AFTERNOON_POSES
        DayTimePhase.NIGHT -> NIGHT_POSES
    }

    override fun onCleared() {
        updateCheckJob?.cancel()
        updateDownloadJob?.cancel()
        audioEngine.stop()
        ttsSpeaker.shutdown()
        super.onCleared()
    }

    companion object {
        const val AUTO_UPDATE_CHECK_COOLDOWN_MS = 2L * 60L * 1000L
        const val MASCOT_SPEECH_COOLDOWN_MS = 2000L
        private val MORNING_POSES = listOf(
            TimePhasePose.TEA,
            TimePhasePose.COFFEE,
            TimePhasePose.STRETCH,
            TimePhasePose.PERK,
            TimePhasePose.WINK,
            TimePhasePose.SUNRISE,
            TimePhasePose.PROTEIN,
            TimePhasePose.SALUTE,
            TimePhasePose.SPARKLE
        )
        private val AFTERNOON_POSES = listOf(
            TimePhasePose.HYDRATE,
            TimePhasePose.SHADES,
            TimePhasePose.FLEX,
            TimePhasePose.MUSIC,
            TimePhasePose.CURIOUS,
            TimePhasePose.BEAST,
            TimePhasePose.SWEAT,
            TimePhasePose.SMIRK,
            TimePhasePose.WHISTLE
        )
        private val NIGHT_POSES = listOf(
            TimePhasePose.SLEEP,
            TimePhasePose.YAWN,
            TimePhasePose.NIGHT_CHILL,
            TimePhasePose.STARGAZE,
            TimePhasePose.ZEN,
            TimePhasePose.COZY,
            TimePhasePose.DREAM,
            TimePhasePose.MOONLIT,
            TimePhasePose.RECHARGE
        )
        private val NIGHT_AUTONOMOUS_CHECKIN_POSES = listOf(
            TimePhasePose.YAWN,
            TimePhasePose.MOONLIT,
            TimePhasePose.STARGAZE
        )
        private val NIGHT_TAP_WAKE_POSES = listOf(
            TimePhasePose.YAWN,
            TimePhasePose.COZY,
            TimePhasePose.MOONLIT,
            TimePhasePose.DREAM,
            TimePhasePose.NIGHT_CHILL
        )
        internal val CLOSED_EYE_POSES = setOf(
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
        internal val CLOSED_EYE_MOODS = setOf(
            MascotMood.REST,
            MascotMood.CLAP,
            MascotMood.CELEBRATE,
            MascotMood.MILESTONE
        )
        private val URGENT_MOODS = setOf(
            MascotMood.CLAP,
            MascotMood.MILESTONE,
            MascotMood.CELEBRATE,
            MascotMood.TIMER_ACTIVE,
            MascotMood.REST
        )
        private val GLANCE_TARGETS = listOf(
            0f to 0f,
            -2.4f to -0.5f,
            2.4f to -0.5f,
            1.6f to 1.1f,
            -1.6f to 0.9f,
            0f to -1.3f,
            2.0f to -1.0f,
            -2.0f to -1.0f
        )
        private val GLANCE_TARGETS_COACH = listOf(
            0f to 0f,
            -1.5f to -0.2f,
            1.5f to -0.2f,
            1.1f to 0.45f,
            -1.1f to 0.45f,
            0f to -0.45f
        )

        internal fun isMascotClosedEyeState(mascot: MascotUiState, eye: MascotEyeState): Boolean {
            if (eye.isPetting) return true
            if (mascot.activeLine.expression == MascotExpression.SULKING) return true
            val urgent = mascot.urgentMood
            if (urgent != null) return urgent in CLOSED_EYE_MOODS
            return mascot.activeTimePose in CLOSED_EYE_POSES
        }

        internal fun shouldTriggerAutoDaytimeTip(phase: DayTimePhase, urgentMood: MascotMood?): Boolean {
            return urgentMood == null && (phase == DayTimePhase.MORNING || phase == DayTimePhase.AFTERNOON)
        }

        internal fun mascotAutoChatIntervalMs(phase: DayTimePhase): Long {
            return if (phase == DayTimePhase.NIGHT) 300_000L else 64_000L
        }
    }
}
