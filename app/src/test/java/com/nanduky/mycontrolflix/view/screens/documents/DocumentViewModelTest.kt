@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.nanduky.mycontrolflix.view.screens.documents

import com.nanduky.mycontrolflix.data.datastore.UserPreferencesRepository
import com.nanduky.mycontrolflix.domain.model.Dia
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetLastMonthData
import com.nanduky.mycontrolflix.domain.usecase.UseCaseResetDays
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DocumentViewModelTest.kt
 * Fecha de creación: 27/11/2026 a las 23:24
 * Fecha de revisión: 12/12/2026
 *
 */

@OptIn(ExperimentalCoroutinesApi::class)
class DocumentViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private val useCaseGetLastMonthData: UseCaseGetLastMonthData = mockk()
    private val useCaseResetDays: UseCaseResetDays = mockk(relaxed = true)
    private val userPreferencesRepository: UserPreferencesRepository = mockk(relaxed = true)

    private lateinit var viewModel: DocumentViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        coEvery { userPreferencesRepository.documentState } returns flowOf(DocumentState(zoomLevel = 1.5f))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `cuando hay datos en la base de datos se calcula la lista del mes y los totales correctamente`() =
        runTest {
            val diasDb =
                listOf(
                    Dia(
                        fecha = "03/11/2025",
                        diaSemana = "Lunes",
                        totalMinutos = 480,
                    ),
                    Dia(
                        fecha = "02/11/2025",
                        diaSemana = "Domingo",
                        totalMinutos = 180,
                    ), // Fin de semana (domingo) con minutos -> extra 50.0
                )
            coEvery { useCaseGetLastMonthData() } returns flowOf(diasDb)

            viewModel =
                DocumentViewModel(
                    useCaseGetLastMonthData,
                    useCaseResetDays,
                    userPreferencesRepository,
                )
            testDispatcher.scheduler.advanceUntilIdle()

            val state = viewModel.uiState.value
            assertTrue(state.hasData)
            assertFalse(state.isLoading)
            assertEquals(30, state.dias.size) // Noviembre tiene 30 días
            assertEquals(660L, state.totales.totalHoras)
            assertEquals(50.0, state.totales.totalExtras, 0.01)
        }

    @Test
    fun `al seleccionar dias y ejecutar reset borra temporalmente y ejecuta el caso de uso tras el delay`() =
        runTest {
            val diasDb =
                listOf(
                    Dia(
                        fecha = "01/11/2025",
                        diaSemana = "Sábado",
                        totalMinutos = 480,
                    ),
                )
            coEvery { useCaseGetLastMonthData() } returns flowOf(diasDb)

            viewModel =
                DocumentViewModel(
                    useCaseGetLastMonthData,
                    useCaseResetDays,
                    userPreferencesRepository,
                )
            testDispatcher.scheduler.advanceUntilIdle()

            viewModel.onDiaSeleccionado("01/11/2025")
            assertEquals(1, viewModel.uiState.value.fechasSeleccionadas.size)

            viewModel.onResetSelected()
            assertTrue(viewModel.uiState.value.showUndoDeleteSnackbar)
            assertEquals(1, viewModel.uiState.value.deletedDaysCount)
            assertTrue(
                viewModel
                    .uiState
                    .value
                    .fechasSeleccionadas
                    .isEmpty(),
            )

            // Transcurridos 3000 ms se invoca el reset definitivo
            testDispatcher.scheduler.advanceTimeBy(3001)
            coVerify(exactly = 1) { useCaseResetDays(listOf("01/11/2025")) }
        }

    @Test
    fun `al hacer deshacer (undo) se restablecen los dias borrados y no se invoca el borrado definitivo`() =
        runTest {
            val diasDb = listOf(Dia(fecha = "01/11/2025", diaSemana = "Sábado", totalMinutos = 480))
            coEvery { useCaseGetLastMonthData() } returns flowOf(diasDb)

            viewModel =
                DocumentViewModel(
                    useCaseGetLastMonthData,
                    useCaseResetDays,
                    userPreferencesRepository,
                )
            testDispatcher.scheduler.advanceUntilIdle()

            viewModel.onDiaSeleccionado("01/11/2025")
            viewModel.onResetSelected()

            // Cancelar mediante undo antes de que pasen los 3000 ms
            viewModel.onUndoReset()
            assertFalse(viewModel.uiState.value.showUndoDeleteSnackbar)
            assertEquals(0, viewModel.uiState.value.deletedDaysCount)

            testDispatcher.scheduler.advanceTimeBy(3500)
            coVerify(exactly = 0) { useCaseResetDays(any()) }
        }

    @Test
    fun `cuando un dia de fin de semana ya tiene extras manuales no se sobrescribe con el plus automatico`() =
        runTest {
            val diasDb =
                listOf(
                    Dia(
                        fecha = "02/11/2025",
                        diaSemana = "Domingo",
                        totalMinutos = 480,
                        extras = 75.0,
                    ),
                )
            coEvery { useCaseGetLastMonthData() } returns flowOf(diasDb)

            viewModel =
                DocumentViewModel(
                    useCaseGetLastMonthData,
                    useCaseResetDays,
                    userPreferencesRepository,
                )
            testDispatcher.scheduler.advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(75.0, state.totales.totalExtras, 0.01)
        }
}
