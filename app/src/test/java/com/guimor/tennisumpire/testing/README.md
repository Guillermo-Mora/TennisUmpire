# Shared test support

This package contains the shared test helpers:

- `builders/`: `PlayerBuilder`, `RuleBuilder`, `SetRulesBuilder`.
- `fakes/`: tests for the fake repositories and photo store.
- `recording/`: event, effect, and UI-message recorders.
- `rules/`: `MainDispatcherRule` for virtual-time ViewModel tests.

The fake repositories and `FakePhotoStore` live in the **debug** source set
(`app/src/debug/java/com/guimor/tennisumpire/`). They are shared with Android Studio previews,
so keep their no-argument constructors and default preview data intact.

Only the `testDebugUnitTest` variant is supported. Instrumented tests must not depend on the
debug fakes; use real implementations or dedicated androidTest fixtures instead.

See [docs/testing.md](../../../../../../../docs/testing.md) for the full contract.
