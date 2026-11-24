package com.nanduky.mycontrolflix.utils

import org.junit.Assert.assertEquals
import org.junit.Test

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: ToSpanishEuroFormatTest.kt
 * Fecha de creación: 24/11/2026 a las 16:01
 *
 */

class ToSpanishEuroFormatTest {
    @Test
    fun `toSpanishEuroFormat formatea numeros con dos decimales y simbolo euro`() {
        val precio = 15.0
        val resultado = precio.toSpanishEuroFormat()
        assertEquals("15,00 €", resultado)
    }

    @Test
    fun `toSpanishEuroFormat formatea miles con punto y decimales con coma`() {
        val total = 1250.75
        val resultado = total.toSpanishEuroFormat()
        assertEquals("1.250,75 €", resultado)
    }

    @Test
    fun `toSpanishEuroFormat formatea cero correctamente`() {
        val cero = 0.0
        val resultado = cero.toSpanishEuroFormat()
        assertEquals("0,00 €", resultado)
    }
}
