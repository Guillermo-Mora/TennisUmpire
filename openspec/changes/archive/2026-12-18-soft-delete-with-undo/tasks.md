# Tasks

## 1. Data model and Room schema

- [x] 1.1 Add `@ColumnInfo(name = "is_deleted", defaultValue = "0") val isDeleted: Boolean = false` to `Player` and `Rule`, preserving existing column names and defaults; verify both entities compile and no existing constructor call needs changes because the property has a default.
- [x] 1.2 Bump `AppDatabase` to `version = 6`, run `./gradlew :app:assembleDebug` (expecting the documented AGP 37.1 warning), confirm `app/roomSchemas/com.guimor.tennisumpire.data.local.AppDatabase/6.json` is generated, and update the schema version reference in `docs/agents/data.md` to 6.
- [x] 1.3 Add `withIsDeleted(value: Boolean)` to `PlayerBuilder` and `RuleBuilder`; verify with `./gradlew :app:compileDebugUnitTestKotlin`.

## 2. DAOs and repositories

- [x] 2.1 Update `PlayerDao`: filter `is_deleted = 0` in `getAllPlayers`, `getPlayerNames` and `getPlayerFlow`; keep `getPlayer` unfiltered; replace `deletePlayer` with conditional `softDeletePlayer` (active→deleted) and add `restorePlayer` (deleted→active) and `purgeDeletedPlayers`, all updates/deletes returning affected row counts; verify with `./gradlew :app:compileDebugKotlin`.
- [x] 2.2 Apply the same changes to `RuleDao`: filter `getAllRules`, `getRuleNames` and `getRuleFlow`; keep `getRule` unfiltered; add conditional `softDeleteRule`, `restoreRule` and `purgeDeletedRules`; verify with `./gradlew :app:compileDebugKotlin`.
- [x] 2.3 Update `PlayerRepository` and `PlayerRepositoryImpl`: `deletePlayer` calls `softDeletePlayer`; add `restorePlayer(uid): MutationResult` and `purgeDeletedPlayers(): Int`; map zero affected rows to `OperationError.NotFound`; keep `existsPlayerWithName` behavior unchanged since the names query filters deleted rows; verify compile.
- [x] 2.4 Update `RuleRepository` and `RuleRepositoryImpl`: `deleteRule` calls `softDeleteRule`; add `restoreRule(uid): MutationResult` and `purgeDeletedRules(): Int`; map zero affected rows to `OperationError.NotFound`; keep `existsRuleWithName` and `insertRules` deduplication operating on active names through the filtered query; verify compile.
- [x] 2.5 Add `PlayerRepositorySoftDeleteTest` and `RuleRepositorySoftDeleteTest` (Robolectric in-memory Room, matching existing duplicate-name tests) covering: soft delete hides from list and flow while row remains stored, restore makes it visible again, purge removes only deleted rows, name check ignores deleted records while still detecting active duplicates, and delete/restore on missing or wrong-state rows return `NotFound`; extend `PlayerRepositoryDuplicateNameTest` and `RuleRepositoryDuplicateNameTest` with the deleted-name case; verify all four tests pass with `./gradlew :app:testDebugUnitTest --tests "*SoftDeleteTest" --tests "*DuplicateNameTest"`.
- [x] 2.6 Update `docs/agents/data.md` to describe soft delete, active-only filtering including detail flows and name checks, restore/purge operations, and startup purge; verify the document matches the implemented queries and repository signatures.

## 3. Debug fakes

- [x] 3.1 Update `FakePlayerRepository`: store all rows, keep `players` returning only active rows, add `allPlayers`, implement active filtering for list/flow/name checks, soft delete, restore, purge, and queue/record restore results; verify existing player ViewModel tests still pass with `./gradlew :app:testDebugUnitTest --tests "*Player*ViewModelTest"`.
- [x] 3.2 Update `FakeRuleRepository`: store all rows, keep `rules` returning only active rows, add `allRules`, implement active filtering for list/flow/name checks and `insertRules` deduplication, soft delete, restore, purge, and queued restore results; verify existing rule ViewModel tests still pass with `./gradlew :app:testDebugUnitTest --tests "*Rule*ViewModelTest"`.

## 4. Messages and undo handler

- [x] 4.1 Add `UiMessageAction` (with localized `label: UiText`) and `UndoDelete(entityType, uid)` in `ui/message`; add `action: UiMessageAction? = null` to `UiMessage`; add `undo` and `restore_failed` strings to `values/strings.xml` and `values-es/strings.xml`; verify compile.
- [x] 4.2 Update `OperationMessages`: add `deleted(entityType, name, uid)` that builds the existing deleted success text with `UndoDelete`, remove `DELETED` from the action-free `success` path, and keep create/update messages unchanged; add/extend a unit test asserting delete messages carry `UndoDelete(PLAYER/RULE, uid)` and create/update messages carry no action; verify with `./gradlew :app:testDebugUnitTest --tests "*OperationMessages*"`.
- [x] 4.3 Create data-only `SoftDeleteManager` in `data/local` with `restorePlayer`, `restoreRule` and `purgeAll` (purges both tables, rethrows `CancellationException`, logs per-table failures without throwing), provide it from `AppModule`; add `SoftDeleteManagerTest` using fakes covering player/rule restore success and failure, purge of both tables, and ongoing purge of the second table when one fails; verify with `./gradlew :app:testDebugUnitTest --tests "*SoftDeleteManagerTest"`.
- [x] 4.4 Create `UndoDeleteHandler` in `ui/message`, taking `SoftDeleteManager`, `UiMessageManager` and the `@ApplicationScope` `CoroutineScope`: `undo(UndoDelete)` restores the matching entity in the app scope and publishes a generic `restore_failed` error `UiMessage` on `Failure` or exception; expose the handler through `AppDependenciesEntryPoint`; add `UndoDeleteHandlerTest` covering player undo, rule undo, failure message, and that work runs in the injected scope; verify with `./gradlew :app:testDebugUnitTest --tests "*UndoDeleteHandlerTest"`.

## 5. Application startup

- [x] 5.1 Create `AppStartup` in its own file with injected `Context`, `SoftDeleteManager` and `DefaultRulesInitializer` and `suspend fun run()`: clear `cacheDir/camera_cache` on `Dispatchers.IO`, then `softDeleteManager.purgeAll()`, then `defaultRulesInitializer.ensureDefaults()`; provide it as a singleton; add `AppStartupTest` (Robolectric) verifying cache files are deleted, soft-deleted players/rules are purged, active rows remain, and default rules are seeded; verify with `./gradlew :app:testDebugUnitTest --tests "*AppStartupTest"`.
- [x] 5.2 Update `MyApplication` to inject `AppStartup` and launch `appStartup.run()` from `onCreate` in `applicationScope` (removing its `DefaultRulesInitializer` injection); remove the `onAppLaunch(context = this)` call and unused `Context` import from `MainActivity`; delete the old top-level `onAppLaunch` function from `OnAppLaunch.kt` (replace the file with `AppStartup.kt`); verify `grep -R "onAppLaunch" app/src/main` returns no matches and `./gradlew :app:assembleDebug` succeeds.
- [x] 5.3 Update `docs/agents/architecture.md`, `docs/agents/data.md` and `docs/agents/gotchas.md` to describe the app-scoped `AppStartup` flow (camera cache cleanup, purge, seeding from `MyApplication.onCreate`) and remove references to `onAppLaunch`; verify `grep -R "onAppLaunch" docs` returns no stale references.

## 6. Delete flow, snackbar action and UI cleanup

- [x] 6.1 Update the four delete paths (`PlayersViewModel`, `RulesViewModel`, `PlayerProfileViewModel`, `RuleDetailsViewModel`) to publish `OperationMessages.deleted(entityType, name, uid)` on success while keeping profile/details `NavigateBack`; verify compile.
- [x] 6.2 Update `NavigationRoot` to resolve `UndoDeleteHandler` from `AppDependenciesEntryPoint`, pass `actionLabel` localized from `message.action.label`, use `SnackbarDuration.Long` when an action exists and `SnackbarDuration.Short` otherwise, keep `withDismissAction = true`, and dispatch `UndoDelete` to the handler when `showSnackbar` returns `SnackbarResult.ActionPerformed`; leave `OperationSnackBarHost` and `OperationSnackBarVisuals` unchanged; verify by compiling and checking the collect block covers action label, duration, result handling, and dismissal no-op.
- [x] 6.3 Remove the delete confirmation from `PlayerListCard`, `PlayerTitleCard` and `RuleListCard` (keep `isDestructive = true`), remove the unused `confirmation` parameter, `CardMenuConfirmation` and `CardMenuConfirmationDialog` from `CardOptionsMenu`, and remove `delete_confirmation_title`/`delete_confirmation_body` from both string resources; verify `grep -R "CardMenuConfirmation\|delete_confirmation" app/src` returns no matches and `./gradlew :app:assembleDebug` succeeds.
- [x] 6.4 Update `PlayersViewModelTest`, `RulesViewModelTest`, `PlayerProfileViewModelTest` and `RuleDetailsViewModelTest` delete tests to assert the message action is `UndoDelete` with the deleted uid and that the fake stores the row as deleted; verify with `./gradlew :app:testDebugUnitTest --tests "*PlayersViewModelTest" --tests "*RulesViewModelTest" --tests "*PlayerProfileViewModelTest" --tests "*RuleDetailsViewModelTest"`.
- [x] 6.5 Update `docs/agents/architecture.md` and `docs/agents/gotchas.md` for the `UiMessageAction` → `NavigationRoot` → `UndoDeleteHandler` route, app-scoped Undo after screen pop, and generic restore failure message; verify the documents match the implemented types and call flow.

## 7. Integration checks

- [x] 7.1 Run `./gradlew :app:testDebugUnitTest` and confirm the full suite passes, including all new/updated Robolectric and ViewModel tests.
- [x] 7.2 Run `./gradlew :app:assembleDebug` and confirm the app builds with the expected AGP 37.1 warning and `6.json` schema present.

## Workflow follow-up

- Archive the change with OpenSpec after implementation and review.
- Verify the synced specs and change status after archiving.
