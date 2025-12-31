package com.nanduky.mycontrolflix.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppIconHome.kt
 * Fecha de creación: 08/12/2025 a las 22:04
 *
 */

/**
 * Un IconButton simple que navega a la pantalla de Home.
 * Diseñado para ser usado en la TopAppBar.
 */
@Composable
fun MyAppIconHome(navController: NavController) {
    IconButton(onClick = { navController.navigate(NavigationDestinations.Home()) }) {
        Icon(
            painter = painterResource(id = R.drawable.ic_home),
            contentDescription = stringResource(R.string.go_home_icon_description)
        )
    }
}