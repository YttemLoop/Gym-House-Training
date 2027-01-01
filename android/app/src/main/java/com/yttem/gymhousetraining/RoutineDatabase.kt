package com.yttem.gymhousetraining

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Relation
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey val id: String,
    val name: String,
    val mode: String,
    val status: String,
    val currentVersionNumber: Int,
    val currentVersionId: String?,
    val sessionCount: Int,
    val exerciseCount: Int,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long
)

@Entity(
    tableName = "routine_versions",
    foreignKeys = [
        ForeignKey(
            entity = RoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["routineId"]),
        Index(value = ["routineId", "versionNumber"], unique = true)
    ]
)
data class RoutineVersionEntity(
    @PrimaryKey val versionId: String,
    val routineId: String,
    val versionNumber: Int,
    val mode: String,
    val fidelity: String,
    val professionalSource: String?,
    val sourceDate: String?,
    val createdAtEpochMillis: Long
)

@Entity(
    tableName = "routine_days",
    foreignKeys = [
        ForeignKey(
            entity = RoutineVersionEntity::class,
            parentColumns = ["versionId"],
            childColumns = ["versionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["versionId"]),
        Index(value = ["versionId", "position"], unique = true)
    ]
)
data class RoutineDayEntity(
    @PrimaryKey val rowId: String,
    val domainId: String,
    val versionId: String,
    val position: Int,
    val label: String
)

@Entity(
    tableName = "routine_exercises",
    foreignKeys = [
        ForeignKey(
            entity = RoutineDayEntity::class,
            parentColumns = ["rowId"],
            childColumns = ["dayRowId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["dayRowId"]),
        Index(value = ["dayRowId", "position"], unique = true)
    ]
)
data class RoutineExerciseEntity(
    @PrimaryKey val rowId: String,
    val domainId: String,
    val dayRowId: String,
    val position: Int,
    val exerciseId: String,
    val sets: Int?,
    val repsMin: Int?,
    val repsMax: Int?,
    val loadValue: Double?,
    val loadUnit: String?,
    val restSeconds: Int?,
    val requiredEquipment: Set<String>,
    val restrictionTags: Set<String>,
    val authorizedAlternativeIds: Set<String>
)

class RoutineConverters {
    @TypeConverter
    fun fromStringSet(values: Set<String>): String =
        values.sorted().joinToString(separator = "\u001F")

    @TypeConverter
    fun toStringSet(value: String): Set<String> =
        value.takeIf { it.isNotEmpty() }?.split("\u001F")?.toSet().orEmpty()
}

data class RoutineVersionWithDays(
    @Embedded val version: RoutineVersionEntity,
    @Relation(
        parentColumn = "versionId",
        entityColumn = "versionId",
        entity = RoutineDayEntity::class
    )
    val days: List<RoutineDayWithExercises>
)

data class RoutineDayWithExercises(
    @Embedded val day: RoutineDayEntity,
    @Relation(
        parentColumn = "rowId",
        entityColumn = "dayRowId",
        entity = RoutineExerciseEntity::class
    )
    val exercises: List<RoutineExerciseEntity>
)

@Dao
abstract class RoutineDao {
    @Query("SELECT * FROM routines ORDER BY updatedAtEpochMillis DESC")
    abstract fun observeRoutines(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routines WHERE id = :routineId LIMIT 1")
    abstract suspend fun getRoutine(routineId: String): RoutineEntity?

    @Query("SELECT COALESCE(MAX(versionNumber), 0) FROM routine_versions WHERE routineId = :routineId")
    abstract suspend fun latestVersionNumber(routineId: String): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun insertRoutine(routine: RoutineEntity)

    @Update
    abstract suspend fun updateRoutine(routine: RoutineEntity)

    @Insert
    abstract suspend fun insertVersion(version: RoutineVersionEntity)

    @Insert
    abstract suspend fun insertDays(days: List<RoutineDayEntity>)

    @Insert
    abstract suspend fun insertExercises(exercises: List<RoutineExerciseEntity>)

    @Transaction
    @Query("SELECT * FROM routine_versions WHERE versionId = :versionId LIMIT 1")
    abstract suspend fun getVersion(versionId: String): RoutineVersionWithDays?

    @Transaction
    open suspend fun saveVersion(
        routine: RoutineEntity,
        version: RoutineVersionEntity,
        days: List<RoutineDayEntity>,
        exercises: List<RoutineExerciseEntity>
    ): Int {
        val existingRoutine = getRoutine(routine.id)
        val nextVersion = latestVersionNumber(routine.id) + 1
        val updatedRoutine = routine.copy(
            currentVersionNumber = nextVersion,
            createdAtEpochMillis = existingRoutine?.createdAtEpochMillis ?: routine.createdAtEpochMillis
        )
        if (existingRoutine == null) insertRoutine(updatedRoutine) else updateRoutine(updatedRoutine)
        insertVersion(version.copy(versionNumber = nextVersion))
        if (days.isNotEmpty()) insertDays(days)
        if (exercises.isNotEmpty()) insertExercises(exercises)
        return nextVersion
    }
}

@Database(
    entities = [
        RoutineEntity::class,
        RoutineVersionEntity::class,
        RoutineDayEntity::class,
        RoutineExerciseEntity::class,
        WorkoutSessionEntity::class,
        WorkoutSessionExerciseEntity::class,
        WorkoutSetEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(RoutineConverters::class)
abstract class GymHouseDatabase : RoomDatabase() {
    abstract fun routineDao(): RoutineDao
    abstract fun workoutSessionDao(): WorkoutSessionDao
}
