package com.nanduky.mycontrolflix.data.mapper

import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.DetalleValorizado
import com.nanduky.mycontrolflix.domain.model.DietaGeneralConDetalle
import com.nanduky.mycontrolflix.domain.model.DietasDelAnio
import com.nanduky.mycontrolflix.domain.model.EnumDietaGeneral
import com.nanduky.mycontrolflix.domain.model.PlantillaDietas

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MapperPreciosDietas.kt
 * Fecha de creación: 27/08/2025 a las 13:34
 * Contiene las funciones para obtener los precios de las dietas por año.
 *
 */


// Función que obtiene el año y los precios
fun dietasPorAnio(anio: Int, precios: Map<EnumDietaGeneral, List<Double>>): DietasDelAnio {
    val dietas = precios.map { (tipoDietaGeneral, valores) ->

        val detallePlantilla = PlantillaDietas.plantillaDietas[tipoDietaGeneral]
            ?: error("No se encontró plantilla para el tipo de dieta: $tipoDietaGeneral. Revisa PlantillaDietas.")

        if (detallePlantilla.size != valores.size) {
            error(
                "Discrepancia en el número de conceptos y precios para $tipoDietaGeneral. " +
                        "Plantilla tiene ${detallePlantilla.size} conceptos, pero precios tiene ${valores.size} precios."
            )
        }

        val detalles = detallePlantilla.mapIndexed { index, unEnumDietaDetalle ->
            DetalleValorizado(detalleNombreDieta = unEnumDietaDetalle, precio = valores[index])
        }

        // Necesitamos convertir TipoDietaPrincipal de nuevo a ese Int.
        val nombreIdParaDietaConstructor = when (tipoDietaGeneral) {
            EnumDietaGeneral.PLAZA -> R.string.mapper_precios_dietas_place
            EnumDietaGeneral.NACIONAL -> R.string.mapper_precios_dietas_nacional
            EnumDietaGeneral.ADR -> R.string.mapper_precios_dietas_adr
            EnumDietaGeneral.TIR -> R.string.mapper_precios_dietas_tir
            EnumDietaGeneral.ITALIANA -> R.string.mapper_precios_dietas_italiana
            EnumDietaGeneral.ALEMANA -> R.string.mapper_precios_dietas_alemana
        }
        DietaGeneralConDetalle(nombreDietaGeneralResId = nombreIdParaDietaConstructor, detalles)
    }
    return DietasDelAnio(anio, dietas)
}


