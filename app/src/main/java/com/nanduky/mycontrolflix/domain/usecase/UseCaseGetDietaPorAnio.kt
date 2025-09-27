package com.nanduky.mycontrolflix.domain.usecase

import com.nanduky.mycontrolflix.data.mapper.getPreciosDietas
import com.nanduky.mycontrolflix.domain.model.DietasPorAnio
import com.nanduky.mycontrolflix.domain.repository.DietasRepository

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

class UseCaseGetDietaPorAnioImpl(
    private val dietasRepository: DietasRepository
): UseCaseGetDietaPorAnio {
    override suspend operator fun invoke(anio: Int): DietasPorAnio? {
        return dietasRepository.getPreciosDietas(anio)
    }
}

