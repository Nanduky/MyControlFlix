package com.nanduky.mycontrolflix.domain.usecase

import app.cash.turbine.test
import com.nanduky.mycontrolflix.domain.model.Dia
import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseGetLastMonthDataTest.kt
 * Fecha de creación: 26/01/2026 a las 17:09
 *
 */

@RunWith(JUnit4::class)
class UseCaseGetLastMonthDataTest {
    @RelaxedMockK
    private lateinit var homeRepository: HomeRepository

    private lateinit var useCaseGetLastMonthData: UseCaseGetLastMonthData

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        useCaseGetLastMonthData = UseCaseGetLastMonthData(homeRepository)
    }

    @Test
    fun `cuando el repositorio devuelve null, el caso de uso debe emitir null`() = runTest {
        // Given
        coEvery { homeRepository.getUltimaFecha() } returns null

        // When
        val resultadoFlow = useCaseGetLastMonthData()

        // Then
        resultadoFlow.test {
            Assert.assertNull(awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `cuando getUltimaFecha devuelve un Dia, el caso de uso debe llamar a getDiasDelMes`() = runTest {
        // GIVEN
        val fechaValida = "15/11/2025"
        val mesCorrecto = 11
        val anioCorrecto = 2025
        val listaDiasDevuelta = emptyList<Dia>()

        // Creamos un objeto Dia falso (mockk) que contenga la fecha que queremos testear
        val diaFalso = mockk<Dia>()
        every { diaFalso.fecha } returns fechaValida
        coEvery { homeRepository.getUltimaFecha() } returns diaFalso
        every { homeRepository.getDiasDelMes(mesCorrecto, anioCorrecto) } returns flowOf(listaDiasDevuelta)

        // WHEN
        useCaseGetLastMonthData().test {
            // Verificamos que el resultado es la lista que hemos preparado
            Assert.assertEquals(listaDiasDevuelta, awaitItem())
            awaitComplete()

            // THEN
            coVerify { homeRepository.getDiasDelMes(mes = mesCorrecto, anio = anioCorrecto) }
        }
    }

    @Test
    fun `cuando el Dia devuelto tiene una fecha con formato malo, el caso de uso debe emitir null`() = runTest {
        // GIVEN
        val fechaInvalida = "esto-no-es-una-fecha"

        // 1. Creamos un Dia falso con la fecha inválida
        val diaFalsoConFechaInvalida = mockk<Dia>()
        every { diaFalsoConFechaInvalida.fecha } returns fechaInvalida

        // 2. Mockeamos getUltimaFecha para que devuelva este Dia
        coEvery { homeRepository.getUltimaFecha() } returns diaFalsoConFechaInvalida

        // WHEN
        val resultFlow = useCaseGetLastMonthData()

        // THEN
        resultFlow.test {
            // El try-catch dentro del caso de uso debe capturar el error y emitir null
            Assert.assertNull(awaitItem())
            awaitComplete()
        }
    }
}


