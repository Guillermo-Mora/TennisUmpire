# Proposal

## Why

The current result-form selectors use an anchored Material 3 dropdown that requests intrinsic
width for its content while embedding a `LazyColumn`, which throws
`IllegalStateException: Asking for intrinsic measurements of SubcomposeLayout layouts is not
supported` when the user opens Surface, Player, or Rule. The Players divider is also confined by
the screen's horizontal padding instead of spanning the full screen width. Player and Rule need
lazy lists and search, so they need a container that does not measure them with intrinsics and a
user experience designed for long or paged lists.

## What Changes

- Replace the Surface selector with a non-searchable Material 3 Expressive inline dropdown
  (`DropdownMenuPopup` / grouped selectable menu items) anchored to the field width, with no
  trailing chevron and a clear action while the menu is open.
- Replace the Player selector with a read-only form field that opens a `ModalBottomSheet`. The
  sheet contains an auto-focused search field in its header and a paged `LazyColumn` of active
  players below it. Selecting a player closes the sheet and updates the slot; the clear-selection
  action in the sheet header removes the current player and closes the sheet.
- Replace the Rule selector with the same read-only field plus `ModalBottomSheet` pattern, using
  a local search/filter over active rules and a `LazyColumn`; the sheet header exposes the clear
  action when a rule is selected.
- Keep the player search query wired through the existing ViewModel event and paging stream,
  resetting the query and hiding the keyboard when the sheet closes, and ensure only one selector
  sheet is open at a time.
- Move horizontal padding from the result form's root column into content sections so both
  `HorizontalDivider`s span the full screen width; keep form fields aligned to the existing
  content edge and max width.
- Update the `results/result-form` specification for the new selector interaction, clear action
  placement, search placement, and full-width Players dividers.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `results/result-form`: Surface, Player, and Rule selector behavior, search and clear actions,
  and the Players section divider width.

## Impact

- Result form UI and state handling in `feature/results/form`, including screen-local open-sheet
  state and search reset behavior.
- Shared form selector components under `ui/designsystem` (`FormSingleSelectMenu`,
  `FormListSingleSelectMenu`, `FormPagedPlayerMenu` and any new sheet shells).
- English and Spanish string resources for sheet titles, search placeholders, and clear actions
  if new copy is required.
- Results form component and design-system unit tests; no schema, persistence, dependency,
  navigation, or API changes.
