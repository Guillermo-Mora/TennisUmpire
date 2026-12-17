# Spec Delta

## Purpose

Defines the presentation contract every feature follows: one state and one event
channel at the screen boundary, Root-owned navigation and effects, and the
explicit exceptions that Compose and Paging require.

## ADDED Requirements

### Requirement: Screen reads one state and emits one event

A feature screen SHALL receive its complete presentation state through a single
state object and SHALL communicate user intent through a single event callback.
A screen MUST NOT receive a ViewModel, collect a state flow, or invoke ViewModel
methods directly.

#### Scenario: Screen renders from its state

- **WHEN** a screen is composed with a presentation state
- **THEN** everything it displays comes from that state and no other state source
- **AND** changing the state is the only way to change what it displays

#### Scenario: User action becomes an event

- **WHEN** the user taps a destructive action on a list item
- **THEN** the screen invokes the event callback with the matching event
- **AND** the screen does not perform the mutation itself

#### Scenario: Migrated screen has no ViewModel parameter

- **WHEN** a feature is migrated to the contract
- **THEN** its screen signature contains exactly one state parameter and one
  event parameter, apart from the documented UI exceptions
- **AND** no ViewModel parameter remains

### Requirement: One presentation state per feature

A feature that owns presentation state SHALL expose exactly one state type that
contains every value its screen renders. When more than one source feeds that
state, the sources SHALL be combined into it instead of being exposed as
parallel public flows.

#### Scenario: Profile combines player and preferences

- **WHEN** a player profile is shown
- **THEN** the player, the height format and the weight format arrive in one
  state object
- **AND** a preference change updates that same state without reloading the
  player

#### Scenario: Settings exposes one state

- **WHEN** the settings screen reads its data
- **THEN** height format, weight format, theme and onboarding status arrive in
  one state object
- **AND** the app theme is derived from that state rather than from a second
  public flow

### Requirement: Behaviour is reachable only through events

Every ViewModel operation that changes state, persists data, validates input or
emits a message SHALL be reachable through the single event entry point.
Mutating methods SHALL be private, except for the documented exceptions.

#### Scenario: Event updates state and messages

- **WHEN** an event is dispatched
- **THEN** the resulting state change, message or effect is produced by the
  ViewModel's private handling of that event
- **AND** no public method was needed to trigger it

#### Scenario: Public surface stays minimal

- **WHEN** a ViewModel is inspected
- **THEN** its public surface is limited to the state, the effects stream, the
  event entry point, an assisted factory where present, and the documented
  exceptions

### Requirement: Navigation is a Root concern

One-shot outcomes such as navigating back or opening an editor SHALL be delivered
as effects. Only the Root SHALL consume those effects and perform navigation. A
screen MUST NOT know routes or navigate on behalf of a ViewModel outcome.

#### Scenario: Delete success navigates back

- **WHEN** a delete event succeeds
- **THEN** the ViewModel emits a navigate-back effect
- **AND** the Root performs the navigation
- **AND** the screen never receives a navigation route

#### Scenario: System back becomes an event

- **WHEN** the user presses system back on a feature
- **THEN** the Root forwards it as a back event
- **AND** the ViewModel decides whether to emit a navigate-back effect

### Requirement: Save is a state-driven event

Saving a form SHALL be an event. When validation fails, the state SHALL expose
the number of save attempts and the first invalid field so the screen can reveal
it. A save call MUST NOT return a value to the caller.

#### Scenario: Invalid save exposes the first invalid field

- **WHEN** the user saves a form with a blank required field
- **THEN** the state marks that field invalid
- **AND** the state records the save attempt and the first invalid field
- **AND** no repository write occurs

#### Scenario: Repeated invalid save can be re-revealed

- **WHEN** the user saves again without fixing the same field
- **THEN** the save attempt counter increases
- **AND** the first invalid field stays available to the screen

#### Scenario: Valid save persists and reports outcome

- **WHEN** the user saves a valid form
- **THEN** the repository write happens
- **AND** a success message and a navigate-back effect are produced

### Requirement: Set-rule edits are events

Edits to the global or deciding set rules SHALL be expressed as events that carry
the section and the specific change. Callback bundles for the set-rule sections
MUST NOT remain part of the screen contract.

#### Scenario: Global set rule change stays scoped

- **WHEN** the user changes a value in the global set-rules section
- **THEN** only the global section of the form state changes
- **AND** the deciding section is unchanged

#### Scenario: Deciding set rule change stays scoped

- **WHEN** the user changes a value in the deciding set-rules section
- **THEN** only the deciding section of the form state changes

### Requirement: List loading follows data boundedness

Collections with no practical bound SHALL load incrementally through paging.
Bounded catalogs SHALL load as a complete list inside the feature state. The
strategy SHALL follow how the data grows, not a single habit applied to every
list.

#### Scenario: Bounded catalog loads as a complete list

- **WHEN** the rules list is shown
- **THEN** the rules arrive as a complete list inside the rules state
- **AND** the screen receives no paging handle

#### Scenario: Unbounded collection loads incrementally

- **WHEN** the players list is shown
- **THEN** the player repository is paged
- **AND** the screen receives a paging handle as a documented UI exception

#### Scenario: Future match list is paged

- **WHEN** the match list is implemented
- **THEN** it loads through paging because match history has no practical bound

### Requirement: Compose-only values stay in the UI

Values that only exist for Compose, such as a pager position or a scroll
behavior, SHALL live in the UI. A ViewModel MUST NOT hold a Compose runtime type.

#### Scenario: Onboarding pager stays in the UI

- **WHEN** the onboarding pager changes page
- **THEN** the pager position is owned by the screen
- **AND** the onboarding ViewModel holds no pager object

#### Scenario: Shared app-bar scroll behavior is a UI parameter

- **WHEN** a list screen is rendered inside the main scaffold
- **THEN** the shared scroll behavior is passed as a UI-only parameter
- **AND** it is not part of the presentation state

### Requirement: Exceptions are declared in the contract documentation

Each deviation from the two-parameter screen contract SHALL be documented
alongside the contract. Undocumented exceptions MUST NOT be introduced.

#### Scenario: Exception list is complete

- **WHEN** a contributor adds a screen parameter that is not the state or the
  event callback
- **THEN** the parameter is either a declared UI exception or the change is
  rejected in review
- **AND** the documented exception list names the paging handle, the shared
  app-bar scroll behavior, the one-shot effects stream and the startup
  preferences read
