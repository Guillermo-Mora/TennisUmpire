# Architecture reference

Read this before changing navigation, UI, package structure, or app startup.

## Package layout

- `domain/` — models, validation, search, `OperationResult`, `UiText`. Mostly Android-free
  (models may use `android.net.Uri`; display-name enums reference `R`).
- `data/local/` — Room entities, DAOs, repositories, migrations. `data/preferences/` —
  DataStore. `data/file/` — photo storage via `FileProvider`.
- `feature/<feature>/` — `XxxRoot`, `XxxScreen`, `XxxViewModel`, `XxxUiState`, `XxxEvent`,
  `XxxEffect`, plus `components/`.
- `navigation/` — Navigation 3 state holder, `Navigator`, root routes, `startRouteFor`.
- `ui/` — `designsystem/`, `form/`, `effects/`, `message/`, `theme/`, `icons/`.
- `di/` — `AppModule`, `@ApplicationScope`, `AppDependenciesEntryPoint`, `MyApplication`.
- Root package (`com.guimor.tennisumpire`) — `MainActivity`, `MyFileProvider`, `AppStartup`
  (one-shot process-start work).

## Startup and preferences

`MyApplication.onCreate` injects `AppStartup` and launches `AppStartup.run()` once per process in
the `@ApplicationScope` `CoroutineScope`. `AppStartup.run()` clears `cacheDir/camera_cache` on
`Dispatchers.IO`, purges soft-deleted players, rules, and matches through
`SoftDeleteManager.purgeAll()`, then seeds the default rules and surfaces through
`DefaultRulesInitializer.ensureDefaults()` and `DefaultSurfacesInitializer.ensureDefaults()`.

`MainActivity` (AppCompatActivity, edge-to-edge, splash screen) injects
`UserPreferencesRepository`, keeps the system splash until the app-scoped flow has a value, then
composes `NavigationRoot` with `startRouteFor(preferences)` (`Main` if onboarding finished,
`Onboarding` otherwise). It performs no launch work.

`UserPreferencesRepository` owns the only `DataStore<Preferences>`:

- `preferences: StateFlow<UserPreferences>` starts eagerly in `@ApplicationScope` with
  `LoadingUserPreferences`; a failed read emits defaults.
- Every consumer observes that one flow. `getUserSettingsValue()` waits for the first loaded
  value; it does not re-read storage.
- Writes: `changeTheme`, `changeHeightFormat`, `changeWeightFormat`, `finishOnboarding`,
  `markDefaultRulesSeeded`.
- Legacy `CENTIMETERS`/`INCHES` values map to `METERS`/`FEET`.
- Only the splash gate observes `LoadingUserPreferences`. Feature states use
  `loadedOrDefault()` (or `value { ... }` while combining) so they always hold loaded values.

Do not add a second DataStore or a parallel preferences flow.

## Navigation 3

- Routes are `@Serializable NavKey`s at two levels:
  `navigation/NavRoutesRoot.kt` (Onboarding/Main/Settings/New*/Edit*/Details) and
  `feature/main/navigation/NavRoutesMain.kt` (Matches/Players/Rules tabs). Player-profile tabs
  have their own `NavRoutesPlayerProfile`.
- `NavigationRoot.kt` builds the root `entryProvider`; `MainScreen.kt` builds the tab
  `entryProvider` and its own `NavigationState`.
- `Navigator.navigate(route)` switches top-level routes or pushes onto the current tab stack.
  `goBack()` from a tab base returns to `Matches`. Navigation state is saveable, and
  `rememberViewModelStoreNavEntryDecorator` destroys a screen's ViewModels when it is popped.
- To add a screen: add the route, add an `entry<Route>` in the matching provider, and pass a
  `navigator.navigate(...)`/`goBack` callback down. A new tab also needs a
  `BaseNavigationBarItemData` and an entry in `getCurrentScreenData()` (title/FAB).
- Root owns navigation. ViewModels emit typed effects (`NavigateBack`,
  `NavigateToEditPlayer`, ...); screens never see effects or routes. The only in-screen
  navigation is the player-profile tab row, which owns a nested `NavigationState` inside
  `PlayerProfileScreen`.

## UI contract

Follow the `(uiState, onEvent)` shape used by Settings, Players, and Rules:

```kotlin
@Composable
fun FeatureScreen(
    uiState: FeatureUiState,
    onEvent: (FeatureEvent) -> Unit,
    onNavigateToX: (Int) -> Unit, // navigation stays in the Root
    onNavigateBack: () -> Unit,
)
```

- `<Feature>Root` owns the ViewModel (`hiltViewModel()` or an assisted factory), collects
  `uiState` and `effects`, and maps effects to navigation callbacks.
- The screen receives state and one event callback. It never receives a ViewModel, never
  collects a `StateFlow`, and has no public ViewModel mutator. Every write, validation, and
  message goes through `onEvent`.
- One state per feature. Combine multiple sources in the ViewModel instead of exposing parallel
  public flows.
- Saving is `OnSave`; the outcome lives in the state via `saveAttempt` and `firstInvalidField`.
  A failed save writes nothing and increments the attempt. The screen reveals the field in
  `LaunchedEffect(uiState.saveAttempt)` with `BringIntoViewRequester`.
- Form back-navigation asks first: `OnBackPressed` sets `showUnsavedChangesDialog` in the state,
  `OnUnsavedChangesDialogDismissed` closes it, and `OnDiscardChanges` emits `NavigateBack`.
- UI-only state (scroll, requesters, snackbar) stays in the screen. The shared snackbar is
  `LocalSnackbarHostState`; screens render `OperationSnackBarHost`.
- Each feature defines one sealed event type and its own effect type. There is no global app
  event. Set-rule edits are nested: `OnSetRulesChange(section, SetRulesEvent)`.
- Declared deviations only: paged screens receive `LazyPagingItems` next to the state; screens
  rendered in `MainScaffold` receive `TopAppBarScrollBehavior`; the effects flow is Root-only.

## App-bar chrome

`MainScreen` owns one `rememberSaveable` query per tab and the
`PlayerFilters`/`RuleFilters` values (via `PlayerFiltersSaver`/`RuleFiltersSaver`). It renders
the search field, filter sheet, and badge, then forwards them to the active Root, which sends
`OnSearchQueryChange`/`OnFiltersChange`. Screens see them only inside the feature state.

## Soft delete, undo, and messaging

- Players, rules, and matches (data layer) are soft-deleted: `is_deleted` is filtered out of
  every user-facing read (lists, detail flows, name checks) while rows remain stored.
  `SoftDeleteManager` coordinates restores and startup purge. UI undo actions currently cover
  players and rules only.
- The four delete paths (`PlayersViewModel`, `RulesViewModel`, `PlayerProfileViewModel`,
  `RuleDetailsViewModel`) publish `OperationMessages.deleted(entityType, name, uid)` on success.
  That message carries `UiMessageAction.UndoDelete(entityType, uid)`, whose `label` is the
  localized `UiText` for `R.string.undo`. Create/update messages via `OperationMessages.success`
  carry no action.
- `NavigationRoot` collects `UiMessageManager.messages` once. For each message it shows the
  shared snackbar with `actionLabel` localized from `message.action.label`, `Long` duration when
  an action exists and `Short` otherwise, and `withDismissAction = true`. On
  `SnackbarResult.ActionPerformed`, an `UndoDelete` action is dispatched to the
  `UndoDeleteHandler` resolved from `AppDependenciesEntryPoint`; dismissal and actionless
  messages do nothing.
- `UndoDeleteHandler` runs in the injected `@ApplicationScope` `CoroutineScope` rather than a
  ViewModel scope, so undo still works after profile/details screens pop and their ViewModels
  clear. It restores through `SoftDeleteManager` and publishes a generic
  `R.string.restore_failed` error message (via `UiMessageManager.error`) when the restore
  returns `Failure` or throws; `CancellationException` is rethrown.

## Strings, i18n, and messaging

- User-facing copy lives in `app/src/main/res/values/strings.xml` and the Spanish translation
  `values-es/strings.xml`. Add to both; never hardcode copy in Composables.
- Validation and operation messages use `UiText(resourceId, args)` so ViewModels stay
  Context-free; `OperationMessages` centralizes entity/action/error strings, and `UiMessage`
  carries an optional `UiMessageAction` for snackbar actions such as undo.
- Language is switched through `AppCompatDelegate.setApplicationLocales` (`AppLanguage`:
  system/en/es). There is no custom locale storage.