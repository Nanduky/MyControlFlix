package com.nanduky.mycontrolflix.domain.usecase

import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseResetDaysTest.kt
 * Fecha de creación: 28/01/2026 a las 20:03
 *
 */

class UseCaseResetDaysTest {

    private lateinit var useCaseResetDays: UseCaseResetDays
    private lateinit var mockHomeRepository: HomeRepository

    @Before
    fun setUp() {
        mockHomeRepository = mockk(relaxed = true)
        useCaseResetDays = UseCaseResetDays(mockHomeRepository)

    }

    @Test
    fun `invoke con lista empty no llama resetDaysByDates`() = runBlocking {
        // GIVEN (Dado que...)
        val fechasEmpty = emptyList<String>()

        // WHEN (Cuando...)
        // Invocamos el caso de uso con la lista vacía
        useCaseResetDays(fechasEmpty)

        // THEN (Entonces...)
        // Verificamos que el méto.do resetDaysByDates NUNCA fue llamado.
        coVerify(exactly = 0) { mockHomeRepository.resetDaysByDates(any()) }
    }

    @Test
    fun `invoke con lista con datos si llama resetDaysByDates`() = runBlocking {
        // GIVEN (Dado que...)
        val fechasConDatos = listOf("28/01/2026", "29/01/2026")

        // Preparamos al mock: Le decimos que cuando se llame a resetDaysByDates, no haga nada.
        coEvery { mockHomeRepository.resetDaysByDates(any()) } just runs

        // WHEN (Cuando...)
        // Invocamos el caso de uso con la lista de fechas
        useCaseResetDays(fechasConDatos)

        // THEN (Entonces...)
        // Verificamos que el méto.do resetDaysByDates fue llamado EXACTAMENTE UNA VEZ
        // y que fue llamado con la lista correcta.
        coVerify(exactly = 1) { mockHomeRepository.resetDaysByDates(fechasConDatos) }
    }
}



