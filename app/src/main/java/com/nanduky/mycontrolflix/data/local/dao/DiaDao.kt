package com.nanduky.mycontrolflix.data.local.dao

import androidx.room.Dao
import androidx.room.Upsert
import com.nanduky.mycontrolflix.data.local.model.DiaEntity

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DiaDao.kt
 * Fecha de creación: 02/11/2025 a las 12:52
 *
 */

/**
 * Data Access Object (DAO) para la entidad DiaEntity.
 *
 * Proporciona los métodos que el resto de la app utilizará para interactuar
 * con la tabla 'tabla_mensual' en la base de datos.
 *
 * Este contrato es implementado automáticamente por Room para realizar
 * las operaciones de base de datos de forma segura y eficiente.
 */

@Dao
interface  DiaDao {
    @Upsert
    suspend fun upsertDia (dia: DiaEntity)
}