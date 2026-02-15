package com.nanduky.mycontrolflix.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppIconHomeTest.kt
 * Fecha de creación: 15/02/2026 a las 21:36
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MyAppIconHomeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    /**
     * Test de Snapshot: Verifica la apariencia visual del componente.
     */
    @Test
    fun myAppIconHome_Snapshot() {
        // 1. Renderizamos el componente con una acción vacía
        composeTestRule.setContent {
            MyAppIconHome(onClick = {})
        }

        // 2. Capturamos la imagen de toda la pantalla del test
        composeTestRule.onRoot().captureRoboImage()
    }

    /**
     * Test de Interacción: Verifica que la lambda `onClick` se invoca al pulsar el botón.
     */
    @Test
    fun myAppIconHome_firesOnClick() {
        // 1. Preparamos un "chivato" para saber si se ha hecho clic
        var clicked = false

        // 2. Renderizamos el componente, diciéndole que active el chivato al hacer clic
        composeTestRule.setContent {
            MyAppIconHome(onClick = { clicked = true })
        }

        // 3. Localizamos el icono por su descripción de contenido (¡importante tener una!)
        val iconDescription =
            "Ir a inicio" // Asegúrate que coincide con tu string R.string.go_home_icon_description
        val iconNode = composeTestRule.onNodeWithContentDescription(iconDescription)

        // 4. Verificamos que el icono existe y lo pulsamos
        iconNode.assertIsDisplayed()
        iconNode.performClick()

        // 5. Comprobamos si nuestro chivato se ha activado
        assert(clicked) { "El callback onClick no fue invocado" }
    }
}