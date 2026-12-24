# Proposal

## Why

The Matches tab and player profile matches tab are placeholders because there is no persisted
record for finished matches (results). The app needs one paged, queryable history of results that
can later also hold live matches, while remaining independent from mutable rules and supporting
doubles, optional players, sets, tiebreak scores and surfaces.

## What Changes

- Add Room entities `Match`, `MatchParticipant`, `MatchSet` and `Surface`, with schema version 7
  and exported schema `7.json`.
- Store results and future live matches in the same `Match` table:
  - `status` (`COMPLETED`, with `IN_PROGRESS` reserved for live matches),
  - `matchType` (`SINGLES` / `DOUBLES`),
  - nullable `surfaceId` referencing `Surface`,
  - `playedOn`, nullable `winnerSide`, nullable `ruleId` referencing `Rule`, and `isDeleted`.
- Store participants in a `MatchParticipant` relation (one row per team slot) with nullable
  `playerUid` and a fallback display name, so doubles, unselected players and guest names work.
- Store sets in an ordered `MatchSet` relation: nullable game scores for normal sets, nullable
  optional tiebreak points, and no game scores for deciding supertiebreaks (their score is held
  in the tiebreak points).
- Seed the `Surface` catalog with Cemento, Hierba, Tierra batida and Moqueta on a fresh install;
  allow new surfaces to be inserted. Surface on a match is optional.
- Add `MatchDao`, `SurfaceDao` and repositories: paged active match list with participants and
  sets, detail reads and active observation, transactional insert/edit, conditional soft
  delete/restore and purge. Add `MatchRepository` to `SoftDeleteManager` startup purge.
- Preserve rules as live references: `Match.ruleId` stays nullable and rule edits/deletions do
  not change stored winner/sets. Rule purge clears the reference; user-facing reads resolve only
  active rules.
- **BREAKING**: bump the Room schema from version 6 to 7 with no migration. Existing installs
  must be reinstalled, following the project's pre-release policy.
- Out of scope for this change: UI screens/ViewModels/navigation, `LiveMatchState` persistence,
  point-by-point logs, statistics queries, and search/filter endpoints tied to future UI.

## Capabilities

### New Capabilities

- `data/match-results`: persisted matches/results, participants, sets, paging, transactional
  access, rule/surface references, soft delete, restore, purge and startup integration.
- `data/surfaces`: seeded surface catalog and insertion/observation of surfaces used by results.

### Modified Capabilities

- None.

## Impact

- Data: new entities, DAOs, and repositories under `data/local/match` and
  `data/local/surface` (reusing the existing `LocalDateConverter`); `AppDatabase` version 7 and
  schema `7.json`; new `MatchRepository` dependency in `SoftDeleteManager` and `AppModule`.
- Startup/data seeding: default surfaces inserted on fresh install/startup.
- Tests and docs: new repository/DAO tests with in-memory Room, updated `SoftDeleteManager` and
  `AppStartup` tests, and updated `docs/agents/data.md` (schema version and match model).
