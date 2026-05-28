# StudyStreak — DSA Practice Tracker

A native Android app (Java) that helps DSA / competitive-programming
learners remember the problems they've solved by scheduling reviews with
a spaced-repetition engine inspired by SM-2.

> **Offline-first.** No accounts, no sign-in, no internet, no API keys.
> Everything lives in a local Room database on your device.

---

## Highlights

- **Spaced repetition** — every problem you log is scheduled for review
  using a tuned SM-2 algorithm (1 → 3 → 7 → 17 → 42 → 100 days).
  Failing a review snaps it back to tomorrow.
- **Streak tracking** — current and longest streaks, computed locally
  from your attempt history.
- **Stats dashboard** — solved-by-difficulty counters, topic pie chart,
  and a 30-day activity bar chart (MPAndroidChart).
- **Daily goal + reminders** — opt-in target (e.g. "3 problems / day")
  with smart morning + evening notifications scheduled by WorkManager.
- **Material 3 / Liquid-glass UI** — frosted cards, aurora gradient
  hero headers, spring tap animations, full dark-mode support.
- **Edit & delete** — long-press a problem on the Home list, or use the
  toolbar menu on the detail screen.
- **Search** — debounced full-text search by title or topic.

## Architecture

```
ui            ── Fragments + ViewModels (MVVM, LiveData)
domain        ── SpacedRepetitionEngine, StreakCalculator (pure Java, unit-tested)
data
 ├── entity   ── Problem, Attempt, Difficulty, Platform, ReviewResult
 ├── db       ── Room DAOs + database
 ├── repository ── ProblemRepository (single source of truth)
 └── settings ── SettingsRepository (SharedPreferences)
notification  ── GoalReminderScheduler / Worker / NotificationHelper (WorkManager)
util          ── Date formatting, view-animation helpers
```

- **MVVM** with Android Architecture Components: `ViewModel`, `LiveData`,
  `MediatorLiveData`, navigation component.
- **Single-Activity** + Navigation Component fragment graph.
- **Room** for storage, `TypeConverter`-based enum mapping, foreign-key
  cascade on attempt → problem.
- **WorkManager** periodic workers for reminders (idempotent, survives
  reboot).
- **Pure-Java domain layer** — `SpacedRepetitionEngine` and
  `StreakCalculator` have no Android dependencies and ship with JUnit
  tests in `app/src/test/`.

## Tech stack

| Layer        | Library                              |
|--------------|--------------------------------------|
| Language     | Java 17                              |
| UI           | AndroidX, Material 3, ViewBinding    |
| Navigation   | Navigation Component 2.7             |
| Persistence  | Room 2.6                             |
| Background   | WorkManager 2.9                      |
| Charts       | MPAndroidChart 3.1                   |
| Animations   | androidx.dynamicanimation (springs)  |
| Build        | Gradle 8.2 + Android Gradle Plugin 8.2.2 |
| Testing      | JUnit 4                              |

## Build & run

You need **JDK 17** and the **Android SDK** (commandline tools or
Android Studio Hedgehog / Iguana). The Gradle wrapper takes care of
Gradle itself — you don't need it installed globally.

### From Android Studio

1. `File ▸ Open` and point at the `StudyStreak/` directory.
2. Wait for Gradle sync to finish.
3. Hit ▶︎ `Run` to install the debug build on a connected device or
   emulator (API 24+).

### From the command line

```bash
cd StudyStreak

# Build the debug APK (output: app/build/outputs/apk/debug/app-debug.apk)
./gradlew assembleDebug

# Or install straight to a connected device / running emulator
./gradlew installDebug

# Run the unit tests
./gradlew test
```

The first run downloads Gradle 8.2, the Android Gradle Plugin and the
project dependencies — that step needs the internet, but the **app
itself runs entirely offline**.

### Min SDK

Android 7.0 (API 24) or higher. Tested on API 34.

## Project layout

```
StudyStreak/
├── app/
│   ├── build.gradle
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/studystreak/app/
│       │   └── res/
│       └── test/
├── build.gradle
├── settings.gradle
├── gradle.properties
└── gradlew, gradlew.bat, gradle/wrapper/
```

## Get a pre-built APK

Don't want to set up the Android SDK locally? Let GitHub build it for
you:

1. Open the **Actions** tab on this repository.
2. Pick the **Build StudyStreak APK** workflow on the left.
3. Click **Run workflow** (top right) → optionally tick "Also create a
   GitHub Release with the APK attached" → **Run workflow**.
4. When the run finishes (~3 minutes), open it and scroll to the
   **Artifacts** section at the bottom.
5. Download `StudyStreak-debug` — unzip it to get `app-debug.apk`.

The APK is also automatically attached to a GitHub Release whenever a
`v*` tag is pushed (e.g. `git tag v1.2.0 && git push --tags`).

To install: enable "Install unknown apps" for your browser / file
manager in **Settings ▸ Security**, then open the APK.

## Documentation

Three companion documents live under [`docs/`](docs/):

- [`PROJECT_REPORT.md`](docs/PROJECT_REPORT.md) — full architecture
  deep-dive, the spaced-repetition math, data model, design rationale,
  build cookbook and engineering decisions worth defending in
  interviews.
- [`TECH_STACK.md`](docs/TECH_STACK.md) — every language, library,
  pattern, tool and configuration knob used in the app, with rationale
  for each choice.
- [`USER_GUIDE.md`](docs/USER_GUIDE.md) — what the app is for, who
  it's for, every screen explained, real-world use cases and an FAQ.

## License

MIT.
