package com.nanduky.mycontrolflix.domain.usecase

import com.nanduky.mycontrolflix.data.local.model.DietEntity
import com.nanduky.mycontrolflix.domain.repository.DietsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseGetDietsByYears.kt
 * Fecha de creación: 08/11/2025 a las 21:01
 *
 */

class UseCaseGetDietsByYear @Inject constructor(
    private val dietsRepository: DietsRepository
) {
    operator fun invoke(year:Int): Flow<List<DietEntity>>{
        return dietsRepository.getDietsByYear(year) //<- no existe getDietsByYear
    }
}