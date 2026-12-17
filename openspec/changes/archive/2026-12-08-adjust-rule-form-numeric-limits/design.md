# Design

## Context

See `proposal.md` - Why. `RuleFormLimits` currently exposes one `MAX_NUMBER = 21` shared by
every numeric field in the rule editor. The sets helpers reuse that same constant and add a
step of 2 for `BEST_OF`. Four screen call sites depend on it: sets quantity in
`RuleBasicsSection`, and games per set, points per tiebreak and the two serve-rotation
quantities in `SetsSection`. The ViewModel stores whatever value the picker produces; it does
not clamp or re-validate numbers, and the `Rule` entity and Room schema have no bounds.

## Goals / Non-Goals

**Goals:**

- Give each editable field its own maximum: sets 9, games per set 50, tiebreak points 50,
  serve-rotation quantities 21.
- Keep the `BEST_OF` step of 2 and the `FIXED_QUANTITY` step of 1, with 9 reachable for both.
- Keep the decrement floor at 1 for every field.
- Keep the change confined to the form limit helper, its call sites and its L1 tests.

**Non-Goals:**

- Clamping, migrating or validating values already stored in existing rules.
- Adding numeric bounds to the `Rule` entity, Room schema or repository.
- Showing the maximums in the UI or changing any label or string.
- Changing the MVI contract, events or state shape.

## Decisions

### 1. Named maximums plus named increment helpers

`RuleFormLimits` replaces `MAX_NUMBER` with `MAX_SETS`, `MAX_GAMES_PER_SET`,
`MAX_TIEBREAK_POINTS` and `MAX_SERVER_CHANGES_QUANTITY`, and exposes one increment helper per
field rather than a generic `canIncrementNumber(value)`.

**Why:** a generic helper is exactly how the current bug happened - every field silently
inherited one ceiling. A call site that must name the field cannot accidentally apply the sets
ceiling to games. `MIN_NUMBER` and `canDecrementNumber(value)` stay shared because the floor is
genuinely the same for every field and carries no field-specific meaning.

**Alternatives rejected:**

- `canIncrementNumber(value, max)` with the max passed at each call site. Fewer functions, but
  the wrong constant is a silent, type-correct mistake at the call site, which is the pattern
  being removed.
- A `NumberField` enum carrying its own maximum. More machinery than four constants, and it
  would push field identity into the design-system picker, which has no reason to know it.

### 2. Sets keep their step logic and use the sets maximum

`canIncrementSets` and `canDecrementSets` keep their existing shape, with `MAX_NUMBER` replaced
by `MAX_SETS`. `canIncrementSets(7, BEST_OF)` remains true (7 + 1 < 9) and raises to 9;
`canIncrementSets(9, BEST_OF)` is false. `FIXED_QUANTITY` uses `value < MAX_SETS`.

**Why:** the existing odd-step rule already prevents even values for `BEST_OF`; only the
ceiling changes. Rewriting the step rule would be an unrelated behavior change.

### 3. Stored values above a limit are not clamped on load

A rule saved before this change can hold a sets quantity up to 21 or a games/tiebreak value up
to 21. When opened, the value is displayed as stored; the increment control is disabled because
the value is already at or above the field's maximum, and the decrement control remains enabled.

**Why:** the form is an editor, not a validator. Silently rewriting stored data on open would
change a rule the user did not ask to change, and clamping on save would reject or mutate
legacy rows. The boundary checks (`value < max`) already produce the desired read-only-above-
the-limit behavior without extra code, which is captured in the spec.

**Alternative rejected:** coercing on load to the nearest allowed value. It hides data loss
from the user and makes simply viewing and saving a legacy rule destructive.

### 4. No domain or persistence validation

The new maximums stay presentation guardrails in the rule form; the `Rule` model, Room columns
and repositories keep accepting any integer.

**Why:** this change is about what the editor offers, not about rejecting existing rows. Domain
validation would need a policy for legacy data and would expand the change into the data layer
for no user-visible benefit.

## Risks / Trade-offs

- **Legacy rules can still be saved above a new maximum.** → Accepted: the limit governs the
  picker, not stored data; the user can lower the value but the editor never silently changes
  it.
- **`BEST_OF` with a stored even value above 9.** → The existing type switch already normalizes
  even values when moving to `BEST_OF`; no new path is introduced. The increment check remains
  false above 9.
- **Tests previously asserted the shared 1..21 range.** → They are rewritten per field, which
  is the point of the change; any test still asserting 21 for games or tiebreak points will
  fail and must be updated.
- **Serve-rotation quantities are deliberately unchanged at 21.** → Recorded in the proposal
  and spec; if product later wants 50 there, it is a one-constant change.

## Migration Plan

No migration. Ship the new constants and helpers with the form; existing rules load unchanged.
Rollback is a plain `git revert` because nothing is persisted by this change.
