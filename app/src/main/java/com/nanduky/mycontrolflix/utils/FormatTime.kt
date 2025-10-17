package com.nanduky.mycontrolflix.utils

import com.nanduky.mycontrolflix.view.screens.home.TimeSelected
import java.util.Locale


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: FormatTime.kt
 * Fecha de creación: 11/10/2025 a las 18:05
 *
 * Util para formatear la fecha y pasarla a un string
 */
/**
 * Formatea un objeto TimeSelected a un String HH:mm.
 * Si el objeto es nulo, devuelve el valor de fallback proporcionado.
 *
 * @param time El objeto TimeSelected? a formatear.
 * @param defaultString El String a devolver si time es null.
 * @return El tiempo formateado o el String por defecto.
 */

// Función para formatear hora (o devolver "" si no hay)

fun formatTime(time: TimeSelected?, defaultString: String): String {
    return (if (time != null) {
        String.format(
            Locale.ROOT, "%02d:%02d", time.hour, time.minute
        )
    } else {
        defaultString
    })
}



