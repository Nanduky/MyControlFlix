package com.nanduky.mycontrolflix.utils

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DateUtilsTest.kt
 * Fecha de creación: 12/04/2026
 * Fecha de revisión: 22/11/2026
 *
 */

class DateUtilsTest {
    @Test
    fun `toDayOfWeekName devuelve Domingo para el dia de hoy`() {
        // 12/04/2026 es Domingo
        val fecha = "12/04/2026"
        // Blindaje: Usamos forLanguageTag para evitar el constructor obsoleto (deprecated)
        val resultado = fecha.toDayOfWeekName(Locale.forLanguageTag("es-ES"))
        assertEquals("Domingo", resultado)
    }

    @Test
    fun `toDayOfWeekName devuelve Monday para un lunes en ingles`() {
        val fecha = "13/04/2026"
        val resultado = fecha.toDayOfWeekName(Locale.ENGLISH)
        assertEquals("Monday", resultado)
    }

    @Test
    fun `getDayOfWeekAsInt devuelve 7 para un domingo`() {
        val fecha = "12/04/2026"
        // Según ISO-8601: 1=Lunes, 7=Domingo
        assertEquals(7, fecha.getDayOfWeekAsInt())
    }

    @Test
    fun `getDayOfWeekAsInt devuelve 6 para un sabado`() {
        val fecha = "11/04/2026"
        assertEquals(6, fecha.getDayOfWeekAsInt())
    }

    @Test
    fun `fecha vacia o invalida devuelve constantes de error`() {
        // Blindaje MGU-T: Comprobamos contra las constantes de DateConstants
        assertEquals(DateConstants.EMPTY_DATE_NAME, "".toDayOfWeekName())
        assertEquals(DateConstants.INVALID_DAY_INT, "esto-no-es-una-fecha".getDayOfWeekAsInt())
    }
}
