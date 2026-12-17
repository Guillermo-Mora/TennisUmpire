# Proposal

## Why

A rule can currently express only one tiebreak threshold for a game set: the tiebreak starts
when both players reach the maximum games draw, i.e. `gamesPerSet`-`gamesPerSet`. Formats that
start the set tiebreak at a different game count (short sets, extended sets) cannot be encoded,
so the umpire cannot describe the rule they are playing under.

## What Changes

- Add a nullable `tiebreakStartsOn: Int?` to `SetRules`, meaning "the set tiebreak starts when
  both players reach this number of games" (`N`-`N`). It is `null` when the setting does not
  apply: the set type is not `GAMES`, or the set decider is not `TIEBREAK`.
- Persist the value in the same `SetRules` block as the rest of the set rules, so it applies
  independently to the normal sets and to a different deciding set.
- Rule editor: when the set type is `GAMES` and the set decider is `TIEBREAK`, show a new
  control directly below *Set decider on maximum games draw*:
  - a single-choice segmented row with the current `gamesPerSet` score (`"6-6"`, `"4-4"`, ...)
    as the default option and *Custom* as the second option;
  - selecting *Custom* reveals a number picker seeded with the current `gamesPerSet` and bounded
    to 1–50;
  - the row and picker are hidden, and the stored value is `null`, when the decider is *Two
    games difference* or the set itself is a tiebreak.
- "Maximum games draw" is not a second stored value: it is persisted as the current
  `gamesPerSet`. The custom value is persisted as the chosen number. Loading a rule derives the
  selected option by comparing the stored value with `gamesPerSet`.
- Default rules declare the field where it applies: every normal set block, plus the deciding
  sets whose decider is a tiebreak. The two classic deciding sets (two games difference) and the
  doubles deciding set (a tiebreak-only set) store `null`.
- Rule details: show the setting under *Set decider* as `N`-`N` for the maximum draw and as
  *Custom* (`N`-`N`) for a custom value.
- Move `AppDatabase` to version 3 **without a migration**, targeting fresh installs only. No
  `MIGRATION_2_3`, no `Migrations.kt` or `AppModule` change, no `MigrationTest` case. `3.json`
  is exported; `2.json` stays as the historical version-2 schema.

## Capabilities

### New Capabilities

- `rule-tiebreak-start`: how a rule expresses the game count at which a game-set tiebreak
  begins, where and when the editor exposes it, how it is defaulted, persisted, displayed and
  bounded.

### Modified Capabilities

None.

## Impact

- `app/src/main/java/com/guimor/tennisumpire/data/local/rule/Rule.kt` (`SetRules` field).
- `app/src/main/java/com/guimor/tennisumpire/data/local/rule/DefaultRules.kt` (values where the
  setting applies).
- `app/src/main/java/com/guimor/tennisumpire/data/local/AppDatabase.kt` (version 3).
- `app/src/main/java/com/guimor/tennisumpire/feature/rules/form/SetRulesFormState.kt` (form
  option and quantity).
- `app/src/main/java/com/guimor/tennisumpire/feature/rules/form/SetRulesEvent.kt`,
  `RuleFormEvent.kt` and `EditOrNewRuleViewModel.kt` (new edits).
- `app/src/main/java/com/guimor/tennisumpire/feature/rules/form/EditOrNewRuleMappers.kt`
  (persist/load mapping).
- `app/src/main/java/com/guimor/tennisumpire/feature/rules/form/RuleFormLimits.kt` (1–50
  bound).
- `app/src/main/java/com/guimor/tennisumpire/feature/rules/form/SetsSection.kt` (editor).
- `app/src/main/java/com/guimor/tennisumpire/feature/rules/components/RuleDetailsCard.kt`
  (details).
- `app/src/main/res/values/strings.xml` and `app/src/main/res/values-es/strings.xml` (labels).
- `app/roomSchemas/com.guimor.tennisumpire.data.local.AppDatabase/3.json` (generated).
- `app/src/test/java/com/guimor/tennisumpire/` mappers, limits, ViewModel, defaults and the
  `SetRulesBuilder` test builder.
- Untouched: `Migrations.kt`, `di/AppModule.kt`, the instrumented `MigrationTest`, includes and
  excludes scan/filters, and the navigation graph.
