package com.nanduky.mycontrolflix.domain.usecase

import com.nanduky.mycontrolflix.domain.repository.DietsRepository

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseGetAniosDisponibles.kt
 * Fecha de creación: 27/09/2025 a las 23:44
 *
 */

interface UseCaseGetAniosDisponibles {
    suspend operator fun invoke(): List<Int>
}

class UseCaseGetAniosDisponiblesImpl(
    private val dietsRepository: DietsRepository
) :
    UseCaseGetAniosDisponibles {
    override suspend fun invoke(): List<Int> {
        return dietsRepository.getAniosDisponibles()
    }
}

