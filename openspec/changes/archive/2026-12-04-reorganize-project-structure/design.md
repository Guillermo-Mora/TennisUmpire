# Design

## Context

Ver `proposal.md` para la motivación. El estado actual relevante:

- Un solo módulo Gradle (`:app`). No hay specs de OpenSpec; el change es un refactor interno y usa `skip_specs: true`.
- El patrón `Root`/`Screen` está consolidado: el `Root` resuelve el ViewModel, colecta estado/efectos, gestiona `BackHandler` y cablea navegación; la `Screen` es layout.
- `ui/screen/` contiene pantallas con tres estilos de ruta distintos (`main/navigation_bar_screens/...`, `player_profile/tabs/...`, `shared_screen/edit_or_new_...`).
- `ui/components/` mezcla genéricos (`card`, `text`, `spacer`, `form`, `top_bar`, `navigation_bar`, `snackbar_host`, `transformation`) con componentes de feature (`player`, `rule`, `preferences`, `onboarding`).
- `room_database.entity` (`Player`, `Rule`) se usa directamente como modelo en ViewModels, Screens y componentes. Este change **no** introduce modelos de dominio ni mappers.
- `preferences_data_store` mezcla el DataStore, el repositorio, el estado y el ViewModel.
- `FakePlayerRepository` y `FakeRuleRepository` viven en `src/main` y se usan desde previews.
- `matches` y `results` son pantallas stub; su fusión es una decisión de producto pendiente en `TODO.txt`.

## Goals / Non-Goals

**Goals:**

- Que cada feature sea localizable en un solo sitio: pantalla, ViewModel, estado, componentes y rutas internas juntos.
- Que `ui/` contenga solo lo transversal (design system, tema, iconos, efectos, mensajes, form).
- Que `data/` contenga solo acceso a datos (Room, DataStore, ficheros) y ninguna pieza de UI.
- Que `domain/` siga siendo la capa de modelos/resultados/validación, sin cambios de pureza en este change.
- Eliminar ambigüedad de nombres: paquetes sin `_`, archivos que coinciden con su tipo principal, nombres de pantalla predecibles.
- Reducir archivos que hacen demasiado y eliminar código muerto/duplicado.
- Mantener el comportamiento observable y los tests existentes.

**Non-Goals:**

- Pureza de `domain` (sacar `R.drawable` de `Country`, mover `UiText` a `ui/message`, etc.).
- Cambiar `AppModule` a interfaces o introducir Hilt/Koin.
- Módulo `:core:icons` o generación de iconos.
- Split de `strings.xml`.
- Modularización Gradle (`:core:*`, `:feature:*`).
- Rediseñar `matches`/`results` o fusionarlos.
- Cambiar lógica de negocio, navegación observable, esquema de datos o recursos.

## Decisions

### 1. Estructura híbrida feature-first

```text
com.guimor.tennisumpire
|
+-- TennisUmpireApplication.kt
+-- MainActivity.kt
+-- TennisUmpireFileProvider.kt
|
+-- di/
+-- domain/
+-- data/
|   +-- local/
|   +-- preferences/
|   +-- file/
+-- navigation/
+-- ui/
|   +-- theme/
|   +-- designsystem/
|   +-- icons/
|   +-- effects/
|   +-- message/
|   +-- form/
+-- feature/
    +-- onboarding/
    +-- main/
    +-- matches/
    +-- results/
    +-- players/
    |   +-- list/
    |   +-- profile/
    |   +-- form/
    +-- rules/
    |   +-- list/
    |   +-- details/
    |   +-- form/
    +-- settings/
```

**Por qué:** es el punto medio entre capas y features. Las capas compartidas siguen existiendo, pero las pantallas dejan de estar en un árbol profundo y pasan a vivir con todo lo suyo. Es menos churn que un `core/:feature:` completo y resuelve los nombres con guion bajo mediante anidamiento (`players/profile` en vez de `player_profile`).

**Alternativa considerada:** mantener `ui/screen/<pantalla>` y solo limpiar nombres. Menos churn, pero no elimina la taxonomía mixta ni los tres paquetes por formulario. Descartada.

**Alternativa considerada:** Clean Architecture estricta con modelos de dominio, mappers y casos de uso. Amplía mucho el alcance para dos entidades. Descartada para este change.

### 2. Reparto de responsabilidades

| Paquete | Contiene | No contiene |
|---|---|---|
| `domain/` | modelos, `OperationResult`, `ValidationError`, reglas puras | Compose, DataStore, Room |
| `data/local/` | `AppDatabase`, entidades, DAOs, converters | ViewModels, Compose |
| `data/preferences/` | DataStore, keys, estado y repositorio de preferencias | ViewModels, `AppCompatDelegate` |
| `data/file/` | `AppFileManager` | UI |
| `ui/designsystem/` | componentes genéricos usados por 2+ features | lógica de feature |
| `ui/theme/`, `ui/icons/` | tema e iconos | lógica de negocio |
| `ui/effects/`, `ui/message/`, `ui/form/` | efectos, mensajes y modelos/validación de formulario | pantallas completas |
| `feature/<x>/` | `Root`, `Screen`, `ViewModel`, `UiState`, componentes y rutas de esa feature | nada compartido con otras features |

Regla práctica: **si solo lo usa una feature, vive en la feature; si lo usan dos o más, vive en `ui/` o `domain/`**.

### 3. Nombres de pantallas y archivos

- `<Entidad><Rol>Root.kt`, `<Entidad><Rol>Screen.kt`, `<Entidad><Rol>ViewModel.kt`, `<Entidad><Rol>UiState.kt`.
- Roles: `list`, `profile`, `form`, `details`, `tabs`, `navigation`, `components`.
- `PlayersRoot`/`PlayersScreen` para la lista; `PlayerProfileRoot`/`PlayerProfileScreen` para el perfil; `PlayerFormRoot`/`PlayerFormScreen` para crear/editar.
- `RulesRoot`/`RulesScreen`, `RuleDetailsRoot`/`RuleDetailsScreen`, `RuleFormRoot`/`RuleFormScreen`.
- `OnBoarding*` → `Onboarding*`.
- `validationDebounce.kt` → `ValidationDebounce.kt`.
- Paquetes en minúsculas, sin `_`.

### 4. Unificar new/edit en un solo formulario

`PlayerFormRoot(playerUid: Int?)` y `RuleFormRoot(ruleUid: Int?)`:

- `playerUid == null` / `ruleUid == null` → modo creación (título "nuevo", botón "crear").
- `playerUid != null` / `ruleUid != null` → modo edición (título "editar", botón "guardar", carga inicial).
- La `Screen` sigue recibiendo `uiState` por valor y el `viewModel` para acciones, como el resto.
- Desaparecen `NewPlayerRoot`, `EditPlayerRoot`, `NewRuleRoot`, `EditRuleRoot` y los paquetes `new_*`/`edit_*`/`shared_screen`.

**Por qué:** hoy los wrappers duplican ~30-40 líneas cada uno y solo cambian textos y factory. Un `Root` parametrizado elimina esa duplicación sin mezclar navegación.

**Riesgo:** `NavigationRoot` y las entries de `MainScreen` deben pasar el `uid` nullable correcto. Se verifica compilando y probando crear/editar.

### 5. Componentes: feature vs design system

- `CardBottomSheet`, `DetailsSection` y `ConfirmationDialog` → `ui/designsystem`, porque los usan players y rules.
- `PlayerListCard`, `PlayerTitleCard`, `PlayerFullProfileCard`, `PlayerAvatar`, `PlayerAge`, `PlayerName`, `FavouriteButton` → `feature/players/components`.
- `RuleListCard`, `RuleTitleCard`, `RuleDetailsCard` → `feature/rules/components`.
- `PreferencesForm` → `feature/settings/components`.
- `OnBoardingScreenContent` → `feature/onboarding/components`.
- `top_bar`, `navigation_bar`, `snackbar_host`, `card`, `text`, `spacer`, `form`, `transformation` → `ui/designsystem`.

### 6. Entidades Room como modelo (consciente)

No se añaden `Player`/`Rule` de dominio ni mappers. `data/local` pasa a ser el hogar explícito de las entidades, y las features las importan tal cual. Se documenta en el propio change para que no parezca un olvido. Si más adelante se introduce KMP o casos de uso, se valorará entonces.

Consecuencia: `data/local` no es una capa "pura" de persistencia, pero el proyecto deja de fingir que `room_database` era otra cosa.

### 7. Navegación

- Rutas de toda la app (`NavRoutesRoot`) → `navigation/`.
- Rutas internas de una feature → dentro de la feature (`feature/main/navigation`, `feature/players/profile/navigation`).
- `NavigationState`, `Navigator`, `NavigationRoot` y `NavDisplay` se mantienen; solo cambian imports y ubicación de archivos.
- No se cambian destinos, transiciones ni comportamiento de back.

### 8. Fakes y previews a `src/debug`

`FakePlayerRepository`, `FakeRuleRepository` y los previews que los usan se mueven a `app/src/debug/java/...`. `src/main` deja de contener código de test.

**Por qué:** producción no debe compilar fakes; los previews son Debug.

**Riesgo:** si algún preview de `src/main` se queda referenciando un fake, `assembleRelease` fallará. Mitigación: mover el preview completo junto con el fake y compilar `assembleDebug` y `assembleRelease`.

### 9. `matches` y `results`: movimiento mínimo

Se mueven a `feature/matches` y `feature/results` para no dejar `ui/screen`, pero:

- no se dividen archivos,
- no se renombran más allá del paquete,
- no se extraen componentes,
- no se toca `MainScreen` salvo imports.

La fusión Partidos/Resultados queda pendiente de una decisión de producto posterior.

### 10. Limpieza incluida

- Borrar `SafeNavigation.kt` (todo comentado).
- Borrar `PlayersUiState.kt` y `RulesUiState.kt` (vacíos).
- Borrar `NavRoutesRoot.Results` (sin uso).
- Unificar los cuatro `spacer` en un solo archivo.
- Borrar iconos y drawables sin uso tras confirmarlos con lint (`ic_home`, `ic_favorite`, `ic_account_box`, `chair_umpire.webp`, `defualt_flag.webp`).

## Risks / Trade-offs

- **Cambio masivo de imports** → se hace en tandas y se compila tras cada una; los movimientos son mecánicos y el IDE actualiza imports.
- **Preview roto por fakes movidos** → mover preview + fake juntos y verificar `assembleDebug` y `assembleRelease`.
- **Unificación de formularios** → es la parte con más cableado; se hace al final, con tests de caracterización de mappers/validación antes.
- **`matches`/`results` a medias** → aceptado: solo se mueven, no se rediseñan; se revisitarán al decidir la fusión.
- **Pérdida de historial de archivos** → usar `git mv`/movimientos del IDE para conservar el historial.
- **Sin specs** → el change usa `skip_specs: true`; la red de seguridad es compilación + tests existentes.

## Migration Plan

1. **Tanda 1 — mover y renombrar:** crear la estructura destino, mover paquetes/archivos, borrar código muerto, mover fakes/previews a `src/debug`, sacar `Context.dataStore` de `MainActivity`. Compilar y testear.
2. **Tanda 2 — cohesionar:** extraer `CardBottomSheet`/`ConfirmationDialog`/`DetailsSection`, extraer piezas de jugador, dividir `EditOrNewRuleScreen`, dividir `MainScreen`, unificar spacers. Compilar y revisar previews.
3. **Tanda 3 — unificar flujos:** `PlayerFormRoot`/`RuleFormRoot`, extraer validator/mapper de player, mover `PreferencesDataStoreViewModel` a `SettingsViewModel` y renombrar el estado a `UserPreferences`. Compilar y probar crear/editar/listar.

Rollback: cada tanda es un commit independiente; si una falla, se revierte esa tanda sin afectar a las anteriores. No hay migración de datos.

## Open Questions

Ninguna bloqueante para este change. La fusión de `matches`/`results` queda como decisión de producto posterior y no cambia el alcance de esta reorganización.
