# Modelo de datos inicial

Modelo conceptual sujeto a revisión antes de fijar Room.

- UserProfile: id, alias opcional, experiencia, objetivos, disponibilidad.
- GymLocation: id, nombre, tipo (home / residential / commercial / hotel / outdoor / other), notas, isActive, isTemporary, createdAt, archivedAt opcional.
- EquipmentItem: id, gymLocationId, tipo, nombre, cantidad, configuración, cargas disponibles, incrementos, atributos y notas. Cada elemento pertenece a una ubicación concreta.
- Exercise: id, nombre, descripción, músculos principales/secundarios, patrón, requisitos de equipamiento, instrucciones, respiración, errores, precauciones, dificultad y media opcional.
- WorkoutPlan: id, nombre, calendario, objetivos, estado y reglas de adaptación a ubicaciones.
- WorkoutSession: id, plan opcional, gymLocationId, inicio, fin, esfuerzo, notas y estado. La ubicación queda como referencia histórica aunque después se archive el gimnasio.
- ExerciseSet: id, sesión, ejercicio, número, repeticiones, carga, unidad, esfuerzo y fecha.
- DiscomfortEntry: id, sesión opcional, zona, momento, intensidad, descripción y fecha.

## Reglas del modelo
- Un perfil puede tener muchas ubicaciones de entrenamiento.
- Cada EquipmentItem pertenece a una sola GymLocation.
- Una sesión registra la ubicación concreta en la que se realizó.
- El historial no cambia si se modifica posteriormente el inventario.
- Archivar una ubicación no elimina sesiones ni registros históricos.
- Para mancuernas, almacenar pesos disponibles de forma explícita; no inferir que existe cualquier peso dentro del rango mínimo/máximo.
- Distinguir pares de mancuernas de unidades individuales.
- Usar IDs estables y unidades explícitas; no mezclar carga externa y peso corporal.
- Permitir borrar datos; recoger solo lo necesario.

Pendiente definir enumeraciones, relaciones, índices, migraciones y política de retención antes de implementar persistencia definitiva.
