# Spec Delta

## MODIFIED Requirements

### Requirement: Player selection is paged and searchable
Each player slot SHALL be a read-only field that opens a modal bottom sheet for single selection.
The sheet SHALL contain an auto-focused search field in its header and a paged, searchable list
of active players below it. The field SHALL retain its `Player 1..4` label and SHALL NOT show a
trailing chevron. The sheet SHALL NOT repeat the slot label as a separate title or include a
`None` option. The sheet SHALL expose a clear action that removes the current player and closes
the sheet. The same player SHALL NOT be selectable in more than one slot.

#### Scenario: Open the player sheet
- **WHEN** the user taps an unselected player slot
- **THEN** a modal bottom sheet opens with the search field focused
- **AND** the sheet lists active players in a paged list below the search field

#### Scenario: Search filters players
- **WHEN** the user types a player name in the sheet's search field
- **THEN** the paged list shows only matching active players

#### Scenario: Select a player
- **WHEN** the user selects a player from the sheet
- **THEN** the selected player's name is shown in the slot
- **AND** the sheet closes and the search query is reset

#### Scenario: Leave a slot unselected
- **WHEN** the user opens a player slot with a selected player and activates the clear action
- **THEN** the player is removed and the sheet closes
- **AND** the slot shows its default Player label

#### Scenario: Player label is not duplicated
- **WHEN** the user opens a player slot sheet
- **THEN** the sheet contains no separate slot-title heading repeating the field label

#### Scenario: Prevent duplicate players
- **WHEN** a player is already selected in another slot
- **THEN** that player cannot be selected again in the current slot

### Requirement: Surface is optional and deselectable
The form SHALL offer the four fixed surfaces in an anchored inline single-select menu and SHALL
start with none selected. The field SHALL NOT show a trailing chevron. The menu SHALL NOT include
a `None` option. Opening the field SHALL expose a clear action that removes the selected surface
and closes the menu.

#### Scenario: Select and clear a surface
- **WHEN** the user selects a surface from the menu and later opens the field and activates the clear action
- **THEN** the surface is selected and shown in the field
- **AND** activating clear unselects the surface and closes the menu

### Requirement: Rule is optional and searchable
The form SHALL offer the active rules through a read-only field that opens a modal bottom sheet
for single selection, and SHALL allow leaving the rule unselected. The sheet SHALL contain an
auto-focused search field in its header and a lazy list of matching active rules below it. The
field SHALL NOT show a trailing chevron. The sheet SHALL NOT include a `None` option. The sheet
SHALL expose a clear action that removes the selected rule and closes the sheet. The rule
options SHALL reflect changes to the stored active rules.

#### Scenario: Leave rule unselected
- **WHEN** the user does not choose a rule
- **THEN** the result is stored without a rule reference

#### Scenario: Search and select a rule
- **WHEN** the user searches for a rule and selects it
- **THEN** the selected rule is shown in the form
- **AND** the sheet closes and the search query is reset

#### Scenario: Clear a selected rule
- **WHEN** the user opens the rule sheet with a selected rule and activates the clear action
- **THEN** the rule becomes unselected and the sheet closes

#### Scenario: Active rules change
- **WHEN** an active rule is added or removed while the form is open
- **THEN** the searchable rule options update to match the active rules

### Requirement: Players section is visually separated
The Players section SHALL be preceded and followed by a horizontal divider that spans the full
screen width, and SHALL show its title with the same emphasized color treatment used by rule
section headers.

#### Scenario: Players section boundaries
- **WHEN** the Players section is displayed
- **THEN** a horizontal divider appears above it and another appears below it, spanning from the left edge to the right edge of the screen
- **AND** its title uses the colored section-header treatment
