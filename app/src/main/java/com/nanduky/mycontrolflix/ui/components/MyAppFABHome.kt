package com.nanduky.mycontrolflix.ui.components

import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.theme.dynamicBorder


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppFABHome.kt
 * Fecha de creación: 05/10/2025 a las 17:52
 *
 */


/**
 * Botón flotante (FAB) que navega a la pantalla de inicio.
 *
 * @param modifier Modificador para personalizar el componente.
 * @param onClick Acción a ejecutar cuando se pulsa el botón.
 */
@Composable
fun MyAppFABHome(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val brush = rememberDynamicBrush()
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier.dynamicBorder(shape = MaterialTheme.shapes.extraLarge, brush = brush),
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


