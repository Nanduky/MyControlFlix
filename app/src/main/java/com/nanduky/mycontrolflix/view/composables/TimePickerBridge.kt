package com.nanduky.mycontrolflix.view.composables

import android.annotation.SuppressLint
import android.content.pm.ActivityInfo
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.nanduky.mycontrolflix.view.screens.home.TimeSelected
import java.util.Calendar
import java.util.Locale

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: TimePickerBridge
 * Fecha de creación: 29/08/2025 a las 12:51
 *
 * Composable para el TimePickerBridge o reloj
 *
 * Revisado
 */


@SuppressLint("SourceLockedOrientationActivity")
@Composable
fun TimePickerBridge(
    textButton: String,
    title: String,
    initialTime: TimeSelected? = null,
    onTimeChange: (TimeSelected?) -> Unit
) {
    // Controla si se muestra el diálogo de selección de HORAS
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    // Obtener el contexto de la actividad actual
    val activity = LocalActivity.current

    // Función para formatear hora (o devolver "" si no hay)
    fun formatTime(time: TimeSelected?): String =
        time?.let {
            String.format(
                Locale.ROOT, "%02d:%02d", it.hour, it.minute
            )
        } ?: ""

    // Hora de inicio y fin agrupadas en Pair(Hora, Minuto)
    //var selectTime by rememberSaveable { mutableStateOf<Pair<Int, Int>?>(null) }

    // Crear el calendario para extraer la hora actual
    val calendar = Calendar.getInstance()
    val horaActual = calendar.get(Calendar.HOUR_OF_DAY)
    val minutoActual = calendar.get(Calendar.MINUTE)


    SelectedHours(
        hourSelected = textButton,
        selectTimeWork = formatTime(initialTime)
    ) {
        // Antes de mostrar el diálogo, forzar la orientación de pantalla
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        showTimePicker = true
    }

    // Dialogo de selección de hora de inicio
    if (showTimePicker) {
        MyTimePicker(
            title = title,
            initialHour = initialTime?.hour ?: horaActual,
            initialMinute = initialTime?.minute ?: minutoActual,
            onDismiss = {
                showTimePicker = false
                // Después de cerrar el diálogo, desbloquear la orientación de pantalla
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            },
            onTimeSelected = { hours, minutes ->
                onTimeChange(TimeSelected(hours, minutes))
                showTimePicker = false
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        )
    }
}


