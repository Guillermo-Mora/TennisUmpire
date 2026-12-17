# Tasks

## 1. Empty state

- [x] 1.1 Remove the `NoFavourites` value and branch from `PlayersEmptyState` so a favourites-only empty result falls into `NoResults`; verify `PlayersEmptyStateTest` expects `NoResults` for favourites-only and passes.
- [x] 1.2 Drop the `NoFavourites` branch from `PlayersScreen` and reuse the single no-results message; verify the module compiles and the screen preview renders the no-results state.
- [x] 1.3 Reword `no_players_found` to mention the search and the filters in `values` and `values-es`, and delete `no_favourite_players_yet`; verify `grep` finds no references to `no_favourite_players_yet` and the unit tests pass.

## 2. Filter rows

- [x] 2.1 Add an optional `rowLabel` to `FormDropDownMenu` that renders the attribute name at the start of the row and makes the field fall back to `noneLabel`; verify the filter sheet preview shows labels on the left with `Todos` as the value.
- [x] 2.2 Add the same optional `rowLabel` to `FormDropDownMenuWithSearch`; verify the player form and Settings previews keep their current label-inside-the-field rendering.
- [x] 2.3 Pass `rowLabel` for country, gender, dominant hand and backhand in `PlayerFiltersSheet`, and set every `noneLabel` to `filter_all`; verify no `filter_all_countries` references remain and remove that string from both locales.
- [x] 2.4 Merge each filter row's semantics so accessibility reads the attribute name and the value together; verify with TalkBack in the sheet preview or on a device.

## 3. Integration checks

- [x] 3.1 Run `./gradlew :app:testDebugUnitTest` and verify every test passes.
- [x] 3.2 Run `openspec validate improve-player-filters-ui --strict` and verify the change validates without warnings.
- [x] 3.3 Manually open the Players filters: verify default rows read "País Todos", "Género Todos", "Mano dominante Todos" and "Revés Todos", and that favourites-only, filter-only and query-only empty results all show the single no-results message.

## Workflow follow-up

- Implement the change with `/opsx-apply` once the task list is approved.
- Archive the change with `/opsx-archive` after implementation and review.
