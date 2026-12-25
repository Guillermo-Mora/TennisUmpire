# Tasks

## 1. Data model, schema and defaults

- [x] 1.1 In `data/local/rule/Rule.kt`, add `RuleTimingRules` with the six flat timer fields
  (`pointIntervalEnabled/Seconds = true/25`, `changeoverEnabled/Seconds = true/90`,
  `setBreakEnabled/Seconds = true/120`), add `sideChangesEnabled: Boolean = true` to `Rule`,
  and embed `@Embedded(prefix = "timing_") val timingRules: RuleTimingRules =
  RuleTimingRules()`. Verify `./gradlew :app:compileDebugKotlin` succeeds.
- [x] 1.2 Bump `AppDatabase` to `version = 8`; do not add a migration, do not touch
  `Migrations.kt` or `di/AppModule.kt`, and do not add a `MigrationTest` case. Verify
  `./gradlew :app:assembleDebug` succeeds, the new
  `app/roomSchemas/com.guimor.tennisumpire.data.local.AppDatabase/8.json` contains the seven
  new NOT NULL columns (`sideChangesEnabled` plus the six `timing_` columns), and
  `git diff --exit-code -- app/roomSchemas/com.guimor.tennisumpire.data.local.AppDatabase/7.json`
  reports no change.
- [x] 1.3 Extend `testing/builders/RuleBuilder.kt` with `withSideChangesEnabled` and
  `withTimingRules` and include both in `build()`; keep traditional defaults. Verify
  `./gradlew :app:testDebugUnitTest --tests "*BuildersTest*"` passes and default-built rules
  have side changes enabled and the three traditional timers.
- [x] 1.4 Keep `DefaultRules` relying on the `Rule`/`RuleTimingRules` constructor defaults
  (no per-rule duplication, no seed patch) and extend `DefaultRulesTest` so every default rule
  is asserted to have side changes enabled and the three timers enabled at 25, 90 and 120
  seconds. Verify `./gradlew :app:testDebugUnitTest --tests "*DefaultRulesTest*"` passes.
- [x] 1.5 Update `docs/agents/data.md` for Room schema version 8, the embedded rule timing
  block and the continued no-migration/reinstall policy. Verify the document mentions version
  8 and the new `Rule` fields.

## 2. Form state, mapping and ViewModel

- [x] 2.1 Add `RuleTimerFormState(enabled, seconds)` and `TimingRulesFormState(pointInterval,
  changeover, setBreak)` with traditional defaults, add `sideChangesEnabled` and `timingRules`
  to `EditOrNewRuleUiState`, and add `MIN_TIMER_SECONDS = 1`, `MAX_TIMER_SECONDS = 3599` and
  any needed limit helpers to `RuleFormLimits`. Verify
  `./gradlew :app:testDebugUnitTest --tests "*RuleFormLimitsTest*"` passes with assertions for
  the 1 and 3599 boundaries and the compile task succeeds.
- [x] 2.2 Add the `TimingEvent` sealed interface (side-changes change, timer enable change,
  timer seconds change with a timer identity enum) and `RuleFormEvent.OnTimingChange`; add
  `TimingRulesFormState.toRuleTimingRules()` and `RuleTimingRules.toFormState()` mapping
  extensions. Extend `EditOrNewRuleMappersTest` with default, custom and round-trip cases for
  all three timers, including disabled timers retaining their seconds. Verify
  `./gradlew :app:testDebugUnitTest --tests "*EditOrNewRuleMappersTest*"` passes.
- [x] 2.3 Handle `OnTimingChange` in `EditOrNewRuleViewModel`, mapping each timer event to the
  correct timer and side-changes event to the master flag. Extend
  `EditOrNewRuleViewModelTest` to cover changing each timing control in state. Verify
  `./gradlew :app:testDebugUnitTest --tests "*EditOrNewRuleViewModelTest*"` passes.
- [x] 2.4 Include `sideChangesEnabled` and `timingRules` in `RuleFormSnapshot` and
  `hasUnsavedChanges()`, load them from the stored rule in `loadRule()` for edit and duplicate
  paths, and write both in `buildRule()` while keeping `isSystem = false`. Extend
  `EditOrNewRuleViewModelTest` for: loading custom timing values, duplicating them, saving
  all timing values, saving with side changes off still persisting changeover settings, and
  timing edits triggering the unsaved-changes prompt (untouched timing not prompting). Verify
  the focused ViewModel test command passes.

## 3. Duration control and localized strings

- [x] 3.1 Add the new resources to both `values/strings.xml` and `values-es/strings.xml`:
  section title (`Timing`/`Tiempos`), `Change of ends`/`Cambios de lado`,
  `Between points`/`Entre puntos`, `Changeover break`/`Descanso de cambio de lado`,
  `Set break`/`Descanso entre sets`, timer-off value (`Off`/`Desactivado`), side-changes
  on/off values (`On`/`Off`, `Activados`/`Desactivados`), and accessibility descriptions for
  the duration steppers. Verify `./gradlew :app:assembleDebug` succeeds and every new key
  exists in both files.
- [x] 3.2 Add `ui/designsystem/FormDurationPicker.kt` with the `MM:SS` display, minute and
  second stepper controls, `enabled` support and min/max bounds parameters, plus the shared
  `formatDurationMmSs(seconds)` formatter. Factor the clamp/step arithmetic into testable
  functions; cover formatting (`25 → 00:25`, `90 → 01:30`, `120 → 02:00`, `3599 → 59:59`),
  no escape from `00:01` or `59:59`, and `00:00` unreachable with unit tests. Verify the
  focused test command and `./gradlew :app:assembleDebug` pass.

## 4. Rule editor Timing section

- [x] 4.1 Create `feature/rules/form/TimingSection.kt` using `RuleSection` and
  `SectionHeaderText` with the `Tiempos`/`Timing` title. Render, in order: the between-points
  timer row, the side-changes master switch, the changeover timer row only when side changes
  are enabled, and the set-break timer row. Each timer row has its `FormSwitch` and
  `FormDurationPicker`; turning the timer off disables the picker without hiding it, and the
  picker uses the form limits as bounds. Verify `./gradlew :app:assembleDebug` compiles the
  section and preview.
- [x] 4.2 Insert `TimingSection` into `EditOrNewRuleScreen` after `DecidingSetSection` and
  before the save button, separated by `HorizontalDivider`, passing the timing state and
  events. Verify `./gradlew :app:assembleDebug` succeeds and the section appears after the
  deciding-set section.

## 5. Rule details Timing card

- [x] 5.1 In `RuleDetailsCard`, render a new `DetailsCard` after the deciding-set card when
  the rule is non-null. Add the `Tiempos`/`Timing` title row and entries showing side changes
  (`Activados`/`Desactivados`, `On`/`Off`), every timer as `MM:SS` when enabled or
  `Desactivado`/`Off` when disabled, omitting the changeover entry when side changes are off;
  update the preview with timing values. Verify `./gradlew :app:assembleDebug` succeeds and the
  preview compiles.

## 6. Integration verification

- [x] 6.1 Run `./gradlew :app:testDebugUnitTest` and confirm the full JVM suite passes.
- [x] 6.2 Run `./gradlew :app:assembleDebug` and confirm the debug build and previews compile;
  do not install or launch the app on a device or emulator.
- [x] 6.3 Run `openspec validate add-rule-timing --strict` and confirm the change validates.

## Workflow follow-up

- Archive the change after the project's review requirements are satisfied.
- Verify the archived result.
