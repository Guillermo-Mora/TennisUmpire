# Proposal

## Why

The shared operation snackbar is hand-built: a custom `Row` with a leading status icon chosen
from `UiMessageType`, a custom close `IconButton`, manual shadow/clip/background, and a
one-line 12sp message. Material 3 snackbars carry text plus an optional action and dismiss
action, with no leading icon, and `SnackbarHost`/`Snackbar(snackbarData)` already provide the
correct container, typography, shape, elevation, animation and accessibility semantics. The
hand-rolled layout duplicates that, shows an icon Material 3 does not want, and has to be
rewritten again when the planned Undo action arrives; delegating to the M3 component makes
Undo a data change instead of a layout change.

## What Changes

- Replace the custom snackbar rendering in `OperationSnackBarHost` with the Material 3
  `SnackbarHost` default content (`Snackbar(snackbarData)`): container color, content color,
  action color, shape, elevation, typography, margins, fade/scale animation, live-region and
  dismiss semantics all come from Material 3 defaults.
- Remove the leading status icon entirely, for every message type; the snackbar shows message
  text (and the native dismiss action), never a leading icon.
- Show the Material 3 native dismiss action on every snackbar by setting
  `withDismissAction = true` when `NavigationRoot` builds `OperationSnackBarVisuals`.
- Drop the host's own horizontal padding, shadow, clip, background and custom text styling;
  M3's `Snackbar` already applies its own margins and surface.
- Remove the now-unused `content_description_close_message` string from
  `values/strings.xml` and `values-es/strings.xml` (M3 supplies its own localized dismiss
  description).
- Long messages wrap instead of being truncated to one ellipsized line.
- Keep `UiMessage`, `UiMessageType`, `UiMessageManager`, `OperationMessages` and the
  `uiMessage` field of `OperationSnackBarVisuals` unchanged; no message producer or ViewModel
  is touched.
- Out of scope: the Undo action and its result handling, changes to snackbar duration, and
  deleting the generated `ui/icons/check_circle_check_circle.kt` (it becomes unused in
  production but is generated code).

## Capabilities

### New Capabilities

- `ui/snackbar`: presentation of the shared operation snackbar using the Material 3
  component: text-only message with no leading icon, Material 3 default styling and
  semantics, native dismiss action, and wrapping of long messages.

### Modified Capabilities

- None. `players` and `rules` only mention snackbars in the context of not showing an
  "already exists" message; their requirements do not change.

## Impact

- **UI / design system**: `ui/designsystem/OperationSnackBarHost.kt` shrinks to a thin wrapper
  around `SnackbarHost` plus `LocalSnackbarHostState` and `OperationSnackBarVisuals`;
  `NavigationRoot` adds `withDismissAction = true` to the visuals it builds.
- **Screens**: no call-site changes; every screen already renders `OperationSnackBarHost`
  inside its `Scaffold` `snackbarHost` slot.
- **Strings**: `content_description_close_message` removed from both locale files.
- **Domain / data**: none. `UiMessageType` and its tests are untouched.
- **Tests**: none exist for snackbar rendering, and `docs/agents/testing.md` excludes layout
  and generated-icon tests, so verification is compilation plus a manual check of the
  visual result; the unit-test gate is unaffected.
