# Spec Delta

## REMOVED Requirements

### Requirement: Default surfaces are available after seeding
**Reason**: Surfaces are a fixed app-defined catalog and are no longer seeded into storage.
**Migration**: No migration is required for callers; the fixed catalog is available directly.

### Requirement: Surface seeding is non-blocking
**Reason**: Startup seeding is removed along with the persisted surface catalog.
**Migration**: Remove startup seeding and its failure handling.

### Requirement: Surfaces form an extensible observable catalog
**Reason**: Surfaces are fixed and users cannot create custom entries.
**Migration**: Remove surface creation and storage; use the fixed catalog instead.

### Requirement: Default surface names are stored text
**Reason**: Surface names are localized display labels rather than stored text values.
**Migration**: Remove the stored surface names; surface labels come from localized resources.

## ADDED Requirements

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
