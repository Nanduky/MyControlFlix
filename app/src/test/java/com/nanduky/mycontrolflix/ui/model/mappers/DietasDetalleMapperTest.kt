package com.nanduky.mycontrolflix.ui.model.mappers

import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import org.junit.Assert
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietasDetalleMapperTest.kt
 * Fecha de creación: 04/04/2026 a las 22:06
 *
 */

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DietasDetalleMapperTest {
    @Test
    fun `cada valor de EnumDietaDetalle debe tener un recurso de string exclusivo y valido`() {
        // 1. Obtenemos todos los casos del Enum
        val todosLosEnums = EnumDietaDetalle.entries

        // 2. Mapeamos cada uno a su stringResId
        val todosLosIds = todosLosEnums.map { it.stringResId }

        // 3. Verificamos que ninguno sea 0 (todos deben tener un R.string)
        todosLosIds.forEach { resId ->
            Assert.assertTrue("El recurso ID no puede ser 0", resId > 0)
        }

        // 4. Verificamos que no haya duplicados (cada dieta su propio texto)
        // set.size elimina duplicados, si el tamaño cambia es que había repetidos
        Assert.assertEquals(
            "Hay recursos de string duplicados en el mapper",
            todosLosEnums.size,
            todosLosIds.toSet().size,
        )
    }
}
