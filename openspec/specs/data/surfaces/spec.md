# data/surfaces Specification

## Purpose

Provides the bounded catalog of tennis surfaces used by results, pre-populated with the app's
default surfaces and extensible with user-created entries.

## Requirements

### Requirement: Default surfaces are available after seeding
The surface catalog SHALL start with the four defaults named `Cemento`, `Hierba`,
`Tierra batida`, and `Moqueta`. Startup seeding SHALL insert only missing defaults so repeated
runs create no duplicates.

#### Scenario: Seed an empty surface catalog
- **WHEN** startup seeding runs against an empty surface catalog
- **THEN** the catalog contains exactly one record for each of `Cemento`, `Hierba`,
  `Tierra batida`, and `Moqueta`

#### Scenario: Seed repeatedly
- **WHEN** startup seeding runs again after the defaults are present
- **THEN** no additional surface rows are created

#### Scenario: Seed a partially populated catalog
- **WHEN** startup seeding runs and only some default surfaces already exist
- **THEN** only the missing default surfaces are inserted

### Requirement: Surface seeding is non-blocking
A surface seeding failure SHALL be logged and SHALL NOT abort application startup or prevent
other startup maintenance from running.

#### Scenario: Surface seeding fails
- **WHEN** inserting default surfaces throws an error during startup
- **THEN** the error is logged and startup maintenance continues

#### Scenario: Cancellation propagates
- **WHEN** surface seeding is cancelled during startup
- **THEN** cancellation propagates instead of being swallowed

### Requirement: Surfaces form an extensible observable catalog
All surfaces SHALL be exposed as a non-paged observable list. Creating a surface SHALL persist
it, return its generated identifier, and emit it through that list.

#### Scenario: Observe the catalog
- **WHEN** a caller observes the surface catalog
- **THEN** it receives the stored surfaces as a single list including default and custom rows

#### Scenario: Create a custom surface
- **WHEN** a new surface named `Synthetic` is created
- **THEN** its generated identifier is returned and the observed catalog emits the new surface

### Requirement: Default surface names are stored text
Default surface names SHALL be stored as the literal text values `Cemento`, `Hierba`,
`Tierra batida`, and `Moqueta` rather than localized display strings.

#### Scenario: Read defaults under any device locale
- **WHEN** the stored default surfaces are read regardless of the device language
- **THEN** their stored names remain the same literal values
