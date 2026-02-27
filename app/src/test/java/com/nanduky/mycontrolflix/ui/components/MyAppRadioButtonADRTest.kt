package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppRadioButtonADRTest.kt
 * Fecha de creación: 27/02/2026 a las 21:13
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MyAppRadioButtonADRTest {

    @get:Rule
    val composableTestRule = createComposeRule()



    // Roborazzi usa la anotación @Config para nombrar las carpetas
    // de los snapshots y distinguir los modos.
    @Test
    @Config(qualifiers = "night")
    fun myAppRadioButtonADR_Dark_Selected_RendersCorrectly() {
        captureRadioButtonSnapshot(selected = true)
    }

    @Test
    @Config(qualifiers = "night")
    fun myAppRadioButtonADR_Dark_Unselected_RendersCorrectly() {
        captureRadioButtonSnapshot(selected = false)
    }

    /**
     * Establece el contenido del composable MyAppRadioButtonADR con un estado
     * específico y captura un snapshot con Roborazzi.
     *
     * @param selected El estado (seleccionado o no) del RadioButton a capturar.
     */
    private fun captureRadioButtonSnapshot(selected: Boolean){
        composableTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                Surface(modifier = Modifier.background(Color.Black).padding(8.dp)) {

                    MyAppRadioButtonADR(
                        name = "Test RadioButton",
                        selected = selected,
                        onItemSelected = {}
                    )
                }
            }
        }
        composableTestRule.onRoot().captureRoboImage()
    }
}