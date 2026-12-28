# Modelo de datos inicial

Modelo conceptual sujeto a revisión antes de fijar Room.

- UserProfile: id, alias opcional, experiencia, objetivos, disponibilidad.
- EquipmentItem: id, tipo, nombre, cargas mínima/máxima/incremento, atributos, disponibilidad.
- Exercise: id, nombre, descripción, músculos principales/secundarios, patrón, material, instrucciones, respiración, errores, precauciones, dificultad y media opcional.
- WorkoutPlan: id, nombre, calendario, objetivos, estado.
- WorkoutSession: id, plan opcional, inicio, fin, esfuerzo, notas, estado.
- ExerciseSet: id, sesión, ejercicio, número, repeticiones, carga, esfuerzo, fecha.
- DiscomfortEntry: id, sesión opcional, zona, momento, intensidad, descripción y fecha.

Usar IDs estables y unidades explícitas; no mezclar carga externa y peso corporal; conservar historial; permitir borrar datos; recoger solo lo necesario. Pendiente definir enums, relaciones, índices, migraciones y retención.
