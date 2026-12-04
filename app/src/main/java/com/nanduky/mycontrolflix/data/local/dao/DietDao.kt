package com.nanduky.mycontrolflix.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.nanduky.mycontrolflix.data.local.model.DietEntity
import kotlinx.coroutines.flow.Flow

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietDao.kt
 * Fecha de creación: 02/11/2025 a las 22:10
 * Fecha de revisión: 04/12/2026
 *
 */

/**
 * Data Access Object (DAO) para la entidad DietEntity.
 *
 * Proporciona los métodos para gestionar la tabla de precios de dietas ('tabla_precios_dietas').
 * Permite insertar, leer y buscar precios de dietas por diferentes criterios.
 */
@Dao
interface DietDao {
    /** Inserta o actualiza una dieta en la base de datos.*/
    @Upsert
    suspend fun upsertDiet(diet: DietEntity)

    /** Recupera todos los años disponibles en la base de datos. */
    @Query("SELECT DISTINCT anio FROM tabla_precios_dietas ORDER BY anio DESC")
    fun getAvailableYears(): Flow<List<Int>>

    /** Recupera el precio de una dieta específica. */
    @Query(
        "SELECT precio FROM tabla_precios_dietas WHERE anio = :anio " +
            "AND ambito = :ambito AND tipo_dieta = :tipoDieta AND es_adr = :esAdr",
    )
    suspend fun getPrice(
        anio: Int,
        ambito: String,
        tipoDieta: String,
        esAdr: Boolean,
    ): Double?

    /** Recupera todas las dietas de un año específico. */
    @Query("SELECT * FROM tabla_precios_dietas WHERE anio = :year")
    fun getDietsByYear(year: Int): Flow<List<DietEntity>>

    /** Inserta o actualiza una lista de dietas en la base de datos. */
    @Upsert
    suspend fun upsertAll(diets: List<DietEntity>)

    /** Elimina todos los registros de precios de dietas para resincronizarlos. */
    @Query("DELETE FROM tabla_precios_dietas")
    suspend fun deleteAll()

    /** Resincroniza las dietas de forma atómica dentro de una transacción. */
    @Transaction
    suspend fun resyncDiets(diets: List<DietEntity>) {
        deleteAll()
        upsertAll(diets)
    }
}

