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
 * Contenedor para los títulos de las pantallas o componentes.
 *personalizable
 *
 * @param text Texto del título.
 * @param modifier Modificador para el Box.
 * @param textColor Color del texto.
 * @param fontSize Tamaño de fuente del texto.
 * @param fontWeight Negrita del texto. por defecto 'Normal'
 * @param textDecoration Decoración del texto. por defecto 'Ninguna'
 * @param applyInternalPadding Aplica o no padding interno. por defecto 'Si'
 *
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

