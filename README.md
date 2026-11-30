# Ghost Shift: a white-hat hacking education app

Ghost Shift is an Android app for secondary and first-year university IT students. It is based on the
browser game *Ghost Shift* (original concept: Song Khanh Hong (Henry)). The player takes on an
**authorised penetration test** for a fictional company, Ayakasides. Each mission teaches one real
security concept through a puzzle, then a debrief explains how defenders stop that attack.

> Built for CP3406 Assessment 3 (Education App). Kotlin, Jetpack Compose, Material 3.

## Core features

| Screen | What it does | Where |
|---|---|---|
| **Landing (Contracts)** | Mission list with lock/complete state and best trace, a "you are a white-hat" ethics card, a shortcut to the Password Lab | `ui/home` |
| **Activity (Mission 1)** | Brief → cipher puzzle → debrief, as a nested navigation graph. The player slides a shift value to decrypt an intercepted memo. Hints and wrong answers raise a trace meter | `ui/mission` |
| **Settings** | Difficulty (hint cost and penalty), sound, reduced motion, a plain-language data notice, delete all progress | `ui/settings` |
| **User Statistics** | Missions completed, success rate, best trace, hints used, average time, concepts learned | `ui/stats` |
| **Password Lab** (extra) | Live check of a password against real breaches using the Pwned Passwords API | `ui/lab` |

## Architecture

```
ui (Compose screens + ViewModels, StateFlow)
  ↓
data (repositories: ProgressRepository, SettingsRepository, PasswordCheckRepository)
  ↓                     ↓                        ↓
Room (MissionAttempt)   DataStore (settings)     Retrofit (Pwned Passwords)
domain (pure Kotlin: CaesarCipher, TraceMeter, PlayerStats, MissionCatalog, PwnedPasswords)
```

- **ViewModels** hold UI state as `StateFlow`, and screens collect it with `collectAsStateWithLifecycle`.
  Each screen has a stateless `...Content` composable so it can be previewed and tested without Hilt.
- **Repository pattern:** ViewModels never touch Room, DataStore or Retrofit directly.
- **Hilt dependency injection:** `di/AppModule.kt` provides the database, DataStore, OkHttp/Retrofit,
  the IO dispatcher and a `Clock`. Interfaces are bound to implementations so tests can use fakes.
- **Navigation Compose with type-safe routes** (`ui/navigation/Routes.kt`): bottom navigation that
  saves and restores state, a nested `CipherMissionGraph`, typed arguments for the debrief, and
  `popUpTo` so Back never returns to a finished puzzle.

## Advanced APIs

- **Internet:** `PwnedPasswordsApi` calls `https://api.pwnedpasswords.com/range/{prefix}`. The app hashes
  the password with SHA-1 and sends **only the first 5 of 40 hash characters** (k-anonymity), with
  response padding turned on. Matching happens on the phone. The password is never stored or sent.
- **Room:** the `mission_attempts` table stores every attempt. The DAO exposes a reactive `Flow` of all
  attempts and an **aggregate `GROUP BY` query** (`observeBestRuns`) for each mission's best trace and
  win count, which drives mission unlocking. The schema is exported to `app/schemas`.
- **DataStore (Preferences)** for user settings.

## Testing

- **Unit tests** (`app/src/test`, run with `./gradlew test`):
  - `CaesarCipherTest`: encoding, wrap-around, round trips for all 26 shifts, case/punctuation, mission key
  - `TraceMeterTest`: limits, caught state, invalid values
  - `PwnedPasswordsTest`: SHA-1 test vector, prefix/suffix split, response parsing incl. padding rows
  - `PlayerStatsTest`: aggregation and mission unlocking
  - `ProgressRepositoryTest`: uses an in-memory fake DAO and a fake clock
  - `CipherViewModelTest`: win, loss, hint costs, difficulty penalties, input locking
- **GUI tests** (`app/src/androidTest`, run with `./gradlew connectedAndroidTest`):
  - `CipherPuzzleContentTest`: button increments shift, the correct shift shows the plaintext, a solved
    puzzle disables input

## Ethical design decisions

- **Authorised-only framing:** every mission starts from a signed scope and rules of engagement, and
  destructive actions are explicitly out of scope.
- **Teach the defence:** each debrief explains the fix and produces a "finding" for the final report.
- **Privacy by design:** no accounts, no analytics, no backups of game data (`allowBackup=false`),
  one-tap delete of all progress, and a k-anonymity API for the only network feature.
- **No manipulative design patterns:** no streaks, timers that pressure, ads or rewards for time spent.
- **Accessibility:** high-contrast palette, content descriptions on icons and the trace meter, live
  regions for feedback, full-row toggle targets.

## Roadmap

- [ ] Mission 2: OSINT (fake in-app web browser)
- [ ] Mission 3: SQL injection (fragment-ordering puzzle on the legacy archive)
- [ ] Mission 4: default credentials on an IoT camera (pan/zoom evidence capture on a Compose `Canvas`)
- [ ] Mission 5: findings report and responsible disclosure
- [ ] Use the sound and reduced-motion settings once audio and animations are added
- [ ] Load mission packs as JSON from GitHub with Retrofit and cache them in Room

## Getting started

1. Open the folder in Android Studio (Ladybug or newer) and let Gradle sync. Gradle downloads
   automatically from `gradle/wrapper/gradle-wrapper.properties`.
2. Run the `app` configuration on an emulator or device (API 26+).
3. Run `./gradlew test` for unit tests.
