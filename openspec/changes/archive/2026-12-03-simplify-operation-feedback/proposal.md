# Proposal

## Why

La app ya comunica el resultado de las operaciones, pero lo hace repartiendo responsabilidades entre el repositorio, el ViewModel, la pantalla y el `ResultEventBus` de Navigation3. El mensaje se construye tarde, en la pantalla, con parámetros que el ViewModel tuvo que guardar antes (`ruleName`, `playerOperationAbbreviatedName`) y con una clave de destino elegida a mano (`ResultKeys`). Eso produce duplicación en seis pantallas, acoplamiento a strings mágicos como `previousScreen == "profile"` y varios fallos reales: errores de borrado que no se muestran, mensajes de éxito que quedan ocultos bajo otra pantalla y una foto que se borra aunque el guardado falle.

El refactor es necesario ahora porque cada nueva pantalla CRUD va a repetir el mismo cableado. Consolidar el feedback de operaciones en un único canal app-wide reduce el código, elimina parámetros artificiales y corrige los fallos sin cambiar la navegación ni el modelo de datos.

## What Changes

- **BREAKING (interno)**: sustituir `ResultType`/`SuccessResult`/`ErrorResult` por `OperationResult<T>` + `OperationError`. Los repositorios pasan a devolver `MutationResult` (`OperationResult<Unit>`) y desaparecen los enums de éxito (`DatabaseSuccess`), porque la operación ya expresa si es creación, edición o borrado.
- Separar los errores de validación de los errores de operación: `FormatError` pasa a `ValidationError` y solo lo usan los formularios.
- Simplificar `UiText` a `resourceId + args` (sin `argId`/`argString` anidados) y añadir `UiMessage` con tipo (`SUCCESS`/`ERROR`/`INFO`).
- Construir el mensaje completo en el ViewModel, donde se conoce la entidad, la acción y el resultado, mediante un mapper central `OperationMessages`.
- Introducir `UiMessageManager`, un canal app-wide de mensajes, recogido una sola vez en `NavigationRoot`. El `SnackbarHostState` pasa a ser compartido vía `CompositionLocal`, y cada `Scaffold` conserva su host.
- Eliminar `ResultEffectShow` y `ResultKeys` del flujo de mensajes. El `ResultEventBus` de Navigation3 deja de usarse para notificaciones (se mantiene disponible si más adelante hace falta devolver datos reales entre pantallas).
- Sustituir el `LaunchedEffect` de mensajes por un `Channel<UiEffect>` local para la navegación (`NavigateBack`).
- Quitar de los UiStates los campos `operationResult` / `messageResult` y los nombres auxiliares; quitar `resetOperationResult` / `resetMessageResult`.
- Quitar el parámetro `previousScreen` de `NavRoutesRoot.EditPlayer` y de todas sus llamadas: ya no hay que elegir a qué pantalla enviar el mensaje.
- Corregir los fallos detectados: cleanup de la foto según `OperationResult.Failure`, feedback también en borrados fallidos y mensaje visible al editar una regla desde detalles.
- Dejar de ignorar silenciosamente los errores del file manager en `AddPhotoAlertDialog` (se reportan por el mismo canal).

## Capabilities

### New Capabilities

- `operation-feedback`: define cómo se construyen, emiten y muestran los mensajes de resultado de operaciones (éxito y error), incluyendo el contexto de la entidad, la supervivencia a la navegación, la no repetición de eventos y la separación entre errores de operación y errores de validación de formulario.

### Modified Capabilities

- Ninguna. El proyecto no tiene specs existentes; este cambio introduce la primera capability.

## Impact

- **Dominio y datos**: `OperationResult`, `OperationError`, `ValidationError`, `PlayerRepository`, `RuleRepository`, sus implementaciones y fakes, `AppFileManager`.
- **Presentación**: nuevos `UiText`, `UiMessage`, `UiMessageManager`, `OperationMessages`, `ValidationMessages`, `UiEffect`; adaptación de `OperationSnackBarHost`; eliminación de `ResultEffectShow` y `ResultKeys`.
- **ViewModels y estados**: `PlayersViewModel`, `RulesViewModel`, `PlayerProfileViewModel`, `RuleDetailsViewModel`, `EditOrNewPlayerViewModel`, `EditOrNewRuleViewModel` y sus UiStates.
- **Pantallas y navegación**: `NavigationRoot`, `MainScreen`, pantallas de listas, perfil, detalles, formularios compartidos y wrappers de new/edit; `NavRoutesRoot`.
- **Inyección de dependencias**: `AppModule` registra `UiMessageManager`.
- **Sin cambios** en DAOs, entidades de Room, estructura de navegación ni reglas de validación.
- **Strings**: nuevos mensajes por entidad en `values/strings.xml`; se retiran los recursos genéricos `player`, `rule`, `registry_*`, `already_exists`, `no_longer_exists`.
