# Proposal

## Why

The rule timing editor shipped with three layout defects that make the section look disconnected
from the rest of the form: duration pills are centered instead of left-aligned with the other
controls, the duration picker dialog stretches to fill the whole screen, and a redundant divider
stacks on top of the deciding-set section's trailing divider. These are visible regressions in the
rule editor and should be corrected before further timing work builds on this UI.

## What Changes

- Left-align each timer's duration pill so its start edge matches the rest of the form content.
- Replace the full-screen `VibrantTimePickerDialog` chrome for the duration picker with a compact
  dialog that wraps its content and keeps 16 dp margins around it, preserving the existing minutes
  and seconds wheels, validation, confirm/cancel behavior, and dialog state ownership.
- Remove the extra `HorizontalDivider` rendered by `EditOrNewRuleScreen` before `TimingSection`, so
  the deciding-set section and the timing section are separated by a single divider.
- No changes to timing data, ViewModel events, validation bounds, strings, or dependencies.

## Capabilities

### New Capabilities

- None.

### Modified Capabilities

- `rule-timing`: the rule editor timing section now requires its duration controls to align with
  the form's left content edge and a single divider between the deciding-set and timing sections;
  the duration picker dialog now must size to its content with 16 dp margins instead of filling the
  screen.

## Impact

- `feature/rules/form/EditOrNewRuleScreen.kt` (remove the redundant divider before `TimingSection`).
- `feature/rules/form/TimingSection.kt` (left-align the duration control within each timer row).
- `ui/designsystem/FormDurationPicker.kt` (compact dialog container and content sizing).
- No ViewModel, domain model, Room schema, navigation, strings, or Gradle dependency changes.
