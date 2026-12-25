# rule-timing Specification

## Purpose

Defines the whole-match timing settings a rule carries — side changes, time between points,
changeover rest and set-break rest — including how the rule editor and details expose them,
their bounds, defaults and persistence behavior.

## Requirements

### Requirement: A rule stores whole-match timing settings

A rule SHALL store one timing configuration for the whole match, independent of its set blocks
and deciding set: whether ends change, and for the between-points, changeover and set-break
timers an enabled flag and a duration in total seconds.

#### Scenario: A saved rule includes timing settings

- **WHEN** the user saves a rule with side changes enabled, points 25 s, changeover 90 s and
  set break 120 s
- **THEN** the stored rule keeps those four settings

#### Scenario: Different deciding-set rules keep the same timing

- **WHEN** the user configures different rules for the deciding set and saves the rule
- **THEN** the deciding set block stores no timing settings of its own
- **AND** the whole-match timing settings remain available once for the match

#### Scenario: Timing is independent of set type

- **WHEN** the user configures a tiebreak-only set or a two-games-difference decider
- **THEN** the timing settings remain stored and editable on the rule

### Requirement: Timing settings persist and round-trip

Saved timing settings SHALL load unchanged when the rule is reopened for editing, and
duplicating a rule SHALL copy every timing setting from the source rule.

#### Scenario: Reopening a rule restores its timing settings

- **WHEN** the user reopens a saved rule whose settings differ from the defaults
- **THEN** the editor shows the saved switches and durations

#### Scenario: Editing one timing value preserves the others

- **WHEN** the user changes the set-break duration and saves an existing rule
- **THEN** the side-changes switch and the other timer switches and durations keep their
  values

#### Scenario: Duplicating copies timing settings

- **WHEN** the user duplicates a rule with custom timing values
- **THEN** the new rule stores the same side-changes switch and timer switches and durations
  as the source

### Requirement: Defaults follow traditional tennis timing

New rules and seeded system rules SHALL default to side changes enabled, between points
enabled at 25 s, changeover enabled at 90 s and set break enabled at 120 s.

#### Scenario: New rule form starts from traditional timing

- **WHEN** the user opens the form to create a rule
- **THEN** side changes are enabled
- **AND** the between-points timer is enabled at 25 s
- **AND** the changeover timer is enabled at 90 s
- **AND** the set-break timer is enabled at 120 s

#### Scenario: New rule saves traditional timing untouched

- **WHEN** the user creates a rule without editing the timing section
- **THEN** the saved rule stores the traditional enabled timers and durations

#### Scenario: Seeded system rules use traditional timing

- **WHEN** a fresh install seeds the default rules
- **THEN** every default rule has side changes enabled and the three timers enabled at
  25 s, 90 s and 120 s

### Requirement: Durations are whole seconds from 00:01 to 59:59

Every timer duration SHALL be a whole number of seconds from 1 through 3599, shown as a
padded `MM:SS` value. `00:00` SHALL NOT be selectable; turning a timer off is done by its
enable switch.

#### Scenario: Duration picker stops at its bounds

- **WHEN** a timer duration is 00:01 or 59:59
- **THEN** the control cannot decrease below 00:01 or increase above 59:59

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
`Descanso entre sets`/`Set break`), each row with an enable switch and a duration picker.

#### Scenario: Timing section appears in the rule form

- **WHEN** the user opens the rule editor
- **THEN** the `Tiempos`/`Timing` section appears after the deciding-set section and before
  the save button

#### Scenario: Timing section shows every control

- **WHEN** side changes are enabled
- **THEN** the section shows the side-changes switch, the between-points row, the changeover
  row and the set-break row

### Requirement: Timer switches gate their duration control without losing it

When a timer's enabled switch is off, its duration picker SHALL remain visible but disabled
and SHALL keep its stored duration. Re-enabling the timer SHALL restore that same duration.

#### Scenario: Turning a timer off keeps its duration

- **WHEN** the user turns off a timer that was configured to 01:45
- **THEN** its switch shows off
- **AND** its duration picker remains visible, disabled and showing 01:45

#### Scenario: Turning a timer back on restores its duration

- **WHEN** the user turns that timer back on before saving
- **THEN** the duration picker is enabled again and still shows 01:45

#### Scenario: Saving a disabled timer keeps its duration

- **WHEN** the user saves a rule with a timer disabled after it was configured to 01:45 and
  reopens the rule
- **THEN** the timer is still disabled
- **AND** its duration picker still shows 01:45

### Requirement: Side-changes switch hides only the changeover row

When `Cambios de lado`/`Change of ends` is off, the editor SHALL hide the changeover timer row
entirely while the between-points and set-break rows remain visible. The stored changeover
switch and duration SHALL be preserved and SHALL reappear when side changes are re-enabled.

#### Scenario: Disabling side changes hides the changeover row

- **WHEN** the user turns off the side-changes switch in the editor
- **THEN** the changeover timer row is not shown
- **AND** the between-points and set-break rows remain shown

#### Scenario: Re-enabling side changes restores the changeover row

- **WHEN** the user turns the side-changes switch back on in the same editing session
- **THEN** the changeover row reappears with the switch and duration it had before

#### Scenario: Saving with side changes off retains changeover settings

- **WHEN** the user saves a rule with side changes off after customizing the changeover timer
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

### Requirement: Rule details show the timing configuration

The rule details screen SHALL show a `Tiempos`/`Timing` card after the deciding-set card. It
SHALL show the side-changes state, every enabled timer with its `MM:SS` duration, and every
disabled timer as `Desactivado`/`Off`. When side changes are off, the changeover timer entry
SHALL be omitted.

#### Scenario: Details show enabled timers with durations

- **WHEN** the details screen shows a rule with traditional timing
- **THEN** the timing card shows side changes as `Activados`/`On`
- **AND** it shows between points as 00:25, changeover as 01:30 and set break as 02:00

#### Scenario: Details mark a disabled timer

- **WHEN** the details screen shows a rule with the set-break timer disabled
- **THEN** the set-break entry shows `Desactivado`/`Off`

#### Scenario: Details omit changeover when side changes are off

- **WHEN** the details screen shows a rule with side changes disabled
- **THEN** the timing card shows side changes as `Desactivados`/`Off`
- **AND** the changeover timer entry is not shown
- **AND** the between-points and set-break entries remain shown
