# Proposal

## Why

The main screen search field clears the query correctly when the user taps the clear (`x`)
action, but if the keyboard is closed at that moment the field stays unfocused and no keyboard
appears. The user then has to tap the field again before typing, which breaks the expected
"clear then keep searching" flow.

## What Changes

- The clear (`x`) action in the main search field keeps clearing the query and restores the
  complete list.
- After clearing, the search field keeps or regains input focus and the soft keyboard is
  requested to open, so the user can immediately type a new query.
- The clear action remains visible only while the query is non-empty and does not navigate away
  from the current tab.
- No change to matching, filtering, paging, or the per-tab query state.

## Capabilities

### New Capabilities

- `ui/list-search`: the list search capability. Its main spec does not exist yet (the earlier
  `add-list-search` change was archived without its delta being synced to `openspec/specs/`), so
  this delta restates the capability from that archived delta and changes the clear-action
  requirement: after clearing, the search field is refocused and the soft keyboard is shown.

### Modified Capabilities

- None.

## Impact

- `app/src/main/java/com/guimor/tennisumpire/ui/designsystem/MainSearchField.kt` (clear action
  handling, focus requester and keyboard controller usage).
- `app/build.gradle.kts`: add `androidTestImplementation(libs.androidx.room.testing)` (test-only) so
  the existing `MigrationTest` and the new instrumented test compile and run.
- No changes to the ViewModels, repositories, navigation, resources, or production dependencies.
- Behavior applies to the Players and Rules tabs because they share `MainSearchField` through
  `MainSearchTopAppBar`.
