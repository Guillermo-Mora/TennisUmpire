# Design

## Context

Estado actual relevante (ver `proposal.md` para la motivación y el coste medido):

- `UserPreferencesRepository` expone `userUserPreferencesFlow` como `Flow` frío y
  `getUserSettingsValue()` como función `suspend`.
- `SettingsViewModel` hace `stateIn(viewModelScope, WhileSubscribed(5000), initialValue =
  SettingsUiState())`; `SettingsUiState()` contiene `LoadingUserPreferences`.
- Hay tres instancias de `SettingsViewModel` y tres recolecciones de `dataStore.data`: la de la
  Activity (usada por `MainActivity` y reutilizada por `NavigationRoot`), la del `NavEntry` de
  Ajustes y la del `NavEntry` de onboarding.
- `NavigationRoot` ejecuta `runBlocking { getUserSettingsValue() }` en el cuerpo de la composición
  y usa el resultado para `rememberNavigationState(startRoute = ...)`.
- `MainActivity` lee `uiState.theme` para `TennisUmpireTheme`.
- `rememberNavigationState` usa `rememberSerializable` con `startRoute` como clave, así que la
  ruta debe estar decidida en la primera composición (restauración tras muerte de proceso incluida).
- `EditOrNewPlayerViewModel` lee `getUserSettingsValue()` en `init`, dentro de `viewModelScope`
  (no bloquea el hilo principal).

## Goals / Non-Goals

**Goals:**

- Una sola fuente observable de preferencias para toda la app, compartida entre Activity, Ajustes,
  onboarding y cualquier consumidor futuro.
- Que la primera composición de cada pantalla ya tenga el valor guardado.
- Eliminar el bloqueo del hilo principal en composición manteniendo la misma pantalla inicial, el
  mismo tema y la misma restauración tras muerte de proceso.

**Non-Goals:**

- No se optimiza la composición en sí (remember de opciones, `entryProvider`, decoradores,
  `TextField` de solo lectura); el coste de la primera composición del formulario sigue igual.
- No se reestructura `Scaffold`/SubcomposeLayout.
- No se cachea `dynamicLightColorScheme`; no está en el camino crítico de este change.
- No se cambia el formato de datos ni el esquema de la base de datos.

## Decisions

### D1. Gate de arranque con `core-splashscreen` en vez de leer una vez en `onCreate`

Se mantiene el splash del sistema hasta que el `StateFlow` de preferencias tiene un valor, y solo
entonces se compone el árbol. Es la única opción que conserva el comportamiento observable exacto
(el icono del splash permanece hasta que hay contenido) sin bloquear el hilo. Alternativas
consideradas:

- `runBlocking` una sola vez en `onCreate` antes de `setContent`: mínimo diff, visualmente
  idéntico, pero sigue bloqueando el hilo principal (5–10 ms medidos) y no elimina por sí solo la
  doble composición.
- Frame vacío con el `windowBackground`: cero dependencias, pero en Android 12+ el splash del
  sistema desaparece unos milisegundos antes del contenido.

### D2. El `stateIn` vive en el repositorio, no en el ViewModel

`UserPreferencesRepository` pasa a exponer
`preferences: StateFlow<UserPreferences> = dataStore.data.map { ... }.stateIn(appScope,
SharingStarted.Eagerly, LoadingUserPreferences)`, con un `CoroutineScope` de aplicación provisto
por Hilt (`@ApplicationScope`). Un ViewModel está acotado a una pantalla y se destruye al hacer
pop; las preferencias son estado de aplicación, y poner ahí el `stateIn` es lo que crea la ventana
de `Loading` en cada visita. Alternativas consideradas:

- Reutilizar el ViewModel de la Activity para todo: acopla las pantallas al ciclo de vida de la
  Activity y deja el `Loading` inicial como estado normal.
- Mantener un `StateFlow` por ViewModel: es el problema actual.

Se usa `Eagerly` y no `WhileSubscribed` para que el valor esté cargado antes de que exista ninguna
pantalla; `stateIn` no vuelve al valor inicial, pero `WhileSubscribed` deja una ventana en el
arranque en frío.

### D3. `SettingsUiState` y las pantallas consumen `LoadedUserPreferences`

`SettingsUiState.preferences` pasa a `UserPreferences.LoadedUserPreferences` y desaparece el
`?: null` de `value {}` en las pantallas. `LoadingUserPreferences` se queda en el sealed class,
pero solo lo usa el gate de arranque. Además de quitar caminos nulos, el estado se vuelve estable
para el compilador de Compose (`LoadedUserPreferences` es un data class de enums y booleanos), lo
que permite que las pantallas se salten recomposiciones por igualdad.

### D4. `NavigationRoot` recibe la decisión, no la calcula

`NavigationRoot` pierde el parámetro `preferencesDataStoreViewModel` y el `runBlocking`, y recibe
`startOnboarding: Boolean` (o el valor cargado). `rememberNavigationState` se mantiene igual, de
modo que la restauración tras muerte de proceso y rotación no cambia: la ruta se decide una vez por
proceso, antes de la primera composición.

### D5. Los ViewModels de pantalla se quedan, solo para eventos

`SettingsViewModel` conserva `onEvent` y los `viewModelScope.launch` de escritura; su `uiState` se
deriva del `StateFlow` del repositorio con el valor actual como `initialValue`, sin volver a
recolectar el almacenamiento. `EditOrNewPlayerViewModel` sigue usando `getUserSettingsValue()`
(reimplementada sobre el `StateFlow`), que es una llamada `suspend` fuera del hilo principal.

### D6. La lógica de ruta inicial se extrae a una función pura

La decisión "onboarding vs principal" sale a una función pura (`startRouteFor(preferences)` o
similar) para poder cubrirla con un test L1, sin depender de Compose ni de Android.

## Risks / Trade-offs

- **Cambia el tema de la Activity (splash)** → se define un tema `Theme.TennisUmpire.Starting`
  con `postSplashScreenTheme`; verificar en dispositivo que no hay salto visual ni fondo blanco.
- **El repositorio pasa a necesitar un `CoroutineScope`** → afecta a las cinco construcciones
  directas en tests; se actualizan con `TestScope` y se añade un test de que el `StateFlow` emite
  el valor cargado sin colector de pantalla.
- **`Eagerly` en tests puede quedarse emitiendo** → usar el scope del `runTest` y cancelarlo al
  final; el `MainDispatcherRule` ya está configurado.
- **Fallo de lectura de DataStore** → con el gate se puede caer a valores por defecto y arrancar;
  es un cambio deliberado solo en la ruta de error (hoy reventaría en composición).
- **La primera composición del formulario sigue costando lo mismo** → el presupuesto de
  rendimiento de este change es eliminar la segunda pasada y el bloqueo, no reducir la primera;
  eso lo cubren los baseline profiles.

## Migration Plan

1. Repositorio y scope (sin cambios de datos).
2. Tipos de estado y pantallas.
3. Gate de arranque y `NavigationRoot`.
4. Verificación en dispositivo con los dos estados de onboarding y medición de la traza.

Rollback: revertir el change; no hay migración de datos ni formato persistido, y el splash se
retira volviendo al tema anterior.

## Open Questions

Ninguna que cambie el alcance: el splash, el tipo `LoadedUserPreferences` y la propiedad del
`StateFlow` en el repositorio quedan decididos aquí.
