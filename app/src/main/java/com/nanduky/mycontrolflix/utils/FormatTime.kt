package com.nanduky.mycontrolflix.utils

import com.nanduky.mycontrolflix.view.screens.home.TimeSelected
import java.util.Locale

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: FormatTime.kt
 * Fecha de creación: 11/10/2025 a las 18:05
 * Fecha de revisión: 12/04/2026
 *
 * Util para formatear la fecha y pasarla a un string
 */

/**
 * Formatea un objeto TimeSelected a un String HH:mm.
 * Si el objeto es nulo, devuelve el valor de fallback proporcionado.
 *
 * @return El tiempo formateado o el String por defecto.
 */

object TimeConstants {
    const val TIME_PATTERN = "%02d:%02d"
    const val DEFAULT_TIME = "00:00"
}

// Función para formatear hora (o devolver "" si no hay)
fun formatTime(
    time: TimeSelected?,
    defaultString: String,
): String =
    if (time != null) {
        String.format(
            Locale.ROOT,
            format = TimeConstants.TIME_PATTERN,
            time.hour,
            time.minute,
        )
    } else {
        defaultString
    }

/**
 * Formatea un total de minutos (Long) a un String con formato "HH:mm".
 *
 * @param totalMinutes Los minutos totales a formatear.
 * @return El tiempo formateado como "HH:mm". Devuelve "00:00" si los minutos son 0 o menos.
 */
fun formatTotalMinutes(totalMinutes: Long): String =
    if (totalMinutes > 0) {
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        String.format(Locale.ROOT, TimeConstants.TIME_PATTERN, hours, minutes)
    } else {
        TimeConstants.DEFAULT_TIME // Devuelve un valor por defecto consistente
    }

/**
 * Formatea un número Double a un String con dos decimales, usando la configuración
 * local para la coma o el punto decimal.
 *
 * Ejemplo: 58.2799 -> "58,28" (en España)
 * Ejemplo: 58.2799 -> "58.28" (en EEUU)
 */
fun Double.dosDecimales(): String = String.format(Locale.getDefault(), "%.2f", this)
