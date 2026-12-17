# Spec Delta

## Purpose

Define cómo las pantallas de detalle presentan el título de la entidad y sus acciones en la barra superior, garantizando un orden predecible, un espaciado consistente con las listas y una lectura completa del nombre.

## ADDED Requirements

### Requirement: Orden de las acciones en la barra de título

Cuando la barra de título de una pantalla de detalle ofrece las acciones de favorito y de opciones, la acción de añadir o quitar de favoritos DEBE (MUST) mostrarse antes que la acción de opciones de tres puntos, siguiendo el orden de las tarjetas de lista.

#### Scenario: Detalle de jugador con ambas acciones

- **WHEN** el usuario abre el detalle de un jugador que permite alternar favorito y abrir las opciones
- **THEN** la barra muestra primero el botón de favorito y después el botón de opciones de tres puntos

#### Scenario: Detalle de norma con ambas acciones

- **WHEN** el usuario abre el detalle de una norma que permite alternar favorito y abrir las opciones
- **THEN** la barra muestra primero el botón de favorito y después el botón de opciones de tres puntos

#### Scenario: Detalle sin acción de opciones

- **WHEN** la pantalla de detalle solo permite alternar favorito
- **THEN** la barra muestra únicamente el botón de favorito en la posición reservada a las acciones

### Requirement: Espaciado consistente de las acciones

Las acciones de la barra de título DEBEN (MUST) repartir el ancho horizontal con los mismos pesos que la tarjeta de lista equivalente, de forma que cada acción ocupe la misma fracción de espacio y la separación entre botones coincida con la de las listas.

#### Scenario: Comparación entre detalle y lista de jugadores

- **WHEN** se comparan las acciones de la barra de título del detalle de jugador con las de una tarjeta de la lista de jugadores que tiene las mismas dos acciones
- **THEN** ambos pares de botones ocupan la misma proporción de ancho y presentan la misma separación

#### Scenario: Comparación entre detalle y lista de normas

- **WHEN** se comparan las acciones de la barra de título del detalle de norma con las de una tarjeta de la lista de normas que tiene las mismas dos acciones
- **THEN** ambos pares de botones ocupan la misma proporción de ancho y presentan la misma separación

### Requirement: El nombre del título se muestra completo

El nombre de la entidad en la barra de título DEBE (MUST) renderizarse con la altura de línea completa de su tipografía, sin recortar la parte inferior de las letras con descendente. Si el nombre no cabe en una línea, DEBE truncarse con elipsis sin perder altura vertical.

#### Scenario: Nombre con letras descendentes

- **WHEN** el usuario abre el detalle de un jugador cuyo nombre contiene `j`, `g` o `q`
- **THEN** la parte inferior de esas letras se ve completa y no queda cortada por la barra

#### Scenario: Nombre largo

- **WHEN** el usuario abre el detalle de un jugador cuyo nombre no cabe en una línea
- **THEN** el nombre se muestra en una sola línea truncada con elipsis y todas las letras visibles conservan su altura completa
