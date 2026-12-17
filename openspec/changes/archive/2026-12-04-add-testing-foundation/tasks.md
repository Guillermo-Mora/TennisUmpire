# Tasks

## 1. Test Foundation

- [x] 1.1 Add the non-Robolectric test dependencies in `gradle/libs.versions.toml` and `app/build.gradle.kts`: `kotlinx-coroutines-test` and `androidx.test:core`/`rules`; move `room-testing` to `testImplementation`/`androidTestImplementation` and resolve versions against the versions already used by the build. Verify with `./gradlew :app:dependencies --configuration debugUnitTestRuntimeClasspath` and a clean `:app:testDebugUnitTest` run.
- [x] 1.2 Run the Robolectric spike on the project's current SDK: enable `testOptions.unitTests.isIncludeAndroidResources = true`, add Robolectric, and add a smoke test that resolves an app string and an Android resource. If it passes, keep the dependency and smoke test. If it does not run on the current SDK, remove Robolectric, the smoke test, and the unit-test resource flag if nothing else uses it, and record in `docs/testing.md` that the Robolectric-based tests are not implemented. Do not use `@Config(sdk = ...)`, do not move the test to a different SDK, and do not change `compileSdk`, `targetSdk`, or `minSdk`. Verify the resulting `./gradlew :app:testDebugUnitTest` passes.
- [x] 1.3 Add `MainDispatcherRule` with a `StandardTestDispatcher` and a smoke test that uses it. Verify the test controls `Dispatchers.Main` and passes under `./gradlew :app:testDebugUnitTest`.

## 2. Shared Test Support and Conventions

- [x] 2.1 Add configurable `PlayerBuilder`, `RuleBuilder`, and `SetRulesBuilder` test data builders with realistic defaults. Verify at least one test uses them and `./gradlew :app:testDebugUnitTest` compiles and passes.
- [x] 2.2 Extend the existing `debug` `FakePlayerRepository` and `FakeRuleRepository` with injectable in-memory data, queued results, and failure injection while preserving their default constructors for previews; add a `FakePhotoStore`. Verify `:app:assembleDebug` still compiles the previews and a test can simulate a persistence failure.
- [x] 2.3 Add small test recorders for screen events, ViewModel messages, and one-shot effects. Verify a sample test records an event, a success message, and a `NavigateBack` effect without reflection or real delays.
- [x] 2.4 Write `docs/testing.md` with the test-level table, folder layout, naming rules, fakes/builders guidance, paging-testing approach, the copyable per-feature checklist, the commands to run, the explicit "do not test" list, and the rule that no test may change or override the project SDK. Create `AGENTS.md` with a link to the document if it does not exist. Verify the documented commands (`./gradlew :app:testDebugUnitTest`) run as written.
- [x] 2.5 Add a short README section or comment in `app/src/test/.../testing/` explaining that the `debug` fakes are shared with previews and only the `testDebugUnitTest` variant is supported. Verify a new contributor can find the fakes, builders, and rule from the document alone.

## 3. Player Form Contract and Tests

- [x] 3.1 Add the `PhotoStore` interface and an `AppPhotoStore` implementation that wraps the existing `AppFileManager` persistence and deletion; provide it through `AppModule`. Verify `./gradlew :app:assembleDebug` compiles and `EditOrNewPlayerViewModel` no longer imports `MyApplication`.
- [x] 3.2 Add the `PlayerFormEvent` sealed interface and refactor `EditOrNewPlayerViewModel` to depend on `PlayerRepository` and `PhotoStore`, expose `onEvent` and `onSave`, and keep field setters private. Verify `./gradlew :app:assembleDebug` compiles and the ViewModel has no direct `PlayerRepositoryImpl` or file-manager dependency.
- [x] 3.3 Refactor `PlayerFormRoot` to collect `uiState` and `effects` and pass `onEvent`, `onSave`, and navigation callbacks; refactor `EditOrNewPlayerScreen` to remove the `viewModel` parameter and emit events. Verify the debug preview still compiles and the screen no longer references `EditOrNewPlayerViewModel`.
- [x] 3.4 Add `ValidationRulesTest` covering valid numbers, zero, decimals with comma and dot, negative values, blank strings, and malformed input. Verify the boundary cases pass.
- [x] 3.5 Add `PlayerFormValidatorTest` and `PlayerFormMapperTest` covering required/optional fields, blank values, invalid numbers, comma/dot normalization, every mapped field, and the empty photo case. Verify both tests pass.
- [x] 3.6 Add `EditOrNewPlayerViewModelTest` covering initial state, each `onEvent`, validation with virtual time, `onSave` returning the first invalid field, save success, repository failure, photo-persistence failure, edit loading, success message, and `NavigateBack`. Verify the test class passes with `MainDispatcherRule`.
- [x] 3.7 Replace the reflection-based `PlayerFormCharacterizationTest` with the behavior tests and remove its reflection. Verify `grep -R "getDeclaredField\\|getDeclaredMethod" app/src/test` finds no reflection and the suite passes.

## 4. Rule Form Contract and Tests

- [x] 4.1 Add the `RuleFormEvent` sealed interface and refactor `EditOrNewRuleViewModel` to expose `onEvent` and `onSave`, keep the rule-level setters private, and keep `SetRulesFormCallbacks` as the set-section contract. Verify `./gradlew :app:assembleDebug` compiles and the ViewModel's public surface is `uiState`, `effects`, `onEvent`, `onSave`, and the two callbacks bundles.
- [x] 4.2 Refactor `RuleFormRoot` and `EditOrNewRuleScreen` to remove the `viewModel` parameter and pass `uiState`, `globalSetRulesCallbacks`, `decidingSetRulesCallbacks`, `onEvent`, `onSave`, and navigation callbacks. Verify the debug preview still compiles and the screen no longer references `EditOrNewRuleViewModel`.
- [x] 4.3 Extend the L1 rule form tests where coverage is missing: `RuleFormLimitsTest` for increment/decrement edges, `EditOrNewRuleMappersTest` for the server-change round trip and defaults, and any `RuleFormEvent` validation helper. Verify the tests pass.
- [x] 4.4 Add `EditOrNewRuleViewModelTest` covering initial state, rule-name validation with virtual time, sets quantity type and quantity transitions, deciding-set enable/disable, save success, repository failure, edit loading, success message, and `NavigateBack`. Verify the test class passes with `MainDispatcherRule`.
- [x] 4.5 Verify the rule form preserves the existing persisted behavior by comparing the constructed `Rule` and `SetRules` values before and after the refactor in the tests. Verify no default or asymmetry changes appear.

## 5. Cleanup and Integration Verification

- [x] 5.1 Remove `ExampleUnitTest` and replace or fix `ExampleInstrumentedTest` so it asserts the real `com.guimor.tennisumpire` package. Verify `./gradlew :app:compileDebugAndroidTestKotlin` compiles and the unit template no longer exists.
- [x] 5.2 Run `./gradlew :app:testDebugUnitTest :app:assembleDebug` and confirm the full suite and production build pass. Verify the test report shows the new form, validator, and mapper tests and no failures.
- [x] 5.3 Review the diff to confirm there are no changes to paging configuration, database schema, navigation behavior, user-facing copy, or SDK configuration (`compileSdk`, `targetSdk`, `minSdk`, or test SDK overrides). Verify with `git diff` against the base branch and a short note in the change.
- [x] 5.4 Update `docs/testing.md` with the Robolectric outcome (kept or dropped) and confirm the documented commands match the actual Gradle tasks.

## Workflow follow-up

- Archive the change after review when all tasks are complete.
- Create follow-up changes for the data-layer tests, the UI behavior tests for lists/details/settings, and the optional end-to-end or screenshot suite. They must apply the contract defined in `docs/testing.md`.
