package com.nanduky.mycontrolflix.ui.theme

import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppModifiers.kt
 * Fecha de creación: 05/10/2025 a las 16:42
 *
 *
 * Funciones de extensión para los modifiers
 */

/**
 * Aplica un borde personalizado a un Modifier.
 * Esta es una función de extensión no-composable para un rendimiento óptimo.
 *
 * @param shape La forma del borde.
 * @param brush El pincel (color o degradado) a usar para el borde.
 * @param width El grosor del borde. Por defecto usa `Dimens.BorderThin`.
 */
fun Modifier.dynamicBorder( // Renombrado a minúsculas, convención de Kotlin
    shape: Shape,
    brush: Brush,
    width: Dp = Dimens.BorderThin,
): Modifier =
    this.border(
        width = width,
        shape = shape,
        brush = brush,
    )

