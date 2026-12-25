# Proposal

## Why

Rules define the scoring structure of a match, but not the timing aids an umpire needs while
officiating it: the interval between points, how long a changeover rest lasts, how long the
break between sets lasts, or whether ends change at all. Without these values in the rule, a
future live-match screen cannot automatically guide the umpire with traditional tennis
timing, and the umpire would have to reconfigure or remember them for every match.

## What Changes

- Add a whole-match timing block to `Rule`, independent of `SetRules` and the deciding set:
  - `sideChangesEnabled: Boolean = true`.
  - Three timers, each with an explicit `enabled: Boolean` and `seconds: Int`:
    - `pointInterval`: enabled by default, 25 seconds (`Entre puntos` / `Between points`).
    - `changeover`: enabled by default, 90 seconds (`Descanso de cambio de lado` /
      `Changeover break`).
    - `setBreak`: enabled by default, 120 seconds (`Descanso entre sets` / `Set break`).
- Keep the changeover and set-break durations and switches stored even when
  `sideChangesEnabled` is off; the changeover settings are hidden in the editor and ignored
  by future live-match logic, and reappear unchanged when side changes are re-enabled.
- Add a new **Timing** section (`Tiempos` / `Timing`) to the rule editor after the deciding
  set section:
  - A master `Cambios de lado` / `Change of ends` switch.
  - A duration control per timer, using a reusable minutes-and-seconds picker (`MM:SS`,
    00:01–59:59, stored as total seconds) beside its enable switch.
  - When a timer switch is off, its duration picker stays visible but disabled and keeps its
    value; when `Cambios de lado` is off, the changeover timer row is hidden entirely.
- Add a `Timing` card to the rule details screen listing `Cambios de lado` and the three
  timers. Active timers show their `MM:SS` value; inactive timers show `Desactivado` /
  `Off`. The changeover entry is omitted when side changes are disabled.
- Default rules (system rules) and newly created rules receive these traditional values
  through model defaults; duplication and editing preserve them.
- **BREAKING (development environment only)**: bump Room schema from 7 to 8 with **no
  migration** and export `8.json`; existing installs must be uninstalled and reinstalled.
  User-created rules are lost on reinstall, while seeded system rules are recreated with the
  new defaults.
- Out of scope: any live-match screen or timer engine, side-change derivation/notifications,
  configurable cadence for changeovers or tiebreak breaks, and changes to rule list cards,
  filters, scoring structure, or results. The app keeps the traditional schedule: no timed
  tiebreak break, no rest after the first game of a set, and no separate warm-up/medical
  timers.

## Capabilities

### New Capabilities

- `rule-timing`: how a rule stores whole-match timing toggles and durations, how the editor
  exposes and retains them, how the details screen displays them, their valid ranges, and
  their defaults for system and user-created rules.

### Modified Capabilities

- None.

## Impact

- Data: `data/local/rule/Rule.kt` (new embedded timing block and side-changes flag),
  `DefaultRules.kt` (defaults inherited by system rules), `AppDatabase.kt` (version 8) and
  generated `app/roomSchemas/.../8.json`; no migration or `Migrations.kt` change.
- Rule form: `EditOrNewRuleUiState.kt`, `EditOrNewRuleViewModel.kt`,
  `RuleFormEvent.kt`, `EditOrNewRuleMappers.kt`, `RuleFormLimits.kt`,
  `EditOrNewRuleScreen.kt`, new `TimingSection.kt` and form-state/event types; preserve
  fields in `RuleFormSnapshot`, load/duplicate, and `buildRule()`.
- UI design system: new reusable `FormDurationPicker` and duration formatting helper in
  `ui/designsystem`; labels/values in `values/strings.xml` and `values-es/strings.xml`.
- Details: `feature/rules/components/RuleDetailsCard.kt` (new card, reached through the
  existing `RuleDetailsScreen`).
- Tests: rule timing mappers/limits/snapshot/duplicate/defaults, `RuleBuilder` and
  `SetRulesBuilder`-style helpers, details rendering/state expectations, and schema
  verification.
- Docs: update `docs/agents/data.md` for schema version 8 and the new rule fields.
