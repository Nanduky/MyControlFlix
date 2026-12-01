package com.nanduky.mycontrolflix.view.screens.archive

import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import app.cash.turbine.test
import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations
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
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: ArchiveMonthsViewModelTest.kt
 * Fecha de creación: 01/12/2026 a las 23:18
 *
 */

@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalCoroutinesApi::class)
class ArchiveMonthsViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockkStatic("androidx.navigation.SavedStateHandleKt")
    }

    @After
    fun tearDown() {
        unmockkStatic("androidx.navigation.SavedStateHandleKt")
        Dispatchers.resetMain()
    }

    @Test
    fun `genera siempre los 12 meses del anio con el conteo de dias trabajados por mes`() =
        runTest {
            val savedStateHandle = SavedStateHandle()
            every { savedStateHandle.toRoute<NavigationDestinations.ArchiveMonths>() } returns
                NavigationDestinations.ArchiveMonths(anio = 2026)

            val mockRepository = mockk<HomeRepository>()
            every { mockRepository.getDiasTrabajadosPorMes(2026) } returns
                flowOf(mapOf(1 to 21, 11 to 3))

            val viewModel = ArchiveMonthsViewModel(savedStateHandle, mockRepository)

            viewModel.uiState.test {
                val initialState = awaitItem()
                assertEquals(2026, initialState.anio)

                val loadedState = awaitItem()
                assertEquals(2026, loadedState.anio)
                assertEquals(12, loadedState.meses.size)
                assertEquals("Enero", loadedState.meses[0].monthName)
                assertEquals(21, loadedState.meses[0].workedDaysCount)
                assertEquals(0, loadedState.meses[1].workedDaysCount)
                assertEquals("Noviembre", loadedState.meses[10].monthName)
                assertEquals(3, loadedState.meses[10].workedDaysCount)

                cancelAndIgnoreRemainingEvents()
            }
        }
}
