# Spec Delta

## MODIFIED Requirements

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

## ADDED Requirements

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
