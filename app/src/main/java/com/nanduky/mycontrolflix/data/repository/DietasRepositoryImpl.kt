package com.nanduky.mycontrolflix.data.repository

import com.nanduky.mycontrolflix.data.local.dao.DiaDao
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
    private val diaDao: DiaDao
) : DietasRepository {
    override suspend fun getPreciosDietas(anio: Int): DietasDelAnio {
// TODO: Implementar la lógica para leer los precios de las plantillas de dietas
        // desde una nueva tabla en la base de datos.
        // Por ahora, se devuelven datos vacíos para permitir que la app compile
        // y que el resto de funcionalidades no se rompan.

        // Obtener los precios crudos para es año especifico desde la DataSource
        val precioParaElAnio = mapOf(
            EnumDietaGeneral.PLAZA to emptyList<Double>(),
            EnumDietaGeneral.NACIONAL to emptyList<Double>(),
            EnumDietaGeneral.ADR to emptyList<Double>(),
            EnumDietaGeneral.TIR to emptyList<Double>(),
            EnumDietaGeneral.ITALIANA to emptyList<Double>(),
            EnumDietaGeneral.ALEMANA to emptyList<Double>(),
        )
        return dietasPorAnio(
            anio = anio,
            precios = precioParaElAnio
        )
    }
}

