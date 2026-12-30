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
The form SHALL offer two player slots for singles and four for doubles, grouped as Player 1 and
Player 2 versus Player 3 and Player 4. Unselected slots SHALL be valid and display localized
`Player 1..4` labels; selected slots SHALL display the player's name.

#### Scenario: Singles slots
- **WHEN** the match type is singles
- **THEN** the form shows Player 1 and Player 2 only
- **AND** Player 1 represents team one and Player 2 represents team two

#### Scenario: Doubles slots
- **WHEN** the match type is doubles
- **THEN** the form shows Player 1, Player 2, Player 3, and Player 4
- **AND** Player 1 and Player 2 form team one while Player 3 and Player 4 form team two

#### Scenario: Unselected players remain valid
- **WHEN** the user leaves every player slot unselected
- **THEN** the form shows the default Player slot labels
- **AND** the form does not report player validation errors

#### Scenario: Switching to singles clears extra slots
- **WHEN** the user switches from doubles to singles after selecting Player 3 or Player 4
- **THEN** slots 3 and 4 are cleared

### Requirement: Player selection is paged and searchable
Each player slot SHALL open a picker that lists active players with paging and integrated search,
and SHALL include a "None" option to leave the slot unselected. The same player SHALL NOT be
selectable in more than one slot.

#### Scenario: Search filters players
- **WHEN** the user types a player name in the player picker search
- **THEN** the paged list shows only matching active players

#### Scenario: Leave a slot unselected
- **WHEN** the user chooses the "None" option for a player slot
- **THEN** the slot becomes unselected and shows its default Player label

#### Scenario: Prevent duplicate players
- **WHEN** a player is already selected in another slot
- **THEN** that player cannot be selected again in the current slot

### Requirement: Surface is optional and deselectable
The form SHALL offer the four fixed surfaces and start with none selected. Selecting a surface
SHALL set it, and activating the selected surface again SHALL clear it.

#### Scenario: Select and clear a surface
- **WHEN** the user selects a surface and then activates it again
- **THEN** the surface is selected and then becomes unselected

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
The form SHALL offer the active rules in a searchable selectable list and SHALL allow leaving
the rule unselected. The rule options SHALL reflect changes to the stored active rules.

#### Scenario: Leave rule unselected
- **WHEN** the user does not choose a rule
- **THEN** the result is stored without a rule reference

#### Scenario: Search and select a rule
- **WHEN** the user searches for a rule and selects it
- **THEN** the selected rule is shown in the form

#### Scenario: Active rules change
- **WHEN** an active rule is added or removed while the form is open
- **THEN** the searchable rule options update to match the active rules

### Requirement: Winner is manual only without a rule
When no rule is selected, the form SHALL require choosing the winner between team one and team
two. When a rule is selected, the manual winner selector SHALL NOT be used because the winner
will be derived from the result score, and saving SHALL be unavailable until that result section
exists.

#### Scenario: Manual winner required without a rule
- **WHEN** no rule is selected and the user attempts to save without choosing a winner
- **THEN** validation fails, the winner control reports an error, and no result is stored

#### Scenario: Save a completed result without a rule
- **WHEN** no rule is selected and the user chooses a winner and saves
- **THEN** a completed result is stored with the chosen winner, selected participants, date,
  type, optional surface, and optional duration

#### Scenario: Rule selected blocks saving
- **WHEN** the user selects a rule
- **THEN** the manual winner selector is replaced by guidance that the winner comes from the
  result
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
