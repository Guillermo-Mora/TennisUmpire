# Design

## Context

See `proposal.md` for motivation and `specs/ui/list-search/spec.md` for the behavior contract.
The relevant current state:

- `MainScaffold` owns the top app bar and renders `MainTopAppBar(title, settings)`. The app bar
  lives above `NavDisplay`, while `PlayersViewModel` and `RulesViewModel` are created inside
  each navigation entry, below the bar.
- `PlayersScreen` receives only `LazyPagingItems<Player>`; the feature has no presentation
  state. `RulesScreen` receives `RulesUiState` with the complete list.
- `PlayersRoot` already carries a note: search or filters should recreate the Pager with
  `flatMapLatest` and pass the query to the DAO. This change deliberately deviates from the
  second half of that note; see Decision 4.
- Material 3 is 1.5.0. The current `SearchBar` composable is the expand-on-tap variant: while
  collapsed it wraps its content in `DisableSoftKeyboard`, so an always-visible `SearchBar`
  cannot receive typing. `AppBarWithSearch` (formerly `TopSearchBar`) has the wanted
  `inputField` + `actions` layout but is experimental and uses `SearchBarScrollBehavior`, a
  different type from the `TopAppBarScrollBehavior` shared by the lists.
- SQLite does not fold accents with `LIKE` or `COLLATE NOCASE`, and the project has no L3 DAO
  test harness yet (`docs/testing.md` lists it as a follow-up).
- The MVI contract (`openspec/specs/ui/mvi-contract/spec.md`) requires one presentation state
  per feature and one event entry point; the paging handle and the scroll behavior are the
  documented screen exceptions.

## Goals / Non-Goals

**Goals:**

- A search field that always accepts typing and filters the visible list while the list remains
  visible.
- One normalization and matching implementation shared by players and rules, covered at L1.
- Preserve the players paging strategy and the rules bounded-list strategy.
- Keep the shared app bar fixed between tabs, with no change to navigation transitions or
  insets.
- Keep the feature screens on the existing `(uiState, onEvent)` contract.

**Non-Goals:**

- Implementing the filter action (favourites filtering or ordering) or the matches search.
- Adopting the full-screen Material search experience.
- A new database column, migration, DAO query, or repository signature.
- Search history, suggestions, or highlighting matched text.

## Decisions

### 1. The app-bar query lives in `MainScreen`, the effective filter lives in the feature

`MainScreen` keeps one `rememberSaveable` query per tab and passes it to `TitleCustomTopAppBar`.
It also passes the active tab's query to the matching Root:

```
MainScreen
  playersQuery / rulesQuery (rememberSaveable)
    -> TitleCustomTopAppBar(MainSearchField(query, onQueryChange), filter, settings)
    -> PlayersRoot(searchQuery = playersQuery)
    -> RulesRoot(searchQuery = rulesQuery)

Root: LaunchedEffect(searchQuery) { viewModel.onEvent(OnSearchQueryChange(searchQuery)) }
VM:   query StateFlow -> uiState.query (immediate) + filtered data
```

The Root is the boundary, not the Screen: the Screen still receives the query inside its state,
so the documented screen exceptions do not grow.

Alternatives considered:

- **Move the bar into each feature screen.** Purest MVI, but the bar would slide with the
  `NavDisplay` transition, the status-bar inset handling would have to move, and
  `docs/testing.md` plus the MVI spec would need a bigger rewrite. The current title is already
  scaffold-owned state; the query is the same kind of chrome.
- **A `MainViewModel` holding the queries.** Centralizes them but still duplicates the text with
  the feature's filter value and adds a second state owner for a two-string concern.
- **A top-bar slot registry written by each entry.** Keeps a single source of truth but adds a
  back-channel and lifecycle complexity disproportionate to two lists.

`rememberSaveable` inside the Main entry is enough for rotation, Settings navigation and process
death because `NavigationRoot` decorates entries with
`rememberSaveableStateHolderNavEntryDecorator`.

### 2. Build `MainSearchField`, not the M3 `SearchBar` composable

The design system gets an always-editable field built on `TextField` with
`SearchBarDefaults.inputFieldShape`, `SearchBarDefaults.InputFieldHeight` and the colors from
`SearchBarDefaults.colors().inputFieldColors`. It shows `searchIcon` as the leading icon, a
`closeIcon` trailing icon only when the query is non-empty, single line, and
`ImeAction.Search` that hides the keyboard. Tapping it does not autofocus on entry; it focuses
only when the user taps it.

Alternatives considered:

- **`SearchBar(state)` collapsed.** Cannot type while collapsed; it is designed to expand into
  a full-screen or docked search surface.
- **Deprecated `SearchBar(query, ...)` with `active = false`.** Literal component and inline
  typing, but deprecated and with focus/expansion behavior that is easy to break in a future
  Material update.
- **`AppBarWithSearch`.** Correct layout, but expand-on-tap, experimental, and its scroll
  behavior type does not match the app's shared `TopAppBarScrollBehavior`.
- **Expanded search overlay.** Changes the requested UX: the results list would be covered while
  typing.

### 3. Use one shared normalizer and token matching

Add a pure utility (for example `domain/search/SearchText.kt`) with a normalizer and a matcher:

- Normalize: trim, `Normalizer.normalize(value, NFD)`, remove `\p{Mn}` combining marks,
  lowercase.
- Match: a blank query matches everything; otherwise split the query on whitespace and require
  every token to occur in the normalized target.
- Players match against `"$firstName $lastName"`; rules match against `name`.

This makes "nina lar" find "Nina Larsson" and keeps the accent/case rule in one place, testable
at L1 without Compose or Room.

Alternatives: per-feature normalization (duplication and drift); comparing only against the
individual first and last names (a full-name query would not match).

### 4. Filter players in memory, after paging

`PlayersViewModel` gains an `OnSearchQueryChange` event and a query flow. The players stream
becomes:

```
queryFlow
  .debounce { if (it.isBlank()) 0 else 300 }
  .flatMapLatest { query ->
      Pager(PagingConfig(pageSize = 50)) { playerRepository.getAllPlayers() }.flow
          .map { data -> data.filter { player -> player.matchesSearch(query) } }
  }
  .cachedIn(viewModelScope)
```

The debounce is zero for the initial blank value so the first page is not delayed; it coalesces
rapid typing afterwards. Recreating the Pager per query restarts from page 1, and
`PagingData.filter` keeps the paging structure intact. `uiState.query` updates immediately,
independent of the debounce, so the empty-results message reacts right away.

Alternatives considered:

- **DAO query with SQL normalization.** Real database pagination and closer to the existing
  `PlayersRoot` note, but requires a large `replace(lower(...))` chain duplicated with the
  Kotlin accent table, and there is no L3 test to protect it.
- **Normalized `search_name` column + migration.** Best at scale and indexable, but pays
  schema, migration, backfill and write-path maintenance now. It remains the migration path if
  the player catalog ever outgrows in-memory filtering.

Filtering after loading discards pages, but with a local database, `pageSize = 50` and a small
player catalog the cost is negligible.

### 5. Filter rules inside the existing state flow

`RulesViewModel` combines the repository flow with the query flow and maps to
`RulesUiState(query, rules)`. No debounce: the catalog is bounded and the filter is cheap.
Filtering happens before the state is exposed, so `RulesScreen` keeps rendering a plain list.

### 6. Render a regular `TopAppBar` with an actions slot

`TitleCustomTopAppBar` gains an `actions` slot (or a dedicated search variant). The search field
is the title content; the filter action and the existing settings action follow it in a row.
A regular `TopAppBar` is used instead of `CenterAlignedTopAppBar` so the field starts at the
standard start margin and uses the width between the bar start and the two actions. `MainScaffold`
takes a top-bar slot so `MainScreen` can choose between the title bar (Matches) and the search
bar (Players/Rules). Settings and both editors keep using `MainTopAppBar` unchanged.

`TopAppBar` grows to fit a taller title, so a 56 dp field is not clipped. If a future Material
version breaks that assumption, the fallback is a small custom bar `Surface` with
`windowInsetsPadding`, keeping the same slot contract.

### 7. Empty states distinguish "nothing stored" from "nothing matched"

`PlayersUiState(query, ...)` is introduced, and `RulesUiState` gains `query`. Both screens use it
to choose between the existing empty-store call to action and a no-results message when the
query is not blank. The design-system helper gets a no-results variant without the add action.

### 8. Placeholder filter action

The filter action uses `more_vertIcon` (no filter icon exists in the project) with a
`content_description_filter` string and a no-op click. It sits before the settings action.

## Risks / Trade-offs

- **In-memory paging filtering loads pages it discards** → acceptable for a local, bounded
  player catalog; the repository/DAO boundary stays ready for a normalized column later.
- **Two representations of the query (chrome text and feature filter)** → the query only moves
  through one event, and the Root re-sends the current value on every recomposition via
  `LaunchedEffect`, so a restored bar re-syncs the ViewModel.
- **Debounce can make the players list lag the typed text** → `uiState.query` updates
  immediately, the field is UI-owned, and only the paged result waits.
- **Empty-state flicker during a paging refresh** → local queries are fast; if it shows up,
  gate the no-results message on `loadState.refresh` not being in progress.
- **The field lives in the title slot** → verify on narrow widths and with the keyboard open;
  fall back to the custom bar container described in Decision 6 if the title slot misbehaves.
- **Ligatures and non-decomposable characters** (`ø`, `ß`, `ł`) are not folded by NFD → outside
  the requested accent set; a small manual mapping can be added to the normalizer if needed.
- **The placeholder filter icon reads as overflow** → content description says "Filter"; replace
  the icon when the real filters land.

## Migration Plan

No database migration, schema version bump or repository change. The change is UI, presentation
state and pure matching logic. Rollback is removing the search bar wiring and the two state
fields; the data layer is untouched.

## Open Questions

- Exact no-results copy and whether the add action should remain visible next to it (spec says
  it is not shown; wording can be finalized during implementation).
- Whether the list should scroll to the top when the query changes. Deferred; it does not alter
  the specs or the task breakdown.
