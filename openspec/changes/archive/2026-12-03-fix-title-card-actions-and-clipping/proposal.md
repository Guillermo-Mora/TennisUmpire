# Proposal

## Why

En las pantallas de detalle de jugador y de norma, la barra superior muestra los botones de acción en orden inverso al de las listas y con un espaciado más ajustado que el resto de la app. Además, en el detalle de jugador el nombre se recorta por abajo en las letras con descendente (`j`, `g`, `q`), lo que rompe la legibilidad del título. Conviene corregir ambos problemas ahora porque el patrón de barra de título se reutiliza en cada pantalla de detalle y el fallo se repetirá en las siguientes entidades.

## What Changes

- Reordenar las acciones de la barra de título: el botón de añadir a favoritos pasa a mostrarse antes que el botón de opciones de tres puntos, igual que en las tarjetas de lista.
- Alinear el reparto de espacio de las acciones con el de las tarjetas de lista usando los mismos pesos, de forma que la separación entre ambos botones sea consistente.
- Corregir el recorte vertical del nombre en el detalle de jugador eliminando la altura fija que lo constriñe y dejando que el texto se mida según su tipografía.
- Aplicar el mismo orden y reparto de acciones a las barras de título de jugador y de norma para evitar divergencias.

## Capabilities

### New Capabilities

- `detail-top-app-bar`: define el orden, el espaciado y la legibilidad del título y las acciones de la barra superior en las pantallas de detalle.

### Modified Capabilities

- Ninguna. El comportamiento existente no estaba especificado en una capability previa.

## Impact

- **Componentes de UI**: `PlayerTitleCard`, `RuleTitleCard`.
- **Sin cambios** en navegación, ViewModels, repositorios, base de datos, recursos de texto ni lógica de negocio.
