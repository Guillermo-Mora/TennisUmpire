# Tasks

## 1. Inventario y recursos base

- [x] 1.1 Revisar con `grep -rn --include="*.kt"` los literales de `app/src/main/java` (excluyendo `ui/icons`, previews, rutas, SQL y logs) y anotar cualquier texto visible no inventariado; verificar que el listado coincide con los archivos de `proposal.md`/`design.md`.
- [x] 1.2 Añadir a `app/src/main/res/values/strings.xml` los recursos compartidos de acciones (`cancel`, `delete`, `edit`, `ok`, `search`, `none`), los placeholders de fecha (`date_input_pattern`, `date_input_hint`, `date_display_pattern`), las unidades (`unit_centimeters`, `unit_kilograms`, `measurement_value_with_unit`) y las descripciones de accesibilidad; verificar con `./gradlew :app:processDebugResources`.
- [x] 1.3 Añadir los recursos de jugador (etiquetas de perfil, género, mano dominante, revés, nombre corto, edad con fecha, altura/peso) y sus `<plurals>` si aplican; verificar que `./gradlew :app:processDebugResources` termina sin errores de XML/placeholders.
- [x] 1.4 Añadir los recursos de regla (nombre, cantidad de sets, tipo de set, decider, deuce, orden de saque, texto informativo, botones de alta/edición) con placeholders y `<plurals>` para puntos/juegos/sets; verificar `./gradlew :app:processDebugResources`.
- [x] 1.5 Añadir los recursos de onboarding, ajustes, listas vacías, diálogo de foto y diálogo de borrado; verificar que el archivo compila y que no se ha modificado `values-es/strings.xml`.

## 2. Etiquetas de enums de dominio

- [x] 2.1 Añadir `@StringRes displayName` a `PlayerGender`, `PlayerDominantHand` y `PlayerBackhand`, apuntando a los recursos nuevos; verificar `./gradlew :app:compileDebugKotlin`.
- [x] 2.2 Añadir `@StringRes displayName` a `Height`, `Weight` y `Theme`, reutilizando `system`, `dark`, `light` y añadiendo las etiquetas de unidades; verificar `./gradlew :app:compileDebugKotlin`.
- [x] 2.3 Añadir `@StringRes displayName` a `RuleSetType`, `RuleSetDecider`, `RuleOnGameDeuce`, `RuleTiebreakDecider` y `RuleSetsQuantityType`; verificar que formulario y detalles pueden resolver la etiqueta sin `when` de literales y que compila.
- [x] 2.4 Ejecutar `./gradlew :app:testDebugUnitTest` para confirmar que los cambios en el dominio no rompen los tests existentes de mensajes de operación.

## 3. Formulario de preferencias compartido

- [x] 3.1 Crear `ui/components/preferences/PreferencesForm.kt` con los campos de idioma, tema, altura y peso usando `stringResource` y las etiquetas de los enums; verificar que el composable compila.
- [x] 3.2 Sustituir las listas y campos duplicados de `SettingsScreen` por `PreferencesForm`; verificar que la pantalla conserva el orden y que compila.
- [x] 3.3 Sustituir las listas y campos duplicados de `OnBoardingSettingsScreen` por `PreferencesForm`, manteniendo título y botón propios; verificar que onboarding y ajustes muestran las mismas etiquetas y que compila.

## 4. Componentes de formulario y diálogos

- [x] 4.1 Convertir `AddPhotoAlertDialog` (título, galería, cámara, eliminar foto y cancelar) a recursos; verificar que el diálogo se abre y que `./gradlew :app:compileDebugKotlin` pasa.
- [x] 4.2 Convertir `FormDateField` y `DatePickerModal` (placeholder, patrón, `OK`, `Cancel`, descripción del calendario) a recursos, usando `date_input_pattern` y `date_input_hint`; verificar que la fecha mostrada mantiene el formato actual.
- [x] 4.3 Convertir `FormDropDownMenu`, `FormDropDownMenuWithSearch` (`None`, `Search...`, `Search`, `Select none`) y `FormTextField` (indicador `*`) a recursos; verificar que los desplegables siguen funcionando.
- [x] 4.4 Convertir `FormNumberPicker` (`Remove`/`Add` y etiqueta de preview no visible) a recursos y hacer que las transformaciones de altura/peso reciban `unit_centimeters`/`unit_kilograms`; verificar que los campos muestran la unidad correcta.
- [x] 4.5 Convertir `CardBottomSheet` y su diálogo de borrado (`Delete`, `Edit`, título con placeholder, cuerpo, `Cancel`) a recursos, y cambiar `DetailsSection` para recibir `@StringRes`; verificar que las tarjetas de jugador y regla abren el menú y el diálogo correctamente.
- [x] 4.6 Convertir las descripciones de accesibilidad de `MainTopAppBar`, `TitleCustomTopAppBar`, `NavigateBackIconButton`, `OperationSnackBarHost` y `TextEmptyListAction`; verificar que no quedan literales de accesibilidad en esos archivos.
- [x] 4.7 Refactorizar `textEmptyListAction` para recibir una frase completa y colocar el icono sin dividir el texto; verificar que las listas vacías de jugadores y reglas muestran la frase completa.

## 5. Pantallas y tarjetas

- [x] 5.1 Convertir los textos de `OnBoardingScreen1`, `OnBoardingScreen2`, `NewRuleScreen`, `EditRuleScreen` y los wrappers de jugador a recursos; verificar que títulos, botones y textos de onboarding se muestran correctamente.
- [x] 5.2 Convertir los estados vacíos y los literales de `PlayersScreen`, `RulesScreen`, `MatchesScreen` y `ResultsScreen`; verificar las listas vacías y las filas de partidos/resultados.
- [x] 5.3 Convertir `PlayerFullProfileCard`: etiquetas de perfil, género/mano/revés desde `displayName`, edad con fecha, altura/peso con unidad y descripciones de accesibilidad; verificar que el perfil no muestra literales y que el icono de revés ya no anuncia `Male`.
- [x] 5.4 Convertir `PlayerListCard` y `PlayerTitleCard`: etiquetas visibles, nombre corto, descripciones de accesibilidad y textos de `DetailsSection`; verificar que listas y barra de título de jugador muestran los textos desde recursos.
- [x] 5.5 Convertir `RuleDetailsCard` y `RuleTitleCard`/`RuleListCard`: etiquetas, valores formateados, orden de saque y descripciones de accesibilidad; verificar que el detalle de una regla con y sin set decisivo se muestra completo.
- [x] 5.6 Convertir el formulario compartido `EditOrNewPlayerScreen`: opciones de género/mano/revés, etiquetas, placeholders, descripciones de foto y botones; verificar que el formulario muestra los mismos textos que el perfil.
- [x] 5.7 Convertir el formulario compartido `EditOrNewRuleScreen`: etiquetas, opciones, secciones, prefijo de set decisivo, texto informativo y botones; verificar que las secciones comunes y decisivas usan recursos y que los valores con cantidad se formatean bien.

## 6. Integración y verificación

- [x] 6.1 Revisar con `grep` los archivos de UI y dominio para confirmar que los literales restantes son solo previews, datos fake, rutas, SQL, logs, nombres de archivo o comentarios; documentar cualquier excepción intencional.
- [x] 6.2 Ejecutar `./gradlew :app:assembleDebug` y corregir cualquier error de recursos, placeholders o imports.
- [x] 6.3 Ejecutar `./gradlew :app:testDebugUnitTest` y confirmar que la suite existente pasa.
- [x] 6.4 Revisar manualmente (emulador o previews) las pantallas de onboarding, ajustes, jugadores, reglas, perfil y detalles para comprobar que no hay textos vacíos, frases partidas ni unidades incorrectas.
- [x] 6.5 Ejecutar `openspec validate extract-ui-strings-to-resources --strict` y confirmar que la especificación y los artefactos del cambio son válidos.
