package com.nanduky.mycontrolflix.view.screens.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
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
 * Archivo: SettingsScreenTest.kt
 * Fecha de creación: 13/12/2026 a las 17:00
 * Fecha de revisión: 13/12/2026
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w360dp-h800dp-xhdpi")
class SettingsScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun captureSettingsContent_renderizaTarjetaHistorialEnTemaOscuro() {
        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                SettingsContent()
            }
        }

        composeTestRule
            .onNodeWithText("Novedades e historial de cambios")
            .assertIsDisplayed()

        composeTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/settings_screen.png")
    }
}
