# data/match-results Specification

## Purpose

Provides durable storage for tennis matches and results, including participants, ordered sets,
optional rule and surface references, paged access, atomic edits, and the soft-delete lifecycle.

## Requirements

### Requirement: Match records retain type, status, date, and outcome
Stored matches SHALL record a status (`COMPLETED` or `IN_PROGRESS`), a type (`SINGLES` or
`DOUBLES`), a played date, and a nullable winner (`TEAM_ONE`, `TEAM_TWO`, or none). A created
result whose date is omitted SHALL default to the current date.

#### Scenario: Save a completed singles result
- **WHEN** a completed singles result with an explicit date and winner is saved
- **THEN** it is stored with status `COMPLETED`, type `SINGLES`, the supplied date, and the
  supplied winner side

#### Scenario: Default date and absent winner
- **WHEN** a result is saved without a played date or winner
- **THEN** its played date is the current date and its winner is stored as absent

#### Scenario: Store an in-progress match
- **WHEN** a match is stored with status `IN_PROGRESS` and no winner
- **THEN** the status and absent winner are persisted

### Requirement: Participants persist by team and slot
Each match SHALL persist participants grouped into team one or team two and ordered by slot
(1 or 2). A participant SHALL store an optional player reference and an optional display name so
singles, doubles, unselected players, and guest names are representable.

#### Scenario: Save singles participants
- **WHEN** a singles result is saved with two referenced players
- **THEN** one participant row is stored for each team at slot 1 with the supplied player
  references

#### Scenario: Save doubles with linked, guest, and unselected players
- **WHEN** a doubles result is saved with some slots referenced to players, some carrying a
  display name, and some with neither set
- **THEN** all slot rows persist with their optional player references and display names intact

### Requirement: Sets preserve order and scoring shape
Each match SHALL persist sets with an explicit set number. A normal set SHALL store both teams'
game scores and optionally both tiebreak point scores; a deciding supertiebreak SHALL store both
teams' tiebreak point scores with both game scores unset.

#### Scenario: Normal set without recorded tiebreak points
- **WHEN** a set is stored as 6-4 without tiebreak points
- **THEN** both game scores are stored and both tiebreak point scores are absent

#### Scenario: Normal set with recorded tiebreak points
- **WHEN** a set is stored as 7-6 with tiebreak points 7-4
- **THEN** games 7-6 and tiebreak points 7-4 are stored

#### Scenario: Deciding supertiebreak
- **WHEN** a set is stored as a 10-7 supertiebreak
- **THEN** both game scores are absent and tiebreak points 10-7 are stored

#### Scenario: Read sets in set-number order
- **WHEN** sets are saved with set numbers 2 and 1
- **THEN** reads return set 1 before set 2

### Requirement: Match creation is atomic and returns its identifier
Creating a match SHALL persist its header, participants, and sets atomically and return the
generated match identifier. Either all rows are stored or no part of the match is stored.

#### Scenario: Create a complete match
- **WHEN** a valid match with participants and sets is created
- **THEN** a generated identifier is returned and the header, participants, and sets are stored
  linked to it

#### Scenario: Fail while creating children
- **WHEN** creating a match fails while writing its participants or sets
- **THEN** no header, participant, or set rows from that attempt remain stored

### Requirement: Edit replaces the full match atomically
Editing an active match SHALL update its header and replace its participants and sets in one
atomic operation. Editing a missing or soft-deleted match SHALL report not found without
changing stored rows.

#### Scenario: Replace content on edit
- **WHEN** an active match's header, participants, and sets are edited
- **THEN** the header is updated and the previous participant and set rows are replaced by the
  new lists

#### Scenario: Roll back a failed edit
- **WHEN** editing a match fails while replacing its children
- **THEN** the previous header, participants, and sets remain unchanged

#### Scenario: Edit a missing or deleted match
- **WHEN** editing a match that is missing or soft-deleted
- **THEN** the operation reports not found and no stored row changes

### Requirement: Active matches are paged with ordered details
Active matches SHALL be exposed as a paged sequence ordered with in-progress matches first,
then played date descending, then identifier descending. Each entry SHALL include its
participants in side and slot order and its sets in set-number order, and soft-deleted matches
SHALL be excluded.

#### Scenario: Page through stored matches
- **WHEN** more active matches exist than fit in one page
- **THEN** all active matches are delivered across pages with each page's details attached

#### Scenario: Order mixed matches
- **WHEN** stored matches mix statuses and played dates
- **THEN** in-progress matches appear before completed matches, followed by newest played date
  first and higher identifier first on ties

#### Scenario: Exclude deleted matches from the page
- **WHEN** a match is soft-deleted
- **THEN** it is absent from the active paged listing

#### Scenario: Order details inside each entry
- **WHEN** a paged entry contains participants and sets stored out of order
- **THEN** its participants are ordered by side and slot and its sets by set number ascending

### Requirement: A match can be read and observed by identifier
The data layer SHALL read a complete match by identifier and SHALL expose an observable active
match that emits the complete match while it is active and emits null when it is missing or
soft-deleted.

#### Scenario: Read an active match directly
- **WHEN** complete details are requested for an existing match identifier
- **THEN** the header, ordered participants, and ordered sets are returned

#### Scenario: Observe the active lifecycle
- **WHEN** an active match is observed, then soft-deleted, then restored
- **THEN** the observation emits the match, then null, then the restored match with its children

#### Scenario: Observe a missing match
- **WHEN** an absent match identifier is observed
- **THEN** the observation emits null

### Requirement: Rule references remain live and independent of results
Matches SHALL store only an optional rule reference, not a rule snapshot. Editing a rule SHALL
NOT change a match's winner or sets. Soft-deleting a rule SHALL keep the stored reference for
undo while active-rule resolution treats it as absent; purging the rule SHALL clear the
reference and keep the match and its children.

#### Scenario: Edit the referenced rule
- **WHEN** the rule referenced by a stored result is edited
- **THEN** the match's stored winner, sets, and rule reference are unchanged

#### Scenario: Soft-delete and restore the referenced rule
- **WHEN** the referenced rule is soft-deleted and later restored
- **THEN** active-rule resolution first treats the rule as absent, then resolves it again while
  the match keeps the stored reference

#### Scenario: Purge the referenced rule
- **WHEN** a soft-deleted referenced rule is permanently purged
- **THEN** the match's rule reference becomes null and the match, participants, and sets remain

### Requirement: Players can be unlinked without losing the match
Soft-deleting a player SHALL NOT change match participants. Permanently removing a referenced
player SHALL clear the participant's player reference while preserving the participant row and
its stored display name.

#### Scenario: Soft-delete a participating player
- **WHEN** a player referenced by a match is soft-deleted
- **THEN** the participant keeps its player reference and display name and the match is unchanged

#### Scenario: Purge a participating player
- **WHEN** a soft-deleted player referenced by a match is permanently purged
- **THEN** the participant's player reference becomes null while its row, display name, match,
  and other children remain

### Requirement: Soft delete hides matches and restore reveals them
Soft-deleting an active match SHALL mark it deleted without removing its header, participants,
or sets. Restoring a soft-deleted match SHALL make it active again with all children intact.
A delete or restore that does not match an existing row's state SHALL report not found without
changing stored data.

#### Scenario: Delete and restore an active match
- **WHEN** an active match is soft-deleted and later restored
- **THEN** it is first hidden from active reads while its rows remain, then becomes active and
  visible again with all participants and sets intact

#### Scenario: Delete a missing or already-deleted match
- **WHEN** deletion targets a missing or already soft-deleted match
- **THEN** the operation reports not found and no stored row changes

#### Scenario: Restore a missing or active match
- **WHEN** restoration targets a missing or active match
- **THEN** the operation reports not found and no stored row changes

### Requirement: Purge removes soft-deleted matches with their children
Purging matches SHALL permanently delete only rows marked deleted and return the number
removed. Participant and set rows of purged matches SHALL be removed in cascade, while active
matches and their children SHALL remain.

#### Scenario: Purge deleted matches
- **WHEN** matches are purged while some are active and some are soft-deleted with children
- **THEN** only the soft-deleted matches and their participants and sets are removed and the
  removed match count is returned

#### Scenario: Purge with no deleted matches
- **WHEN** matches are purged and none are soft-deleted
- **THEN** no row is removed and zero is returned

### Requirement: Match lifecycle participates in startup maintenance
Soft-delete coordination SHALL expose match restoration and SHALL purge soft-deleted matches
alongside players and rules. A match purge failure SHALL be isolated per table so other cleanup
continues, and cancellation SHALL propagate.

#### Scenario: Restore through soft-delete coordination
- **WHEN** match restoration is requested through startup data coordination
- **THEN** it delegates to the match repository and returns the repository result

#### Scenario: Purge matches at startup
- **WHEN** application startup maintenance runs with a soft-deleted match
- **THEN** the match and its children are permanently removed while active matches remain

#### Scenario: Isolate a match purge failure
- **WHEN** purging matches throws an exception during startup maintenance
- **THEN** player and rule purges still complete and startup continues

#### Scenario: Propagate purge cancellation
- **WHEN** a match purge is cancelled during startup maintenance
- **THEN** cancellation propagates instead of being swallowed

### Requirement: Match surface selection is optional
A match SHALL store an optional fixed surface value, and leaving the surface unset SHALL store
null. Stored surface values SHALL remain readable independently of any other stored records.

#### Scenario: Save without a surface
- **WHEN** a result is saved without a surface
- **THEN** its surface value is stored as null

#### Scenario: Save with a surface
- **WHEN** a result is saved with a fixed surface selected
- **THEN** its stored surface value is that fixed surface

#### Scenario: Read a stored surface
- **WHEN** a result saved with a surface is read back
- **THEN** it returns the same fixed surface value

### Requirement: Existing surface references migrate to fixed surfaces
Upgrading an existing database SHALL map stored match surface references whose names match
`Cemento`, `Hierba`, `Tierra batida`, or `Moqueta` to the corresponding fixed surface. References
to custom or unknown surfaces SHALL become null. Matches, participants, and sets SHALL be
preserved.

#### Scenario: Migrate a default surface reference
- **WHEN** an existing match references a stored surface named `Cemento`
- **THEN** after upgrade the match references the hard court surface

#### Scenario: Migrate a custom surface reference
- **WHEN** an existing match references a stored surface named `Synthetic`
- **THEN** after upgrade the match surface is null and the match and its children remain

#### Scenario: Migrate a match without a surface
- **WHEN** an existing match has no surface reference
- **THEN** after upgrade the match surface remains null

### Requirement: Match duration is optional
A match SHALL store an optional duration in total minutes. Leaving duration unset SHALL store
null, and stored durations SHALL round-trip when the match is read.

#### Scenario: Save without a duration
- **WHEN** a match is saved without a duration
- **THEN** its stored duration is null

#### Scenario: Save with a duration
- **WHEN** a match is saved with a 2 hour 15 minute duration
- **THEN** its stored duration is 135 minutes and reads back as 135 minutes

#### Scenario: Clear a duration on edit
- **WHEN** an active match with a stored duration is edited to have no duration
- **THEN** its stored duration becomes null
