package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppDynamicBrush.kt
 * Fecha de creación: 28/08/2025 a las 12:36
 * Borde personalizado
 *
 * Revisado
 */


// Estilo del border de varios colores
private val MyBrushDark = Brush.linearGradient(
    listOf(Color.Yellow, Color.Red, Color.Green, Color.Red, Color.Yellow)
)

@Composable
fun MyDynamicBrush(): Brush {
    val isDark = isSystemInDarkTheme()
    return if (isDark) {
        MyBrushDark
    } else {
        SolidColor(Color.Black)
    }
}