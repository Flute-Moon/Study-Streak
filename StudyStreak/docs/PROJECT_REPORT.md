# StudyStreak — Project Report

**A native Android app that helps DSA learners remember the problems they've
solved by scheduling reviews with a spaced-repetition engine.**

| | |
|--|--|
| Platform | Android 7.0+ (API 24+), tested on API 34 |
| Language | Java 17 |
| UI toolkit | AndroidX + Material 3 + ViewBinding |
| Architecture | Single-Activity, MVVM, LiveData |
| Persistence | Room (SQLite) — 100% on-device |
| Build system | Gradle 8.2, Android Gradle Plugin 8.2.2 |
| Network | **None.** Fully offline, no accounts, no API keys |
| Source size | 37 Java files, ~2,600 LOC + 161 LOC of unit tests |
| Resources | 9 layouts, 28 drawables, 9 animations, 1 nav graph, 107 strings |

---

## 1. The problem this app solves

Competitive-programming and DSA practice has a hidden tax: you solve a
hard problem on Tuesday, feel great about it, then run into the same
pattern in an interview six weeks later and blank. The technique exists
in your head, but the recall path has decayed.

The fix is **spaced repetition**, the same trick Anki uses for
vocabulary. Re-encounter the problem at lengthening intervals — 1 day,
3, 7, 17, 42, 100 — and the memory hardens. Skip a problem too long and
it falls back to "tomorrow".

StudyStreak applies that loop to coding problems. You log a problem
once, the app schedules its reviews; when a review is due you mark it
"easy / hard / failed" and the schedule adapts. Over months, you build
a personal, hand-curated review queue that's *actually* aligned with
how memory works.

## 2. Why it's a portfolio-worthy build

- **Real algorithm, not a CRUD wrapper.** The spaced-repetition core
  (`SpacedRepetitionEngine`) and streak calculator are pure-Java,
  unit-tested, and decoupled from Android.
- **Proper Android architecture.** MVVM with `ViewModel` + `LiveData`,
  single-Activity Navigation Component, ViewBinding throughout, Room
  with `TypeConverter`s + foreign-key cascades, WorkManager for
  background scheduling.
- **Polished UI.** Material 3 with a custom "liquid-glass" aesthetic —
  frosted cards over an aurora-gradient hero, spring-physics tap
  feedback, MPAndroidChart integration, full dark-mode support.
- **Privacy-respecting by design.** No network permissions, no
  analytics, no third-party SDKs reaching out — your study log never
  leaves your device.
- **Single-command build.** `./gradlew assembleDebug` produces a
  signed-debug APK on a fresh checkout. Gradle wrapper is committed.

## 3. Feature tour

### 3.1 Home
The landing screen. Three things matter:
- **Streak chip** — current consecutive-day streak with a subtle
  breathing animation, plus the longest streak you've ever held.
- **Two stat tiles** — problems due today (taps through to Reviews) and
  total problems ever logged.
- **Search + list** — debounced search by title or topic, with each
  problem shown as a glass card. Long-press for Edit / Delete.

### 3.2 Add / Edit a problem
A single fragment serves both flows. Inputs:
- Title (required)
- URL (optional — opens the original problem page in a browser)
- Platform — chip selector for LeetCode / GeeksforGeeks / Codeforces /
  HackerRank / CodeChef / Other
- Difficulty — Easy / Medium / Hard
- Topic (required) — free text like "DP", "Graphs", "Sliding window"
- Companies (optional) — comma-separated tags
- Notes (optional) — your approach, edge cases, intuition

In edit mode the spaced-repetition fields (interval, ease, attempts,
first-solved date) are preserved verbatim — only user-visible metadata
changes.

### 3.3 Reviews
Shows every problem whose `nextReviewAt` has passed. Each row has three
actions:
- **Failed** — schedule resets to 1 day, ease factor decreases.
- **Hard** — interval grows by the current ease factor.
- **Easy** — ease factor grows, interval grows by the new ease.

A snackbar confirms the action and the row leaves the list as soon as
the underlying LiveData re-emits.

### 3.4 Stats
- Total / Easy / Medium / Hard counters
- Current + longest streak
- Topic breakdown — donut pie chart with the aurora palette
- 30-day daily activity — gradient-filled bar chart (MPAndroidChart)

### 3.5 Problem detail
Shows the full record plus the spaced-repetition state — current
interval, ease factor, total attempts, consecutive correct, first
solved date, last reviewed, and a relative "Due in N days" / "Overdue
N days" line. Toolbar menu has Edit and Delete with confirmation.

### 3.6 Settings
- **Daily goal** — slider 1–20 problems/day, with a master switch to
  disable the goal entirely (slider grays out when off).
- **Reminders** — independent toggles for the 9 AM "morning nudge"
  and the 8 PM "evening catch-up".
- **About** — short blurb explaining that the app runs entirely on
  device.

### 3.7 Notifications
WorkManager schedules two periodic workers, each running once per day:
- **Morning (9 AM)** — if a daily goal is set, post a goal-aware
  reminder. Otherwise post a "you have N reviews due" reminder.
- **Evening (8 PM)** — only fires if the user is *behind* on the
  daily goal. Wording is intentionally soft.

Both workers are idempotent — `enqueueUniquePeriodicWork` with
`UPDATE` policy means restarting the app or rebooting the phone won't
duplicate them.

## 4. Architecture

### 4.1 Layered design

```
┌────────────────────────────────────────────────────────────┐
│  ui (Fragments + ViewModels)                               │
│  ── one fragment per screen, ViewBinding, LiveData observers│
├────────────────────────────────────────────────────────────┤
│  domain (pure Java)                                        │
│  ── SpacedRepetitionEngine, StreakCalculator               │
├────────────────────────────────────────────────────────────┤
│  data                                                      │
│  ├ repository (ProblemRepository — single source of truth) │
│  ├ db (Room: AppDatabase, ProblemDao, AttemptDao,          │
│  │     Converters, projections)                            │
│  ├ entity (Problem, Attempt, Difficulty, Platform, ...)    │
│  └ settings (SettingsRepository — SharedPreferences)       │
├────────────────────────────────────────────────────────────┤
│  notification (WorkManager: scheduler + worker + helper)   │
│  util          (DateUtils, ViewAnimations)                 │
└────────────────────────────────────────────────────────────┘
```

`StudyStreakApp` (the `Application`) owns the long-lived dependencies —
`AppDatabase`, `ProblemRepository`, `SettingsRepository` — and a single
`ViewModelFactory` injects them into every ViewModel.

### 4.2 Why MVVM?

- **Survives configuration changes.** Rotating the screen doesn't
  reissue a Room query because the ViewModel survives.
- **Testable.** Each ViewModel takes its dependencies in the
  constructor, so a unit test can hand it a fake repository.
- **No god-Activity.** Each screen has its own VM with a small,
  focused public surface.

### 4.3 Why Single-Activity + Navigation Component?

- **Free deep linking** — every fragment is identifiable by ID and can
  receive navigation arguments (e.g. `problemId`).
- **Built-in animations** — every navigation action declares
  `enter/exit/popEnter/popExit` animations once, and Navigation handles
  the rest.
- **Bottom-nav integration** — `NavigationUI.setupWithNavController`
  takes care of selecting the right tab and clearing back stacks.

## 5. The spaced-repetition algorithm

`SpacedRepetitionEngine` is a tuned variant of SM-2 (the SuperMemo 2
algorithm Anki popularized). Each `Problem` carries two scheduling
fields:

- `easeFactor` — starts at 2.5, floor 1.3
- `intervalDays` — starts at 1

After every review:

| Result | Ease change | Interval change | Streak |
|--------|-------------|-----------------|--------|
| `SOLVED_EASILY`      | `ease += 0.15` | `interval *= ease` | `+1` |
| `SOLVED_WITH_EFFORT` | unchanged      | `interval *= ease` | `+1` |
| `FAILED`             | `ease -= 0.20` (floor 1.3) | reset to 1 | `0` |

The interval is capped at **180 days** to stop reviews drifting years
into the future. The next-review timestamp is `now + intervalDays * 86_400_000` ms.

Walked example with the default ease 2.5:

```
Day 0:  log it     -> interval=1,  next review tomorrow
Day 1:  hard       -> interval=3,  ease 2.50, next review day 4
Day 4:  hard       -> interval=8,  ease 2.50, next review day 12
Day 12: easy       -> interval=21, ease 2.65, next review day 33
Day 33: easy       -> interval=58, ease 2.80, next review day 91
Day 91: easy       -> interval=180 (cap), ease 2.95, next review day 271
```

A failure anywhere in the chain snaps interval back to 1. The math is
exercised by `SpacedRepetitionEngineTest` — see §10.

## 6. Streak calculation

`StreakCalculator` operates on a flat list of *day buckets* — each
bucket is `floor(epochMillis / 86_400_000)`, i.e. an integer day index
since the Unix epoch. Working in day buckets sidesteps every timezone
edge case.

- **Current streak** — walk back from today (or yesterday, if today is
  empty so the streak doesn't snap mid-evening) and count consecutive
  active days.
- **Longest streak** — for every active day that has no active
  predecessor, scan forward and remember the longest run.

Both are O(n) over the active-day set, with n bounded to a
configurable lookback window (1 year on the Home screen, 1 year on the
Stats screen). Tested by `StreakCalculatorTest`.

## 7. Data model

### 7.1 Tables

```
problems
├ id                  PK, autoGenerate
├ title               TEXT, required
├ url                 TEXT, nullable
├ platform            TEXT (enum)
├ difficulty          TEXT (enum)
├ topic               TEXT
├ companyTags         TEXT, nullable
├ notes               TEXT, nullable
├ firstSolvedAt       INTEGER (epoch millis)
├ lastReviewedAt      INTEGER
├ nextReviewAt        INTEGER          -- the SR scheduling target
├ easeFactor          REAL             -- default 2.5
├ intervalDays        INTEGER          -- default 1
├ consecutiveCorrect  INTEGER          -- streak per problem
└ totalAttempts       INTEGER

attempts
├ id                  PK, autoGenerate
├ problemId           FK -> problems.id (CASCADE delete)
├ attemptedAt         INTEGER, indexed
├ result              TEXT (enum: SOLVED_EASILY / SOLVED_WITH_EFFORT / FAILED)
└ timeTakenSeconds    INTEGER
```

Foreign-key cascade on `attempts.problemId` means deleting a problem
also removes its attempt history — the SR engine never sees orphan
attempts.

### 7.2 Why store enums as strings?

`Converters` maps every enum to its `name()`. New values can be added
later (e.g. a new `Platform.ATCODER`) without writing a Room migration —
the column is just text.

### 7.3 Useful queries

A few of the more interesting `ProblemDao` queries:

```sql
-- Problems whose review window has opened
SELECT * FROM problems WHERE nextReviewAt <= :now ORDER BY nextReviewAt ASC

-- Topic histogram for the pie chart
SELECT topic, COUNT(*) AS count FROM problems GROUP BY topic ORDER BY count DESC

-- Day-bucket histogram for the activity bar chart
SELECT (attemptedAt / 86400000) AS dayBucket, COUNT(*) AS count
FROM attempts WHERE attemptedAt >= :sinceMillis
GROUP BY dayBucket ORDER BY dayBucket ASC

-- Streak input: distinct active days within the lookback window
SELECT DISTINCT (attemptedAt / 86400000) AS day
FROM attempts WHERE attemptedAt >= :sinceMillis ORDER BY day DESC
```

All reads expose a `LiveData<...>` flavour for the UI plus a `Sync`
flavour for the WorkManager worker (which runs on a Worker thread).

## 8. UI / UX design

### 8.1 The "liquid-glass" aesthetic

- **Aurora background** — full-window mesh-gradient drawable
  (`bg_app_aurora`), pastel indigo / mint / lilac / sky, sits behind
  every screen.
- **Frosted glass cards** — `MaterialCardView` with semi-transparent
  white background (`#BAFFFFFF`) and a soft 1dp stroke. Real backdrop
  blur isn't available pre-SDK 31 reliably, so this approximation
  keeps min-SDK 24 and looks solid on every device.
- **Hero gradient headers** — each top-level screen has its own
  vertical gradient (`bg_hero_gradient_*.xml`) the system bars flow
  into.
- **Spring tap feedback** — `ViewAnimations.attachSpringPress` uses
  `androidx.dynamicanimation.SpringAnimation` to scale a tappable card
  to 0.96 on `ACTION_DOWN` and bounce back on release. Mimics the iOS
  Liquid Glass tap.
- **Stagger-fade entries** — list cards fade in with a 24dp Y-offset
  staggered by their index (`ViewAnimations.staggerFadeIn`).

### 8.2 Edge-to-edge

`WindowCompat.setDecorFitsSystemWindows(window, false)` puts the app in
edge-to-edge mode. Every fragment uses `fitsSystemWindows` on its hero
and a manual `OnApplyWindowInsetsListener` on the FAB / bottom nav so
they sit above the gesture inset.

### 8.3 Dark mode

`Theme.StudyStreak` extends `Theme.Material3.DayNight.NoActionBar`.
`values-night/colors.xml` and `values-night/themes.xml` swap the
background, text, and glass tokens for darker variants — no code
change needed.

### 8.4 Accessibility-friendly touches

- All icon buttons have `contentDescription`.
- Material's built-in chip / switch / button widgets respect
  `colorContrastEnforcement` and font scaling.
- Snackbars instead of toasts for confirmations — they sit above
  the bottom nav and respect insets.

## 9. Notifications

`GoalReminderScheduler.scheduleAll(context)` is called from
`StudyStreakApp.onCreate()` and queues two periodic workers:

```
unique="studystreak.goal-morning"  → at 09:00 local time, every 24h
unique="studystreak.goal-evening"  → at 20:00 local time, every 24h
```

The `initialDelayMillis` calculation rolls the target time forward to
*tomorrow* if today's slot has already passed — so a fresh install at
3 PM still posts the morning notification at 9 AM the *next* day, not
in 21 hours.

Notification channel is created lazily on first post (`O+`). On
Android 13+ the runtime `POST_NOTIFICATIONS` permission is requested
once from `MainActivity.onCreate` via
`registerForActivityResult(ActivityResultContracts.RequestPermission)` —
silently no-ops if denied.

## 10. Testing

Pure-Java domain code is unit-tested with JUnit 4 in
`app/src/test/java/`:

```
SpacedRepetitionEngineTest
├ freshProblem_initialIntervalIsOneDay
├ solvedEasily_growsIntervalAndEase
├ solvedWithEffort_growsIntervalKeepsEase
├ failed_resetsIntervalAndDecreasesEase
├ failed_easeNeverGoesBelowFloor       (ensures floor 1.3 holds)
└ interval_isCapped                    (ensures 180-day cap holds)

StreakCalculatorTest
├ empty_returnsZero
├ todayOnly_streakOne
├ threeConsecutiveDaysIncludingToday_streakThree
├ streakHoldsIfYesterdayLoggedButNotToday
├ streakBreaksIfTwoDaysSkipped
└ longestStreak_acrossMultipleRuns
```

Run them with `./gradlew test`. Both classes have zero Android
dependencies so the suite runs in <1s on the JVM.

## 11. Build system

### 11.1 What's checked in

- `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar` and
  `gradle-wrapper.properties` — the Gradle 8.2 wrapper, so anyone with
  JDK 17 + the Android SDK can build with one command.
- Top-level `build.gradle` declares the AGP 8.2.2 plugin.
- `app/build.gradle` — the app module: `compileSdk 34`, `minSdk 24`,
  `targetSdk 34`, ViewBinding on, source/target Java 17.
- `settings.gradle` — repositories: google, mavenCentral, JitPack
  (only for MPAndroidChart).
- `gradle.properties` — AndroidX, non-transitive R class, parallel +
  cached builds.

### 11.2 Dependencies (app/build.gradle)

| Dependency | Why |
|------------|-----|
| AndroidX core, appcompat, fragment, activity, recyclerview, cardview, constraintlayout | Standard AndroidX surface |
| `com.google.android.material:material:1.11.0` | Material 3 components |
| `androidx.dynamicanimation:dynamicanimation:1.0.0` | Spring tap animation |
| `androidx.lifecycle:viewmodel / livedata / runtime:2.7.0` | MVVM scaffolding |
| `androidx.navigation:navigation-fragment / -ui:2.7.7` | Single-Activity nav |
| `androidx.room:room-runtime:2.6.1` + annotation processor | Local DB |
| `androidx.work:work-runtime:2.9.0` | Daily reminders |
| `com.github.PhilJay:MPAndroidChart:v3.1.0` | Pie + bar charts |
| `junit:junit:4.13.2` | Unit tests |

There are **no Firebase, no Google Sign-In, no analytics, no crash-
reporting SDKs**. The only third-party (non-Google) dependency is
MPAndroidChart.

### 11.3 Build & run cookbook

```bash
# Build the debug APK (output: app/build/outputs/apk/debug/app-debug.apk)
./gradlew assembleDebug

# Install straight to a connected device / running emulator
./gradlew installDebug

# Run unit tests
./gradlew test

# Build a release APK (unsigned, minify off — adjust signingConfig as needed)
./gradlew assembleRelease
```

## 12. Project layout

```
StudyStreak/
├── README.md
├── docs/
│   └── PROJECT_REPORT.md          ← this file
├── build.gradle                   ← root, declares AGP plugin
├── settings.gradle
├── gradle.properties
├── gradlew, gradlew.bat
├── gradle/wrapper/
│   ├── gradle-wrapper.jar
│   └── gradle-wrapper.properties
└── app/
    ├── build.gradle               ← app module
    ├── proguard-rules.pro
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── java/com/studystreak/app/
        │   │   ├── StudyStreakApp.java
        │   │   ├── data/
        │   │   │   ├── db/        Room DAOs + AppDatabase + projections
        │   │   │   ├── entity/    Problem, Attempt + enums
        │   │   │   ├── repository/ProblemRepository
        │   │   │   └── settings/  SettingsRepository
        │   │   ├── domain/
        │   │   │   ├── SpacedRepetitionEngine.java
        │   │   │   └── StreakCalculator.java
        │   │   ├── notification/  Scheduler + Worker + Helper
        │   │   ├── ui/
        │   │   │   ├── MainActivity.java
        │   │   │   ├── ViewModelFactory.java
        │   │   │   ├── home/      Home fragment + VM
        │   │   │   ├── reviews/   Reviews fragment + adapter + VM
        │   │   │   ├── add/       Add/edit fragment + VM
        │   │   │   ├── detail/    Problem detail fragment + VM
        │   │   │   ├── stats/     Stats fragment + VM
        │   │   │   ├── settings/  Settings fragment + VM
        │   │   │   └── common/    ProblemAdapter
        │   │   └── util/          DateUtils + ViewAnimations
        │   └── res/
        │       ├── anim/          9 fragment + spring animations
        │       ├── color/         bottom_nav_item_color
        │       ├── drawable/      28 vectors + gradients + shapes
        │       ├── layout/        9 layouts
        │       ├── menu/          bottom_nav + problem_detail
        │       ├── mipmap-*/      adaptive launcher icons
        │       ├── navigation/    nav_graph.xml
        │       ├── values/        strings, colors, themes
        │       └── values-night/  dark-mode color + theme overrides
        └── test/
            └── java/com/studystreak/app/domain/
                ├── SpacedRepetitionEngineTest.java
                └── StreakCalculatorTest.java
```

## 13. Engineering decisions worth defending in an interview

These are the choices someone reviewing the code is most likely to ask
about:

1. **Why Java instead of Kotlin?** Kotlin is the modern idiom on
   Android, but the codebase shows comfort with classic AndroidX
   patterns (anonymous inner classes, `@NonNull`/`@Nullable`,
   `OneShotEvent` for LiveData consume-once semantics). A future port
   to Kotlin + coroutines + Compose is a one-week refactor away.
2. **Why Room over SQLDelight or raw SQLite?** Room gives compile-time
   query verification, automatic LiveData adaptation, and clean DAO
   syntax. `TypeConverter`s on enums let me evolve the schema without
   migrations.
3. **Why WorkManager instead of `AlarmManager` + `BroadcastReceiver`?**
   WorkManager survives reboot, respects Doze mode, and the
   `enqueueUniquePeriodicWork(UPDATE)` policy makes
   `StudyStreakApp.onCreate` an idempotent re-schedule point.
4. **Why a custom liquid-glass approximation?** Real `RenderEffect`
   blur is API 31+. The translucent-card-on-aurora trick looks
   identical to the human eye and works on min-SDK 24.
5. **Why store activity as day buckets (`millis / 86400000`)?**
   Sidesteps timezone math entirely. Two attempts on Tuesday at 11:55 PM
   and Wednesday at 12:05 AM correctly land in different buckets even
   if the user travels to a +5h timezone next week.
6. **Why offline-only?** The audience is one user (you) tracking
   private study notes. No accounts means no auth flows to debug, no
   GDPR exposure, no privacy policy needed. Backups via Android
   Auto-Backup are still on (`allowBackup="true"`).

## 14. Possible next steps

Stuff that's intentionally *not* in scope today but would be the
natural growth path:

- **CSV export / import** — let the user back up their problem log
  manually without bringing the cloud back.
- **Tag-aware review queue** — "review only graph problems today".
- **Heatmap calendar** in Stats (à la GitHub contributions).
- **Kotlin port** with Coroutines + Flow + Compose.
- **Material You dynamic colors** on Android 12+.
- **Per-problem timer** during review attempts to populate
  `Attempt.timeTakenSeconds`.
- **Companion Wear OS face complication** showing today's reviews-due
  count.
- **Instrumented UI tests** with Espresso + Robolectric.

## 15. License

MIT.
