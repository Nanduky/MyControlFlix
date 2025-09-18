package com.nanduky.mycontrolflix.view.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MySpacer
 * Fecha de creación: 28/08/2025 a las 12:33
 * Spacer personalizado
 *
 * Revisado
 */


// Separador linea azul
@Composable
fun MiSpacerBlue(
    color: Color = MaterialTheme.colorScheme.surfaceVariant,
    height: Dp = 1.dp,
    padding: Dp = 10.dp
) {
    Spacer(
        modifier = Modifier
            .fillMaxWidth()
            .padding(padding)
            .height(height)
            .background(color)
    )
}
