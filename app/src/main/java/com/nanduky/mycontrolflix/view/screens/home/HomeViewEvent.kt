package com.nanduky.mycontrolflix.view.screens.home

import androidx.compose.material3.SnackbarDuration

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: HomeViewEvent
 * Fecha de creación: 06/09/2025 a las 20:50
 * Para los eventos de la pantalla Home como el
 * snackbar
 *
 * Revisado
 */
 
sealed interface HomeViewEvent{
    data class ShowSnackbar(
        val message: String,
        val duration: SnackbarDuration = SnackbarDuration.Short
    ): HomeViewEvent
    object ExitApp: HomeViewEvent
    object ScrollToTop: HomeViewEvent

}