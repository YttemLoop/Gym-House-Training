# Modelo de datos

El modelo conceptual separa perfil, contexto de salud declarado, ubicaciones, equipamiento, biblioteca, rutinas, planificación y ejecución. Minimizar datos personales y separar lo declarado de lo observado.

## Entidades conceptuales
- UserProfile: id, alias opcional, ageBand/age opcional, experienceLevel, selfRatedFitness, goals, availability, preferences, coachingStyle, createdAt, updatedAt.
- ProfileHealthContext: profileId, discomfortNotes opcionales, knownRestrictions opcionales, professionalGuidance opcional, updatedAt. No modelar diagnósticos ni inferir patologías.
- RecoveryCheckIn: id, profileId, date, sleep/fatigue/stress/soreness opcionales.
- GymLocation: id, profileId, name, type, notes, isActive, isTemporary, createdAt, archivedAt.
- EquipmentItem: id, gymLocationId, type, name, quantity, configuration, exact available loads, increments and notes.
- Exercise / ExerciseVariant: descripción, músculos, patrón, requisitos, instrucciones, respiración, errores, precauciones, dificultad, progresiones y criterios de equivalencia.
- Routine: id, profileId, name, mode, status, goalTags, createdAt, updatedAt, currentVersionId.
- RoutineVersion: id, routineId, versionNumber, createdAt, sourceType, sourceNotes, fidelityMode, immutableSnapshot.
- RoutineDay: id, routineVersionId, order, label, scheduleMode, preferredDay.
- RoutineExercise: id, routineDayId, exerciseVariantId, order, blockType, sets, repsMin/max, loadValue/unit, effortTarget, restSeconds, notes, constraints, allowedAlternatives.
- ExercisePreference: id, profileId, exerciseVariantId/category, preference, reason, updatedAt.
- RoutineChange: id, routineId, fromVersionId, toVersionId, changedAt, changeSource, reason, confirmationState.
- WorkoutPlan / PlannedExercise: planificación, calendario, objetivos, reglas y elementos planificados.
- WorkoutSession: id, profileId, planId, routineVersionId, gymLocationId, start/end, effort, notes, state, deviationsSnapshot and equipment/context snapshot.
- ExerciseSet: id, sessionId, exercise/variant, order, reps, load, unit, RIR/RPE and timestamp.
- DiscomfortEntry: id, profileId, sessionId optional, zone, timing, perceived intensity, description and timestamp.
- RestTimerPreference / RestTimerState: configuración por alcance y estado con referencia monotónica; no guardar ticks por segundo.

## Esquema Room implementado — versión 1

La primera persistencia real cubre únicamente rutinas:

| Tabla | Responsabilidad |
|---|---|
| routines | Identidad, nombre, modalidad, estado, versión actual, contadores y timestamps |
| routine_versions | Snapshot/versionado inmutable; índice único (routineId, versionNumber) |
| routine_days | Sesiones ordenadas por versión |
| routine_exercises | Ejercicios ordenados por sesión, parámetros y conjuntos de etiquetas |

Relaciones con borrado en cascada desde rutina → versión → sesión → ejercicio. Guardar una versión se ejecuta en una transacción: calcula el siguiente número, inserta versión y detalles y actualiza la rutina actual. Las filas de persistencia tienen IDs propios para permitir copiar los mismos IDs de dominio a nuevas versiones sin colisiones.

Room almacena sets de etiquetas mediante un TypeConverter; el modelo de dominio permanece independiente de Room. El repositorio mapea entidades y dominios; el ViewModel expone StateFlow a Compose. El esquema se exporta desde KSP a android/app/schemas.

**Límites de la versión 1:** no hay todavía edición/carga de rutinas guardadas desde UI, archivo/duplicado, perfil persistente, ubicaciones/equipo, catálogo, sesiones de entrenamiento, exportación ni migraciones desde una versión anterior. Room schema v1 es el primer esquema; debe añadirse cada migración antes de publicar datos persistentes a usuarios.

## Reglas de integridad
- Cada cambio crea una RoutineVersion nueva; nunca actualizar versiones utilizadas por sesiones anteriores.
- Las rutinas profesionales conservan parámetros, fuente, fecha, fidelidad y límites autorizados. No inferir autorización.
- Parámetros omitidos permanecen nulos; no completar por conjetura.
- Separar planificado, realizado y desviaciones confirmadas.
- Archivar una ubicación no elimina sesiones ni historial.
- Para mancuernas ajustables almacenar mango, discos por unidad, máximo y combinaciones montables. Distinguir pares y unidades sueltas.
- Usar IDs estables y unidades explícitas; no mezclar carga externa y peso corporal.
- Permitir borrar datos; recoger solo lo necesario.
- No almacenar diagnósticos ni inferir conclusiones médicas.
- Referencias monotónicas de temporizador dejan de ser válidas tras reinicio; marcar interrumpido si no se puede verificar.
- Los ajustes puntuales no sobrescriben preferencias guardadas salvo acción explícita.

## Próximos esquemas
- v2: perfiles y preferencias; revisar cifrado/localización de campos sensibles.
- v3: ubicaciones e inventario con snapshots de material.
- v4: catálogo y preferencias de ejercicio.
- v5: planificación, sesiones y series realizadas.
- Las versiones anteriores deben conservarse; nunca usar fallback destructivo en producción.
