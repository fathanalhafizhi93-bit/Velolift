package com.fathan.ironpulse.data

import android.content.Context
import android.util.Log
import com.fathan.ironpulse.R
import com.fathan.ironpulse.model.BodyMetricEntry
import com.fathan.ironpulse.model.BodyMetricsEvaluator
import com.fathan.ironpulse.model.CustomRingtone
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.DaySchedule
import com.fathan.ironpulse.model.ExerciseItem
import com.fathan.ironpulse.model.ExerciseTrackingMode
import com.fathan.ironpulse.model.GymModelHelpers
import com.fathan.ironpulse.model.MuscleGroup
import com.fathan.ironpulse.model.RingtoneStorageMode
import com.fathan.ironpulse.model.TimerDirection
import com.fathan.ironpulse.model.UserProfile
import com.fathan.ironpulse.model.WorkoutLog
import com.fathan.ironpulse.model.WorkoutLogEntry
import com.fathan.ironpulse.model.WorkoutSetLog
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.MemoryCacheSettings
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.memoryCacheSettings
import com.google.firebase.firestore.memoryEagerGcSettings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.atomic.AtomicLong

class FirestoreGymRepository(
    val db: FirebaseFirestore,
    val auth: FirebaseAuth = Firebase.auth
) {

    private val userProfileSyncMutex = Mutex()

    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        auth = Firebase.auth
    )

    init {
        runCatching {
            db.firestoreSettings = buildMemoryOnlySettings()
        }
    }

    val isMemoryOnlyCache: Boolean
        get() = db.firestoreSettings.cacheSettings is MemoryCacheSettings

    fun observeAuthUser(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        trySend(auth.currentUser)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun signInWithGoogleIdToken(idToken: String): FirebaseUser {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val result = auth.signInWithCredential(credential).await()
        return result.user
            ?: auth.currentUser
            ?: throw IllegalStateException("Autentikasi Google berhasil tetapi user tidak tersedia.")
    }

    fun signOut() {
        auth.signOut()
    }

    suspend fun ensureUserInitialized(user: FirebaseUser) = userProfileSyncMutex.withLock {
        val uid = user.uid
        val userRef = db.collection("users").document(uid)
        val schedulesCol = userRef.collection("schedules")

        val userSnap = try {
            userRef.get().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OP_GET, "users/$uid")
            throw e
        }

        val schedSnap = try {
            schedulesCol.whereEqualTo("userId", uid).get().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OP_LIST, "users/$uid/schedules")
            throw e
        }

        val batch = db.batch()
        var hasWrites = false

        if (!userSnap.exists()) {
            val displayName = (user.displayName?.trim()?.takeIf { it.isNotEmpty() } ?: "Atlet Velolift").take(100)
            val email = (user.email ?: "").take(200)
            val initialProfile = mapOf(
                "userId" to uid,
                "displayName" to displayName,
                "email" to email,
                "defaultRingtoneId" to "builtin_athletic_bell",
                "restRingtoneId" to "builtin_kettlebell_chime",
                "volume" to 0.85,
                "notificationsEnabled" to false,
                "snoozeMinutes" to 5,
                "autoStartRestTimer" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            batch.set(userRef, initialProfile)
            hasWrites = true
        }

        val existingIds = schedSnap.documents.map { it.id }.toSet()
        val defaults = GymPresets.createDefaultSchedules(uid)
        val missingDays = DayKey.entries.filter { it.key !in existingIds }

        if (missingDays.isNotEmpty()) {
            for (day in missingDays) {
                val sched = defaults[day] ?: continue
                val docRef = schedulesCol.document(day.key)
                batch.set(docRef, buildScheduleDocumentMap(uid, day, sched))
            }
            hasWrites = true
        }

        if (hasWrites) {
            try {
                batch.commit().await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OP_CREATE, "users/$uid (init batch)")
                throw e
            }
        }
    }

    fun observeProfile(
        uid: String,
        onError: (Exception) -> Unit = {}
    ): Flow<UserProfile?> = callbackFlow {
        val path = "users/$uid"
        val reg: ListenerRegistration = db.collection("users").document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OP_GET, path)
                    onError(error)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    trySend(parseUserProfile(snapshot, uid))
                }
            }
        awaitClose { reg.remove() }
    }

    fun observeSchedules(
        uid: String,
        onError: (Exception) -> Unit = {}
    ): Flow<Map<DayKey, DaySchedule>> = callbackFlow {
        val path = "users/$uid/schedules"
        val parseSeq = AtomicLong(0L)
        var parseJob: Job? = null
        val reg: ListenerRegistration = db.collection("users").document(uid)
            .collection("schedules")
            .whereEqualTo("userId", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OP_LIST, path)
                    onError(error)
                    return@addSnapshotListener
                }
                val docs = snapshot?.documents
                if (docs.isNullOrEmpty()) {
                    return@addSnapshotListener
                }
                val ticket = parseSeq.incrementAndGet()
                parseJob?.cancel()
                parseJob = launch(Dispatchers.Default) {
                    val defaults = GymPresets.createDefaultSchedules(uid).toMutableMap()
                    docs.forEach { doc ->
                        val parsed = parseDaySchedule(doc, uid)
                        if (parsed != null) {
                            defaults[parsed.dayKey] = parsed
                        }
                    }
                    if (parseSeq.get() == ticket) {
                        trySend(defaults.toMap())
                    }
                }
            }
        awaitClose {
            parseJob?.cancel()
            reg.remove()
        }
    }

    fun observeRingtones(
        uid: String,
        onError: (Exception) -> Unit = {}
    ): Flow<List<CustomRingtone>> = callbackFlow {
        val path = "users/$uid/ringtones"
        val parseSeq = AtomicLong(0L)
        var parseJob: Job? = null
        val reg: ListenerRegistration = db.collection("users").document(uid)
            .collection("ringtones")
            .whereEqualTo("userId", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OP_LIST, path)
                    onError(error)
                    return@addSnapshotListener
                }
                val docs = snapshot?.documents
                val ticket = parseSeq.incrementAndGet()
                parseJob?.cancel()
                parseJob = launch(Dispatchers.Default) {
                    val list = docs
                        ?.mapNotNull { parseCustomRingtone(it, uid) }
                        ?.sortedBy { it.name.lowercase() }
                        ?: emptyList()
                    if (parseSeq.get() == ticket) {
                        trySend(list)
                    }
                }
            }
        awaitClose {
            parseJob?.cancel()
            reg.remove()
        }
    }

    suspend fun addCustomRingtone(uid: String, ringtone: CustomRingtone) {
        val safeId = ringtone.id.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(128)
        val path = "users/$uid/ringtones/$safeId"
        try {
            db.collection("users").document(uid)
                .collection("ringtones").document(safeId)
                .set(
                    mapOf(
                        "userId" to uid,
                        "name" to ringtone.name.trim().take(80).ifEmpty { "Ringtone Kustom" },
                        "mimeType" to ringtone.mimeType.trim().take(60).ifEmpty { "audio/mpeg" },
                        "sizeBytes" to ringtone.sizeBytes.coerceIn(0L, 20_000_000L),
                        "durationSeconds" to ringtone.durationSeconds.coerceIn(0, 3600),
                        "storageMode" to ringtone.storageMode.wireValue,
                        "audioDataUrl" to ringtone.audioDataUrl.take(650_000),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OP_CREATE, path)
            throw e
        }
    }

    suspend fun deleteCustomRingtone(uid: String, ringtoneId: String) {
        val path = "users/$uid/ringtones/$ringtoneId"
        try {
            db.collection("users").document(uid)
                .collection("ringtones").document(ringtoneId)
                .delete()
                .await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OP_DELETE, path)
            throw e
        }
    }

    fun observeTodayLog(uid: String, dateKey: String): Flow<WorkoutLog?> = callbackFlow {
        val path = "users/$uid/workoutLogs/$dateKey"
        val parseSeq = AtomicLong(0L)
        var parseJob: Job? = null
        val reg: ListenerRegistration = db.collection("users").document(uid)
            .collection("workoutLogs")
            .document(dateKey)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OP_GET, path)
                    return@addSnapshotListener
                }
                val ticket = parseSeq.incrementAndGet()
                parseJob?.cancel()
                parseJob = launch(Dispatchers.Default) {
                    val parsed = if (snapshot != null && snapshot.exists()) {
                        parseWorkoutLog(snapshot, uid)
                    } else {
                        null
                    }
                    if (parseSeq.get() == ticket) {
                        trySend(parsed)
                    }
                }
            }
        awaitClose {
            parseJob?.cancel()
            reg.remove()
        }
    }

    fun observeWorkoutHistory(
        uid: String,
        onError: (Exception) -> Unit = {}
    ): Flow<List<WorkoutLog>> = callbackFlow {
        val path = "users/$uid/workoutLogs"
        val parseSeq = AtomicLong(0L)
        var parseJob: Job? = null
        val reg: ListenerRegistration = db.collection("users").document(uid)
            .collection("workoutLogs")
            .whereEqualTo("userId", uid)
            .limit(400)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OP_LIST, path)
                    onError(error)
                    return@addSnapshotListener
                }
                val docs = snapshot?.documents
                val ticket = parseSeq.incrementAndGet()
                parseJob?.cancel()
                parseJob = launch(Dispatchers.Default) {
                    val logs = docs
                        ?.mapNotNull { parseWorkoutLog(it, uid) }
                        ?.sortedByDescending { it.dateKey }
                        ?: emptyList()
                    if (parseSeq.get() == ticket) {
                        trySend(logs)
                    }
                }
            }
        awaitClose {
            parseJob?.cancel()
            reg.remove()
        }
    }

    suspend fun updateProfile(
        uid: String,
        displayName: String? = null,
        defaultRingtoneId: String? = null,
        restRingtoneId: String? = null,
        volume: Double? = null,
        notificationsEnabled: Boolean? = null,
        snoozeMinutes: Int? = null,
        autoStartRestTimer: Boolean? = null
    ) {
        val updates = mutableMapOf<String, Any>(
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (displayName != null) {
            val cleaned = displayName.trim().take(100)
            if (cleaned.isNotEmpty()) updates["displayName"] = cleaned
        }
        if (!defaultRingtoneId.isNullOrBlank()) {
            updates["defaultRingtoneId"] = defaultRingtoneId.trim().take(128)
        }
        if (!restRingtoneId.isNullOrBlank()) {
            updates["restRingtoneId"] = restRingtoneId.trim().take(128)
        }
        if (volume != null) {
            updates["volume"] = volume.coerceIn(0.0, 1.0)
        }
        if (notificationsEnabled != null) {
            updates["notificationsEnabled"] = notificationsEnabled
        }
        if (snoozeMinutes != null) {
            updates["snoozeMinutes"] = snoozeMinutes.coerceIn(1, 60)
        }
        if (autoStartRestTimer != null) {
            updates["autoStartRestTimer"] = autoStartRestTimer
        }
        val path = "users/$uid"
        userProfileSyncMutex.withLock {
            try {
                db.collection("users").document(uid).update(updates).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: FirebaseFirestoreException) {
                if (e.code == FirebaseFirestoreException.Code.NOT_FOUND) {
                    val currentUser = auth.currentUser?.takeIf { it.uid == uid }
                    val safeDisplayName = displayName?.trim()?.take(100)?.takeIf { it.isNotEmpty() }
                        ?: currentUser?.displayName?.trim()?.take(100)?.takeIf { it.isNotEmpty() }
                        ?: "Atlet Velolift"
                    val safeEmail = (currentUser?.email ?: "").take(200)
                    val createDoc = mapOf(
                        "userId" to uid,
                        "displayName" to safeDisplayName,
                        "email" to safeEmail,
                        "defaultRingtoneId" to (defaultRingtoneId?.trim()?.take(128)?.takeIf { it.isNotEmpty() } ?: "builtin_athletic_bell"),
                        "restRingtoneId" to (restRingtoneId?.trim()?.take(128)?.takeIf { it.isNotEmpty() } ?: "builtin_kettlebell_chime"),
                        "volume" to (volume?.coerceIn(0.0, 1.0) ?: 0.85),
                        "notificationsEnabled" to (notificationsEnabled ?: false),
                        "snoozeMinutes" to (snoozeMinutes?.coerceIn(1, 60) ?: 5),
                        "autoStartRestTimer" to (autoStartRestTimer ?: true),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    try {
                        db.collection("users").document(uid).set(createDoc).await()
                        return@withLock
                    } catch (ce: CancellationException) {
                        throw ce
                    } catch (setErr: Exception) {
                        handleFirestoreError(setErr, OP_CREATE, path)
                        throw setErr
                    }
                }
                handleFirestoreError(e, OP_UPDATE, path)
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OP_UPDATE, path)
                throw e
            }
        }
    }

    suspend fun updateSchedule(
        uid: String,
        dayKey: DayKey,
        isGymDay: Boolean? = null,
        alarmEnabled: Boolean? = null,
        alarmTime: String? = null,
        focusTitle: String? = null,
        ringtoneId: String? = null,
        exercises: List<ExerciseItem>? = null,
        fallbackSchedule: DaySchedule? = null
    ) {
        val updates = mutableMapOf<String, Any>(
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isGymDay != null) updates["isGymDay"] = isGymDay
        if (alarmEnabled != null) updates["alarmEnabled"] = alarmEnabled
        if (alarmTime != null && Regex("^([01]\\d|2[0-3]):([0-5]\\d)$").matches(alarmTime)) {
            updates["alarmTime"] = alarmTime
        }
        if (focusTitle != null) {
            updates["focusTitle"] = focusTitle.trim().take(80).ifEmpty { "Sesi Latihan" }
        }
        if (ringtoneId != null) {
            updates["ringtoneId"] = ringtoneId.trim().take(128).ifEmpty { "default" }
        }
        if (exercises != null) {
            updates["exercises"] = exercises.take(30).map {
                exerciseToMap(GymModelHelpers.sanitizeExerciseItem(it))
            }
        }
        val docRef = db.collection("users").document(uid)
            .collection("schedules").document(dayKey.key)
        val path = "users/$uid/schedules/${dayKey.key}"
        try {
            docRef.update(updates).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            if (e.code == FirebaseFirestoreException.Code.NOT_FOUND && fallbackSchedule != null) {
                try {
                    docRef.set(buildScheduleDocumentMap(uid, dayKey, fallbackSchedule)).await()
                    return
                } catch (ce: CancellationException) {
                    throw ce
                } catch (setErr: Exception) {
                    handleFirestoreError(setErr, OP_CREATE, path)
                    throw setErr
                }
            }
            handleFirestoreError(e, OP_UPDATE, path)
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OP_UPDATE, path)
            throw e
        }
    }

    private fun buildScheduleDocumentMap(
        uid: String,
        dayKey: DayKey,
        sched: DaySchedule
    ): Map<String, Any> {
        val timeRegex = Regex("^([01]\\d|2[0-3]):([0-5]\\d)$")
        val safeTime = if (timeRegex.matches(sched.alarmTime)) sched.alarmTime else "06:30"
        val safeFocus = sched.focusTitle.trim().take(80).ifEmpty {
            if (sched.isGymDay) "Sesi Latihan" else "Rest Day"
        }
        val safeRingtone = sched.ringtoneId.trim().take(128).ifEmpty { "default" }
        val safeExercises = sched.exercises.take(30).map {
            exerciseToMap(GymModelHelpers.sanitizeExerciseItem(it))
        }
        return mapOf(
            "userId" to uid,
            "dayKey" to dayKey.key,
            "isGymDay" to sched.isGymDay,
            "alarmEnabled" to (sched.isGymDay && sched.alarmEnabled),
            "alarmTime" to safeTime,
            "focusTitle" to safeFocus,
            "ringtoneId" to safeRingtone,
            "exercises" to safeExercises,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    suspend fun replaceAllSchedules(
        uid: String,
        schedules: Map<DayKey, DaySchedule>
    ) {
        val schedulesCol = db.collection("users").document(uid).collection("schedules")
        val path = "users/$uid/schedules (batch)"
        val timeRegex = Regex("^([01]\\d|2[0-3]):([0-5]\\d)$")
        try {
            val existingIds = schedulesCol
                .whereEqualTo("userId", uid)
                .get()
                .await()
                .documents
                .map { it.id }
                .toSet()

            val batch = db.batch()
            DayKey.entries.forEach { day ->
                val sched = schedules[day] ?: return@forEach
                val docRef = schedulesCol.document(day.key)
                if (day.key in existingIds) {
                    val safeTime = if (timeRegex.matches(sched.alarmTime)) sched.alarmTime else "06:30"
                    val safeFocus = sched.focusTitle.trim().take(80).ifEmpty {
                        if (sched.isGymDay) "Sesi Latihan" else "Rest Day"
                    }
                    val safeRingtone = sched.ringtoneId.trim().take(128).ifEmpty { "default" }
                    val safeExercises = sched.exercises.take(30).map {
                        exerciseToMap(GymModelHelpers.sanitizeExerciseItem(it))
                    }
                    batch.update(
                        docRef,
                        mapOf(
                            "isGymDay" to sched.isGymDay,
                            "alarmEnabled" to (sched.isGymDay && sched.alarmEnabled),
                            "alarmTime" to safeTime,
                            "focusTitle" to safeFocus,
                            "ringtoneId" to safeRingtone,
                            "exercises" to safeExercises,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    batch.set(docRef, buildScheduleDocumentMap(uid, day, sched))
                }
            }
            batch.commit().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OP_UPDATE, path)
            throw e
        }
    }

    suspend fun saveWorkoutLog(
        uid: String,
        log: WorkoutLog,
        @Suppress("UNUSED_PARAMETER") existedBefore: Boolean = true
    ) {
        val docRef = db.collection("users").document(uid)
            .collection("workoutLogs").document(log.dateKey)
        val path = "users/$uid/workoutLogs/${log.dateKey}"
        val safeFocus = log.focusTitle.trim().take(80).ifEmpty { "Latihan Hari Ini" }
        val entriesPayload = log.entries.take(30).mapIndexed { idx, entry ->
            entryToMap(
                entry = entry,
                sessionDurationSec = if (idx == 0) log.activeDurationSeconds else null
            )
        }

        try {
            docRef.update(
                mapOf(
                    "focusTitle" to safeFocus,
                    "entries" to entriesPayload,
                    "completed" to log.completed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            if (e.code == FirebaseFirestoreException.Code.NOT_FOUND) {
                try {
                    docRef.set(
                        mapOf(
                            "userId" to uid,
                            "dateKey" to log.dateKey,
                            "dayKey" to log.dayKey.key,
                            "focusTitle" to safeFocus,
                            "entries" to entriesPayload,
                            "completed" to log.completed,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    return
                } catch (ce: CancellationException) {
                    throw ce
                } catch (setErr: Exception) {
                    handleFirestoreError(setErr, OP_CREATE, path)
                    throw setErr
                }
            }
            handleFirestoreError(e, OP_UPDATE, path)
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OP_UPDATE, path)
            throw e
        }
    }

    /**
     * Rule-compliant migration of local offline data into an authenticated user's Firestore collections.
     * Respects immutable `createdAt`, `userId`, `email` rules and update key whitelists.
     */
    suspend fun migrateLocalDataToCloud(
        uid: String,
        profile: UserProfile?,
        schedules: Map<DayKey, DaySchedule>,
        logs: List<WorkoutLog>,
        customRingtones: List<CustomRingtone>,
        bodyMetrics: List<BodyMetricEntry> = emptyList()
    ) {
        if (profile != null) {
            updateProfile(
                uid = uid,
                displayName = profile.displayName.takeIf { it.isNotBlank() && it != "Atlet Velolift" },
                defaultRingtoneId = profile.defaultRingtoneId.takeIf { it.isNotBlank() },
                restRingtoneId = profile.restRingtoneId.takeIf { it.isNotBlank() },
                volume = profile.volume,
                notificationsEnabled = profile.notificationsEnabled,
                snoozeMinutes = profile.snoozeMinutes,
                autoStartRestTimer = profile.autoStartRestTimer
            )
        }
        if (schedules.isNotEmpty()) {
            replaceAllSchedules(uid, schedules)
        }
        if (customRingtones.isNotEmpty()) {
            val ringtonesCol = db.collection("users").document(uid).collection("ringtones")
            val existingToneIds = runCatching {
                ringtonesCol.whereEqualTo("userId", uid).get().await().documents.map { it.id }.toSet()
            }.getOrDefault(emptySet())
            customRingtones.forEach { tone ->
                val safeId = tone.id.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(128)
                if (safeId.isNotEmpty() && safeId !in existingToneIds) {
                    runCatching { addCustomRingtone(uid, tone.copy(id = safeId, userId = uid)) }
                }
            }
        }
        logs.forEach { log ->
            val hasWork = log.completed || log.entries.any { e -> e.sets.any { it.completed } }
            if (hasWork) {
                saveWorkoutLog(uid, log.copy(userId = uid), existedBefore = true)
            }
        }
        bodyMetrics.forEach { entry ->
            if (BodyMetricsEvaluator.isValidDateKey(entry.dateKey)) {
                saveBodyMetric(uid, entry.copy(userId = uid))
            }
        }
    }

    fun observeBodyMetrics(
        uid: String,
        onError: (Exception) -> Unit = {}
    ): Flow<List<BodyMetricEntry>> = callbackFlow {
        val path = "users/$uid/bodyMetrics"
        val parseSeq = AtomicLong(0L)
        var parseJob: Job? = null
        val reg: ListenerRegistration = db.collection("users").document(uid)
            .collection("bodyMetrics")
            .whereEqualTo("userId", uid)
            .limit(365)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OP_LIST, path)
                    onError(error)
                    return@addSnapshotListener
                }
                val docs = snapshot?.documents
                val ticket = parseSeq.incrementAndGet()
                parseJob?.cancel()
                parseJob = launch(Dispatchers.Default) {
                    val entries = docs
                        ?.mapNotNull { parseBodyMetric(it, uid) }
                        ?.let { BodyMetricsEvaluator.sortedDescending(it) }
                        ?: emptyList()
                    if (parseSeq.get() == ticket) {
                        trySend(entries)
                    }
                }
            }
        awaitClose {
            parseJob?.cancel()
            reg.remove()
        }
    }

    suspend fun saveBodyMetric(uid: String, entry: BodyMetricEntry) {
        val clean = BodyMetricsEvaluator.sanitizeEntry(entry.copy(userId = uid))
        if (!BodyMetricsEvaluator.isValidDateKey(clean.dateKey)) return
        val docRef = db.collection("users").document(uid)
            .collection("bodyMetrics").document(clean.dateKey)
        val path = "users/$uid/bodyMetrics/${clean.dateKey}"

        val updateMap = mutableMapOf<String, Any>(
            "weightKg" to clean.weightKg,
            "waistCm" to (clean.waistCm ?: FieldValue.delete()),
            "chestCm" to (clean.chestCm ?: FieldValue.delete()),
            "armCm" to (clean.armCm ?: FieldValue.delete()),
            "thighCm" to (clean.thighCm ?: FieldValue.delete()),
            "bodyFatPct" to (clean.bodyFatPct ?: FieldValue.delete()),
            "note" to (clean.note.takeIf { it.isNotEmpty() } ?: FieldValue.delete()),
            "updatedAt" to FieldValue.serverTimestamp()
        )

        try {
            docRef.update(updateMap).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            if (e.code == FirebaseFirestoreException.Code.NOT_FOUND) {
                val createMap = buildMap<String, Any> {
                    put("userId", uid)
                    put("dateKey", clean.dateKey)
                    put("weightKg", clean.weightKg)
                    clean.waistCm?.let { put("waistCm", it) }
                    clean.chestCm?.let { put("chestCm", it) }
                    clean.armCm?.let { put("armCm", it) }
                    clean.thighCm?.let { put("thighCm", it) }
                    clean.bodyFatPct?.let { put("bodyFatPct", it) }
                    if (clean.note.isNotEmpty()) put("note", clean.note)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                try {
                    docRef.set(createMap).await()
                    return
                } catch (ce: CancellationException) {
                    throw ce
                } catch (setErr: Exception) {
                    handleFirestoreError(setErr, OP_CREATE, path)
                    throw setErr
                }
            }
            handleFirestoreError(e, OP_UPDATE, path)
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OP_UPDATE, path)
            throw e
        }
    }

    suspend fun deleteBodyMetric(uid: String, dateKey: String) {
        if (!BodyMetricsEvaluator.isValidDateKey(dateKey)) return
        val path = "users/$uid/bodyMetrics/$dateKey"
        try {
            db.collection("users").document(uid)
                .collection("bodyMetrics").document(dateKey)
                .delete()
                .await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OP_DELETE, path)
            throw e
        }
    }

    private fun handleFirestoreError(
        error: Exception,
        operationType: String,
        path: String
    ) {
        val currentUser = auth.currentUser
        val safePath = currentUser?.uid?.takeIf { it.isNotEmpty() }?.let { uid ->
            path.replace(uid, "<redacted_uid>")
        } ?: path
        val providerIds = JSONArray().apply {
            currentUser?.providerData?.forEach { info ->
                put(info.providerId)
            }
        }
        val payload = JSONObject().apply {
            put("error", error.message ?: error.javaClass.simpleName)
            put("operationType", operationType)
            put("path", safePath)
            put(
                "authInfo",
                JSONObject().apply {
                    put("isSignedIn", currentUser != null)
                    put("emailVerified", currentUser?.isEmailVerified ?: false)
                    put("providerIds", providerIds)
                }
            )
        }
        Log.e(TAG, "Firestore Error: $payload", error)
    }

    private fun parseUserProfile(doc: DocumentSnapshot, uid: String): UserProfile {
        return UserProfile(
            userId = doc.getString("userId") ?: uid,
            displayName = doc.getString("displayName") ?: "Atlet Velolift",
            email = doc.getString("email") ?: "",
            defaultRingtoneId = doc.getString("defaultRingtoneId") ?: "builtin_athletic_bell",
            restRingtoneId = doc.getString("restRingtoneId") ?: "builtin_kettlebell_chime",
            volume = (doc.getDouble("volume") ?: 0.85).coerceIn(0.0, 1.0),
            notificationsEnabled = doc.getBoolean("notificationsEnabled") ?: false,
            snoozeMinutes = (doc.getLong("snoozeMinutes")?.toInt() ?: 5).coerceIn(1, 60),
            autoStartRestTimer = doc.getBoolean("autoStartRestTimer") ?: true
        )
    }

    private fun parseCustomRingtone(doc: DocumentSnapshot, uid: String): CustomRingtone {
        return CustomRingtone(
            id = doc.id,
            userId = doc.getString("userId") ?: uid,
            name = doc.getString("name") ?: "Ringtone Kustom",
            mimeType = doc.getString("mimeType") ?: "audio/mpeg",
            sizeBytes = (doc.getLong("sizeBytes") ?: 0L).coerceAtLeast(0L),
            durationSeconds = (doc.getLong("durationSeconds")?.toInt() ?: 0).coerceIn(0, 3600),
            storageMode = RingtoneStorageMode.fromWire(doc.getString("storageMode")),
            audioDataUrl = doc.getString("audioDataUrl") ?: ""
        )
    }

    private fun parseDaySchedule(doc: DocumentSnapshot, uid: String): DaySchedule? {
        val dayKeyStr = doc.getString("dayKey") ?: doc.id
        if (dayKeyStr !in DayKey.entries.map { it.key }) return null
        val rawList = doc.get("exercises") as? List<*> ?: emptyList<Any>()
        val exercises = rawList.mapIndexedNotNull { idx, item ->
            val map = item as? Map<*, *> ?: return@mapIndexedNotNull null
            parseExerciseItem(map, idx)
        }
        return DaySchedule(
            userId = doc.getString("userId") ?: uid,
            dayKey = DayKey.fromKey(dayKeyStr),
            isGymDay = doc.getBoolean("isGymDay") ?: false,
            alarmEnabled = doc.getBoolean("alarmEnabled") ?: false,
            alarmTime = doc.getString("alarmTime") ?: "06:30",
            focusTitle = doc.getString("focusTitle") ?: "Sesi Latihan",
            ringtoneId = doc.getString("ringtoneId") ?: "default",
            exercises = exercises
        )
    }

    private fun parseExerciseItem(map: Map<*, *>, idx: Int): ExerciseItem {
        val trackingMode = ExerciseTrackingMode.fromWire(map["trackingMode"] as? String)
        val equipment = (map["equipment"] as? String) ?: "Bebas"
        val targetWeightKg = ((map["targetWeightKg"] as? Number)?.toDouble() ?: 0.0)
        val explicitUsesWeight = map["usesWeight"] as? Boolean
        val usesWeight = GymModelHelpers.resolveUsesWeight(
            usesWeight = explicitUsesWeight,
            trackingMode = trackingMode,
            targetWeightKg = targetWeightKg,
            equipment = equipment
        )
        val targetReps = (map["targetReps"] as? String) ?: "10"
        val targetDuration = GymModelHelpers.resolveTargetDurationSeconds(
            targetDurationSeconds = (map["targetDurationSeconds"] as? Number)?.toInt(),
            targetReps = targetReps
        )
        return ExerciseItem(
            id = (map["id"] as? String)?.takeIf { it.isNotEmpty() } ?: "ex_$idx",
            name = (map["name"] as? String) ?: "Gerakan",
            muscleGroup = MuscleGroup.fromLabel(map["muscleGroup"] as? String),
            equipment = equipment,
            targetSets = ((map["targetSets"] as? Number)?.toInt() ?: 3).coerceIn(1, 12),
            targetReps = targetReps,
            targetWeightKg = if (usesWeight) targetWeightKg else 0.0,
            restSeconds = ((map["restSeconds"] as? Number)?.toInt() ?: 60).coerceIn(15, 600),
            notes = (map["notes"] as? String) ?: "",
            trackingMode = trackingMode,
            usesWeight = usesWeight,
            timerDirection = TimerDirection.fromWire(map["timerDirection"] as? String),
            targetDurationSeconds = targetDuration
        )
    }

    private fun parseWorkoutLog(doc: DocumentSnapshot, uid: String): WorkoutLog? {
        val dateKey = doc.getString("dateKey") ?: doc.id
        if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(dateKey)) return null
        val rawEntries = doc.get("entries") as? List<*> ?: emptyList<Any>()
        var parsedSessionDurationSec = 0
        val entries = rawEntries.mapIndexedNotNull { idx, item ->
            val map = item as? Map<*, *> ?: return@mapIndexedNotNull null
            val entryDur = (map["sessionDurationSec"] as? Number)?.toInt()?.coerceIn(0, 86400) ?: 0
            if (entryDur > parsedSessionDurationSec) parsedSessionDurationSec = entryDur
            val rawSets = map["sets"] as? List<*> ?: emptyList<Any>()
            val sets = rawSets.mapIndexedNotNull { sIdx, sItem ->
                val sMap = sItem as? Map<*, *> ?: return@mapIndexedNotNull null
                WorkoutSetLog(
                    setNumber = (sMap["setNumber"] as? Number)?.toInt() ?: (sIdx + 1),
                    weightKg = (sMap["weightKg"] as? Number)?.toDouble() ?: 0.0,
                    reps = (sMap["reps"] as? Number)?.toInt() ?: 0,
                    durationSeconds = (sMap["durationSeconds"] as? Number)?.toInt() ?: 0,
                    completed = (sMap["completed"] as? Boolean) ?: false,
                    medalVerified = (sMap["medalVerified"] as? Boolean) ?: true,
                    completedAtEpochMs = (sMap["completedAtMs"] as? Number)?.toLong() ?: 0L
                )
            }
            val trackingMode = ExerciseTrackingMode.fromWire(map["trackingMode"] as? String)
            val usesWeight = (map["usesWeight"] as? Boolean) ?: (trackingMode != ExerciseTrackingMode.TIMER)
            WorkoutLogEntry(
                exerciseId = (map["exerciseId"] as? String) ?: "ex_$idx",
                name = (map["name"] as? String) ?: "Gerakan",
                muscleGroup = MuscleGroup.fromLabel(map["muscleGroup"] as? String),
                trackingMode = trackingMode,
                usesWeight = usesWeight,
                timerDirection = TimerDirection.fromWire(map["timerDirection"] as? String),
                targetDurationSeconds = ((map["targetDurationSeconds"] as? Number)?.toInt() ?: 60).coerceIn(5, 10800),
                sets = sets
            )
        }
        val serverCreatedAtMs = doc.getTimestamp("createdAt")?.toDate()?.time ?: 0L
        val serverUpdatedAtMs = doc.getTimestamp("updatedAt")?.toDate()?.time ?: 0L
        return WorkoutLog(
            userId = doc.getString("userId") ?: uid,
            dateKey = dateKey,
            dayKey = DayKey.fromKey(doc.getString("dayKey")),
            focusTitle = doc.getString("focusTitle") ?: "Latihan",
            entries = entries,
            completed = doc.getBoolean("completed") ?: false,
            activeDurationSeconds = parsedSessionDurationSec,
            serverCreatedAtMs = serverCreatedAtMs,
            serverUpdatedAtMs = serverUpdatedAtMs
        )
    }

    private fun exerciseToMap(ex: ExerciseItem): Map<String, Any> = mapOf(
        "id" to ex.id,
        "name" to ex.name,
        "muscleGroup" to ex.muscleGroup.label,
        "equipment" to ex.equipment,
        "targetSets" to ex.targetSets,
        "targetReps" to ex.targetReps,
        "targetWeightKg" to ex.targetWeightKg,
        "restSeconds" to ex.restSeconds,
        "notes" to ex.notes,
        "trackingMode" to ex.trackingMode.wireValue,
        "usesWeight" to ex.usesWeight,
        "timerDirection" to ex.timerDirection.wireValue,
        "targetDurationSeconds" to ex.targetDurationSeconds
    )

    private fun entryToMap(
        entry: WorkoutLogEntry,
        sessionDurationSec: Int? = null
    ): Map<String, Any> {
        val map = mutableMapOf<String, Any>(
            "exerciseId" to entry.exerciseId,
            "name" to entry.name,
            "muscleGroup" to entry.muscleGroup.label,
            "trackingMode" to entry.trackingMode.wireValue,
            "usesWeight" to entry.usesWeight,
            "timerDirection" to entry.timerDirection.wireValue,
            "targetDurationSeconds" to entry.targetDurationSeconds,
            "sets" to entry.sets.map { s ->
                mapOf(
                    "setNumber" to s.setNumber,
                    "weightKg" to s.weightKg,
                    "reps" to s.reps,
                    "durationSeconds" to s.durationSeconds,
                    "completed" to s.completed,
                    "medalVerified" to s.medalVerified,
                    "completedAtMs" to s.completedAtEpochMs
                )
            }
        )
        if (sessionDurationSec != null && sessionDurationSec > 0) {
            map["sessionDurationSec"] = sessionDurationSec.coerceIn(0, 86400)
        }
        return map
    }

    private fun parseBodyMetric(doc: DocumentSnapshot, uid: String): BodyMetricEntry? {
        val dateKey = doc.getString("dateKey") ?: doc.id
        if (!BodyMetricsEvaluator.isValidDateKey(dateKey)) return null
        val weight = doc.getDouble("weightKg") ?: return null
        if (weight < 25.0 || weight > 300.0) return null
        return BodyMetricsEvaluator.sanitizeEntry(
            BodyMetricEntry(
                userId = doc.getString("userId") ?: uid,
                dateKey = dateKey,
                weightKg = weight,
                waistCm = doc.getDouble("waistCm")?.takeIf { it in 15.0..250.0 },
                chestCm = doc.getDouble("chestCm")?.takeIf { it in 15.0..250.0 },
                armCm = doc.getDouble("armCm")?.takeIf { it in 15.0..250.0 },
                thighCm = doc.getDouble("thighCm")?.takeIf { it in 15.0..250.0 },
                bodyFatPct = doc.getDouble("bodyFatPct")?.takeIf { it in 2.0..70.0 },
                note = doc.getString("note") ?: "",
                serverCreatedAtMs = doc.getTimestamp("createdAt")?.toDate()?.time ?: 0L,
                serverUpdatedAtMs = doc.getTimestamp("updatedAt")?.toDate()?.time ?: 0L
            )
        )
    }

    companion object {
        private const val TAG = "IronPulseFirestore"
        private const val OP_GET = "get"
        private const val OP_LIST = "list"
        private const val OP_CREATE = "create"
        private const val OP_UPDATE = "update"
        private const val OP_DELETE = "delete"

        fun buildMemoryOnlySettings(): FirebaseFirestoreSettings = firestoreSettings {
            setLocalCacheSettings(
                memoryCacheSettings {
                    setGcSettings(memoryEagerGcSettings {})
                }
            )
        }
    }
}
