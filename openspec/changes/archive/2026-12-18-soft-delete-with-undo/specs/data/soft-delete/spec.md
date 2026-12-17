# Spec Delta

## Purpose

Defines how players and rules are soft-deleted, hidden from user-facing reads and name checks,
restored through Undo, and permanently purged at application startup.

## ADDED Requirements

### Requirement: Deleting a player or rule marks it as deleted
Deleting a player or rule SHALL retain the stored row and mark it as deleted instead of removing
it, so the record can be restored later. Deleting a record that is already deleted or absent
SHALL fail with a not-found error and SHALL NOT change the stored data.

#### Scenario: Delete an active player
- **WHEN** the user deletes an active player
- **THEN** the player row remains stored and is marked as deleted

#### Scenario: Delete an active rule
- **WHEN** the user deletes an active rule
- **THEN** the rule row remains stored and is marked as deleted

#### Scenario: Delete an already-deleted or missing record
- **WHEN** the user attempts to delete a player or rule that is missing or already marked as deleted
- **THEN** the operation reports not found
- **AND** no stored row changes

### Requirement: Soft-deleted records are hidden from user-facing reads
Every player and rule list, paged player list, and single-record observation flow SHALL exclude
soft-deleted records. A newly deleted record SHALL disappear from any open list or detail screen
without a manual refresh, and a restored record SHALL reappear.

#### Scenario: Deleted player leaves the visible list
- **WHEN** a player is deleted while the players list is open
- **THEN** the player is no longer present in the paged list

#### Scenario: Deleted rule leaves the visible list
- **WHEN** a rule is deleted while the rules list is open
- **THEN** the flow of rules no longer contains it

#### Scenario: Deleted record detail observes null
- **WHEN** a detail screen observes a player or rule that becomes deleted
- **THEN** the observed record is null

### Requirement: Name checks ignore soft-deleted records
Duplicate-name checks for players and rules SHALL only consider active records, so a name held by
a soft-deleted record can be reused by a new or edited active record.

#### Scenario: Reusing the name of a deleted player
- **WHEN** a player is deleted and another player is saved with the same first and last name
- **THEN** the duplicate-name check does not consider the deleted player

#### Scenario: Reusing the name of a deleted rule
- **WHEN** a rule is deleted and another rule is saved with the same name
- **THEN** the duplicate-name check does not consider the deleted rule

#### Scenario: Active duplicate is still detected
- **WHEN** an active player or rule already has the same name as the record being saved
- **THEN** the duplicate-name check still detects it

### Requirement: Deleted records can be restored
The user SHALL be able to undo a player or rule deletion from its confirmation snackbar. A
successful restore SHALL mark the row active again and make it reappear in lists and detail
flows. Restoring a missing or non-deleted record SHALL fail without changing data. If a restore
attempt fails unexpectedly or the record no longer exists, the app SHALL show a generic error
message stating that the record could not be restored.

#### Scenario: Undo a player deletion
- **WHEN** the user activates Undo on the snackbar shown after deleting a player and the player is still stored as deleted
- **THEN** the player is marked active again
- **AND** the player reappears in the visible player list

#### Scenario: Undo a rule deletion
- **WHEN** the user activates Undo on the snackbar shown after deleting a rule and the rule is still stored as deleted
- **THEN** the rule is marked active again
- **AND** the rule reappears in the visible rules list

#### Scenario: Undo after leaving the detail screen
- **WHEN** the user deletes a player or rule from its detail screen, navigates back, and then activates Undo
- **THEN** the restore still runs
- **AND** the record is restored

#### Scenario: Restore fails
- **WHEN** the user activates Undo but the record can no longer be restored
- **THEN** the operation fails without modifying data
- **AND** a generic error message is shown stating the record could not be restored

### Requirement: Soft-deleted records are purged at application startup
On each process launch, before default rules are seeded, the app SHALL permanently delete all
soft-deleted players and rules. Active records SHALL NOT be removed. A purge failure SHALL be
logged and SHALL NOT prevent default-rule seeding or the rest of startup.

#### Scenario: Startup purges deleted records
- **WHEN** the application starts with soft-deleted players and rules stored
- **THEN** all soft-deleted rows are permanently removed
- **AND** all active players and rules remain stored

#### Scenario: Failed purge does not block startup
- **WHEN** purging soft-deleted rows fails during startup
- **THEN** the failure is logged
- **AND** default-rule seeding still runs
