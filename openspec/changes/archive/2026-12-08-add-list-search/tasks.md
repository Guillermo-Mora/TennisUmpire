# Tasks

## 1. Shared matching core

- [x] 1.1 Add `SearchText` under `domain/search` with the shared normalizer (trim, Unicode NFD,
  remove combining marks, lowercase) and the token matcher. Verify with `SearchTextTest`: case,
  accents in the query and in the value, blank/whitespace query, multiple tokens, and text that
  NFD leaves untouched.
- [x] 1.2 Add the player predicate (normalized first name plus last name) and the rule predicate
  (normalized rule name). Verify with L1 tests: full-name token across first and last, query
  matching only the last name, accented `José`, and a non-match that must stay out.

## 2. Search bar UI

- [x] 2.1 Add `MainSearchField` to `ui/designsystem` using `TextField` with
  `SearchBarDefaults.inputFieldShape`, `SearchBarDefaults.InputFieldHeight` and
  `SearchBarDefaults.colors().inputFieldColors`. Include the leading `searchIcon`, the trailing
  `closeIcon` only while the query is non-empty, single line and `ImeAction.Search`. Verify with
  a preview of empty and filled states and `./gradlew :app:assembleDebug`.
- [x] 2.2 Extend `TitleCustomTopAppBar` with an actions slot and render the filter action before
  the settings action. Use `more_vertIcon`, a new `content_description_filter` string and a no-op
  click. Verify the bar preview shows field, filter and settings in that order and the project
  still builds.
- [x] 2.3 Add a no-results variant to the empty-list helper (message only, no add action) plus
  `no_players_found` and `no_rules_found` strings. Verify the existing empty-store call to action
  is unchanged in a preview.
- [x] 2.4 Change `MainScaffold` to take a top-bar slot instead of a title string and keep the
  snackbar, FAB and bottom bar behaviour. Verify Matches still renders its title bar and that
  `SettingsScreen`, `EditOrNewPlayerScreen` and `EditOrNewRuleScreen` are untouched by
  `./gradlew :app:assembleDebug`.

## 3. Players search end to end

- [x] 3.1 Add `PlayersUiState(query)` and `PlayersEvent.OnSearchQueryChange`. In
  `PlayersViewModel`, keep `uiState.query` immediate, apply a debounce of 0 for a blank query and
  300 ms otherwise, recreate the Pager with `flatMapLatest`, filter each page with the 1.2
  predicate and keep `cachedIn(viewModelScope)`. Verify with L2 tests: initial blank state, query
  changes the state, only the latest of several rapid queries reaches the pager, and clearing
  restores the unfiltered stream.
- [x] 3.2 Update `PlayersRoot` to receive `searchQuery` and forward it as
  `OnSearchQueryChange`; update `PlayersScreen` to receive `PlayersUiState` and switch between the
  empty-store call to action and the no-results message. Remove or rewrite the old `PlayersRoot`
  comment that expected a DAO search parameter. Verify the preview compiles and
  `./gradlew :app:assembleDebug` passes.
- [x] 3.3 Wire `playersQuery` as `rememberSaveable` state in `MainScreen`, show the search bar on
  the Players tab and pass the query to `PlayersRoot`. Verify manually: typing filters, clearing
  restores, switching to another tab and back keeps the query, rotating keeps it, and the settings
  action still navigates.

## 4. Rules search end to end

- [x] 4.1 Add `query` to `RulesUiState` and `RulesEvent.OnSearchQueryChange`. In
  `RulesViewModel`, combine the repository flow with the query flow and expose the filtered list
  immediately. Verify with L2 tests: filtering by name, case and accent insensitivity, blank query
  restoring the complete list, and delete/favourite still acting on the filtered rule.
- [x] 4.2 Update `RulesRoot` to forward the query and `RulesScreen` to show the no-results message
  when `uiState.query` is not blank. Verify the preview compiles and `./gradlew :app:assembleDebug`
  passes.
- [x] 4.3 Wire `rulesQuery` as `rememberSaveable` state in `MainScreen`, show the search bar on the
  Rules tab and pass the query to `RulesRoot`. Verify manually: typing filters, clearing restores,
  the Players query stays independent, and rule actions still work while filtered.

## 5. Documentation and integration

- [x] 5.1 Update `docs/testing.md`: state that the app-bar query text is scaffold chrome forwarded
  through the feature event, confirm the declared screen exceptions still list only the paging
  handle, the shared scroll behavior, the effects stream and the startup preferences read, and add
  the new L1/L2 coverage to the per-feature checklist. Verify the document matches the implemented
  signatures.
- [x] 5.2 Run the manual integration pass: keyboard opens on tap and hides on the IME search
  action, X only appears with text, the filter action changes nothing, both no-results messages
  appear, Matches/Settings/editors keep their old bar, and the field still fits a narrow screen.
  Record the result. Result: passed on emulator-5554, including rotation and a 720 px wide screen.
- [x] 5.3 Run `./gradlew :app:testDebugUnitTest` and `./gradlew :app:assembleDebug`. Both must
  pass before the change is ready for review.

## Workflow follow-up

- Archive the change after the project's review requirements are satisfied.
