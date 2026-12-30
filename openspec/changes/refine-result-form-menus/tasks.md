# Tasks

## 1. Shared form menus and section styling

- [x] 1.1 Move the colored, semibold section-header styling into `ui/designsystem` and make the rule form's `SectionHeaderText` delegate to it; verify rule-form compilation and targeted rule tests pass.
- [x] 1.2 Add a shared single-select form menu shell with a read-only field, open-state trailing X that invokes a clear callback and closes, no `None` row, and an optional search field; verify state/clear/search-reset behavior with focused JVM tests.
- [x] 1.3 Add list-backed and paged-player content adapters to the menu, preserving avatar/name rows, duplicate-player exclusion, selected highlighting, search callbacks, bounded list height, and paging retry; verify exclusion and selection helper tests pass.

## 2. Result form selections and player section

- [x] 2.1 Replace the surface chips and rule dropdown with the shared menu, removing the rule's leading icon and reserved gap; make clearing an explicit nullable selection event and verify surface/rule select-and-clear behavior with ViewModel tests.
- [x] 2.2 Replace the player bottom sheet with the paged player menu in each slot, retaining `Player 1..4` field labels while removing the repeated menu title and `None` row; reset player search on close/clear/selection and verify player selection, clearing, and exclusion tests pass.
- [x] 2.3 Show `Team 1` and `Team 2` only in doubles while keeping the two singles fields, verify `Team 1`/`Team 2` are absent in singles via form logic/UI-state tests, and run the targeted result-form tests.
- [x] 2.4 Wrap the Players section in horizontal dividers before and after it and use the shared colored section header; verify the result screen compiles and the layout structure contains both dividers.
- [x] 2.5 Remove any now-unused player-picker composable, move or retain its still-relevant logic and tests, and verify no remaining result-form reference points to the bottom-sheet picker.
- [x] 2.6 Align the duration pill to the left and remove extra horizontal indentation from the migrated surface, rule, and player controls; verify with `./gradlew :app:assembleDebug`.

## 3. Winner presentation and creation copy

- [x] 3.1 Add opt-in supporting-text and single-line ellipsis support to the single-choice segmented row, apply it to winner choices, and show the required hint only when the manual winner is required; verify supporting-text precedence (required hint vs error) and compile the affected screens.
- [x] 3.2 Update the creation action strings to `Add result` and `Añadir resultado`, leaving the edit-mode save-changes label unchanged; verify both resource files contain the new values and no stale creation copy remains in the result form.
- [x] 3.3 Add or update unit tests covering manual-winner required state, long-label presentation helpers where extracted, and save eligibility unchanged by the presentation work; verify targeted result-form tests pass.

## 4. Integration verification

- [x] 4.1 Run `./gradlew :app:testDebugUnitTest` and verify the full unit-test gate passes.
- [x] 4.2 Run `openspec validate refine-result-form-menus --strict` and verify the change validates without errors or warnings.

## Workflow follow-up

- Archive the change after the applied work is reviewed and committed according to the project workflow.
