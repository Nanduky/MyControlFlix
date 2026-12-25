package com.nanduky.mycontrolflix.ui.components

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.model.ChangelogProvider
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: ChangelogDialogTest.kt
 * Fecha de creación: 13/12/2026 a las 16:56
 * Fecha de revisión: 25/12/2026
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w360dp-h800dp-xhdpi")
class ChangelogDialogTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun captureChangelogDialog_ultimaVersionEnTemaOscuro() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val expectedTitle =
            context.getString(
                R.string.changelog_dialog_title,
                ChangelogProvider.CURRENT_VERSION_NAME,
            )

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                ChangelogDialog(
                    onDismiss = {},
                    showAllVersions = false,
                )
            }
        }

        composeTestRule
            .onNodeWithText(expectedTitle)
            .assertIsDisplayed()

        composeTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/changelog_dialog_latest.png")
    }

    @Test
    fun captureChangelogDialog_historialCompletoEnTemaOscuro() {
        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                ChangelogDialog(
                    onDismiss = {},
                    showAllVersions = true,
                )
            }
        }

        composeTestRule
            .onNodeWithText("Novedades e historial de cambios")
            .assertIsDisplayed()

        composeTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/changelog_dialog_history.png")
    }
}
