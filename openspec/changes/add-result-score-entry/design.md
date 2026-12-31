# Design

See proposal.md for motivation and specs/results/result-form/spec.md for the behavior contract.

## Context

The result form in `feature/results/form` already edits date, surface, duration, match type, and
participants, validates required fields, tracks unsaved changes, and saves through
`ResultFormMapper` to `MatchRepository`. It currently loads rules through `RuleRepository`, shows
a rule picker, and requires a manual winner when no rule is selected; the mapper always saves
`ruleId = null` and an empty set list.

The data layer already stores ordered sets via `MatchSet`:

- games sets use `teamOneGames` / `teamTwoGames` and leave tiebreak points null;
- tiebreak sets use `teamOneTiebreakPoints` / `teamTwoTiebreakPoints` and leave games null;
- `MatchRepository.insertMatch` / `editMatch` already persist the set list atomically.

`Match.winnerSide` is nullable and `Match.status` can be `COMPLETED`, so a stored draw needs no
schema change. The form contract is `(uiState, onEvent)`; screens never hold a ViewModel.

## Goals / Non-Goals

**Goals:**

- Add a rule-free score section with typed set columns, numeric cells, derived winners, visual
  highlighting, validation, and persistence in the existing match-set shape.
- Remove the rule picker and manual winner from the result form while preserving an existing
  match's stored rule reference on edit.
- Keep scoring, derivation, and mapping as pure logic that can be unit tested on the JVM.

**Non-Goals:**

- No data schema, DAO, repository, or navigation changes.
- No rule-driven score guidance or validation, no editing a set's type after creation, and no
  detailed tiebreak points for games sets.
- No results list/detail presentation work.
- No migration of old test results without sets (reinstall is acceptable).

## Decisions

### Score state model

Add a feature-local model in `feature/results/form`:

- `enum class ResultSetType { GAMES, TIEBREAK }`.
- `data class ResultSetEntry(type, teamOne: String, teamTwo: String, preservedTiebreakPoints?)`.

The list order is the set order, so no set-number field is exposed or shown. Scores are held as
strings because cells can be empty or partially edited; parsing and validation happen in pure
helpers. The add-set dialog visibility is UI-only state held in the screen (like the existing
selector state); confirming a choice sends an event to add a set.

The UI state gains `sets: List<ResultSetEntry>` (empty by default) and inline score error state.
Events add: `AddSet(type)`, `RemoveLastSet`, and `SetScoreChanged(setIndex, teamSide, value)`.
The ViewModel sanitizes each incoming value to at most two digits, caps adding at 9 sets, and
removes only the last set. `ResultFormSnapshot` includes `sets` so unsaved-change detection works.
`ResultFormSelectorState` and all rule/winner state and events are removed.

### Winner and label derivation

Pure feature helpers compute:

- `ResultSetEntry.setWinner(side): TeamSide?` when both scores parse and differ; null for
  incomplete or equal scores.
- `MatchOutcome` (winner side, draw, or pending) from all complete sets: count set wins by
  comparing scores, tiebreak sets included, and return no outcome while any set is incomplete.
  Only a complete score with equal set wins produces a draw.

Mapping to persistence happens only after validation: winner side becomes `Match.winnerSide`, or
null for a draw; status is `COMPLETED`.

Team labels reuse `PlayerSlotSelection.displayName` and derive the short form by taking the
first token's initial plus the remaining tokens (`"Guillermo Mora"` → `"G. Mora"`); doubles are
joined with the existing `result_team_pair` string. Unselected slots keep the existing fallback
labels. This works for both newly selected players and participants loaded from storage.

### Validation and save flow

Replace manual-winner validation with score validation: at least one set, every set with both
cells filled with valid digits. Equal scores are valid. Date validation remains. Saving no longer
checks for a rule. On score failure, set a score error `UiText`, record a new
`EditOrNewResultRequestableFieldIDs.SCORE` as the first invalid field, and let the screen bring
the score section into view. Editing scores clears the error.

`ResultFormEvent.OnSave` proceeds when date and score are valid. `ResultFormMapper` maps sets by
index+1 and uses the derived winner; new results have no rule, while `ruleId` loaded from an
existing match is kept internally in state (not editable) and written back unchanged.

### Rule removal and dependency cleanup

Remove the rule picker section, rule search/filter code, `ResultFormEvent.RuleSelected`,
`ResultFormEvent.WinnerSideChanged`, manual winner UI, and `RuleRepository` from the ViewModel
and its rules flow. Remove obsolete rule/winner strings when unused; keep the stored `ruleId`
field in state solely for edit preservation. Existing result form tests are updated to drop the
rule repository and manual winner expectations.

### Score section UI

Place a `ResultScoreSection` after the Players section, using the existing divider and section
header treatment. Layout:

- A fixed-width label column with team one above team two.
- A horizontally scrollable area containing the header row (TB badges) and both score rows so
  columns stay aligned and scroll together.
- Each cell is a custom `BasicTextField` decoration box sized for a comfortable touch target
  with rounded corners, one border color for all states, and a thicker border only for focus.
  `KeyboardType.Number`, digit/length filtering, `Next`/`Done` actions, focus requesters and
  bring-into-view keep entry usable with the keyboard open; visible scroll area respects IME
  padding.

Empty state shows the labeled `Add set` button. With sets, `Add set` stays below the grid
(disabled at 9) and `Remove last set` removes the final column. The add dialog has two options
with examples: games set (e.g. 6-4) and tiebreak set (e.g. 11-9); all copy is localized in both
`strings.xml` files. Only tiebreak columns show a `TB` badge.

Highlighting uses theme containers: the winning cell animates its background, drawn or
incomplete cells keep the base background, and the match winner's team label shows a tinted
container plus an icon (non-color cue), with a short scale/color animation on change. A draw
shows a localized draw label and highlights neither team. No infinite or confetti animations.
Semantics describe the `TB` badge, set winners, and match winner/draw for accessibility.

### Edit loading and hidden tiebreak points

`stateFromMatch` loads stored sets in order: a set with games becomes a games column; a set with
tiebreak points and no games becomes a tiebreak column. Because the data model can store a normal
set with both games and tiebreak points, a loaded games set keeps its stored tiebreak points
internally and writes them back only if its game scores are unchanged; editing the games clears
them. This avoids losing future live-scoring detail without exposing it in the form.

## Risks / Trade-offs

- **Legacy results without sets** cannot be saved after editing other fields because saving now
  requires a score. Accepted: existing results are test data; no migration is needed.
- **Dropping hidden tiebreak points on edit** → preserve stored points for unchanged games sets as
  described above.
- **Horizontal scrolling and keyboard occlusion** → fixed team labels, synchronized scrolling,
  focus bring-into-view, and `imePadding`; keep cells compact and testable.
- **Two-digit scores** cap values at 99. This matches all configured rule limits and covers
  realistic scores; no wider input is needed.
- **Rule repository removal** changes ViewModel constructor and tests/fakes → update all result
  form tests and call sites in the same change; no other feature depends on the form's rule flow.

## Migration Plan

No database migration or data transformation. The stored match and set schema is unchanged.
Reinstall-based cleanup of old test results is assumed. Rollback is a code revert; data already
stored with sets remains compatible with the data layer.
