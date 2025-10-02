package com.nanduky.mycontrolflix.data.datasource

import com.nanduky.mycontrolflix.data.dataset.defaultDietPricesByYearMap
import com.nanduky.mycontrolflix.domain.model.DesgloseDetallesDietas
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.domain.model.EnumDietaGeneral
import com.nanduky.mycontrolflix.domain.model.PlantillaDietas

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DataSourceDietLocalImp.kt
 * Fecha de creación: 28/09/2025 a las 0:50
 *
 * Revisado
 */

class DataSourceDietLocalImpl : DataSourceDietLocal {
    override fun getDefaultDietPricesByYearMap(): Map<Int, DesgloseDetallesDietas> {
        return defaultDietPricesByYearMap
    }

    override fun getPlantillaDietas(): Map<EnumDietaGeneral, List<EnumDietaDetalle>> {
        return PlantillaDietas.plantillaDietas
    }

    override fun getRawPlazaPrices(anio: Int): List<Double>? {
        val precio = defaultDietPricesByYearMap[anio]
        return precio?.let { listOf(it.plaNor, it.plaAdr) }
    }

    override fun getRawNacionalPrices(anio: Int): List<Double>? {
        val precio = defaultDietPricesByYearMap[anio]
        return precio?.let { listOf(it.nacCom, it.nacCen, it.nacDor, it.nacDes) }
    }

    override fun getRawADRPrices(anio: Int): List<Double>? {
        val precio = defaultDietPricesByYearMap[anio]
        return precio?.let { listOf(it.adrCom, it.adrCen, it.adrDor, it.adrDes) }
    }

    override fun getRawTIRPrices(anio: Int): List<Double>? {
        val precio = defaultDietPricesByYearMap[anio]
        return precio?.let { listOf(it.tirCom, it.tirCen, it.tirDor, it.tirDes) }
    }

    override fun getRawItalianaPrices(anio: Int): List<Double>? {
        val precio = defaultDietPricesByYearMap[anio]
        return precio?.let { listOf(it.itaCom, it.itaCen, it.itaDor, it.itaDes) }
    }

    override fun getRawAlemanaPrices(anio: Int): List<Double>? {
        val precio = defaultDietPricesByYearMap[anio]
        return precio?.let { listOf(it.aleCom, it.aleCen, it.aleDor, it.aleDes) }
    }
}


