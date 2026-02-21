package com.nanduky.mycontrolflix.view.screens.home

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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.components.MyAppLabelFilled
import com.nanduky.mycontrolflix.ui.components.MyAppLabelUnderlined
import com.nanduky.mycontrolflix.ui.components.MyAppRadioButtonADR
import com.nanduky.mycontrolflix.ui.components.MyAppStyleButton
import com.nanduky.mycontrolflix.ui.components.MyAppStyleButtonLarge
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyTheme
import com.nanduky.mycontrolflix.ui.theme.shapeLabelEnd
import com.nanduky.mycontrolflix.ui.theme.shapeLabelStart
import java.util.Locale

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyHomeScreenComposableFiles.kt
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
    ) { MyAppStyleButtonLarge(stringResource(R.string.my_homescreen_button_select_today)) }
}

// 📅 BOTÓN "OTRO DÍA": abre el diálogo para seleccionar manualmente la fecha
@Composable
fun ButtonOtherDay(onOtherDayClick: () -> Unit) {
    // Activa el diálogo y Dibuja el botón "Otro día"
    Box(
        modifier = Modifier.clickable { onOtherDayClick() },
        contentAlignment = Alignment.Center
    ) { MyAppStyleButtonLarge(stringResource(R.string.my_homescreen_button_other_day)) }
}

// 🧾 Etiqueta con la fecha seleccionada o mensaje por defecto
@Composable
fun LabelDateSelected(dateText: String) {
    Row(Modifier.padding(horizontal = Dimens.SpacingNormal)) {
        // Dibuja la etiqueta con fondo
        MyAppLabelFilled(dateText)
    }
}

/*********************************** ZONA FECHA **************************************************/

/*********************************** ZONA ADR ****************************************************/
// Etiqueta ADR
@Composable
fun LabelADR() {
    MyAppText(
        text = stringResource(R.string.my_homescreen_header_adr),
        modifier = Modifier
            .height(Dimens.HeightRowNormal)
            .wrapContentSize(Alignment.CenterStart),
        color = MaterialTheme.colorScheme.onBackground,
        fontSize = Dimens.FontSizeMedium,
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
    MyAppRadioButtonADR(name = strValue, selected = state == selectedADR) { onSelectedName(state) }
}


/*********************************** ZONA ADR ****************************************************/

/*********************************** ZONA OTHER ACTIVITY'S ***************************************/
// Botón que te lleva a la vista de otras actividades
@Composable
fun BotonOtherActivity(navigateToOtherActivity: () -> Unit) {
    // Dibuja un botón con estilo personalizado
    Row(
        Modifier
            .padding(horizontal = Dimens.SpacingNormal)
            .clickable { navigateToOtherActivity() },
        // Distribuye el botón con espacio alrededor
        horizontalArrangement = Arrangement.SpaceAround
    ) { MyAppStyleButton(stringResource(R.string.my_homescreen_button_other_activities)) }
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
            .padding(horizontal = Dimens.SpacingNormal),
        horizontalArrangement = Arrangement.SpaceAround

    ) {
        // Botón "Hora inicio o final"
        Box(
            Modifier
                .weight(2f)
                .clickable { onClick() }
            // Dibuja el botón con estilo personalizado
        ) { MyAppStyleButton(hourSelected) }

        Spacer(Modifier.width(Dimens.SpacingMedium))

        // Etiqueta con valor por defecto (0h)
        Box(Modifier.weight(1f)) {
            // Dibuja la etiqueta con fondo
            MyAppLabelFilled(selectTimeWork)
        }
    }
}

// Composable con las etiquetas de total horas y horas trabajadas
@Composable
fun LabelTotalHoras(totalTimeFormatted: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.SpacingNormal),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        // Etiqueta "Total de horas", alineada a la derecha, con esquinas redondeadas
        Box(modifier = Modifier.weight(2f)) {
            MyAppLabelFilled(
                text = stringResource(R.string.my_homescreen_label_total_hours),
                modifier = Modifier.padding(end = Dimens.SpacingNormal),
                shape = shapeLabelStart,
                alignment = Alignment.CenterEnd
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
fun TipoDieta(
    tipo: String,
    price: Double?,
    btnSelectedText: String,
    navigateToSelectedDiet: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.SpacingNormal),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        // Etiqueta con el tipo de dieta
        Box(Modifier.weight(2f)) { MyAppLabelFilled(tipo) }
        Spacer(modifier = Modifier.width(Dimens.SpacingMedium))
        // Botón para seleccionar la dieta
        Box(
            Modifier
                .weight(2f)
                .clickable { navigateToSelectedDiet() }
        ) {
            val isSelected = btnSelectedText != stringResource(R.string.my_homescreen_button_select)
            val textColor =
                if (isSelected) MyTheme.customColors.success else MyTheme.colors.onPrimary
            val fontSize = if (isSelected) Dimens.FontSizeExtraSmall else Dimens.FontSizeMedium
            val fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal


            MyAppStyleButton(
                text = btnSelectedText,
                textColor = textColor,
                fontSize = fontSize,
                fontWeight = fontWeight
            )
        }
        Spacer(modifier = Modifier.width(Dimens.SpacingMedium))
        // Etiqueta con el precio
        Box(Modifier.weight(1f)) {
            val priceText = if (price != null && price > 0) {
                String.format(Locale.getDefault(), "%.2f", price)
            } else {
                stringResource(R.string.my_homescreen_label_diets_zero)
            }
            MyAppLabelFilled(priceText)
        }
    }
}

// Etiquetas Total dietas y precio total
@Composable
fun LabelsTotalDiets(totalPrice: Double) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.SpacingNormal),
    ) {
        Box(modifier = Modifier.weight(2f)) {
            MyAppLabelFilled(
                stringResource(R.string.my_homescreen_label_total_diets),
                Modifier.padding(end = Dimens.SpacingLarge),
                shape = shapeLabelStart,
                alignment = Alignment.CenterEnd
            )
        }
        Box(Modifier.weight(1f)) {
            val priceText = if (totalPrice > 0) {
                String.format(Locale.getDefault(), "%.2f€", totalPrice)
            } else {
                stringResource(R.string.my_homescreen_label_diets_zero)
            }
            MyAppLabelFilled(
                text = priceText, // <-- USA el valor calculado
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
    isSaveEnabled: Boolean,
    isEditing: Boolean,
    onSaveClick: () -> Unit,
    onCleanClick: () -> Unit
) {

// Variable para las coroutines
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.SpacingNormal),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        // Botón Guardar
        Box(
            Modifier
                .weight(1f)
                .clickable(
                    enabled = isSaveEnabled,
                    onClick = onSaveClick
                )
        ) {
            val buttonText = if (isEditing) {
                stringResource(R.string.my_homescreen_button_update)

            } else {
                stringResource(R.string.my_homescreen_button_save)
            }
            MyAppStyleButtonLarge(
                text = buttonText,
                enabled = isSaveEnabled
            )
        }
        Spacer(modifier = Modifier.width(Dimens.SpacingNormal))
        // Botón Limpiar
        Box(
            Modifier
                .weight(1f)
                .clickable(onClick = onCleanClick)
        ) {
            val clean = stringResource(R.string.my_homescreen_button_clean)
            MyAppStyleButtonLarge(clean)
        }
    }
}
/*********************************** ZONA BOTONES GUARDAR Y LIMPIAR ******************************/


