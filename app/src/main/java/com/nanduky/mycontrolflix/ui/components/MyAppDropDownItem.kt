package com.nanduky.mycontrolflix.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.nanduky.mycontrolflix.ui.theme.Dimens


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyAppDropDownItem.kt
 * Fecha de creación: 08/10/2025 a las 17:24
 *
 * Composable que compone un elemento de menú ajustes en la aplicación.
 *
 */

/**
 * Composable que compone un elemento de menú ajustes en la aplicación.
 *
 * @constructor Crea un nuevo elemento de menú ajustes.
 *
 * @param option La opción del menú (nombre que sale en la lista).
 * @param icon El icono asociado a la opción.
 *
 */


@Composable
fun MyAppDropDownItem(
    option: String,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        modifier = Modifier.fillMaxWidth(),
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(24.dp)) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = option,
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))
                MyAppText(
                    text = option,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(
                        start = Dimens.SpacingNormal,
                        end = Dimens.SpacingSmall
                    )
                )
            }
        }, onClick = { onClick() })
}


