# Spec Delta

## MODIFIED Requirements

### Requirement: Filtered empty results are explained

When the search query or at least one player filter is active and no player matches, the list SHALL
show one no-results message that mentions both the search and the filters, and SHALL NOT show the
add-player call to action. Favourites SHALL use the same message as every other filter.

#### Scenario: Filters exclude every player

- **WHEN** the applied filters match no player
- **THEN** a no-players-results message is shown
- **AND** the add-player call to action is not shown

#### Scenario: No favourites yet

- **WHEN** only the favourites filter is active, the query is empty and the user has no favourites
- **THEN** the same no-players-results message is shown
- **AND** the add-player call to action is not shown

#### Scenario: Query and filters together

- **WHEN** the query and the filters together match no player
- **THEN** the no-players-results message is shown

#### Scenario: Only the query is active

- **WHEN** the query is active, no player filter is active and no player matches
- **THEN** the same no-players-results message is shown
- **AND** the add-player call to action is not shown

## ADDED Requirements

### Requirement: Filter rows show their attribute and current value

The country, gender, dominant hand and backhand filters SHALL each be presented as one row with the
attribute name on the left and the current value on the right. An unrestricted filter SHALL show the
localised "all" label as its value, and each dropdown SHALL use that same label for its unrestricted
option, including the country dropdown.

#### Scenario: Default row values

- **WHEN** the panel opens with no filters applied
- **THEN** each of the four rows shows its attribute name and the localised "all" label

#### Scenario: Selected value replaces the all label

- **WHEN** the user selects a gender in the panel
- **THEN** the gender row shows the attribute name and the selected gender
- **AND** the other rows keep their values

#### Scenario: Country dropdown offers the shared all label

- **WHEN** the user opens the country dropdown
- **THEN** its unrestricted option shows the same localised "all" label used by the other filters

#### Scenario: Accessibility announces attribute and value

- **WHEN** accessibility services focus a filter row
- **THEN** the row announces the attribute name and the current value
