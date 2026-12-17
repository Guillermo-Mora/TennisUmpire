# Design

## Context

See `proposal.md` — Why. The relevant current state:

- `di/AppModule.kt` declares an `interface AppModule`, a `class AppModuleImpl(appContext)`
  whose properties build the graph once, and an empty placeholder `@Module object AppModule`
  left over from the initial dependency commit. The file does not compile as-is because two
  declarations share the name `AppModule`.
- `di/MyApplication.kt` already has `@HiltAndroidApp` but still assigns
  `appModule = AppModuleImpl(this)` in `onCreate()`.
- `MainActivity` already has `@AndroidEntryPoint` but still gets `SettingsViewModel` from a
  manual factory.
- Seven ViewModels expose a `Factory`; four of them take arguments from the Nav3 key
  (`playerUid`, `ruleUid`) and one also takes a computed `Locale`.
- `NavigationRoot` and `AddPhotoAlertDialog` read `MyApplication.appModule` directly.
- Nav3 gives each entry its own `ViewModelStoreOwner`, but it does **not** put Nav3 key
  arguments into `SavedStateHandle`. So `SavedStateHandle` is not an option for `playerUid` /
  `ruleUid` without reworking navigation.
- L2 ViewModel tests and previews construct ViewModels directly with the same constructor
  parameters they use today.
- Hilt 2.61 plugin, `hilt-android`, and `ksp(hilt-compiler)` are already configured.
  `androidx.hilt` artifacts are not yet declared.

## Goals / Non-Goals

**Goals**

- One Hilt graph that is a 1:1 replacement for `AppModuleImpl`.
- Zero manual ViewModel factories.
- No changes to repository/data class constructors, Room schema, or ViewModel behaviour.
- Keep direct construction working for L2 tests and previews.

**Non-Goals**

- Moving UI-level service lookups into ViewModels, or refactoring `AddPhotoAlertDialog`.
- Injecting ViewModels into non-Root composables or converting `OnboardingViewModel`
  (it has no dependencies and no factory).
- Adding Hilt test infrastructure (`@HiltAndroidTest`, `HiltTestApplication`). Only added if
  Robolectric turns out to need it.
- Cleaning up the unrelated `androidTestImplementation(libs.androidx.room.testing)` removal
  already present in `app/build.gradle.kts`.

## Decisions

### 1. `@Provides` module instead of `@Inject` constructors + `@Binds`

Keep the data classes untouched and translate `AppModuleImpl` into a
`@Module @InstallIn(SingletonComponent::class) object` with one `@Provides` per property.

**Why:** it is the smallest faithful diff and proves behaviour is unchanged. The alternative
(`@Inject constructor` on `PlayerRepositoryImpl`, `RuleRepositoryImpl`,
`UserPreferencesRepository`, `AppFileManager`, `AppPhotoStore`, `UiMessageManager`, plus
`@Binds` for the interfaces) is more idiomatic but touches six files and mixes two concerns in
one change. It can be a later, separate change if desired.

**Scoping:** `AppDatabase`, repositories, `AppFileManager`, `PhotoStore`, and `UiMessageManager`
are `@Singleton`. DAOs are unscoped: Room DAO objects are stateless wrappers and the current
code already creates them per repository.

`UiMessageManager` **must** be `@Singleton`. `NavigationRoot` collects its `messages` flow while
ViewModels call `show(...)`; separate instances would silently drop snackbars.

### 2. Assisted injection for the four ViewModels with navigation arguments

Use `@HiltViewModel(assistedFactory = X.Factory::class)`, `@AssistedInject`, and a nested
`@AssistedFactory interface Factory`. Constructor parameter order and names stay the same,
with `@Assisted` on the runtime values.

**Why:** Nav3 does not feed key arguments into `SavedStateHandle`, and the user explicitly wants
the factories gone. Assisted injection is the Dagger-supported way to supply those values at
creation time without reintroducing a service locator.

**Alternative rejected:** a sealed `EditTarget` (`New` / `Existing(uid)`) is cleaner typing but
changes public constructors used by tests and previews; keep it only as a fallback if Dagger
rejects nullable `@Assisted` parameters.

`EditOrNewPlayerViewModel.locale` stays an assisted parameter. It is computed today by the
factory from `AppCompatDelegate`; the Root will compute it and pass it to `factory.create(...)`.
No `Locale` binding is added to Hilt because `Locale` was never in `AppModule`.

### 3. `@EntryPoint` for the two non-ViewModel reads

`NavigationRoot` and `AddPhotoAlertDialog` are composables that read `appFileManager` and
`uiMessageManager`. Replace `MyApplication.appModule.X` with an `@EntryPoint` interface exposed
from `SingletonComponent`:

```kotlin
@EntryPoint
@InstallIn(SingletonComponent::class)
interface AppDependenciesEntryPoint {
    fun appFileManager(): AppFileManager
    fun uiMessageManager(): UiMessageManager
}
```

Obtain it once per composable with
`EntryPointAccessors.fromApplication(context.applicationContext, AppDependenciesEntryPoint::class.java)`
inside a `remember(context)`.

**Why:** this removes the service locator without redesigning either composable. Keeping
`AppModule` alive only for these two sites would leave two sources of truth for the same graph.

### 4. `hiltViewModel()` from `androidx.hilt:hilt-lifecycle-viewmodel-compose:1.4.0`

The roots run inside a Nav3 `NavDisplay` where each entry is its own `ViewModelStoreOwner`.
`hiltViewModel()` resolves against `LocalViewModelStoreOwner`, so it works per entry. In
`MainActivity`, use `by viewModels()`; `@AndroidEntryPoint` installs the Hilt-aware default
factory.

The assisted overload is
`hiltViewModel<VM, VM.Factory> { factory -> factory.create(arg) }`.

**Why 1.4.0 / `hilt-lifecycle-viewmodel-compose`:** it is the Navigation 3-compatible artifact;
`hilt-navigation-compose` is tied to Navigation 2. The version is separate from Dagger's 2.61.

### 5. Keep constructor defaults

`EditOrNewPlayerViewModel` and `EditOrNewRuleViewModel` keep `= Locale.getDefault()` and
`= null` defaults so L2 tests and `EditOrNewRuleScreenPreview` keep constructing them without
those arguments. Defaults are invisible to Dagger's generated factory, which always passes every
parameter explicitly. The `@AssistedFactory` methods themselves do not declare defaults.

## Risks / Trade-offs

- **Nullable `@Assisted Int?` may be rejected by Dagger KSP.** → Try it first. Fallback: change
  the assisted parameter to a sealed `EditTarget` and update the two forms, their tests, and
  previews. Do not reintroduce the factories.
- **`@HiltAndroidApp` application under Robolectric.** Four test classes run with
  `RobolectricTestRunner` and therefore instantiate the manifest `MyApplication`, now a Hilt
  application. Providers are lazy, so the database is not opened unless requested. → Run
  `./gradlew :app:testDebugUnitTest`; if the generated component fails to initialise, add
  `testImplementation(libs.hilt.android.testing)` + `kspTest(libs.hilt.compiler)` and configure
  Robolectric appropriately, without changing the project SDK.
- **Deleting `AppModule` before all call sites are migrated leaves the tree uncompilable in
  intermediate commits.** → Land the change as one atomic commit, or keep the placeholder
  `object` until the last step and delete it with the interface and impl together.
- **`di/MainViewModel.kt` has `@HiltViewModel` without `@Inject constructor()`.** It fails the
  build regardless of this change. → Resolve it first (delete the scratch file or add
  `@Inject constructor()`); it is not part of the migrated graph.
- **Two `AppModule` declarations in one file.** → The implementation replaces the whole file;
  the interface and impl must both disappear.
- **`hiltViewModel()` re-creation with assisted args.** If the assisted values change for the
  same store owner, the ViewModel is not recreated. Current navigation creates a new entry (and
  store owner) per UID, so this matches today's factory behaviour.

## Migration Plan

1. Resolve `di/MainViewModel.kt` so the baseline can compile.
2. Add the `androidx.hilt:hilt-lifecycle-viewmodel-compose` dependency.
3. Rewrite `di/AppModule.kt` as the `@Provides` module; remove the interface, impl, and
   `MyApplication.appModule` assignment.
4. Annotate the three no-argument ViewModels and the four assisted ViewModels; delete the
   factory code, `EditOrNewPlayerViewModelFactory.kt`, and unused imports.
5. Add `AppDependenciesEntryPoint` and switch the two direct reads.
6. Switch every `viewModel(factory = ...)` / `by viewModels { ... }` call site.
7. Run `./gradlew :app:testDebugUnitTest` and assemble the debug APK.

Rollback is a normal `git revert` of the single commit; no data migration or schema change is
involved.

## Open Questions

None that change the approach. The only genuinely deferrable unknown is whether Robolectric
needs Hilt test artifacts; it is handled reactively in the verification task.
