# Spec Delta

## Purpose

Guarantees that a fresh install already contains a declared set of tennis rules, that this
starting set is created exactly once, and that it never comes back after the user removes it.

## ADDED Requirements

### Requirement: A fresh install starts with default rules

The app SHALL contain a declared set of default rules on a newly installed device, before the
user creates or imports any rule.

#### Scenario: First launch shows the default rules

- **WHEN** the app is launched for the first time on a fresh install
- **THEN** the rules list contains the declared default rules
- **AND** the user did not have to create any of them

#### Scenario: Defaults arrive without user action

- **WHEN** seeding is still in progress and the user opens the rules list
- **THEN** the list updates to show the defaults as soon as they are stored
- **AND** the user does not need to refresh, restart or navigate away

### Requirement: The default rules are inserted at most once

After a successful insertion, the app SHALL NOT insert the default rules again on later
launches.

#### Scenario: Relaunch does not duplicate

- **WHEN** the app is launched again after the defaults were inserted
- **THEN** each default rule appears exactly once
- **AND** no additional rows are written

### Requirement: A deleted default rule stays deleted

The app SHALL NOT recreate a default rule that the user deleted.

#### Scenario: Deleted default is not restored

- **WHEN** the user deletes a default rule and relaunches the app
- **THEN** that rule is still absent from the rules list

### Requirement: A failed insertion is retried on the next launch

If inserting the defaults does not succeed, the app SHALL record that seeding is still pending
and SHALL retry on the next launch.

#### Scenario: Failure is retried

- **WHEN** the insertion fails on one launch
- **THEN** the app does not treat seeding as done
- **AND** the next launch attempts the insertion again

### Requirement: Seeding does not block startup and never surfaces a failure

Seeding SHALL run in the background and SHALL NOT delay the first screen. A seeding failure
MUST NOT crash the app or show an error message to the user.

#### Scenario: Startup is not delayed

- **WHEN** the app launches and seeding takes time
- **THEN** the first screen is decided and shown without waiting for seeding

#### Scenario: Failure is silent

- **WHEN** the insertion fails
- **THEN** the app continues to run normally
- **AND** no error is shown to the user

### Requirement: Default rules have unique, non-blank names

Every default rule SHALL have a non-blank name, and no two default rules SHALL share a name.

#### Scenario: Invalid declaration is rejected

- **WHEN** the declared defaults contain a blank or duplicated name
- **THEN** the automated test suite fails

### Requirement: Existing rules with a matching name are preserved

When a rule with the same name as a default already exists, seeding SHALL keep the existing
rule unchanged and SHALL NOT fail because of it.

#### Scenario: Existing rule wins

- **WHEN** the rules table already contains a rule whose name matches a default
- **THEN** that rule is left unchanged
- **AND** the remaining defaults are still inserted
