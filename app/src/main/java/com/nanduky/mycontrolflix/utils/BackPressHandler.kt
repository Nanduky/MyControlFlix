package com.nanduky.mycontrolflix.utils

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: BackPressHandler.kt
 * Fecha de creación: 02/08/2025 a las 18:50
 * Utilidad para gestionar el evento de doble pulsación del botón "Atrás". *
 * Revisado
 */

/**
 * Gestiona el evento de doble pulsación del botón "Atrás".
 * Llama a la misma función `onBackPressed` en ambas pulsaciones,
 * permitiendo que la lógica interna (en un ViewModel) decida qué hacer.
 *
 * @param onBackPressed La acción a ejecutar cada vez que se pulsa el botón "Atrás".
 */
@Composable
fun HandleDoubleBackToExit(
    onBackPressed: () -> Unit,
) {
    BackHandler(enabled = true) {
        onBackPressed()
    }
}

