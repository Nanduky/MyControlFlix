package com.nanduky.mycontrolflix.view.screens.archive

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureRoboImage
import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: ArchiveScreenTest.kt
 * Fecha de creación: 01/12/2026 a las 23:10
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w360dp-h640dp-xhdpi")
class ArchiveScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun captureArchiveScreen_muestraAniosYNotificaClic() {
        val mockRepository = mockk<HomeRepository>()
        every { mockRepository.getAniosConDiasGuardados() } returns flowOf(listOf(2026, 2025))
        val viewModel = ArchiveViewModel(mockRepository)
        var clickedYear: Int? = null

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                ArchiveScreen(
                    archiveViewModel = viewModel,
                    onClickAnio = { clickedYear = it },
                )
            }
        }

        composeTestRule.onNodeWithText("Año: 2026").performClick()
        assertEquals(2026, clickedYear)

        composeTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/archive_screen.png")
    }

    @Test
    fun captureArchiveScreen_sinDatosMuestraMensajeVacio() {
        val mockRepository = mockk<HomeRepository>()
        every { mockRepository.getAniosConDiasGuardados() } returns flowOf(emptyList())
        val viewModel = ArchiveViewModel(mockRepository)

        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                ArchiveScreen(
                    archiveViewModel = viewModel,
                    onClickAnio = {},
                )
            }
        }

        composeTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/archive_screen_empty.png")
    }
}
