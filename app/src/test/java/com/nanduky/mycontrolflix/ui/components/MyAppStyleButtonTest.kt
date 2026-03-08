package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.layout.Box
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
 * Archivo: MyAppStyleButtonTest.kt
 * Fecha de creación: 03/03/2026 a las 21:57
 *
 * Clase de test para validar la apariencia visual de los botones estándar.
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MyAppStyleButtonTest {

    @get:Rule
    val composableTestRule = createComposeRule()

    @Test
    @Config(qualifiers = "night")
    fun myAppStyleButton_normal() {
        composableTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                Surface(
                    color = MyTheme.colors.background,
                ) {
                    Box(modifier = Modifier.padding(8.dp)) {
                        MyAppStyleButton(text = "Normal")
                    }
                }
            }
        }
        composableTestRule.onRoot().captureRoboImage()
    }
}

