# Design

## Context

See `proposal.md` for motivation. The constraints that shape this design are:

- The app is 100% Compose and uses a manual service locator (`MyApplication.appModule`) rather than a DI framework.
- Screens currently receive concrete ViewModel instances. Only `SettingsScreen` already passes `viewModel::onEvent` to a child.
- `EditOrNewPlayerViewModel` depends on `PlayerRepositoryImpl` and calls `MyApplication.appModule.appFileManager` from `savePlayer()`.
- The project uses very recent tooling: AGP 9.2.1, compileSdk 37.1, Kotlin 2.4.20, Compose BOM 2026.09.00, Room 2.8.5, Paging 3.5.2, and Navigation 3. The SDK is fixed: tests must run against it, and no test may pin or downgrade it.
- Existing test tooling is JUnit4, Espresso, and Compose UI Test. `room-testing` is in `implementation`. There is no `kotlinx-coroutines-test`, Robolectric, `androidx.test:core/rules`, or CI.
- The `debug` source set already contains `FakePlayerRepository` and `FakeRuleRepository` for previews.
- Paging is a product requirement and must remain in production exactly as it is.
- Translation coverage and exhaustive screenshot matrices are intentionally out of scope.

## Goals / Non-Goals

**Goals:**

- Make the common test path fast: JVM tests by default, Robolectric for Android resources only where the project's current SDK supports it, and a device suite only where fidelity is required.
- Establish one UI contract used by every screen: state down, events up, commands with results, navigation handled by the Root.
- Prove the contract on the two form features, which contain most of the current interaction logic.
- Make `EditOrNewPlayerViewModel` and `EditOrNewRuleViewModel` testable with hand-written fakes, without reflection or a real `Application`.
- Leave a short, copyable convention document so future features do not invent a new testing style.
- Keep the change behavior-preserving and the production surface small.

**Non-Goals:**

- Removing or redesigning paging.
- Testing the Room/DataStore/file layer in this change.
- Refactoring lists, details, settings, or onboarding screens to the new contract. They are follow-ups.
- End-to-end tests, screenshot tests, coverage thresholds, Hilt, MockK, or translation checks.
- Changing database schema, navigation behavior, or user-facing copy.
- Changing `compileSdk`, `targetSdk`, `minSdk`, or using an older SDK override for tests.

## Decisions

### 1. JVM-first with Robolectric, thin device suite later

Most tests run in `app/src/test` on the JVM. Robolectric covers Android resources and framework behavior where needed, but only if it runs on the project's current SDK. A small device suite remains for real SQLite, FileProvider, and end-to-end journeys in later changes.

Alternatives considered:

- **Device-first**: highest fidelity, but slow feedback and an emulator requirement for every UI test.
- **Pure JVM plus device UI**: avoids Robolectric, but then most UI behavior tests need an emulator, which defeats the fast-feedback goal.

Robolectric compatibility with compileSdk 37.1 is the main unknown. It is handled as a spike with a clear rule: if Robolectric cannot run on the current SDK, the Robolectric-based tests are not implemented. No SDK override, downgrade, or alternate SDK configuration is acceptable.

### 2. Unidirectional UI contract

Screens that adopt the contract follow this shape. This change applies it to the player and rule forms; the follow-up UI change applies it to lists, details, settings, and onboarding.

```kotlin
@Composable
fun FeatureScreen(
    uiState: FeatureUiState,
    onEvent: (FeatureEvent) -> Unit,
    onSave: () -> FeatureFieldID?,      // only when a command needs a result
    onNavigateToX: (Int) -> Unit,       // navigation stays in the Root
    onNavigateBack: () -> Unit,
)
```

- The Root owns the ViewModel, collects `uiState` and `effects`, and passes callbacks.
- The screen never receives a ViewModel and never collects a `StateFlow`.
- `uiState` goes down; `onEvent` goes up.
- Navigation is a Root concern. The ViewModel may emit a generic `UiEffect.NavigateBack`, but it does not know routes.
- The screen keeps UI-only state such as `BringIntoViewRequester`, scroll behavior, and `SnackbarHostState`.

Alternatives considered:

- **Keep passing the ViewModel**: simplest today, but blocks screen tests and previews.
- **Pass individual values instead of `uiState`**: avoids a state object, but produces large signatures and makes previews and tests cumbersome.
- **Route everything through `onEvent`**: uniform, but a save action needs a synchronous result to decide which field to scroll to; it would require an extra effect and Root plumbing.

### 3. `onSave` is a command, not an event

`onSave` returns the first invalid field identifier, or `null` when the save was accepted. The screen uses that value only to bring the field into view. This keeps validation in the ViewModel and avoids a `ScrollToField` effect that the Root would have to forward back to the screen.

This is not a second state channel: `onEvent` mutates state, `onSave` asks a synchronous question.

### 4. One sealed event type per feature

Each feature defines its own `sealed interface`, for example `PlayerFormEvent`, `RuleFormEvent`, `PlayersEvent`, and `SettingsEvent`. There is no global `AppEvent`. Set-rule sections keep the existing `SetRulesFormCallbacks` bundle, which is already a narrow, testable contract.

### 5. Apply the contract to forms first

The player and rule forms are the most logic-heavy screens and the best proof of the contract. Lists, details, settings, and onboarding are deliberately deferred to a follow-up change where their UI behavior tests will live. This keeps this change reviewable and avoids a big-bang refactor without tests.

### 6. Fakes and builders over mocks and reflection

Tests use hand-written configurable fakes, test data builders, and a small event recorder. The existing `debug` fakes are extended with injectable state and queued results, keeping their defaults for previews. No MockK and no reflection are introduced.

Alternatives considered:

- **MockK**: flexible, but hides interactions and adds a dependency for behavior that simple fakes model better.
- **A separate test-fixtures module**: cleaner in a multi-module project, but unnecessary for this single-module app.

### 7. Test levels and a deliberate budget

- **Mandatory now**: L1 pure logic, L2 ViewModel behavior.
- **Phased**: L3 data layer and L4 screen behavior in follow-up changes.
- **Optional**: L5 screenshots and L6 end-to-end, only for critical components and journeys.
- **Not tested**: data classes, getters, generated icons, layout details, static country data, and the internals of `UiEffectChannel`.
- **No coverage threshold**: the suite is a safety net, not a number-chasing exercise.

### 8. Paging stays untouched

No production paging code changes. Future tests will use `paging-testing` for the `PagingSource`/`Pager` and `PagingData.from(...)` when a screen test needs `LazyPagingItems`. If `paging-testing` conflicts with the current Paging version, paging will be covered by DAO tests and one end-to-end journey rather than forcing a fragile harness.

### 9. Player form dependencies become injectable

`EditOrNewPlayerViewModel` receives:

- `PlayerRepository` (interface), not `PlayerRepositoryImpl`.
- `PhotoStore` (small interface wrapping `AppFileManager` persistence and deletion).
- `UiMessageManager` as today.

The production `AppModule` provides the real implementations. Tests provide fakes. This removes `MyApplication` from the ViewModel and makes save, photo-failure, and cleanup paths testable.

### 10. Test layout and tooling

```text
app/src/test/java/com/guimor/tennisumpire/
  testing/
    fakes/
    builders/
    rules/MainDispatcherRule.kt
    recording/EventRecorder.kt
  domain/validation/
  feature/players/form/
  feature/rules/form/
```

The tests mirror the production package. Names follow `<ClassUnderTest>Test` and behavior-oriented backtick method names. Android resources are enabled for unit tests with `testOptions.unitTests.isIncludeAndroidResources = true`; `room-testing` moves to test configurations. Robolectric is added only if the spike passes on the current SDK; the smoke test makes that decision explicit instead of discovering it late.

### 11. Documentation is part of the foundation

`docs/testing.md` contains the contract, the level table, the folder layout, the per-feature checklist, the commands, and the explicit "do not test" list. If `AGENTS.md` does not exist, create a minimal one that links to the document.

## Risks / Trade-offs

- **Robolectric may not support compileSdk 37.1 yet** → Run a small spike first. If it fails on the current SDK, do not add Robolectric and do not implement the Robolectric-based tests. Remove the dependency, the smoke test, and the unit-test resource flag if nothing else uses it, and record the limitation in `docs/testing.md`. Do not use `@Config(sdk = ...)`, do not change `compileSdk`/`targetSdk`/`minSdk`, and do not move the test to a different SDK.
- **Robolectric resources are not configured correctly** → Add a smoke test that resolves an app string and a Compose resource. This catches the `isIncludeAndroidResources` setup immediately.
- **`validationDebounce` depends on `viewModelScope` and the Main dispatcher** → Use `MainDispatcherRule` with `StandardTestDispatcher` and virtual time (`advanceTimeBy(1_250)`). If the debounce proves flaky, inject the dispatcher or the delay as a follow-up; do not add `Thread.sleep`.
- **`android.net.Uri` appears in the photo event** → Most L2 tests avoid it or pass `null`; the specific photo event test runs under Robolectric. This is acceptable because the photo path is Android-specific.
- **The UDF refactor could change behavior** → Keep the existing characterization test until the new tests pass, compare states before and after, and review the diff as behavior-preserving. Remove the reflection test only after the replacement is green.
- **Dependency versions may not align with Kotlin 2.4.20 / AGP 9.2.1** → Resolve versions against the build's resolved coroutines version, verify with `dependencyInsight`, and keep the smoke test as the gate.
- **Extending the `debug` fakes may affect previews** → Preserve their default constructors and default data; add configuration only through optional constructor parameters.
- **No CI means the suite can rot** → Document `./gradlew :app:testDebugUnitTest` as the local gate. CI is a follow-up, not a hidden requirement of this change.
- **`skip_specs: true`** → Justified because the change is tooling, docs, and a behavior-preserving testability refactor. If implementation reveals a real product behavior change, stop and expand the change with a capability spec instead of hiding it.

## Migration Plan

1. Add the non-Robolectric test dependencies and source-set configuration. Run the Robolectric spike on the current SDK: if it passes, keep the dependency and smoke test; if it fails, remove Robolectric and skip the Robolectric-based tests. Verify with `./gradlew :app:testDebugUnitTest`.
2. Add `MainDispatcherRule`, fakes, builders, the event recorder, and `docs/testing.md`; verify a sample test uses them.
3. Refactor the player form ViewModel, Root, and screen to the UDF contract; add L1/L2 tests; verify the player flow and the suite.
4. Refactor the rule form ViewModel, Root, and screen to the UDF contract; add L2 tests; verify the rule flow and the suite.
5. Remove the template tests and the reflection-based characterization test; run the full `testDebugUnitTest` suite and a production `assembleDebug` compile.

Rollback is straightforward: revert the production refactor commit independently of the test foundation commit. The dependency and documentation work has no runtime impact.

## Open Questions

None. The only unresolved technical unknown is Robolectric's SDK 37.1 support. The rule is fixed: if it does not run on the current SDK, the Robolectric-based tests are not implemented and the SDK is not changed.

## Implementation verification

Diff review against the base branch confirmed:

- No production paging configuration, database schema, migration, navigation route, or user-facing copy was changed by this change. Unrelated string-resource edits were already present in the working tree before this change and were not touched.
- `compileSdk`, `targetSdk`, and `minSdk` are unchanged. No test overrides the SDK.
- The only build changes are test dependencies (coroutines-test, AndroidX test core/rules, Robolectric, and `room-testing` moved to test configurations), the unit-test resources flag, and the JDK export Robolectric needs.
- `./gradlew :app:testDebugUnitTest :app:assembleDebug` passes, and the suite includes the new form, validator, and mapper tests.
