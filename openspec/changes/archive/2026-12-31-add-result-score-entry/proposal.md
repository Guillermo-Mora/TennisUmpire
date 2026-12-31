# Proposal

## Why

The result form can record match metadata and participants but has no way to enter the score,
and it currently asks for a rule (which blocks saving) or a manual winner. A user adding an
already-known result should be able to enter the set scores directly and have the winner derived
from them, without choosing or being validated against a rule.

## What Changes

- Add a score section to the result form after Players, shown as two team rows (team one above
  team two) with one column per set and abbreviated participant names on the left.
- Start with no sets. An `Add set` button opens a dialog to choose between a games set and a
  tiebreak (points) set; editing an existing set's type is not supported, only removing the last
  set. Add is disabled at 9 sets.
- Show no type label for games sets and a `TB` badge for tiebreak sets.
- Each score cell accepts at most two digits with a numeric keyboard; the winning cell of a valid
  set is filled while borders stay visually consistent.
- Derive the match winner from sets won. Equal games in a set are allowed and make that set a
  draw (no set winner). Equal sets won make the match a draw with `winnerSide = null` and status
  `COMPLETED`.
- **BREAKING**: remove the rule picker and the manual winner control from the result form. New
  results are stored without a rule; editing an existing match preserves its stored rule
  reference. The form no longer validates scores against rules and no longer blocks saving when a
  rule is selected.
- Persist games sets in the match-set games fields and tiebreak sets in the tiebreak-points
  fields with games unset. Normal sets do not capture detailed tiebreak points.
- Highlight the match winner on the team label with a container, icon, and subtle animation; show
  a draw state without highlighting either team.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `results/result-form`: replaces the rule picker and manual winner requirements with set-score
  entry, game/tiebreak set types, derived match winner including draws, and score validation
  and persistence rules.

## Impact

- Affected code: `feature/results/form` (screen, UI state, events, logic, mapper, validator,
  ViewModel), shared form/ui components as needed, and `values/strings.xml` plus
  `values-es/strings.xml`.
- Tests: result form logic, validator, mapper, and ViewModel unit tests.
- Data model and repositories: no schema or repository changes; existing `MatchSet` fields and
  atomic match create/edit already support the stored shape.
- Navigation and other features: unaffected.
