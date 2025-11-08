package com.nanduky.mycontrolflix.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.nanduky.mycontrolflix.data.local.model.DietEntity
import kotlinx.coroutines.flow.Flow

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietDao.kt
 * Fecha de creación: 02/11/2025 a las 22:10
 *
 */

/**
 * Data Access Object (DAO) para la entidad DietEntity.
 *
 */






@Dao
interface DietDao {
    @Upsert
    suspend fun upsertDiet (diet: DietEntity)

    @Query("SELECT DISTINCT anio FROM tabla_precios_dietas ORDER BY anio DESC")
     fun getAvailableYears(): Flow<List<Int>>

    @Query("SELECT precio FROM tabla_precios_dietas WHERE anio = :anio " +
            "AND ambito = :ambito AND tipo_dieta = :tipoDieta AND es_adr = :esAdr")
    suspend fun getPrice(anio: Int, ambito: String, tipoDieta: String, esAdr: Boolean): Double?

    @Query("SELECT * FROM tabla_precios_dietas WHERE anio = :year")
    fun getDietsByYear(year: Int): Flow<List<DietEntity>>

    @Upsert
    suspend fun upsertAll(diets: List<DietEntity>)

}

