# Tasks

## 1. Modelo de reglas de set y límites

- [x] 1.1 Crear `app/src/main/java/com/guimor/tennisumpire/ui/screen/shared_screen/edit_or_new_rule/SetRulesFormState.kt` con `SetRulesFormState`, `ServerChangesOrder`, `SetRulesFormCallbacks` y las factorías `globalDefaults()`/`decidingDefaults()`; verificar con `./gradlew :app:compileDebugKotlin` que el archivo compila y que los valores por defecto coinciden con los actuales (7 puntos en global, 10 en decisivo, orden/cantidad de saque 1 y 2).
- [x] 1.2 Crear `RuleFormLimits.kt` en el mismo paquete con las fórmulas actuales de `MIN_NUMBER`, `MAX_NUMBER`, `canDecrementNumber`, `canIncrementNumber`, `canDecrementSets`, `canIncrementSets` y `setsStep`; verificar con `./gradlew :app:compileDebugKotlin` y comparar cada fórmula con la implementación actual del ViewModel.
- [x] 1.3 Añadir `app/src/test/java/com/guimor/tennisumpire/ui/screen/shared_screen/edit_or_new_rule/RuleFormLimitsTest.kt` cubriendo los límites 1..21 y la cantidad de sets en `BEST_OF` (paso 2, permite 21 desde 19) y `FIXED_QUANTITY` (paso 1); verificar con `./gradlew :app:testDebugUnitTest --tests "*RuleFormLimitsTest"`.

## 2. Mapeos entre formulario y entidad

- [x] 2.1 Crear `EditOrNewRuleMappers.kt` en el paquete con `SetRulesFormState.toSetRules()` y `SetRules.toFormState(defaultPointsPerTiebreak)`, replicando el anulado actual de campos (juegos solo en `GAMES`, puntos/decider solo si `setDecider == TIEBREAK`, servidor de tiebreaks si `GAMES` no aplica pero `TIEBREAK` sí) y documentando con un comentario por qué se conserva esa asimetría; verificar con `./gradlew :app:compileDebugKotlin`.
- [x] 2.2 Añadir `EditOrNewRuleMappersTest.kt` con casos para `GAMES` + decider `TIEBREAK`, `GAMES` + `TWO_GAMES_DIFFERENCE`, `TIEBREAK` + decider no tiebreak, relleno de valores por defecto y conservación de orden/cantidad de cambio de saque; verificar con `./gradlew :app:testDebugUnitTest --tests "*EditOrNewRuleMappersTest"`.

## 3. Migración del estado, el ViewModel y la pantalla

- [x] 3.1 Sustituir en `EditOrNewRuleUiState.kt` los campos `ruleGlobal*`/`ruleDeciding*` por `globalSetRules: SetRulesFormState = SetRulesFormState.globalDefaults()` y `decidingSetRules: SetRulesFormState = SetRulesFormState.decidingDefaults()`, conservando `ruleName`, `ruleSetsQuantityType`, `ruleSetsQuantity`, `areDecidingSetRulesDifferent` y `favourite`; verificar con `rg -n "ruleGlobal|ruleDeciding" EditOrNewRuleUiState.kt` que no quedan campos duplicados.
- [x] 3.2 Reescribir `EditOrNewRuleViewModel.kt`: construir `globalSetRulesCallbacks`/`decidingSetRulesCallbacks` con `updateGlobalSetRules`/`updateDecidingSetRules`, eliminar los veinte setters de reglas de set y los cuatro métodos `can*`, usar `toSetRules()`/`toFormState()` en `buildRule()`/`loadRule()`, extraer `saveRule()` y simplificar `validateForm()` al único campo validado; verificar con `rg -n "ruleGlobal|ruleDeciding|canIncrement|canDecrement|getCleanedSetRules"` en el paquete que no quedan referencias y revisar que la lógica de `setSetsQuantityType`/`setSetsQuantity` conserva la paridad y el apagado del set decisivo.
- [x] 3.3 Actualizar `EditOrNewRuleScreen.kt`: usar `RuleFormLimits` en el picker de sets, reducir las dos llamadas a `SetsSection(isDecidingSet, setRules, callbacks)`, cambiar la firma de `SetsSection` para recibir `SetRulesFormState` + `SetRulesFormCallbacks` y extraer las listas de opciones a un helper composable; verificar con `./gradlew :app:compileDebugKotlin` y con `rg -n "ruleGlobal|ruleDeciding" app/src/main/java/com/guimor/tennisumpire/ui/screen/shared_screen/edit_or_new_rule` que no quedan referencias al estado plano.

## 4. Verificación funcional e integración

- [x] 4.1 Ejecutar `./gradlew :app:assembleDebug` y `./gradlew :app:testDebugUnitTest`; confirmar que la app compila y que los tests existentes y los nuevos pasan.
- [x] 4.2 Crear una regla con set `GAMES`, decider `TIEBREAK`, orden de saque de sets y tiebreaks cambiado y cantidades distintas de 1/2; guardar y reabrirla para confirmar que todos los valores se conservan igual que antes del refactor.
- [x] 4.3 Crear una regla con set `TIEBREAK` y otra con `GAMES` + `TWO_GAMES_DIFFERENCE`; confirmar que se muestran y se guardan los mismos campos que antes, incluido el caso límite de puntos de tiebreak con decider no tiebreak.
- [x] 4.4 Activar el set decisivo, cambiar sus valores y guardar; después cambiar la cantidad de sets a 1 o el tipo a `FIXED_QUANTITY` y confirmar que el set decisivo se desactiva y no se guarda, como hasta ahora.
- [x] 4.5 Intentar guardar con el nombre vacío estando al final del formulario; confirmar que se marca el error, la pantalla se desplaza al nombre y no se guarda. Repetir con un nombre válido y confirmar el mensaje de creado/actualizado y la vuelta atrás.
- [x] 4.6 Ejecutar `openspec validate simplify-edit-or-new-rule --strict` y confirmar que el cambio y sus artefactos son válidos.

## Workflow follow-up

- Archivar el cambio cuando la implementación y la verificación estén completas y el proyecto lo requiera.
