package com.nanduky.mycontrolflix.view.screens.archive

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureRoboImage
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: ArchiveMonthsScreenTest.kt
 * Fecha de creación: 01/12/2026 a las 23:20
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w360dp-h640dp-xhdpi")
class ArchiveMonthsScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun captureArchiveMonthsContent_muestra12MesesYNotificaClic() {
        val mesesDemo =
            listOf(
                MonthArchiveItem(1, "Enero", 21),
                MonthArchiveItem(2, "Febrero", 19),
                MonthArchiveItem(3, "Marzo", 0),
                MonthArchiveItem(4, "Abril", 1),
                MonthArchiveItem(5, "Mayo", 0),
                MonthArchiveItem(6, "Junio", 0),
                MonthArchiveItem(7, "Julio", 0),
                MonthArchiveItem(8, "Agosto", 0),
                MonthArchiveItem(9, "Septiembre", 0),
                MonthArchiveItem(10, "Octubre", 0),
                MonthArchiveItem(11, "Noviembre", 3),
                MonthArchiveItem(12, "Diciembre", 0),
            )
        var clickedAnio: Int? = null
        var clickedMes: Int? = null

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                ArchiveMonthsContent(
                    uiState = ArchiveMonthsUiState(anio = 2026, meses = mesesDemo),
                    onClickMes = { anio, mes ->
                        clickedAnio = anio
                        clickedMes = mes
                    },
                )
            }
        }

        composeTestRule.onNodeWithText("Noviembre").performClick()
        assertEquals(2026, clickedAnio)
        assertEquals(11, clickedMes)

        composeTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/archive_months_screen.png")
    }
}
