# Proposal

## Why

Player and rule cards currently open a modal bottom sheet to expose their actions. The sheet
duplicates the card as a preview, hides the surrounding context, and is heavier than the small
set of actions it contains (details/profile, edit, delete). Material 3 Expressive dropdown menus
anchor the actions to the control the user pressed and match the rest of the app's Material 3
surface language.

## What Changes

- Replace the shared `CardBottomSheet` with a shared `CardOptionsMenu` built on
  `DropdownMenuPopup`, a single `DropdownMenuGroup`, and expressive `DropdownMenuItem`s with
  leading icons.
- Update the four consumers: player list card, player title card, rule list card, and rule title
  card.
- Menu contents:
  - List cards: Details/Profile, Edit, divider, Delete.
  - Title cards: Edit, divider, Delete.
  - Delete is always the last item, separated by a divider, and uses the error color.
- Keep the existing delete confirmation dialog before invoking deletion.
- Remove the card preview that lived inside the sheet, including its duplicate favourite control.
  The favourite toggle stays on the card row/title card and is not part of the menu.
- Remove code that becomes unused: the sheet-only component and helpers, the `interactiveMode`
  parameter on the list cards, and the sheet debug preview.
- No changes to events, ViewModels, navigation, string resources, dependencies, or theme.

## Capabilities

### New Capabilities

- `card-action-menus`: anchored option menus for player and rule cards, including their actions,
  destructive-delete confirmation, and the placement of the favourite toggle.

### Modified Capabilities

None.

## Impact

- `app/src/main/java/com/guimor/tennisumpire/ui/designsystem/CardBottomSheet.kt` is replaced by a
  `CardOptionsMenu` component.
- `PlayerListCard`, `PlayerTitleCard`, `RuleListCard`, and `RuleTitleCard` are updated.
- `app/src/debug/java/com/guimor/tennisumpire/ui/designsystem/CardBottomSheetPreview.kt` is
  removed.
- No database, domain, navigation, or dependency changes.
