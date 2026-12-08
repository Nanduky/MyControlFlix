package com.nanduky.mycontrolflix.view.screens.home

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.model.EnumOthersActivityOptions
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: OthersActivityScreenTest.kt
 * Fecha de creación: 29/11/2026 a las 16:22
 * Fecha de revisión: 08/12/2026
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w360dp-h800dp-xhdpi")
class OthersActivityScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun captureOthersActivityContent_renderizaListaYSeleccionEnTemaOscuro() {
        val firstOption = EnumOthersActivityOptions.entries.first()

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                OthersActivityContent(
                    uiState = OthersActivityUiState(selectedItem = firstOption),
                    onItemSelected = {},
                    navigateToHome = {},
                )
            }
        }

        val context = ApplicationProvider.getApplicationContext<Context>()
        val firstLabel = context.getString(firstOption.stringResId)
        composeTestRule.onNodeWithText(firstLabel).assertIsDisplayed()

        composeTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/others_activity_screen.png")
    }

    @Test
    fun alPulsarUnaActividad_emiteOnItemSelected() {
        var selectedOption: EnumOthersActivityOptions? = null
        val targetOption = EnumOthersActivityOptions.entries.first()

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                OthersActivityContent(
                    uiState = OthersActivityUiState(),
                    onItemSelected = { selectedOption = it },
                    navigateToHome = {},
                )
            }
        }

        val context = ApplicationProvider.getApplicationContext<Context>()
        val targetLabel = context.getString(targetOption.stringResId)
        composeTestRule.onNodeWithText(targetLabel).performClick()

        assertEquals(targetOption, selectedOption)
    }

    @Test
    fun alPulsarFABHome_ejecutaNavigateToHome() {
        var homeClicked = false

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                OthersActivityContent(
                    uiState = OthersActivityUiState(),
                    onItemSelected = {},
                    navigateToHome = { homeClicked = true },
                )
            }
        }

        val context = ApplicationProvider.getApplicationContext<Context>()
        val fabDescription = context.getString(R.string.mi_app_fab_home_description_icon_home)
        composeTestRule.onNodeWithContentDescription(fabDescription).performClick()

        assertTrue(homeClicked)
    }

    @Test
    fun captureOthersActivityContent_dialogoFestivo() {
        val stateWithFestivoDialog =
            OthersActivityUiState(
                showFestivoDialog = true,
                festivoDate = "08/12/2026",
                selectedTipoFestivo = EnumTipoFestivo.FIESTA_NACIONAL,
            )

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                OthersActivityContent(
                    uiState = stateWithFestivoDialog,
                    onItemSelected = {},
                    navigateToHome = {},
                )
            }
        }

        composeTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/others_activity_screen_festivo_dialog.png")
    }
}
