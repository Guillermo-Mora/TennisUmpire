# Design

## Context

See `proposal.md` for motivation and `specs/rule-timing/spec.md` for target behavior.

Relevant current state:

- `RuleSection` is a `Column` with `Modifier.padding(horizontal = 16.dp).widthIn(max = 560.dp)`
  and `horizontalAlignment = Alignment.CenterHorizontally`.
- `TimingSection` renders each timer as a `FormSwitch` plus an `AnimatedVisibility` block whose
  inner `Column` wraps its content. `FormDurationPicker` is a wrap-content `Surface` pill, so it
  inherits the section's centering.
- `DurationPickerDialog` uses `VibrantTimePickerDialog`, whose default
  `DialogProperties(usePlatformDefaultWidth = false)` creates a full-size dialog window. The
  dialog content also uses `Column(Modifier.fillMaxWidth())`, so the vibrant layout expands to
  the available width and can take the full-height branch.
- `DecidingSetSection` always ends by emitting a `HorizontalDivider` (after its rule block, and
  again after the deciding-set sets block when shown). `EditOrNewRuleScreen` adds another
  `HorizontalDivider` before `TimingSection`, producing two adjacent dividers.
- `ConfirmationDialog` establishes the app's compact dialog shell pattern: a wrapped `Surface`
  with `MaterialTheme.shapes.large` and `AlertDialogDefaults.TonalElevation`.

## Goals / Non-Goals

**Goals:**

- Align timer duration pills with the form's left content edge without changing layout behavior in
  unrelated rule-form sections.
- Give the duration picker a compact, content-sized dialog window with 16 dp margins while keeping
  the existing wheel controls, validation, confirm/cancel flow, and local dialog state.
- Leave exactly one divider between the deciding-set and timing sections in every deciding-set
  branch.

**Non-Goals:**

- Changing timing data, events, validation bounds, strings, or wheel behavior.
- Adding tests for layout/padding; project guidance excludes layout metrics from unit tests.
- Changing `RuleSection`'s alignment globally or redesigning other dialog surfaces.

## Decisions

### Make the timer duration container fill the section width and align to start

Inside `TimerRow`'s `AnimatedVisibility` content, make the `Column` fill the available width
(`Modifier.fillMaxWidth()`). The column's default `horizontalAlignment = Alignment.Start` then
places the wrap-content `FormDurationPicker` pill at the section's left content edge, matching the
switches and fields above.

*Alternative considered:* changing `RuleSection` to `Alignment.Start`. Rejected because the
component is shared by all rule-form sections; the fix should stay scoped to the timing rows.
*Alternative considered:* adding a `Modifier` parameter to `FormDurationPicker` and passing
`align(Alignment.Start)`. Not necessary if the wrapping column fills width, and adding API surface
is avoidable for this fix.

### Replace `VibrantTimePickerDialog` with a compact content-wrapped dialog

Keep `FormDurationPicker`'s pill and `showDialog` state unchanged. Rebuild `DurationPickerDialog`
on a dialog window that does not force full-screen sizing, using a `Dialog` with
`DialogProperties(usePlatformDefaultWidth = false)` and:

- a full-size outer `Box` with `padding(16.dp)` and centered content alignment, which reserves the
  required screen margins;
- a `Surface` inside using `wrapContentWidth().wrapContentHeight()`, `MaterialTheme.shapes.large`
  and `AlertDialogDefaults.TonalElevation`, matching the app's `ConfirmationDialog` styling;
- the existing heading, minutes/seconds `ScrollField` row, labels, and cancel/confirm actions
  inside a `Column` that does **not** use `fillMaxWidth()`, so its width is driven by the wheels
  and heading rather than the screen; actions are aligned with `Modifier.align(Alignment.End)`
  instead of a weighted/filling row.

The wheels, `rememberScrollFieldState` state, bounds validation (`isDurationConfirmable`), and
confirm/cancel callbacks keep their current behavior. The dialog remains composed only while open,
so pending wheel selections reset on each open.

*Alternative considered:* keep `VibrantTimePickerDialog` and pass `usePlatformDefaultWidth = true`.
Rejected because the vibrant layout still computes dimensions from content and is designed for
prominent/large-screen use; a compact shell is clearer and matches the requested margins.
*Alternative considered:* `BasicAlertDialog` with default platform width. Viable, but a custom
`Dialog` with an explicit full-screen padded box makes the 16 dp margin and wrap-content sizing
deterministic across platforms.

### Remove the screen-level divider before `TimingSection`

Delete the `HorizontalDivider()` in `EditOrNewRuleScreen` immediately before `TimingSection`.
`DecidingSetSection` already owns its trailing divider in both the default and
"different deciding-set rules" branches, so removing the screen-level one leaves a single
separator. The dividers between the normal sets section and deciding-set section stay unchanged.

## Risks / Trade-offs

- [Dialog content expands to available width if any child uses `fillMaxWidth`] -> Keep all dialog
  content wrap-content; only the outer padded `Box` fills the screen, and the action row aligns
  with `Modifier.align(Alignment.End)`.
- [Small landscape heights could clip the wheel dialog] -> The outer 16 dp padding constrains the
  content to available space; keep the column compact and verify the dialog preview compiles. If
  clipping appears during review, constrain/scroll the dialog column rather than reintroducing
  full-screen chrome.
- [Removing the screen divider could leave no separator if `DecidingSetSection` changes later]
  -> `DecidingSetSection`'s trailing divider is existing behavior and remains the single owner of
  that boundary.

## Migration Plan

No data, schema, or navigation migration. Rollback is reverting the three UI file changes.
