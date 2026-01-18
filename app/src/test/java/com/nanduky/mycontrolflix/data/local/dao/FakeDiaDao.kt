package com.nanduky.mycontrolflix.data.local.dao

import com.nanduky.mycontrolflix.data.local.model.DiaEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: FakeDiaDao.kt
 * Fecha de creación: 16/01/2026 a las 18:24
 *
 */


/**
 * Una implementación falsa (fake) de DiaDao para usar en tests unitarios.
 * Simula el comportamiento del DAO real usando una lista en memoria,
 */
class FakeDiaDao : DiaDao {

    // Nuestra "base de datos" falsa. Una simple lista mutable.
    private val dias = mutableListOf<DiaEntity>()

    /** Inserta o actualiza un día en la lista falsa. */
    override suspend fun upsertDia(dia: DiaEntity) {
        val diaExistente = dias.find { it.fecha == dia.fecha }
        if (diaExistente != null) {
            dias.remove(diaExistente)
        }
        dias.add(dia)
    }

    /** Busca la fecha más reciente de la DB con minutos trabajados */
    override suspend fun getUltimaFecha(): DiaEntity? {
        // Filtrar solo los días con minutos trabajados.
        val diasTrabajados = dias.filter { it.totalMinutos > 0 }
        // Encontrar el más reciente.
        return diasTrabajados.maxByOrNull { it.fecha.split("/").reversed().joinToString("-") }
    }

    /** Obtiene todos los días de un mes y año específicos. */
    override fun getDiasDelMes(month: Int, year: Int): Flow<List<DiaEntity>> {
        // Imitamos la query real: WHERE fecha LIKE '%/MM/YYYY'
        val mesFormateado = month.toString().padStart(2, '0')
        val sufijoFecha = "/$mesFormateado/$year"

        val diasDelMes = dias.filter { it.fecha.endsWith(sufijoFecha) }

        return flow { emit(diasDelMes) }
    }

    /** Comprueba si un día existe en la base de datos. */
    override suspend fun getDiaByFecha(fecha: String): DiaEntity? {
        return dias.find { it.fecha == fecha }
    }

    /** Borra días de la base de datos basándose en una lista de fechas. */
    override suspend fun deleteDiasByFechas(fechas: List<String>) {
        dias.removeIf { it.fecha in fechas }
    }

    /** Resetea los datos de una lista de días a sus valores por defecto, manteniendo la fecha y el día de la semana. */
    override suspend fun resetDiasByFechas(fechas: List<String>) {
        val diasAResetear = dias.filter { it.fecha in fechas }
        for (dia in diasAResetear) {
            val diaReseteado = dia.copy(
                esAdr = false,
                horaInicio = "",
                horaFinal = "",
                totalMinutos = 0,
                desayuno = 0.0, // La entidad es Double
                comida = 0.0,
                cena = 0.0,
                dormir = 0.0,
                extras = 0.0, // La entidad es Double también
                totalDietas = 0.0
                // OJO: Tu query de Room resetea más campos (es_adr, etc.)
                // Hay que asegurarse que el .copy() los incluya todos a su valor por defecto.
            )
            upsertDia(diaReseteado)
        }
    }
}





