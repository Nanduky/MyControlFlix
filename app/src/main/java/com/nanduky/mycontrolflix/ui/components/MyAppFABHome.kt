package com.nanduky.mycontrolflix.ui.components

import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppFABHome.kt
 * Fecha de creación: 05/10/2025 a las 17:52
 *
 */



@Composable
// Botón flotante (FAB) que lleva a la pantalla de inicio ( desde otras actividades por ejemplo)
fun MyAppFABHome(modifier: Modifier = Modifier, navController: NavController) {
    FloatingActionButton(
        onClick = {
            navController.navigate(NavigationDestinations.Home()) {
                popUpTo(navController.graph.findStartDestination().id)
                launchSingleTop = true
            }
        },
        modifier = modifier.myDynamicBorder(MaterialTheme.shapes.extraLarge),
        shape = MaterialTheme.shapes.extraLarge,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        containerColor = MaterialTheme.colorScheme.primary
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_home),
            contentDescription = stringResource(R.string.mi_app_fab_home_description_icon_home)
        )
    }
}


