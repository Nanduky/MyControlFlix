package com.nanduky.mycontrolflix.data.repository

import com.nanduky.mycontrolflix.data.datasource.DataSourceDietLocal
import com.nanduky.mycontrolflix.domain.model.DesgloseDetallesDietas
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.domain.model.EnumDietaGeneral
import com.nanduky.mycontrolflix.domain.repository.DietsRepository


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietRepositoryImpl.kt
 * Fecha de creación: 25/09/2025 a las 19:55
 *
 * Revisado
 */

class DietRepositoryImpl(
    private val localDataSource: DataSourceDietLocal
) : DietsRepository {

    override fun getDefaultDietsPricesByYearMap(): Map<Int, DesgloseDetallesDietas> {
        // Retornar el mapa del dataset
        return localDataSource.getDefaultDietPricesByYearMap()
    }

    override fun getAllDietTemplates(): Map<EnumDietaGeneral, List<EnumDietaDetalle>> {
        // Retorna las plantillas de dietas
        return localDataSource.getPlantillaDietas()
    }

    override fun getPlazaPrices(anio: Int): List<Double> {
        return localDataSource.getRawPlazaPrices(anio) ?: emptyList()
    }

    override fun getNacionalPrices(anio: Int): List<Double> {
        return localDataSource.getRawNacionalPrices(anio) ?: emptyList()
    }

    override fun getADRPrices(anio: Int): List<Double> {
        return localDataSource.getRawADRPrices(anio) ?: emptyList()
    }

    override fun getTIRPrices(anio: Int): List<Double> {
        return localDataSource.getRawTIRPrices(anio) ?: emptyList()
    }

    override fun getItalianaPrices(anio: Int): List<Double> {
        return localDataSource.getRawItalianaPrices(anio) ?: emptyList()
    }

    override fun getAlemanaPrices(anio: Int): List<Double> {
        return localDataSource.getRawAlemanaPrices(anio) ?: emptyList()
    }

    override suspend fun getAniosDisponibles(): List<Int> {
        return localDataSource.getDefaultDietPricesByYearMap().keys.toList().sortedDescending()
    }

}



