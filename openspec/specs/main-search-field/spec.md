# main-search-field Specification

## Purpose
Defines the visible treatment and preserved interactions of the search field shown in the main top app bar across the Matches, Players, and Rules tabs.

## Requirements

### Requirement: Main search field renders as a filled pill
The main top app bar search field SHALL present its input inside a fully rounded pill-shaped container filled with the Material 3 `surfaceContainerHigh` color role. It SHALL NOT display a bottom underline or indicator line in focused, unfocused, or disabled states.

#### Scenario: Search field is shown on any main tab
- **WHEN** the Matches, Players, or Rules tab is displayed
- **THEN** the top app bar search field appears as a pill-shaped filled container with no underline

#### Scenario: Search field state changes
- **WHEN** the search field is empty, filled, focused, or unfocused
- **THEN** the pill container and its fill remain visible and no bottom indicator line appears

### Requirement: Main search field interactions are preserved
The search field SHALL retain its leading search icon, placeholder, and trailing clear action when the query is non-empty. Clearing the query SHALL empty the field and keep it focused for continued typing.

#### Scenario: Clear a non-empty query
- **WHEN** the user activates the clear action while the query is non-empty
- **THEN** the query becomes empty and the field remains focused

#### Scenario: Empty query has no clear action
- **WHEN** the query is empty
- **THEN** the clear action is not offered
