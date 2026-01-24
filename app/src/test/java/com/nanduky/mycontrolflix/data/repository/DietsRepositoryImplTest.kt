package com.nanduky.mycontrolflix.data.repository

import com.nanduky.mycontrolflix.data.local.dao.FakeDietDao
import com.google.common.truth.Truth.assertThat
import com.nanduky.mycontrolflix.data.local.model.DietEntity
import com.nanduky.mycontrolflix.domain.repository.DietsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietsRepositoryImplTest.kt
 * Fecha de creación: 12/01/2026 a las 20:03
 *
 */

/**
 * Tests unitarios para DietsRepositoryImpl.
 * Usamos un FakeDietDao para probar el repositorio de forma aislada.
 */
class DietsRepositoryImplTest {

    // --- 1. PREPARAR (Arrange) ---
    private lateinit var fakeDietDao: FakeDietDao
    private lateinit var repository: DietsRepositoryImpl

    // Esto se ejecuta antes de cada test.
    @Before
    fun setUp() {
        // Creamos una instancia falsa del DAO y del repositorio para cada test.
        // Esto asegura que las tests no interfieren entre sí.
        fakeDietDao = FakeDietDao()
        repository = DietsRepositoryImpl(fakeDietDao)
    }

    // --- 2. ACTUAR (Act) y 3. VERIFICAR (Assert) ---
    @Test
    fun `getAvailableYears, cuando hay datos, devuelve anios ordenados y sin duplicados`() = runTest {
        // Preparar el DAO falso
        val dietasDePrueba = listOf(
            DietEntity(anio = 2025, precio = 10.0, esAdr = false, ambito = "A", tipoDieta = "B", nombreDescriptivo = "C", ordenEnGrupo = 1 ),
            DietEntity(anio = 2026, precio = 10.0, esAdr = false, ambito = "A", tipoDieta = "B", nombreDescriptivo = "C", ordenEnGrupo = 1 ),
            DietEntity(anio = 2025, precio = 10.0, esAdr = false, ambito = "A", tipoDieta = "B", nombreDescriptivo = "C", ordenEnGrupo = 1)
        )
        fakeDietDao.upsertAll(dietasDePrueba)

        // LLamar al méto.do del repositorio que queremos probar
        val years = repository.getAvailableYears().first()

        // Verificar el resultado
        assertThat(years).isEqualTo(listOf(2026, 2025))
        assertThat(years).hasSize(2)
    }

    @Test
    fun `getPrice, cuando la dieta existe, devuelve el precio correcto`()= runTest {
        // Arrange
        val dietaBuscada = DietEntity(anio = 2026, ambito = "TIR", tipoDieta = "CENA", esAdr = true, precio = 99.99, nombreDescriptivo = "tirCen", ordenEnGrupo = 1)
        fakeDietDao.upsertDiet(dietaBuscada)

        // Act.
        val query = DietsRepository.DietPriceQuery(anio = 2026, ambito = "TIR", tipoDieta = "CENA", esAdr = true)
        val precio = repository.getPrice(query)

        // Assert
        assertThat(precio).isEqualTo(99.99)
    }

    @Test
    fun `getPrice, cuando la dieta NO existe, devuelve null`() = runTest {
        // Act
        val query = DietsRepository.DietPriceQuery(anio = 2099, ambito = "LUNA", tipoDieta = "QUESO", esAdr = false)
        val precio = repository.getPrice(query)

        // Assert
        assertThat(precio).isNull()
    }
}



