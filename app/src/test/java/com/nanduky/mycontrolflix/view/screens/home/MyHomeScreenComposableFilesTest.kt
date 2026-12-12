package com.nanduky.mycontrolflix.view.screens.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureRoboImage
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyHomeScreenComposableFilesTest.kt
 * Fecha de creación: 29/11/2026 a las 10:42
 * Fecha de revisión: 12/12/2026
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w360dp-h800dp-xhdpi")
class MyHomeScreenComposableFilesTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun captureComponentesHome_renderizaCorrectamenteEnTemaOscuro() {
        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                Surface {
                    Column {
                        LabelTitle(title = "Dietas")
                        Spacer(Modifier.height(Dimens.SpacingS))
                        TipoDieta(
                            tipo = "Comida",
                            price = 15.50,
                            btnSelectedText = "NACIONAL",
                            isSelected = true,
                            navigateToSelectedDiet = {},
                        )
                        Spacer(Modifier.height(Dimens.SpacingS))
                        LabelsTotalDiets(totalPrice = 15.50)
                        Spacer(Modifier.height(Dimens.SpacingS))
                        LabelTotalHoras(totalTimeFormatted = "08:00 h")
                        Spacer(Modifier.height(Dimens.SpacingS))
                        ButtonsSaveAndClean(
                            isSaveEnabled = true,
                            isEditing = false,
                            onSaveClick = {},
                            onCleanClick = {},
                        )
                    }
                }
            }
        }

        composeTestRule.onNodeWithText("NACIONAL").assertIsDisplayed()
        composeTestRule.onNodeWithText("08:00 h").assertIsDisplayed()

        composeTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/home_composables_components.png")
    }

    @Test
    fun buttonsSaveAndClean_alPulsarGuardarYLimpiar_ejecutaCallbacks() {
        var saveClicked = false
        var cleanClicked = false

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                ButtonsSaveAndClean(
                    isSaveEnabled = true,
                    isEditing = false,
                    onSaveClick = { saveClicked = true },
                    onCleanClick = { cleanClicked = true },
                )
            }
        }

        composeTestRule.onNodeWithText("Guardar").performClick()
        composeTestRule.onNodeWithText("Limpiar").performClick()

        assertTrue(saveClicked)
        assertTrue(cleanClicked)
    }

    @Test
    fun captureExtrasInputRow_renderizaCorrectamenteEnTemaOscuro() {
        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                Surface {
                    ExtrasInputRow(
                        extrasText = "75,50",
                        onExtrasChange = {},
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Importe extra (€):").assertIsDisplayed()
        composeTestRule.onNodeWithText("75,50").assertIsDisplayed()

        composeTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/home_extras_input_row.png")
    }
}
