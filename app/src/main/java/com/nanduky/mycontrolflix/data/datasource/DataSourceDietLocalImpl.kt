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
 * obtiene los datos de dietas desde datasets
 */
/**
 * Implementación del DataSource local que obtiene los datos de dietas desde datasets estáticos.
 */
class DataSourceDietLocalImpl : DataSourceDietLocal {
    override fun getDefaultDietPricesByYearMap(): Map<Int, DesgloseDetallesDietas> {
        return defaultDietPricesByYearMap
    }

    override fun getPlantillaDietas(): Map<EnumDietaGeneral, List<EnumDietaDetalle>> {
        return PlantillaDietas.plantillaDietas
    }

    override fun getRawPlazaPrices(anio: Int): List<Double> {
        val precios = getPricesForYear(anio)
        return listOf(precios.plaNor, precios.plaAdr)
    }

    override fun getRawNacionalPrices(anio: Int): List<Double> {
        val precios = getPricesForYear(anio)
        return listOf(precios.nacCom, precios.nacCen, precios.nacDor, precios.nacDes)
    }

    override fun getRawADRPrices(anio: Int): List<Double> {
        val precios = getPricesForYear(anio)
        return listOf(precios.adrCom, precios.adrCen, precios.adrDor, precios.adrDes)
    }

    override fun getRawTIRPrices(anio: Int): List<Double> {
        val precios = getPricesForYear(anio)
        return listOf(precios.tirCom, precios.tirCen, precios.tirDor, precios.tirDes)
    }

    override fun getRawItalianaPrices(anio: Int): List<Double> {
        val precios = getPricesForYear(anio)
        return listOf(precios.itaCom, precios.itaCen, precios.itaDor, precios.itaDes)
    }

    override fun getRawAlemanaPrices(anio: Int): List<Double> {
        val precios = getPricesForYear(anio)
        return listOf(precios.aleCom, precios.aleCen, precios.aleDor, precios.aleDes)
    }

    /**
     * Función de ayuda que busca en el mapa los precios para un año concreto.
     */
    private fun getPricesForYear(year: Int): DesgloseDetallesDietas {
        return defaultDietPricesByYearMap[year]?: DesgloseDetallesDietas(
            plaNor = 0.0, plaAdr = 0.0,
            nacCom = 0.0, nacCen = 0.0, nacDor = 0.0, nacDes = 0.0,
            adrCom = 0.0, adrCen = 0.0, adrDor = 0.0, adrDes = 0.0,
            tirCom = 0.0, tirCen = 0.0, tirDor = 0.0, tirDes = 0.0,
            itaCom = 0.0, itaCen = 0.0, itaDor = 0.0, itaDes = 0.0,
            aleCom = 0.0, aleCen = 0.0, aleDor = 0.0, aleDes = 0.0
        )
    }
}


