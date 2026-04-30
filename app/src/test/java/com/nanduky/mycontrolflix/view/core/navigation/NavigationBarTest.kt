package com.nanduky.mycontrolflix.view.core.navigation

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
 * Archivo: NavigationBarTest.kt
 * Fecha de creación: 01/05/2026 a las 0:22
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NavigationBarTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun captureNavigationBar_LightTheme() {
        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = false) {
                MyNavigationBarDietas(
                    currentDestination = null,
                    onNavigateToHome = {},
                    onBack = {},
                )
            }
        }
        // Esto generará la imagen en la carpeta screenshots de tu proyecto
        composeTestRule.onRoot().captureRoboImage("src/test/snapshots/images/navigation_bar_light.png")
    }

    @Test
    fun captureNavigationBar_DarkTheme() {
        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                MyNavigationBarDietas(
                    currentDestination = null,
                    onNavigateToHome = {},
                    onBack = {},
                )
            }
        }
        composeTestRule.onRoot().captureRoboImage("src/test/snapshots/images/navigation_bar_dark.png")
    }
}
