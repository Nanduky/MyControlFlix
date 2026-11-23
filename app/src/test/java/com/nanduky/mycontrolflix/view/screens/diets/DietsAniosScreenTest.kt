package com.nanduky.mycontrolflix.view.screens.diets

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetAniosDisponibles
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietsAniosScreenTest.kt
 * Fecha de creación: 23/11/2026 a las 17:09
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w360dp-h640dp-xhdpi")
class DietsAniosScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun captureDietsAniosList_muestraAniosCorrectamente() {
        // GIVEN: Simulamos el caso de uso con una lista de años
        val mockUseCase = mockk<UseCaseGetAniosDisponibles>()
        every { mockUseCase() } returns flowOf(listOf(2024, 2025, 2026))

        val viewModel = DietsAniosViewModel(mockUseCase)

        // WHEN: Renderizamos la pantalla con el tema oscuro
        composeTestRule.setContent {
            MyControlFlixTheme(darkTheme = true) {
                DietasAniosList(
                    dietsAniosViewModel = viewModel,
                    onClickAnio = {},
                )
            }
        }

        // THEN: Captura visualmente la pantalla con los años mostrados
        composeTestRule
            .onRoot()
            .captureRoboImage("src/test/snapshots/images/diets_anios_screen.png")
    }
}
