# Spec Delta

## Purpose

Lets users find a player or a rule by typing in the top app bar, with matching that ignores case
and accents across both the paged players list and the bounded rules catalog.

## ADDED Requirements

### Requirement: Lists expose search in the top app bar

On the Players and Rules tabs, the top app bar SHALL show a persistent search field in the title
slot, with a filter action and the settings action to its right. The field SHALL fill the
available title width. No other screen SHALL change its top app bar.

#### Scenario: Players tab shows the search field

- **WHEN** the Players tab is displayed
- **THEN** the title slot contains the search field and the filter and settings actions follow it
- **AND** the tab name is no longer rendered as the bar title

#### Scenario: Rules tab shows the search field

- **WHEN** the Rules tab is displayed
- **THEN** the title slot contains the search field and the filter and settings actions follow it
- **AND** the tab name is no longer rendered as the bar title

#### Scenario: Other screens keep their title bar

- **WHEN** the Matches tab, Settings, or a player or rule editor is displayed
- **THEN** its top app bar keeps the existing title and actions
- **AND** it shows no search field

### Requirement: Typing filters without submitting

The displayed list SHALL update as the query changes, without a submit action. A bounded list
SHALL update immediately; a paged list MAY coalesce rapid changes so that only the latest query
determines the result.

#### Scenario: Query filters the list

- **WHEN** the user types a non-empty query
- **THEN** only items that match the query are displayed

#### Scenario: Rapid typing keeps the latest query

- **WHEN** the user changes the query several times before the paged result settles
- **THEN** the displayed players correspond to the latest query
- **AND** results for an older query are not shown

### Requirement: Matching ignores case and accents

Matching SHALL compare normalized text: Unicode NFD, combining marks removed and lowercased. A
value SHALL match when every whitespace-separated token of the query occurs in it. A blank query
SHALL match every item.

#### Scenario: Case does not matter

- **WHEN** the query is `nina`
- **THEN** `Nina` matches

#### Scenario: Accents in the query are ignored

- **WHEN** the query is `jose`
- **THEN** `José` matches

#### Scenario: Accents in the value are ignored

- **WHEN** the query is `josé`
- **THEN** `Jose` matches

#### Scenario: All tokens must match

- **WHEN** the query is `nina lar`
- **THEN** `Nina Larsson` matches
- **AND** `Nina Ruiz` does not match

#### Scenario: Rule names match by token

- **WHEN** the query is `tie break`
- **THEN** `Tiebreak rule` matches

#### Scenario: Blank query shows everything

- **WHEN** the query is empty or only whitespace
- **THEN** every item is displayed

### Requirement: Players remain paged while filtered

The players list SHALL remain incrementally loaded during search. A query change SHALL produce a
paged result containing only matching players, and paging SHALL continue to load further matches.
The feature MUST NOT switch the players collection to a complete in-memory list.

#### Scenario: Matches from later pages appear

- **WHEN** the query matches players that are not in the first loaded page
- **THEN** those players appear as paging loads further pages
- **AND** the screen still receives a paging handle

#### Scenario: Clearing restores the paged list

- **WHEN** the query is cleared
- **THEN** the complete players list is served through the same paged stream

### Requirement: Rules remain a bounded list while filtered

The rules list SHALL remain a complete list inside the feature state. Search SHALL filter that
list without adding a paging handle to the rules screen.

#### Scenario: Query filters the rules state

- **WHEN** a query is entered on the Rules tab
- **THEN** only matching rules remain in the rules presentation state

#### Scenario: Rule actions still target the filtered rule

- **WHEN** the user deletes or toggles a favourite while a query is active
- **THEN** the action applies to that rule
- **AND** the filtered list reflects the result

### Requirement: The clear action restores the complete list and resumes typing

The search field SHALL show a clear action only while the query is non-empty. Activating it SHALL
empty the query, restore the complete list and keep the user on the same screen. After clearing,
the search field SHALL hold input focus and the soft keyboard SHALL be shown, so the user can
start typing a new query immediately.

#### Scenario: Clear action follows the query

- **WHEN** the query is non-empty
- **THEN** the clear action is visible
- **WHEN** the query is empty
- **THEN** the clear action is not visible

#### Scenario: Clearing restores everything

- **WHEN** the user activates the clear action
- **THEN** the query becomes empty
- **AND** the complete list is displayed without navigating away

#### Scenario: Clearing reopens the keyboard after the user closed it

- **WHEN** the user has dismissed the soft keyboard while the query is non-empty
- **AND** the user activates the clear action
- **THEN** the query becomes empty
- **AND** the search field is focused
- **AND** the soft keyboard is shown for the search field

#### Scenario: Clearing keeps the keyboard open when it was already open

- **WHEN** the soft keyboard is shown and the user activates the clear action
- **THEN** the query becomes empty
- **AND** the search field remains focused with the soft keyboard shown

#### Scenario: Clearing applies on both search tabs

- **WHEN** the user activates the clear action on the Players tab or the Rules tab
- **THEN** the field of that tab is refocused and the soft keyboard is shown for it
- **AND** the other tab's query is unchanged

### Requirement: The filter action is a placeholder

The top app bar SHALL show a filter action between the search field and the settings action. In
this change the filter action SHALL NOT alter the query, the list or the navigation state.

#### Scenario: Filter is present on both lists

- **WHEN** the Players or Rules tab is displayed
- **THEN** the filter action appears between the search field and the settings action

#### Scenario: Filter does nothing yet

- **WHEN** the user activates the filter action
- **THEN** the query and the displayed list are unchanged

### Requirement: Empty results are explained

When a non-empty query matches no items, the list SHALL show a no-results message instead of the
empty-store call to action. When the query is empty and the store has no items, the existing
call to action SHALL remain.

#### Scenario: No players match

- **WHEN** a non-empty query matches no player
- **THEN** a no-players-results message is shown
- **AND** the add-player call to action is not shown

#### Scenario: No rules match

- **WHEN** a non-empty query matches no rule
- **THEN** a no-rules-results message is shown
- **AND** the add-rule call to action is not shown

#### Scenario: Empty store with no query

- **WHEN** the query is empty and the store has no players or rules
- **THEN** the existing empty-store call to action is shown

### Requirement: Each tab keeps its own query

The players and rules queries SHALL be independent and SHALL survive switching between top-level
tabs and configuration changes.

#### Scenario: Switching tabs preserves both queries

- **WHEN** the user searches in Players, opens Rules and returns to Players
- **THEN** the Players query and its filtered result are unchanged
- **AND** the Rules query was not affected by the Players query

#### Scenario: Configuration change preserves the query

- **WHEN** the device configuration changes while a query is active
- **THEN** the query and its filtered result are retained
