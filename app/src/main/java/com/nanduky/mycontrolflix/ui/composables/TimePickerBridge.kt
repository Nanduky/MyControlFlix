package com.nanduky.mycontrolflix.ui.composables

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.nanduky.mycontrolflix.view.screens.home.TimeSelected
import java.time.LocalTime

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: TimePickerBridge.kt
 * Fecha de creación: 29/08/2025 a las 12:51
 * Fecha de revisión: 02/04/2026
 *
 * Composable para el TimePickerBridge o reloj
 */

@Composable
fun TimePickerBridge(
    title: String,
    initialTime: TimeSelected? = null,
    onTimeChange: (TimeSelected?) -> Unit,
    content: @Composable (onClick: () -> Unit) -> Unit,
) {
    // Controla si se muestra el diálogo de selección de HORAS
    var showTimePicker by rememberSaveable { mutableStateOf(false) }

    content { showTimePicker = true }

    // Dialogo de selección de hora de inicio
    if (showTimePicker) {
        // Crear el calendario para extraer la hora actual
        val actualTime = LocalTime.now()
        val horaActual = actualTime.hour
        val minutoActual = actualTime.minute

        MyTimePicker(
            title = title,
            initialHour = initialTime?.hour ?: horaActual,
            initialMinute = initialTime?.minute ?: minutoActual,
            onDismiss = {
                showTimePicker = false
            },
            onTimeSelected = { hours, minutes ->
                onTimeChange(TimeSelected(hours, minutes))
                showTimePicker = false
            },
        )
    }
}
