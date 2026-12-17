# Tasks

## 1. Preparation

- [x] 1.1 Resolve the scratch `di/MainViewModel.kt` that currently has `@HiltViewModel` without an `@Inject constructor()`: delete the file if it was only an experiment, or add `@Inject constructor()`. Verify `grep -n "class MainViewModel" -A 4 app/src/main/java/com/guimor/tennisumpire/di/MainViewModel.kt` shows a constructor Hilt can generate (or the file is gone).
- [x] 1.2 Add the Navigation 3-compatible Hilt ViewModel artifact to `gradle/libs.versions.toml` (`androidx.hilt` version `1.4.0`, library `hilt-lifecycle-viewmodel-compose`) and wire `implementation(libs.androidx.hilt.hilt.lifecycle.viewmodel.compose)` in `app/build.gradle.kts`. Verify `./gradlew :app:dependencies --configuration debugRuntimeClasspath | grep hilt-lifecycle-viewmodel-compose` resolves to `1.4.0`.

## 2. Hilt graph

- [x] 2.1 Rewrite `di/AppModule.kt` as the `@Module @InstallIn(SingletonComponent::class) object` from `design.md` (Decision 1): providers for `AppDatabase`, `PlayerDao`, `RuleDao`, `UserPreferencesRepository`, `PlayerRepository`, `RuleRepository`, `AppFileManager`, `PhotoStore`, `UiMessageManager`. Use `@ApplicationContext Context` instead of the stored `appContext`, keep `"tennis-umpire-db"`, `AndroidSQLiteDriver()`, and `MIGRATION_1_2`, and scope database, repositories, file manager, photo store, and message manager as `@Singleton`. Verify the file declares exactly one `AppModule` and no `AppModuleImpl`.
- [x] 2.2 Remove the `companion object { lateinit var appModule }` and the `onCreate()` assignment from `di/MyApplication.kt`, leaving `@HiltAndroidApp`, `attachBaseContext`, and `MultiDex.install(this)`. Verify `grep -rn "appModule" app/src/main/java/com/guimor/tennisumpire/di/` returns no matches.
- [x] 2.3 Confirm the provider types match the interfaces the ViewModels consume (`PlayerRepository`, `RuleRepository`, `PhotoStore`) so no consumer needs the `*Impl` type. Verify by listing the return types in `AppModule.kt`.

## 3. ViewModels without navigation arguments

- [x] 3.1 Convert `SettingsViewModel`, `PlayersViewModel`, and `RulesViewModel` to `@HiltViewModel class X @Inject constructor(...)` keeping the exact parameter list, and delete their `companion object` factory blocks plus the now-unused `ViewModelProvider`/`initializer`/`viewModelFactory`/`MyApplication` imports. Verify `grep -rn "Factory" app/src/main/java/com/guimor/tennisumpire/feature/settings/SettingsViewModel.kt app/src/main/java/com/guimor/tennisumpire/feature/players/list/PlayersViewModel.kt app/src/main/java/com/guimor/tennisumpire/feature/rules/list/RulesViewModel.kt` returns no matches.
- [x] 3.2 Switch `MainActivity` to `by viewModels()` and `NavigationRoot`, `SettingsRoot`, `OnboardingSettingsRoot`, `PlayersRoot`, and `RulesRoot` to `hiltViewModel()` (import `androidx.hilt.navigation.compose.hiltViewModel` or the new artifact's package, whichever the dependency exposes). Verify `grep -rn "viewModel(factory" app/src/main/java` returns no matches for these files and the app still declares one `SettingsViewModel` shared by `MainActivity`, `NavigationRoot`, and `OnboardingSettingsRoot` through the entry `ViewModelStoreOwner`.

## 4. ViewModels with navigation arguments

- [x] 4.1 Convert `PlayerProfileViewModel` and `RuleDetailsViewModel` to `@HiltViewModel(assistedFactory = ...::Factory::class)` with `@AssistedInject`, mark `playerUid` / `ruleUid` as `@Assisted`, add the nested `@AssistedFactory interface Factory`, delete the old companion factories and unused imports, and update `PlayerProfileRoot` / `RuleDetailsRoot` to `hiltViewModel<VM, VM.Factory> { it.create(uid) }`. Verify `grep -rn "ViewModelProvider" app/src/main/java/com/guimor/tennisumpire/feature/players/profile app/src/main/java/com/guimor/tennisumpire/feature/rules/details` returns no matches and each ViewModel still exposes `playerUid` / `ruleUid`.
- [x] 4.2 Convert `EditOrNewRuleViewModel` to assisted injection with `@Assisted ruleUid: Int? = null`, delete its companion factory, and update `RuleFormRoot` to `hiltViewModel<EditOrNewRuleViewModel, EditOrNewRuleViewModel.Factory> { it.create(ruleUid) }`. Verify `EditOrNewRuleScreenPreview`, `RuleFormRootCreatePreview`, and `RuleFormRootEditPreview` still construct the ViewModel directly and the module compiles at the debug source set.
- [x] 4.3 Convert `EditOrNewPlayerViewModel` to assisted injection with `@Assisted locale: Locale = Locale.getDefault()` and `@Assisted playerUid: Int? = null`, delete `EditOrNewPlayerViewModelFactory.kt`, and update `PlayerFormRoot` to compute `locale` from `AppCompatDelegate.getApplicationLocales().get(0) ?: Locale.getDefault()` and call `factory.create(locale, playerUid)`. Verify `grep -rn "editOrNewPlayerViewModelFactory" app/src` returns no matches and the L2 test constructor call still compiles unchanged.

## 5. Remaining direct reads

- [x] 5.1 Add `di/AppDependenciesEntryPoint.kt` with an `@EntryPoint @InstallIn(SingletonComponent::class)` interface exposing `appFileManager(): AppFileManager` and `uiMessageManager(): UiMessageManager`. Verify the interface lists exactly those two members.
- [x] 5.2 Replace every `MyApplication.appModule` read in `navigation/NavigationRoot.kt` and `ui/designsystem/AddPhotoAlertDialog.kt` with a `remember(context)`-cached `EntryPointAccessors.fromApplication(...)` lookup, and remove the `MyApplication` imports. Verify `grep -rn "MyApplication.appModule" app/src` returns no matches.
- [x] 5.3 Confirm `AppModule.kt` contains no compatibility leftovers (no interface, no impl, no unused imports) and that `UiMessageManager` is still a single `@Singleton` instance shared by the snackbar collector and every ViewModel. Verify by reading the module and grepping `@Singleton` above the `provideUiMessageManager` function.

## 6. Integration verification

- [x] 6.1 Run `./gradlew :app:testDebugUnitTest` and confirm every L1/L2 test and the four Robolectric classes pass. If Robolectric fails to start the Hilt application, add `testImplementation(libs.hilt.android.testing)` and `kspTest(libs.hilt.compiler)` without changing the project SDK, then re-run.
- [x] 6.2 Run `./gradlew :app:assembleDebug` and confirm the debug APK builds, which also compiles the `debug` source set previews that construct ViewModels directly.
- [x] 6.3 Manually check the four assisted flows on a device/emulator: open a player profile, edit a player, open rule details, and edit a rule, confirming the UID passed to the ViewModel matches the tapped item and back navigation recreates the ViewModel per entry.
- [x] 6.4 Verify the snackbar path still works end to end (delete a player, then a rule) so the single `UiMessageManager` instance is confirmed across `NavigationRoot` and the ViewModels.
- [x] 6.5 Run `openspec validate migrate-di-to-hilt --strict` and confirm the change validates with `skip_specs: true`.

## Workflow follow-up

- Archive the change after the project's review requirements are satisfied.
- Verify the archived result.
