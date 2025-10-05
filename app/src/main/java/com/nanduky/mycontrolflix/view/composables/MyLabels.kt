package com.nanduky.mycontrolflix.view.composables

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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nanduky.mycontrolflix.ui.components.MyControlFlixText

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyLabels
 * Fecha de creación: 28/08/2025 a las 12:30
 * Etiquetas personalizadas
 *
 * Revisado
 */


// Estilo para los labels sin fondo
@Composable
fun MyLabelSinFondo(text: String) {
    MyControlFlixText(
        text = text,
        color = MaterialTheme.colorScheme.onBackground,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        textDecoration = TextDecoration.Underline, // Adiciona una línea de subrayado
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 10.dp)
    )
}

// Estilo para los labels con fondo
@Composable
fun MyLabelConFondo(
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
        MyControlFlixText(
            text = text,
            color = MaterialTheme.colorScheme.onSecondary,
            fontSize = 20.sp
        )
    }
}

