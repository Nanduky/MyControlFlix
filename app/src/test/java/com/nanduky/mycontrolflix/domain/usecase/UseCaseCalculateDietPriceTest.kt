package com.nanduky.mycontrolflix.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.nanduky.mycontrolflix.domain.repository.DietsRepository
import com.nanduky.mycontrolflix.domain.repository.DietsRepository.DietPriceQuery
import io.mockk.coEvery
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.junit4.MockKRule
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseCalculateDietPriceTest.kt
 * Fecha de creación: 25/01/2026 a las 9:55
 *
 */

class UseCaseCalculateDietPriceTest {

    @get:Rule
    val mockkRule = MockKRule(this)

    @RelaxedMockK
    private lateinit var mockRepository: DietsRepository

    private lateinit var useCase: UseCaseCalculateDietPrice


    @Before
    fun setUp() {
        useCase = UseCaseCalculateDietPrice(mockRepository)
    }


    @Test
    fun `cuando se invoca con valores validos, devuelve el precio correspondiente`() = runTest {
        // Arrange (Preparar el comportamiento del mock)
        val expectedPrice = 150.0
        // Creamos el objeto query exacto que el useCase va a construir y pasar al repositorio
        val query = DietPriceQuery(
            anio = 2024,
            ambito = "ADR",
            tipoDieta = "COMIDA",
            esAdr = false
        )

        // Le decimos al mock que cuando reciba EXACTAMENTE este objeto query, devuelva el precio
        coEvery { mockRepository.getPrice(query) } returns expectedPrice

        // Act (Actuar)
        val actualPrice = useCase(
            anio = query.anio,
            ambito = query.ambito,
            tipoDieta = query.tipoDieta,
            esAdr = query.esAdr
        )

        // Assert (Verificar)
        assertThat(actualPrice).isNotNull()
        assertThat(actualPrice).isEqualTo(expectedPrice)
    }

    @Test
    fun `cuando el repositorio no encuentra un precio, devuelve null`() = runTest {
        // Arrange
        val query = DietPriceQuery(
            anio = 2025,
            ambito = "Peninsula",
            tipoDieta = "CENA",
            esAdr = true
        )

        // Le decimos al mock que para esta combinación específica, devuelva null
        coEvery { mockRepository.getPrice(query) } returns null

        // Act
        val actualPrice = useCase(
            anio = query.anio,
            ambito = query.ambito,
            tipoDieta = query.tipoDieta,
            esAdr = query.esAdr
        )

        // Assert
        assertThat(actualPrice).isNull()
    }

}