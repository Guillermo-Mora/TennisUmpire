# Tasks

## 1. Inline Surface selector

- [x] 1.1 Update the shared inline single-select menu shell to use Material 3 expressive dropdown components anchored to the field width, without a trailing chevron, keeping the clear action while open and closing on selection or dismiss.
- [x] 1.2 Implement the Surface selector with a non-lazy option list inside the grouped expressive menu, passing the field label/value/options and clear/select callbacks from `EditOrNewResultScreen`; verify with a design-system/state test and `./gradlew :app:testDebugUnitTest`.
- [x] 1.3 Add or update any new user-facing selector copy in `values/strings.xml` and `values-es/strings.xml`; verify both locales compile with `./gradlew :app:assembleDebug`.

## 2. Player and Rule bottom-sheet selectors

- [x] 2.1 Create the shared read-only selector field plus modal bottom-sheet shell with auto-focused header search, clear-selection action when a value is selected, IME handling, and no trailing chevron; verify the state/reset behavior with unit tests.
- [x] 2.2 Convert the Rule selector to the sheet pattern with a local search/filter over active rules and a `LazyColumn` of selectable rules; verify the rule filter/selection/clear state tests pass.
- [x] 2.3 Convert the Player selector to the sheet pattern with the existing paged `LazyPagingItems<Player>`, ViewModel search-query event, avatar/name rows, duplicate-player exclusion, and paging retry; verify the selector and result-form state tests pass.
- [x] 2.4 Ensure only one selector sheet is open at a time, and that selection, clear, and dismissal reset search, hide the keyboard, and close the sheet; verify with screen/state unit tests.

## 3. Result form layout

- [x] 3.1 Remove horizontal padding from the outer `EditOrNewResultScreen` column, apply the existing content edge/max width via per-section containers for fields and headings, and make both `HorizontalDivider`s span the full screen width; verify with the result-form tests and a layout review against the existing rule-form pattern.
- [x] 3.2 Update or add string resources required by the new sheet/selector actions in English and Spanish; verify both files contain matching keys.

## 4. Verification

- [x] 4.1 Run `./gradlew :app:testDebugUnitTest` and confirm the full JVM test suite passes.
- [x] 4.2 Run `./gradlew :app:assembleDebug` and confirm the debug build succeeds without device testing.

## Workflow follow-up

- Archive the change after review and verification if the user asks to finalize it.
