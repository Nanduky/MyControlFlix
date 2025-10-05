package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nanduky.mycontrolflix.view.utils.dynamicBrush


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyStyledButton.kt
 * Fecha de creación: 04/10/2025 a las 22:32
 *
 * Boton al que llamaran los otros para darle el
 * estilo que deseen
 */

@Composable
fun MyStyledButton(
    text: String,
    modifier: Modifier, // El tamaño y otras cosas vendrán por aquí
    backgroundColor: Color,
    textColor: Color
) {
    MyControlFlixText(
        text = text,
        modifier = modifier
            .background(backgroundColor)
            .clip(MaterialTheme.shapes.small)
            .border(
                width = 1.dp,
                shape = MaterialTheme.shapes.small,
                brush = dynamicBrush()
            ),
        fontSize = 20.sp,
        color = textColor
    )
}