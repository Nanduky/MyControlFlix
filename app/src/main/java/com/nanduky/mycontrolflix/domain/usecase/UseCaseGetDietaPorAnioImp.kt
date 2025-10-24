package com.nanduky.mycontrolflix.domain.usecase

import com.nanduky.mycontrolflix.domain.model.DietasDelAnio
import com.nanduky.mycontrolflix.domain.repository.DietasRepository
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseGetDietaPorAnioImp.kt
 * Fecha de creación: 28/09/2025 a las 0:31
 *
 */


class UseCaseGetDietaPorAnioImpl @Inject constructor(
    private val dietasRepository: DietasRepository
) : UseCaseGetDietaPorAnio {
    override suspend operator fun invoke(anio: Int): DietasDelAnio? {
        return dietasRepository.getPreciosDietas(anio)
    }
}
