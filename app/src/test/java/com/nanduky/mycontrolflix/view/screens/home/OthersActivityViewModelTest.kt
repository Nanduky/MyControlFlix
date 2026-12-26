package com.nanduky.mycontrolflix.view.screens.home

import com.nanduky.mycontrolflix.domain.model.Dia
import com.nanduky.mycontrolflix.domain.model.EnumTipoActividad
import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import com.nanduky.mycontrolflix.ui.model.EnumOthersActivityOptions
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: OthersActivityViewModelTest.kt
 * Fecha de creación: 29/11/2026 a las 16:21
 * Fecha de revisión: 08/12/2026
 *
 */

@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalCoroutinesApi::class)
class OthersActivityViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var homeRepository: HomeRepository
    private lateinit var viewModel: OthersActivityViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        homeRepository = mockk(relaxed = true)
        coEvery { homeRepository.getDiaByFecha(any()) } returns null
        viewModel = OthersActivityViewModel(homeRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `al iniciar selectedItem es null por defecto`() {
        assertNull(viewModel.uiState.value.selectedItem)
        assertFalse(viewModel.uiState.value.showVacacionesDialog)
        assertFalse(viewModel.uiState.value.showFestivoDialog)
    }

    @Test
    fun `al seleccionar VACACIONES abre el dialogo de vacaciones`() {
        viewModel.onItemSelectedChange(EnumOthersActivityOptions.VACACIONES)

        assertEquals(EnumOthersActivityOptions.VACACIONES, viewModel.uiState.value.selectedItem)
        assertTrue(viewModel.uiState.value.showVacacionesDialog)
    }

    @Test
    fun `al seleccionar BAJA abre el dialogo de baja`() {
        viewModel.onItemSelectedChange(EnumOthersActivityOptions.BAJA)

        assertEquals(EnumOthersActivityOptions.BAJA, viewModel.uiState.value.selectedItem)
        assertTrue(viewModel.uiState.value.showBajaDialog)
    }

    @Test
    fun `al confirmar BAJA guarda los dias seleccionados con EnumTipoActividad BAJA`() =
        runTest {
            viewModel.onItemSelectedChange(EnumOthersActivityOptions.BAJA)
            testDispatcher.scheduler.advanceUntilIdle()

            viewModel.onConfirmBaja()
            testDispatcher.scheduler.advanceUntilIdle()

            coVerify {
                homeRepository.saveDay(
                    match { dia ->
                        dia.tipoActividad == EnumTipoActividad.BAJA
                    },
                )
            }
            assertFalse(viewModel.uiState.value.showBajaDialog)
        }

    @Test
    fun `al calcular dias de baja incluye fines de semana a diferencia de vacaciones`() =
        runTest {
            // Sábado 26/12/2026 a Domingo 27/12/2026
            viewModel.onItemSelectedChange(EnumOthersActivityOptions.BAJA)
            viewModel.onBajaStartDateSelected(26, 12, 2026)
            viewModel.onBajaEndDateSelected(27, 12, 2026)
            testDispatcher.scheduler.advanceUntilIdle()

            val candidateDays = viewModel.uiState.value.candidateBajaDays
            assertEquals(2, candidateDays.size)
            assertTrue(candidateDays.all { it.isChecked })
        }

    @Test
    fun `al seleccionar FESTIVO abre el dialogo de festivo`() {
        viewModel.onItemSelectedChange(EnumOthersActivityOptions.FESTIVO)

        assertEquals(EnumOthersActivityOptions.FESTIVO, viewModel.uiState.value.selectedItem)
        assertTrue(viewModel.uiState.value.showFestivoDialog)
        assertEquals(EnumTipoFestivo.FIESTA_NACIONAL, viewModel.uiState.value.selectedTipoFestivo)
    }

    @Test
    fun `al confirmar FESTIVO guarda el dia con EnumTipoActividad FESTIVO`() =
        runTest {
            viewModel.onItemSelectedChange(EnumOthersActivityOptions.FESTIVO)
            viewModel.onTipoFestivoSelected(EnumTipoFestivo.FESTIVO_LOCAL)

            viewModel.onConfirmFestivo()
            testDispatcher.scheduler.advanceUntilIdle()

            coVerify {
                homeRepository.saveDay(
                    match { dia ->
                        dia.tipoActividad == EnumTipoActividad.FESTIVO &&
                            dia.descripcionActividad == "Festivo Local"
                    },
                )
            }
            assertFalse(viewModel.uiState.value.showFestivoDialog)
        }

    @Test
    fun `al calcular dias de vacaciones desmarca automaticamente las fechas guardadas como FESTIVO`() =
        runTest {
            val fechaFestivoStr = "08/12/2026"
            val diaFestivo =
                Dia(
                    fecha = fechaFestivoStr,
                    diaSemana = "Martes",
                    tipoActividad = EnumTipoActividad.FESTIVO,
                    descripcionActividad = "Fiesta Nacional",
                )
            coEvery { homeRepository.getDiaByFecha(fechaFestivoStr) } returns diaFestivo

            viewModel.onItemSelectedChange(EnumOthersActivityOptions.VACACIONES)
            viewModel.onVacacionesStartDateSelected(8, 12, 2026)
            viewModel.onVacacionesEndDateSelected(8, 12, 2026)
            testDispatcher.scheduler.advanceUntilIdle()

            val candidateDays = viewModel.uiState.value.candidateVacationDays
            assertEquals(1, candidateDays.size)
            assertEquals(fechaFestivoStr, candidateDays.first().fecha)
            assertFalse(candidateDays.first().isChecked)
        }

    @Test
    fun `al calcular dias de baja desmarca automaticamente las fechas que ya tienen horas trabajadas`() =
        runTest {
            val fechaTrabajada = "21/12/2026"
            val fechaBaja = "22/12/2026"
            val diaTrabajado =
                Dia(
                    fecha = fechaTrabajada,
                    diaSemana = "Lunes",
                    horaInicio = "08:00",
                    horaFinal = "16:00",
                    totalMinutos = 480,
                )
            coEvery { homeRepository.getDiaByFecha(fechaTrabajada) } returns diaTrabajado
            coEvery { homeRepository.getDiaByFecha(fechaBaja) } returns null

            viewModel.onItemSelectedChange(EnumOthersActivityOptions.BAJA)
            viewModel.onBajaStartDateSelected(21, 12, 2026)
            viewModel.onBajaEndDateSelected(22, 12, 2026)
            testDispatcher.scheduler.advanceUntilIdle()

            val candidateDays = viewModel.uiState.value.candidateBajaDays
            assertEquals(2, candidateDays.size)
            assertEquals(fechaTrabajada, candidateDays[0].fecha)
            assertFalse(candidateDays[0].isChecked)
            assertEquals(fechaBaja, candidateDays[1].fecha)
            assertTrue(candidateDays[1].isChecked)
        }

    @Test
    fun `al calcular dias de vacaciones desmarca automaticamente las fechas que ya tienen horas trabajadas`() =
        runTest {
            val fechaTrabajada = "21/12/2026"
            val fechaVacaciones = "22/12/2026"
            val diaTrabajado =
                Dia(
                    fecha = fechaTrabajada,
                    diaSemana = "Lunes",
                    horaInicio = "08:00",
                    horaFinal = "16:00",
                    totalMinutos = 480,
                )
            coEvery { homeRepository.getDiaByFecha(fechaTrabajada) } returns diaTrabajado
            coEvery { homeRepository.getDiaByFecha(fechaVacaciones) } returns null

            viewModel.onItemSelectedChange(EnumOthersActivityOptions.VACACIONES)
            viewModel.onVacacionesStartDateSelected(21, 12, 2026)
            viewModel.onVacacionesEndDateSelected(22, 12, 2026)
            testDispatcher.scheduler.advanceUntilIdle()

            val candidateDays = viewModel.uiState.value.candidateVacationDays
            assertEquals(2, candidateDays.size)
            assertEquals(fechaTrabajada, candidateDays[0].fecha)
            assertFalse(candidateDays[0].isChecked)
            assertEquals(fechaVacaciones, candidateDays[1].fecha)
            assertTrue(candidateDays[1].isChecked)
        }
}
