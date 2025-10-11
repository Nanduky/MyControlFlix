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


// Función para formatear hora (o devolver "" si no hay)

fun formatTime(time: TimeSelected?): String =
    time?.let {
        String.format(
            Locale.ROOT, "%02d:%02d", it.hour, it.minute
        )
    } ?: ""


