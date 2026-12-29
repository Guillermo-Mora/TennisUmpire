# Design

## Context

See `proposal.md` for motivation. `MainSearchField` lives in the design system and is embedded in the title slot of `MainSearchTopAppBar`, which `MainScreen` reuses for Matches, Players, and Rules. It is an always-editable `TextField` intentionally built on that primitive instead of Material 3 `SearchBar`, because a collapsed `SearchBar` does not accept soft-keyboard input. It already applies the search bar input height and search bar content colors, but not the container styling that `SearchBar` normally paints around its input field.

## Goals / Non-Goals

**Goals:**
- Give the shared field the visible Material 3 search bar treatment (pill shape, filled container, no underline) on all three tabs.
- Keep the current focus, keyboard, clear-action, and accessibility behavior untouched.
- Keep the change contained to the design-system component.

**Non-Goals:**
- Wiring the Matches tab query into the match list; that is a separate behavior change.
- Replacing `TextField` with `SearchBar` or a custom `BasicTextField` decoration.
- Changing the top app bar layout, action icons, badge, or filter sheets.
- Adding new visual regression or device UI tests.

## Decisions

### Keep `TextField` and supply the missing container styling
`SearchBarDefaults.inputFieldColors()` sets transparent container colors because it is meant to be placed inside a `SearchBar`, which draws the container. `TextField` only contributes its default indicator and shape on top. The minimal reliable fix is to keep the existing `TextField` and give it:
- `shape = SearchBarDefaults.inputFieldShape` (full corner radius, matching Material 3 `SearchBar`).
- a filled container in every state using the search bar container color (`surfaceContainerHigh` through `SearchBarDefaults`/the color scheme).
- transparent focused, unfocused, and disabled indicator colors so no underline is drawn.
- content colors matching the search bar tokens: `onSurface` for input text and leading icon, `onSurfaceVariant` for placeholder and trailing icon, and `primary` for the cursor.

Because `SearchBarDefaults.inputFieldColors()` does not expose indicator colors, the colors are built with `TextFieldDefaults.colors(...)` and the corresponding Material 3 color roles instead of mutating or layering the search bar palette.

Alternative considered: `BasicTextField` with the Material 3 text-field decorator, mirroring `SearchBar` internally. It avoids the indicator by construction and gives exact search bar rendering, but duplicates framework decoration and padding logic for a single field, with more maintenance risk. Alternative considered: wrapping `TextField` in a `Surface`. That still leaves the indicator to suppress and adds a second clipping/background layer. Neither is justified for a three-token visual mismatch.

### Style the shared component, not the screens
`MainSearchField` is the single place where the top app bar search field is built. Applying the pill and fill there fixes Matches, Players, and Rules together and leaves `MainSearchTopAppBar`/`MainScreen` unchanged. The existing `MainSearchField` previews implicitly exercise the new appearance.

## Risks / Trade-offs

- **Low contrast of the pill against the top app bar** -> The top app bar uses `surface` while the field uses `surfaceContainerHigh`, which Material 3 pairs for search bars and which adapts to light, dark, and dynamic palettes. No extra border is needed.
- **No underline as a focus indicator** -> The container fill and cursor remain as focus feedback and this matches the Material 3 filled search field. Keyboard focus rings are a framework concern and not introduced by this change.
- **Visual regression cannot be asserted by the JVM test gate** -> The existing behavior tests remain the automated safety net; the change is limited to shape/color arguments, and the debug build/preview can be used during review if desired.

## Migration Plan

Single-file visual change with no data migration. Roll back by reverting the `MainSearchField` shape/color changes.
