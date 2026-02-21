package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyTheme


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppLabelUnderlined.kt
 * Fecha de creación: 05/10/2025 a las 18:49
 *
 */

/**
 * Un componente de texto diseñado para ser un título de sección,
 * con un subrayado y un padding vertical por defecto.
 *
 * @param text El texto a mostrar.
 * @param modifier Un [Modifier] opcional para personalizar el componente desde fuera.
 * @param textColor El color del texto.
 * @param fontSize El tamaño de la fuente.
 * @param fontWeight El grosor de la fuente.
 * @param textAlign La alineación horizontal del texto.
 * @param textDecoration El estilo de decoración del texto (subrayado por defecto).
 * @param background El color de fondo del área del texto.
 */
@Composable
fun MyAppLabelUnderlined(
    text: String,
    modifier: Modifier = Modifier,
    textColor: Color = MyTheme.colors.onBackground,
    fontSize: TextUnit = Dimens.FontSizeMedium,
    fontWeight: FontWeight = FontWeight.Bold,
    textAlign: TextAlign = TextAlign.Center,
    textDecoration: TextDecoration = TextDecoration.Underline,
    background: Color = MyTheme.colors.background
) {
    MyAppText(
        text = text,
        color = textColor,
        fontSize = fontSize,
        fontWeight = fontWeight,
        textAlign = textAlign,
        textDecoration = textDecoration, // Adiciona una línea de subrayado
        modifier = modifier
            .fillMaxWidth()
            .background(background)
            .padding(vertical = Dimens.SpacingMedium)
            .padding(bottom = Dimens.SpacingSmall)
    )
}
