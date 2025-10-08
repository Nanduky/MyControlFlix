package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nanduky.mycontrolflix.ui.theme.Dimens

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppDivider.kt
 * Fecha de creación: 28/08/2025 a las 12:33
 * Spacer personalizado
 *
 * Revisado
 */

/**
 * Un divisor horizontal personalizado que ocupa to.do el ancho con un padding opcional.
 *
 * @param modifier El modificador a aplicar al divisor.
 * @param thickness El grosor de la línea del divisor.
 * @param color El color del divisor. Por defecto, usa el color estándar del tema.
 * @param padding El espaciado vertical del divisor.
 */

@Composable
fun MyAppDivider( // <-- Nombre más funcional y consistente
    modifier: Modifier = Modifier,
    thickness: Dp = 1.dp,
    color: Color = MaterialTheme.colorScheme.surfaceVariant, // Color estándar para divisores
    padding: Dp = Dimens.SpacingNormal
) {
    HorizontalDivider(
        modifier = modifier.padding( padding), // Usamos padding vertical
        thickness = thickness,
        color = color
    )

}