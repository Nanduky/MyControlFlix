package com.nanduky.mycontrolflix.domain.usecase

import android.util.Log
import com.nanduky.mycontrolflix.domain.model.Dia
import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseGetLastMonthData.kt
 * Fecha de creación: 15/11/2025 a las 20:59
 *
 */

/**
 * Caso de Uso encargado de obtener la lista de días correspondientes
 * al último mes registrado en la base de datos.
 */
class UseCaseGetLastMonthData @Inject constructor(
    private val repository: HomeRepository
) {
    /**
     * Ejecuta el caso de uso.
     *
     * Este méto.do recupera la fecha del último día registrado y, basándose en ella,
     * obtiene y emite todos los días correspondientes a ese mismo mes y año.
     *
     * @return Un [Flow] que emite:
     *         - Una `List<Dia>` si se encuentran datos para el último mes.
     *         - `null` si no hay ningún día registrado en la base de datos o si
     *           ocurre un error durante el proceso (ej. formato de fecha inválido).
     */
    operator fun invoke(): Flow<List<Dia>?> = flow {
        // Obtener la fecha más reciente de la base de datos
        val ultimaEntidad = repository.getUltimaFecha()

        if (ultimaEntidad == null) {
            emit(null) // Si no hay fecha, emitimos null
        } else {

            // Extraer la fecha de la entidad
            val fechaString = ultimaEntidad.fecha

            try {
                // Definir el formateador
                val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
                // 2. Convertir el String a un objeto LocalDate
                val ultimaFecha = LocalDate.parse(fechaString, formatter)

                // 3. Extraer mes y año directamente
                val mes = ultimaFecha.monthValue
                val anio = ultimaFecha.year


                // Obtener los días del mes
                val listaDeDias = repository.getDiasDelMes(mes, anio).firstOrNull()

                emit(listaDeDias)


            } catch (e: CancellationException) {
                // Si la excepción es de cancelación, la corrutina debe detenerse.
                // La relanzamos para que el sistema la gestione.
                throw e
            } catch (e: Exception) {
                // Para CUALQUIER OTRA excepción (SQLite, ParseException, etc.),
                // la consideramos un error de carga de datos.
                Log.e("UseCaseGetLastMonthData", "Error al procesar la fecha", e)
                emit(null)          // Emitimos null para que la UI muestre el error
            }
        }
    }.flowOn(Dispatchers.IO)
}