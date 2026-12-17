# Tasks

## 1. Clear action refocuses the search field

- [x] 1.1 In `MainSearchField.kt`, add a `remember { FocusRequester() }` and apply it to the `TextField` with `Modifier.focusRequester(...)`; verify `./gradlew :app:assembleDebug` compiles.
- [x] 1.2 Change the trailing clear action to empty the query and increment a `remember { mutableIntStateOf(0) }` `clearRequest` counter (keep the action visible only while the query is non-empty); verify the change compiles and the Players/Rules previews still render.
- [x] 1.3 Add `LaunchedEffect(clearRequest)` that calls `focusRequester.requestFocus()` then `keyboardController?.show()` (skipping the first composition), and if device testing shows the IME is dropped after focus, retry once after `withFrameNanos {}`; verify by running the app on a device/emulator: with a query typed, close the keyboard, tap `x`, and confirm the query clears and the keyboard opens.
- [x] 1.4 Verify the already-open case on device: with the keyboard open and a query typed, tap `x` and confirm the query clears while the keyboard stays open and the field keeps focus.
- [x] 1.5 Verify the unaffected IME Search action on device: typing in the field and pressing the keyboard Search key still hides the keyboard and keeps the typed query.

## 2. Automated coverage for the clear action

- [x] 2.1 Add `app/src/androidTest/java/com/guimor/tennisumpire/ui/designsystem/MainSearchFieldTest.kt` with `createComposeRule`, hosting `MainSearchField` with local query state and clicking the clear icon by its `content_description_clear_search` string; verify the field text becomes empty and `assertIsFocused()` passes.
- [x] 2.2 Verify the clear action is absent for an empty query by rendering `MainSearchField(query = "")` and asserting no node matches the clear content description.
- [x] 2.3 Verify the test suite compiles with `./gradlew :app:compileDebugAndroidTestKotlin` and run the new class on a connected device/emulator (`./gradlew :app:connectedDebugAndroidTest`).

## 3. Regression and gate checks

- [x] 3.1 Run `./gradlew :app:testDebugUnitTest` and confirm all existing unit tests pass.
- [x] 3.2 Run `./gradlew :app:assembleDebug` and confirm the debug build succeeds.
- [x] 3.3 Confirm `openspec validate search-clear-refocus-keyboard --strict` reports the change as valid.

## Workflow follow-up

- Archive the change after review and a manual keyboard check on a device.
