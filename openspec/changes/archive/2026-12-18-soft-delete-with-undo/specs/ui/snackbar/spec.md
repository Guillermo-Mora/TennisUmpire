# Spec Delta

## ADDED Requirements

### Requirement: Snackbar can show an optional action
When an operation message provides an action, the snackbar SHALL show a localized text action
button for it using the Material 3 snackbar action affordance. Messages without an action SHALL
show no action button. The action button SHALL NOT introduce a leading icon and SHALL remain
subject to the existing no-icon, wrapping and accessibility requirements.

#### Scenario: Delete message shows Undo
- **WHEN** a player or rule is deleted and the operation message is shown
- **THEN** the snackbar shows a text action labelled with the localized Undo copy

#### Scenario: Non-action message shows no action
- **WHEN** a success, info or error message without an action is shown
- **THEN** the snackbar shows no action button

#### Scenario: Action label follows app language
- **WHEN** the app language is English or Spanish
- **THEN** the Undo action labels itself with that language's copy

### Requirement: Messages with an action stay visible longer
A snackbar whose message carries an action SHALL use a long duration, and a snackbar without an
action SHALL keep the short duration. The dismiss affordance SHALL remain available and dismissing
SHALL NOT invoke the action.

#### Scenario: Delete snackbar uses long duration
- **WHEN** a message with an action is shown
- **THEN** it stays visible for the long snackbar duration

#### Scenario: Other messages use short duration
- **WHEN** a message without an action is shown
- **THEN** it stays visible for the short snackbar duration

#### Scenario: Dismissing does not perform the action
- **WHEN** the user activates the dismiss affordance on a message with an action
- **THEN** the snackbar closes
- **AND** the action is not invoked

### Requirement: Snackbar action is handled outside screen lifetime
Activating a snackbar action SHALL dispatch its behaviour to an application-scoped handler rather
than a screen or ViewModel. The action SHALL therefore still run after the screen that produced
the message has been popped and its ViewModel destroyed. When the snackbar closes without the
action being activated, no handler SHALL be invoked.

#### Scenario: Undo works after the originating screen is popped
- **WHEN** a message with an Undo action is shown and its originating screen is popped before the user activates Undo
- **THEN** activating Undo still triggers the restore behaviour

#### Scenario: Action performed is dispatched once
- **WHEN** the user activates the snackbar action
- **THEN** the application-scoped handler is invoked once for that message

#### Scenario: Timeout or dismiss leaves records unchanged
- **WHEN** a delete snackbar disappears by timeout or dismissal without activating Undo
- **THEN** no restore is attempted
