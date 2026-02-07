package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.unit.dp
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyTheme


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppRadioButtonADR.kt
 * Fecha de creación: 08/10/2025 a las 7:42
 *
 *
 * Composable con el diseño del radioButton
 */



// Función para controlar el RadioButton ADR
@Composable
fun MyAppRadioButtonADR(name: String, selected: Boolean, onItemSelected: () -> Unit) {
    Row(
        modifier = Modifier
            .clickable { onItemSelected() }
            .height(Dimens.HeightRowNormal)
            .border(
                width = 0.4.dp,
                shape = MaterialTheme.shapes.small,
                brush = myDynamicBrush()
            )
            .background(MaterialTheme.colorScheme.secondary)
            .padding(end = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            colors = RadioButtonDefaults.colors(
                selectedColor = MyTheme.customColors.success,
//                selectedColor = Color.Green,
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