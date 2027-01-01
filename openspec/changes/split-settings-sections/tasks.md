# Tasks

## 1. Build metadata and strings

- [x] 1.1 In `app/build.gradle.kts`, add `buildConfig = true` to the existing `buildFeatures` block and set `versionName = "0.1.0-alpha01"` and `versionCode = 2`; verify `./gradlew :app:assembleDebug` succeeds and generated `BuildConfig.VERSION_NAME` matches `0.1.0-alpha01`.
- [x] 1.2 Add localized strings in `app/src/main/res/values/strings.xml` and `values-es/strings.xml` for the three section titles and subtitles (`User interface` / `Interfaz de usuario` with `Theme, Language` / `Tema, Idioma`; `Units` / `Unidades` with `Height, Weight` / `Altura, Peso`; `About` / `Acerca de` with `Version, developer, GitHub` / `Versión, desarrollador, GitHub`), About labels, version format, developer name, GitHub label, `translatable="false"` repository URL, and localized link-open error; verify both files contain every new key and that user-facing copy is not hardcoded.

## 2. Shared preference controls

- [x] 2.1 Split `PreferencesForm` into `UserInterfacePreferencesForm` (language dropdown + theme segmented row) and `UnitsPreferencesForm` (height + weight segmented rows) under `feature/settings/components/` without changing their strings, icons, option lists, or `SettingsEvent` dispatches; verify the extracted composables preserve the existing control behavior and choices.
- [x] 2.2 Keep a `PreferencesForm` wrapper composing both extracted forms in the current order and leave `OnboardingSettingsScreen` composing it on a single page; verify `./gradlew :app:assembleDebug` compiles the onboarding feature and inspect that all four controls remain in the same onboarding step.

## 3. Settings home and section surfaces

- [x] 3.1 Add `SettingsSectionSurface` in `feature/settings/components/` using a clickable full-width `Surface` with rounded 16dp corners and `surfaceContainer` color, a `Row` centered vertically with a 24dp leading icon (`contentDescription = null`), and a `Column` containing a `bodyLarge` semibold title and a same-size normal-weight `bodyLarge` subtitle in `onSurfaceVariant`, with no trailing chevron; verify by code inspection that icon and text block are vertically centered and no value-summary or chevron is rendered.
- [x] 3.2 Replace the Settings home body with three `SettingsSectionSurface` rows separated by vertical spacing while keeping the existing `Scaffold`, top bar, scroll modifiers, and snackbar host: User interface with `paletteIcon`, Units with `straightenIcon`, and About with `infoIcon`, each using the new title/subtitle resources; verify `SettingsScreen` no longer renders `PreferencesForm` directly and the three rows are wired to navigation callbacks.

## 4. Routes and section screens

- [x] 4.1 Add `SettingsUserInterface`, `SettingsUnits`, and `SettingsAbout` routes to `NavRoutesRoot.kt` and register their entries in `NavigationRoot.kt`, passing navigation callbacks through `SettingsRoot` to `SettingsScreen` and `navigator::goBack` to each section; verify `SettingsScreen`/`SettingsRoot` receive no route types and that back from each route returns to Settings.
- [x] 4.2 Add `SettingsUserInterfaceRoot`/`SettingsUserInterfaceScreen` collecting `SettingsUiState` through the existing `SettingsViewModel`, with its own section top app bar and `UserInterfacePreferencesForm`; verify language and theme changes dispatch the existing `SettingsEvent`s and `./gradlew :app:assembleDebug` compiles the route.
- [x] 4.3 Add `SettingsUnitsRoot`/`SettingsUnitsScreen` collecting `SettingsUiState` through the existing `SettingsViewModel`, with its own section top app bar and `UnitsPreferencesForm`; verify height and weight changes dispatch the existing `SettingsEvent`s and `./gradlew :app:assembleDebug` compiles the route.
- [x] 4.4 Add a stateless `SettingsAboutScreen` showing the version formatted from `BuildConfig.VERSION_NAME`, developer `Guillermo Mora`, and a clickable GitHub row using `codeIcon` leading and `open_in_newIcon` trailing, with no license row; verify all copy comes from string resources and the row opens `https://github.com/Guillermo-Mora/TennisUmpire` via `LocalUriHandler` while catching failures to show the localized error through the shared snackbar host without leaving About.

## 5. Integration verification

- [x] 5.1 Run `./gradlew :app:testDebugUnitTest` and verify the suite passes unchanged, including `SettingsViewModelTest` preference persistence and no new unit tests needed for static layout/copy.
- [x] 5.2 Run `./gradlew :app:assembleDebug` and verify the debug build succeeds with all routes, screens, resources, and `BuildConfig` enabled.
- [x] 5.3 Review the final diff and verify onboarding still renders one preferences step, the Settings home has no chevron or dynamic value summaries, both locale string files are complete, `app/release/` is untouched, and existing generated icons were used as-is.

## Workflow follow-up

- After apply completes and the user confirms, commit with atomic commits and archive the change per the project's OpenSpec lifecycle configuration.
