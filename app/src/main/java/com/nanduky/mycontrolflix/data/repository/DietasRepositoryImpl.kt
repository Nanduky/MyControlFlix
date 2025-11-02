package com.nanduky.mycontrolflix.data.repository

import com.nanduky.mycontrolflix.carpetabasuraparaborrar.datasource.DataSourceDietLocal
import com.nanduky.mycontrolflix.data.mapper.dietasPorAnio
import com.nanduky.mycontrolflix.domain.model.DietasDelAnio
import com.nanduky.mycontrolflix.domain.model.EnumDietaGeneral
import com.nanduky.mycontrolflix.domain.repository.DietasRepository
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietasRepositoryImpl.kt
 * Fecha de creación: 27/09/2025 a las 21:23
 *
 * repositorio de dietas que coordina la obtención de datos
 */
/**
 * Implementación del repositorio de dietas que coordina la obtención de datos
 * desde la fuente de datos local y los mapea a objetos de dominio.
 */
class DietasRepositoryImpl @Inject constructor(
    private val localDataSource: DataSourceDietLocal
) : DietasRepository {
    override suspend fun getPreciosDietas (anio: Int): DietasDelAnio {

        // Obtener los precios crudos para es año especifico desde la DataSource
        val precioParaElAnio = mapOf(
            EnumDietaGeneral.PLAZA to localDataSource.getRawPlazaPrices(anio),
            EnumDietaGeneral.NACIONAL to localDataSource.getRawNacionalPrices(anio),
            EnumDietaGeneral.ADR to localDataSource.getRawADRPrices(anio),
            EnumDietaGeneral.TIR to localDataSource.getRawTIRPrices(anio),
            EnumDietaGeneral.ITALIANA to localDataSource.getRawItalianaPrices(anio),
            EnumDietaGeneral.ALEMANA to localDataSource.getRawAlemanaPrices(anio)
        )
        return dietasPorAnio(
            anio = anio,
            precios = precioParaElAnio
        )
    }
}

