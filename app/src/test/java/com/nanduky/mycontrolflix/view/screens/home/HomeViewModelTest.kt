package com.nanduky.mycontrolflix.view.screens.home

import androidx.lifecycle.SavedStateHandle
import com.nanduky.mycontrolflix.data.datastore.UserPreferencesRepository
import com.nanduky.mycontrolflix.domain.model.Dia
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.domain.model.EnumDietaGeneral
import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import com.nanduky.mycontrolflix.domain.usecase.UseCaseCalculateDietPrice
import com.nanduky.mycontrolflix.domain.util.HorasCalculator
import com.nanduky.mycontrolflix.ui.model.ChangelogProvider
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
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

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: HomeViewModelTest.kt
 * Fecha de creación: 29/11/2026 a las 9:01
 * Fecha de revisión: 12/12/2026
 */

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private val savedStateHandle: SavedStateHandle = SavedStateHandle()
    private val horasCalculator: HorasCalculator = mockk(relaxed = true)
    private val userPreferencesRepository: UserPreferencesRepository = mockk(relaxed = true)
    private val useCaseCalculateDietPrice: UseCaseCalculateDietPrice = mockk()
    private val homeRepository: HomeRepository = mockk(relaxed = true)

    private lateinit var viewModel: HomeViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        every { userPreferencesRepository.homeUiState } returns flowOf(HomeUiState())
        every { userPreferencesRepository.lastSeenVersionName } returns flowOf(ChangelogProvider.CURRENT_VERSION_NAME)
        coEvery { useCaseCalculateDietPrice(any(), any(), any(), any()) } returns 0.0
        every {
            horasCalculator.calcularTotalMinutosTrabajados(any(), any(), any(), any())
        } returns 480

        viewModel =
            HomeViewModel(
                savedStateHandle = savedStateHandle,
                horasCalculator = horasCalculator,
                userPreferencesRepository = userPreferencesRepository,
                useCaseCalculateDietPrice = useCaseCalculateDietPrice,
                homeRepository = homeRepository,
            )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `al seleccionar fecha de hoy actualiza el estado`() =
        runTest {
            advanceUntilIdle()

            viewModel.handleAction(HomeAction.OnTodaySelected)
            advanceUntilIdle()

            assertTrue(
                viewModel
                    .uiState
                    .value
                    .selectedDate
                    .isNotBlank(),
            )
        }

    @Test
    fun `al cambiar horas de inicio y fin calcula el total de minutos`() =
        runTest {
            advanceUntilIdle()

            val startTime = TimeSelected(8, 0)
            val endTime = TimeSelected(16, 0)

            viewModel.handleAction(HomeAction.OnStartTimeChange(startTime))
            viewModel.handleAction(HomeAction.OnEndTimeChange(endTime))
            advanceUntilIdle()

            assertEquals(480L, viewModel.uiState.value.totalMinutes)
        }

    @Test
    fun `al cambiar ADR a SI convierte dietas NACIONAL en ADR y recalcula precio`() =
        runTest {
            coEvery {
                useCaseCalculateDietPrice(
                    anio = 2026,
                    ambito = EnumDietaGeneral.NACIONAL.name,
                    tipoDieta = EnumDietaDetalle.COMIDA.name,
                    esAdr = false,
                )
            } returns 12.0
            coEvery {
                useCaseCalculateDietPrice(
                    anio = 2026,
                    ambito = EnumDietaGeneral.ADR.name,
                    tipoDieta = EnumDietaDetalle.COMIDA.name,
                    esAdr = true,
                )
            } returns 18.0

            advanceUntilIdle()

            viewModel.handleAction(HomeAction.OnOtherDaySelected(day = 15, month = 11, year = 2026))
            advanceUntilIdle()

            viewModel.onDietResultReturned(EnumDietaDetalle.COMIDA, EnumDietaGeneral.NACIONAL.name)
            advanceUntilIdle()
            assertEquals(12.0, viewModel.uiState.value.comida, 0.01)

            viewModel.handleAction(HomeAction.OnADRChange(EnumADRStatus.SI))
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(EnumADRStatus.SI, state.selectedADR)
            assertEquals(
                EnumDietaGeneral.ADR.name,
                state.selectedDiets[EnumDietaDetalle.COMIDA]?.name,
            )
            assertEquals(18.0, state.comida, 0.01)
            assertEquals(18.0, state.totalDietsPrice, 0.01)
        }

    @Test
    fun `al guardar un dia nuevo sin duplicado invoca al repositorio y establece savedBannerDate`() =
        runTest {
            advanceUntilIdle()
            coEvery { homeRepository.getDiaByFecha(any()) } returns null

            viewModel.handleAction(HomeAction.OnOtherDaySelected(28, 11, 2026))
            viewModel.handleAction(HomeAction.OnStartTimeChange(TimeSelected(8, 0)))
            viewModel.handleAction(HomeAction.OnEndTimeChange(TimeSelected(16, 0)))
            advanceUntilIdle()

            viewModel.handleAction(HomeAction.OnSaveForm)
            advanceUntilIdle()

            coVerify(exactly = 1) { homeRepository.saveDay(any()) }
            assertEquals("28/11/2026", viewModel.uiState.value.savedBannerDate)
            assertFalse(viewModel.uiState.value.savedBannerIsUpdate)
        }

    @Test
    fun `al guardar un dia existente establece duplicateDateToConfirm para mostrar el dialogo`() =
        runTest {
            advanceUntilIdle()
            val diaExistente = Dia(fecha = "28/11/2026", totalMinutos = 480, diaSemana = "Sábado")
            coEvery { homeRepository.getDiaByFecha(any()) } returns diaExistente

            viewModel.handleAction(HomeAction.OnOtherDaySelected(28, 11, 2026))
            viewModel.handleAction(HomeAction.OnStartTimeChange(TimeSelected(8, 0)))
            viewModel.handleAction(HomeAction.OnEndTimeChange(TimeSelected(16, 0)))
            advanceUntilIdle()

            viewModel.handleAction(HomeAction.OnSaveForm)
            advanceUntilIdle()

            assertEquals("28/11/2026", viewModel.uiState.value.duplicateDateToConfirm)
        }

    @Test
    fun `al confirmar sobreescritura guarda el dia pendiente en el repositorio`() =
        runTest {
            advanceUntilIdle()
            val diaExistente = Dia(fecha = "28/11/2026", totalMinutos = 480, diaSemana = "Sábado")
            coEvery { homeRepository.getDiaByFecha(any()) } returns diaExistente

            viewModel.handleAction(HomeAction.OnOtherDaySelected(28, 11, 2026))
            viewModel.handleAction(HomeAction.OnStartTimeChange(TimeSelected(8, 0)))
            viewModel.handleAction(HomeAction.OnEndTimeChange(TimeSelected(16, 0)))
            advanceUntilIdle()

            viewModel.handleAction(HomeAction.OnSaveForm)
            advanceUntilIdle()

            viewModel.handleAction(HomeAction.OnConfirmOverwrite)
            advanceUntilIdle()

            coVerify(exactly = 1) { homeRepository.saveDay(any()) }
            assertNull(viewModel.uiState.value.duplicateDateToConfirm)
        }

    @Test
    fun `al intentar volver atras dos veces seguidas emite evento ExitApp`() =
        runTest {
            advanceUntilIdle()

            viewModel.handleAction(HomeAction.OnNavigateBackAttempt)
            advanceUntilIdle()
            assertTrue(viewModel.eventFlow.first() is HomeViewEvent.ShowSnackbar)

            viewModel.handleAction(HomeAction.OnNavigateBackAttempt)
            advanceUntilIdle()
            assertEquals(HomeViewEvent.ExitApp, viewModel.eventFlow.first())
        }

    @Test
    fun `al cargar dia para editar configura el estado en modo edicion`() =
        runTest {
            advanceUntilIdle()

            val diaBD =
                Dia(
                    fecha = "15/11/2026",
                    horaInicio = "08:00",
                    horaFinal = "16:00",
                    totalMinutos = 480,
                    esAdr = true,
                    diaSemana = "Domingo",
                )
            coEvery { homeRepository.getDiaByFecha(any()) } returns diaBD

            viewModel.loadDayToEdit("15/11/2026")
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.isEditing)
            assertEquals("15/11/2026", viewModel.uiState.value.selectedDate)
            assertEquals(EnumADRStatus.SI, viewModel.uiState.value.selectedADR)
        }

    @Test
    fun `al devolver resultado de dieta con opcion borrado asigna null a la dieta`() =
        runTest {
            advanceUntilIdle()

            viewModel.onDietResultReturned(
                dietType = EnumDietaDetalle.COMIDA,
                selectedDietName = HomeViewModel.DELETE_DIET_OPTION,
            )
            advanceUntilIdle()

            assertNull(viewModel.uiState.value.selectedDiets[EnumDietaDetalle.COMIDA])
        }

    @Test
    fun `al guardar un dia nuevo sin duplicado establece savedBannerDate en el uiState`() =
        runTest {
            advanceUntilIdle()
            coEvery { homeRepository.getDiaByFecha(any()) } returns null

            viewModel.handleAction(HomeAction.OnOtherDaySelected(28, 11, 2026))
            viewModel.handleAction(HomeAction.OnStartTimeChange(TimeSelected(8, 0)))
            viewModel.handleAction(HomeAction.OnEndTimeChange(TimeSelected(16, 0)))
            advanceUntilIdle()

            viewModel.handleAction(HomeAction.OnSaveForm)
            advanceUntilIdle()

            assertEquals("28/11/2026", viewModel.uiState.value.savedBannerDate)
            assertFalse(viewModel.uiState.value.savedBannerIsUpdate)
        }

    @Test
    fun `al descartar banner de exito resetea savedBannerDate a null`() =
        runTest {
            advanceUntilIdle()

            viewModel.handleAction(HomeAction.OnDismissSuccessBanner)
            advanceUntilIdle()

            assertNull(viewModel.uiState.value.savedBannerDate)
        }

    @Test
    fun `al introducir extras con coma o punto valida decimales y actualiza el estado`() =
        runTest {
            advanceUntilIdle()

            viewModel.handleAction(HomeAction.OnExtrasChange("50.25"))
            advanceUntilIdle()
            assertEquals("50,25", viewModel.uiState.value.extrasInput)
            assertEquals(50.25, viewModel.uiState.value.extras, 0.01)

            // Rechaza letras o mas de 2 decimales manteniendo el valor previo
            viewModel.handleAction(HomeAction.OnExtrasChange("50,259"))
            viewModel.handleAction(HomeAction.OnExtrasChange("50,2a"))
            advanceUntilIdle()
            assertEquals("50,25", viewModel.uiState.value.extrasInput)
            assertEquals(50.25, viewModel.uiState.value.extras, 0.01)
        }

    @Test
    fun `al editar dia con extra previo y cambiar el importe muestra dialogo de fusion`() =
        runTest {
            advanceUntilIdle()
            val diaBD =
                Dia(
                    fecha = "15/11/2026",
                    horaInicio = "08:00",
                    horaFinal = "16:00",
                    totalMinutos = 480,
                    extras = 50.0,
                    diaSemana = "Domingo",
                )
            coEvery { homeRepository.getDiaByFecha("15/11/2026") } returns diaBD

            viewModel.loadDayToEdit("15/11/2026")
            advanceUntilIdle()

            viewModel.handleAction(HomeAction.OnExtrasChange("30,00"))
            viewModel.handleAction(HomeAction.OnSaveForm)
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.showExtrasMergeDialog)
            coVerify(exactly = 0) { homeRepository.saveDay(any()) }
        }

    @Test
    fun `al confirmar sumar extras en edicion guarda la suma del importe previo y el nuevo`() =
        runTest {
            advanceUntilIdle()
            val diaBD =
                Dia(
                    fecha = "15/11/2026",
                    horaInicio = "08:00",
                    horaFinal = "16:00",
                    totalMinutos = 480,
                    extras = 50.0,
                    diaSemana = "Domingo",
                )
            coEvery { homeRepository.getDiaByFecha("15/11/2026") } returns diaBD

            viewModel.loadDayToEdit("15/11/2026")
            advanceUntilIdle()

            viewModel.handleAction(HomeAction.OnExtrasChange("30,00"))
            viewModel.handleAction(HomeAction.OnSaveForm)
            advanceUntilIdle()

            viewModel.handleAction(HomeAction.OnConfirmAddExtras)
            advanceUntilIdle()

            coVerify(exactly = 1) {
                homeRepository.saveDay(match { it.extras == 80.0 })
            }
            assertFalse(viewModel.uiState.value.showExtrasMergeDialog)
        }

    @Test
    fun `al confirmar sustituir extras en edicion guarda unicamente el nuevo importe`() =
        runTest {
            advanceUntilIdle()
            val diaBD =
                Dia(
                    fecha = "15/11/2026",
                    horaInicio = "08:00",
                    horaFinal = "16:00",
                    totalMinutos = 480,
                    extras = 50.0,
                    diaSemana = "Domingo",
                )
            coEvery { homeRepository.getDiaByFecha("15/11/2026") } returns diaBD

            viewModel.loadDayToEdit("15/11/2026")
            advanceUntilIdle()

            viewModel.handleAction(HomeAction.OnExtrasChange("30,00"))
            viewModel.handleAction(HomeAction.OnSaveForm)
            advanceUntilIdle()

            viewModel.handleAction(HomeAction.OnConfirmReplaceExtras)
            advanceUntilIdle()

            coVerify(exactly = 1) {
                homeRepository.saveDay(match { it.extras == 30.0 })
            }
            assertFalse(viewModel.uiState.value.showExtrasMergeDialog)
        }

    @Test
    fun `al seleccionar sabado o domingo con horas rellena automaticamente el extra correspondiente`() =
        runTest {
            advanceUntilIdle()

            // 15/11/2026 es Domingo; horasCalculator devuelve 480 min (> 240) -> 100,00
            viewModel.handleAction(HomeAction.OnOtherDaySelected(15, 11, 2026))
            viewModel.handleAction(HomeAction.OnStartTimeChange(TimeSelected(8, 0)))
            viewModel.handleAction(HomeAction.OnEndTimeChange(TimeSelected(16, 0)))
            advanceUntilIdle()

            assertEquals("100,00", viewModel.uiState.value.extrasInput)
            assertEquals(100.0, viewModel.uiState.value.extras, 0.01)
            assertFalse(viewModel.uiState.value.isManualExtra)

            // Si el usuario escribe un importe manual, se respeta y se marca como manual
            viewModel.handleAction(HomeAction.OnExtrasChange("40,00"))
            advanceUntilIdle()

            assertEquals("40,00", viewModel.uiState.value.extrasInput)
            assertEquals(40.0, viewModel.uiState.value.extras, 0.01)
            assertTrue(viewModel.uiState.value.isManualExtra)
        }

    @Test
    fun `al iniciar con una version no vista muestra el dialogo de novedades y guarda la version actual`() =
        runTest {
            every { userPreferencesRepository.lastSeenVersionName } returns flowOf("1.1.2")

            val freshViewModel =
                HomeViewModel(
                    savedStateHandle = SavedStateHandle(),
                    horasCalculator = horasCalculator,
                    userPreferencesRepository = userPreferencesRepository,
                    useCaseCalculateDietPrice = useCaseCalculateDietPrice,
                    homeRepository = homeRepository,
                )
            advanceUntilIdle()

            assertTrue(freshViewModel.uiState.value.showChangelogDialog)
            coVerify(exactly = 1) {
                userPreferencesRepository.saveLastSeenVersionName(ChangelogProvider.CURRENT_VERSION_NAME)
            }

            freshViewModel.handleAction(HomeAction.OnDismissChangelogDialog)
            advanceUntilIdle()

            assertFalse(freshViewModel.uiState.value.showChangelogDialog)
        }
}
