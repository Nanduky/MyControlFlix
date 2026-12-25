package com.nanduky.mycontrolflix.domain.usecase

import com.nanduky.mycontrolflix.data.datastore.UserPreferencesRepository
import com.nanduky.mycontrolflix.domain.model.BackupModel
import com.nanduky.mycontrolflix.domain.model.toBackupModel
import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseImportBackup.kt
 * Fecha de creación: 25/12/2026 a las 15:48
 * Fecha de revisión: 25/12/2026
 *
 * Caso de uso para recibir una cadena JSON de copia de seguridad
 * e importar/restaurar sus jornadas en la base de datos Room.
 *
 */

class UseCaseImportBackup
    @Inject
    constructor(
        private val homeRepository: HomeRepository,
        private val userPreferencesRepository: UserPreferencesRepository,
    ) {
        suspend operator fun invoke(jsonString: String): BackupModel {
            val backupModel = jsonString.toBackupModel()
            backupModel.dias.forEach { dia ->
                homeRepository.saveDay(dia)
            }
            if (backupModel.userName.isNotBlank()) {
                userPreferencesRepository.saveUserName(backupModel.userName)
            }
            return backupModel
        }
    }
