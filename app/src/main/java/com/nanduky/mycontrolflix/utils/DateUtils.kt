package com.nanduky.mycontrolflix.utils


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DateUtils.kt
 * Fecha de creación: 17/11/2025 a las 21:48
 *
 */


import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Convierte un String de fecha en formato "dd/MM/yyyy" al nombre del día de la semana en español.
 * Pone la primera letra en mayúscula (ej. "Lunes").
 *
 * @return El nombre del día de la semana o un String vacío si el formato es incorrecto.
 */
fun String.toDayOfWeekName(): String {
    // Si el string de la fecha está vacío, no hacemos nada.
    if (this.isBlank()) return ""

    return try {
        // Este es el formato que esperamos recibir: "dd/MM/yyyy"
        val parser = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        // Este es el formato que queremos obtener: "EEEE" (nombre completo del día)
        val formatter = SimpleDateFormat("EEEE", Locale.getDefault())

        val date = parser.parse(this)
        formatter.format(date!!).replaceFirstChar { it.uppercase() }
    } catch (_: Exception) {
        // Si hay cualquier error al parsear la fecha, devolvemos un string vacío
        // para no romper la app.
        ""
    }
}
