# Design

## Context

See `proposal.md` for motivation. The result form is a stateless `(uiState, onEvent)` screen
(`EditOrNewResultScreen`) that owns its local UI state (dialog visibility, bring-into-view
requesters, focus handling). The form is composed of private `ResultFormSection` wrappers, with
the score rendered by `ResultScoreSection`/`ScoreGrid`. Score validation lives in
`ResultFormValidator.validateScore` and returns a `UiText` stored in `uiState.scoreError`.

Existing precedents and constraints:

- The rule form already animates layout changes with `Modifier.animateContentSize()` on its
  section wrapper and full-screen column (`EditOrNewRuleScreen`, `RuleSection`).
- Screens never receive a ViewModel or mutate state directly; focus and transient UI flags stay
  in the screen. No ViewModel event or effect is needed.
- The JVM test suite is the only automated gate and there are no device tests. Focus, keyboard,
  and animation behavior cannot be verified by the existing JVM tests.

## Goals / Non-Goals

**Goals:**

- Smoothly animate height changes caused by match-type switching and adding/removing sets.
- Separate the score section from the save button with a full-width divider.
- Focus and reveal the team-one cell of a newly added set and request the numeric keyboard,
  without stealing focus when loading or removing sets.
- Give distinct, actionable validation errors for no sets versus incomplete sets.

**Non-Goals:**

- No changes to persistence, navigation, ViewModel events/state, or the score calculation logic.
- No changes to tests or behavior for set winners, set limits, or score sanitization.
- No new Compose UI/instrumented test infrastructure.

## Decisions

### Animate at the section wrapper

Add `.animateContentSize()` to the shared `ResultFormSection` modifier chain (after
`fillMaxWidth()`), mirroring `RuleSection` in the rule form. This animates both the Players
section when switching singles/doubles and the score section when sets are added or removed,
without duplicating animation modifiers in child composables.

Alternative: animate individually in `PlayerSlotGroup` and `ResultScoreSection`. Rejected
because the shared section wrapper already covers every size-changing section and keeps the
result form consistent with the rule form.

### Split score and save action into separate sections

- Keep `DefaultSpacer()`, `ResultScoreSection(...)` and `DefaultSpacer()` in the score
  `ResultFormSection`; keep `scoreRequester` attached to that section so validation still
  reveals the score.
- Render a full-width `HorizontalDivider` outside the padded sections.
- Render the save button in its own `ResultFormSection` after the divider, with `BigSpacer()`
  between the divider and the button and `DefaultSpacer()` below it.

Alternative: place the divider inside the score section. Rejected because it would be inset by
the section padding, unlike the other full-width dividers in the form.

### Focus the new set's team-one cell from screen-owned UI state

- Add a transient `focusNewSet` boolean (or equivalent pending flag) in
  `EditOrNewResultScreen` using `remember`.
- Set it in the `onAddSet` callback that dispatches `ResultFormEvent.AddSet`; the same callback
  closes the add-set dialog, so the dialog and new set leave/enter composition together.
- Pass the flag plus an `onNewSetFocused` callback through `ResultScoreSection` to `ScoreGrid`.
- In `ScoreGrid`, a `LaunchedEffect(sets.size, focusNewSet)` requests focus on
  `focusRequesters[(sets.size - 1) * CELLS_PER_SET]` (team one of the last set), calls
  `keyboardController?.show()`, and consumes the flag.
- The existing `onFocusChanged` + `BringIntoViewRequester` in `ScoreCell` scrolls the newly
  focused column into view.

Alternative: detect any increase in `sets.size` inside `ScoreGrid`. Rejected because edit mode
loads sets asynchronously after first composition; an increase-based trigger would steal focus
when existing sets appear. Using an explicit pending flag restricts focus to user additions.

### Separate score validation messages in the validator

Change `ResultFormValidator.validateScore` to return:

- `R.string.result_score_validation_error_empty` when `sets.isEmpty()`
- `R.string.result_score_validation_error_incomplete` when any set is incomplete
- `null` when all sets are complete

Replace `result_score_validation_error` in both `values/strings.xml` and
`values-es/strings.xml`:

- Empty: `Add at least one set` / `Añade al menos un set`
- Incomplete: `Fill in both scores for every set` / `Completa las puntuaciones de todos los sets`

Keep `scoreError: UiText?` in the UI state; the existing logic already clears `scoreError` when
a set is added/removed or a score changes. Update `ResultFormValidatorTest` and the affected
expectations in `EditOrNewResultViewModelTest`.

Alternative: introduce a sealed validation error type. Rejected as unnecessary because the
screen consumes `UiText` directly and two static messages map cleanly to resources.

## Risks / Trade-offs

- [Animated section height and `verticalScroll`/bring-into-view interaction] → The same
  `animateContentSize` pattern is already used by the rule form; keep the bring-into-view
  requester attached to the section and verify build/behavior manually if a device is later
  available (per project rules, no device testing here).
- [Focus request races with dialog dismissal or IME transitions] → Trigger the effect after the
  new set is composed and dialog is dismissed, and request both focus and keyboard in that
  effect; keyboard opening remains best-effort on devices with a hardware keyboard.
- [UI-only behavior has no JVM test coverage] → Keep the ViewModel/validator changes covered by
  L1/L2 tests and compile production code with `assembleDebug`; do not add instrumented tests,
  which the project forbids.

## Migration Plan

No migration required; this is a UI/validation-only change. Rollback is a normal revert of the
source and resource changes.
