# Proposal

## Why

Hoy la capa de UI mezcla en la misma `Screen` la creación del ViewModel, la colecta del estado, la colecta de efectos, el `BackHandler` y el layout. Solo `Settings` y el settings del onboarding tienen una separación `Root`/`Screen`, lo que deja dos estilos conviviendo y obliga a duplicar cableado en cada pantalla. Unificar esa separación reduce duplicación, hace explícito dónde vive cada dependencia y deja las entries de navegación como simples routers.

## What Changes

- Introducir una clase `Root` por pantalla (`<Pantalla>Root`) que actúe como composition root de esa pantalla.
- El `Root` pasa a ser responsable de:
  - resolver el ViewModel con su factory (incluidos argumentos como `playerUid` o `ruleUid`);
  - colectar `uiState` con `collectAsStateWithLifecycle`;
  - colectar los efectos (`UiEffect`) y traducirlos a navegación;
  - el `BackHandler`;
  - los `remember` propios de la pantalla (scroll, snackbar);
  - cablear los callbacks de navegación.
- La `Screen` pasa a ser layout: recibe `uiState` por valor, el `viewModel` para invocar acciones y los callbacks de navegación. **No** crea ViewModels, **no** colecta flows y **no** colecta efectos.
- **BREAKING (interno)**: en la frontera de la `Screen` desaparece el parámetro `onEvent`; se pasa el `viewModel` directamente. Los componentes reutilizables (por ejemplo `PreferencesForm`) conservan sus propias lambdas.
- La navegación estructural (grafo `NavDisplay`, `Navigator`, `NavigationState` y `scrollBehavior` de contenedor) se queda en `MainScreen` y `PlayerProfileScreen`; solo salen de ellas la creación/colecta del ViewModel y los efectos.
- Las entries de `NavigationRoot` dejan de crear ViewModels con `viewModel(factory = ...)`; pasan solo argumentos y callbacks a cada `Root`. Lo mismo en las entries internas de `MainScreen`.
- `Players` y `Rules`: el `Root` colecta los `LazyPagingItems` y los pasa a la `Screen`.
- `OnBoarding`: las acciones de paginación (`nextPage`, `previousPage`, `goToPage`) se mueven a `OnBoardingViewModel` para que el `Root` pueda gestionar el `BackHandler` sin corrutinas en la UI.
- `Results` recibe un `Root` mínimo (back + scroll). `Matches`, `NewMatch` y `NewResult` no reciben `Root` hasta que tengan ViewModel o efectos.
- Unificar el `SnackbarHostState` global de `NavigationRoot` (leído por cada `Root`) y estandarizar `collectAsStateWithLifecycle` en todos los `Root`.

## Capabilities

### New Capabilities

Ninguna. Es un refactor de arquitectura interna sin cambio de comportamiento observable.

### Modified Capabilities

Ninguna. Es un refactor de arquitectura interna sin cambio de comportamiento observable, así que el cambio se marca con `skip_specs: true`.

## Impact

- **UI**: `ui/screen/settings`, `ui/screen/onboarding`, `ui/screen/main` (incluidas las cuatro pantallas de tab), `ui/screen/player_profile`, `ui/screen/rule_details`, `ui/screen/shared_screen/edit_or_new_player`, `ui/screen/shared_screen/edit_or_new_rule` y los wrappers `new_player`/`edit_player`/`new_rule`/`edit_rule`.
- **Navegación**: `ui/navigation/NavigationRoot.kt` y las entries internas de `MainScreen`.
- **ViewModel**: `OnBoardingViewModel` (acciones de paginación). El resto de ViewModels no cambia de contrato.
- **Sin cambios**: base de datos, dominio, repositorios, `PreferencesDataStore` y recursos de cadena.
- **Verificación**: el comportamiento actual debe seguir pasando; los previews de listas se moverán al `Root` por el uso de `LazyPagingItems`.
