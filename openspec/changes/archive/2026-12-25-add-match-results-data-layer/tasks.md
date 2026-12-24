# Tasks

## 1. Domain model and Room entities

- [x] 1.1 Add `MatchStatus`, `MatchType`, and `TeamSide` enums plus Room entities `Match`, `MatchParticipant`, `MatchSet`, `Surface`, and the relation read model `MatchWithDetails`, with the columns, composite primary keys, indices, foreign keys, delete actions, and defaults from `design.md`; verify with `./gradlew :app:compileDebugKotlin`.
- [x] 1.2 Add test builders `MatchBuilder`, `MatchParticipantBuilder`, `MatchSetBuilder`, `MatchWithDetailsBuilder`, and `SurfaceBuilder` with realistic defaults and overrides; extend `BuildersTest` to cover the new builders and verify with `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.testing.builders.BuildersTest"`.

## 2. DAOs, schema version 7, and schema export

- [x] 2.1 Add `SurfaceDao` for the observable name-ordered catalog, name lookup, single insert returning the generated id, and batch insert; verify it compiles and its queries match `design.md`.
- [x] 2.2 Add `MatchDao` for the active paged relation query ordered by in-progress status, played date descending, and uid descending; direct and active-flow relation reads; transactional create with generated-id assignment to children; transactional active-only edit with child replacement; conditional soft delete/restore; and purge; verify it compiles and all queries and transactions match `design.md`.
- [x] 2.3 Register the four entities and both DAOs in `AppDatabase`, bump the schema from version 6 to 7 without a migration while keeping `LocalDateConverter`, and compile to generate `app/roomSchemas/com.guimor.tennisumpire.data.local.AppDatabase/7.json`; verify `7.json` contains the tables, composite primary keys, indices, and `CASCADE`/`SET NULL` foreign keys described in `design.md`.
- [x] 2.4 Update `docs/agents/data.md` for schema version 7, the new entities, reuse of `LocalDateConverter`, and the no-migration reinstall policy; verify the documentation matches the generated `7.json`.

## 3. Surface repository and default seeding

- [x] 3.1 Implement `SurfaceRepository`/`SurfaceRepositoryImpl`, `DefaultSurfaces` with the four literal names, `DefaultSurfacesInitializer` with logged non-blocking failures and cancellation propagation, and debug `FakeSurfaceRepository` with a no-arg preview constructor and failure injection; verify compilation and that fake behavior matches the contract.
- [x] 3.2 Add Robolectric in-memory Room tests for the surface catalog covering catalog observation, insert returning the generated id, seeding an empty/partial catalog, repeated seeding without duplicates, and literal default names, plus initializer tests for success, swallowed failure, and cancellation; verify with `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.data.local.surface.*"`.
- [x] 3.3 Wire `SurfaceDao`, `SurfaceRepository`, and `DefaultSurfacesInitializer` providers into `AppModule`, call `DefaultSurfacesInitializer.ensureDefaults()` from `AppStartup` after purge, and extend `AppStartupTest` to verify default surfaces are seeded without blocking rules/startup; verify with `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.AppStartupTest"`.
- [x] 3.4 Document the surface catalog, literal default names, name-filtered idempotent seeding, and startup behavior in `docs/agents/data.md`; verify it matches the implementation and tests.
- [x] 3.5 Update the shared debug-fakes list in `docs/agents/testing.md` with `FakeSurfaceRepository`; verify the listed path exists.

## 4. Match repository, paging, and transactional mutations

- [x] 4.1 Implement `MatchRepository`/`MatchRepositoryImpl` with paged active reads, direct and active-flow detail reads with deterministic child ordering, transactional create returning `OperationResult<Int>`, transactional edit/delete/restore, and purge, following the existing repository result conventions; verify compilation and query/transaction behavior against `design.md`.
- [x] 4.2 Add debug `FakeMatchRepository` with no-arg preview data, active/all exposure, paging source, failure injection, transactional child replacement, soft delete/restore, and purge mirroring the real repository; extend `FakeRepositoriesTest` and update the shared debug-fakes list in `docs/agents/testing.md`; verify with `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.testing.fakes.FakeRepositoriesTest"`.
- [x] 4.3 Add Robolectric in-memory Room read tests covering stored singles/doubles participants including guest and unselected slots, normal/tiebreak/supertiebreak set shapes and set-number ordering, paged ordering across statuses/dates/uids, exclusion of soft-deleted matches, ordered child lists, direct reads, and active-flow emission/null on delete and restore; verify with the new match read test class.
- [x] 4.4 Add Robolectric in-memory Room mutation tests covering atomic create with generated id, create rollback on child failure, edit replacing header/participants/sets, edit rollback on failure, edit/delete/restore `NotFound` and unchanged state for missing or wrong-state matches, and purge count plus cascade while preserving active matches and children; verify with the new match mutation test class.
- [x] 4.5 Add Robolectric in-memory Room reference tests covering rule edits leaving winner/sets unchanged, rule soft delete/restore active resolution, rule purge clearing `ruleId`, player soft delete leaving participants unchanged, player purge clearing `playerUid` while preserving participant/display name, and surface removal clearing `surfaceId`; verify with the new match reference test class.
- [x] 4.6 Document the match read model, paging order, transactional create/edit, repository result contract, and live rule/player/surface reference behavior in `docs/agents/data.md`; verify the documented names and behavior match the code.

## 5. Soft-delete integration, startup, and final verification

- [x] 5.1 Extend `SoftDeleteManager` with `MatchRepository`, `restoreMatch`, and `purgeDeletedMatches()` in `purgeAll()` with per-table failure isolation and cancellation propagation; update `AppModule` and all test constructor call sites, including `SoftDeleteManagerTest`, `UndoDeleteHandlerTest`, and `AppStartupTest`; verify with `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.data.local.SoftDeleteManagerTest" --tests "com.guimor.tennisumpire.ui.message.UndoDeleteHandlerTest"`.
- [x] 5.2 Add `SoftDeleteManagerTest` cases for match restore delegation success/failure, startup purge of soft-deleted matches, match purge failure isolation, and match purge cancellation; update `AppStartupTest` to verify startup purges deleted matches and still seeds rules and surfaces; verify with `./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.data.local.SoftDeleteManagerTest" --tests "com.guimor.tennisumpire.AppStartupTest"`.
- [x] 5.3 Update `docs/agents/data.md` to note that startup purge and soft-delete coordination include matches, and update `AppStartup`/`SoftDeleteManager` comments that still describe only players and rules; verify the documentation matches the final code.
- [x] 5.4 Run the full unit-test gate `./gradlew :app:testDebugUnitTest` and verify all tests pass.
- [x] 5.5 Run `./gradlew :app:assembleDebug` after production changes and verify the debug APK assembles successfully.

## Workflow follow-up

- Archive the change after review and successful full test gate.
