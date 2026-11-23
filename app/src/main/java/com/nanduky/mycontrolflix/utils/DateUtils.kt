package com.nanduky.mycontrolflix.utils

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DateUtils.kt
 * Fecha de creación: 17/11/2025 a las 21:48
 * Fecha de revisión: 22/11/2026
 *
 */

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/**
 * Constantes para el manejo de fechas en la aplicación.
 */
object DateConstants {
    const val DATE_PATTERN = "dd/MM/yyyy"
    const val EMPTY_DATE_NAME = ""
    const val INVALID_DAY_INT = -1
}

// Definimos el formateador una sola vez para reutilizarlo
private val dateFormatter = DateTimeFormatter.ofPattern(DateConstants.DATE_PATTERN)

/**
 * Convierte un String de fecha al nombre del día de la semana.
 *
 * @param locale El idioma a usar. Por defecto usa el del sistema.
 */
fun String.toDayOfWeekName(locale: Locale = Locale.getDefault()): String {
    // Si el string de la fecha está vacío, no hacemos nada.
    if (this.isBlank()) return DateConstants.EMPTY_DATE_NAME

    return try {
        val date = LocalDate.parse(this, dateFormatter)
        date.dayOfWeek
            .getDisplayName(TextStyle.FULL, locale)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
    } catch (_: Exception) {
        DateConstants.EMPTY_DATE_NAME
    }
}

/**
 * Devuelve el día de la semana como un número (1 = Lunes, 7 = Domingo) según ISO-8601.
 * Es ideal para lógicas que no deben depender del idioma.
 */
fun String.getDayOfWeekAsInt(): Int {
    if (this.isBlank()) return DateConstants.INVALID_DAY_INT

    return try {
        val date = LocalDate.parse(this, dateFormatter)
        date.dayOfWeek.value
    } catch (_: Exception) {
        DateConstants.INVALID_DAY_INT
    }
}
