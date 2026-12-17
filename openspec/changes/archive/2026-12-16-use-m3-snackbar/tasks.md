# Tasks

## 1. Snackbar host and visuals

- [x] 1.1 Rewrite `app/src/main/java/com/guimor/tennisumpire/ui/designsystem/OperationSnackBarHost.kt` so `OperationSnackBarHost` renders `SnackbarHost(hostState = snackBarHostState)` with its default `Snackbar(snackbarData)` content, keeping `LocalSnackbarHostState` and `OperationSnackBarVisuals` (including `uiMessage`). Remove the leading icon, the `Row`s, the `Text`, the close `IconButton`, the `shadow`/`clip`/`background`, the host `padding(horizontal = 16.dp)` and `fillMaxWidth()`, `asString()`, `R`, `UiMessage`/`UiMessageType` imports and all icon imports. Verify the file contains only `SnackbarHost`, `LocalSnackbarHostState` and `OperationSnackBarVisuals`, `grep -n "Icon\|icon\|padding\|asString\|R.string" app/src/main/java/com/guimor/tennisumpire/ui/designsystem/OperationSnackBarHost.kt` returns no matches, and `./gradlew :app:assembleDebug` succeeds.
- [x] 1.2 In `app/src/main/java/com/guimor/tennisumpire/navigation/NavigationRoot.kt`, pass `withDismissAction = true` in the `OperationSnackBarVisuals(...)` construction inside the `showSnackbar` call, leaving duration and message resolution unchanged. Verify `grep -n "withDismissAction = true" app/src/main/java/com/guimor/tennisumpire/navigation/NavigationRoot.kt` returns one match and `./gradlew :app:assembleDebug` succeeds.
- [x] 1.3 Remove `content_description_close_message` from `app/src/main/res/values/strings.xml` and `app/src/main/res/values-es/strings.xml`. Verify `grep -rn "content_description_close_message" app/src` returns no matches and `./gradlew :app:assembleDebug` succeeds.

## 2. Integration verification

- [x] 2.1 Run the full gate `./gradlew :app:testDebugUnitTest` and confirm all tests pass, then run `./gradlew :app:assembleDebug` and confirm the build succeeds.
- [x] 2.2 Run `openspec validate use-m3-snackbar --strict` and confirm the change is valid with no warnings.
- [ ] 2.3 Manually check the snackbar in a release build (device check is user-only per `AGENTS.md`): show success, error and info messages and confirm there is no leading icon; confirm the native Material 3 dismiss icon is visible and closes the message; confirm a long message wraps instead of truncating; check light and dark themes (with dynamic color where available). Verify each case matches the expected result described in `specs/ui/snackbar/spec.md`.

## Workflow follow-up

- Implement the change with `/opsx-apply`.
- Archive the change after implementation and verification are complete.
