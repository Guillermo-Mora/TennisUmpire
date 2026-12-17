# Tasks

## 1. Shared dialog and strings

- [x] 1.1 In `app/src/main/java/com/guimor/tennisumpire/ui/designsystem/ConfirmationDialog.kt`, make `ConfirmationDialog`'s `icon` parameter nullable (`ImageVector? = warningIcon`) and render the `Icon` only when it is non-null, keeping the delete dialog unchanged; verify with `./gradlew :app:compileDebugKotlin`.
- [x] 1.2 Rewrite `UnsavedChangesDialog` to pass `icon = null`, keep the title/body, and replace the stacked action `Column` with a trailing `Row` (`fillMaxWidth`, `Arrangement.spacedBy(8.dp, Alignment.End)`) of two plain `TextButton`s: Keep Editing calling `onDismissRequest` and Discard calling `onDiscard`; remove the `onSave` parameter and the `Button`/`OutlinedButton` imports that become unused; verify with `./gradlew :app:compileDebugKotlin`.
- [x] 1.3 Update `app/src/main/res/values/strings.xml` and `values-es/strings.xml`: add `keep_editing` ("Keep editing" / "Seguir editando") and `discard` ("Discard" / "Descartar"), change `unsaved_changes_body` to state that leaving now loses the changes, and remove `dont_save` and `save`; verify no remaining reference with `grep -rn "R.string.dont_save\|R.string.save\b" app/src` (expect no matches) and `./gradlew :app:compileDebugKotlin`.
- [x] 1.4 Update `app/src/debug/java/com/guimor/tennisumpire/ui/designsystem/ConfirmationDialogPreview.kt` to drop the `onSave` argument from both previews and keep the `320.dp` Spanish preview as the narrow-width check; verify the debug sources compile with `./gradlew :app:compileDebugKotlin`.

## 2. Player form

- [x] 2.1 Remove `OnSaveAndLeave` from `PlayerFormEvent` and delete the `saveAndLeave()` handler from `EditOrNewPlayerViewModel`, keeping the `OnSaveAndLeave` branch in `onEvent` in sync; verify with `./gradlew :app:compileDebugKotlin`.
- [x] 2.2 Update the dialog call in `EditOrNewPlayerScreen` to drop `onSave`, mapping `onDismissRequest` to `OnUnsavedChangesDialogDismissed` and `onDiscard` to `OnDiscardChanges`; verify the screen has no `OnSaveAndLeave` reference with `grep -rn "OnSaveAndLeave" app/src/main` (expect no matches) and `./gradlew :app:compileDebugKotlin`.
- [x] 2.3 Remove the three save-and-leave tests from `EditOrNewPlayerViewModelTest` (valid save-and-leave, invalid save-and-leave, repository-failure save-and-leave), keeping the existing dialog-closed, clean-back, dirty-back, dismiss-keeps-values and discard-navigates-without-writing tests; run `./gradlew :app:testDebugUnitTest --tests "*EditOrNewPlayerViewModelTest"`.

## 3. Rule form

- [x] 3.1 Remove `OnSaveAndLeave` from `RuleFormEvent` and delete the `saveAndLeave()` handler from `EditOrNewRuleViewModel`, keeping the `OnSaveAndLeave` branch in `onEvent` in sync; verify with `./gradlew :app:compileDebugKotlin`.
- [x] 3.2 Update the dialog call in `EditOrNewRuleScreen` to drop `onSave`, mapping `onDismissRequest` to `OnUnsavedChangesDialogDismissed` and `onDiscard` to `OnDiscardChanges`; verify the screen has no `OnSaveAndLeave` reference with `grep -rn "OnSaveAndLeave" app/src/main` (expect no matches) and `./gradlew :app:compileDebugKotlin`.
- [x] 3.3 Remove the three save-and-leave tests from `EditOrNewRuleViewModelTest` (valid save-and-leave, invalid save-and-leave, repository-failure save-and-leave), keeping the existing dialog-closed, pristine/loaded clean-back, dirty-back, dismiss-keeps-values and discard-navigates-without-writing tests; run `./gradlew :app:testDebugUnitTest --tests "*EditOrNewRuleViewModelTest"`.

## 4. Integration verification

- [x] 4.1 Run the full unit test suite with `./gradlew :app:testDebugUnitTest` and confirm the player and rule ViewModel test classes pass with no skipped dialog/save coverage gaps.
- [x] 4.2 Manually (or via the debug preview) verify both forms, in create and edit mode: the dialog has no warning icon, shows a title/body, and places Keep Editing and Discard side by side at the bottom-right; Keep Editing closes the dialog and keeps every value; Discard closes the form without creating or updating anything; back with no changes still leaves immediately.
- [x] 4.3 Confirm the delete confirmation still shows its warning icon and its Cancel/Delete row, and that the form's own save button still validates, persists and navigates as before.

## Workflow follow-up

- Archive the change after the project's review requirements are satisfied.
- Run `openspec validate "simplify-unsaved-changes-dialog" --strict` before archiving.
