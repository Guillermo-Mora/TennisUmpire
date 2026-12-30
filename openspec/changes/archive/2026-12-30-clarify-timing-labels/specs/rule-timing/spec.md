## MODIFIED Requirements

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
