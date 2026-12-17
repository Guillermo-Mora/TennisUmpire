# Proposal

## Why

Deleting a player or rule is currently permanent and requires a confirmation dialog before the
row is destroyed. Material 3 guidance for reversible actions is to offer an Undo action in a
snackbar instead of interrupting the user with a confirmation dialog. Soft-deleting records and
purging them at the next startup makes deletion recoverable during the session without keeping
discarded data forever.

## What Changes

- Add a soft-delete marker (`isDeleted`) to `Player` and `Rule`. Deleting marks the row as
  deleted instead of removing it; all user-facing lists, detail flows and duplicate-name checks
  ignore deleted rows.
- Add repository operations to restore a deleted record and to purge deleted records. Undo from
  the shared snackbar restores the record; if restoring fails, a generic error snackbar is shown.
- Delete operations publish a snackbar with an Undo action and a longer duration. The action is
  handled by an application-scoped handler so it still works after the profile/details screen
  pops and destroys its ViewModel.
- Remove the delete confirmation dialog from every delete entry point, along with the now-unused
  confirmation-menu infrastructure and confirmation strings.
- Move all launch work out of the legacy `onAppLaunch` helper into an injected application-scoped
  startup component launched from `MyApplication.onCreate`: clear camera cache, purge
  soft-deleted records, then seed default rules.
- **BREAKING**: bump the Room schema from version 5 to 6 with no migration. Existing installs
  must be reinstalled, following the project's current pre-release policy.

## Capabilities

### New Capabilities

- `data/soft-delete`: soft deletion of players and rules, filtering of visible records and
  duplicate-name checks, restoration, failure reporting, and startup purge.

### Modified Capabilities

- `ui/snackbar`: optional action label on operation messages, longer duration for messages with
  an action, and action-result handling that survives screen navigation.

## Impact

- Data: `Player`, `Rule`, `AppDatabase` (schema version 6, commit `6.json`), `PlayerDao`,
  `RuleDao`, repository interfaces and implementations, debug fakes, soft-delete manager.
- Messaging and UI: `UiMessage`/`UiMessageAction`, `OperationMessages`, undo handler,
  `NavigationRoot`, `AppDependenciesEntryPoint`, four delete ViewModels, player/rule card
  components, `CardOptionsMenu` cleanup, strings in both locales.
- Startup: `MyApplication`, new `AppStartup`, removal of the current `OnAppLaunch` function and
  its `MainActivity` call.
- Tests and docs: repository/manager/startup tests, updated delete ViewModel tests and fakes,
  updated `docs/agents` data, architecture and gotchas references.
