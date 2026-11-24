package com.nanduky.mycontrolflix.view.screens.diets

import androidx.lifecycle.SavedStateHandle
import com.nanduky.mycontrolflix.domain.model.Diet
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetDietsByYear
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.RelaxedMockK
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
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietDetailViewModelTest.kt
 * Fecha de creación: 23/11/2026 a las 14:01
 * Fecha de revisión: 24/11/2026
 *
 */

@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalCoroutinesApi::class)
class DietDetailViewModelTest {
    @RelaxedMockK
    private lateinit var mockUseCaseGetDietsByYear: UseCaseGetDietsByYear
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `cuando inicia con anio valido, carga las dietas agrupadas y ordenadas por EnumDietaGeneral`() =
        runTest {
            // GIVEN: Dos dietas desordenadas (primero Nacional y luego Plaza)
            val dietNacional =
                Diet(
                    id = 1,
                    anio = 2026,
                    ambito = "NACIONAL",
                    tipoDieta = "COMIDA",
                    esAdr = false,
                    precio = 30.0,
                    nombreDescriptivo = "Nacional Comida",
                    ordenEnGrupo = 1,
                )
            val dietPlaza =
                Diet(
                    id = 2,
                    anio = 2026,
                    ambito = "PLAZA",
                    tipoDieta = "COMIDA",
                    esAdr = false,
                    precio = 15.0,
                    nombreDescriptivo = "Plaza Comida",
                    ordenEnGrupo = 1,
                )

            every { mockUseCaseGetDietsByYear(2026) } returns flowOf(listOf(dietNacional, dietPlaza))

            val savedStateHandle = SavedStateHandle(mapOf("anio" to 2026))

            // WHEN: Se crea el ViewModel
            val viewModel =
                DietDetailViewModel(
                    savedStateHandle = savedStateHandle,
                    useCaseGetDietsByYear = mockUseCaseGetDietsByYear,
                )
            testDispatcher.scheduler.advanceUntilIdle()

            // THEN: El estado contiene los datos cargados y en el orden correcto
            val state = viewModel.uiState.value
            assertEquals(false, state.isLoading)
            assertEquals(2026, state.year)
            assertEquals(null, state.error)
            assertEquals(2, state.dietGroups.size)
            // Verificamos que PLAZA va antes que NACIONAL
            assertEquals("PLAZA", state.dietGroups[0].groupName)
            assertEquals("NACIONAL", state.dietGroups[1].groupName)
            assertEquals(false, state.dietGroups[0].showTotal)
            assertEquals(true, state.dietGroups[1].showTotal)
            assertEquals(30.0, state.dietGroups[1].total, 0.001)
        }

    @Test
    fun `cuando el caso de uso lanza un error, el estado captura el mensaje de error`() =
        runTest {
            // GIVEN: El caso de uso falla con una excepción
            val errorMessage = "Error de conexión a la base de datos"
            every { mockUseCaseGetDietsByYear(2026) } returns
                flow {
                    throw RuntimeException(errorMessage)
                }

            val savedStateHandle = SavedStateHandle(mapOf("anio" to 2026))

            // WHEN: Se crea el ViewModel
            val viewModel =
                DietDetailViewModel(
                    savedStateHandle = savedStateHandle,
                    useCaseGetDietsByYear = mockUseCaseGetDietsByYear,
                )
            testDispatcher.scheduler.advanceUntilIdle()

            // THEN: El estado refleja el error y apaga isLoading
            val state = viewModel.uiState.value
            assertEquals(false, state.isLoading)
            assertEquals(errorMessage, state.error)
            assertEquals(0, state.dietGroups.size)
        }
}
