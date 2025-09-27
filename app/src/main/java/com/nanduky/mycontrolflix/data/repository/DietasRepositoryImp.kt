package com.nanduky.mycontrolflix.data.repository

import com.nanduky.mycontrolflix.data.mapper.getPreciosDietas
import com.nanduky.mycontrolflix.domain.model.DietasPorAnio
import com.nanduky.mycontrolflix.domain.repository.DietasRepository

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietasRepositoryImp.kt
 * Fecha de creación: 27/09/2025 a las 21:23
 *
 * Revisado
 */

class DietasRepositoryImp: DietasRepository {
    override suspend fun getPreciosDietas(anio: Int): DietasPorAnio? {
        val todasLasDietas = getPreciosDietas()
        return todasLasDietas.find{it.anio == anio}
    }
}

