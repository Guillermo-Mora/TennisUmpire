# Design

## Context

See `proposal.md` for the motivation and `specs/ui/unsaved-changes/spec.md` for the behavior contract.

Current state, all verified in the codebase:

- `ConfirmationDialog` (`ui/designsystem/ConfirmationDialog.kt`) is a `BasicAlertDialog` shell with a
  mandatory warning icon, title, body and an `actions` slot. It is shared by `UnsavedChangesDialog`
  and the private `DeleteConfirmationDialog` in `CardBottomSheet.kt`.
- `UnsavedChangesDialog` currently stacks a `Column` of full-width `OutlinedButton` (Cancel),
  `OutlinedButton` (Don't save, error colors) and `Button` (Save).
- Both form screens guard system and app-bar back through `OnBackPressed`; the ViewModel opens the
  dialog when `hasUnsavedChanges()` is true.
- Both ViewModels expose `OnUnsavedChangesDialogDismissed`, `OnDiscardChanges` and
  `OnSaveAndLeave`, routed to `dismissUnsavedChangesDialog()`, `discardChanges()` and
  `saveAndLeave()`.
- `EditOrNewPlayerViewModelTest` and `EditOrNewRuleViewModelTest` have L2 coverage for the dialog,
  including three save-and-leave cases each.

## Goals / Non-Goals

**Goals:**

- One shared dialog implementation for player and rule forms, in create and edit mode.
- Action row that matches Material 3 dialog guidance: text buttons, single row, end-aligned.
- Two actions only: Keep Editing and Discard.
- Keep the delete confirmation visually unchanged.

**Non-Goals:**

- Changing when the dialog opens, the dirty-tracking baseline, navigation, or the form save flow.
- Redesigning `DeleteConfirmationDialog` or any other confirmation dialog.
- New UI test infrastructure; existing L2 ViewModel tests remain the behavioral safety net.

## Decisions

### D1 - Make the dialog icon optional instead of removing it from the shell

Change `ConfirmationDialog`'s `icon` parameter to `ImageVector? = warningIcon` and render the `Icon`
only when it is non-null. `UnsavedChangesDialog` passes `icon = null`; the delete dialog keeps the
default.

Alternatives considered:

- **Remove the icon from the shell**: breaks the delete confirmation's warning affordance.
- **Create a second dialog shell without an icon**: duplicates the `BasicAlertDialog`/`Surface`
  setup for a one-parameter difference.

### D2 - Render both actions as a trailing `Row` of plain `TextButton`s

Replace the action `Column` with:

```kotlin
Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
    verticalAlignment = Alignment.CenterVertically,
) {
    TextButton(onClick = onKeepEditing) { Text(stringResource(R.string.keep_editing)) }
    TextButton(onClick = onDiscard) { Text(stringResource(R.string.discard)) }
}
```

Keep Editing precedes Discard, following M3's dismissive-then-destructive reading order. Both are
plain `TextButton`s with default colors, per the request ("textbuttons normales"); no error
container or border. The existing `fillMaxWidth`/`heightIn(48.dp)` button modifiers are dropped
because M3 text buttons already meet the 48 dp touch target and the row should hug its content.
The `320.dp` Spanish preview guards against overflow; the two labels fit on one line.

Alternatives considered:

- **Filled `Button` for Discard**: draws more attention than a destructive action needs and mixes
  button styles inside one dialog.
- **Error-colored text button**: signals danger but deviates from the requested plain M3 text
  buttons.

### D3 - Remove the save path from the dialog entirely

Delete `OnSaveAndLeave` from `PlayerFormEvent`/`RuleFormEvent`, `saveAndLeave()` from both
ViewModels, and the `onSave` parameter from `UnsavedChangesDialog`. `OnSave`, `save()`,
`saveRule()`, validation and navigation are untouched and remain reachable only from the form's
save button.

This keeps a single save path and avoids two places that must stay in sync. Keeping
`OnSaveAndLeave` as dead code was rejected because it would leave a misleading event in the
public surface and unexercised tests.

### D4 - Replace the dialog copy and strings

- `unsaved_changes_body` becomes "You have unsaved changes. If you leave now, they will be lost." /
  "Tienes cambios sin guardar. Si sales ahora, se perderán." The current body asks whether to save,
  which is no longer true.
- Add `keep_editing` = "Keep editing" / "Seguir editando".
- Add `discard` = "Discard" / "Descartar".
- Remove `dont_save` and `save`; both were only used by this dialog.

`cancel` stays because the delete, date and photo dialogs use it.

### D5 - Update tests and previews in place

Remove the three save-and-leave test cases from each ViewModel test class. The remaining
dismiss/discard tests already express the new contract; keep the dirty/clean and back-navigation
tests unchanged. Update `ConfirmationDialogPreview` to drop the `onSave` argument and refresh the
"long Spanish labels" preview name if needed. No production API outside these files changes.

## Risks / Trade-offs

- [Dead string removed while another module still references it] → Verified with a project-wide
  search that `R.string.save` and `R.string.dont_save` are only referenced by
  `ConfirmationDialog.kt`.
- [Two long Spanish labels overflow a narrow dialog] → The labels are short and the existing
  `320.dp` preview exercises the worst case; no `fillMaxWidth` forcing is used.
- [A future dialog wants the save action back] → The removal is deliberate; re-adding would be a
  new spec change, not a hidden option.
- [Behavioral regression in dirty tracking while editing the dialog code] → L2 tests for
  clean/dirty/reverted forms, dismissal and discard stay in place.

## Migration Plan

Not applicable: no storage, route or API changes. Rollback is a code revert.

## Open Questions

None.
