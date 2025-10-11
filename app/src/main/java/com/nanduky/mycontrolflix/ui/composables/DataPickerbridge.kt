package com.nanduky.mycontrolflix.ui.composables

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.nanduky.mycontrolflix.view.composables.MyDateDialog

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DataPickerBridge.kt
 * Fecha de creación: 29/08/2025 a las 11:39
 * composable que actúa de “puente” entre HomeScreen y MyDateDialog.
 *
 * Revisado
 */

@Composable
fun DataPickerBridge(
    onDateChange: (day: Int, month: Int, year: Int) -> Unit,
    content: @Composable (onClick:() -> Unit) -> Unit
) {

    // Variable para el estado del diálogo de selección de fecha
    var showDateDialog by rememberSaveable { mutableStateOf(false) }

    content { showDateDialog = true }

    if (showDateDialog) {
        MyDateDialog(
            onDismiss = { showDateDialog = false },
            onDateSelected = { day, month, year ->
                onDateChange(day, month, year)
                showDateDialog = false
            }
        )
    }
}



