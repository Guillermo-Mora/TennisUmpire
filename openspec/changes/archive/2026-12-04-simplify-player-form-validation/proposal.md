# Proposal

## Why

El formulario de jugador navega al campo erróneo con `LazyColumn.animateScrollToItem` y una lista de posiciones pasada a `ViewModelHelper.validateForm` (`null` para los campos sin validación). Esa solución acopla la validación al orden visual de los ítems, obliga a mantener índices a mano y se rompe en cuanto se añade, quita o reordena un campo. Además, `EditOrNewPlayerViewModel` mezcla la validación con el guardado dentro de un helper genérico, mientras `EditOrNewRuleViewModel` ya resuelve lo mismo de forma directa: valida en orden, devuelve el primer campo inválido y la pantalla lo trae a la vista con `BringIntoViewRequester`.

El cambio alinea el formulario de jugador con el patrón ya probado en el de reglas, elimina el índice posicional y deja la validación y el guardado más fáciles de leer y mantener.

## What Changes

- Sustituir en `EditOrNewPlayerScreen` el `LazyColumn` con ítems y el `LaunchedEffect` sobre `scrollToErrorSection` por una `Column` con `verticalScroll`, igual que `EditOrNewRuleScreen`.
- Añadir un `RequestableFieldsIDs` propio de `edit_or_new_player` con los campos validados: nombre, apellidos, altura y peso.
- Crear un `BringIntoViewRequester` por campo validado y adjuntarlo al campo mediante `Modifier.bringIntoViewRequester(...)`.
- Cambiar el botón de guardado para que llame a `validateForm()`, reciba el primer campo inválido y lance `bringIntoView()` sobre el requester correspondiente.
- Reescribir `EditOrNewPlayerViewModel.validateForm()` con el patrón de `EditOrNewRuleViewModel`: validaciones secuenciales que devuelven `Boolean`, retorno temprano con el primer `RequestableFieldsIDs` inválido y guardado solo cuando no hay errores.
- Mantener las reglas de validación actuales: nombre y apellidos obligatorios; altura y peso opcionales pero numéricos y mayores que cero. La fecha, el país, el género, la mano dominante y el revés siguen sin validación de envío.
- Eliminar del UiState de jugador `scrollToErrorSection`, su `resetScrollToError()` y el uso de `ValidatableForm`/`ViewModelHelper.validateForm` en este formulario.
- Retirar el helper `ViewModelHelper.validateForm` y la interfaz `ValidatableForm` si quedan sin usos tras el cambio (hoy solo los usa el formulario de jugador).
- No cambiar el formulario de reglas: se usa únicamente como referencia del patrón a replicar.

Fuera de alcance: nuevas reglas de validación, validación de fecha de nacimiento, cambios en el guardado de foto o en los mensajes de operación, y rediseño visual del formulario.

## Capabilities

### New Capabilities

- `form-validation`: define cómo un formulario valida sus campos al enviarse, qué campo se marca como primer error y cómo la pantalla trae ese campo a la vista sin depender de índices de una lista.

### Modified Capabilities

- Ninguna. `ui-text-resources`, `operation-feedback` y `detail-top-app-bar` no cambian sus requisitos.

## Impact

- **Pantalla**: `app/src/main/java/com/guimor/tennisumpire/ui/screen/shared_screen/edit_or_new_player/EditOrNewPlayerScreen.kt`.
- **ViewModel y estado**: `EditOrNewPlayerViewModel.kt` y `EditOrNewPlayerUiState.kt`.
- **Nuevo archivo**: `RequestableFieldsIDs.kt` en el paquete `edit_or_new_player`, siguiendo el existente en `edit_or_new_rule`.
- **Helpers compartidos**: posible retirada de `view_model/ValidatableForm.kt` y de `ViewModelHelper.validateForm` si quedan sin uso; `ViewModelHelper.isFieldError` y `validationDebounce` se mantienen.
- **Sin cambios** en DAOs, entidades de Room, repositorios, navegación, recursos de cadena ni en el formulario de reglas.
- **Verificación**: compilación de la app y revisión manual del flujo de crear/editar jugador con errores dentro y fuera de la ventana visible.
