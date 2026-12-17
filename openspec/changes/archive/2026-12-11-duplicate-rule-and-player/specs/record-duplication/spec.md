# Spec Delta

## Purpose

Defines how users duplicate an existing rule or player into the create form, including which
values are copied, how the copy is named, how the player photo is handled, initial focus and
selection, and when the unsaved-changes dialog appears.

## ADDED Requirements

### Requirement: Duplicate is offered for every rule and player entry

The rule list, player list, rule details header, and player profile header SHALL offer a
Duplicate action in their options menu. The action SHALL appear directly below Edit and above the
delete divider. Selecting it SHALL open the create form for that record type.

#### Scenario: Rule entries offer duplicate below edit

- **WHEN** the user opens the options menu of a rule in the list or in the rule details header
- **THEN** a Duplicate action is shown directly below Edit and above the delete divider

#### Scenario: Player entries offer duplicate below edit

- **WHEN** the user opens the options menu of a player in the list or in the player profile
  header
- **THEN** a Duplicate action is shown directly below Edit and above the delete divider

### Requirement: The create form is prefilled from the source record

Selecting Duplicate SHALL open the create form with every editable field set to the source
record's current value, except for the copied name, the favourite flag, and the record identity.
Saving SHALL insert a new record and SHALL leave the source record unchanged.

#### Scenario: Rule values are copied

- **WHEN** the user duplicates a rule
- **THEN** the create form shows the source rule's set quantity type, set quantity, normal set
  rules, deciding-set configuration, and deciding-set rules

#### Scenario: Player values are copied

- **WHEN** the user duplicates a player
- **THEN** the create form shows the source player's last name, birthdate, height, weight,
  country, gender, dominant hand, backhand, and photo

#### Scenario: Saving creates a new record

- **WHEN** the user saves a duplicate
- **THEN** a new record is created with its own identity
- **AND** the source record keeps its values

### Requirement: The copied name is the source name plus a localized copy suffix

The copy SHALL be named after the source record: rules SHALL use the rule name and players SHALL
use the first name only, leaving the last name unchanged. A localized copy suffix SHALL be
appended, and the suffix SHALL come from the app's user-facing resources.

#### Scenario: Rule name gets the suffix

- **WHEN** the user duplicates a rule named "ATP Rule" with an English interface
- **THEN** the create form proposes "ATP Rule (copy)"

#### Scenario: Player first name gets the suffix

- **WHEN** the user duplicates a player named "Guillermo Mora" with a Spanish interface
- **THEN** the create form proposes the first name "Guillermo (copia)" and keeps the last name
  "Mora"

#### Scenario: Duplicating an already suffixed name appends another suffix

- **WHEN** the user duplicates a rule named "ATP Rule (copy)"
- **THEN** the create form proposes "ATP Rule (copy) (copy)"

### Requirement: Copies never inherit the favourite flag

A duplicated rule or player SHALL always start with the favourite flag disabled, even when the
source record is a favourite. Saving the duplicate SHALL persist it as not favourite.

#### Scenario: Favourite source produces a non-favourite copy

- **WHEN** the user duplicates a favourite rule or player and saves it without changes
- **THEN** the new record is not marked as favourite

### Requirement: Player photos are inherited as independent copies

The create form opened by Duplicate SHALL show the source player's photo. Saving the copy SHALL
persist a separate photo for the new player, so that editing or deleting either record's photo
does not affect the other record.

#### Scenario: The copy shows the source photo

- **WHEN** the user duplicates a player that has a photo
- **THEN** the create form shows that photo

#### Scenario: The source photo survives saving the copy

- **WHEN** the user saves a duplicated player without changing the photo
- **THEN** the new player keeps a photo
- **AND** the source player keeps its original photo

#### Scenario: Deleting one record does not remove the other photo

- **WHEN** either the source player or the duplicated player is deleted
- **THEN** the other record still shows its photo

### Requirement: The copied name field is ready to replace on load

When a duplicate has finished loading, the form SHALL focus the copied name field, open the
keyboard, and select the entire name, so that the first typed character replaces it. The form
SHALL NOT do this for a normal create or edit.

#### Scenario: Loading a duplicate focuses and selects the name

- **WHEN** the duplicate create form finishes loading
- **THEN** the name field has focus and the keyboard is open
- **AND** the whole copied name is selected

#### Scenario: Typing replaces the selected name

- **WHEN** the user types a character while the copied name is selected
- **THEN** the copied name is replaced by that character

#### Scenario: Normal create and edit do not auto-focus the name

- **WHEN** the user opens the create form from the floating action button or opens an edit form
- **THEN** the name field is not focused automatically and the keyboard does not open

### Requirement: An untouched duplicate does not trigger the unsaved-changes dialog

The unsaved-changes baseline SHALL be captured after the duplicated values have loaded. Navigating
back without modifying any form value SHALL leave the form without showing the dialog. Modifying
any value and then navigating back SHALL show the dialog. Focus or selection changes alone SHALL
NOT count as modifications.

#### Scenario: Leaving an untouched duplicate emits no dialog

- **WHEN** the user duplicates a record and navigates back without changing any value
- **THEN** no unsaved-changes dialog is shown
- **AND** no record is created

#### Scenario: Changing a copied value and going back shows the dialog

- **WHEN** the user changes any value in a duplicated form and navigates back
- **THEN** the unsaved-changes dialog is shown

#### Scenario: Discarding a modified duplicate leaves the source unchanged

- **WHEN** the user changes a duplicated form, navigates back, and discards the changes
- **THEN** no record is created
- **AND** the source record keeps its values

### Requirement: Saving a duplicate follows create semantics

Saving a duplicate SHALL insert a new record, show the created success message, and return to the
screen from which Duplicate was invoked. If the generated name already exists, the system SHALL
reject the save with the existing duplicate-name error, keep the form open, and create no record.

#### Scenario: Saving from a list returns to the list

- **WHEN** the user duplicates a record from the list, saves it, and the name does not collide
- **THEN** the new record is inserted
- **AND** the app returns to the list

#### Scenario: Saving from details returns to the source record

- **WHEN** the user duplicates a rule from rule details or a player from the profile and saves it
- **THEN** the app returns to that rule details screen or player profile

#### Scenario: A colliding name keeps the form open

- **WHEN** the user saves a duplicate whose generated name already belongs to another record
- **THEN** the duplicate-name error is shown
- **AND** no record is created
- **AND** the create form stays open with the entered values
