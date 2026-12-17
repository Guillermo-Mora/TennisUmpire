# Tasks

## 1. Single preferences source

- [x] 1.1 Añadir el qualifier `@ApplicationScope` y su `CoroutineScope(SupervisorJob() +
  Dispatchers.Default)` en `AppModule`, y exponer en `UserPreferencesRepository` un
  `preferences: StateFlow<UserPreferences>` con `SharingStarted.Eagerly` e
  `initialValue = LoadingUserPreferences`, reutilizando el mapeo actual; verificar con un test del
  repositorio que emite el valor cargado sin que ninguna pantalla lo colecte.
- [x] 1.2 Reimplementar `getUserSettingsValue()` sobre el `StateFlow` del repositorio (esperar al
  primer valor cargado) y actualizar las construcciones del repositorio en los tests
  (`UserPreferencesRepositoryTest`, `DefaultRulesInitializerTest`, `EditOrNewPlayerViewModelTest`,
  `PlayerProfileViewModelTest`, `SettingsViewModelTest`); verificar con
  `./gradlew :app:testDebugUnitTest`.
- [x] 1.3 Documentar en `docs/architecture.md` que las preferencias tienen una única fuente de
  ámbito de aplicación y qué pantalla la consume, y verificar que el documento coincide con el
  código (nombres de clase y flujo).

## 2. State types and screens

- [x] 2.1 Cambiar `SettingsUiState.preferences` a `UserPreferences.LoadedUserPreferences`,
  actualizar `SettingsViewModel` para sembrar el `initialValue` desde el repositorio y ajustar los
  tests de ajustes (incluido el que hoy fija el estado `Loading`); verificar con
  `./gradlew :app:testDebugUnitTest`.
- [x] 2.2 Ajustar `SettingsScreen` y `PreferencesForm` al tipo cargado y eliminar los caminos nulos
  de `value {}` en la selección de idioma, tema, altura y peso; verificar con
  `./gradlew :app:compileDebugKotlin` y los tests de ajustes.
- [x] 2.3 Ajustar `OnboardingSettingsRoot` y `OnboardingSettingsScreen` al tipo cargado,
  manteniendo el `LaunchedEffect` que navega al terminar; verificar que el paso de preferencias del
  onboarding compila y muestra la selección guardada.

## 3. Startup gate

- [x] 3.1 Extraer la decisión de pantalla inicial a una función pura y añadir su test L1 para los
  dos estados de onboarding; verificar con `./gradlew :app:testDebugUnitTest`.
- [x] 3.2 Añadir `androidx.core:core-splashscreen`, el tema `Theme.TennisUmpire.Starting` con
  `postSplashScreenTheme` y el `installSplashScreen()` con `setKeepOnScreenCondition`; verificar en
  dispositivo que el arranque en frío no muestra fondo blanco ni salto visual con los dos estados.
- [x] 3.3 Cambiar `MainActivity` para observar el `StateFlow` del repositorio, aplicar el tema
  cargado y pasar la decisión de inicio a `NavigationRoot`, y quitar de `NavigationRoot` el
  `runBlocking` y el parámetro del ViewModel; verificar que no queda ningún `runBlocking` en el
  código de la app y que la pantalla inicial sigue siendo la correcta.

## 4. Verification

- [x] 4.1 Medir con Perfetto o `dumpsys gfxinfo` la primera apertura de Ajustes y verificar que hay
  una sola pasada de composición del formulario (sin la segunda recomposición completa), y
  registrar p90, p99 y peor frame.
- [x] 4.2 Recorrer la regresión funcional: cambio de tema (se aplica al instante, sin reiniciar),
  cambio de idioma, cambio de formato de altura y peso reflejado en el formulario de jugador,
  navegación automática al terminar el onboarding, y restauración tras muerte de proceso en los dos
  estados de arranque.
- [x] 4.3 Ejecutar `./gradlew :app:testDebugUnitTest` y verificar que la suite queda verde.

## Workflow follow-up

- Archivar el change cuando la verificación esté registrada.
- Revisar si los cambios de build de `enable-release-optimization` siguen vigentes tras este change.
