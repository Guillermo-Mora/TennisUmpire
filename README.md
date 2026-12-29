# <img src="logo/TennisUmpire_logo.png" width="64" alt="Tennis Umpire logo" align="middle"> Tennis Umpire

A native Android app for umpiring tennis matches, built with Kotlin and Jetpack Compose.

## Status

Tennis Umpire is under active development and has not been released yet. Players, rules, onboarding, and settings are implemented. Matches and results currently exist only in the data layer; their UI is not available yet.

## Screenshots

| Players | Rules | Rule details |
| --- | --- | --- |
| <img src="docs/screenshots/img_1.png" width="220" alt="Players list"> | <img src="docs/screenshots/img_2.png" width="220" alt="Rules list with actions"> | <img src="docs/screenshots/img_3.png" width="220" alt="Rule details"> |
| **Player editor** | **Settings** | **Player filters** |
| <img src="docs/screenshots/img.png" width="220" alt="Edit player"> | <img src="docs/screenshots/img_4.png" width="220" alt="Settings"> | <img src="docs/screenshots/img_5.png" width="220" alt="Player filters"> |

## Features

- **Players:** create, edit, duplicate, and delete players with photos, favorites, search, filters (country, gender, dominant hand, backhand), and undo delete.
- **Rules:** built-in default rule sets (ATP, WTA, Grand Slams, Padel, and more), custom rule creation, detailed set/tiebreak/timing configuration, favorites, search, filters, and duplication.
- **Onboarding:** first-launch flow and initial preferences.
- **Settings:** language (English/Spanish), theme (system/dark/light), and height/weight units.
- **Local-first:** Room database and DataStore preferences; no account or network required.
- **Adaptive UI:** Material 3 and responsive layouts for portrait and landscape.

## Roadmap

- **Live match officiating:** scoreboard, rule-driven scoring, timers, code violations, medical timeouts, and bathroom breaks.
- **Matches & results:** create, save, and browse matches and results (data layer exists; UI pending).
- **Statistics:** per-match, player, and historical statistics.
- **Data portability:** backup, import, and export of players, rules, and matches.
- **Distribution & platforms:** Play Store and F-Droid releases; iOS and smartwatch apps if the user base justifies them.

## Tech Stack

Kotlin, Jetpack Compose, Material 3, Navigation 3, Room, DataStore, Hilt, Paging 3, Coil 3, and kotlinx.serialization. Gradle 9.8, AGP 9.5, Kotlin 2.5. `minSdk 28`, `targetSdk 37`, `compileSdk 37.1`.

## Development

Requirements: JDK 17+ (Gradle 9 requires it; sources target Java 11) and Android SDK 37 configured via `sdk.dir` in a local `local.properties`.

```bash
./gradlew :app:assembleDebug      # build debug APK
./gradlew :app:testDebugUnitTest  # run all unit tests (the only test gate)
```

Architecture follows `domain/`, `data/`, `feature/`, `navigation/`, `ui/`, and `di/` packages. Screens use the `(uiState, onEvent)` pattern, and navigation lives in the Root. See [AGENTS.md](AGENTS.md) and [docs/agents/](docs/agents/) for detailed conventions.

## Contributing

Please open an issue to discuss changes before submitting a pull request. Follow the conventions in [AGENTS.md](AGENTS.md), keep user-facing text in string resources, and run `./gradlew :app:testDebugUnitTest` before committing.

## License

Licensed under the GNU General Public License v3.0. See [LICENSE](LICENSE). © Guillermo Mora ([GitHub](https://github.com/Guillermo-Mora)).
