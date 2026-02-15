package com.nanduky.mycontrolflix.view.core.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: NavControllerExtensions.kt
 * Fecha de creación: 12/02/2026 a las 23:16
 *
 */

fun NavController.navigateToHome() {
    this.navigate(NavigationDestinations.Home()) {
        popUpTo(graph.findStartDestination().id)
        launchSingleTop = true
    }
}

fun NavController.navigateToOtherActivity() {
    this.navigate(NavigationDestinations.OtherActivity)
}