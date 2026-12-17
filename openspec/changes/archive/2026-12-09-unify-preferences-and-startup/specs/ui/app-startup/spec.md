# Spec Delta

## Purpose

Define cómo la app decide su pantalla inicial y aplica las preferencias guardadas, y cómo todas
las pantallas observan una única fuente de preferencias sin relecturas ni estados intermedios.

## ADDED Requirements

### Requirement: First screen matches stored onboarding state

Al arrancar, la app SHALL abrir directamente la pantalla que corresponde al estado de onboarding
guardado, sin mostrar una pantalla intermedia ni bloquear el hilo principal.

#### Scenario: Onboarding completed opens Main

- **WHEN** la app arranca con el onboarding completado
- **THEN** la primera pantalla es la principal
- **AND** no se muestra ni se compone la pantalla de onboarding

#### Scenario: Onboarding pending opens Onboarding

- **WHEN** la app arranca con el onboarding pendiente
- **THEN** la primera pantalla es la de onboarding
- **AND** no se muestra ni se compone la pantalla principal

### Requirement: Stored theme applies to the first frame

El primer frame compuesto SHALL usar el tema guardado por el usuario, sin aplicar antes el tema por
defecto.

#### Scenario: Dark theme does not flash light

- **WHEN** el tema guardado es oscuro y la app arranca en frío
- **THEN** el primer frame de contenido ya es oscuro

#### Scenario: Light theme does not flash dark

- **WHEN** el tema guardado es claro y la app arranca en frío
- **THEN** el primer frame de contenido ya es claro

### Requirement: No synchronous storage read during composition

La composición SHALL NOT realizar lecturas síncronas de las preferencias en el hilo principal.

#### Scenario: Recomposition does not read storage

- **WHEN** la navegación o un cambio de tema provoca una recomposición del árbol de la app
- **THEN** no se ejecuta ninguna lectura síncrona de preferencias en el hilo principal

#### Scenario: Startup does not block on storage

- **WHEN** la app arranca en frío
- **THEN** el hilo principal no queda bloqueado esperando la lectura de preferencias

### Requirement: Single app-scoped preferences source

Todas las pantallas SHALL observar la misma fuente de preferencias de ámbito de aplicación, de modo
que un cambio se refleje en todas sin volver a leer el almacenamiento.

#### Scenario: One collection feeds the whole app

- **WHEN** la app está en ejecución y varias pantallas consumen preferencias
- **THEN** existe una sola recolección del almacenamiento de preferencias

#### Scenario: A change is visible everywhere

- **WHEN** el usuario cambia el tema o un formato en Ajustes
- **THEN** el tema de la app y las pantallas que muestran ese formato se actualizan
- **AND** no se produce una nueva lectura del almacenamiento

### Requirement: Screens render stored preferences immediately

Las pantallas que muestran preferencias SHALL componerse con el valor guardado, sin una versión
previa sin selección ni un indicador de carga.

#### Scenario: Settings shows the stored selection

- **WHEN** el usuario abre Ajustes con un tema, idioma y formatos guardados
- **THEN** la primera composición del formulario ya muestra la selección guardada

#### Scenario: Onboarding step shows the stored selection

- **WHEN** el usuario llega al paso de preferencias del onboarding
- **THEN** la primera composición ya muestra la selección guardada
