# Proposal

## Why

A fresh install ships an empty `Rule` table, so a new user opens the app and has to build
every rule from scratch before they can umpire a single match. The app already models rules
completely; what is missing is a starting set. Seeding a small curated set on first launch
turns an empty list into a usable app without asking the user to invent rule configuration
they may not know.

## What Changes

- Add `DefaultRules`: a plain Kotlin `List<Rule>` that declares the default rows. This is the
  only file a maintainer edits to change what a new install starts with.
- Add `DefaultRulesInitializer`: reads a persisted flag, inserts `DefaultRules` when the flag
  is false, and sets the flag only after a successful insert. It never propagates a failure.
- Add `RuleDao.insertRules(rules: List<Rule>)` with `@Transaction` and
  `OnConflictStrategy.IGNORE`, so a partial or repeated run cannot abort the batch on the
  `name` unique index. Expose it through `RuleRepository` so the initializer depends on the
  repository, and extend `FakeRuleRepository` to model the same batch semantics.
- Add a `default_rules_seeded` boolean to `PreferencesDataStoreKeys` and read/write methods on
  `UserPreferencesRepository`. The flag is internal bookkeeping and does **not** become part of
  the `UserPreferences` model that feeds the settings screen.
- Provide an application-scoped `CoroutineScope(SupervisorJob() + Dispatchers.Default)` and
  launch the initializer from `MyApplication.onCreate` **without blocking**. The first screen
  decision keeps its existing blocking read; seeding does not join it.
- No Room schema change, no database version bump, no migration.

## Capabilities

### New Capabilities

- `rule-defaults`: what a new install starts with, that the defaults are inserted exactly once,
  that a failed attempt is retried on the next launch, and that rules the user deletes stay
  deleted.

### Modified Capabilities

None. `ui/mvi-contract` is unaffected: seeding is background data work with no screen
contract, navigation or effect changes.

## Impact

- `app/src/main/java/com/guimor/tennisumpire/data/local/rule/DefaultRules.kt` (new).
- `app/src/main/java/com/guimor/tennisumpire/data/local/rule/DefaultRulesInitializer.kt` (new).
- `app/src/main/java/com/guimor/tennisumpire/data/local/rule/RuleDao.kt` (batch insert).
- `app/src/main/java/com/guimor/tennisumpire/data/local/rule/RuleRepository.kt` and
  `app/src/main/java/com/guimor/tennisumpire/data/local/rule/RuleRepositoryImpl.kt` (batch
  insert on the repository contract).
- `app/src/debug/java/com/guimor/tennisumpire/data/local/rule/FakeRuleRepository.kt` (batch
  insert that mirrors the conflict and uid behaviour).
- `app/src/main/java/com/guimor/tennisumpire/data/preferences/PreferencesDataStoreKeys.kt`.
- `app/src/main/java/com/guimor/tennisumpire/data/preferences/UserPreferencesRepository.kt`.
- `app/src/main/java/com/guimor/tennisumpire/di/AppModule.kt` (application scope provider).
- `app/src/main/java/com/guimor/tennisumpire/di/MyApplication.kt` (launch the initializer).
- New unit tests under `app/src/test/java/com/guimor/tennisumpire/data/local/rule/`, reusing
  `FakeRuleRepository` and `FakePreferencesDataStore`.
- Untouched: `navigation/NavigationRoot.kt`, `UserPreferences`, `RulesViewModel`, the rules
  screens, the Room schema, and `roomSchemas/*.json`.
