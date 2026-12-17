# Proposal

## Why

The app has about 15.6k lines of production Kotlin across 218 files, but only 16 tests. Eight of the nine ViewModels have no tests, and there is no coverage for the data layer, screens, navigation, or end-to-end flows. Adding a test is expensive today because screens depend on concrete ViewModels, `EditOrNewPlayerViewModel` reaches into `MyApplication` and `PlayerRepositoryImpl`, and the test tooling (coroutines-test, Robolectric) is missing. Without a shared contract, every new feature will solve testing differently.

## What Changes

- Add a JVM-first test foundation: `kotlinx-coroutines-test`, AndroidX test core/rules, and the required test source-set configuration; adopt Robolectric only if it runs on the project's current SDK; move `room-testing` out of `implementation`.
- Do not change `compileSdk`, `targetSdk`, `minSdk`, or any test SDK override. If Robolectric cannot run on the current SDK, the Robolectric-based tests are not implemented and the dependency is removed.
- Add shared test support: `MainDispatcherRule`, configurable fakes, test data builders, and an event recorder under `app/src/test/.../testing/`.
- Document the per-feature testing contract in `docs/testing.md`: test levels, folder layout, naming, mandatory versus optional tests, and a copyable checklist.
- Introduce a unidirectional UI contract for screens: the screen receives `uiState`, `onEvent`, command callbacks with a synchronous result (`onSave`), and navigation callbacks. The Root owns the ViewModel, collects state and effects, and passes callbacks.
- Apply the contract to the two form features first, so the forms no longer receive a ViewModel:
  - `EditOrNewPlayerViewModel` depends on the `PlayerRepository` interface and a `PhotoStore` abstraction instead of `PlayerRepositoryImpl` and `MyApplication`; expose `onEvent` and `onSave`; keep field setters private.
  - `EditOrNewRuleViewModel` exposes `onEvent` and `onSave`; the existing `SetRulesFormCallbacks` remains the contract for the set-rule sections.
  - `EditOrNewPlayerScreen` and `EditOrNewRuleScreen` lose the `viewModel` parameter.
- Add L1 tests for the validators and mappers, and L2 tests for both form ViewModels: initial state, each event, validation, save success and failure, edit loading, messages, and effects.
- Replace the reflection-based `PlayerFormCharacterizationTest` with behavior tests driven through the public `onEvent`/`onSave` API.
- Remove the `2 + 2` template unit test and the incorrect package assertion in `ExampleInstrumentedTest`.
- Leave paging, database schema, navigation behavior, and UI copy unchanged. Paging keeps its current production configuration; this change only prepares the shared test approach.

**BREAKING**: none. The UI contract change is internal and intended to preserve behavior.

## Capabilities

### New Capabilities

None. This is a testing, tooling, and testability refactor with no intended product requirement change. The change opts out of specs with `skip_specs: true` in `.openspec.yaml`.

### Modified Capabilities

None.

## Impact

- Build: `app/build.gradle.kts`, `gradle/libs.versions.toml`, and test options for Android resources in unit tests. No SDK versions or SDK overrides change.
- Test sources: new shared support under `app/src/test/java/com/guimor/tennisumpire/testing/`, new form tests, and cleanup of the template tests.
- Production: `EditOrNewPlayerViewModel`, `EditOrNewRuleViewModel`, their Roots, and their screens; a small `PhotoStore` abstraction and the `PlayerRepository` interface type in the player form ViewModel. No paging, schema, navigation, or copy changes.
- Documentation: new `docs/testing.md`; link it from `AGENTS.md` (create the file if it does not exist).
- Follow-ups, not part of this change: data-layer tests, UI behavior tests for lists/details/settings, and end-to-end or screenshot tests. They will apply the same contract.
