package com.nanduky.mycontrolflix.ui.composables

import androidx.compose.material3.TextButton
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: TimePickerBridgeTest.kt
 * Fecha de creación: 02/04/2026 a las 23:37
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "night", sdk = [34])
class TimePickerBridgeTest {
    @get:Rule
    val composableTestRule = createComposeRule()

    @Test
    fun timePickerBridge_clickOnContent_opensDialog() {
        val tituloEsperado = "Seleccionar Hora Test"

        composableTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                TimePickerBridge(
                    title = tituloEsperado,
                    onTimeChange = { /* No importa para este test */ },
                    content = { onClick ->
                        TextButton(onClick = onClick) {
                            MyAppText(text = "BOTON_DISPARADOR")
                        }
                    },
                )
            }
        }
        composableTestRule.onNodeWithText("BOTON_DISPARADOR").performClick()
        composableTestRule.onNodeWithText(tituloEsperado).assertIsDisplayed()
    }
}
