package com.nanduky.mycontrolflix.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.nanduky.mycontrolflix.data.local.model.DiaEntity
import kotlinx.coroutines.flow.Flow

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DiaDao.kt
 * Fecha de creación: 02/11/2025 a las 12:52
 * Fecha de revisión: 26/12/2026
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
interface DiaDao {
    /** Inserta o actualiza un día en la base de datos. (28/10/2025) */
    @Upsert
    suspend fun upsertDia(dia: DiaEntity)

    /** Busca la fecha más reciente de la DB con actividad registrada (minutos trabajados o actividad) */
    @Query(
        "SELECT * FROM tabla_mensual " +
            "WHERE total_minutos > 0 OR tipo_actividad != '' ORDER BY SUBSTR(fecha, 7, 4) " +
            "DESC, SUBSTR(fecha, 4, 2) DESC, SUBSTR(fecha, 1, 2) DESC LIMIT 1",
    )
    suspend fun getUltimaFecha(): DiaEntity?

    /** Obtiene todos los días de un mes y año específicos. */
    @Query("SELECT * FROM tabla_mensual WHERE fecha LIKE '%/' || printf('%02d', :month) || '/' || :year")
    fun getDiasDelMes(
        month: Int,
        year: Int,
    ): Flow<List<DiaEntity>>

    /** Comprueba si un día existe en la base de datos. */
    @Query("SELECT * FROM tabla_mensual WHERE fecha = :fecha LIMIT 1")
    suspend fun getDiaByFecha(fecha: String): DiaEntity?

    /**
     * Borra días de la base de datos basándose en una lista de fechas.
     * @param fechas La lista de fechas (PKs) a borrar.
     */
    @Query("DELETE FROM tabla_mensual WHERE fecha IN (:fechas)")
    suspend fun deleteDiasByFechas(fechas: List<String>)

    /**
     * Resetea los datos de una lista de días a sus valores por defecto,
     * manteniendo la fecha y el día de la semana.
     */
    @Query(
        """
        UPDATE tabla_mensual
        SET
        es_adr = 0,
        hora_inicio = '',
        hora_final = '',
        total_minutos = 0,
        total_dietas = 0.0,
        desayuno = 0.0,
        comida = 0.0,
        cena = 0.0,
        dormir = 0.0,
        extras = 0.0,
        tipo_actividad = '',
        descripcion_actividad = ''
        WHERE fecha IN (:fechas)
    """,
    )
    suspend fun resetDiasByFechas(fechas: List<String>)

    /** Recupera los años distintos con días registrados, ordenados del más reciente al más antiguo. */
    @Query(
        "SELECT DISTINCT CAST(SUBSTR(fecha, 7, 4) AS INTEGER) FROM tabla_mensual " +
            "WHERE total_minutos > 0 OR tipo_actividad != '' ORDER BY SUBSTR(fecha, 7, 4) DESC",
    )
    fun getAniosConDiasGuardados(): Flow<List<Int>>

    /** Devuelve el número de días registrados por cada mes de un año. */
    @Query(
        "SELECT CAST(SUBSTR(fecha, 4, 2) AS INTEGER) AS mes, COUNT(*) AS diasTrabajados " +
            "FROM tabla_mensual " +
            "WHERE SUBSTR(fecha, 7, 4) = CAST(:anio AS TEXT) AND (total_minutos > 0 OR tipo_actividad != '') " +
            "AND tipo_actividad != 'BAJA' " +
            "GROUP BY mes",
    )
    fun getDiasTrabajadosPorMes(anio: Int): Flow<List<MesDiasCount>>

    /** Obtiene todos los días registrados en la base de datos. */
    @Query("SELECT * FROM tabla_mensual")
    suspend fun getAllDias(): List<DiaEntity>
}

data class MesDiasCount(
    val mes: Int,
    val diasTrabajados: Int,
)
