# Testing guide

This document is the contract for tests in Tennis Umpire. Read it before adding a test.

## Test levels

| Level | Scope | Tooling | Status |
| --- | --- | --- | --- |
| L1 | Pure logic: validators, mappers, limits, formatters | JUnit 4 | Mandatory now |
| L2 | ViewModel behaviour: state, events, commands, messages, effects | JUnit 4, `kotlinx-coroutines-test`, `MainDispatcherRule` | Mandatory now |
| L3 | Data layer: DAOs, repositories, DataStore, file persistence | Room testing, `androidx.test:core` | Follow-up change |
| L4 | Screen behaviour: Compose semantics, clicks, navigation | Compose UI Test, Robolectric where resources are needed | Follow-up change |
| L5 | Screenshots | Compose screenshot tooling | Optional, critical components only |
| L6 | End-to-end journeys | Device suite | Optional, critical journeys only |

The suite is a safety net, not a coverage number. Do not add a coverage threshold.

## Folder layout

Tests mirror the production package under `app/src/test/java/com/guimor/tennisumpire/`:

```text
testing/
  builders/       PlayerBuilder, RuleBuilder, SetRulesBuilder
  fakes/          Tests for the shared debug fakes
  recording/      EventRecorder, EffectRecorder, UiMessageRecorder
  rules/          MainDispatcherRule
domain/validation/
feature/players/form/
feature/rules/form/
```

Shared debug fakes live in `app/src/debug/java/...`:

- `data/local/player/FakePlayerRepository.kt`
- `data/local/rule/FakeRuleRepository.kt`
- `data/file/FakePhotoStore.kt`

They are also used by Android Studio previews, so always keep their no-argument constructors
and their default preview data. See `app/src/test/java/com/guimor/tennisumpire/testing/README.md`.

## Naming and style

- Test class: `<ClassUnderTest>Test`.
- Test method: behaviour in backticks, for example
  `` `save returns the first invalid field` ``.
- One behaviour per test. Prefer builders and fakes over mocks.
- No reflection (`getDeclaredField`, `getDeclaredMethod`, `isAccessible`) and no `Thread.sleep`.
- No MockK in this change. Hand-written fakes make interactions explicit.
- Use virtual time for debounce: `advanceTimeBy(1_250)`.

## UI contract

Screens that adopt the contract follow this shape:

```kotlin
@Composable
fun FeatureScreen(
    uiState: FeatureUiState,
    onEvent: (FeatureEvent) -> Unit,
    onNavigateToX: (Int) -> Unit,    // navigation stays in the Root
    onNavigateBack: () -> Unit,
)
```

- The Root owns the ViewModel, collects `uiState` and `effects`, and passes the state, one
  `onEvent` callback and the navigation callbacks.
- The screen never receives a ViewModel and never collects a `StateFlow`.
- `uiState` goes down; `onEvent` goes up. There is no other state channel and no public
  ViewModel mutator: every state change, write, validation and message is reachable through
  `onEvent`.
- One state per feature. When several sources feed it, the ViewModel combines them instead of
  exposing parallel public flows. Settings is the reference shape: `SettingsUiState` carries
  the loading-aware preferences and derives the theme from them.
- The app-bar query text is scaffold chrome, in the same way the app-bar title is: `MainScreen`
  owns one `rememberSaveable` query per top-level list, renders it in the shared top app bar and
  forwards it to the active feature Root, which sends it through the feature event
  (`OnSearchQueryChange`). The query reaches the screen only inside the feature state, so it adds
  no screen parameter and the query text is not a second state channel.
- The applied player filters are scaffold chrome in the same way: `MainScreen` owns one
  `rememberSaveable` `PlayerFilters` next to the Players query, renders the filter sheet and the
  app-bar badge from that value, and forwards it to `PlayersRoot`, which sends it through
  `OnFiltersChange`. The value reaches the screen only inside `PlayersUiState.filters`, so it adds
  no screen parameter and is not a second state channel. The same one-way path applies: only
  `MainScreen` mutates the applied filters, and the panel edits a draft until Apply.
- Navigation is a Root concern. The ViewModel may emit a typed effect such as
  `RulesEffect.NavigateBack`, but it does not know routes. Screens never see effects.
- The screen keeps UI-only state (`BringIntoViewRequester`, scroll state, `SnackbarHostState`).
  Screens read the shared snackbar through `LocalSnackbarHostState`.
- Saving is an event (`OnSave`), not a command that returns a value. Form state carries
  `saveAttempt` and `firstInvalidField`; a failed save records both and writes nothing, and the
  screen reveals the field with `LaunchedEffect(uiState.saveAttempt)`. A second failed save
  increments the attempt so the same field is revealed again. `isEditing` lives in the state,
  so the screen derives the title and button text from it.

Each feature defines one sealed event type (`SettingsEvent`, `PlayersEvent`, `RulesEvent`,
`RuleDetailsEvent`, `PlayerProfileEvent`, `PlayerFormEvent`, `RuleFormEvent`). Each feature also
defines its own effect type, and there is no global `AppEvent`. Set-rule edits are nested
events: `OnSetRulesChange(section, SetRulesEvent)` carries the section, so the form has no
callback bundle.

### Declared exceptions

The only deviations from the `(uiState, onEvent)` screen contract are:

- **Paging handle**: a screen backed by Paging receives its `LazyPagingItems` next to the state,
  because a `PagingData` stream is not a value and cannot live in the state.
- **Shared app-bar scroll behavior**: screens rendered inside `MainScaffold` receive the
  `TopAppBarScrollBehavior` because the app bar lives in the scaffold, not in the feature.
- **One-shot effects stream**: `effects` is consumed by the Root only and is never a screen
  parameter or part of the state.

Any other screen parameter needs to be added to this list first.

## Fakes, builders and recorders

- Builders: `PlayerBuilder`, `RuleBuilder`, `SetRulesBuilder`. They start from realistic
  defaults; override only the fields the test cares about.
- `FakePlayerRepository` and `FakeRuleRepository` keep in-memory data, support queued mutation
  results and failure injection (`failNextInsert`, `failNextEdit`, `failNextDelete`).
- `FakePhotoStore` supports `enqueuePersistResult` and `failNextPersist`.
- `MainDispatcherRule` installs a `StandardTestDispatcher` as `Dispatchers.Main`.
- `EventRecorder<T>` records emitted events. `EffectRecorder` records `UiEffect`s.
  `UiMessageRecorder` records `UiMessage`s published through `UiMessageManager`.
- Recorders take the test `backgroundScope`; call `runCurrent()` after emitting when needed.

## List loading

The loading strategy follows data boundedness, not habit:

- **Bounded catalog** → a complete `Flow<List<T>>` inside the feature state. Rules are the
  flow case: `RulesUiState.rules` arrives as a whole list and the screen receives no paging
  handle.
- **Unbounded collection** → Paging. Players are the paging case: the collection grows with
  match history, so `PlayerRepository` exposes a `PagingSource` and the screen receives
  `LazyPagingItems` as a declared UI exception. Future matches will page for the same reason.

Do not switch a bounded catalog to Paging or an unbounded collection to a complete list.

When a future test needs paging:

1. Use `paging-testing` for `PagingSource` and `Pager` tests if it resolves against the
   current Paging version. It resolves for Paging 3.5.3: `Flow<PagingData<T>>.asSnapshot()`
   backs the players ViewModel filtering tests.
2. Use `PagingData.from(...)` when a screen test only needs `LazyPagingItems`.
3. If `paging-testing` conflicts with the current Paging version, cover paging with DAO tests
   and one end-to-end journey instead of forcing a fragile harness.

## SDK and Robolectric

- Tests must run against the project SDK (`compileSdk 37.1`, `targetSdk 37`, `minSdk 28`).
- **No test may change or override the project SDK.** Do not use `@Config(sdk = ...)`, do not
  change `compileSdk`, `targetSdk`, or `minSdk`, and do not move a test to another SDK.
- Robolectric 4.17 is kept: the smoke test resolves an app string and an Android resource on
  the current SDK. The build passes `--add-exports=java.base/jdk.internal.access=ALL-UNNAMED`
  to unit-test JVMs, which is required by Robolectric on the current JDK. If Robolectric ever
  stops running on the project SDK, remove it and the smoke test instead of pinning an SDK.
- Most L1/L2 tests are plain JVM tests. Use Robolectric only for Android-specific behaviour
  such as `android.net.Uri`, resources, or framework classes.

## Per-feature checklist (copy into the change)

```text
[ ] L1 tests for validators, mappers, limits or formatters
[ ] L1 tests for the shared search normalizer, matcher and per-feature predicates when a list gains search
[ ] L2 tests for the ViewModel initial state and each event
[ ] L2 test for the search event: filtering, blank query restoring the list and, for paged lists, the debounced latest-query behaviour
[ ] L2 test for the save event: success, first invalid field, repository failure
[ ] L2 test for messages and one-shot effects
[ ] UI contract: screen receives uiState and onEvent, not a ViewModel
[ ] Builders and fakes used; no reflection, no real delays, no SDK override
[ ] ./gradlew :app:testDebugUnitTest passes
[ ] ./gradlew :app:assembleDebug passes when production code changed
```

## Commands

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
./gradlew :app:compileDebugAndroidTestKotlin
```

Run `:app:testDebugUnitTest` before every commit. There is no CI yet; this command is the
local gate.

## Do not test

- Data classes, generated `copy`/`equals`/`toString`, or plain getters.
- Generated icon code or static country data.
- Layout details, padding, colours, or exact strings already covered by resources.
- The internals of `UiEffectChannel`.
- Android framework behaviour that the framework itself guarantees.
- Translation matrices or exhaustive screenshot coverage.
