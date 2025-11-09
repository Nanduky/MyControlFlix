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
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.plaNor, esAdr = false, ambito = "PLAZA", tipoDieta = "COMIDA", nombreDescriptivo = "Plaza Normal", ordenEnGrupo = 1))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.plaAdr, esAdr = true, ambito = "PLAZA", tipoDieta = "COMIDA", nombreDescriptivo = "Plaza ADR", ordenEnGrupo = 2))

            // --- DIETAS NACIONALES ---
            // "Sales de la provincia, no llevas ADR
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.nacCom, esAdr = false, ambito = "NACIONAL", tipoDieta = "COMIDA", nombreDescriptivo = "Comida", ordenEnGrupo = 2))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.nacCen, esAdr = false, ambito = "NACIONAL", tipoDieta = "CENA", nombreDescriptivo = "Cena", ordenEnGrupo = 3))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.nacDor, esAdr = false, ambito = "NACIONAL", tipoDieta = "DORMIR", nombreDescriptivo = "Dormir", ordenEnGrupo = 4))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.nacDes, esAdr = false, ambito = "NACIONAL", tipoDieta = "DESAYUNO",nombreDescriptivo = "Desayuno", ordenEnGrupo = 1))

            // --- DIETAS NACIONALES CON ADR ---
            // "Igual que Nacional pero con ADR"
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.adrCom, esAdr = true, ambito = "ADR", tipoDieta = "COMIDA", nombreDescriptivo = "Comida", ordenEnGrupo = 2))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.adrCen, esAdr = true, ambito = "ADR", tipoDieta = "CENA", nombreDescriptivo = "Cena", ordenEnGrupo = 3))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.adrDor, esAdr = true, ambito = "ADR", tipoDieta = "DORMIR", nombreDescriptivo = "Dormir", ordenEnGrupo = 4))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.adrDes, esAdr = true, ambito = "ADR", tipoDieta = "DESAYUNO", nombreDescriptivo = "Desayuno", ordenEnGrupo = 1))

            // --- DIETAS INTERNACIONALES (TIR) ---
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.tirCom, esAdr = false, ambito = "TIR", tipoDieta = "COMIDA", nombreDescriptivo = "Comida", ordenEnGrupo = 2))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.tirCen, esAdr = false, ambito = "TIR", tipoDieta = "CENA", nombreDescriptivo = "Cena", ordenEnGrupo = 3))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.tirDor, esAdr = false, ambito = "TIR", tipoDieta = "DORMIR", nombreDescriptivo = "Dormir", ordenEnGrupo = 4))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.tirDes, esAdr = false, ambito = "TIR", tipoDieta = "DESAYUNO", nombreDescriptivo = "Desayuno", ordenEnGrupo = 1))

            // --- DIETAS ITALIANAS ---
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.itaCom, esAdr = false, ambito = "ITALIANA", tipoDieta = "COMIDA", nombreDescriptivo = "Comida", ordenEnGrupo = 2))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.itaCen, esAdr = false, ambito = "ITALIANA", tipoDieta = "CENA", nombreDescriptivo = "Cena", ordenEnGrupo = 3))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.itaDor, esAdr = false, ambito = "ITALIANA", tipoDieta = "DORMIR", nombreDescriptivo = "Dormir", ordenEnGrupo = 4))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.itaDes, esAdr = false, ambito = "ITALIANA", tipoDieta = "DESAYUNO", nombreDescriptivo = "Desayuno", ordenEnGrupo = 1))

            // --- DIETAS ALEMANAS ---
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.aleCom, esAdr = false, ambito = "ALEMANA", tipoDieta = "COMIDA", nombreDescriptivo = "Comida", ordenEnGrupo = 2))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.aleCen, esAdr = false, ambito = "ALEMANA", tipoDieta = "CENA", nombreDescriptivo = "Cena", ordenEnGrupo = 3))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.aleDor, esAdr = false, ambito = "ALEMANA", tipoDieta = "DORMIR", nombreDescriptivo = "Dormir", ordenEnGrupo = 4))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.aleDes, esAdr = false, ambito = "ALEMANA", tipoDieta = "DESAYUNO", nombreDescriptivo = "Desayuno", ordenEnGrupo = 1))


        }
        return dietsToInsert
    }
}