package com.nanduky.mycontrolflix.utils


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DateUtils.kt
 * Fecha de creación: 17/11/2025 a las 21:48
 *
 */


import java.util.Calendar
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

/**
 * Devuelve el día de la semana como un número (Calendar.MONDAY, Calendar.SUNDAY, etc.).
 * Es ideal para lógicas que no deben depender del idioma.
 */
fun String.getDayOfWeekAsInt(): Int {
    if (this.isBlank()) return -1 // Valor inválido

    return try {
        val parser = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val date = parser.parse(this)!!
        val calendar = Calendar.getInstance()
        calendar.time = date
        calendar.get(Calendar.DAY_OF_WEEK)
    } catch (_: Exception) {
        -1
    }
}