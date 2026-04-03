package com.nanduky.mycontrolflix.ui.composables

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DatePickerBridge.kt
 * Fecha de creación: 29/08/2025 a las 11:39
 *
 *
 */

/**
 * Composable que actúa de “puente” entre la pantalla (HomeScreen) y el diálogo de fecha (MyDateDialog).
 * Encapsula la lógica de estado para no ensuciar la UI principal.
 *
 * @param onDateChange Callback que devuelve la fecha seleccionada (día, mes, año).
 * @param content Slot donde se define el elemento visual (ej: un botón) que disparará el diálogo.
 *                Recibe una función `onClick` que debe llamarse para abrir el selector.
 *
 */
@Composable
fun DatePickerBridge(
    initialDateMillis: Long? = null,
    onDateChange: (day: Int, month: Int, year: Int) -> Unit,
    content: @Composable (onClick: () -> Unit) -> Unit,
) {
    // Variable para el estado del diálogo de selección de fecha
    var showDateDialog by rememberSaveable { mutableStateOf(false) }

    content { showDateDialog = true }

    if (showDateDialog) {
        MyDateDialog(
            initialDateMillis = initialDateMillis,
            onDismiss = { showDateDialog = false },
            onDateSelected = { day, month, year ->
                onDateChange(day, month, year)
                showDateDialog = false
            },
        )
    }
}

