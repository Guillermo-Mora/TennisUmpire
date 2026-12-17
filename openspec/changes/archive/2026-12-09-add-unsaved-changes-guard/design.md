# Design

## Context

See `proposal.md` - Why, and `specs/ui/unsaved-changes/spec.md` for the behaviour contract.

The current form flow is:

- `PlayerFormRoot` and `RuleFormRoot` install `BackHandler { viewModel.onEvent(...OnBackPressed) }`.
  The ViewModel answers by emitting `NavigateBack`, which the Root turns into
  `onNavigateBack()`.
- The screen's top-bar back button does **not** go through the ViewModel: it calls the Root's
  `onNavigateBack` directly. Both paths must be routed through the same decision.
- `EditOrNewPlayerUiState` and `EditOrNewRuleUiState` contain only current values and validation
  state. Nothing records what the form looked like when it was opened, so "changed" cannot be
  derived today.
- The player form loads its entity asynchronously after preferences, and formats height/weight
  into the user's configured unit. The rule form loads asynchronously and fills optional fields
  with defaults. A baseline captured before loading would be wrong.
- The delete flow already has a confirmation dialog in `CardBottomSheet.kt`: `BasicAlertDialog`
  with a `Surface`, warning icon, title, body and a row of outlined actions. The unsaved-changes
  dialog should share that presentation without changing the delete flow.
- `docs/testing.md` requires L1/L2 tests, `MainDispatcherRule`, shared fakes/builders and virtual
  time, and forbids SDK overrides and real delays. `EditOrNewPlayerViewModelTest` already uses
  Robolectric for `Uri`.

## Goals / Non-Goals

**Goals:**

- Decide whether leaving would lose input by comparing the current form with an explicit baseline.
- Route system back and top-bar back through one ViewModel decision.
- Model the dialog and its three outcomes through the existing `uiState` / `onEvent` contract.
- Keep navigation in the Roots and save behaviour in the existing save functions.
- Reuse the existing confirmation-dialog look for a three-action dialog.

**Non-Goals:**

- Adding a generic form-dirty framework or a global navigation guard for every screen.
- Changing validation rules, repository APIs, Room entities or messages.
- Adding predictive-back custom animation or a custom back dispatcher.
- Asking for confirmation when the process dies or when the user swipes the app away.
- Persisting dialog visibility across process death.

## Decisions

### 1. A snapshot baseline in each form ViewModel

Each ViewModel keeps a private, immutable snapshot of the editable values and compares it with
the current state when back is requested. The snapshot is not part of the public state.

```kotlin
private data class PlayerFormSnapshot(
    val firstName: String,
    val lastName: String,
    val birthdate: LocalDate?,
    val height: String,
    val weight: String,
    val country: Country?,
    val gender: PlayerGender?,
    val dominantHand: PlayerDominantHand?,
    val backhand: PlayerBackhand?,
    val photo: Uri?,
) {
    companion object {
        fun from(state: EditOrNewPlayerUiState) = PlayerFormSnapshot(
            firstName = state.playerFirstName.value,
            // ...
            photo = state.playerPhotoUri,
        )
    }
}
```

The rule equivalent stores `ruleName`, `setsQuantityType`, `setsQuantity`, `globalSetRules`,
`areDecidingSetRulesDifferent`, `decidingSetRules` and `favourite`. `SetRulesFormState` is
already an immutable data class, so it can be embedded directly.

Baseline lifecycle:

- **Create**: capture immediately from the pristine UI state in `init`. Preferences change only
  the measurement formats, which are deliberately excluded from the snapshot.
- **Edit**: leave the baseline `null` until the entity (and, for players, the preferences) has
  loaded, then capture it in the same coroutine that applies the loaded values. While it is
  `null`, `hasUnsavedChanges()` returns `false`: nothing has been loaded yet, so there is nothing
  to protect.
- **After a failed save**: keep the baseline. The current values still differ, so a later back
  asks again.
- **After a successful save**: navigation happens immediately; the baseline does not need to be
  refreshed.

```kotlin
private fun hasUnsavedChanges(): Boolean =
    savedSnapshot?.let { it != PlayerFormSnapshot.from(_uiState.value) } ?: false
```

The comparison uses raw form strings (including the current unit formatting) and the current
`FormFieldData.value`, never the validation error. Editing `"1.80"` to `"1.8"` is a real edit;
that is acceptable because the user changed the text.

Alternatives considered:

- **Set `isDirty = true` in every setter**: cannot detect a value changed back to the original
  and would prompt for changes that no longer exist.
- **Store a copy of the whole UI state as the baseline**: error messages, `saveAttempt` and
  loading-format changes would make the form look dirty without user edits.
- **Compare against the loaded `Player`/`Rule` entity**: the form stores localized, formatted
  strings and fills absent optional rule values with defaults; rebuilding the entity to compare
  would duplicate save logic and blur persisted values with presentation values.
- **Capture the baseline before the asynchronous load**: the loaded record would immediately look
  like a change, so merely opening an edit form and going back would prompt.

### 2. One back decision in the ViewModel, reached by both back paths

`OnBackPressed` keeps its name and becomes the single entry point:

```kotlin
private fun requestBack() {
    if (hasUnsavedChanges()) {
        _uiState.update { it.copy(showUnsavedChangesDialog = true) }
    } else {
        navigateBack()
    }
}
```

The Root keeps the existing `BackHandler { viewModel.onEvent(OnBackPressed) }`. The Root also
stops passing the navigation lambda straight to the screen and passes a back-request lambda
instead:

```kotlin
EditOrNewPlayerScreen(
    uiState = uiState,
    scrollBehavior = scrollBehavior,
    onEvent = viewModel::onEvent,
    onNavigateBack = { viewModel.onEvent(PlayerFormEvent.OnBackPressed) },
)
```

The screen signature, the preview call sites and the documented `(uiState, onEvent,
onNavigateBack)` shape stay unchanged; only the meaning of the callback in the Root changes from
"navigate now" to "request back". Navigation itself remains Root-owned.

Alternatives considered:

- **Remove `onNavigateBack` from the screen and have the screen send `OnBackPressed`**: cleaner
  semantically, but it breaks the documented screen contract and the existing preview for no
  behavioural gain.
- **Keep the screen navigating directly and only guard system back**: violates the requirement
  that both paths ask before discarding; the top-bar button would silently lose data.
- **Intercept in the Root with a second `BackHandler`**: duplicates the dirty decision outside
  the ViewModel and makes it untestable at L2.

### 3. Dialog visibility and outcomes live in the feature state

Both UI states gain one field:

```kotlin
val showUnsavedChangesDialog: Boolean = false
```

Both event types gain three events:

```kotlin
data object OnUnsavedChangesDialogDismissed : PlayerFormEvent
data object OnDiscardChanges : PlayerFormEvent
data object OnSaveAndLeave : PlayerFormEvent
```

Handling:

- `OnUnsavedChangesDialogDismissed` (Cancel, outside tap or Android back on the dialog) sets the
  flag to `false` and does nothing else.
- `OnDiscardChanges` (Don't save) clears the flag and emits `NavigateBack` without touching the
  repository or `PhotoStore`.
- `OnSaveAndLeave` (Save) clears the flag first and then calls the existing `save()`. Clearing
  first matters: if validation fails, the inline errors must be visible on the form, not hidden
  behind a dialog.

`save()` is not duplicated. It already increments `saveAttempt`, validates in form order, writes
through the repository, shows the existing success/error message and emits `NavigateBack` only on
success. The dialog therefore inherits the exact save behaviour of the form button.

Alternatives considered:

- **Screen-local `rememberSaveable` dialog state**: the decision depends on a ViewModel-owned
  baseline; exposing it back to the screen would need a one-shot effect, and effects are
  Root-only by contract. State-driven visibility is simpler and directly testable.
- **A single `OnBackPressed` event that also carries the chosen outcome**: less explicit and
  harder to read than one event per action.
- **Dismiss the dialog only after a successful save**: an invalid save would leave the dialog on
  top of the errors, so the user could not see which field to fix.

### 4. Shared confirmation dialog shell, plus a dedicated unsaved-changes dialog

Extract the presentation shell from the private dialog in `CardBottomSheet.kt` into
`ui/designsystem/ConfirmationDialog.kt`:

```kotlin
@Composable
fun ConfirmationDialog(
    onDismissRequest: () -> Unit,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = warningIcon,
    actions: @Composable ColumnScope.() -> Unit,
)
```

It renders the existing `BasicAlertDialog` > `Surface` > header (icon, title, body) and delegates
the action area. `CardBottomSheet` keeps its current row of two outlined buttons, its strings and
its destructive colours; only the surrounding shell moves.

Add `UnsavedChangesDialog` in the same file:

```kotlin
@Composable
fun UnsavedChangesDialog(
    onDismissRequest: () -> Unit,
    onDiscard: () -> Unit,
    onSave: () -> Unit,
)
```

It resolves its own string resources and renders a full-width `Column` of actions, because three
translated labels do not fit comfortably in one row on narrow screens and in Spanish:

1. Cancel - `OutlinedButton`, dismisses.
2. Don't save - `OutlinedButton` with error border/content, discards and leaves.
3. Save - filled `Button`, saves and leaves.

All actions keep the 48 dp minimum touch target. The warning icon is decorative
(`contentDescription = null`), as in the delete dialog.

Alternatives considered:

- **Copy the delete dialog into a new composable**: fastest, but duplicates the dialog chrome and
  lets the two dialogs drift visually.
- **Force the existing two-button dialog to hold three actions**: the rigid row/parameter shape
  would need the same rewrite with a worse API.
- **Use `AlertDialog` instead of `BasicAlertDialog`**: would change the established look and the
  custom surface styling.

### 5. Strings and localization

New resources in `values/strings.xml` and `values-es/strings.xml`:

- `unsaved_changes_title`: "Unsaved changes" / "Cambios sin guardar".
- `unsaved_changes_body`: "You have unsaved changes. Do you want to save them before leaving?" /
  "Tienes cambios sin guardar. ¿Quieres guardarlos antes de salir?".
- `dont_save`: "Don't save" / "No guardar".
- `save`: "Save" / "Guardar".

`cancel` already exists and is reused. The dialog text is generic; the same dialog serves player
and rule forms, creating and editing.

### 6. Tests

Extend both existing ViewModel test classes rather than adding a new harness. All new tests use
`MainDispatcherRule`, the shared fakes/builders and `runTest`; player tests keep Robolectric where
`Uri` is involved.

Coverage per form:

- Initial state has the dialog closed.
- Clean form back emits `NavigateBack` with no dialog.
- Edit after loading and changing a field: back opens the dialog and emits no effect.
- Reverting the changed field to the loaded value: back navigates immediately.
- Create with any entered value: back opens the dialog.
- Cancel/dismiss clears the dialog, keeps the values and emits no effect.
- Don't save clears the dialog and emits `NavigateBack` without creating/updating anything.
- Save and leave with a valid form writes once, shows the existing success message and emits
  `NavigateBack`.
- Save and leave with an invalid form keeps the dialog closed, exposes `firstInvalidField` and
  writes nothing.
- Save and leave with a repository failure keeps the form open and shows the existing error.
- Player photo: selecting a photo marks the form dirty, and discarding does not persist it.

No new test dependencies are needed.

## Risks / Trade-offs

- **False positives from formatting differences** -> the baseline is captured from the same
  formatted state the user sees, and formats are excluded; only user edits change the strings.
- **False negatives while an edit is still loading** -> the baseline is `null` until the load
  applies all values, and there is no user-editable data to lose before that point.
- **A failed save leaves the form dirty** -> intentional: the user still has unsaved input, so a
  later back asks again.
- **Refactoring the delete dialog can regress deletion** -> the extraction keeps the delete
  strings, two-button row, destructive colours and `onDismissRequest` behaviour unchanged; the
  existing preview is the visual check.
- **Three actions may overflow on small screens or long translations** -> the dialog stacks them
  vertically and makes each button full width.
- **Two back paths can drift again** -> both the Root `BackHandler` and the top-bar callback call
  the same `OnBackPressed` event, and L2 tests assert the dialog decision at the event boundary.
- **Dialog state does not survive process death** -> the form edits and the in-memory baseline do
  not survive either, so there is nothing to protect after process death; rotation is covered
  because the ViewModel survives it.

## Migration Plan

No data or schema migration. The change ships in one PR and can be reverted by restoring the two
form features, the design-system dialog file and the string resources. Verification:

- `./gradlew :app:testDebugUnitTest`
- `./gradlew :app:assembleDebug`
- Manual matrix for both player and rule forms: create and edit, system back and top-bar back,
  clean/dirty/reverted forms, Cancel, Don't save, Save with valid data, Save with an invalid
  required field, and a forced repository failure.

## Open Questions

None.
