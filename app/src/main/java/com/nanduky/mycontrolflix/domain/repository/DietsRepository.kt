package com.nanduky.mycontrolflix.domain.repository

import com.nanduky.mycontrolflix.domain.model.Diet
import kotlinx.coroutines.flow.Flow


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietRepository.kt
 * Fecha de creación: 25/09/2025 a las 19:32
 *
 */

/**
 * Contrato para obtener datos relacionados con las dietas.
 */
interface DietsRepository {

    /** Devuelve los años con dietas disponibles. */
    fun getAvailableYears(): Flow<List<Int>>

    /** Devuelve todas las dietas de un año concreto. */
    fun getDietsByYear(year: Int): Flow<List<Diet>>

    /** Busca el precio de una dieta específica. */
    suspend fun getPrice(anio: Int, ambito: String, tipoDieta: String, esAdr: Boolean): Double?
}




