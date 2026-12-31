package com.yttem.gymhousetraining

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WorkoutSessionPersistenceTest {
    @Test
    fun lookingForAnActiveSessionDoesNotCreateOne() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(
            context,
            GymHouseDatabase::class.java
        ).allowMainThreadQueries().build()
        try {
            val repository = RoomWorkoutSessionRepository(database.workoutSessionDao())
            assertEquals(null, repository.findActiveSessionId())

            val createdId = repository.getOrCreateActiveSession("Casa")
            assertEquals(createdId, repository.findActiveSessionId())
        } finally {
            database.close()
        }
    }

    @Test
    fun routineSessionKeepsVersionSnapshotAndRoutesSetsToTheSelectedExercise() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(
            context,
            GymHouseDatabase::class.java
        ).allowMainThreadQueries().build()
        var nextId = 0
        val repository = RoomWorkoutSessionRepository(
            database.workoutSessionDao(),
            now = { 30_000L },
            newId = { "routine-session-${++nextId}" }
        )
        try {
            val day = RoutineDay(
                id = "day-b",
                label = "Sesión B",
                exercises = listOf(
                    RoutineExercise("row-1", "jalon-al-pecho", sets = 3, repsMin = 8, repsMax = 12),
                    RoutineExercise("row-2", "press-inclinado", sets = 2, repsMin = 10, repsMax = 10)
                )
            )
            val sessionId = repository.startRoutineSession(
                routineName = "Fuerza",
                routineId = "routine-source",
                versionId = "version-7",
                day = day,
                locationName = "Gimnasio"
            )
            val firstSnapshot = repository.observeSession(sessionId).first()
            assertNotNull(firstSnapshot)
            assertEquals("routine-source", firstSnapshot?.session?.sourceRoutineId)
            assertEquals("version-7", firstSnapshot?.session?.sourceRoutineVersionId)
            assertEquals("Fuerza · Sesión B", firstSnapshot?.session?.name)
            assertEquals(2, firstSnapshot?.exercises?.size)
            assertEquals(3, firstSnapshot?.exercises?.get(0)?.exercise?.plannedSets)
            assertEquals(2, firstSnapshot?.exercises?.get(1)?.exercise?.plannedSets)

            repository.saveSet(
                sessionId = sessionId,
                exercisePosition = 1,
                exerciseName = "press inclinado",
                loadKg = 10.0,
                repetitions = 10,
                setId = null
            )
            val afterSet = repository.observeSession(sessionId).first()
            assertEquals(0, afterSet?.exercises?.get(0)?.sets?.size ?: -1)
            assertEquals(1, afterSet?.exercises?.get(1)?.sets?.size ?: -1)
            assertEquals(10, afterSet?.exercises?.get(1)?.sets?.single()?.repetitions)

            val replacementFailure = runCatching {
                repository.startRoutineSession(
                    routineName = "Otra rutina",
                    routineId = "routine-other",
                    versionId = "version-1",
                    day = day,
                    locationName = "Gimnasio"
                )
            }.exceptionOrNull()
            assertNotNull(replacementFailure)
            val preserved = repository.observeSession(sessionId).first()
            assertEquals("Fuerza · Sesión B", preserved?.session?.name)
            assertEquals(1, preserved?.exercises?.get(1)?.sets?.size ?: -1)
            assertEquals(10, preserved?.exercises?.get(1)?.sets?.single()?.repetitions)
        } finally {
            database.close()
        }
    }

    @Test
    fun sessionAndSetSurviveDatabaseReopenAndEditingKeepsIdentity() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "workout-session-${UUID.randomUUID()}.db"
        var nextId = 0
        val newId = { "session-test-${++nextId}" }
        var database = Room.databaseBuilder(
            context,
            GymHouseDatabase::class.java,
            databaseName
        ).addMigrations(MIGRATION_1_2).build()

        try {
            val repository = RoomWorkoutSessionRepository(
                database.workoutSessionDao(),
                now = { 10_000L },
                newId = newId
            )
            val sessionId = repository.getOrCreateActiveSession("Casa")
            val firstSet = repository.saveSet(
                sessionId = sessionId,
                exerciseName = "Remo con mancuerna",
                loadKg = 12.5,
                repetitions = 10,
                setId = null
            )
            repository.saveSet(
                sessionId = sessionId,
                exerciseName = "Remo con mancuerna",
                loadKg = 12.5,
                repetitions = 11,
                setId = firstSet.id
            )
            repository.saveRestTimerState(
                sessionId = sessionId,
                status = "RUNNING",
                durationSeconds = 90,
                remainingSeconds = 90,
                deadlineEpochMillis = 100_000L
            )
            val beforeClose = repository.observeSession(sessionId).first()
            assertNotNull(beforeClose)
            assertEquals(1, beforeClose?.exercises?.single()?.sets?.size ?: 0)
            assertEquals(11, beforeClose?.exercises?.single()?.sets?.single()?.repetitions ?: 0)
            database.close()

            database = Room.databaseBuilder(
                context,
                GymHouseDatabase::class.java,
                databaseName
            ).addMigrations(MIGRATION_1_2).build()
            val reopenedRepository = RoomWorkoutSessionRepository(
                database.workoutSessionDao(),
                now = { 20_000L },
                newId = newId
            )
            val restored = reopenedRepository.observeSession(sessionId).first()
            assertNotNull(restored)
            assertEquals("IN_PROGRESS", restored?.session?.status)
            assertEquals("Casa", restored?.session?.locationName)
            assertEquals("Remo con mancuerna", restored?.exercises?.single()?.exercise?.exerciseNameSnapshot)
            assertEquals(1, restored?.exercises?.single()?.sets?.size ?: 0)
            assertEquals(12.5, restored?.exercises?.single()?.sets?.single()?.loadValue ?: 0.0, 0.0)
            assertEquals(11, restored?.exercises?.single()?.sets?.single()?.repetitions ?: 0)
            assertTrue(restored?.exercises?.single()?.sets?.single()?.id == firstSet.id)
            assertEquals("RUNNING", restored?.session?.restTimerStatus)
            assertEquals(90, restored?.session?.restTimerDurationSeconds)
            assertEquals(90, restored?.session?.restTimerRemainingSeconds)
            assertEquals(100_000L, restored?.session?.restTimerDeadlineEpochMillis)
        } finally {
            database.close()
            context.deleteDatabase(databaseName)
        }
    }
}
