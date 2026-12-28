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

    @Update
    abstract suspend fun updateSession(session: WorkoutSessionEntity)

    @Transaction
    open suspend fun ensureSession(now: Long, newId: () -> String): WorkoutSessionEntity {
        val existing = findActiveSession()
        if (existing != null) return existing
        return WorkoutSessionEntity(
            id = newId(),
            name = "Sesión libre",
            status = "IN_PROGRESS",
            locationName = null,
            sourceRoutineId = null,
            sourceRoutineVersionId = null,
            startedAtEpochMillis = now,
            updatedAtEpochMillis = now,
            finishedAtEpochMillis = null,
            restTimerStatus = "IDLE",
            restTimerDurationSeconds = null,
            restTimerRemainingSeconds = null,
            restTimerDeadlineEpochMillis = null
        ).also { insertSession(it) }
    }

    @Transaction
    open suspend fun saveSet(
        sessionId: String,
        exerciseName: String,
        load: Double,
        reps: Int,
        setId: String?,
        now: Long,
        newId: () -> String
    ): WorkoutSetEntity {
        require(exerciseName.isNotBlank())
        require(load >= 0.0 && load.isFinite())
        require(reps in 1..999)
        val session = findActiveSession() ?: error("No hay una sesión activa.")
        require(session.id == sessionId) { "La sesión ya no está activa." }
        val exercise = findFirstExercise(sessionId) ?: WorkoutSessionExerciseEntity(
            id = newId(),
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
        val existingSet = setId?.let { getSet(it) }
        if (existingSet != null) {
            require(existingSet.sessionExerciseId == exercise.id)
            // Replace only the selected set; sibling records remain untouched.
            val persisted = existingSet.copy(loadValue = load, repetitions = reps, completedAtEpochMillis = now)
            updateSet(persisted)
            updateSession(session.copy(updatedAtEpochMillis = now))
            return persisted
        }
        val position = countSets(exercise.id)
        val created = WorkoutSetEntity(
            id = newId(),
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
