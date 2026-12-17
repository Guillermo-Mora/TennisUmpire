# Proposal

## Why

Player and rule name uniqueness is enforced by opaque Room unique indices, so a duplicate
name always fails the save and shows an "already exists" snackbar without giving the user a
choice. Users should be allowed to save a record whose name matches another (for example,
two different players with the same name), but only after being told and confirming. At the
same time, the old constraint-based path leaves dead `AlreadyExists` error plumbing behind
and makes the database schema (and one seeding path) depend on uniqueness.

## What Changes

- **BREAKING**: remove the unique name constraints from the database schema: `Player` drops
  the `(first_name, last_name)` unique index entirely; `Rule` keeps a non-unique index on
  `name` (still used by `ORDER BY name`). Bump the database version with no migration; the
  app must be reinstalled.
- Forms no longer surface an "already exists" snackbar. On save, after field validation, the
  form checks its own table for another record with the same name (case-insensitive, per
  name component: first name and last name compared separately for players; the whole name
  for rules), excluding the record being edited.
- When a match is found, a modal confirmation dialog (same shell as `UnsavedChangesDialog`,
  no icon) is shown with a title, a body naming the duplicate, and two buttons: Cancel, which
  closes the dialog and keeps the user editing; and a confirm button that mirrors the form's
  bottom save button and performs the save without re-running the check.
- Guard rapid repeated saves: a synchronous `isSaving` state flag blocks re-entry and
  disables the form's save button while a save (including the duplicate check) is in flight,
  and stays disabled after success until the screen navigates back.
- Remove `OperationError.AlreadyExists`, its repository exception mapping, its
  `OperationMessages` branch, the `player_already_exists` / `rule_already_exists` strings,
  and the tests that exercised them.
- Make default-rule seeding deduplicate explicitly in the repository (by existing rule
  names) because `RuleDao.insertRules` can no longer rely on the unique index; drop
  `OnConflictStrategy.IGNORE` and move the seed-idempotency tests to the repository.
- Update `docs/agents/data.md` to describe the new behaviour.

## Capabilities

### New Capabilities

- `players`: Creating and editing a player, including the duplicate-name check against the
  `player` table and the confirmation dialog.
- `rules`: Creating and editing a rule, including the duplicate-name check against the
  `rule` table and the confirmation dialog.

### Modified Capabilities

(none — no existing specs in the repository)

## Impact

- Entities and schema: `Player.kt`, `Rule.kt`, `AppDatabase.kt` (version bump, `5.json`),
  `app/roomSchemas/`.
- Data layer: `PlayerDao`/`RuleDao` name queries, `PlayerRepository`/`PlayerRepositoryImpl`,
  `RuleRepository`/`RuleRepositoryImpl`, `DefaultRulesInitializer`, `DefaultRules` KDoc,
  debug fakes `FakePlayerRepository`/`FakeRuleRepository`.
- Domain/messages: `OperationError`, `OperationMessages`, `strings.xml` and
  `values-es/strings.xml`.
- Forms: both ViewModels, UiStates, events, Screens, and the new shared
  `DuplicateNameDialog` in `ui/designsystem/ConfirmationDialog.kt`.
- Tests: ViewModel tests, repository/DAO tests, `OperationMessagesTest`,
  `FakeRepositoriesTest`, and the seeding test rewrite.
- Operational: existing installs cannot open the database until the app is reinstalled
  (no 4→5 migration, as per project data policy).
