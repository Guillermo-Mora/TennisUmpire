# Design

## Context

Ver `proposal.md` para la motivación y `specs/detail-top-app-bar/spec.md` para el contrato de comportamiento. Las barras de título de detalle usan `PlayerTitleCard` y `RuleTitleCard` dentro del slot `titleContent` de `TitleCustomTopAppBar`. En ambos componentes la fila de acciones contiene el botón de opciones (que abre `CardBottomSheet`) antes del botón de favorito, y la fila completa declara `weight(1f)`. Las tarjetas de lista equivalentes (`PlayerListCard` y `RuleListCard`) ya usan el orden favorito → opciones y reparten la fila de acciones con `weight(if (interactiveMode) 2f else 1f)`.

En `PlayerTitleCard`, la fila que contiene el nombre declara una altura fija de `23.dp`. El texto del título hereda la tipografía `titleLarge` de la barra superior (22 sp, altura de línea 28 sp), por lo que la caja de 23 dp recorta la parte inferior de las letras con descendente.

## Goals / Non-Goals

**Goals:**

- Igualar el orden y el reparto de pesos de las acciones de la barra de título con las tarjetas de lista.
- Permitir que el nombre del título mida su altura real sin recortar descendentes.
- Mantener el comportamiento de una sola línea con elipsis para nombres largos.

**Non-Goals:**

- No se cambia la tipografía global ni los estilos de `TopAppBar`.
- No se modifican las tarjetas de lista, su orden de acciones ni su altura de filas.
- No se rediseñan los iconos, el bottom sheet ni las acciones existentes.

## Decisions

### 1. Reordenar los botones en los title cards, no en el contenedor común

El orden se corrige moviendo el bloque del botón de favorito antes del bloque de `CardBottomSheet` en `PlayerTitleCard` y `RuleTitleCard`.

**Por qué:** `CardBottomSheet` es el que emite el botón de tres puntos y su lambda de contenido depende del `RowScope` de la fila de acciones; invertir el orden en el contenedor común obligaría a introducir un slot de acciones y a reescribir ambas pantallas. Mover los bloques mantiene el cambio local y simétrico.

**Alternativas:** parametrizar `TitleCustomTopAppBar` con un slot de acciones. Se descarta porque el contenedor no conoce el orden de negocio y añadiría indirección sin beneficio.

### 2. Usar los mismos pesos que las tarjetas de lista

La fila de acciones de los title cards pasa a usar `weight(if (hasEditOrDelete) 2f else 1f)` y cada acción conserva `weight(1f)`.

**Por qué:** en las listas la fila de acciones recibe dos unidades cuando hay dos botones y una cuando solo hay favorito; así cada botón ocupa la misma fracción del ancho total y la distancia entre centros es idéntica. Replicar exactamente esos pesos evita inventar un nuevo sistema de espaciado y cumple la spec de consistencia.

**Alternativas:** añadir `Arrangement.spacedBy` o padding fijo entre botones. Se descarta porque el problema es el reparto de ancho, no solo la separación, y produciría diferencias entre detalle y lista en pantallas estrechas.

### 3. Sustituir la altura fija del nombre por una altura mínima

En `PlayerTitleCard`, las filas del nombre y del país pasan de `height(23.dp)` a `heightIn(min = 23.dp)`. El texto del nombre conserva `maxLines = 1`, `TextOverflow.Ellipsis` y `softWrap` implícito.

**Por qué:** la altura mínima mantiene el ritmo visual actual cuando la tipografía cabe, pero deja crecer la fila hasta la altura de línea real de `titleLarge` (28 sp), de modo que los descendentes no se recortan. Usar `wrapContentHeight` también funcionaría, pero perdería el mínimo que hoy separa nombre y país.

**Alternativas:** reducir el `lineHeight` del título. Se descarta porque seguiría recortando los trazos que sobresalen de la caja de línea y afectaría a todas las barras que usan la misma tipografía.

## Risks / Trade-offs

- **El título crece unos píxeles en vertical** → la barra superior tiene altura suficiente; la fila de país y el resto de la tarjeta se desplazan sin solaparse. Verificar en previews y en un dispositivo con fuente grande.
- **El orden depende de que el botón de favorito se emita antes que `CardBottomSheet`** → el orden de los hijos en el `Row` es el orden visual en LTR; añadir una prueba de UI o revisar el preview de cada title card.
- **Divergencia futura entre lista y detalle** → los pesos quedan documentados en la spec; si se añade una tercera acción habrá que actualizar ambos componentes a la vez.
