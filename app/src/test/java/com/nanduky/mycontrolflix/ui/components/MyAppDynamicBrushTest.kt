package com.nanduky.mycontrolflix.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.robolectric.annotation.Config

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppDynamicBrushTest.kt
 * Fecha de creación: 07/02/2026 a las 12:45
 *
 */


class MyAppDynamicBrushTest {

    @Test
    @Config(qualifiers = "night")
    fun `myDynamicBrush devuelve el degradado en tema oscuro`() {
        // When: Llamamos a la función con isDark = true
        val brushResult = getDynamicBrush(isDark = true)

        // Then: Verificamos que NO es un SolidColor (es nuestro degradado)
        assertThat(brushResult).isNotInstanceOf(SolidColor::class.java)
    }

    @Test
    @Config(qualifiers = "notnight")
    fun `myDynamicBrush devuelve el SolidColor en tema claro`() {
        // When: Llamamos a la función con isDark = false
        val brushResult = getDynamicBrush(isDark = false)

        // Then: Verificamos que SÍ es un SolidColor y que es de color negro
        assertThat(brushResult).isInstanceOf(SolidColor::class.java)
        assertThat((brushResult as SolidColor).value).isEqualTo(Color.Black)
    }
}