package com.nanduky.mycontrolflix.domain.usecase


import com.nanduky.mycontrolflix.domain.repository.DietsRepository
import io.mockk.every
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.junit4.MockKRule
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseGetAniosDisponiblesImplTest.kt
 * Fecha de creación: 26/01/2026 a las 13:11
 *
 */

class UseCaseGetAniosDisponiblesImplTest {

    @get:Rule
    val mockkRule = MockKRule(this)

    @RelaxedMockK
    private lateinit var mockRepository: DietsRepository

    private lateinit var useCase: UseCaseGetAniosDisponibles


    @Before
    fun setUp() {
        useCase = UseCaseGetAniosDisponiblesImpl(mockRepository)
    }

    @Test
    fun `cuando se invoca el caso de uso, debe llamar al repositorio para obtener los anios`()  {
        // When
        useCase() // Flow is constructed but not used

        // Then
        verify(exactly = 1) { mockRepository.getAvailableYears() } // Flow is constructed but not used
    }

    @Test
    fun `debe devolver el flow de anios que ofrece el repositorio`() = runTest {
        // Given
        val expectedYears = listOf(2025, 2024, 2023)
        val flowDeAnios = flowOf(expectedYears)
        every { mockRepository.getAvailableYears() } returns flowDeAnios

        // When
        val resultado = useCase()

        // Then
        Assert.assertEquals(flowDeAnios, resultado)
        Assert.assertEquals(expectedYears, resultado.first())
    }


}