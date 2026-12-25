# Spec Delta

## ADDED Requirements

### Requirement: Timing section layout aligns with the rule form

In the rule editor, every active timer's duration control SHALL start at the same left content
edge as the rest of the timing section's controls, rather than being centered. The timing section
SHALL be separated from the preceding deciding-set section by a single divider.

#### Scenario: Duration pill aligns with the form content

- **WHEN** the rule editor shows the timing section with at least one timer enabled
- **THEN** that timer's duration pill starts at the section's left content edge, aligned with its
  enable switch and the other form controls
- **AND** the pill is not centered horizontally in the section

#### Scenario: A single divider precedes the timing section

- **WHEN** the rule editor renders the deciding-set section followed by the timing section, whether
  deciding-set rules are enabled or disabled
- **THEN** exactly one divider is shown between the deciding-set content and the timing section

## MODIFIED Requirements

### Requirement: Duration picker opens from a compact tappable control

Each active timer SHALL show its duration as a compact tappable control displaying the padded
`MM:SS` value. Activating it SHALL open a modal picker with separate minutes and seconds scroll
wheels and no AM/PM period toggle. The picker dialog SHALL wrap its content within 16 dp margins
instead of filling the screen. Confirming SHALL apply the chosen value; cancelling or dismissing
SHALL leave the duration unchanged.

#### Scenario: Opening the picker shows the current duration

- **WHEN** the user taps a timer's duration control showing 01:45
- **THEN** the duration picker opens with the minutes wheel on 01 and the seconds wheel on 45

#### Scenario: Confirming a new duration updates the timer

- **WHEN** the user selects 02:30 in the duration picker and confirms
- **THEN** the timer's duration control shows 02:30

#### Scenario: Cancelling the picker discards the pending selection

- **WHEN** the user selects 02:30 in the duration picker and cancels or dismisses it
- **THEN** the timer's duration control still shows its previous value

#### Scenario: Picker uses minutes and seconds only

- **WHEN** the duration picker is open
- **THEN** it shows separate minutes and seconds wheels labelled as such
- **AND** it has no AM/PM period selection

#### Scenario: Picker dialog sizes to its content with margins

- **WHEN** the duration picker is open on a phone screen
- **THEN** the dialog wraps its heading, wheels and actions instead of filling the screen
- **AND** its container keeps 16 dp between its edges and the screen edges
