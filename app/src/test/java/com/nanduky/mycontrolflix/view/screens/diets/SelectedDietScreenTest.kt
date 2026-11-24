package com.nanduky.mycontrolflix.view.screens.diets

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureRoboImage
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.domain.model.EnumDietaGeneral
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: SelectedDietScreenTest.kt
 * Fecha de creación: 24/11/2026 a las 19:48
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w360dp-h640dp-xhdpi")
class SelectedDietScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun captureSelectedDietScreen_renderizaListaCorrectamente() {
        val listaDietas = EnumDietaGeneral.entries.map { it.name } + "BORRAR DIETA"

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                SelectedDietScreen(
                    dietType = EnumDietaDetalle.COMIDA,
                    dietList = listaDietas,
                    onDietSelected = {},
                    onNavigateToHome = {},
                )
            }
        }

        composeTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/selected_diets_screen.png")
    }

    @Test
    fun clickEnItem_llamaAOnDietSelectedConNombreCorrecto() {
        var seleccionada: String? = null
        val listaDietas = listOf("NACIONAL", "PLAZA", "BORRAR DIETA")

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                SelectedDietScreen(
                    dietType = EnumDietaDetalle.COMIDA,
                    dietList = listaDietas,
                    onDietSelected = { dietName -> seleccionada = dietName },
                    onNavigateToHome = {},
                )
            }
        }

        // Simula click sobre el botón "NACIONAL"
        composeTestRule
            .onNodeWithText("NACIONAL")
            .performClick()

        assertEquals("NACIONAL", seleccionada)
    }
}
