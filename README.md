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
| **Activity: Mission 1 (cryptography)** | The player slides a shift value to decrypt an intercepted memo. Hints and wrong answers raise a trace meter | `ui/mission/Cipher*` |
| **Activity: Mission 2 (OSINT)** | An in-game web browser with search, links and history. The player pins public facts to a notebook, finds a leaked password rule on a forum, and builds the CEO's password. Red-herring facts teach critical thinking | `ui/mission/Osint*`, `domain/OsintMission.kt` |
| **Activity: Mission 3 (phishing triage)** | A two-stage sorting puzzle. The player drags the warning signs of a scam email into a Red flags tray (decoys must be left alone), then orders the safe response steps. Purely defensive | `ui/mission/Phishing*`, `domain/PhishingMission.kt` |
| **Activity: Mission 4 (IoT security)** | The office camera still uses its factory default login. The player confirms the default, then pans and zooms a `Canvas` camera view to find and capture physical-security weaknesses. Decoys and a zoom-to-focus rule make it a real search | `ui/mission/Iot*`, `domain/IotMission.kt`, `domain/CameraViewport.kt` |
| **Activity: Mission 5 (responsible disclosure)** | The finale. The player turns the four findings into a report: rate each one's severity and match it to the fix that solves it. Wrong entries are highlighted. Purely constructive | `ui/mission/Report*`, `domain/ReportMission.kt` |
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
  saves and restores state, one nested graph per mission (brief → puzzle), a shared debrief route
  with typed arguments, and `popUpTo` so Back never returns to a finished puzzle. Inside Mission 2,
  a `BackHandler` makes the system Back gesture move through the in-game browser history first.
- **Data-driven missions:** briefing and debrief text live in `domain/MissionScripts.kt`, so a new
  mission reuses the same brief and debrief screens.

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
  - `OsintMissionTest`: search matching, password rule, every clue reachable, no broken links
  - `CipherViewModelTest`: win, loss, hint costs, difficulty penalties, input locking
  - `OsintViewModelTest`: browser history, pinning, formula gate, wrong guesses, win and loss saved
  - `PhishingMissionTest`: flag vs decoy, exact-set check, strict response order, unique ids
  - `PhishingViewModelTest`: decoy penalty, missing flag doesn't penalise, two-stage flow, win and loss saved
  - `CameraViewportTest`: pan/zoom clamping, re-centring on zoom out, focus threshold
  - `IotMissionTest`: one correct default, hotspot detection, all-weaknesses rule, decoys ignored
  - `IotViewModelTest`: wrong default penalty, capture blocked until zoomed, aim-and-capture win, decoy cost
  - `ReportMissionTest`: one-to-one fix matching, severity/fix validation, completeness, single critical
  - `ReportViewModelTest`: submit gated on completeness, correct report wins, wrong entries highlighted and cleared
- **GUI tests** (`app/src/androidTest`, run with `./gradlew connectedAndroidTest`):
  - `CipherPuzzleContentTest`: button increments shift, the correct shift shows the plaintext, a solved
    puzzle disables input
  - `OsintPuzzleContentTest`: tapping a fact pins it, login is hidden until the rule is found
  - `PhishingPuzzleContentTest`: tapping a part flags it, buttons disabled until the stage is ready
  - `IotPuzzleContentTest`: selecting a credential, capture disabled until zoomed in
  - `ReportPuzzleContentTest`: submit gating and severity selection

## Ethical design decisions

- **Authorised-only framing:** every mission starts from a signed scope and rules of engagement, and
  destructive actions are explicitly out of scope.
- **Ethical OSINT:** Mission 2 only reads public pages. The brief says not to guess passwords on live
  login pages, and the game blocks password attempts until the player has evidence, so guessing is
  never rewarded.
- **Teach the defence:** each debrief explains the fix and produces a "finding" for the final report.
- **Privacy by design:** no accounts, no analytics, no backups of game data (`allowBackup=false`),
  one-tap delete of all progress, and a k-anonymity API for the only network feature.
- **No manipulative design patterns:** no streaks, timers that pressure, ads or rewards for time spent.
- **Accessibility:** high-contrast palette, content descriptions on icons and the trace meter, live
  regions for feedback, full-row toggle targets.

## Roadmap

- [x] Mission 2: OSINT (in-app web browser and notebook)
- [x] Mission 3: phishing triage (drag warning signs, order the response)
- [x] Mission 4: IoT default credentials (pan/zoom evidence capture on a Compose `Canvas`)
- [x] Mission 5: findings report and responsible disclosure
- [ ] Use the sound and reduced-motion settings once audio and animations are added
- [ ] Load mission packs as JSON from GitHub with Retrofit and cache them in Room

## Getting started

1. Open the folder in Android Studio (Ladybug or newer) and let Gradle sync. Gradle downloads
   automatically from `gradle/wrapper/gradle-wrapper.properties`.
2. Run the `app` configuration on an emulator or device (API 26+).
3. Run `./gradlew test` for unit tests.
