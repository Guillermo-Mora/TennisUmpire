# Proposal

## Why

The presentation layer sits between MVVM and MVI. Six screens still receive a
`ViewModel`, `SettingsViewModel` exposes two independent state flows, several
ViewModels expose public methods that mutate state, and the forms expose a
`onSave(): FieldID?` command plus two bundles of set-rule callbacks. This makes
state changes hard to trace, couples screens and tests to ViewModel internals, and
will get worse as search, filters, match tracking, and the unsaved-changes dialog
land.

The project already documents an `uiState`/`onEvent` contract in
`docs/testing.md`, but the rule-form migration stopped at the hard cases. This
change finishes that contract consistently, with the few exceptions that Compose
and Paging genuinely require.

## What Changes

- Every feature Root owns its ViewModel and passes the screen a single `uiState`
  and a single `onEvent`. Screens no longer receive a ViewModel.
- Each feature defines one sealed event interface (`SettingsEvent`,
  `PlayersEvent`, `RulesEvent`, `PlayerProfileEvent`, `RuleDetailsEvent`,
  `OnboardingEvent`, plus the existing form events).
- Each ViewModel exposes one `uiState` type, built with `combine` only where more
  than one source genuinely feeds it. All other ViewModel members become private,
  except `uiState`, `effects`, `onEvent`, assisted factories, and documented
  exceptions.
- One-shot effects (navigation) stay in a separate Root-consumed channel (MVI-E);
  screens never see them.
- **BREAKING**: `onSave(): FieldID?` becomes `OnSave` plus
  `saveAttempt`/`firstInvalidField` in the form state. Screens react with
  `LaunchedEffect` and the Root/navigation stays out of the form.
- **BREAKING**: `SetRulesFormCallbacks` disappear; set-rule edits become a nested
  `SetRulesEvent` carried by `OnSetRulesChange(section, event)`.
- **BREAKING**: `PreferencesEvent` moves to the settings feature as
  `SettingsEvent`; `SettingsViewModel` exposes one `SettingsUiState`.
- The rule list moves from Paging to a `Flow<List<Rule>>` because rules are a
  bounded catalog. The player list keeps Paging because players grow with match
  history, and the future match list will use Paging as well. The loading strategy
  is chosen by data boundedness, not by habit.
- The onboarding pager state moves back into the UI; the ViewModel no longer holds
  a `PagerState`.
- Tests are migrated to the event/state contract, and `docs/testing.md` is updated
  to describe the new screen shape and its declared exceptions.

## Capabilities

### New Capabilities

- `ui/mvi-contract`: the presentation contract for every feature - one `uiState`
  and one `onEvent` per screen, ViewModel encapsulation, Root-owned navigation and
  effects, state-driven form commands, and the documented exceptions (Paging
  handles, shared app-bar scroll behavior, the startup preferences read).

### Modified Capabilities

<!-- No existing specs in this project; this change introduces the first capability. -->

## Impact

- Features: all ViewModels, Roots and Screens under
  `app/src/main/java/com/guimor/tennisumpire/feature/`.
- Events and UI state: new/moved sealed interfaces and `UiState` types, plus
  `SettingsEvent` replacing `PreferencesEvent`.
- Data layer: only the rule catalog changes (`RuleDao.getAllRules()` and
  `RuleRepository`/implementation return `Flow<List<Rule>>`, and the test fake
  becomes reactive). Player and match paging stay untouched; no schema migration.
- Tests: the three existing ViewModel test files, new tests for Settings, Rules,
  Players and Rule details, and reactive fakes where state updates must be
  observed.
- Docs: `docs/testing.md` screen contract, exceptions, and paging guidance.
- Dependencies: no new libraries. Paging remains for players and future matches.
