package com.nanduky.mycontrolflix.view.screens.archive

import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import com.nanduky.mycontrolflix.data.datastore.UserPreferencesRepository
import com.nanduky.mycontrolflix.domain.model.Dia
import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import com.nanduky.mycontrolflix.domain.usecase.UseCaseResetDays
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations
import com.nanduky.mycontrolflix.view.screens.documents.DocumentState
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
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
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: ArchiveMonthDetailViewModelTest.kt
 * Fecha de creación: 01/12/2026 a las 23:26
 *
 */

@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalCoroutinesApi::class)
class ArchiveMonthDetailViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    private lateinit var homeRepository: HomeRepository
    private lateinit var useCaseResetDays: UseCaseResetDays
    private lateinit var userPreferencesRepository: UserPreferencesRepository
    private lateinit var savedStateHandle: SavedStateHandle

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockkStatic("androidx.navigation.SavedStateHandleKt")

        savedStateHandle = SavedStateHandle()
        every { savedStateHandle.toRoute<NavigationDestinations.ArchiveMonthDetail>() } returns
            NavigationDestinations.ArchiveMonthDetail(anio = 2026, mes = 11)

        homeRepository = mockk()
        useCaseResetDays = mockk(relaxed = true)
        userPreferencesRepository = mockk(relaxed = true)
        every { userPreferencesRepository.documentState } returns flowOf(DocumentState(zoomLevel = 1.5f))
    }

    @After
    fun tearDown() {
        unmockkStatic("androidx.navigation.SavedStateHandleKt")
        Dispatchers.resetMain()
    }

    @Test
    fun `carga los dias del mes archivado rellenando el mes completo y calculando extras de fin de semana`() =
        runTest {
            val domingoTrabajado =
                Dia(
                    fecha = "01/11/2026",
                    diaSemana = "Domingo",
                    horaInicio = "08:00",
                    horaFinal = "16:00",
                    totalMinutos = 480,
                    comida = 17.78,
                    totalDietas = 17.78,
                )
            every { homeRepository.getDiasDelMes(mes = 11, anio = 2026) } returns
                flowOf(listOf(domingoTrabajado))

            val viewModel =
                ArchiveMonthDetailViewModel(
                    savedStateHandle = savedStateHandle,
                    homeRepository = homeRepository,
                    useCaseResetDays = useCaseResetDays,
                    userPreferencesRepository = userPreferencesRepository,
                )
            testDispatcher.scheduler.advanceUntilIdle()

            val state = viewModel.uiState.value
            assertFalse(state.isLoading)
            assertTrue(state.hasData)
            assertEquals(30, state.dias.size)
            assertEquals(100.0, state.dias.first().extras, 0.01)
            assertEquals(100.0, state.totales.totalExtras, 0.01)
        }

    @Test
    fun `cuando el mes archivado no tiene minutos trabajados marca hasData en false`() =
        runTest {
            every { homeRepository.getDiasDelMes(mes = 11, anio = 2026) } returns flowOf(emptyList())

            val viewModel =
                ArchiveMonthDetailViewModel(
                    savedStateHandle = savedStateHandle,
                    homeRepository = homeRepository,
                    useCaseResetDays = useCaseResetDays,
                    userPreferencesRepository = userPreferencesRepository,
                )
            testDispatcher.scheduler.advanceUntilIdle()

            val state = viewModel.uiState.value
            assertFalse(state.isLoading)
            assertFalse(state.hasData)
            assertTrue(state.dias.isEmpty())
        }

    @Test
    fun `seleccionar borrar y deshacer restaura el dia sin ejecutar el borrado en Room`() =
        runTest {
            val dia =
                Dia(
                    fecha = "02/11/2026",
                    diaSemana = "Lunes",
                    horaInicio = "08:00",
                    horaFinal = "16:00",
                    totalMinutos = 480,
                )
            every { homeRepository.getDiasDelMes(mes = 11, anio = 2026) } returns flowOf(listOf(dia))

            val viewModel =
                ArchiveMonthDetailViewModel(
                    savedStateHandle = savedStateHandle,
                    homeRepository = homeRepository,
                    useCaseResetDays = useCaseResetDays,
                    userPreferencesRepository = userPreferencesRepository,
                )
            testDispatcher.scheduler.advanceUntilIdle()

            viewModel.onDiaSeleccionado("02/11/2026")
            assertEquals(listOf("02/11/2026"), viewModel.uiState.value.fechasSeleccionadas)

            viewModel.onResetSelected()
            assertTrue(viewModel.uiState.value.showUndoDeleteSnackbar)
            assertEquals(1, viewModel.uiState.value.deletedDaysCount)

            viewModel.onUndoReset()
            assertFalse(viewModel.uiState.value.showUndoDeleteSnackbar)
            assertEquals(0, viewModel.uiState.value.deletedDaysCount)

            testDispatcher.scheduler.advanceTimeBy(3500)
            coVerify(exactly = 0) { useCaseResetDays(any()) }
        }
}
