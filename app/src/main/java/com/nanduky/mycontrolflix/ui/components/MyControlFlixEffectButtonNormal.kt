package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyControlFlixEffectButtonNormal.kt
 * Fecha de creación: 04/10/2025 a las 22:14
 *
 * Botón con el diseño de boton normal
 */



// Estilo Box botones normales
@Composable
fun MyControlFlixEffectButtonNormal(
    text: String,
    textColor: Color = MaterialTheme.colorScheme.onPrimary,
    colorDeFondo: Color = MaterialTheme.colorScheme.primary
) {
    MyStyledButton(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp),
        backgroundColor = colorDeFondo,
        textColor = textColor,
    )
}


