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
import androidx.compose.ui.unit.dp
import com.nanduky.mycontrolflix.ui.theme.Dimens

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppGridCell.kt
 * Fecha de creación: 07/10/2025 a las 22:30
 *
 * Contenedor simple para una celda de un Grid.
 * Es un Box con fondo y texto centrado, SIN PADDINGS INTERNOS
 */

/**
 * Componente personalizado para una celda de un Grid.
 *
 * @param text Texto a mostrar en la celda.
 * @param modifier Modificadores para personalizar la apariencia de la celda.
 * @param backgroundColor Color de fondo de la celda.
 * @param textColor Color del texto de la celda.
 * @param fontWeight Estilo del texto (bold, italic, etc).
 *
 */

@Composable
fun MyAppGridCell(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color, // Hacemos que el color de fondo sea obligatorio
    textColor: Color,       // y el color del texto también
    fontWeight: FontWeight = FontWeight.Normal
) {
    Box(
        modifier = modifier
            .fillMaxWidth() // Ocupa to.do el ancho de la celda
            .height(50.dp) // Mantiene la altura estándar
            .background(backgroundColor),
        contentAlignment = Alignment.Center // Centra el texto perfectamente
    ) {
        // Usamos nuestro componente base de texto
        MyAppText(
            text = text,
            color = textColor,
            fontSize = Dimens.FontSizeNormal, // Podríamos usar Dimens aquí también
            fontWeight = fontWeight
        )
    }
}