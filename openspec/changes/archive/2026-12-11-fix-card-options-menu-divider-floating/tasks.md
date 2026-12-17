# Tasks

## 1. Implementation

- [x] 1.1 Refactor `CardOptionsMenu.kt` to render a single `DropdownMenuGroup` containing all sections, with `HorizontalDivider` inside the group using `MenuDefaults.HorizontalDividerPadding`. Compute item shapes over the flat action list (`itemShape(flatIndex, actions.size)`). Verify the file compiles.

- [x] 1.2 Run `./gradlew :app:testDebugUnitTest` — all unit tests pass (no test changes expected).

## 2. Verification

- [ ] 2.1 Preview `RuleListCard` (has divider) in Android Studio / Compose Preview — confirm single panel, divider inset 12 dp from edges, destructive "Delete" item sits at bottom with panel's rounded corners.

- [ ] 2.2 Preview `PlayerListCard` and `PlayerTitleCard` (have divider) — same visual check.

- [ ] 2.3 Preview `RuleTitleCard` (no divider) — confirm unchanged appearance (regression check).

- [x] 2.4 Run `./gradlew :app:assembleDebug` — debug build succeeds.

## Workflow follow-up

- Archive the change after the project's review requirements are satisfied.
- Verify the archived result.