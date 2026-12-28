# Modelo de datos inicial

Modelo conceptual sujeto a revisión antes de fijar Room. Minimizar datos personales y separar autopercepción, observaciones y decisiones del motor.

- UserProfile: id, alias opcional, ageBand opcional o age opcional (no almacenar fecha de nacimiento por defecto), experienceLevel, selfRatedFitness, goals, availability, preferences, coachingStyle, createdAt, updatedAt.
- ProfileHealthContext: profileId, discomfortNotes opcionales, knownRestrictions opcionales, professionalGuidance opcional, updatedAt. Datos mínimos y locales; no modelar diagnósticos ni inferir patologías.
- RecoveryCheckIn: id, profileId, date, sleepSelfRating opcional, fatigueSelfRating opcional, stressSelfRating opcional, sorenessSelfRating opcional.
- GymLocation: id, profileId, nombre, tipo (home / residential / commercial / hotel / outdoor / other), notas, isActive, isTemporary, createdAt, archivedAt opcional.
- EquipmentItem: id, gymLocationId, tipo, nombre, cantidad, configuración, cargas disponibles, incrementos, atributos y notas.
- Exercise: id, nombre, descripción, músculos principales/secundarios, patrón, requisitos de equipamiento, instrucciones, respiración, errores, precauciones, dificultad, nivel técnico y media opcional.
- ExerciseVariant: id, baseExerciseId, nombre, patrón, requisitos, estabilidad requerida, rango, regresión/progresión y criterios de equivalencia.
- TrainingTemplate: id, nombre, objetivo, experiencia sugerida, descripción y reglas iniciales. Una plantilla no fija capacidades por edad.
- **Routine**: id, profileId, name, mode (personal / app_proposal / professional), status (draft / active / paused / archived), goalTags, preferredSplit, createdAt, updatedAt, activeVersionId.
- **RoutineVersion**: id, routineId, versionNumber, createdAt, sourceType, sourceNotes, fidelityMode (faithful / authorized_logistics / review_required), professionalMetadata opcional, reviewDate opcional, immutableSnapshot.
- **RoutineDay**: id, routineVersionId, order, label, scheduleMode (fixed_days / flexible_sequence), preferredDay opcional.
- **RoutineExercise**: id, routineDayId, exerciseVariantId, order, blockType, sets, repsMin, repsMax, loadValue opcional, loadUnit opcional, effortTarget opcional, restSeconds opcional, notes, constraints, allowedAlternatives.
- **ExercisePreference**: id, profileId, exerciseVariantId o category, preference (favorite / neutral / avoid), reason opcional, updatedAt.
- **RoutineChange**: id, routineId, fromVersionId, toVersionId, changedAt, changeSource (user / app_suggestion / professional_update), reason, confirmationState.
- WorkoutPlan: id, profileId, templateId opcional, name, calendar, objectives, state, rulesVersion y fecha de revisión.
- PlannedExercise: id, planId, exerciseVariantId, orden, series, rango de repeticiones, esfuerzo objetivo, descanso y reglas de sustitución.
- WorkoutSession: id, profileId, planId opcional, routineVersionId opcional, gymLocationId, inicio, fin, esfuerzo, notas, estado, deviationsSnapshot y snapshot de contexto de plan/equipamiento relevante.
- ExerciseSet: id, sesión, ejercicio/variante, número, repeticiones, carga, unidad, RIR/RPE y fecha.
- DiscomfortEntry: id, perfil, sesión opcional, zona, momento, intensidad, descripción y fecha.
- RestTimerPreference: id, scopeType (global/plan/exercise), scopeId opcional, defaultDurationSeconds, delayPresetsSeconds, extensionPresetsSeconds, soundEnabled, vibrationEnabled, notificationEnabled, updatedAt.
- RestTimerState: sessionId, exerciseId opcional, setNumber opcional, status (idle/running/paused/completed/overtime/interrupted), configuredDurationSeconds, remainingAtAnchorSeconds, anchorElapsedRealtimeMillis opcional, startedAt, pausedAt, completedAt, lastAction, updatedAt.

## Reglas del modelo
- En MVP, un perfil personal local puede ser suficiente; mantener IDs y relaciones compatibles con futura gestión explícita de varios perfiles sin asumir que una cuenta compartida de dispositivo sea segura.
- No exigir fecha de nacimiento; preferir franja de edad o dato opcional.
- Guardar de forma diferenciada lo declarado por el usuario y lo observado en sesiones.
- Cada perfil puede tener muchas ubicaciones de entrenamiento; cada equipo pertenece a una ubicación.
- Una sesión registra perfil, ubicación y contexto de programa concretos.
- El historial no cambia si se modifica posteriormente el inventario o la plantilla.
- **Cada cambio de rutina crea una RoutineVersion nueva; nunca actualizar versiones utilizadas por sesiones anteriores.**
- **Las rutinas profesionales deben conservar parámetros originales, fuente, fecha, modo de fidelidad y límites autorizados. No inferir autorización a partir de una preferencia del usuario.**
- **Los parámetros omitidos permanecen nulos; no completar cargas, repeticiones o descansos por conjetura.**
- **Guardar por separado el planificado, lo realizado y las desviaciones confirmadas durante la sesión.**
- Archivar una ubicación no elimina sesiones ni registros históricos.
- Para mancuernas ajustables, almacenar peso de barra/mango, discos por unidad, máximo permitido y combinaciones montables. No inferir cargas por un rango aproximado.
- Distinguir pares de mancuernas de unidades individuales.
- Usar IDs estables y unidades explícitas; no mezclar carga externa y peso corporal.
- Permitir borrar datos; recoger solo lo necesario.
- No almacenar diagnósticos ni derivar conclusiones médicas a partir de registros de molestias.
- El estado del temporizador debe persistir sin almacenar ticks por segundo. La referencia monotónica no es válida tras reiniciar dispositivo; marcar como interrumpido si no puede verificarse.
- Los ajustes puntuales no sobrescriben preferencias guardadas salvo acción explícita.
- Mantener snapshots de configuración relevantes en cada sesión para que cambios futuros no alteren el pasado.

Pendiente definir enumeraciones, relaciones, índices, migraciones y política de retención antes de implementar persistencia definitiva.
