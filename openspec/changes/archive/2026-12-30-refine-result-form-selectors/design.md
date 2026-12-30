# Design

## Context

See `proposal.md` for motivation and `specs/results/result-form/spec.md` for the behavior
contract. The result form currently uses `FormListSingleSelectMenu` and `FormPagedPlayerMenu`,
which share `FormSingleSelectMenu`. That shared field renders a read-only `OutlinedTextField`
inside an `ExposedDropdownMenuBox` and places a `LazyColumn` in a Material 3 `DropdownMenu`.

Material 3 `1.5.0` sizes `DropdownMenu` content with `Modifier.width(IntrinsicSize.Max)`, and
`DropdownMenuPopup` also wraps its content column with `width(IntrinsicSize.Max)`. A
`LazyColumn` is a `SubcomposeLayout`, so asking it for intrinsic width throws
`IllegalStateException`. The current list menus also use fixed `560.dp` menu widths and a
trailing expand arrow, and the result screen's outer horizontal padding confines its
`HorizontalDivider`s to the padded content width.

`EditOrNewRuleScreen` and `RuleSection` already demonstrate the preferred full-width divider
pattern: padding belongs to content sections, not to the column that also hosts dividers. The
player paging stream and search query already live in `EditOrNewResultViewModel`; the screen
also passes `LazyPagingItems<Player>` to the form.

## Goals / Non-Goals

**Goals:**

- Remove the intrinsic-measurement crash for all result-form selectors.
- Use lazy lists where the option set can grow or is paged (players, rules) without forcing a
  lazy list into an intrinsic-measured menu.
- Keep selection, clear, search, duplicate exclusion, paging retry, and single-open-selector
  behavior consistent and testable.
- Make the Players section dividers span the full screen width while keeping field content
  aligned to the existing 560dp content edge.

**Non-Goals:**

- Changing result persistence, validation, winner derivation, or save enablement.
- Reworking the player filters sheet, settings controls, player form, or rule form selectors.
- Adding search to Surface, or adding a `None` row to any selector.
- Changing dependencies or app-wide Material theme setup.

## Decisions

### Use inline expressive dropdown for Surface and modal bottom sheets for Player/Rule

Surface has four fixed options and does not need lazy loading or search. It will use a
`DropdownMenuPopup` anchored below the field with expressive menu grouping and selectable items
(`DropdownMenuGroup`, `MenuDefaults`, `SelectableDropdownMenuItem` behind
`ExperimentalMaterial3ExpressiveApi`). Its popup content will be a non-lazy column, its width
will follow the field rather than a hard-coded `560.dp`, and it will not render the trailing
expand/collapse chevron. The field exposes a clear action while the menu is open.

Player and Rule can have many options and need lazy lists. They will trigger a
`ModalBottomSheet` from a read-only field instead of embedding a menu in the form layout. A
`ModalBottomSheet` measures its body normally, so a `LazyColumn` inside it does not receive
intrinsic-width queries. The sheet contains an auto-focused search field in its header, the
lazy option list below, and a clear-selection action in the header when a value is selected.
The read-only field has no trailing chevron.

Alternative considered: keep all three as `DropdownMenuPopup` menus and make lists non-lazy or
wrap the `LazyColumn` in a fixed-size container. Rejected: non-lazy lists are the wrong fit for
paged players or growing rule lists, and fixed-size wrappers work around the intrinsic query
rather than removing the need for it.

### Keep one open selector sheet and centralize its transient state

Sheet open/selection state is UI-only and stays in `EditOrNewResultScreen`, not in the
ViewModel. Only one selector sheet can be open at a time. Opening a sheet resets its search
query; selecting or dismissing closes the sheet, clears the query, hides the keyboard, and
returns focus cleanly. For Player, the query continues to flow through the existing
`PlayerSearchQueryChanged` event, which already drives the paged stream; Rule filtering remains
local to the sheet.

Clear-selection actions call the same nullable selection events already used by the form
(`SurfaceSelected(null)`, `RuleSelected(null)`, and `PlayerSelected(slot, null)`), then close
the sheet. Selection from a list closes the sheet without clearing the value. Paging load
errors keep the existing retry item inside the player sheet.

Alternative considered: keep open state inside each field component. Rejected because the
result screen must prevent multiple selector sheets from stacking and needs to reset player
search when a sheet closes.

### Split bounded list dropdown and searchable sheet components

The shared `FormSingleSelectMenu` becomes the inline anchored dropdown shell used by Surface
(no chevron, clear action while open, entries supplied by caller). Player and Rule move to
sheet-based components with a shared shell for the read-only trigger field and the modal sheet
chrome, while each owns its list content and search behavior. Existing shared components used
by other screens (`FormDropDownMenuWithSearch`, `FormMultiSelectDropDownMenuWithSearch`) remain
untouched.

### Full-width dividers by moving padding to sections

In `EditOrNewResultScreen`, remove the horizontal padding from the outer scrollable column.
Create per-section containers (matching `RuleSection`) that apply the 16dp horizontal padding
and `widthIn(max = 560.dp)` to fields and headings. Render `HorizontalDivider` directly in the
outer column with `fillMaxWidth()` so it spans the screen edge to edge. Keep existing field
alignment and max-width behavior unchanged.

## Risks / Trade-offs

- [Modal bottom sheet omits a visible field context while open] -> Show the slot/field name in
  the sheet header and keep the selected field value visible behind the sheet; search is
  clearly placed inside the sheet.
- [Player sheet search state can leak between slots] -> Reset query on every open, selection,
  and dismiss; continue routing through the existing ViewModel event and test both the open and
  close paths.
- [Sheet inset and keyboard handling can hide list content] -> Apply IME padding inside the
  sheet, constrain the list height/weight within the sheet, and reuse patterns already present
  in the project's modal sheets.
- [Moving padding can shift existing form field alignment] -> Apply the same content max width
  and horizontal padding to every section and verify layout through the existing screen
  contract/unit checks.
- [Shared selector changes could affect other screens] -> Keep Player/Rule-specific behavior in
  result-form components, leave unrelated `FormDropDownMenuWithSearch` callers unchanged, and
  run the full unit-test gate.

## Migration Plan

No data or API migration. Replace the result form's selector components and adjust screen
composition, then update unit tests for selector state and result-form behavior. Archive the
spec delta once verified.
