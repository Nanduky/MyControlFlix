package com.nanduky.mycontrolflix.data.mapper

import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.data.dataset.defaultDietPricesByYearMap
import com.nanduky.mycontrolflix.domain.model.DetalleValorizado
import com.nanduky.mycontrolflix.domain.model.DietaGeneralConDetalle
import com.nanduky.mycontrolflix.domain.model.DietasPorAnio
import com.nanduky.mycontrolflix.domain.model.PlantillaDietas
import com.nanduky.mycontrolflix.domain.model.EnumDietaGeneral

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MapperPreciosDietas
 * Fecha de creación: 27/08/2025 a las 13:34
 * Contiene las funciones para obtener los precios de las dietas por año.
 *
 * Revisado
 */


// TODO: Revisar la aserción no nula cuando se implemente la selección de dietas. ¿Es siempre seguro?
// Función que obtiene el año y los precios
fun dietasPorAnio(anio: Int, precios: Map<EnumDietaGeneral, List<Double>>): DietasPorAnio {
    val dietas = precios.map { (tipoDietaGeneral, valores) ->

        val detallePlantilla = PlantillaDietas.plantillaDietas[tipoDietaGeneral]
            ?: error("No se encontró plantilla para el tipo de dieta: $tipoDietaGeneral. Revisa PlantillaDietas.")

        if (detallePlantilla.size != valores.size) {
            error("Discrepancia en el número de conceptos y precios para $tipoDietaGeneral. " +
            "Plantilla tiene ${detallePlantilla.size} conceptos, pero precios tiene ${valores.size} precios.")
        }

        val detalles = detallePlantilla.mapIndexed { index, unEnumDietaDetalle ->
            DetalleValorizado(detalleNombreDieta = unEnumDietaDetalle, precio = valores[index])
        }

        // Necesitamos convertir TipoDietaPrincipal de nuevo a ese Int.
        val nombreIdParaDietaConstructor = when (tipoDietaGeneral) {
            EnumDietaGeneral.PLAZA -> R.string.obj_place
            EnumDietaGeneral.NACIONAL -> R.string.obj_nacional
            EnumDietaGeneral.ADR -> R.string.obj_adr
            EnumDietaGeneral.TIR -> R.string.obj_tir
            EnumDietaGeneral.ITALIANA -> R.string.obj_italiana
            EnumDietaGeneral.ALEMANA -> R.string.obj_alemana
        }
        DietaGeneralConDetalle(nombreId = nombreIdParaDietaConstructor, detalles)
    }
    return DietasPorAnio(anio, dietas)
}


