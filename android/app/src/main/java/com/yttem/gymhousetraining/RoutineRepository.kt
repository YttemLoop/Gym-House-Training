package com.yttem.gymhousetraining

import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class RoutineSummary(
    val id: String,
    val name: String,
    val mode: RoutineMode,
    val status: RoutineStatus,
    val currentVersionNumber: Int,
    val currentVersionId: String?,
    val sessionCount: Int,
    val exerciseCount: Int,
    val updatedAtEpochMillis: Long
)

interface RoutineRepository {
    fun observeRoutines(): Flow<List<RoutineSummary>>
    suspend fun saveVersion(name: String, draft: RoutineVersion): RoutineVersion
    suspend fun loadVersion(versionId: String): RoutineVersion?
}

class RoomRoutineRepository(
    private val dao: RoutineDao,
    private val now: () -> Long = System::currentTimeMillis,
    private val newId: () -> String = { UUID.randomUUID().toString() }
) : RoutineRepository {

    override fun observeRoutines(): Flow<List<RoutineSummary>> =
        dao.observeRoutines().map { routines ->
            routines.map { routine ->
                RoutineSummary(
                    id = routine.id,
                    name = routine.name,
                    mode = RoutineMode.valueOf(routine.mode),
                    status = RoutineStatus.valueOf(routine.status),
                    currentVersionNumber = routine.currentVersionNumber,
                    currentVersionId = routine.currentVersionId,
                    sessionCount = routine.sessionCount,
                    exerciseCount = routine.exerciseCount,
                    updatedAtEpochMillis = routine.updatedAtEpochMillis
                )
            }
        }

    override suspend fun saveVersion(name: String, draft: RoutineVersion): RoutineVersion {
        require(name.isNotBlank()) { "El nombre de la rutina no puede estar vacío." }
        val timestamp = now()
        val previous = dao.getRoutine(draft.routineId)
        val versionId = newId()

        val dayRows = draft.days.mapIndexed { index, day ->
            RoutineDayEntity(
                rowId = newId(),
                domainId = day.id,
                versionId = versionId,
                position = index,
                label = day.label
            )
        }
        val dayRowByDomainId = dayRows.associateBy { it.domainId }
        val exerciseRows = draft.days.flatMap { day ->
            val dayRowId = requireNotNull(dayRowByDomainId[day.id]).rowId
            day.exercises.mapIndexed { index, exercise ->
                RoutineExerciseEntity(
                    rowId = newId(),
                    domainId = exercise.id,
                    dayRowId = dayRowId,
                    position = index,
                    exerciseId = exercise.exerciseId,
                    sets = exercise.sets,
                    repsMin = exercise.repsMin,
                    repsMax = exercise.repsMax,
                    loadValue = exercise.loadValue,
                    loadUnit = exercise.loadUnit,
                    restSeconds = exercise.restSeconds,
                    requiredEquipment = exercise.requiredEquipment,
                    restrictionTags = exercise.restrictionTags,
                    authorizedAlternativeIds = exercise.authorizedAlternativeIds
                )
            }
        }

        val routine = RoutineEntity(
            id = draft.routineId,
            name = name.trim(),
            mode = draft.mode.name,
            status = previous?.status ?: RoutineStatus.DRAFT.name,
            currentVersionNumber = previous?.currentVersionNumber ?: 0,
            currentVersionId = versionId,
            sessionCount = draft.days.size,
            exerciseCount = draft.days.sumOf { it.exercises.size },
            createdAtEpochMillis = previous?.createdAtEpochMillis ?: timestamp,
            updatedAtEpochMillis = timestamp
        )
        val version = RoutineVersionEntity(
            versionId = versionId,
            routineId = draft.routineId,
            versionNumber = 0,
            mode = draft.mode.name,
            fidelity = draft.fidelity.name,
            professionalSource = draft.professionalSource,
            sourceDate = draft.sourceDate,
            createdAtEpochMillis = timestamp
        )

        val savedVersion = dao.saveVersion(routine, version, dayRows, exerciseRows)
        return draft.copy(version = savedVersion, versionId = versionId)
    }

    override suspend fun loadVersion(versionId: String): RoutineVersion? {
        val aggregate = dao.getVersion(versionId) ?: return null
        val version = aggregate.version
        val days = aggregate.days.sortedBy { it.day.position }.map { day ->
            RoutineDay(
                id = day.day.domainId,
                label = day.day.label,
                exercises = day.exercises.sortedBy { it.position }.map { exercise ->
                    RoutineExercise(
                        id = exercise.domainId,
                        exerciseId = exercise.exerciseId,
                        sets = exercise.sets,
                        repsMin = exercise.repsMin,
                        repsMax = exercise.repsMax,
                        loadValue = exercise.loadValue,
                        loadUnit = exercise.loadUnit,
                        restSeconds = exercise.restSeconds,
                        requiredEquipment = exercise.requiredEquipment,
                        restrictionTags = exercise.restrictionTags,
                        authorizedAlternativeIds = exercise.authorizedAlternativeIds
                    )
                }
            )
        }
        return RoutineVersion(
            routineId = version.routineId,
            version = version.versionNumber,
            mode = RoutineMode.valueOf(version.mode),
            fidelity = RoutineFidelity.valueOf(version.fidelity),
            professionalSource = version.professionalSource,
            sourceDate = version.sourceDate,
            days = days,
            versionId = version.versionId
        )
    }
}
