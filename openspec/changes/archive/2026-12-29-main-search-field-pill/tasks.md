# Tasks

## 1. Style the shared search field

- [x] 1.1 In `MainSearchField.kt`, set the `TextField` shape to `SearchBarDefaults.inputFieldShape` so the field renders as a Material 3 pill on Matches, Players, and Rules; verify the debug build compiles with `./gradlew :app:assembleDebug`.
- [x] 1.2 In `MainSearchField.kt`, replace `SearchBarDefaults.colors().inputFieldColors` with `TextFieldDefaults.colors(...)` using the search bar container fill for focused, unfocused, and disabled states, `Color.Transparent` for all three indicator colors, and search bar content colors (`onSurface` text and leading icon, `onSurfaceVariant` placeholder and trailing icon, `primary` cursor); verify by inspecting the calls that no indicator color remains non-transparent and every state container uses the same fill.
- [x] 1.3 Keep the existing height, focus requester, clear-to-empty/refocus behavior, keyboard handling, icons, placeholder, and text semantics unchanged; verify the diff in `MainSearchField.kt` touches only shape and color arguments, and note that the existing search-field behavior tests need no update.

## 2. Verify the project gate

- [x] 2.1 Run `./gradlew :app:testDebugUnitTest` and verify it passes with no new tests required for the visual styling.
- [x] 2.2 Run `./gradlew :app:assembleDebug` and verify it succeeds with the styled search field.
