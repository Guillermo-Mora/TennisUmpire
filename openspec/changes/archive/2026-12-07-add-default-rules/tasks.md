# Tasks

## 1. Batch insert in the rule data layer

- [x] 1.1 Add `insertRules(rules: List<Rule>)` to `RuleDao` with `@Transaction` and
  `OnConflictStrategy.IGNORE`. Verify `./gradlew :app:compileDebugKotlin` succeeds, which proves
  Room KSP accepted the batch query.
- [x] 1.2 Add `insertRules(rules: List<Rule>): MutationResult` to `RuleRepository` and implement
  it in `RuleRepositoryImpl` by delegating to the DAO and mapping `SQLiteConstraintException` to
  `OperationError.AlreadyExists`, matching the existing per-row methods. Verify
  `./gradlew :app:compileDebugKotlin` succeeds.
- [x] 1.3 Extend `FakeRuleRepository` with the same batch method: assign uids to `uid == 0`
  entries, skip names that already exist (mirroring `IGNORE`), and honour `enqueueInsertResult`
  / `failNextInsert`. Verify the existing `FakeRepositoriesTest` and previews still pass.
- [x] 1.4 Add a Room test that inserts a batch twice and inserts a batch over an existing
  name, asserting the row count and that the pre-existing row is unchanged. Verify
  `./gradlew :app:testDebugUnitTest --tests '*RuleDaoInsertRules*'` passes. If Robolectric
  cannot open an in-memory database, move this one test to `androidTest` beside `MigrationTest`
  instead of changing the test infrastructure.

## 2. The default rules declaration

- [x] 2.1 Create `data/local/rule/DefaultRules.kt` with `object DefaultRules { val all: List<Rule> }`
  holding one commented example entry and no real rows, leaving `uid` at its default 0. Verify
  `./gradlew :app:compileDebugKotlin` succeeds and the file contains no hand-written SQL.
- [x] 2.2 Add an L1 test asserting every default has a non-blank name, that names are unique,
  and that `BEST_OF` rules have an even `setsQuantity` of at least 2 while `FIXED_QUANTITY` rules
  carry no deciding set. Verify `./gradlew :app:testDebugUnitTest --tests '*DefaultRulesTest*'`
  passes. The test must tolerate the empty placeholder list.

## 3. The persisted seeding flag

- [x] 3.1 Add `DEFAULT_RULES_SEEDED = booleanPreferencesKey("default_rules_seeded")` to
  `PreferencesDataStoreKeys`, with a comment stating that the boolean means "ever seeded" and
  that adding defaults in a future release requires an integer version instead. Verify
  `./gradlew :app:compileDebugKotlin` succeeds.
- [x] 3.2 Add `areDefaultRulesSeeded(): Boolean` and `markDefaultRulesSeeded()` to
  `UserPreferencesRepository`, leaving `UserPreferences` untouched. Verify
  `./gradlew :app:compileDebugKotlin` succeeds and `grep -n "defaultRules" app/src/main/java/com/guimor/tennisumpire/data/preferences/UserPreferences.kt` returns nothing.
- [x] 3.3 Add tests to `UserPreferencesRepositoryTest` covering the default `false` value and
  the round trip after `markDefaultRulesSeeded()`, using the existing `FakePreferencesDataStore`.
  Verify `./gradlew :app:testDebugUnitTest --tests '*UserPreferencesRepositoryTest*'` passes.

## 4. The initializer

- [x] 4.1 Create `data/local/rule/DefaultRulesInitializer.kt` with
  `suspend fun ensureDefaults()`: return immediately when the flag is true, otherwise insert
  `DefaultRules.all`, and mark the flag only when the result is a success. Wrap the body so an
  unexpected exception is logged and not rethrown. Verify `./gradlew :app:compileDebugKotlin`
  succeeds.
- [x] 4.2 Add L2 tests with `FakeRuleRepository` + `FakePreferencesDataStore` covering: flag
  false inserts every default and sets the flag; flag true inserts nothing; a failed insert
  leaves the flag false and does not throw. Verify
  `./gradlew :app:testDebugUnitTest --tests '*DefaultRulesInitializerTest*'` passes.

## 5. Application wiring

- [x] 5.1 Provide a `@Singleton CoroutineScope` from `AppModule` built as
  `CoroutineScope(SupervisorJob() + Dispatchers.Default)`, and provide
  `DefaultRulesInitializer` from the existing `RuleRepository` and `UserPreferencesRepository`.
  Verify `./gradlew :app:assembleDebug` succeeds, which compiles the Hilt graph.
- [x] 5.2 Inject the scope and the initializer into `MyApplication` and launch
  `ensureDefaults()` in `onCreate()` **after** `super.onCreate()`, with no blocking and no
  `runBlocking`. Verify `grep -n "runBlocking" app/src/main/java/com/guimor/tennisumpire/di/MyApplication.kt` returns nothing and `NavigationRoot.kt` is unchanged by this change.

## 6. Integration verification

- [x] 6.1 Run `./gradlew :app:testDebugUnitTest` and confirm every L1/L2 test and the existing
  Robolectric classes pass, including the new `DefaultRules` and initializer tests.
- [x] 6.2 Run `./gradlew :app:assembleDebug` and confirm the debug APK builds, which also
  compiles the previews that construct the fakes directly.
- [ ] 6.3 On a freshly installed build (uninstall first), confirm the rules list shows the
  declared defaults, that a second launch does not duplicate them, and that deleting one and
  relaunching does not restore it.
- [x] 6.4 Run `openspec validate add-default-rules --strict` and confirm the change validates.

## Workflow follow-up

- Archive the change after the project's review requirements are satisfied.
- Verify the archived result.
