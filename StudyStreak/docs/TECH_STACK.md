# StudyStreak — Tech Stack & Tooling

A complete reference of every language, framework, library, tool, file
format and pattern used to build this app — useful when describing it
in a CV bullet, in an interview, or when handing it to another
engineer.

---

## At-a-glance summary

| | |
|--|--|
| **Language**            | Java 17 |
| **Platform**            | Android 7.0+ (API 24) → Android 14 (API 34) |
| **UI toolkit**          | Android Views (XML layouts + ViewBinding) |
| **Design system**       | Material 3 (Material You) |
| **Architecture pattern**| Single-Activity + MVVM + Repository |
| **State**               | AndroidX `LiveData`, `MutableLiveData`, `MediatorLiveData` |
| **Persistence**         | Room (SQLite) — fully on-device |
| **Background work**     | WorkManager periodic workers |
| **Navigation**          | Navigation Component (single nav graph) |
| **Charts**              | MPAndroidChart |
| **Animations**          | View animations (XML) + `androidx.dynamicanimation` springs |
| **Build system**        | Gradle 8.2 + Android Gradle Plugin 8.2.2 |
| **Tests**               | JUnit 4 (pure-JVM unit tests) |
| **Network / cloud**     | **None** — fully offline |
| **Source size**         | 37 Java files (~2,600 LOC) + 2 test files (~160 LOC) |

---

## 1. Language & runtime

### 1.1 Java 17

The whole app is written in Java 17. Why Java rather than Kotlin?

- It demonstrates fluency with classic AndroidX idioms — anonymous
  inner classes for callbacks, `@NonNull` / `@Nullable` annotations,
  builder patterns, the `OneShotEvent` LiveData wrapper for
  consume-once semantics, etc.
- It compiles cleanly under any modern JDK with no Kotlin runtime
  bloat in the APK.
- A future Kotlin + Coroutines + Compose port is a focused one-week
  refactor — the architecture (MVVM + Repository) maps 1-to-1.

`compileOptions { sourceCompatibility / targetCompatibility VERSION_17 }`
in `app/build.gradle` is what pins the language level.

### 1.2 JVM target on Android

Source is Java 17 but Android's runtime uses ART, not the JVM. The
Android Gradle Plugin desugars Java 17 features down to a form ART can
execute. No special configuration needed beyond `compileSdk 34` and
the Java 17 source/target setting.

---

## 2. Android SDK surface

### 2.1 Min / target SDK

```gradle
defaultConfig {
    minSdk 24       // Android 7.0 — covers ~99% of active devices
    targetSdk 34    // Android 14 — required for Play Store uploads in 2024+
    compileSdk 34   // compile against the 34 surface
}
```

`minSdk 24` was deliberate so the liquid-glass UI works on a
realistically wide install base.

### 2.2 AndroidX (Jetpack) libraries

| Library | Role |
|--------|------|
| `androidx.appcompat:appcompat:1.6.1` | `AppCompatActivity` base, theme attribute back-port |
| `androidx.core:core:1.12.0` | `WindowCompat`, `ViewCompat`, `NotificationCompat` |
| `androidx.fragment:fragment:1.6.2` | Fragment lifecycle |
| `androidx.activity:activity:1.8.2` | `ActivityResultContracts` for the runtime notification permission |
| `androidx.recyclerview:recyclerview:1.3.2` | The Home + Reviews list |
| `androidx.cardview:cardview:1.0.0` | Card surface base |
| `androidx.constraintlayout:constraintlayout:2.1.4` | Most layout files |
| `androidx.lifecycle:lifecycle-viewmodel:2.7.0` | `ViewModel` base class |
| `androidx.lifecycle:lifecycle-livedata:2.7.0` | `LiveData`, `MutableLiveData`, `MediatorLiveData`, `Transformations` |
| `androidx.lifecycle:lifecycle-runtime:2.7.0` | Lifecycle-aware observation |
| `androidx.navigation:navigation-fragment:2.7.7` | Single nav graph + `NavHostFragment` |
| `androidx.navigation:navigation-ui:2.7.7` | Bottom-nav binding via `NavigationUI.setupWithNavController` |
| `androidx.dynamicanimation:dynamicanimation:1.0.0` | Spring physics for tap feedback |
| `androidx.room:room-runtime:2.6.1` | SQLite ORM, `@Dao`, `@Entity`, type converters |
| `androidx.room:room-compiler:2.6.1` (annotationProcessor) | Compile-time SQL verification |
| `androidx.work:work-runtime:2.9.0` | Periodic reminders |

### 2.3 Material 3

`com.google.android.material:material:1.11.0` provides:

- Theme: `Theme.Material3.DayNight.NoActionBar` (the parent of
  `Theme.StudyStreak`)
- Components: `MaterialCardView`, `MaterialButton`, `MaterialSwitch`,
  `MaterialAlertDialogBuilder`, `MaterialToolbar`, `Slider`, `Chip` /
  `ChipGroup`, `TextInputLayout` / `TextInputEditText`,
  `BottomNavigationView`, `Snackbar`, `ExtendedFloatingActionButton`

### 2.4 Third-party (single dependency)

`com.github.PhilJay:MPAndroidChart:v3.1.0` (via JitPack) — provides the
`PieChart` and `BarChart` on the Stats screen.

---

## 3. Architecture & patterns

### 3.1 Architecture pattern: Single-Activity + MVVM + Repository

```
View (Fragment) ── observes ──> ViewModel (LiveData) ── calls ──> Repository ── reads/writes ──> DAO ──> Room (SQLite)
                                                          │
                                                          └── reads/writes ──> SettingsRepository ──> SharedPreferences
```

- One Activity (`MainActivity`) hosts a `NavHostFragment`. Every
  screen is a `Fragment`.
- Each fragment has a single ViewModel constructed by a shared
  `ViewModelFactory`.
- ViewModels never touch Android framework types beyond LiveData.
- Repositories own their own background `ExecutorService` so writes
  never block the UI thread.

### 3.2 Patterns used

| Pattern | Where |
|---------|-------|
| **MVVM** | every screen |
| **Repository** | `ProblemRepository`, `SettingsRepository` |
| **Single source of truth** | the Room DB; repositories expose `LiveData` for reactive UI |
| **Dependency injection (manual)** | `StudyStreakApp` builds the dependencies; `ViewModelFactory` injects them |
| **Observer (LiveData)** | every reactive UI binding |
| **DAO (Data Access Object)** | `ProblemDao`, `AttemptDao` |
| **Adapter (`ListAdapter`)** | `ProblemAdapter`, `ReviewProblemAdapter` |
| **DiffUtil.ItemCallback** | both adapters use it for diffing list updates |
| **One-shot event** | `AddProblemViewModel.OneShotEvent<T>` so rotation doesn't replay the last "saved" event |
| **Strategy** | `SpacedRepetitionEngine.next(...)` switches on `ReviewResult` |
| **Worker** | `GoalReminderWorker extends androidx.work.Worker` |
| **Builder** | `NotificationCompat.Builder`, `PeriodicWorkRequest.Builder`, `MaterialAlertDialogBuilder` |
| **Type converter** | `data.db.Converters` — enum to string for Room |
| **Foreign key cascade** | `attempts.problemId` -> `problems.id` with `onDelete = CASCADE` |
| **ViewBinding** | every layout, no `findViewById` calls anywhere |

---

## 4. Persistence

### 4.1 Room (SQLite)

- **Database name:** `studystreak.db`
- **Version:** 1
- **Strategy:** `fallbackToDestructiveMigration()` for now (acceptable
  on a single-user offline app; would be replaced by a proper
  `Migration` chain in a multi-user product)
- **Threading:** every write dispatches to a single-threaded
  `ExecutorService`, satisfying Room's main-thread-prohibition.

### 4.2 Tables (schema)

```
problems(
  id PK, title, url?, platform (enum), difficulty (enum),
  topic, companyTags?, notes?,
  firstSolvedAt, lastReviewedAt, nextReviewAt,    -- epoch millis
  easeFactor (default 2.5), intervalDays (default 1),
  consecutiveCorrect, totalAttempts
)

attempts(
  id PK, problemId FK -> problems.id ON DELETE CASCADE,
  attemptedAt indexed,
  result (enum), timeTakenSeconds
)
```

Indexes on `attempts.problemId` and `attempts.attemptedAt` keep the
streak / activity queries O(log n).

### 4.3 SharedPreferences

`SettingsRepository` uses a single named pref file
(`studystreak.settings`) for:
- `daily_goal` (int, 0 = off)
- `reminder_morning_enabled` (bool, default true)
- `reminder_evening_enabled` (bool, default true)

Each setter posts the new value into a `MutableLiveData` so the UI
reacts immediately without needing to re-read from disk.

---

## 5. UI / UX layer

### 5.1 Layouts (XML)

9 layout files — `activity_main`, `fragment_home`, `fragment_reviews`,
`fragment_add_problem`, `fragment_problem_detail`, `fragment_stats`,
`fragment_settings`, `item_problem`, `item_review_problem`.

Layout containers used: `CoordinatorLayout`, `LinearLayout`,
`FrameLayout`, `ConstraintLayout`, `GridLayout`, `NestedScrollView`,
`RecyclerView`.

### 5.2 ViewBinding

Enabled via `buildFeatures { viewBinding true }`. Every fragment
inflates a typed binding (e.g. `FragmentHomeBinding`) — zero
`findViewById` calls in the codebase.

### 5.3 Navigation Component

A single `nav_graph.xml` declares 6 destinations:
`homeFragment`, `reviewsFragment`, `statsFragment`, `addProblemFragment`,
`problemDetailFragment`, `settingsFragment`.

All transitions use named animation resources from `res/anim/`
(`slide_in_right`, `slide_out_left`, etc.).

### 5.4 Theming

| File | Purpose |
|------|---------|
| `values/themes.xml` | Light theme + custom component styles (`Widget.StudyStreak.Card.Glass`, `Widget.StudyStreak.TextInputLayout.Glass`, ...) |
| `values-night/themes.xml` | Dark mode overrides |
| `values/colors.xml` | Brand colors + aurora palette + glass tokens (light) |
| `values-night/colors.xml` | Glass + aurora tokens for dark mode |

The theme uses `Theme.Material3.DayNight.NoActionBar` so the system
toggle automatically swaps light <-> dark.

### 5.5 Drawables (vector + shape XML)

- **Adaptive launcher icons** in `mipmap-anydpi*/`
- **Vector icons** for navigation and actions (`ic_home`, `ic_reviews`,
  `ic_stats`, `ic_settings`, `ic_back`, `ic_delete`, `ic_edit`,
  `ic_add`, `ic_target`, `ic_search`, `ic_clock`, `ic_link`,
  `ic_notification`, `ic_app_logo`)
- **Gradient drawables** for the hero headers (`bg_hero_gradient*.xml`,
  `bg_app_aurora.xml`, `bg_splash.xml`)
- **Shape drawables** for glass surfaces (`bg_glass_card.xml`,
  `bg_glass_pill.xml`, `bg_glass_field.xml`, `bg_streak_chip.xml`,
  `bg_bottom_nav_glass.xml`, `bg_glass_button_primary.xml`)

### 5.6 Animations

- **9 view animations** in `res/anim/` — slides for fragment
  transitions, scale-in/out for cards, a "spring pop" and "glass fade"
  for hero entries.
- **Spring physics** via `androidx.dynamicanimation` —
  `ViewAnimations.attachSpringPress` makes any tappable card scale to
  0.96 on press and bounce back via `SpringAnimation` +
  `SpringForce.STIFFNESS_MEDIUM` + `DAMPING_RATIO_MEDIUM_BOUNCY`.
- **Stagger fade-in** — `ViewAnimations.staggerFadeIn` animates a
  column of cards with a 24dp Y-offset and 320ms duration, staggered
  by index.
- **Object animator** — slow scale loop on the streak emoji so the
  hero feels alive (`HomeFragment.startStreakBreathing`).

### 5.7 Edge-to-edge

`WindowCompat.setDecorFitsSystemWindows(window, false)` puts content
under the status / navigation bars. Manual `OnApplyWindowInsetsListener`
on the FAB and the floating bottom nav lifts them above the gesture
inset on phones with on-screen navigation.

### 5.8 Accessibility & polish

- Every icon button has `contentDescription`.
- Material widgets respect font scaling and color-contrast settings.
- Snackbar instead of Toast for confirmations — sits above the bottom
  nav and respects insets.
- Light status-bar icons enabled (`windowLightStatusBar = true`) so
  black icons read against the pale aurora.

---

## 6. Background work

### 6.1 WorkManager

Two periodic workers, each running once every 24 hours:

```
GoalReminderWorker (slot=morning, 09:00 local)
GoalReminderWorker (slot=evening, 20:00 local)
```

Scheduled via `enqueueUniquePeriodicWork(name, UPDATE, request)` so:
- restarting the app or rebooting the phone doesn't duplicate them
- the schedule survives Doze
- the system picks the actual delivery moment based on battery state

### 6.2 NotificationCompat

`NotificationHelper` wraps four notification flavours:
- review reminder
- morning goal nudge (with optional "X reviews due" rider)
- evening goal "still time" nudge
- "goal hit" celebration

A single `NotificationChannel` (id `studystreak.reviews`) is created
lazily. `PendingIntent` flags use `FLAG_IMMUTABLE` on Android 6.0+.

### 6.3 Runtime permission

Android 13+ requires the `POST_NOTIFICATIONS` runtime permission. It's
requested once from `MainActivity.onCreate` via
`ActivityResultContracts.RequestPermission`. If the user denies, the
notifications silently no-op.

---

## 7. Domain layer (pure Java)

Two classes have *zero* Android dependencies and run on any JVM:

### 7.1 `SpacedRepetitionEngine`

A tuned SM-2 (SuperMemo 2) variant. See `PROJECT_REPORT.md` Section 5
for the algorithm specifics. Key data: `Schedule(easeFactor,
intervalDays, nextReviewAt, consecutiveCorrect)`. Two static entry
points: `initial(now)` and `next(problem, result, now)`.

### 7.2 `StreakCalculator`

Computes current and longest streak from a list of *day buckets*
(`floor(epochMillis / 86_400_000)`). Pure set-based math, O(n) over
the active-day set.

Both classes are unit-tested under `app/src/test/java/`.

---

## 8. Testing

### 8.1 Unit tests

| File | Tests |
|------|-------|
| `SpacedRepetitionEngineTest.java` | 6 tests — initial schedule, easy/hard/failed transitions, ease floor, interval cap |
| `StreakCalculatorTest.java`       | 6 tests — empty, today only, three-in-a-row, yesterday-only, breaks, longest across runs |

Framework: **JUnit 4** (`junit:junit:4.13.2`). Pure JVM — full suite
runs in <1 second with `./gradlew test`.

### 8.2 What's *not* tested today (and why)

- Fragments (would need Robolectric or Espresso instrumented tests)
- Room queries (would need an in-memory DB test)
- WorkManager scheduling (would need WorkManager testing utils)

These are listed in the "next steps" backlog. The deliberate choice
was: **test the parts where bugs are most expensive** (the SR algorithm
and the streak math) and let the framework integrations be exercised
manually.

---

## 9. Build system

### 9.1 Gradle wrapper

Committed: `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`,
`gradle/wrapper/gradle-wrapper.properties`. Version pinned to
**Gradle 8.2** with `validateDistributionUrl=true` for security.

### 9.2 Android Gradle Plugin

`com.android.application:8.2.2` (declared in the root `build.gradle`,
applied by `:app`).

### 9.3 Repositories

Declared in `settings.gradle` under
`dependencyResolutionManagement(repositoriesMode FAIL_ON_PROJECT_REPOS)`:
- `google()` — Android & Jetpack libraries
- `mavenCentral()` — Material, JUnit
- `https://jitpack.io` — only for MPAndroidChart

### 9.4 Build features enabled

- `viewBinding true` — typed binding classes per layout
- `buildConfig true` — generated `BuildConfig` per module

### 9.5 ProGuard

`proguard-android-optimize.txt` plus an empty `proguard-rules.pro`
(no app-specific keep rules needed because the only reflective
surface — Room DAOs — is handled by Room's own consumer rules).

`minifyEnabled false` for the release type today; flipping it on is a
one-line change once you wire a signing config.

### 9.6 Properties

`gradle.properties` enables:
- `android.useAndroidX=true`
- `android.nonTransitiveRClass=true` (smaller R class per module)
- `org.gradle.parallel=true`
- `org.gradle.caching=true`

---

## 10. Project layout

```
StudyStreak/
├── README.md
├── docs/
│   ├── PROJECT_REPORT.md   <- deep architecture write-up
│   ├── TECH_STACK.md       <- this file
│   └── USER_GUIDE.md       <- user-facing walkthrough
├── build.gradle, settings.gradle, gradle.properties
├── gradlew, gradlew.bat, gradle/wrapper/...
└── app/
    ├── build.gradle
    ├── proguard-rules.pro
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── java/com/studystreak/app/
        │   │   ├── StudyStreakApp.java
        │   │   ├── data/{db,entity,repository,settings}/
        │   │   ├── domain/         (SpacedRepetitionEngine, StreakCalculator)
        │   │   ├── notification/   (Scheduler, Worker, Helper)
        │   │   ├── ui/{home,reviews,add,detail,stats,settings,common}/
        │   │   └── util/           (DateUtils, ViewAnimations)
        │   └── res/
        │       ├── anim/, color/, drawable/, layout/, menu/,
        │       ├── mipmap-*/, navigation/,
        │       └── values/, values-night/
        └── test/
            └── java/com/studystreak/app/domain/
                ├── SpacedRepetitionEngineTest.java
                └── StreakCalculatorTest.java
```

---

## 11. Tools & ecosystem (recommended local setup)

These aren't *checked into* the repo but are what the project is
designed to be built with.

| Tool | Version | Purpose |
|------|---------|---------|
| **JDK** | 17 (Temurin / Zulu / OpenJDK) | Compile Java 17 source |
| **Android SDK** | API 34 (`platforms;android-34`, `build-tools;34.0.0`) | Compile + dex |
| **Android Studio** | Hedgehog (2023.1) or newer | Recommended IDE; has full Gradle / Layout Editor / Logcat support |
| **Git** | any modern version | Version control |
| **adb** (ships with the SDK) | — | Install / debug on device |
| **An Android device or emulator** | API 24+ | Run the app |

The Gradle wrapper makes Gradle itself zero-install — `./gradlew` does
everything.

---

## 12. The five-line "what is this" pitch

> **StudyStreak** is a native Android (Java 17, Material 3) DSA-practice
> tracker that uses a tuned SM-2 spaced-repetition engine to schedule
> problem reviews. Built with single-Activity MVVM + LiveData, Room for
> persistence, WorkManager for notifications, MPAndroidChart for stats,
> and a custom liquid-glass UI. Fully offline, no accounts, no third-
> party SDKs phoning home. ~2,600 LOC, 12 unit tests, builds with one
> Gradle command.
