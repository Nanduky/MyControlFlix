package com.nanduky.mycontrolflix.domain.util

import junit.framework.TestCase.assertEquals
import org.junit.Before
import org.junit.Test

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: HorasCalculatorTest.kt
 * Fecha de creación: 28/01/2026 a las 18:53
 *
 */

class HorasCalculatorTest {

    private lateinit var horasCalculator: HorasCalculator

    @Before
    fun setUp() {
        // Crear una nueva instancia de HorasCalculator antes de cada prueba
        horasCalculator = HorasCalculator()
    }

    @Test
    fun `calcularTotalMinutosTrabajados con intervalo norma devuelve los minutos correctos`() {
        // Given (Dados)
        val horaInicio = 9
        val minutoInicio = 0
        val horaFin = 12
        val minutoFin = 15


        // When (Cuando)
        val totalMinutos =
            horasCalculator.calcularTotalMinutosTrabajados(
                horaInicio,
                minutoInicio,
                horaFin,
                minutoFin
            )

        // Then (Entonces)
        assertEquals(195, totalMinutos) // 195 minutos son 3 horas y 15 minutos
    }

    @Test
    fun `calcularTotalMinutosTrabajados con turno de noche (cruzando medianoche) devuelve los minutos correctos`() {
        // GIVEN
        val horaInicio = 22
        val minutoInicio = 0
        val horaFin = 1
        val minutoFin = 0

        // WHEN
        val totalMinutos = horasCalculator.calcularTotalMinutosTrabajados(
            horaInicio, minutoInicio, horaFin, minutoFin
        )

        // THEN
        assertEquals(180, totalMinutos) // De 22:00 a 01:00 van 3 horas = 180 minutos
    }

    @Test
    fun `calcularTotalMinutosTrabajados con datos nulos devuelve null`() {
        // WHEN
        val totalMinutos = horasCalculator.calcularTotalMinutosTrabajados(
            horaInicio = 8,
            minutoInicio = 0,
            horaFin = null, // Un parámetro nulo
            minutoFin = 30
        )

        // THEN
        assertEquals(null, totalMinutos)
    }

    @Test
    fun `calcularTotalMinutosTrabajados con intervalo de cero minutos devuelve 0`() {
        // WHEN
        val totalMinutos = horasCalculator.calcularTotalMinutosTrabajados(
            horaInicio = 10,
            minutoInicio = 15,
            horaFin = 10,
            minutoFin = 15
        )

        // THEN
        assertEquals(0, totalMinutos)
    }
}



