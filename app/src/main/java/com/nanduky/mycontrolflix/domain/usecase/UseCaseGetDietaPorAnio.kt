package com.nanduky.mycontrolflix.domain.usecase

import com.nanduky.mycontrolflix.data.mapper.getPreciosDietas
import com.nanduky.mycontrolflix.domain.model.DietasPorAnio

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseGetDietaPorAnio.kt
 * Fecha de creación: 27/09/2025 a las 20:26
 *
 */

interface UseCaseGetDietaPorAnio {
    suspend operator fun invoke(anio: Int): DietasPorAnio?
}

class UseCaseGetDietaPorAnioImpl(): UseCaseGetDietaPorAnio {
    override suspend operator fun invoke(anio: Int): DietasPorAnio? {
        val todasLasDietas = getPreciosDietas()
        return todasLasDietas.find { it.anio == anio }
            ?: todasLasDietas.lastOrNull()
    }
}