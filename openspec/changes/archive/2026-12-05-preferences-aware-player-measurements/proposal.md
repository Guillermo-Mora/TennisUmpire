# Proposal

## Why

El usuario puede elegir el formato de altura y peso en Ajustes, pero esa preferencia solo se
guarda: las pantallas de crear, editar y perfil de jugador siguen mostrando y leyendo los
valores en centímetros y kilogramos. El resultado es una preferencia que no tiene efecto
visible y unos datos que se muestran con la unidad equivocada.

Además, la base de datos pasa a usar el metro como unidad canónica de altura, en lugar del
centímetro, para alinearse con la forma habitual de mostrar la altura.

## What Changes

- La altura se guarda siempre en **metros** y el peso siempre en **kilogramos** en Room.
- Se añade una migración de Room que convierte las alturas existentes de centímetros a metros.
- Los formatos de preferencia de altura pasan a ser **metros** y **pies**; los de peso siguen
  siendo **kilogramos** y **libras**.
- El perfil del jugador muestra altura y peso en la unidad configurada, con el símbolo
  correcto (`m`, `ft`, `kg`, `lb`).
- El formulario de crear/editar jugador carga los valores en la unidad configurada, acepta
  `.` o `,` como separador decimal y convierte a metros/kilogramos antes de guardar.
- La visualización limita a **2 decimales como máximo**, elimina ceros sobrantes y usa el
  separador decimal del idioma/locale activo.
- Se actualizan textos y placeholders de `strings.xml` para que las longitudes se presenten
  como metros/pies en lugar de centímetros/pulgadas.
- **BREAKING** (datos): las preferencias guardadas con los valores antiguos
  `CENTIMETERS`/`INCHES` se migran a `METERS`/`FEET` al leerlas.

## Capabilities

### New Capabilities

- `player-measurements`: almacenamiento canónico en metros/kilogramos, conversión entre
  unidades, presentación según preferencias y captura de datos en la unidad configurada.

### Modified Capabilities

- Ninguna. El proyecto no tiene specs existentes.

## Impact

- Dominio: `Height`, `Weight` y una nueva utilidad de conversión/formateo de medidas.
- Preferencias: `UserPreferencesRepository`, claves de DataStore y compatibilidad con valores
  antiguos.
- Persistencia: `Player.height` pasa a significar metros; `AppDatabase` sube de versión con
  migración de datos y esquema exportado actualizado.
- Formulario de jugador: `EditOrNewPlayerUiState`, `EditOrNewPlayerViewModel`,
  `PlayerFormMapper`, `PlayerFormValidator`, `EditOrNewPlayerScreen` y sus transformaciones
  visuales.
- Perfil de jugador: `PlayerProfileViewModel`, `PlayerProfileUiState`, `DetailsTab` y
  `PlayerFullProfileCard`.
- Recursos: `strings.xml` y `values-es/strings.xml` (unidades y placeholders).
- Tests: builders y tests L1/L2 de conversión, mapeo, validación y ViewModels.
