# results/result-form Specification

## Purpose

Defines the creation and edit-ready result form: its fields, defaults, player picker, optional
selections, score entry, validation, winner derivation, and save eligibility.

## Requirements

### Requirement: Form opens with creation defaults
The result form SHALL default to a singles match, today's date, no surface, no duration, no
selected players, and no score sets.

#### Scenario: Open a new result
- **WHEN** the user opens the result creation form
- **THEN** match type is singles
- **AND** the date field shows the current date
- **AND** surface, duration, all player slots, and the score section are empty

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

### Requirement: Form supports creation and edit-ready state
The form SHALL initialize with defaults for creation and SHALL be able to initialize from an
existing match for editing. Edited matches SHALL retain their stored rule reference. Modified
forms SHALL ask for confirmation before leaving.

#### Scenario: Back with unsaved changes
- **WHEN** the user modifies the form and navigates back
- **THEN** an unsaved-changes dialog is shown

#### Scenario: Discard changes
- **WHEN** the user confirms discarding changes
- **THEN** the form closes without storing anything

#### Scenario: Edit mode loads existing values
- **WHEN** the form is initialized for an existing match
- **THEN** its editable fields, participants, and score sets are populated from that match

#### Scenario: Edit mode preserves the stored rule reference
- **WHEN** an existing match with a stored rule reference is edited and saved
- **THEN** the stored rule reference remains unchanged

### Requirement: Creation action is labeled Add result
The result creation form SHALL label its save action `Add result` instead of `Create result`.
Edit mode SHALL retain its existing save-changes label.

#### Scenario: New result action label
- **WHEN** the result form is open for creation
- **THEN** the save action reads Add result in English and its localized equivalent in Spanish

### Requirement: Result form fields align to the content edge
The surface label and duration pill SHALL align to the same left content edge as the other form
sections.

#### Scenario: Field alignment
- **WHEN** the result form is displayed
- **THEN** the surface label and duration pill start at the form content edge without extra
  horizontal indentation

### Requirement: Players section is visually separated
The Players section SHALL be preceded and followed by a horizontal divider that spans the full
screen width, and SHALL show its title with the emphasized section-header color treatment.

#### Scenario: Players section boundaries
- **WHEN** the Players section is displayed
- **THEN** a horizontal divider appears above it and another appears below it, spanning from the
  left edge to the right edge of the screen
- **AND** its title uses the colored section-header treatment

### Requirement: Duration control aligns left
The duration pill SHALL align to the left edge of the form content instead of being centered.

#### Scenario: Duration alignment
- **WHEN** the duration field is displayed
- **THEN** the duration pill is positioned at the left of its field area

### Requirement: Score section follows Players
The result form SHALL show a score section after the Players section. The section SHALL show
team one in the top score row and team two in the bottom score row, sharing ordered set columns.
Set columns SHALL scroll horizontally when needed while the team labels stay visible.

#### Scenario: Score section placement
- **WHEN** the result form is displayed
- **THEN** the score section appears after the Players section

#### Scenario: Team rows align to set columns
- **WHEN** the score section has sets
- **THEN** team one scores occupy the top row and team two scores occupy the bottom row of the
  same ordered set columns

#### Scenario: Many sets scroll horizontally
- **WHEN** the set columns exceed the available width
- **THEN** the set columns scroll horizontally while the team labels remain visible

### Requirement: Score rows show shortened team labels
Team rows SHALL label selected players with the first-name initial and last name (for example
`G. Mora`), with doubles pairs separated by `/`. Unselected slots SHALL keep their existing
Player slot labels. Labels SHALL remain within the label area by wrapping or truncating.

#### Scenario: Singles abbreviation
- **WHEN** Guillermo Mora is selected as team one's player
- **THEN** the team one score label reads `G. Mora`

#### Scenario: Doubles abbreviation
- **WHEN** Guillermo Mora and Marcos Hernández are selected as team one's pair
- **THEN** the team one score label reads `G. Mora / M. Hernández`

#### Scenario: Unselected team label
- **WHEN** a team's player slots are unselected
- **THEN** its score label uses the existing default Player slot labels

### Requirement: Sets start empty and are added by type
The score section SHALL start with no sets and an `Add set` action. Activating it SHALL offer a
games set or a tiebreak set; choosing one SHALL append an empty set column. Up to 9 sets SHALL be
allowed; adding SHALL be disabled at 9. Only the last set SHALL be removable, and a set's type
SHALL NOT be changeable after it is added.

#### Scenario: Add a games set
- **WHEN** the user chooses a games set from the `Add set` action
- **THEN** an empty games set column is appended at the end

#### Scenario: Add a tiebreak set
- **WHEN** the user chooses a tiebreak set from the `Add set` action
- **THEN** an empty tiebreak set column is appended at the end

#### Scenario: Add disabled at nine sets
- **WHEN** the score section has 9 sets
- **THEN** the `Add set` action is disabled

#### Scenario: Remove the last set
- **WHEN** the user removes the last set
- **THEN** only the final set column is removed

#### Scenario: Removing the only set restores the empty state
- **WHEN** the score section has one set and the user removes it
- **THEN** the score section returns to the empty state with `Add set`

#### Scenario: Set type cannot be changed
- **WHEN** a set column already exists
- **THEN** the form offers no control to change its type

### Requirement: Only tiebreak sets carry a type badge
Games set columns SHALL show no set number or type label. Tiebreak set columns SHALL show a `TB`
badge above the column.

#### Scenario: Games set header
- **WHEN** a games set column is displayed
- **THEN** its header shows no set number or type label

#### Scenario: Tiebreak set header
- **WHEN** a tiebreak set column is displayed
- **THEN** its header shows a `TB` badge

### Requirement: Score cells accept numeric input
Each score cell SHALL be an editable field accepting only digits, at most two characters long,
and focusing it SHALL open a numeric keyboard. Empty cells SHALL be allowed while editing.

#### Scenario: Numeric keyboard
- **WHEN** the user focuses a score cell
- **THEN** a numeric keyboard is requested

#### Scenario: Non-digit input is rejected
- **WHEN** the user enters a non-digit character into a score cell
- **THEN** the character is not accepted

#### Scenario: Input is limited to two digits
- **WHEN** the user enters more than two digits into a score cell
- **THEN** only the first two digits are kept

#### Scenario: Empty cell
- **WHEN** a score cell has not been filled
- **THEN** it remains empty without error while editing

### Requirement: Set and match winners come from scores
A set SHALL have a winner when both scores are filled and unequal; the higher score wins and
equal scores make the set a draw with no winner. When all existing sets are complete, the match
winner SHALL be the team with more set wins; equal set wins SHALL be a match draw. A tiebreak set
counts as one set. If any existing set is incomplete, no match winner SHALL be shown.

#### Scenario: Higher score wins a set
- **WHEN** a set has scores 6 and 4
- **THEN** the team with 6 wins that set

#### Scenario: Equal scores draw a set
- **WHEN** a set has equal scores for both teams
- **THEN** that set has no winner

#### Scenario: Tiebreak set counts as a set
- **WHEN** a completed match includes a tiebreak set won by a team
- **THEN** that set counts toward the team's set wins

#### Scenario: Equal sets won draw the match
- **WHEN** all sets are complete and both teams have won the same number of sets
- **THEN** the match is a draw

#### Scenario: A drawn set does not award a win
- **WHEN** a completed match has sets 6-4 and 6-6
- **THEN** team one wins the match with one set win to zero

#### Scenario: Incomplete set hides the match winner
- **WHEN** any existing set is missing a score
- **THEN** the form shows no match winner

### Requirement: Score winners are highlighted visually
The winning cell of a decided set SHALL have a distinct filled background while losing and drawn
cells keep the base background; all score cells SHALL keep the same border color. When a match
winner exists, that team's label SHALL be emphasized with a container and a non-color cue; a
draw SHALL show a draw label without highlighting either team. Highlight changes SHALL not block
input.

#### Scenario: Winning set cell is filled
- **WHEN** a set has a winner
- **THEN** only the winning team's cell uses the winning background

#### Scenario: Drawn set has no highlighted cell
- **WHEN** a set has equal scores
- **THEN** neither cell uses the winning background

#### Scenario: Match winner label is emphasized
- **WHEN** the match has a winner
- **THEN** that team's label shows the emphasized container and non-color indicator

#### Scenario: Draw shows no highlighted team
- **WHEN** the match is a draw
- **THEN** a draw label is shown and neither team label is emphasized

### Requirement: Score validation gates saving
Saving SHALL require at least one set and both scores filled in every existing set. Equal scores
SHALL be valid. When score validation fails, the form SHALL report a distinct error for no sets
versus one or more incomplete sets, reveal the score section, and store nothing; date validation
SHALL still apply.

#### Scenario: Save with no sets fails
- **WHEN** the user attempts to save with no sets
- **THEN** score validation fails with an error indicating that at least one set is required
- **AND** the score section is revealed
- **AND** no result is stored

#### Scenario: Save with an incomplete set fails
- **WHEN** the user attempts to save while any set is missing a score
- **THEN** score validation fails with an error indicating that every set's scores must be
  completed
- **AND** the error is distinct from the no-sets error
- **AND** the score section is revealed
- **AND** no result is stored

#### Scenario: Equal set scores are valid
- **WHEN** every set has both scores filled, including equal scores
- **THEN** score validation passes

#### Scenario: Missing date still blocks saving
- **WHEN** the date is missing and the score is valid
- **THEN** date validation fails and no result is stored

### Requirement: Saving stores score set types and order
Saved sets SHALL be numbered by their column order. Games sets SHALL store both teams' game
scores with tiebreak points unset; tiebreak sets SHALL store both teams' tiebreak points with
game scores unset. Normal sets SHALL NOT record detailed tiebreak points. Editing SHALL load
stored games sets and tiebreak sets as their corresponding column types.

#### Scenario: Save games sets
- **WHEN** the user saves games sets 6-4 and 5-7
- **THEN** sets 1 and 2 store those game scores with no tiebreak points

#### Scenario: Save tiebreak set
- **WHEN** the user saves a tiebreak set 10-8
- **THEN** the set stores tiebreak points 10-8 with game scores unset

#### Scenario: Normal set does not record tiebreak points
- **WHEN** the user enters 7-6 in a games set and saves
- **THEN** the set stores game scores 7-6 with tiebreak points unset

#### Scenario: Edit loads stored set types
- **WHEN** the form loads a match with a games set and a tiebreak set
- **THEN** the games set appears as a games column and the tiebreak set appears with a `TB` badge

### Requirement: Saving derives the winner and preserves rule references
When validation passes, saving SHALL store the match as `COMPLETED` with the derived winner, or
with no winner for a draw. New results SHALL be stored without a rule reference; editing an
existing match SHALL preserve its stored rule reference. Saving SHALL NOT require selecting a
rule or a manual winner.

#### Scenario: Save a won result
- **WHEN** a valid score is saved and a team has more set wins
- **THEN** the match is stored as `COMPLETED` with that team as winner

#### Scenario: Save a drawn result
- **WHEN** a valid score is saved with equal set wins
- **THEN** the match is stored as `COMPLETED` with no winner

#### Scenario: New result has no rule reference
- **WHEN** a new result is saved
- **THEN** its rule reference is unset

#### Scenario: Editing preserves a stored rule reference
- **WHEN** a match with a stored rule reference is edited and saved
- **THEN** its rule reference is unchanged

### Requirement: Result form sections animate size changes
Changing the match type or adding or removing a set SHALL animate the affected form section's
size change instead of jumping abruptly between heights.

#### Scenario: Switch between singles and doubles
- **WHEN** the user switches the match type between singles and doubles
- **THEN** the Players section animates between its singles and doubles heights

#### Scenario: Add a set
- **WHEN** the user adds a set by choosing games or tiebreak
- **THEN** the score section animates to its new height

#### Scenario: Remove the last set
- **WHEN** the user removes the last set
- **THEN** the score section animates to its reduced height or back to the empty state

### Requirement: Score section is separated from the save action
The score section SHALL be followed by a horizontal divider spanning the full screen width, and
the save action SHALL sit below that divider in its own content section.

#### Scenario: Divider separates score and save action
- **WHEN** the result form is displayed
- **THEN** a full-width horizontal divider appears below the score section
- **AND** the save action appears below the divider, visually separated from the score

#### Scenario: Score validation reveals the score section
- **WHEN** score validation fails and the score section is revealed
- **THEN** the revealed target remains the score section above the divider

### Requirement: Adding a set focuses its team-one score cell
After a new set is appended, the form SHALL focus the new set's team-one score cell, bring it
into view, and open the numeric keyboard automatically. Loading existing sets, removing a set,
or failing validation SHALL NOT move focus.

#### Scenario: Focus after adding a games set
- **WHEN** the user appends a games set
- **THEN** the new set's team-one score cell receives focus
- **AND** the new set is brought into view
- **AND** the numeric keyboard is requested

#### Scenario: Focus after adding a tiebreak set
- **WHEN** the user appends a tiebreak set
- **THEN** the new set's team-one score cell receives focus
- **AND** the new set is brought into view
- **AND** the numeric keyboard is requested

#### Scenario: Loading an existing result does not steal focus
- **WHEN** the edit form loads existing sets
- **THEN** no score cell is automatically focused and no keyboard is requested

#### Scenario: Removing a set does not steal focus
- **WHEN** the user removes the last set
- **THEN** no remaining score cell is automatically focused and no keyboard is requested
