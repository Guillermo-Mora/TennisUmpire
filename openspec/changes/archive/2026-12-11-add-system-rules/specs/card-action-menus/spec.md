# Spec Delta

## Purpose

Defines how player and rule cards expose their secondary actions through an anchored menu, how
each card declares its own actions, and which actions each card type shows.

## ADDED Requirements

### Requirement: Cards expose options through an anchored menu

Player and rule cards SHALL expose their secondary actions through a menu anchored to the card's
options control.

#### Scenario: Opening the options menu

- **WHEN** the user activates the options control on a player or rule card
- **THEN** the card's options menu opens anchored to that control

#### Scenario: Dismissing the options menu

- **WHEN** the user dismisses the options menu
- **THEN** the menu closes without invoking any action

### Requirement: Each card declares its own menu actions

The shared options menu SHALL render exactly the actions the calling card provides, in the order
provided, and SHALL be reusable for both players and rules. A card SHALL show the options control
only when it provides at least one action.

#### Scenario: A card with no actions hides the control

- **WHEN** a card provides no menu actions
- **THEN** it shows no options control

#### Scenario: A card with a single action

- **WHEN** a card provides one action
- **THEN** the menu shows that action and nothing else

#### Scenario: Actions keep the declared order

- **WHEN** a card declares several actions
- **THEN** the menu lists them in the same order

### Requirement: Menu actions can be grouped and can require confirmation

The shared menu SHALL support a group separator, rendered between consecutive action groups, and
SHALL keep the rounded item shapes of the first and last action of each group. An action MAY
declare a confirmation dialog; when it does, the action MUST run only after the user confirms.

#### Scenario: A separator splits the menu into groups

- **WHEN** a card declares a separator between two groups of actions
- **THEN** the menu renders a divider between them
- **AND** each group keeps its own rounded first and last items

#### Scenario: A destructive action asks first

- **WHEN** the user selects an action that declares a confirmation
- **THEN** a confirmation dialog is shown
- **AND** the action runs only if the user confirms

#### Scenario: An action without confirmation runs immediately

- **WHEN** the user selects an action that declares no confirmation
- **THEN** the menu closes and the action runs

### Requirement: Player cards keep their current menu actions

Player list and title cards SHALL keep the actions they offer today.

#### Scenario: Player list card menu

- **WHEN** the user opens the options menu on a player list card
- **THEN** the menu shows Profile, Edit, Duplicate, a divider, and Delete

#### Scenario: Player title card menu

- **WHEN** the user opens the options menu on a player title card
- **THEN** the menu shows Edit, Duplicate, a divider, and Delete

### Requirement: Rule card menus follow the rule's system marker

Rule cards SHALL show Delete only for rules that are not system rules, and Edit only for rules
that are not system rules. Duplicate SHALL be available for every rule, and list cards SHALL keep
Details for every rule.

#### Scenario: Regular rule list card menu

- **WHEN** the user opens the options menu on a regular rule list card
- **THEN** the menu shows Details, Edit, Duplicate, a divider, and Delete

#### Scenario: Regular rule title card menu

- **WHEN** the user opens the options menu on a regular rule title card
- **THEN** the menu shows Edit, Duplicate, a divider, and Delete

#### Scenario: System rule list card menu

- **WHEN** the user opens the options menu on a system rule list card
- **THEN** the menu shows Details and Duplicate
- **AND** the divider and Delete are absent

#### Scenario: System rule title card menu

- **WHEN** the user opens the options menu on a system rule title card
- **THEN** the menu shows Duplicate only
