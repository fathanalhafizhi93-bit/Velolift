<div align="center">

<img src="docs/images/velolift-hero-banner.png" alt="Velolift Hero Banner — Athletic Gym Companion, Progress Analytics, On-Device Pulse Mascot & 3D Medals" width="100%" />

# Velolift

**Precision Android Gym Companion with Strength & Muscle Analytics, On-Device Pulse Companion, Exact Alarms & 3D Consistency Medals**

[![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B%20(API%2024--36)-7C3AED?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)
[![Version](https://img.shields.io/badge/Version-1.0.8%20(code%2011)-A3E635?style=flat-square)](#local-build-testing--cicd)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202025.05.00-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Firebase](https://img.shields.io/badge/Firebase-Auth%20%2B%20Firestore-FFCA28?style=flat-square&logo=firebase&logoColor=black)](https://firebase.google.com)

*Concept by **fathan.** · Engineered with **Kotlin & Jetpack Compose***

</div>

---

**Velolift** is a native Kotlin and Jetpack Compose gym companion engineered for lifters who want crisp athletic telemetry without cloud bloat. It combines a phase-aware **Today** dashboard, exact workout alarms, a focused **Gym Focus HUD** with celebration feedback and a **Barbell Plate & 1RM Calculator**, dedicated **History & Stats** analytics (**PR Hall of Fame**, **Muscle Heatmap**, **Body & Weight Tracker**, and on-device **Pulse AI Coach** summary), an intelligent **100% on-device Pulse mascot brain (`PulseMindEngine`)**, **anti-cheat 3D monthly consistency medals**, a **327-exercise bilingual anatomy library**, **4 visual themes & 5 dynamic launcher icons**, and **local-first storage with JSON backup/merge and optional Firebase Cloud Firestore sync**.

---

## Table of Contents

- [Core Features](#core-features)
- [4 Themes, 5 Dynamic Launcher Icons & Typography](#4-themes-5-dynamic-launcher-icons--typography)
- [System Architecture & Data Flow](#system-architecture--data-flow)
- [Tech Stack & Dependencies](#tech-stack--dependencies)
- [Android Permissions & Zero-Trust Cloud Security](#android-permissions--zero-trust-cloud-security)
- [Local Build, Testing & CI/CD](#local-build-testing--cicd)

---

## Core Features

### 1. Phase-Aware Today Dashboard & Exact Workout Alarms
- **Time-of-Day Phase Engine:** Automatically shifts ambient backdrop gradients, status pills, and Pulse's posture across **Morning**, **Afternoon**, and **Night** phases.
- **Crisp Telemetry Hero Card:** Surfaces your next scheduled workout alarm, live completed-set counts, lifted tonnage (or timed duration), and completion percentage in animated tabular numerals (`AnimatedMetricText`).
- **Exact Alarm Scheduling (`AlarmManager`):** Schedules precise `SCHEDULE_EXACT_ALARM` wakeups paired with a lock-screen capable `AlarmRingActivity`, boot/timezone rescheduling (`BootCompletedReceiver`), configurable snooze intervals, **5 native PCM synthesized ringtones** (`NativeAudioEngine`), and custom audio file selection.

### 2. Focused Gym HUD, Barbell Plate Calculator & Celebrations
- **Gym Focus HUD (`GymFocusHudStage` & `WorkoutScreen`):** Spacious, high-legibility gym-floor cockpit supporting weighted reps, bodyweight reps, countdown timers, count-up stopwatches, set-selector pills, giant steppers with direct input, live session progress ring, and tactile haptics (`HapticFeedbackHelper`).
- **Celebration Overlays (`WorkoutCelebrationOverlay`):** Animated set-completion, new PR, and full-session completion bursts with spring-physics badges and confetti/particle accents.
- **Barbell Plate Loader & Blended 1RM Estimator (`BarbellPlateCalculator`):** Visual per-side plate breakdown (supports `20/15/10 kg` bars and `25` down to `1.25 kg` plates) paired with blended Epley/Brzycki 1RM estimates, training percentage zones, and one-tap set application.
- **On-Device Load Progression Advice (`PulseLoadSuggestionPill`):** Context-aware weight/rep progression and deload suggestions directly inside the active set card based on recent session history.
- **Background Rest Timer (`RestTimerService`):** Runs a `specialUse` foreground service notification between sets with configurable quick presets (`45s`–`120s` + movement default), circular HUD countdown ring, and dedicated rest chimes.

### 3. Dedicated Stats, Strength Charts, Muscle Heatmap & Body Tracker
Available inside the **Stats** tab (`Charts & PR` · `Muscle` · `Body`) with `7D`, `30D`, `90D`, and `ALL` time windows, alongside the **History** tab calendar and monthly medal showcase:
- **Pulse AI Coach Summary (`PulseCoachEngine`):** Concise on-device coaching overview displaying your `0–100` momentum score, primary training headline/insight, 30-day sessions, Push/Pull ratio, 1RM-to-bodyweight ratio, and plateau alerts.
- **Training Volume Trend:** Interactive Canvas bar chart with dashed average-session reference line, period-over-period delta badge, and tap-to-inspect session tonnage breakdown.
- **Per-Exercise Strength Progression:** Select any logged movement to plot **Epley Estimated 1RM** (`weight × (1 + reps / 30)`), **Peak Load**, bodyweight reps, or timed duration over time, complete with interactive point scrubbing and recent session logs.
- **Searchable PR Hall of Fame:** Aggregates all-time Peak Load, Est. 1RM, Best Session Volume, Best Reps, and Best Duration per exercise with muscle-group filter chips and `New` indicators for breakthroughs within the last 7 days.
- **Dual Muscle Activity Heatmap & Balance Alerts:** Interactive front/back anatomical heatmap (`MuscleHeatmapDualDiagram`) paired with **Push vs. Pull** and **Upper vs. Lower** balance bars plus undertrained-muscle callouts.
- **Body & Weight Tracker (`BodyMetricsEvaluator`):** Log Weight, Waist, Chest, Arm, Thigh, and Body Fat % with EMA trendlines, period delta, and automatic BMI classification.

### 4. Pulse Mascot Companion: On-Device `PulseMindEngine` & 2.5D Orb
- **100% Local Reasoning Engine (`PulseMindEngine`):** Runs deterministically on-device with zero cloud LLM latency or API keys.
- **Persistent Relationship Progression (`BondStage`):** Interactions, clean workout set completions, and PRs gradually build a persisted bond score through **`STRANGER` → `ACQUAINTANCE` → `PARTNER` → `BONDED`**, unlocking warmer dialogue and deeper trust.
- **Graded Annoyance & Sulking Cooldowns:** Rapidly poking the orb escalates Pulse's mood from calm through **`ANNOYED` → `GRUMPY` → `SULKING`** with a 6-second cooldown (`SULKING_DURATION_MS`) before settling back down, or immediately softening when you log real workout sets.
- **Live Context & Sub-View Awareness:** Tracks the active tab (`Today`, `Workout`, `Schedule`, `History`, `Stats`, `Exercises`, `Settings`), sub-views (`Calendar`, `Charts & PR`, `Muscle`, `Body`), dominant/undertrained muscle groups, and newly broken PRs (`NewPrAchievement`) to surface timely insights.
- **19 Facial Expressions & 2.5D Orb Physics:** Includes `GUARDED`, `ANNOYED`, `GRUMPY`, `SULKING`, and `IMPRESSED` alongside breathing, blinking, spring-drag physics, per-letter speech fade-in (`MascotComponents`), **Partner** vs. **Coach** bilingual (`ID`/`EN`) dialogue banks, optional offline `TextToSpeech` (`MascotTtsSpeaker`), and an interactive spotlight + body onboarding wizard (`TutorialBodyWizard`).

### 5. Anti-Cheat All-3D Monthly Consistency Medals
- **Integrity-Verified Training Days (`WorkoutIntegrityEvaluator`):** Audits sessions so only real workouts count toward monthly medals (**≥ 2 distinct exercises**, **≥ 6 paced sets**, and **≥ 15 active minutes**, excluding rapid `< 20s` set spam beyond the bypass threshold):
  - **Bronze Tier:** `12` verified gym days/month
  - **Silver Tier:** `16` verified gym days/month
  - **Gold Tier:** `20` verified gym days/month
- **True Multi-Axis 3D Emblem (`ProceduralMedalEmblem`):** Extruded rim thickness, specular sheen, dynamic bevel shading, and a minted **`VL`** crest rendered with perspective `cameraDistance`, `yawDegrees`, `pitchDegrees`, and `rollDegrees`.
- **Unlock Celebration & Parabolic Flight:** Reaching a medal tier launches a 5-second showcase (`MedalUnlockCelebrationOverlay`), then flies along a curved 3D arc (`FlyingMedalOverlay`) into the History medal slot, where `Interactive3DMedalEmblem` supports touch-drag orbit and 360° tap spins.

### 6. 7-Day Split Planner & 327-Exercise Bilingual Anatomy Library
- **Flexible Weekly Scheduler (`ScheduleScreen`):** Configure Monday–Sunday focus titles, gym vs. rest days, per-day alarm times, ringtone overrides, swap full weekly program templates (`ScheduleProgramSwitcher`, `ProgramTemplatePresets`), or auto-generate a personalized split via `WorkoutRecommendationCalculator`.
- **327 Built-In Movements (`GymPresets` + `ExerciseLibraryExtended`):** Instant bilingual (`ID`/`EN`) search and muscle/equipment filtering across 167 core movements and 160 extended movements, complete with front/back muscle anatomy thumbnails and form notes.

### 7. Dual Storage, JSON Backup/Merge, Bilingual UI & Streamlined Settings
- **Private Local Mode or Cloud Sync (`StorageMode`):** Run completely offline on-device via `LocalGymCacheStore` (`StorageMode.LOCAL`), or link Google Sign-In (`CredentialManager` + Firebase Auth) anytime for real-time `FirestoreGymRepository` sync with automatic offline write queuing.
- **Full JSON Backup & Smart Merge (`VeloliftBackupCodec`):** Export all workout logs, schedules, saved custom programs, preferences, body profile, and body metrics to a portable JSON backup and import with preview + non-destructive merge.
- **Streamlined Settings Hub (`SettingsScreen`):** Clean Overview Hero and 3 structured groups (**Account & Look**, **Training & Experience**, **System & Info**) covering Profile, Themes & App Icons, Mascot/Performance Configuration, Alarms, Language (`ID`/`EN`), Clock Format (`24H`/`12H`), Backup/Restore, and About.
- **Low-End Performance Presets (`PerformancePreferences`):** Choose **Balanced**, **Battery Saver**, or **Ultra Light** (`noAnimations`, `noAmbientGlow`, `staticMascot`) for smooth frame pacing on budget devices.

---

## 4 Themes, 5 Dynamic Launcher Icons & Typography

Every chrome bar, card container, vector icon pack (`ThemeIcons.kt`), wordmark (`ThemeLogos.kt`), and Pulse palette adapts dynamically to the selected `UiTheme`:

| Theme (`UiTheme`) | Tier | Aesthetic & Palette Signature | Bundled Typography Pack (`ThemeTypography.kt`) |
| :--- | :--- | :--- | :--- |
| **Obsidian OLED** | Standard | Pure `#000000` OLED canvas with micro-dot stealth matrix, sharp reticles & customizable neon/custom accent | **Display:** Sora · **Body:** Space Grotesk · **Telemetry:** JetBrains Mono |
| **Tonal Velvet** | Standard | Adaptive soft tonal surfaces, rounded pill geometry, custom accent & optional surface tint pairing | **Display / Body:** Plus Jakarta Sans · **Telemetry:** JetBrains Mono |
| **Sky Glass** | Exclusive | Glossy translucent glass panels across bright sky-aqua Day and soft twilight Night phases with specular bevels | **Display / Body:** Nunito Sans · **Telemetry:** JetBrains Mono |
| **Dusk Pastel** | Exclusive | Soft coral and seafoam dusk pastel gradient with calm horizon palm silhouettes | **Display:** Oswald · **Body:** Outfit · **Telemetry:** JetBrains Mono |

- **5 Synchronized App Icon Styles (`AppIconStyle` & `LauncherIconManager`):** Switch between **Obsidian OLED**, **Tonal Velvet**, **Sky Glass**, **Dusk Pastel**, and **Classic Volt** to update both the Android home-screen launcher alias and in-app brand emblems (`UnifiedAppLogoCanvas`).
- **Motion Presets (`ThemeAnimationStyle`):** **`Silk Glide`** (balanced horizontal transitions with low overdraw) and **`Elastic Pop`** (vertical spring-damped motion).
- **Accent Customization:** Choose curated color pairs (`ColorPairTemplatesCard`) or pick custom accent/tint hexes in `VisualColorPickerDialog` on **Obsidian OLED** and **Tonal Velvet** (`Sky Glass` and `Dusk Pastel` preserve their signature locked palettes).

---

## System Architecture & Data Flow

### Offline-First MVVM Architecture
Velolift is driven by a single source of truth `StateFlow<IronPulseUiState>` inside `GymViewModel`:

```text
+-----------------------------------------------------------------------------+
|                         Jetpack Compose UI Layer                            |
|   Today · Workout (GymFocusHUD + Plate/1RM Sheet) · Schedule · History      |
|   Stats (Pulse Coach / Charts & PR / Muscle / Body) · Exercises (327 Lib)   |
|   Settings (6 Focused Sub-Screens) · 3D Medals · Pulse Orb                  |
+--------------------------------------+--------------------------------------+
                                       | collects StateFlow & dispatches intents
                                       v
+-----------------------------------------------------------------------------+
|                        ViewModel Layer (GymViewModel)                       |
|   Auth & StorageMode Gate · Theme/Font/Icon Tokens · WorkoutIntegrityEval   |
|   WorkoutAnalyticsEvaluator · PulseCoachEngine · PulseMindEngine            |
|   BodyMetricsEvaluator · VeloliftBackupCodec · Alarm & Rest Timer Control   |
+-------------------+-------------------------------------+-------------------+
                    |                                     |
                    v                                     v
+---------------------------------------+ +-----------------------------------+
|         Local & System Layer          | |       Cloud Persistence Layer     |
|  LocalGymCacheStore (offline cache +  | |  Jetpack CredentialManager        |
|   pending sync queue replay)          | |  (GetSignInWithGoogleOption)      |
|  PreferencesStore (prefs & Pulse bio) | |  -> Firebase Auth                 |
|  ScheduleProfileStore · IconAliases   | |  -> FirestoreGymRepository        |
|  AlarmScheduler · RestTimerService    | |  -> Zero-Trust firestore.rules    |
|  NativeAudioEngine · MascotTtsSpeaker | |                                   |
+---------------------------------------+ +-----------------------------------+
```

### Live Analytics, Coaching & On-Device Pulse Feedback Loop

```text
  [Workout Set Completed] ──> WorkoutIntegrityEvaluator (anti-cheat >=20s pacing)
           │                          │
           │                          ├─> MonthlyMedalEvaluator ──> 3D Medal Unlock Flight
           │                          │
           ▼                          ▼
  Analytics & Coach Engines    PulseMindEngine (100% On-Device)
   ├─ Volume Trend & Delta      ├─ Updates PulseBioState (BondStage / Annoyance / Sulking)
   ├─ Est. 1RM & Peak Load      ├─ Inspects Active Tab + Sub-View + NewPrAchievement
   ├─ PR Hall & Muscle Heat     └─ Emits Bilingual Dialogue + 19 Facial Expressions
   ├─ Body EMA & BMI Trend            │
   └─ PulseCoachEngine Summary        ▼
                          [Mascot Speech & MascotTtsSpeaker]
```

---

## Tech Stack & Dependencies

| Layer | Technology / Library | Version |
| :--- | :--- | :--- |
| **Language** | Kotlin | `2.2.10` |
| **Build System** | Android Gradle Plugin (`AGP`) · Gradle | `9.1.1` · `9.3.1` (`JDK 21`) |
| **Android SDK** | `minSdk 24` / `compileSdk 36` / `targetSdk 36` | Android 7.0 – 16 |
| **UI Toolkit** | Jetpack Compose (`compose-bom`), Material 3, Material Icons Extended | `2025.05.00` |
| **Navigation & Lifecycle** | Navigation Compose (`2.8.9`), Lifecycle Runtime/Compose/ViewModel (`2.8.7`), Core SplashScreen (`1.2.0`) | `2.8.x` / `1.2.0` |
| **Concurrency** | Kotlinx Coroutines Android & Play Services | `1.9.0` |
| **Auth & Cloud Sync** | Firebase BOM (`34.1.0`: Auth + Firestore), Jetpack Credentials (`1.5.0`), Google ID (`1.1.1`) | `34.1.0` / `1.5.0` |
| **Runtime Optimization** | `androidx.profileinstaller` Baseline Profile | `1.4.1` |
| **Testing** | JUnit (`4.13.2`), Robolectric (`4.16.1`), AndroidX Test Core (`1.6.1`), Compose UI Test JUnit4 | Local JVM Suite |

---

## Android Permissions & Zero-Trust Cloud Security

### Declared Permissions (`AndroidManifest.xml`)
| Permission | Purpose |
| :--- | :--- |
| `INTERNET`, `ACCESS_NETWORK_STATE` | Firebase Authentication and optional Cloud Firestore synchronization |
| `SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`, `WAKE_LOCK` | Precise gym alarms that survive device reboots and timezone changes |
| `USE_FULL_SCREEN_INTENT`, `VIBRATE` | Lock-screen workout alarm UI (`AlarmRingActivity`) and tactile haptic cues |
| `POST_NOTIFICATIONS` | Runtime notifications for exact workout alarms and active rest countdowns |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` | Reliable between-set background rest countdown notification (`RestTimerService`) |

### Zero-Trust Firestore Security Rules (`firestore.rules`)
- **Default Deny:** Global wildcard match blocks all unauthenticated or unrecognized document paths (`allow read, write: if false`).
- **Verified Owner Isolation:** All reads and writes under `/users/{userId}`, `/schedules/{dayKey}`, `/workoutLogs/{dateKey}`, and `/ringtones/{ringtoneId}` require `request.auth.uid == userId` and `request.auth.token.email_verified == true`.
- **Strict Field Validation:** Enforces exact field allowlists (`hasAll`/`hasOnly`), bounded string/array lengths, regex-checked `dayKey` (`mon`–`sun`) and `YYYY-MM-DD` date IDs, immutable ownership/timestamp fields, and server-time bounds (`<= request.time`).

---

## Local Build, Testing & CI/CD

### Prerequisites
- **JDK 21** and **Android SDK 36** (`ANDROID_SDK_ROOT` set in environment; **do not** create or use `local.properties`).
- **Gradle 9.3.1** available as `gradle` on `PATH` (run `gradle`, not `./gradlew`).
- **Firebase Config (`app/google-services.json`):** Provide a Firebase Android configuration matching `applicationId = "com.aistudio.ironpulse.k7m2xp"` and your keystore SHA-1/SHA-256 fingerprints when using live Google Sign-In & Cloud Firestore. Local Device mode works without cloud credentials.

### Local Commands
```bash
# Run the full unit & Robolectric Compose test suite (smoke, mascot brain, analytics & UI tests)
gradle :app:testDebugUnitTest --no-daemon --console=plain

# Assemble Debug and minified Release APKs
gradle :app:assembleDebug :app:assembleRelease --no-daemon --console=plain
```

### GitHub Actions CI/CD (`.github/workflows/android-apk.yml`)
Triggered on pushes to `main`, `v*` version tags, or manual `workflow_dispatch`:
1. Configures **JDK 21**, **Android SDK 36**, and **Gradle 9.3.1** with cached Robolectric dependencies.
2. Prepares `debug.keystore` (via `DEBUG_KEYSTORE_BASE64`, repository fallback, or ephemeral `keytool` generation) and Firebase config (`GOOGLE_SERVICES_JSON` & `FIRESTORE_DATABASE_ID`, or CI fallback resources for headless compilation/testing).
3. Executes `gradle :app:testDebugUnitTest` and builds both `:app:assembleDebug` and `:app:assembleRelease`.
4. Uploads `ironpulse-release-apk`, `ironpulse-debug-apk`, and `unit-test-reports` artifacts, and automatically creates GitHub Releases on `v*` tags.
