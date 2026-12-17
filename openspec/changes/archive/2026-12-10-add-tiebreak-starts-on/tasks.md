# Tasks

## 1. Data model, schema and defaults

- [x] 1.1 Add `@ColumnInfo val tiebreakStartsOn: Int? = null` to `SetRules`, immediately after
  `setDecider`, documenting that N means a tiebreak at N-N and `null` means the setting does not
  apply. Verify `./gradlew :app:compileDebugKotlin` succeeds.
- [x] 1.2 Bump `AppDatabase` to `version = 3`. Do **not** add `MIGRATION_2_3`, do not touch
  `Migrations.kt` or `di/AppModule.kt`, and do not add a `MigrationTest` case. Verify
  `./gradlew :app:assembleDebug` succeeds, the new
  `app/roomSchemas/com.guimor.tennisumpire.data.local.AppDatabase/3.json` contains
  `set_tiebreakStartsOn` and `deciding_set_tiebreakStartsOn` as nullable INTEGER columns, and
  `git diff --exit-code -- app/roomSchemas/com.guimor.tennisumpire.data.local.AppDatabase/2.json`
  reports no change.
- [x] 1.3 Add `tiebreakStartsOn = 6` to the eight normal `SetRules` blocks in `DefaultRules`
  and to the two deciding sets whose decider is a tiebreak; leave it `null` in the two classic
  deciding sets and in the doubles deciding set. Verify
  `./gradlew :app:testDebugUnitTest --tests '*DefaultRulesTest*'` passes.
- [x] 1.4 Add an invariant test in `DefaultRulesTest`: every default set block with
  `GAMES` + `TIEBREAK` stores `tiebreakStartsOn == gamesPerSet`, and every other block stores
  `null`. Verify the focused test command passes.
- [x] 1.5 Add `MAX_TIEBREAK_STARTS_ON = 50` and `canIncrementTiebreakStartsOn(value)` to
  `RuleFormLimits`, keeping the decrement floor at `MIN_NUMBER`. Extend `RuleFormLimitsTest`
  for 1 and 50 boundaries. Verify
  `./gradlew :app:testDebugUnitTest --tests '*RuleFormLimitsTest*'` passes.

## 2. Form state and mapping

- [x] 2.1 Add `TiebreakStartsOnOption { MAXIMUM_GAMES_DRAW, CUSTOM }` to `SetRulesFormState.kt`
  and add `tiebreakStartsOnOption` (default `MAXIMUM_GAMES_DRAW`) and
  `tiebreakStartsOnGames` (default 6) to `SetRulesFormState`. Verify
  `./gradlew :app:compileDebugKotlin` succeeds.
- [x] 2.2 Add the shared applicability helper (`showsTiebreakStart`) to `SetRulesFormState` for
  `setType == GAMES && setDecider == TIEBREAK`. Verify `./gradlew :app:compileDebugKotlin`
  succeeds and both the mapper and `SetsSection` will use it.
- [x] 2.3 In `SetRulesFormState.toSetRules()`, write `gamesPerSet` for `MAXIMUM_GAMES_DRAW`, the
  chosen count for `CUSTOM`, and `null` when the helper is false. Extend
  `EditOrNewRuleMappersTest` with: maximum stores `gamesPerSet`, custom stores the number,
  `TWO_GAMES_DIFFERENCE` stores null, and a `TIEBREAK` set type stores null even though the form
  keeps a `TIEBREAK` decider. Verify
  `./gradlew :app:testDebugUnitTest --tests '*EditOrNewRuleMappersTest*'` passes.
- [x] 2.4 In `SetRules.toFormState()`, derive `MAXIMUM_GAMES_DRAW` when the stored value is null
  or equals `gamesPerSet`, `CUSTOM` otherwise, and seed `tiebreakStartsOnGames` with the stored
  value or the block's `gamesPerSet`. Extend the mapper test with a round trip for maximum and
  custom values. Verify the focused mapper test passes.

## 3. ViewModel edits

- [x] 3.1 Add `OnTiebreakStartsOnOptionChange` and `OnTiebreakStartsOnGamesChange` to
  `SetRulesEvent`, and handle them in `EditOrNewRuleViewModel.onSetRulesChange`; selecting
  `CUSTOM` sets the count to the section's current `gamesPerSet`, and the games edit updates
  only the count. Verify `./gradlew :app:compileDebugKotlin` succeeds.
- [x] 3.2 Extend `EditOrNewRuleViewModelTest`: the option and count events update the correct
  section, entering custom seeds from `gamesPerSet`, changing `gamesPerSet` while in custom
  leaves the count untouched, and saving persists the expected value (maximum, custom, null).
  Verify `./gradlew :app:testDebugUnitTest --tests '*EditOrNewRuleViewModelTest*'` passes.

## 4. Rule editor and details UI

- [x] 4.1 In `SetsSection`, directly below the set decider row and only when
  `showsTiebreakStart` is true, render the new control: `FormSingleChoiceSegmentedButtonRow`
  with the block's `gamesPerSet` formatted as `N-N` and a custom option labelled `Custom` or
  `Custom (N-N)` while selected, plus the `FormNumberPicker` seeded with `gamesPerSet` and the
  1–50 limits when custom is selected. Verify `./gradlew :app:assembleDebug` compiles the
  screen and previews.
- [x] 4.2 In `RuleDetailsCard.SetDetails`, add the tiebreak start entry under *Set decider*,
  only when the stored value is not null: `N-N` when it equals `gamesPerSet`, `Custom (N-N)`
  otherwise. Update the preview to use a non-null value so the entry renders. Verify
  `./gradlew :app:assembleDebug` succeeds.
- [x] 4.3 Add the new strings to `values/strings.xml` and `values-es/strings.xml`: row label,
  `N-N` format, *Custom*, `Custom (N-N)`, details definition and picker label. Verify
  `./gradlew :app:assembleDebug` succeeds and `grep -n "tiebreak_starts_on"` finds each key in
  both files.

## 5. Test builders and integration verification

- [x] 5.1 Add `withTiebreakStartsOn(value: Int?)` to `SetRulesBuilder` and include it in
  `build()`. Verify `./gradlew :app:testDebugUnitTest --tests '*BuildersTest*'` passes and the
  existing builder defaults still leave the field `null`.
- [x] 5.2 Run `./gradlew :app:testDebugUnitTest` and confirm the full JVM suite passes.
- [x] 5.3 Run `./gradlew :app:assembleDebug` and confirm the debug build and its previews
  compile. Do not install or launch the app on a device or emulator.
- [x] 5.4 Run `openspec validate add-tiebreak-starts-on --strict` and confirm the change
  validates.

## Workflow follow-up

- Archive the change after the project's review requirements are satisfied.
- Verify the archived result.
