# Proposal

## Why

The create/edit player and rule forms currently navigate back immediately when the user presses
the system back gesture or the top-bar back button. If the user has typed, selected or cleared
any value, that work is lost silently. The app already confirms destructive deletions; leaving a
form with unsaved edits is the same kind of destructive action and should get the same
protection.

## What Changes

- Both form ViewModels track whether the current form differs from its baseline: the loaded
  record when editing, or the pristine form state when creating. Changing a value and then
  restoring the original value counts as no change.
- Both back paths for `EditOrNewPlayerScreen` and `EditOrNewRuleScreen` (Android system back and
  the in-screen back button) go through the feature event, so the ViewModel decides whether to
  navigate immediately or ask first.
- When there are unsaved changes, the screen shows a confirmation dialog with three actions:
  - **Cancel**: closes the dialog and keeps the user editing with all values intact.
  - **Don't save**: closes the dialog and navigates back without writing anything.
  - **Save**: closes the dialog and runs the form's existing save flow; it navigates back only
    when validation passes and the repository write succeeds. If validation fails, the form
    stays open with its inline field errors and no navigation happens.
- When there are no unsaved changes, back navigates immediately with no dialog.
- The dialog reuses the visual language of the existing delete confirmation dialog: warning
  icon, title, explanatory body and outlined actions, with three actions instead of two.
- New user-visible strings are added to both `values` and `values-es`.

## Capabilities

### New Capabilities

- `ui/unsaved-changes`: protects create and edit forms from losing user input when the user
  leaves through system back or the top-bar back button, including what counts as an unsaved
  change, the three dialog outcomes, and how Save interacts with validation and persistence.

### Modified Capabilities

<!-- No existing capability describes form navigation or input preservation. -->

## Impact

- **State and events**: `EditOrNewPlayerUiState`/`PlayerFormEvent` and
  `EditOrNewRuleUiState`/`RuleFormEvent` gain the dialog state and the new back/save/discard
  events; each UI state gains an unsaved-changes indicator or equivalent derived value.
- **ViewModels**: both form ViewModels capture a baseline after load and compare it on back;
  they also own the dialog-visible state and the decision to navigate or stay.
- **Roots and screens**: `PlayerFormRoot` and `RuleFormRoot` route the screen back button through
  the ViewModel event instead of navigating directly; both screens render the dialog from state.
- **Design system**: a shared three-action confirmation dialog alongside the existing
  `CardBottomSheet` delete confirmation, without changing the delete flow's behaviour.
- **Resources**: new dialog title, body and action strings in English and Spanish.
- **Tests**: L1 coverage for the dirty-comparison logic and L2 coverage for back, dialog actions,
  save success/failure and validation failure in both form ViewModels.
- **No data layer changes**: no Room entities, DAOs, repositories or migrations. Photos selected
  for an abandoned player form remain unpersisted because persistence still happens only on a
  successful save.
