# Proposal

## Why

The Players filter sheet shows the attribute name inside a dropdown only while that filter is
unset, and the selected value replaces the name once a filter is chosen. Users therefore cannot
tell which attribute a value belongs to. The dedicated "no favourite players yet" empty state also
duplicates the general no-results state for no benefit, and its message does not explain that the
applied filters caused the empty list.

## What Changes

- Remove the favourites-only empty state so every empty result caused by a query or filters shows
  one no-results message.
- Reword the no-results message to mention the search and the filters, so it is accurate whether
  or not filters are active.
- Remove the now-unused strings `no_favourite_players_yet` and `filter_all_countries`.
- Render each player filter as one row: the attribute name on the left and the current value on the
  right. An unrestricted filter shows "All" (localized) as its value.
- Show "All" in every dropdown's "all" option, including the country dropdown, instead of
  "All countries".
- Add a filter-specific row variant so the shared country dropdown used by the player form and
  Settings keeps its current presentation.
- Update the affected unit tests and the player filters specification.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `ui/player-filters`: filtered empty results always use a single no-results message, and each
  filter control presents the attribute name beside its current value with "All" when
  unrestricted.

## Impact

- `app/src/main/java/com/guimor/tennisumpire/feature/players/list/PlayersEmptyState.kt`
- `app/src/main/java/com/guimor/tennisumpire/feature/players/list/PlayersScreen.kt`
- `app/src/main/java/com/guimor/tennisumpire/feature/players/list/components/PlayerFiltersSheet.kt`
- `app/src/main/java/com/guimor/tennisumpire/ui/designsystem/FormDropDownMenu.kt`
- `app/src/main/java/com/guimor/tennisumpire/ui/designsystem/FormDropDownMenuWithSearch.kt`
- `app/src/main/res/values/strings.xml` and `app/src/main/res/values-es/strings.xml`
- `app/src/test/java/com/guimor/tennisumpire/feature/players/list/PlayersEmptyStateTest.kt`
- `openspec/specs/ui/player-filters/spec.md` (delta)
