package com.nanduky.mycontrolflix.ui.components

import androidx.compose.ui.graphics.Color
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
 * Archivo: MyAppGridCellTest.kt
 * Fecha de creación: 13/02/2026 a las 20:42
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MyAppGridCellTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun myAppGridCell_Snapshot() {
        composeTestRule.setContent {
            // Preparamos nuestro componente con datos de prueba
            MyAppGridCell(
                text = "Celda de Prueba",
                backgroundColor = Color.Blue, // Un color de fondo visible
                textColor = Color.White        // Un color de texto que contraste
            )
        }

        // Capturamos la imagen del componente
        composeTestRule.onRoot().captureRoboImage()
    }
}