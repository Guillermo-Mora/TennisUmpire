# Design

## Context

See `proposal.md` (Why) and the capability specs for required behaviour.

Current state:

- `PlayerDao` and `RuleDao` delete rows with `DELETE FROM ... WHERE uid = :uid`. List queries,
  name queries and detail flows read every row.
- Player and rule deletions are confirmed in `CardOptionsMenu` with `CardMenuConfirmation`
  before emitting `OnDelete*`. Successful deletes publish a success `UiMessage` through
  `UiMessageManager`; `NavigationRoot` collects that channel and calls `showSnackbar` with
  `OperationSnackBarVisuals`, `SnackbarDuration.Short` and `withDismissAction = true`.
- `OperationSnackBarVisuals` already exposes `actionLabel`, and Material 3's default
  `SnackbarHost` renders a text action button when it is non-null. `NavigationRoot` currently
  neither supplies a label nor reads the `SnackbarResult`.
- `PlayerProfileViewModel` and `RuleDetailsViewModel` emit `NavigateBack` after a successful
  delete. `NavigationRoot` uses `rememberViewModelStoreNavEntryDecorator`, so those ViewModels
  are cleared when popped; any async work owned by their `viewModelScope` cannot be relied on.
- `onAppLaunch(context)` is called from `MainActivity.onCreate`, so it runs on every Activity
  recreation, including rotation, and it has no access to injected dependencies.

## Goals / Non-Goals

**Goals**

- Make deletion reversible for the current session from the shared snackbar.
- Keep deleted rows invisible to every user-facing read and duplicate-name check.
- Remove deleted rows once per process launch, before default-rule seeding.
- Centralize all launch work in one testable, injected startup component.

**Non-Goals**

- Preserving Undo across process death (the next launch purges the row).
- Purging player photo files alongside deleted players; this gap already exists for permanent
  deletes and is out of scope.
- Database migrations or preserving data on schema upgrade.
- Soft-deleting any entity other than `Player` and `Rule`.
- Visual changes to `OperationSnackBarHost`; Material 3 already renders the action button.

## Decisions

### 1. Soft-delete representation and Room schema

Add `@ColumnInfo(name = "is_deleted", defaultValue = "0") val isDeleted: Boolean = false` to
`Player` and `Rule`, and bump `AppDatabase` from version 5 to 6 with `exportSchema = true`.
No migration is added: project policy for this pre-release stage is to reinstall and let Room
recreate the database. Commit the generated `6.json`. Keeping the default at the column level
makes the migration-free schema valid and keeps existing test builders compiling.

### 2. DAO filtering and mutation semantics

`PlayerDao` / `RuleDao`:

- List queries (`getAllPlayers`, `getAllRules`) and detail flows (`getPlayerFlow`, `getRuleFlow`)
  filter `is_deleted = 0`.
- Name queries (`getPlayerNames`, `getRuleNames`) filter `is_deleted = 0`, so duplicate-name
  checks and seeding ignore deleted rows without repository changes.
- `getPlayer(uid)` and `getRule(uid)` stay **unfiltered**. They support internal reads (the
  name shown in messages, form loading). Filtering them would make a rapid second delete fail
  with Room's `EmptyResultSetException` because the method returns a non-null row; leaving them
  unfiltered lets the conditional update return 0 rows and the repository report `NotFound`.
- Replace hard deletes with conditional updates returning the affected row count:
  `softDelete*` sets `is_deleted = 1 WHERE uid = :uid AND is_deleted = 0`; `restore*` sets
  `is_deleted = 0 WHERE uid = :uid AND is_deleted = 1`. Zero rows means no valid transition and
  maps to `OperationError.NotFound`.
- Add `purgeDeletedPlayers()` / `purgeDeletedRules()` using
  `DELETE FROM ... WHERE is_deleted = 1`, returning `Int` row counts for logging.

Repositories keep `deletePlayer` / `deleteRule` signatures (now backed by soft delete) and add
`suspend fun restorePlayer(uid): MutationResult` / `restoreRule(uid): MutationResult` plus
`suspend fun purgeDeletedPlayers(): Int` / `purgeDeletedRules(): Int`. Using `Int` for purge
matches the row-count result and allows the manager to sum or log it. Room invalidates the
`PagingSource` on the update, so paged player lists drop the row without an in-memory filter.

### 3. Snackbar action as message data

Add `val action: UiMessageAction? = null` to `UiMessage`, with:

```kotlin
sealed interface UiMessageAction {
    val label: UiText
    data class UndoDelete(val entityType: EntityType, val uid: Int) : UiMessageAction {
        override val label: UiText = UiText(R.string.undo)
    }
}
```

`OperationMessages` gets a `deleted(entityType, name, uid)` builder that attaches
`UndoDelete`; success messages for create/update remain action-free. The action carries only
entity type and uid because the restore-failure message is generic (`restore_failed`), so no
record name is needed.

**Alternative considered:** storing the action as a lambda in the message or in the screen.
Rejected because `UiMessage` is collected app-wide and the callback must not be tied to the
deleting ViewModel or screen lifecycle.

### 4. Application-scoped undo handling

Split data from UI coordination:

- `data/local/SoftDeleteManager`: data-only helper holding `PlayerRepository` and
  `RuleRepository`.
  - `suspend fun restorePlayer(uid): MutationResult`
  - `suspend fun restoreRule(uid): MutationResult`
  - `suspend fun purgeAll()` — purges both tables, catches `CancellationException` by rethrowing
    it and logs any other failure per table so one failure does not prevent the other purge or
    startup seeding.
- `ui/message/UndoDeleteHandler`: holds `SoftDeleteManager`, `UiMessageManager` and the
  `@ApplicationScope CoroutineScope`. `fun undo(action: UndoDelete)` launches in the app scope,
  calls the matching restore, and publishes an `ERROR` `UiMessage` with the `restore_failed`
  string if the result is `Failure` or the operation throws.

`NavigationRoot` resolves `UndoDeleteHandler` through `AppDependenciesEntryPoint`, calls
`undo` when `showSnackbar` returns `SnackbarResult.ActionPerformed`, and ignores
`Dismissed`. Because the handler lives for the application process, Undo works after the
profile/details screen has popped and its ViewModel has been destroyed.

**Alternative considered:** a single manager that both restores and posts error messages in
`data/local`. Rejected because it would couple the data layer to `EntityType`, `UiMessageManager`
and UI strings. Keeping the handler in `ui/message` preserves the existing dependency direction.

### 5. Snackbar presentation and duration

In `NavigationRoot`, build `OperationSnackBarVisuals` with:

- `message`: existing localized `UiMessage.text`.
- `actionLabel`: localized action label when `message.action != null`, otherwise `null`.
- `duration`: `SnackbarDuration.Long` when the message has an action, `SnackbarDuration.Short`
  otherwise.
- `withDismissAction = true` unchanged.

`OperationSnackBarHost` and `OperationSnackBarVisuals` need no changes. `SnackbarDuration.Long`
is chosen over `Indefinite` because `SnackbarHostState` queues messages sequentially; an
indefinite delete snackbar would block all subsequent operation messages until acted on or
dismissed.

### 6. Application startup component

Replace `fun onAppLaunch(context: Context)` with an injected `@Singleton AppStartup` in its own
file (`AppStartup.kt`) exposing `suspend fun run()`:

1. Clear `cacheDir/camera_cache` on `Dispatchers.IO`.
2. `softDeleteManager.purgeAll()`.
3. `defaultRulesInitializer.ensureDefaults()`.

`MyApplication.onCreate` only launches `appStartup.run()` in the injected
`@ApplicationScope CoroutineScope`. Remove the old function and the `MainActivity.onCreate` call.
Purging before seeding ensures a deleted default rule is physically removed before seeding checks
existing names, and both operations can run in the same background coroutine.

**Alternative considered:** an extension function on `MyApplication` in `OnAppLaunch.kt`.
Rejected because it would reach into `MyApplication`'s injected properties, be harder to test
without constructing the Application, and mix wiring with launch work. The existing `OnAppLaunch`
function is removed entirely; the new file keeps startup work out of `MyApplication`.

### 7. Remove delete confirmation UI and dead infrastructure

Remove the `confirmation` argument from delete menu items in `PlayerListCard`,
`PlayerTitleCard` and `RuleListCard` (keeping `isDestructive = true`), then delete the now-unused
`CardMenuConfirmation`, `CardMenuConfirmationDialog`, the `confirmation` parameter on the options
menu, and the `delete_confirmation_title` / `delete_confirmation_body` strings in both locales.
Keep the delete menu label and the `player_deleted` / `rule_deleted` success strings; they now
accompany the Undo action. Add `undo` and `restore_failed` to both locales.

Create/update operation messages keep their existing builders; only the four delete paths switch
to `OperationMessages.deleted`, with no new events, states or screen signature changes.

### 8. Fakes mirror soft delete

Debug `FakePlayerRepository` and `FakeRuleRepository` store all rows, expose active-only `players`
/ `rules` for existing call sites and tests, add `allPlayers` / `allRules` for assertions, and
implement the same filtering, restore and purge behaviour as production. `exists*WithName` and
`insertRules` ignore soft-deleted rows.

## Risks / Trade-offs

- **[Process dies before Undo]** The delete is finalized and the next launch purges it. →
  Accepted; Undo is a session-level recovery mechanism.
- **[Long snackbar delays queued messages]** Other messages wait behind the delete snackbar. →
  Only messages with an action use `Long`; `Indefinite` is avoided so the queue never stalls.
- **[Restore fails after purge or race]** Record no longer exists. → Show the generic
  `restore_failed` error snackbar; the row remains gone.
- **[Undo after creating a record with the same name]** Two active records share a name. → The
  app already allows duplicate names and has no unique index; accepted.
- **[Orphaned photo after purge]** Player photos are not deleted with the row. → Existing
  limitation of hard deletes; out of scope.
- **[Purge failure at startup]** Deleted rows remain until the next launch. → `purgeAll()` logs
  per-table failures and does not block seeding; the operation is idempotent and retried on the
  next launch.
- **[Schema bump without migration]** Existing databases cannot open after upgrade. → Project
  policy is reinstall only; document version 6 and commit the exported schema.

## Migration Plan

1. Update entities and bump `AppDatabase` to version 6; run a build so Room exports `6.json` and
   commit it.
2. There is no runtime migration: reinstall the app to recreate the database. This is acceptable
   in the current pre-release stage.
3. Rollback is a code revert followed by reinstall; soft-deleted rows are discarded by the
   startup purge and cannot be recovered after process death.

## Open Questions

None.
