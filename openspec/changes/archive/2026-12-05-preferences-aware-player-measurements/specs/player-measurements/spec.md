# Spec Delta

## Purpose

Define cómo se almacenan, convierten, muestran y capturan la altura y el peso de los jugadores
para que la unidad elegida por el usuario en Ajustes se aplique de forma consistente sin perder
una verdad única en la base de datos.

## ADDED Requirements

### Requirement: Almacenamiento canónico de medidas

La base de datos SHALL guardar siempre la altura del jugador en metros y el peso en kilogramos,
independientemente de la unidad que el usuario tenga configurada o use al introducir los datos.

#### Scenario: Guardar altura y peso desde el formato métrico

- **WHEN** el usuario guarda un jugador con altura en metros y peso en kilogramos
- **THEN** la base de datos almacena esos mismos valores numéricos en metros y kilogramos

#### Scenario: Guardar altura y peso desde el formato imperial

- **WHEN** el usuario guarda un jugador con altura en pies y peso en libras
- **THEN** la base de datos almacena la altura convertida a metros y el peso convertido a
  kilogramos

#### Scenario: Medidas opcionales ausentes

- **WHEN** el usuario guarda un jugador sin altura o sin peso
- **THEN** la base de datos mantiene el valor correspondiente como nulo y no aplica ninguna
  conversión

### Requirement: Conversión entre unidades

El sistema SHALL convertir la altura con la equivalencia exacta de 1 pie = 0,3048 metros y el
peso con la equivalencia exacta de 1 libra = 0,45359237 kilogramos, en ambos sentidos.

#### Scenario: Convertir altura métrica a imperial

- **WHEN** el sistema necesita mostrar en pies una altura almacenada en metros
- **THEN** divide los metros entre 0,3048

#### Scenario: Convertir peso métrico a imperial

- **WHEN** el sistema necesita mostrar en libras un peso almacenado en kilogramos
- **THEN** divide los kilogramos entre 0,45359237

#### Scenario: Convertir entrada imperial a canónica

- **WHEN** el sistema recibe una altura en pies o un peso en libras desde el formulario
- **THEN** multiplica los pies por 0,3048 o las libras por 0,45359237 antes de guardar

### Requirement: Visualización según las preferencias

Las pantallas que muestran medidas de un jugador SHALL usar la unidad configurada en Ajustes:
metros o pies para la altura, y kilogramos o libras para el peso. Cada valor SHALL mostrarse
con el símbolo de su unidad.

#### Scenario: Perfil con preferencia métrica

- **WHEN** el usuario abre el perfil de un jugador con la altura configurada en metros y el
  peso en kilogramos
- **THEN** la altura se muestra en metros con el símbolo `m` y el peso en kilogramos con el
  símbolo `kg`

#### Scenario: Perfil con preferencia imperial

- **WHEN** el usuario abre el perfil de un jugador con la altura configurada en pies y el peso
  en libras
- **THEN** la altura se muestra en pies con el símbolo `ft` y el peso en libras con el símbolo
  `lb`

#### Scenario: Cambio de preferencia con el perfil abierto

- **WHEN** el usuario cambia la unidad de altura o de peso en Ajustes
- **THEN** el perfil del jugador refleja la nueva unidad sin volver a guardar al jugador

### Requirement: Formato numérico de las medidas mostradas

Los valores de altura y peso mostrados SHALL limitarse a un máximo de dos decimales, SHALL
eliminar los ceros decimales sobrantes y SHALL usar el separador decimal del locale activo.

#### Scenario: Medida con decimales sobrantes

- **WHEN** una altura convertida vale 1,8500 metros
- **THEN** se muestra como `1,85` en un locale con coma decimal

#### Scenario: Medida entera

- **WHEN** un peso vale 75,00 kilogramos
- **THEN** se muestra como `75` sin parte decimal

#### Scenario: Locale con punto decimal

- **WHEN** el locale activo usa punto como separador decimal
- **THEN** las medidas se muestran con punto, por ejemplo `6.01`

### Requirement: Carga del formulario en la unidad configurada

Al crear o editar un jugador, el formulario SHALL mostrar la altura y el peso en la unidad
configurada, convirtiendo los valores canónicos almacenados antes de rellenar los campos.

#### Scenario: Editar con preferencia imperial

- **WHEN** el usuario edita un jugador cuya altura almacenada es 1,83 metros y cuyo peso
  almacenado es 75 kilogramos, con preferencias en pies y libras
- **THEN** los campos de altura y peso se rellenan con los valores equivalentes en pies y
  libras

#### Scenario: Editar con preferencia métrica

- **WHEN** el usuario edita un jugador con preferencias en metros y kilogramos
- **THEN** los campos de altura y peso se rellenan con los valores almacenados en metros y
  kilogramos

### Requirement: Captura de medidas en la unidad configurada

El formulario SHALL aceptar la altura y el peso en la unidad configurada, SHALL aceptar tanto
`.` como `,` como separador decimal y SHALL convertir los valores a metros y kilogramos antes
de guardarlos.

#### Scenario: Entrada imperial con coma decimal

- **WHEN** el usuario introduce `6,01` en el campo de altura con preferencia en pies
- **THEN** el jugador se guarda con la altura equivalente en metros

#### Scenario: Entrada métrica con punto decimal

- **WHEN** el usuario introduce `1.85` en el campo de altura con preferencia en metros
- **THEN** el jugador se guarda con 1,85 metros

#### Scenario: Separador decimal inválido

- **WHEN** el usuario introduce un valor que no es un número mayor que cero
- **THEN** el formulario muestra el error de número inválido y no guarda al jugador

### Requirement: Formatos de preferencia de medidas

Las preferencias SHALL ofrecer metros y pies para la altura, y kilogramos y libras para el
peso. Las etiquetas y los símbolos mostrados SHALL nombrar correctamente cada unidad.

#### Scenario: Etiquetas de altura

- **WHEN** el usuario abre la sección de preferencias de medidas
- **THEN** las opciones de altura se presentan como metros y pies, no como centímetros y
  pulgadas

#### Scenario: Símbolo de altura imperial

- **WHEN** la preferencia de altura es pies
- **THEN** el formulario y el perfil usan `ft` como símbolo de altura

### Requirement: Compatibilidad con preferencias antiguas

El sistema SHALL interpretar las preferencias previamente guardadas como `CENTIMETERS` o
`INCHES` como `METERS` o `FEET`, respectivamente, sin perder la elección del usuario.

#### Scenario: Preferencia antigua de altura en centímetros

- **WHEN** el almacenamiento de preferencias contiene `CENTIMETERS` para la altura
- **THEN** el sistema la trata como la preferencia en metros

#### Scenario: Preferencia antigua de altura en pulgadas

- **WHEN** el almacenamiento de preferencias contiene `INCHES` para la altura
- **THEN** el sistema la trata como la preferencia en pies

#### Scenario: Preferencia desconocida

- **WHEN** el almacenamiento contiene un valor de altura o peso que no se reconoce
- **THEN** el sistema usa el formato por defecto correspondiente

### Requirement: Migración de alturas existentes

La base de datos SHALL migrar las alturas guardadas en centímetros a metros una sola vez al
actualizar la aplicación, conservando el peso sin cambios.

#### Scenario: Altura existente en centímetros

- **WHEN** un jugador existente tiene una altura de 183 en la base de datos anterior
- **THEN** tras la migración su altura queda en 1,83 metros

#### Scenario: Altura existente nula

- **WHEN** un jugador existente no tiene altura guardada
- **THEN** tras la migración su altura sigue siendo nula

#### Scenario: Peso existente

- **WHEN** un jugador existente tiene un peso guardado en kilogramos
- **THEN** tras la migración su peso conserva el mismo valor
