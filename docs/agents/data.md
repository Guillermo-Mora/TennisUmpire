# Data reference

Read this before touching Room, repositories, photos, preferences persistence, or units.

## Room and repositories

- Room database `tennis-umpire-db`, entities `Player` and `Rule`, schema version 2,
  `exportSchema = true`, JSON under `app/roomSchemas/`.
- Any entity change needs: a new version + `Migration` in `data/local/Migrations.kt`,
  registration in `AppModule.provideAppDatabase(...).addMigrations(...)`, the new schema JSON,
  and a case in `androidTest/.../MigrationTest.kt` using `runMigrationsAndValidate`.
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