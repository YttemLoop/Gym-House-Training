package com.yttem.gymhousetraining

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun openTraining() {
        composeRule.onNodeWithTag("onboarding_continue").performScrollTo().performClick()
        composeRule.onNodeWithTag("tab_train").performClick()
    }

    private fun startFreeSession() {
        composeRule.onNodeWithTag("forja_start_free_session").performScrollTo().performClick()
    }

    private fun addExercise(name: String) {
        composeRule.onNodeWithTag("forja_section_routines").performScrollTo().performClick()
        composeRule.onNodeWithTag("routine_exercise_name").performScrollTo().performTextInput(name)
        composeRule.onNodeWithTag("routine_add_exercise").performScrollTo().performClick()
    }

    @Test
    fun onboardingCanBeCompletedAndHomeIsShown() {
        composeRule.onNodeWithTag("onboarding_continue").performScrollTo().performClick()
        composeRule.onNodeWithText("La fuerza se construye.").assertIsDisplayed()
        composeRule.onNodeWithText("TU PUNTO DE PARTIDA").assertIsDisplayed()
        composeRule.onNodeWithText("DÓNDE ENTRENAS").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("home_start_training").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("tab_home").assertIsDisplayed()
    }

    @Test
    fun bottomNavigationOpensTrainingProgressAndProfile() {
        composeRule.onNodeWithTag("onboarding_continue").performScrollTo().performClick()

        composeRule.onNodeWithTag("tab_train").performClick()
        composeRule.onNodeWithText("Entrena a tu manera").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_progress").performClick()
        composeRule.onNodeWithText("Tu progreso, a tu ritmo").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_profile").performClick()
        composeRule.onNodeWithText("Tu perfil").assertIsDisplayed()
    }

    @Test
    fun progressScreenShowsHonestEmptyStateBeforeAnyCompletedWorkout() {
        composeRule.onNodeWithTag("onboarding_continue").performScrollTo().performClick()
        composeRule.onNodeWithTag("tab_progress").performClick()
        composeRule.onNodeWithText("Tu progreso, a tu ritmo").assertIsDisplayed()
        composeRule.onNodeWithText("Todavía no hay sesiones finalizadas").assertIsDisplayed()
        composeRule.onNodeWithText("SESIONES").assertIsDisplayed()
        composeRule.onNodeWithText("VOLUMEN").assertIsDisplayed()
        composeRule.onNodeWithText("MARCAS").assertIsDisplayed()
    }

    @Test
    fun userCanSelectAnotherTrainingLocationOnHome() {
        composeRule.onNodeWithTag("onboarding_continue").performScrollTo().performClick()
        composeRule.onNodeWithText("Urbanización").performScrollTo().performClick()
        composeRule.onNodeWithText("La ubicación seleccionada sirve como contexto. El filtro por inventario real llegará con la persistencia de equipamiento.").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun restTimerPresetUpdatesThePrimaryAction() {
        openTraining()
        startFreeSession()
        composeRule.onNodeWithTag("rest_timer_preset_120").performScrollTo().performClick()
        composeRule.onNodeWithText("Iniciar descanso · 120 s").performScrollTo().assertIsDisplayed()
    }
    @Test
    fun restTimerCanStartAndBeExtended() {
        openTraining()
        startFreeSession()
        composeRule.onNodeWithTag("rest_timer_start").performScrollTo().performClick()
        composeRule.onNodeWithText("Descansa el tiempo que necesites.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("rest_timer_add_30").performScrollTo().performClick()
        composeRule.onNodeWithTag("rest_timer_value").assertIsDisplayed()
        composeRule.onNodeWithTag("rest_timer_pause").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun routineBuilderRejectsRestOutsideSupportedRange() {
        openTraining()
        composeRule.onNodeWithTag("forja_section_routines").performScrollTo().performClick()
        composeRule.onNodeWithTag("routine_exercise_name").performScrollTo().performTextInput("Remo")
        val restField = composeRule.onNodeWithTag("routine_rest_seconds")
        restField.performScrollTo().performTextClearance()
        restField.performTextInput("601")
        composeRule.onNodeWithTag("routine_add_exercise").performScrollTo().performClick()
        composeRule.onNodeWithText("Revisa los datos: series 1–50, repeticiones 1–999 y descanso 0–600 segundos.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("1 sesión · 0 ejercicios añadidos").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun userCanBuildAndSaveAPersonalRoutineDraft() {
        openTraining()
        composeRule.onNodeWithTag("forja_section_routines").performScrollTo().performClick()
        composeRule.onNodeWithText("Mis rutinas").performScrollTo().assertIsDisplayed()
        addExercise("Sentadilla goblet")
        composeRule.onNodeWithTag("routine_save_draft").performScrollTo().performClick()
        composeRule.onNodeWithText("Mi rutina guardada · versión 1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Rutinas guardadas").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Mi rutina · v1", substring = true).assertIsDisplayed()
    }

    @Test
    fun savedRoutineCanBeLoadedEditedAndSavedAsNewVersion() {
        openTraining()
        addExercise("Remo")
        composeRule.onNodeWithTag("routine_save_draft").performScrollTo().performClick()
        composeRule.onNodeWithText("Mi rutina guardada · versión 1").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Cargar y editar").performScrollTo().performClick()
        composeRule.onNodeWithTag("routine_exercise_row_0_0").performScrollTo().assertTextContains("remo")
        composeRule.onNodeWithTag("routine_edit_exercise_0_0").performScrollTo().performClick()
        val nameField = composeRule.onNodeWithTag("routine_exercise_name")
        nameField.performScrollTo().performTextClearance()
        nameField.performTextInput("Remo con mancuerna")
        composeRule.onNodeWithTag("routine_add_exercise").performScrollTo().performClick()
        composeRule.onNodeWithTag("routine_save_draft").performScrollTo().performClick()

        composeRule.onNodeWithText("Mi rutina guardada · versión 2").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Mi rutina · v2", substring = true).assertIsDisplayed()
    }

    @Test
    fun userCanEditAnExerciseWithoutDuplicatingIt() {
        openTraining()
        addExercise("Remo")
        composeRule.onNodeWithTag("routine_edit_exercise_0_0").performScrollTo().performClick()
        val nameField = composeRule.onNodeWithTag("routine_exercise_name")
        nameField.performScrollTo().performTextClearance()
        nameField.performTextInput("Remo con mancuerna")
        composeRule.onNodeWithTag("routine_add_exercise").performScrollTo().performClick()

        composeRule.onNodeWithTag("routine_exercise_row_0_0").performScrollTo().assertTextContains("remo con mancuerna")
        composeRule.onNodeWithText("1 sesión · 1 ejercicio añadido").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun userCanDeleteAnExerciseFromDraft() {
        openTraining()
        addExercise("Flexiones")
        composeRule.onNodeWithTag("routine_delete_exercise_0_0").performScrollTo().performClick()
        composeRule.onNodeWithText("1 sesión · 0 ejercicios añadidos").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("routine_save_draft").assertIsDisplayed()
    }

    @Test
    fun userCanReorderExercisesWithinASession() {
        openTraining()
        addExercise("Remo")
        addExercise("Press")
        composeRule.onNodeWithTag("routine_move_up_0_1").performScrollTo().performClick()

        composeRule.onNodeWithTag("routine_exercise_row_0_0").performScrollTo().assertTextContains("press")
        composeRule.onNodeWithTag("routine_exercise_row_0_1").performScrollTo().assertTextContains("remo")
    }
    @Test
    fun exerciseLibraryCanPreselectAnExerciseWithoutLeavingTheRoutineDraft() {
        openTraining()
        composeRule.onNodeWithTag("forja_section_routines").performScrollTo().performClick()
        composeRule.onNodeWithTag("routine_open_exercise_library").performScrollTo().performClick()
        composeRule.onNodeWithText("Encuentra tu movimiento").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Sentadilla goblet").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("Añadir a mi rutina")[0].performScrollTo().performClick()
        composeRule.onNodeWithTag("routine_exercise_name").assertTextContains("Sentadilla goblet")
        composeRule.onNodeWithTag("routine_add_exercise").assertIsEnabled()
    }

    @Test
    fun routineDraftSurvivesSwitchingBetweenForjaSections() {
        openTraining()
        composeRule.onNodeWithTag("forja_section_routines").performScrollTo().performClick()
        val routineName = composeRule.onNodeWithTag("routine_name")
        routineName.performScrollTo().performTextClearance()
        routineName.performTextInput("Borrador persistente")
        composeRule.onNodeWithTag("forja_section_session").performScrollTo().performClick()
        composeRule.onNodeWithTag("forja_section_routines").performScrollTo().performClick()
        composeRule.onNodeWithTag("routine_name").assertTextContains("Borrador persistente")
    }

    @Test
    fun starterRoutineTemplateLoadsEditableExercisesIntoBuilder() {
        openTraining()
        composeRule.onNodeWithTag("forja_section_routines").performScrollTo().performClick()
        composeRule.onNodeWithText("Plantillas editables").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("Usar esta plantilla")[0].performScrollTo().performClick()
        composeRule.onNodeWithTag("routine_exercise_row_0_0").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("routine_save_draft").assertIsEnabled()
        composeRule.onNodeWithTag("routine_save_draft").performScrollTo().performClick()
        composeRule.onNodeWithText("Rutinas guardadas").performScrollTo().assertIsDisplayed()
    }


    @Test
    fun exerciseLibraryIncludesExpandedMovementCatalog() {
        openTraining()
        composeRule.onNodeWithTag("forja_section_routines").performScrollTo().performClick()
        composeRule.onNodeWithTag("routine_open_exercise_library").performScrollTo().performClick()
        composeRule.onNodeWithText("35 ejercicios").assertIsDisplayed()
        composeRule.onNodeWithText("Elevación lateral con mancuernas").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Press Pallof").performScrollTo().assertIsDisplayed()
    }


    @Test
    fun exerciseLibraryCanFilterByEquipment() {
        openTraining()
        composeRule.onNodeWithTag("forja_section_routines").performScrollTo().performClick()
        composeRule.onNodeWithTag("routine_open_exercise_library").performScrollTo().performClick()
        composeRule.onNodeWithText("Máquina").performScrollTo().performClick()
        composeRule.onNodeWithText("Extensión de rodilla en máquina").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("Sentadilla goblet").assertCountEquals(0)
    }

}
