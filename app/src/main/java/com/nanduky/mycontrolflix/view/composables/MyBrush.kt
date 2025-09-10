package com.nanduky.mycontrolflix.view.composables

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyBrush
 * Fecha de creación: 28/08/2025 a las 12:36
 * Borde personalizado
 */


// Estilo del border de varios colores
val MyBrushDark = Brush.linearGradient(
    listOf(Color.Yellow, Color.Red, Color.Green, Color.Red, Color.Yellow)
)

val MyBrushLight = Brush.linearGradient(
    listOf(Color.Cyan, Color.Magenta, Color.Blue, Color.Magenta, Color.Cyan)
)

@Composable
fun dynamicBrush(): Brush {
    val isDark = isSystemInDarkTheme()
    return if (isDark) {
        MyBrushDark
    } else {
        SolidColor(Color.Black)
    }
}