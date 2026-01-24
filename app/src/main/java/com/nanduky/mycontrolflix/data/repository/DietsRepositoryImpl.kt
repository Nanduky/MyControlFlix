package com.nanduky.mycontrolflix.data.repository

import com.nanduky.mycontrolflix.data.local.dao.DietDao
import com.nanduky.mycontrolflix.data.local.mappers.toDomain
import com.nanduky.mycontrolflix.data.local.model.DietEntity
import com.nanduky.mycontrolflix.domain.model.Diet
import com.nanduky.mycontrolflix.domain.repository.DietsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietRepositoryImpl.kt
 * Fecha de creación: 25/09/2025 a las 19:55
 *
 * Actúa como intermediario entre los casos de uso y la fuente de datos local
 */

/**
 * Implementación del repositorio de dietas.
 * Actúa como intermediario entre los casos de uso y la fuente de datos local.
 */
class DietsRepositoryImpl @Inject constructor(
    private val dietDao: DietDao
) : DietsRepository {


    override fun getAvailableYears(): Flow<List<Int>> {
        return dietDao.getAvailableYears()
    }

    override fun getDietsByYear(year: Int): Flow<List<Diet>> {
        return dietDao.getDietsByYear(year).map { entities ->
            entities.map(DietEntity::toDomain)
        }
    }

    override suspend fun getPrice(
        query: DietsRepository.DietPriceQuery
    ): Double? {
        return dietDao.getPrice(
            query.anio,
            query.ambito,
            query.tipoDieta,
            query.esAdr
        )
    }
}



