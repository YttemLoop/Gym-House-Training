package com.yttem.gymhousetraining

import android.content.Context
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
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
                ForjaSessionCard(viewModel, "Casa")
            }
        }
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

        composeRule.onNodeWithTag("forja_undo_set").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.session?.exercises?.firstOrNull()?.sets?.isEmpty() == true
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
    fun invalidExerciseNamePreventsRegisteringSet() {
        showForja()
        composeRule.onNodeWithTag("forja_register_set").assertIsNotEnabled()
    }
}
