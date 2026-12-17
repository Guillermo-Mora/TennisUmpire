# Tasks

## 1. Domain filter model

- [x] 1.1 Add `domain/model/player/PlayerFilters.kt` with `country`, `gender`, `dominantHand`,
      `backhand`, `onlyFavourites`, `isActive` and `activeCount`; verify
      `./gradlew :app:testDebugUnitTest --tests "*PlayerFiltersTest"` passes with empty, single and
      multiple-filter cases.
- [x] 1.2 Add `Player.matchesFilters` and a combined query+filters helper next to
      `PlayersSearch.kt`; verify L1 tests cover AND with the query, `null` attributes matching every
      value, exact enum matches and `onlyFavourites`.

## 2. ViewModel pipeline

- [x] 2.1 Add `filters: PlayerFilters` to `PlayersUiState` and `OnFiltersChange(filters)` to
      `PlayersEvent`; verify the initial-state test asserts empty filters and the event updates the
      state immediately.
- [x] 2.2 Combine the debounced query with the filters flow in `PlayersViewModel.players` and
      filter every loaded page with both predicates; verify an L2 test applies a filter with
      `runCurrent()` only (no debounce advance) and that the existing query debounce test still
      passes.
- [x] 2.3 Add L2 tests for each attribute, favourites only, query+filters, clearing the query while
      filters stay applied, and applying empty filters restoring the full stream; verify
      `PlayersViewModelTest` passes.
- [x] 2.4 Add an L2 paging test with more than 150 players and a matching player beyond the first
      page; verify the match appears after `asSnapshot { appendScrollWhile { true } }`.

## 3. Scaffold state and app bar

- [x] 3.1 Add `playersFilters` as `rememberSaveable` in `MainScreen` with a `PlayerFilters` saver
      that stores enum names and falls back to "all" for unknown names; verify a unit test
      round-trips values and unknown enum names, and `:app:assembleDebug` passes.
- [x] 3.2 Forward `playersFilters` to `PlayersRoot` and dispatch `OnFiltersChange` through a
      `LaunchedEffect`, next to the existing query forwarding; verify `:app:assembleDebug` and that
      switching tabs keeps the value.
- [x] 3.3 Extend `MainSearchTopAppBar` with `onFilterClick` and `activeFilterCount`, render the tune
      icon with a count badge when active, and include the count in the accessibility description;
      verify the preview builds and the count reflects applied filters.
- [x] 3.4 Host the filter sheet from `MainScreen` for the Players route, wiring Players to the real
      action/count and Rules to a no-op with count zero; verify Players opens the sheet and the
      Rules icon remains inert.
- [x] 3.5 Update the UI contract in `docs/testing.md` so applied filters are named as app-bar
      chrome alongside the query, with the same one-way path; verify the document matches the
      implemented flow.

## 4. Filter sheet

- [x] 4.1 Add an optional menu width or modifier to `FormDropDownMenu` and
      `FormDropDownMenuWithSearch`, keeping current defaults; verify `:app:assembleDebug` and the
      player form previews are unchanged.
- [x] 4.2 Create the filter sheet composable in `feature/players/list/components` with a modal
      bottom sheet that opens fully expanded, a fixed title and action row, a scrollable body, a
      constrained maximum width and IME padding; verify on a small phone in portrait, landscape and
      with the keyboard open that the actions stay reachable.
- [x] 4.3 Implement the draft seeded from applied filters, with saveable draft state, the searchable
      country picker using `SearchText.matches` and an "all countries" option, the gender, dominant
      hand and backhand dropdowns with "Todos"/"Todas", and the favourites chip with the star icon;
      verify every label exists in `values` and `values-es` and the controls select a single value.
- [x] 4.4 Implement Apply, Cancel, Reset and dismiss behavior: Apply commits and closes, Cancel and
      dismiss discard, Reset clears the draft in place and is disabled when empty; verify each case
      by hand and confirm the list only changes on Apply.

## 5. Player list empty states

- [x] 5.1 Add a pure selector for the Players empty state (no filters, query only, filters active,
      favourites only with no query) and verify L1 tests cover each branch plus `itemCount == 0`.
- [x] 5.2 Replace the `uiState.query.isBlank()` branch in `PlayersScreen` with the empty-state
      selector; verify the add-player call to action only appears with no query and no filters, and
      the favourites-only case shows its own message.
- [x] 5.3 Add the new no-results and no-favourites strings in both locales; verify the build passes
      and the Spanish strings read correctly.

## 6. Integration verification

- [x] 6.1 Run `./gradlew :app:testDebugUnitTest` and `./gradlew :app:assembleDebug`; both pass.
- [x] 6.2 Walk the manual matrix on a small phone: open, apply, cancel, reset, dismiss, badge count,
      rotation, tab switching, query+filters, favourites only, country search with the keyboard, and
      the inert Rules action; all match the specs.
- [x] 6.3 Confirm the change touches no database schema, DAO, repository, paging configuration or
      SDK settings; inspect `git diff --stat`.

## Workflow follow-up

- Archive the change after review and verify the archived `ui/player-filters` spec and the updated
  `ui/list-search` requirements.
