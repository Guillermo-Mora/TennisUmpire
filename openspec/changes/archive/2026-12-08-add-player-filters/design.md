# Design

## Context

See `proposal.md` for motivation and `specs/ui/player-filters/spec.md` for the behavior contract.

The app bar is scaffold chrome, not feature UI. `MainScreen` already owns one
`rememberSaveable` query per top-level list, renders it in `MainSearchTopAppBar` and forwards it
to the active `Root`, which sends `OnSearchQueryChange` to the feature ViewModel. The filter
action lives in that same app bar and is currently a no-op on both tabs.

Players are an unbounded collection: `PlayerRepository` exposes a `PagingSource`, the ViewModel
recreates a `Pager` on every debounced query change and filters each loaded page in memory with
`Player.matchesSearch`. Rules are a bounded list and are out of scope for filters in this change.

The UI contract in `docs/testing.md` requires one state per feature, `uiState` down, `onEvent` up,
and no screen parameter beyond the declared exceptions. The query is explicitly treated as
app-bar chrome. Filters need the same treatment because the action, the badge and the panel all
live in the scaffold.

## Goals / Non-Goals

**Goals:**

- Add player filtering without changing the paging strategy, the repository or the database.
- Keep one source of truth for applied filters so the badge, the panel and the list cannot drift.
- Make the panel safe on phones, in landscape and with the soft keyboard.
- Reuse the existing pickers and search normalization instead of building parallel components.

**Non-Goals:**

- Rules filters; the Rules action stays a visible no-op in this change.
- SQL-level filtering, DAO changes or schema migrations.
- Filter chips or an active-filter summary row outside the app-bar badge.
- Per-option result counts (for example "Colombia (3)").
- Compose UI tests for the panel; L4 stays a follow-up per `docs/testing.md`.
- Changing `PagingConfig`, page size or placeholder settings.

## Decisions

### Applied filters live in `MainScreen`, next to the query

`MainScreen` owns `playersFilters` with `rememberSaveable` and renders the panel. Applying sends
the new value down to `PlayersRoot`, which forwards it to `PlayersViewModel` as an event; the
ViewModel folds it into `PlayersUiState` and into the paging pipeline.

Why: the filter action, its badge and the panel are scaffold chrome. The panel must be seeded with
the applied value, and the badge must always match it. Hoisting keeps a single mutation point and
the existing one-way flow (`MainScreen -> Root -> ViewModel`).

Alternatives considered:

- **Filters in the ViewModel with `SavedStateHandle`.** Survives configuration and process death,
  but `MainScreen` cannot observe the ViewModel to render the badge or seed the panel without a
  second channel, which breaks the screen contract.
- **Filters in the panel component.** Simple for the panel, but the applied value would disappear
  with the panel and the badge could not read it.

Consequence: the list itself cannot reset filters. The reset shortcut in the empty state is
therefore excluded; the only reset path is the panel.

### The panel is a modal bottom sheet with fixed header and footer

The panel uses a modal bottom sheet that opens fully expanded. The title and the action row are
fixed; only the fields scroll. The body uses IME padding so the country search keeps the actions
above the keyboard. On wide screens the content is constrained (`widthIn(max = 560.dp)`,
centered) instead of stretching edge to edge.

Why: four fields plus a toggle, a searchable picker and three actions do not fit comfortably in an
alert dialog on a phone, and nested dropdown popups compete with the dialog width.

Alternatives considered:

- **Alert dialog.** Matches the request's first shape, but three actions do not fit the Material 3
  dialog slots, the searchable country menu needs more width than a phone dialog offers, and the
  keyboard shrinks the usable area further.

### One immutable `PlayerFilters` model in the domain

`PlayerFilters(country, gender, dominantHand, backhand, onlyFavourites)` lives in
`domain/model/player/`. A `null` attribute means "no restriction"; a non-null attribute matches
exactly. `isActive` and `activeCount` derive the badge state, and `Player.matchesFilters` combines
with `matchesSearch` using AND. `PlayersUiState` carries the applied filters so the screen can
choose the empty state.

Why: the filter predicate is pure logic and gets L1 tests. Keeping it in the domain leaves room for
a future SQL implementation without moving the concept out of the feature.

Alternatives considered:

- **Reuse the player form state.** The form carries text fields, validation and save attempts that
  have nothing to do with filtering.
- **A feature-local model.** Works now, but `MainScreen` and the domain predicate would both need
  it, and it would be the wrong home if filtering later moves into the DAO.

### The panel edits a draft; only Apply commits

The sheet keeps its own draft, seeded from the applied filters each time it opens. Apply commits
and closes; Cancel, the scrim and the back action discard. Reset clears the draft and keeps the
sheet open, and is disabled when the draft is already empty.

Why: one confirmation point makes Cancel unambiguous and lets Reset be undone by Cancel.

Alternatives considered:

- **Apply on every field change.** Feels immediate but removes Cancel, makes Reset a committed
  action and recreates the pager while the user is still choosing.
- **Reset applies and closes.** Faster for the only-favourites mistake, but breaks the draft model.

### Debounce the query only, then combine with filters

The ViewModel keeps the existing debounce on the query and combines the debounced query with the
filter flow before recreating the pager:

```
searchQuery.debounce(blank ? 0 : 300ms)
    .combine(playersFilters) { query, filters -> query to filters }
    .flatMapLatest { (query, filters) -> Pager(...).filter(pagePredicate) }
```

Why: applying a filter should feel instant. If filters entered the flow before the debounce, a
filter applied while a non-blank query is active would wait 300 ms. Combining after the debounce
keeps pager recreation tied to settled input while filters commit immediately.

Paging stays in memory per page. Paging 3.5.3 explicitly handles the "aggressive filtering" case:
`PagingDataPresenter` resends an access hint when an insert becomes empty after filtering and sends
an initialization hint when the presented list is empty, so the list does not stall before the
first match. A SQL implementation is unnecessary for this change.

### The app bar receives only the action and the count

`MainSearchTopAppBar` gains `onFilterClick` and `activeFilterCount`. It renders the tune icon with
a badge when the count is greater than zero and an accessibility description that includes the
count. Players passes the real action and count; Rules passes a no-op action and zero, per the
confirmed decision to keep the icon visible and inert on Rules.

Why: the app bar stays dumb and reusable, and the badge state has one input. The sheet is rendered
by `MainScreen`, not by the app bar.

### Picker reuse needs a flexible menu width

`FormDropDownMenu` hardcodes a 300 dp wide menu and `FormDropDownMenuWithSearch` hardcodes
560 dp, which overflows a phone bottom sheet. The pickers get an optional menu modifier or width
parameter whose default preserves current form behavior; the sheet passes a flexible width. The
country search uses `SearchText.matches` so accents do not matter, and always keeps an "all
countries" option available.

Why: touching shared components without changing their default output avoids regressions in the
player form.

### Empty states are chosen from applied filters, not from the store

`PlayersScreen` shows the no-results message when a query or filters are active and the paged list
is empty, and the existing add-player call to action only when neither is active. When only the
favourites filter is active, the query is empty and nothing matches, it shows the
no-favourite-players message. No reset action is added to the list.

Why: the screen cannot distinguish an empty store from a fully filtered store without an extra
unfiltered count, and the badge already explains why the list is filtered. The frequent
first-use case (tapping the star filter with no favourites) gets a specific explanation.

## Risks / Trade-offs

- **Applied filters exist in `MainScreen` and in `PlayersUiState`.** Same duplication the query
  already has. The one-way flow keeps them consistent; no other component may mutate filters.
  Mitigation: document filters as app-bar chrome in `docs/testing.md` as part of the change.
- **`rememberSaveable` needs a `Saver`.** Enums cannot be saved directly. Mitigation: a list/map
  saver stores enum names and falls back to "all" for unknown names, so a process-death restore
  never crashes.
- **Dropdown popups inside the sheet on small screens.** This is the most fragile UI area.
  Mitigation: full expansion, scrollable body, fixed footer, IME padding, flexible menu width,
  and a manual check on a small phone in portrait and landscape.
- **In-memory filtering increases page work.** Acceptable for a local Room source with 50-item
  pages. Mitigation: keep the predicate trivial and covered by L1 tests.
- **Rules keeps an active no-op icon.** Confirmed decision C. It can look like a bug; the spec
  states the placeholder explicitly so it is intentional, and hiding it later is a small change.
- **Filtered empty store shows no-results instead of the add-player call to action.** The screen
  cannot tell the two apart without an extra count. Accepted for this change.

## Migration Plan

No data or schema migration. The change is additive UI and pure domain logic. Rollback is removing
the sheet host and the badge and restoring the placeholder action; no stored state depends on it.
