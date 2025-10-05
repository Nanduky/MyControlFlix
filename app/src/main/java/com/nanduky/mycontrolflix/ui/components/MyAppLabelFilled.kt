package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppLabelFilled.kt
 * Fecha de creación: 05/10/2025 a las 18:43
 *
 * Archivo que contiene el composable para los labels con fondo
 */


// Estilo para los labels con fondo
@Composable
fun MyAppLabelFilled(
    text: String,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.small,
    alignment: Alignment = Alignment.Center
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.secondary, shape)
            .then(modifier),
        contentAlignment = alignment
    ) {
        MyAppText(
            text = text,
            color = MaterialTheme.colorScheme.onSecondary,
            fontSize = 20.sp
        )
    }
}

