# data/surfaces Specification

## Purpose

Provides the bounded catalog of tennis surfaces used by results, pre-populated with the app's
default surfaces and extensible with user-created entries.

## Requirements

### Requirement: Surface catalog is fixed
The app SHALL provide a fixed catalog of exactly four surfaces: hard court, grass, clay, and
carpet. Surfaces SHALL NOT be persisted or seeded at startup, and users SHALL NOT be able to
create, edit, or remove surfaces.

#### Scenario: Available surfaces
- **WHEN** the surface catalog is requested
- **THEN** it contains exactly hard court, grass, clay, and carpet

#### Scenario: No custom surfaces
- **WHEN** a caller looks for a way to add a surface
- **THEN** no operation exists to create or store an additional surface

### Requirement: Surface labels are localized
Each surface SHALL expose a localized display label. The default English labels SHALL be
`Hard court`, `Grass`, `Clay`, and `Carpet`; the Spanish labels SHALL be `Cemento`, `Hierba`,
`Tierra batida`, and `Moqueta`.

#### Scenario: Read labels in English
- **WHEN** surface labels are displayed with an English locale
- **THEN** the labels are `Hard court`, `Grass`, `Clay`, and `Carpet`

#### Scenario: Read labels in Spanish
- **WHEN** surface labels are displayed with a Spanish locale
- **THEN** the labels are `Cemento`, `Hierba`, `Tierra batida`, and `Moqueta`
