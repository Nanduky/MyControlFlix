package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyControlFlixEffectButtonBig.kt
 * Fecha de creación: 04/10/2025 a las 21:22
 *
 * Boton con el diseño de boton grande
 */



// Estilo Box botones grandes
@Composable
fun MyControlFlixEffectButtonBig(text: String) {

    MyStyledButton(
        text = text,
        modifier =  Modifier
            .fillMaxWidth()
            .height(60.dp),
        backgroundColor = (MaterialTheme.colorScheme.primary),
        textColor = MaterialTheme.colorScheme.onPrimary,
    )
}


