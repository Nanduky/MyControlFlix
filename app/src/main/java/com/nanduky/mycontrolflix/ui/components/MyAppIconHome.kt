package com.nanduky.mycontrolflix.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.nanduky.mycontrolflix.R


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppIconHome.kt
 * Fecha de creación: 08/12/2025 a las 22:04
 *
 */

/**
 * Un IconButton que muestra un icono de 'Home' y ejecuta una acción al ser pulsado.
 * Diseñado para ser usado en la TopAppBar.
 *
 * @param onClick La acción a ejecutar cuando se pulsa el icono.
 * @param modifier Modificador para personalizar el componente.
 */
@Composable
fun MyAppIconHome(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_home),
            contentDescription = stringResource(R.string.go_home_icon_description)
        )
    }
}
