package com.nanduky.mycontrolflix.data.repository

import com.nanduky.mycontrolflix.data.dataset.defaultDietPricesByYearMap
import com.nanduky.mycontrolflix.data.mapper.obtenerPreciosADR
import com.nanduky.mycontrolflix.data.mapper.obtenerPreciosAlemana
import com.nanduky.mycontrolflix.data.mapper.obtenerPreciosItaliana
import com.nanduky.mycontrolflix.data.mapper.obtenerPreciosNacional
import com.nanduky.mycontrolflix.data.mapper.obtenerPreciosPlaza
import com.nanduky.mycontrolflix.data.mapper.obtenerPreciosTIR
import com.nanduky.mycontrolflix.domain.model.DesgloseDetallesDietas
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.domain.model.EnumDietaGeneral
import com.nanduky.mycontrolflix.domain.model.PlantillaDietas
import com.nanduky.mycontrolflix.domain.repository.DietsRepository


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietRepositoryImpl.kt
 * Fecha de creación: 25/09/2025 a las 19:55
 *
 * Revisado
 */

class DietRepositoryImpl : DietsRepository {

    override fun getDefaultDietsPricesByYearMap(): Map<Int, DesgloseDetallesDietas> {
        // Retornar el mapa del dataset
        return defaultDietPricesByYearMap
    }

    override fun getAllDietTemplates(): Map<EnumDietaGeneral, List<EnumDietaDetalle>> {
        // Retorna las plantillas de dietas
        return PlantillaDietas.plantillaDietas
    }

    override fun getPlazaPrices(anio: Int): List<Double> {
        return obtenerPreciosPlaza(anio)
    }

    override fun getNacionalPrices(anio: Int): List<Double> {
        return obtenerPreciosNacional(anio)
    }

    override fun getADRPrices(anio: Int): List<Double> {
         return obtenerPreciosADR(anio)
    }

    override fun getTIRPrices(anio: Int): List<Double> {
        return obtenerPreciosTIR(anio)
    }

    override fun getItalianaPrices(anio: Int): List<Double> {
        return obtenerPreciosItaliana(anio)
    }

    override fun getAlemanaPrices(anio: Int): List<Double> {
        return obtenerPreciosAlemana(anio)
    }

    override suspend fun getAniosDisponibles(): List<Int> {
        return getDefaultDietsPricesByYearMap().keys.toList().sortedDescending()
    }

}



