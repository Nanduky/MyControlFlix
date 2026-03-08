package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyTheme


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppStyleButton.kt
 * Fecha de creación: 04/10/2025 a las 22:14
 *
 */

/**
 * Botón con el diseño estándar de la aplicación (Altura Normal).
 *
 * Este componente es puramente visual. Para gestionar clics, debe envolverse en un
 * modificador `clickable` o similar desde el componente padre.
 *
 * @param text Texto que se mostrará en el centro del botón.
 * @param textColor Color del texto.
 * @param fontSize Tamaño de la fuente.
 * @param backgroundColor Color de fondo del botón.
 * @param fontWeight Grosor de la fuente.
 */
@Composable
fun MyAppStyleButton(
    text: String,
    textColor: Color = MyTheme.colors.onPrimary,
    fontSize: TextUnit = Dimens.FontSizeMedium,
    backgroundColor: Color = MyTheme.colors.primary,
    fontWeight: FontWeight = FontWeight.Normal,
) {
    MyAppStyleButtonBase(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .height(Dimens.HeightRowNormal),
        backgroundColor = backgroundColor,
        textColor = textColor,
        fontSize = fontSize,
        fontWeight = fontWeight
    )
}


