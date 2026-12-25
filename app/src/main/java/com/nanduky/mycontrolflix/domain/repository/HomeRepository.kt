package com.nanduky.mycontrolflix.domain.repository

import com.nanduky.mycontrolflix.domain.model.Dia
import kotlinx.coroutines.flow.Flow

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: HomeRepository.kt
 * Fecha de creación: 02/11/2025 a las 16:08
 * Fecha de revisión: 25/12/2026
 *
 */

/**
 * Interfaz que define las operaciones de datos para la capa de dominio.
 */
interface HomeRepository {
    /** @param dia El día (modelo de dominio) a guardar. */
    suspend fun saveDay(dia: Dia)

    /** Recupera la fecha más reciente de la base de datos. */
    suspend fun getUltimaFecha(): Dia?

    /** Recupera todos los días de un mes y año específicos. */
    fun getDiasDelMes(
        mes: Int,
        anio: Int,
    ): Flow<List<Dia>>

    /** Obtiene un único día basado en su fecha para comprobar si un registro ya existe. */
    suspend fun getDiaByFecha(fecha: String): Dia?

    /** Borra días de la base de datos basándose en una lista de fechas. */
    suspend fun deleteDaysByDates(fechas: List<String>)

    /** Resetea los datos de una lista de días. */
    suspend fun resetDaysByDates(fechas: List<String>)

    /** Recupera los años distintos con días trabajados registrados. */
    fun getAniosConDiasGuardados(): Flow<List<Int>>

    /** Devuelve un mapa (mes 1..12 -> días trabajados) para un año concreto. */
    fun getDiasTrabajadosPorMes(anio: Int): Flow<Map<Int, Int>>

    /** Obtiene todos los días registrados en la base de datos para copias de seguridad. */
    suspend fun getAllDias(): List<Dia>
}
