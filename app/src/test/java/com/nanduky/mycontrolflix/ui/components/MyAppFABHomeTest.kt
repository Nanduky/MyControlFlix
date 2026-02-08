package com.nanduky.mycontrolflix.ui.components

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppFABHomeTest.kt
 * Fecha de creación: 08/02/2026 a las 21:52
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33])
class MyAppFABHomeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun myAppFABHome_Snapshot() {
        composeTestRule.setContent {
            MyControlFlixTheme {
                MyAppFABHome(
                    onClick = {}
                )
            }
        }
        composeTestRule.onRoot().captureRoboImage()
    }

    @Test
    fun myAppFABHome_firesOnClick() {
        val expectedDescription = ApplicationProvider.getApplicationContext<Context>()
            .getString(R.string.mi_app_fab_home_description_icon_home)
        var clicked = false

        composeTestRule.setContent {
            MyAppFABHome(
                onClick = { clicked = true } // Si se pulsa el botón
            )
        }

        composeTestRule.onNodeWithContentDescription(
            expectedDescription
        ).performClick()

        assert(clicked)
    }
}