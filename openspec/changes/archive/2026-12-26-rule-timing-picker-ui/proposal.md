# Proposal

## Why

The rule timing section currently leaves three disabled duration pickers on screen when timers are switched off, which looks broken, and its custom `+/-` stepper layout is awkward compared with Material 3 pickers already available in the app's dependencies. The timing editor should show only active duration controls and let users pick a duration with familiar Material 3 scroll wheels.

## What Changes

- When a timer's enable switch is turned off, its duration control is hidden with an animated collapse instead of remaining visible in a disabled state. Its stored duration is still preserved and shown again when the timer is re-enabled.
- Showing and hiding the changeover row when `Change of ends` is toggled is animated too.
- Replace the always-visible `+/-` stepper picker with a compact tappable pill showing the formatted `MM:SS` duration. Tapping the pill opens a Material 3 `VibrantTimePickerDialog` containing two native-style scroll wheels for minutes and seconds (`00`-`59` each).
- Confirm applies the chosen duration; cancel or dismiss discards it. `00:00` cannot be confirmed, preserving the 00:01-59:59 range.
- No changes to stored timing data, ViewModel events, validation bounds, or dependencies.

## Capabilities

### New Capabilities

- None.

### Modified Capabilities

- `rule-timing`: timer-switch visibility behavior changes from keeping a disabled picker visible to hiding/revealing it with animation, and the duration selection experience changes from inline steppers to a compact field opening a minute/second scroll dialog.

## Impact

- `ui/designsystem/FormDurationPicker.kt` (replaced or reworked into a compact duration field plus dialog) and its unit tests.
- `feature/rules/form/TimingSection.kt` visibility/animation wiring.
- Shared string resources (`values/strings.xml`, `values-es/strings.xml`) for minute/second labels and accessibility descriptions.
- No ViewModel, domain model, Room schema, navigation, or Gradle dependency changes.
