package com.nanduky.mycontrolflix.view.screens.documents.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureRoboImage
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
 * Archivo: DocumentActionsBottomBarTest.kt
 * Fecha de creación: 26/11/2026 a las 20:33
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w360dp-h640dp-xhdpi")
class DocumentActionsBottomBarTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun captureDocumentActionsBottomBar_seleccionUnica_renderizaEditarYCapturaRoboImage() {
        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                DocumentActionsBottomBar(
                    selectedCount = 1,
                    totalDias = 31,
                    onSelectAllClick = {},
                    onDeleteClick = {},
                    onEditClick = {},
                    onCancelClick = {},
                )
            }
        }

        composeTestRule
            .onNodeWithText("1 / 31")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithContentDescription("Editar")
            .assertIsDisplayed()

        composeTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/document_actions_bottom_bar_single_selection.png")
    }

    @Test
    fun captureDocumentActionsBottomBar_seleccionTotal_ocultaEditarYCapturaRoboImage() {
        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                DocumentActionsBottomBar(
                    selectedCount = 31,
                    totalDias = 31,
                    onSelectAllClick = {},
                    onDeleteClick = {},
                    onEditClick = {},
                    onCancelClick = {},
                )
            }
        }

        composeTestRule
            .onNodeWithText("31 / 31")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithContentDescription("Editar")
            .assertDoesNotExist()

        composeTestRule
            .onNodeWithContentDescription("Deseleccionar todo")
            .assertIsDisplayed()

        composeTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/document_actions_bottom_bar_all_selected.png")
    }

    @Test
    fun clicksEnBotones_ejecutanCallbacksCorrespondientes() {
        var selectAllClicked = false
        var deleteClicked = false
        var editClicked = false
        var cancelClicked = false

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                DocumentActionsBottomBar(
                    selectedCount = 1,
                    totalDias = 31,
                    onSelectAllClick = { selectAllClicked = true },
                    onDeleteClick = { deleteClicked = true },
                    onEditClick = { editClicked = true },
                    onCancelClick = { cancelClicked = true },
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Seleccionar todo").performClick()
        assertTrue(selectAllClicked)

        composeTestRule.onNodeWithContentDescription("Borrar").performClick()
        assertTrue(deleteClicked)

        composeTestRule.onNodeWithContentDescription("Editar").performClick()
        assertTrue(editClicked)

        composeTestRule.onNodeWithContentDescription("Cancelar selección").performClick()
        assertTrue(cancelClicked)
    }
}
