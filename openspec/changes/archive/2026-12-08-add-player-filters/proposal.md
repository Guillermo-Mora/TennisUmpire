# Proposal

## Why

The filter action in the Players and Rules top app bar is a placeholder: tapping the tune
icon does nothing. Players are an unbounded, growing collection, so finding "left-handed
players from Colombia I have favourited" currently means scrolling and remembering. The
search field only matches names.

## What Changes

- Tapping the tune icon on the Players tab opens a player filters bottom sheet.
- The sheet offers: country (searchable picker), gender, dominant hand, backhand (dropdowns)
  and a "favourites only" toggle.
- The sheet uses a draft: **Apply** commits and closes, **Cancel** or dismissing discards,
  **Reset** clears the draft in place without committing and is disabled when already empty.
- Filters combine with the existing search query using AND and do not replace it.
- The tune icon shows a badge with the number of active filters.
- The list empty state distinguishes "no players yet" from "no results for the query or
  filters", and "no favourite players yet".
- Player filters are owned per tab: the Players value is independent of the Rules tab and is
  not shared with it. Rules keeps the tune icon as a no-op placeholder in this change.
- Filtering stays in memory per paged page; the players collection keeps paging and the
  repository/DAO do not change.

## Capabilities

### New Capabilities

- `ui/player-filters`: the player filters bottom sheet, its fields, draft/apply/cancel/reset
  semantics, combination with search, active-filter indication, filtered empty states, and
  per-tab independence of filter values.

### Modified Capabilities

- `ui/list-search`: the filter action requirement changes from "placeholder on both tabs" to
  "opens player filters on Players and remains a placeholder on Rules"; the empty-results
  requirement is scoped so that query-only and filter-driven empty states do not conflict.

## Impact

- UI: `feature/main/MainScreen.kt` and `feature/main/components/MainSearchTopAppBar.kt`
  (filter action, badge, sheet host), new filter sheet under `feature/players/list/`.
- Players feature: `PlayersRoot`, `PlayersScreen`, `PlayersUiState`, `PlayersEvent` and
  `PlayersViewModel` (combine query and filters, filtered empty states).
- Domain: new `domain/model/player/PlayerFilters.kt` with the filter predicate and active
  count.
- Design system: the dropdown pickers need a flexible menu width to fit the sheet on phones;
  no database, repository or paging changes.
- Resources: new strings in `values` and `values-es`.
- Tests: L1 for the filter predicate and active count; L2 for ViewModel combination, apply,
  reset and tab isolation. No SDK changes.
