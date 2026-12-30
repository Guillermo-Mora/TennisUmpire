# Tasks

## 1. Fixed surface model and labels

- [x] 1.1 Add `domain/model/surface/Surface.kt` with `HARD_COURT`, `GRASS`, `CLAY`, `CARPET` and a `@StringRes displayName`, and add `hard_court`, `grass`, `clay`, `carpet` to both `strings.xml` files with the English and Spanish labels from the spec; verify with `./gradlew :app:testDebugUnitTest`.
- [x] 1.2 Add a unit test asserting the four surface values and their localized labels, including the English and Spanish resources; verify the test passes with `./gradlew :app:testDebugUnitTest`.

## 2. Match storage and migration

- [x] 2.1 Replace `Match.surfaceId: Int?` with a nullable `Surface?` stored by name, remove the surface foreign key and index, and bump `AppDatabase` to version 9; verify compilation and `:app:testDebugUnitTest`.
- [x] 2.2 Add `MIGRATION_8_9` that rebuilds the match table without the surface foreign key, maps `Cemento`, `Hierba`, `Tierra batida`, and `Moqueta` to the matching enum names, clears unknown or custom surface references to null, drops the `Surface` table, and register it in `AppModule`; verify with migration-focused tests in the JVM suite.
- [x] 2.3 Update `MatchBuilder` and match repository tests to use `Surface?`, replacing the surface-deletion test with migration and surface round-trip coverage; verify with `./gradlew :app:testDebugUnitTest`.

## 3. Remove persisted surface layer

- [x] 3.1 Delete the `data/local/surface` entity, DAO, repository, defaults, and initializer, remove the surface entity and DAO from `AppDatabase`, and remove surface DAO/repository/initializer providers from `AppModule`; verify no production references remain.
- [x] 3.2 Remove surface seeding from `AppStartup` and update `AppStartupTest` accordingly; verify `./gradlew :app:testDebugUnitTest` passes.
- [x] 3.3 Remove `FakeSurfaceRepository`, `SurfaceBuilder`, and surface-specific tests under `data/local/surface`, updating `BuildersTest`; verify `./gradlew :app:testDebugUnitTest` passes.
- [x] 3.4 Run `./gradlew :app:assembleDebug` and `./gradlew :app:testDebugUnitTest` to confirm the complete change builds and passes.
