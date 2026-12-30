# Design

## Context

See `proposal.md` - Why. The match data layer (`Match`, `MatchParticipant`, `MatchSet`,
`MatchRepository`, `MatchWithDetails`) and the `data/match-results` spec already exist. Room is at
version 9 with schema export enabled and the project's policy is to bump the version without a
migration because there are no production installs. Player, rule, and match data are soft-deleted;
active reads already filter deleted rows.

Forms in the project follow the `(uiState, onEvent)` contract, with ViewModels emitting typed
effects, `OperationMessages` for snackbars, `UiEffectChannel` for navigation, and a
`savedSnapshot` to detect unsaved changes (see `EditOrNewPlayerViewModel` and
`EditOrNewRuleViewModel`). Rules are a bounded `Flow<List<Rule>>`; players are unbounded and use
Room `PagingSource` + `Pager` (see `PlayersViewModel`). The existing `FormDurationPicker` is
minutes:seconds (max 59:59) and cannot be reused for match duration without changing rule-timer
behavior. `FormDropDownMenuWithSearch` accepts a full `List<T>`, and there is no paged searchable
picker.

## Goals / Non-Goals

**Goals:**
- A creation form matching the other feature forms, ready to accept edit mode and the future
  result section without restructuring.
- Reuse existing design-system form controls where their behavior fits; add only the duration and
  paged-player controls that do not exist.
- Persist optional match duration while leaving the rest of the match storage intact.

**Non-Goals:**
- Score/set entry, automatic winner calculation from a rule, and the result section UI.
- Connecting an edit-result route; only the ViewModel/state/edit initialization path is prepared.
- Winner/rule persistence while a rule is selected (blocked until the result section exists).

## Decisions

### 1. Form feature layout
Create `feature/results/form/` with `EditOrNewResultUiState`, `ResultFormEvent`,
`ResultFormEffect`, `EditOrNewResultViewModel`, `EditOrNewResultRoot`, `EditOrNewResultScreen`,
`ResultFormValidator`, form mappers, and requestable field IDs. The ViewModel uses a Hilt assisted
factory with `@Assisted matchUid: Int?` like `EditOrNewPlayerViewModel`; creation passes `null`.
`NavigationRoot`'s existing `NewResult` entry renders `EditOrNewResultRoot(matchUid = null)`. The
edit route and its entry are left for the edit change.

`Match` cannot be saved without a winner or rule at the moment; the state carries the same field
shapes used by other forms (`FormFieldData`/`FormFieldDataType`) so validation, `firstInvalidField`,
`saveAttempt`, `isSaving`, and unsaved-changes behavior match the existing forms.

### 2. Match duration storage and picker
Add `durationMinutes: Int? = null` to `Match` (`@ColumnInfo(name = "duration_minutes")`) and bump
`AppDatabase` to version 10, exporting the schema JSON. No migration is added, following project
policy. `FakeMatchRepository` and any builders get the new nullable field; existing constructor
calls remain source-compatible via the default.

Add `FormDurationPicker` sibling `FormHoursMinutesPicker` in `ui/designsystem/`:
- takes `totalMinutes: Int?`, `onMinutesChange: (Int?) -> Unit`, and an optional label;
- renders a pill showing the formatted value or the localized unset text;
- opens a dialog with two `ScrollField` wheels (hours 0–23, minutes 0–59) plus a clear action
  that returns `null`; confirming returns `hours * 60 + minutes` (0–1439);
- stores only total minutes in the form and converts at the form boundary.

Alternative: generalize `FormDurationPicker` to configurable units. Rejected to avoid changing
the rule-timing picker contract and its tests.

### 3. Forms, players, and rules widgets
- **Match type:** existing `FormSingleChoiceSegmentedButtonRow` with `MatchType` options.
- **Date:** extend `FormDateField` so `DatePicker` opens with the current field date
  (`initialSelectedDateMillis`) and the trailing calendar icon opens the picker too; keep the
  existing `FormFieldDataType<LocalDate>` contract.
- **Surface:** reuse `FilterChipGroup` as single-selection; selected set is `setOf(surface)` or
  empty, and toggling the selected chip clears it to `null`.
- **Rule:** reuse `FormDropDownMenuWithSearch` with `required = false`, options from
  `RuleRepository.getAllRules()` held in the ViewModel state, searching by rule name. Selecting
  the none row clears `ruleId`.
- **Players:** add a new `FormPagedPlayerPicker` in `ui/designsystem/` that receives
  `LazyPagingItems<Player>` (or a paged item provider), search query/callback, selected slot
  label, selected player, excluded player IDs, and callbacks. It renders a modal bottom sheet
  with a search field, a "None" row, and a paged `LazyColumn`. At most one slot picker is open at
  a time; the open slot is UI-only state in the screen. The screen receives `LazyPagingItems` as
  the declared paging exception, collected in the Root from a ViewModel `Flow<PagingData<Player>>`
  built like `PlayersViewModel` (debounced query, `Pager(getAllPlayers())`, in-memory `filter` with
  the existing player name query). Players already selected in another slot are filtered out of
  the results, and the ViewModel also rejects duplicates as a guard.

Slot mapping: singles slot 1 → `TEAM_ONE` slot 1, slot 2 → `TEAM_TWO` slot 1; doubles slots 1–2
→ `TEAM_ONE` slots 1–2, slots 3–4 → `TEAM_TWO` slots 1–2. Switching to singles clears slots 3–4
in the ViewModel. Unselected slots are still represented in saved participants with null
`playerUid`/`displayName`; selected players store both `playerUid` and the full name as
`displayName` so a later player purge preserves the visible name. The UI falls back to localized
`Player 1..4` labels when both are absent.

### 4. Winner and save eligibility
`ruleId == null` shows a manual winner selector (`FormSingleChoiceSegmentedButtonRow` or
equivalent two-option control) labeled with the two team compositions (`Player 1 & Player 2` vs
`Player 3 & Player 4`, or the selected names). `TeamSide` is stored in the form state and
validated as required when no rule is selected.

When `ruleId != null`, replace the winner selector with informative text explaining that the
winner comes from the result, and disable the save button. The save button is also disabled while
`isSaving`. In this change saving is only reachable with no rule and a manual winner; it creates a
`MatchWithDetails` with `status = COMPLETED`, `ruleId = null`, no sets, participants from the
slot mapping, and the selected optional fields. On success show the existing match/result
creation message and emit `NavigateBack`; on failure keep the screen open and show the error
through `OperationMessages`/`UiMessageManager`. Navigation back with changes uses the same
`UnsavedChangesDialog` flow and snapshot pattern as the player/rule forms.

### 5. Validation
- Date: required (`ValidationError.IS_REQUIRED`), revealed via `bringIntoViewRequester` on save
  attempt.
- Winner: required only when no rule; invalid attempts reveal the winner control.
- All other fields are optional; players are valid unselected, duration/surface/rule may be null.
- The date has no future-date restriction.

### 6. Strings and tests
All new labels, placeholders, validation messages, duration/player-picker copy, and winner team
labels go in `values/strings.xml` and `values-es/strings.xml`.

Tests follow `docs/agents/testing.md`:
- L1: duration minutes ↔ hours/minutes conversion and bounds, participant slot mapping for both
  types, duplicate-player and type-switch rules, validator for date/winner, form-to-match mapper.
- L2 ViewModel: creation defaults, each event, search debounce/paging latest query if applicable,
  rule selection hides winner and disables save, save success/effects/messages, missing date and
  missing winner first-invalid behavior, unsaved-changes dialog, edit initialization.
- Data: `FakeMatchRepository`/schema compile and any existing match tests updated for the new
  column; no new `androidTest` suites.

## Risks / Trade-offs

- [Room version bump without migration breaks existing installs] → Accepted project policy for
  this stage; document in the schema export and keep the change limited to version 10.
- [Paged picker filters loaded pages in memory, so a search only finds players in pages loaded so
  far] → Same behavior as the existing Players list, accepted for consistency; paging continues
  loading further matches.
- [Saving COMPLETED matches with no sets is temporarily possible] → Only for the no-rule path and
  documented as an interim state until the result UI lands; the future result section will supply
  sets before persistence.
- [Rule-selected results cannot be saved yet] → Explicit UI guidance and disabled save; resolved
  by the next change adding the result section, without changing the form contract.
- [FormDateField changes could affect the player form] → Changes are additive defaults (initial
  picker date from the current value, clickable icon) and covered by existing player-form tests.
