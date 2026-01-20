package com.nanduky.mycontrolflix.data

import com.nanduky.mycontrolflix.data.dataset.defaultDietPricesByYearMap
import com.nanduky.mycontrolflix.data.local.model.DietEntity
import com.nanduky.mycontrolflix.domain.model.PreciosGrupoGeneral

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: InitialData.kt
 * Fecha de creación: 04/11/2025 a las 20:29
 *
 */

object InitialData {

    fun getDiets(): List<DietEntity> {
        val dietsToInsert = mutableListOf<DietEntity>()
        defaultDietPricesByYearMap.forEach { (anio, desglose) ->
            // --- DIETAS DE PLAZA ---
            // "Ir y volver en el día sin salir de la comarca"
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.plaza.normal, esAdr = false, ambito = "PLAZA", tipoDieta = "COMIDA", nombreDescriptivo = "Plaza Normal", ordenEnGrupo = 1))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.plaza.adr, esAdr = true, ambito = "PLAZA", tipoDieta = "COMIDA", nombreDescriptivo = "Plaza ADR", ordenEnGrupo = 2))

            // --- GENERACIÓN DE GRUPOS DE DIETAS GENERALES ---
            dietsToInsert.addAll(createDietGroup(anio = anio, precio = desglose.nacional, ambito = "NACIONAL", esAdr = false))
            dietsToInsert.addAll(createDietGroup(anio = anio, precio = desglose.adr, ambito = "ADR", esAdr = true))
            dietsToInsert.addAll(createDietGroup(anio = anio, precio = desglose.tir, ambito = "TIR", esAdr = false))
            dietsToInsert.addAll(createDietGroup(anio = anio, precio = desglose.italiana, ambito = "ITALIANA", esAdr = false))
            dietsToInsert.addAll(createDietGroup(anio = anio, precio = desglose.alemana, ambito = "ALEMANA", esAdr = false))
        }
        return dietsToInsert
    }

    /**
     * Función de ayuda para crear un grupo estándar de 4 dietas (comida, cena, dormir, desayuno).
     */
    private fun createDietGroup(
        anio: Int,
        precio: PreciosGrupoGeneral,
        ambito: String,
        esAdr: Boolean,
    ): List<DietEntity> {
        return listOf(
            DietEntity(anio = anio, precio = precio.desayuno, esAdr = esAdr, ambito = ambito, tipoDieta = "DESAYUNO", nombreDescriptivo = "Desayuno", ordenEnGrupo = 1),
            DietEntity(anio = anio, precio = precio.comida, esAdr = esAdr, ambito = ambito, tipoDieta = "COMIDA", nombreDescriptivo = "Comida", ordenEnGrupo = 2),
            DietEntity(anio = anio, precio = precio.cena, esAdr = esAdr, ambito = ambito, tipoDieta = "CENA", nombreDescriptivo = "Cena", ordenEnGrupo = 3),
            DietEntity(anio = anio, precio = precio.dormir, esAdr = esAdr, ambito = ambito, tipoDieta = "DORMIR", nombreDescriptivo = "Dormir", ordenEnGrupo = 4)
        )
    }
}




