package com.yttem.gymhousetraining

/**
 * Domain primitives for user-authored, app-proposed and professionally prescribed routines.
 * Persistence and UI mapping are intentionally kept outside this pure Kotlin model.
 */
enum class RoutineMode { PERSONAL, APP_PROPOSAL, PROFESSIONAL }
enum class RoutineFidelity { FAITHFUL, AUTHORIZED_LOGISTICS, REVIEW_REQUIRED }
enum class RoutineStatus { DRAFT, ACTIVE, PAUSED, ARCHIVED }

data class RoutineVersion(
    val routineId: String,
    val version: Int,
    val mode: RoutineMode,
    val fidelity: RoutineFidelity = RoutineFidelity.FAITHFUL,
    val professionalSource: String? = null,
    val sourceDate: String? = null,
    val days: List<RoutineDay>,
    val versionId: String? = null
) {
    init {
        require(routineId.isNotBlank())
        require(version > 0)
        require(days.map { it.id }.distinct().size == days.size)
        require(mode == RoutineMode.PROFESSIONAL || fidelity == RoutineFidelity.FAITHFUL)
    }
}

data class RoutineDay(
    val id: String,
    val label: String,
    val exercises: List<RoutineExercise>
) {
    init { require(id.isNotBlank()) }
}

data class RoutineExercise(
    val id: String,
    val exerciseId: String,
    val sets: Int? = null,
    val repsMin: Int? = null,
    val repsMax: Int? = null,
    val loadValue: Double? = null,
    val loadUnit: String? = null,
    val restSeconds: Int? = null,
    val requiredEquipment: Set<String> = emptySet(),
    val restrictionTags: Set<String> = emptySet(),
    /** Only explicit, exercise-specific permissions belong here. */
    val authorizedAlternativeIds: Set<String> = emptySet()
) {
    init {
        require(id.isNotBlank())
        require(exerciseId.isNotBlank())
        require(sets == null || sets > 0)
        require(repsMin == null || repsMin > 0)
        require(repsMax == null || repsMax > 0)
        require(repsMin == null || repsMax == null || repsMin <= repsMax)
        require(loadValue == null || loadValue >= 0.0)
        require(restSeconds == null || restSeconds >= 0)
    }
}

data class RoutineUserContext(
    val availableEquipment: Set<String>,
    val blockedRestrictionTags: Set<String> = emptySet()
)

enum class RoutineDecisionType {
    ALLOW_AS_PLANNED,
    OFFER_ALTERNATIVE,
    BLOCK_AND_CONSULT_PROFESSIONAL
}

data class RoutineDecision(
    val type: RoutineDecisionType,
    val alternativeExerciseIds: List<String> = emptyList(),
    val reason: String? = null
)

object RoutinePolicy {
    /**
     * A restriction conflict always blocks execution. A professional routine is never
     * silently rewritten; only exercise-specific alternatives explicitly authorized
     * in that routine can be offered.
     */
    fun evaluate(
        mode: RoutineMode,
        fidelity: RoutineFidelity,
        exercise: RoutineExercise,
        context: RoutineUserContext,
        knownAlternatives: List<String> = emptyList()
    ): RoutineDecision {
        val restrictionConflict = exercise.restrictionTags.any {
            it in context.blockedRestrictionTags
        }
        if (restrictionConflict) {
            return RoutineDecision(
                RoutineDecisionType.BLOCK_AND_CONSULT_PROFESSIONAL,
                reason = "Conflicto con una restricción registrada."
            )
        }

        val equipmentMissing = !context.availableEquipment.containsAll(exercise.requiredEquipment)
        if (!equipmentMissing) return RoutineDecision(RoutineDecisionType.ALLOW_AS_PLANNED)

        val alternatives = when (mode) {
            RoutineMode.PROFESSIONAL -> {
                if (fidelity == RoutineFidelity.AUTHORIZED_LOGISTICS) {
                    knownAlternatives.filter { it in exercise.authorizedAlternativeIds }
                } else emptyList()
            }
            RoutineMode.PERSONAL, RoutineMode.APP_PROPOSAL -> knownAlternatives
        }

        return if (alternatives.isNotEmpty()) {
            RoutineDecision(
                type = RoutineDecisionType.OFFER_ALTERNATIVE,
                alternativeExerciseIds = alternatives,
                reason = "Falta equipamiento para el ejercicio original."
            )
        } else {
            RoutineDecision(
                type = RoutineDecisionType.BLOCK_AND_CONSULT_PROFESSIONAL,
                reason = if (mode == RoutineMode.PROFESSIONAL) {
                    "Falta equipamiento. No se modificará la indicación profesional."
                } else {
                    "Falta equipamiento y no hay una alternativa compatible validada."
                }
            )
        }
    }
}
