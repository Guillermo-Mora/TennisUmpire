# Design

## Context

See `proposal.md` for motivation. The current presentation layer already has the
pieces this design builds on: Roots own navigation, `UiEffectChannel` delivers
one-shot effects, `UiMessageManager` carries app-wide snackbars, and the two form
screens already use sealed events. Compose + Navigation 3 + Hilt + Room are in
place, and Paging 3 is already wired for players.

Constraints that shape the approach:

- Tests must run on the project SDK; no SDK override. L1/L2 tests are mandatory,
  use `MainDispatcherRule`, virtual time, builders and hand-written fakes.
- `docs/testing.md` is the test contract and is updated by this change.
- No existing specs; `ui/mvi-contract` is the first capability.
- The app is local, single-user, and has no remote source.

## Goals / Non-Goals

**Goals:**

- One state object and one event callback at the screen boundary. Roots own the
  ViewModel, navigation and effects.
- ViewModels expose one `uiState`, a private event handler body, and nothing else
  beyond documented exceptions.
- Save is a state-driven event; set-rule edits are nested events; identity lives
  in state rather than as a public ViewModel property.
- Paging where the collection is unbounded (players, future matches), a complete
  `Flow<List>` inside the state where it is a bounded catalog (rules).
- Tests and `docs/testing.md` migrated to the new contract.

**Non-Goals:**

- No `MainViewModel`: the main shell is navigation, not business state.
- No `AppStartViewModel` or removal of the `runBlocking` startup read in this
  change; it is a follow-up.
- No matches implementation, no database schema change, no new dependency.
- No L4/L5 test suites.

## Decisions

### D1 - MVI-E: state plus a one-shot effects channel

Each Root collects `uiState` and `effects`, passes only `uiState` and `onEvent`
to the screen, and maps effects to navigation.

Alternative: state-only effects (`uiState.effect` plus a consume event). Rejected
because it adds a round trip on every navigation, re-emission risk after
configuration changes, and extra test scaffolding for no user-visible gain.

### D2 - Paging follows data boundedness

Players and future matches are unbounded and keep/use Paging. Rules are a bounded
catalog and move to `Flow<List<Rule>>` inside `RulesUiState`.

Alternatives: Paging everywhere (keeps one list pattern but forces the exception
on a catalog that cannot grow) or `Flow<List>` everywhere (simplest state but
discards working paging, loses headroom for players, and matches would
reintroduce Paging anyway).

The repository interfaces document the split: unbounded collection → paging
source, bounded catalog → `Flow<List>`.

### D3 - Paging handle is a declared UI exception

`PagingData` cannot live in a value state, so the Root converts the ViewModel's
paging stream to `LazyPagingItems` and passes it to the screen next to the state
and the event callback. `scrollBehavior` is passed the same way because the top
app bar lives in `MainScaffold`.

Alternative: put a `Flow<PagingData<T>>` field inside the state. Rejected because
a flow is not a value, breaks equality and replay semantics, and hides that the
screen depends on a Compose paging handle.

### D4 - Save is an event; validation result lives in state

Form state gains `saveAttempt: Int` and `firstInvalidField: FieldID?`. The screen
reacts to `saveAttempt` with `LaunchedEffect` and reveals the field. The counter
distinguishes two failed saves on the same field without a consume event.

Alternatives: keep `onSave(): FieldID?` (less churn but keeps a third screen
parameter and return-value tests) or a `requestedField` plus a consume event
(extra round trip; the counter is simpler).

### D5 - Set-rule edits use a nested event

`OnSetRulesChange(section, event)` carries a `SetRulesEvent` describing the changed
field, and the section composables wrap their callback with the section. This
turns 20 callback entries into 10 events and keeps one `onEvent` at the screen.

Alternatives: 20 flat events (verbose, duplication) or keeping the callback bundle
(breaks the contract).

### D6 - Effects are typed per feature

Each feature declares its own effect interface extending the existing `UiEffect`
marker. `UiEffectChannel` and `EffectRecorder` keep working.

Alternative: one global effect type with every navigation variant. Rejected
because it couples features and turns the effect type into a route registry.

### D7 - Settings exposes one state

`SettingsUiState(preferences: UserPreferences)` keeps the existing loading-aware
preferences type, with the theme derived from it. `PreferencesEvent` moves to the
settings feature as `SettingsEvent`. `MainActivity` reads the theme from the same
state so no second public flow remains.

Alternatives: keep `userUserPreferences` and `theme` as two flows (violates single
state) or flatten preferences into primitive fields (more churn, loses the
loading state and the existing `PreferencesForm` shape).

### D8 - Onboarding pager stays in the UI

The `PagerState` leaves the ViewModel. The screen remembers the pager, the page
count is constant, and completion writes preferences through the settings event.
The Root decides when to navigate to main.

Alternative: keep `currentPage` in the ViewModel and sync it with a
`LaunchedEffect`. Rejected because it duplicates Compose state and invites update
loops for no business benefit.

### D9 - Identity belongs to state, not the public API

`playerUid` and `ruleUid` are read from state or from the Root's navigation
argument. Domain events on detail screens carry no id because the ViewModel
already owns it; list events carry the item id because list items come from data.
This removes the `uiState.rule?.uid ?: 0` fallback and the `viewModel.playerUid`
access.

### D10 - Rules data layer returns a flow

`RuleDao.getAllRules()` and `RuleRepository` return `Flow<List<Rule>>`; the test
fake becomes a `MutableStateFlow` so toggle and delete are observable. Players
keep `PagingSource`. No Room schema change.

### D11 - Naming and deferred polish

New events use the `On...` intent prefix (`OnSave`, `OnDeletePlayer`,
`OnBackPressed`). The two existing form event interfaces keep their current
`...Changed` names: they are already event-only, and renaming them would add
churn without changing behavior. The rules state does not gain an `isLoading`
field in this change; no behavior here depends on it.

## Target shapes

| Feature | State | Events | Effects | Declared exception |
| --- | --- | --- | --- | --- |
| Settings | `SettingsUiState(preferences)` | `SettingsEvent` | none | startup read |
| Onboarding | pager in UI | minimal | navigate | `PagerState` |
| Players | none until search exists | `PlayersEvent` | navigation | `LazyPagingItems` |
| Rules | `RulesUiState(rules)` | `RulesEvent` | navigation | none |
| Player profile | `PlayerProfileUiState(playerUid, player, formats)` | `PlayerProfileEvent` | navigation | none |
| Rule details | `RuleDetailsUiState(rule)` | `RuleDetailsEvent` | navigation | none |
| Player form | `EditOrNewPlayerUiState(..., isEditing, saveAttempt, firstInvalidField)` | `PlayerFormEvent` | navigation | none |
| Rule form | `EditOrNewRuleUiState(..., isEditing, saveAttempt, firstInvalidField)` | `EditOrNewRuleEvent` + `SetRulesEvent` | navigation | none |
| Main | none | none | none | no ViewModel |

Screen shape once migrated:

```kotlin
FeatureScreen(
    uiState = uiState,
    onEvent = onEvent,
    // declared UI exceptions only:
    // players: players: LazyPagingItems<Player>
    // lists: scrollBehavior: TopAppBarScrollBehavior
)
```

## Risks / Trade-offs

- `stateIn(WhileSubscribed)` needs an active collector in tests → collect in
  `backgroundScope` after creating the ViewModel.
- Fakes return snapshots, so reactive assertions fail → convert rule and player
  fake flows to `MutableStateFlow` while keeping the no-argument constructors used
  by previews.
- Paging and a future player search require rebuilding the Pager → derive the
  paging stream from a single filters flow with `flatMapLatest` and `cachedIn`.
- Removing `onSave` changes the testing contract → update `docs/testing.md` in the
  same phase as the forms.
- Rules switching to a complete list may flash the empty state on first frame →
  optional `isLoading` field can be added when the search work lands.
- Large surface area → migrate one feature per phase, keeping
  `:app:assembleDebug` and `:app:testDebugUnitTest` green between phases.
- `getUserSettingsValue()` still blocks in `NavigationRoot` → explicitly out of
  scope; follow-up `AppStartViewModel`.

## Migration Plan

1. Settings: `SettingsEvent`, `SettingsUiState`, theme derived, Root two-parameter
   screen. This fixes the reference shape.
2. Rules: `Flow<List<Rule>>` through DAO, repository and fake; `RulesUiState` and
   `RulesEvent`; first pure MVI list.
3. Players: paging stream plus events and effects; screen gets `LazyPagingItems`
   and shared scroll behavior as declared exceptions.
4. Player profile and rule details: state-only identity, events for
   toggle/delete/edit, navigation effects, remove ViewModel from screens.
5. Player form and rule form: `OnSave` with `saveAttempt`/`firstInvalidField`,
   `SetRulesEvent`, `isEditing` in state.
6. Onboarding: pager into the screen, completion through settings, Root
   navigation.
7. Tests and docs: migrate the three ViewModel suites, add the new suites, update
   `docs/testing.md`.

Each phase is independent enough to revert on its own; no database migration is
involved.
