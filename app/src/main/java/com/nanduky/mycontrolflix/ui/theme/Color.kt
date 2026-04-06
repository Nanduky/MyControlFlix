package com.nanduky.mycontrolflix.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: Color.kt
 * Fecha de revisión: 06/04/2026
 *
 */

// Mi paleta de colores

// ===========================
// Paleta azul personalizada
// ===========================
val MyBlue20 = Color(0xFF55199E) // Fondo botones, esfera TimePicker, botones dialogo
val MyBlue10 = Color(0xFF29084E) // Fondo labels, radiobuttons, menú lateral

// ===========================
// Texto y selección
// ===========================
val MyGray50 = Color(0xFF7A7878) // Hora/minuto sin focus
val MyGray90 = Color(0xFFB3B0B0) // Texto secundario menú
val MyGray95 = Color(0xFFE8DFDF) // Texto secundario menú

// ---------------------------------------------------------------------------------
// Definición de nuestros colores personalizados
// ---------------------------------------------------------------------------------

// Primero, creamos una clase para agrupar nuestros colores.
data class CustomColors(
    val success: Color,
    val textOnSelection: Color,
    // Aquí podrías añadir más colores en el futuro, como `error`, `warning`, etc.
)

// Segundo, definimos los valores para el tema CLARO.
val lightCustomColors = CustomColors(
    success = Color(0xFF4CAF50), // Un verde estándar y visible para fondos claros.
    textOnSelection = Color(0xFF212121) // Un gris muy oscuro, casi negro
)

// Tercero, definimos los valores para el tema OSCURO.
val darkCustomColors = CustomColors(
    success = Color(0xFF06F00C), // Un verde más brillante para que destaque en fondos oscuros.
    textOnSelection = Color(0xFF06F00C),
)

// Cuarto, creamos el "transportador" (CompositionLocal) que llevará los colores por la app.
// Le damos `lightCustomColors` como valor por defecto.
val LocalCustomColors = staticCompositionLocalOf { lightCustomColors }
