# Architecture

## Preferences: one app-scoped source

`UserPreferencesRepository` owns the only collection of `DataStore<Preferences>` in the app.

- `preferences: StateFlow<UserPreferences>` is started with `SharingStarted.Eagerly` in the
  Hilt-provided `@ApplicationScope` (`CoroutineScope(SupervisorJob() + Dispatchers.Default)`),
  with `initialValue = LoadingUserPreferences`.
- The mapping lives in `Preferences.toUserPreferences()`. Legacy `CENTIMETERS` and `INCHES`
  height values are mapped to the current formats.
- A failed read emits `LoadedUserPreferences()` defaults, so the app can still start.
- `getUserSettingsValue()` waits for the first loaded value of the same `StateFlow`; it does not
  read the store again.

Consumers of that single flow:

| Consumer | How it reads preferences |
| --- | --- |
| `MainActivity` | Observes `preferences`, keeps the system splash until the value is loaded, applies the stored `theme`, and passes the loaded value to `NavigationRoot`. |
| `NavigationRoot` | Receives the loaded value and calls `startRouteFor(preferences)` to choose the first route. |
| `SettingsViewModel` | Maps `preferences` into `SettingsUiState`, whose `preferences` is always `UserPreferences.LoadedUserPreferences`. |
| `SettingsRoot`, `OnboardingSettingsRoot` | Collect `SettingsViewModel.uiState` and render `PreferencesForm`. |
| `PlayerProfileViewModel` | Combines `preferences` with the player flow to format height and weight. |
| `EditOrNewPlayerViewModel` | Reads `getUserSettingsValue()` once in `init` to format stored measurements. |

Writes go through `UserPreferencesRepository.changeTheme`, `changeHeightFormat`,
`changeWeightFormat` and `finishOnboarding`. `DataStore` emits once and every consumer updates
without a new storage read.
