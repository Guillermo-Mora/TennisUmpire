# Spec Delta

## Purpose

Garantiza que todo texto que la app muestra al usuario, incluido el que solo se percibe mediante accesibilidad, procede de recursos de cadena localizables y se compone con placeholders cuando incluye datos variables.

## ADDED Requirements

### Requirement: Todo texto visible procede de recursos de cadena

Cada texto que la interfaz muestra al usuario DEBE (MUST) obtenerse de un recurso de cadena. Esto incluye títulos, etiquetas, placeholders, botones, diálogos, estados vacíos, texto informativo y mensajes de confirmación. Los literales de texto no DEBEN (MUST NOT) renderizarse directamente desde el código de la interfaz.

#### Scenario: Etiquetas y placeholders de un formulario

- **WHEN** el usuario abre el formulario de creación o edición de un jugador
- **THEN** todas sus etiquetas, placeholders y el texto del botón se muestran desde recursos de cadena

#### Scenario: Diálogos y estados vacíos

- **WHEN** el usuario abre un diálogo de foto o de borrado, o una lista sin elementos
- **THEN** los textos del diálogo y el mensaje de lista vacía se muestran desde recursos de cadena

#### Scenario: Texto informativo de reglas

- **WHEN** el usuario abre el formulario de reglas y consulta la explicación de cómo funcionan los puntos
- **THEN** el título y el cuerpo de esa explicación se muestran desde recursos de cadena

### Requirement: Los textos compuestos usan placeholders

Cuando un texto visible incorpora datos variables, el recurso DEBE (MUST) definir el texto completo con placeholders y la interfaz DEBE (MUST) sustituirlos con los valores correspondientes. La interfaz no DEBE (MUST NOT) concatenar fragmentos de frase ni unidades alrededor de un valor.

#### Scenario: Edad con fecha de nacimiento

- **WHEN** el perfil de un jugador muestra su edad y su fecha de nacimiento
- **THEN** el texto se construye con un único recurso que contiene ambos valores como placeholders

#### Scenario: Resumen de una regla

- **WHEN** los detalles de una regla muestran el número de sets, los juegos por set o los puntos por tiebreak
- **THEN** cada resumen se construye con un recurso que incluye la cantidad como placeholder

#### Scenario: Confirmación de borrado

- **WHEN** el usuario abre la confirmación para borrar una entidad
- **THEN** el nombre de la entidad se inserta en un recurso de confirmación mediante un placeholder

### Requirement: Los textos de accesibilidad están localizados

Toda descripción de accesibilidad DEBE (MUST) proceder de un recurso de cadena y DEBE (MUST) describir la acción o el contenido real del elemento.

#### Scenario: Acciones de la barra superior

- **WHEN** un usuario de lector de pantalla enfoca los botones de volver, ajustes u opciones
- **THEN** cada botón anuncia una descripción localizada y coherente con su acción

#### Scenario: Acciones de las tarjetas

- **WHEN** un usuario de lector de pantalla enfoca los botones de favorito, imagen o género de una tarjeta
- **THEN** cada elemento anuncia una descripción localizada y correcta

### Requirement: Las etiquetas de opciones se comparten entre pantallas

Las opciones visibles de un mismo valor de dominio DEBEN (MUST) presentar la misma etiqueta localizada en todas las pantallas donde aparecen.

#### Scenario: Género del jugador en formulario y perfil

- **WHEN** el usuario ve la opción de género masculino en el formulario y el género en el perfil
- **THEN** ambas vistas muestran la misma etiqueta localizada

#### Scenario: Preferencias en ajustes y onboarding

- **WHEN** el usuario ve las opciones de idioma, tema, altura o peso en ajustes y en el onboarding
- **THEN** ambas pantallas muestran las mismas etiquetas localizadas

### Requirement: Los mensajes de lista vacía no se fragmentan

El mensaje de una lista vacía DEBE (MUST) presentarse como una frase completa localizable. La interfaz no DEBE (MUST NOT) dividir la frase en fragmentos para insertar un icono entre ellos.

#### Scenario: Lista de jugadores vacía

- **WHEN** el usuario abre la lista de jugadores sin ningún jugador
- **THEN** se muestra una frase completa que invita a añadir un jugador, sin depender de dividir el texto por un carácter

#### Scenario: Lista de reglas vacía

- **WHEN** el usuario abre la lista de reglas sin ninguna regla
- **THEN** se muestra una frase completa que invita a añadir una regla, sin depender de dividir el texto por un carácter

### Requirement: Las unidades visibles proceden de recursos

Las unidades que la interfaz muestra junto a una medida DEBEN (MUST) proceder de recursos de cadena, incluidos los sufijos de los campos y los valores de perfil.

#### Scenario: Campo de altura

- **WHEN** el usuario introduce una altura en el formulario de jugador
- **THEN** el sufijo de la unidad se obtiene de un recurso de cadena

#### Scenario: Altura en el perfil

- **WHEN** el perfil de un jugador muestra su altura o su peso
- **THEN** el valor y su unidad se presentan mediante un recurso con placeholders
