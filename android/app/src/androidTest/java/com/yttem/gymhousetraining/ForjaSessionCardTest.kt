package com.yttem.gymhousetraining

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class ForjaSessionCardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun perSetStepperValuesCanBeRegisteredAndUndone() {
        composeRule.setContent { ForjaSessionCard() }

        composeRule.onNodeWithTag("forja_exercise_name").performTextInput("Sentadilla goblet")
        composeRule.onNodeWithTag("forja_load_plus").performClick()
        composeRule.onNodeWithTag("forja_reps_plus").performClick()
        composeRule.onNodeWithTag("forja_register_set").assertIsEnabled().performClick()

        composeRule.onNodeWithText("Serie 1").assertExists()
        composeRule.onNodeWithText("9 repeticiones", substring = true).assertExists()

        composeRule.onNodeWithTag("forja_undo_set").performClick()
        composeRule.onNodeWithText("Todavía no has registrado ninguna serie.").assertExists()
    }

    @Test
    fun previouslyRegisteredSetCanBeEditedWithoutDuplicatingIt() {
        composeRule.setContent { ForjaSessionCard() }

        composeRule.onNodeWithTag("forja_exercise_name").performTextInput("Remo con mancuerna")
        composeRule.onNodeWithTag("forja_register_set").performClick()
        composeRule.onNodeWithTag("forja_edit_set_1").performClick()
        composeRule.onNodeWithTag("forja_reps_plus").performClick()
        composeRule.onNodeWithTag("forja_register_set").performClick()

        composeRule.onAllNodesWithText("Serie 1").assertCountEquals(1)
        composeRule.onNodeWithText("9 repeticiones", substring = true).assertExists()
    }

    @Test
    fun invalidExerciseNamePreventsRegisteringSet() {
        composeRule.setContent { ForjaSessionCard() }

        composeRule.onNodeWithTag("forja_register_set").assertIsNotEnabled()
    }
}
