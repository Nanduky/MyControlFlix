package com.nanduky.mycontrolflix.domain.usecase

import com.nanduky.mycontrolflix.domain.model.Diet
import com.nanduky.mycontrolflix.domain.repository.DietsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseGetDietsByYear.kt
 * Fecha de creación: 08/11/2025 a las 21:01
 *
 */

/**
 * Caso de uso para obtener un flujo de dietas filtradas por un año específico.
 *
 * Este caso de uso delega la llamada al repositorio correspondiente para recuperar
 * las dietas asociadas a un año determinado.
 *
 */
class UseCaseGetDietsByYear @Inject constructor(
    private val dietsRepository: DietsRepository
) {
    /**
     * @param year El año (como entero) para el cual se desean obtener las dietas.
     * @return Un [Flow] que emite una lista de objetos [Diet] para el año especificado.
     */
    operator fun invoke(year: Int): Flow<List<Diet>> {
        return dietsRepository.getDietsByYear(year)
    }
}