# Design

## Context

Ver `proposal.md` — Why. El estado actual relevante para el diseño:

- `app/src/main/res/values/strings.xml` ya centraliza navegación, operaciones, países, ajustes y validaciones. `values-es/strings.xml` contiene solo cuatro recursos y no se tocará.
- `Country` y `AppLanguage` ya exponen `@StringRes displayName`; los demás enums de dominio no.
- Varias pantallas reciben texto ya resuelto (`title: String`, `buttonText: String`) y otras construyen etiquetas dentro del propio composable.
- `SettingsScreen` y `OnBoardingSettingsScreen` duplican las mismas listas de opciones y los mismos campos.
- `textEmptyListAction` divide una frase por `+` para intercalar un icono.
- Las transformaciones visuales de altura y peso llevan `cm`/`kg` como valor por defecto.
- Hay composables que usan formatos de fecha con patrones literales (`MM/dd/yyyy`, `yyyy/MM/dd`).

## Goals / Non-Goals

**Goals:**

- Extraer todos los textos visibles a `values/strings.xml` sin cambiar el flujo de pantallas ni los datos.
- Unificar la fuente de las etiquetas de enums para que formulario, listas y detalles no repitan literales.
- Corregir los puntos frágiles que impiden una localización limpia: fragmentación de frases, máscaras de unidades embebidas, duplicación de ajustes y descripciones de accesibilidad incorrectas.
- Mantener el idioma por defecto en inglés y el fallback actual para los locales sin traducción.

**Non-Goals:**

- Añadir traducciones a `values-es` o crear nuevos archivos de locale.
- Implementar la conversión real entre centímetros/pulgadas y kilogramos/libras (sigue siendo una tarea separada del `TODO.txt`).
- Convertir textos de previews, datos de repositorios fake, consultas SQL, rutas, logs, nombres de archivo o comentarios de código.
- Cambiar la estructura de navegación, el modelo de datos o los mensajes de operación ya definidos en `operation-feedback`.

## Decisions

### 1. Un único `values/strings.xml` con nombres por dominio

Todos los recursos nuevos se añaden al archivo por defecto y se agrupan por dominio con comentarios, como ya ocurre con los países. Convención:

- Acciones y textos compartidos: `cancel`, `delete`, `edit`, `save`, `search`, `none`, `ok`.
- Jugador: `player_full_name`, `player_gender`, `player_birthdate`, `player_short_name`, `player_height_value`, etc.
- Regla: `rule_name`, `rule_sets_quantity_best_of`, `rule_set_type_tiebreak_to_points`, etc.
- Accesibilidad: `content_description_*` cuando el texto no coincide con una etiqueta visible.
- Unidades: `unit_centimeters` y `unit_kilograms` con `translatable="false"` (son símbolos SI), y `measurement_value_with_unit` = `%1$s %2$s` para componer valor y unidad.

Se usan placeholders posicionales (`%1$s`, `%1$d`, `%2$s`) en todos los textos compuestos. Para cantidades que pueden valer 1 se usan `<plurals>` (`points`, `games`, `sets`), de modo que no aparezca “1 points”. Alternativa considerada: concatenar fragmentos en Kotlin; se descarta porque rompe la traducción y el orden de palabras.

### 2. Etiquetas de enum mediante `@StringRes displayName`

Se añade `@StringRes val displayName: Int` a `PlayerGender`, `PlayerDominantHand`, `PlayerBackhand`, `Height`, `Weight`, `Theme`, `RuleSetType`, `RuleSetDecider`, `RuleOnGameDeuce`, `RuleTiebreakDecider` y `RuleSetsQuantityType`, siguiendo el patrón ya existente de `Country` y `AppLanguage`. Las pantallas pasan a usar `stringResource(enum.displayName)` en lugar de `when` con literales.

Alternativa considerada: mappers de presentación por pantalla. Se descarta porque volvería a duplicar las mismas etiquetas en formularios, listas y detalles. La dependencia de `R` en el dominio ya existe en el proyecto y se mantiene por coherencia.

`RuleServerChangesOn` es una sealed class con cantidad; sus etiquetas de opción (`Every N`, `1st once, then every N`) se quedan en la pantalla porque describen una opción compuesta, no un valor de entidad reutilizado.

### 3. Formulario de preferencias compartido

Se extrae un composable `PreferencesForm` en `ui/components/preferences/` que recibe `PreferencesDataStore` y `(PreferencesDataStoreEvent) -> Unit`, y renderiza idioma, tema, altura y peso con sus recursos. `SettingsScreen` y `OnBoardingSettingsScreen` lo reutilizan; el onboarding mantiene su título y su botón fuera del formulario.

Esto elimina las cuatro listas duplicadas (`languageOptions`, `themeOptions`, `heightOptions`, `weightOptions`) y garantiza que ambas pantallas usen exactamente las mismas etiquetas. Alternativa considerada: solo sustituir literales en cada pantalla; se descarta porque deja la duplicación y permite que las etiquetas diverjan.

### 4. Mensaje de lista vacía como frase completa

`textEmptyListAction` deja de recibir una frase con `+` y dividirla. Pasa a recibir `title`, `actionText` (frase completa) e `icon`, y renderiza el icono junto a la frase sin partir el texto. Los recursos quedan como `no_players_yet` = “No players yet” y `tap_to_add_player` = “Tap the + button to add a player” (y equivalentes para reglas).

Alternativa considerada: usar `AnnotatedString` con contenido inline para colocar el icono dentro de la frase. Se descarta porque exigiría marcadores dentro de recursos traducibles y es más frágil que mostrar el icono junto al texto.

### 5. Confirmación de borrado con un único recurso formateado

El diálogo de borrado usa `delete_confirmation_title` = “Permanently delete %1$s?” y `delete_confirmation_body`, sustituyendo la concatenación de prefijo + nombre + `?` por un solo texto con placeholder. El nombre se limita a dos líneas con elipsis. Alternativa considerada: mantener prefijo y `?` como recursos separados; se descarta porque una frase partida no se traduce bien y un recurso que solo contiene `?` no aporta nada.

### 6. Formatos de fecha desde recursos

`FormDateField` recibe el patrón desde `date_input_pattern` y muestra `date_input_hint` como placeholder, de modo que patrón y pista sean coherentes y localizables. `PlayerFullProfileCard` usa `date_display_pattern` para la fecha de nacimiento y `player_age_with_birthdate` para componer edad y fecha. Los patrones siguen siendo los actuales (`MM/dd/yyyy` y `yyyy/MM/dd`) para no cambiar el comportamiento observable.

### 7. Unidades inyectadas en las transformaciones

`HeightVisualTransformation` y `WeightVisualTransformation` pierden el valor por defecto `cm`/`kg`. El composable que las crea pasa `stringResource(R.string.unit_centimeters)` o `stringResource(R.string.unit_kilograms)`. Alternativa considerada: leer recursos dentro de la transformación; se descarta porque no es un contexto Compose y obligaría a pasar `Context`.

### 8. Accesibilidad: descripciones desde recursos y sin duplicar texto visible

Cada `contentDescription` que aporte información pasa a un recurso (`content_description_settings`, `content_description_navigate_back`, `content_description_toggle_favourite`, etc.). Los iconos que acompañan a un texto ya visible (por ejemplo, el icono de revés junto a su etiqueta) se marcan como decorativos con `contentDescription = null`. Se corrige el icono de revés, que hoy anuncia `Male`.

## Risks / Trade-offs

- **Formato incorrecto de placeholders** (`%d` con un `String` o viceversa) puede lanzar una excepción en tiempo de ejecución → se revisa el tipo de cada argumento y se compila antes de continuar; los textos con cantidad usan `<plurals>`/`%d` y los de nombre usan `%s`.
- **Añadir `R` a enums de dominio** acopla el dominio a Android → se acepta porque `Country` y `AppLanguage` ya lo hacen y evita duplicación; si en el futuro se extrae el dominio, se podrá sustituir por un mapper.
- **Cambios visuales menores** por la frase completa de listas vacías y el título de borrado → se revisan las pantallas afectadas y se mantiene el estilo actual (iconos, tamaños y jerarquía).
- **Recursos sin traducción en `values-es`** mostrarán el texto por defecto → es el comportamiento pedido y no bloquea la compilación.
- **Recursos con apóstrofos o comillas** deben escaparse en XML → se compila y se corrige cualquier error de `AAPT`.
- **Duplicación residual** en textos que se pasan como `String` entre pantallas → se mantiene la API actual de `MainTopAppBar`/`OnBoardingScreenContent`, pero los wrappers pasan `stringResource(...)` en lugar de literales.

## Migration Plan

No hay migración de datos ni de esquema. La implementación se hará por grupos (recursos base, enums, componentes, pantallas) compilando después de cada grupo. Si algo falla, el cambio se puede revertir por archivos con Git sin afectar a la base de datos ni a las preferencias.

## Open Questions

Ninguna que cambie el alcance. La aplicación efectiva de las preferencias de altura/peso queda fuera de este cambio y se resolverá en la tarea existente del `TODO.txt`.
