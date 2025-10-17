package com.nanduky.mycontrolflix.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Mi paleta de colores

// ===========================
// Paleta azul personalizada
// ===========================
val MyBlue20 = Color(0xFF55199E)   // Fondo botones, esfera TimePicker, botones dialogo
val MyBlue10 = Color(0xFF29084E)   // Fondo labels, radiobuttons, menú lateral

// ===========================
// Texto y selección
// ===========================
val MyGray50 = Color(0xFF7A7878)   // Hora/minuto sin focus
val MyGray90 = Color(0xFFB3B0B0)   // Texto secundario menú
val MyGray95 = Color(0xFFE8DFDF)   // Texto secundario menú


// Colores que so especiales y no encajan con el ColorScheme estándar
data class CustomColors(
    val success: Color = Color.Unspecified
)

// Colores personalizados para el tema oscuro
val darkCustomColors = CustomColors(
    success = Color(0xFF69C845) // Un verde agradable y legible sobre tu MyBlue20
)

// Colores personalizados para el tema claro (si los necesitas en el futuro)
val lightCustomColors = CustomColors(
    success = Color(0xFF1D6420) // Un verde más oscuro para fondos claros
)


// Crea un CompositionLocal para poder acceder a estos colores desde cualquier Composable
val LocalCustomColors = staticCompositionLocalOf { CustomColors() }


