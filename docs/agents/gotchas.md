# Current state and gotchas

Read this before assuming a feature, model, or dependency entrypoint already exists.

- Matches/Results are not implemented: the Matches tab shows a placeholder, and
  `NewMatchScreen`/`NewResultScreen` are empty. Don't assume match models, repositories, or
  flows exist.
- `NavigationRoot` reads app-wide singletons with `EntryPointAccessors` because it runs outside a
  Hilt composable. `AppDependenciesEntryPoint` exposes `UiMessageManager`, `AppFileManager`, and
  `UndoDeleteHandler`; add a getter there if the root needs another singleton.
- `UiMessageManager` is the only app-wide snackbar channel; `NavigationRoot` collects it once.
  ViewModels publish through it; screens read `LocalSnackbarHostState`. A message may carry a
  `UiMessageAction` (delete messages carry `UndoDelete`). `NavigationRoot` shows its label,
  uses a long snackbar duration when present, and dispatches `UndoDelete` to the application-
  scoped `UndoDeleteHandler`, which survives screen pop and publishes `restore_failed` on any
  restore failure.
- `UiEffectChannel` is single-consumer. Don't collect `effects` in more than one place.
- Forms pass screen args (IDs, locale) through Hilt assisted factories
  (`@HiltViewModel(assistedFactory = ...)` + `@AssistedInject`), not `SavedStateHandle`.
- Process-start work lives in `AppStartup.run()`, launched once from `MyApplication.onCreate` in
  the `@ApplicationScope` scope (camera cache cleanup on IO, soft-delete purge, then default-rule
  and default-surface seeding, in that order). `MainActivity` has no launch hook; don't move
  startup work back into an Activity or a top-level launch helper.