# Spec Delta

## Purpose

Protects the create and edit player and rule forms from silently losing user input when the user
leaves through the Android back navigation or the in-screen back button, and lets the user save,
discard or keep editing from a single confirmation dialog.

## ADDED Requirements

### Requirement: Forms detect unsaved changes against a baseline

A player or rule form SHALL treat its content as changed when any editable value differs from the
baseline. When editing, the baseline SHALL be the record as loaded into the form. When creating,
the baseline SHALL be the pristine initial form. Returning a value to its baseline SHALL count as
unchanged, including when several values were changed and then reverted.

#### Scenario: Editing a loaded record without changes

- **WHEN** the user opens an existing player or rule and leaves the form untouched
- **THEN** the form reports no unsaved changes

#### Scenario: Editing a loaded record with a change

- **WHEN** the user opens an existing player or rule, changes any field, and attempts to leave
- **THEN** the form reports unsaved changes

#### Scenario: Reverting every change

- **WHEN** the user changes a field and then restores its original value
- **THEN** the form reports no unsaved changes

#### Scenario: Creating with any entered data

- **WHEN** the user opens a new player or rule form and enters or selects any value
- **THEN** the form reports unsaved changes

#### Scenario: Creating with the pristine form

- **WHEN** the user opens a new player or rule form and changes nothing
- **THEN** the form reports no unsaved changes

### Requirement: Back navigation asks before discarding changes

When the form has unsaved changes, both the Android back navigation and the in-screen back button
SHALL open the unsaved-changes dialog instead of navigating away. When the form has no unsaved
changes, both back actions SHALL navigate back immediately without showing the dialog. The same
behaviour SHALL apply to creating and editing.

#### Scenario: System back with unsaved changes

- **WHEN** the form has unsaved changes and the user performs the Android back navigation
- **THEN** the unsaved-changes dialog is shown
- **AND** the form remains the visible screen

#### Scenario: In-screen back with unsaved changes

- **WHEN** the form has unsaved changes and the user presses the back button in the top app bar
- **THEN** the unsaved-changes dialog is shown
- **AND** the form remains the visible screen

#### Scenario: Back with no unsaved changes

- **WHEN** the form has no unsaved changes and the user goes back by either path
- **THEN** the form closes immediately without showing the dialog

#### Scenario: New record back with unsaved changes

- **WHEN** the user has entered data in a new player or rule form and goes back
- **THEN** the unsaved-changes dialog is shown

### Requirement: The dialog explains the situation and offers three actions

The unsaved-changes dialog SHALL present a warning icon, a title, an explanatory body and exactly
three actions: Cancel, Don't save and Save. Dismissing the dialog by tapping outside it or by
using the Android back navigation SHALL behave like Cancel.

#### Scenario: Dialog content

- **WHEN** the unsaved-changes dialog opens
- **THEN** it shows a warning icon, a title, a body explaining that there are unsaved changes, and
  the actions Cancel, Don't save and Save

#### Scenario: Cancel keeps editing

- **WHEN** the user taps Cancel
- **THEN** the dialog closes
- **AND** the form remains open with every entered value intact

#### Scenario: Dismissing outside the dialog keeps editing

- **WHEN** the user dismisses the dialog by tapping outside it or pressing Android back
- **THEN** the dialog closes
- **AND** the form remains open with every entered value intact

#### Scenario: Don't save leaves without writing

- **WHEN** the user taps Don't save
- **THEN** the dialog closes
- **AND** the form closes
- **AND** no player or rule is created or updated

### Requirement: Save from the dialog runs the existing save flow

Tapping Save SHALL run the same validation, persistence, feedback and navigation flow as the
form's save button. The form SHALL close only after a successful write. When validation fails,
the form SHALL stay open and reveal the first invalid field; when the write fails, the form SHALL
stay open with the existing error feedback and the entered values.

#### Scenario: Valid form saves and closes

- **WHEN** the user taps Save in the dialog and the form is valid
- **THEN** the record is created or updated
- **AND** the existing success message is shown
- **AND** the form closes

#### Scenario: Invalid form stays open

- **WHEN** the user taps Save in the dialog and a required field is invalid
- **THEN** the form stays open
- **AND** the first invalid field is revealed with its validation error
- **AND** nothing is written

#### Scenario: Write failure stays open

- **WHEN** the user taps Save in the dialog and the repository write fails
- **THEN** the form stays open with the entered values
- **AND** the existing error message is shown

### Requirement: Discarding leaves stored data untouched

Leaving with Don't save SHALL leave the stored player or rule unchanged, including any photo
selected for a player form and not yet persisted.

#### Scenario: Discard an edited record

- **WHEN** the user changes a player or rule and leaves with Don't save
- **THEN** the stored record keeps its previous values

#### Scenario: Discard a new record with a photo

- **WHEN** the user selects a photo in a new player form and leaves with Don't save
- **THEN** no player is created
- **AND** the selected photo is not added to the stored data
