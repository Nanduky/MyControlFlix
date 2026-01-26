package com.nanduky.mycontrolflix.domain.usecase

import kotlinx.coroutines.flow.Flow

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseGetAniosDisponibles.kt
 * Fecha de creación: 27/09/2025 a las 23:44
 *
 */

/** Obtiene un flujo con la lista de años únicos para los que hay datos. */
interface UseCaseGetAniosDisponibles {
    operator fun invoke(): Flow<List<Int>>
}

