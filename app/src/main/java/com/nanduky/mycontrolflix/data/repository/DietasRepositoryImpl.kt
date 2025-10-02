package com.nanduky.mycontrolflix.data.repository

import com.nanduky.mycontrolflix.data.datasource.DataSourceDietLocal
import com.nanduky.mycontrolflix.data.mapper.dietasPorAnio
import com.nanduky.mycontrolflix.domain.model.DietasPorAnio
import com.nanduky.mycontrolflix.domain.model.EnumDietaGeneral
import com.nanduky.mycontrolflix.domain.repository.DietasRepository

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietasRepositoryImpl.kt
 * Fecha de creación: 27/09/2025 a las 21:23
 *
 * Revisado
 */

class DietasRepositoryImpl(
    private val localDataSource: DataSourceDietLocal
) : DietasRepository {
    override suspend fun getPreciosDietas(anio: Int): DietasPorAnio? {
        // Verifica si el año existe
        if (!localDataSource.getDefaultDietPricesByYearMap().containsKey(anio)) {
            return null
        }

        // Obtener los precios crudos para es año especifico desde la DataSource
        val precioParaElAnio = mapOf(
            EnumDietaGeneral.PLAZA to (localDataSource.getRawPlazaPrices(anio) ?: emptyList()),
            EnumDietaGeneral.NACIONAL to (localDataSource.getRawNacionalPrices(anio) ?: emptyList()),
            EnumDietaGeneral.ADR to (localDataSource.getRawADRPrices(anio) ?: emptyList()),
            EnumDietaGeneral.TIR to (localDataSource.getRawTIRPrices(anio) ?: emptyList()),
            EnumDietaGeneral.ITALIANA to (localDataSource.getRawItalianaPrices(anio)
                ?: emptyList()),
            EnumDietaGeneral.ALEMANA to (localDataSource.getRawAlemanaPrices(anio) ?: emptyList())
        )
        return dietasPorAnio(
            anio = anio,
            precios = precioParaElAnio
        )
    }


}

