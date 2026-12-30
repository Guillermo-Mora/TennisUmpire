# Tasks

## 1. Match duration persistence

- [x] 1.1 Add nullable `durationMinutes` (`duration_minutes`) to `Match`, bump `AppDatabase` to version 10, and verify Room exports `app/roomSchemas/.../10.json` with the new column. (Run `./gradlew :app:testDebugUnitTest` or assemble if schema generation is part of the build.)
- [x] 1.2 Update `FakeMatchRepository`, match builders, and existing match tests/constructors to carry the nullable duration; add a repository test verifying duration saves, reads back, and clears on edit. Verify with the targeted match repository tests.
- [x] 1.3 Update any player/rule form fixtures or previews affected by the new `Match` field; verify `./gradlew :app:testDebugUnitTest` stays green for affected tests.

## 2. Design-system form controls

- [x] 2.1 Add `FormHoursMinutesPicker` with pill display, hours 0–23 and minutes 0–59 wheels, confirm and clear-to-unset actions; add pure L1 helpers/tests for conversion, formatting, and bounds. Verify targeted unit tests pass.
- [x] 2.2 Add `FormPagedPlayerPicker` bottom sheet with search field, "None" row, paged list, and excluded selected-player IDs; verify the component compiles and any extracted filter/helper tests pass.
- [x] 2.3 Update `FormDateField` so the date picker opens with the current field date and the calendar icon opens it; verify existing player-form tests still pass and `./gradlew :app:assembleDebug` succeeds.

## 3. Result form logic and ViewModel

- [x] 3.1 Create `EditOrNewResultUiState`, `ResultFormEvent`, `ResultFormEffect`, requestable field IDs, slot/team mapping, form mapper, and validation helpers for creation defaults, singles/doubles slots, clearing slots 3–4 on switch, duplicate-player prevention, optional fields, required date, and manual-winner requirement without a rule. Verify with L1 unit tests.
- [x] 3.2 Implement `EditOrNewResultViewModel` with assisted `matchUid: Int?`, rules flow, paged/searchable players flow, all field events, unsaved-changes snapshot/dialog, save gating when a rule is selected, and saving only a no-rule `COMPLETED` match with participants (selected players store uid + full name display name; unselected slots store nulls) and no sets. Verify with L2 ViewModel tests for defaults, events, search debounce, save success/failure/first-invalid-field, messages, effects, and edit-mode initialization.
- [x] 3.3 Implement `EditOrNewResultRoot` collecting state/effects and `LazyPagingItems`, wiring BackHandler, navigate-back effect, and provided callbacks; verify it compiles and follows the screen `(uiState, onEvent)` contract.

## 4. Result form UI and navigation

- [x] 4.1 Add all English and Spanish strings for field labels, placeholders, defaults, winner team labels, rule guidance, duration picker, player picker, and validation; verify every new key exists in both `values/strings.xml` and `values-es/strings.xml`.
- [x] 4.2 Build `EditOrNewResultScreen` with match type, player slots + paged picker, surface chips with toggle-off, required date, optional duration, searchable rule dropdown, manual winner selector when no rule / informative guidance + disabled save when rule selected, save/unsaved-changes dialogs, and layout requesters; omit the result section. Verify `./gradlew :app:assembleDebug` and existing form tests.
- [x] 4.3 Wire the existing `NavRoutesRoot.NewResult` entry in `NavigationRoot` to `EditOrNewResultRoot(matchUid = null)` and remove the empty placeholder usage; verify the app compiles and creation navigation opens the form.

## 5. Integration verification

- [x] 5.1 Run `./gradlew :app:testDebugUnitTest` and `./gradlew :app:assembleDebug`; verify all tests and debug assembly pass without device/emulator usage.

## Workflow follow-up

- Archive the change after the project's review requirements are satisfied.
