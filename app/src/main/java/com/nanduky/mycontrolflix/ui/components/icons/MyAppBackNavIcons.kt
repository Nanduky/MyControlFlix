package com.nanduky.mycontrolflix.ui.components.icons

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nanduky.mycontrolflix.R

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppBackNavIcons.kt
 * Fecha de creación: 17/04/2026 a las 21:16
 *
 */

// Botón de retroceso.
@Composable
fun MyAppBackNavIcons(onClick: () -> Unit) {
    Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
        contentDescription = stringResource(R.string.nav_wrapper_back),
        modifier =
            Modifier
                .padding(end = 25.dp)
                .clickable { onClick() },
    )
}
