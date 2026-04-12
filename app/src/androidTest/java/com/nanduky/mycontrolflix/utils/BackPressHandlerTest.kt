package com.nanduky.mycontrolflix.utils

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: BackPressHandlerTest.kt
 * Fecha de creación: 12/04/2026 a las 11:03
 *
 */

class BackPressHandlerTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun handleDoubleBackToExit_capturesBackPress() {
        var wasCalled = false

        composeTestRule.setContent {
            // Simulamos el entorno de la App
            HandleDoubleBackToExit {
                wasCalled = true
            }
        }

        // Accedemos al dispatcher del sistema para simular la pulsación física/gesto de "atrás"
        composeTestRule.runOnUiThread {
            composeTestRule.activity.onBackPressedDispatcher.onBackPressed()
        }

        // Verificamos que nuestra lambda se ha ejecutado
        assertTrue("La acción onBackPressed debería haber sido llamada", wasCalled)
    }
}
