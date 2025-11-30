package com.nanduky.mycontrolflix.domain.usecase

import com.nanduky.mycontrolflix.data.local.model.DiaEntity
import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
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

    operator fun invoke(): Flow<List<DiaEntity>?> = flow {
        // Obtener la fecha más reciente de la base de datos
        val ultimaEntidad = repository.getUltimaFecha()

        if (ultimaEntidad == null) {
            emit(null) // Si no hay fecha, emitimos null
        } else {

            // Extraer la fecha de la entidad
            val fechaString = ultimaEntidad.fecha

            try {
                // Convertir la fecha a un objeto Date
                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val fechaConvertida = sdf.parse(fechaString)!!

                // Para extraer el mes y año de la fecha
                val calendar = Calendar.getInstance()
                calendar.time = (fechaConvertida)

                // Obtener el mes y año
                val mes = calendar.get(Calendar.MONTH) + 1
                val anio = calendar.get(Calendar.YEAR)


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
                e.printStackTrace() // Imprimimos el error para depurar
                emit(null)          // Emitimos null para que la UI muestre el error
            }
        }
    }.flowOn(Dispatchers.IO)
}