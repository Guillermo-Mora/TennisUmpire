# Current state and gotchas

Read this before assuming a feature, model, or dependency entrypoint already exists.

- Matches/Results are not implemented: the Matches tab shows a placeholder, and
  `NewMatchScreen`/`NewResultScreen` are empty. Don't assume match models, repositories, or
  flows exist.
- `NavigationRoot` reads app-wide singletons with `EntryPointAccessors` because it runs outside a
  Hilt composable. `AppDependenciesEntryPoint` exposes `UiMessageManager` and `AppFileManager`;
  add a getter there if the root needs another singleton.
- `UiMessageManager` is the only app-wide snackbar channel; `NavigationRoot` collects it once.
  ViewModels publish through it; screens read `LocalSnackbarHostState`.
- `UiEffectChannel` is single-consumer. Don't collect `effects` in more than one place.
- Forms pass screen args (IDs, locale) through Hilt assisted factories
  (`@HiltViewModel(assistedFactory = ...)` + `@AssistedInject`), not `SavedStateHandle`.