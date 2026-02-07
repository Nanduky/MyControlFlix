package com.nanduky.mycontrolflix.ui.components

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.test.junit4.createComposeRule
import com.google.common.truth.Truth.assertThat
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppDynamicBrushTest.kt
 * Fecha de creación: 07/02/2026 a las 12:45
 *
 */
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class MyAppDynamicBrushTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    @Config(qualifiers = "night")
    fun `myDynamicBrush devuelve el degradado en tema oscuro`() {
        // Given
        var brushResult: Brush? = null

        // When
        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                brushResult = myDynamicBrush()
            }
        }
        // Then
        assertThat(brushResult).isNotInstanceOf(SolidColor::class.java)
    }

    @Test
    @Config(qualifiers = "notnight")
    fun `myDynamicBrush devuelve el SolidColor en tema claro`() {
        //Given
        var brushResult: Brush? = null

        // When
        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = false) {
                brushResult = myDynamicBrush()
            }
        }
        // Then
        assertThat(brushResult).isInstanceOf(SolidColor::class.java)
        assertThat((brushResult as SolidColor).value).isEqualTo(Color.Black)
    }
}