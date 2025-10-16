package com.nanduky.mycontrolflix.domain.usecase


/**
 * Autor: Fernando Piñón
 * Archivo: UseCaseHorasCalculator.kt
 * Fecha de creación: 23/07/2025 a las 15:48
 * Función que calcula las horas trabajadas
 *
 * Revisado
 */

interface UseCaseHorasCalculator {
    fun calcularTotalMinutosTrabajados(
        horaInicio: Int?, minutoInicio: Int?, horaFin: Int?, minutoFin: Int?
    ): Int?

    fun getTotalMinutesAsLong(
        horaInicio: Int?, minutoInicio: Int?, horaFin: Int?, minutoFin: Int?
    ): Long

    fun formatHorasTrabajadas(
        horaInicio: Int?,
        minutoInicio: Int?,
        horaFin: Int?,
        minutoFin: Int?,
        default: String = "00:00"
    ): String
}




