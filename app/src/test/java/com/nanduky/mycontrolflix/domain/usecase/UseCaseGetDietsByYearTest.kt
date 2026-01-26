package com.nanduky.mycontrolflix.domain.usecase

import app.cash.turbine.test
import com.nanduky.mycontrolflix.domain.model.Diet
import com.nanduky.mycontrolflix.domain.repository.DietsRepository
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseGetDietsByYearTest.kt
 * Fecha de creación: 26/01/2026 a las 13:35
 *
 */

class UseCaseGetDietsByYearTest {

 @RelaxedMockK
 private lateinit var mockRepository: DietsRepository

 private lateinit var useCase: UseCaseGetDietsByYear

 @Before
 fun setUp() {
  MockKAnnotations.init(this)
  useCase = UseCaseGetDietsByYear(mockRepository)
 }

 @Test
 fun `cuando se invoca el caso de uso con un anio, debe llamar al repositorio con ese mismo anio`() = runTest {
  // Given
  val testYear = 2025

  // When
  // Usamos .test para consumir el Flow y evitar el warning "Flow is not used"
  useCase(testYear).test {
   // Cancelamos inmediatamente porque solo nos interesa la llamada, no los datos.
   cancelAndIgnoreRemainingEvents()
  }

  // Then
  verify(exactly = 1) { mockRepository.getDietsByYear(testYear) }
 }

 @Test
 fun `debe devolver el flow de dietas que ofrece el repositorio para un anio especifico`() = runTest {
  // Given
  val testYear = 2025
  // CORRECCIÓN: Usamos la estructura real del modelo Diet que me has proporcionado.
  val expectedDiets = listOf(
   Diet(
    id = 1,
    anio = testYear,
    ambito = "NACIONAL",
    tipoDieta = "COMIDA",
    esAdr = false,
    precio = 15.50,
    nombreDescriptivo = "Nacional Comida",
    ordenEnGrupo = 1
   ),
   Diet(
    id = 2,
    anio = testYear,
    ambito = "INTERNACIONAL",
    tipoDieta = "CENA",
    esAdr = true,
    precio = 25.0,
    nombreDescriptivo = "Internacional Cena ADR",
    ordenEnGrupo = 2
   )
  )
  val flowDeDietas = flowOf(expectedDiets)
  every { mockRepository.getDietsByYear(testYear) } returns flowDeDietas

  // When
  val resultadoFlow = useCase(testYear)

  // Then
  resultadoFlow.test {
   val listaEmitida = awaitItem()
   assertEquals(expectedDiets, listaEmitida)
   awaitComplete()
  }
 }
}