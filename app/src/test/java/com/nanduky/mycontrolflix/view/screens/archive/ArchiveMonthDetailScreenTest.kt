package com.nanduky.mycontrolflix.view.screens.archive

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.nanduky.mycontrolflix.domain.model.Dia
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.view.screens.documents.DocumentState
import com.nanduky.mycontrolflix.view.screens.documents.TotalsState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: ArchiveMonthDetailScreenTest.kt
 * Fecha de creación: 01/12/2026 a las 23:28
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w360dp-h640dp-xhdpi")
class ArchiveMonthDetailScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun captureArchiveMonthDetailContent_muestraTablaYBotonPdf() {
        val stateDemo =
            DocumentState(
                hasData = true,
                zoomLevel = 1.0f,
                dias =
                    listOf(
                        Dia(
                            fecha = "01/11/2026",
                            diaSemana = "Domingo",
                            horaInicio = "08:00",
                            horaFinal = "16:00",
                            totalMinutos = 480,
                            comida = 17.78,
                            totalDietas = 17.78,
                            extras = 100.0,
                        ),
                    ),
                totales =
                    TotalsState(
                        totalHoras = 480L,
                        totalComida = 17.78,
                        totalDietas = 17.78,
                        totalExtras = 100.0,
                    ),
            )

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                ArchiveMonthDetailContent(
                    uiState = stateDemo,
                    snackbarHostState = remember { SnackbarHostState() },
                    onZoomChanged = {},
                    showPdfButton = true,
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Generar PDF").assertIsDisplayed()

        composeTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/archive_month_detail_screen.png")
    }
}
