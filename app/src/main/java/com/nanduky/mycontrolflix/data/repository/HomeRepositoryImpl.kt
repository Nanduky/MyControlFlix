package com.nanduky.mycontrolflix.data.repository

import com.nanduky.mycontrolflix.data.local.dao.DiaDao
import com.nanduky.mycontrolflix.data.local.model.DiaEntity
import com.nanduky.mycontrolflix.data.mappers.toDomain
import com.nanduky.mycontrolflix.data.mappers.toEntity
import com.nanduky.mycontrolflix.domain.model.Dia
import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: HomeRepositoryImpl.kt
 * Fecha de creación: 02/11/2025 a las 16:13
 * Fecha de revisión: 25/12/2026
 *
 */

/**
 * Implementación del HomeRepository.
 * Utiliza el DiaDao para interactuar con la base de datos de Room.
 * @param diaDao El Data Access Object para la entidad Dia. Hilt se lo proporcionará.
 */
class HomeRepositoryImpl
    @Inject
    constructor(
        private val diaDao: DiaDao,
    ) : HomeRepository {
        /** Guarda un nuevo día o lo actualiza si ya existe. */
        override suspend fun saveDay(dia: Dia) {
            diaDao.upsertDia(dia.toEntity())
        }

        /** Recupera la fecha más reciente de la base de datos. */
        override suspend fun getUltimaFecha(): Dia? = diaDao.getUltimaFecha()?.toDomain()

        /** Recupera los años distintos con días trabajados registrados. */
        override fun getAniosConDiasGuardados(): Flow<List<Int>> = diaDao.getAniosConDiasGuardados()

        /** Devuelve un mapa (mes 1..12 -> días trabajados) para un año concreto. */
        override fun getDiasTrabajadosPorMes(anio: Int): Flow<Map<Int, Int>> =
            diaDao.getDiasTrabajadosPorMes(anio).map { lista ->
                lista.associate { it.mes to it.diasTrabajados }
            }

        /** Recupera todos los días de un mes y año específicos. */
        override fun getDiasDelMes(
            mes: Int,
            anio: Int,
        ): Flow<List<Dia>> =
            diaDao.getDiasDelMes(mes, anio).map { listaDeEntidades ->
                listaDeEntidades.map(DiaEntity::toDomain)
            }

        /** Obtiene un único día basado en su fecha para comprobar si un registro ya existe. */
        override suspend fun getDiaByFecha(fecha: String): Dia? = diaDao.getDiaByFecha(fecha)?.toDomain()

        /** Borra días de la base de datos basándose en una lista de fechas. */
        override suspend fun deleteDaysByDates(fechas: List<String>) {
            diaDao.deleteDiasByFechas(fechas)
        }

        /** Resetea los datos de una lista de días. */
        override suspend fun resetDaysByDates(fechas: List<String>) {
            diaDao.resetDiasByFechas(fechas)
        }

        override suspend fun getAllDias(): List<Dia> = diaDao.getAllDias().map { it.toDomain() }
    }
