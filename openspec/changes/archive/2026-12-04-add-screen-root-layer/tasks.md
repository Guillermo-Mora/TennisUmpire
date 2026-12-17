# Tasks

## 1. Ajustar las pantallas que ya tienen Root

- [x] 1.1 En `SettingsScreen`, sustituir el parámetro `onEvent` por `viewModel: PreferencesDataStoreViewModel` y llamar a sus acciones desde la propia Screen; `SettingsRoot` le pasa el VM ya colectado. Verificación: compila y los cambios de preferencias (tema, idioma, unidades) siguen persistiendo.
- [x] 1.2 En `OnBoardingSettingsScreen`, sustituir `onEvent` por `viewModel`; `OnBoardingSettingsRoot` le pasa el VM y mantiene `onNextPage`. Verificación: el onboarding guarda preferencias y `OnFinishOnBoarding` sigue completando el flujo.
- [x] 1.3 Eliminar el `SnackbarHostState` local de `SettingsRoot` y usar `LocalSnackbarHostState.current` pasado a la Screen. Verificación: compila sin imports huérfanos y el snackbar global sigue funcionando.

## 2. Pantallas hoja con efectos: RuleDetails y PlayerProfile

- [x] 2.1 Crear `RuleDetailsRoot(ruleUid, onNavigateBack, onNavigateToEditRule)`: resuelve la factory, colecta `uiState` con `collectAsStateWithLifecycle`, colecta `effects` y recuerda scroll/snackbar; `RuleDetailsScreen` pasa a recibir `uiState`, `viewModel`, callbacks y dependencias visuales. Verificación: alternar favorito, editar y borrar una norma siguen funcionando; borrar navega atrás.
- [x] 2.2 Actualizar la entry de `RuleDetails` en `NavigationRoot` para llamar a `RuleDetailsRoot` pasando solo `ruleUid` y callbacks. Verificación: la entry ya no crea el VM y la pantalla se abre correctamente.
- [x] 2.3 Crear `PlayerProfileRoot(playerUid, ...)` con VM, `uiState` y efectos; `PlayerProfileScreen` conserva tabs, `NavDisplay`, top bar y scroll, y recibe `uiState` + `viewModel`. Verificación: tabs detalles/partidos/estadísticas, favorito, editar y borrar funcionan; borrar navega atrás.
- [x] 2.4 Actualizar la entry de `PlayerProfile` en `NavigationRoot` para llamar a `PlayerProfileRoot`. Verificación: la entry solo pasa `playerUid` y callbacks.

## 3. Pantallas de lista con Paging: Players y Rules

- [x] 3.1 Crear `PlayersRoot`: resuelve el VM, colecta `LazyPagingItems` y el `BackHandler`, y pasa los items + `viewModel` + callbacks + scroll a `PlayersScreen`. Verificación: la lista carga, y favorito, borrar, editar y abrir perfil funcionan.
- [x] 3.2 Mover el preview de `PlayersScreen` al `PlayersRoot` usando un VM fake con `FakePlayerRepository`. Verificación: el preview compila y renderiza la lista.
- [x] 3.3 Actualizar la entry de `Players` en `MainScreen` para llamar a `PlayersRoot` pasándole el `scrollBehavior` del contenedor. Verificación: el scroll del top bar sigue sincronizado con la lista.
- [x] 3.4 Crear `RulesRoot` con el mismo patrón (items paging + `BackHandler`) y adaptar `RulesScreen`. Verificación: la lista carga y favorito, borrar, editar y abrir detalle funcionan.
- [x] 3.5 Mover el preview de `RulesScreen` al `RulesRoot` con un VM fake. Verificación: el preview compila.
- [x] 3.6 Actualizar la entry de `Rules` en `MainScreen` para llamar a `RulesRoot` sin `viewModel(factory = ...)` y con el `scrollBehavior` del contenedor. Verificación: la entry no crea el VM y el scroll sigue sincronizado.

## 4. Wrappers new/edit como Roots

- [x] 4.1 Crear `NewPlayerRoot` y `EditPlayerRoot` (el segundo con `playerUid`) que resuelven la factory, colectan `uiState` y efectos, y llaman a `EditOrNewPlayerScreen`; convertir esta última en Screen pura. Verificación: crear y editar jugador funcionan, incluida validación, foto y volver atrás.
- [x] 4.2 Actualizar las entries de `NewPlayer` y `EditPlayer` en `NavigationRoot` para usar sus Roots. Verificación: las entries solo pasan `onNavigateBack` y, en edición, `playerUid`.
- [x] 4.3 Crear `NewRuleRoot` y `EditRuleRoot` con el mismo patrón y convertir `EditOrNewRuleScreen` en Screen pura. Verificación: crear y editar norma funcionan, incluida validación y volver atrás.
- [x] 4.4 Actualizar las entries de `NewRule` y `EditRule` en `NavigationRoot`. Verificación: las entries solo pasan argumentos y callbacks.

## 5. OnBoarding

- [x] 5.1 Añadir a `OnBoardingViewModel` las acciones `nextPage()`, `previousPage()` y `goToPage(index)` que animan el `PagerState` desde `viewModelScope`. Verificación: tests unitarios existentes pasan y las acciones mueven el pager en la app.
- [x] 5.2 Crear `OnBoardingRoot`: resuelve el VM, colecta `uiState` y gestiona el `BackHandler` de página anterior; `OnBoardingScreen` recibe `uiState`, `viewModel` y `onNavigateToMainScreen`, sin `rememberCoroutineScope`. Verificación: avanzar, retroceder, tocar los indicadores y completar el onboarding funcionan.
- [x] 5.3 Actualizar la entry de `OnBoarding` en `NavigationRoot` para llamar a `OnBoardingRoot`. Verificación: la entry no crea el VM.

## 6. Main y Results

- [x] 6.1 Crear `MainRoot` que resuelve `MainViewModel` y colecta `uiState`; `MainScreen` recibe `uiState` + `viewModel` y conserva `NavigationState`, `Navigator`, `NavDisplay`, `scrollBehavior`s, top bar, FAB y bottom bar. Verificación: cambio de tabs, título dinámico, FAB contextual y navegación siguen funcionando.
- [x] 6.2 Actualizar la entry de `Main` en `NavigationRoot` para llamar a `MainRoot`. Verificación: la entry no crea el VM.
- [x] 6.3 Crear `ResultsRoot` mínimo (`BackHandler` + `scrollBehavior`) y adaptar `ResultsScreen` a Screen pura; actualizar su entry en `MainScreen`. Verificación: volver atrás y el scroll del top bar funcionan.

## 7. Limpieza de navegación

- [x] 7.1 Auditar `NavigationRoot` y las entries de `MainScreen` para que no quede ningún `viewModel(factory = ...)` de pantalla; solo debe permanecer el `PreferencesDataStoreViewModel` de la app. Verificación: `grep -n "viewModel(" app/src/main/java/com/guimor/tennisumpire/ui/navigation/NavigationRoot.kt` solo muestra el VM de la app, y compila.
- [x] 7.2 Revisar imports y dependencias sin uso tras mover VMs y colectas. Verificación: el build no reporta imports huérfanos y no quedan `collectAsState()` en las Screens migradas.

## 8. Verificación de integración

- [x] 8.1 Compilar la app con `./gradlew :app:compileDebugKotlin` (o `assembleDebug`). Verificación: termina sin errores.
- [x] 8.2 Ejecutar los tests unitarios con `./gradlew :app:testDebugUnitTest`. Verificación: todos pasan.
- [x] 8.3 Verificar el comportamiento actual: orden de acciones del top bar de detalle, validación de formularios, feedback de operaciones que sobrevive a la navegación y textos desde recursos. Verificación: recorrido manual de crear/editar/borrar jugador y norma sin regresiones.
- [x] 8.4 Verificar los previews migrados (`PlayersRoot`, `RulesRoot` y formularios) en Android Studio. Verificación: todos renderizan sin excepción.

## Workflow follow-up

- Archivar el cambio una vez revisado y con la verificación de integración completada.
