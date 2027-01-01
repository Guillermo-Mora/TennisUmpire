# Design

## Context

See `proposal.md` for motivation and `specs/settings/spec.md` for the behavior contract.

Current state:

- `SettingsScreen` renders `PreferencesForm` inside a `Scaffold` with `MainTopAppBar` and `OperationSnackBarHost`.
- `PreferencesForm` holds the language dropdown and the theme, height, and weight segmented controls. `OnboardingSettingsScreen` reuses it so onboarding keeps all preferences on one step.
- `SettingsViewModel` exposes `SettingsUiState` from the app-scoped `UserPreferencesRepository` flow and handles `SettingsEvent` writes; language is applied through `AppCompatDelegate.setApplicationLocales`. No ViewModel behavior needs to change.
- Navigation lives in the root: `NavRoutesRoot.Settings` is an entry in `NavigationRoot`'s `entryProvider`, and `Navigator` pushes routes onto the current tab stack. Screens only receive callbacks.
- `codeIcon` and `open_in_newIcon` already exist in `ui/icons/`; `paletteIcon`, `straightenIcon`, `infoIcon`, `personIcon`, `languageIcon`, and `weightIcon` already exist too. There is no chevron icon and none is needed.
- `app/build.gradle.kts` sets `versionName = "1.0"` and does not enable `BuildConfig` generation (AGP disables it by default), so `BuildConfig.VERSION_NAME` is not available yet.

## Goals / Non-Goals

**Goals:**

- Follow the existing MVI UI contract `(uiState, onEvent)` and root-owned navigation with separate routes for each section.
- Reuse the existing `SettingsViewModel`, `SettingsEvent`, `SettingsUiState`, and repositories unchanged.
- Keep onboarding's single-page preferences step intact while sharing the same extracted controls.
- Keep all new copy in `values/` and `values-es/` resources and use existing generated icons.

**Non-Goals:**

- Adding settings beyond the existing four preferences.
- Changing preference storage, DataStore keys, defaults, or language/theme application logic.
- Adding a license entry, external libraries, or a new icon generator workflow.
- Adding Compose UI tests (the project verifies via JVM unit tests and compilation) or touching `app/release/` artifacts.

## Decisions

### D1. Root-level routes for the three section screens

Add `NavRoutesRoot.SettingsUserInterface`, `NavRoutesRoot.SettingsUnits`, and `NavRoutesRoot.SettingsAbout` as `@Serializable data object` routes. Register entries in `NavigationRoot`, passing `navigator.navigate(...)` callbacks through `SettingsRoot` to `SettingsScreen`; each section screen receives `onNavigateBack = navigator::goBack`.

- Back from a section pops to Settings; back from Settings pops to Main, matching existing stack behavior.
- Alternative considered: nested `NavDisplay` inside `SettingsScreen` like the player profile tabs. Rejected because root-owned navigation is the project norm and the profile tab row is the documented exception; separate routes also give each section its own ViewModel store and saveable state.

### D2. Reuse `SettingsViewModel` for User interface and Units; About stays stateless

`SettingsUserInterfaceRoot` and `SettingsUnitsRoot` use `hiltViewModel<SettingsViewModel>()` and collect `uiState` like `SettingsRoot` does, forwarding the same `SettingsEvent`s. Because `rememberViewModelStoreNavEntryDecorator` gives each route its own store, each subsection briefly owns its own `SettingsViewModel` instance; this is acceptable because it only maps the shared repository `StateFlow` and writes through the singleton repository. No state or event changes are needed.

`SettingsAboutRoot`/ViewModel is unnecessary: About has no mutable state. `SettingsAboutScreen` is a stateless composable receiving only `onNavigateBack`, reading `BuildConfig.VERSION_NAME` and `LocalUriHandler.current`.

### D3. Section surface component and home layout

Create a reusable `SettingsSectionSurface` in `feature/settings/components/`:

- `Surface(onClick = ..., shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainer)` filling the width.
- `Row(verticalAlignment = Alignment.CenterVertically)` with horizontal/vertical padding, a 24dp leading `Icon` (`contentDescription = null` because the adjacent text names the row), 16dp spacing, and a `Column` with title and subtitle.
- Title: `MaterialTheme.typography.bodyLarge` with `FontWeight.SemiBold`. Subtitle: same `bodyLarge` style/size with normal weight and `onSurfaceVariant` color. No trailing chevron and no dynamic value summary.
- Home `Column` keeps `verticalScroll`, `imePadding`, and horizontal padding, with vertical spacing between surfaces.
- Section icons: `paletteIcon` for User interface, `straightenIcon` for Units, `infoIcon` for About.

`DetailsCard` is not reused because it is not clickable and is defined for detail rows.

### D4. Extract preference controls and keep onboarding unchanged

Split `PreferencesForm` into two composables in `feature/settings/components/`:

- `UserInterfacePreferencesForm`: language dropdown + theme segmented row.
- `UnitsPreferencesForm`: height + weight segmented rows.

Keep a `PreferencesForm` wrapper that composes both in the current order so `OnboardingSettingsScreen` needs no behavior change and still shows all four controls in one step. The section screens compose only their own form under their top app bar. Strings and icons already used by the controls stay as they are.

### D5. About screen content and external link

- Lay out version, developer, and GitHub info in a scrollable `Column` using existing card/row conventions; format the version with a localized string resource and `BuildConfig.VERSION_NAME`.
- GitHub row uses `codeIcon` leading and `open_in_newIcon` trailing; developer row uses `personIcon`. No license row.
- Link URL lives in a `translatable="false"` string resource. On click, call `LocalUriHandler.current.openUri(githubUrl)` inside a failure handler; if it throws (no handler), show a localized error via `LocalSnackbarHostState.current.showSnackbar(...)` using `rememberCoroutineScope`. About renders `OperationSnackBarHost` so the message is visible. The app remains on About.
- Keep label/version-format/error strings in both `values/strings.xml` and `values-es/strings.xml`.

### D6. Enable BuildConfig and set the pre-release version

In `app/build.gradle.kts` add `buildConfig = true` to the existing `buildFeatures` block and set `versionName = "0.1.0-alpha01"` (with `versionCode = 2` for the next build). `BuildConfig.VERSION_NAME` then feeds About automatically. This does not affect the configuration cache and does not regenerate committed release artifacts.

## Risks / Trade-offs

- **Language change recreates the Activity** → Existing `AppCompatDelegate.setApplicationLocales` stays untouched; `rememberNavigationState`/`rememberNavBackStack` are saveable, so the settings stack should restore on the section screen. No special handling is added; project rules forbid device verification, so rely on the existing saveable navigation contract.
- **Onboarding regression while extracting controls** → Keep `PreferencesForm` as a wrapper over the two extracted forms so onboarding's call site and single-page layout stay identical; verify compilation and existing tests.
- **Three section ViewModels** → Each is a lightweight mapper over the app-scoped preferences `StateFlow`; no extra storage reads because the repository owns the single collection.
- **External link failure** → `LocalUriHandler` can throw when no browser/handler exists; catching and showing a snackbar avoids a crash while keeping the user on About.
- **No visual automated tests** → Per `docs/agents/testing.md`, layout and static copy are not unit-tested. The change is verified by `:app:testDebugUnitTest` plus `:app:assembleDebug` and code review; existing `SettingsViewModelTest` covers preference writes and stays valid.
- **Untracked icon files** → `code.kt` and `open_in_new.kt` are already present in the workspace; implementation should use them as-is and not regenerate or hand-edit them.

## Migration Plan

No data or schema migration. Implement in order: enable BuildConfig and version metadata → extract controls and keep onboarding wrapper → add section surfaces and strings → add routes and child screens including About → run `./gradlew :app:testDebugUnitTest` and `./gradlew :app:assembleDebug`.

Rollback: revert the affected source, resource, Gradle, and route changes; preferences and stored data are unaffected.
