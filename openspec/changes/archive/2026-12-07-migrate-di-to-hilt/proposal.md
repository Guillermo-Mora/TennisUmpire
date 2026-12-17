# Proposal

## Why

The app has a hand-written service locator (`AppModule` / `AppModuleImpl`) plus seven
ViewModel factories that all reach into `MyApplication.appModule`. Hilt dependencies and
`@AndroidEntryPoint` are already in the build, so the manual graph is now duplicated
infrastructure: every new dependency must be added to the locator and to each factory that
needs it. Completing the migration removes that duplication before more features depend on it.

## What Changes

- Mark `MyApplication` with `@HiltAndroidApp` (it already has it) and delete the
  `companion object { lateinit var appModule }` service locator.
- Replace `AppModule` / `AppModuleImpl` with a Hilt `@Module @InstallIn(SingletonComponent)`
  object whose `@Provides` functions build exactly the same graph: `AppDatabase`, the DAOs,
  `UserPreferencesRepository`, `PlayerRepositoryImpl`, `RuleRepositoryImpl`, `AppFileManager`,
  `PhotoStore`, and `UiMessageManager`.
- Annotate the seven ViewsModels that currently have factories with `@HiltViewModel` and add
  `@Inject` constructors. Keep their constructor signatures unchanged so existing L2 tests and
  previews still compile.
- Use assisted injection (`@AssistedInject` + `@AssistedFactory`) for the four ViewModels that
  take a navigation argument (`playerUid`, `ruleUid`, `locale`) so those factories can be
  deleted.
- Replace `viewModel(factory = ...)` call sites with `hiltViewModel()` in the eight composable
  call sites (`MainActivity`, `NavigationRoot`, `SettingsRoot`, `OnboardingSettingsRoot`,
  `PlayersRoot`, `RulesRoot`, `PlayerProfileRoot`, `RuleDetailsRoot`, `PlayerFormRoot`,
  `RuleFormRoot`) and with `by viewModels()` in `MainActivity`.
- Replace the two remaining direct `MyApplication.appModule` reads (`NavigationRoot` snackbar
  collection and `AddPhotoAlertDialog` file/camera actions) with a small
  `@EntryPoint` that exposes the same two dependencies 1:1.
- Delete `AppModule.kt` (interface + impl + placeholder object), `EditOrNewPlayerViewModelFactory.kt`,
  and every `companion object { val Factory ... }` / `fun Factory(...)` used only for DI.
- Add the one missing dependency:
  `androidx.hilt:hilt-lifecycle-viewmodel-compose:1.4.0` (Navigation 3 compatible).

**BREAKING** for anything that still references `MyApplication.appModule` or the deleted
`Factory` properties. All in-repo call sites are updated by this change.

## Capabilities

### New Capabilities

None. This is a pure dependency-injection refactor: user-visible behaviour, navigation,
persistence, and ViewModel contracts do not change. `.openspec.yaml` sets `skip_specs: true`.

### Modified Capabilities

None. No existing spec exists and no requirement text changes.

## Impact

- `app/src/main/java/com/guimor/tennisumpire/di/` (`AppModule.kt`, `MyApplication.kt`).
- `app/src/main/java/com/guimor/tennisumpire/MainActivity.kt`.
- `app/src/main/java/com/guimor/tennisumpire/navigation/NavigationRoot.kt`.
- `app/src/main/java/com/guimor/tennisumpire/ui/designsystem/AddPhotoAlertDialog.kt`.
- The seven ViewModels and their Root composables, plus `OnboardingSettingsRoot`.
- `gradle/libs.versions.toml` and `app/build.gradle.kts` (one new artifact).
- No changes to data classes, Room schema, repository implementations, L2 tests, or previews:
  constructors keep the same parameters, and previews continue constructing ViewModels directly.
- `di/MainViewModel.kt` currently has `@HiltViewModel` without an `@Inject` constructor and
  blocks the build. It is unrelated to this change; resolve it before implementing (delete it
  or add `@Inject constructor()`).
