package com.yttem.gymhousetraining

import android.content.Context
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ForjaSessionCardTest {
    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var database: GymHouseDatabase
    private lateinit var viewModel: WorkoutSessionViewModel

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, GymHouseDatabase::class.java)
            .allowMainThreadQueries()
            .addMigrations(MIGRATION_1_2)
            .build()
        viewModel = WorkoutSessionViewModel(RoomWorkoutSessionRepository(database.workoutSessionDao()))
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun showForja(darkTheme: Boolean = true) {
        composeRule.setContent {
            TempleTheme(darkTheme = darkTheme) {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    ForjaSessionCard(viewModel, "Casa")
                }
            }
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            !viewModel.uiState.value.isLoading
        }
        composeRule.onNodeWithTag("forja_start_free_session")
            .assertIsDisplayed()
            .performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session != null
        }
    }

    @Test
    fun openingTrainingDoesNotCreateSessionUntilUserStarts() {
        composeRule.setContent {
            TempleTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    ForjaSessionCard(viewModel, "Casa")
                }
            }
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            !viewModel.uiState.value.isLoading
        }
        assertNull(viewModel.uiState.value.session)
        composeRule.onNodeWithTag("forja_start_free_session")
            .assertIsDisplayed()
            .performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session != null
        }
    }

    @Test
    fun perSetStepperValuesCanBeRegisteredAndUndone() {
        showForja()

        composeRule.onNodeWithTag("forja_exercise_name").performTextInput("Sentadilla goblet")
        composeRule.onNodeWithTag("forja_load_plus").performClick()
        composeRule.onNodeWithTag("forja_reps_plus").performClick()
        composeRule.onNodeWithTag("forja_register_set").assertIsEnabled().performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session?.exercises?.firstOrNull()?.sets?.size == 1
        }
        val recorded = viewModel.uiState.value.session?.exercises?.single()?.sets?.single()
        assertEquals(0.5, recorded?.loadValue ?: -1.0, 0.0)
        assertEquals(9, recorded?.repetitions ?: -1)
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session?.session?.restTimerStatus == "RUNNING"
        }
        assertEquals(90, viewModel.uiState.value.session?.session?.restTimerDurationSeconds)

        composeRule.onNodeWithTag("forja_undo_set").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session?.exercises?.firstOrNull()?.sets?.isEmpty() == true &&
                viewModel.uiState.value.session?.session?.restTimerStatus == "IDLE"
        }
        composeRule.onNodeWithText(
            "AÚN NO HAY REGISTROS"
        ).assertIsDisplayed()
    }

    @Test
    fun previouslyRegisteredSetCanBeEditedWithoutDuplicatingIt() {
        showForja()

        composeRule.onNodeWithTag("forja_exercise_name").performTextInput("Remo con mancuerna")
        composeRule.onNodeWithTag("forja_register_set").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session?.exercises?.firstOrNull()?.sets?.size == 1
        }
        val originalId = viewModel.uiState.value.session?.exercises?.single()?.sets?.single()?.id

        composeRule.onNodeWithTag("forja_edit_set_1").performClick()
        composeRule.onNodeWithTag("forja_reps_plus").performClick()
        composeRule.onNodeWithTag("forja_register_set").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session?.exercises?.firstOrNull()?.sets?.singleOrNull()?.repetitions == 9
        }
        val editedSet = viewModel.uiState.value.session?.exercises?.single()?.sets?.single()
        assertEquals(originalId, editedSet?.id)
        assertEquals(1, viewModel.uiState.value.session?.exercises?.single()?.sets?.size ?: 0)
        composeRule.onAllNodesWithText("SERIE 01").assertCountEquals(1)
    }

    @Test
    fun sessionPauseAndResumeArePersistedAndControlSetEntry() {
        showForja()
        composeRule.onNodeWithTag("forja_pause_session").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session?.session?.status == "PAUSED"
        }
        composeRule.onNodeWithTag("forja_register_set").assertIsNotEnabled()

        composeRule.onNodeWithTag("forja_resume_session").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session?.session?.status == "IN_PROGRESS"
        }
        composeRule.onNodeWithTag("forja_pause_session").assertIsDisplayed()
    }

    @Test
    fun pausingWorkoutAlsoPausesItsRestTimer() {
        showForja()
        composeRule.onNodeWithTag("forja_exercise_name").performTextInput("Press de suelo")
        composeRule.onNodeWithTag("forja_register_set").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session?.session?.restTimerStatus == "RUNNING"
        }

        composeRule.onNodeWithTag("forja_pause_session").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session?.session?.status == "PAUSED" &&
                viewModel.uiState.value.session?.session?.restTimerStatus == "PAUSED"
        }
        assertEquals(90, viewModel.uiState.value.session?.session?.restTimerRemainingSeconds)
    }

    @Test
    fun routineSessionShowsMultipleExercisesAndRecordsSetsAgainstSelectedExercise() {
        showForja()
        val day = RoutineDay(
            id = "day-a",
            label = "Sesión A",
            exercises = listOf(
                RoutineExercise(
                    id = "exercise-row",
                    exerciseId = "remo-con-mancuerna",
                    sets = 3,
                    repsMin = 8,
                    repsMax = 12,
                    loadValue = 12.0,
                    restSeconds = 90
                ),
                RoutineExercise(
                    id = "exercise-press",
                    exerciseId = "press-de-suelo",
                    sets = 2,
                    repsMin = 10,
                    repsMax = 10,
                    loadValue = 8.0,
                    restSeconds = 60
                )
            )
        )
        viewModel.startRoutineSession("Rutina de prueba", "routine-1", "version-1", day, "Casa")
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session?.exercises?.size == 2
        }
        composeRule.onNodeWithTag("forja_select_exercise_1").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("forja_exercise_name").assertIsDisplayed()
        composeRule.onNodeWithTag("forja_reps_input").assertIsDisplayed()
        composeRule.onNodeWithTag("forja_register_set").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session?.exercises?.getOrNull(1)?.sets?.size == 1
        }
        val exercises = viewModel.uiState.value.session!!.exercises
        assertEquals(0, exercises[0].sets.size)
        assertEquals(1, exercises[1].sets.size)
        assertEquals("press-de-suelo", exercises[1].exercise.exerciseId)
        assertEquals(10, exercises[1].sets.single().repetitions)
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session?.session?.restTimerStatus == "RUNNING"
        }
        assertEquals(60, viewModel.uiState.value.session?.session?.restTimerDurationSeconds)

        composeRule.onNodeWithTag("forja_finish_session").performScrollTo().performClick()
        composeRule.onNodeWithTag("forja_confirm_finish").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session?.session?.status == "FINISHED"
        }
        composeRule.onNodeWithTag("forja_session_summary").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("1 series · 10 repeticiones").assertIsDisplayed()
        composeRule.onNodeWithText("Volumen externo:", substring = true).assertIsDisplayed()
        composeRule.onNodeWithTag("forja_register_set").assertIsNotEnabled()
    }

    @Test
    fun finishingSessionAllowsStartingAnotherFreeSession() {
        showForja()
        val firstSessionId = viewModel.uiState.value.session?.session?.id

        composeRule.onNodeWithTag("forja_finish_session").performScrollTo().performClick()
        composeRule.onNodeWithTag("forja_confirm_finish").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session?.session?.status == "FINISHED"
        }

        composeRule.onNodeWithTag("forja_start_next_session").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session?.session?.status == "IN_PROGRESS" &&
                viewModel.uiState.value.session?.session?.id != firstSessionId
        }
        assertEquals(0, viewModel.uiState.value.session?.exercises?.sumOf { it.sets.size } ?: -1)
    }

    @Test
    fun forjaUsesApprovedActionFirstVisualHierarchy() {
        showForja()
        composeRule.onNodeWithText("FORJA").assertIsDisplayed()
        composeRule.onNodeWithText("EJERCICIO ACTUAL").assertIsDisplayed()
        composeRule.onNodeWithText("CARGA").assertIsDisplayed()
        composeRule.onNodeWithText("REPETICIONES").assertIsDisplayed()
        composeRule.onNodeWithText("REGISTRAR SERIE").assertIsDisplayed()
    }

    @Test
    fun forjaRendersInLightTheme() {
        showForja(darkTheme = false)
        composeRule.onNodeWithText("FORJA").assertIsDisplayed()
        composeRule.onNodeWithText("REGISTRAR SERIE").assertIsDisplayed()
    }

    @Test
    fun restTimerCanPauseExtendResumeAndFinishFromWorkoutScreen() {
        showForja()
        composeRule.onNodeWithTag("forja_exercise_name").performTextInput("Press de suelo")
        composeRule.onNodeWithTag("forja_register_set").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session?.session?.restTimerStatus == "RUNNING"
        }

        composeRule.onNodeWithTag("forja_rest_timer_pause").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session?.session?.restTimerStatus == "PAUSED"
        }
        composeRule.onNodeWithTag("forja_rest_timer_add_15").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session?.session?.restTimerRemainingSeconds == 105
        }

        composeRule.onNodeWithTag("forja_rest_timer_resume").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session?.session?.restTimerStatus == "RUNNING"
        }
        composeRule.onNodeWithTag("forja_rest_timer_pause").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session?.session?.restTimerStatus == "PAUSED"
        }
        composeRule.onNodeWithTag("forja_rest_timer_finish").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session?.session?.restTimerStatus == "IDLE"
        }
    }

    @Test
    fun invalidExerciseNamePreventsRegisteringSet() {
        showForja()
        composeRule.onNodeWithTag("forja_register_set").assertIsNotEnabled()
    }
}
