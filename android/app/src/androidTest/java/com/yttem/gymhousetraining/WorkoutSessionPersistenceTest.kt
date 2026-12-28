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
            assertEquals("IN_PROGRESS", restored?.session?.status)\n            assertEquals("Casa", restored?.session?.locationName)
            assertEquals("Remo con mancuerna", restored?.exercises?.single()?.exercise?.exerciseNameSnapshot)
            assertEquals(1, restored?.exercises?.single()?.sets?.size ?: 0)
            assertEquals(12.5, restored?.exercises?.single()?.sets?.single()?.loadValue ?: 0.0, 0.0)
            assertEquals(11, restored?.exercises?.single()?.sets?.single()?.repetitions ?: 0)
            assertTrue(restored?.exercises?.single()?.sets?.single()?.id == firstSet.id)
        } finally {
            database.close()
            context.deleteDatabase(databaseName)
        }
    }
}
