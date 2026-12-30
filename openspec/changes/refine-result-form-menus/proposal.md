# Proposal

## Why

The result form mixes chip filters, a bottom-sheet player picker, and a dropdown with a leading
icon, which produces inconsistent alignment, redundant player labels, and controls that do not
match the Material 3 Expressive form language used elsewhere. Long player names can also break
the winner control, and required state is not shown consistently for the manual winner choice.

## What Changes

- Replace the surface chips with a non-searchable Material 3 Expressive single-select menu.
  Opening the field shows a trailing X that clears the selection and closes the menu; the `None`
  row is removed from the list.
- Replace the player bottom sheet with searchable, paged single-select menus embedded in each
  player field. The field keeps its `Player 1..4` label, while the duplicate slot title and `None`
  row are removed. The trailing X clears the selected player and closes the menu.
- Show `Team 1` and `Team 2` only for doubles. In singles, show the two player fields without team
  headings.
- Present the Players section between horizontal dividers and give it the colored section title
  style used by rule sections.
- Replace the rule dropdown with the same searchable single-select menu pattern, removing the
  leading book icon and its reserved space. Its X clears the rule and closes the menu, and the
  `None` row is removed.
- Align the duration pill to the left instead of centering it.
- Truncate long winner option labels with an ellipsis. Show `* Required` under the manual winner
  control, with the same style and placement as the Date field, only when choosing a winner is
  required.
- Rename the creation action from `Create result` to `Add result` in English and Spanish.
- Update the result-form specification to describe the new menu, clear, label, and required-state
  behavior.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `results/result-form`: surface selection, player selection and labeling, rule selection, winner
  validation presentation, and creation action wording change.

## Impact

- Result form UI and state handling in `feature/results/form`, including removal of the player
  picker bottom-sheet usage from this screen.
- Shared form controls under `ui/designsystem`, adding reusable single-select menu behavior and
  section styling while preserving controls still used by the players list, rule list, settings,
  and player form.
- English and Spanish string resources for the `Add result` action and any new menu semantics.
- Unit/Robolectric coverage for the result form and affected design-system components.
- No schema, persistence, dependency, navigation, or API changes.
