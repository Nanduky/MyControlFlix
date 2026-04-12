package com.nanduky.mycontrolflix.utils

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DateUtils.kt
 * Fecha de creación: 17/11/2025 a las 21:48
 * Fecha de revisión: 12/04/2026
 *
 */

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

// Definimos el formateador una sola vez para reutilizarlo
private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

/**
 * Convierte un String de fecha al nombre del día de la semana.
 *
 * @param locale El idioma a usar. Por defecto usa el del sistema.
 */
fun String.toDayOfWeekName(locale: Locale = Locale.getDefault()): String {
    // Si el string de la fecha está vacío, no hacemos nada.
    if (this.isBlank()) return ""

    return try {
        val date = LocalDate.parse(this, dateFormatter)
        date.dayOfWeek
            .getDisplayName(TextStyle.FULL, locale)
            .replaceFirstChar { it.uppercase() }
    } catch (_: Exception) {
        ""
    }
}

/**
 * Devuelve el día de la semana como un número (Calendar.MONDAY, Calendar.SUNDAY, etc.). <- esto ya no es correcto
 * Es ideal para lógicas que no deben depender del idioma.
 */
fun String.getDayOfWeekAsInt(): Int {
    if (this.isBlank()) return -1

    return try {
        val date = LocalDate.parse(this, dateFormatter)
        date.dayOfWeek.value
    } catch (_: Exception) {
        -1
    }
}
