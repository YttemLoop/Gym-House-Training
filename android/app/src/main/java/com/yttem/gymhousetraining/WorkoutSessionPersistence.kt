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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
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

    @Query("SELECT * FROM workout_session_exercises WHERE sessionId = :sessionId ORDER BY position LIMIT 1")
    abstract suspend fun findFirstExercise(sessionId: String): WorkoutSessionExerciseEntity?

    @Query("SELECT COUNT(*) FROM workout_sets WHERE sessionExerciseId = :exerciseId")
    abstract suspend fun countSets(exerciseId: String): Int

    @Query("SELECT * FROM workout_sets WHERE id = :setId LIMIT 1")
    abstract suspend fun getSet(setId: String): WorkoutSetEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun insertSession(session: WorkoutSessionEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun insertExercise(exercise: WorkoutSessionExerciseEntity)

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
    open suspend fun saveSet(
        sessionId: String,
        exerciseName: String,
        load: Double,
        reps: Int,
        setId: String?,
        now: Long,
        newExerciseId: String,
        newSetId: String
    ): WorkoutSetEntity {
        require(exerciseName.isNotBlank())
        require(load >= 0.0 && load.isFinite())
        require(reps in 1..999)
        val session = findActiveSession() ?: error("No hay una sesión activa.")
        require(session.id == sessionId) { "La sesión ya no está activa." }
        val exercise = findFirstExercise(sessionId) ?: WorkoutSessionExerciseEntity(
            id = newExerciseId,
            sessionId = sessionId,
            position = 0,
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
    suspend fun getOrCreateActiveSession(locationName: String?): String
    fun observeSession(sessionId: String): kotlinx.coroutines.flow.Flow<WorkoutSessionWithExercises?>
    suspend fun saveSet(sessionId: String, exerciseName: String, loadKg: Double, repetitions: Int, setId: String?): WorkoutSetEntity
    suspend fun deleteSet(setId: String)
    suspend fun setStatus(sessionId: String, status: String)
}

class RoomWorkoutSessionRepository(
    private val dao: WorkoutSessionDao,
    private val now: () -> Long = System::currentTimeMillis,
    private val newId: () -> String = { UUID.randomUUID().toString() }
) : WorkoutSessionRepository {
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

    override fun observeSession(sessionId: String) = dao.observeSession(sessionId)

    override suspend fun saveSet(
        sessionId: String,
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
}

data class WorkoutSessionUiState(
    val session: WorkoutSessionWithExercises? = null,
    val isLoading: Boolean = true,
    val isSavingSet: Boolean = false,
    val lastSavedSetId: String? = null,
    val saveRevision: Long = 0L,
    val error: String? = null
)

class WorkoutSessionViewModel(
    private val repository: WorkoutSessionRepository
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(WorkoutSessionUiState())
    val uiState = mutableUiState.asStateFlow()
    private var activeSessionId: String? = null

    private var observingSession = false

    fun startOrResume(locationName: String?) {
        if (observingSession) return
        observingSession = true
        viewModelScope.launch {
            try {
                val id = repository.getOrCreateActiveSession(locationName)
                activeSessionId = id
                repository.observeSession(id).collect { session ->
                    mutableUiState.update { it.copy(session = session, isLoading = false) }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                observingSession = false
                mutableUiState.update {
                    it.copy(isLoading = false, error = "No se pudo recuperar la sesión guardada.")
                }
            }
        }
    }

    fun saveSet(exerciseName: String, loadKg: Double, repetitions: Int, setId: String? = null) {
        val sessionId = activeSessionId ?: return
        if (mutableUiState.value.isSavingSet) return
        mutableUiState.update { it.copy(isSavingSet = true, error = null) }
        viewModelScope.launch {
            try {
                val saved = repository.saveSet(sessionId, exerciseName, loadKg, repetitions, setId)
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
                mutableUiState.update { it.copy(error = null) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutableUiState.update { it.copy(error = "No se pudo deshacer la serie.") }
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
