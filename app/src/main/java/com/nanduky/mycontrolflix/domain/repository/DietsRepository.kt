package com.nanduky.mycontrolflix.domain.repository

import com.nanduky.mycontrolflix.data.local.model.DietEntity
import kotlinx.coroutines.flow.Flow


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietRepository.kt
 * Fecha de creación: 25/09/2025 a las 19:32
 *
 * Revisado
 */

interface DietsRepository {

    fun getAvailableYears(): Flow<List<Int>>

    fun getDietsByYear(year: Int): Flow<List<DietEntity>>

    suspend fun getPrice(anio: Int, ambito: String, tipoDieta: String, esAdr: Boolean): Double?
}




