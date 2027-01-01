package com.yttem.gymhousetraining

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoutinePolicyTest {
    private val prescribedExercise = RoutineExercise(
        id = "slot-1",
        exerciseId = "prescribed-press",
        sets = 3,
        repsMin = 8,
        repsMax = 10,
        loadValue = 12.5,
        loadUnit = "kg",
        restSeconds = 90,
        requiredEquipment = setOf("bench", "dumbbells"),
        restrictionTags = setOf("overhead")
    )

    @Test
    fun professionalRoutineDoesNotSilentlySubstituteWhenEquipmentIsMissing() {
        val decision = RoutinePolicy.evaluate(
            mode = RoutineMode.PROFESSIONAL,
            fidelity = RoutineFidelity.FAITHFUL,
            exercise = prescribedExercise,
            context = RoutineUserContext(availableEquipment = emptySet()),
            knownAlternatives = listOf("floor-press")
        )

        assertEquals(RoutineDecisionType.BLOCK_AND_CONSULT_PROFESSIONAL, decision.type)
        assertTrue(decision.alternativeExerciseIds.isEmpty())
    }

    @Test
    fun professionalRoutineOffersOnlyExplicitlyAuthorizedAlternatives() {
        val authorized = prescribedExercise.copy(
            authorizedAlternativeIds = setOf("floor-press")
        )
        val decision = RoutinePolicy.evaluate(
            mode = RoutineMode.PROFESSIONAL,
            fidelity = RoutineFidelity.AUTHORIZED_LOGISTICS,
            exercise = authorized,
            context = RoutineUserContext(availableEquipment = emptySet()),
            knownAlternatives = listOf("floor-press", "push-up")
        )

        assertEquals(RoutineDecisionType.OFFER_ALTERNATIVE, decision.type)
        assertEquals(listOf("floor-press"), decision.alternativeExerciseIds)
    }

    @Test
    fun personalRoutineCanOfferKnownAlternativeWhenEquipmentIsMissing() {
        val decision = RoutinePolicy.evaluate(
            mode = RoutineMode.PERSONAL,
            fidelity = RoutineFidelity.FAITHFUL,
            exercise = prescribedExercise,
            context = RoutineUserContext(availableEquipment = emptySet()),
            knownAlternatives = listOf("floor-press")
        )

        assertEquals(RoutineDecisionType.OFFER_ALTERNATIVE, decision.type)
        assertEquals(listOf("floor-press"), decision.alternativeExerciseIds)
    }

    @Test
    fun restrictionConflictBlocksEvenAnAuthorizedAlternative() {
        val authorized = prescribedExercise.copy(
            authorizedAlternativeIds = setOf("floor-press")
        )
        val decision = RoutinePolicy.evaluate(
            mode = RoutineMode.PROFESSIONAL,
            fidelity = RoutineFidelity.AUTHORIZED_LOGISTICS,
            exercise = authorized,
            context = RoutineUserContext(
                availableEquipment = emptySet(),
                blockedRestrictionTags = setOf("overhead")
            ),
            knownAlternatives = listOf("floor-press")
        )

        assertEquals(RoutineDecisionType.BLOCK_AND_CONSULT_PROFESSIONAL, decision.type)
    }

    @Test
    fun missingParametersRemainOptionalRatherThanBeingInvented() {
        val draft = RoutineExercise(id = "slot-2", exerciseId = "bodyweight-squat")
        assertEquals(null, draft.sets)
        assertEquals(null, draft.repsMin)
        assertEquals(null, draft.loadValue)
        assertEquals(null, draft.restSeconds)
    }
}
