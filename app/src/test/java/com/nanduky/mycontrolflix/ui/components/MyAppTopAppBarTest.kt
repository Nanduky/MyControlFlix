package com.nanduky.mycontrolflix.ui.components

import androidx.compose.ui.test.junit4.createComposeRule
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
 * Archivo: MyAppTopAppBarTest.kt
 * Fecha de creación: 09/03/2026 a las 20:04
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MyAppTopAppBarTest {

    @get:Rule
    val composableTestRule = createComposeRule()

    @Test
    @Config(qualifiers = "night")
    fun myAppTopAppBar_dark_theme_display() {
        composableTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                MyAppTopAppBar(
                    title = "Control Flix",
                    onOpenDrawer = {},
                    onOpenSettings = {},
                    onNavigateToSettings = {},
                    expandedSettings = false,
                    onDismissSettings = {}
                )
            }
        }
        composableTestRule.onRoot().captureRoboImage()
    }
}