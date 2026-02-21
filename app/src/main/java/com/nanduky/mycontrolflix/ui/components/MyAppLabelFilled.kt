package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyTheme


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppLabelFilled.kt
 * Fecha de creación: 05/10/2025 a las 18:43
 *
 * Archivo que contiene el composable para los labels con fondo
 */

/**
 * Un componente de etiqueta (label) que ocupa to.do el ancho disponible,
 * con un fondo de color sólido y un texto centrado.
 *
 * @param text El texto a mostrar dentro de la etiqueta.
 * @param modifier Modificadores para personalizar el Box exterior.
 * @param backgroundColor El color de fondo de la etiqueta.
 * @param textColor El color del texto.
 * @param shape La forma (bordes redondeados) de la etiqueta.
 * @param height La altura de la etiqueta.
 * @param fontSize El tamaño de la fuente del texto.
 * @param alignment La alineación del texto dentro de la etiqueta.
 */
@Composable
fun MyAppLabelFilled(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MyTheme.colors.secondary,
    textColor: Color = MyTheme.colors.onSecondary,
    shape: Shape = MaterialTheme.shapes.small,
    height: Dp = Dimens.HeightRowNormal,
    fontSize: TextUnit = Dimens.FontSizeMedium,
    alignment: Alignment = Alignment.Center,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(backgroundColor, shape)
            .then(modifier),
        contentAlignment = alignment
    ) {
        MyAppText(
            text = text,
            color = textColor,
            fontSize = fontSize
        )
    }
}

