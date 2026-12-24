# Testing reference

Read this before writing or modifying tests.

`./gradlew :app:testDebugUnitTest` must pass before every commit. The suite is a safety net, not
a coverage target; do not add coverage thresholds.

## Layout and tools

- Tests mirror production under `app/src/test/java/com/guimor/tennisumpire/`.
- Shared support lives in `testing/`: builders (`PlayerBuilder`, `RuleBuilder`,
  `SetRulesBuilder`), recorders (`EventRecorder`, `EffectRecorder`, `UiMessageRecorder`),
  `MainDispatcherRule`, and `FakePreferencesDataStore`.
- Shared fakes live in the **debug** source set (`app/src/debug/...`): `FakePlayerRepository`,
  `FakeRuleRepository`, `FakeMatchRepository`, `FakeSurfaceRepository`, `FakePhotoStore`. They are also used by Android Studio previews, so keep
  their no-argument constructors and default preview data. Tests may use them; `androidTest`
  must not depend on debug fakes.
- Prefer builders and hand-written fakes over mocks. No MockK in this project.
- No reflection (`getDeclaredField`, `isAccessible`), no `Thread.sleep`, no real delays.
- Test class `<ClassUnderTest>Test`; method names in backticks describing the behaviour.

## What to test

- L1 pure logic: validators, mappers, filters, search normalization, limits, formatters.
- L2 ViewModel behaviour: initial state, every event, save success / first invalid field /
  repository failure, messages, one-shot effects.
- Data (L3) and Compose screen (L4) coverage is still a follow-up. Existing instrumented tests
  are `MigrationTest` and `MainSearchFieldTest`; `RuleRepositoryInsertRulesTest` and the
  repository duplicate-name tests run on the JVM via Robolectric with an in-memory Room database.
- Use virtual time: `runTest(mainDispatcherRule.testDispatcher)`, launch collectors in
  `backgroundScope`, then `runCurrent()` / `advanceUntilIdle()` / `advanceTimeBy(...)`.
  Search debounce is `300ms`; form validation debounce is `1250ms` (`advanceTimeBy(1_250)`).
- Paging tests use `paging-testing`: collect the flow, then `Flow<PagingData<T>>.asSnapshot()`.

## SDK and Robolectric

- Tests must run against the project SDK (`compileSdk 37.1`, `targetSdk 37`, `minSdk 28`).
  Never use `@Config(sdk = ...)`, never change the project SDK, never move a test to another SDK.
- Robolectric 4.18.1 is kept because it works on the project SDK. Unit-test JVMs already get
  `--add-exports=java.base/jdk.internal.access=ALL-UNNAMED` from `app/build.gradle.kts` (required
  on the current JDK), and `isIncludeAndroidResources = true` is set. Don't remove either while
  Robolectric exists.
- If Robolectric stops working on the project SDK, remove it and its smoke test instead of
  pinning an SDK.
- Most L1/L2 tests are plain JVM tests. Use Robolectric only for Android behaviour (`Uri`,
  resources, framework classes) or in-memory Room.

## Do not test

Data classes and generated `copy`/`equals`/`toString`, generated icon code, static country data,
layout padding/colours, exact strings already in resources, `UiEffectChannel` internals,
framework behaviour the framework guarantees, translation matrices, or exhaustive screenshots.

Per-feature checklist: L1 for validators/mappers/limits/search; L2 for initial state and each
event, search (blank query restores the list and, for paged lists, the debounced latest query),
save outcomes, messages/effects; UI contract respected; builders/fakes used; tests green.