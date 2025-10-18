package com.nanduky.mycontrolflix.domain.repository

import com.nanduky.mycontrolflix.domain.model.DesgloseDetallesDietas
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.domain.model.EnumDietaGeneral


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietsRepository.kt
 * Fecha de creación: 25/09/2025 a las 19:32
 *
 * Revisado
 */

interface DietsRepository {

    // Función para obtener to.do el mapa de precios por año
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

    fun getAvailableDietNames(tipoDieta: EnumDietaDetalle): List<String>


}




