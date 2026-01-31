package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.shapes


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppBoxHeader.kt
 * Fecha de creación: 07/10/2025 a las 16:48
 *
 * Contenedor para los títulos de las pantalla o componentes
 * de pantalla
 */

/**
 * Un contenedor personalizable que sirve como un encabezado visualmente destacado.
 * Está diseñado para ocupar to.do el ancho disponible y centrar un texto en su interior.
 *
 * @param text El texto que se mostrará en el centro del encabezado.
 * @param modifier Modificadores adicionales para personalizar el `Box` contenedor.
 * @param backgroundColor El color de fondo del encabezado. Por defecto, `MaterialTheme.colorScheme.secondary`.
 * @param textColor El color del texto. Por defecto, `MaterialTheme.colorScheme.onSecondary`.
 * @param fontSize El tamaño de la fuente del texto.
 * @param fontWeight El grosor de la fuente del texto.
 * @param textDecoration La decoración del texto (ej: subrayado). Por defecto, ninguna.
 * @param applyInternalPadding Si es `true`, aplica un padding horizontal externo al `Box`,
 *                             haciendo que parezca "flotante". Si es `false`, el `Box`
 *                             ocupará to.do el ancho de su contenedor padre. Útil para grids.
 */
@Composable
fun MyAppBoxHeader(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.secondary,
    textColor: Color = MaterialTheme.colorScheme.onSecondary,
    fontSize: TextUnit = 20.sp,
    fontWeight: FontWeight = FontWeight.Normal,
    textDecoration: TextDecoration? = null,
    applyInternalPadding: Boolean = true
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(if(applyInternalPadding) Modifier.padding(horizontal = Dimens.SpacingNormal) else Modifier)
            .height(50.dp)
            .clip(shape = shapes.small)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        MyAppText(
            text = text,
            color = textColor,
            fontSize = fontSize,
            fontWeight = fontWeight,
            textDecoration = textDecoration,
        )

    }

}

