package com.nanduky.mycontrolflix.domain.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: BackupModel.kt
 * Fecha de creación: 25/12/2026 a las 8:03
 * Fecha de revisión: 25/12/2026
 *
 */

@Serializable
data class BackupModel(
    val backupVersion: Int = 1,
    val createdAt: String,
    val userName: String,
    val dias: List<Dia> = emptyList(),
)

private val backupJson =
    Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

fun BackupModel.toJsonString(): String = backupJson.encodeToString(this)

fun String.toBackupModel(): BackupModel = backupJson.decodeFromString(this)
