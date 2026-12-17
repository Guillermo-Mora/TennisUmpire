# Design

## Context

See `proposal.md` - Why, and `specs/rule-tiebreak-start/spec.md` for the behavior contract.

Current state that shapes the approach:

- `SetRules` is embedded twice in `Rule` with the `set_` and `deciding_set_` prefixes. A new
  field therefore adds two nullable columns and changes the exported Room schema. The database
  is at version 2 with `exportSchema = true` and a committed `2.json`.
- Existing nullable set fields follow one convention: the value is `null` when the setting does
  not apply, and the form fills a default when loading. `RuleServerChangesOn` needs a
  `TypeConverter` only because it has two shapes.
- `SetRulesFormState` holds plain editable values, `EditOrNewRuleMappers` converts them to and
  from `SetRules`, and `EditOrNewRuleViewModel` applies edits through `OnSetRulesChange`.
  `RuleFormSnapshot` compares whole `SetRulesFormState` values, so new fields participate in
  unsaved-changes detection automatically.
- `SetsSection` renders the set rules card for both the normal and the deciding set. The
  set-decider row is only rendered when the set type is `GAMES`. `RuleSection` already applies
  `animateContentSize()`, so inserting or removing content inside it animates the card size.
- `RuleFormLimits` owns the numeric bounds used by the pickers. `RuleDetailsCard.SetDetails`
  renders optional set fields as detail entries.
- The project rule is: no device or emulator verification; the JVM test suite and
  `assembleDebug` are the gate.

## Goals / Non-Goals

**Goals:**

- One persisted value for the tiebreak start, with no second representation of "maximum".
- One predicate deciding where the field applies, shared by the form and the mapper.
- Keep the form, details, defaults and tests consistent with the rest of `SetRules`.
- Keep the schema change limited to two nullable integer columns and a version bump.

**Non-Goals:**

- No database migration, no backfill, no `MigrationTest` case, no `fallbackToDestructiveMigration`.
- No match-engine consumption, filters, list-card summary or search changes.
- No validation or clamping in the `Rule` entity, repositories or DAO.
- No new domain type, converter or dependency.

## Decisions

### 1. Persist a single nullable `Int`, not a two-variant type

`SetRules` gains `@ColumnInfo val tiebreakStartsOn: Int? = null`, meaning "tiebreak at N-N".
`null` means "not applicable".

**Why:** "maximum games draw" carries no information beyond the current `gamesPerSet`. Storing
it as a second variant or column would let the two diverge when `gamesPerSet` changes, and would
require a `TypeConverter` for no benefit. A single integer is also exactly what a future match
engine needs.

**Alternatives rejected:**

- A sealed `RuleTiebreakStartsOn` with `OnMaximumGamesDraw` and `GamesQuantity(n)`, persisted
  through a converter like `RuleServerChangesOn`. It models a distinction that has no
  behavioral difference for a custom value equal to `gamesPerSet`, and it doubles the stored
  representation.
- Two columns (mode + quantity). Same divergence risk with more schema surface.

### 2. Derive the editor option, but keep a transient mode in the form state

The form adds `TiebreakStartsOnOption` (`MAXIMUM_GAMES_DRAW` / `CUSTOM`) plus the editable
count. The option is form-only and is not persisted. Loading derives it: stored value equal to
the block's `gamesPerSet` is `MAXIMUM_GAMES_DRAW`, any other value is `CUSTOM`, and a missing
value is `MAXIMUM_GAMES_DRAW`.

**Why:** the segment must stay on *Custom* while the count equals `gamesPerSet`, which equality
alone cannot express. Keeping the mode transient avoids persisting a value that is derivable and
keeps the schema at one column.

**Alternative rejected:** deriving the selected segment from equality on every recomposition.
Selecting *Custom* with the seed value would immediately snap back to the default segment.

### 3. Save `gamesPerSet` at save time when the maximum option is selected

`toSetRules()` writes `gamesPerSet` for `MAXIMUM_GAMES_DRAW`, the chosen count for `CUSTOM`, and
`null` whenever the field does not apply. No event couples `gamesPerSet` changes to the stored
value.

**Why:** the maximum is a rule about the current configuration, so the value must be evaluated
when the rule is saved. Updating a second form field on every `gamesPerSet` change adds state to
keep in sync for the same result.

**Consequence:** changing `gamesPerSet` while custom is selected leaves the custom count alone;
changing it while maximum is selected changes what will be stored, which is the requested
behavior.

### 4. Every transition into custom seeds from the current `gamesPerSet`

Selecting *Custom* sets the editable count to the block's current `gamesPerSet`. The ViewModel
does not seed when the count is edited, and does not react to `gamesPerSet` changes while in
custom.

**Why:** it matches the requested "the picker comes with the games per set" behavior and keeps
the interaction free of hidden memory. A user who wants a different number edits it after
entering custom.

**Alternative rejected:** remembering the last custom value across toggles. It requires extra
transient state and makes the first value shown depend on edit history.

### 5. One shared predicate for applicability

A small helper on `SetRulesFormState` (for example `showsTiebreakStart`) expresses
`setType == GAMES && setDecider == TIEBREAK`. `SetsSection` uses it to show the control and
`toSetRules()` uses it to decide between a value and `null`.

**Why:** the `setType` check is easy to forget. When the set type is `TIEBREAK`, the form keeps
its default `setDecider = TIEBREAK` but the mapper nulls it, so a predicate that only checks the
decider would show a meaningless control in a tiebreak-only set. Sharing the predicate prevents
the two sides from drifting.

### 6. `AppDatabase` moves to version 3 with no migration

`@Database(version = 3)` and nothing else: `Migrations.kt` and `AppModule.addMigrations(...)`
keep only `MIGRATION_1_2`, and no `MigrationTest` case is added. KSP generates
`roomSchemas/.../3.json`; `2.json` stays untouched.

**Why:** the owner will uninstall the app, so no installed version-2 database has to be
upgraded. Keeping `2.json` truthful preserves the historical schema and keeps the instrumented
1-to-2 test meaningful. Writing a `MIGRATION_2_3` that nobody will run would add untested code,
and reusing version 2 would overwrite the committed schema with a different definition.

**Consequence:** updating over an existing install fails database opening until the app is
uninstalled and reinstalled. This is accepted and recorded in the migration plan.

### 7. Editor and details presentation

- The control goes inside the same `RuleSection` as the set-decider row, immediately after it,
  so `RuleSection.animateContentSize()` animates the appearance.
- The segmented row uses the existing `FormSingleChoiceSegmentedButtonRow`. The default option
  label is the block's `gamesPerSet` formatted as `N-N`; the custom option is *Custom* when not
  selected and `Custom (N-N)` with the chosen count when selected.
- The custom picker is the existing `FormNumberPicker` with a label, initial value `gamesPerSet`
  and the 1–50 limits.
- `RuleDetailsCard.SetDetails` adds an entry after *Set decider* only when the stored value is
  not null: `N-N` when it equals `gamesPerSet`, `Custom (N-N)` otherwise.
- New user-facing strings go to both `values/strings.xml` and `values-es/strings.xml`.

**Why:** reusing the design-system components keeps the form consistent, and formatting the
score instead of a sentence keeps both segments short.

### 8. Default rules and builders

- `DefaultRules`: `6` in the eight normal set blocks and in the two deciding sets with a
  tiebreak decider; `null` in the two classic deciding sets and in the doubles deciding set.
- `SetRulesBuilder` gains `withTiebreakStartsOn` so tests and previews can set the field.
- `RuleFormLimits` gains a named 50 maximum and an increment helper for this field.

**Why:** the defaults mirror the real formats already declared, and the builder is how the
project's tests express rule data.

## Risks / Trade-offs

- **Existing installs cannot open the database until uninstalled.** → Accepted by the owner.
  The migration plan states it explicitly, and rollback also requires a reinstall.
- **A stored custom value equal to `gamesPerSet` reloads as the maximum option.** → The two
  values are behaviorally identical; only the editor segment and the detail wording change from
  *Custom (N-N)* to `N-N`.
- **The predicate and mapper can drift if a future set type adds another tiebreak shape.** →
  Both sides call the shared helper, and the mapper tests cover the tiebreak-only set case.
- **Custom counts above `gamesPerSet` are allowed.** → Requested range is 1–50 independently;
  the editor does not second-guess the format. Recorded in the spec.
- **`3.json` is generated, not hand-written.** → `assembleDebug` must be run and the generated
  file committed; the task list includes checking both new columns.
- **No migration test covers version 2 to 3.** → There is no migration to test. The JVM gate
  covers mapping, defaults and ViewModel behavior; the schema is validated by Room at compile
  time when exporting `3.json`.

## Migration Plan

1. Change `SetRules` and bump `AppDatabase` to version 3. KSP exports `3.json` with
   `set_tiebreakStartsOn` and `deciding_set_tiebreakStartsOn` as nullable `INTEGER` columns.
2. Do not add `MIGRATION_2_3`, do not register anything in `AppModule`, and do not modify
   `MigrationTest`.
3. Deployment expectation: a fresh install creates the version-3 database. An existing install
   must be uninstalled before installing this build.
4. Rollback: `git revert` the change **and** uninstall the app; a version-3 database cannot be
   opened by version-2 code. No data is migrated either way.

## Open Questions

None.
