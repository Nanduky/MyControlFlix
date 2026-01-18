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

    /** Recupera la fecha más reciente de la base de datos. */
    override suspend fun getUltimaFecha(): DiaEntity? {
        return diaDao.getUltimaFecha()
    }

    /** Recupera todos los días de un mes y año específicos. */
    override fun getDiasDelMes(mes: Int, anio: Int): Flow<List<DiaEntity>> {
        return diaDao.getDiasDelMes(mes, anio)
    }

    /** Obtiene un único día basado en su fecha para comprobar si un registro ya existe. */
    override suspend fun getDiaByFecha(fecha: String): DiaEntity? {
        return diaDao.getDiaByFecha(fecha)
    }

    /** Borra días de la base de datos basándose en una lista de fechas. */
    override suspend fun deleteDaysByDates(fechas: List<String>) {
        diaDao.deleteDiasByFechas(fechas)
    }

    /** Resetea los datos de una lista de días. */
    override suspend fun resetDaysByDates(fechas: List<String>) {
        diaDao.resetDiasByFechas(fechas)
    }
}

