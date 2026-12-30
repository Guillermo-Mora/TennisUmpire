# Design

## Context

See `proposal.md` for motivation and `specs/results/result-form/spec.md` for the behavior
contract. The result form currently uses several unrelated controls: `FilterChipGroup` for
surface, a modal `FormPagedPlayerPicker` for players, `FormDropDownMenuWithSearch` with a leading
icon for rules, a centered duration pill, and a segmented row without supporting-text support for
the manual winner. The player paging stream and search debounce already live in
`EditOrNewResultViewModel`, so selection presentation can change without changing repository or
paging data sources. Existing shared components are also used by the player form, settings,
and the list filter sheets and must keep working there.

## Goals / Non-Goals

**Goals:**

- Use one interaction model for optional single-select form fields: open menu from the field,
  X while open clears the value and closes the menu, no `None` row.
- Keep paged player loading, search debounce, duplicate-player exclusion, and no-player-required
  validation intact.
- Provide reusable form menu and section-header pieces without breaking unrelated callers.
- Make alignment, required-state, and truncation consistent and testable.

**Non-Goals:**

- Changing persistence, matching, winner derivation, or save enablement rules.
- Changing the player list filters, player form, settings dropdown, or rule form behavior.
- Adding a score/result section or changing what happens after selecting a rule.
- Redesigning the duration wheel dialog or date picker dialog.

## Decisions

### Shared menu shell with list and paged content adapters

Create a shared form menu field in `ui/designsystem` that owns the anchored read-only text field,
expanded state, label/value presentation, trailing affordance, and the open-state X action. It
exposes two content adapters:

- a list-backed menu for surface and rule options, with an optional search field and caller
  filter; surface omits search.
- a paged menu for players, keeping `LazyPagingItems<Player>`, search query callbacks, exclusion
  filtering, selected highlighting, and the existing avatar/name row.

The X is the trailing action only while the menu is open. Activating it calls `onClear`, resets
any local search, and closes the menu. Selection closes the menu without clearing. No `None`
item is rendered. Search is local UI state; player search continues to flow through the existing
`PlayerSearchQueryChanged` event and is reset when the menu closes or a player is selected.

Alternative considered: extending `FormDropDownMenuWithSearch` in place. Rejected because it
already has `rowLabel`, `iconSpace`, `noneLabel`, and `required` behaviors relied on by other
screens; changing those defaults would create unrelated UI regressions.

### Clearable selection is an explicit selected-value event

Replace the result form's toggle-style surface event with a nullable selected-value update so
both menu selection and X clearing use the same path. Players and rules already accept nullable
selection events. The screen passes clearing callbacks that emit the appropriate null update;
the menu component remains generic and does not know domain models.

### Player labels stay in the fields; picker chrome is removed

Each player field keeps its `Player 1..4` label and shows the selected player's name as its value.
The embedded menu has no slot-title heading and no `None` row. In doubles, fields are grouped
under `Team 1` and `Team 2`; in singles, the two fields render without team headings. The
`FormPagedPlayerPicker` bottom-sheet composable becomes unused by this screen; if no other caller
remains, remove it and keep its pure exclusion helper in the design-system menu or result form
logic with its existing unit coverage adapted.

### Section header reused instead of duplicated

Move the colored, semibold section-header treatment into `ui/designsystem` and use it for the
Players section. The rule form's existing `SectionHeaderText` can delegate to it so there is one
style definition. The Players section is wrapped between full-width `HorizontalDivider`s, matching
the rule-form section rhythm.

### Winner required and error state comes from the form control

Extend the single-choice segmented row used by the winner with supporting-text presentation:
required hint when the field is required and has no error, otherwise the validation error. This
mirrors how `FormDateField` displays `* Required` and errors through its supporting text. The
manual winner is marked required only when no rule is selected; with a rule selected, the
guidance text replaces the control and no required hint is shown.

Winner option labels become single-line with ellipsis. The segmented row gives its options a
shared available width so a long player or team name cannot push the control past the form width
or clip without an ellipsis. Changes are opt-in wherever existing segmented-row callers should
keep their current sizing.

### Layout corrections stay local to field composition

- Set the duration field's horizontal alignment to start rather than center, without changing the
  pill size or dialog.
- Ensure the new surface, rule, and players field containers have no extra horizontal padding and
  the rule field has no leading icon slot or spacer.
- Keep the Date field's leading icon behavior unchanged; only remove extra indentation from the
  migrated result fields and section labels.

### Copy change is a resource update

Change the creation action string to `Add result` and `Añadir resultado`; edit mode continues to
use the existing save-changes string. No new UI copy is hardcoded.

## Risks / Trade-offs

- [Paged content inside a popup may not trigger additional loads reliably] -> Use the existing
  paged list access pattern, keep a bounded menu height, call the paging retry path on load error,
  and verify the menu still composes and disposes search state correctly.
- [Extending shared segmented rows can change rule-form layout] -> Make equal-width/ellipsis and
  supporting-text behavior opt-in or preserve existing defaults, then run the full unit-test gate.
- [Removing the bottom-sheet player picker may leave dead code and tests] -> Check all callers;
  remove only the unused picker UI and retain/re-home the exclusion logic with its tests.
- [Clear action can be mistaken for dismissing without changing the value] -> Expose the X only
  while open, use an accessible clear label that names the field, and add scenarios/tests for
  clearing surface, rule, and player slots.
- [Existing specs and tests still describe chip toggling and `None` choices] -> Update the
  result-form delta spec and adjust/add unit tests in the same apply change.

## Migration Plan

No persisted data or navigation changes are needed, so there is no data migration or rollback
path beyond reverting the code and spec change. Implement the shared controls first, migrate the
result form, update strings and tests, then run `./gradlew :app:testDebugUnitTest` as the gate.
