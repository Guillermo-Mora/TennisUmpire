# Proposal

## Why

La app funciona y el patrón `Root`/`Screen` ya está consolidado, pero la estructura de paquetes mezcla tres taxonomías a la vez: capas (`domain`, `ui`), tecnologías (`room_database`, `preferences_data_store`, `file_manager`) y tipos de widget (`ui/components/form`, `ui/components/card`). El resultado es un mapa difícil de recorrer: un mismo flujo vive en tres paquetes, hay dependencias cruzadas entre features escondidas en `ui/components`, y conviven código muerto, fakes de preview en `src/main` y archivos que hacen demasiado.

Este cambio reorganiza paquetes, archivos y nombres para que cada feature sea localizable de un vistazo. No cambia comportamiento, datos ni API pública.

## What Changes

- Adoptar una estructura híbrida **feature-first**: `domain/`, `data/`, `ui/` como capas compartidas y `feature/<feature>/` para las pantallas.
- Mover las pantallas de `ui/screen/...` a `feature/<feature>/...`, con subpaquetes por rol (`list`, `profile`, `form`, `details`, `tabs`, `components`, `navigation`).
- Sustituir los paquetes con guion bajo por nombres en minúsculas y sin `_` (`room_database` → `data/local`, `preferences_data_store` → `data/preferences`, `file_manager` → `data/file`, `dependency_injection` → `di`, `view_model` y `ui/model` → `ui/form`, etc.).
- Separar en `ui/` solo lo genérico: `ui/designsystem`, `ui/theme`, `ui/icons`, `ui/effects`, `ui/message`, `ui/form`.
- Unificar los flujos de creación/edición:
  - `new_player` + `edit_player` + `shared_screen/edit_or_new_player` → `feature/players/form` con un único `PlayerFormRoot(playerUid: Int?)`.
  - `new_rule` + `edit_rule` + `shared_screen/edit_or_new_rule` → `feature/rules/form` con un único `RuleFormRoot(ruleUid: Int?)`.
- Mover componentes específicos a su feature (`components/player` → `feature/players/components`, etc.) y los genéricos a `ui/designsystem` (`CardBottomSheet`, `DetailsSection`, `ConfirmationDialog`).
- Dividir archivos con demasiadas responsabilidades: `CardBottomSheet.kt`, `EditOrNewRuleScreen.kt`, `EditOrNewPlayerViewModel.kt`, `MainScreen.kt`, las tarjetas de jugador, `AppFileManager`.
- Eliminar código muerto y duplicado: `SafeNavigation.kt`, `PlayersUiState.kt`, `RulesUiState.kt`, `NavRoutesRoot.Results`, spacers redundantes.
- Mover `FakePlayerRepository`, `FakeRuleRepository` y los previews que los usan a `src/debug`.
- Mover la extensión `Context.dataStore` fuera de `MainActivity`.
- Normalizar nombres: `OnBoarding*` → `Onboarding*`, `validationDebounce.kt` → `ValidationDebounce.kt`, `PreferencesDataStore` → `UserPreferences`, `PreferencesDataStoreViewModel` → `SettingsViewModel`.
- Mover `matches` y `results` solo de forma mínima a `feature/matches` y `feature/results`, sin rediseñarlos, hasta que se decida su posible fusión.

**Fuera de alcance (decidido):**

- Toda la tanda 4: pureza de `domain`, mover `UiText`, sacar `Country.flag`, cambiar `AppModule` a interfaces, módulo de iconos y split de `strings.xml`.
- Separar el proyecto en módulos Gradle (`:core:*`, `:feature:*`).
- Reorganizar a fondo `matches` y `results` antes de decidir la fusión del `TODO.txt`.
- Cambiar comportamiento, navegación observable, base de datos, recursos de cadena o lógica de negocio.

## Capabilities

### New Capabilities

Ninguna. Es una reorganización interna de paquetes, archivos y nombres sin cambio de comportamiento observable.

### Modified Capabilities

Ninguna. No hay specs existentes en el proyecto y este cambio no introduce comportamiento nuevo.

## Impact

- **Código**: prácticamente todo `app/src/main/java/com/guimor/tennisumpire` (paquetes, imports y nombres de archivo), sin cambios de lógica.
- **Tests**: los paquetes de `app/src/test` se mueven junto con el código que prueban; los tests existentes deben seguir pasando.
- **Build**: sin cambios en `build.gradle.kts`, dependencias ni módulos.
- **Datos**: sin cambios de entidades, DAOs, esquema Room, DataStore ni ficheros.
- **Navegación**: mismos destinos y mismo comportamiento; solo cambian imports y la ubicación de los `NavRoutes` de feature.
- **Riesgo**: bajo para movimientos y renombrados; medio en la unificación de los formularios new/edit y en la extracción de validadores/mappers.
