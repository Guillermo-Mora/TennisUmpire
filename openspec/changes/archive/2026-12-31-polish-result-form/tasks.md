# Tasks

## 1. Distinct score validation errors

- [x] 1.1 Replace `result_score_validation_error` with `result_score_validation_error_empty`
  and `result_score_validation_error_incomplete` in both `values/strings.xml` and
  `values-es/strings.xml` using the agreed English and Spanish copy; verify no remaining
  references to the old key exist.
- [x] 1.2 Update `ResultFormValidator.validateScore` to return the empty-sets message when
  `sets.isEmpty()` and the incomplete message when any set is incomplete; update
  `ResultFormValidatorTest` for no sets, an empty set, either missing side, mixed
  complete/incomplete sets, and valid complete sets, and verify the test class passes.
- [x] 1.3 Update `EditOrNewResultViewModelTest` expectations so saving with no sets expects
  the empty-sets message and saving with an incomplete set expects the incomplete-sets
  message; verify the test class passes.

## 2. Score section separation and size animations

- [x] 2.1 Add `Modifier.animateContentSize()` to the shared `ResultFormSection` modifier chain
  so match-type and set-count changes animate section height; verify `:app:assembleDebug`
  succeeds and the modifier is applied once in `ResultFormSection`.
- [x] 2.2 Close the score `ResultFormSection` after `ResultScoreSection` (keeping
  `scoreRequester` on it), add a full-width `HorizontalDivider`, and move the save button into
  its own `ResultFormSection` below the divider with the agreed spacing; verify the layout order
  in `EditOrNewResultScreen` and that `:app:assembleDebug` succeeds.

## 3. Auto-focus on newly added set

- [x] 3.1 Add a transient `focusNewSet` UI flag in `EditOrNewResultScreen`, set it in the
  add-set callback that dispatches `ResultFormEvent.AddSet`, and pass the flag plus an
  `onNewSetFocused` callback through `ResultScoreSection` to `ScoreGrid`; verify the flag is
  only set by the add-set flow.
- [x] 3.2 In `ScoreGrid`, consume the pending flag in a `LaunchedEffect(sets.size, focusNewSet)`
  to focus the new last set's team-one cell, request the numeric keyboard, and invoke
  `onNewSetFocused`; rely on the existing cell bring-into-view behavior and verify edit loading
  and set removal do not trigger focus.

## 4. Integration verification

- [x] 4.1 Run `./gradlew :app:testDebugUnitTest` and `./gradlew :app:assembleDebug` and verify
  both pass; confirm no changes were made to ViewModel events, persistence, or navigation.
