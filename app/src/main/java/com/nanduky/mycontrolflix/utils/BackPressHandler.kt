package com.nanduky.mycontrolflix.utils

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: BackPressHandler.kt
 * Fecha de creación: 02/08/2025 a las 18:50
 * Fecha de revisión: 06/04/2026
 *
 * Utilidad para gestionar el evento de doble pulsación del botón "Atrás".
 *
 */

/**
 * Gestiona el evento del botón "Atrás".
 * Delega la lógica de doble pulsación al [onBackPressed] proporcionado,
 * generalmente gestionado por un ViewModel.
 */
@Composable
fun HandleDoubleBackToExit(onBackPressed: () -> Unit) =
    BackHandler(enabled = true) {
        onBackPressed()
    }
