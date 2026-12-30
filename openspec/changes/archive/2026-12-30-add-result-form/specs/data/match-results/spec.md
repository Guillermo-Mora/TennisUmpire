# Spec Delta

## ADDED Requirements

### Requirement: Match duration is optional
A match SHALL store an optional duration in total minutes. Leaving duration unset SHALL store
null, and stored durations SHALL round-trip when the match is read.

#### Scenario: Save without a duration
- **WHEN** a match is saved without a duration
- **THEN** its stored duration is null

#### Scenario: Save with a duration
- **WHEN** a match is saved with a 2 hour 15 minute duration
- **THEN** its stored duration is 135 minutes and reads back as 135 minutes

#### Scenario: Clear a duration on edit
- **WHEN** an active match with a stored duration is edited to have no duration
- **THEN** its stored duration becomes null
