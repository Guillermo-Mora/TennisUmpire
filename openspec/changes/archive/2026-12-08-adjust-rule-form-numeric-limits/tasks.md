# Tasks

## 1. Per-field limits in the rule form

- [x] 1.1 In `RuleFormLimits`, add `MAX_SETS = 9`, `MAX_GAMES_PER_SET = 50`,
  `MAX_TIEBREAK_POINTS = 50` and `MAX_SERVER_CHANGES_QUANTITY = 21`, keeping `MIN_NUMBER = 1`.
  Keep the existing `MAX_NUMBER` temporarily so the project still compiles. Verify
  `./gradlew :app:compileDebugKotlin` succeeds and the four constants are present.
- [x] 1.2 Add named increment helpers `canIncrementGamesPerSet(value)`,
  `canIncrementPointsPerTiebreak(value)` and `canIncrementServerChangesQuantity(value)`, each
  checking against its own maximum. Update `canIncrementSets` to use `MAX_SETS`. Verify
  `./gradlew :app:compileDebugKotlin` succeeds.
- [x] 1.3 Switch the call sites to the named helpers: `RuleBasicsSection` keeps
  `canIncrementSets`, `SetsSection` uses `canIncrementGamesPerSet` for games per set,
  `canIncrementPointsPerTiebreak` for points per tiebreak and
  `canIncrementServerChangesQuantity` for both serve-rotation quantities. Verify
  `./gradlew :app:compileDebugKotlin` succeeds.
- [x] 1.4 Remove `MAX_NUMBER` and the generic `canIncrementNumber(value)`, then verify
  `grep -rn "MAX_NUMBER\|canIncrementNumber" app/src/main` returns nothing and
  `./gradlew :app:compileDebugKotlin` succeeds.

## 2. L1 coverage of the new ranges

- [x] 2.1 Rewrite the games and tiebreak assertions in `RuleFormLimitsTest`: games per set and
  points per tiebreak accept 1..50, reject 0 and 51, and disable increase at 50. Verify
  `./gradlew :app:testDebugUnitTest --tests '*RuleFormLimitsTest*'` passes.
- [x] 2.2 Add assertions for serve-rotation quantities: both fields accept 1..21 and disable
  increase at 21, preserving the existing behavior. Verify the same focused test command
  passes.
- [x] 2.3 Rewrite the sets assertions: `BEST_OF` steps by 2, reaches 9 from 7, and cannot
  increase at 9; `FIXED_QUANTITY` steps by 1 and stops at 9; both stay at or above 1. Verify
  the focused test command passes.
- [x] 2.4 Add the legacy-data cases: a stored sets value of 21 can be decreased but not
  increased, and stored games/tiebreak values of 21 can be increased up to 50. Verify the
  focused test command passes.

## 3. Integration verification

- [ ] 3.1 Run `./gradlew :app:testDebugUnitTest` and confirm the full L1/L2 suite passes with
  the new limits.
- [x] 3.2 Run `openspec validate adjust-rule-form-numeric-limits --strict` and confirm the
  change validates.

## Workflow follow-up

- Archive the change after the project's review requirements are satisfied.
- Verify the archived result.
