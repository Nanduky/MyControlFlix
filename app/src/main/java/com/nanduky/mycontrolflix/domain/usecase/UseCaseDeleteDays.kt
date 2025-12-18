package com.nanduky.mycontrolflix.domain.usecase

import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseDeleteDays.kt
 * Fecha de creación: 17/12/2025 a las 22:53
 *
 */

/**
 * Caso de uso para borrar una lista de días seleccionados.
 */
class UseCaseDeleteDays @Inject constructor(
    private val homeRepository: HomeRepository
){
    suspend operator fun invoke(fechas: List<String>) {
        if (fechas.isNotEmpty()) {
            homeRepository.deleteDaysByDates(fechas)
        }
    }
}