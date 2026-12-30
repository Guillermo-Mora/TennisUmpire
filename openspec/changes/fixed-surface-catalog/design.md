# Design

## Context

See `proposal.md` for motivation and the delta specs for required behavior. The app currently
storages surfaces with a Room entity, DAO, repository, startup seeding, and a `Match.surface_id`
foreign key. Other domain enums with localized labels (for example `Theme`) are plain Kotlin
enums carrying a `@StringRes displayName`, and Room persists enum properties by name as text.

## Goals / Non-Goals

**Goals:**

- Make surfaces a compile-time fixed catalog with localized labels.
- Remove all surface storage, seeding, creation, and startup wiring.
- Keep existing matches readable across the database upgrade.

**Non-Goals:**

- Adding a surface picker or match-results UI.
- Preserving user-created surface rows after the upgrade.

## Decisions

- **Enum in `domain/model/surface/Surface.kt`**: follow the `Theme` pattern with
  `HARD_COURT`, `GRASS`, `CLAY`, `CARPET` and `@param:StringRes val displayName`. Labels live in
  `values/strings.xml` and `values-es/strings.xml` (`hard_court`, `grass`, `clay`, `carpet`).
  Rejected keeping a repository because there is no dynamic data left to observe.
- **Match stores `Surface?` by enum name**: replace `surfaceId: Int?`, the surface foreign key,
  and its index with a nullable surface column. Room's enum mapping already handles the other
  enum columns, so no custom converter is needed. Rejected keeping `surfaceId` as an ordinal into
  the enum because ordinals are fragile under reordering.
- **Migration 8 to 9 rebuilds the match table**: create the new match shape, copy rows mapping
  old surface names (`Cemento` -> `HARD_COURT`, `Hierba` -> `GRASS`, `Tierra batida` -> `CLAY`,
  `Moqueta` -> `CARPET`) to enum names and everything else to null, drop the old match table and
  the Surface table, then rename the new table. Register the migration alongside `MIGRATION_1_2`.
  Rejected dropping and recreating the database because it would discard players, rules, and
  matches.

## Risks / Trade-offs

- [Custom surfaces disappear after upgrade] -> Accepted product decision; their match references
  become null while matches and children remain, and the migration is covered by tests.
- [Room schema mismatch on upgrade] -> Update the exported schema/version and verify migration
  behavior with JVM tests.
- [Leftover references to removed types] -> Remove DAO, repository, initializer, DI providers,
  startup call, builders, and related tests together; the unit-test gate catches leftovers.
