package com.yttem.gymhousetraining

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

@Entity(
    tableName = "workout_sessions",
    indices = [Index(value = ["status", "startedAtEpochMillis"])]
)
data class WorkoutSessionEntity(
    @androidx.room.PrimaryKey val id: String,
    val name: String,
    val status: String,
    val locationName: String?,
    val sourceRoutineId: String?,
    val sourceRoutineVersionId: String?,
    val startedAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val finishedAtEpochMillis: Long?,
    val restTimerStatus: String,
    val restTimerDurationSeconds: Int?,
    val restTimerRemainingSeconds: Int?,
    val restTimerDeadlineEpochMillis: Long?
)

@Entity(
    tableName = "workout_session_exercises",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["sessionId"]), Index(value = ["sessionId", "position"], unique = true)]
)
data class WorkoutSessionExerciseEntity(
    @androidx.room.PrimaryKey val id: String,
    val sessionId: String,
    val position: Int,
    val sourceRoutineExerciseId: String?,
    val exerciseId: String?,
    val exerciseNameSnapshot: String,
    val plannedSets: Int?,
    val repsMin: Int?,
    val repsMax: Int?,
    val loadValue: Double?,
    val loadUnit: String,
    val restSeconds: Int?
)

@Entity(
    tableName = "workout_sets",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSessionExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionExerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["sessionExerciseId"]), Index(value = ["sessionExerciseId", "position"], unique = true)]
)
data class WorkoutSetEntity(
    @androidx.room.PrimaryKey val id: String,
    val sessionExerciseId: String,
    val position: Int,
    val loadValue: Double,
    val loadUnit: String,
    val repetitions: Int,
    val rpe: Double?,
    val rir: Int?,
    val status: String,
    val completedAtEpochMillis: Long?,
    val note: String?
)

data class WorkoutSessionWithExercises(
    @Embedded val session: WorkoutSessionEntity,
    @Relation(
        entity = WorkoutSessionExerciseEntity::class,
        parentColumn = "id",
        entityColumn = "sessionId"
    )
    val exercises: List<WorkoutExerciseWithSets>
)

data class WorkoutExerciseWithSets(
    @Embedded val exercise: WorkoutSessionExerciseEntity,
    @Relation(parentColumn = "id", entityColumn = "sessionExerciseId")
    val sets: List<WorkoutSetEntity>
)

@Dao
abstract class WorkoutSessionDao {
    @Query("SELECT * FROM workout_sessions WHERE status IN ('IN_PROGRESS', 'PAUSED') ORDER BY startedAtEpochMillis DESC LIMIT 1")
    abstract suspend fun findActiveSession(): WorkoutSessionEntity?

    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE id = :sessionId LIMIT 1")
    abstract fun observeSession(sessionId: String): kotlinx.coroutines.flow.Flow<WorkoutSessionWithExercises?>

    @Query("SELECT * FROM workout_session_exercises WHERE sessionId = :sessionId AND position = :position LIMIT 1")
    abstract suspend fun findExercise(sessionId: String, position: Int): WorkoutSessionExerciseEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM workout_sets WHERE sessionExerciseId IN (SELECT id FROM workout_session_exercises WHERE sessionId = :sessionId))")
    abstract suspend fun hasAnySets(sessionId: String): Boolean

    @Query("DELETE FROM workout_session_exercises WHERE sessionId = :sessionId")
    abstract suspend fun deleteExercises(sessionId: String)

    @Query("SELECT COUNT(*) FROM workout_sets WHERE sessionExerciseId = :exerciseId")
    abstract suspend fun countSets(exerciseId: String): Int

    @Query("SELECT * FROM workout_sets WHERE id = :setId LIMIT 1")
    abstract suspend fun getSet(setId: String): WorkoutSetEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun insertSession(session: WorkoutSessionEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun insertExercise(exercise: WorkoutSessionExerciseEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun insertExercises(exercises: List<WorkoutSessionExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun insertSet(set: WorkoutSetEntity)

    @Update
    abstract suspend fun updateExercise(exercise: WorkoutSessionExerciseEntity)

    @Update
    abstract suspend fun updateSet(set: WorkoutSetEntity)

    @Query("DELETE FROM workout_sets WHERE id = :setId")
    abstract suspend fun deleteSet(setId: String)

    @Query("UPDATE workout_sessions SET status = :status, updatedAtEpochMillis = :now, finishedAtEpochMillis = :finishedAt WHERE id = :sessionId")
    abstract suspend fun setSessionStatus(sessionId: String, status: String, now: Long, finishedAt: Long?)

    @Query("""
        UPDATE workout_sessions
        SET restTimerStatus = :timerStatus,
            restTimerDurationSeconds = :durationSeconds,
            restTimerRemainingSeconds = :remainingSeconds,
            restTimerDeadlineEpochMillis = :deadlineEpochMillis,
            updatedAtEpochMillis = :now
        WHERE id = :sessionId
    """)
    abstract suspend fun updateRestTimer(
        sessionId: String,
        timerStatus: String,
        durationSeconds: Int?,
        remainingSeconds: Int?,
        deadlineEpochMillis: Long?,
        now: Long
    )

    @Update
    abstract suspend fun updateSession(session: WorkoutSessionEntity)

    @Transaction
    open suspend fun ensureSession(candidate: WorkoutSessionEntity): WorkoutSessionEntity {
        val existing = findActiveSession()
        if (existing != null) return existing
        insertSession(candidate)
        return candidate
    }

    @Transaction
    open suspend fun startRoutineSession(
        candidate: WorkoutSessionEntity,
        exercises: List<WorkoutSessionExerciseEntity>
    ): WorkoutSessionEntity {
        require(exercises.isNotEmpty()) { "La sesión necesita al menos un ejercicio." }
        val existing = findActiveSession()
        val session = if (existing == null) {
            insertSession(candidate)
            candidate
        } else {
            require(!hasAnySets(existing.id)) {
                "Hay series registradas en la sesión actual. Termínala antes de iniciar otra rutina."
            }
            deleteExercises(existing.id)
            candidate.copy(
                id = existing.id,
                startedAtEpochMillis = existing.startedAtEpochMillis
            ).also { updateSession(it) }
        }
        insertExercises(exercises.map { it.copy(sessionId = session.id) })
        return session
    }

    @Transaction
    open suspend fun saveSet(
        sessionId: String,
        exerciseName: String,
        load: Double,
        reps: Int,
        setId: String?,
        now: Long,
        exercisePosition: Int,
        newExerciseId: String,
        newSetId: String
    ): WorkoutSetEntity {
        require(exerciseName.isNotBlank())
        require(load >= 0.0 && load.isFinite())
        require(reps in 1..999)
        val session = findActiveSession() ?: error("No hay una sesión activa.")
        require(session.id == sessionId) { "La sesión ya no está activa." }
        val exercise = findExercise(sessionId, exercisePosition) ?: WorkoutSessionExerciseEntity(
            id = newExerciseId,
            sessionId = sessionId,
            position = exercisePosition,
            sourceRoutineExerciseId = null,
            exerciseId = null,
            exerciseNameSnapshot = exerciseName.trim(),
            plannedSets = null,
            repsMin = null,
            repsMax = null,
            loadValue = null,
            loadUnit = "kg",
            restSeconds = null
        ).also { insertExercise(it) }
        if (exercise.exerciseNameSnapshot != exerciseName.trim()) {
            updateExercise(exercise.copy(exerciseNameSnapshot = exerciseName.trim()))
        }
        if (setId != null) {
            val existingSet = getSet(setId) ?: error("La serie que intentas editar ya no existe.")
            require(existingSet.sessionExerciseId == exercise.id)
            // Replace only the selected set; sibling records remain untouched.
            val persisted = existingSet.copy(loadValue = load, repetitions = reps, completedAtEpochMillis = now)
            updateSet(persisted)
            updateSession(session.copy(updatedAtEpochMillis = now))
            return persisted
        }
        val position = countSets(exercise.id)
        val created = WorkoutSetEntity(
            id = newSetId,
            sessionExerciseId = exercise.id,
            position = position,
            loadValue = load,
            loadUnit = "kg",
            repetitions = reps,
            rpe = null,
            rir = null,
            status = "COMPLETED",
            completedAtEpochMillis = now,
            note = null
        )
        insertSet(created)
        updateSession(session.copy(updatedAtEpochMillis = now))
        return created
    }
}


interface WorkoutSessionRepository {
    suspend fun findActiveSessionId(): String?
    suspend fun getOrCreateActiveSession(locationName: String?): String
    suspend fun startRoutineSession(
        routineName: String,
        routineId: String,
        versionId: String,
        day: RoutineDay,
        locationName: String?
    ): String
    fun observeSession(sessionId: String): kotlinx.coroutines.flow.Flow<WorkoutSessionWithExercises?>
    suspend fun saveSet(sessionId: String, exercisePosition: Int = 0, exerciseName: String, loadKg: Double, repetitions: Int, setId: String?): WorkoutSetEntity
    suspend fun deleteSet(setId: String)
    suspend fun setStatus(sessionId: String, status: String)
    suspend fun saveRestTimerState(
        sessionId: String,
        status: String,
        durationSeconds: Int?,
        remainingSeconds: Int?,
        deadlineEpochMillis: Long?
    )
}

class RoomWorkoutSessionRepository(
    private val dao: WorkoutSessionDao,
    private val now: () -> Long = System::currentTimeMillis,
    private val newId: () -> String = { UUID.randomUUID().toString() }
) : WorkoutSessionRepository {
    override suspend fun findActiveSessionId(): String? = dao.findActiveSession()?.id

    override suspend fun getOrCreateActiveSession(locationName: String?): String {
        val timestamp = now()
        return dao.ensureSession(
            WorkoutSessionEntity(
                id = newId(),
                name = "Sesión libre",
                status = "IN_PROGRESS",
                locationName = locationName,
                sourceRoutineId = null,
                sourceRoutineVersionId = null,
                startedAtEpochMillis = timestamp,
                updatedAtEpochMillis = timestamp,
                finishedAtEpochMillis = null,
                restTimerStatus = "IDLE",
                restTimerDurationSeconds = null,
                restTimerRemainingSeconds = null,
                restTimerDeadlineEpochMillis = null
            )
        ).id
    }

    override suspend fun startRoutineSession(
        routineName: String,
        routineId: String,
        versionId: String,
        day: RoutineDay,
        locationName: String?
    ): String {
        require(routineName.isNotBlank())
        require(day.exercises.isNotEmpty()) { "Añade ejercicios a esta sesión antes de iniciarla." }
        val timestamp = now()
        val sessionId = newId()
        val session = WorkoutSessionEntity(
            id = sessionId,
            name = "$routineName · ${day.label}",
            status = "IN_PROGRESS",
            locationName = locationName,
            sourceRoutineId = routineId,
            sourceRoutineVersionId = versionId,
            startedAtEpochMillis = timestamp,
            updatedAtEpochMillis = timestamp,
            finishedAtEpochMillis = null,
            restTimerStatus = "IDLE",
            restTimerDurationSeconds = null,
            restTimerRemainingSeconds = null,
            restTimerDeadlineEpochMillis = null
        )
        val exercises = day.exercises.mapIndexed { index, exercise ->
            WorkoutSessionExerciseEntity(
                id = newId(),
                sessionId = sessionId,
                position = index,
                sourceRoutineExerciseId = exercise.id,
                exerciseId = exercise.exerciseId,
                exerciseNameSnapshot = exercise.exerciseId.replace("-", " "),
                plannedSets = exercise.sets,
                repsMin = exercise.repsMin,
                repsMax = exercise.repsMax,
                loadValue = exercise.loadValue,
                loadUnit = exercise.loadUnit ?: "kg",
                restSeconds = exercise.restSeconds
            )
        }
        return dao.startRoutineSession(session, exercises).id
    }

    override fun observeSession(sessionId: String) = dao.observeSession(sessionId).map { aggregate ->
        aggregate?.copy(
            exercises = aggregate.exercises
                .sortedBy { it.exercise.position }
                .map { exercise ->
                    exercise.copy(sets = exercise.sets.sortedBy { it.position })
                }
        )
    }

    override suspend fun saveSet(
        sessionId: String,
        exercisePosition: Int,
        exerciseName: String,
        loadKg: Double,
        repetitions: Int,
        setId: String?
    ): WorkoutSetEntity = dao.saveSet(
        sessionId = sessionId,
        exerciseName = exerciseName,
        load = loadKg,
        reps = repetitions,
        setId = setId,
        now = now(),
        exercisePosition = exercisePosition,
        newExerciseId = newId(),
        newSetId = newId()
    )

    override suspend fun deleteSet(setId: String) = dao.deleteSet(setId)

    override suspend fun setStatus(sessionId: String, status: String) {
        require(status in setOf("IN_PROGRESS", "PAUSED", "FINISHED", "INTERRUPTED"))
        dao.setSessionStatus(
            sessionId = sessionId,
            status = status,
            now = now(),
            finishedAt = if (status == "FINISHED") now() else null
        )
    }
    override suspend fun saveRestTimerState(
        sessionId: String,
        status: String,
        durationSeconds: Int?,
        remainingSeconds: Int?,
        deadlineEpochMillis: Long?
    ) {
        require(status in setOf("IDLE", "RUNNING", "PAUSED", "COMPLETED", "OVERTIME", "INTERRUPTED"))
        dao.updateRestTimer(
            sessionId = sessionId,
            timerStatus = status,
            durationSeconds = durationSeconds,
            remainingSeconds = remainingSeconds,
            deadlineEpochMillis = deadlineEpochMillis,
            now = now()
        )
    }
}

data class WorkoutSessionUiState(
    val session: WorkoutSessionWithExercises? = null,
    val isLoading: Boolean = true,
    val isSavingSet: Boolean = false,
    val lastSavedSetId: String? = null,
    val saveRevision: Long = 0L,
    val selectedExercisePosition: Int = 0,
    val error: String? = null
)

class WorkoutSessionViewModel(
    private val repository: WorkoutSessionRepository
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(WorkoutSessionUiState())
    val uiState = mutableUiState.asStateFlow()
    private var activeSessionId: String? = null

    private var observingSession = false
    private var sessionObservationJob: Job? = null

    init {
        // Session recovery belongs to the ViewModel lifecycle, not to a screen being composed.
        startOrResume(locationName = null)
    }

    fun startOrResume(locationName: String?) {
        if (observingSession) return
        observingSession = true
        viewModelScope.launch {
            try {
                val id = repository.findActiveSessionId()
                if (id == null) {
                    observingSession = false
                    mutableUiState.update { it.copy(isLoading = false, session = null, error = null) }
                } else {
                    observeActiveSession(id)
                }
            } catch (cancelled: CancellationException) {
                observingSession = false
                throw cancelled
            } catch (_: Exception) {
                observingSession = false
                mutableUiState.update {
                    it.copy(isLoading = false, error = "No se pudo recuperar la sesión guardada.")
                }
            }
        }
    }

    fun startFreeSession(locationName: String?) {
        val currentStatus = mutableUiState.value.session?.session?.status
        if (currentStatus == "IN_PROGRESS" || currentStatus == "PAUSED") return
        // A finished session's observer may still be unwinding when the user taps
        // "Nueva sesión". Replacing the active id makes the old observer harmless.
        if (observingSession && currentStatus != "FINISHED" && currentStatus != "INTERRUPTED") return
        observingSession = true
        viewModelScope.launch {
            try {
                val id = repository.getOrCreateActiveSession(locationName)
                observeActiveSession(id)
            } catch (cancelled: CancellationException) {
                observingSession = false
                throw cancelled
            } catch (_: Exception) {
                observingSession = false
                mutableUiState.update {
                    it.copy(isLoading = false, error = "No se pudo iniciar una sesión nueva.")
                }
            }
        }
    }

    private fun observeActiveSession(id: String) {
        if (activeSessionId == id && sessionObservationJob?.isActive == true) return
        sessionObservationJob?.cancel()
        activeSessionId = id
        observingSession = true
        sessionObservationJob = viewModelScope.launch {
            try {
                repository.observeSession(id)
                    .onEach { session ->
                        mutableUiState.update { it.copy(session = session, isLoading = false) }
                    }
                    .first { session ->
                        session?.session?.status == "FINISHED" ||
                            session?.session?.status == "INTERRUPTED" ||
                            session == null
                    }
            } finally {
                if (activeSessionId == id) {
                    activeSessionId = null
                    observingSession = false
                    sessionObservationJob = null
                }
            }
        }
    }

    fun selectExercise(position: Int) {
        val count = mutableUiState.value.session?.exercises?.size ?: return
        if (position in 0 until count) {
            mutableUiState.update { it.copy(selectedExercisePosition = position, error = null) }
        }
    }

    fun startRoutineSession(
        routineName: String,
        routineId: String,
        versionId: String,
        day: RoutineDay,
        locationName: String?
    ) {
        viewModelScope.launch {
            try {
                val id = repository.startRoutineSession(routineName, routineId, versionId, day, locationName)
                activeSessionId = id
                mutableUiState.update { it.copy(selectedExercisePosition = 0, error = null) }
                observeActiveSession(id)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                mutableUiState.update { it.copy(error = error.message ?: "No se pudo iniciar la rutina.") }
            }
        }
    }

    fun saveSet(exerciseName: String, loadKg: Double, repetitions: Int, setId: String? = null) {
        val sessionId = activeSessionId ?: return
        if (mutableUiState.value.isSavingSet) return
        mutableUiState.update { it.copy(isSavingSet = true, error = null) }
        viewModelScope.launch {
            try {
                val position = mutableUiState.value.selectedExercisePosition
                val saved = repository.saveSet(sessionId, position, exerciseName, loadKg, repetitions, setId)
                if (setId == null) {
                    val plannedRest = mutableUiState.value.session?.exercises
                        ?.firstOrNull { it.exercise.position == position }?.exercise?.restSeconds
                    val restSeconds = (plannedRest ?: 90).coerceIn(0, 600)
                    if (restSeconds > 0) {
                        repository.saveRestTimerState(
                            sessionId = sessionId,
                            status = "RUNNING",
                            durationSeconds = restSeconds,
                            remainingSeconds = restSeconds,
                            deadlineEpochMillis = System.currentTimeMillis() + restSeconds * 1_000L
                        )
                    }
                }
                mutableUiState.update { it.copy(isSavingSet = false, lastSavedSetId = saved.id, saveRevision = it.saveRevision + 1, error = null) }
            } catch (cancelled: CancellationException) {
                mutableUiState.update { it.copy(isSavingSet = false) }
                throw cancelled
            } catch (_: Exception) {
                mutableUiState.update {
                    it.copy(isSavingSet = false, error = "No se pudo guardar la serie. No hemos borrado tus datos.")
                }
            }
        }
    }

    fun deleteSet(setId: String) {
        viewModelScope.launch {
            try {
                repository.deleteSet(setId)
                activeSessionId?.let { sessionId ->
                    repository.saveRestTimerState(
                        sessionId = sessionId,
                        status = "IDLE",
                        durationSeconds = null,
                        remainingSeconds = null,
                        deadlineEpochMillis = null
                    )
                }
                mutableUiState.update { it.copy(error = null) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutableUiState.update { it.copy(error = "No se pudo deshacer la serie.") }
            }
        }
    }

    fun saveRestTimerSnapshot(snapshot: RestTimerSnapshot, durationSeconds: Int) {
        val sessionId = activeSessionId ?: return
        val now = System.currentTimeMillis()
        val status = snapshot.status.name
        val remaining = when (snapshot.status) {
            RestTimerStatus.RUNNING, RestTimerStatus.PAUSED -> snapshot.remainingSeconds
            else -> null
        }
        val deadline = when (snapshot.status) {
            RestTimerStatus.RUNNING -> now + snapshot.remainingSeconds * 1_000L
            RestTimerStatus.COMPLETED -> now
            RestTimerStatus.OVERTIME -> now - snapshot.overtimeSeconds * 1_000L
            else -> null
        }
        viewModelScope.launch {
            try {
                repository.saveRestTimerState(
                    sessionId = sessionId,
                    status = status,
                    durationSeconds = durationSeconds.takeIf { it > 0 },
                    remainingSeconds = remaining,
                    deadlineEpochMillis = deadline
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutableUiState.update { it.copy(error = "No se pudo guardar el temporizador. El entrenamiento sigue guardado.") }
            }
        }
    }

    fun pauseSession() = changeStatus("PAUSED")
    fun resumeSession() = changeStatus("IN_PROGRESS")
    fun finishSession() = changeStatus("FINISHED")

    private fun changeStatus(status: String) {
        val sessionId = activeSessionId ?: return
        viewModelScope.launch {
            try {
                repository.setStatus(sessionId, status)
                val timer = mutableUiState.value.session?.session
                when {
                    status == "PAUSED" && timer?.restTimerStatus == "RUNNING" -> {
                        val remaining = (((timer.restTimerDeadlineEpochMillis ?: System.currentTimeMillis()) -
                            System.currentTimeMillis()).coerceAtLeast(0L) + 999L) / 1_000L
                        repository.saveRestTimerState(
                            sessionId = sessionId,
                            status = "PAUSED",
                            durationSeconds = timer.restTimerDurationSeconds,
                            remainingSeconds = remaining.toInt(),
                            deadlineEpochMillis = null
                        )
                    }
                    status == "FINISHED" || status == "INTERRUPTED" -> {
                        repository.saveRestTimerState(
                            sessionId = sessionId,
                            status = "IDLE",
                            durationSeconds = null,
                            remainingSeconds = null,
                            deadlineEpochMillis = null
                        )
                    }
                }
                mutableUiState.update { it.copy(error = null) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutableUiState.update { it.copy(error = "No se pudo actualizar el estado de la sesión.") }
            }
        }
    }
}

class WorkoutSessionViewModelFactory(
    private val repository: WorkoutSessionRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(WorkoutSessionViewModel::class.java))
        return WorkoutSessionViewModel(repository) as T
    }
}
