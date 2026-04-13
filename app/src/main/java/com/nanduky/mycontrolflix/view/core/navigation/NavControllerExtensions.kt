package com.nanduky.mycontrolflix.view.core.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: NavControllerExtensions.kt
 * Fecha de creación: 12/02/2026 a las 23:16
 * Fecha de revisión: 13/04/2026
 *
 */

/**
 * Navega a la pantalla principal (Home) gestionando la pila de retroceso.
 */
fun NavController.navigateToHome() {
    navigate(NavigationDestinations.Home()) {
        popUpTo(graph.findStartDestination().id)
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * Navega a la pantalla de otras actividades.
 */
fun NavController.navigateToOtherActivity() {
    navigate(NavigationDestinations.OtherActivity)
}
