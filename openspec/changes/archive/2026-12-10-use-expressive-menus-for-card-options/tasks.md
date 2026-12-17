# Tasks

## 1. Shared card options menu

- [x] 1.1 Create `CardOptionsMenu` in `ui/designsystem` using `DropdownMenuPopup`, one
  `DropdownMenuGroup`, expressive `DropdownMenuItem`s with leading icons, `MenuDefaults.itemShape`
  shapes, a divider before Delete, and error-colored Delete. Keep `expanded` and
  `showConfirmationDialog` local. Verify with `./gradlew :app:compileDebugKotlin`.
- [x] 1.2 Add the `CardMenuDetails` descriptor (label resource, icon, details callback) and wire
  it into `CardOptionsMenu` as the optional first item. Verify the component compiles with
  `./gradlew :app:compileDebugKotlin`.
- [x] 1.3 Wrap the caller's button slot and the popup in a tight `Box` and expose a `modifier` on
  the outer slot so the menu anchors to the options icon. Verify with
  `./gradlew :app:compileDebugKotlin`.

## 2. Player cards

- [x] 2.1 Update `PlayerListCard` to use `CardOptionsMenu`, pass `Modifier.weight(1f)` to it, and
  remove the in-sheet preview content. Verify `./gradlew :app:compileDebugKotlin` succeeds.
- [x] 2.2 Remove `interactiveMode` and the unused `modifier` parameter from `PlayerListCard` and
  simplify the actions row. Verify with `./gradlew :app:compileDebugKotlin`.
- [x] 2.3 Update `PlayerTitleCard` to use `CardOptionsMenu` without a details item and keep the
  existing edit/delete guard. Verify with `./gradlew :app:compileDebugKotlin`.

## 3. Rule cards

- [x] 3.1 Update `RuleListCard` to use `CardOptionsMenu`, pass `Modifier.weight(1f)` to it, and
  remove the in-sheet preview content. Verify `./gradlew :app:compileDebugKotlin` succeeds.
- [x] 3.2 Remove `interactiveMode` and the unused `modifier` parameter from `RuleListCard` and
  simplify the actions row. Verify with `./gradlew :app:compileDebugKotlin`.
- [x] 3.3 Update `RuleTitleCard` to use `CardOptionsMenu` without a details item and keep the
  existing edit/delete guard. Verify with `./gradlew :app:compileDebugKotlin`.

## 4. Remove the old sheet and dead code

- [x] 4.1 Delete `ui/designsystem/CardBottomSheet.kt`, including `CardBottomSheet` and
  `CardBottomSheetButton`, after the four consumers no longer reference it. Verify with
  `rg "CardBottomSheet|CardBottomSheetButton|DetailsSection" app/src` returning no matches.
- [x] 4.2 Delete `app/src/debug/.../ui/designsystem/CardBottomSheetPreview.kt` and any imports
  left unused by the migration. Verify with `./gradlew :app:assembleDebug`.
- [x] 4.3 Confirm no new strings, dependencies, theme changes, or ViewModel/event changes were
  introduced. Verify against the diff and `git status`.

## 5. Integration verification

- [x] 5.1 Run `./gradlew :app:testDebugUnitTest` and confirm the suite passes.
- [x] 5.2 Run `./gradlew :app:assembleDebug` and confirm the debug build succeeds, including the
  debug source set.
- [x] 5.3 Run `openspec validate "use-expressive-menus-for-card-options" --strict` and confirm the
  change validates.
