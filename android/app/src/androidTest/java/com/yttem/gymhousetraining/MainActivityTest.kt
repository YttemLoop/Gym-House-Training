package com.yttem.gymhousetraining

import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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

    @Test
    fun onboardingCanBeCompletedAndHomeIsShown() {
        composeRule.onNodeWithTag("onboarding_continue").performClick()
        composeRule.onNodeWithText("Hola. ¿Qué te viene bien hoy?").assertExists()
        composeRule.onNodeWithTag("tab_home").assertExists()
    }

    @Test
    fun bottomNavigationOpensTrainingProgressAndProfile() {
        composeRule.onNodeWithTag("onboarding_continue").performClick()

        composeRule.onNodeWithTag("tab_train").performClick()
        composeRule.onNodeWithText("Sesión de ejemplo").assertExists()

        composeRule.onNodeWithTag("tab_progress").performClick()
        composeRule.onNodeWithText("Tu progreso, a tu ritmo").assertExists()

        composeRule.onNodeWithTag("tab_profile").performClick()
        composeRule.onNodeWithText("Tu perfil").assertExists()
    }

    @Test
    fun userCanSelectAnotherTrainingLocationOnHome() {
        composeRule.onNodeWithTag("onboarding_continue").performClick()
        composeRule.onNodeWithText("Urbanización").performClick()
        composeRule.onNodeWithText("Ubicación activa: Urbanización").assertExists()
    }

    @Test
    fun restTimerCanStartAndBeExtended() {
        composeRule.onNodeWithTag("onboarding_continue").performClick()
        composeRule.onNodeWithTag("tab_train").performClick()

        composeRule.onNodeWithTag("rest_timer_start").performClick()
        composeRule.onNodeWithText("Descansa el tiempo que necesites.").assertExists()

        composeRule.onNodeWithTag("rest_timer_add_30").performClick()
        composeRule.onNodeWithText(Regex("02:[0-2][0-9]")).assertExists()
        composeRule.onNodeWithTag("rest_timer_pause").assertExists()
    }
    @Test
    fun userCanBuildAndSaveAPersonalRoutineDraft() {
        composeRule.onNodeWithTag("onboarding_continue").performClick()
        composeRule.onNodeWithTag("tab_train").performClick()

        composeRule.onNodeWithText("Mis rutinas").assertExists()
        composeRule.onNodeWithText("Ejercicio o variante").performScrollTo().performTextInput("Sentadilla goblet")
        composeRule.onNodeWithText("Añadir ejercicio a Sesión A").performScrollTo().performClick()
        composeRule.onNodeWithText("Guardar borrador").performScrollTo().performClick()

        composeRule.onNodeWithText(Regex("Mi rutina guardada como borrador.*1 ejercicios")).assertExists()
    }

}
