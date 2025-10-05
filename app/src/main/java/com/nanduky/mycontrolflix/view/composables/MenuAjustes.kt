package com.nanduky.mycontrolflix.view.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import com.nanduky.mycontrolflix.ui.components.MyControlFlixText
import com.nanduky.mycontrolflix.ui.components.dynamicBrush

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MenuAjustes
 * Fecha de creación: 04/09/2025 a las 15:11
 * Composable que muestra los ajustes del menú.(tres puntitos)
 *
 * Revisado
 */

@Composable
fun MyDropDownMenu(
    modifier: Modifier = Modifier,
    expandedSettings: Boolean,
    onDismiss: () -> Unit,
    navigateToSettings: () -> Unit
//    onNavigate: (String) -> Unit
) {
    DropdownMenu(
        expanded = expandedSettings,
        onDismissRequest = { onDismiss() },
        modifier = modifier
            .border(width = 0.4.dp, shape = MaterialTheme.shapes.medium, brush = dynamicBrush())
            .background(MaterialTheme.colorScheme.background),
        shape = MaterialTheme.shapes.medium,
        offset = DpOffset(0.dp, 12.dp),
        properties = PopupProperties(
            dismissOnClickOutside = true,
            dismissOnBackPress = true
        )
    ) {
        MyDropDownItem(option = "Ajustes", onClick = { onDismiss(); navigateToSettings() })
    }
}


@Composable
fun MyDropDownItem(
    option: String,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 8.dp),
        text = {
            Row(modifier = Modifier.fillMaxWidth()) {
                MyControlFlixText(
                    text = "   $option",
                    color = MaterialTheme.colorScheme.onBackground,

                    )
            }
        }, onClick = { onClick() })
}
