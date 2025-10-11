package com.nanduky.mycontrolflix.view.composables

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.nanduky.mycontrolflix.view.screens.home.TimeSelected
import java.util.Calendar

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: TimePickerBridge.kt
 * Fecha de creación: 29/08/2025 a las 12:51
 *
 * Composable para el TimePickerBridge o reloj
 *
 * Revisado
 */


@SuppressLint("SourceLockedOrientationActivity")
@Composable
fun TimePickerBridge(
    /*  textButton: String,*/
    title: String,
    initialTime: TimeSelected? = null,
    onTimeChange: (TimeSelected?) -> Unit,
    content: @Composable (onClick: () -> Unit) -> Unit // nueva línea
) {
    // Controla si se muestra el diálogo de selección de HORAS
    var showTimePicker by rememberSaveable { mutableStateOf(false) }

    // Hora de inicio y fin agrupadas en Pair(Hora, Minuto)
    //var selectTime by rememberSaveable { mutableStateOf<Pair<Int, Int>?>(null) }

    // Crear el calendario para extraer la hora actual
    val calendar = Calendar.getInstance()
    val horaActual = calendar.get(Calendar.HOUR_OF_DAY)
    val minutoActual = calendar.get(Calendar.MINUTE)


    content { showTimePicker = true }

    // Dialogo de selección de hora de inicio
    if (showTimePicker) {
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
            }
        )
    }
}
