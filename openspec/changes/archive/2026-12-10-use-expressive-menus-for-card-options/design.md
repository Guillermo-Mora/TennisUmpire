# Design

## Context

See `proposal.md` — Why. The option surface is currently the shared `CardBottomSheet`, a
`ModalBottomSheet` owned by `ui/designsystem` and used by four card composables:
`PlayerListCard`, `PlayerTitleCard`, `RuleListCard`, and `RuleTitleCard`. It renders an optional
card preview, three action buttons, and the delete confirmation dialog.

Material 3 `1.5.0` already ships the Expressive menu APIs, so no dependency or theme change is
needed. Two API details shape the implementation:

- `DropdownMenuPopup` is a `Popup` plus a `Column`; it does not draw a menu surface.
  `DropdownMenuGroup` provides the shape, container color, and content padding.
- The expressive `DropdownMenuItem` overload requires an explicit `shape`. The convenience
  helper `MenuDefaults.itemShape(index, count)` returns the correct leading/middle/trailing
  shapes.
- The popup anchors to its parent layout node. The button and popup must share a tight `Box`,
  otherwise the menu anchors to the whole actions row instead of the options icon.

## Goals / Non-Goals

**Goals:**

- One reusable anchored options menu for the four cards.
- Preserve the existing actions, icons, labels, callbacks, and delete confirmation.
- Keep the favourite toggle on the card itself.
- Remove the sheet, the in-sheet preview, and code that becomes unused.

**Non-Goals:**

- Changing the player/rule filter bottom sheets.
- Changing events, ViewModels, navigation, delete/edit semantics, or string resources.
- Changing dependencies, Material theme, or typography.
- Adding automated UI tests or manual screen validation.

## Decisions

### Use `DropdownMenuPopup` with a single `DropdownMenuGroup`

The menu is a `DropdownMenuPopup` containing one `DropdownMenuGroup`, which supplies the visible
menu surface. The group contains the action items, a `HorizontalDivider`, and the delete item.

Alternatives considered:

- Classic `DropdownMenu`: simpler and draws its own container, but it is the legacy menu
  component and does not fulfill the Expressive-menu requirement.
- Multiple groups separated by `GroupSpacing`: the user explicitly asked for a divider, and the
  action set is small enough for one group.

Not used from the Expressive sample: group labels, supporting text, trailing icons, checkable
items, vibrant colors, shared interaction sources, `ButtonGroup`, and group spacing.

### Shape every item with `MenuDefaults.itemShape(index, count).shape`

The expressive `DropdownMenuItem` has no default shape. Each item uses
`MenuDefaults.itemShape(index, count).shape` so the first item has a leading shape, middle items
have the middle shape, and the delete item has the trailing shape.

Alternative considered: `MenuDefaults.standaloneItemShape` for every item. It is simpler but
gives each row independent rounded corners instead of a coherent group, which is further from
the intended Expressive menu.

### Order: Details/Profile → Edit → divider → Delete

Details/Profile is first when present, followed by Edit, a `HorizontalDivider` using
`MenuDefaults.HorizontalDividerPadding`, and Delete last. Delete uses
`MenuDefaults.itemColors(textColor = error, leadingIconColor = error)`.

The divider is inside the same group. Delete is included in the item count used for shapes, so it
keeps the trailing shape.

### Keep the delete confirmation in the shared component

`CardOptionsMenu` owns `expanded` and `showConfirmationDialog` with `rememberSaveable`. Selecting
Delete sets `expanded = false` and `showConfirmationDialog = true`; only the dialog's confirm
button invokes `onClickDelete`. This preserves the current user flow and keeps the four call sites
unchanged apart from the component name.

Alternative considered: move the dialog to each screen. It would duplicate state and strings
across four consumers without changing behavior.

### Anchor the popup to the options icon with a tight `Box`

`CardOptionsMenu` receives a `modifier` applied to an outer `Box` that occupies the same weighted
slot as the current icon button. Inside it, a wrap-content `Box` contains the caller's button slot
and the `DropdownMenuPopup`, so the popup anchors to the icon rather than the whole actions row.

Call sites move the existing `Modifier.weight(1f)` from the `IconButton` to `CardOptionsMenu`.

### Rename the shared component and remove dead code

- `CardBottomSheet.kt` becomes `CardOptionsMenu.kt`; `CardBottomSheet` becomes `CardOptionsMenu`.
- `CardBottomSheetButton` is deleted; it is only used by the sheet layout.
- `DetailsSection` becomes `CardMenuDetails` to reflect that it is now a menu item descriptor.
- The `content` preview parameter is removed.
- `interactiveMode` is removed from `PlayerListCard` and `RuleListCard`; the removed preview was
  its only non-default consumer.
- The `modifier` parameter is removed from those two list cards because no caller passes it.
- `app/src/debug/.../CardBottomSheetPreview.kt` is deleted; it only existed to preview the sheet.

## Risks / Trade-offs

- **Loss of the in-sheet card preview** → The menu is anchored to the card's own options icon, so
  the action still visibly belongs to that card; no preview is required for context.
- **Popup placement at screen edges or inside the top app bar** → The tight anchor `Box` and
  `MenuAnchorPosition.Below` let the framework fall back to alternative positions. The component
  does not hard-code window offsets.
- **Menu closing while the confirmation dialog appears** → Both state changes happen in the same
  Delete click; the menu's exit animation and the dialog window are independent.
- **Title cards currently assume both callbacks are non-null** (`hasEditOrDelete` plus `!!`) →
  Keep that existing guard; this change does not alter callback nullability.
- **No UI test coverage for the new menu** → The existing unit-test gate does not exercise
  Compose UI. Verification is limited to the project's automated commands; no manual screen
  testing is part of this change.

## Migration Plan

1. Add `CardOptionsMenu` and its previews/build support.
2. Migrate the four card composables and move the weight modifier to the new component.
3. Delete `CardBottomSheet`, its preview, `CardBottomSheetButton`, and the unused parameters.
4. Run `./gradlew :app:testDebugUnitTest` and `./gradlew :app:assembleDebug`.

Rollback is a source revert; there is no data or schema impact.

## Open Questions

None.
