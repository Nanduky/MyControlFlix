package com.nanduky.mycontrolflix.domain.repository

import com.nanduky.mycontrolflix.domain.model.DietasPorAnio

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietasRepository.kt
 * Fecha de creación: 27/09/2025 a las 21:18
 *
 * Revisado
 */

interface DietasRepository {
    suspend fun getPreciosDietas(anio : Int): DietasPorAnio?

}

