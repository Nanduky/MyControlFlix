@file:OptIn(ExperimentalMaterial3Api::class)

package com.nanduky.mycontrolflix.ui.composables

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.components.rememberDynamicBrush
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyTheme
import com.nanduky.mycontrolflix.ui.theme.dynamicBorder

/**
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyDialogs.kt
 * Fecha de creación: 14/07/2025
 * Fecha de revisión: 29/03/2026
 * Fecha de revisión: 02/04/2026
 *
 * Diálogos personalizados para la selección de fecha y hora.
 */

/** Diálogo de selección de fecha para otros Días */
@Composable
fun MyDateDialog(
    initialDateMillis: Long? = null,
    onDismiss: () -> Unit,
    onDateSelected: (Int, Int, Int) -> Unit,
) {
    // Capturamos la orientación
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    // Calculamos la fecha por defecto (ayer) SOLO si no recibimos nada
    val yesterdayMillis =
        remember {
            java.time.LocalDate
                .now()
                .minusDays(1)
                .atStartOfDay(java.time.ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        }

    //    Él se encargará de guardar la fecha al girar si no lo molestamos.
    val datePickerState =
        rememberDatePickerState(
            initialSelectedDateMillis =
                initialDateMillis ?: yesterdayMillis,
            yearRange = (1950..2050),
        )

    //    Este bloque se ejecuta cuando 'isLandscape' cambia (al girar).
    //    NO destruye el estado, solo ejecuta el código que hay dentro.
    LaunchedEffect(isLandscape) {
        datePickerState.displayMode =
            if (isLandscape) {
                DisplayMode.Input
            } else {
                DisplayMode.Picker
            }
    }

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                datePickerState.selectedDateMillis?.let { millis ->
                    val date =
                        java.time.Instant
                            .ofEpochMilli(millis)
                            .atZone(java.time.ZoneOffset.UTC) // Los DatePicker siempre devuelven UTC
                            .toLocalDate()

                    onDateSelected(
                        date.dayOfMonth,
                        date.monthValue,
                        date.year,
                    )
                }
                onDismiss()
            }) {
                MyAppText(
                    text = stringResource(R.string.my_dialogs_confirm),
                    color = MyTheme.colors.onSecondary,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                MyAppText(
                    text = stringResource(R.string.my_dialogs_cancel),
                    color = MyTheme.colors.onSecondary,
                )
            }
        },
        colors =
            DatePickerDefaults.colors(
                containerColor = MyTheme.colors.secondary,
            ),
    ) {
        DatePicker(
            state = datePickerState,
            colors =
                DatePickerDefaults.colors(
                    containerColor = MyTheme.colors.primary, // Fondo DatePicker
                    titleContentColor = MyTheme.colors.onBackground, // Titulo
                    headlineContentColor = MyTheme.colors.onBackground, // Fecha seleccionada
                    weekdayContentColor = MyTheme.colors.background, // Nombre del día de la semana
                    navigationContentColor = MyTheme.colors.onBackground, // Flechas de navegación
                    yearContentColor = MyTheme.colors.onBackground, // color años a elegir
                    currentYearContentColor = MyTheme.colors.onSecondary, // Año actual a elegir
                    selectedYearContentColor = MyTheme.colors.primary, // Año elegido
                    selectedYearContainerColor = MyTheme.colors.onPrimary, // fondo del Año elegido
                    dayContentColor = MyTheme.colors.onPrimary, // color de los días
                    selectedDayContentColor = MyTheme.colors.secondary, // color del día seleccionado
                    selectedDayContainerColor = MyTheme.colors.onSecondary, // fondo del día seleccionado
                    todayContentColor = MyTheme.colors.onBackground, // color del día de hoy
                    todayDateBorderColor = MyTheme.colors.onBackground, // borde del día de hoy
                    dividerColor = MyTheme.colors.background,
                ),
        )
    }
}

// Diálogo de selección de horas
@Composable
fun MyTimePicker(
    modifier: Modifier = Modifier,
    title: String,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit, // Función a ejecutar al cerrar el diálogo
    onTimeSelected: (Int, Int) -> Unit, // Función a ejecutar al seleccionar una hora
) {
    // Valor que contendrá la hora seleccionada
    val timePickerState =
        rememberTimePickerState(
            initialHour = initialHour,
            initialMinute = initialMinute,
            is24Hour = true,
        )

    // Muestra el diálogo si es true
    Dialog(
        // Al cerrar el diálogo, se oculta
        onDismissRequest = onDismiss, // Llama a la función de cierre y oculta el diálogo
        properties =
            DialogProperties(
                // Llama al dismiss cuando se pulsa fuera del diálogo
                dismissOnBackPress = true,
                // Bloque el diálogo para que no se pueda salir pulsando fuera (en false)
                dismissOnClickOutside = true,
            ),
    ) {
        MyTimePickerContent(
            modifier = modifier,
            title = title,
            timePickerState = timePickerState,
            onDismiss = onDismiss,
            onTimeSelected = onTimeSelected,
        )
    }
}

/** Contenido interno del TimePicker — separado para poder testearlo sin Dialog */
@Composable
internal fun MyTimePickerContent(
    modifier: Modifier = Modifier,
    title: String,
    timePickerState: TimePickerState,
    onDismiss: () -> Unit,
    onTimeSelected: (Int, Int) -> Unit,
) {
    // Contenedor del diálogo (Reloj para la selección de horas)
    Card(
        modifier =
            modifier
                .clip(MaterialTheme.shapes.medium)
                .border(
                    width = 1.dp,
                    color = MyTheme.colors.onSecondary,
                    shape = MaterialTheme.shapes.medium,
                ),
    ) {
        Column(
            modifier =
                Modifier
                    .background(MyTheme.colors.background)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Título
            MyAppText(
                text = title,
                modifier = Modifier.padding(vertical = Dimens.SpacingLarge),
                textAlign = TextAlign.Center,
                fontSize = Dimens.FontSizeNormal,
                fontWeight = FontWeight.Bold,
                color = MyTheme.colors.onBackground,
            )

            // Reloj
            TimePicker(
                // Guarda el estado del reloj (hora seleccionada)
                state = timePickerState,
                // Tipo de diseño vertical
                layoutType = TimePickerLayoutType.Vertical,
                colors =
                    TimePickerDefaults.colors(
                        clockDialColor = MyTheme.colors.primary, // Esfera reloj
                        clockDialSelectedContentColor = MyTheme.colors.primary, // Número seleccionado
                        clockDialUnselectedContentColor = MyTheme.colors.onPrimary, // Número no seleccionados
                        selectorColor = MyTheme.colors.onPrimary, // Selector
                        containerColor = MyTheme.colors.background,
                        timeSelectorSelectedContainerColor = MyTheme.colors.primary, // Fondo horas
                        timeSelectorUnselectedContainerColor = MyTheme.colors.background, // Fondo minutos
                        timeSelectorSelectedContentColor = MyTheme.colors.onPrimary, // Texto seleccionado
                        timeSelectorUnselectedContentColor = MyTheme.colors.onTertiary, // Texto no seleccionado
                    ),
            )

            // Zona de los botones de cancelar y confirmar
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = Dimens.SpacingNormal),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                // Botón de cancelar
                MyDialogButtons(
                    texto = stringResource(R.string.my_dialogs_cancel),
                    onClick = onDismiss,
                )

                // Botón de confirmar
                MyDialogButtons(
                    texto = stringResource(R.string.my_dialogs_confirm),
                    onClick = {
                        // Se pasan los valores a la función onTimeSelected
                        onTimeSelected(timePickerState.hour, timePickerState.minute)
                        // Se oculta el diálogo
                        onDismiss()
                    },
                )
            }
        }
    }
}

/** Función para los botones confirmar y cancelar */
@Composable
private fun MyDialogButtons(
    texto: String,
    onClick: () -> Unit,
) {
    // Obtener el dynamicBrush
    val brush = rememberDynamicBrush()
    Box(
        modifier =
            Modifier
                .clip(MaterialTheme.shapes.medium)
                .background(MyTheme.colors.primary)
                .dynamicBorder(
                    shape = MaterialTheme.shapes.medium,
                    brush = brush,
                ).semantics(mergeDescendants = true) {},
    ) {
        TextButton(
            onClick = onClick,
            colors = ButtonDefaults.textButtonColors(contentColor = MyTheme.colors.onPrimary),
        ) {
            MyAppText(
                text = texto,
                fontSize = Dimens.FontSizeLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
