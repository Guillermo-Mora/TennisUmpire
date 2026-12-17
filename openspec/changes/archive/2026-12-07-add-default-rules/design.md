# Design

## Context

See `proposal.md` — Why. Current state that shapes the approach:

- `AppDatabase` is Room 2.8.5 on `AndroidSQLiteDriver`, `version = 2`, built once in
  `di/AppModule.kt`. The database opens lazily on the first query, not at `build()`.
- `Rule` has `@PrimaryKey(autoGenerate = true) val uid: Int = 0` and a **unique index on
  `name`**. `SetRules` is embedded twice with the `set_` and `deciding_set_` prefixes, and the
  enums are stored as `TEXT`. The generated `Rule` table has 20 columns.
- `RuleDao` only has a per-row `insertRule(rule)`. `RulesViewModel` collects
  `getAllRules(): Flow<List<Rule>>`, so Room invalidation already pushes new rows to an open
  list.
- `UserPreferencesRepository` is a concrete class over `DataStore<Preferences>`, with keys in
  `PreferencesDataStoreKeys` and a `UserPreferences` model that feeds `SettingsUiState`.
  Unit tests already build it with `FakePreferencesDataStore`.
- `MyApplication` is `@HiltAndroidApp`; Hilt injects its fields after `super.onCreate()`.
- `NavigationRoot` performs one documented blocking preferences read to choose the start route
  before composing anything.

## Goals / Non-Goals

**Goals**

- Default rules declared as ordinary `Rule` values in a single file, with no hand-written SQL.
- Inserted exactly once per install, retried if an attempt fails, and never restored after the
  user deletes them.
- Zero effect on the startup path and on the screen contract.
- Verifiable with unit tests using the fakes the project already has.

**Non-Goals**

- Database migration, schema change, or version bump. The app has not shipped; this targets
  fresh installs only.
- Changing `NavigationRoot`, `UserPreferences`, `RulesViewModel`, or the rules screens.
- A "restore defaults" action in the UI.
- Localizing default rule names.
- Delivering new defaults to installs that already seeded.

## Decisions

### 1. A persisted flag in DataStore, not a `RoomDatabase.Callback.onCreate`

`DefaultRulesInitializer` reads `default_rules_seeded`; when it is false it inserts the
defaults and then sets it to true.

**Why:** `onCreate` fires once per database file and **cannot retry**. If the process dies
between the schema being created and the insert landing, that install has an empty rules table
forever. A flag is retried on every launch until it is set, which turns a one-shot guarantee
into an eventually-satisfied one. It also gives the required product behavior for free: once
the flag is true, a rule the user deletes is never recreated.

**Alternatives rejected:**

- `Callback.onCreate` + a deferred DAO insert (the documented Room prepopulation pattern).
  Needs a `lateinit` database reference or a `Provider` plus an ad-hoc `CoroutineScope`, cannot
  retry, and cannot be unit tested.
- `if (rules.isEmpty())` on every launch. Self-healing, but resurrects rules the user deleted.
- `createFromAsset`. A prepackaged database must be regenerated whenever the schema changes and
  ships a binary blob for a handful of rows.
- A `MIGRATION_2_3` that inserts the rows. Runs once per upgrade, which is the wrong trigger,
  and it would also hit installs that never asked for defaults.

### 2. Fire-and-forget from `MyApplication.onCreate`, not the blocking startup read

`AppModule` provides an application-scoped `CoroutineScope(SupervisorJob() + Dispatchers.Default)`
and `MyApplication.onCreate` calls `appScope.launch { initializer.ensureDefaults() }` after
`super.onCreate()`.

**Why:** choosing the start route is a decision someone has to wait for; seeding is work nobody
waits for. Putting it in `NavigationRoot`'s existing `runBlocking` would add a database write to
the first frame and couple data seeding to navigation. `Dispatchers.Default` is enough because
Room dispatches its own queries and DataStore performs its own file IO.

**Why the resulting race is harmless:** on a fresh install the first screen is onboarding, so
the user cannot reach the rules list before the insert completes; and if they somehow did,
`getAllRules()` is a Room `Flow` that re-emits when the rows land. No refresh is needed.

**Alternative rejected:** `runBlocking` in `NavigationRoot` — guaranteed ordering, but it
blocks the first frame for a write that changes nothing the user is looking at.

### 3. Insert first, then flag, inside a transaction, swallowing failures

`RuleDao.insertRules(rules)` is annotated `@Transaction` and uses
`OnConflictStrategy.IGNORE`. `RuleRepository` exposes it as
`insertRules(rules): MutationResult`, mirroring the per-row `insertRule`. The initializer
inserts, and only then writes the flag. The whole body is wrapped so a failure is logged and not
rethrown.

**Why:** the flag is the only thing that stops a re-insert, so writing it before the insert
would convert a transient failure into a permanently empty table. `IGNORE` covers the two cases
where a name already exists: a retry after the process died between insert and flag, and a rule
the user created with the same name before seeding ran. `@Transaction` makes "success" mean
"every row landed", so the flag never marks a half-applied batch as done.

**Why the repository and not the DAO:** the initializer is application logic, and
`FakeRuleRepository` already exists with result enqueueing and `failNextInsert`. Depending on the
DAO would force a real Room database into the test or a hand-written fake DAO with seven
methods.

### 4. The flag is not part of `UserPreferences`

`PreferencesDataStoreKeys` gains `DEFAULT_RULES_SEEDED`, and `UserPreferencesRepository` gains
`areDefaultRulesSeeded()` / `markDefaultRulesSeeded()`.

**Why:** `UserPreferences.LoadedUserPreferences` is mapped into `SettingsUiState` and rendered by
the settings screen. An internal data-maintenance bit there would leak into that UI and its
tests for no benefit.

### 5. `DefaultRules` is a plain list of `Rule` values

`object DefaultRules { val all: List<Rule> = listOf(...) }` in `data/local/rule/`. No builders,
no DSL, no resource indirection.

**Why:** the maintainer writes the rows literally, and `Rule` already defaults `uid` to 0
(`autoGenerate`), `favourite` to false and `decidingSetRules` to null. A builder layer would add
a second way to express the same data. `uid` must stay 0 so Room assigns it and never collides
with a user-created row.

**Accepted consequence:** the names are stored in the language the device used at first launch,
because they are data, not resources. The defaults are proper nouns ("ITF Standard"), so this is
acceptable; localizing them would require storing a resource reference in the entity.

## Risks / Trade-offs

- **The boolean is a one-way door.** It means "ever seeded", so a future release cannot add a
  default rule. → Deliberate; the upgrade path is an integer `default_rules_version` and a `<`
  comparison. Recorded in a comment on the key, not implemented now.
- **The flag and the table can disagree.** → `IGNORE` makes the "table has rows but flag is
  false" direction harmless. The opposite (flag true, table empty) needs a manual wipe of one
  store, and the user can always create rules by hand.
- **A seeding failure is invisible.** → By design; log it and leave the flag false. A snackbar
  on first launch for background data maintenance would be noise.
- **Default names reserve rows in a unique index.** → Same behavior the editor already has: a
  user cannot create two rules with the same name. If the user created that name first, seeding
  leaves their rule untouched.
- **Tests cannot observe the real `Application` timing.** → The initializer is tested directly
  with `FakeRuleRepository` + `FakePreferencesDataStore`; the `MyApplication` launch is a single
  statement that needs no test.

## Migration Plan

No database migration and no schema change. Fresh installs only. An existing development
install keeps its current rules and never seeds, because its flag is absent but its table is not
empty — `IGNORE` plus the flag write makes that a single harmless pass.

Rollback is a plain `git revert`: the unused key stays inert in DataStore.

## Open Questions

None that change the approach. Whether to localize default rule names is deferrable and only
matters if the defaults stop being proper nouns.
