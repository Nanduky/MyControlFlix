package com.nanduky.mycontrolflix.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: BackupModelTest.kt
 * Fecha de creación: 25/12/2026 a las 8:56
 * Fecha de revisión: 25/12/2026
 *
 * Test unitario para verificar la serialización JSON de BackupModel.
 */

@RunWith(RobolectricTestRunner::class)
class BackupModelTest {
    @Test
    fun backupModel_toJsonAndBack_returnsOriginalObject() {
        val originalDia =
            Dia(
                fecha = "25/12/2026",
                diaSemana = "Viernes",
                horaInicio = "08:00",
                horaFinal = "16:00",
                totalMinutos = 460,
            )
        val originalBackup =
            BackupModel(
                backupVersion = 1,
                createdAt = "25/12/2026 10:00:00",
                userName = "Fernando Piñón",
                dias = listOf(originalDia),
            )

        val jsonString = originalBackup.toJsonString()
        val restoredBackup = jsonString.toBackupModel()

        assertEquals(originalBackup, restoredBackup)
    }
}
