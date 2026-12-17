# Proposal

## Why

El formulario compartido de crear/editar regla funciona, pero su implementación repite la misma estructura dos veces: `EditOrNewRuleUiState` declara diez campos para las reglas de set globales y otros diez idénticos para las del set decisivo, `EditOrNewRuleViewModel` mantiene veinte setters casi iguales y la pantalla pasa veintidós parámetros a `SetsSection` desde dos llamadas que solo cambian los nombres de los campos. Esa duplicación hace que cualquier ajuste en las reglas de set haya que aplicarlo en dos sitios y que cueste ver qué comportamiento es realmente distinto entre el set normal y el decisivo.

El cambio consolida esa estructura sin alterar la funcionalidad: un único modelo de reglas de set reutilizado por ambos casos, un único conjunto de callbacks y una única sección de UI, con los mapeos a la entidad `Rule` aislados y probados.

## What Changes

- Extraer `SetRulesFormState` con los diez valores de un bloque de reglas de set (`setType`, `gamesPerSet`, `onGameDeuce`, `setDecider`, `pointsPerTiebreak`, `tiebreakDecider`, orden y cantidad de cambio de saque de sets y de tiebreaks).
- Sustituir en `EditOrNewRuleUiState` los veinte campos duplicados por dos instancias: `globalSetRules` y `decidingSetRules`, con los mismos valores por defecto que hoy.
- Modelar el orden de cambio de saque como un enum de UI (`ServerChangesOrder`) más su cantidad, en lugar de guardar un `RuleServerChangesOn` con una cantidad que luego se ignora y otra cantidad aparte.
- Reemplazar los veinte setters de reglas de set por un único grupo de diez callbacks (`SetRulesFormCallbacks`), construido una vez para el set global y otra para el decisivo. Los setters de nombre, cantidad/tipo de sets y set decisivo se mantienen.
- Extraer los mapeos `SetRulesFormState -> SetRules` y `SetRules -> SetRulesFormState` a un archivo de mappers del paquete, conservando exactamente el anulado de campos irrelevantes y los valores por defecto actuales al cargar una regla.
- Reducir `SetsSection` a recibir el estado, los callbacks y si es el set decisivo; eliminar los veintidós parámetros y unificar las dos llamadas. Extraer la construcción de opciones de los segmentados a helpers para que el composable se lea de arriba abajo.
- Simplificar `EditOrNewRuleViewModel`: un solo campo validado en `validateForm()` (nombre), guardado en una función `saveRule()`, carga inicial en una función `loadRule()` y límites numéricos en un objeto compartido por ViewModel y pantalla.
- Añadir tests unitarios de los mapeos y de la lógica pura de límites/cantidad de sets, sin tocar la UI.

No cambia el comportamiento observable: mismos campos, mismas reglas de visibilidad condicional, mismos límites, misma validación, misma persistencia, mismos mensajes y misma navegación.

## Capabilities

### New Capabilities

- Ninguna. Es un refactor interno sin cambios de comportamiento, por lo que el cambio declara `skip_specs: true` y no crea ni modifica specs.

### Modified Capabilities

- Ninguna. `ui-text-resources`, `operation-feedback` y `detail-top-app-bar` mantienen sus requisitos; el formulario sigue usando los mismos recursos, mensajes y barra superior.

## Impact

- **Estado y modelo de formulario**: `EditOrNewRuleUiState.kt` más los nuevos `SetRulesFormState.kt` (estado, `ServerChangesOrder`, callbacks) y `EditOrNewRuleMappers.kt` en el paquete `edit_or_new_rule`.
- **ViewModel**: `EditOrNewRuleViewModel.kt`, conservando el constructor, la `Factory`, el flujo de validación/guardado y los efectos.
- **Pantalla**: `EditOrNewRuleScreen.kt`, conservando la firma pública que usan `NewRuleScreen` y `EditRuleScreen`.
- **Tests**: nuevos tests unitarios para mappers y límites en `app/src/test/.../edit_or_new_rule`.
- **Sin cambios** en entidades de Room, modelos de dominio, repositorios, navegación, recursos de cadena, pantallas contenedoras ni en el formulario de jugador.
- **Verificación**: compilación, tests unitarios y prueba manual de crear/editar regla con ambas variantes de set, set decisivo, validación de nombre y cambio de orden de saque.
