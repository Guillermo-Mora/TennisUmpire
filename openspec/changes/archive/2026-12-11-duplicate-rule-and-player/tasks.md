# Tasks

## 1. Resources

- [x] 1.1 Add `duplicate` and `duplicate_name_format` (`%1$s (copy)` in English, `%1$s (copia)` in
  Spanish) to `values/strings.xml` and `values-es/strings.xml`; verify both files define both keys
  and the format keeps the `%1$s` placeholder.

## 2. Copy semantics in the form ViewModels

- [x] 2.1 Add `duplicateFromUid` to `EditOrNewRuleViewModel` and its assisted factory, load the
  source rule, build the name with the passed copy format, force `favourite = false`, add
  `isDuplicate` to `EditOrNewRuleUiState`, and capture the unsaved snapshot after the duplicate
  loads. Update `RuleFormRoot` to resolve `duplicate_name_format` and pass
  `duplicateFromUid = null` for the existing routes. Verify with
  `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.feature.rules.form.EditOrNewRuleViewModelTest"`.

- [x] 2.2 Add rule duplicate ViewModel tests: all fields copied, name suffixed, favourite forced to
  false, save inserts a new rule, an untouched duplicate navigates back without the dialog, and an
  edited duplicate opens the dialog. Verify with the targeted test command from 2.1, including the
  new cases.

- [x] 2.3 Apply the same duplicate source, factory, `isDuplicate`, and post-load snapshot changes
  to `EditOrNewPlayerViewModel`, `EditOrNewPlayerUiState`, and `PlayerFormRoot`. Keep the last name
  unchanged, force `favourite = false`, and keep `oldPlayerEditPhotoUri = null` for duplicates.
  Verify with
  `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.feature.players.form.EditOrNewPlayerViewModelTest"`.

- [x] 2.4 Add player duplicate ViewModel tests: fields copied, first name suffixed, last name
  unchanged, favourite forced to false, the copy photo persisted, the source photo not deleted,
  save inserts a new player, and an untouched duplicate navigates back without the dialog. Verify
  with the targeted test command from 2.3, including the new cases.

## 3. Entry points, menu, and navigation

- [x] 3.1 Add `NavRoutesRoot.DuplicateRule` and `NavRoutesRoot.DuplicatePlayer`, register their
  entries so the form roots receive `duplicateFromUid`, and add duplicate navigation callbacks,
  events, and effects through `MainRoot`/`MainScreen`, the Rules/Players list roots and screens,
  and the details/profile roots and screens. Verify with `./gradlew :app:assembleDebug`.

- [x] 3.2 Add the Duplicate item to `CardOptionsMenu` below Edit and above the delete divider,
  using `content_copyIcon`, with the item count and shape indices adjusted for the details/no
  details variants. Add the duplicate callback to `RuleListCard`, `PlayerListCard`,
  `RuleTitleCard`, and `PlayerTitleCard`, and wire the screens to the navigation callbacks. Verify
  with `./gradlew :app:assembleDebug` and confirm the existing previews still compile.

- [x] 3.3 Add `RuleDetailsViewModel` and `PlayerProfileViewModel` tests asserting that the new
  duplicate event emits the duplicate navigation effect with the source uid. Verify with
  `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.feature.rules.details.RuleDetailsViewModelTest" --tests "com.guimor.tennisumpire.feature.players.profile.PlayerProfileViewModelTest"`.

## 4. Focus and selection on load

- [x] 4.1 Extend `FormTextField` with an internal `TextFieldValue` and an opt-in
  `selectAllOnLoad` parameter, preserving the existing String-based API and the visual
  transformations used by height and weight. Verify with `./gradlew :app:assembleDebug` and
  confirm the existing form call sites compile unchanged.

- [x] 4.2 In `EditOrNewRuleScreen` and `EditOrNewPlayerScreen`, when the duplicate state has
  loaded, request focus on the name field, bring it into view, show the keyboard, and select the
  whole name; keep normal create/edit unchanged and guard the one-time selection so rotation does
  not repeat it. Verify with `./gradlew :app:assembleDebug` and code review that the effect is
  gated on the duplicate state.

## 5. Integration verification

- [x] 5.1 Run `./gradlew :app:testDebugUnitTest` and confirm the full suite passes.

- [x] 5.2 Run `./gradlew :app:assembleDebug` and confirm the change does not touch Room entities,
  schemas, or migrations, using `git status --short app/roomSchemas app/src/main/java/com/guimor/tennisumpire/data/local`.

- [x] 5.3 Review the four menu surfaces in both locales: Duplicate appears below Edit with the
  copy icon, both strings are present in English and Spanish, and no user-facing copy is
  hardcoded.

## Workflow follow-up

- Archive the change after the project review requirements are satisfied.
