# Tasks

## 1. Schema and seeding

- [x] 1.1 Remove the unique indices: `Player` drops its `indices` block, `Rule` keeps `Index(value = ["name"])` without `unique`, and bump `AppDatabase.version` to 5. Verify by running `./gradlew :app:assembleDebug` and checking `app/roomSchemas/com.guimor.tennisumpire.data.local.AppDatabase/5.json`: no player index and a non-unique rule name index.
- [x] 1.2 Make seeding deduplicate explicitly: add `RuleDao.getRuleNames(excludeUid)` (`SELECT name FROM rule WHERE uid != :excludeUid`), filter existing names with exact equality inside `RuleRepositoryImpl.insertRules` (return `Success` when nothing remains), drop `OnConflictStrategy.IGNORE` from `RuleDao.insertRules`, and update the `RuleDao` and `DefaultRules` KDocs. Rewrite `RuleDaoInsertRulesTest` as `RuleRepositoryInsertRulesTest` using `RuleRepositoryImpl` over the in-memory Room database; verify `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.data.local.rule.RuleRepositoryInsertRulesTest"` passes both the repeated-batch and existing-rule cases.
- [x] 1.3 Update `docs/agents/data.md`: schema version 5 with no 4→5 migration, no unique indices, duplicate confirmation handled in the form layer, explicit seed dedupe, and `AlreadyExists` removed. Verify the document matches the code and has no stale unique-index wording.

## 2. Duplicate-name lookup and error cleanup

- [x] 2.1 Add player duplicate lookup: `PlayerDao.getPlayerNames(excludeUid)` projection (`first_name`, `last_name`), `PlayerRepository.existsPlayerWithName(firstName, lastName, excludeUid)` comparing each field with `trim()` + `equals(ignoreCase = true)` in `PlayerRepositoryImpl`, and the same in `FakePlayerRepository`. Add a Robolectric repository test against in-memory Room covering case-insensitive per-field matching, accented characters ("Álvaro"/"álvaro"), field separation ("Guillermo Mora"+"Mortes" vs "Guillermo"+"Mora Mortes"), and self-exclusion; verify it with `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.data.local.player.PlayerRepositoryDuplicateNameTest"`.
- [x] 2.2 Add rule duplicate lookup: `RuleRepository.existsRuleWithName(name, excludeUid)` in `RuleRepositoryImpl` using `getRuleNames(excludeUid)` with trimmed `equals(ignoreCase = true)`, and the same in `FakeRuleRepository`. Add the matching Robolectric repository test covering case-insensitive and accented matches plus self-exclusion; verify with `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.data.local.rule.RuleRepositoryDuplicateNameTest"`.
- [x] 2.3 Remove the constraint plumbing: delete `OperationError.AlreadyExists`, the `SQLiteConstraintException` try/catch in both repository implementations, the `AlreadyExists` branch from `OperationMessages.error`, and `player_already_exists` / `rule_already_exists` from both `strings.xml` files. Update `OperationMessagesTest`, `FakeRepositoriesTest`, and the repository-failure tests in both form ViewModel tests to use `OperationError.Unexpected` and expect `R.string.unexpected_error`; verify with `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.ui.message.OperationMessagesTest" --tests "com.guimor.tennisumpire.testing.fakes.FakeRepositoriesTest"` and a grep confirming no `AlreadyExists` or old string keys remain.

## 3. Shared dialog and copy

- [x] 3.1 Add `duplicate_name_title`, `duplicate_player_name_body`, and `duplicate_rule_name_body` to `values/strings.xml` and `values-es/strings.xml` with the agreed copy (reuse existing `cancel`), and confirm the resource merge with `./gradlew :app:assembleDebug`.
- [x] 3.2 Add `DuplicateNameDialog(title, body, confirmLabel, onDismiss, onConfirm)` to `ui/designsystem/ConfirmationDialog.kt` built on `ConfirmationDialog` with `icon = null` and two `TextButton`s (cancel left, confirm right). Verify the module compiles with `./gradlew :app:assembleDebug`.

## 4. Player form

- [x] 4.1 Extend `EditOrNewPlayerUiState` with `isSaving` and `showDuplicateNameDialog`, add `OnDuplicateNameDialogDismissed` / `OnDuplicateNameDialogConfirmed` to `PlayerFormEvent`, and implement the save flow in `EditOrNewPlayerViewModel`: re-entry guard, validate, set `isSaving`, check `existsPlayerWithName(firstName, lastName, excludeUid = playerUid ?: 0)` before photo persistence, show the dialog on match, persist without re-checking on confirm, reset `isSaving` on dialog/failure/unexpected error, and keep it set on success. Add ViewModel tests (duplicate opens dialog and inserts nothing, cancel saves nothing, confirm saves and navigates, edit excludes itself, case-insensitive match, rapid double save and double confirm create one player, failure re-enables saving) and verify with `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.feature.players.form.EditOrNewPlayerViewModelTest"`.
- [x] 4.2 Render `DuplicateNameDialog` in `EditOrNewPlayerScreen` when `uiState.showDuplicateNameDialog` is true, with title/body from resources, confirm label mirroring the bottom button (`create_player`/`save_changes`) and cancel/dismiss mapped to the new events, and set `enabled = !uiState.isSaving` on the bottom save button. Verify with `./gradlew :app:assembleDebug` and `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.feature.players.form.EditOrNewPlayerViewModelTest"`.

## 5. Rule form

- [x] 5.1 Extend `EditOrNewRuleUiState` with `isSaving` and `showDuplicateNameDialog`, add `OnDuplicateNameDialogDismissed` / `OnDuplicateNameDialogConfirmed` to `RuleFormEvent`, and implement the save flow in `EditOrNewRuleViewModel`: re-entry guard, validate, set `isSaving`, check `existsRuleWithName(name, excludeUid = ruleUid ?: 0)`, show the dialog on match, persist without re-checking on confirm, reset `isSaving` on dialog/failure/unexpected error, and keep it set on success. Add ViewModel tests (duplicate opens dialog and inserts nothing, cancel saves nothing, confirm saves and navigates, edit excludes itself, case-insensitive match, rapid double save and double confirm create one rule, failure re-enables saving) and verify with `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.feature.rules.form.EditOrNewRuleViewModelTest"`.
- [x] 5.2 Render `DuplicateNameDialog` in `EditOrNewRuleScreen` when `uiState.showDuplicateNameDialog` is true, with title/body from resources, confirm label mirroring the bottom button (`rule_create`/`save_changes`) and cancel/dismiss mapped to the new events, and set `enabled = !uiState.isSaving` on the bottom save button. Verify with `./gradlew :app:assembleDebug` and `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.feature.rules.form.EditOrNewRuleViewModelTest"`.

## 6. Integration verification

- [x] 6.1 Run the full gate `./gradlew :app:testDebugUnitTest` and confirm all tests pass, then run `./gradlew :app:assembleDebug` and confirm the build succeeds.
- [x] 6.2 Run `openspec validate duplicate-name-confirmation --strict` and confirm the change is valid with no warnings.

## Workflow follow-up

- Implement the change with `/opsx-apply`.
- Archive the change after implementation and verification are complete.
