# Design

## Context

Ver `proposal.md` para la motivación. El estado actual relevante:

- `Player.height` y `Player.weight` son `Float?` en Room, sin unidad declarada.
- `Height` y `Weight` son enums de preferencia que hoy solo se guardan en DataStore; ninguna
  pantalla los consume para convertir valores.
- El formulario pinta `cm`/`kg` con `HeightVisualTransformation` y
  `WeightVisualTransformation`, y el perfil pinta siempre `cm`/`kg` en
  `PlayerFullProfileCard`.
- `PlayerFormMapper` convierte el texto del formulario a `Float` sin aplicar ninguna unidad.
- `AppDatabase` está en la versión 1 y exporta esquema en `app/roomSchemas`.

## Goals / Non-Goals

**Goals:**

- Una única verdad canónica en Room: metros y kilogramos.
- Una única utilidad de conversión y formato reutilizada por formulario y perfil.
- Compatibilidad con datos y preferencias ya guardados por versiones anteriores.
- Tests L1 de conversión/formato y L2 de los ViewModels afectados.

**Non-Goals:**

- Cambiar el esquema de columnas de Room (se mantienen `height` y `weight` como `REAL`).
- Añadir campos de pies + pulgadas separados; la altura imperial es un único número decimal
  en pies.
- Cambiar la validación de rangos biológicos (solo se mantiene "número mayor que cero").
- Internacionalizar el símbolo de unidad (`m`, `ft`, `kg`, `lb` son fijos).

## Decisions

### 1. Metro y kilogramo como unidades canónicas

`Player.height` pasa a interpretarse como metros y `Player.weight` sigue siendo kilogramos.
Toda conversión ocurre en los bordes: al cargar el formulario y al mapear el formulario a
`Player`.

- **Por qué**: el usuario pidió explícitamente metros en la base de datos y es la unidad que
  se muestra por defecto.
- **Alternativa descartada**: guardar centímetros y convertir solo al mostrar. Habría dejado
  la base de datos desalineada con la unidad por defecto y con el modelo mental del usuario.

### 2. Migración de Room 1 → 2 con transformación de datos

Se sube `AppDatabase` a `version = 2` y se registra una `Migration(1, 2)` que ejecuta:

```sql
UPDATE player SET height = height / 100.0 WHERE height IS NOT NULL
```

El peso no se toca. Se regenera `app/roomSchemas/.../2.json` y se añade la migración al
`Room.databaseBuilder` de `AppModuleImpl`.

- **Por qué**: `@AutoMigration` no puede transformar valores; una migración manual es la única
  forma segura de reinterpretar la columna sin perder datos.
- **Alternativa descartada**: asumir que no hay datos previos. La app ya tiene una versión
  publicable y el usuario confirmó que las preferencias se guardan; ignorar la migración
  corrompería alturas existentes (183 se leería como 183 m).

### 3. Enums `Height`/`Weight` con nombres de unidad reales

`Height` pasa a `METERS`/`FEET` y `Weight` se mantiene `KILOGRAMS`/`POUNDS`. Cada enum expone
su recurso de etiqueta, su recurso de símbolo y las funciones de conversión hacia/desde la
unidad canónica.

- **Por qué**: `CENTIMETERS`/`INCHES` mentirían sobre lo que el usuario introduce y ve.
- **Compatibilidad**: `UserPreferencesRepository` mapea los valores antiguos
  `CENTIMETERS` → `METERS` e `INCHES` → `FEET` al leer DataStore. Los valores desconocidos
  caen al formato por defecto.

### 4. Conversión y formato puros en dominio

Se añade un objeto de dominio (por ejemplo `MeasurementConversion`/`MeasurementFormatter`) con:

- Constantes exactas: `1 ft = 0.3048 m`, `1 lb = 0.45359237 kg`.
- `toCanonical(value, format)` y `fromCanonical(value, format)`.
- `format(value, locale)` con `DecimalFormat("#0.##")`, `RoundingMode.HALF_UP` y
  `DecimalFormatSymbols(locale)`, de modo que use el separador decimal del locale y no muestre
  ceros sobrantes.
- `parse(input)` que acepta `.` y `,` sustituyendo la coma por punto antes de `toDoubleOrNull`.

La conversión usa `Double` internamente y guarda `Float` para no acumular error de redondeo
antes de persistir. El redondeo a dos decimales se aplica solo al texto mostrado.

- **Por qué**: evita duplicar factores y garantiza que formulario y perfil redondeen igual.
- **Alternativa descartada**: formatear con `String.format("%.2f")`, que fija dos decimales,
  no respeta el locale de forma consistente y deja ceros sobrantes.

### 5. Locale activo inyectado

El ViewModel del formulario recibe el `Locale` activo (por defecto el de la app vía
`AppCompatDelegate.getApplicationLocales()[0] ?: Locale.getDefault()`). Las pantallas Compose
resuelven el locale con `LocalConfiguration.current.locales[0]`.

- **Por qué**: la app permite cambiar el idioma con `AppCompatDelegate`; usar
  `Locale.getDefault()` a secas ignoraría esa preferencia.
- **Testabilidad**: los tests L1/L2 pasan `Locale.US` o `Locale("es", "ES")` explícitamente.

### 6. El perfil recibe los formatos desde el ViewModel

`PlayerProfileViewModel` combina el flujo del jugador con
`UserPreferencesRepository.userUserPreferencesFlow` y expone `heightFormat` y `weightFormat`
en `PlayerProfileUiState`. `PlayerFullProfileCard` recibe ambos formatos y formatea los valores
con el locale de Compose.

- **Por qué**: el perfil ya observa datos de forma reactiva; añadir el flujo de preferencias
  hace que un cambio en Ajustes se refleje sin recargar la pantalla.
- **Alternativa descartada**: leer DataStore directamente desde el composable, que rompe el
  contrato de pantalla sin ViewModel y duplica la resolución de locale.

### 7. El formulario convierte al cargar y al guardar

- `EditOrNewPlayerUiState` añade `heightFormat` y `weightFormat`.
- Al inicializar en modo edición, el ViewModel convierte metros → unidad configurada y formatea
  el texto del campo.
- `PlayerFormMapper.toPlayer` convierte el texto introducido (en la unidad configurada) a
  metros/kilogramos antes de construir `Player`.
- `EditOrNewPlayerScreen` usa el símbolo del formato (`m`/`ft`, `kg`/`lb`) en
  `HeightVisualTransformation`, `WeightVisualTransformation` y placeholders.
- La validación existente de "número mayor que cero" se mantiene; el parseo acepta ambos
  separadores.

- **Por qué**: mantiene el formulario como única entrada de datos y deja el mapeo como punto
  único de conversión antes de persistir.

### 8. Recursos y textos

Se sustituyen los símbolos `cm` por `m` y se añaden `ft` y `lb`. Los placeholders pasan a
reflejar la unidad (`1,85 m` / `6,01 ft`, `75,25 kg` / `125,23 lb`) y las etiquetas de
preferencia pasan a "Metros"/"Pies". Los textos existentes de `values-es` se actualizan igual.

- **Por qué**: el usuario pidió que `strings.xml` represente correctamente metros y pies.

## Risks / Trade-offs

- **Precisión `Float` en metros** → Un valor como 1,83 m se representa con error binario
  mínimo. Mitigación: convertir con `Double`, redondear solo al mostrar y no comparar floats
  por igualdad en tests; usar tolerancia.
- **Doble migración de altura** → Si la migración se ejecutara dos veces, dividiría por 100 de
  nuevo. Mitigación: Room garantiza una sola ejecución por versión; los tests de migración
  verifican 1 → 2.
- **Preferencias antiguas** → Renombrar los enums sin alias haría que `CENTIMETERS`/`INCHES`
  cayeran al valor por defecto. Mitigación: mapeo explícito de alias y tests L1.
- **Locale en ViewModel** → Un cambio de idioma con el formulario abierto no reformatea los
  campos ya cargados. Mitigación aceptada: el formulario se reinicia al navegar; el perfil sí
  es reactivo porque formatea en Compose.
- **Redondeo de ida y vuelta** → Introducir 6,01 ft y volver a editar puede mostrar 6,01 ft
  aunque el valor canónico tenga más decimales. Mitigación: el valor canónico no se redondea
  al guardar; solo se redondea la presentación.

## Migration Plan

1. Subir `AppDatabase` a la versión 2 y añadir `Migration(1, 2)`.
2. Registrar la migración en `AppModuleImpl`.
3. Regenerar el esquema exportado con la compilación.
4. Al leer DataStore, mapear `CENTIMETERS`/`INCHES` a `METERS`/`FEET`.
5. Rollback: una versión anterior no entiende alturas en metros. Si se necesita volver atrás,
   publicar una migración inversa que multiplique por 100 antes de bajar la versión; no se
   implementa en este cambio.

## Open Questions

Ninguna pendiente que afecte a specs, enfoque o desglose de tareas.
