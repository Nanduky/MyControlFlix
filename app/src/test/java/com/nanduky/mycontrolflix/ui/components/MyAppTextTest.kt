package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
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
 * Archivo: MyAppTextTest.kt
 * Fecha de creación: 09/03/2026 a las 19:18
 *
 * Test de snapshot para el componente de texto base de la aplicación.
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MyAppTextTest {

    @get:Rule
    val composableTestRule = createComposeRule()

    @Test
    @Config(qualifiers = "night")
    fun myAppText_normal_display() {
        captureTextSnapshot("Texto Estándar")
    }

    @Test
    @Config(qualifiers = "night")
    fun myAppText_underlined_display() {
        captureTextSnapshot("Texto Subrayado") {
            MyAppText(
                text = it,
                textDecoration = TextDecoration.Underline
            )
        }
    }

    @Test
    @Config(qualifiers = "night")
    fun myAppText_overflow_ellipsis() {
        captureTextSnapshot(
            "Este es un texto extremadamente largo para probar el overflow"
        ) {
            MyAppText(
                text = it,
                modifier = Modifier.width(100.dp), // Forzamos ancho pequeño
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    private fun captureTextSnapshot(
        text: String,
        content: @Composable (String) -> Unit = { MyAppText(text = it) }
    ) {
        composableTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                Surface(color = MyTheme.colors.background) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        content(text)
                    }
                }
            }
        }
        composableTestRule.onRoot().captureRoboImage()
    }
}