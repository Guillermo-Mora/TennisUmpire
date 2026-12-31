# Proposal

## Why

The result form currently jumps abruptly when the match type or set count changes, and
adding a set does not move the user into the new score cell, forcing an extra scroll and tap
before entering scores. The score section also runs directly into the save button, and both
"no sets" and "incomplete set" failures show the same message, leaving the user unsure what
to fix.

## What Changes

- Animate the result form sections' size changes when switching between singles and doubles
  and when adding or removing a set.
- Place a full-width horizontal divider below the score section, moving the save button into
  its own section separated from the score by that divider.
- After a set is added by choosing its type, focus the new set's team-one score cell, scroll
  it into view, and open the numeric keyboard automatically.
- Split score validation errors into two distinct messages: no sets at all versus one or
  more incomplete sets.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `results/result-form`: adds smooth size transitions for match-type and set changes, a
  divider between the score section and save action, automatic focus on a newly added set's
  team-one cell, and distinct messages for missing versus incomplete scores.

## Impact

- `EditOrNewResultScreen` layout and local focus state.
- `ResultScoreSection` / score grid focus handling and callbacks.
- `ResultFormValidator`, score validation strings (English and Spanish), and their tests.
- No changes to persistence, navigation, or ViewModel event contracts.
