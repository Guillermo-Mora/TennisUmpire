# Design

## Context

Ver `proposal.md` — Why. El estado actual que condiciona el diseño:

- `EditOrNewRuleUiState` declara veinte campos de reglas de set: diez para el set global (`ruleGlobal*`) y diez para el decisivo (`ruleDeciding*`), con la misma forma y solo diferencias de valor por defecto.
- `EditOrNewRuleViewModel` expone veinte setters de una línea, dos setters de cantidad de sets que mezclan `uiState.value` dentro de `_uiState.update`, y dos funciones de mapeo a `SetRules` con diez parámetros cada una.
- `EditOrNewRuleScreen` construye dos `SetsSection` casi idénticas con veintidós argumentos cada una. La única diferencia es qué campos y setters se pasan.
- `RuleServerChangesOn` se guarda en el UiState con una cantidad fija (1 o 2) y, en paralelo, la cantidad real vive en otro campo. El segmentado compara por igualdad, por eso no se puede guardar directamente la cantidad real en el objeto.
- La pantalla se usa desde `NewRuleScreen` y `EditRuleScreen`; ambos pasan `onNavigateBack`, el ViewModel, `title` y `buttonText`. Esa firma no debe cambiar.
- El proyecto usa JUnit 4 para tests unitarios y no tiene tests del formulario de reglas.

## Goals / Non-Goals

**Goals:**

- Representar las reglas de un set una sola vez y reutilizar esa representación para el set global y el decisivo.
- Dejar la pantalla con una única `SetsSection` y una llamada corta por cada set.
- Aislar la conversión entre el formulario y la entidad `Rule` en funciones puras y testeables.
- Reducir el ViewModel a: cargar, validar, guardar y actualizar estado.
- Conservar exactamente la funcionalidad actual, incluidos los valores por defecto, los límites de los pickers, el anulado de campos al guardar y los mensajes.

**Non-Goals:**

- Cambiar el comportamiento visible, los textos, el orden de los campos, los estilos o la navegación.
- Añadir validaciones nuevas o corregir la asimetría actual del mapeo de tiebreaks (se documenta y se replica).
- Modificar entidades de Room, modelos de dominio, repositorios o pantallas contenedoras.
- Crear un framework genérico de formularios para toda la app.
- Cambiar la firma pública de `EditOrNewRuleScreen` ni la `Factory` del ViewModel.

## Decisions

### 1. `SetRulesFormState` como única representación de un bloque de reglas de set

Se crea `SetRulesFormState.kt` con:

```kotlin
data class SetRulesFormState(
    val setType: RuleSetType = RuleSetType.GAMES,
    val gamesPerSet: Int = 6,
    val onGameDeuce: RuleOnGameDeuce = RuleOnGameDeuce.ADVANTAGE,
    val setDecider: RuleSetDecider = RuleSetDecider.TIEBREAK,
    val pointsPerTiebreak: Int = 7,
    val tiebreakDecider: RuleTiebreakDecider = RuleTiebreakDecider.TWO_POINTS_DIFFERENCE,
    val setsServerChangesOrder: ServerChangesOrder = ServerChangesOrder.EVERY_QUANTITY,
    val setsServerChangesQuantity: Int = 1,
    val tiebreaksServerChangesOrder: ServerChangesOrder = ServerChangesOrder.ONE_THEN_EVERY_QUANTITY,
    val tiebreaksServerChangesQuantity: Int = 2,
) {
    companion object {
        fun globalDefaults(): SetRulesFormState = SetRulesFormState()
        fun decidingDefaults(): SetRulesFormState =
            SetRulesFormState(pointsPerTiebreak = 10)
    }
}
```

`EditOrNewRuleUiState` pasa a tener `globalSetRules: SetRulesFormState = SetRulesFormState.globalDefaults()` y `decidingSetRules: SetRulesFormState = SetRulesFormState.decidingDefaults()`, además de los campos de nivel superior que no pertenecen a un set: `ruleName`, `ruleSetsQuantityType`, `ruleSetsQuantity`, `areDecidingSetRulesDifferent` y `favourite`.

Se conservan los nombres de los campos de nivel superior para que la pantalla y el ViewModel sigan leyéndose igual y el diff se concentre en la duplicación que se elimina.

Alternativas consideradas:

- **Mantener los veinte campos planos**: es el problema actual; cualquier campo nuevo de un set hay que añadirlo dos veces.
- **Una clase anidada distinta para global y decisiva**: duplicaría la definición y los mapeos; ambas secciones tienen exactamente las mismas reglas.
- **Jerarquía con herencia o interfaces**: no aporta nada a un `data class` de estado inmutable y complica el `copy`.

### 2. `ServerChangesOrder` + cantidad en lugar de `RuleServerChangesOn` en el estado de UI

Se añade un enum de UI:

```kotlin
enum class ServerChangesOrder {
    EVERY_QUANTITY,
    ONE_THEN_EVERY_QUANTITY;

    fun toRuleServerChangesOn(quantity: Int): RuleServerChangesOn = when (this) {
        EVERY_QUANTITY -> RuleServerChangesOn.EveryQuantity(quantity)
        ONE_THEN_EVERY_QUANTITY -> RuleServerChangesOn.OneThenEveryQuantity(quantity)
    }

    companion object {
        fun from(ruleServerChangesOn: RuleServerChangesOn): ServerChangesOrder = when (ruleServerChangesOn) {
            is RuleServerChangesOn.EveryQuantity -> EVERY_QUANTITY
            is RuleServerChangesOn.OneThenEveryQuantity -> ONE_THEN_EVERY_QUANTITY
        }
    }
}
```

El segmentado usa `ServerChangesOrder` como valor y compara por igualdad; la cantidad vive en su propio campo. Así se elimina el objeto `RuleServerChangesOn` con cantidad ficticia que hoy convive con la cantidad real.

Alternativas consideradas:

- **Seguir guardando `RuleServerChangesOn` y añadir `withQuantity`**: el segmentado compara el objeto completo contra las opciones canónicas (`EveryQuantity(1)` / `OneThenEveryQuantity(2)`), así que una cantidad real distinta dejaría de coincidir y se perdería la selección. Habría que normalizar la opción seleccionada antes de pasarla, que es más frágil que separar orden y cantidad.
- **Cambiar `FormSingleChoiceSegmentedButtonRow` para aceptar un predicado de selección**: afecta a un componente compartido por otras pantallas y queda fuera del alcance.
- **Un booleano `isOneThenEvery`**: funciona, pero el enum expresa mejor las dos variantes y permite un `when` exhaustivo.

### 3. `SetRulesFormCallbacks` construido una vez por destino

Se define en el mismo archivo:

```kotlin
data class SetRulesFormCallbacks(
    val onSetTypeChange: (RuleSetType) -> Unit,
    val onGamesPerSetChange: (Int) -> Unit,
    val onGameDeuceChange: (RuleOnGameDeuce) -> Unit,
    val onSetDeciderChange: (RuleSetDecider) -> Unit,
    val onPointsPerTiebreakChange: (Int) -> Unit,
    val onTiebreakDeciderChange: (RuleTiebreakDecider) -> Unit,
    val onSetsServerChangesOrderChange: (ServerChangesOrder) -> Unit,
    val onSetsServerChangesQuantityChange: (Int) -> Unit,
    val onTiebreaksServerChangesOrderChange: (ServerChangesOrder) -> Unit,
    val onTiebreaksServerChangesQuantityChange: (Int) -> Unit,
)
```

En el ViewModel, dos funciones privadas actualizan cada instancia:

```kotlin
private fun updateGlobalSetRules(transform: (SetRulesFormState) -> SetRulesFormState) {
    _uiState.update { it.copy(globalSetRules = transform(it.globalSetRules)) }
}

private fun updateDecidingSetRules(transform: (SetRulesFormState) -> SetRulesFormState) {
    _uiState.update { it.copy(decidingSetRules = transform(it.decidingSetRules)) }
}

private fun setRulesCallbacks(
    update: ((SetRulesFormState) -> SetRulesFormState) -> Unit,
): SetRulesFormCallbacks = SetRulesFormCallbacks(
    onSetTypeChange = { value -> update { it.copy(setType = value) } },
    onGamesPerSetChange = { value -> update { it.copy(gamesPerSet = value) } },
    // ...
)

val globalSetRulesCallbacks = setRulesCallbacks(::updateGlobalSetRules)
val decidingSetRulesCallbacks = setRulesCallbacks(::updateDecidingSetRules)
```

Los diez callbacks se definen una sola vez y se instancian dos veces. La pantalla no conoce `copy` ni los nombres de los campos; solo invoca callbacks.

Alternativas consideradas:

- **Veinte setters públicos**: es la situación actual; mucho ruido y dos sitios que mantener.
- **Un único `updateSetRules(target, transform)` público**: obliga a la pantalla a construir el `copy`, esparciendo el conocimiento de la forma del estado en la UI.
- **Pasar las diez funciones sueltas a `SetsSection`**: reproduce los veintidós parámetros con otro nombre.

### 4. Mapeos puros en `EditOrNewRuleMappers.kt`

Se extraen dos funciones:

- `SetRulesFormState.toSetRules(): SetRules`.
- `SetRules.toFormState(defaultPointsPerTiebreak: Int = 7): SetRulesFormState`.

`toSetRules()` conserva literalmente las condiciones actuales:

- `gamesPerSet`, `onGameDeuce`, `setDecider` y `setsServerChangesOn` solo si `setType == GAMES`.
- `pointsPerTiebreak` y `tiebreakDecider` solo si `setDecider == TIEBREAK`.
- `tiebreaksServerChangesOn` si `setType == TIEBREAK || setDecider == TIEBREAK`.

La asimetría entre las dos últimas condiciones es deliberada: hoy el mapeo anula los puntos del tiebreak cuando el tipo de set es `TIEBREAK` pero el decider quedó en `TWO_GAMES_DIFFERENCE`. Aunque pueda parecer un caso límite, este cambio no lo corrige para no alterar el comportamiento; los tests lo fijan explícitamente.

`toFormState()` aplica los mismos valores por defecto que el bloque `init` actual (`gamesPerSet ?: 6`, `onGameDeuce ?: ADVANTAGE`, etc.) y recibe el valor por defecto de `pointsPerTiebreak` para que el set global use 7 y el decisivo use 10.

`EditOrNewRuleViewModel` conserva un `buildRule()` privado que compone la entidad:

```kotlin
Rule(
    uid = ruleUid ?: 0,
    name = uiState.ruleName.value,
    setsQuantityType = uiState.ruleSetsQuantityType,
    setsQuantity = uiState.ruleSetsQuantity,
    setRules = uiState.globalSetRules.toSetRules(),
    decidingSetRules = if (uiState.areDecidingSetRulesDifferent) uiState.decidingSetRules.toSetRules() else null,
    favourite = uiState.favourite,
)
```

Alternativas consideradas:

- **Dejar los mapeos en el ViewModel**: mantiene el ViewModel largo y hace que la lógica de anulado solo se pueda probar instanciando el ViewModel y sus dependencias.
- **Meter los mapeos en `SetRulesFormState`**: mezcla estado de UI con la entidad de Room; un archivo de mappers deja explícita la frontera.
- **Corregir la asimetría de tiebreaks**: cambiaría el resultado guardado en un caso alcanzable; queda fuera de un refactor sin cambios de comportamiento.

### 5. `SetsSection` con estado + callbacks y límites compartidos

La sección pasa a:

```kotlin
@Composable
private fun SetsSection(
    isDecidingSet: Boolean,
    setRules: SetRulesFormState,
    callbacks: SetRulesFormCallbacks,
)
```

Las dos llamadas quedan en:

```kotlin
SetsSection(
    isDecidingSet = false,
    setRules = uiState.globalSetRules,
    callbacks = viewModel.globalSetRulesCallbacks,
)
// ...
if (uiState.areDecidingSetRulesDifferent) {
    SetsSection(
        isDecidingSet = true,
        setRules = uiState.decidingSetRules,
        callbacks = viewModel.decidingSetRulesCallbacks,
    )
}
```

La construcción de las cinco listas de opciones de los segmentados se extrae a un helper composable `setRulesOptions()` que devuelve un `SetRulesOptions` privado. No se cachea con `remember`: las opciones dependen de `stringResource`, y el coste de reconstruir listas pequeñas en cada recomposición es despreciable frente al riesgo de congelar textos si cambia la configuración.

Los límites numéricos salen del ViewModel a un objeto puro `RuleFormLimits`:

```kotlin
object RuleFormLimits {
    const val MIN_NUMBER = 1
    const val MAX_NUMBER = 21

    fun canDecrementNumber(value: Int): Boolean = value > MIN_NUMBER
    fun canIncrementNumber(value: Int): Boolean = value < MAX_NUMBER
    fun canDecrementSets(value: Int, type: RuleSetsQuantityType): Boolean =
        if (type == RuleSetsQuantityType.BEST_OF) value - 1 > MIN_NUMBER else value > MIN_NUMBER
    fun canIncrementSets(value: Int, type: RuleSetsQuantityType): Boolean =
        if (type == RuleSetsQuantityType.BEST_OF) value + 1 < MAX_NUMBER else value < MAX_NUMBER
    fun setsStep(type: RuleSetsQuantityType): Int =
        if (type == RuleSetsQuantityType.BEST_OF) 2 else 1
}
```

La pantalla usa `RuleFormLimits` directamente; el ViewModel deja de exponer `canIncrementNumber`, `canDecrementNumber`, `canIncrementSets` y `canDecrementSets`, que hoy solo usa esta pantalla. Las fórmulas se copian tal cual, incluido el hecho de que `BEST_OF` permite llegar a 21 con pasos de 2 desde un valor impar.

Alternativas consideradas:

- **Mantener los veintidós parámetros**: es el problema que se quiere eliminar.
- **Pasar un `Modifier` o un objeto de configuración genérico**: no reduce el acoplamiento; solo cambia la forma del argumento.
- **Dejar los límites en el ViewModel**: la pantalla seguiría necesitando cuatro referencias a métodos y el ViewModel conservaría responsabilidad de presentación.

### 6. ViewModel lineal: cargar, validar, guardar

- El bloque `init` se sustituye por `init { ruleUid?.let { loadRule(it) } }` y una función privada `loadRule(ruleUid)` que hace la consulta y actualiza el estado usando `toFormState()`.
- `validateForm()` valida solo el nombre. Al haber un único campo validado, se elimina la variable `firstErrorFieldID` y el patrón de acumulación:
  ```kotlin
  fun validateForm(): EditOrNewRuleRequestableFieldIDs? =
      if (validateRuleName()) EditOrNewRuleRequestableFieldIDs.RULE_NAME
      else {
          saveRule()
          null
      }
  ```
  Se mantiene el enum para que la pantalla siga resolviendo el `BringIntoViewRequester` sin cambios.
- El bloque de guardado se mueve a `saveRule()`, con el mismo `viewModelScope.launch`, el mismo `OperationResult` y los mismos mensajes/efectos.
- `setSetsQuantityType` y `setSetsQuantity` siguen siendo públicos y conservan su lógica, pero leen `state` en lugar de `uiState.value` dentro del `update`.
- Los setters de reglas de set desaparecen; los reemplazan los callbacks.

Alternativas consideradas:

- **Mantener el patrón de acumulación de errores**: con un solo campo validado es código muerto que sugiere una capacidad que el formulario no tiene. Si en el futuro se añaden campos, se recupera el patrón en ese momento.
- **Mover el guardado a un caso de uso**: cambiaría la arquitectura y el alcance; el repositorio ya se inyecta y el ViewModel es el punto actual de guardado.

### 7. Tests unitarios de la lógica extraída

Se añaden tests JUnit 4 en `app/src/test/java/com/guimor/tennisumpire/ui/screen/shared_screen/edit_or_new_rule/`:

- `EditOrNewRuleMappersTest`: mapeo de `GAMES` con decider `TIEBREAK`, `GAMES` con `TWO_GAMES_DIFFERENCE`, `TIEBREAK` con decider no tiebreak (asimetría actual), relleno de valores por defecto y conservación de orden/cantidad de cambio de saque.
- `RuleFormLimitsTest`: límites de los pickers numéricos y de la cantidad de sets en `BEST_OF` y `FIXED_QUANTITY`, incluido el paso de 2.

No se añaden dependencias de test; el proyecto ya usa JUnit 4.

## Risks / Trade-offs

- **Deriva de comportamiento al reescribir los mapeos** → los tests fijan los tres casos de anulado y los valores por defecto; además se compara manualmente una regla guardada antes y después en las variantes `GAMES`/`TIEBREAK` y con/sin set decisivo.
- **La asimetría de `pointsPerTiebreak` se conserva y puede parecer un bug** → se documenta en el mapeo y en el test; corregirla sería un cambio funcional separado.
- **Cambiar los nombres de los campos del UiState rompe la pantalla** → el compilador lo detecta de inmediato; la firma pública de la pantalla y la `Factory` no cambian, así que `NewRuleScreen` y `EditRuleScreen` no se tocan.
- **`ServerChangesOrder` cambia la representación del orden de saque** → el round-trip `SetRules -> toFormState -> toSetRules` se prueba, y el segmentado usa igualdad estable.
- **Los callbacks se crean en el ViewModel y la pantalla los recibe como referencia** → se construyen una sola vez por instancia de ViewModel; no se recrean en cada recomposición.
- **El refactor no está cubierto por un spec de comportamiento (`skip_specs: true`)** → la red de seguridad son los tests de mappers/límites y la verificación manual de los escenarios de crear/editar; el proposal y las tareas enumeran lo que no debe cambiar.
- **Extraer las opciones a un helper composable puede tentar a cachearlas con `remember`** → se deja sin cachear a propósito para que los recursos se resuelvan en cada recomposición.

## Migration Plan

No hay migración de datos ni cambios de esquema. El cambio se despliega en un único PR y se revierte restaurando los archivos del paquete `edit_or_new_rule`. La verificación se hace con `./gradlew :app:compileDebugKotlin`, `./gradlew :app:testDebugUnitTest`, `./gradlew :app:assembleDebug` y prueba manual de crear/editar regla con `GAMES`/`TIEBREAK`, set decisivo activado/desactivado, nombre vacío y cambio de orden/cantidad de saque.

## Open Questions

Ninguna.
