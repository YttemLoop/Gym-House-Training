# Gimnasios y equipamiento

## Objetivo

Permitir que una misma persona entrene en distintas ubicaciones sin tener que reconstruir su plan cada vez. Cada gimnasio tiene un inventario propio. La sesión se adapta a la ubicación elegida.

## Tipos de ubicación

- Casa: ubicación habitual y normalmente permanente.
- Gimnasio de la urbanización: instalación compartida con material concreto.
- Gimnasio comercial: gimnasio externo o al que se acude puntualmente.
- Hotel/vacaciones: ubicación temporal que puede crearse al llegar y archivarse al marcharse.
- Exterior/otro: espacios con material específico o entrenamiento con peso corporal.

El usuario podrá crear, renombrar, editar, seleccionar y archivar ubicaciones. Archivar no borrará el historial de entrenamiento asociado.

## Inventario inicial conocido

Los datos siguientes reflejan lo confirmado hasta ahora. No completar los campos pendientes mediante suposiciones.

### Casa

- Mancuernas ajustables a las que se añaden discos.
- Confirmado: son ajustables, no mancuernas fijas.
- Pendiente: peso de las barras/mangos, discos disponibles, cantidad de discos de cada peso, carga máxima por mancuerna y saltos de carga posibles.
- No asumir que cualquier peso entre 2 y 16 kg está disponible ni que el incremento mínimo sea de 2 kg. La referencia inicial de aproximadamente 2–16 kg no sustituye al inventario real de discos.

### Gimnasio de la urbanización

- Mancuernas.
- Bancos inclinables/ajustables.
- Espaldera.
- Suelo libre para ejercicios en el suelo.
- Pendiente: pesos y saltos de las mancuernas, número y rango de ajuste de bancos y otros elementos que pueda haber.

### Vacaciones

- Crear una ubicación temporal, por ejemplo, "Hotel — vacaciones".
- Añadir el material observado en el hotel o alojamiento.
- Si no hay equipamiento, configurar la ubicación como peso corporal/suelo.
- Poder archivar la ubicación al terminar el viaje, conservando el historial.

## Ficha de cada elemento de equipamiento

Campos previstos:
- Tipo y nombre.
- Cantidad de unidades.
- Configuración: fijo, ajustable, par, unidad individual o estación.
- Pesos concretos disponibles y unidad de medida.
- Rango de ajuste e incrementos, si aplica.
- Características relevantes (por ejemplo, banco plano/inclinado y posiciones disponibles).
- Disponibilidad y notas.

Para mancuernas ajustables, registrar por separado:
- Peso de la barra/mango.
- Discos disponibles y número de unidades por peso.
- Carga total máxima segura por mancuerna.
- Incrementos realmente montables.
- Si se puede montar un par simétrico con el material disponible.

El motor calculará únicamente combinaciones físicamente posibles. No debe inferir cargas a partir de un rango aproximado.

## Comportamiento del entrenador

1. Antes de empezar, el usuario selecciona la ubicación donde va a entrenar. La aplicación puede recordar la última selección, pero debe mostrarla y permitir cambiarla.
2. El planificador filtra ejercicios por el equipamiento de esa ubicación.
3. Si un ejercicio no es posible, propone una variante equivalente según patrón de movimiento y grupos musculares, o permite omitirlo.
4. No presupone material ni cargas no registrados.
5. La carga sugerida debe corresponder a pesos realmente disponibles en esa ubicación.
6. Si una ubicación no dispone de una alternativa segura, la aplicación explica que no hay sustitución adecuada y permite saltar o replanificar el ejercicio.
7. La sesión guarda la ubicación y el material usado. Así, comparar resultados tiene contexto: una serie realizada con mancuernas en casa no se confunde con una máquina de otro gimnasio.
8. Si se edita el inventario más adelante, no se reescriben los datos históricos de las sesiones pasadas.

## Experiencia de usuario propuesta

- Pantalla "Mis gimnasios" con tarjetas por ubicación.
- Acción "Añadir gimnasio".
- Dentro de cada gimnasio, inventario agrupado por tipo de material.
- Acción rápida para crear una ubicación temporal; no copiar automáticamente equipamiento que no se haya comprobado.
- Selector de ubicación visible antes de iniciar la rutina.
- Indicador de ejercicios adaptados por falta de material.
- Posibilidad de editar el inventario sin perder sesiones anteriores.

## Criterios de aceptación

- Se pueden crear al menos tres ubicaciones independientes.
- Añadir material a una ubicación no modifica las otras.
- El usuario puede elegir dónde entrenará ese día.
- Una rutina no propone equipamiento inexistente en la ubicación seleccionada.
- Las sustituciones conservan, en la medida posible, el objetivo muscular y patrón del ejercicio.
- Una sesión conserva la ubicación y los pesos disponibles/usados en el momento de realizarla.
- Archivar una ubicación no borra el historial.
- Se puede configurar un gimnasio temporal de vacaciones y retirarlo de la lista activa al volver.
- En mancuernas ajustables, solo se proponen cargas que puedan montarse con los discos y barras registrados.
