package com.nanduky.mycontrolflix.domain.usecase

import com.nanduky.mycontrolflix.domain.repository.DietsRepository

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseGetAniosDisponiblesImp.kt
 * Fecha de creación: 28/09/2025 a las 0:32
 *
 */

class UseCaseGetAniosDisponiblesImpl(
    private val dietsRepository: DietsRepository
) :
    UseCaseGetAniosDisponibles {
    override suspend fun invoke(): List<Int> {
        return dietsRepository.getAniosDisponibles()
    }
}

