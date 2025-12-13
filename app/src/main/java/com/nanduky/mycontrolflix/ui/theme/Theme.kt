package com.nanduky.mycontrolflix.ui.theme

import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// ---------------------------------------------------------------------------------
// Paletas de colores estándar de Material Design (esto ya lo tenías bien)
// ---------------------------------------------------------------------------------
private val DarkColorScheme = darkColorScheme(
    primary = MyBlue20,
    onPrimary = Color.White,
    secondary = MyBlue10,
    onSecondary = Color.White,
    onTertiary = MyGray50,
    surfaceVariant = Color.Blue,
    background = Color.Black,
    onBackground = Color.White,
    surface = MyBlue10,
    onSurface = Color.White

    )

private val LightColorScheme = lightColorScheme(
    primary = MyGray90,
    onPrimary = Color.Black,
    secondary = MyGray95,
    onSecondary = Color.Black,
    onTertiary = MyGray50,
    surfaceVariant = Color.Black,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color.Gray,
    onSurface = Color.Black
    )

// ---------------------------------------------------------------------------------
// Definición de nuestros colores personalizados (ESTO ES LO QUE FALTABA)
// ---------------------------------------------------------------------------------


// Primero, creamos una clase para agrupar nuestros colores.
data class CustomColors(
    val success: Color,
    val textOnSelection: Color
    // Aquí podrías añadir más colores en el futuro, como `error`, `warning`, etc.
)

// Segundo, definimos los valores para el tema CLARO.
val lightCustomColors = CustomColors(
    success = Color(0xFF4CAF50), // Un verde estándar y visible para fondos claros.
    textOnSelection = Color(0xFF212121)// Un gris muy oscuro, casi negro
)

// Tercero, definimos los valores para el tema OSCURO.
val darkCustomColors = CustomColors(
    success = Color(0xFF06F00C), // Un verde más brillante para que destaque en fondos oscuros.
    textOnSelection = Color(0xFF06F00C)
)

// Cuarto, creamos el "transportador" (CompositionLocal) que llevará los colores por la app.
// Le damos `lightCustomColors` como valor por defecto.
val LocalCustomColors = staticCompositionLocalOf { lightCustomColors }


// ---------------------------------------------------------------------------------
// El `Composable` del tema principal
// -------------------------------------------------------------------------------
@Composable
fun MyControlFlixTheme(
    darkTheme: Boolean = true, // Todo Bloqueado temporalmente a tema oscura
    //darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val customColors = if (darkTheme) darkCustomColors else lightCustomColors

    CompositionLocalProvider(LocalCustomColors provides customColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = shapes,
            content = content
        )
    }

}

// ---------------------------------------------------------------------------------
// Nuestro objeto de acceso rápido
// ---------------------------------------------------------------------------------
object MyTheme {
    val colors: ColorScheme
        @Composable
        get() = MaterialTheme.colorScheme

    val customColors: CustomColors
        @Composable
        get() = LocalCustomColors.current

    val success: Color
    @Composable
    get() = LocalCustomColors.current.success

    val textOnSelection: Color
    @Composable
    get() = LocalCustomColors.current.textOnSelection

}



