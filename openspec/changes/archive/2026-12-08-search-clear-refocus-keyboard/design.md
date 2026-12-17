# Design

## Context

See proposal.md - Why. The search field is `MainSearchField` in
`app/src/main/java/com/guimor/tennisumpire/ui/designsystem/MainSearchField.kt`, a stateless
`TextField` whose `query` is hoisted to `MainScreen` (one `rememberSaveable` value per tab) and
reaches the field through `MainSearchTopAppBar`. The trailing `x` calls `onQueryChange("")`
only; it never touches focus or the IME.

The keyboard can be dismissed while the field is non-empty (IME back button or the Search IME
action, which calls `keyboardController.hide()`). Dismissing the IME does not clear the query, so
the `x` stays visible while no input connection is displayed. Tapping the icon does not request
text input again.

## Goals / Non-Goals

**Goals:**

- Clearing the query always leaves the field ready for typing: focused and with the IME visible.
- Keep the fix inside the shared search field so Players and Rules both get it with no
  per-feature code.
- Keep the field stateless with respect to the query; only UI-only state is added locally.

**Non-Goals:**

- Changing search matching, paging, debounce behaviour, or the per-tab query ownership.
- Changing what the IME Search action does (it still hides the keyboard on submit).
- Making the keyboard open when a tab is selected or when the field is composed.

## Decisions

### 1. Put focus and IME handling in `MainSearchField`

`MainSearchField` is the single shared component used by both search tabs, so the behaviour is
implemented once there. The alternative - a `onClear` callback hoisted into `MainScreen` or the
feature Roots - would spread UI-only concerns across the scaffold and the feature state, and is
rejected.

### 2. Attach a `FocusRequester` to the `TextField`

```kotlin
val focusRequester = remember { FocusRequester() }
val keyboardController = LocalSoftwareKeyboardController.current
```

The requester is applied with `Modifier.focusRequester(...)` before the size modifiers. Focus is
requested when the clear action runs, not when the field is composed, so opening Players or Rules
does not pop the keyboard.

### 3. Trigger on a monotonic counter, not a boolean

The clear handler sets the query to empty and increments a `clearRequest` counter held in
`remember { mutableIntStateOf(0) }`. A `LaunchedEffect(clearRequest)` then:

```kotlin
focusRequester.requestFocus()
keyboardController?.show()
```

A boolean flag would have to be reset after handling and could skip a second clear; a counter
makes every clear a distinct effect key. The counter is UI-only state: the query keeps living in
`MainScreen`, so the screen contract in `docs/testing.md` is unchanged.

### 4. Request focus before showing the IME, with one retry

`keyboardController.show()` is a request, not a guarantee: if the field is not yet focused when
it runs, Android drops it. Requesting focus first covers the normal case. Because the IME can
also be dismissed while the field keeps focus, `show()` must still be called explicitly - it
opens the IME for the existing input connection. If `show()` proves unreliable right after a
focus change on some devices, retry once after a frame (`awaitFrame()` /
`withFrameNanos {}`) rather than adding an arbitrary `delay`.

### 5. Test by observable focus, not by IME state

Compose semantics expose focus (`assertIsFocused`) but not soft-keyboard visibility. The
automated test therefore asserts that clearing empties the query and leaves the field focused;
the keyboard request is verified manually on a device. This keeps the test deterministic and
avoids a flaky IME assertion.

## Risks / Trade-offs

- [IME show is timing-sensitive on some OEMs] → request focus first, then show, and keep the
  optional one-frame retry local to the effect.
- [A focused field may scroll or move the caret to the end] → clearing sets an empty string, so
  the caret position is trivial; no extra handling.
- [Hardware keyboard or an IME-less setup] → `keyboardController` is nullable and the effect is a
  no-op without a soft keyboard; focus still lands on the field.
- [Tab switch reuses the same composition slot, so local `remember` state may persist across
  tabs] → harmless: the effect only runs when the counter changes, and the query stays per tab.

## Migration Plan

Single-component UI change; no data, API, or stored-state migration. Revert by restoring the
previous clear handler.

## Open Questions

None.
