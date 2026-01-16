package com.nanduky.mycontrolflix.data.repository

import com.nanduky.mycontrolflix.data.local.dao.DiaDao
import com.nanduky.mycontrolflix.data.local.model.DiaEntity
import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import kotlinx.coroutines.flow.Flow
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

    /** Guarda un nuevo día o lo actualiza si ya existe. */
    override suspend fun saveDay(dia: DiaEntity) {
        diaDao.upsertDia(dia)
    }

    override suspend fun getUltimaFecha(): DiaEntity? {
        return diaDao.getUltimaFecha()
    }

    override fun getDiasDelMes(mes: Int, anio: Int): Flow<List<DiaEntity>> {
        return diaDao.getDiasDelMes(mes, anio)
    }

    override suspend fun getDiaByFecha(fecha: String): DiaEntity? {
        return diaDao.getDiaByFecha(fecha)
    }

    override suspend fun deleteDaysByDates(fechas: List<String>) {
        diaDao.deleteDiasByFechas(fechas)
    }

    override suspend fun resetDaysByDates(fechas: List<String>) {
        diaDao.resetDiasByFechas(fechas)
    }
}

