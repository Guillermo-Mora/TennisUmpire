# Data reference

Read this before touching Room, repositories, photos, preferences persistence, or units.

## Room and repositories

- Room database `tennis-umpire-db`, entities `Player` and `Rule`, schema version 6,
  `exportSchema = true`, JSON under `app/roomSchemas/`.
- At this development stage entity changes do not get a migration. Bump the version, let KSP
  export the new schema JSON (`6.json` for version 6), and reinstall the app so Room recreates the
  database. There is no 5→6 migration, so an existing install cannot open the database until it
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
- Players and rules are soft-deleted: `Player` and `Rule` carry an `is_deleted` column
  (default 0). `PlayerRepository.deletePlayer` / `RuleRepository.deleteRule` call conditional
  updates (`UPDATE ... SET is_deleted = 1 WHERE uid = :uid AND is_deleted = 0`) instead of
  removing rows. `restorePlayer(uid): MutationResult` / `restoreRule(uid): MutationResult` flip
  deleted rows back to active (`is_deleted = 0 ... AND is_deleted = 1`). All three conditional
  updates return the affected row count, and zero rows maps to `OperationError.NotFound`.
  `getPlayer` / `getRule` stay unfiltered so internal reads (message names, form loading) still
  work on deleted rows.
- Every user-facing read filters `is_deleted = 0`: the paged `getAllPlayers`, the
  `getAllRules` flow, the detail flows `getPlayerFlow` / `getRuleFlow`, and the name queries
  behind `existsPlayerWithName` / `existsRuleWithName` and `insertRules` deduplication. A
  soft-deleted record disappears from open lists and detail flows and its name can be reused by
  active records.
- `PlayerRepository.purgeDeletedPlayers(): Int` and `RuleRepository.purgeDeletedRules(): Int`
  permanently remove rows where `is_deleted = 1` and return the removed count. Startup purges
  both tables through `SoftDeleteManager.purgeAll()` before default-rule seeding; failures are
  logged per table and do not block seeding. The debug fakes store all rows, expose active-only
  `players` / `rules` plus `allPlayers` / `allRules`, and mirror the same filtering, restore
  and purge behavior.
- `DefaultRulesInitializer` seeds default rules once per install from `AppStartup.run()` (called
  from `MyApplication.onCreate` in the app scope after soft-deleted rows are purged).
  `RuleRepositoryImpl.insertRules` filters the batch against the existing active rule
  names with exact equality and inserts only the remaining rows, so seeding stays idempotent
  without a unique index. The persisted flag is set only after a successful insert, so failures
  retry next launch and a rule the user deletes is never recreated.

## Photos

- `PhotoStore`/`AppPhotoStore` persist into `filesDir/player_photos` and return `FileProvider`
  URIs (`${packageName}.fileprovider`). Camera temp files live in `cacheDir/camera_cache` and are
  cleared by `AppStartup` at process start.

## Units and formatting

- Canonical stored units are meters and kilograms. Preferences expose `METERS`/`FEET` and
  `KILOGRAMS`/`POUNDS`; convert with `MeasurementConversion` (Double factors) at the form
  boundary and keep DB values canonical.
- `MeasurementFormatter` takes a `Locale` for display and parses both `.` and `,`.