package com.nanduky.mycontrolflix.data.repository

import com.nanduky.mycontrolflix.data.local.dao.DiaDao
import com.nanduky.mycontrolflix.data.local.model.DiaEntity
import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: HomeRepositoryImpl.kt
 * Fecha de creación: 02/11/2025 a las 16:13
 *
 */


/**
 * Implementación del HomeRepository.
 * Utiliza el DiaDao para interactuar con la base de datos de Room.
 * @param diaDao El Data Access Object para la entidad Dia. Hilt se lo proporcionará.
 */
class HomeRepositoryImpl @Inject constructor(private val diaDao: DiaDao) : HomeRepository {
    override suspend fun upsertDia(dia: DiaEntity) {
        diaDao.upsertDia(dia)
    }
}

