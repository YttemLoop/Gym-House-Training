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
class RoutinePersistenceTest {
    @Test
    fun routineAndImmutableVersionsSurviveDatabaseReopen() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "routine-persistence-${UUID.randomUUID()}.db"
        var nextId = 0
        val newId = { "generated-${++nextId}" }
        val routineId = "routine-persistence-test"
        val draft = RoutineVersion(
            routineId = routineId,
            version = 1,
            mode = RoutineMode.PERSONAL,
            days = listOf(
                RoutineDay(
                    id = "day-a",
                    label = "Sesión A",
                    exercises = listOf(
                        RoutineExercise(
                            id = "exercise-a",
                            exerciseId = "remo-con-mancuerna",
                            sets = 3,
                            repsMin = 8,
                            repsMax = 12,
                            loadValue = 10.0,
                            loadUnit = "kg_per_dumbbell",
                            restSeconds = 90,
                            requiredEquipment = setOf("mancuerna"),
                            restrictionTags = setOf("sin-dolor"),
                            authorizedAlternativeIds = setOf("remo-banda")
                        )
                    )
                )
            )
        )

        try {
            val firstDatabase = Room.databaseBuilder(
                context,
                GymHouseDatabase::class.java,
                databaseName
            ).build()
            val firstRepository = RoomRoutineRepository(
                firstDatabase.routineDao(),
                now = { 1_000L },
                newId = newId
            )
            val firstSaved = firstRepository.saveVersion("Rutina de prueba", draft)
            assertEquals(1, firstSaved.version)
            firstDatabase.close()

            val reopenedDatabase = Room.databaseBuilder(
                context,
                GymHouseDatabase::class.java,
                databaseName
            ).build()
            try {
                val reopenedRepository = RoomRoutineRepository(
                    reopenedDatabase.routineDao(),
                    now = { 2_000L },
                    newId = newId
                )
                val loadedFirst = reopenedRepository.loadVersion("generated-1")
                assertNotNull(loadedFirst)
                assertEquals(draft.days, loadedFirst?.days)

                val secondDraft = draft.copy(
                    days = listOf(draft.days.single().copy(label = "Sesión A modificada"))
                )
                val secondSaved = reopenedRepository.saveVersion("Rutina de prueba", secondDraft)
                assertEquals(2, secondSaved.version)

                val summaries = reopenedRepository.observeRoutines().first()
                assertEquals(1, summaries.size)
                assertEquals(2, summaries.single().currentVersionNumber)
                assertEquals(1, summaries.single().sessionCount)
                assertEquals(1, summaries.single().exerciseCount)

                val stillOriginal = reopenedRepository.loadVersion("generated-1")
                assertEquals("Sesión A", stillOriginal?.days?.single()?.label)
                val latest = summaries.single().currentVersionId?.let {
                    reopenedRepository.loadVersion(it)
                }
                assertEquals("Sesión A modificada", latest?.days?.single()?.label)
                assertTrue(latest?.days?.single()?.exercises?.single()?.requiredEquipment == setOf("mancuerna"))
            } finally {
                reopenedDatabase.close()
            }
        } finally {
            context.deleteDatabase(databaseName)
        }
    }
}
