# Spec Delta

## Purpose

Defines which rules belong to the app rather than to the user, how the user recognizes them, and
which operations they allow.

## ADDED Requirements

### Requirement: Every rule records whether it is a system rule

Each stored rule SHALL carry a persisted boolean that marks it as a system rule. The marker is
stored with the rule and MUST NOT be inferred from its name or contents.

#### Scenario: A seeded rule is a system rule

- **WHEN** the app seeds the rules declared as its defaults on a fresh install
- **THEN** every seeded rule is stored as a system rule

#### Scenario: A user-created rule is not a system rule

- **WHEN** the user creates a rule from the rule form
- **THEN** the stored rule is not marked as a system rule

#### Scenario: The marker survives a relaunch

- **WHEN** the app is closed and launched again
- **THEN** each rule keeps the system marker it was stored with

### Requirement: System rules are visually marked

The rule list card and the rule title card SHALL show a lock icon directly before the rule name
when the rule is a system rule, and MUST NOT show it for other rules. The icon SHALL expose a
localized content description that identifies the rule as a system rule.

#### Scenario: List card marks a system rule

- **WHEN** the rules list shows a system rule
- **THEN** the lock icon appears before that rule's name

#### Scenario: Title card marks a system rule

- **WHEN** the rule details screen shows a system rule
- **THEN** the lock icon appears before the rule name in the title card

#### Scenario: Regular rules carry no lock

- **WHEN** the rules list or the details screen shows a rule that is not a system rule
- **THEN** no lock icon is shown for it

### Requirement: System rules cannot be edited or deleted

A system rule SHALL NOT offer edit or delete actions in any of its card menus. It SHALL still
offer its details action in list cards and its duplicate action in both list and title cards.

#### Scenario: System rule list card menu

- **WHEN** the user opens the options menu on a system rule in the rules list
- **THEN** the menu offers Details and Duplicate
- **AND** it offers no Edit and no Delete

#### Scenario: System rule title card menu

- **WHEN** the user opens the options menu on a system rule in the details screen
- **THEN** the menu offers Duplicate
- **AND** it offers no Edit and no Delete

#### Scenario: Regular rule menus keep edit and delete

- **WHEN** the user opens the options menu on a rule that is not a system rule
- **THEN** the menu offers Edit and Delete as it does today

### Requirement: Saving from the rule form never produces a system rule

Saving the rule form SHALL store the rule as a non-system rule, both when creating and when
updating a rule. Duplicating a system rule SHALL therefore produce a regular rule.

#### Scenario: A duplicate of a system rule is a regular rule

- **WHEN** the user duplicates a system rule, edits the copy in the form, and saves it
- **THEN** the new rule is stored as a non-system rule
- **AND** the source system rule is unchanged
