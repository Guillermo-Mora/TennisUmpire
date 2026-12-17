# Design

## Context

Name uniqueness is currently enforced only by Room unique indices
(`Player(first_name, last_name)`, `Rule(name)`). Repositories catch
`SQLiteConstraintException` and map it to `OperationError.AlreadyExists`, which the
form ViewModels turn into an "already exists" snackbar. See `proposal.md` for the
motivation and `specs/players/spec.md` / `specs/rules/spec.md` for the required
behaviour.

Constraints from the project:

- Room schema version 4, `exportSchema = true`, schemas under `app/roomSchemas/`.
  Entity changes are not migrated; the version is bumped and the app reinstalled.
- Forms follow `(uiState, onEvent)` with effects handled in the Root; UI copy lives in
  `values/strings.xml` and `values-es/strings.xml`.
- Existing `isDuplicate` in both form states means "opened via the Duplicate action",
  not a duplicate name.
- `RuleDao.insertRules` uses `OnConflictStrategy.IGNORE` and relies on the unique
  index for seed idempotency; `RuleDaoInsertRulesTest` asserts that behaviour.

## Goals / Non-Goals

**Goals:**

- Let users save a record whose name matches another records after an explicit
  confirmation, checked case-insensitively per name component against the same table.
- Guarantee that rapid repeated save activations cannot create multiple records.
- Keep default-rule seeding idempotent without a unique index.
- Remove the now-unreachable `AlreadyExists` error plumbing.

**Non-Goals:**

- No migration for existing installs (reinstall is accepted by project policy).
- No change to the Duplicate action (`%1$s (copy)`) or to list ordering/search.
- No Unicode normalisation (composed vs decomposed forms) beyond Kotlin's standard
  `ignoreCase` comparison.
- No change to form back-navigation or the unsaved-changes dialog.

## Decisions

### Remove indices, keep `Rule` index for ordering

- `Player`: remove the `indices` block entirely; the composite
  `(first_name, last_name)` index was only for uniqueness and does not serve
  `ORDER BY last_name`.
- `Rule`: keep a non-unique `Index(value = ["name"])` because `getAllRules()` sorts
  by `name`.
- Bump `AppDatabase.version` to 5; KSP exports `5.json`. No `4→5` migration and no
  destructive fallback, matching the project's reinstall policy. Existing installs
  fail to open until reinstalled.

Alternative: keep unique indices and check before insert — rejected because the stale
constraint would still reject after confirmation.

### Duplicate comparison in Kotlin

DAO queries return the candidate names excluding the current record:

```sql
SELECT first_name, last_name FROM player WHERE uid != :excludeUid
SELECT name FROM rule WHERE uid != :excludeUid
```

The repository compares in Kotlin:

- Player: `firstName.trim().equals(other.trim(), ignoreCase = true)` **and**
  `lastName.trim().equals(other.trim(), ignoreCase = true)` — per field, not
  concatenated, so "Guillermo Mora"+"Mortes" does not collide with
  "Guillermo"+"Mora Mortes". Trimming applies only to the comparison.
- Rule: `name.trim().equals(other.trim(), ignoreCase = true)`.

Repository additions:

- `PlayerRepository.existsPlayerWithName(firstName, lastName, excludeUid): Boolean`
- `RuleRepository.existsRuleWithName(name, excludeUid): Boolean`

`excludeUid` is the edited record's uid, or `0` for create and duplicate flows
(auto-generated uids start at 1). Fakes implement the same comparison in memory.

Alternatives:

- SQL `LOWER(...) = LOWER(...)` / `COLLATE NOCASE`: SQLite's built-in folding is
  ASCII-only; "Álvaro" vs "álvaro" and "Ñuñez" vs "ñuñez" do not match. It also
  cannot use an index because of the function on the column, so it buys no speed.
- Normalised indexed column: fastest lookup, but duplicates state and requires
  maintenance on every write — overkill for the table sizes here.

### Save flow and dialog state

In both form ViewModels, `save()` proceeds in this order:

1. Re-entry guard (`isSaving`).
2. Existing field validation; on failure increment `saveAttempt`, set
   `firstInvalidField`, and return.
3. Set `isSaving = true` synchronously, then launch the coroutine.
4. Duplicate check (suspend) in the repository.
5. If a match exists: set `showDuplicateNameDialog = true` and `isSaving = false`,
   and return. Photo persistence happens **after** the check, so cancelling leaves no
   orphan photos.
6. Otherwise persist (photo first, then insert/update) and on success show the
   success message and send `NavigateBack`.

New events and state in both forms:

- `PlayerFormEvent.OnDuplicateNameDialogDismissed` / `OnDuplicateNameDialogConfirmed`
- `RuleFormEvent.OnDuplicateNameDialogDismissed` / `OnDuplicateNameDialogConfirmed`
- `showDuplicateNameDialog: Boolean = false` in both UiStates

Confirming sets `isSaving = true`, clears the dialog, and calls the persistence
function directly, bypassing the check to avoid reopening the dialog in a loop.
Dismissing only clears the dialog. `isSaving` is reset whenever the duplicate dialog
appears, when persistence fails, and on unexpected exceptions (which report
`Unexpected` through the existing error mapping); `CancellationException` is
rethrown. On success `isSaving` stays `true` until navigation pops the screen.

### Re-entry guard is synchronous, `enabled` is feedback

A state flag `isSaving: Boolean = false` is set via `_uiState.update` before the
first suspension point. Because events are dispatched on the main thread, a second
tap sees the flag even if Compose has not recomposed to disable the button. The
bottom `Button` gets `enabled = !uiState.isSaving`. The dialog's confirm action is
guarded the same way in the ViewModel; it closes the dialog immediately, so only the
ViewModel guard matters for double taps there.

Alternative considered: rely solely on `Button(enabled = ...)` — unsafe because a
second tap can arrive before recomposition. A sealed `SaveStatus` enum was rejected
to stay consistent with the flat boolean style of the existing form states.

### Shared dialog

Add `DuplicateNameDialog(title, body, confirmLabel, onDismiss, onConfirm)` in
`ui/designsystem/ConfirmationDialog.kt` built on `ConfirmationDialog` with
`icon = null` (matching `UnsavedChangesDialog`) and two `TextButton`s: cancel on the
left, confirm on the right. `confirmLabel` mirrors the form's bottom button
(`create_player` / `rule_create` when creating, `save_changes` when editing); each
screen extracts that label once and uses it for both buttons.

New strings (both locales):

- `duplicate_name_title`: "Duplicate name" / "Nombre duplicado"
- `duplicate_player_name_body`: "A player named “%1$s” already exists. Do you want to
  continue anyway?" / "Ya existe un jugador con el nombre «%1$s». ¿Quieres continuar
  de todos modos?"
- `duplicate_rule_name_body`: "A rule named “%1$s” already exists. Do you want to
  continue anyway?" / "Ya existe una regla con el nombre «%1$s». ¿Quieres continuar
  de todos modos?"
- Cancel reuses `R.string.cancel`.
- Player body receives `"$firstName $lastName"`; rule body receives the rule name.

### Remove `AlreadyExists`

Delete `OperationError.AlreadyExists`, the `SQLiteConstraintException` try/catch in
`PlayerRepositoryImpl` and `RuleRepositoryImpl`, the `OperationMessages.error`
branch, `player_already_exists` / `rule_already_exists` from both string files, and
the corresponding assertions. Tests that used `AlreadyExists` as a generic failure
switch to `OperationError.Unexpected` and expect `unexpected_error`. Other constraint
violations now propagate as exceptions; forms validate required fields and build
complete entities, so this is accepted.

### Seeding deduplicates explicitly

Add `RuleDao.getRuleNames(excludeUid: Int): List<String>`
(`SELECT name FROM rule WHERE uid != :excludeUid`; seeding passes `0`). It serves
both seeding and the duplicate check. In `RuleRepositoryImpl.insertRules`, filter the
batch against existing names with exact
equality (preserving the old unique-index semantics) and insert only the remaining
rows; return `Success` immediately if none remain. Remove
`OnConflictStrategy.IGNORE` from `RuleDao.insertRules` (keep `@Transaction`) and
update its KDoc, `DefaultRules` KDoc, and `docs/agents/data.md`. `RuleDaoInsertRulesTest`
moves to a repository test over the in-memory Room database covering the same two
cases.

## Risks / Trade-offs

- Existing installs crash on database open (missing 4→5 migration) → expected;
  reinstall clears it, consistent with project policy.
- Duplicate check fetches every name in the table on each save → sizes are small
  (personal app; rules are a bounded catalog) and the SQL alternative also scans the
  table; no practical impact.
- After confirming a duplicate once, editing either copy without renaming will show
  the dialog again → intended, since another record with the name exists.
- Unicode normalisation differences (e.g. composed vs decomposed accents) are not
  detected → accepted; Android keyboards emit composed forms.
- If the UI were recreated mid-save the flag lives in the ViewModel and survives;
  process death loses it together with the form state.
- `isSaving` could stay `true` if an exception escapes the pipeline → non-success
  exits and unexpected exceptions reset it; navigation on success removes the screen.

## Migration Plan

1. Ship the schema change at version 5 with `5.json` exported.
2. Reinstall the app on existing development installs; no data migration is provided.
3. Rollback: revert the change and reinstall again (schema returns to version 4).
