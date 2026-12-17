# Tasks

## 1. Persist the system marker

- [x] 1.1 Add `@ColumnInfo(defaultValue = "0") val isSystem: Boolean = false` to `Rule` and verify the project compiles with `./gradlew :app:assembleDebug`.
- [x] 1.2 Set `isSystem = true` on every entry in `DefaultRules.all` and add a `DefaultRulesTest` assertion that every default is a system rule; verify with `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.data.local.rule.DefaultRulesTest"`.
- [x] 1.3 Bump `AppDatabase` to `version = 4` without adding a migration, run `./gradlew :app:assembleDebug`, and verify `app/roomSchemas/com.guimor.tennisumpire.data.local.AppDatabase/4.json` exists and contains the `isSystem` column while `3.json` is unchanged.
- [x] 1.4 Update `docs/agents/data.md` to state the current schema version and that this dev-stage change requires a reinstall instead of a migration; verify the file no longer claims version 2.

## 2. Keep the form from producing system rules

- [x] 2.1 Make `EditOrNewRuleViewModel.buildRule()` explicitly save `isSystem = false` (with a short comment) and add tests asserting that creating a rule, editing a system rule, and saving a duplicate of a system rule all persist `isSystem = false`; verify with `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.feature.rules.form.EditOrNewRuleViewModelTest"`.
- [x] 2.2 Update `RuleBuilder` if needed so test fixtures default to `isSystem = false`, and verify the existing rules test package still passes with `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.feature.rules.*"`.

## 3. Make the shared options menu data-driven

- [x] 3.1 Add `CardMenuItem.Action` (`text`, `icon`, `onClick`, `isDestructive`, optional `confirmation`), `CardMenuItem.Divider`, and `CardMenuConfirmation` (`title`, `body`, `confirmText`, `titleArgs`) to `CardOptionsMenu`; verify the file compiles with `./gradlew :app:assembleDebug`.
- [x] 3.2 Rewrite `CardOptionsMenu` to take `items: List<CardMenuItem>` and render nothing when the list is empty; split the list into sections at `Divider`, shape each section with `MenuDefaults.groupShape` and each action with `MenuDefaults.itemShape(index, section.size)`, apply destructive colors from `isDestructive`, and show the confirmation dialog before running an action that declares one; verify with `./gradlew :app:assembleDebug`.
- [x] 3.3 Remove `CardMenuDetails` and update `PlayerListCard` and `PlayerTitleCard` to build their item lists (Profile, Edit, Duplicate, Divider, Delete for list; Edit, Duplicate, Divider, Delete for title), deriving `hasMenu` from the list being non-empty; verify with `./gradlew :app:assembleDebug` and confirm no `CardMenuDetails` reference remains with `rg CardMenuDetails app/src`.

## 4. Apply system rules to rule cards

- [x] 4.1 Add `RuleCardMenuAction` and the pure `ruleCardMenuActions(isSystem, includeDetails)` policy for rule cards, plus a JVM test covering regular/system × list/title; verify with `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.feature.rules.components.RuleCardMenuPolicyTest"`.
- [x] 4.2 Update `RuleListCard` to build its `CardMenuItem` list from the policy (Details, Edit, Duplicate, Divider, Delete for regular; Details, Duplicate for system) and to show the 16dp lock icon before the name when `rule.isSystem`; verify with `./gradlew :app:assembleDebug`.
- [x] 4.3 Update `RuleTitleCard` to accept `isSystem`, build its menu from the policy (Edit, Duplicate, Divider, Delete for regular; Duplicate for system), derive `hasMenu` from the non-empty list, and show the leading lock; update its previews to cover a system rule and verify with `./gradlew :app:assembleDebug`.
- [x] 4.4 Pass `uiState.rule?.isSystem == true` from `RuleDetailsScreen` into `RuleTitleCard` and confirm the rules list already passes whole `Rule` objects to `RuleListCard`; verify with `./gradlew :app:assembleDebug`.
- [x] 4.5 Add the system-rule content description string to `values/strings.xml` and `values-es/strings.xml` and verify no hardcoded user-facing text remains in the touched cards.

## 5. Integration checks

- [x] 5.1 Run `./gradlew :app:testDebugUnitTest` and confirm the whole JVM suite passes.
- [x] 5.2 Run `./gradlew :app:assembleDebug` and confirm the debug build compiles with the new Room schema and menu API.
- [x] 5.3 Review the diff for leftovers (`CardMenuDetails`, unused imports, the unused `visibility` icons left untouched on purpose) and confirm `git status` shows only intended files.

## Workflow follow-up

- Archive the change after review and after the reinstall/seed verification on the development device is accepted.
