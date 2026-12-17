# Tasks

## 1. Settings (reference shape)

- [x] 1.1 Move `PreferencesEvent` to `feature/settings/SettingsEvent` and add `SettingsUiState` with `preferences` plus a derived `theme`; verify `./gradlew :app:assembleDebug` compiles and no reference to `data.preferences.PreferencesEvent` remains.
- [x] 1.2 Refactor `SettingsViewModel` to one `uiState`, private mutators and one `onEvent`, keeping `getUserSettingsValue()` as the documented startup exception; verify no public mutating method remains and `./gradlew :app:assembleDebug` passes.
- [x] 1.3 Refactor `SettingsRoot`/`SettingsScreen` and `OnboardingSettingsRoot`/`OnboardingSettingsScreen` to `uiState` + `onEvent`, reading the snackbar from `LocalSnackbarHostState`; verify neither screen has a ViewModel parameter.
- [x] 1.4 Read the theme from `SettingsUiState` in `MainActivity`; verify the app compiles and the theme still switches at runtime.
- [x] 1.5 Add `SettingsViewModelTest` covering the loading state, theme/height/weight changes and `OnFinishOnboarding` with `FakePreferencesDataStore`; verify `./gradlew :app:testDebugUnitTest --tests "*SettingsViewModelTest"`.
- [x] 1.6 Update `docs/testing.md` with the `(uiState, onEvent)` screen contract and the declared exceptions; verify the document matches the migrated Settings screen and its checklist line.

## 2. Rules (bounded catalog)

- [x] 2.1 Change `RuleDao.getAllRules()`, `RuleRepository` and its implementation to return `Flow<List<Rule>>`, and make `FakeRuleRepository` a `MutableStateFlow`; verify `./gradlew :app:assembleDebug` and `./gradlew :app:testDebugUnitTest --tests "*FakeRepositoriesTest"`.
- [x] 2.2 Add `RulesUiState` and `RulesEvent`; rewrite `RulesViewModel` with one `uiState`, private mutators and effects; verify no public mutating method remains.
- [x] 2.3 Refactor `RulesRoot`/`RulesScreen` to `uiState` + `onEvent` + the shared `scrollBehavior` exception; verify the screen has no ViewModel and the list still renders in preview.
- [x] 2.4 Add `RulesViewModelTest` for state emission, favourite toggle, delete success/failure messages and the navigate-back effect; verify `./gradlew :app:testDebugUnitTest --tests "*RulesViewModelTest"`.
- [x] 2.5 Update `docs/testing.md` to state that bounded catalogs load as a complete list and unbounded collections use paging; verify the document names rules as the flow case and players/matches as the paging case.

## 3. Players (paging exception)

- [x] 3.1 Add `PlayersEvent` and `PlayersEffect`; rewrite `PlayersViewModel` with one `onEvent`, private mutators, effects and the unchanged paging stream; verify no public mutating method remains.
- [x] 3.2 Refactor `PlayersRoot`/`PlayersScreen` to `LazyPagingItems` + `scrollBehavior` + `onEvent`; verify the screen has no ViewModel and the list still renders in preview.
- [x] 3.3 Add `PlayersViewModelTest` for favourite toggle, delete success/failure messages and effects; verify `./gradlew :app:testDebugUnitTest --tests "*PlayersViewModelTest"`.

## 4. Player profile

- [x] 4.1 Add `PlayerProfileEvent` and `PlayerProfileEffect`; put `playerUid` in the state, remove the unused mutable state, combine the player flow with preferences, and make the player fake flows reactive; verify a state-combination test passes.
- [x] 4.2 Refactor `PlayerProfileRoot`/`PlayerProfileScreen` to `uiState` + `onEvent` and move edit navigation to an effect; verify the screen has no ViewModel and no `viewModel.playerUid` access remains.
- [x] 4.3 Migrate `PlayerProfileViewModelTest` and add toggle/delete/edit-effect tests; verify `./gradlew :app:testDebugUnitTest --tests "*PlayerProfileViewModelTest"`.

## 5. Rule details

- [x] 5.1 Add `RuleDetailsEvent` and `RuleDetailsEffect`; derive the state from the rule flow, remove the unused mutable state and expose `ruleUid` through the state; verify a state test passes.
- [x] 5.2 Refactor `RuleDetailsRoot`/`RuleDetailsScreen` to `uiState` + `onEvent` and remove the `rule?.uid ?: 0` fallback; verify the screen has no ViewModel and edit/delete use events.
- [x] 5.3 Add `RuleDetailsViewModelTest` for state, favourite toggle, delete success/failure, navigate-back and edit effects; verify `./gradlew :app:testDebugUnitTest --tests "*RuleDetailsViewModelTest"`.

## 6. Player form

- [x] 6.1 Add `isEditing`, `saveAttempt` and `firstInvalidField` to the player form state and replace `onSave` with an `OnSave` event; verify a failed save sets the first invalid field without writing and a valid save writes.
- [x] 6.2 Refactor `PlayerFormRoot`/`PlayerFormScreen` to `uiState` + `onEvent`, derive the title/button text from `isEditing` in the screen and reveal invalid fields from `saveAttempt`; verify the screen has no ViewModel and no `onSave`.
- [x] 6.3 Migrate `EditOrNewPlayerViewModelTest` to `OnSave` plus state assertions; verify `./gradlew :app:testDebugUnitTest --tests "*EditOrNewPlayerViewModelTest"`.
- [x] 6.4 Update the `docs/testing.md` contract to remove `onSave` and describe the state-driven save; verify the document matches the migrated form screen.

## 7. Rule form

- [x] 7.1 Add `isEditing`, `saveAttempt` and `firstInvalidField` to the rule form state and replace `onSave` with an `OnSave` event; verify a failed save sets the first invalid field without writing and a valid save writes.
- [x] 7.2 Add `SetRulesEvent` and `OnSetRulesChange(section, event)` and remove `SetRulesFormCallbacks`; verify global and deciding changes stay scoped to their section.
- [x] 7.3 Refactor `RuleFormRoot`/`RuleFormScreen` to `uiState` + `onEvent`, derive the title/button text from `isEditing` and pass the section wrapper to the set-rule sections; verify the screen has no ViewModel, no callback bundle and no `onSave`.
- [x] 7.4 Migrate `EditOrNewRuleViewModelTest` to `OnSave` and the nested set-rule events; verify `./gradlew :app:testDebugUnitTest --tests "*EditOrNewRuleViewModelTest"`.

## 8. Onboarding

- [x] 8.1 Move `PagerState` into the onboarding screen, remove or reduce `OnboardingViewModel` to a non-Compose value and dispatch page intents as events; verify no Compose runtime type remains in the ViewModel.
- [x] 8.2 Wire onboarding completion through `SettingsEvent` and Root navigation; verify the flow reaches main after the preferences write and the preview still renders.

## 9. Integration

- [x] 9.1 Run `./gradlew :app:testDebugUnitTest`; verify the whole suite passes.
- [x] 9.2 Run `./gradlew :app:assembleDebug`; verify the APK builds.
- [x] 9.3 Search screens for `viewModel` parameters and ViewModels for public mutating methods; verify only the declared exceptions remain.
- [x] 9.4 Run `openspec validate migrate-mvi-event-contract --strict`; verify the change validates.

## Workflow follow-up

- Archive the change after the project review requirements are satisfied.
- Open a follow-up change for `AppStartViewModel` to remove the `runBlocking` startup read.
