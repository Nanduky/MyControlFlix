package com.nanduky.mycontrolflix.domain.model

import com.nanduky.mycontrolflix.ui.model.EnumDietaDetalle

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: PlantillaDietas
 * Fecha de creación: 27/08/2025 a las 13:58
 * Variable que contiene un plantilla de como
 * se distribuyen las dietas según el tipo
 *
 */

//TODO: archivo huérfano por la operación Fenix.

// Plantilla de dietas y sus conceptos --> capa domain
object PlantillaDietas {
    private val listaCompleta: List<EnumDietaDetalle> = listOf(
        EnumDietaDetalle.DESAYUNO, // Desayuno
        EnumDietaDetalle.COMIDA,
        EnumDietaDetalle.CENA,
        EnumDietaDetalle.DORMIR,
    )

    val plantillaDietas: Map<EnumDietaGeneral, List<EnumDietaDetalle>> = mapOf(
        EnumDietaGeneral.PLAZA to listOf(EnumDietaDetalle.NORMAL, EnumDietaDetalle.CON_ADR),
        EnumDietaGeneral.NACIONAL to listaCompleta,
        EnumDietaGeneral.ADR to listaCompleta,
        EnumDietaGeneral.TIR to listaCompleta,
        EnumDietaGeneral.ITALIANA to listaCompleta,
        EnumDietaGeneral.ALEMANA to listaCompleta,
    )

}


