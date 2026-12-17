# Spec Delta

## Purpose

Creating and editing rule records, including the duplicate-name confirmation that runs before saving a rule whose name matches another rule, and keeping default rule seeding idempotent without a unique constraint.

## ADDED Requirements

### Requirement: Rule names are not unique in storage
The system SHALL allow multiple rule records with identical names; name uniqueness MUST NOT be enforced by the database.

#### Scenario: Two rules with the same name are stored
- **WHEN** a rule named "Club" is stored while another rule named "Club" already exists
- **THEN** both records are persisted

### Requirement: Saving checks the rule table for the same name
When the user submits a valid rule form, the system SHALL check only the rule table for another rule whose name matches case-insensitively before persisting the rule. If the form has validation errors, the check MUST NOT run and the errors are shown instead.

#### Scenario: Case-insensitive match is reported
- **GIVEN** a rule named "Club Match" exists
- **WHEN** the user saves a new rule named "club match"
- **THEN** the save is stopped and the duplicate-name confirmation is shown

#### Scenario: Accented characters match case-insensitively
- **GIVEN** a rule named "Copa Ángel" exists
- **WHEN** the user saves a new rule named "copa ángel"
- **THEN** the save is stopped and the duplicate-name confirmation is shown

#### Scenario: Other tables are not checked
- **GIVEN** a player whose name matches the rule name exists and no other rule has that name
- **WHEN** the user saves the rule
- **THEN** no duplicate is reported and the rule is saved

#### Scenario: Validation runs before the check
- **GIVEN** the rule form has a blank required field
- **WHEN** the user submits the form
- **THEN** the validation error is shown and no duplicate-name confirmation appears

### Requirement: The edited rule is excluded from the check
When editing an existing rule, the system SHALL exclude that rule from the duplicate-name check.

#### Scenario: Saving an edited rule without changing the name
- **GIVEN** a rule "My rule" exists and no other rule has that name
- **WHEN** the user edits that rule and saves without changing the name
- **THEN** no duplicate is reported and the save succeeds

### Requirement: Duplicate rule name opens a confirmation dialog
When a duplicate rule name is found, the system SHALL persist nothing and show a modal dialog with a title, a description naming the duplicate, and two actions: cancel and a confirm action labeled the same as the form's save button ("Create rule" when creating, "Save changes" when editing).

#### Scenario: Dialog is shown instead of a snackbar
- **WHEN** the duplicate check finds another rule with the same name
- **THEN** the dialog is shown, no rule is saved, and no "already exists" snackbar is shown

#### Scenario: Cancelling returns to the form
- **WHEN** the user selects cancel or dismisses the dialog
- **THEN** the dialog closes, no rule is saved, and the form remains editable

#### Scenario: Confirming saves without re-checking
- **WHEN** the user selects the confirm action
- **THEN** the rule is saved without running the duplicate check again, the success message is shown, and the app navigates back

### Requirement: Repeated save actions create at most one rule
While a save or duplicate-name check is in progress, the system SHALL ignore further save activations and keep the form's save action disabled. After a successful save, the save action MUST remain disabled until the screen navigates back.

#### Scenario: Double-tapping save creates one rule
- **GIVEN** a valid new rule form
- **WHEN** the save action is activated twice in quick succession
- **THEN** exactly one rule is created and one navigation back occurs

#### Scenario: Double-tapping confirm creates one rule
- **GIVEN** the duplicate-name confirmation dialog is open
- **WHEN** the confirm action is activated twice in quick succession
- **THEN** exactly one rule is created

#### Scenario: Failed save can be retried
- **GIVEN** persisting the rule fails with an error
- **WHEN** the error is reported to the user
- **THEN** the save action is enabled again and a later save attempt is processed

### Requirement: Default rule seeding skips existing rule names
When seeding the app's default rules, the system SHALL skip any default rule whose name already exists in the rule table, so running seeding more than once leaves one row per default rule name.

#### Scenario: Seeding the same defaults twice
- **WHEN** the default rule batch is seeded while rules with those names already exist
- **THEN** no additional rows are stored and the existing rules keep their current values
