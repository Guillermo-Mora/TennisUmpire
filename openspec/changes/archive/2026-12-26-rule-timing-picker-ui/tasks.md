# Tasks

## 1. Strings and duration math

- [x] 1.1 Add the new timing picker strings (minutes, seconds, wheel content descriptions, edit-duration accessibility text, dialog heading fallback) to `app/src/main/res/values/strings.xml` and `app/src/main/res/values-es/strings.xml`; verify both files contain matching keys and the English/Spanish values match in intent.
- [x] 1.2 Add pure helpers for splitting seconds into minute/second wheel values, combining them back, and deciding whether the pending value is confirmable within `minSeconds`/`maxSeconds`; replace the old `stepDurationSeconds` tests in `FormDurationPickerTest` with cases for 1 s, 25 s, 90 s, 120 s, 3599 s, `00:00` rejection, and out-of-range clamping. Verify with `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.ui.designsystem.FormDurationPickerTest"`.

## 2. Compact duration field and scroll dialog

- [x] 2.1 Replace the stepper `FormDurationPicker` UI with a compact tappable pill showing `formatDurationMmSs(seconds)`, with button semantics, a minimum 48 dp touch target, and no `enabled` parameter; remove the unused stepper buttons, icon imports, and decrease/increase strings. Verify with `./gradlew :app:assembleDebug` and check no remaining references to the removed stepper strings or `stepDurationSeconds` remain.
- [x] 2.2 Implement the duration dialog using `VibrantTimePickerDialog` with a heading, two `ScrollField` wheels (00-59 each) labelled minutes and seconds, localized confirm/cancel buttons, wheel accessibility descriptions, and no AM/PM toggle. Confirm reads the wheels' target selections, validates the combined value (disabling confirm at `00:00`), and only then calls `onSecondsChange`; cancel and dismiss call nothing. Verify that the dialog state is local (`rememberSaveable`/`rememberScrollFieldState`), resets on each open, and that `./gradlew :app:assembleDebug` succeeds.
- [x] 2.3 Update the duration picker preview(s) to cover the pill collapsed state and the dialog presentation, and verify they compile as part of `./gradlew :app:assembleDebug`.

## 3. Animated timing visibility

- [x] 3.1 In `TimerRow`, keep the enable `FormSwitch` always visible and wrap the new duration field in `AnimatedVisibility(visible = timer.enabled, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically())`, keeping spacing inside the animated content. Verify with `./gradlew :app:assembleDebug` and confirm no `FormDurationPicker` call passes a disabled flag.
- [x] 3.2 Wrap the changeover `TimerRow` in `AnimatedVisibility(visible = uiState.sideChangesEnabled)` with the same transition instead of the plain `if`, preserving the stored changeover settings. Verify with `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.feature.rules.form.EditOrNewRuleViewModelTest"` and `./gradlew :app:assembleDebug`.
- [x] 3.3 Update the timing section preview to exercise enabled and disabled timers and hidden changeover, and verify it compiles via `./gradlew :app:assembleDebug`.

## 4. Integration verification

- [x] 4.1 Run `./gradlew :app:testDebugUnitTest` and `./gradlew :app:assembleDebug`; verify both pass and that timing values still round-trip through the existing mapper/ViewModel tests.
- [x] 4.2 Review the final diff for architecture and copy constraints: only `TimingSection`, the duration field/picker, strings, and tests change; no ViewModel/domain/Room/dependency changes; no hardcoded user-facing text.

## Workflow follow-up

- Archive the change after the project's review satisfies both specs and implementation; run `openspec validate` before archiving.
