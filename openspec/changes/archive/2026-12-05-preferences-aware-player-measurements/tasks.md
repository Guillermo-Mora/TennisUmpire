# Tasks

## 1. Modelo de dominio y conversión

- [x] 1.1 Renombrar `Height` a `METERS`/`FEET` y añadir a `Height` y `Weight` el recurso de
  símbolo (`m`, `ft`, `kg`, `lb`) y las conversiones hacia/desde la unidad canónica; verificar
  que el proyecto compila con `./gradlew :app:compileDebugKotlin`.
- [x] 1.2 Implementar la utilidad pura de conversión y formato con factores exactos
  (`0.3048` m/pie y `0.45359237` kg/lb), `DecimalFormat("#0.##")` con `HALF_UP` y locale, y
  parseo que acepte `.` y `,`; verificar con tests L1 de conversión en ambos sentidos.
- [x] 1.3 Añadir tests L1 de formato para máximo dos decimales, ceros sobrantes eliminados,
  locale español (coma) y locale inglés (punto); verificar con
  `./gradlew :app:testDebugUnitTest --tests "*Measurement*"`.

## 2. Compatibilidad de preferencias

- [x] 2.1 Actualizar `UserPreferencesRepository` para mapear `CENTIMETERS` → `METERS` e
  `INCHES` → `FEET` al leer DataStore, manteniendo los valores por defecto para datos
  desconocidos; verificar con tests L1 del mapeo de alias.
- [x] 2.2 Actualizar `DataStore` y las etiquetas de `PreferencesForm` para que los formatos se
  presenten como metros/pies y kilogramos/libras; verificar que los tests de preferencias
  pasan y que la pantalla de Ajustes compila.

## 3. Migración de Room a metros

- [x] 3.1 Subir `AppDatabase` a `version = 2`, añadir `Migration(1, 2)` con
  `UPDATE player SET height = height / 100.0 WHERE height IS NOT NULL` y registrarla en
  `AppModuleImpl`; verificar que `./gradlew :app:compileDebugKotlin` regenera
  `app/roomSchemas/.../2.json`.
- [x] 3.2 Añadir un test de migración con `MigrationTestHelper` que compruebe 183 → 1,83,
  altura nula → nula y peso intacto; verificar con `./gradlew :app:connectedDebugAndroidTest`
  en un dispositivo/emulador disponible.
- [x] 3.3 Actualizar `PlayerBuilder` y los datos de preview para que las alturas de ejemplo
  estén en metros (por ejemplo 1,79) y el peso en kilogramos; verificar que los tests que usan
  el builder siguen pasando.

## 4. Formulario de jugador

- [x] 4.1 Añadir `heightFormat` y `weightFormat` a `EditOrNewPlayerUiState` y hacer que el
  ViewModel reciba el locale activo y las preferencias; verificar con un test L2 del estado
  inicial.
- [x] 4.2 Al cargar un jugador en modo edición, convertir metros → unidad configurada y
  rellenar los campos con el texto formateado; verificar con tests L2 para preferencias
  métricas e imperiales.
- [x] 4.3 Convertir el texto del formulario a metros/kilogramos en `PlayerFormMapper.toPlayer`
  aceptando `.` y `,`; verificar con tests L1 del mapper para entrada métrica e imperial.
- [x] 4.4 Actualizar `EditOrNewPlayerScreen`, las transformaciones visuales y los placeholders
  para usar `m`/`ft` y `kg`/`lb` según el formato; verificar que la pantalla compila y que los
  símbolos mostrados coinciden con la preferencia.
- [x] 4.5 Añadir tests L2 del guardado con preferencia imperial y métrica, comprobando que el
  `Player` persistido queda en metros/kilogramos; verificar con
  `./gradlew :app:testDebugUnitTest --tests "*EditOrNewPlayerViewModelTest"`.

## 5. Perfil de jugador

- [x] 5.1 Combinar el flujo de preferencias en `PlayerProfileViewModel` y exponer
  `heightFormat`/`weightFormat` en `PlayerProfileUiState`; verificar con tests L2 de estado.
- [x] 5.2 Pasar los formatos por `DetailsTab` hasta `PlayerFullProfileCard` y mostrar altura y
  peso con la unidad y el formato correctos; verificar que el perfil compila y que los previews
  cubren metros y pies.
- [x] 5.3 Añadir tests L2 que comprueben que un cambio de preferencia actualiza los formatos
  del perfil sin volver a guardar al jugador; verificar con
  `./gradlew :app:testDebugUnitTest --tests "*PlayerProfileViewModelTest"`.

## 6. Recursos y textos

- [x] 6.1 Actualizar `values/strings.xml` y `values-es/strings.xml` con los símbolos `m`, `ft`,
  `kg`, `lb`, etiquetas metros/pies y placeholders acordes; verificar que no quedan referencias
  a `unit_centimeters`/`unit_inches` sin sustituir con `grep -rn "unit_centimeters\|unit_inches" app/src/main`.

## 7. Verificación de integración

- [x] 7.1 Ejecutar la suite completa `./gradlew :app:testDebugUnitTest` y corregir cualquier
  test existente afectado por el cambio de unidad canónica.
- [x] 7.2 Verificar manualmente el flujo: crear con metros/kg, cambiar a pies/lb, comprobar
  perfil y edición, y guardar de nuevo sin que los valores se deformen.
- [x] 7.3 Ejecutar `openspec validate preferences-aware-player-measurements --strict` y
  corregir avisos de la spec.

## Workflow follow-up

- Archivar el cambio cuando la revisión y la implementación estén completas.
