# Spec Delta

## Purpose

Defines how player and rule cards expose their secondary actions through an anchored options
menu, including destructive deletion and the placement of the favourite toggle.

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

### Requirement: List card menus contain details, edit, and delete

The player list card and the rule list card SHALL offer a details/profile action, an edit action,
and a delete action in that order, with delete separated by a divider and placed last.

#### Scenario: Player list card menu contents

- **WHEN** the user opens the options menu on a player list card
- **THEN** the menu shows Profile, Edit, a divider, and Delete in that order

#### Scenario: Rule list card menu contents

- **WHEN** the user opens the options menu on a rule list card
- **THEN** the menu shows Details, Edit, a divider, and Delete in that order

### Requirement: Title card menus contain edit and delete

The player title card and the rule title card SHALL offer an edit action and a delete action, with
delete separated by a divider and placed last.

#### Scenario: Title card menu contents

- **WHEN** the user opens the options menu on a player or rule title card
- **THEN** the menu shows Edit, a divider, and Delete in that order

### Requirement: Non-delete actions dismiss the menu and invoke their action

Selecting Edit or Details/Profile SHALL dismiss the menu and invoke the corresponding action.

#### Scenario: Selecting edit

- **WHEN** the user selects Edit from a card options menu
- **THEN** the menu closes and the edit action is invoked for that card's entity

#### Scenario: Selecting details or profile

- **WHEN** the user selects Details or Profile from a list card options menu
- **THEN** the menu closes and the details/profile action is invoked for that card's entity

### Requirement: Delete requires confirmation

Selecting Delete SHALL NOT delete the entity immediately. It SHALL dismiss the menu, show a
confirmation dialog naming the entity, and delete only when the user confirms.

#### Scenario: Cancelling deletion

- **WHEN** the user selects Delete and then cancels the confirmation dialog
- **THEN** the entity is not deleted and no delete action is invoked

#### Scenario: Confirming deletion

- **WHEN** the user selects Delete and confirms the confirmation dialog
- **THEN** the delete action is invoked for that card's entity

### Requirement: Delete is visually destructive and last

The Delete item SHALL be rendered with the theme's error color and SHALL remain the last item in
every card options menu.

#### Scenario: Delete styling and position

- **WHEN** a card options menu is displayed
- **THEN** Delete appears last, after a divider, using the theme's error color

### Requirement: Favourite toggle remains outside the options menu

The favourite toggle SHALL remain a separate control on the card and SHALL NOT appear as an item
in the options menu.

#### Scenario: Favourite control independence

- **WHEN** the user activates the favourite control on a player or rule card
- **THEN** the favourite state toggles without opening the options menu

#### Scenario: Favourite absent from menu

- **WHEN** the user opens any card options menu
- **THEN** no favourite action is listed in the menu

### Requirement: Card preview is not shown in the options surface

Opening the options menu SHALL NOT render a duplicate preview of the card.

#### Scenario: No duplicate card preview

- **WHEN** a card options menu is displayed
- **THEN** the surface contains only the action items and does not repeat the card content or its
  favourite control
