@file:OptIn(ExperimentalMaterial3Api::class)

package com.nanduky.mycontrolflix.view.composables

import android.content.res.Configuration
import android.icu.util.Calendar
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerLayoutType
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.ui.components.MyDynamicBrush
import com.nanduky.mycontrolflix.ui.theme.Dimens

/**
 * Autor: Fernando Piñón
 * Archivo: MyDialogs
 * Fecha de creación: 14/07/2025 a las 22:42
 * Para los dialogos del calendario y las horas
 *
 * Revisado
 */


// Diálogo de selección de fecha para otros Días
@Composable
fun MyDateDialog(
    onDismiss: () -> Unit,
    onDateSelected: (Int, Int, Int) -> Unit
) {

    // Capturar la orientación de la pantalla
    val configuration = LocalConfiguration.current

    // Variable que contendrá los colores de MaterialTheme
    val myColors = MaterialTheme.colorScheme

    // Determina el modo de visualización basado en la orientación
    val currentDisplayMode =
        if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            DisplayMode.Input
        } else {
            DisplayMode.Picker
        }

    key(currentDisplayMode) {
        val initialCalendar = remember {
            Calendar.getInstance().apply {
                add(
                    Calendar.DAY_OF_YEAR, -1
                )
            }
        }


        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialCalendar.timeInMillis,
            initialDisplayMode = currentDisplayMode
        )

        DatePickerDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(onClick = {
                    val result = datePickerState.selectedDateMillis
                    if (result != null) {
                        val selectedCalendar = Calendar.getInstance().apply {
                            timeInMillis = result
                        }
                        val day = selectedCalendar.get(Calendar.DAY_OF_MONTH)
                        val month = selectedCalendar.get(Calendar.MONTH) + 1
                        val year = selectedCalendar.get(Calendar.YEAR)
                        onDateSelected(day, month, year)
                    }
                    onDismiss()
                }) {
                    MyAppText(
                        stringResource(R.string.confirm),
                        color = myColors.onSecondary
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    onDismiss()
                }) {
                    MyAppText(stringResource(R.string.cancel), color = myColors.onSecondary)
                }
            },
            colors = DatePickerDefaults.colors(
                containerColor = myColors.secondary

            )
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = myColors.primary,  // Fondo DatePicker
                    titleContentColor = myColors.onBackground, // Titulo
                    headlineContentColor = myColors.onBackground, // Fecha seleccionada
                    weekdayContentColor = myColors.background, // Nombre del día  de la semana
                    navigationContentColor = myColors.onBackground, // Flechas de navegación
                    yearContentColor = myColors.onBackground, // color años a elegir
                    currentYearContentColor = myColors.onSecondary, // Año actual a elegir
                    selectedYearContentColor = myColors.primary, // Año elegido
                    selectedYearContainerColor = myColors.onPrimary, // fondo del Año elegido
                    dayContentColor = myColors.onPrimary, // color de los días
                    selectedDayContentColor = myColors.secondary, // color del día seleccionado
                    selectedDayContainerColor = myColors.onSecondary, // fondo del día seleccionado
                    todayContentColor = myColors.onBackground, // color del día de hoy
                    todayDateBorderColor = myColors.onBackground, // borde del día de hoy
                    dividerColor = myColors.background,
                )
            )
        }
    }
}


@Preview(name = "Time Picker")
@Composable
fun MyTimePickerPreview() {
    MyControlFlixTheme {
        MyTimePicker(
            title = "Hora de inicio",
            initialHour = 0,
            initialMinute = 0,
            onDismiss = {},
            onTimeSelected = { _, _ -> /* no hacer nada */ }
        )
    }
}


// Diálogo de selección de horas
@Composable
fun MyTimePicker(
    modifier: Modifier = Modifier, // Modificador para personalizar el diálogo
    title: String,
    initialHour: Int, // Hora inicial o final
    initialMinute: Int, // Minuto inicial o final
    onDismiss: () -> Unit, // Función a ejecutar al cerrar el diálogo
    onTimeSelected: (Int, Int) -> Unit // Función a ejecutar al seleccionar una hora
) {

    // Variable que contendrá los colores de MaterialTheme
    val myColors = MaterialTheme.colorScheme

    // Valor que contendrá la hora seleccionada
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true
    )

    // Muestra el diálogo si es true
    Dialog(
        // Al cerrar el diálogo, se oculta
        onDismissRequest = {
            onDismiss()
        }, // Llama a la función de cierre y oculta el diálogo
        properties = DialogProperties(
            // Llama al dismiss cuando se pulsa fuera del diálogo
            dismissOnBackPress = true,
            // Bloque el diálogo para que no se pueda salir pulsando fuera (en false)
            dismissOnClickOutside = true
        )

    ) {
        // Contenedor del diálogo (Reloj para la selección de horas)
        Card(
            modifier = modifier
                .clip(MaterialTheme.shapes.medium)
                .border(
                    width = 1.dp,
                    color = myColors.onSecondary,
                    shape = MaterialTheme.shapes.medium
                )
        ) {
            // Espacio superior
            Spacer(
                modifier = Modifier
                    .height(8.dp)
                    .fillMaxWidth()
                    .background(myColors.background)
            )
            // Título
            MyAppText(
                text = title,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(myColors.background),
                //                textAlign = TextAlign.Center,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = myColors.onBackground
            )
            // Espacio entre el título y el reloj
            Spacer(
                modifier = Modifier
                    .height(8.dp)
                    .fillMaxWidth()
                    .background(myColors.background)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(myColors.background),
                contentAlignment = Alignment.Center
            ) {
                // Muestra la interfaz del reloj
                TimePicker(
                    // Guarda el estado del reloj (hora seleccionada)
                    timePickerState,
                    // Tipo de diseño vertical
                    layoutType = TimePickerLayoutType.Vertical,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = myColors.primary, // Esfera reloj
                        clockDialSelectedContentColor = myColors.primary, // Número seleccionado
                        clockDialUnselectedContentColor = myColors.onPrimary, // Número no seleccionados
                        selectorColor = myColors.onPrimary, // Selector
                        containerColor = myColors.background,
                        periodSelectorBorderColor = Color.Red, // Borde periodo 24h
                        periodSelectorUnselectedContentColor = myColors.onPrimary, // Texto periodo no seleccionado
                        periodSelectorUnselectedContainerColor = Color.Red, // Fondo periodo no seleccionado
                        periodSelectorSelectedContainerColor = myColors.onPrimary, // Fondo periodo seleccionado
                        periodSelectorSelectedContentColor = Color.Red, // Texto periodo seleccionado

                        timeSelectorSelectedContainerColor = myColors.primary, // Fondo horas
                        timeSelectorUnselectedContainerColor = myColors.background, // Fondo minutos
                        timeSelectorSelectedContentColor = myColors.onPrimary, // Texto seleccionado
                        timeSelectorUnselectedContentColor = myColors.onTertiary, // Texto no seleccionado
                    )
                )
            }

            // Zona de los botones de cancelar y confirmar
            Row(
                modifier = Modifier
                    .background(myColors.background)
                    .fillMaxWidth()
                    .padding(bottom = Dimens.SpacingMedium),
                horizontalArrangement = Arrangement.SpaceAround,
            ) {

                Box(
                    modifier = Modifier
                        .clip(shape = MaterialTheme.shapes.medium)
                        .background(myColors.primary)
                        .border(
                            width = 0.4.dp,
                            shape = MaterialTheme.shapes.medium,
                            brush = MyDynamicBrush()
                        )
                ) {

                    // Botón de cancelar
                    TextButton(
                        onClick = { onDismiss() }, // Se oculta el diálogo
                        colors = ButtonDefaults.textButtonColors(contentColor = myColors.onPrimary),
                    ) {
                        // Texto del botón
                        MyAppText(
                            stringResource(R.string.cancel),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.medium)
                        .background(myColors.primary)
                        .border(
                            width = 0.4.dp,
                            shape = MaterialTheme.shapes.medium,
                            brush = MyDynamicBrush()
                        )
                ) {
                    // Botón de confirmar
                    TextButton(
                        onClick = {
                            // valor de las horas
                            val hours = timePickerState.hour
                            // valor de los minutos
                            val minutes = timePickerState.minute
                            // Se pasan los valores a la función onTimeSelected
                            onTimeSelected(hours, minutes)
                            // Se oculta el diálogo
                            onDismiss()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = myColors.onPrimary)
                    ) {
                        // Texto del botón
                        MyAppText(
                            stringResource(R.string.confirm),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}



