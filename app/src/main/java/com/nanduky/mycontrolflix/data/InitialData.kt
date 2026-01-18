package com.nanduky.mycontrolflix.data

import com.nanduky.mycontrolflix.data.dataset.defaultDietPricesByYearMap
import com.nanduky.mycontrolflix.data.local.model.DietEntity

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

            // --- DIETAS NACIONALES ---
            // "Sales de la provincia, no llevas ADR
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.nacional.comida, esAdr = false, ambito = "NACIONAL", tipoDieta = "COMIDA", nombreDescriptivo = "Comida", ordenEnGrupo = 2))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.nacional.cena, esAdr = false, ambito = "NACIONAL", tipoDieta = "CENA", nombreDescriptivo = "Cena", ordenEnGrupo = 3))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.nacional.dormir, esAdr = false, ambito = "NACIONAL", tipoDieta = "DORMIR", nombreDescriptivo = "Dormir", ordenEnGrupo = 4))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.nacional.desayuno, esAdr = false, ambito = "NACIONAL", tipoDieta = "DESAYUNO",nombreDescriptivo = "Desayuno", ordenEnGrupo = 1))

            // --- DIETAS NACIONALES CON ADR ---
            // "Igual que Nacional pero con ADR"
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.adr.comida, esAdr = true, ambito = "ADR", tipoDieta = "COMIDA", nombreDescriptivo = "Comida", ordenEnGrupo = 2))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.adr.cena, esAdr = true, ambito = "ADR", tipoDieta = "CENA", nombreDescriptivo = "Cena", ordenEnGrupo = 3))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.adr.dormir, esAdr = true, ambito = "ADR", tipoDieta = "DORMIR", nombreDescriptivo = "Dormir", ordenEnGrupo = 4))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.adr.desayuno, esAdr = true, ambito = "ADR", tipoDieta = "DESAYUNO", nombreDescriptivo = "Desayuno", ordenEnGrupo = 1))

            // --- DIETAS INTERNACIONALES (TIR) ---
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.tir.comida, esAdr = false, ambito = "TIR", tipoDieta = "COMIDA", nombreDescriptivo = "Comida", ordenEnGrupo = 2))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.tir.cena, esAdr = false, ambito = "TIR", tipoDieta = "CENA", nombreDescriptivo = "Cena", ordenEnGrupo = 3))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.tir.dormir, esAdr = false, ambito = "TIR", tipoDieta = "DORMIR", nombreDescriptivo = "Dormir", ordenEnGrupo = 4))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.tir.desayuno, esAdr = false, ambito = "TIR", tipoDieta = "DESAYUNO", nombreDescriptivo = "Desayuno", ordenEnGrupo = 1))

            // --- DIETAS ITALIANAS ---
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.italiana.comida, esAdr = false, ambito = "ITALIANA", tipoDieta = "COMIDA", nombreDescriptivo = "Comida", ordenEnGrupo = 2))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.italiana.cena, esAdr = false, ambito = "ITALIANA", tipoDieta = "CENA", nombreDescriptivo = "Cena", ordenEnGrupo = 3))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.italiana.dormir, esAdr = false, ambito = "ITALIANA", tipoDieta = "DORMIR", nombreDescriptivo = "Dormir", ordenEnGrupo = 4))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.italiana.desayuno, esAdr = false, ambito = "ITALIANA", tipoDieta = "DESAYUNO", nombreDescriptivo = "Desayuno", ordenEnGrupo = 1))

            // --- DIETAS ALEMANAS ---
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.alemana.comida, esAdr = false, ambito = "ALEMANA", tipoDieta = "COMIDA", nombreDescriptivo = "Comida", ordenEnGrupo = 2))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.alemana.cena, esAdr = false, ambito = "ALEMANA", tipoDieta = "CENA", nombreDescriptivo = "Cena", ordenEnGrupo = 3))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.alemana.dormir, esAdr = false, ambito = "ALEMANA", tipoDieta = "DORMIR", nombreDescriptivo = "Dormir", ordenEnGrupo = 4))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.alemana.desayuno, esAdr = false, ambito = "ALEMANA", tipoDieta = "DESAYUNO", nombreDescriptivo = "Desayuno", ordenEnGrupo = 1))
        }
        return dietsToInsert
    }
}




