# Design

## Context

Ver `proposal.md` — Why. El estado actual que condiciona el diseño:

- `EditOrNewPlayerScreen` usa `LazyColumn` con un `item` por campo y un `LaunchedEffect` que llama a `lazyListState.animateScrollToItem(index = uiState.scrollToErrorSection, scrollOffset = -50)`.
- `EditOrNewPlayerViewModel.validateForm()` pasa a `ViewModelHelper.validateForm` una lista posicional en la que cada campo validado ocupa una posición y cada campo sin validación se representa con `null`. El helper valida todos los campos, guarda la primera posición con error y la publica en `scrollToErrorSection`.
- `EditOrNewRuleScreen` ya usa `Column` + `verticalScroll`, un `BringIntoViewRequester` por campo validado y `Modifier.bringIntoViewRequester(...)` en el campo. Su botón llama a `validateForm()`, recibe un `RequestableFieldsIDs?` y lanza `bringIntoView()` sobre el requester correspondiente.
- `EditOrNewRuleViewModel.validateForm()` valida en orden, retorna el primer `RequestableFieldsIDs` inválido y solo lanza el guardado cuando no hay errores.
- Los campos validados del jugador son nombre y apellidos (obligatorios, no en blanco), altura y peso (opcionales, numéricos y mayores que cero). La fecha, el país, el género, la mano dominante y el revés no tienen validación de envío.

## Goals / Non-Goals

**Goals:**

- Eliminar la dependencia entre la validación y el orden/índice de los ítems visuales.
- Reutilizar el patrón exacto de `edit_or_new_rule`: `RequestableFieldsIDs`, `validateForm(): RequestableFieldsIDs?` y `BringIntoViewRequester`.
- Conservar las reglas de validación, el guardado de foto, los mensajes de operación y la navegación de vuelta.
- Dejar el ViewModel de jugador con una lectura lineal: validar, identificar el primer error y guardar.

**Non-Goals:**

- Añadir validaciones nuevas (fecha de nacimiento, país, género, etc.).
- Cambiar el formulario de reglas o extraer un framework de formularios genérico.
- Cambiar el diseño visual, los recursos de cadena, la navegación o el modelo de datos.
- Reemplazar `UiStateHolder` ni el mecanismo de efectos.

## Decisions

### 1. Sustituir `LazyColumn` por `Column` + `verticalScroll`

El formulario de jugador pasa a tener una `Column` desplazable como la de reglas. `BringIntoViewRequester` solo puede actuar sobre un nodo que está compuesto; en un `LazyColumn`, los ítems fuera de la ventana se eliminan y el requester de un campo no visible no existe. Mantener el lazy list obligaría a seguir calculando índices o a forzar la composición de todos los ítems, que es peor que usar una `Column`.

Alternativas consideradas:

- **Mantener `LazyColumn` y mapear el `RequestableFieldsIDs` a un índice**: se descarta porque reproduce exactamente el acoplamiento que este cambio elimina.
- **Meter todos los campos en un único `item` de la `LazyColumn`**: se descarta porque conserva la lista sin aprovechar su laziness y añade una estructura engañosa.
- **Usar `LazyListState` con una clave por campo**: sigue dependiendo de la lista y no resuelve los ítems no compuestos.

Con una `Column`, todos los campos existen en el árbol de composición y cada requester puede desplazar su campo con independencia de dónde esté el usuario.

### 2. Enum `RequestableFieldsIDs` propio del formulario de jugador

Se crea `RequestableFieldsIDs.kt` en el paquete `edit_or_new_player` con `FIRST_NAME`, `LAST_NAME`, `HEIGHT` y `WEIGHT`, siguiendo el archivo homónimo de `edit_or_new_rule`. La pantalla traduce cada valor a su requester con un `when`; el ViewModel nunca conoce requesters ni posiciones.

Alternativas consideradas:

- **Reutilizar el enum de reglas**: no representa los campos del jugador y obligaría a añadir valores ajenos al formulario de reglas.
- **Un enum compartido para todos los formularios**: cada formulario tiene campos distintos; un enum común crecería sin límite y perdería la relación con su pantalla.
- **Devolver un `Int` de posición**: es el problema actual disfrazado.

### 3. Réplica del patrón de validación de reglas

`validateForm()` queda así: valida el nombre, los apellidos, la altura y el peso en orden; en cuanto una validación devuelve `true`, retorna el `RequestableFieldsIDs` correspondiente; si todas pasan, lanza el guardado en `viewModelScope` y retorna `null`. Las validaciones individuales siguen usando `ViewModelHelper.isFieldError` y `validationDebounce`.

Consecuencia asumida: en un envío con varios errores solo se marca y se muestra el primer campo inválido. Los demás aparecen cuando el usuario corrige el primero o cuando la validación diferida de cada campo se ejecuta. Es el comportamiento que ya tiene el formulario de reglas y el que el usuario ha pedido replicar; evita validar y pintar errores de campos que ni siquiera se van a mostrar.

Alternativa considerada: validar todos los campos y recordar el primero. Se descarta porque añade estado y condicionales que el patrón de referencia no tiene, y porque el usuario pidió explícitamente la implementación de `EditOrNewRuleViewModel`.

### 4. Extraer el guardado a una función privada

El bloque de guardado que hoy vive dentro del callback `onNoErrors` se mueve a una función privada del ViewModel (por ejemplo, `savePlayer()`), invocada desde `validateForm()` cuando no hay errores. Así `validateForm()` se limita a validar y despachar, y el guardado conserva sin cambios la persistencia de la foto, el borrado de la foto antigua, el alta/edición en el repositorio y los mensajes de operación.

Alternativa considerada: mantener el bloque inline dentro de `validateForm()`. Se descarta porque vuelve a mezclar dos responsabilidades y hace más difícil revisar la validación.

### 5. Retirar la maquinaria de scroll posicional y el helper sin uso

Se eliminan de `EditOrNewPlayerUiState` el campo `scrollToErrorSection` y del ViewModel `resetScrollToError()`. También se eliminan de la pantalla `rememberLazyListState`, el `LaunchedEffect` de scroll y los imports asociados. `ValidatableForm` y `ViewModelHelper.validateForm` se retiran solo si una búsqueda en todo el proyecto confirma que no tienen más usos; hoy el único uso es el formulario de jugador. `ViewModelHelper.isFieldError` y `validationDebounce` se mantienen porque los siguen usando las validaciones individuales y el formulario de reglas.

Alternativa considerada: dejar el helper y la interfaz como deuda. Se descarta porque son justamente la abstracción que hacía enrevesada la validación y quedarían como código muerto que invita a reutilizar el patrón posicional.

### 6. Cableado de requesters en la pantalla

Se crea un `BringIntoViewRequester` por campo validado con `remember { BringIntoViewRequester() }` y se adjunta al `FormTextField` mediante el parámetro `modifier` que ya acepta el componente. El botón usa `rememberCoroutineScope()` y un `when` sobre el resultado:

- `FIRST_NAME` → `firstNameRequester.bringIntoView()`
- `LAST_NAME` → `lastNameRequester.bringIntoView()`
- `HEIGHT` → `heightRequester.bringIntoView()`
- `WEIGHT` → `weightRequester.bringIntoView()`
- `null` → no se desplaza nada; el guardado ya está en marcha

La estructura es idéntica a `EditOrNewRuleScreen`, incluida la llamada a `validateForm()` dentro del `onClick` del botón.

## Risks / Trade-offs

- **Los campos posteriores al primer error no se marcan en el mismo envío** → es el comportamiento del formulario de reglas; la validación diferida sigue mostrando cada error al escribir. Se documenta en el spec y se acepta como consistencia entre formularios.
- **Volver a introducir un `LazyColumn` rompería el requester de campos no compuestos** → dejar el formulario en `Column` y añadir una nota en las tareas/validación para no revertirlo sin cambiar el mecanismo.
- **El `bringIntoView()` puede ejecutarse con el teclado abierto y cambiar el área visible** → se usa el mismo `imePadding()` y el mismo orden de llamada que en reglas; se verifica manualmente con teclado abierto.
- **Retirar `ValidatableForm` o `ViewModelHelper.validateForm` podría afectar a código no detectado por búsquedas de texto** → la tarea de retirada exige compilar después y confirma con `grep` que no quedan usos; si aparece alguno, se conserva el helper.
- **El guardado se lanza en una corrutina y la pantalla no debe navegar antes de que termine** → se mantiene el flujo actual: el ViewModel emite `UiEffect.NavigateBack` solo tras un `OperationResult.Success`.

## Migration Plan

No hay migración de datos ni cambios de esquema. El cambio se despliega en un único PR; para revertirlo basta con restaurar los archivos de pantalla, ViewModel y UiState y volver a introducir el helper posicional si hiciera falta. La verificación se hace con compilación, ejecución de tests existentes y prueba manual de crear/editar jugador con errores visibles y fuera de la ventana.

## Open Questions

Ninguna.
