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
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.dynamicBorder
import kotlinx.coroutines.launch

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppFABDrawer.kt
 * Fecha de creación: 26/07/2025 a las 23:48
 * Archivo que contiene los botones como el FAB
 *
 */

/**
 * Un [FloatingActionButton] diseñado para cerrar un panel de navegación lateral (Drawer).
 *
 * Al hacer click, utiliza una corrutina para invocar el method [DrawerState.close].
 * El botón tiene un estilo predefinido, incluyendo un ancho fijo y un borde dinámico
 * que se adapta al tema del sistema mediante [dynamicBorder].
 *
 * @param drawerState El estado del panel de navegación que se controlará.
 * @param modifier El [Modifier] que se aplicará al botón. Por defecto es un [Modifier] vacío.
 */
@Composable
fun MyAppFABDrawer(drawerState: DrawerState, modifier: Modifier = Modifier) {

    val scope = rememberCoroutineScope()
    val brush = rememberDynamicBrush()

    FloatingActionButton(
        onClick = {
            scope.launch { drawerState.close() }
        },
        modifier = modifier
            .width(Dimens.FabDrawerWidth)
            .dynamicBorder(shape =MaterialTheme.shapes.medium, brush = brush),
        shape = MaterialTheme.shapes.medium,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        containerColor = MaterialTheme.colorScheme.primary
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = stringResource(R.string.my_app_fab_drawer_close),
            modifier = Modifier.size(Dimens.FabIconSize)
        )
    }
}



