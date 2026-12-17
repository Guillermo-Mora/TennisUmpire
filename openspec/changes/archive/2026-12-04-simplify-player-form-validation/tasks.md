# Tasks

## 1. Modelo de validación del jugador

- [x] 1.1 Crear `app/src/main/java/com/guimor/tennisumpire/ui/screen/shared_screen/edit_or_new_player/RequestableFieldsIDs.kt` con `FIRST_NAME`, `LAST_NAME`, `HEIGHT` y `WEIGHT`, siguiendo el enum de `edit_or_new_rule`; verificar con `./gradlew :app:compileDebugKotlin` que el archivo compila y que no colisiona con el enum de reglas.
- [x] 1.2 Reescribir `EditOrNewPlayerViewModel.validateForm()` con el patrón secuencial de `EditOrNewRuleViewModel`: devolver `RequestableFieldsIDs?`, retornar el primer campo inválido y lanzar el guardado solo cuando todas las validaciones pasan; verificar con `./gradlew :app:compileDebugKotlin` y comprobar que ya no se llama a `ViewModelHelper.validateForm`.
- [x] 1.3 Extraer el bloque de guardado (foto, alta/edición, borrado de foto antigua, mensajes y `UiEffect.NavigateBack`) a una función privada del ViewModel e invocarla desde `validateForm()`; verificar que el flujo de éxito y de fallo conserva el mismo comportamiento leyendo la función resultante y compilando.
- [x] 1.4 Quitar `scrollToErrorSection` de `EditOrNewPlayerUiState` y `resetScrollToError()` del ViewModel; verificar con `grep -rn "scrollToErrorSection\|resetScrollToError" app/src/main/java` que no quedan usos y que `./gradlew :app:compileDebugKotlin` pasa.
- [x] 1.5 Buscar usos de `ValidatableForm` y `ViewModelHelper.validateForm` con `grep -rn` en todo el proyecto; si solo los usaba el formulario de jugador, eliminar la interfaz y el método, y verificar con `./gradlew :app:compileDebugKotlin` que no quedan referencias. Si aparece otro uso, conservarlos y anotarlo.

## 2. Pantalla de jugador con BringIntoViewRequester

- [x] 2.1 Sustituir el `LazyColumn` de `EditOrNewPlayerScreen` por una `Column` con `verticalScroll(rememberScrollState())` y `imePadding()`, conservando el orden y los espaciados actuales de foto, campos y botón; verificar con `./gradlew :app:compileDebugKotlin` y una preview/ejecución de la pantalla.
- [x] 2.2 Eliminar de la pantalla `rememberLazyListState`, el `LaunchedEffect` de `scrollToErrorSection` y los imports de `LazyColumn`/`LazyListState`; verificar con `grep -n "LazyColumn\|rememberLazyListState\|scrollToErrorSection" EditOrNewPlayerScreen.kt` que no quedan restos y que compila.
- [x] 2.3 Crear un `BringIntoViewRequester` por campo validado (`firstNameRequester`, `lastNameRequester`, `heightRequester`, `weightRequester`) con `remember { BringIntoViewRequester() }` y adjuntarlo a los `FormTextField` de nombre, apellidos, altura y peso mediante `Modifier.bringIntoViewRequester(...)`; verificar que los cuatro campos conservan su comportamiento de edición y que compila.
- [x] 2.4 Cambiar el `onClick` del botón para llamar a `validateForm()`, usar `rememberCoroutineScope()` y hacer `bringIntoView()` sobre el requester que corresponda al `RequestableFieldsIDs` devuelto; verificar que `null` no desplaza y que el `when` cubre los cuatro valores del enum.
- [x] 2.5 Revisar los imports de la pantalla y confirmar que solo quedan los de `Column`, `verticalScroll`, `rememberScrollState`, `BringIntoViewRequester`, `bringIntoViewRequester`, `remember` y `rememberCoroutineScope`; verificar con `./gradlew :app:compileDebugKotlin`.

## 3. Verificación funcional

- [x] 3.1 Ejecutar `./gradlew :app:assembleDebug` y `./gradlew :app:testDebugUnitTest`; confirmar que la app compila y que los tests existentes pasan.
- [x] 3.2 Crear un jugador con el nombre vacío estando al final del formulario: confirmar que se marca el error del nombre, que la pantalla sube hasta él y que no se guarda ningún jugador.
- [x] 3.3 Crear un jugador con altura no numérica y con peso igual o menor que cero: confirmar que el primer campo inválido se marca, que la pantalla se desplaza hasta él y que no se guarda.
- [x] 3.4 Crear un jugador con nombre, apellidos, altura y peso válidos: confirmar que se guarda, que se muestra el mensaje de creado y que se vuelve atrás sin desplazamientos por validación.
- [x] 3.5 Editar un jugador existente, borrar el nombre y guardar: confirmar que el error aparece y que la pantalla se desplaza al campo; después corregirlo y confirmar que la edición se guarda con la foto y los mensajes actuales.
- [x] 3.6 Repetir la comprobación de desplazamiento con el teclado abierto para confirmar que `imePadding()` y `bringIntoView()` no dejan el campo tapado.
- [x] 3.7 Ejecutar `openspec validate simplify-player-form-validation --strict` y confirmar que el cambio y sus artefactos son válidos.

## Workflow follow-up

- Archivar el cambio cuando la implementación y la verificación estén completas y el proyecto lo requiera.
