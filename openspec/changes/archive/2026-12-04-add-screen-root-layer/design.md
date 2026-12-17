# Design

## Context

Ver `proposal.md` para la motivación. El estado actual relevante:

- `Settings` y `onboarding/settings` ya usan `Root` + `Screen`, pero la `Screen` recibe `onEvent`.
- El resto de pantallas con ViewModel resuelven la factory, colectan estado, colectan efectos y montan UI en la propia `Screen`.
- Los VMs viven en el `ViewModelStore` de cada entry (`rememberViewModelStoreNavEntryDecorator`), así que un `Root` que crea el VM dentro de la entry conserva el ciclo de vida actual.
- `NavigationRoot` es el router de la app, no el `Root` de una pantalla; se mantiene con ese nombre.
- El snackbar de operaciones es global (`LocalSnackbarHostState` en `NavigationRoot`) para sobrevivir a la navegación.
- `Players` y `Rules` usan Paging; `Main` y `PlayerProfile` contienen su propio `NavDisplay`.
- `OnBoardingUiState` guarda un `PagerState` y la `Screen` anima el pager con un `rememberCoroutineScope`.

## Goals / Non-Goals

**Goals:**

- Un único contrato `Root`/`Screen` en todas las pantallas con ViewModel.
- Las entries de navegación dejan de crear VMs y quedan como routers.
- Estado y efectos centralizados en el `Root`; `Screen` sin colectas ni creación de VMs.
- Comportamiento observable idéntico al actual.

**Non-Goals:**

- Cambiar el diseño visual, la navegación entre pantallas o la lógica de dominio.
- Introducir inyección de dependencias nueva (Hilt, Koin, etc.).
- Reescribir `NavigationRoot` como router de datos o tocar `MainViewModel` más allá de recibirlo desde `MainRoot`.
- Dar `Root` a pantallas que hoy no tienen nada que gestionar.

## Decisions

### 1. Frontera `Root` / `Screen`

```
ROOT
  - viewModel = viewModel(factory = ...)          // factory con args si aplica
  - uiState by collectAsStateWithLifecycle()
  - LaunchedEffect { viewModel.effects.collect { ... } }
  - BackHandler { onNavigateBack() }
  - remember { scrollBehavior / snackbar / scope }
  - cablea lambdas de navegación
  - pasa: uiState (valor) + viewModel (acciones) + nav lambdas

SCREEN
  - no crea VM
  - no colecta flows
  - no colecta efectos
  - conserva estado puramente visual (requesters, diálogos, opciones derivadas)
```

- El `uiState` viaja **por valor** desde el `Root`.
- El `viewModel` viaja **como referencia** solo para disparar acciones.
- En la frontera de la `Screen` desaparece `onEvent`; los componentes reutilizables (`PreferencesForm`, `TextEmptyListAction`, etc.) mantienen sus propias lambdas.

**Alternativas consideradas:**

- *`Screen` colecta `uiState` del VM*: deja el `Root` casi vacío y rompe la idea de que el `Root` gestiona el estado. Descartada.
- *Mantener `onEvent` como lambda*: obliga a envolver cada acción del VM y añade ceremonia que el proyecto no necesita ahora. Descartada por decisión del usuario.

### 2. La navegación estructural se queda en la `Screen` contenedora

`MainScreen` y `PlayerProfileScreen` conservan `NavigationState`, `Navigator`, `NavDisplay`, `scrollBehavior`s y el grafo de tabs. El `Root` solo aporta ViewModel, `uiState` y efectos.

Motivo: mover el grafo al `Root` infla el `Root`, obliga a pre-construir el grafo para poder renderizar y mezcla estructura de UI con estado de datos. Además, el `scrollBehavior` de `Main` lo comparte el top bar del contenedor con el contenido de cada tab, así que su dueño natural es el contenedor.

**Alternativa considerada:** `Root` dueño de todo lo no visual, incluida la navegación. Descartada por el coste y por no aportar valor al patrón.

### 3. Paging se colecta en el `Root`

`PlayersRoot` y `RulesRoot` llaman a `collectAsLazyPagingItems()` y pasan `LazyPagingItems<Player>` / `LazyPagingItems<Rule>` a sus `Screen`. Consecuencia: los previews de esas listas se mueven al `Root` (con VM y repositorio fake), porque construir `LazyPagingItems` a mano en un preview es incómodo.

### 4. Snackbar global

Se mantiene un único `SnackbarHostState` en `NavigationRoot` para que los `OperationMessages` sobrevivan a la navegación. Cada `Root` lee `LocalSnackbarHostState.current` y lo pasa a su `Screen`, de modo que la `Screen` no toca `CompositionLocal`s. Se elimina el snackbar local de `SettingsRoot`, que hoy no recibe mensajes de operación.

### 5. `collectAsStateWithLifecycle` en todos los `Root`

Estandariza la colecta y evita trabajo en segundo plano con la pantalla parada. Sustituye los `collectAsState()` actuales de `PlayerProfile`, `RuleDetails` y las shared screens.

### 6. `OnBoarding` mueve la paginación al ViewModel

`OnBoardingViewModel` gana `nextPage()`, `previousPage()` y `goToPage(index)`, que animan el `PagerState` desde `viewModelScope`. Así el `Root` puede gestionar el `BackHandler` sin un `CoroutineScope` en la UI y la `Screen` solo invoca al VM. Es el único ViewModel cuyo contrato cambia.

### 7. Wrappers new/edit como `Root`s

`NewPlayerRoot` y `EditPlayerRoot` (igual para rules) resuelven su factory (`EditPlayerRoot` con `playerUid`), colectan `uiState` y efectos, y llaman a la `EditOrNewPlayerScreen` / `EditOrNewRuleScreen` compartida, que queda pura. Los archivos `NewPlayerScreen`/`EditPlayerScreen` actuales se convierten en sus `Root`s; no se mantienen dos capas.

### 8. Pantallas sin ViewModel

- `Results` → `ResultsRoot` mínimo (`BackHandler` + pasar `scrollBehavior`).
- `Matches`, `NewMatch`, `NewResult` → sin `Root` hasta que tengan ViewModel o efectos.

### 9. Nomenclatura y ubicación

- `<Pantalla>Root` en el mismo paquete que su `Screen`, archivo `XRoot.kt`.
- `NavigationRoot` se mantiene como router de la app; no se renombra para no colisionar conceptualmente con los `Root` de pantalla.
- Se conserva la estructura actual de paquetes (`screen/<pantalla>`). Reorganizar carpetas es un trabajo posterior y queda fuera de este cambio.

## Risks / Trade-offs

- **`LazyPagingItems` en previews** → mover los previews de listas al `Root`, que puede construir un VM fake con repositorio fake.
- **Duplicación entre `NewPlayerRoot` y `EditPlayerRoot`** → aceptada: son raíces pequeñas y explícitas; se puede extraer una raíz parametrizada más adelante si molesta.
- **La `Screen` deja de ser previewable sin VM** → los previews existentes ya construyen VMs fake; se mantiene esa práctica y se apoya en `FakePlayerRepository`/`FakeRuleRepository`.
- **Regresión de comportamiento durante la migración** → migrar pantalla a pantalla y verificar que el comportamiento actual (top bar de detalle, validación, feedback de operaciones y textos) se mantiene.
- **Cambio de contrato de `OnBoardingViewModel`** → limitado a tres métodos de paginación; no toca datos ni persistencia.
- **Snackbar global único** → si en el futuro una pantalla necesita un snackbar independiente, se evaluará entonces; hoy no hay ese caso.

## Migration Plan

1. Ajustar las dos pantallas que ya tienen `Root` (`Settings`, `onboarding/settings`) para que la `Screen` reciba `viewModel` en lugar de `onEvent`.
2. Migrar las pantallas hoja con ViewModel: `RuleDetails`, `PlayerProfile`, `Players`, `Rules`.
3. Migrar los wrappers new/edit a `NewPlayerRoot`/`EditPlayerRoot`/`NewRuleRoot`/`EditRuleRoot`.
4. Migrar `OnBoarding` (acciones de pager al VM + `OnBoardingRoot`).
5. Migrar `Main` (`MainRoot` + entries internas llamando a los `Root` de tabs).
6. Añadir `ResultsRoot` mínimo.
7. Limpiar `NavigationRoot`: quitar los `viewModel(factory = ...)` de las entries y dejar solo argumentos y callbacks.
8. Verificar compilación, previews y comportamiento actual.

No hay migración de datos ni rollback especial: cada paso es un refactor de UI que se puede revertir por pantalla.

## Open Questions

Ninguna bloqueante. La única decisión diferible es si, más adelante, conviene extraer una raíz compartida parametrizada para new/edit; no cambia el enfoque ni el desglose de tareas.
