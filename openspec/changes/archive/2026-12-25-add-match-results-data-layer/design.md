# Design

## Context

See `proposal.md` for motivation. The existing Room database is schema version 6 with `Player`
and `Rule`. `Player` is the reference for an unbounded collection: Room `PagingSource`, a
repository exposing mutations as `OperationResult`/`MutationResult`, and soft delete with
conditional updates plus startup purge through `SoftDeleteManager`. `Rule` is the reference for
a bounded catalog exposed as `Flow<List<Rule>>`, and for startup defaults seeded by
`DefaultRulesInitializer`.

`docs/agents/data.md` sets the constraints that shape this design: no migration is required at
this development stage, schema version must be bumped and `7.json` exported, unbounded
collections use Room paging while bounded catalogs use `Flow`, and all user-facing reads exclude
soft-deleted rows.

## Goals / Non-Goals

**Goals:**

- Persist completed results and future live matches in one normalized schema that supports
  singles/doubles, optional participants, ordered sets, supertiebreaks, and optional rule and
  surface references.
- Provide paged match reads with complete details, direct and observable detail reads, and
  atomic create/edit/delete/restore/purge operations.
- Keep historical results independent from rule edits/deletions and safe when players, rules, or
  surfaces are purged.
- Seed an extensible surface catalog with the four defaults.

**Non-Goals:**

- UI screens, ViewModels, navigation, snackbar/undo wiring, and localized display strings.
- Live match state (`LiveMatchState`), point-by-point logs, statistics, or live scoring logic.
- Search and filter queries tied to future list UI, including per-player match searches.
- Rule validation/warning dialogs for result forms; forms will validate against the current
  active rule when they are built.

## Decisions

### One `Match` table holds results and future live matches

`Match` is the shared header for both states, with `status: MatchStatus` (`COMPLETED`,
`IN_PROGRESS`) defaulting to `COMPLETED`, `matchType: MatchType` (`SINGLES`, `DOUBLES`),
`playedOn: LocalDate`, nullable `winnerSide: TeamSide?` (`TEAM_ONE`, `TEAM_TWO`),
nullable `surfaceId`, nullable `ruleId`, and `isDeleted` defaulting to false. `playedOn` is
stored as a required ISO date via the existing `LocalDateConverter`; the entity/model default
is `LocalDate.now()`, so creating a result without an explicit date records the current date
without a SQL default. Room stores enum names as text natively, so no enum converters are
needed.

A separate `Result` table was rejected: the Matches screen lists both live and completed
matches, and completing a live match would otherwise require copying its data between tables.
`winnerSide` is a team side rather than player IDs because doubles have two players and slots
may be guests or unselected; it is nullable for in-progress or unresolved records. The form
layer owns enforcing a winner for completed records when that workflow exists.

### Participants and sets are normalized child tables

`MatchParticipant` stores one row per team slot with composite primary key
`(match_uid, side, slot)`, `matchUid` referencing `Match.uid` with `ON DELETE CASCADE`,
nullable `playerUid` referencing `Player.uid` with `ON DELETE SET NULL`, and nullable
`displayName`. An index on `playerUid` supports future per-player queries. `displayName` is
stored text for guests or as a fallback name; the repository stores it unchanged, and clearing a
player reference preserves it. Slot/count validation such as "singles have slot 1 on each side"
belongs to future forms; the primary key prevents duplicate slots.

`MatchSet` stores one row per set with composite primary key `(match_uid, set_number)`,
`matchUid` with `ON DELETE CASCADE`, nullable `teamOneGames`/`teamTwoGames`, and nullable
`teamOneTiebreakPoints`/`teamTwoTiebreakPoints`. There is no set-type column: normal sets carry
both game scores with optional tiebreak points, while a deciding supertiebreak leaves games null
and carries both tiebreak scores. The repository preserves the supplied nullable shape exactly;
forms will enforce the pairing rules.

Embedded JSON lists in `Match` were rejected. A JSON column would need a serialization
converter beyond the current `kotlinx-serialization-core` dependency, make per-player searches
and future statistics require parsing in Kotlin, and complicate cleanup when a player is
purged. Normalized tables support JOIN queries, cascade cleanup, and unambiguous set ordering.
The read model still exposes child lists inside `MatchWithDetails`, so callers do not see the
normalization.

### Rules are live nullable references without snapshots

`Match.ruleId` is a nullable foreign key to `Rule.uid` with `ON DELETE SET NULL` and an index.
No rule configuration is copied into a match. Editing a rule therefore never touches stored
winner or set rows. Soft-deleting a rule keeps the reference so Undo can restore the
association, but active-rule resolution reads through the existing active-only
`RuleRepository` flow and treats it as absent. Startup purge clears `ruleId` through the
foreign key while keeping the match and children.

Storing a rule snapshot or version was rejected: results must remain unchanged if rules change,
but rule display is intentionally resolved from the live catalog, and future forms only need
current-rule validation. Deleting the rule reference by cascade was rejected because a result
must survive rule purge.

### Players and surfaces use nullable references

Soft-deleting a player does not touch participants because the row still exists. Purging a
player triggers `ON DELETE SET NULL`, leaving the participant row and any stored `displayName`.

`Surface` is a small bounded catalog with `uid` and `name`. `Match.surfaceId` is nullable with
an index and a foreign key to `Surface.uid` with `ON DELETE SET NULL`, so leaving the surface
unset is valid and removing a surface later cannot delete results. Surface names are literal
stored text (`Cemento`, `Hierba`, `Tierra batida`, `Moqueta`), like rule names, rather than
localized resources.

`DefaultSurfaces` lists the four defaults, and `DefaultSurfacesInitializer` runs from
`AppStartup` after soft-delete purge, alongside the default-rules initializer. It calls a batch
insert that filters out names already present and inserts only missing defaults; no DataStore
flag is needed because surfaces are not deleted in this scope and name-filtered seeding is
idempotent. Failures are logged and swallowed, and cancellation propagates, matching
`DefaultRulesInitializer`. Surface creation returns the generated identifier so the future
inline dialog can select it immediately. The catalog is observed as `Flow<List<Surface>>`
ordered by name; it is bounded and does not use paging.

### Soft delete, restore, purge, and startup

Matches follow the `Player`/`Rule` lifecycle: `is_deleted` column, conditional soft delete and
restore returning `MutationResult` and mapping zero affected rows to
`OperationError.NotFound`, and a purge that removes only deleted rows and returns the count.
Purging a match cascades to its participants and sets. Editing checks that the match is active
and returns not found for missing or soft-deleted matches.

`SoftDeleteManager` gains `restoreMatch` delegation and includes
`MatchRepository.purgeDeletedMatches()` in `purgeAll()` with the existing per-table isolation
and cancellation handling. UI undo/snackbar wiring remains out of scope.

### DAO, read model, and repository contract

`MatchWithDetails` is the Room read model with `@Embedded match: Match`, participants, and sets
through `@Relation`. `MatchDao` exposes:

- `getAllMatches(): PagingSource<Int, MatchWithDetails>` with `@Transaction` and active-only
  filter, ordered by `CASE status WHEN 'IN_PROGRESS' THEN 0 ELSE 1 END`, `played_on DESC`,
  `uid DESC`.
- Direct detail read by identifier and active-only `getMatchFlow(uid): Flow<MatchWithDetails?>`
  with transactional relations; both emit null or throw consistently with the existing
  `PlayerDao` read split (`getMatch` unfiltered for internal reads, active flow for detail).
- Transactional create and replace operations that write the header and children in one
  transaction. Create returns the generated match id and assigns it to every child row; edit
  verifies an active header exists, updates it, deletes old child rows, and inserts the new
  lists in the same transaction.
- Conditional soft delete/restore and purge queries.

Room `@Relation` lists have no guaranteed order. The repository maps paging, direct reads, and
flows through a small helper that sorts participants by side then slot and sets by set number,
without loading data in memory beyond the page/item already queried.

`MatchRepository` mirrors `PlayerRepository` and exposes `getAllMatches(): PagingSource<Int,
MatchWithDetails>`, `insertMatch(MatchWithDetails): OperationResult<Int>`,
`getMatch(uid): MatchWithDetails`, `getMatchFlow(uid): Flow<MatchWithDetails?>`,
`editMatch(MatchWithDetails): MutationResult`, `deleteMatch(uid)`, `restoreMatch(uid)`, and
`purgeDeletedMatches(): Int`. Returning the generated id on insert is useful for future
navigation without another lookup. Search/filter signatures and per-player queries are deferred
until list UI defines them; the normalized participant table already supports SQL JOINs.

`SurfaceDao`/`SurfaceRepository` provide the observable catalog, single insert returning the
generated id, and name-filtered batch insert for defaults. `AppDatabase` bumps to version 7,
registers the four entities and new DAOs, keeps the existing `LocalDateConverter`, and exports
`7.json`; `AppModule` provides the new DAOs, repositories, initializer, and updated
`SoftDeleteManager`. Debug source-set fakes and test builders are added for previews and tests.

## Risks / Trade-offs

- [Pre-release schema bump makes existing installs unreadable until reinstall] → Follow the
  existing development policy: bump to 7, export the schema, document reinstall in
  `docs/agents/data.md`; no migration is written and `MIGRATION_1_2` stays untouched.
- [Invalid participant counts or set score shapes are not rejected by the database] → Treat
  structural validation as form logic, keep nullability explicit, and test the valid normal-set,
  tiebreak, and supertiebreak shapes in repository tests. A schema CHECK constraint can be added
  later if callers outside forms appear.
- [Purging a player clears the reference and could leave a nameless participant when
  `displayName` was null] → `displayName` is preserved independently; future forms should store a
  name or fallback when creating guest/unselected participants, and UI can render a localized
  placeholder.
- [`@Relation` paging issues one child query per relation and does not order lists] → Room 2.8
  supports paging with relations; page sizes stay small, and repository mapping sorts the small
  child lists deterministically.
- [Soft-deleted rules leave an id that active resolution must ignore] → All rule resolution uses
  the existing active-only rule catalog/flow; tests cover soft-delete, restore, and purge.
- [Spanish default surface names do not follow device locale] → Accepted trade-off matching
  rule defaults and stored text; labels are values, not resources, in this scope.

## Migration Plan

1. Bump `AppDatabase` from version 6 to 7, add entities/DAOs, and compile to generate
   `app/roomSchemas/com.guimor.tennisumpire.data.local.AppDatabase/7.json`.
2. Existing development installs must be reinstalled because no 6→7 migration is provided;
   `MIGRATION_1_2` and `MigrationTest` remain unchanged.
3. Update `docs/agents/data.md` for schema version 7, match/surface entities, paging/soft-delete
   integration, and seeding behavior.
4. Rollback is code revert plus reinstall (and removing the generated schema); there is no
   production data to preserve.
