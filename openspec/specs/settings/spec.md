# settings Specification

## Purpose

Defines the section-based organization of Settings, the preserved preference and onboarding behavior, and the About information with its external GitHub link.

## Requirements

### Requirement: Settings home shows three section surfaces
Settings home SHALL show three section surfaces stacked vertically: User interface, Units, and About. Each surface SHALL show a leading icon, a semibold title, and a same-size subtitle naming its contents, with no trailing chevron and no current-value summary. The entire surface SHALL be clickable.

#### Scenario: Settings home lists the three sections
- **WHEN** the user opens Settings from the main screen
- **THEN** the screen lists User interface (subtitle naming theme and language), Units (subtitle naming height and weight), and About (subtitle naming version, developer, and GitHub)
- **AND** each surface shows a leading icon and no trailing chevron

#### Scenario: Section surface is activated
- **WHEN** the user taps anywhere on a section surface
- **THEN** the corresponding section screen opens

### Requirement: Section screens have a back action
Each section screen SHALL open as its own screen with a top app bar showing the section title and a back action. Going back SHALL return to the Settings home.

#### Scenario: Back returns to Settings home
- **WHEN** the user opens any section and activates back
- **THEN** the Settings home is shown again

### Requirement: User interface section edits language and theme
The User interface section SHALL provide the language selector with system, English, and Spanish options and the theme selector with system, dark, and light options. Selecting an option SHALL apply the change immediately and persist it across visits.

#### Scenario: Language is changed
- **WHEN** the user selects a language in the User interface section
- **THEN** the app applies that language immediately
- **AND** the selection is shown when the section is opened again

#### Scenario: Theme is changed
- **WHEN** the user selects a theme in the User interface section
- **THEN** the app applies that theme immediately
- **AND** the selection is shown when the section is opened again

### Requirement: Units section edits height and weight formats
The Units section SHALL provide height format (meters or feet) and weight format (kilograms or pounds) selectors. Selecting a format SHALL persist it and the stored format SHALL continue to be used wherever player measurements are shown or entered.

#### Scenario: Height format is changed
- **WHEN** the user selects a height format in the Units section
- **THEN** the selection is persisted and shown when the section is opened again
- **AND** player height display and input use the selected format

#### Scenario: Weight format is changed
- **WHEN** the user selects a weight format in the Units section
- **THEN** the selection is persisted and shown when the section is opened again
- **AND** player weight display and input use the selected format

### Requirement: Onboarding keeps a single preferences step
The onboarding preferences step SHALL continue to present language, theme, height format, and weight format together on one screen without section navigation, using the same controls and persistence as Settings.

#### Scenario: Onboarding preferences step is reached
- **WHEN** a new user reaches the onboarding preferences step
- **THEN** all four preference controls are visible on the same step
- **AND** changing them persists the values
- **AND** finishing onboarding proceeds to the main screen

### Requirement: About screen shows app information
The About screen SHALL display the app version matching the installed build's version name, the developer name Guillermo Mora, and a link to the official GitHub repository. It SHALL NOT display a license entry.

#### Scenario: About screen is opened
- **WHEN** the user opens the About section
- **THEN** the screen shows the app version from the build metadata, the developer name, and the GitHub repository link
- **AND** no license entry is shown

### Requirement: GitHub link opens the official repository externally
Activating the GitHub link on the About screen SHALL open `https://github.com/Guillermo-Mora/TennisUmpire` in an external handler. If no external handler is available, the app SHALL remain on the About screen and show a localized error message without crashing.

#### Scenario: External handler is available
- **WHEN** the user activates the GitHub link and a browser or other handler is available
- **THEN** the official repository URL opens outside the app

#### Scenario: No external handler is available
- **WHEN** the user activates the GitHub link and no handler can open it
- **THEN** the app stays on the About screen
- **AND** a localized error message is shown
- **AND** the app does not crash
