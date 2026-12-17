# Spec Delta

## Purpose

Defines how the app presents operation result messages in its shared snackbar: text-only
content with no leading icon, Material 3 default appearance and accessibility, a native
dismiss action on every snackbar, and wrapping for long messages.

## ADDED Requirements

### Requirement: The snackbar never shows a leading icon
For every message type (success, error and info), the snackbar SHALL display no leading icon; its content SHALL begin with the message text.

#### Scenario: Success message has no leading icon
- **WHEN** a success message is shown
- **THEN** the snackbar shows the message text with no icon before it

#### Scenario: Error message has no leading icon
- **WHEN** an error message is shown
- **THEN** the snackbar shows the message text with no icon before it

#### Scenario: Info message has no leading icon
- **WHEN** an info message is shown
- **THEN** the snackbar shows the message text with no icon before it

### Requirement: Every snackbar shows a dismiss action
The snackbar SHALL show a dismiss affordance in its trailing position on every message. Activating it SHALL close the current snackbar immediately.

#### Scenario: User dismisses a message
- **WHEN** a snackbar is visible and the user activates its dismiss affordance
- **THEN** the snackbar closes before its automatic duration elapses
- **AND** the same message is not shown again

### Requirement: Snackbar uses Material 3 default appearance
The snackbar SHALL use the Material 3 snackbar defaults from the active app color scheme for container color, content color, action color, shape, elevation and typography, with the component's standard margins, and SHALL not apply custom container, shadow or text styling on top.

#### Scenario: Styling follows the active theme
- **WHEN** the app theme is light or dark, with or without dynamic color
- **THEN** the snackbar colors, shape, elevation and text style match the Material 3 snackbar defaults for that theme

### Requirement: Long messages wrap instead of truncating
When a message does not fit on a single line, the snackbar SHALL wrap the text across lines and grow vertically instead of truncating it with an ellipsis.

#### Scenario: Long message wraps
- **WHEN** a message is too long to fit on a single line
- **THEN** the snackbar wraps the text across lines and grows vertically instead of truncating it with an ellipsis

### Requirement: Snackbar is announced and operable for accessibility
The snackbar SHALL be exposed as a polite live region so screen readers announce the message when it appears, SHALL carry a snackbar pane title, and SHALL offer a dismiss accessibility action regardless of the visible dismiss affordance.

#### Scenario: Screen reader announces a new message
- **WHEN** a message appears while a screen reader is active
- **THEN** the message is announced politely and exposed as a snackbar pane with a dismiss action
