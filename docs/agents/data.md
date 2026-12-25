# Data reference

Read this before touching Room, repositories, photos, preferences persistence, or units.

## Room and repositories

- Room database `tennis-umpire-db`, entities `Player`, `Rule`, `Match`, `MatchParticipant`,
  `MatchSet`, and `Surface`, schema version 8, `exportSchema = true`, JSON under
  `app/roomSchemas/`.
- At this development stage entity changes do not get a migration. Bump the version, let KSP
  export the new schema JSON (`8.json` for version 8), and reinstall the app so Room recreates the
  database. There is no 5→6, 6→7 or 7→8 migration, so an existing install cannot open the database
  until it is reinstalled. `MIGRATION_1_2` is the only migration kept; the later steps were
  intentionally skipped because there are no production installs to protect. Revisit this policy
  before shipping. `MigrationTest` only covers the migrations that exist.
- `Rule` carries whole-match timing settings independent of its set blocks: a non-null
  `sideChangesEnabled` column and an `@Embedded(prefix = "timing_")` `RuleTimingRules` block with
  six flat non-null columns (`timing_pointIntervalEnabled`/`Seconds`,
  `timing_changeoverEnabled`/`Seconds`, `timing_setBreakEnabled`/`Seconds`). Defaults are
  traditional: side changes enabled, point interval enabled at 25 s, changeover enabled at 90 s,
  and set break enabled at 120 s, inherited by `DefaultRules` through constructor defaults. The
  changeover settings stay stored even when side changes are off.
- The existing `LocalDateConverter` stores required and nullable dates as ISO text (for example
  `Match.playedOn`); no additional date converter is added for match data.
- Name uniqueness is not enforced by the database: `Player` has no indices and `Rule` keeps only
  a non-unique index on `name` for `ORDER BY name`. Duplicate names are allowed. Both forms check
  their own table for a case-insensitive match (per name component for players) before saving,
  exclude the edited record, and ask for confirmation in a dialog; the check lives in the form
  layer, not the repositories.
- Repositories convert exceptions into `OperationResult`/`MutationResult` and keep errors as
  values instead of throwing through the UI. There is no constraint-violation mapping:
  `OperationError.AlreadyExists` was removed, and other exceptions propagate.
- Bounded catalogs (rules, surfaces) expose `Flow<List<...>>` inside the single state.
  Unbounded collections (players, matches) use Room `PagingSource` + `Pager` because the list
  grows with history. Do not switch one model to the other.
- Players, rules, and matches are soft-deleted: `Player`, `Rule`, and `Match` carry an
  `is_deleted` column (default 0). `PlayerRepository.deletePlayer` / `RuleRepository.deleteRule` /
  `MatchRepository.deleteMatch` call conditional updates (`UPDATE ... SET is_deleted = 1 WHERE
  uid = :uid AND is_deleted = 0`) instead of removing rows. `restorePlayer(uid)` /
  `restoreRule(uid)` / `restoreMatch(uid)` return `MutationResult` and flip deleted rows back to
  active (`is_deleted = 0 ... AND is_deleted = 1`). All three conditional updates return the
  affected row count, and zero rows maps to `OperationError.NotFound`. `getPlayer`, `getRule`,
  and `getMatch` stay unfiltered so internal reads (message names, form loading) still work on
  deleted rows.
- Every user-facing read filters `is_deleted = 0`: the paged `getAllPlayers` and `getAllMatches`,
  the `getAllRules` flow, the detail flows `getPlayerFlow` / `getRuleFlow` / `getMatchFlow`, and
  the name queries behind `existsPlayerWithName` / `existsRuleWithName` and `insertRules`
  deduplication. A soft-deleted record disappears from open lists and detail flows and its name
  can be reused by active records.
- `PlayerRepository.purgeDeletedPlayers(): Int`, `RuleRepository.purgeDeletedRules(): Int`, and
  `MatchRepository.purgeDeletedMatches(): Int` permanently remove rows where `is_deleted = 1`
  and return the removed count (match children cascade). Startup purges all three tables through
  `SoftDeleteManager.purgeAll()` before default seeding; failures are logged per table and do
  not block seeding. The debug fakes store all rows, expose active-only `players` / `rules` /
  `matches` plus `allPlayers` / `allRules` / `allMatches`, and mirror the same filtering,
  restore, and purge behavior.
- `DefaultRulesInitializer` seeds default rules once per install from `AppStartup.run()` (called
  from `MyApplication.onCreate` in the app scope after soft-deleted rows are purged).
  `RuleRepositoryImpl.insertRules` filters the batch against the existing active rule
  names with exact equality and inserts only the remaining rows, so seeding stays idempotent
  without a unique index. The persisted flag is set only after a successful insert, so failures
  retry next launch and a rule the user deletes is never recreated.
- Surfaces are a bounded catalog (`Surface` has `uid` and `name`) exposed as
  `SurfaceRepository.getAllSurfaces(): Flow<List<Surface>>` ordered by name. Names are stored as
  literal text values, including the four defaults `Cemento`, `Hierba`, `Tierra batida`, and
  `Moqueta` in `DefaultSurfaces`. `insertSurface` returns the generated identifier in
  `OperationResult<Int>`, and `insertSurfaces` filters out names already present before inserting
  the remaining rows. `DefaultSurfacesInitializer` runs from `AppStartup.run()` after the purge
  alongside `DefaultRulesInitializer`; seeding is idempotent by name with no DataStore flag,
  failures are logged and swallowed, and cancellation propagates.
- Matches are stored as a `Match` header plus `MatchParticipant` (composite key `match_uid`,
  `side`, `slot`; `player_uid` and `display_name` are nullable so guests and unselected slots are
  preserved) and `MatchSet` (composite key `match_uid`, `set_number`; nullable games/tiebreak
  points represent tiebreak and supertiebreak sets). `MatchWithDetails` is the relation read model
  returning the header with ordered participants (side, then slot) and sets (set number).
  `MatchRepository` exposes the active list as `getAllMatches(): PagingSource<Int, MatchWithDetails>`
  ordered `IN_PROGRESS` first, then `played_on DESC`, then `uid DESC`, excluding `is_deleted = 1`.
  `getMatch(uid)` reads unfiltered so deleted rows still resolve, while `getMatchFlow(uid)`
  filters to active rows and emits `null` when missing or deleted. `insertMatch` returns the
  generated id in `OperationResult<Int>`; edit, delete, and restore return `MutationResult` with
  zero affected rows mapped to `OperationError.NotFound`; `deleteMatch`/`restoreMatch` are
  conditional soft-delete flips and `purgeDeletedMatches(): Int` removes deleted headers with
  their children cascading.
- Match creation and editing are transactional in `MatchDao`: create inserts the header, reads
  its generated id, and rewrites `matchUid` on every participant and set; edit checks for an
  active header, updates it while preserving `uid`/`is_deleted`, deletes the old children, and
  inserts the replacements with the header id. A child failure rolls the whole operation back.
  The debug `FakeMatchRepository` exposes active `matches`, `allMatches`, ordered paging, failure
  injection, and mirrors the same replacement, delete/restore, and purge behavior.
- References are live foreign keys: rule edits never touch matches, while deleting and restoring
  a rule only changes active rule resolution; purging a deleted rule sets `Match.rule_id` to
  `NULL` (`SET NULL`) keeping the match and results. Deleting a player leaves participant rows
  untouched, and purging a deleted player sets `MatchParticipant.player_uid` to `NULL` while
  preserving the participant row and its `display_name`. Deleting a surface sets
  `Match.surface_id` to `NULL` (`SET NULL`) keeping the match and results. Purging a deleted
  match relies on `CASCADE` to remove its participant and set rows.

## Photos

- `PhotoStore`/`AppPhotoStore` persist into `filesDir/player_photos` and return `FileProvider`
  URIs (`${packageName}.fileprovider`). Camera temp files live in `cacheDir/camera_cache` and are
  cleared by `AppStartup` at process start.

## Units and formatting

- Canonical stored units are meters and kilograms. Preferences expose `METERS`/`FEET` and
  `KILOGRAMS`/`POUNDS`; convert with `MeasurementConversion` (Double factors) at the form
  boundary and keep DB values canonical.
- `MeasurementFormatter` takes a `Locale` for display and parses both `.` and `,`.