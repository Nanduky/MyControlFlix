package com.nanduky.mycontrolflix.ui.components

import androidx.compose.ui.graphics.Color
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
 * Archivo: MyAppDividerTest.kt
 * Fecha de creación: 04/02/2026 a las 22:34
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MyAppDividerTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun myAppDivider_default() {
        composeRule.setContent {
            MyControlFlixTheme {
                MyAppDivider()
            }
        }
        composeRule.onRoot().captureRoboImage()
    }

    @Test
    fun `myAppDivider con color diferente`() {
        composeRule.setContent {
            MyControlFlixTheme {
                MyAppDivider(
                    color = Color.Red
                )
            }
        }
        composeRule.onRoot().captureRoboImage()
    }
}