package com.nanduky.mycontrolflix.ui.components

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.sp
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppLabelFilledTest.kt
 * Fecha de creación: 15/02/2026 a las 23:21
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MyAppLabelFilledTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun myAppLabelFilled_Snapshot() {
        composeTestRule.setContent {
            // Usamos el componente con sus valores por defecto
            // para tener una foto de cómo se ve "de fábrica".
            MyAppLabelFilled(
                text = "Etiqueta de Prueba",
                // Podemos sobrescribir algo para el test si queremos,
                // como el tamaño del texto para que se vea bien.
                fontSize = 24.sp
            )
        }

        // Capturamos la imagen
        composeTestRule.onRoot().captureRoboImage()
    }
}


