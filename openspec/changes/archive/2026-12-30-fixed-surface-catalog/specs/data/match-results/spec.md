# Spec Delta

## REMOVED Requirements

### Requirement: Surface reference is optional and deletion-safe
**Reason**: Matches no longer reference stored surface rows, so deleting a surface row no longer
applies.
**Migration**: Match surface references are converted to fixed surface values by the upgrade
migration.

## ADDED Requirements

### Requirement: Match surface selection is optional
A match SHALL store an optional fixed surface value, and leaving the surface unset SHALL store
null. Stored surface values SHALL remain readable independently of any other stored records.

#### Scenario: Save without a surface
- **WHEN** a result is saved without a surface
- **THEN** its surface value is stored as null

#### Scenario: Save with a surface
- **WHEN** a result is saved with a fixed surface selected
- **THEN** its stored surface value is that fixed surface

#### Scenario: Read a stored surface
- **WHEN** a result saved with a surface is read back
- **THEN** it returns the same fixed surface value

## ADDED Requirements

### Requirement: Existing surface references migrate to fixed surfaces
Upgrading an existing database SHALL map stored match surface references whose names match
`Cemento`, `Hierba`, `Tierra batida`, or `Moqueta` to the corresponding fixed surface. References
to custom or unknown surfaces SHALL become null. Matches, participants, and sets SHALL be
preserved.

#### Scenario: Migrate a default surface reference
- **WHEN** an existing match references a stored surface named `Cemento`
- **THEN** after upgrade the match references the hard court surface

#### Scenario: Migrate a custom surface reference
- **WHEN** an existing match references a stored surface named `Synthetic`
- **THEN** after upgrade the match surface is null and the match and its children remain

#### Scenario: Migrate a match without a surface
- **WHEN** an existing match has no surface reference
- **THEN** after upgrade the match surface remains null
