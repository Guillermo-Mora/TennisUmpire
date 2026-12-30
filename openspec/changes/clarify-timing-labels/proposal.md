# Proposal

## Why

The Timing section of the rule editor uses labels that are ambiguous or inconsistent with
each other: `Entre puntos`/`Between points` is telegraphed, `Descanso de cambio de lado`/
`Changeover break` uses a different term ("changeover") for the same concept the section
already calls "change of ends", and `Set break` doesn't say between what. The same labels are
shown on the rule details card, so the confusion is visible in two places. Tennis terminology
already calls the event a "change of ends" and its rest a break taken at that change, so the
copy should name each timer by when it runs.

## What Changes

- Rename the timing labels in English and Spanish, keeping a single consistent pattern
  (`Time between ...` for in-play timers, `Break at/between ...` for rests):
  - `Entre puntos` / `Between points` → `Tiempo entre puntos` / `Time between points`
  - `Cambios de lado` / `Change of ends` stays (canonical ITF term)
  - `Descanso de cambio de lado` / `Changeover break` → `Descanso por cambio de lado` /
    `Break at change of ends`
  - `Descanso entre sets` / `Set break` → `Descanso entre sets` (unchanged) /
    `Break between sets`
- Apply the same copy wherever the labels appear (rule editor and rule details card).
- No behavior, storage, timer kinds, or technical identifiers change.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `rule-timing`: the rule editor and rule details labels for the timing controls change to
  the clarified, consistent wording; behavior is unchanged.

## Impact

- `app/src/main/res/values/strings.xml` and `app/src/main/res/values-es/strings.xml`
  (timing label strings).
- `app/src/main/java/com/guimor/tennisumpire/feature/rules/form/TimingSection.kt` and
  `app/src/main/java/com/guimor/tennisumpire/feature/rules/components/RuleDetailsCard.kt`
  if any string resource keys are renamed for clarity.
- No database, ViewModel, navigation, or dependency changes.
