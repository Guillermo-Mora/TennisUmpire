# Design

## Context

See `proposal.md` — Why. `Rule` currently stores match format only: sets quantity and two
`SetRules` blocks (normal and optional deciding set) covering scoring and serving. The rule
form follows the shared `(uiState, onEvent)` pattern: `EditOrNewRuleUiState` holds form state,
`EditOrNewRuleViewModel` maps events and builds the entity, `EditOrNewRuleMappers.kt` converts
`SetRulesFormState`, `RuleFormSnapshot` detects unsaved changes, and `DefaultRules` seeds
system rules. Room is at schema version 7 and, under the project's pre-release policy, entity
changes bump the version with no migration and require reinstall. There is no live-match
screen yet; this change only adds the persisted rule contract and its editor/details
surfaces.

## Goals / Non-Goals

**Goals:**

- Persist whole-match timing configuration on `Rule`: side-changes switch plus three timers,
  each with an explicit enabled flag and total-seconds duration.
- Provide traditional defaults for seeded system rules and newly created rules, and preserve
  values on edit and duplicate.
- Expose the configuration through a new `Tiempos`/`Timing` editor section and details card,
  with a reusable `MM:SS` duration control bounded to `00:01`–`59:59`.
- Keep the two side-changes/changeover switches independent and retain hidden changeover
  values when side changes are off.
- Bump Room to version 8 and regenerate `8.json` without a migration.

**Non-Goals:**

- Implementing live-match timers, automatic break triggering, side-change derivation,
  notifications, precedence between timers, or the free referee clock.
- Configurable cadence for changeovers or tiebreak breaks; the app follows traditional tennis
  choreography in the future live layer.
- A separate timed tiebreak break, warm-up timer, medical timeout timer, or other discretionary
  breaks.
- Migrating existing databases or preserving existing user-created rules across reinstall.
- Changing rule list cards, filters, scoring rules, results, or navigation.

## Decisions

### Persist timing as one embedded whole-match block on `Rule`

Add `sideChangesEnabled: Boolean = true` directly to `Rule` and
`@Embedded(prefix = "timing_") val timingRules: RuleTimingRules = RuleTimingRules()` with flat
fields mirroring the `SetRules` style:

```kotlin
data class RuleTimingRules(
    @ColumnInfo val pointIntervalEnabled: Boolean = true,
    @ColumnInfo val pointIntervalSeconds: Int = 25,
    @ColumnInfo val changeoverEnabled: Boolean = true,
    @ColumnInfo val changeoverSeconds: Int = 90,
    @ColumnInfo val setBreakEnabled: Boolean = true,
    @ColumnInfo val setBreakSeconds: Int = 120,
)
```

This produces seven new non-null columns on `Rule`
(`sideChangesEnabled`, `timing_pointIntervalEnabled`, `timing_pointIntervalSeconds`,
`timing_changeoverEnabled`, `timing_changeoverSeconds`, `timing_setBreakEnabled`,
`timing_setBreakSeconds`). Neither the timing block nor `sideChangesEnabled` is nullable, and
neither is placed in `SetRules`, so normal and deciding set blocks cannot diverge in timing.

Alternatives rejected:

- **Put timing in `SetRules`**: duplicates values between normal and deciding sets even though
  timing applies to the whole match, and implies timing could differ per set block.
- **Nullable duration where `null` means off**: loses the user's duration when switching a
  timer off, conflates "off" with "unset", and makes the switch/picker UI infer state.
- **Two columns per timer for minutes and seconds (or a Duration converter)**: unnecessary
  persistence complexity. Total seconds is a single canonical integer, converted to/from
  `MM:SS` at the UI boundary; no Room converter is needed.
- **A separate timer table or JSON column**: the timing block is one bounded value per rule,
  so embedded columns match existing `Rule` modeling.

Semantics for the future live layer (not implemented here): `sideChangesEnabled = false`
means no side-change events and the changeover timer is ignored even if its stored switch is
on; `sideChangesEnabled = true` with `changeoverEnabled = false` means side changes may be
announced but no rest countdown is shown. `setBreak` and `pointInterval` are independent of
the side-changes switch. The stored `changeoverEnabled`/`changeoverSeconds` values are never
cleared by turning side changes off.

### Defaults live in the model constructors

`Rule` and `RuleTimingRules` carry the traditional defaults (`true`, 25 s, 90 s, 120 s).
`DefaultRules` keeps building rules without repeating timing arguments, so seeded system
rules get the defaults; the form state defaults mirror them for new rules. Duplicating loads
the source rule through the form so the copy keeps the source timing, not the defaults.
Because schema 8 is fresh-install-only, no post-seed update or migration is needed; a test
will assert every seeded default rule has the expected timing values.

### Form state uses a small timer value type and nested timing events

Add to the form layer:

- `RuleTimerFormState(enabled: Boolean, seconds: Int)`
- `TimingRulesFormState(pointInterval, changeover, setBreak)` with traditional defaults
- `EditOrNewRuleUiState` fields `sideChangesEnabled: Boolean = true` and
  `timingRules: TimingRulesFormState = TimingRulesFormState()`
- `TimingEvent` sealed interface (`OnSideChangesEnabledChange`, `OnTimerEnabledChange`,
  `OnTimerSecondsChange` carrying a `RuleTimerKind` enum for the three timers) nested under a
  new `RuleFormEvent.OnTimingChange(event: TimingEvent)`, matching the existing
  `OnSetRulesChange` pattern and avoiding six near-duplicate events.
- Mapping extensions next to the existing `SetRules` mappers: `TimingRulesFormState.toRuleTimingRules()`
  and `RuleTimingRules.toFormState()`. Form state always holds valid values; the seconds value
  is preserved even when a timer or side changes is switched off.

`EditOrNewRuleViewModel` handles `OnTimingChange`, includes `sideChangesEnabled` and
`timingRules` in `RuleFormSnapshot`/`hasUnsavedChanges`, loads them in `loadRule` (normal and
duplicate paths), and writes both into `Rule` in `buildRule()`. `buildRule()` still always
stores `isSystem = false`.

### The editor gets a dedicated `TimingSection` and reusable duration control

Add `TimingSection.kt` under `feature/rules/form`, inserted in `EditOrNewRuleScreen` after
`DecidingSetSection`, separated by a `HorizontalDivider`, and before the save button. It uses
`RuleSection` and `SectionHeaderText` consistently with other sections and renders, in order:

1. `Entre puntos` / `Between points` timer row.
2. `Cambios de lado` / `Change of ends` master switch.
3. `Descanso de cambio de lado` / `Changeover break` timer row — only when the master switch
   is on; omitted from composition when off.
4. `Descanso entre sets` / `Set break` timer row.

Each timer row binds an existing `FormSwitch` to the timer enable flag and a new
`FormDurationPicker` to its duration. Turning a timer off disables the picker but keeps it
visible with its value; `FormDurationPicker` receives `enabled` and emits whole seconds.
Label strings use the agreed concise wording in both locales; the picker is a minutes-and-
seconds stepper rather than a Material time-of-day picker.

Add `FormDurationPicker` in `ui/designsystem/FormDurationPicker.kt`:

- Inputs: `seconds: Int`, `onSecondsChange: (Int) -> Unit`, `label: String?`, `enabled`,
  and min/max bounds (the form passes `RuleFormLimits.MIN_TIMER_SECONDS = 1` and
  `MAX_TIMER_SECONDS = 3599`).
- Shows padded `MM:SS` and provides minute and second stepper controls. Minute controls move
  by 60 seconds and second controls by 1 second, clamped to the passed bounds, so `00:00` is
  unreachable and `59:59` is the ceiling. All controls respect `enabled`.
- Exposes a shared `formatDurationMmSs(seconds: Int): String` formatter used by the control
  and `RuleDetailsCard`.

`RuleFormLimits` gains `MIN_TIMER_SECONDS = 1`, `MAX_TIMER_SECONDS = 3599`, and helpers for
picker enablement if needed by the component. No validation error state is added to the form
because the picker cannot produce an out-of-range value and no migration can introduce one.

### Details card mirrors the editor's visibility and shows off states

`RuleDetailsCard` gets a new `DetailsCard` after the deciding-set card, rendered when
`rule != null`. Its title row uses the existing primary/semi-bold `DetailsCardEntry` pattern
(`Tiempos` / `Timing`), followed by:

- `Cambios de lado` / `Change of ends` → `Activados`/`Desactivados` (EN `On`/`Off`).
- `Entre puntos` / `Between points` → `MM:SS` if enabled, else `Desactivado`/`Off`.
- `Descanso de cambio de lado` / `Changeover break` → only when side changes are enabled;
  `MM:SS` if enabled, else `Desactivado`/`Off`.
- `Descanso entre sets` / `Set break` → `MM:SS` if enabled, else `Desactivado`/`Off`.

`RuleDetailsScreen` already hosts `RuleDetailsCard`, so no screen/layout change is needed
beyond the card. Strings and content descriptions are added in both `values/strings.xml` and
`values-es/strings.xml` (English is the default resource file), never hardcoded.

### Schema bump without migration

`AppDatabase` moves from version 7 to 8; KSP exports schema `8.json` while `7.json` remains
historical. No `MIGRATION_7_8`, no repository/`AppModule` change, and no migration test case.
Development verification uninstalls and reinstalls so the database is recreated and system
rules seeded with new defaults; existing user-created rules do not survive that reset, which
the user explicitly accepted. Update `docs/agents/data.md` schema-version facts.

## Migration Plan

There is no data migration. Bump the Room schema to 8, export `8.json`, and reinstall the
app in development to recreate the database; system rules are seeded again with the new
defaults. Rollback is reverting the change and reinstalling again, since pre-release schema
changes intentionally discard local rules. Do not ship this without adding a real migration
if production installs exist.

## Risks / Trade-offs

- **[Reinstall loses user-created rules]** → Accepted pre-release policy; no migration is
  built. Revisit before any production release; a future migration would need to add columns
  with SQL defaults for legacy rows.
- **[Traditional cadence is hardcoded elsewhere]** → Deliberately out of scope. The live
  layer can derive side changes/breaks from existing scoring fields and these durations; a
  per-rule cadence field can be added later without changing the on/off + seconds model.
- **[No tiebreak timer could surprise users expecting a tiebreak break]** → Traditional ITF
  rules have no rest during a tiebreak; side changes every six points are untimed events. The
  editor does not invent one; discretionary timing remains for the future free clock.
- **[Two switches around side changes can be confused]** → The master switch hides the
  changeover row when off, keeps its values, and details omits the changeover entry while
  showing the master state; labels distinguish "cambios de lado" from "descanso de cambio de
  lado".
- **[No live screen consumes these fields yet]** → Kept the model minimal (three timers plus
  master switch, no schedule/cadence) and test round-trip/default/snapshot behavior so the
  contract is stable for the live feature.
- **[Duration picker arithmetic can produce `00:00` or overflow]** → Bounds are passed from
  `RuleFormLimits`, the component clamps every change to 1–3599 seconds, and tests cover
  bounds and formatting.
