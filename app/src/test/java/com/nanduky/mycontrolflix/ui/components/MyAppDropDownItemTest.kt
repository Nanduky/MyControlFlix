package com.nanduky.mycontrolflix.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppDropDownItemTest.kt
 * Fecha de creación: 06/02/2026 a las 21:10
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MyAppDropDownItemTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `myAppDropDownItem sin icono`() {
        // Given
        val testOption = "sin icono"

        // When
        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = false) {
                MyAppDropDownItem(
                    option = testOption,
                    icon = null,
                    onClick = {}
                )
            }
        }
        composeTestRule.onRoot().captureRoboImage()

    }

    @Test
    fun `myAppDropDownItem con icono`() {

        // Given
        val testOption = "con icono"
        val testIcon = Icons.Default.Settings

        // When
        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    MyAppDropDownItem(
                        option = testOption,
                        icon = testIcon,
                        onClick = {}
                    )
                }
            }
        }
        // Then
        composeTestRule.onRoot().captureRoboImage()

    }

    @Test
    fun `myAppDropDownItem con texto muy largo`() {

        // Given
        val testOption = "texto muy muy muy muy muy muy largo"
        val testIcon = Icons.Default.Settings

        //When
        composeTestRule.setContent {
            MyControlFlixTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    MyAppDropDownItem(
                        option = testOption,
                        icon = testIcon,
                        onClick = {}
                    )
                }
            }
        }
        // Then
        composeTestRule.onRoot().captureRoboImage()

    }

}