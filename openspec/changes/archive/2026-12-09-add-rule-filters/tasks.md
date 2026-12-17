# Tasks

## 1. Domain model and matching logic

- [x] 1.1 Add `RuleFilters` and the `DecidingSetMode` enum under `domain/model/rule/`, with `isActive` and `activeCount` counting every selected value, the deciding mode and favourites; verify with a new `RuleFiltersTest` covering empty and multiple selections
- [x] 1.2 Add per-block matching to `RulesSearch.kt` (`matchesFilters` and `matchesQueryAndFilters`), including the deciding scope hierarchy and null-safe attribute comparison; verify with `RulesSearchTest` cases for OR within an attribute, AND across attributes, null values, cross-block exclusion, `none`/`same`/`different`, favourites and query AND filters

## 2. Filter persistence

- [x] 2.1 Add `RuleFiltersSaver` following `PlayerFiltersSaver`, encoding enum names and dropping unknown values on restore; verify with `RuleFiltersSaverTest` covering round trips, short/legacy payloads and unknown names

## 3. Shared filter UI extraction

- [x] 3.1 Extract the sheet shell (title, scrollable content, dividers, Cancel/Reset/Apply footer) and a generic `FilterChipGroup<T>` with an optional leading icon into a shared location, and make `PlayerFiltersSheet` use them without behavior changes; verify the Players filter previews still compile and render and `./gradlew :app:compileDebugKotlin` succeeds

## 4. Rule filters sheet

- [x] 4.1 Add `RuleFiltersSheet` with sections for sets quantity, set type, set decider, on-40-40, tiebreak decider, the single-select deciding mode and the favourites-only chip last, using the shared shell and chip group; add the sheet title and deciding same/different strings in both locales
- [x] 4.2 Add phone/tablet previews for the rule sheet and verify the sheet compiles and every section renders with its applied values in the preview

## 5. ViewModel and empty state

- [x] 5.1 Add `filters` to `RulesUiState`, `OnFiltersChange` to `RulesEvent`, and combine repository, query and filters in `RulesViewModel`; verify with `RulesViewModelTest` cases for filtered state, query plus filters, and favourite/delete targeting a filtered rule
- [x] 5.2 Add `RulesEmptyState` and `rulesEmptyState(itemCount, query, filters)`; verify with `RulesEmptyStateTest` covering empty store, query no-results and active-filter no-results

## 6. Screen and MainScreen wiring

- [x] 6.1 Replace the `query.isBlank()` branch in `RulesScreen` with `rulesEmptyState(...)` so an active filter shows no-results instead of the add-rule action; verify the screen builds and the preview renders both empty states
- [x] 6.2 Add `rulesFilters` (with `RuleFiltersSaver`) and `showRulesFilters` to `MainScreen`, pass `onFilterClick` and `activeFilterCount` to the Rules search bar, and render `RuleFiltersSheet` only while Rules is the top-level route; verify the filter badge shows the applied count and the sheet opens and applies filters on a device or emulator

## 7. Integration verification

- [x] 7.1 Run `./gradlew :app:testDebugUnitTest` and confirm the new and existing unit tests pass
- [x] 7.2 Manually verify on a device that the deciding hierarchy behaves as specified: with no deciding chip an Advantage-only deciding block does not match; with `Different` it does; with `Same` rules that have separate deciding rules are hidden

## Workflow follow-up

- Archive the change after review and verification. Run `/opsx-apply` to implement it.