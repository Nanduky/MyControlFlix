package com.nanduky.mycontrolflix.ui.components

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppLabelUnderlinedTest.kt
 * Fecha de creación: 21/02/2026 a las 13:38
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MyAppLabelUnderlinedTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun myAppLabelUnderlined_Snapshot() {
        composeTestRule.setContent {
            // Renderizamos el componente con su texto de prueba
            MyAppLabelUnderlined(text = "Título de Sección")
        }

        // Y capturamos la imagen para la posteridad
        composeTestRule.onRoot().captureRoboImage()
    }
}

