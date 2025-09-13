package com.nanduky.mycontrolflix.domain.usecase

import java.util.Locale


/**
 * Autor: Fernando Piñón
 * Archivo: UseCaseHorasCalculator.kt
 * Fecha de creación: 23/07/2025 a las 15:48
 * Función que calcula las horas trabajadas
 *
 * Revisado
 */


class UseCaseHorasCalculator {
    fun calcularTotalMinutosTrabajados(
        horaInicio: Int?,
        minutoInicio: Int?,
        horaFin: Int?,
        minutoFin: Int?
    ): Int? {
        if (horaInicio == null || minutoInicio == null || horaFin == null || minutoFin == null) {
            return null
        }
        val inicio = horaInicio * 60 + minutoInicio
        val fin = horaFin * 60 + minutoFin

        return if (fin >= inicio) {
            fin - inicio
        } else {
            // Si la hora de fin es menor, se asume que ha pasado por la medianoche (trabajo nocturno)
            (24 * 60 - inicio) + fin
        }
    }


    fun formatHorasTrabajadas(
        horaInicio: Int?,
        minutoInicio: Int?,
        horaFin: Int?,
        minutoFin: Int?,
        default: String = "00:00"
    ): String {
        val totalMinutos =
            calcularTotalMinutosTrabajados(horaInicio, minutoInicio, horaFin, minutoFin)
        return totalMinutos?.let {
            val h = it / 60
            val m = it % 60
            String.format(Locale.ROOT, "%02d:%02d", h, m)
        } ?: default
    }

}


/*


fun calcularTotalMinutosTrabajados(
    horaInicio: Int?,
    minutoInicio: Int?,
    horaFin: Int?,
    minutoFin: Int?
): Int? {
    if (horaInicio == null || minutoInicio == null || horaFin == null || minutoFin == null) {
        return null
    }
    val inicio = horaInicio * 60 + minutoInicio
    val fin = horaFin * 60 + minutoFin

    return if (fin >= inicio) {
        fin - inicio
    } else {
        // Si la hora de fin es menor, se asume que ha pasado por la medianoche (trabajo nocturno)
        (24 * 60 - inicio) + fin
    }
}


fun formatHorasTrabajadas(
    horaInicio: Int?,
    minutoInicio: Int?,
    horaFin: Int?,
    minutoFin: Int?,
    default: String = "00:00"
): String {
    val totalMinutos = calcularTotalMinutosTrabajados(horaInicio, minutoInicio, horaFin, minutoFin)
    return totalMinutos?.let {
        val h = it / 60
        val m = it % 60
        String.format(Locale.ROOT, "%02d:%02d", h, m)
    } ?: default
}

 */