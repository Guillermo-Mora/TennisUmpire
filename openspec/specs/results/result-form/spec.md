# results/result-form Specification

## Purpose

Defines the creation and edit-ready result form: its fields, defaults, player and rule pickers,
optional selections, winner rules, validation, and save eligibility before the score/result
section exists.

## Requirements

### Requirement: Form opens with creation defaults
The result form SHALL default to a singles match, today's date, no surface, no duration, no
selected players, and no selected rule.

#### Scenario: Open a new result
- **WHEN** the user opens the result creation form
- **THEN** match type is singles
- **AND** the date field shows the current date
- **AND** surface, duration, all player slots, and rule are unselected

#### Scenario: Match type options
- **WHEN** the user selects the match type
- **THEN** the available choices are singles and doubles

### Requirement: Player slots follow the match type
The form SHALL offer two player slots for singles and four for doubles. Unselected slots SHALL be
valid and display localized `Player 1..4` labels; selected slots SHALL display the player's name.
Team headings SHALL appear only in doubles.

#### Scenario: Singles slots
- **WHEN** the match type is singles
- **THEN** the form shows Player 1 and Player 2 only
- **AND** no team headings are shown
- **AND** Player 1 represents team one and Player 2 represents team two

#### Scenario: Doubles slots
- **WHEN** the match type is doubles
- **THEN** the form shows Player 1, Player 2, Player 3, and Player 4
- **AND** Player 1 and Player 2 are grouped under Team 1 while Player 3 and Player 4 are grouped under Team 2

#### Scenario: Unselected players remain valid
- **WHEN** the user leaves every player slot unselected
- **THEN** the form shows the default Player slot labels
- **AND** the form does not report player validation errors

#### Scenario: Switching to singles clears extra slots
- **WHEN** the user switches from doubles to singles after selecting Player 3 or Player 4
- **THEN** slots 3 and 4 are cleared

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

### Requirement: Duration is optional in hours and minutes
The form SHALL allow an unset duration or a duration in hours and minutes from 0 hours 0 minutes
up to 23 hours 59 minutes. The user SHALL be able to clear a set duration back to unset.

#### Scenario: Leave duration unset
- **WHEN** the user does not open the duration picker
- **THEN** the saved result has no duration

#### Scenario: Set a duration
- **WHEN** the user confirms 2 hours 15 minutes in the duration picker
- **THEN** the form shows and stores a 2 hour 15 minute duration

#### Scenario: Clear a duration
- **WHEN** the user clears an already set duration
- **THEN** the duration becomes unset again

### Requirement: Date is required
The date field SHALL be required. Attempting to save without a date SHALL fail validation and
reveal the date field without storing anything.

#### Scenario: Save with a missing date
- **WHEN** the user clears the date and attempts to save
- **THEN** the date field shows a required error
- **AND** no result is stored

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

### Requirement: Winner is manual only without a rule
When no rule is selected, the form SHALL require choosing the winner between team one and team
two and SHALL display a required indicator for that choice. When a rule is selected, the manual
winner selector SHALL NOT be used because the winner will be derived from the result score, and
saving SHALL be unavailable until that result section exists.

#### Scenario: Manual winner shows required state
- **WHEN** no rule is selected
- **THEN** the winner control displays the required indicator with the same style and placement as the Date field

#### Scenario: Manual winner required without a rule
- **WHEN** no rule is selected and the user attempts to save without choosing a winner
- **THEN** validation fails, the winner control reports an error, and no result is stored

#### Scenario: Save a completed result without a rule
- **WHEN** no rule is selected and the user chooses a winner and saves
- **THEN** a completed result is stored with the chosen winner, selected participants, date,
  type, optional surface, and optional duration

#### Scenario: Rule selected blocks saving
- **WHEN** the user selects a rule
- **THEN** the manual winner selector and its required indicator are replaced by guidance that the winner comes from the result
- **AND** saving is disabled
- **AND** the selected rule is not persisted by this form yet

### Requirement: Form supports creation and edit-ready state
The form SHALL initialize with defaults for creation and SHALL be able to initialize from an
existing match for editing. Only creation is connected to navigation in this change. Modified
forms SHALL ask for confirmation before leaving.

#### Scenario: Back with unsaved changes
- **WHEN** the user modifies the form and navigates back
- **THEN** an unsaved-changes dialog is shown

#### Scenario: Discard changes
- **WHEN** the user confirms discarding changes
- **THEN** the form closes without storing anything

#### Scenario: Edit mode loads existing values
- **WHEN** the form is initialized for an existing match
- **THEN** its editable fields and participants are populated from that match

### Requirement: Winner choices truncate long names
Each manual winner choice SHALL display its player or team label on a single line and SHALL
truncate overflow with an ellipsis so the choice remains within the available width.

#### Scenario: Long winner name
- **WHEN** a player or team name does not fit in a winner choice
- **THEN** the label is truncated with an ellipsis instead of expanding or overflowing the control

### Requirement: Creation action is labeled Add result
The result creation form SHALL label its save action `Add result` instead of `Create result`.
Edit mode SHALL retain its existing save-changes label.

#### Scenario: New result action label
- **WHEN** the result form is open for creation
- **THEN** the save action reads Add result in English and its localized equivalent in Spanish

### Requirement: Result form fields align to the content edge
The surface label, duration pill, and rule field SHALL align to the same left content edge as the
other form sections. The rule field SHALL NOT show a leading icon or reserve space for one.

#### Scenario: Field alignment
- **WHEN** the result form is displayed
- **THEN** the surface label, duration pill, and rule field start at the form content edge without extra horizontal indentation

### Requirement: Players section is visually separated
The Players section SHALL be preceded and followed by a horizontal divider that spans the full
screen width, and SHALL show its title with the same emphasized color treatment used by rule
section headers.

#### Scenario: Players section boundaries
- **WHEN** the Players section is displayed
- **THEN** a horizontal divider appears above it and another appears below it, spanning from the left edge to the right edge of the screen
- **AND** its title uses the colored section-header treatment

### Requirement: Duration control aligns left
The duration pill SHALL align to the left edge of the form content instead of being centered.

#### Scenario: Duration alignment
- **WHEN** the duration field is displayed
- **THEN** the duration pill is positioned at the left of its field area
