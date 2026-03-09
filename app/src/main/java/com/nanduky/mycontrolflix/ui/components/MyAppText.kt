package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import com.nanduky.mycontrolflix.ui.theme.Dimens

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppText.kt
 * Fecha de creación: 28/08/2025 a las 9:17
 * Composable para las celdas de texto personalizados
 *
 */

/**
 * Composable de texto personalizado para la aplicación.
 * Centraliza el estilo de los textos y asegura la consistencia visual.
 *
 * @param text El contenido a mostrar.
 * @param modifier Modificadores para el layout.
 * @param color Color del texto (por defecto el del contenido local).
 * @param fontSize Tamaño de la fuente (por defecto Dimens.FontSizeMedium).
 * @param fontWeight Grosor de la fuente.
 * @param textDecoration Decoración (subrayado, etc.).
 * @param textAlign Alineación del texto.
 * @param maxLines Número máximo de líneas permitidas.
 * @param overflow Comportamiento cuando el texto sobra (puntos suspensivos).
 *
 */
@Composable
fun MyAppText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalContentColor.current,
    fontSize: TextUnit = Dimens.FontSizeMedium,
    fontWeight: FontWeight = FontWeight.Normal,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    Text(
        text = text,
        modifier = modifier
            .wrapContentHeight(),
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        textDecoration = textDecoration,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = overflow
    )
}


