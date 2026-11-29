package com.nanduky.mycontrolflix.view.screens.home

import androidx.annotation.StringRes

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: HomeViewEvent
 * Fecha de creación: 06/09/2025 a las 20:50
 * Fecha de revisión: 29/11/2026
 * Para los eventos de la pantalla Home como el
 * snackbar
 *
 * Revisado
 */

/**
 * Define los eventos de un solo uso que el HomeViewModel envía a la UI/NavigationWrapper.
 */
sealed interface HomeViewEvent {
    data class ShowSnackbar(
        @get:StringRes val messageResId: Int,
        val args: List<Any> = emptyList(),
    ) : HomeViewEvent

    /**
     * Evento para solicitar el cierre completo de la aplicación.
     */
    data object ExitApp : HomeViewEvent

    /**
     * Evento para solicitar que la lista principal de la pantalla se desplace
     * hasta el principio.
     */
    data object ScrollToTop : HomeViewEvent

    /**
     * Evento para navegar hacia atrás y volver a la pantalla anterior.
     */
    data object NavigateBack : HomeViewEvent
}

