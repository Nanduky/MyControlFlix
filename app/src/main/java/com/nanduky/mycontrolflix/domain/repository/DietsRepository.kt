package com.nanduky.mycontrolflix.domain.repository

import com.nanduky.mycontrolflix.data.local.model.DietEntity
import kotlinx.coroutines.flow.Flow


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietRepository.kt
 * Fecha de creación: 25/09/2025 a las 19:32
 *
 * Revisado
 */

interface DietsRepository {


    fun getAvailableYears(): Flow<List<Int>>

    fun getDietsByYear(year: Int): Flow<List<DietEntity>>

    suspend fun getPrice(anio: Int, ambito: String, tipoDieta: String, esAdr: Boolean): Double?

    /*    // Función para obtener to.do el mapa de precios por año
        fun getDefaultDietsPricesByYearMap(): Map<Int, DesgloseDetallesDietas>

        // Función para obtener todas las plantillas de dietas.
        fun getAllDietTemplates(): Map<EnumDietaGeneral, List<EnumDietaDetalle>>

        // Funciones para obtener los precios de las dietas por año.
        fun getPlazaPrices(anio: Int): List<Double>
        fun getNacionalPrices(anio: Int): List<Double>
        fun getADRPrices(anio: Int): List<Double>
        fun getTIRPrices(anio: Int): List<Double>
        fun getItalianaPrices(anio: Int): List<Double>
        fun getAlemanaPrices(anio: Int): List<Double>

        suspend fun getAniosDisponibles(): List<Int>

        fun getAvailableDietNames(tipoDieta: EnumDietaDetalle): List<String>*/


}




