package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyTheme


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppStyleButtonLarge.kt
 * Fecha de creación: 04/10/2025 a las 21:22
 *
 */


/**
 * Botón con diseño de tamaño grande (ancho completo).
 * Se utiliza principalmente para acciones principales como "Hoy" o "Guardar".
 *
 * @param text Texto descriptivo del botón.
 * @param enabled Controla si el botón está activo, cambiando sus colores y borde.
 *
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
            .height(Dimens.HeightButtonLarge),
        backgroundColor = backgroundColor,
        textColor = textColor,
        enabled = enabled
    )
}


