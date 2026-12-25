# Tasks

## 1. Timing section alignment and divider

- [x] 1.1 In `feature/rules/form/TimingSection.kt`, make the `Column` inside `TimerRow`'s duration `AnimatedVisibility` fill the available width so `FormDurationPicker` starts at the section's left content edge instead of inheriting the centered alignment; verify with `./gradlew :app:assembleDebug` and confirm the timing section previews compile.
- [x] 1.2 In `feature/rules/form/EditOrNewRuleScreen.kt`, remove the extra `HorizontalDivider()` immediately before `TimingSection` while keeping the divider between `SetsSection` and `DecidingSetSection`; verify with `./gradlew :app:assembleDebug` and a grep showing only one screen-level divider before the deciding-set section and none right before `TimingSection`.

## 2. Compact duration picker dialog

- [x] 2.1 Rework `DurationPickerDialog` in `ui/designsystem/FormDurationPicker.kt` to use a compact content-wrapped dialog shell instead of `VibrantTimePickerDialog`: a padded full-size outer box reserving 16 dp margins, a centered `Surface` with `wrapContentWidth().wrapContentHeight()` and dialog shape/elevation, and dialog content with no `fillMaxWidth()` so the heading, wheel row, labels, and actions size to content; align the cancel/confirm action row to the end. Keep the existing wheels, state, bounds validation, and confirm/cancel callbacks unchanged; verify with `./gradlew :app:assembleDebug` and confirm no `VibrantTimePickerDialog` reference remains.
- [x] 2.2 Confirm the duration picker previews (`FormDurationPickerPreview` and `FormDurationPickerDialogPreview`) still compile, and that `FormDurationPickerTest` still passes unchanged; verify with `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.ui.designsystem.FormDurationPickerTest"`.

## 3. Integration verification

- [x] 3.1 Run `./gradlew :app:testDebugUnitTest` and `./gradlew :app:assembleDebug`; verify both pass and that existing timing mapper/ViewModel tests still cover duration round-trips.
- [x] 3.2 Review the final diff for scope and conventions: only `EditOrNewRuleScreen.kt`, `TimingSection.kt`, and `FormDurationPicker.kt` change; no ViewModel/event/domain/string/dependency changes; no hardcoded user-facing text; no layout-metric unit tests added.

## Workflow follow-up

- Archive the change after the project's review satisfies the `rule-timing` spec delta and implementation; run `openspec validate` before archiving.
