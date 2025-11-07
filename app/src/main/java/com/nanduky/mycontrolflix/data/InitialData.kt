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
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.plaNor, esAdr = false, ambito = "PLAZA", tipoDieta = "COMIDA", nombreDescriptivo = "Plaza Normal"))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.plaAdr, esAdr = true, ambito = "PLAZA", tipoDieta = "COMIDA", nombreDescriptivo = "Plaza ADR"))

            // --- DIETAS NACIONALES ---
            // "Sales de la provincia, no llevas ADR
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.nacCom, esAdr = false, ambito = "NACIONAL", tipoDieta = "COMIDA", nombreDescriptivo = "Comida Nacional"))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.nacCen, esAdr = false, ambito = "NACIONAL", tipoDieta = "CENA", nombreDescriptivo = "Cena Nacional"))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.nacDor, esAdr = false, ambito = "NACIONAL", tipoDieta = "DORMIR", nombreDescriptivo = "Dormir Nacional"))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.nacDes, esAdr = false, ambito = "NACIONAL", tipoDieta = "DESAYUNO",nombreDescriptivo = "Desayuno Nacional")     )

            // --- DIETAS NACIONALES CON ADR ---
            // "Igual que Nacional pero con ADR"
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.adrCom, esAdr = true, ambito = "ADR", tipoDieta = "COMIDA", nombreDescriptivo = "Comida ADR"))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.adrCen, esAdr = true, ambito = "ADR", tipoDieta = "CENA", nombreDescriptivo = "Cena ADR"))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.adrDor, esAdr = true, ambito = "ADR", tipoDieta = "DORMIR", nombreDescriptivo = "Dormir ADR"))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.adrDes, esAdr = true, ambito = "ADR", tipoDieta = "DESAYUNO", nombreDescriptivo = "Desayuno ADR"))

            // --- DIETAS INTERNACIONALES (TIR) ---
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.tirCom, esAdr = false, ambito = "TIR", tipoDieta = "COMIDA", nombreDescriptivo = "Comida TIR"))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.tirCen, esAdr = false, ambito = "TIR", tipoDieta = "CENA", nombreDescriptivo = "Cena TIR"))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.tirDor, esAdr = false, ambito = "TIR", tipoDieta = "DORMIR", nombreDescriptivo = "Dormir TIR"))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.tirDes, esAdr = false, ambito = "TIR", tipoDieta = "DESAYUNO", nombreDescriptivo = "Desayuno TIR"))

            // --- DIETAS ITALIANAS ---
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.itaCom, esAdr = false, ambito = "ITALIANA", tipoDieta = "COMIDA", nombreDescriptivo = "Comida Italiana"))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.itaCen, esAdr = false, ambito = "ITALIANA", tipoDieta = "CENA", nombreDescriptivo = "Cena Italiana"))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.itaDor, esAdr = false, ambito = "ITALIANA", tipoDieta = "DORMIR", nombreDescriptivo = "Dormir Italiana"))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.itaDes, esAdr = false, ambito = "ITALIANA", tipoDieta = "DESAYUNO", nombreDescriptivo = "Desayuno Italiana"))

            // --- DIETAS ALEMANAS ---
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.aleCom, esAdr = false, ambito = "ALEMANA", tipoDieta = "COMIDA", nombreDescriptivo = "Comida Alemana"))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.aleCen, esAdr = false, ambito = "ALEMANA", tipoDieta = "CENA", nombreDescriptivo = "Cena Alemana"))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.aleDor, esAdr = false, ambito = "ALEMANA", tipoDieta = "DORMIR", nombreDescriptivo = "Dormir Alemana"))
            dietsToInsert.add(DietEntity(anio = anio, precio = desglose.aleDes, esAdr = false, ambito = "ALEMANA", tipoDieta = "DESAYUNO", nombreDescriptivo = "Desayuno Alemana"))


        }
        return dietsToInsert
    }
}