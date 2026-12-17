# Design

## Context

See `proposal.md` for motivation and `specs/ui/player-filters/spec.md` for the behavior contract.

Two design-system composables render the filter controls today:

- `FormDropDownMenu` renders an optional icon, a spacer and an outlined read-only `TextField` inside
  an `ExposedDropdownMenuBox`. It is used only by `PlayerFiltersSheet`.
- `FormDropDownMenuWithSearch` renders a searchable dropdown with an inner search `TextField`, IME
  padding and an "all" option. It is used by the filter sheet (country), the player form (country)
  and Settings (language).

Both display `value ?: label` inside the `TextField`, so the attribute name only appears while the
filter is unset.

## Goals / Non-Goals

**Goals:**

- Make every filter row self-describing: attribute name on the left, current value on the right.
- Keep the player form and Settings dropdowns visually unchanged.
- Collapse the empty-state variants into one message.

**Non-Goals:**

- Redesign the favourites toggle.
- Change how filters are applied, staged or persisted.
- Introduce a new dropdown implementation or replace Material 3 menus.

## Decisions

### Add an optional row label to the shared dropdowns

Add a nullable `rowLabel: String? = null` parameter to both `FormDropDownMenu` and
`FormDropDownMenuWithSearch`. When it is set:

- the attribute name is rendered at the start of the existing row, instead of the icon/spacer slot;
- the `TextField` displays `value ?: noneLabel` instead of `value ?: label`;
- the rest of the popup behavior (search, IME padding, "all" option, selection highlighting) is
  unchanged.

The filter sheet passes `rowLabel` for all four controls; the player form and Settings omit it and
keep their current rendering.

Alternatives considered:

- *Change the shared components unconditionally*: rejected because it would move the player form's
  country label out of its field and alter the Settings language row.
- *Duplicate the menu implementation in the players feature*: rejected because the searchable menu
  carries non-trivial behavior (focus, IME padding, filtering) that would drift between copies.
- *Build a new composable from scratch*: rejected for the same reason; a parameter keeps one source
  of truth.

### Layout the row as label plus flexible control

Each row is a `Row` with the label taking `Modifier.weight(1f)` and the dropdown taking the
remaining width, so long labels such as "Mano dominante" stay on one line and the values line up.
The country flag stays as the leading icon inside the value field.

### Use one empty state

`playersEmptyState` becomes: no items and no query and no active filters means `EmptyStore`; no
items with a query or active filters means `NoResults`; otherwise `None`. The `NoFavourites` value
and its branch are removed, and favourites-only empty results fall into `NoResults`.

### One no-results string

Keep a single string (the existing `no_players_found` key, reworded) for every no-results case:
"No players match the search or filters" / "No hay jugadores que coincidan con la búsqueda o los
filtros". `no_favourite_players_yet` and `filter_all_countries` are removed because nothing
references them after the change.

### Accessibility

The visible label is a sibling `Text`, so the row should merge its semantics (for example with
`Modifier.semantics(mergeDescendants = true)` on the row) so accessibility services read the
attribute name together with the current value. This satisfies the scenario added to the spec.

## Risks / Trade-offs

- [Shared dropdown API change] -> The parameter is optional and defaults preserve current behavior;
  verify the player form and Settings visually or with previews.
- [Long labels on narrow screens] -> Let the label take a weighted width and allow wrapping; keep
  the control from collapsing by giving it a minimum width.
- [Accessibility regression] -> Merge row semantics and check with TalkBack in the sheet.
- [Test churn] -> Update `PlayersEmptyStateTest` favourites cases to expect `NoResults` and keep
  coverage of the query-plus-filter combination.

## Migration Plan

Not applicable: no persisted data or schema changes.
