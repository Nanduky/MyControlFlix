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


// Dieta plaza
fun obtenerPreciosPlaza(anio: Int): List<Double> {
    val precio = defaultDietPricesByYearMap[anio]
    return listOf(precio?.plaNor ?: 0.0, precio?.plaAdr ?: 0.0)
}

// Dieta Nacional
fun obtenerPreciosNacional(anio: Int): List<Double> {
    val precio = defaultDietPricesByYearMap[anio]
    return listOf(
        precio?.nacCom ?: 0.0, precio?.nacCen ?: 0.0,
        precio?.nacDor ?: 0.0, precio?.nacDes ?: 0.0
    )
}

// Dieta ADR
fun obtenerPreciosADR(anio: Int): List<Double> {
    val precio = defaultDietPricesByYearMap[anio]
    return listOf(
        precio?.adrCom ?: 0.0, precio?.adrCen ?: 0.0,
        precio?.adrDor ?: 0.0, precio?.adrDes ?: 0.0
    )
}

// Dieta TIR
fun obtenerPreciosTIR(anio: Int): List<Double> {
    val precio = defaultDietPricesByYearMap[anio]
    return listOf(
        precio?.tirCom ?: 0.0, precio?.tirCen ?: 0.0,
        precio?.tirDor ?: 0.0, precio?.tirDes ?: 0.0
    )
}

// Dieta Italiana
fun obtenerPreciosItaliana(anio: Int): List<Double> {
    val precio = defaultDietPricesByYearMap[anio]
    return listOf(
        precio?.itaCom ?: 0.0, precio?.itaCen ?: 0.0,
        precio?.itaDor ?: 0.0, precio?.itaDes ?: 0.0
    )
}

// Dieta Alemana
fun obtenerPreciosAlemana(anio: Int): List<Double> {
    val precio = defaultDietPricesByYearMap[anio]
    return listOf(
        precio?.aleCom ?: 0.0, precio?.aleCen ?: 0.0,
        precio?.aleDor ?: 0.0, precio?.aleDes ?: 0.0
    )
}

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

// Función que según el año le pone la dieta correspondiente
fun getPreciosDietas(): List<DietasPorAnio> {
    return defaultDietPricesByYearMap.map { (anio, _) ->
        dietasPorAnio(
            anio = anio,
            precios = mapOf(
                EnumDietaGeneral.PLAZA to obtenerPreciosPlaza(anio),
                EnumDietaGeneral.NACIONAL to obtenerPreciosNacional(anio),
                EnumDietaGeneral.ADR to obtenerPreciosADR(anio),
                EnumDietaGeneral.TIR to obtenerPreciosTIR(anio),
                EnumDietaGeneral.ITALIANA to obtenerPreciosItaliana(anio),
                EnumDietaGeneral.ALEMANA to obtenerPreciosAlemana(anio)
            )
        )
    }
}

/*

Por ejemplo, si un DietViewModel necesita obtener todas las DietasPorAnio para mostrarlas en una
pantalla de resumen o para que el usuario seleccione una:Kotlin// Dentro de un DietViewModel
import com.nanduky.mycontrolflix.data.mapper.getPreciosDietas // Importar la función del mapper

class DietViewModel : ViewModel() {
    private val _allYearlyDiets = MutableStateFlow<List<DietasPorAnio>>(emptyList())
    val allYearlyDiets: StateFlow<List<DietasPorAnio>> = _allYearlyDiets.asStateFlow()

    init {
        loadAllDiets()
    }

    private fun loadAllDiets() {
        viewModelScope.launch {
            // El ViewModel USA la función del mapper
            val dietsData = getPreciosDietas()
            _allYearlyDiets.value = dietsData
        }
    }
}



* */
