package com.nanduky.mycontrolflix.view.screens.diets

import app.cash.turbine.test
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetAniosDisponibles
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietsAniosViewModelTest.kt
 * Fecha de creación: 23/11/2026 a las 18:52
 *
 */

@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalCoroutinesApi::class)
class DietsAniosViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `cuando el caso de uso emite anios, uiState los recibe con isLoading false`() =
        runTest {
            // GIVEN
            val mockUseCase = mockk<UseCaseGetAniosDisponibles>()
            every { mockUseCase() } returns flowOf(listOf(2024, 2025, 2026))

            val viewModel = DietsAniosViewModel(mockUseCase)

            // WHEN / THEN
            viewModel.uiState.test {
                // Primer estado: el inicial (isLoading = true)
                val initialState = awaitItem()
                assertEquals(true, initialState.isLoading)

                // Segundo estado: los datos ya cargados
                val loadedState = awaitItem()
                assertFalse(loadedState.isLoading)
                assertNull(loadedState.error)
                assertEquals(listOf(2024, 2025, 2026), loadedState.newListAnios)

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `cuando el caso de uso falla, uiState captura el error`() =
        runTest {
            // GIVEN
            val errorMessage = "Error de base de datos"
            val mockUseCase = mockk<UseCaseGetAniosDisponibles>()
            every { mockUseCase() } returns
                flow {
                    throw RuntimeException(errorMessage)
                }

            val viewModel = DietsAniosViewModel(mockUseCase)

            // WHEN / THEN
            viewModel.uiState.test {
                // Primer estado: el inicial (isLoading = true)
                awaitItem()

                // Segundo estado: el error capturado
                val errorState = awaitItem()
                assertFalse(errorState.isLoading)
                assertEquals(errorMessage, errorState.error)

                cancelAndIgnoreRemainingEvents()
            }
        }
}
