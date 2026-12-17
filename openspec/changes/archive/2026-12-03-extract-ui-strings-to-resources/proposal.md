# Proposal

## Why

La app muestra ya muchos textos desde `res/values/strings.xml`, pero una parte importante de la interfaz sigue escribiendo literales directamente en Kotlin: etiquetas de formularios, placeholders, acciones de diálogos, estados vacíos, descripciones de accesibilidad y valores derivados de las reglas. Esa mezcla impide traducir la app de forma fiable, genera inconsistencias entre pantallas y deja frases duplicadas o construidas de forma difícil de localizar.

El propio `TODO.txt` ya recoge esta tarea como pendiente. Hacerla ahora, antes de añadir más pantallas CRUD, evita que el problema crezca y permite fijar una convención única para textos y formatos.

## What Changes

- Extraer a `res/values/strings.xml` todos los textos visibles para el usuario que hoy son literales en Kotlin: títulos, etiquetas, placeholders, botones, diálogos, estados vacíos, texto informativo, mensajes de confirmación y descripciones de accesibilidad (`contentDescription`).
- Añadir únicamente los recursos por defecto en inglés. **No** se añaden traducciones nuevas a `values-es` en este cambio.
- Usar recursos con placeholders para los textos compuestos (edad y fecha, altura, peso, best of, cantidad fija, puntos o juegos por set, orden de saque, confirmación de borrado).
- Centralizar las etiquetas visibles de los enums de dominio en una propiedad `@StringRes displayName`, siguiendo el patrón que ya usan `Country` y `AppLanguage`: `PlayerGender`, `PlayerDominantHand`, `PlayerBackhand`, `Height`, `Weight`, `Theme`, `RuleSetType`, `RuleSetDecider`, `RuleOnGameDeuce`, `RuleTiebreakDecider` y `RuleSetsQuantityType`.
- Corregir implementaciones frágiles relacionadas con los textos:
  - `textEmptyListAction` deja de partir una frase por el carácter `+` para intercalar un icono.
  - `HeightVisualTransformation` y `WeightVisualTransformation` dejan de tener máscaras `cm`/`kg` embebidas y reciben la unidad desde un recurso.
  - `SettingsScreen` y `OnBoardingSettingsScreen` dejan de duplicar las opciones de idioma, tema, altura y peso mediante un formulario de preferencias compartido.
  - Se corrigen descripciones de accesibilidad incorrectas, como la del icono de revés que hoy anuncia `Male`.
- Mantener el comportamiento actual de la app: no se implementan aquí las conversiones de altura/peso pendientes ni se cambia la navegación.

Fuera de alcance: traducciones a español, textos de previews, datos de repositorios fake, cadenas internas de base de datos, rutas, logs y comentarios de código.

## Capabilities

### New Capabilities

- `ui-text-resources`: define que todo texto visible para el usuario se obtiene de recursos de Android, que los textos compuestos usan placeholders y que las descripciones de accesibilidad también están localizadas.

### Modified Capabilities

- Ninguna. `operation-feedback` y `detail-top-app-bar` no cambian sus requisitos: este cambio solo traslada textos existentes a recursos.

## Impact

- **Recursos**: `app/src/main/res/values/strings.xml` (nuevos recursos y placeholders). `values-es/strings.xml` no se modifica.
- **Dominio**: enums de jugador, preferencias y reglas; `AppLanguage` y `Country` se mantienen como referencia.
- **UI / Compose**: pantallas de onboarding, ajustes, listas, perfil, detalles de regla, formularios compartidos de jugador y regla; componentes `AddPhotoAlertDialog`, `CardBottomSheet`, `PlayerFullProfileCard`, `PlayerListCard`, `PlayerTitleCard`, `RuleDetailsCard`, `RuleListCard`, `RuleTitleCard`, `FormDateField`, `FormDropDownMenu`, `FormDropDownMenuWithSearch`, `FormInformativeText`, `FormNumberPicker`, `FormTextField`, `OperationSnackBarHost`, barras superiores, `TextEmptyListAction` y transformaciones visuales.
- **Tests**: no se esperan cambios de comportamiento; se revisará que la compilación y los tests existentes sigan pasando.
- **Sin cambios** en DAOs, entidades de Room, navegación, repositorios ni reglas de negocio.
