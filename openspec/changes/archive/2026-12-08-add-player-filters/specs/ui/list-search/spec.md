# Spec Delta

## REMOVED Requirements

### Requirement: The filter action is a placeholder

**Reason**: The Players tab now implements filters, so the action is only a placeholder on Rules.

**Migration**: The action's presence is covered by "The filter action is present on both lists".
The Players behavior is specified by the `ui/player-filters` capability.

## ADDED Requirements

### Requirement: The filter action is present on both lists

The top app bar SHALL show a filter action between the search field and the settings action on the
Players and Rules tabs. On the Players tab it SHALL open the player filters. On the Rules tab it
SHALL remain a placeholder and SHALL NOT alter the query, the list or the navigation state.

#### Scenario: Filter is present on both lists

- **WHEN** the Players or Rules tab is displayed
- **THEN** the filter action appears between the search field and the settings action

#### Scenario: Players opens the filters

- **WHEN** the user activates the filter action on the Players tab
- **THEN** the player filters open

#### Scenario: Rules does nothing yet

- **WHEN** the user activates the filter action on the Rules tab
- **THEN** the query, the displayed list and the navigation state are unchanged

## MODIFIED Requirements

### Requirement: Empty results are explained

When a non-empty query matches no items and no player filters are active, the list SHALL show a
no-results message instead of the empty-store call to action. When the query is empty, no player
filters are active and the store has no items, the existing call to action SHALL remain. Empty
results caused by player filters are specified by the player filters capability.

#### Scenario: No players match

- **WHEN** a non-empty query matches no player
- **THEN** a no-players-results message is shown
- **AND** the add-player call to action is not shown

#### Scenario: No rules match

- **WHEN** a non-empty query matches no rule
- **THEN** a no-rules-results message is shown
- **AND** the add-rule call to action is not shown

#### Scenario: Empty store with no query

- **WHEN** the query is empty, no player filters are active and the store has no players or rules
- **THEN** the existing empty-store call to action is shown
