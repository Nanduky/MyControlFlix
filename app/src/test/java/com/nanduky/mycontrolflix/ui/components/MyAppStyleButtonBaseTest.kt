package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.ui.theme.MyTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppStyleButtonBaseTest.kt
 * Fecha de creación: 08/03/2026 a las 20:17
 *
 * Test de snapshot para la base de los botones, verificando la correcta
 * aplicación de colores y el estado del borde dinámico en modo oscuro.
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MyAppStyleButtonBaseTest {

    @get:Rule
    val composableTestRule = createComposeRule()

    @Test
    @Config(qualifiers = "night")
    fun myAppStyleButtonBase_enabled_true() {
        captureStyleButtonState(enabled = true, text = "Habilitado")
    }

    @Test
    @Config(qualifiers = "night")
    fun myAppStyleButtonBase_enabled_false() {
        captureStyleButtonState(enabled = false, text = "Deshabilitado")
    }

    private fun captureStyleButtonState(enabled: Boolean, text: String) {

        composableTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {


                val backgroundColor =
                    if (enabled) MyTheme.colors.primary else MyTheme.colors.onSurface.copy(alpha = 0.12f)
                val textColor =
                    if (enabled) MyTheme.colors.onPrimary else MyTheme.colors.onSurface.copy(alpha = 0.38f)


                Surface(color = MyTheme.colors.background) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        MyAppStyleButtonBase(
                            text = text,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            backgroundColor = backgroundColor,
                            textColor = textColor,
                            enabled = enabled
                        )
                    }
                }
            }
        }
        composableTestRule.onRoot().captureRoboImage()
    }
}