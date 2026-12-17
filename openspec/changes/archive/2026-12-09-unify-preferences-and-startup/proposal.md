# Proposal

## Why

Las preferencias se leen tres veces y en tres sitios distintos: el `SettingsViewModel` de la
Activity (tema), el del `NavEntry` de Ajustes y el del `NavEntry` de Onboarding, cada uno con
`initialValue = Loading` y `WhileSubscribed(5000)`. Cada primera visita arranca con `Loading`, así
que el formulario se compone sin selección y se vuelve a componer entero cuando llega el valor
real. Medido en el dispositivo: abrir Ajustes cuesta 550–757 ms de hilo principal en dos frames
(317 ms el primero, 153 ms el segundo, con 90 ms de recomposición). Además, `NavigationRoot`
ejecuta `runBlocking { getUserSettingsValue() }` dentro de la composición, por lo que bloquea el
hilo principal y se repite en cada recomposición (cada cambio de tema o de preferencia), con
riesgo de ANR si el almacenamiento va lento.

## What Changes

- Mover el `stateIn` de preferencias al repositorio singleton, con un `StateFlow` de ámbito de
  aplicación (`SharingStarted.Eagerly` y un `CoroutineScope` de aplicación), de modo que exista una
  sola recolección de `dataStore.data` para toda la app.
- Sustituir el `runBlocking` de `NavigationRoot` por un gate en `MainActivity`: se mantiene el
  splash hasta que las preferencias están cargadas y la navegación recibe la decisión de pantalla
  inicial como parámetro.
- Hacer que `SettingsUiState`, `SettingsScreen`, `PreferencesForm` y la pantalla de onboarding
  consuman `UserPreferences.LoadedUserPreferences`, eliminando los caminos nulos de `value {}` y
  haciendo el estado estable para Compose.
- Mantener los `SettingsViewModel` por pantalla solo para eventos (`onEvent`), sin volver a
  recolectar el almacenamiento.
- Actualizar los tests: el test que fija el estado `Loading` inicial, las construcciones del
  repositorio en los tests y un nuevo test L1 para la decisión de ruta inicial.
- **Fuera de alcance**: las micro-optimizaciones de Compose (`remember` de opciones, `entryProvider`
  y decoradores, sustituir el `TextField` de solo lectura), reestructurar el `Scaffold`, cachear el
  esquema de color dinámico y cualquier cambio de datos persistidos.

## Capabilities

### New Capabilities

- `ui/app-startup`: comportamiento del arranque (pantalla inicial, tema, ausencia de bloqueo) y
  contrato de la fuente única de preferencias que consumen las pantallas.

### Modified Capabilities

- (ninguna)

## Impact

- `data/preferences/UserPreferencesRepository.kt`, `di/AppModule.kt`,
  `feature/settings/SettingsViewModel.kt`, `SettingsUiState.kt`, `SettingsRoot.kt`,
  `SettingsScreen.kt`, `components/PreferencesForm.kt`,
  `feature/onboarding/settings/OnboardingSettingsRoot.kt` y `OnboardingSettingsScreen.kt`,
  `MainActivity.kt`, `navigation/NavigationRoot.kt`, `res/values/themes.xml`,
  `AndroidManifest.xml`, `app/build.gradle.kts` (splash) y tests de preferencias, ajustes y jugador.
- Sin cambios de esquema de datos ni de formato persistido.
- Dependencia nueva: `androidx.core:core-splashscreen`.
