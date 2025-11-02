package com.nanduky.mycontrolflix.data.repository

import com.nanduky.mycontrolflix.carpetabasuraparaborrar.datasource.DataSourceDietLocal
import com.nanduky.mycontrolflix.domain.model.DesgloseDetallesDietas
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.domain.model.EnumDietaGeneral
import com.nanduky.mycontrolflix.domain.repository.DietsRepository
import javax.inject.Inject


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietRepositoryImpl.kt
 * Fecha de creación: 25/09/2025 a las 19:55
 *
 * Actúa como intermediario entre los casos de uso y la fuente de datos local
 */

/**
 * Implementación del repositorio de dietas.
 * Actúa como intermediario entre los casos de uso y la fuente de datos local.
 */
class DietRepositoryImpl @Inject constructor(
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
        return localDataSource.getRawPlazaPrices(anio)
    }

    override fun getNacionalPrices(anio: Int): List<Double> {
        return localDataSource.getRawNacionalPrices(anio)
    }

    override fun getADRPrices(anio: Int): List<Double> {
        return localDataSource.getRawADRPrices(anio)
    }

    override fun getTIRPrices(anio: Int): List<Double> {
        return localDataSource.getRawTIRPrices(anio)
    }

    override fun getItalianaPrices(anio: Int): List<Double> {
        return localDataSource.getRawItalianaPrices(anio)
    }

    override fun getAlemanaPrices(anio: Int): List<Double> {
        return localDataSource.getRawAlemanaPrices(anio)
    }

    override suspend fun getAniosDisponibles(): List<Int> {
        return localDataSource.getDefaultDietPricesByYearMap().keys.toList().sortedDescending()
    }

    override fun getAvailableDietNames(tipoDieta: EnumDietaDetalle): List<String> {
        val allDietNames = localDataSource.getDietNamesForSelection()

        return if(tipoDieta == EnumDietaDetalle.COMIDA){
            allDietNames
        } else {
            val plazaDietName = localDataSource.getPlazaDietName()
            allDietNames.filter { it != plazaDietName }
        }
    }
}



