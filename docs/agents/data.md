# Data reference

Read this before touching Room, repositories, photos, preferences persistence, or units.

## Room and repositories

- Room database `tennis-umpire-db`, entities `Player` and `Rule`, schema version 4,
  `exportSchema = true`, JSON under `app/roomSchemas/`.
- At this development stage entity changes do not get a migration. Bump the version, let KSP
  export the new schema JSON (`4.json` for version 4), and reinstall the app so Room recreates the
  database. `MIGRATION_1_2` is the only migration kept; the 2→3 and 3→4 steps were intentionally
  skipped because there are no production installs to protect. Revisit this policy before
  shipping. `MigrationTest` only covers the migrations that exist.
- Repositories convert exceptions into `OperationResult`/`MutationResult`. Unique indices
  (player `first_name + last_name`, rule `name`) reject duplicates; repositories map
  `SQLiteConstraintException` to `OperationError.AlreadyExists`. Keep errors as values instead
  of throwing through the UI.
- Bounded catalogs (rules) expose `Flow<List<Rule>>` inside the single state. Unbounded
  collections (players; future matches) use Room `PagingSource` + `Pager` because the list grows
  with match history. Do not switch one model to the other.
- `DefaultRulesInitializer` seeds default rules once per install from `MyApplication` in the app
  scope. The persisted flag is set only after a successful insert, so failures retry next launch
  and a rule the user deletes is never recreated.

## Photos

- `PhotoStore`/`AppPhotoStore` persist into `filesDir/player_photos` and return `FileProvider`
  URIs (`${packageName}.fileprovider`). Camera temp files live in `cacheDir/camera_cache` and are
  cleared in `onAppLaunch`.

## Units and formatting

- Canonical stored units are meters and kilograms. Preferences expose `METERS`/`FEET` and
  `KILOGRAMS`/`POUNDS`; convert with `MeasurementConversion` (Double factors) at the form
  boundary and keep DB values canonical.
- `MeasurementFormatter` takes a `Locale` for display and parses both `.` and `,`.