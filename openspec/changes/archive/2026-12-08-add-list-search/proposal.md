# Proposal

## Why

Finding a player or a rule currently means scrolling the whole list. The players collection
grows without a practical bound and the rules catalog already ships with defaults, so the app
bar title is spending the most valuable chrome in the screen on a label that the selected tab
already communicates. A single search behavior shared by both lists removes that friction and
establishes the entry point for the filters (favourites) that are already planned in `TODO.txt`.

## What Changes

- Replace the title in the shared top app bar with an always-visible search field on the
  Players and Rules tabs. The field fills the available title slot, keeps breathing margins and
  sits to the left of two actions: a new filter button and the existing settings button.
- Show a clear (X) action inside the field only while the query is not empty; clearing it
  restores the complete list.
- Add the filter button as a visual placeholder with no behavior. It uses an existing icon
  until a dedicated filter icon is added.
- Match case- and accent-insensitively. Both sides are normalized with Unicode NFD, combining
  marks are removed and the result is lowercased. A query matches when every whitespace token
  appears in the normalized target (players: first name plus last name; rules: rule name). An
  empty query matches everything.
- Keep the search text per tab in the shared app-bar chrome (`MainScreen`) and forward it to the
  active feature through its existing event entry point. Each feature keeps the effective query
  in its presentation state.
- Filter rules, a bounded catalog, over the complete in-memory list inside the existing state
  flow.
- Keep players paged. Recreate the Pager on a debounced query change and filter each loaded page
  in memory with a pure predicate. No `PlayerDao`, `PlayerRepository`, schema or migration
  change.
- Introduce `PlayersUiState` carrying the query so the screen can tell "no players yet" apart
  from "no results for this query". Add `query` to `RulesUiState` for the same reason.
- Show a dedicated no-results message when a non-empty query yields an empty list; keep the
  current empty-list call to action when the list is genuinely empty.

## Capabilities

### New Capabilities

- `ui/list-search`: the shared app-bar search field on the players and rules lists, including
  its placement, clear action, placeholder filter action, per-tab query retention, and the
  case/accent-insensitive matching that drives both a bounded in-memory list and a paged
  collection.

### Modified Capabilities

None. `ui/mvi-contract` is unaffected: screens keep the `(uiState, onEvent)` shape, the paging
handle and shared scroll behavior remain the documented exceptions, and the app-bar query is
scaffold chrome in the same way the current title is. Players gaining one presentation state
moves the feature towards the existing contract instead of changing it.

## Impact

- `ui/designsystem`: a new `MainSearchField`, an actions slot on `TitleCustomTopAppBar`, and a
  no-results variant of the empty-list helper.
- `feature/main`: per-tab query state and top-bar selection in `MainScreen`; a top-bar slot in
  `MainScaffold`.
- `feature/players/list`: `PlayersScreen`, `PlayersRoot`, `PlayersViewModel`, `PlayersEvent`,
  a new `PlayersUiState`, and the player predicate.
- `feature/rules/list`: `RulesScreen`, `RulesRoot`, `RulesViewModel`, `RulesUiState`,
  `RulesEvent`, and the rule predicate.
- A shared normalization utility under `domain/`.
- `res/values/strings.xml`: no-results copy and content descriptions.
- `docs/testing.md`: the app-bar query is scaffold chrome, and the L1/L2 coverage for the
  normalizer and the new event.
- Untouched: `PlayerDao`, `PlayerRepository`, `FakePlayerRepository`, the Room schema and
  migrations, `RuleDao`, `RuleRepository`, and `NavigationRoot`.
