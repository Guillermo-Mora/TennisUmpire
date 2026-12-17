# Proposal

## Why

The `CardOptionsMenu` component renders a horizontal divider (`CardMenuItem.Divider`) as a separator between two separate `DropdownMenuGroup` surfaces. Each group gets its own `Surface` with rounded corners (16 dp) and elevation (Level 2). The divider sits in the gap between these two elevated panels, floating over the transparent popup background instead of appearing as an inset line inside a single cohesive panel. This looks broken — the divider appears to "float" in empty space rather than dividing items within one block.

This affects any menu that includes a divider: `RuleListCard`, `PlayerListCard`, and `PlayerTitleCard`. Menus without dividers (e.g., `RuleTitleCard`) already render correctly as a single panel.

## What Changes

- **`CardOptionsMenu`**: Render a single `DropdownMenuGroup` containing all sections instead of one group per section. Place the `HorizontalDivider` *inside* that group between sections, using `MenuDefaults.HorizontalDividerPadding` (12 dp horizontal / 2 dp vertical inset). Remove the inter-group `Spacer`/`GroupSpacing` logic.
- **Item shapes**: Calculate `MenuDefaults.itemShape(index, count)` over the flat list of all actions (not per-section) so only the first/last items get the standalone/middle/trailing shapes, keeping ripple/hover semantics consistent.
- **No new capabilities or requirement changes** — purely a visual/layout fix. The set of menu items, their actions, confirmations, and destructive styling remain identical.

## Capabilities

### New Capabilities

*(none — this is a visual fix with no new system behavior)*

### Modified Capabilities

*(none — existing menu behavior is unchanged; only the rendering structure changes)*

## Impact

**Affected files:**
- `app/src/main/java/com/guimor/tennisumpire/ui/designsystem/CardOptionsMenu.kt` — core change
- `app/src/main/java/com/guimor/tennisumpire/feature/rules/components/RuleListCard.kt` — consumer, no code change needed
- `app/src/main/java/com/guimor/tennisumpire/feature/players/components/PlayerListCard.kt` — consumer, no code change needed
- `app/src/main/java/com/guimor/tennisumpire/feature/players/components/PlayerTitleCard.kt` — consumer, no code change needed

**No API changes, no dependency updates, no database migrations, no breaking changes.** Unit tests should pass without modification (they test ViewModel/logic, not Compose rendering).