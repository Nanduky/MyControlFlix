package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.dynamicBorder


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppStyleButtonBase.kt
 * Fecha de creación: 04/10/2025 a las 22:32
 *
 * Boton al que llamaran los otros para darle el
 * estilo que deseen
 */

@Composable
fun MyAppStyleButtonBase(
    text: String,
    modifier: Modifier, // El tamaño y otras cosas vendrán por aquí
    backgroundColor: Color,
    textColor: Color,
    fontSize: TextUnit = Dimens.FontSizeMedium,
    fontWeight: FontWeight = FontWeight.Normal,
    enabled: Boolean = true,
) {
    val brush = if (enabled) {
        rememberDynamicBrush()
    } else {
        SolidColor(Color.Transparent)
    }
    MyAppText(
        text = text,
        modifier = modifier
            .clip(shape = MaterialTheme.shapes.small)
            .background(backgroundColor)
            .dynamicBorder(
                shape = MaterialTheme.shapes.small,
                brush = brush,
                width = Dimens.BorderNormal,
            ),
        fontSize = fontSize,
        color = textColor,
        textAlign = TextAlign.Center,
        fontWeight = fontWeight
    )
}


