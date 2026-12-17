# Design

## Context

See `proposal.md` — the problem is that `CardOptionsMenu` creates one `DropdownMenuGroup` per section, and each group renders as an independent `Surface` with its own rounded corners and elevation. The `HorizontalDivider` between sections floats in the gap between these surfaces over the transparent popup background.

Current structure in `CardOptionsMenu`:
```kotlin
sections.forEachIndexed { sectionIndex, section ->
    if (sectionIndex > 0) HorizontalDivider(...)
    DropdownMenuGroup(shapes = MenuDefaults.groupShape(0, 1)) { ... }
}
```

Material 3 Expressive's `DropdownMenuPopup` has **no background** — the visual container is the `DropdownMenuGroup` itself. The official `GroupedMenuSample` places dividers *inside* a group (under a label) and uses `Spacer(Modifier.height(MenuDefaults.GroupSpacing))` between groups.

## Goals / Non-Goals

**Goals:**
- Single visual panel: one `DropdownMenuGroup` wrapping all sections, using the existing standalone group shape (16 dp corners, Level 2 elevation) so it matches menus without dividers (e.g., `RuleTitleCard`).
- Divider rendered *inside* the group with `MenuDefaults.HorizontalDividerPadding` (12 dp horizontal / 2 dp vertical), per the token's intended use.
- Item shapes calculated over the flat action list so only the true first/last items get leading/trailing/standalone shapes; the destructive item (typically last) aligns with the group's bottom corners.
- Zero behavior change: same items, same order, same confirmations, same destructive styling.

**Non-Goals:**
- Changing the menu's color tokens, elevation, or corner radii.
- Adding extra vertical spacing around the divider beyond the token's 2 dp.
- Modifying `CardMenuItem`, `CardMenuConfirmation`, or consumer cards (`RuleListCard`, etc.).
- Writing UI tests (project has no Compose screenshot/rendering test infrastructure).

## Decisions

### 1. Single `DropdownMenuGroup` for all sections

**Rationale:** The group *is* the visual panel in Material 3 Expressive. Multiple groups = multiple panels = floating divider. One group = one panel = divider inset inside it.

**Alternative considered:** Wrap the popup's `Column` in a `Surface` and keep multiple groups. Rejected — groups would still have their own rounded corners and shadows inside that surface, showing seams. Also fights the framework's intended structure.

### 2. Divider inside the group with `MenuDefaults.HorizontalDividerPadding`

**Rationale:** The token's KDoc: "The default padding for a HorizontalDivider used in a menu group. Use this padding value in a HorizontalDivider's padding modifier." It produces the correct inset (12 dp from left/right edge of the group's content area) and 2 dp vertical rhythm matching `DropdownMenuGroupVerticalPadding`.

**Alternative considered:** Custom padding (e.g., 16 dp horizontal, 8 dp vertical). Rejected — diverges from the design system, creates maintenance drift.

### 3. Flat item shape calculation (`itemShape(flatIndex, actions.size)`)

**Rationale:** With one group, the framework evaluates shapes per-item within that group. Per-section shapes would make the first item of the second section a "leading" item (rounded top corners) even though it sits mid-panel, and the destructive item would get "standalone" shape (12 dp all corners) instead of hugging the group's bottom. Flat calculation preserves the intended visual hierarchy: only the absolute first/last items get special corners.

**Alternative considered:** Keep per-section shapes. Rejected — creates visible corner-radius jumps mid-panel on hover/press ripple.

### 4. No `Spacer(GroupSpacing)` between sections

**Rationale:** `GroupSpacing` (2 dp) is the gap between *independent* groups. With a single group there is no inter-group gap — the divider *is* the separator.

## Risks / Trade-offs

| Risk | Mitigation |
|------|------------|
| Flat shape calculation changes ripple shape for middle items in long menus | Acceptable — ripple is subtle; correctness > preserving a quirk. If a specific menu needs different shaping, caller can omit the divider and use two menus. |
| Divider inset (12 dp) may look tight on very wide menus | Token is system-standard; matches `DropdownMenuItem` horizontal padding. Can be revisited if a real case surfaces. |
| Existing unit tests might break if they inspect Compose tree structure | Project tests are ViewModel/logic only (`testDebugUnitTest` runs JVM tests). No Compose rendering tests exist. |
| `splitSections()` logic unchanged — assumes callers won't produce leading/trailing/duplicate dividers | Current callers (`RuleListCard`, `PlayerListCard`, `PlayerTitleCard`) add divider only before the last destructive action. Logic already guards against empty sections. Safe. |

## Migration Plan

1. Edit `CardOptionsMenu.kt` — single group, flat shapes, divider inside.
2. Run `./gradlew :app:testDebugUnitTest` — should pass unchanged.
3. Visual verification via preview (desktop/device) — confirm single panel, divider inset, destructive item hugs bottom corners.
4. No rollback needed beyond git revert; change is isolated to one composable.