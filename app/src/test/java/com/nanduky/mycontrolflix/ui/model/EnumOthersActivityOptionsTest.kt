package com.nanduky.mycontrolflix.ui.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: EnumOthersActivityOptionsTest.kt
 * Fecha de creación: 04/04/2026 a las 23:33
 *
 */

class EnumOthersActivityOptionsTest {
    @Test
    fun `cada valor de EnumOthersActivityOptions debe tener un recurso de string exclusivo y valido`() {
        val todosLosEnums = EnumOthersActivityOptions.entries
        val todosLosIds = todosLosEnums.map { it.stringResId }

        // 1. Verificamos que ninguno sea 0
        todosLosIds.forEach { resId ->
            assertTrue("El recurso ID de actividad no puede ser 0", resId > 0)
        }

        // 2. Verificamos que no haya duplicados por error de copy-paste
        assertEquals(
            "Hay recursos de string duplicados en las actividades",
            todosLosEnums.size,
            todosLosIds.toSet().size,
        )
    }
}
