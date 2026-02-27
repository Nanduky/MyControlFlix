package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyTheme
import com.nanduky.mycontrolflix.ui.theme.dynamicBorder


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppRadioButtonADR.kt
 * Fecha de creación: 08/10/2025 a las 7:42
 *
 *
 * Composable con el diseño del radioButton
 */

/**
 * Muestra una fila con un RadioButton y un texto, aplicando un estilo personalizado.
 *
 * @param name El texto que se mostrará junto al RadioButton.
 * @param selected True si el RadioButton está seleccionado, false en caso contrario.
 * @param onItemSelected La acción a ejecutar cuando se hace clic en la fila.
 */
@Composable
fun MyAppRadioButtonADR(name: String, selected: Boolean, onItemSelected: () -> Unit) {

    // Obtener el dynamicBrush
    val brush = rememberDynamicBrush()

    Row(
        modifier = Modifier
            .clickable { onItemSelected() }
            .height(Dimens.HeightRowNormal)
            .dynamicBorder(
                shape = MaterialTheme.shapes.small,
                brush = brush,
            )
            .background(MaterialTheme.colorScheme.secondary)
            .padding(end = Dimens.SpacingSemiNormal),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            colors = RadioButtonDefaults.colors(
                selectedColor = MyTheme.customColors.success,
                unselectedColor = Color.Unspecified
            ),
            onClick = { onItemSelected() }
        )
        MyAppText(
            text = name,
            fontSize = Dimens.FontSizeMedium,
            color = MaterialTheme.colorScheme.onSecondary,
            fontWeight = FontWeight.Normal
        )
    }

}