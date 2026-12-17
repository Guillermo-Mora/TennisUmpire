# Proposal

## Why

The rule editor currently applies one shared ceiling of 21 to every numeric field: sets,
games per set, tiebreak points and serve-rotation quantities. That ceiling is both too high
for sets, where a rule with 21 sets is not a meaningful configuration, and too low for games
and tiebreak points, where longer formats (for example 10-point or extended tiebreaks) are
legitimate. A single constant cannot express the different real-world ranges of these fields.

## What Changes

- **Sets**: the maximum quantity becomes 9, for both `BEST_OF` and `FIXED_QUANTITY`. The
  `BEST_OF` step stays 2, so the reachable odd values are bounded by 9.
- **Games per set**: the maximum becomes 50.
- **Points per tiebreak**: the maximum becomes 50.
- **Serve-rotation quantities** (`setsServerChangesQuantity`,
  `tiebreaksServerChangesQuantity`): unchanged at the current maximum of 21. The request does
  not cover them, so this change preserves their existing behavior.
- Replace the single `MAX_NUMBER` with field-specific maximums, and make the increment/
  decrement helpers explicit about which limit they use, so a future limit change cannot
  accidentally move every field again.
- Update the L1 unit tests to assert each field's own range and its boundary behavior.

No persistence, schema, navigation or screen-contract change. Existing stored rules are read
unchanged; the new limits only constrain what the editor allows the user to produce.

## Capabilities

### New Capabilities

- `rule-form-limits`: numeric bounds and step behavior of the rule editor fields (sets, games
  per set, tiebreak points and serve-rotation quantities), including which values are
  reachable at each boundary.

### Modified Capabilities

None. `ui/mvi-contract` is unaffected: the change only alters limits used inside the existing
form contract, with no event, state or navigation change.

## Impact

- `app/src/main/java/com/guimor/tennisumpire/feature/rules/form/RuleFormLimits.kt` (new
  per-field constants and limit-aware helpers).
- `app/src/main/java/com/guimor/tennisumpire/feature/rules/form/RuleBasicsSection.kt` (sets
  picker uses the sets limit).
- `app/src/main/java/com/guimor/tennisumpire/feature/rules/form/SetsSection.kt` (games,
  tiebreak points and serve-rotation pickers use their own limits).
- `app/src/test/java/com/guimor/tennisumpire/feature/rules/form/RuleFormLimitsTest.kt`
  (boundary and step assertions per field).
- Untouched: the `Rule` entity, Room schema, repositories, mappers, screens and
  `ui/mvi-contract`.
