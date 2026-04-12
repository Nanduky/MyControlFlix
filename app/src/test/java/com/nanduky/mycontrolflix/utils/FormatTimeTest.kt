package com.nanduky.mycontrolflix.utils

import com.nanduky.mycontrolflix.view.screens.home.TimeSelected
import org.junit.Assert.assertEquals
import org.junit.Test

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: FormatTimeTest.kt
 * Fecha de creación: 12/04/2026 a las 19:43
 *
 */

class FormatTimeTest {
    @Test
    fun `formatTotalMinutes convierte minutos a formato HH mm correctamente`() {
        val minutosTotales = 125L // 2 horas y 5 minutos
        val resultado = formatTotalMinutes(minutosTotales)
        assertEquals("02:05", resultado)
    }

    @Test
    fun `formatTotalMinutes devuelve 00 00 si los minutos son cero o negativos`() {
        assertEquals("00:00", formatTotalMinutes(0))
        assertEquals("00:00", formatTotalMinutes(-10))
    }

    @Test
    fun `dosDecimales formatea el numero con dos digitos tras la coma`() {
        val importe = 58.2799
        val resultado = importe.dosDecimales()

        // Si tu sistema está en Español, el resultado será "58,28"
        // Si estuviera en Inglés, sería "58.28"
        // Como estamos en España:
        assertEquals("58,28", resultado)
    }

    @Test
    fun `formatTime devuelve la hora formateada correctamente con ceros`() {
        val time = TimeSelected(hour = 8, minute = 5)
        val resultado = formatTime(time, "00:00")
        assertEquals("08:05", resultado)
    }

    @Test
    fun `formatTime devuelve el string por defecto cuando la entrada es nula`() {
        val time = null
        val resultado = formatTime(time, "00:00")
        assertEquals("00:00", resultado)
    }
}
