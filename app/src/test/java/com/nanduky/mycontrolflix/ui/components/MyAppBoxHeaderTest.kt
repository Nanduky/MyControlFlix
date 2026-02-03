package com.nanduky.mycontrolflix.ui.components

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppBoxHeaderTest.kt
 * Fecha de creación: 01/02/2026 a las 8:43
 *
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = RobolectricDeviceQualifiers.Pixel5)
class MyAppBoxHeaderTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun myAppBoxHeader_default() {
        composeRule.setContent {
            MyControlFlixTheme {
                MyAppBoxHeader(text = "Encabezado")
            }
        }

        // El truco es llamar a la extensión sobre el nodo que quieres capturar
        composeRule.onRoot().captureRoboImage()
    }

    @Test
    fun myAppBoxHeader_sinPadding_negrita() {
        composeRule.setContent {
            MyControlFlixTheme {
                MyAppBoxHeader(
                    text = "Sin Padding y Negrita",
                    applyInternalPadding = false,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
            }
        }
        composeRule.onRoot().captureRoboImage()
    }
}
