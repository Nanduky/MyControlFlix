package com.nanduky.mycontrolflix.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import com.nanduky.mycontrolflix.ui.theme.MyTheme

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppDynamicBrush.kt
 * Fecha de creación: 28/08/2025 a las 12:36
 * Fecha de revisión: 13/12/2026
 *
 * Borde personalizado
 *
 */

// Estilo del border de varios colores
private val myBrushDark =
    Brush.linearGradient(
        listOf(Color.Yellow, Color.Red, Color.Green, Color.Red, Color.Yellow),
    )

// Estilo del border de negro
private val myBrushLight = SolidColor(Color.Black)

/**
 * Devuelve el Brush apropiado basado en sí el tema es oscuro.
 * Esta función no es Composable y puede ser llamada desde cualquier sitio
 * si ya se conoce el estado del tema.
 *
 * @param isDark True si el tema es oscuro, false en caso contrario.
 * @return El Brush correspondiente.
 */
fun getDynamicBrush(isDark: Boolean): Brush = if (isDark) myBrushDark else myBrushLight

/**
 * Un Composable que obtiene automáticamente el Brush dinámico
 * detectando el tema actual del sistema (`MyTheme.isDark`).
 *
 * @return El Brush correspondiente al tema del sistema.
 */

@Composable
fun rememberDynamicBrush(): Brush = getDynamicBrush(MyTheme.isDark)
