# Tasks

## 1. Shared confirmation dialog and strings

- [x] 1.1 Create `app/src/main/java/com/guimor/tennisumpire/ui/designsystem/ConfirmationDialog.kt` with the shared `BasicAlertDialog` > `Surface` > warning-icon/title/body shell and an `actions` content slot; copy the shell from `CardBottomSheet.kt` without changing its layout values. Verify with `./gradlew :app:compileDebugKotlin`.
- [x] 1.2 Refactor the private delete dialog in `CardBottomSheet.kt` to call the shared shell while keeping its exact strings, two-outlined-button row, destructive colors and dismiss behavior; verify with `./gradlew :app:compileDebugKotlin` and `CardBottomSheetPreview`.
- [x] 1.3 Add `UnsavedChangesDialog` to `ConfirmationDialog.kt` with full-width, vertically stacked Cancel (outlined), Don't save (outlined, error colors) and Save (filled) actions, each with at least 48 dp touch height; add a preview and verify it compiles and renders with long Spanish labels.
- [x] 1.4 Add `unsaved_changes_title`, `unsaved_changes_body`, `dont_save` and `save` to `app/src/main/res/values/strings.xml` and their Spanish translations to `app/src/main/res/values-es/strings.xml`; verify with `./gradlew :app:compileDebugKotlin` that both resource sets resolve.

## 2. Player form unsaved-changes guard

- [x] 2.1 Add `showUnsavedChangesDialog: Boolean = false` to `EditOrNewPlayerUiState` and the `OnUnsavedChangesDialogDismissed`, `OnDiscardChanges` and `OnSaveAndLeave` events to `PlayerFormEvent`; verify the existing initial-state test still passes with `./gradlew :app:testDebugUnitTest --tests "*EditOrNewPlayerViewModelTest"`.
- [x] 2.2 In `EditOrNewPlayerViewModel`, add the private editable-values snapshot, capture the pristine baseline for creation in `init`, capture the loaded baseline inside the edit load coroutine after the state update, and implement `hasUnsavedChanges()` by comparing the snapshot with the current state; verify by checking that a loaded player with no user edits reports clean and a changed field reports dirty through the ViewModel tests added next.
- [x] 2.3 Route `OnBackPressed` through `requestBack()` so it opens the dialog when dirty and emits `NavigateBack` when clean; handle dismiss (close dialog only), discard (close dialog plus `NavigateBack`, no repository or `PhotoStore` call) and save (close dialog then call the existing `save()`); verify the save path still emits the existing success/error messages and never navigates on failure.
- [x] 2.4 Pass `onNavigateBack = { viewModel.onEvent(PlayerFormEvent.OnBackPressed) }` from `PlayerFormRoot` to `EditOrNewPlayerScreen` so the top-bar button reaches the dirty decision while `BackHandler` keeps using the same event; verify with `./gradlew :app:compileDebugKotlin`.
- [x] 2.5 Render `UnsavedChangesDialog` from `uiState.showUnsavedChangesDialog` in `EditOrNewPlayerScreen`, wiring Cancel, Don't save and Save to the three events; verify with `./gradlew :app:compileDebugKotlin` and `EditOrNewPlayerScreen` in a preview.
- [x] 2.6 Extend `EditOrNewPlayerViewModelTest` with L2 tests for: initial dialog closed; clean back navigates without dialog; dirty edit opens dialog and suppresses navigation; reverting to the loaded value navigates immediately; dirty create opens the dialog; dismiss keeps values and emits no effect; discard navigates without writing; save-and-leave valid saves once with success message and `NavigateBack`; save-and-leave invalid exposes the first field and writes nothing; save-and-leave repository failure stays open with an error; selected photo is not persisted on discard. Run `./gradlew :app:testDebugUnitTest --tests "*EditOrNewPlayerViewModelTest"`.

## 3. Rule form unsaved-changes guard

- [x] 3.1 Add `showUnsavedChangesDialog: Boolean = false` to `EditOrNewRuleUiState` and the `OnUnsavedChangesDialogDismissed`, `OnDiscardChanges` and `OnSaveAndLeave` events to `RuleFormEvent`; verify the existing initial-state test still passes with `./gradlew :app:testDebugUnitTest --tests "*EditOrNewRuleViewModelTest"`.
- [x] 3.2 In `EditOrNewRuleViewModel`, add the private snapshot over name, sets quantity type/count, both set-rule blocks, deciding-set-enabled and favourite; capture the pristine baseline for creation in `init` and the loaded baseline inside `loadRule()` after the state update; implement `hasUnsavedChanges()`; verify that loaded rules with no edits are clean and edits to either set-rule block or the deciding toggle are dirty through the ViewModel tests.
- [x] 3.3 Route `OnBackPressed` through the same request/dismiss/discard/save flow as the player form, reusing `saveRule()` so validation, persistence, messages and effects are unchanged; verify the rule name validation still reveals the field and that discard writes nothing.
- [x] 3.4 Pass `onNavigateBack = { viewModel.onEvent(RuleFormEvent.OnBackPressed) }` from `RuleFormRoot` to `EditOrNewRuleScreen`; verify with `./gradlew :app:compileDebugKotlin`.
- [x] 3.5 Render `UnsavedChangesDialog` from `uiState.showUnsavedChangesDialog` in `EditOrNewRuleScreen`, wiring the three actions to the events; verify with `./gradlew :app:compileDebugKotlin` and `EditOrNewRuleScreenPreview`.
- [x] 3.6 Extend `EditOrNewRuleViewModelTest` with L2 tests for: initial dialog closed; clean back navigates without dialog; dirty edit opens the dialog and suppresses navigation; reverting to the loaded value navigates immediately; dirty create opens the dialog; dismiss keeps values and emits no effect; discard navigates without writing; save-and-leave valid saves once with the existing success message and `NavigateBack`; save-and-leave with a blank name exposes `RULE_NAME` and writes nothing; save-and-leave repository failure stays open with an error. Run `./gradlew :app:testDebugUnitTest --tests "*EditOrNewRuleViewModelTest"`.

## 4. Integration verification

- [x] 4.1 Run `./gradlew :app:testDebugUnitTest` and confirm the full unit suite, including both extended ViewModel tests, passes.
- [x] 4.2 Run `./gradlew :app:assembleDebug` and confirm the production build succeeds.
- [x] 4.3 Manually verify both forms: clean back leaves immediately; a changed edit and a dirty create show the dialog from both system back and the top-bar button; Cancel and outside/back dismissal keep editing; Don't save leaves without changing stored data; Save with valid data persists and leaves; Save with an invalid required field stays and reveals the error; a forced write failure stays with the error message.
- [x] 4.4 Manually verify the delete confirmation still looks and behaves as before after the shared-shell extraction, including Cancel, Delete and dismissing the dialog.
- [x] 4.5 Run `openspec validate add-unsaved-changes-guard --strict` and confirm the change and all artifacts are valid.

## Workflow follow-up

- Archive the change after the implementation and verification are complete.
