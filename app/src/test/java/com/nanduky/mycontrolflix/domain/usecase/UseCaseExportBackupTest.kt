package com.nanduky.mycontrolflix.domain.usecase

import com.nanduky.mycontrolflix.data.datastore.UserPreferencesRepository
import com.nanduky.mycontrolflix.domain.model.Dia
import com.nanduky.mycontrolflix.domain.model.toBackupModel
import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseExportBackupTest.kt
 * Fecha de creación: 25/12/2026 a las 13:34
 * Fecha de revisión: 25/12/2026
 *
 * Test unitario para verificar la lógica de UseCaseExportBackup.
 *
 */

@RunWith(RobolectricTestRunner::class)
class UseCaseExportBackupTest {
    private val homeRepository: HomeRepository = mockk()
    private val userPreferencesRepository: UserPreferencesRepository = mockk()
    private lateinit var useCaseExportBackup: UseCaseExportBackup

    @Before
    fun setUp() {
        useCaseExportBackup = UseCaseExportBackup(homeRepository, userPreferencesRepository)
    }

    @Test
    fun invoke_leeRepositorioYDataStore_devuelveJsonCorrecto() =
        runTest {
            val sampleDias =
                listOf(
                    Dia(fecha = "25/12/2026", diaSemana = "Viernes", totalMinutos = 480),
                )
            coEvery { homeRepository.getAllDias() } returns sampleDias
            coEvery { userPreferencesRepository.userName } returns flowOf("Fernando Piñón")

            val jsonResult = useCaseExportBackup()
            val backupRestaurado = jsonResult.toBackupModel()

            assertEquals("Fernando Piñón", backupRestaurado.userName)
            assertEquals(1, backupRestaurado.dias.size)
            assertEquals("25/12/2026", backupRestaurado.dias.first().fecha)
        }
}
