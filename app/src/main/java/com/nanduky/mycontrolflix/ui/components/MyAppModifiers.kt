package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppModifiers.kt
 * Fecha de creación: 05/10/2025 a las 16:42
 *
 *
 * Funciones de extensión para los modifiers
 */
 
@Composable
fun Modifier.myDynamicBorder(shape: Shape): Modifier{
    return this.border(
        width = 0.4.dp,
        shape = shape,
        brush = myDynamicBrush()
    )
}

