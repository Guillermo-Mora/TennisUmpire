# Design

## Context

See `proposal.md` (Why) and `specs/ui/snackbar/spec.md` for the required behaviour.

Current state, verified against `material3-android-1.5.0` sources from the Gradle cache:

- `SnackbarHost(hostState, modifier, snackbar = { Snackbar(it) })` already renders the
  Material 3 default snackbar when no content lambda is given.
- `Snackbar(snackbarData, ...)` derives everything from `SnackbarVisuals`: an action button
  when `actionLabel != null`, a dismiss `IconButton` (with tooltip and localized description)
  when `withDismissAction = true`, and `Text(message)` otherwise. None of these public
  composables require an experimental opt-in at the call site in 1.5.0.
- Tokens used by default: container `InverseSurface`, content `InverseOnSurface`, action
  `InversePrimary`, shape `CornerExtraSmall` (4dp), elevation `Level3` (6dp), message text
  `BodyMedium`, dismiss icon `InverseOnSurface`, max width 600dp, single-line min height
  48dp, and a built-in `padding(12.dp)` around the surface in the `Snackbar(snackbarData)`
  overload.
- `SnackbarHost` adds the fade/scale transition and semantics (`liveRegion = Polite`,
  `paneTitle`, accessibility `dismiss` action) that the custom host lacks.
- The app theme uses dynamic color on Android 12+ and a baseline scheme otherwise;
  `inverseSurface`/`inverseOnSurface` come from that scheme, not from `onBackground` /
  `background`.
- Every screen renders `OperationSnackBarHost` inside its `Scaffold` `snackbarHost` slot
  (`MainScaffold`, settings, profile, rule details, both forms); `NavigationRoot` owns the
  single `SnackbarHostState` and exposes it through `LocalSnackbarHostState`.

## Goals / Non-Goals

**Goals:**

- Make `OperationSnackBarHost` delegate rendering to Material 3 instead of drawing its own
  row, colors, shadow and close button.
- Keep the visual surface of the change small: the host file, one visuals flag, and two
  unused string resources.
- Leave the snackbar ready for the future Undo action without pre-building it: the visuals
  keep their semantic payload (`uiMessage`) and the host renders the M3 action slot for free
  when `actionLabel` is set.

**Non-Goals:**

- No Undo action, no action-result handling, no change to `showSnackbar` duration.
- No change to `UiMessage`, `UiMessageType`, `UiMessageManager`, `OperationMessages`, or
  any ViewModel.
- No new tests: rendering is covered by the design-system contract and manual inspection;
  `docs/agents/testing.md` excludes layout and generated-icon tests.
- Do not delete the generated `ui/icons/check_circle_check_circle.kt`.

## Decisions

### 1. Use `SnackbarHost` with its default content instead of customizing it

`OperationSnackBarHost` becomes a thin wrapper over `SnackbarHost(hostState = ...)`. The
leading icon, inner rows, `Text`, close `IconButton`, `shadow`, `clip`, `background`,
`asString()`, `R` and all icon imports are removed. `LocalSnackbarHostState` and
`OperationSnackBarVisuals` stay in the file.

**Why:** the default overload already implements the required layout, theming, motion and
accessibility from `SnackbarVisuals`. A custom lambda would have to rebuild the action and
dismiss wiring by hand and would drift from M3 again.

**Alternatives:** (a) keep the custom row and just delete the icon; (b) keep the row but add
the M3 action/dismiss slots manually; (c) custom `Snackbar(modifier)` content with a
`maxLines` override. All three keep code that M3 already owns; rejected.

### 2. Drop the host's horizontal padding and surface modifiers

The host passes no modifier for width or padding. The current `padding(horizontal = 16.dp)`,
`fillMaxWidth()`, `shadow`, `clip` and `background` disappear.

**Why:** `Snackbar(snackbarData)` applies its own 12dp margin and elevation on the surface;
keeping the 16dp host padding would double the side margin (28dp) and reintroduce a second
shadow/background behind the M3 surface.

### 3. Accept Material 3 default colors and typography

No `containerColor`, `contentColor`, `actionColor` or typography overrides are passed.

**Why:** the project's theme is the Material 3 color scheme (dynamic or baseline), so the
inverse-surface pair is the correct, theme-aware snackbar look. Passing the old
`onBackground`/`background` pair would keep a hardcoded-looking surface that does not follow
dynamic color.

**Trade-off:** the visible color shifts slightly from the current pair and message text grows
from 12sp to `BodyMedium`; this is accepted as the M3 default.

### 4. Enable the native dismiss action on the visuals

`NavigationRoot` sets `withDismissAction = true` when constructing `OperationSnackBarVisuals`
for `showSnackbar`. The existing `OperationSnackBarVisuals` data class keeps its defaults
otherwise.

**Why:** the user wants the native M3 close button on every snackbar. Setting it at the
single `NavigationRoot` call site makes the decision explicit where snackbars are scheduled,
while the visuals class remains a plain `SnackbarVisuals` carrier. `Snackbar(snackbarData)`
then renders the M3 dismiss icon and wires `snackbarData.dismiss()`.

**Alternative:** flipping the default of `OperationSnackBarVisuals.withDismissAction` to
`true`. It hides the decision in the data class and would apply to any future caller that
omits it; rejected in favour of the explicit call site.

### 5. Keep `uiMessage` in `OperationSnackBarVisuals`

The host no longer reads `visuals.uiMessage` (M3 renders `visuals.message`, which
`NavigationRoot` already resolves with `context.getString`), but the field stays.

**Why:** it is the semantic payload (type, text, args) that the planned Undo flow will need
to decide whether a message is undoable and what to undo. Removing it now would force
reworking `NavigationRoot` and the visuals class when Undo lands. The duplicate string
resolution in the host disappears with `asString()`.

### 6. Remove the now-unused `content_description_close_message` string

Delete it from `values/strings.xml` and `values-es/strings.xml`.

**Why:** its only consumer was the custom close button; Material 3 supplies its own localized
dismiss content description and tooltip.

### 7. Future Undo: UI is ready, the action owner is a separate decision

With default M3 content, adding Undo later is passing `actionLabel`, reading
`SnackbarResult.ActionPerformed` from `showSnackbar`, and handling the result in the
`NavigationRoot` collector. The data plumbing is deliberately not designed here: the
ViewModel that emitted a message can already be destroyed when the user taps Undo, so who
owns and executes the undo action (a domain service, deferred delete, or a payload in
`UiMessage`) must be decided when Undo is proposed. This change only keeps that path
unobstructed.

## Risks / Trade-offs

- **Double side margins** if the old `padding(horizontal = 16.dp)` is left on the host →
  remove it as part of the host rewrite; the M3 `Snackbar(snackbarData)` overload already
  adds 12dp.
- **Long messages now wrap** instead of ellipsizing at one line, so the snackbar can grow to
  two lines for long entity names or file errors → accepted; the M3 layout sizes the
  container to the text, and messages are UI copy that can be shortened if needed.
- **Color shift with dynamic color** because `inverseSurface` differs from `onBackground` →
  accepted as the M3-correct pair; if the old look is ever required, pass
  `containerColor`/`contentColor` to `Snackbar` as a targeted override.
- **No automated verification** of the visual result, and per `AGENTS.md` no device or
  emulator runs are allowed → verify with `./gradlew :app:testDebugUnitTest`,
  `./gradlew :app:assembleDebug`, and a manual check by the user on a release build.
- **`ui/icons/check_circle_check_circle.kt` becomes unused in production** → leave it; it is
  generated code and removing generated files is outside this change.
- **Undo keeps assuming a Root-level snackbar** while ViewModels are destroyed on back
  navigation → documented above as an explicit future design decision, not a blocker now.

## Migration Plan

1. Rewrite `ui/designsystem/OperationSnackBarHost.kt` to delegate to `SnackbarHost` with
   default content, keeping `LocalSnackbarHostState` and `OperationSnackBarVisuals`.
2. Set `withDismissAction = true` in the `OperationSnackBarVisuals` construction in
   `navigation/NavigationRoot.kt`.
3. Remove `content_description_close_message` from both string resource files.
4. Run `./gradlew :app:testDebugUnitTest` (gate) and `./gradlew :app:assembleDebug`, then
   `openspec validate use-m3-snackbar --strict`.
5. No data migration or rollback work: the change is reversible by reverting the host file,
   the visuals flag and the two string entries.
