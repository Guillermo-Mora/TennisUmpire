# Tasks

## 1. Score model and pure logic

- [x] 1.1 Add the result set type and entry model (games/tiebreak type, two string scores, optional preserved tiebreak points) and pure helpers for sanitizing a cell to at most two digits, adding/removing sets with the 9-set cap, and parsing scores; verify with `ResultScoreLogicTest` covering digit filtering, two-digit cap, empty input, add cap, and last-set removal.
- [x] 1.2 Implement set winner, match outcome (pending/team winner/draw, tiebreak sets count as one), and shortened team labels (single `G. Mora`, doubles `G. Mora / M. Hernández`, unselected slot fallbacks), including hidden tiebreak-point preservation state; verify with `ResultScoreLogicTest` covering equal scores, equal sets won, drawn set not awarding a win, incomplete sets hiding the winner, and single/doubles labels.
- [x] 1.3 Replace manual-winner validation with score validation (at least one set, both scores filled in every set, equal scores valid) returning a localized `UiText` error; verify with `ResultFormValidatorTest` for empty sets, incomplete sets, equal scores, and valid scores.

## 2. Form state and ViewModel

- [x] 2.1 Update `EditOrNewResultUiState`, `ResultFormEvent`, and form logic to hold the set list and score error, add/remove sets, update cell scores with sanitization, clear the score error on edits, and include sets in unsaved-change snapshots; verify with `EditOrNewResultViewModelTest` for creation defaults, add games/tiebreak sets, add disabled at 9, remove last/empty state, score updates, and unsaved-change detection.
- [x] 2.2 Remove rule selection and manual winner state, events, validation, and `RuleRepository`/rules flow from the ViewModel; add `SCORE` to requestable field IDs, enforce score validation and date validation on save, and stop blocking saves for rules; verify with updated `EditOrNewResultViewModelTest` for save failures/field reveal, successful save, no rule requirement, and removal of rule/winner events.
- [x] 2.3 Keep an existing match's stored rule reference internally in form state without any rule UI, and preserve it through save; verify with `EditOrNewResultViewModelTest` that a loaded match with a rule saves the same `ruleId`, while a new result saves without one.

## 3. Score persistence mapping

- [x] 3.1 Update `ResultFormMapper.toMatchWithDetails` to map sets in column order, store games sets in game fields with tiebreak points unset, store tiebreak sets in tiebreak-point fields with games unset, store no detailed tiebreak points for normal sets, persist the derived winner or null on draw with `COMPLETED`, and preserve hidden tiebreak points only when game scores are unchanged; verify with `ResultFormMapperTest`.
- [x] 3.2 Update `ResultFormMapper.stateFromMatch` to load stored sets as games or tiebreak columns, preserve stored rule reference and hidden tiebreak points, and derive score labels for existing participants; verify with `ResultFormMapperTest` for loading games/tiebreak sets, rule preservation, and edit round-trip.

## 4. Score section UI and strings

- [x] 4.1 Add English and Spanish strings for the score section, `Add set`/`Remove last set`, add-set dialog options and examples, `TB` accessibility text, score validation error, match winner/draw labels, and winner semantics; verify `./gradlew :app:processDebugResources` succeeds and both locale files define matching keys.
- [x] 4.2 Build the score section composable and place it after Players: fixed team label column, horizontally scrolling synchronized columns, empty state with `Add set`, add-set dialog, disabled add at 9, remove-last action, `TB` badge only on tiebreak columns, numeric two-digit cells with numeric keyboard and focus/next behavior, and keyboard/IME handling; remove the rule and manual winner sections and enable save without a rule; verify `./gradlew :app:assembleDebug`.
- [x] 4.3 Add visual state: filled winning cell background with uniform borders, animated transitions, match winner emphasized on the team label with container plus non-color icon, draw label with no highlight, and accessibility semantics; do not add confetti or infinite animations; verify `./gradlew :app:assembleDebug` and inspect the composed previews/code paths.
- [x] 4.4 Wire score validation feedback into the screen: reveal the score section on failed save via `BringIntoViewRequester`, show the inline localized error, and keep save enabled according to scoring/date validation; verify `EditOrNewResultViewModelTest` and `ResultFormValidatorTest` pass with `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.feature.results.form.*"`.

## 5. Integration cleanup and verification

- [x] 5.1 Remove obsolete rule/winner strings, imports, selector state, and dead form logic; check no references remain and verify `./gradlew :app:testDebugUnitTest` passes.
- [x] 5.2 Run the full gate `./gradlew :app:testDebugUnitTest` and `./gradlew :app:assembleDebug`; confirm both succeed with no new warnings/errors beyond the expected AGP compileSdk warning.
