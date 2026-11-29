package com.nanduky.mycontrolflix.view.core.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: NavControllerExtensions.kt
 * Fecha de creación: 12/02/2026 a las 23:16
 * Fecha de revisión: 23/11/2026
 *
 */

/**
 * Navega a la pantalla principal (Home) gestionando la pila de retroceso.
 */
fun NavController.navigateToHome() {
    val startDestId = graph.findStartDestination().id
    val isPopped = popBackStack(startDestId, inclusive = false)
    if (!isPopped) {
        navigate(NavigationDestinations.Home()) {
            popUpTo(startDestId) {
                inclusive = false
            }
            launchSingleTop = true
        }
    }
}

/**
 * Navega a la pantalla de Documentos (Hoja Mensual).
 */
fun NavController.navigateToDocument() {
    navigate(NavigationDestinations.Document) {
        launchSingleTop = true
    }
}

/**
 * Navega a la pantalla de Archivo histórico.
 */
fun NavController.navigateToArchive() {
    navigate(NavigationDestinations.Archive) {
        launchSingleTop = true
    }
}

/**
 * Navega a la pantalla de Ajustes de la aplicación.
 */
fun NavController.navigateToSettings() {
    navigate(NavigationDestinations.Settings) {
        launchSingleTop = true
    }
}

/**
 * Navega a la pantalla de otras actividades.
 */
fun NavController.navigateToOtherActivity() {
    navigate(NavigationDestinations.OtherActivity) {
        launchSingleTop = true
    }
}

/**
 * Navega al listado de años de las dietas.
 */
fun NavController.navigateToDietsYears() {
    navigate(NavigationDestinations.DietsYears) {
        launchSingleTop = true
    }
}
