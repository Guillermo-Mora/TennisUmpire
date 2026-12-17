# Spec Delta

## Purpose

Creating and editing player records, including the duplicate-name confirmation that runs before saving a player whose name matches another player.

## ADDED Requirements

### Requirement: Player names are not unique in storage
The system SHALL allow multiple player records with identical first and last names; name uniqueness MUST NOT be enforced by the database.

#### Scenario: Two players with the same name are stored
- **WHEN** a player with first name "Pablo" and last name "Mora" is stored while another player with the same first and last name already exists
- **THEN** both records are persisted

### Requirement: Saving checks the player table for the same name
When the user submits a valid player form, the system SHALL check only the player table for another player whose first name and last name both match, comparing each field case-insensitively, before persisting the player. If the form has validation errors, the check MUST NOT run and the errors are shown instead.

#### Scenario: Case-insensitive match is reported
- **GIVEN** a player with first name "Pablo" and last name "Mora" exists
- **WHEN** the user saves a new player with first name "pablo" and last name "MORA"
- **THEN** the save is stopped and the duplicate-name confirmation is shown

#### Scenario: Accented characters match case-insensitively
- **GIVEN** a player with first name "Álvaro" and last name "Núñez" exists
- **WHEN** the user saves a new player with first name "álvaro" and last name "núñez"
- **THEN** the save is stopped and the duplicate-name confirmation is shown

#### Scenario: Names are compared field by field
- **GIVEN** a player with first name "Guillermo Mora" and last name "Mortes" exists
- **WHEN** the user saves a new player with first name "Guillermo" and last name "Mora Mortes"
- **THEN** no duplicate is reported and the player is saved

#### Scenario: Other tables are not checked
- **GIVEN** a rule named "Pablo Mora" exists and no player has that name
- **WHEN** the user saves a new player with first name "Pablo" and last name "Mora"
- **THEN** no duplicate is reported and the player is saved

#### Scenario: Validation runs before the check
- **GIVEN** the player form has a blank required field
- **WHEN** the user submits the form
- **THEN** the validation error is shown and no duplicate-name confirmation appears

### Requirement: The edited player is excluded from the check
When editing an existing player, the system SHALL exclude that player from the duplicate-name check.

#### Scenario: Saving an edited player without changing the name
- **GIVEN** a player "Ned Kelly" exists and no other player has that name
- **WHEN** the user edits that player and saves without changing the name
- **THEN** no duplicate is reported and the save succeeds

### Requirement: Duplicate player name opens a confirmation dialog
When a duplicate player name is found, the system SHALL persist nothing and show a modal dialog with a title, a description naming the duplicate, and two actions: cancel and a confirm action labeled the same as the form's save button ("Create player" when creating, "Save changes" when editing).

#### Scenario: Dialog is shown instead of a snackbar
- **WHEN** the duplicate check finds another player with the same name
- **THEN** the dialog is shown, no player is saved, and no "already exists" snackbar is shown

#### Scenario: Cancelling returns to the form
- **WHEN** the user selects cancel or dismisses the dialog
- **THEN** the dialog closes, no player is saved, and the form remains editable

#### Scenario: Confirming saves without re-checking
- **WHEN** the user selects the confirm action
- **THEN** the player is saved without running the duplicate check again, the success message is shown, and the app navigates back

### Requirement: Repeated save actions create at most one player
While a save or duplicate-name check is in progress, the system SHALL ignore further save activations and keep the form's save action disabled. After a successful save, the save action MUST remain disabled until the screen navigates back.

#### Scenario: Double-tapping save creates one player
- **GIVEN** a valid new player form
- **WHEN** the save action is activated twice in quick succession
- **THEN** exactly one player is created and one navigation back occurs

#### Scenario: Double-tapping confirm creates one player
- **GIVEN** the duplicate-name confirmation dialog is open
- **WHEN** the confirm action is activated twice in quick succession
- **THEN** exactly one player is created

#### Scenario: Failed save can be retried
- **GIVEN** persisting the player fails with an error
- **WHEN** the error is reported to the user
- **THEN** the save action is enabled again and a later save attempt is processed
