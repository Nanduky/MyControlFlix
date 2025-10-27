package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nanduky.mycontrolflix.ui.theme.MyTheme


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppStyleButtonLarge.kt
 * Fecha de creación: 04/10/2025 a las 21:22
 *
 * Boton con el diseño de boton grande
 */



// Estilo Box botones grandes
@Composable
fun MyAppStyleButtonLarge(text: String, enabled: Boolean = true) {

    val backgroundColor =
        if (enabled) MyTheme.colors.primary else MyTheme.colors.onSurface.copy(alpha = 0.12f)
    val textColor =
        if (enabled) MyTheme.colors.onPrimary else MyTheme.colors.onSurface.copy(alpha = 0.38f)

    MyAppStyleButtonBase(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp),
        backgroundColor = backgroundColor,
        textColor = textColor,
        enabled = enabled
    )
}


