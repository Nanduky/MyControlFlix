package com.nanduky.mycontrolflix.view.screens.archive

import app.cash.turbine.test
import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import io.mockk.every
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
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: ArchiveViewModelTest.kt
 * Fecha de creación: 01/12/2026 a las 23:09
 *
 */

@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalCoroutinesApi::class)
class ArchiveViewModelTest {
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
    fun `cuando el repositorio emite anios, uiState los recibe con isLoading false`() =
        runTest {
            val mockRepository = mockk<HomeRepository>()
            every { mockRepository.getAniosConDiasGuardados() } returns flowOf(listOf(2026, 2025, 2024))

            val viewModel = ArchiveViewModel(mockRepository)

            viewModel.uiState.test {
                val initialState = awaitItem()
                assertTrue(initialState.isLoading)

                val loadedState = awaitItem()
                assertFalse(loadedState.isLoading)
                assertEquals(listOf(2026, 2025, 2024), loadedState.aniosDisponibles)

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `cuando no hay dias guardados, uiState emite lista vacia con isLoading false`() =
        runTest {
            val mockRepository = mockk<HomeRepository>()
            every { mockRepository.getAniosConDiasGuardados() } returns flowOf(emptyList())

            val viewModel = ArchiveViewModel(mockRepository)

            viewModel.uiState.test {
                awaitItem()
                val loadedState = awaitItem()
                assertFalse(loadedState.isLoading)
                assertTrue(loadedState.aniosDisponibles.isEmpty())

                cancelAndIgnoreRemainingEvents()
            }
        }
}
