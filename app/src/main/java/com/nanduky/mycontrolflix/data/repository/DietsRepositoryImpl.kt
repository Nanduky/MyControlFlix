package com.nanduky.mycontrolflix.data.repository

import com.nanduky.mycontrolflix.data.local.dao.DietDao
import com.nanduky.mycontrolflix.data.local.model.DietEntity
import com.nanduky.mycontrolflix.domain.repository.DietsRepository
import kotlinx.coroutines.flow.Flow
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
class DietsRepositoryImpl @Inject constructor(
    private val dietDao: DietDao
) : DietsRepository {


    override fun getAvailableYears(): Flow<List<Int>> {
        return dietDao.getAvailableYears()
    }

    override fun getDietsByYear(year: Int): Flow<List<DietEntity>> {
        return dietDao.getDietsByYear(year)
    }

    override suspend fun getPrice(
        anio: Int,
        ambito: String,
        tipoDieta: String,
        esAdr: Boolean
    ): Double? {
        return dietDao.getPrice(anio, ambito, tipoDieta, esAdr)
    }

    // TODO: La mayoría de estas funciones necesitarán ser re implementadas
    // cuando creemos las tablas de plantillas de dietas en la BD.
    /*
        override fun getDefaultDietsPricesByYearMap(): Map<Int, DesgloseDetallesDietas> {
            // Retornar el mapa del dataset
            return emptyMap()
        }

        override fun getAllDietTemplates(): Map<EnumDietaGeneral, List<EnumDietaDetalle>> {
            // Retorna las plantillas de dietas
            return emptyMap()
        }

        override fun getPlazaPrices(anio: Int): List<Double> {
            return emptyList()
        }

        override fun getNacionalPrices(anio: Int): List<Double> {
            return emptyList()
        }

        override fun getADRPrices(anio: Int): List<Double> {
            return emptyList()
        }

        override fun getTIRPrices(anio: Int): List<Double> {
            return emptyList()
        }

        override fun getItalianaPrices(anio: Int): List<Double> {
            return emptyList()
        }

        override fun getAlemanaPrices(anio: Int): List<Double> {
            return emptyList()
        }

        override suspend fun getAniosDisponibles(): List<Int> {
            return listOf(2025, 2024, 2034)
        }

        override fun getAvailableDietNames(tipoDieta: EnumDietaDetalle): List<String> {
            return emptyList()


        }*/
}



