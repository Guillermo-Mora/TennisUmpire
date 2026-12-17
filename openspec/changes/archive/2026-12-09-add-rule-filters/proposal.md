# Proposal

## Why

The Rules list already has a search field and a filter action, but the action does nothing:
`MainScreen` wires it with an empty click handler and an active-filter count of zero. Users can
only search rules by name, even though every rule carries a rich set of set-rule attributes
(quantity type, set type, game-decider, 40-40 behaviour, tiebreak decider and whether the
deciding set differs). The Players list already solves the same interaction problem with a filter
sheet, an empty-state split and a persisted filter model; Rules should reuse that pattern.

## What Changes

- Introduce `RuleFilters`, a rule-domain filter model with multi-select sets for the set-rule
  attributes, a single-select deciding-set mode and an `onlyFavourites` flag, mirroring
  `PlayerFilters`.
- Add `Rule.matchesFilters` / `Rule.matchesQueryAndFilters` using **per-block** matching: a
  rule is visible when at least one in-scope `SetRules` block satisfies every selected value
  chip.
- Add the deciding-set scope hierarchy: with no deciding-set chip, only the normal block is
  evaluated; `Same` requires `decidingSetRules == null`; `Different` requires it to be non-null
  and puts both blocks in scope (normal OR deciding).
- Add `RuleFiltersSaver` so the applied filters survive process death, following
  `PlayerFiltersSaver`.
- Add `RuleFiltersSheet` and reuse the Player sheet structure. Extract the shared sheet shell and
  chip group so both features share one implementation instead of duplicating it.
- Add `RulesEmptyState` / `rulesEmptyState(...)` so an active filter with zero matches shows "no
  results" instead of "no rules yet".
- Wire the Rules filter action in `MainScreen`: state, sheet visibility, applied count and the
  sheet itself.
- Cover the new logic with L1 matching/model/saver tests, L2 ViewModel tests and the existing
  testing conventions.

## Capabilities

### New Capabilities

- `ui/rule-filters`: filtering the Rules list by set-rule attributes, deciding-set scope,
  favourites and the query, plus the filter sheet, the active-filter count, persistence and the
  empty-state distinction.

### Modified Capabilities

_None._

## Impact

- `app/src/main/java/com/guimor/tennisumpire/domain/model/rule/` (new `RuleFilters`)
- `app/src/main/java/com/guimor/tennisumpire/feature/rules/list/` (`RulesSearch`, `RulesUiState`,
  `RulesEvent`, `RulesViewModel`, `RulesEmptyState`, `RuleFiltersSaver`, `RulesScreen`)
- `app/src/main/java/com/guimor/tennisumpire/feature/rules/list/components/` (new
  `RuleFiltersSheet`)
- `app/src/main/java/com/guimor/tennisumpire/feature/players/list/components/` (shared filter
  sheet/chip group extraction; player behaviour unchanged)
- `app/src/main/java/com/guimor/tennisumpire/feature/main/MainScreen.kt` (wire the Rules action)
- `app/src/main/res/values/strings.xml` and `values-es/strings.xml` (sheet title, deciding-set
  same/different labels)
- Tests under `app/src/test/java/com/guimor/tennisumpire/feature/rules/list/` and
  `domain/model/rule/`
- No database schema change: the filter model is in-memory only and reads existing `Rule` fields.