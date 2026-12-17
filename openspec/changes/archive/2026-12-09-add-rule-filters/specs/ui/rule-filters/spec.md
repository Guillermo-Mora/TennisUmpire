# Spec Delta

## Purpose

Lets users narrow the Rules list by the set-rule attributes stored on each rule, combining those
filters with the name search and favourites, and keeping the applied selection across process
death.

## ADDED Requirements

### Requirement: Per-block set-rule matching

The Rules list SHALL filter by sets-quantity type, set type, set decider, on-40-40 behaviour and
tiebreak decider. A rule SHALL match when at least one set-rules block satisfies every selected
attribute; values within one attribute SHALL combine with OR and different attributes SHALL
combine with AND. An empty attribute selection SHALL impose no restriction, and a missing (null)
value SHALL never match a selected value.

#### Scenario: Values within one attribute combine with OR

- **WHEN** the user selects Advantage and Golden point for the on-40-40 filter
- **THEN** a rule whose block uses either value is visible
- **AND** a rule whose block uses Star point is hidden

#### Scenario: Different attributes combine with AND

- **WHEN** the user selects Games for set type and Advantage for on-40-40
- **THEN** a rule whose block is Games with Advantage is visible
- **AND** a rule whose block is Games with Golden point is hidden

#### Scenario: A null value never matches

- **WHEN** the user selects Advantage for on-40-40
- **THEN** a block whose on-40-40 value is missing does not satisfy that filter

#### Scenario: Empty selection shows every rule

- **WHEN** no value filter is selected
- **THEN** every rule with a matching name is visible

#### Scenario: Attributes are not mixed across blocks

- **WHEN** the user selects Tiebreak for set type and Advantage for on-40-40
- **AND** a rule has one Games block with Advantage and one Tiebreak block without that value
- **THEN** the rule is hidden because no single block satisfies both attributes

### Requirement: Deciding-set scope hierarchy

The deciding-set filter SHALL control which set-rules blocks participate. With no deciding-set
selection, only the normal block SHALL be evaluated. Selecting same SHALL require the rule to
have no separate deciding rules and SHALL evaluate only the normal block. Selecting different
SHALL require separate deciding rules and SHALL evaluate both blocks, so a match in either block
SHALL make the rule visible.

#### Scenario: No deciding selection ignores the deciding block

- **WHEN** no deciding-set option is selected
- **AND** a rule has Advantage only in its deciding block while its normal block differs
- **THEN** the rule is hidden by an Advantage filter

#### Scenario: Same excludes rules with separate deciding rules

- **WHEN** the user selects same for the deciding set
- **THEN** rules without separate deciding rules remain eligible
- **AND** rules with separate deciding rules are hidden

#### Scenario: Different includes both blocks

- **WHEN** the user selects different for the deciding set and Golden point for on-40-40
- **AND** a rule has Advantage in its normal block and Golden point in its deciding block
- **THEN** the rule is visible

#### Scenario: Different requires separate deciding rules

- **WHEN** the user selects different for the deciding set
- **THEN** rules without separate deciding rules are hidden

### Requirement: Combined search and filters

The name query and the active filters SHALL combine with AND.

#### Scenario: Query and filter both apply

- **WHEN** the user types a name token and selects a filter value
- **THEN** only rules whose name matches the token and whose set-rules match the filter are visible

### Requirement: Favourites-only filter

The favourites-only option SHALL restrict the list to favourite rules, SHALL combine with the
other filters and query, and SHALL remain the last filter section in the sheet.

#### Scenario: Favourites only

- **WHEN** the user enables favourites only
- **THEN** only favourite rules that satisfy the other active filters are visible

#### Scenario: Favourites stays last

- **WHEN** the user opens the rule filter sheet
- **THEN** the favourites-only chip is the last filter section above the action buttons

### Requirement: Filter sheet draft and actions

The filter action SHALL open a sheet that edits a draft of the filters. Apply SHALL commit the
draft to the list, cancel or dismissing SHALL discard it, and reset SHALL clear the draft without
committing.

#### Scenario: Apply commits the draft

- **WHEN** the user changes chips in the sheet and taps Apply
- **THEN** the list is filtered with the changed values

#### Scenario: Cancel discards the draft

- **WHEN** the user changes chips in the sheet and cancels or dismisses it
- **THEN** the list keeps the previously applied filters

#### Scenario: Reset clears without committing

- **WHEN** the user taps Reset
- **THEN** every chip in the draft is cleared
- **AND** the applied filters change only if the user then taps Apply

### Requirement: Active filter count

The filter action SHALL show the number of active filter values, counting each selected attribute
value, the deciding-set selection and favourites-only as one each. The count SHALL be zero when
no filter is active and SHALL be announced in the action's accessibility description.

#### Scenario: Count reflects the applied filters

- **WHEN** the user applies two set-rule values and favourites only
- **THEN** the filter action shows a count of three

#### Scenario: Count is cleared

- **WHEN** the user resets and applies the filters
- **THEN** the filter action shows no count badge

### Requirement: Filter persistence

The applied filters SHALL survive process death. Restoring SHALL ignore unknown stored values
instead of failing, keeping the known ones.

#### Scenario: Round trip after restore

- **WHEN** the process is recreated with a saved filter selection
- **THEN** the same filters are applied to the Rules list

#### Scenario: Unknown values are dropped

- **WHEN** a saved filter value no longer exists
- **THEN** that value is ignored and the remaining filters are restored

### Requirement: Empty-state distinction

The Rules list SHALL show the "no rules yet" call to action only when the store is empty, the
query is blank and no filter is active. It SHALL show the "no results" message when the query or
any filter is active and no rule matches.

#### Scenario: Empty store offers the call to action

- **WHEN** the store has no rules, the query is blank and no filter is active
- **THEN** the list shows the add-rule action

#### Scenario: Active filter with no matches shows no results

- **WHEN** a filter is active and no rule matches
- **THEN** the list shows the no-results message
- **AND** it does not offer the add-rule action

#### Scenario: Query with no matches shows no results

- **WHEN** the query is not blank and no rule matches
- **THEN** the list shows the no-results message