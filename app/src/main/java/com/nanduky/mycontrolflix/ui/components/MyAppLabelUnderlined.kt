package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppLabelUnderlined.kt
 * Fecha de creación: 05/10/2025 a las 18:49
 *
 * Archivo que contiene el composable para los labels sin fondo underlines
 */


// Estilo para los labels sin fondo
@Composable
fun MyAppLabelUnderlined(text: String) {
    MyAppText(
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
