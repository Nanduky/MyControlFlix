package com.nanduky.mycontrolflix.domain.usecase

import com.nanduky.mycontrolflix.data.datastore.UserPreferencesRepository
import com.nanduky.mycontrolflix.domain.model.BackupModel
import com.nanduky.mycontrolflix.domain.model.toJsonString
import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseExportBackup.kt
 * Fecha de creación: 25/12/2026 a las 11:30
 * Fecha de revisión: 25/12/2026
 *
 * Caso de uso para recopilar todas las jornadas y generar el texto JSON de la copia de seguridad.
 */

/**
 * Un comentario explicando para que es esto.
 *
 */
class UseCaseExportBackup
    @Inject
    constructor(
        private val homeRepository: HomeRepository,
        private val userPreferencesRepository: UserPreferencesRepository,
    ) {
        suspend operator fun invoke(): String {
            val allDias = homeRepository.getAllDias()
            val userName = userPreferencesRepository.userName.first()
            val nowStr =
                LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern(
                        "dd/MM/yyyy HH:mm:ss",
                        Locale.forLanguageTag("es-ES"),
                    ),
                )
            val backup = BackupModel(createdAt = nowStr, userName = userName, dias = allDias)
            return backup.toJsonString()
        }
    }
