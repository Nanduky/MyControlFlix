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

    /** Devuelve el precio de una dieta específica. */
    suspend fun getPrice(query: DietPriceQuery): Double?

    /** Representa una consulta de precio de dieta. */
    data class DietPriceQuery(
        val anio: Int,
        val ambito: String,
        val tipoDieta: String,
        val esAdr: Boolean
    )
}




