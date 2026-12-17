# Design

## Context

Ver `proposal.md` para la motivación. El estado actual reparte el feedback de una operación entre cuatro capas: el repositorio devuelve un `ResultType` que mezcla éxito y error; el ViewModel guarda ese resultado y el nombre de la entidad en el `UiState`; la pantalla convierte el resultado en texto con `toResultWithUiText`; y el `ResultEventBus` de Navigation3 lo entrega a otra pantalla mediante una `ResultKey` elegida a mano. La navegación real y el enrutado del mensaje comparten un parámetro (`previousScreen`) que solo existe por el segundo.

Restricciones relevantes:

- La app usa Navigation3 con `NavDisplay` y un `ResultEventBus` por decorador; las entradas anteriores siguen compuestas durante las transiciones.
- `MainScreen` tiene su propio `Scaffold` con barra de navegación y FAB; las pantallas empujadas se dibujan encima.
- La base de datos es Room y los repositorios ya devuelven un resultado explícito en las mutaciones (no lanzan para los casos de negocio).
- No hay specs previas en el proyecto: esta es la primera capability.

## Goals / Non-Goals

**Goals:**

- Que el mensaje se construya una sola vez, en el punto donde se conocen entidad, acción y resultado.
- Que el destino del mensaje no dependa de claves de pantalla ni de strings como `"profile"`.
- Que un mensaje de éxito emitido justo antes de navegar siga siendo visible en la pantalla de destino.
- Que los errores de operación se muestren siempre, también en los borrados.
- Que el cleanup de fotos dependa del resultado real del guardado.
- Reducir los UiStates y ViewModels: sin campos de mensaje, sin nombres auxiliares y sin resets manuales.

**Non-Goals:**

- No se cambia la estructura de navegación, los DAOs, las entidades de Room ni el sistema de validación.
- No se introduce una librería de eventos, snackbars o estado global.
- No se rediseña la UI de los mensajes; se conserva el snackbar actual.
- No se implementa undo/acción en el snackbar.
- No se añaden traducciones nuevas al español más allá de las que ya existan; los textos nuevos usan el fallback de `values/`.

## Decisions

### 1. `OperationResult<T>` + `OperationError` en lugar de `ResultType`

Los repositorios devuelven `OperationResult<T>`: `Success(value)` o `Failure(error)`. Las mutaciones usan `MutationResult = OperationResult<Unit>`. Los errores son un sealed interface (`AlreadyExists`, `NotFound`, `FileNotFound`, `CannotCreateDirectory`, `Unexpected`). Desaparecen `DatabaseSuccess` y los enums de éxito.

**Por qué:** el éxito de una mutación no necesita un enum: la función llamada ya indica si es insert, edit o delete. Un enum de éxito solo existía para elegir el texto en la UI. Además, `ResultType` permitía combinaciones sin sentido (un repositorio devolviendo `FormatError`).

**Alternativas:** Kotlin `Result<T>` es estándar, pero obliga a modelar los errores de negocio como excepciones o a perder el tipo del error. Mantener `ResultType` perpetúa el acoplamiento entre dominio y mensajes.

### 2. `ValidationError` separado de `OperationError`

`FormatError` se renombra a `ValidationError` y solo lo usan `FormFieldData` y `ViewModelHelper`. No implementa `OperationError`.

**Por qué:** un campo vacío no es un fallo de base de datos ni debe poder viajar por el canal de mensajes de operación. La separación hace que los tipos digan la verdad y evita que un formulario pueda "parecer" un error de persistencia.

### 3. El mensaje se construye en el ViewModel con un mapper de presentación

`OperationMessages` (capa UI) elige el recurso según `EntityType`, `OperationAction` y `OperationError`, y devuelve un `UiMessage` completo con `UiText`. El ViewModel llama a `OperationMessages.success(...)` o `.error(...)` en el mismo bloque donde ejecuta la operación. La pantalla no construye textos ni conoce recursos.

**Por qué:** el ViewModel ya tiene el nombre de la entidad, la acción y el resultado; construir el mensaje allí elimina los parámetros artificiales que hoy viajan por el `UiState` y por los callbacks.

**Alternativas:** que el ViewModel emita un `OperationMessageSpec` semántico y la UI lo traduzca. Es más "puro", pero añade un tipo y una capa de mapeo extra sin beneficio práctico en una app Android con ViewModels de presentación. Mantener la construcción en la pantalla es el problema actual.

### 4. `UiMessageManager` app-wide y `SnackbarHostState` compartido

`UiMessageManager` expone un `SharedFlow<UiMessage>` y se registra en `AppModule`. `NavigationRoot` lo colecciona una sola vez y llama a `SnackbarHostState.showSnackbar`. El estado del snackbar se comparte con `CompositionLocal`; cada `Scaffold` conserva su `OperationSnackBarHost`, que usa el estado compartido por defecto.

**Por qué:** el mensaje es un evento de app, no un resultado de navegación. Un canal único elimina `ResultKeys`, el `ResultEffect` por pantalla y el parámetro `previousScreen`. Al compartir el `SnackbarHostState`, el mensaje sobrevive a la navegación sin tener que elegir un destino.

**Alternativas:**

- Seguir usando `ResultEventBus`: obliga a mantener un registro de claves y a saber qué pantalla está debajo; ya produjo el fallo del mensaje oculto al editar una regla desde detalles.
- Un único host en la raíz: evita duplicados durante transiciones, pero queda por debajo de la barra de navegación de `MainScreen` o exige compensar su altura. Se prefiere conservar el layout actual.
- Pasar el `SnackbarHostState` por constructores: reintroduce el parameter drilling que se quiere eliminar.

### 5. Efectos locales de navegación con `Channel<UiEffect>`

Los ViewModels que deben cerrar la pantalla al terminar (formularios, borrados desde perfil/detalles) exponen un `Flow<UiEffect>` respaldado por un `Channel`. La pantalla lo colecciona en un `LaunchedEffect` y ejecuta `onNavigateBack()`.

**Por qué:** la navegación es local a la pantalla que la origina; no necesita un bus global. Un `Channel` es un evento de un solo consumidor y evita el patrón "estado + reset" que hoy obliga a limpiar `operationResult`.

**Alternativas:** guardar un booleano `saved` en el estado y resetearlo; vuelve a introducir estado transitorio y el riesgo de navegar dos veces.

### 6. `UiText` plano y mensajes por entidad

`UiText(resourceId, args)` se resuelve con `stringResource(resourceId, *args)`. Los mensajes se definen completos por entidad: `player_created`, `player_deleted`, `rule_already_exists`, etc. Desaparecen `argId`/`argString` y los recursos genéricos `player`, `rule`, `registry_*`, `already_exists`, `no_longer_exists`.

**Por qué:** el anidamiento actual (`registry_deleted` + `player` + nombre) obliga a pasar dos argumentos y a resolver dos recursos. Con mensajes completos, el ViewModel solo pasa el nombre y la UI resuelve un único recurso.

**Alternativas:** permitir que un `UiText` sea argumento de otro `UiText` (resolución recursiva). Es más general, pero mantiene la composición que se quiere eliminar y complica el caso común.

### 7. El `ResultEventBus` de Navigation3 se retira del flujo de mensajes

Se eliminan `ResultEffectShow`, `ResultKeys`, `rememberResultEventBusNavEntryDecorator` y `LocalResultEventBus` de las pantallas. El decorador puede reintroducirse si más adelante hace falta devolver datos reales (por ejemplo, un selector de jugador).

**Por qué:** el bus está diseñado para devolver un resultado a una entrada anterior, no para notificaciones globales. Usarlo para mensajes exige claves manuales y acopla el productor a la pantalla destino.

### 8. Se elimina `previousScreen` de la ruta `EditPlayer`

El parámetro solo se usaba para elegir `ResultKeys.PLAYER_PROFILE` o `ResultKeys.MAIN`. Con el canal global desaparece. `navigator.goBack()` ya vuelve a la entrada correcta.

## Risks / Trade-offs

- **Dos hosts compuestos durante una transición** pueden mostrar el mismo snackbar a la vez. Mitigación: el `SnackbarHostState` es único y solo la pantalla visible es perceptible; si se observa el problema, se puede renderizar el host solo cuando el `LifecycleOwner` está `RESUMED`.
- **Mensaje emitido antes de que el colector de la raíz esté activo**: el `SharedFlow` tiene buffer y el colector arranca con la app; las operaciones ocurren después. Mitigación: buffer suficiente y `tryEmit`.
- **Preview sin proveedor del `CompositionLocal`**: usar un estado por defecto en el `CompositionLocal` para que los previews no fallen.
- **Diff mecánico grande**: toca datos, ViewModels, estados, pantallas y navegación. Mitigación: migración por fases (ver abajo), compilando entre fases.
- **Pérdida del bus para futuros resultados de datos**: es deliberada. Si se necesita, se reintroduce con una clave tipada y un caso de uso concreto.
- **Strings nuevos solo en inglés**: el proyecto ya tiene `values-es` incompleto; no empeora el fallback actual.
- **Mensajes de error de archivo desde el selector de fotos**: el diálogo es UI y hoy ignora el error; se reportará por `UiMessageManager`. Es un cambio de comportamiento menor y deseado.

## Migration Plan

1. Añadir los tipos nuevos (`OperationResult`, `OperationError`, `ValidationError`, `UiText`, `UiMessage`, `OperationMessages`, `UiMessageManager`, `UiEffect`) y registrar el manager en `AppModule`. La app sigue compilando porque todavía no se usa.
2. Migrar repositorios, fakes y `AppFileManager` a `OperationResult`/`MutationResult`.
3. Migrar ViewModels y UiStates: mensajes al manager, `UiEffect` para navegación, eliminación de campos y resets.
4. Migrar pantallas y navegación: hosts con estado compartido, eliminación de `onOperationSuccess`/`onOperationResult`, `ResultEffectShow` y `ResultKeys`, retirada de `previousScreen`.
5. Eliminar los tipos y archivos viejos.
6. Compilar (`./gradlew :app:assembleDebug` o `compileDebugKotlin`) y validar los flujos manualmente: crear/editar/borrar jugador desde lista y perfil; crear/editar/borrar regla desde lista y detalles; duplicados; error de foto; rotación; previews.

No hay despliegue ni migración de datos: el cambio es de código de presentación y tipos internos.
