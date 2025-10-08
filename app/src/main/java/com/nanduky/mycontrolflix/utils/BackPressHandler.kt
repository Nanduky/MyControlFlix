package com.nanduky.mycontrolflix.utils

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: BackPressHandler.kt
 * Fecha de creación: 02/08/2025 a las 18:50
 * Utilidad para gestionar el evento de doble pulsación del botón "Atrás". *
 * Revisado
 */

// Valor con el tiempo de espera para salir de la app
private const val BACK_PRESS_TIMEOUT = 2000L // 2 segundos

@Composable
// Funcion pàra controlar si se pulsa dos veces el botón "Atrás" para salir de la app
fun HandleDoubleBackToExit(
    onFirstBackPress: () -> Unit, // Función a ejecutar cuando se pulsa por primera vez
    onSecondBackPressConfirmed: () -> Unit // Función a ejecutar cuando se pulsa por segunda vez
) {
    var backPressedOnce by remember { mutableStateOf(false) }
    BackHandler(enabled = true) {
        if (backPressedOnce) onSecondBackPressConfirmed()
        else {
            backPressedOnce = true; onFirstBackPress()
        }
    }

// Lanzar un temporizador cuando se pulsa por primera vez
    LaunchedEffect(backPressedOnce) {
        if (backPressedOnce) {
            delay(BACK_PRESS_TIMEOUT)
            backPressedOnce = false // Se desactiva el temporizador
        }
    }

}
