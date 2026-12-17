# Tasks

## 1. Baseline

- [x] 1.1 Ejecutar `./gradlew test assembleDebug` y confirmar que la baseline compila y los tests pasan antes de mover nada.
- [x] 1.2 Revisar `git status` y confirmar que no hay cambios locales ajenos a este change que puedan perderse con los movimientos.

## 2. Tanda 1: estructura y movimientos mecánicos

- [x] 2.1 Crear los paquetes destino `di/`, `data/local/`, `data/preferences/`, `data/file/`, `navigation/`, `ui/designsystem/`, `ui/form/`, `ui/message/` y `feature/`; verificar que existen en el árbol.
- [x] 2.2 Mover `dependency_injection/` a `di/`; verificar que `assembleDebug` compila.
- [x] 2.3 Mover `room_database/` a `data/local/` (entidades, DAOs, base de datos, converters); verificar que `assembleDebug` y `test` pasan.
- [x] 2.4 Mover la parte de datos de `preferences_data_store/` a `data/preferences/` (DataStore, keys, estado y repositorio); verificar que `assembleDebug` compila.
- [x] 2.5 Mover `file_manager/` a `data/file/`; verificar que `assembleDebug` compila.
- [x] 2.6 Mover `ui/navigation/` a `navigation/`; verificar que la navegación raíz compila y que `NavigationRoot` sigue siendo el router de la app.
- [x] 2.7 Mover `view_model/` y `ui/model/` a `ui/form/`; verificar que los formularios y la validación compilan.
- [x] 2.8 Mover `ui/messages/` a `ui/message/`; verificar que los mensajes de operación y validación compilan.
- [x] 2.9 Mover los componentes genéricos de `ui/components/` (`card`, `text`, `spacer`, `form`, `transformation`, `top_bar`, `navigation_bar`, `snackbar_host`) a `ui/designsystem/`; verificar que `assembleDebug` compila.
- [x] 2.10 Mover los componentes de feature: `ui/components/player` a `feature/players/components`, `ui/components/rule` a `feature/rules/components`, `ui/components/preferences` a `feature/settings/components` y `ui/components/onboarding` a `feature/onboarding/components`; verificar que `assembleDebug` compila.
- [x] 2.11 Mover `ui/screen/main/` a `feature/main/`; verificar que el contenedor principal y sus tabs compilan.
- [x] 2.12 Mover `ui/screen/main/navigation_bar_screens/players` a `feature/players/list` y `.../rules` a `feature/rules/list`; verificar que listas, ViewModels y previews compilan.
- [x] 2.13 Mover `ui/screen/player_profile/` a `feature/players/profile/` y `ui/screen/rule_details/` a `feature/rules/details/`; verificar que perfil, detalles, tabs y rutas internas compilan.
- [x] 2.14 Mover `ui/screen/onboarding/` a `feature/onboarding/` y `ui/screen/settings/` a `feature/settings/`; verificar que onboarding, settings y preferencias compilan.
- [x] 2.15 Mover `ui/screen/new_player`, `edit_player` y `shared_screen/edit_or_new_player` a `feature/players/form`; mover equivalentes de rule a `feature/rules/form`; verificar que los formularios compilan (la unificación de Roots llega en la tanda 3).
- [x] 2.16 Mover `matches` y `results` solo de forma mínima a `feature/matches` y `feature/results`, sin dividir archivos ni rediseñar; verificar que compilan y que su comportamiento no cambia.
- [x] 2.17 Mover `FakePlayerRepository`, `FakeRuleRepository` y los previews que los usan a `app/src/debug/java/...`; verificar `assembleDebug` y `assembleRelease`.
- [x] 2.18 Mover la extensión `Context.dataStore` de `MainActivity.kt` a `data/preferences/`; verificar que la inyección del DataStore sigue funcionando.
- [x] 2.19 Borrar `SafeNavigation.kt`, `PlayersUiState.kt`, `RulesUiState.kt` y `NavRoutesRoot.Results`; verificar que no quedan referencias y que `assembleDebug` pasa.
- [x] 2.20 Renombrar `OnBoarding*` a `Onboarding*` y `validationDebounce.kt` a `ValidationDebounce.kt`; verificar que compila y que no quedan imports rotos.
- [x] 2.21 Ejecutar `./gradlew test assembleDebug` al cerrar la tanda y confirmar que la estructura destino no tiene paquetes con `_` ni queda `ui/screen/`.

## 3. Tanda 2: cohesión de componentes y archivos

- [x] 3.1 Extraer `CardBottomSheet`, `DetailsSection` y `ConfirmationDialog` a `ui/designsystem/`; verificar que players y rules los importan desde ahí y que sus previews compilan.
- [x] 3.2 Extraer las piezas compartidas de jugador (`PlayerAvatar`, `PlayerAge`, `PlayerName`, `FavouriteButton`) y reutilizarlas en list/title/full profile; verificar que las tres tarjetas mantienen su apariencia y que compilan.
- [x] 3.3 Dividir `EditOrNewRuleScreen.kt` en la pantalla y secciones (`RuleBasicsSection`, `SetsSection`, `DecidingSetSection`); verificar que el preview de la pantalla sigue funcionando.
- [x] 3.4 Dividir `MainScreen.kt` en `MainScaffold`, `MainNavigationBar` y `MainFab`; verificar que el contenedor y los tabs siguen comportándose igual.
- [x] 3.5 Unificar los cuatro `spacer` en un único `Spacers.kt`; verificar que no se rompe ningún layout y que `assembleDebug` compila.
- [x] 3.6 Eliminar la duplicación de copia Uri→File en `AppFileManager`; verificar que crear/cambiar foto de jugador sigue funcionando.
- [x] 3.7 Revisar `PlayerListCard`/`PlayerTitleCard`/`PlayerFullProfileCard` y `RuleListCard`/`RuleTitleCard`/`RuleDetailsCard` para dejar cada archivo con una responsabilidad clara; verificar previews y compilación.
- [x] 3.8 Ejecutar `./gradlew test assembleDebug` al cerrar la tanda y revisar los previews afectados.

## 4. Tanda 3: unificación de flujos

- [x] 4.1 Añadir tests de caracterización para el mapper y el validador del formulario de jugador si no existen; verificar que pasan antes de tocar el ViewModel.
- [x] 4.2 Crear `PlayerFormRoot(playerUid: Int?)` y actualizar `NavigationRoot`/`MainScreen` para usarlo en crear y editar; verificar ambos flujos manualmente.
- [x] 4.3 Eliminar `NewPlayerRoot`, `EditPlayerRoot` y los wrappers/paquetes que queden sin uso; verificar que no hay referencias y que compila.
- [x] 4.4 Crear `RuleFormRoot(ruleUid: Int?)` y actualizar la navegación para crear y editar; verificar ambos flujos manualmente.
- [x] 4.5 Eliminar `NewRuleRoot`, `EditRuleRoot` y los wrappers/paquetes que queden sin uso; verificar que no hay referencias y que compila.
- [x] 4.6 Mover `PreferencesDataStoreViewModel` a `feature/settings/SettingsViewModel` y ajustar Settings y Onboarding; verificar que cambiar tema/idioma/unidades sigue funcionando.
- [x] 4.7 Renombrar `PreferencesDataStore` a `UserPreferences` y `PreferencesDataStoreEvent` a `PreferencesEvent`; verificar que settings y onboarding compilan y funcionan.
- [x] 4.8 Extraer `PlayerFormValidator` y `PlayerFormMapper` del ViewModel de jugador; verificar que los tests de caracterización siguen pasando.
- [x] 4.9 Mover los paquetes de `app/src/test` junto con el código que prueban; verificar que `./gradlew test` pasa.
- [x] 4.10 Ejecutar `./gradlew test assembleDebug` al cerrar la tanda y confirmar que crear, editar, listar y borrar jugador/regla funcionan igual.

## 5. Verificación final

- [x] 5.1 Ejecutar `./gradlew test assembleDebug assembleRelease`; verificar que todo compila y que no queda ningún fake en `src/main`.
- [x] 5.2 Ejecutar `./gradlew lint` y revisar que no aparecen errores nuevos; verificar que los avisos son los esperados.
- [x] 5.3 Comprobar que no existe ningún paquete con `_`, que no existe `ui/screen/` y que `ui/components/` no contiene nombres de feature; verificar con búsqueda en el árbol.
- [x] 5.4 Smoke test manual: onboarding, settings, lista de jugadores, perfil, crear/editar/borrar jugador, lista de reglas, detalles, crear/editar/borrar regla, y navegación entre tabs.
- [x] 5.5 Confirmar que `matches` y `results` siguen mostrando los mismos stubs y que no se ha rediseñado nada de ellos.

## Workflow follow-up

- Archivar el change después de cumplir los requisitos de revisión del proyecto.
- Verificar el resultado archivado y actualizar `TODO.txt` para marcar la reorganización como completada.
- La fusión de `matches`/`results` y la tanda 4 (pureza de `domain`, DI por interfaces, módulo de iconos, split de strings) quedan como changes posteriores, fuera de este.
