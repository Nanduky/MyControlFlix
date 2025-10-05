package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyControlFlixText
 * Fecha de creación: 28/08/2025 a las 9:17
 * Composable para las celdas de texto personalizados
 *
 * Revisado
 */


@Composable
fun MyControlFlixText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onPrimary,
    fontSize: TextUnit = 20.sp,
    fontWeight: FontWeight = FontWeight.Normal,
    textDecoration: TextDecoration? = null,
) {
    Text(
        text = text,
        modifier = modifier
            .wrapContentHeight(),
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        textAlign = TextAlign.Center,
        textDecoration = textDecoration,
    )
}


