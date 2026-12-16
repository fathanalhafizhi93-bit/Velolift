package com.fathan.ironpulse.data

import android.content.Context
import androidx.compose.runtime.Immutable
import com.fathan.ironpulse.model.AppIconStyle
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.AthleteGender
import com.fathan.ironpulse.model.BarbellPlateCalculator
import com.fathan.ironpulse.model.BarbellToolPreferences
import com.fathan.ironpulse.model.BodyTrainingProfile
import com.fathan.ironpulse.model.ClockAnimation
import com.fathan.ironpulse.model.ClockFormat
import com.fathan.ironpulse.model.ClockStyle
import com.fathan.ironpulse.model.DayKey
import com.fathan.ironpulse.model.DayTimeMode
import com.fathan.ironpulse.model.EquipmentAccessProfile
import com.fathan.ironpulse.model.FitnessGoal
import com.fathan.ironpulse.model.GymExperienceLevel
import com.fathan.ironpulse.model.JointComfortPreference
import com.fathan.ironpulse.model.MascotPersonality
import com.fathan.ironpulse.model.MedalTier
import com.fathan.ironpulse.model.MuscleGroup
import com.fathan.ironpulse.model.PerformancePreferences
import com.fathan.ironpulse.model.PerformancePresetId
import com.fathan.ironpulse.model.StorageMode
import com.fathan.ironpulse.model.ThemeAnimationStyle
import com.fathan.ironpulse.model.UiTheme
import com.fathan.ironpulse.model.WorkoutCtaTheme
import com.fathan.ironpulse.model.WorkoutCtaVariant
import com.fathan.ironpulse.model.WorkoutRecommendationCalculator
import com.fathan.ironpulse.ui.theme.MaterialYouColorEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Immutable
data class AppPreferences(
    val lang: AppLanguage = AppLanguage.ID,
    val clockFormat: ClockFormat = ClockFormat.H24,
    val clockStyle: ClockStyle = ClockStyle.MODERN,
    val clockAnimation: ClockAnimation = ClockAnimation.SLIDE_VERTICAL,
    val todayThemeMode: DayTimeMode = DayTimeMode.AUTO,
    val uiTheme: UiTheme = UiTheme.STUDIO_SLATE,
    val studioSlateDarkMode: Boolean = true,
    val appIconStyle: AppIconStyle = AppIconStyle.STEALTH_OBSIDIAN,
    val workoutCtaTheme: WorkoutCtaTheme = WorkoutCtaTheme.AUTO,
    val workoutCtaVariant: WorkoutCtaVariant = WorkoutCtaVariant.CLASSIC,
    val themeAnimationStyle: ThemeAnimationStyle = ThemeAnimationStyle.SILK_GLIDE,
    val accentColorHex: String = MaterialYouColorEngine.STUDIO_SLATE_DARK_ACCENT,
    val materialTintColorHex: String? = null,
    val hasExplicitAccent: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val mascotVoiceEnabled: Boolean = true,
    val mascotPersonality: MascotPersonality = MascotPersonality.PARTNER,
    val performance: PerformancePreferences = PerformancePreferences(),
    val floatingOrbSideRight: Boolean = true,
    val floatingOrbYRatio: Float = 0.72f,
    val workoutFocusHudEnabled: Boolean = true,
    val keepScreenOnWorkout: Boolean = true,
    val allowWorkoutRepAndTimeEdit: Boolean = false,
    val storageMode: StorageMode = StorageMode.UNSELECTED,
    val barbellPrefs: BarbellToolPreferences = BarbellToolPreferences(),
    val updateRepoSlug: String = "",
    val autoCheckUpdates: Boolean = true,
    val lastUpdateCheckAtMs: Long = 0L,
    val skippedUpdateTag: String? = null,
    val favoriteExerciseNames: Set<String> = emptySet()
)

class PreferencesStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(readAll())
    val state: StateFlow<AppPreferences> = _state.asStateFlow()

    private fun readAll(): AppPreferences {
        return AppPreferences(
            lang = AppLanguage.fromWire(prefs.getString(KEY_LANG, "id")),
            clockFormat = ClockFormat.fromWire(prefs.getString(KEY_CLOCK_FORMAT, "24h")),
            clockStyle = ClockStyle.fromWire(prefs.getString(KEY_CLOCK_STYLE, ClockStyle.MODERN.wireValue)),
            clockAnimation = ClockAnimation.fromWire(
                prefs.getString(KEY_CLOCK_ANIMATION, ClockAnimation.SLIDE_VERTICAL.wireValue)
            ),
            todayThemeMode = DayTimeMode.fromWire(prefs.getString(KEY_TODAY_THEME_MODE, "auto")),
            uiTheme = UiTheme.fromWire(prefs.getString(KEY_UI_THEME, UiTheme.STUDIO_SLATE.wireValue)),
            studioSlateDarkMode = prefs.getBoolean(KEY_STUDIO_SLATE_DARK_MODE, true),
            appIconStyle = AppIconStyle.fromWire(
                prefs.getString(KEY_APP_ICON_STYLE, AppIconStyle.STEALTH_OBSIDIAN.wireValue)
            ),
            workoutCtaTheme = WorkoutCtaTheme.fromWire(
                prefs.getString(KEY_WORKOUT_CTA_THEME, WorkoutCtaTheme.AUTO.wireValue)
            ),
            workoutCtaVariant = WorkoutCtaVariant.fromWire(
                prefs.getString(KEY_WORKOUT_CTA_VARIANT, WorkoutCtaVariant.CLASSIC.wireValue)
            ),
            themeAnimationStyle = ThemeAnimationStyle.fromWire(
                prefs.getString(KEY_THEME_ANIMATION_STYLE, ThemeAnimationStyle.SILK_GLIDE.wireValue)
            ),
            accentColorHex = MaterialYouColorEngine.normalizeHexColor(
                prefs.getString(KEY_ACCENT_COLOR, MaterialYouColorEngine.STUDIO_SLATE_DARK_ACCENT),
                MaterialYouColorEngine.STUDIO_SLATE_DARK_ACCENT
            ),
            materialTintColorHex = prefs.getString(KEY_MATERIAL_TINT, null)?.let {
                if (Regex("^#[0-9A-Fa-f]{6}$").matches(it)) it.uppercase() else null
            },
            hasExplicitAccent = if (prefs.contains(KEY_HAS_EXPLICIT_ACCENT)) {
                prefs.getBoolean(KEY_HAS_EXPLICIT_ACCENT, false)
            } else {
                val savedAccent = prefs.getString(KEY_ACCENT_COLOR, null)
                val savedTint = prefs.getString(KEY_MATERIAL_TINT, null)
                prefs.contains(KEY_ACCENT_COLOR) && (
                    !savedAccent.equals(MaterialYouColorEngine.DEFAULT_ACCENT_COLOR, ignoreCase = true) ||
                        !savedTint.isNullOrBlank()
                    )
            },
            hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true),
            mascotVoiceEnabled = prefs.getBoolean(KEY_MASCOT_VOICE, true),
            mascotPersonality = MascotPersonality.fromWire(
                prefs.getString(KEY_MASCOT_PERSONALITY, MascotPersonality.PARTNER.wireValue)
            ),
            performance = PerformancePreferences(
                noAnimations = prefs.getBoolean(KEY_PERF_NO_ANIM, false),
                noAmbientGlow = prefs.getBoolean(KEY_PERF_NO_GLOW, false),
                staticMascot = prefs.getBoolean(KEY_PERF_STATIC_MASCOT, false)
            ),
            floatingOrbSideRight = prefs.getBoolean(KEY_ORB_SIDE_RIGHT, true),
            floatingOrbYRatio = prefs.getFloat(KEY_ORB_Y_RATIO, 0.72f).coerceIn(0.15f, 0.85f),
            workoutFocusHudEnabled = prefs.getBoolean(KEY_WORKOUT_FOCUS_HUD, true),
            keepScreenOnWorkout = prefs.getBoolean(KEY_KEEP_SCREEN_ON_WORKOUT, true),
            allowWorkoutRepAndTimeEdit = prefs.getBoolean(KEY_ALLOW_WORKOUT_REP_TIME_EDIT, false),
            storageMode = StorageMode.fromWire(prefs.getString(KEY_STORAGE_MODE, StorageMode.UNSELECTED.wireValue)),
            barbellPrefs = BarbellToolPreferences(
                barWeightKg = prefs.getFloat(KEY_BARBELL_BAR_KG, 20f).toDouble().coerceIn(5.0, 50.0),
                enabledPlatesKg = BarbellPlateCalculator.decodePlatesCsv(
                    prefs.getString(KEY_BARBELL_PLATES_CSV, null)
                )
            ),
            updateRepoSlug = prefs.getString(KEY_UPDATE_REPO_SLUG, "").orEmpty().trim(),
            autoCheckUpdates = prefs.getBoolean(KEY_AUTO_CHECK_UPDATES, true),
            lastUpdateCheckAtMs = prefs.getLong(KEY_LAST_UPDATE_CHECK_MS, 0L).coerceAtLeast(0L),
            skippedUpdateTag = prefs.getString(KEY_SKIPPED_UPDATE_TAG, null)?.takeIf { it.isNotBlank() },
            favoriteExerciseNames = (prefs.getStringSet(KEY_FAVORITE_EXERCISES, emptySet()) ?: emptySet())
                .map { it.trim().lowercase(java.util.Locale.ROOT) }
                .filter { it.isNotEmpty() }
                .toSet()
        )
    }

    fun setLang(lang: AppLanguage) {
        prefs.edit().putString(KEY_LANG, lang.wireValue).apply()
        _state.value = _state.value.copy(lang = lang)
    }

    fun setClockFormat(format: ClockFormat) {
        prefs.edit().putString(KEY_CLOCK_FORMAT, format.wireValue).apply()
        _state.value = _state.value.copy(clockFormat = format)
    }

    fun setClockStyle(style: ClockStyle) {
        val current = _state.value
        if (style == current.clockStyle) return
        prefs.edit().putString(KEY_CLOCK_STYLE, style.wireValue).apply()
        _state.value = current.copy(clockStyle = style)
    }

    fun setClockAnimation(animation: ClockAnimation) {
        val current = _state.value
        if (animation == current.clockAnimation) return
        prefs.edit().putString(KEY_CLOCK_ANIMATION, animation.wireValue).apply()
        _state.value = current.copy(clockAnimation = animation)
    }

    fun setTodayThemeMode(mode: DayTimeMode) {
        prefs.edit().putString(KEY_TODAY_THEME_MODE, mode.wireValue).apply()
        _state.value = _state.value.copy(todayThemeMode = mode)
    }

    fun setAccentColor(hex: String) {
        val normalized = MaterialYouColorEngine.normalizeHexColor(hex)
        prefs.edit()
            .putString(KEY_ACCENT_COLOR, normalized)
            .putBoolean(KEY_HAS_EXPLICIT_ACCENT, true)
            .apply()
        _state.value = _state.value.copy(
            accentColorHex = normalized,
            hasExplicitAccent = true
        )
    }

    fun setMaterialTintColor(hex: String?) {
        if (hex == null) {
            prefs.edit().remove(KEY_MATERIAL_TINT).apply()
            _state.value = _state.value.copy(materialTintColorHex = null)
        } else {
            val normalized = MaterialYouColorEngine.normalizeHexColor(
                hex,
                MaterialYouColorEngine.defaultTintForTheme(UiTheme.AMOLED_STEALTH)
            )
            prefs.edit().putString(KEY_MATERIAL_TINT, normalized).apply()
            _state.value = _state.value.copy(materialTintColorHex = normalized)
        }
    }

    fun setUiTheme(next: UiTheme) {
        val current = _state.value
        if (next == current.uiTheme) return

        prefs.edit()
            .putString(KEY_UI_THEME, next.wireValue)
            .apply()

        _state.value = current.copy(uiTheme = next)
    }

    fun setStudioSlateDarkMode(darkMode: Boolean) {
        val current = _state.value
        if (darkMode == current.studioSlateDarkMode) return
        val nextAccent = if (!current.hasExplicitAccent) {
            if (darkMode) MaterialYouColorEngine.STUDIO_SLATE_DARK_ACCENT
            else MaterialYouColorEngine.STUDIO_SLATE_LIGHT_ACCENT
        } else {
            current.accentColorHex
        }
        prefs.edit()
            .putBoolean(KEY_STUDIO_SLATE_DARK_MODE, darkMode)
            .apply {
                if (!current.hasExplicitAccent) {
                    putString(KEY_ACCENT_COLOR, nextAccent)
                }
            }
            .apply()
        _state.value = current.copy(
            studioSlateDarkMode = darkMode,
            accentColorHex = nextAccent
        )
    }

    fun selectStudioSlateTheme(darkMode: Boolean) {
        val current = _state.value
        if (current.uiTheme == UiTheme.STUDIO_SLATE && current.studioSlateDarkMode == darkMode) return
        val nextAccent = if (!current.hasExplicitAccent) {
            if (darkMode) MaterialYouColorEngine.STUDIO_SLATE_DARK_ACCENT
            else MaterialYouColorEngine.STUDIO_SLATE_LIGHT_ACCENT
        } else {
            current.accentColorHex
        }
        prefs.edit()
            .putString(KEY_UI_THEME, UiTheme.STUDIO_SLATE.wireValue)
            .putBoolean(KEY_STUDIO_SLATE_DARK_MODE, darkMode)
            .apply {
                if (!current.hasExplicitAccent) {
                    putString(KEY_ACCENT_COLOR, nextAccent)
                }
            }
            .apply()
        _state.value = current.copy(
            uiTheme = UiTheme.STUDIO_SLATE,
            studioSlateDarkMode = darkMode,
            accentColorHex = nextAccent
        )
    }

    fun setAppIconStyle(style: AppIconStyle) {
        val current = _state.value
        if (style == current.appIconStyle) return
        prefs.edit()
            .putString(KEY_APP_ICON_STYLE, style.wireValue)
            .apply()
        _state.value = current.copy(appIconStyle = style)
    }

    fun setWorkoutCtaTheme(style: WorkoutCtaTheme) {
        val current = _state.value
        if (style == current.workoutCtaTheme) return
        prefs.edit()
            .putString(KEY_WORKOUT_CTA_THEME, style.wireValue)
            .apply()
        _state.value = current.copy(workoutCtaTheme = style)
    }

    fun setWorkoutCtaVariant(variant: WorkoutCtaVariant) {
        val current = _state.value
        if (variant == current.workoutCtaVariant) return
        prefs.edit()
            .putString(KEY_WORKOUT_CTA_VARIANT, variant.wireValue)
            .apply()
        _state.value = current.copy(workoutCtaVariant = variant)
    }

    fun setThemeAnimationStyle(style: ThemeAnimationStyle) {
        val current = _state.value
        if (style == current.themeAnimationStyle) return
        prefs.edit()
            .putString(KEY_THEME_ANIMATION_STYLE, style.wireValue)
            .apply()
        _state.value = current.copy(themeAnimationStyle = style)
    }

    fun resetThemeCustomization() {
        val current = _state.value
        val nextAccent = when (current.uiTheme) {
            UiTheme.AMOLED_STEALTH -> MaterialYouColorEngine.AMOLED_STEALTH_CYAN_ACCENT
            UiTheme.STUDIO_SLATE -> if (current.studioSlateDarkMode) {
                MaterialYouColorEngine.STUDIO_SLATE_DARK_ACCENT
            } else {
                MaterialYouColorEngine.STUDIO_SLATE_LIGHT_ACCENT
            }
            else -> MaterialYouColorEngine.DEFAULT_ACCENT_COLOR
        }
        prefs.edit()
            .remove(KEY_MATERIAL_TINT)
            .putString(KEY_ACCENT_COLOR, nextAccent)
            .putBoolean(KEY_HAS_EXPLICIT_ACCENT, false)
            .apply()
        _state.value = current.copy(
            accentColorHex = nextAccent,
            materialTintColorHex = null,
            hasExplicitAccent = false
        )
    }

    fun setHapticsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTICS, enabled).apply()
        _state.value = _state.value.copy(hapticsEnabled = enabled)
    }

    fun setMascotVoiceEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MASCOT_VOICE, enabled).apply()
        _state.value = _state.value.copy(mascotVoiceEnabled = enabled)
    }

    fun setStorageMode(mode: StorageMode) {
        prefs.edit().putString(KEY_STORAGE_MODE, mode.wireValue).apply()
        _state.value = _state.value.copy(storageMode = mode)
    }

    fun setMascotPersonality(personality: MascotPersonality) {
        prefs.edit().putString(KEY_MASCOT_PERSONALITY, personality.wireValue).apply()
        _state.value = _state.value.copy(mascotPersonality = personality)
    }

    fun setPerformance(
        noAnimations: Boolean? = null,
        noAmbientGlow: Boolean? = null,
        staticMascot: Boolean? = null
    ) {
        val prev = _state.value.performance
        val next = prev.copy(
            noAnimations = noAnimations ?: prev.noAnimations,
            noAmbientGlow = noAmbientGlow ?: prev.noAmbientGlow,
            staticMascot = staticMascot ?: prev.staticMascot
        )
        savePerformance(next)
    }

    fun applyPerformancePreset(preset: PerformancePresetId) {
        val next = when (preset) {
            PerformancePresetId.ULTRA -> PerformancePreferences(
                noAnimations = true,
                noAmbientGlow = true,
                staticMascot = true
            )
            PerformancePresetId.BATTERY -> PerformancePreferences(
                noAnimations = false,
                noAmbientGlow = true,
                staticMascot = false
            )
            PerformancePresetId.BALANCED -> PerformancePreferences()
        }
        savePerformance(next)
    }

    private fun savePerformance(next: PerformancePreferences) {
        prefs.edit()
            .putBoolean(KEY_PERF_NO_ANIM, next.noAnimations)
            .putBoolean(KEY_PERF_NO_GLOW, next.noAmbientGlow)
            .putBoolean(KEY_PERF_STATIC_MASCOT, next.staticMascot)
            .apply()
        _state.value = _state.value.copy(performance = next)
    }

    fun setFloatingOrbAnchor(sideRight: Boolean, yRatio: Float) {
        val clamped = yRatio.coerceIn(0.15f, 0.85f)
        prefs.edit()
            .putBoolean(KEY_ORB_SIDE_RIGHT, sideRight)
            .putFloat(KEY_ORB_Y_RATIO, clamped)
            .apply()
        _state.value = _state.value.copy(
            floatingOrbSideRight = sideRight,
            floatingOrbYRatio = clamped
        )
    }

    fun setWorkoutFocusHudEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_WORKOUT_FOCUS_HUD, enabled).apply()
        _state.value = _state.value.copy(workoutFocusHudEnabled = enabled)
    }

    fun setKeepScreenOnWorkout(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_KEEP_SCREEN_ON_WORKOUT, enabled).apply()
        _state.value = _state.value.copy(keepScreenOnWorkout = enabled)
    }

    fun setAllowWorkoutRepAndTimeEdit(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ALLOW_WORKOUT_REP_TIME_EDIT, enabled).apply()
        _state.value = _state.value.copy(allowWorkoutRepAndTimeEdit = enabled)
    }

    fun setBarbellPreferences(barbellPrefs: BarbellToolPreferences) {
        val safeBar = barbellPrefs.barWeightKg.coerceIn(5.0, 50.0)
        val csv = BarbellPlateCalculator.encodePlatesCsv(barbellPrefs.enabledPlatesKg)
        val safePlates = BarbellPlateCalculator.decodePlatesCsv(csv)
        val normalized = BarbellToolPreferences(barWeightKg = safeBar, enabledPlatesKg = safePlates)
        prefs.edit()
            .putFloat(KEY_BARBELL_BAR_KG, safeBar.toFloat())
            .putString(KEY_BARBELL_PLATES_CSV, csv)
            .apply()
        _state.value = _state.value.copy(barbellPrefs = normalized)
    }

    fun toggleFavoriteExercise(exerciseName: String) {
        val normalized = exerciseName.trim().lowercase(java.util.Locale.ROOT)
        if (normalized.isEmpty()) return
        val current = _state.value
        val next = if (normalized in current.favoriteExerciseNames) {
            current.favoriteExerciseNames - normalized
        } else {
            current.favoriteExerciseNames + normalized
        }
        prefs.edit().putStringSet(KEY_FAVORITE_EXERCISES, next.toSet()).apply()
        _state.value = current.copy(favoriteExerciseNames = next)
    }

    fun setUpdateRepoSlug(slug: String) {
        val cleaned = slug.trim()
        prefs.edit().putString(KEY_UPDATE_REPO_SLUG, cleaned).apply()
        _state.value = _state.value.copy(updateRepoSlug = cleaned)
    }

    fun setAutoCheckUpdates(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_CHECK_UPDATES, enabled).apply()
        _state.value = _state.value.copy(autoCheckUpdates = enabled)
    }

    fun setLastUpdateCheckAtMs(timestampMs: Long) {
        val safe = timestampMs.coerceAtLeast(0L)
        prefs.edit().putLong(KEY_LAST_UPDATE_CHECK_MS, safe).apply()
        _state.value = _state.value.copy(lastUpdateCheckAtMs = safe)
    }

    fun setSkippedUpdateTag(tag: String?) {
        val cleaned = tag?.trim()?.takeIf { it.isNotEmpty() }
        if (cleaned == null) {
            prefs.edit().remove(KEY_SKIPPED_UPDATE_TAG).apply()
        } else {
            prefs.edit().putString(KEY_SKIPPED_UPDATE_TAG, cleaned).apply()
        }
        _state.value = _state.value.copy(skippedUpdateTag = cleaned)
    }

    fun applyBackupPreferences(imported: AppPreferences) {
        val current = _state.value
        val normalizedAccent = MaterialYouColorEngine.normalizeHexColor(
            imported.accentColorHex,
            MaterialYouColorEngine.STUDIO_SLATE_DARK_ACCENT
        )
        val normalizedTint = imported.materialTintColorHex
            ?.takeIf { Regex("^#[0-9A-Fa-f]{6}$").matches(it) }
            ?.uppercase()
        val editor = prefs.edit()
            .putString(KEY_LANG, imported.lang.wireValue)
            .putString(KEY_CLOCK_FORMAT, imported.clockFormat.wireValue)
            .putString(KEY_CLOCK_STYLE, imported.clockStyle.wireValue)
            .putString(KEY_CLOCK_ANIMATION, imported.clockAnimation.wireValue)
            .putString(KEY_TODAY_THEME_MODE, imported.todayThemeMode.wireValue)
            .putString(KEY_UI_THEME, imported.uiTheme.wireValue)
            .putBoolean(KEY_STUDIO_SLATE_DARK_MODE, imported.studioSlateDarkMode)
            .putString(KEY_APP_ICON_STYLE, imported.appIconStyle.wireValue)
            .putString(KEY_WORKOUT_CTA_THEME, imported.workoutCtaTheme.wireValue)
            .putString(KEY_WORKOUT_CTA_VARIANT, imported.workoutCtaVariant.wireValue)
            .putString(KEY_THEME_ANIMATION_STYLE, imported.themeAnimationStyle.wireValue)
            .putString(KEY_ACCENT_COLOR, normalizedAccent)
            .putBoolean(KEY_HAS_EXPLICIT_ACCENT, imported.hasExplicitAccent)
            .putBoolean(KEY_HAPTICS, imported.hapticsEnabled)
            .putBoolean(KEY_MASCOT_VOICE, imported.mascotVoiceEnabled)
            .putString(KEY_MASCOT_PERSONALITY, imported.mascotPersonality.wireValue)
            .putBoolean(KEY_PERF_NO_ANIM, imported.performance.noAnimations)
            .putBoolean(KEY_PERF_NO_GLOW, imported.performance.noAmbientGlow)
            .putBoolean(KEY_PERF_STATIC_MASCOT, imported.performance.staticMascot)
            .putBoolean(KEY_WORKOUT_FOCUS_HUD, imported.workoutFocusHudEnabled)
            .putBoolean(KEY_KEEP_SCREEN_ON_WORKOUT, imported.keepScreenOnWorkout)
            .putBoolean(KEY_ALLOW_WORKOUT_REP_TIME_EDIT, imported.allowWorkoutRepAndTimeEdit)
            .putFloat(KEY_BARBELL_BAR_KG, imported.barbellPrefs.barWeightKg.coerceIn(5.0, 50.0).toFloat())
            .putString(
                KEY_BARBELL_PLATES_CSV,
                BarbellPlateCalculator.encodePlatesCsv(imported.barbellPrefs.enabledPlatesKg)
            )
        if (normalizedTint != null) {
            editor.putString(KEY_MATERIAL_TINT, normalizedTint)
        } else {
            editor.remove(KEY_MATERIAL_TINT)
        }
        editor.apply()

        _state.value = imported.copy(
            accentColorHex = normalizedAccent,
            materialTintColorHex = normalizedTint,
            floatingOrbSideRight = current.floatingOrbSideRight,
            floatingOrbYRatio = current.floatingOrbYRatio,
            storageMode = current.storageMode,
            updateRepoSlug = current.updateRepoSlug,
            autoCheckUpdates = current.autoCheckUpdates,
            lastUpdateCheckAtMs = current.lastUpdateCheckAtMs,
            skippedUpdateTag = current.skippedUpdateTag
        )
    }

    fun isNameConfirmed(uid: String): Boolean =
        prefs.getBoolean("name_confirmed_$uid", false)

    fun setNameConfirmed(uid: String, confirmed: Boolean) {
        prefs.edit().putBoolean("name_confirmed_$uid", confirmed).apply()
    }

    fun isTutorialSeen(uid: String): Boolean =
        prefs.getBoolean("tutorial_seen_$uid", false)

    fun setTutorialSeen(uid: String, seen: Boolean) {
        prefs.edit().putBoolean("tutorial_seen_$uid", seen).apply()
    }

    fun getSeenMedalTier(uid: String, monthKey: String): MedalTier {
        val raw = prefs.getString("medal_seen_${uid}_$monthKey", null)
        return MedalTier.fromWire(raw)
    }

    fun setSeenMedalTier(uid: String, monthKey: String, tier: MedalTier) {
        prefs.edit().putString("medal_seen_${uid}_$monthKey", tier.wireValue).apply()
    }

    fun loadSessionGuard(uid: String, dateKey: String): SessionGuardSnapshot {
        val prefix = "sg_${uid}_$dateKey"
        return SessionGuardSnapshot(
            firstSetElapsedMs = prefs.getLong("${prefix}_first", 0L),
            lastVerifiedSetElapsedMs = prefs.getLong("${prefix}_last", 0L),
            bypassesUsed = prefs.getInt("${prefix}_byp", 0)
        )
    }

    fun saveSessionGuard(
        uid: String,
        dateKey: String,
        firstSetElapsedMs: Long,
        lastVerifiedSetElapsedMs: Long,
        bypassesUsed: Int
    ) {
        val prefix = "sg_${uid}_$dateKey"
        prefs.edit()
            .putLong("${prefix}_first", firstSetElapsedMs)
            .putLong("${prefix}_last", lastVerifiedSetElapsedMs)
            .putInt("${prefix}_byp", bypassesUsed)
            .apply()
    }

    fun loadMascotRelationship(uid: String): MascotRelationshipSnapshot {
        val safeUid = uid.ifBlank { "default" }
        val prefix = "mascot_rel_$safeUid"
        return MascotRelationshipSnapshot(
            bondScore = prefs.getFloat("${prefix}_bond", DEFAULT_INITIAL_BOND_SCORE).coerceIn(0.08f, 1f),
            interactionCount = prefs.getInt("${prefix}_cnt", 0).coerceAtLeast(0),
            lastMetDayKey = prefs.getString("${prefix}_day", "").orEmpty()
        )
    }

    fun saveMascotRelationship(
        uid: String,
        bondScore: Float,
        interactionCount: Int,
        lastMetDayKey: String
    ) {
        val safeUid = uid.ifBlank { "default" }
        val prefix = "mascot_rel_$safeUid"
        prefs.edit()
            .putFloat("${prefix}_bond", bondScore.coerceIn(0.08f, 1f))
            .putInt("${prefix}_cnt", interactionCount.coerceAtLeast(0))
            .putString("${prefix}_day", lastMetDayKey)
            .apply()
    }

    fun loadBodyProfile(uid: String): BodyTrainingProfile {
        val safeUid = uid.ifBlank { "default" }
        val prefix = "bp_$safeUid"
        val isConfigured = prefs.getBoolean("${prefix}_configured", false)
        val weight = prefs.getFloat("${prefix}_weight", 68f).toDouble().coerceIn(30.0, 220.0)
        val height = prefs.getFloat("${prefix}_height", 172f).toDouble().coerceIn(120.0, 230.0)
        val exp = GymExperienceLevel.fromWire(prefs.getString("${prefix}_exp", null))
        val goal = FitnessGoal.fromWire(prefs.getString("${prefix}_goal", null))
        val freq = prefs.getInt("${prefix}_freq", 4).coerceIn(2, 6)
        val rawDays = prefs.getString("${prefix}_days", null)
        val parsedDays = rawDays
            ?.split(',')
            ?.mapNotNull { token -> DayKey.entries.firstOrNull { it.key == token.trim() } }
            ?.toSet()
            ?.takeIf { it.isNotEmpty() }
            ?: WorkoutRecommendationCalculator.defaultDaysForFrequency(freq)
        val equipment = EquipmentAccessProfile.fromWire(prefs.getString("${prefix}_eq", null))
        val gender = AthleteGender.fromWire(prefs.getString("${prefix}_gender", null))
        val ageYears = prefs.getInt("${prefix}_age", 24).coerceIn(14, 75)
        val focusMuscles = prefs.getString("${prefix}_focus", null)
            ?.split(',')
            ?.mapNotNull { wire -> MuscleGroup.entries.firstOrNull { it.name == wire.trim() } }
            ?.toSet()
            ?: emptySet()
        val jointComfort = JointComfortPreference.fromWire(prefs.getString("${prefix}_joint", null))
        return BodyTrainingProfile(
            weightKg = weight,
            heightCm = height,
            experience = exp,
            goal = goal,
            weeklyFrequency = parsedDays.size.coerceIn(2, 6),
            preferredGymDays = parsedDays,
            equipmentAccess = equipment,
            isConfigured = isConfigured,
            gender = gender,
            ageYears = ageYears,
            focusMuscles = focusMuscles,
            jointComfort = jointComfort
        )
    }

    fun saveBodyProfile(uid: String, profile: BodyTrainingProfile) {
        val safeUid = uid.ifBlank { "default" }
        val prefix = "bp_$safeUid"
        val daysCsv = DayKey.entries
            .filter { it in profile.preferredGymDays }
            .joinToString(",") { it.key }
            .ifBlank {
                DayKey.entries
                    .filter { it in WorkoutRecommendationCalculator.defaultDaysForFrequency(profile.weeklyFrequency) }
                    .joinToString(",") { it.key }
            }
        val focusCsv = MuscleGroup.entries
            .filter { it in profile.focusMuscles }
            .joinToString(",") { it.name }
        prefs.edit()
            .putFloat("${prefix}_weight", profile.safeWeightKg.toFloat())
            .putFloat("${prefix}_height", profile.safeHeightCm.toFloat())
            .putString("${prefix}_exp", profile.experience.wireValue)
            .putString("${prefix}_goal", profile.goal.wireValue)
            .putInt("${prefix}_freq", profile.weeklyFrequency.coerceIn(2, 6))
            .putString("${prefix}_days", daysCsv)
            .putString("${prefix}_eq", profile.equipmentAccess.wireValue)
            .putString("${prefix}_gender", profile.gender.wireValue)
            .putInt("${prefix}_age", profile.safeAgeYears)
            .putString("${prefix}_focus", focusCsv)
            .putString("${prefix}_joint", profile.jointComfort.wireValue)
            .putBoolean("${prefix}_configured", profile.isConfigured)
            .apply()
    }

    data class MascotRelationshipSnapshot(
        val bondScore: Float = DEFAULT_INITIAL_BOND_SCORE,
        val interactionCount: Int = 0,
        val lastMetDayKey: String = ""
    )

    data class SessionGuardSnapshot(
        val firstSetElapsedMs: Long = 0L,
        val lastVerifiedSetElapsedMs: Long = 0L,
        val bypassesUsed: Int = 0
    )

    companion object {
        const val DEFAULT_INITIAL_BOND_SCORE = 0.16f
        private const val PREFS_NAME = "ironpulse_ui_prefs_v1"
        private const val KEY_LANG = "lang"
        private const val KEY_CLOCK_FORMAT = "clock_format"
        private const val KEY_CLOCK_STYLE = "clock_style"
        private const val KEY_CLOCK_ANIMATION = "clock_animation"
        private const val KEY_TODAY_THEME_MODE = "today_theme_mode"
        private const val KEY_UI_THEME = "ui_theme"
        private const val KEY_STUDIO_SLATE_DARK_MODE = "studio_slate_dark_mode"
        private const val KEY_APP_ICON_STYLE = "app_icon_style"
        private const val KEY_WORKOUT_CTA_THEME = "workout_cta_theme"
        private const val KEY_WORKOUT_CTA_VARIANT = "workout_cta_variant"
        private const val KEY_THEME_ANIMATION_STYLE = "theme_animation_style"
        private const val KEY_ACCENT_COLOR = "accent_color"
        private const val KEY_MATERIAL_TINT = "material_tint"
        private const val KEY_HAS_EXPLICIT_ACCENT = "has_explicit_accent"
        private const val KEY_HAPTICS = "haptics_enabled"
        private const val KEY_MASCOT_VOICE = "mascot_voice_enabled"
        private const val KEY_MASCOT_PERSONALITY = "mascot_personality"
        private const val KEY_PERF_NO_ANIM = "perf_no_anim"
        private const val KEY_PERF_NO_GLOW = "perf_no_glow"
        private const val KEY_PERF_STATIC_MASCOT = "perf_static_mascot"
        private const val KEY_ORB_SIDE_RIGHT = "floating_orb_side_right"
        private const val KEY_ORB_Y_RATIO = "floating_orb_y_ratio"
        private const val KEY_WORKOUT_FOCUS_HUD = "workout_focus_hud"
        private const val KEY_KEEP_SCREEN_ON_WORKOUT = "keep_screen_on_workout"
        private const val KEY_ALLOW_WORKOUT_REP_TIME_EDIT = "allow_workout_rep_time_edit"
        private const val KEY_STORAGE_MODE = "storage_mode"
        private const val KEY_BARBELL_BAR_KG = "barbell_bar_kg"
        private const val KEY_BARBELL_PLATES_CSV = "barbell_plates_csv"
        private const val KEY_UPDATE_REPO_SLUG = "update_repo_slug"
        private const val KEY_AUTO_CHECK_UPDATES = "auto_check_updates"
        private const val KEY_LAST_UPDATE_CHECK_MS = "last_update_check_ms"
        private const val KEY_SKIPPED_UPDATE_TAG = "skipped_update_tag"
        private const val KEY_FAVORITE_EXERCISES = "favorite_exercise_names"
    }
}
