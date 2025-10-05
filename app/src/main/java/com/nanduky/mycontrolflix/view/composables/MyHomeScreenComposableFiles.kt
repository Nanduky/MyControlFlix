package com.nanduky.mycontrolflix.view.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.components.MyAppLabelFilled
import com.nanduky.mycontrolflix.ui.components.MyAppLabelUnderlined
import com.nanduky.mycontrolflix.ui.components.MyAppStyleButtonLarge
import com.nanduky.mycontrolflix.ui.components.MyAppStyleButton
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.theme.shapeLabelEnd
import com.nanduky.mycontrolflix.ui.theme.shapeLabelStart
import com.nanduky.mycontrolflix.view.screens.home.EnumADRStatus
import com.nanduky.mycontrolflix.ui.components.MyDynamicBrush

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyHomeScreenComposableFiles
 * Fecha de creación: 05/08/2025 a las 21:24
 * Archivo que contendrá los composable de la pantalla HomesScreen.kt
 *
 * Revisado
 */


/*********************************** ZONA FECHA **************************************************/
// Composable de la etiqueta Fecha
@Composable
// Obtiene texto desde strings.xml y dibuja la etiqueta sin fondo
fun LabelTitle(title: String) = Box { MyAppLabelUnderlined(title) }

@Composable
// ✅ BOTÓN "HOY": selecciona directamente la fecha de hoy sin abrir el calendario
fun ButtonToday(onClick: () -> Unit) {
    Box(
        modifier = Modifier.clickable { onClick() },
        contentAlignment = Alignment.Center
        // Dibuja el botón "Hoy"
    ) { MyAppStyleButtonLarge(stringResource(R.string.select_today)) }
}

// 📅 BOTÓN "OTRO DÍA": abre el diálogo para seleccionar manualmente la fecha
@Composable
fun ButtonOtherDay(onOtherDayClick: () -> Unit) {
    // Activa el diálogo y Dibuja el botón "Otro día"
    Box(
        modifier = Modifier.clickable { onOtherDayClick() },
        contentAlignment = Alignment.Center
    ) { MyAppStyleButtonLarge(stringResource(R.string.other_day)) }
}

// 🧾 Etiqueta con la fecha seleccionada o mensaje por defecto
@Composable
fun LabelDateSelected(selectedDate: String) {
    Row(Modifier.padding(start = 10.dp, end = 10.dp)) {
        val label = selectedDate.ifEmpty {
            // Si no, texto "Selecciona una fecha"
            stringResource(R.string.selected_date)
        }
        // Dibuja la etiqueta con fondo
        MyAppLabelFilled(label)
    }
}

/*********************************** ZONA FECHA **************************************************/

/*********************************** ZONA ADR ****************************************************/
// Etiqueta ADR
@Composable
fun LabelADR() {
    MyAppText(
        text = stringResource(R.string.adr),
        modifier = Modifier
            .height(40.dp)
            .wrapContentSize(Alignment.CenterStart),
        color = MaterialTheme.colorScheme.onBackground,
        fontSize = 20.sp,
        fontWeight = FontWeight.Normal
    )
}

// Botón si o no del ADR
@Composable
fun BotonSelectedADR(
    strValue: String,
    state: EnumADRStatus,
    selectedADR: EnumADRStatus,
    onSelectedName: (EnumADRStatus) -> Unit
) {
    // Cambia el valor seleccionado al pulsar
    MyRadioButtonADR(name = strValue, selected = state == selectedADR) { onSelectedName(state) }
}


// Función para controlar el RadioButton ADR
@Composable
fun MyRadioButtonADR(name: String, selected: Boolean, onItemSelected: () -> Unit) {
    Row(
        modifier = Modifier
            .clickable { onItemSelected() }
            .height(40.dp)
            .border(
                width = 0.4.dp,
                shape = MaterialTheme.shapes.small,
                brush = MyDynamicBrush()
            )
            .background(MaterialTheme.colorScheme.secondary)
            .padding(end = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            colors = RadioButtonDefaults.colors(
                selectedColor = Color.Green,
                unselectedColor = Color.Unspecified
            ),
            onClick = { onItemSelected() }
        )
        MyAppText(
            text = name,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onSecondary,
            fontWeight = FontWeight.Normal
        )
    }

}


/*********************************** ZONA ADR ****************************************************/

/*********************************** ZONA OTHER ACTIVITY'S ***************************************/
// Botón que te lleva a la vista de otras actividades
@Composable
fun BotonOtherActivity(navigateToOtherActivity: () -> Unit) {
    // Dibuja un botón con estilo personalizado
    Row(
        Modifier
            .padding(start = 10.dp, end = 10.dp)
            .clickable { navigateToOtherActivity() },
        // Distribuye el botón con espacio alrededor
        horizontalArrangement = Arrangement.SpaceAround
    ) { MyAppStyleButton(stringResource(R.string.other_activities)) }
}
/*********************************** ZONA OTHER ACTIVITY *****************************************/

/*********************************** ZONA HORAS DE TRABAJO ***************************************/


// Composable Hora de inicio y final con label de las horas
@Composable
fun SelectedHours(
    hourSelected: String,
    selectTimeWork: String,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 10.dp, end = 10.dp),
        horizontalArrangement = Arrangement.SpaceAround

    ) {
        // Botón "Hora inicio o final"
        Box(
            Modifier
                .weight(2f)
                .clickable { onClick() }
            // Dibuja el botón con estilo personalizado
        ) { MyAppStyleButton(hourSelected) }

        Spacer(Modifier.width(10.dp))

        // Etiqueta con valor por defecto (0h)
        Box(Modifier.weight(1f)) {
            // Etiqueta con hora seleccionada o "0h" si no hay selección
            val lbHoursZero = when {
                selectTimeWork.isNotEmpty() -> selectTimeWork
                else -> stringResource(R.string.hours_zero)
            }
            // Dibuja la etiqueta con fondo
            MyAppLabelFilled(lbHoursZero)
        }
    }
}

// Composable con las etiquetas de total horas y horas trabajadas
@Composable
fun LabelTotalHoras(totalTimeFormatted: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 10.dp, end = 10.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        // Etiqueta "Total de horas", alineada a la derecha, con esquinas redondeadas
        Box(modifier = Modifier.weight(2f)) {
            MyAppLabelFilled(
                text = stringResource(R.string.total_hours),
                modifier = Modifier.padding(end = 20.dp),
                shape = shapeLabelStart,
                Alignment.CenterEnd
            )
        }

        // Valor por defecto: "0h", con esquinas opuestas redondeadas
        Box(Modifier.weight(1f)) {
            MyAppLabelFilled(
                text = totalTimeFormatted,
                shape = shapeLabelEnd
            )
        }
    }
}
/*********************************** ZONA HORAS DE TRABAJO ***************************************/

/*********************************** ZONA DIETAS *************************************************/


// Composable con el tipo de dieta, el botón y el precio
@Composable
fun TipoDieta(tipo: String, navigateToSelectedDiet: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 10.dp, end = 10.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        // Etiqueta con el tipo de dieta
        Box(Modifier.weight(2f)) { MyAppLabelFilled(tipo) }
        Spacer(modifier = Modifier.width(5.dp))
        // Botón para seleccionar la dieta
        Box(
            Modifier
                .weight(2f)
                .clickable { navigateToSelectedDiet() }
        ) { MyAppStyleButton(stringResource(R.string.select)) }
        Spacer(modifier = Modifier.width(5.dp))
        // Etiqueta con el precio
        Box(Modifier.weight(1f)) { MyAppLabelFilled(stringResource(R.string.diets_zero)) }
    }
}

// Etiquetas Total dietas y precio total
@Composable
fun LabelsTotalDiets() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 10.dp, end = 10.dp),
    ) {
        Box(modifier = Modifier.weight(2f)) {
            MyAppLabelFilled(
                stringResource(R.string.total_diets),
                Modifier.padding(end = 20.dp),
                shape = shapeLabelStart,
                Alignment.CenterEnd
            )
        }
        Box(Modifier.weight(1f)) {
            MyAppLabelFilled(
                stringResource(R.string.diets_zero),
                shape = shapeLabelEnd
            )
        }
    }

}
/*********************************** ZONA DIETAS *************************************************/
/*********************************** ZONA BOTONES GUARDAR Y LIMPIAR ******************************/
// Botones de guardar y limpiar
@Composable
fun ButtonsSaveAndClean(
    onSaveClick: () -> Unit,
    onCleanClick: () -> Unit
) {

// Variable para las coroutines
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 10.dp, end = 10.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        // Botón Guardar
        Box(
            Modifier
                .weight(1f)
                .clickable(
                    onClick = onSaveClick
                )
        ) {
            MyAppStyleButtonLarge(stringResource(R.string.save))
        }
        Spacer(modifier = Modifier.width(15.dp))
        // Botón Limpiar
        Box(
            Modifier
                .weight(1f)
                .clickable(onClick = onCleanClick)
        ) {
            val clean = stringResource(R.string.clean)
            MyAppStyleButtonLarge(clean)
        }
    }
}
/*********************************** ZONA BOTONES GUARDAR Y LIMPIAR ******************************/


