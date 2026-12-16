# Data reference

Read this before touching Room, repositories, photos, preferences persistence, or units.

## Room and repositories

- Room database `tennis-umpire-db`, entities `Player` and `Rule`, schema version 5,
  `exportSchema = true`, JSON under `app/roomSchemas/`.
- At this development stage entity changes do not get a migration. Bump the version, let KSP
  export the new schema JSON (`5.json` for version 5), and reinstall the app so Room recreates the
  database. There is no 4→5 migration, so an existing install cannot open the database until it
  is reinstalled. `MIGRATION_1_2` is the only migration kept; the later steps were intentionally
  skipped because there are no production installs to protect. Revisit this policy before
  shipping. `MigrationTest` only covers the migrations that exist.
- Name uniqueness is not enforced by the database: `Player` has no indices and `Rule` keeps only
  a non-unique index on `name` for `ORDER BY name`. Duplicate names are allowed. Both forms check
  their own table for a case-insensitive match (per name component for players) before saving,
  exclude the edited record, and ask for confirmation in a dialog; the check lives in the form
  layer, not the repositories.
- Repositories convert exceptions into `OperationResult`/`MutationResult` and keep errors as
  values instead of throwing through the UI. There is no constraint-violation mapping:
  `OperationError.AlreadyExists` was removed, and other exceptions propagate.
- Bounded catalogs (rules) expose `Flow<List<Rule>>` inside the single state. Unbounded
  collections (players; future matches) use Room `PagingSource` + `Pager` because the list grows
  with match history. Do not switch one model to the other.
- `DefaultRulesInitializer` seeds default rules once per install from `MyApplication` in the app
  scope. `RuleRepositoryImpl.insertRules` filters the batch against the existing rule names with
  exact equality and inserts only the remaining rows, so seeding stays idempotent without a
  unique index. The persisted flag is set only after a successful insert, so failures retry next
  launch and a rule the user deletes is never recreated.

## Photos

- `PhotoStore`/`AppPhotoStore` persist into `filesDir/player_photos` and return `FileProvider`
  URIs (`${packageName}.fileprovider`). Camera temp files live in `cacheDir/camera_cache` and are
  cleared in `onAppLaunch`.

## Units and formatting

- Canonical stored units are meters and kilograms. Preferences expose `METERS`/`FEET` and
  `KILOGRAMS`/`POUNDS`; convert with `MeasurementConversion` (Double factors) at the form
  boundary and keep DB values canonical.
- `MeasurementFormatter` takes a `Locale` for display and parses both `.` and `,`.