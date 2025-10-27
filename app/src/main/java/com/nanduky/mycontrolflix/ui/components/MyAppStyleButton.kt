package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.nanduky.mycontrolflix.ui.theme.Dimens


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppStyleButton.kt
 * Fecha de creación: 04/10/2025 a las 22:14
 *
 * Botón con el diseño de boton normal
 */



// Estilo Box botones normales
@Composable
fun MyAppStyleButton(
    text: String,
    textColor: Color = MaterialTheme.colorScheme.onPrimary,
    fontSize: TextUnit = Dimens.FontSizeMedium,
    backgroundColor: Color = MaterialTheme.colorScheme.primary,
    fontWeight: FontWeight = FontWeight.Normal,
) {
    MyAppStyleButtonBase(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp),
        backgroundColor = backgroundColor,
        textColor = textColor,
        fontSize = fontSize,
        fontWeight = fontWeight
    )
}


