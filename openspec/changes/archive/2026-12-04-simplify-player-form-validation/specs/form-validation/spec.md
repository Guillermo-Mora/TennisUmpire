# Spec Delta

## Purpose

Define cómo un formulario valida los campos con reglas al enviarse, qué campo se considera el primer error y cómo la pantalla lleva ese campo a la vista sin depender de la posición de los ítems de una lista.

## ADDED Requirements

### Requirement: La validación de envío recorre los campos en orden

Al enviar un formulario, el sistema DEBE (MUST) evaluar los campos que tienen reglas de validación en el orden en que aparecen en la pantalla y DEBE (MUST) determinar el primer campo que no las cumple. Si ningún campo con reglas falla, la validación DEBE (MUST) considerarse superada y el formulario puede continuar con el guardado.

#### Scenario: Primer campo obligatorio vacío

- **WHEN** el usuario envía el formulario de jugador con el nombre vacío y el resto de campos válidos
- **THEN** la validación identifica el nombre como primer campo inválido
- **AND** el formulario no guarda al jugador

#### Scenario: Varios campos inválidos

- **WHEN** el usuario envía el formulario de jugador con el nombre y los apellidos vacíos
- **THEN** la validación identifica el nombre como primer campo inválido porque aparece antes que los apellidos

#### Scenario: Todos los campos válidos

- **WHEN** el usuario envía el formulario de jugador con todos los campos válidos
- **THEN** la validación se supera y el jugador se guarda

### Requirement: El campo inválido se marca con su error

Cuando la validación de envío encuentra un campo inválido, el sistema DEBE (MUST) mostrar en ese campo el mensaje de error correspondiente a la regla incumplida. Los campos obligatorios vacíos DEBEN (MUST) mostrar el error de campo requerido y los campos numéricos opcionales con un valor no válido DEBEN (MUST) mostrar el error de número inválido.

#### Scenario: Campo obligatorio vacío

- **WHEN** el usuario envía el formulario de jugador sin escribir el nombre
- **THEN** el campo de nombre muestra el error de campo requerido y queda resaltado como inválido

#### Scenario: Altura no numérica

- **WHEN** el usuario escribe un valor no numérico en la altura y envía el formulario
- **THEN** el campo de altura muestra el error de número inválido

#### Scenario: Peso no positivo

- **WHEN** el usuario escribe un peso igual o menor que cero y envía el formulario
- **THEN** el campo de peso muestra el error de número inválido

### Requirement: El formulario lleva el primer campo inválido a la vista

Cuando la validación de envío encuentra errores, la pantalla DEBE (MUST) desplazar el primer campo inválido hasta que quede visible, incluso si el usuario estaba en otra parte del formulario o el campo estaba fuera de la ventana. El desplazamiento DEBE (MUST) basarse en la identidad del campo y no en el índice de un ítem de una lista.

#### Scenario: Error por encima de la posición actual

- **WHEN** el usuario está al final del formulario de jugador y envía con el nombre vacío
- **THEN** la pantalla se desplaza hacia arriba hasta mostrar el campo de nombre con su error

#### Scenario: Error por debajo de la posición actual

- **WHEN** el usuario está al principio del formulario de jugador y envía con un peso no válido
- **THEN** la pantalla se desplaza hacia abajo hasta mostrar el campo de peso con su error

#### Scenario: Formulario sin errores

- **WHEN** el usuario envía el formulario de jugador con todos los campos válidos
- **THEN** la pantalla no se desplaza a ningún campo por motivo de validación

### Requirement: La validación al escribir se mantiene

Cada campo con reglas DEBE (MUST) seguir validándose después de que el usuario lo modifica, de forma diferida, y DEBE (MUST) actualizar o limpiar su error según el nuevo valor sin esperar a que se envíe el formulario.

#### Scenario: Corregir un campo con error

- **WHEN** el usuario borra el nombre, espera a que se valide y después escribe un nombre válido
- **THEN** el error de campo requerido aparece y después desaparece sin enviar el formulario

#### Scenario: Campo opcional vacío

- **WHEN** el usuario deja vacía la altura o el peso
- **THEN** el campo correspondiente no muestra error porque es opcional
