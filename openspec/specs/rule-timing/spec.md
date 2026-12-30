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
(`Tiempo entre puntos`/`Time between points`, `Descanso por cambio de lado`/`Break at change
of ends`, `Descanso entre sets`/`Break between sets`), each row with an enable switch and a
duration control that opens the duration picker.

#### Scenario: Timing section appears in the rule form

- **WHEN** the user opens the rule editor
- **THEN** the `Tiempos`/`Timing` section appears after the deciding-set section and before
  the save button

#### Scenario: Timing section shows every control

- **WHEN** side changes are enabled and all three timers are enabled
- **THEN** the section shows the side-changes switch, the time-between-points row, the
  break-at-change-of-ends row and the break-between-sets row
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

### Requirement: Rule details show the timing configuration

The rule details screen SHALL show a `Tiempos`/`Timing` card after the deciding-set card. It
SHALL show the side-changes state, every enabled timer with its `MM:SS` duration, and every
disabled timer as `Desactivado`/`Off`. When side changes are off, the break-at-change-of-ends
timer entry SHALL be omitted.

#### Scenario: Details show enabled timers with durations

- **WHEN** the details screen shows a rule with traditional timing
- **THEN** the timing card shows side changes as `Activados`/`On`
- **AND** it shows `Tiempo entre puntos`/`Time between points` as 00:25, `Descanso por
  cambio de lado`/`Break at change of ends` as 01:30 and `Descanso entre sets`/`Break between
  sets` as 02:00

#### Scenario: Details mark a disabled timer

- **WHEN** the details screen shows a rule with the break-between-sets timer disabled
- **THEN** the `Descanso entre sets`/`Break between sets` entry shows
  `Desactivado`/`Off`

#### Scenario: Details omit changeover when side changes are off

- **WHEN** the details screen shows a rule with side changes disabled
- **THEN** the timing card shows side changes as `Desactivados`/`Off`
- **AND** the break-at-change-of-ends timer entry is not shown
- **AND** the time-between-points and break-between-sets entries remain shown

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
