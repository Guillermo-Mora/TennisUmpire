# Spec Delta

## Purpose

Define cómo la app comunica al usuario el resultado de las operaciones de creación, edición y borrado, manteniendo el contexto de la entidad, la coherencia tras la navegación y la separación entre errores de operación y errores de validación de formulario.

## ADDED Requirements

### Requirement: El resultado de una operación identifica la entidad y el desenlace

Toda operación completada de creación, edición o borrado DEBE (MUST) producir un mensaje visible para el usuario que nombre la entidad afectada y el desenlace de la operación. El mensaje DEBE construirse con el nombre real del registro en el momento de la operación.

#### Scenario: Crear un jugador

- **WHEN** el usuario crea un jugador llamado "Nina Larsson" y la operación termina correctamente
- **THEN** la app muestra un mensaje de éxito que incluye el nombre del jugador

#### Scenario: Borrar una regla

- **WHEN** el usuario borra una regla llamada "Best of three" y la operación termina correctamente
- **THEN** la app muestra un mensaje de éxito que incluye el nombre de la regla

#### Scenario: Fallo al crear una entidad

- **WHEN** el usuario intenta crear una entidad y la operación falla
- **THEN** la app muestra un mensaje de error que identifica la entidad y el motivo del fallo

### Requirement: El mensaje de éxito sobrevive a la navegación

Cuando una operación exitosa cierra la pantalla actual, el mensaje de éxito DEBE (MUST) seguir siendo visible en la pantalla de destino. La navegación no DEBE descartar ni ocultar el mensaje.

#### Scenario: Crear un jugador desde la lista

- **WHEN** el usuario guarda un jugador nuevo y la app vuelve a la lista de jugadores
- **THEN** el mensaje de éxito se muestra en la lista de jugadores

#### Scenario: Editar una regla desde sus detalles

- **WHEN** el usuario edita una regla desde la pantalla de detalles y la operación termina correctamente
- **THEN** el mensaje de éxito se muestra en la pantalla de detalles, que sigue siendo la pantalla visible

### Requirement: El fallo mantiene al usuario en la pantalla actual

Cuando una operación falla, la app DEBE (MUST) mostrar un mensaje de error y NO DEBE navegar fuera de la pantalla actual. Los datos introducidos por el usuario DEBEN conservarse.

#### Scenario: Nombre de jugador duplicado

- **WHEN** el usuario intenta guardar un jugador con un nombre que ya existe
- **THEN** la app muestra el error y el formulario sigue abierto con los datos introducidos

#### Scenario: Fallo al borrar

- **WHEN** el usuario intenta borrar una entidad y la operación falla
- **THEN** la app muestra el error y el usuario permanece en la misma pantalla

### Requirement: Cada operación produce un único mensaje

Cada operación DEBE (MUST) generar como máximo un mensaje. El mensaje NO DEBE repetirse al recomponer la pantalla, al rotar el dispositivo ni al volver atrás.

#### Scenario: Rotación después del mensaje

- **WHEN** se muestra un mensaje y el usuario rota el dispositivo
- **THEN** el mismo mensaje no se vuelve a mostrar

#### Scenario: Volver atrás después del mensaje

- **WHEN** el usuario vuelve a una pantalla anterior después de haber visto un mensaje
- **THEN** el mensaje no se vuelve a mostrar

### Requirement: Los errores de validación se muestran junto al campo

Los errores de validación de formulario DEBEN (MUST) mostrarse asociados al campo afectado y NO DEBEN emitirse como mensajes de operación.

#### Scenario: Campo obligatorio vacío

- **WHEN** el usuario envía un formulario con un campo obligatorio vacío
- **THEN** el error se muestra junto a ese campo y no aparece como mensaje de operación

#### Scenario: Número inválido

- **WHEN** el usuario introduce un valor no numérico en un campo numérico
- **THEN** el error se muestra junto a ese campo y no aparece como mensaje de operación

### Requirement: La foto se conserva o se elimina según el resultado del guardado

Al guardar una entidad con una foto nueva, la app DEBE (MUST) eliminar la foto nueva si el guardado falla y DEBE eliminar la foto anterior si el guardado termina correctamente.

#### Scenario: Guardado correcto con foto nueva

- **WHEN** el usuario guarda una entidad con una foto nueva y la operación termina correctamente
- **THEN** la foto anterior se elimina y la nueva queda asociada a la entidad

#### Scenario: Guardado fallido con foto nueva

- **WHEN** el usuario guarda una entidad con una foto nueva y la operación falla
- **THEN** la foto nueva persistida se elimina y la foto anterior se conserva

### Requirement: Los errores del file manager se comunican al usuario

Cuando no se puede persistir una foto o crear el directorio de destino, la app DEBE (MUST) mostrar un mensaje de error en lugar de ignorar el fallo.

#### Scenario: No se puede crear el directorio

- **WHEN** el usuario intenta guardar una foto y el directorio de destino no se puede crear
- **THEN** la app muestra un mensaje de error y no continúa como si la foto se hubiera guardado

#### Scenario: No se puede leer el archivo temporal

- **WHEN** el usuario intenta guardar una foto y el archivo temporal ya no existe
- **THEN** la app muestra un mensaje de error y no continúa como si la foto se hubiera guardado
