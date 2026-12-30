# Proposal

## Why

Matches and results already have durable storage, but `NewResultScreen` is an empty placeholder,
so there is no way to create a completed result manually. The result form needs to exist now and
be structured so the same form can later edit a stored result and accept the still-deferred
score/result section.

## What Changes

- Add a reusable `EditOrNewResult` form feature under `feature/results/form/` following the
  `(uiState, onEvent)` contract and the existing player/rule form patterns (`savedSnapshot`,
  unsaved-changes dialog, assisted `matchUid` factory, typed effects). Only creation is wired in
  this change; editing routes and the score/result section are deferred.
- Add the creation fields:
  - match type (`SINGLES` default, `DOUBLES`), using the existing segmented button row;
  - date (required, defaults to today) through `FormDateField`, with initial-date and calendar
    icon fixes;
  - optional duration in hours and minutes through a new `FormHoursMinutesPicker` (0–23 h 59 min,
    with a clear action);
  - optional surface using `FilterChipGroup` single-selection with toggle-off;
  - four optional player slots in doubles, two in singles, chosen through a new
    `FormPagedPlayerPicker` (bottom sheet, paged `Player` list, integrated search, "None" option);
  - optional rule chosen from the active rules flow with integrated search using
    `FormDropDownMenuWithSearch`;
  - manual winner selection between the two teams only when no rule is selected.
- Enforce the form rules: unselected players are valid and display localized `Player 1..4`
  labels; doubles participants are `Player 1 + Player 2` versus `Player 3 + Player 4`; switching
  to singles clears slots 3 and 4; the same player cannot occupy two slots.
- Allow saving only when no rule is selected and a manual winner is chosen. Save creates a
  `COMPLETED` result. With a rule selected, saving stays disabled and the form explains that the
  winner will be resolved when the result section exists.
- Persist optional match duration as `Match.durationMinutes: Int?`, bumping Room to version 10
  and updating match storage, fakes, and the `data/match-results` specification.
- Add all user-facing copy to `values/strings.xml` and `values-es/strings.xml`.

## Capabilities

### New Capabilities

- `results/result-form`: The creation/edit result form behavior: field defaults, optional
  selections, paged player picking, rule/winner interaction, validation, saving eligibility, and
  editing-ready form lifecycle.

### Modified Capabilities

- `data/match-results`: Match records gain an optional stored duration in minutes.

## Impact

- New code under `feature/results/form/` and wiring of the existing `NavRoutesRoot.NewResult`
  entry in `NavigationRoot`.
- New design-system components `FormHoursMinutesPicker` and `FormPagedPlayerPicker`; small
  updates to `FormDateField`.
- `Match` Room entity/schema (version 9 → 10), match repository/test fakes, and
  `openspec/specs/data/match-results/spec.md`.
- New strings in English and Spanish; JVM unit tests for validator, ViewModel, and form logic.
