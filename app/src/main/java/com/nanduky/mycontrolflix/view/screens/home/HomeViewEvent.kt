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


/**
 * Define el conjunto de eventos de un solo uso que el ViewModel puede enviar a la HomeScreen.
 * Al ser una 'sealed interface', obliga a que el consumidor (normalmente un 'when')
 * maneje todos los eventos posibles, haciendo el código más seguro.
 */
sealed interface HomeViewEvent {
    /**
     * Evento para solicitar que se muestre un Snackbar en la UI.
     * @property message El texto que se mostrará en el Snackbar.
     * @property duration La duración durante la cual el Snackbar será visible.
     */
    data class ShowSnackbar(
        val message: String,
        val duration: SnackbarDuration = SnackbarDuration.Short
    ) : HomeViewEvent

    /**
     * Evento para solicitar el cierre completo de la aplicación.
     */
    object ExitApp : HomeViewEvent

    /**
     * Evento para solicitar que la lista principal de la pantalla se desplace
     * hasta el principio.
     */
    object ScrollToTop : HomeViewEvent

    data class GoToDocuments(
        val date : String,
        val adr : String,
        val startHour: Int,
        val startMinute: Int,
        val endHour: Int,
        val endMinute: Int,
        val totalMinutes: Long,
        val desayuno: Double,
        val comida: Double,
        val cena: Double,
        val dormir: Double,
        val totalDietas: Double,
    ) : HomeViewEvent

    data class ShowToast(val message: String) : HomeViewEvent

}

