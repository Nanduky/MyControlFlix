package com.nanduky.mycontrolflix.ui.theme

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsControllerCompat

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: ColorBarraEstado.kt
 * Fecha de revisión: 06/04/2026
 *
 *controlar si los iconos de la barra de estado (hora, batería, etc.) deben ser oscuros o claros.
 */

@Suppress("DEPRECATION")
@Composable
fun SetStatusBarColor(
    color: Color,
    darkIcons: Boolean,
) {
    // Usa LocalView.current para obtener el contexto de la vista actual,
    // lo que es más seguro para WindowInsetsControllerCompat
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window
        window?.let {
            // Solo establece el color y el estilo de los iconos
            it.statusBarColor = color.toArgb()
            WindowInsetsControllerCompat(it, view).isAppearanceLightStatusBars = darkIcons
        }
    }
}
