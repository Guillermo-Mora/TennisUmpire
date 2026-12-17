# Spec Delta

## Purpose

Protects the player and rule create/edit forms from silently losing user input when the user leaves
through Android back navigation or the in-screen back button, and lets the user choose between
keeping the edits and discarding them.

## ADDED Requirements

### Requirement: Forms detect unsaved changes against a baseline

A player or rule form SHALL treat its content as changed when any editable value differs from the
baseline. When editing, the baseline SHALL be the record as loaded into the form. When creating,
the baseline SHALL be the pristine initial form. Returning a value to its baseline SHALL count as
unchanged.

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

### Requirement: The dialog offers exactly two actions in one row

The unsaved-changes dialog SHALL present a title and an explanatory body without a warning icon.
It SHALL offer exactly two actions, Keep Editing and Discard, rendered as Material 3 text buttons in
a single row aligned to the trailing edge at the bottom of the dialog. Dismissing the dialog by
tapping outside it or by using the Android back navigation SHALL behave like Keep Editing.

#### Scenario: Dialog content and action layout

- **WHEN** the unsaved-changes dialog opens
- **THEN** it shows a title and a body explaining that unsaved changes will be lost
- **AND** it shows exactly two text-button actions, Keep Editing and Discard, in one right-aligned
  row at the bottom
- **AND** it shows no warning icon and no Save action

#### Scenario: Keep Editing closes the dialog and preserves the form

- **WHEN** the user taps Keep Editing
- **THEN** the dialog closes
- **AND** the form remains open with every entered value intact

#### Scenario: Dismissing outside the dialog keeps editing

- **WHEN** the user dismisses the dialog by tapping outside it or pressing Android back
- **THEN** the dialog closes
- **AND** the form remains open with every entered value intact

#### Scenario: Discard closes the form without writing

- **WHEN** the user taps Discard
- **THEN** the dialog closes
- **AND** the form closes by navigating back
- **AND** no player or rule is created or updated

### Requirement: Discarding leaves stored data untouched

Discarding SHALL leave the stored player or rule unchanged, including any photo selected for a
player form and not yet persisted.

#### Scenario: Discard an edited record

- **WHEN** the user changes a player or rule and taps Discard
- **THEN** the stored record keeps its previous values

#### Scenario: Discard a new record with a photo

- **WHEN** the user selects a photo in a new player form and taps Discard
- **THEN** no player is created
- **AND** the selected photo is not added to the stored data

### Requirement: The dialog never saves the form

The unsaved-changes dialog SHALL NOT offer a save action. Saving a form SHALL remain the
responsibility of the form's own save button, with its existing validation, persistence, feedback
and navigation flow unchanged.

#### Scenario: Saving from the dialog is unavailable

- **WHEN** the unsaved-changes dialog is open
- **THEN** there is no Save action in the dialog
- **AND** the form's save button continues to save, validate and navigate exactly as before
