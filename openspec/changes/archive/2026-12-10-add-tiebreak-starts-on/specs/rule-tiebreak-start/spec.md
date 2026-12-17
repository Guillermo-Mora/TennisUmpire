# Spec Delta

## Purpose

Defines how a rule expresses the game count at which a game-set tiebreak starts, when the rule
editor exposes that setting, how it is defaulted, persisted and displayed, and its valid range.

## ADDED Requirements

### Requirement: A rule stores the game count where the set tiebreak starts

A rule SHALL store an optional game count for each set block. When present, a value of N SHALL
mean the set tiebreak starts when both players reach N games (N-N). The normal sets and a
different deciding set SHALL store the value independently.

#### Scenario: A tiebreak decider stores the game count

- **WHEN** a game set is decided by a tiebreak and the user saves the rule
- **THEN** the rule stores the game count at which that tiebreak starts

#### Scenario: A non-tiebreak decider stores no count

- **WHEN** a game set is decided by a two-games difference and the user saves the rule
- **THEN** the rule stores no tiebreak start for that set block

#### Scenario: A tiebreak-only set stores no count

- **WHEN** the set type is a tiebreak and the user saves the rule
- **THEN** the rule stores no tiebreak start for that set block

#### Scenario: Deciding set has its own count

- **WHEN** the user configures different rules for the deciding set
- **THEN** the deciding set stores its own tiebreak start, independent of the normal sets

### Requirement: The setting is visible only for game sets decided by a tiebreak

The rule editor SHALL show the tiebreak start control only when the set type is games and the set
decider is tiebreak. It SHALL place the control directly below the set decider row and SHALL
animate the section when the control appears or disappears. Otherwise the control SHALL be
hidden and the rule SHALL store no tiebreak start.

#### Scenario: Tiebreak decider shows the control

- **WHEN** the user selects the tiebreak decider for a game set
- **THEN** the tiebreak start control appears directly below the set decider row
- **AND** the section animates the new content into place

#### Scenario: Two-games difference hides the control

- **WHEN** the user selects the two-games difference decider for a game set
- **THEN** the tiebreak start control is hidden
- **AND** saving the rule stores no tiebreak start for that set block

#### Scenario: Tiebreak-only set hides the control

- **WHEN** the user changes the set type to a tiebreak
- **THEN** the tiebreak start control is hidden
- **AND** saving the rule stores no tiebreak start for that set block

### Requirement: The default option mirrors the games per set

When the control is visible, the editor SHALL offer the maximum-games-draw option selected by
default. Its label SHALL be the games per set of the same set block written as N-N. Saving while
this option is selected SHALL store the current games per set.

#### Scenario: Default label follows the games per set

- **WHEN** the set block is configured to 6 games per set
- **THEN** the default option is labelled 6-6
- **AND** when the games per set change to 4 the label becomes 4-4

#### Scenario: Default option saves the games per set

- **WHEN** the user leaves the maximum-games-draw option selected and saves
- **THEN** the stored tiebreak start equals the games per set of that set block

#### Scenario: Changing games per set updates the saved value

- **WHEN** the maximum-games-draw option is selected and the user changes the games per set
- **THEN** saving the rule stores the new games per set as the tiebreak start

### Requirement: Custom selection accepts a game count from one to fifty

Selecting the custom option SHALL reveal a numeric control bounded to 1 through 50, and the
custom option's label SHALL show the chosen count as Custom (N-N). Saving while the custom
option is selected SHALL store the chosen count.

#### Scenario: Custom value is stored

- **WHEN** the user selects custom, chooses 8 and saves
- **THEN** the rule stores a tiebreak start of 8
- **AND** the custom option is labelled Custom (8-8)

#### Scenario: Custom value stops at the bounds

- **WHEN** the custom value is 1 or 50
- **THEN** the control cannot decrease below 1 or increase above 50

#### Scenario: Custom value may equal the games per set

- **WHEN** the user selects custom and chooses the same count as the games per set
- **THEN** the rule stores that count

### Requirement: Custom selection starts from the current games per set

Entering the custom option SHALL seed the numeric control with the games per set of that set
block. While the custom option is selected, changing the games per set SHALL NOT change the
chosen count.

#### Scenario: Entering custom seeds the control

- **WHEN** the user selects custom and the set block has 6 games per set
- **THEN** the numeric control starts at 6

#### Scenario: Changing games per set keeps the custom count

- **WHEN** the user chooses a custom count and then changes the games per set
- **THEN** the custom count is unchanged

#### Scenario: Re-entering custom seeds again

- **WHEN** the user leaves custom, returns to it, and the games per set is now 4
- **THEN** the numeric control starts at 4

### Requirement: Loading a rule restores the selected option

When an existing rule is opened, the editor SHALL select the maximum-games-draw option when the
stored count equals the set block's games per set, and the custom option with the stored count
otherwise. A missing count SHALL select the maximum-games-draw option.

#### Scenario: Stored maximum draw loads as the default option

- **WHEN** a rule stores a tiebreak start equal to its games per set
- **THEN** the editor selects the maximum-games-draw option

#### Scenario: Stored custom value loads as custom

- **WHEN** a rule stores a tiebreak start different from its games per set
- **THEN** the editor selects the custom option showing the stored count

#### Scenario: Missing count loads as the default option

- **WHEN** a rule stores no tiebreak start and the control is visible
- **THEN** the editor selects the maximum-games-draw option

### Requirement: Rule details show the tiebreak start

The rule details screen SHALL show a tiebreak start entry under the set decider when the rule
stores a count. It SHALL display N-N for the maximum draw and Custom (N-N) for any other count.
It SHALL omit the entry when no count is stored.

#### Scenario: Maximum draw is shown as a score

- **WHEN** the details screen shows a rule whose tiebreak start equals its games per set
- **THEN** the entry shows the game count as N-N

#### Scenario: Custom value is labelled custom

- **WHEN** the details screen shows a rule whose tiebreak start differs from its games per set
- **THEN** the entry shows Custom (N-N)

#### Scenario: No count means no entry

- **WHEN** the details screen shows a set block with no tiebreak start
- **THEN** no tiebreak start entry is shown for that block

#### Scenario: Deciding set details include its count

- **WHEN** the details screen shows a deciding set configured with a tiebreak decider
- **THEN** that card shows the deciding set's own tiebreak start

### Requirement: Default rules declare a tiebreak start only where it applies

Every default set block whose type is games and whose decider is a tiebreak SHALL declare a
tiebreak start equal to its games per set. Default set blocks without a tiebreak decider SHALL
declare no tiebreak start.

#### Scenario: Default normal sets use their games per set

- **WHEN** a fresh install seeds the default rules
- **THEN** every normal set block with a tiebreak decider stores a tiebreak start of 6

#### Scenario: Classic deciding sets store no count

- **WHEN** a fresh install seeds the classic Grand Slam rules
- **THEN** their two-games-difference deciding sets store no tiebreak start

#### Scenario: Tiebreak-only deciding set stores no count

- **WHEN** a fresh install seeds the doubles rule
- **THEN** its tiebreak-only deciding set stores no tiebreak start
