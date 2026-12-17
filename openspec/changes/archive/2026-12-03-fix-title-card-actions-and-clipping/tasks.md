# Tasks

## 1. Orden y espaciado de las acciones

- [x] 1.1 En `PlayerTitleCard`, mover el botón de favorito antes del bloque `CardBottomSheet` y comprobar en `PlayerTitleCardWithCallbacksPreview` que favorito queda a la izquierda de las opciones.
- [x] 1.2 En `RuleTitleCard`, mover el botón de favorito antes del bloque `CardBottomSheet` y comprobar en `RuleTitleCardWithCallbacksPreview` que favorito queda a la izquierda de las opciones.
- [x] 1.3 En ambos title cards, cambiar el peso de la fila de acciones a `weight(if (hasEditOrDelete) 2f else 1f)` manteniendo `weight(1f)` en cada acción, y verificar que los previews con y sin opciones muestran la misma proporción que las tarjetas de lista.
- [x] 1.4 Verificar que el detalle sin acción de opciones sigue mostrando solo el botón de favorito y que el detalle de regla conserva la apertura de `CardBottomSheet`.

## 2. Legibilidad del título de jugador

- [x] 2.1 En `PlayerTitleCard`, sustituir `height(23.dp)` por `heightIn(min = 23.dp)` en las filas de nombre y país, y comprobar en los previews que la `g` de "Guillermo" se ve completa.
- [x] 2.2 Añadir o ajustar un preview con un nombre que incluya `j`, `g` y `q` y verificar que los descendentes no se recortan y que un nombre largo sigue truncándose con elipsis en una sola línea.

## 3. Integración

- [x] 3.1 Ejecutar `./gradlew :app:compileDebugKotlin` y confirmar que compila sin errores ni warnings de imports sin usar.
- [x] 3.2 Ejecutar `./gradlew :app:testDebugUnitTest` y confirmar que la suite existente sigue pasando.
- [x] 3.3 En un dispositivo o emulador, abrir el detalle de jugador y de norma y comprobar orden, espaciado y ausencia de recorte; repetir con fuente del sistema grande y con nombre de jugador largo.

## Workflow follow-up

- Ejecutar `openspec validate fix-title-card-actions-and-clipping --strict` antes de archivar.
- Archivar el cambio con `openspec archive fix-title-card-actions-and-clipping` cuando la implementación y las verificaciones estén completas.
- Confirmar que la capability `detail-top-app-bar` aparece en `openspec list --specs` tras el archivado.
