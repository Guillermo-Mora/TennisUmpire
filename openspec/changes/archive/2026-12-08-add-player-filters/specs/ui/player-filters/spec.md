# Spec Delta

## Purpose

Lets users narrow the Players list by country, gender, dominant hand, backhand and favourites,
independently of the search query and of the Rules tab.

## ADDED Requirements

### Requirement: The Players filter action opens the filter panel

On the Players tab, activating the filter action in the top app bar SHALL open a bottom sheet that
contains the player filters. The panel SHALL be seeded with the filters currently applied to the
Players list.

#### Scenario: Opening the panel

- **WHEN** the user activates the filter action on the Players tab
- **THEN** the player filters bottom sheet is shown
- **AND** every field shows the value currently applied to the list

#### Scenario: Reopening after applying

- **WHEN** the user applies filters, closes the panel and opens it again
- **THEN** the panel shows the applied values

### Requirement: The panel exposes the player attributes

The panel SHALL offer a country picker with search, a gender dropdown, a dominant hand dropdown, a
backhand dropdown and a favourites-only toggle. Each dropdown SHALL accept a single value and SHALL
offer an "all" option that does not restrict the list. The favourites toggle SHALL start off.

#### Scenario: Country is searchable

- **WHEN** the user types in the country picker
- **THEN** only countries whose names match the text remain in the list
- **AND** the "all countries" option stays available

#### Scenario: Small option lists open fully

- **WHEN** the user opens the gender, dominant hand or backhand dropdown
- **THEN** every option of that attribute is listed without an inner search field

#### Scenario: All includes missing values

- **WHEN** an attribute is set to "all"
- **THEN** players whose value for that attribute is missing are not excluded

#### Scenario: Favourites only

- **WHEN** the favourites-only toggle is on
- **THEN** only players marked as favourites match
- **AND** the other filters still restrict the same list

### Requirement: Filter changes are staged until applied

Changing a field SHALL only update the panel's draft. Applying SHALL commit the draft to the
Players list and close the panel. Cancelling, dismissing the panel or the back action SHALL discard
the draft and leave the applied filters unchanged.

#### Scenario: Apply updates the list

- **WHEN** the user changes one or more fields and activates Apply
- **THEN** the Players list shows only matching players
- **AND** the panel closes

#### Scenario: Cancel discards the draft

- **WHEN** the user changes a field and activates Cancel
- **THEN** the panel closes
- **AND** the Players list keeps the previously applied filters
- **AND** reopening the panel shows the previously applied values

#### Scenario: Dismissing discards the draft

- **WHEN** the user changes a field and dismisses the panel without applying
- **THEN** the Players list keeps the previously applied filters

#### Scenario: Applying unchanged filters closes the panel

- **WHEN** the user opens the panel and activates Apply without changing anything
- **THEN** the panel closes
- **AND** the list is unchanged

### Requirement: Reset clears the draft without applying

Activating Reset SHALL restore every field to its "all" or off value while keeping the panel open
and SHALL NOT change the applied filters until the user applies. Reset SHALL be disabled when the
draft already contains no filters.

#### Scenario: Reset clears the fields

- **WHEN** the user activates Reset
- **THEN** every field shows its "all" or off value
- **AND** the panel stays open
- **AND** the Players list is unchanged

#### Scenario: Reset followed by Cancel

- **WHEN** the user activates Reset and then Cancel
- **THEN** the previously applied filters remain in effect

#### Scenario: Reset is disabled when empty

- **WHEN** the draft already has no filters
- **THEN** the Reset action is disabled

### Requirement: Filters combine with the search query

Filters and the search query SHALL combine with AND. Applying filters SHALL not change the query,
and changing the query SHALL not change the filters. Filters SHALL apply to the whole players
collection as it loads, not only to the items already displayed.

#### Scenario: Query and filters both restrict

- **WHEN** the query matches some players and a filter excludes one of them
- **THEN** the excluded player is not shown

#### Scenario: Clearing the query keeps the filters

- **WHEN** the user clears the search query while filters are applied
- **THEN** the filters remain applied
- **AND** the list shows every player that matches the filters

#### Scenario: Matches from later pages appear

- **WHEN** a player that matches the filters is not in the first loaded page
- **THEN** that player appears as the list continues loading

### Requirement: Active filters are visible in the app bar

While at least one player filter is active, the filter action SHALL show a badge with the number of
active filters and SHALL announce that number to accessibility services. With no active filters the
badge SHALL be absent.

#### Scenario: Badge shows the count

- **WHEN** the user applies two filters
- **THEN** the filter action shows a badge with the number two

#### Scenario: Badge disappears

- **WHEN** the user resets and applies the filters
- **THEN** the filter action shows no badge

#### Scenario: Count is announced

- **WHEN** accessibility services read the filter action with active filters
- **THEN** the description includes the number of active filters

### Requirement: Each tab keeps its own filters

Player filters SHALL be independent from the Rules tab and SHALL survive switching top-level tabs
and configuration changes. Player filter values SHALL not appear on the Rules tab.

#### Scenario: Switching tabs preserves the filters

- **WHEN** the user applies filters in Players, opens Rules and returns to Players
- **THEN** the Players filters and the filtered result are unchanged

#### Scenario: Rules is not affected

- **WHEN** the user applies player filters
- **THEN** the Rules tab state and list are unchanged

#### Scenario: Configuration change preserves the filters

- **WHEN** the device configuration changes while player filters are applied
- **THEN** the filters and the filtered result are retained

### Requirement: Filtered empty results are explained

When at least one player filter is active and no player matches, the list SHALL show a no-results
message and SHALL NOT show the add-player call to action. When only the favourites filter is active,
the query is empty and the user has no favourites, a message specific to favourites SHALL be shown.

#### Scenario: Filters exclude every player

- **WHEN** the applied filters match no player
- **THEN** a no-players-results message is shown
- **AND** the add-player call to action is not shown

#### Scenario: No favourites yet

- **WHEN** only the favourites filter is active, the query is empty and the user has no favourites
- **THEN** a no-favourite-players message is shown
- **AND** the add-player call to action is not shown

#### Scenario: Query and filters together

- **WHEN** the query and the filters together match no player
- **THEN** the no-players-results message is shown

### Requirement: The panel stays usable on short screens and with the keyboard

The panel SHALL keep its title and its actions reachable while its body scrolls. When the soft
keyboard is shown for the country search, the filter actions SHALL remain visible above the
keyboard.

#### Scenario: Short screen

- **WHEN** the panel is shown on a screen that cannot fit all fields at once
- **THEN** the fields scroll inside the panel
- **AND** the title and actions remain visible

#### Scenario: Country search with the keyboard

- **WHEN** the user focuses the country search and the soft keyboard is shown
- **THEN** the filter actions remain visible above the keyboard
