package com.nanduky.mycontrolflix.ui.components


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.nanduky.mycontrolflix.ui.theme.Dimens

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppGridCell.kt
 * Fecha de creación: 07/10/2025 a las 22:30
 */

/**
 * Componente personalizado para una celda de un Grid.
 *
 * @param text Texto a mostrar en la celda.
 * @param modifier Modificadores para personalizar la apariencia de la celda.
 * @param backgroundColor Color de fondo de la celda.
 * @param textColor Color del texto de la celda.
 * @param fontSize Tamaño de la fuente del texto. Usa Dimens.FontSizeNormal por defecto.
 * @param fontWeight Estilo del texto (bold, italic, etc).
 *
 */
@Composable
fun MyAppGridCell(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = Dimens.FontSizeNormal,
    fontWeight: FontWeight = FontWeight.Normal
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        MyAppText(
            text = text,
            color = textColor,
            fontSize = fontSize,
            fontWeight = fontWeight
        )
    }
}