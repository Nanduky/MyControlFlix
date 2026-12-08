package com.nanduky.mycontrolflix.view.screens.documents

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.nanduky.mycontrolflix.domain.model.Dia
import com.nanduky.mycontrolflix.domain.model.EnumTipoActividad
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DocumentScreenTest.kt
 * Fecha de creación: 27/11/2026 a las 16:30
 * Fecha de revisión: 08/12/2026
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w800dp-h400dp-xhdpi")
class DocumentScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun captureDocumentContent_conDatos_renderizaTablaCorrectamente() {
        val mockState =
            DocumentState(
                dias =
                    listOf(
                        Dia(
                            fecha = "01/04/2026",
                            diaSemana = "Miércoles",
                            horaInicio = "08:00",
                            horaFinal = "16:00",
                            totalMinutos = 480,
                            esAdr = true,
                            desayuno = 10.0,
                            comida = 20.0,
                            cena = 0.0,
                            dormir = 0.0,
                            totalDietas = 30.0,
                            extras = 0.0,
                        ),
                    ),
                hasData = true,
                totales =
                    TotalsState(
                        totalHoras = 480L,
                        totalDiasAdr = 1,
                        totalDesayuno = 10.0,
                        totalComida = 20.0,
                        totalDietas = 30.0,
                    ),
            )

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                DocumentContent(
                    state = mockState,
                    snackbarHostState = remember { SnackbarHostState() },
                    onZoomChanged = {},
                    onRowLongClick = {},
                )
            }
        }

        composeTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/document_screen_content_with_data.png")
    }

    @Test
    fun captureDocumentContent_sinDatos_renderizaTextoSinDatos() {
        val mockState = DocumentState(hasData = false, isLoading = false)

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                DocumentContent(
                    state = mockState,
                    snackbarHostState = remember { SnackbarHostState() },
                    onZoomChanged = {},
                    onRowLongClick = {},
                )
            }
        }

        composeTestRule
            .onNodeWithText("No hay datos para mostrar")
            .assertIsDisplayed()

        composeTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/document_screen_content_empty.png")
    }

    @Test
    fun captureDocumentContent_estadoError_renderizaTextoError() {
        val mockState = DocumentState(isError = true)

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                DocumentContent(
                    state = mockState,
                    snackbarHostState = remember { SnackbarHostState() },
                    onZoomChanged = {},
                    onRowLongClick = {},
                )
            }
        }

        composeTestRule
            .onNodeWithText("Ha ocurrido un error al cargar los datos")
            .assertIsDisplayed()

        composeTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/document_screen_content_error.png")
    }

    @Test
    fun captureDocumentContent_conVacacionesYFestivos_renderizaCeldasUnidas() {
        val mockState =
            DocumentState(
                dias =
                    listOf(
                        Dia(
                            fecha = "07/12/2026",
                            diaSemana = "Lunes",
                            tipoActividad = EnumTipoActividad.VACACIONES,
                        ),
                        Dia(
                            fecha = "08/12/2026",
                            diaSemana = "Martes",
                            tipoActividad = EnumTipoActividad.FESTIVO,
                            descripcionActividad = "Fiesta Nacional",
                        ),
                    ),
                hasData = true,
            )

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                DocumentContent(
                    state = mockState,
                    snackbarHostState = remember { SnackbarHostState() },
                    onZoomChanged = {},
                    onRowLongClick = {},
                )
            }
        }

        composeTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/document_screen_content_vacaciones_festivo.png")
    }
}
