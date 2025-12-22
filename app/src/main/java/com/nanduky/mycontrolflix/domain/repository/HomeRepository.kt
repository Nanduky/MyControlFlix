package com.nanduky.mycontrolflix.domain.repository

import com.nanduky.mycontrolflix.data.local.model.DiaEntity
import kotlinx.coroutines.flow.Flow

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: HomeRepository.kt
 * Fecha de creación: 02/11/2025 a las 16:08
 *
 */

/**
 * Interfaz que define las operaciones de datos para la capa de dominio.
 * Actúa como un contrato que la capa de datos (repositorio) debe implementar,
 * ocultando los detalles de la fuente de datos (Room, API, etc.).
 */
interface HomeRepository {
    /** @param dia La entidad del día a guardar. */
    suspend fun saveDay(dia: DiaEntity)

    /** Recupera la fecha más reciente de la base de datos. */
    suspend fun getUltimaFecha(): DiaEntity?


    /** Recupera todos los días del último mes del último año de la base de datos. */
    fun getDiasDelMes(mes: Int, anio: Int): Flow<List<DiaEntity>>

    /** Obtiene un único día basado en su fecha para comprobar si un registro ya existe. */
    suspend fun getDiaByFecha(fecha: String): DiaEntity?

    /** Borra días de la base de datos basándose en una lista de fechas. */
    suspend fun deleteDaysByDates(fechas: List<String>)

    /** Resetea los datos de una lista de días. */
    suspend fun resetDaysByDates(fechas: List<String>)


    // Aquí, en el futuro, añadiremos más funciones, como:
    // suspend fun getDiaByFecha(fecha: String): DiaEntity? // para obtener el total de día que tiene el mes
    // suspend fun getDiasDelMes(mes: Int, anio: Int): List<DiaEntity> //  para obtener el nombre del día de la semana
}


