# Proposal

## Why

The unsaved-changes dialog on the player and rule create/edit forms renders its three actions
stacked vertically, with a `Button`/`OutlinedButton` mix that does not follow Material 3 dialog
action guidance. It also offers a Save action that duplicates the form's own save button and adds
a warning icon that the message does not need. The result looks broken next to the rest of the app
and gives the user a fourth way to persist a form.

## What Changes

- Render the dialog actions as plain Material 3 `TextButton`s in a single `Row` aligned to the end,
  so all actions sit at the bottom in one line.
- Reduce the actions from three to two: **Keep Editing** (dismisses the dialog and leaves the form
  open) and **Discard** (closes the form and navigates back without writing).
- Remove the dialog's Save action. Saving stays exclusively in the form's existing save button.
- Remove the warning icon from this dialog. The shared confirmation shell keeps its icon for the
  delete confirmation, so the icon becomes optional rather than globally removed.
- Update the dialog body copy so it no longer asks whether to save, and add the `keep_editing` and
  `discard` strings (English and Spanish), retiring the now-unused `dont_save` string.
- Apply the same dialog to both player and rule forms, in create and edit mode.
- Remove the now-dead `OnSaveAndLeave` event and `saveAndLeave()` handler from both ViewModels.

## Capabilities

### New Capabilities

- `ui/unsaved-changes`: the unsaved-changes dialog behavior for the player and rule forms,
  including action set, M3 layout, dismissal semantics and discard semantics.

### Modified Capabilities

<!-- No existing main specs exist in this repo; the archived change's delta was never synced. -->

## Impact

- `app/src/main/java/com/guimor/tennisumpire/ui/designsystem/ConfirmationDialog.kt` (optional icon,
  new action row, new action set)
- `app/src/main/java/com/guimor/tennisumpire/feature/players/form/` (`EditOrNewPlayerScreen`,
  `EditOrNewPlayerViewModel`, `PlayerFormEvent`)
- `app/src/main/java/com/guimor/tennisumpire/feature/rules/form/` (`EditOrNewRuleScreen`,
  `EditOrNewRuleViewModel`, `RuleFormEvent`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/values-es/strings.xml`
- Debug previews, `EditOrNewPlayerViewModelTest`, `EditOrNewRuleViewModelTest`
- No data, repository, navigation or business-rule changes.
