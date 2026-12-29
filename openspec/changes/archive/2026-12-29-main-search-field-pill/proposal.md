# Proposal

## Why

The search field in the main top app bar looks like a bare underline instead of a search bar. The shared `MainSearchField` uses a Material 3 `TextField` with `SearchBarDefaults.inputFieldColors()`, which is designed for the `SearchBar` composable that paints its own container and therefore sets transparent container colors. Because the `TextField` supplies neither a visible pill container nor transparent indicator colors, the underline is the only visible chrome on all three main tabs.

## What Changes

- Render the main search field as a filled Material 3 pill using the search bar input-field shape and `surfaceContainerHigh` container color.
- Remove the visible underline by making the text field indicator transparent in every state.
- Keep the existing search interaction unchanged: search/clear icons, placeholder, clear-to-empty and refocus, keyboard action, height, and accessibility semantics.
- Apply the styling in the shared `MainSearchField` so Matches, Players, and Rules all receive it without per-tab changes.

## Capabilities

### New Capabilities

- `main-search-field`: Visual treatment and preserved interaction behavior of the shared search field shown in the main top app bar across the Matches, Players, and Rules tabs.

### Modified Capabilities

<!-- No existing capability has its requirements changed. -->

## Impact

- `app/src/main/java/com/guimor/tennisumpire/ui/designsystem/MainSearchField.kt`
- No changes to navigation, state holders, ViewModels, data layer, strings, or dependencies.
- Existing behavior tests for the search field remain valid; no new automated visual test is feasible under the JVM-only test setup.
