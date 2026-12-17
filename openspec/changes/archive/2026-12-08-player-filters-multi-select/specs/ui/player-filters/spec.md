# Spec Delta

## ADDED Requirements

### Requirement: Filter sections show a subtitle and selectable chips

Gender, dominant hand and backhand SHALL each be presented as a section with the attribute name as a subtitle followed by one chip per option. Each chip SHALL show the option's icon before its label, and a selected chip SHALL show a trailing removal icon. Tapping a chip SHALL toggle its selection. Adjacent sections SHALL be separated by a horizontal divider.

#### Scenario: Default section state

- **WHEN** the panel opens with no filters applied
- **THEN** each chip group shows every option unselected
- **AND** no chip shows the removal icon

#### Scenario: Selecting a chip

- **WHEN** the user taps an unselected chip
- **THEN** the chip becomes selected
- **AND** the removal icon appears at its trailing edge

#### Scenario: Deselecting a chip

- **WHEN** the user taps a selected chip
- **THEN** the chip becomes unselected
- **AND** the removal icon disappears

#### Scenario: Several chips in one section

- **WHEN** the user selects two chips of the same attribute
- **THEN** both chips remain selected

#### Scenario: Sections are separated

- **WHEN** the panel shows two adjacent filter sections
- **THEN** a horizontal divider separates them across the content width

#### Scenario: Accessibility announces the option and state

- **WHEN** accessibility services focus a chip
- **THEN** the chip announces its label and whether it is selected

### Requirement: The country filter accepts several countries

The country section SHALL use a searchable multi-select picker. Its collapsed field SHALL show the "all countries" label when nothing is selected, the country name when one country is selected, and a count summary when several are selected. Selected countries SHALL appear as removable chips below the field. The menu SHALL stay open while countries are toggled, SHALL mark the selected countries, and SHALL offer an "all countries" action that clears the selection.

#### Scenario: Collapsed field summary

- **WHEN** no country, one country, or several countries are selected
- **THEN** the field shows the "all countries" label, the country name, or the count summary respectively

#### Scenario: Selecting several countries

- **WHEN** the user selects a country in the open menu
- **THEN** the country is marked as selected
- **AND** the menu stays open

#### Scenario: Removing a selected country

- **WHEN** the user taps the removal affordance of a selected country chip
- **THEN** that country stops being selected
- **AND** the collapsed field summary updates

#### Scenario: Clearing the selection

- **WHEN** the user activates the "all countries" action
- **THEN** every country is deselected
- **AND** the collapsed field shows the "all countries" label

#### Scenario: Search narrows the menu

- **WHEN** the user types in the country search
- **THEN** only countries whose names match remain listed
- **AND** previously selected countries stay selected

#### Scenario: Selection survives reopening

- **WHEN** the user closes and reopens the country menu
- **THEN** the previously selected countries are still marked

### Requirement: Filter values combine with OR within an attribute and AND across attributes

A player SHALL match an attribute when their value equals any selected value of that attribute. A player SHALL match the filters only when they match every attribute that has at least one selected value. An attribute with no selected value SHALL not restrict the list. Selecting every known option of an attribute SHALL NOT be treated as no selection, because players with a missing value are matched only by no selection.

#### Scenario: Two values of one attribute

- **WHEN** the user selects two countries
- **THEN** players from either country match

#### Scenario: Values of different attributes

- **WHEN** the user selects two countries and one dominant hand
- **THEN** a player must be from either country and have that dominant hand

#### Scenario: Every known option is not the same as no selection

- **WHEN** the user selects every gender option
- **THEN** players with no gender are still excluded

#### Scenario: No selection matches everyone

- **WHEN** an attribute has no selected value
- **THEN** every player matches that attribute

## MODIFIED Requirements

### Requirement: The panel exposes the player attributes

The panel SHALL offer a searchable multi-select country picker, multi-select chip groups for gender, dominant hand and backhand, and a favourites-only toggle. Each attribute SHALL accept any number of selected values, and selecting none SHALL leave that attribute unrestricted. The favourites toggle SHALL start off.

#### Scenario: Country is searchable

- **WHEN** the user types in the country picker
- **THEN** only countries whose names match the text remain in the list
- **AND** the "all countries" action stays available

#### Scenario: Small option lists open fully

- **WHEN** the user views the gender, dominant hand or backhand section
- **THEN** every option of that attribute is shown as a chip
- **AND** no inner search field is shown for that section

#### Scenario: All includes missing values

- **WHEN** an attribute has no selected value
- **THEN** players whose value for that attribute is missing are not excluded

#### Scenario: Favourites only

- **WHEN** the favourites-only toggle is on
- **THEN** only players marked as favourites match
- **AND** the other filters still restrict the same list

### Requirement: Active filters are visible in the app bar

While at least one player filter value is selected, the filter action SHALL show a badge with the number of selected values plus the favourites toggle, and SHALL announce that number to accessibility services. When the number exceeds nine, the badge SHALL show "9+" while the announcement keeps the real number. With no selected values and the favourites toggle off, the badge SHALL be absent.

#### Scenario: Badge shows the count

- **WHEN** the user applies three countries and one gender
- **THEN** the filter action shows a badge with the number four

#### Scenario: Badge caps its display

- **WHEN** more than nine filter values are selected
- **THEN** the badge shows "9+"
- **AND** the accessibility description announces the real number

#### Scenario: Badge disappears

- **WHEN** the user resets and applies the filters
- **THEN** the filter action shows no badge

#### Scenario: Count is announced

- **WHEN** accessibility services read the filter action with active filters
- **THEN** the description includes the number of selected values

## REMOVED Requirements

### Requirement: Filter rows show their attribute and current value

**Reason**: The panel no longer presents each filter as a label/value row. Gender, dominant hand and backhand are chip groups under a subtitle, and country is a multi-select picker with its own summary and chips.

**Migration**: Use the section subtitle and chip affordance defined by "Filter sections show a subtitle and selectable chips" and the summary defined by "The country filter accepts several countries". No stored user data needs migration; filters are session state.
