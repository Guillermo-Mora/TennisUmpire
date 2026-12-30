# Proposal

## Why

Tennis surfaces are a fixed, small set that does not need persistence, user-created entries, or
startup seeding. Storing them in a Room table adds a DAO, repository, initializer, and migration
surface for a catalog the app fully controls, and leaves room for custom surfaces the product
does not want.

## What Changes

- Replace the persisted `Surface` entity, DAO, repository, and startup seeding with a fixed
  domain enum of four surfaces: `HARD_COURT`, `GRASS`, `CLAY`, and `CARPET`.
- Surface labels become localized string resources: `hard_court` (`Hard court` / `Cemento`),
  `grass` (`Grass` / `Hierba`), `clay` (`Clay` / `Tierra batida`), `carpet`
  (`Carpet` / `Moqueta`).
- **BREAKING** Remove user-created surfaces and the `Surface` table.
- Change `Match` to store an optional `Surface` enum by name instead of a nullable foreign key
  `surface_id`, and add a database migration from version 8 to 9 that maps existing default
  surface names to enum values and clears unknown or custom references to null.
- Remove surface seeding from application startup, dependency injection, and tests.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `data/surfaces`: the catalog becomes a fixed, localized enum with no seeding, persistence, or
  custom entries.
- `data/match-results`: the match surface reference becomes an optional fixed surface value
  rather than a nullable reference to a stored surface row.

## Impact

- `app/src/main/java/com/guimor/tennisumpire/data/local/surface/` (removed entity, DAO,
  repository, defaults, initializer) and new
  `domain/model/surface/Surface.kt`.
- `AppDatabase`, `Migrations`, `Match`, `AppModule`, `AppStartup`.
- `values/strings.xml` and `values-es/strings.xml`.
- Room schema/version 8 to 9 migration.
- Surface repository tests, match reference tests, builders, and `AppStartupTest`.
