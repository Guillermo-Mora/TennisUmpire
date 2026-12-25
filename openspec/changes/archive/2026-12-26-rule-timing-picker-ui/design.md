# Design

## Context

See `proposal.md` for motivation and `specs/rule-timing/spec.md` for the target behavior.

Current shape:

- `TimingSection` builds a `FormSwitch` plus an always-visible `FormDurationPicker(enabled = timer.enabled)` for each timer, and hides the changeover row with a plain `if (uiState.sideChangesEnabled)`.
- `FormDurationPicker` is a custom `Surface` with four `IconButton` steppers (`+/-` minutes, `+/-` seconds). It owns the pure helper `stepDurationSeconds`; `formatDurationMmSs` is also used by `RuleDetailsCard`.
- The dependency is `androidx.compose.material3:material3:1.5.0`. Its sources include `VibrantTimePickerDialog`, `TimePickerDialogDefaults`, `ScrollField`, `rememberScrollFieldState` and `TimeScroll`.
- `TimeScroll` is not suitable directly: with `is24hour = true` its first wheel has 24 items (00-23) and its semantics/labels are hours and minutes; with 12-hour mode it adds an AM/PM toggle. Both conflict with timer durations from 00:01 to 59:59.
- Project conventions: screens are `(uiState, onEvent)`, dialog visibility is local UI state, no ViewModel changes for dialog interaction, and user-facing strings live in both `values/strings.xml` and `values-es/strings.xml`.

## Goals / Non-Goals

**Goals:**

- Animate hiding/revealing timer duration controls and the changeover row without leaving disabled controls behind.
- Replace the stepper UI with a compact, accessible `MM:SS` control that opens a native-looking Material 3 scroll-wheel duration dialog for minutes and seconds.
- Keep durations stored as whole seconds, preserve values while hidden, and keep the ViewModel/domain contract unchanged.
- Keep pure conversion logic testable on the JVM.

**Non-Goals:**

- Changing timing storage, validation bounds, defaults, details-screen presentation, or the `OnTimerSecondsChange` event flow.
- Adding dependencies or upgrading Compose/Material 3.
- Building a reusable hour/minute time picker or supporting 24-hour/AM-PM semantics.

## Decisions

### Separate the collapsed duration control from the picker dialog

Replace `FormDurationPicker` with a compact `FormDurationField` (or rework it in place) that only renders the current duration as a tappable pill using `formatDurationMmSs`, plus a dialog composable shown on tap. The `enabled` parameter is removed; callers no longer render a disabled picker. The pill uses a Material 3 `Surface(onClick = ...)` (or equivalent clickable with button semantics) with a minimum 48 dp touch target and the value `MM:SS`. Tapping sets a local `rememberSaveable` `showDialog` flag. The event callback `onSecondsChange` fires only on confirm, so cancel/dismiss never marks the form dirty.

Keep `minSeconds`/`maxSeconds` parameters and their clamping/confirm rules so the control still honors `RuleFormLimits`. Remove `stepDurationSeconds` and its tests. Keep `formatDurationMmSs` where it is so `RuleDetailsCard` is unchanged.

*Alternative considered:* keep steppers and only hide them. Rejected because the user finds the stepper interaction awkward and wants a scroll picker.

### Build the dialog from `VibrantTimePickerDialog` and two `ScrollField`s

Use `VibrantTimePickerDialog` for the Material 3 expressive dialog chrome and buttons, with content containing:

- a heading naming the timer (pass the timer label into the field; fall back to a generic "Duration" string),
- two `ScrollField` wheels, each with 60 items (`00`-`59`), separated by a colon and labelled "Minutes" / "Seconds",
- localized confirm/cancel `TextButton`s using existing `R.string.ok` / `R.string.cancel`.

State per wheel comes from `rememberScrollFieldState(itemCount = 60, index = seconds / 60)` and `seconds % 60`. Because the dialog composable is only composed while open, pending selection resets on every open and cancellation is automatic. On confirm, compute total seconds from the wheels' target selections (not stale settled selections if a fling is still settling), verify the bounds (notably disallow `00:00` since `minSeconds = 1`), and invoke `onSecondsChange`. Confirm is disabled when the pending value is below `minSeconds`.

Each `ScrollField` gets a localized `contentDescription` describing minutes/seconds and range, and `fieldAccessibilityDescription` returning the formatted value. Wheel items display two-digit values via the existing formatting logic. No AM/PM toggle is shown.

*Alternatives considered:*

- `TimeScroll` directly: smallest code, but caps minutes at 23 and exposes hour/minute semantics to users and TalkBack. Rejected.
- `TimePicker`/`TimeInput`: clock-face or text-field time-of-day semantics, wrong for durations. Rejected.

### Put a pure split/combine helper next to the formatter

Add small pure functions for `(minutes, seconds) <-> totalSeconds` (with clamping/validation) so wheel initialization and confirm logic are unit-testable without Compose. Reuse `formatDurationMmSs` for display.

### Animate visibility in `TimingSection`

- In `TimerRow`, keep the enable `FormSwitch` always visible; place its duration control in `AnimatedVisibility(visible = timer.enabled, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically())`. Keep any spacing inside the animated content so hiding leaves no extra gap.
- Wrap the changeover `TimerRow` (the whole row including its switch) in `AnimatedVisibility(visible = uiState.sideChangesEnabled)` with the same enter/exit transition.
- `RuleSection` and `EditOrNewRuleScreen` already apply `animateContentSize()` to their columns. The `AnimatedVisibility` transition owns the timing section's expand/shrink; if the existing parent size animation visibly softens/doubles the easing, drop the redundant `animateContentSize` from the timing wrapper in a follow-up. No other sections need changing.

`RuleSection`'s padding/width behavior stays intact.

### Strings and previews

Add new strings for minutes/seconds labels, wheel accessibility descriptions, dialog heading fallback, and edit-duration accessibility text in both locales. Update the timing section and duration field previews to reflect the pill and dialog state.

## Risks / Trade-offs

- [Custom two-wheel composition is not `TimeScroll`] → It uses the same public `ScrollField` primitive `TimeScroll` uses internally, so visuals and gestures stay Material 3-native; only the labels/range differ. Unit-test the conversion/bounds logic and keep the composable thin.
- [Nested size animations with existing `animateContentSize()`] → AnimatedVisibility is the single driver for timing section transitions; watch for lag during review and remove the redundant parent size animation on that path if needed.
- [`ScrollField` target vs settled selection] → Confirm should read the wheel's target option so tapping OK during momentum applies the intended value; validate the combined value before emitting.
- [Accessibility of icon-free pill] → Use button semantics plus a localized content description that includes the value and that it opens the duration picker.

## Migration Plan

No data, schema, or navigation migration. Existing stored timing values load as before; the picker is only an editor presentation change. Rollback is reverting the UI files and strings.
