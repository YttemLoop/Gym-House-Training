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

## Esquema Room implementado — versión 2

La persistencia local cubre rutinas versionadas y el primer ciclo de sesión/series:

| Tabla | Responsabilidad |
|---|---|
| routines | Identidad, nombre, modalidad, estado, versión actual, contadores y timestamps |
| routine_versions | Snapshot/versionado inmutable; índice único (routineId, versionNumber) |
| routine_days | Sesiones ordenadas por versión |
| routine_exercises | Ejercicios ordenados por sesión, parámetros y conjuntos de etiquetas |
| workout_sessions | Sesión, estado, ubicación declarada, referencias opcionales a rutina/version y estado reservado del temporizador |
| workout_session_exercises | Ejercicio ejecutado y snapshot de nombre/parámetros de origen, independiente de cambios posteriores en catálogo o rutina |
| workout_sets | Registro individual por serie: carga/unidad, repeticiones, RPE/RIR opcionales, estado, fecha y nota |

Relaciones: rutina → versión → día → ejercicio; sesión → ejercicio de sesión → serie. Las relaciones de ejecución usan claves foráneas con borrado en cascada. El guardado de una serie y la creación inicial del ejercicio de sesión se realizan dentro de una transacción. Los identificadores de sesión, ejercicio y serie son estables; editar una serie actualiza su fila y no crea otra. Deshacer elimina solo la última serie. Los taps repetidos se bloquean en ViewModel mientras el guardado está en curso.

La migración explícita `MIGRATION_1_2` conserva las cuatro tablas de rutinas y añade las tres tablas de ejecución; no se utiliza destructive migration. El schema se exporta desde KSP a `android/app/schemas` y CI comprueba la versión 2.

La UI FORJA abre o recupera una sesión activa, muestra el estado, registra/edita/deshace series y permite pausar/reanudar/finalizar con resumen de la sesión actual. La sesión puede iniciarse libre o desde una sesión de una rutina guardada; en este último caso conserva el ID de rutina/versión y snapshots de ejercicios/objetivos. Los datos se guardan en Room y se recuperan al recrear la vista o reabrir la base local. El catálogo y el inventario aún no se persisten ni se usan para validar compatibilidad de una sesión.

**Límites de la versión 2:** el resumen se muestra al finalizar la sesión actual, pero todavía no existe una pantalla de historial de sesiones terminadas ni una analítica real de progreso. El temporizador aún no escribe/recupera su estado aunque la entidad reserva sus campos. No hay todavía persistencia de perfil, preferencias, ubicaciones, inventario, catálogo de ejercicios ni exportación/importación. Migración y tests instrumentados deben pasar CI antes de declarar esta versión validada.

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


## Biblioteca y plantillas semilla — 2026-12-30

- El catálogo inicial de 12 ejercicios se encuentra en código (`StarterExerciseCatalog`), no en Room. Cada entrada tiene ID estable, nombre, patrón, material, grupos musculares y una nota descriptiva breve. La selección desde Biblioteca pasa el ID al constructor para evitar crear identidades distintas para el mismo ejercicio.
- Tres plantillas de rutina se definen en `StarterRoutineTemplates`: full body 2 días, torso/pierna 4 días y sesiones breves 3 días. Se cargan como `APP_PROPOSAL` editable y solo se guardan cuando el usuario confirma el borrador.
- Evolución propuesta: `exercise_definitions` + `exercise_variants` + `exercise_media` + `exercise_tags`; seeds versionados y migrables. Separar identidad de ejercicio de variante/equipamiento y mantener snapshots de nombre/variante en sesiones históricas. No guardar fotos o vídeos como blobs en Room; usar recursos locales o referencias con licencia y versión.
