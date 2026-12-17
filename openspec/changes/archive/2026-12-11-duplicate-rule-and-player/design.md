# Design

## Context

See `proposal.md` for motivation. The relevant current state:

- Rules and players are edited by one create/edit form per entity. The form is a pure
  `(uiState, onEvent)` screen; its ViewModel loads the entity in `init` and captures an
  unsaved-changes snapshot after loading.
- Rule and player forms receive their arguments through Hilt assisted factories. The player
  factory already receives a resolved `Locale` from the Root, which is the precedent for
  passing localized data resolved outside the ViewModel.
- `FormTextField` exposes a `String` value. The Material 3 `TextField` overload used there cannot
  set a text selection programmatically.
- The four option menus share `CardOptionsMenu`. List cards pass a details entry; title cards in
  detail/profile headers do not.
- `Rule.name` and `Player(first_name, last_name)` are unique, and repositories map constraint
  violations to the existing already-exists error.
- Player photos are persisted files behind `PhotoStore`. When an edit replaces a photo, the
  ViewModel deletes `oldPlayerEditPhotoUri` after a successful save.

## Goals / Non-Goals

**Goals:**

- Reuse the existing create form and insert path; a duplicate must be indistinguishable from a
  user-filled create at save time.
- Load the source record fresh when the duplicate form opens, so the flow survives process death
  and never carries stale, serialized form data through navigation.
- Keep the copied name inside the form state, because it is validated, saved, and compared by the
  unsaved-changes snapshot.
- Preserve the project rules: no second preferences store, no hardcoded copy, no database
  migration, no ViewModel `Context`.

**Non-Goals:**

- Auto-numbering when the generated name collides with an existing record.
- A separate duplicate form, a confirmation dialog, or an immediate insert-then-edit flow.
- Duplicating matches or results (not implemented yet).
- Changing the normal create/edit focus behavior or the existing photo lifecycle.

## Decisions

### New routes with the source id, opened in create mode

Add `NavRoutesRoot.DuplicateRule(ruleUid)` and `NavRoutesRoot.DuplicatePlayer(playerUid)`. The
navigation entries call the existing form roots with `uid = null` and `duplicateFromUid = id`.

- The form stays a create form: `isEditing = uid != null` remains false, save inserts, and the
  title/button copy is unchanged.
- The ViewModel loads the source in `init` through the existing repository call and maps it into
  the form state.
- Alternatives rejected: serializing the whole record into the route (bloated, stale after process
  death, awkward with photo URIs) and inserting a copy immediately then opening edit (leaves an
  unwanted record if the user backs out).

### Duplicate mode is a source id, not a new form state model

Both form ViewModels gain an assisted `duplicateFromUid: Int?` next to the existing id. Loading
branches once: edit loads the record as today, duplicate loads the same record and then rewrites
the state that differs — the name suffix, `favourite = false`, and, for players,
`oldPlayerEditPhotoUri = null`.

Keeping the existing `Rule()` / `Player()` construction and `uid = 0` means no new save branch:
the normal insert path is reused, including messages and repository error mapping.

### The localized copy name pattern is resolved in the Root

The name is a form value, not just rendered text: if the screen added the suffix after loading,
the ViewModel would still hold the original name, so saving without typing would persist the
wrong name and the snapshot would compare against the wrong baseline. The ViewModel therefore
builds `String.format(copyNameFormat, sourceName)` as part of the loaded state.

The ViewModel has no `Context`, so the Root resolves
`stringResource(R.string.duplicate_name_format)` (`%1$s (copy)` / `%1$s (copia)`) and passes it
through the assisted factory, exactly like the existing `Locale` argument. The screen keeps
resolving menu labels and the rest of the UI copy normally.

Alternative rejected: injecting a string resolver or `Context` into the ViewModel. It adds a new
dependency for one value and conflicts with the existing form/`UiText` conventions.

### The unsaved-changes snapshot is taken after the duplicate is loaded

For a normal create, the snapshot is the pristine form. For a duplicate, the snapshot is the
post-copy state: name with suffix, `favourite = false`, inherited photo, and the source's other
values. Consequently:

- Leaving the untouched duplicate matches the snapshot and navigates back silently; nothing the
  user did is lost, and the source still exists.
- Any value change differs from the snapshot and opens the existing dialog.
- Focus and selection are UI state and are not part of the snapshot, so focusing the name alone
  does not count as a change.

Alternative rejected: keeping the pristine snapshot so every duplicate warns on exit. It would
warn about discarding values the user never entered.

### Focus and select-all extend `FormTextField` behind opt-in parameters

`FormTextField` keeps its `String`-based form contract but holds an internal `TextFieldValue`, so
the name field can receive a full selection. New optional parameters:

- `selectAllOnLoad: Boolean = false`: once the field first receives a non-empty value, select the
  whole text one time. The screen passes `true` only for the duplicated name.
- The screen owns a `FocusRequester`, requests focus after the duplicate has loaded, calls the
  existing `BringIntoViewRequester`, and shows the keyboard. The select-all effect is guarded so
  rotation does not re-select (for example with `rememberSaveable`).

Alternatives rejected: a parallel `TextFieldState`-based field (would duplicate the design-system
chrome and lose `visualTransformation` support), and hoisting `TextFieldValue` into the ViewModel
(selection would enter the snapshot and create false dirty states).

### Menu, navigation plumbing, and strings

- `CardOptionsMenu` gains a required `onClickDuplicate`; `itemCount` becomes 4 when a details entry
  exists and 3 otherwise, with Duplicate below Edit and Delete last.
- List cards pass a nullable duplicate callback like their existing edit/delete callbacks. Title
  cards only render the menu when edit, delete, and duplicate are all present.
- List screens receive `onNavigateToDuplicate…` through `MainRoot`/`MainScreen`; detail/profile
  screens emit new events and effects, following their existing edit flow.
- New strings in both locales: `duplicate` and `duplicate_name_format`.

### Photo behaviour

The duplicate state keeps the source photo URI so the create form previews it. On save the normal
`PhotoStore.persistPhoto` path copies the file for the new player, and `oldPlayerEditPhotoUri`
stays `null`, so the source photo is never deleted. This keeps the records independent: deleting
either player removes only its own photo file.

## Risks / Trade-offs

- **Focus, keyboard, and selection cannot be verified on a device** (project policy) → keep the
  behaviour opt-in and isolated in `FormTextField`, cover the ViewModel/state side with JVM tests,
  and review the Compose code path carefully.
- **Internal `TextFieldValue` and the external `String` can drift** → the form only ever writes
  the exact typed text back to the ViewModel (no transformations on the name), and the sync effect
  updates the local value only when the strings differ.
- **Photo copy can fail** if the source file is unreadable → reuse the existing `FileNotFound`
  failure path; the save aborts and the form stays open.
- **Generated name collision** → the unique index rejects the insert and the existing
  already-exists snackbar appears; the name is selected, so renaming is immediate. Auto-numbering
  is intentionally out of scope.
- **Duplicating from a detail screen returns to the source**, not to the new record → this matches
  the existing edit flow and avoids navigating to a route whose new id is not known until insert.

## Migration Plan

No data or schema migration. Deploying is a normal app update: existing rules and players are
unchanged, and duplicates are ordinary new rows. Rolling back requires no data cleanup; any copies
already created remain valid user records.

## Open Questions

None.
