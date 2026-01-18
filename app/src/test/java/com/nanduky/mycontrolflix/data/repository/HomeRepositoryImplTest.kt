package com.nanduky.mycontrolflix.data.repository

import com.google.common.truth.Truth.assertThat
import com.nanduky.mycontrolflix.data.local.dao.FakeDiaDao
import com.nanduky.mycontrolflix.data.local.model.DiaEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: HomeRepositoryImplTest.kt
 * Fecha de creación: 16/01/2026 a las 19:15
 *
 */

class HomeRepositoryImplTest {

    // --- 1. PREPARAR (Arrange) ---
    private lateinit var fakeDiaDao: FakeDiaDao
    private lateinit var repository: HomeRepositoryImpl

    @Before
    fun setUp() {
        // Creamos una instancia falsa del DAO y del repositorio para cada test.
        // Esto asegura que las tests no interfieren entre sí.
        fakeDiaDao = FakeDiaDao()
        repository = HomeRepositoryImpl(fakeDiaDao)
    }

    // --- 2. ACTUAR (Act) y 3. VERIFICAR (Assert) ---
    @Test
    fun `saveDay, cuando el dia no existe, lo inserta`() = runTest {
        // Arrange
        val dia = DiaEntity(fecha = "16/01/2026")

        // Act
        repository.saveDay(dia)

        // Asser
        val diaGuardado = repository.getDiaByFecha("16/01/2026")
        assertThat(diaGuardado).isEqualTo(dia)
    }

    @Test
    fun `getUltimaFecha, cuando hay datos, devuelve la ultima fecha con minutos`() = runTest {
        // Arrange: Pre-poblamos la base de datos falsa
        val dia1 = DiaEntity(fecha = "14/01/2026", totalMinutos = 100)
        val dia2 = DiaEntity(fecha = "16/01/2026", totalMinutos = 100) // La última fecha
        val dia3 = DiaEntity(fecha = "18/01/2026", totalMinutos = 0) // Esta no debe contar
        repository.saveDay(dia1)
        repository.saveDay(dia2)
        repository.saveDay(dia3)

        // Act
        val ultimaFecha = repository.getUltimaFecha()

        // Assert
        assertThat(ultimaFecha).isEqualTo(dia2) }

    @Test
    fun `getDiasDelMes, devuelve solo los dias del mes y anio correctos`() = runTest {
        // Arrange
        val diaEnero1 = DiaEntity(fecha = "15/01/2026")
        val diaEnero2 = DiaEntity(fecha = "20/01/2026")
        val diaFebrero = DiaEntity(fecha = "01/02/2026")
        repository.saveDay(diaEnero1)
        repository.saveDay(diaEnero2)
        repository.saveDay(diaFebrero)

        // Act
        val diasDeEnero = repository.getDiasDelMes(mes = 1, anio = 2026).first()

        // Assert
        assertThat(diasDeEnero).hasSize(2)
        assertThat(diasDeEnero).containsExactly(diaEnero1, diaEnero2)
    }

    @Test
    fun `getDiaByFecha, cuando el dia existe, lo devuelve`() = runTest {
        // Arrange
        val dia = DiaEntity(fecha = "25/12/2026", diaSemana = "Navidad")
        repository.saveDay(dia)

        // Act
        val diaEncontrado = repository.getDiaByFecha("25/12/2026")

        // Assert
        assertThat(diaEncontrado).isEqualTo(dia)
    }
    @Test
    fun `getDiaByFecha, cuando el dia NO existe, devuelve null`() = runTest {
        // Act
        val diaEncontrado = repository.getDiaByFecha("31/02/2026") // Fecha que no existe

        // Assert
        assertThat(diaEncontrado).isNull()
    }

    @Test
    fun `deleteDaysByDates, borra los dias correctos`() = runTest {
        // Arrange
        val dia1 = DiaEntity(fecha = "01/03/2026")
        val dia2 = DiaEntity(fecha = "02/03/2026")
        val dia3 = DiaEntity(fecha = "03/03/2026")
        repository.saveDay(dia1)
        repository.saveDay(dia2)
        repository.saveDay(dia3)

        // Act
        repository.deleteDaysByDates(listOf("01/03/2026", "03/03/2026"))

        // Assert
        assertThat(repository.getDiaByFecha("01/03/2026")).isNull()
        assertThat(repository.getDiaByFecha("02/03/2026")).isNotNull() // Este debe seguir existiendo
        assertThat(repository.getDiaByFecha("03/03/2026")).isNull()
    }

    @Test
    fun `resetDaysByDates, resetea los campos de los dias correctos`() = runTest {
        // Arrange: Creamos un día con valores, incluyendo esAdr = true
        val diaAResetear = DiaEntity(
            fecha = "10/04/2026",
            totalMinutos = 500,
            comida = 10.0,
            esAdr = true // <-- Le ponemos un valor para comprobar que se resetea
        )
        val diaAConservar = DiaEntity(fecha = "11/04/2026", totalMinutos = 300, esAdr = true)
        repository.saveDay(diaAResetear)
        repository.saveDay(diaAConservar)

        // Act
        repository.resetDaysByDates(listOf("10/04/2026"))

        // Assert: Verificamos que el día se ha reseteado
        val diaReseteado = repository.getDiaByFecha("10/04/2026")
        assertThat(diaReseteado).isNotNull()
        assertThat(diaReseteado?.totalMinutos).isEqualTo(0)
        assertThat(diaReseteado?.comida).isEqualTo(0.0)
        assertThat(diaReseteado?.esAdr).isFalse() // <-- Y VERIFICAMOS QUE SE HA PUESTO A FALSE

        // Assert: Verificamos que el otro día NO ha cambiado
        val diaConservado = repository.getDiaByFecha("11/04/2026")
        assertThat(diaConservado?.totalMinutos).isEqualTo(300)
        assertThat(diaConservado?.esAdr).isTrue() // <-- Y ESTE SIGUE A TRUE
    }
}



