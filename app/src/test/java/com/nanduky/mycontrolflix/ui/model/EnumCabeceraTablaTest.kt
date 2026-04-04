package com.nanduky.mycontrolflix.ui.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: EnumCabeceraTablaTest.kt
 * Fecha de creación: 04/04/2026 a las 22:47
 *
 */

class EnumCabeceraTablaTest {
    @Test
    fun `cada valor de EnumCabeceraTabla debe tener un recurso de string exclusivo y valido`() {
        val todosLosEnums = EnumCabeceraTabla.entries
        val todosLosIds = todosLosEnums.map { it.stringResId }

        // Verificamos que ninguno sea 0
        todosLosIds.forEach { resId ->
            assertTrue("El recurso ID de cabecera no puede ser 0", resId > 0)
        }

        // Verificamos que no haya duplicados
        assertEquals(
            "Hay recursos de string duplicados en las cabeceras",
            todosLosEnums.size,
            todosLosIds.toSet().size,
        )
    }
}
