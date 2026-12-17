# Proposal

## Why

The Players filter panel only accepts one value per attribute, so a user cannot look for
left-handed players who play either one- or two-handed backhands, or for players from two
countries at once. This makes the panel unnecessarily restrictive, and it will get worse as new
values are added to the enums.

## What Changes

- Replace the single-value filter fields with multi-select sets: `countries`, `genders`,
  `dominantHands` and `backhands`. An empty set keeps meaning "no restriction".
- Redesign the panel into labelled sections. Gender, dominant hand and backhand become a subtitle
  followed by a wrapping row of chips, each with its attribute icon on the left. A selected chip
  shows a trailing X so the user knows it can be deselected by tapping it.
- Add a horizontal divider between sections, spanning the content edge to edge.
- Add a new searchable multi-select country component. The collapsed field shows "All countries",
  the single selected country, or an "N countries" summary; selected countries appear as removable
  flag chips below the field. The menu stays open while countries are toggled and offers an
  "All countries" row that clears the selection.
- Keep the favourites-only chip as a toggle, adding the same trailing X when selected.
- Count selected values in the app bar badge (with a capped display) instead of counting active
  sections.
- Update matching so values within one section combine with OR and sections combine with AND.
- Update the filters saver to persist sets, keeping the existing single-value encoding readable.

## Capabilities

### New Capabilities

_None._

### Modified Capabilities

- `ui/player-filters`: the panel's controls, selection semantics, badge count and country picker
  change from single-value dropdowns and label/value rows to multi-select chips and a dedicated
  country multi-select. The staged draft, reset, apply/cancel and search-combination behaviour is
  retained.

## Impact

- `app/src/main/java/com/guimor/tennisumpire/domain/model/player/PlayerFilters.kt`
- `app/src/main/java/com/guimor/tennisumpire/feature/players/list/PlayersSearch.kt`
- `app/src/main/java/com/guimor/tennisumpire/feature/players/list/PlayerFiltersSaver.kt`
- `app/src/main/java/com/guimor/tennisumpire/feature/players/list/components/PlayerFiltersSheet.kt`
- `app/src/main/java/com/guimor/tennisumpire/ui/designsystem/` (new multi-select component)
- `app/src/main/res/values/strings.xml` (summary and removal labels)
- `app/src/test/java/com/guimor/tennisumpire/domain/model/player/PlayerFiltersTest.kt`
- `app/src/test/java/com/guimor/tennisumpire/feature/players/list/PlayerFiltersSaverTest.kt`
- `app/src/test/java/com/guimor/tennisumpire/feature/players/list/PlayersSearchTest.kt`
- `FormDropDownMenu` becomes unused once the three single-value dropdowns are removed from the
  sheet; remove it or keep it as a design-system component.
