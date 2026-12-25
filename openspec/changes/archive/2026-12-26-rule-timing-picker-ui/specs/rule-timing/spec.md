# Spec Delta

## MODIFIED Requirements

### Requirement: Durations are whole seconds from 00:01 to 59:59

Every timer duration SHALL be a whole number of seconds from 1 through 3599, shown as a
padded `MM:SS` value. `00:00` SHALL NOT be selectable; turning a timer off is done by its
enable switch.

#### Scenario: Duration picker stops at its bounds

- **WHEN** the user has the duration picker open
- **THEN** the minutes and seconds wheels only offer values from 00 through 59
- **AND** confirming 00:00 is not allowed
- **AND** the maximum selectable duration is 59:59

#### Scenario: Durations are formatted as minutes and seconds

- **WHEN** the editor or details shows a timer of 25, 90, 120 or 3599 seconds
- **THEN** it displays 00:25, 01:30, 02:00 or 59:59 respectively

#### Scenario: Zero is not used to disable a timer

- **WHEN** the user turns a timer off
- **THEN** its enabled switch becomes false
- **AND** its stored duration remains at least one second

### Requirement: Rule editor exposes a Timing section

The rule editor SHALL show a `Tiempos`/`Timing` section after the deciding-set section. The
section SHALL contain a `Cambios de lado`/`Change of ends` switch and one row for each timer
(`Entre puntos`/`Between points`, `Descanso de cambio de lado`/`Changeover break`,
`Descanso entre sets`/`Set break`), each row with an enable switch and a duration control
that opens the duration picker.

#### Scenario: Timing section appears in the rule form

- **WHEN** the user opens the rule editor
- **THEN** the `Tiempos`/`Timing` section appears after the deciding-set section and before
  the save button

#### Scenario: Timing section shows every control

- **WHEN** side changes are enabled and all three timers are enabled
- **THEN** the section shows the side-changes switch, the between-points row, the changeover
  row and the set-break row
- **AND** each timer row shows its enable switch and duration control

### Requirement: Timer switches gate their duration control without losing it

When a timer's enabled switch is off, its duration control SHALL be hidden with an animated
collapse and SHALL keep its stored duration. Re-enabling the timer SHALL reveal that control
with an animated expansion showing the same duration.

#### Scenario: Turning a timer off keeps its duration

- **WHEN** the user turns off a timer that was configured to 01:45
- **THEN** its switch shows off
- **AND** its duration control is hidden rather than shown disabled
- **AND** its stored duration remains 01:45

#### Scenario: Turning a timer back on restores its duration

- **WHEN** the user turns that timer back on before saving
- **THEN** its duration control reappears with an animated expansion
- **AND** it still shows 01:45

#### Scenario: Saving a disabled timer keeps its duration

- **WHEN** the user saves a rule with a timer disabled after it was configured to 01:45 and
  reopens the rule
- **THEN** the timer is still disabled
- **AND** its duration control is hidden
- **AND** re-enabling the timer shows 01:45

### Requirement: Side-changes switch hides only the changeover row

When `Cambios de lado`/`Change of ends` is off, the editor SHALL hide the changeover timer
row entirely with an animated collapse while the between-points and set-break rows remain
visible. The stored changeover switch and duration SHALL be preserved and SHALL reappear
with an animated expansion when side changes are re-enabled.

#### Scenario: Disabling side changes hides the changeover row

- **WHEN** the user turns off the side-changes switch in the editor
- **THEN** the changeover timer row collapses out of view
- **AND** the between-points and set-break rows remain shown

#### Scenario: Re-enabling side changes restores the changeover row

- **WHEN** the user turns the side-changes switch back on in the same editing session
- **THEN** the changeover row reappears with an animated expansion
- **AND** it shows the switch and duration it had before

#### Scenario: Saving with side changes off retains changeover settings

- **WHEN** the user saves a rule with side changes off after customizing the changeover
  timer
- **AND** later reopens it and enables side changes
- **THEN** the changeover row shows the previously configured switch and duration

### Requirement: Timing edits count as unsaved changes

Changing any timing switch or duration SHALL make the editor prompt for confirmation when the
user tries to go back without saving. Leaving the timing settings as loaded SHALL NOT trigger
the prompt.

#### Scenario: Changing a timing value prompts before leaving

- **WHEN** the user changes a timing duration and presses back without saving
- **THEN** the unsaved-changes confirmation dialog is shown

#### Scenario: Toggling side changes prompts before leaving

- **WHEN** the user toggles the side-changes switch and presses back without saving
- **THEN** the unsaved-changes confirmation dialog is shown

#### Scenario: Untouched timing does not prompt

- **WHEN** the user opens an existing rule and presses back without editing anything
- **THEN** the editor navigates back without showing the unsaved-changes dialog

#### Scenario: Cancelling the duration picker does not count as a change

- **WHEN** the user opens a duration picker, scrolls its wheels without confirming, cancels
  or dismisses it, and then presses back without saving
- **THEN** the editor navigates back without showing the unsaved-changes dialog

## ADDED Requirements

### Requirement: Duration picker opens from a compact tappable control

Each active timer SHALL show its duration as a compact tappable control displaying the
padded `MM:SS` value. Activating it SHALL open a modal picker with separate minutes and
seconds scroll wheels and no AM/PM period toggle. Confirming SHALL apply the chosen value;
cancelling or dismissing SHALL leave the duration unchanged.

#### Scenario: Opening the picker shows the current duration

- **WHEN** the user taps a timer's duration control showing 01:45
- **THEN** the duration picker opens with the minutes wheel on 01 and the seconds wheel on
  45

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
