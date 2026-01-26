package com.nanduky.mycontrolflix.domain.usecase

import com.nanduky.mycontrolflix.domain.repository.DietsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseGetAniosDisponiblesImpl.kt
 * Fecha de creación: 28/09/2025 a las 0:32
 *
 */

class UseCaseGetAniosDisponiblesImpl @Inject constructor(
    private val dietsRepository: DietsRepository
) :
    UseCaseGetAniosDisponibles {
    override fun invoke(): Flow<List<Int>> {
        return dietsRepository.getAvailableYears()
    }
}

