package com.nanduky.mycontrolflix.domain.usecase

import com.nanduky.mycontrolflix.domain.model.DietasPorAnio

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseGetDietaPorAnio.kt
 * Fecha de creación: 27/09/2025 a las 20:26
 *
 * Revisado
 */

interface UseCaseGetDietaPorAnio {
    suspend operator fun invoke(anio: Int): DietasPorAnio?
}

