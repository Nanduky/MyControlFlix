package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DrawerState
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nanduky.mycontrolflix.R
import kotlinx.coroutines.launch

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppFABDrawer.kt
 * Fecha de creación: 26/07/2025 a las 23:48
 * Archivo que contiene los botones como el FAB
 *
 */




@Composable
// Botón flotante (FAB) que oculta el menú lateral
fun MyAppFABDrawer(drawerState: DrawerState, modifier: Modifier = Modifier) {

    // Crea un ámbito de corrutinas para manejar la animación del menú lateral
    val scope = rememberCoroutineScope()

    // Botón flotante (FAB) que oculta el menú lateral
    FloatingActionButton(
        onClick = {
            scope.launch { drawerState.close() }
        },
        modifier = modifier
            .width(120.dp)
            .MyDynamicBorder(MaterialTheme.shapes.medium),
        shape = MaterialTheme.shapes.medium,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        containerColor = MaterialTheme.colorScheme.primary

    ) {
        Icon(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = stringResource(R.string.my_app_fab_drawer_close),
            modifier = Modifier.size(50.dp)
        )
    }

}



