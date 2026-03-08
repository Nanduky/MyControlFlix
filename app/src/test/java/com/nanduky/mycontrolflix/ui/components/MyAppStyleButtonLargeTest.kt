package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.nanduky.mycontrolflix.ui.theme.Dimens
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
 * Archivo: MyAppStyleButtonLargeTest.kt
 * Fecha de creación: 08/03/2026 a las 22:31
 *
 * Test de snapshot para validar el diseño del botón grande en sus dos estados.
 */


@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MyAppStyleButtonLargeTest {

    @get:Rule
    val composableTestRule = createComposeRule()

    @Test
    @Config(qualifiers = "night")
    fun myAppStyleButtonLarge_enabled_true() {
        captureStyleButtonLargeStatus(selected = true, text = "Botón enable")
    }

    @Test
    @Config(qualifiers = "night")
    fun myAppStyleButtonLarge_enabled_false() {
        captureStyleButtonLargeStatus(selected = false, text = "Botón disable")
    }

    private fun captureStyleButtonLargeStatus(selected: Boolean, text: String) {
        composableTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                Surface(
                    color = MyTheme.colors.background,
                ) {
                    Box(modifier = Modifier.padding(Dimens.SpacingMedium)) {
                        MyAppStyleButtonLarge(enabled = selected, text = text)
                    }
                }
            }
        }
        composableTestRule.onRoot().captureRoboImage()
    }
}