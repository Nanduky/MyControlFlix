package com.nanduky.mycontrolflix.domain.usecase

import com.nanduky.mycontrolflix.data.datastore.UserPreferencesRepository
import com.nanduky.mycontrolflix.domain.model.BackupModel
import com.nanduky.mycontrolflix.domain.model.Dia
import com.nanduky.mycontrolflix.domain.model.toJsonString
import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseImportBackupTest.kt
 * Fecha de creación: 25/12/2026 a las 16:02
 * Fecha de revisión: 25/12/2026
 *
 * Test unitario para verificar la lógica de UseCaseImportBackup.
 *
 */

@RunWith(RobolectricTestRunner::class)
class UseCaseImportBackupTest {
    private val homeRepository: HomeRepository = mockk(relaxed = true)
    private val userPreferencesRepository: UserPreferencesRepository = mockk(relaxed = true)
    private lateinit var useCaseImportBackup: UseCaseImportBackup

    @Before
    fun setUp() {
        useCaseImportBackup = UseCaseImportBackup(homeRepository, userPreferencesRepository)
    }

    @Test
    fun invoke_recibeJsonValido_guardaCadaDiaEnRepositorio() =
        runTest {
            val dia1 = Dia(fecha = "24/12/2026", diaSemana = "Jueves", totalMinutos = 480)
            val dia2 = Dia(fecha = "25/12/2026", diaSemana = "Viernes", totalMinutos = 480)
            val backupSample =
                BackupModel(
                    createdAt = "25/12/2026 12:00:00",
                    userName = "Fernando Piñón",
                    dias = listOf(dia1, dia2),
                )
            val jsonString = backupSample.toJsonString()

            val restoredBackup = useCaseImportBackup(jsonString)

            coVerify(exactly = 1) { homeRepository.saveDay(dia1) }
            coVerify(exactly = 1) { homeRepository.saveDay(dia2) }
            coVerify(exactly = 1) { userPreferencesRepository.saveUserName("Fernando Piñón") }
            assertEquals(2, restoredBackup.dias.size)
            assertEquals("Fernando Piñón", restoredBackup.userName)
        }
}
