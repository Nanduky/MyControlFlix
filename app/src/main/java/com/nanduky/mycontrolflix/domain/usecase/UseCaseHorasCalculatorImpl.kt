package com.nanduky.mycontrolflix.domain.usecase

import java.util.Locale
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseHorasCalculatorImpl.kt
 * Fecha de creación: 28/09/2025 a las 14:05
 *
 *
 * Revisado
 */

class UseCaseHorasCalculatorImpl @Inject constructor() : UseCaseHorasCalculator {
        override fun calcularTotalMinutosTrabajados(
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

    override fun getTotalMinutesAsLong(
        horaInicio: Int?,
        minutoInicio: Int?,
        horaFin: Int?,
        minutoFin: Int?
    ): Long {
        return calcularTotalMinutosTrabajados(horaInicio,minutoInicio,horaFin,minutoFin)?.toLong() ?: 0L
    }


    override fun formatHorasTrabajadas(
            horaInicio: Int?,
            minutoInicio: Int?,
            horaFin: Int?,
            minutoFin: Int?,
            default: String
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


