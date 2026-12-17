# Spec Delta

## Purpose

Defines the numeric ranges the rule editor enforces for sets, games per set, tiebreak points
and serve-rotation quantities, so a rule can be configured with realistic bounds instead of a
single shared ceiling.

## ADDED Requirements

### Requirement: Sets quantity is bounded by nine

The rule editor SHALL allow a sets quantity from 1 through 9, and SHALL prevent raising it
above 9 or lowering it below 1.

#### Scenario: Best of sets reaches nine in steps of two

- **WHEN** the user selects `BEST_OF` and repeatedly increases the sets quantity
- **THEN** the quantity advances by 2 from 1
- **AND** the largest reachable value is 9
- **AND** the increase control is disabled at 9

#### Scenario: Best of sets cannot go below one

- **WHEN** the user selects `BEST_OF` with a sets quantity of 3 or less
- **THEN** the decrease control is disabled at 1 and at 2
- **AND** the quantity never drops below 1

#### Scenario: Fixed quantity sets reaches nine in steps of one

- **WHEN** the user selects `FIXED_QUANTITY` and repeatedly increases the sets quantity
- **THEN** the quantity advances by 1
- **AND** the largest reachable value is 9
- **AND** the increase control is disabled at 9

#### Scenario: Fixed quantity sets cannot go below one

- **WHEN** the user selects `FIXED_QUANTITY` with a sets quantity of 1
- **THEN** the decrease control is disabled
- **AND** the quantity never drops below 1

### Requirement: Games per set is bounded by fifty

The rule editor SHALL allow a games-per-set value from 1 through 50, and SHALL prevent raising
it above 50 or lowering it below 1.

#### Scenario: Games per set reaches fifty

- **WHEN** the user increases the games-per-set value
- **THEN** the value advances by 1
- **AND** the largest reachable value is 50
- **AND** the increase control is disabled at 50

#### Scenario: Games per set stops at one

- **WHEN** the games-per-set value is 1
- **THEN** the decrease control is disabled
- **AND** the value never drops below 1

### Requirement: Points per tiebreak is bounded by fifty

The rule editor SHALL allow a points-per-tiebreak value from 1 through 50, and SHALL prevent
raising it above 50 or lowering it below 1.

#### Scenario: Points per tiebreak reaches fifty

- **WHEN** the user increases the points-per-tiebreak value
- **THEN** the value advances by 1
- **AND** the largest reachable value is 50
- **AND** the increase control is disabled at 50

#### Scenario: Points per tiebreak stops at one

- **WHEN** the points-per-tiebreak value is 1
- **THEN** the decrease control is disabled
- **AND** the value never drops below 1

### Requirement: Serve-rotation quantities keep their existing bound

The rule editor SHALL allow a serve-rotation quantity from 1 through 21, and SHALL prevent
raising it above 21 or lowering it below 1.

#### Scenario: Serve-rotation quantity reaches twenty-one

- **WHEN** the user increases the sets or tiebreaks serve-rotation quantity
- **THEN** the value advances by 1
- **AND** the largest reachable value is 21
- **AND** the increase control is disabled at 21

#### Scenario: Serve-rotation quantity stops at one

- **WHEN** the serve-rotation quantity is 1
- **THEN** the decrease control is disabled
- **AND** the value never drops below 1

### Requirement: Editing an existing rule respects the current limits

The rule editor SHALL apply the same numeric limits when an existing rule is opened, so a
stored value outside a range cannot be raised further but can still be lowered.

#### Scenario: Stored value above the set limit cannot be raised

- **WHEN** an existing rule stores a sets quantity above 9
- **THEN** the decrease control is enabled
- **AND** the increase control is disabled

#### Scenario: Stored value above a fifty limit cannot be raised

- **WHEN** an existing rule stores a games-per-set or points-per-tiebreak value above 50
- **THEN** the decrease control is enabled
- **AND** the increase control is disabled
