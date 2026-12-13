package com.nanduky.mycontrolflix.view.screens.home

import android.content.res.Configuration
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.components.MyAppLabelFilled
import com.nanduky.mycontrolflix.ui.components.MyAppLabelUnderlined
import com.nanduky.mycontrolflix.ui.components.MyAppRadioButtonADR
import com.nanduky.mycontrolflix.ui.components.MyAppStyleButton
import com.nanduky.mycontrolflix.ui.components.MyAppStyleButtonLarge
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.components.rememberDynamicBrush
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.ui.theme.MyTheme
import com.nanduky.mycontrolflix.ui.theme.ShapeLabelEnd
import com.nanduky.mycontrolflix.ui.theme.ShapeLabelStart
import com.nanduky.mycontrolflix.ui.theme.dynamicBorder
import com.nanduky.mycontrolflix.ui.theme.shapes
import com.nanduky.mycontrolflix.utils.toSpanishDecimalFormat
import com.nanduky.mycontrolflix.utils.toSpanishEuroFormat

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: MyHomeScreenComposableFiles.kt
 * Fecha de creación: 05/08/2025 a las 21:24
 * Fecha de revisión 12/12/2026
 * Archivo que contendrá los composable de la pantalla HomesScreen.kt
 *
 */

// Composable de la etiqueta de los títulos
@Composable
fun LabelTitle(title: String) = Box { MyAppLabelUnderlined(title) }

/*********************************** ZONA FECHA **************************************************/
// ✅ BOTÓN "HOY": selecciona directamente la fecha de hoy sin abrir el calendario
@Composable
fun ButtonToday(onClick: () -> Unit) {
    Box(
        modifier = Modifier.clickable { onClick() },
        contentAlignment = Alignment.Center,
        // Dibuja el botón "Hoy"
    ) { MyAppStyleButtonLarge(stringResource(R.string.my_homescreen_button_select_today)) }
}

// 📅 BOTÓN "OTRO DÍA": abre el diálogo para seleccionar manualmente la fecha
@Composable
fun ButtonOtherDay(onOtherDayClick: () -> Unit) {
    // Activa el diálogo y Dibuja el botón "Otro día"
    Box(
        modifier = Modifier.clickable { onOtherDayClick() },
        contentAlignment = Alignment.Center,
    ) { MyAppStyleButtonLarge(stringResource(R.string.my_homescreen_button_other_day)) }
}

// 🧾 Etiqueta con la fecha seleccionada o mensaje por defecto
@Composable
fun LabelDateSelected(dateText: String) {
    Row(Modifier.padding(horizontal = Dimens.SpacingL)) {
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
        modifier =
            Modifier
                .height(Dimens.HeightRowM)
                .wrapContentSize(Alignment.CenterStart),
        color = MaterialTheme.colorScheme.onBackground,
        fontSize = Dimens.FontSizeM,
        fontWeight = FontWeight.Normal,
    )
}

// Botón si o no del ADR
@Composable
fun BotonSelectedADR(
    strValue: String,
    state: EnumADRStatus,
    selectedADR: EnumADRStatus,
    onSelectedName: (EnumADRStatus) -> Unit,
) {
    // Cambia el valor seleccionado al pulsar
    MyAppRadioButtonADR(name = strValue, selected = state == selectedADR) { onSelectedName(state) }
}

/*********************************** ZONA ADR ****************************************************/

/*********************************** ZONA OTHERS ACTIVITY ***************************************/
// Botón que te lleva a la vista de otras actividades
@Composable
fun BotonOtherActivity(navigateToOtherActivity: () -> Unit) {
    // Dibuja un botón con estilo personalizado
    Row(
        Modifier
            .padding(horizontal = Dimens.SpacingL)
            .clickable { navigateToOtherActivity() },
        // Distribuye el botón con espacio alrededor
        horizontalArrangement = Arrangement.SpaceAround,
    ) { MyAppStyleButton(stringResource(R.string.my_homescreen_button_other_activities)) }
}
/*********************************** ZONA OTHER ACTIVITY *****************************************/

/*********************************** ZONA HORAS DE TRABAJO ***************************************/

// Composable Hora de inicio y final con label de las horas
@Composable
fun SelectedHours(
    hourSelected: String,
    selectTimeWork: String,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.SpacingL),
        horizontalArrangement = Arrangement.SpaceAround,
    ) {
        // Botón "Hora inicio o final"
        Box(
            Modifier
                .weight(2f)
                .clickable { onClick() },
            // Dibuja el botón con estilo personalizado
        ) { MyAppStyleButton(hourSelected) }

        Spacer(Modifier.width(Dimens.SpacingS))

        // Etiqueta con valor por defecto (0 h)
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
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = Dimens.SpacingL,
                ),
        horizontalArrangement = Arrangement.SpaceAround,
    ) {
        // Etiqueta "Total de horas", alineada a la derecha, con esquinas redondeadas
        Box(modifier = Modifier.weight(2f)) {
            MyAppLabelFilled(
                text = stringResource(R.string.my_homescreen_label_total_hours),
                modifier =
                    Modifier
                        .padding(
                            end = Dimens.SpacingL,
                        ),
                shape = ShapeLabelStart,
                alignment = Alignment.CenterEnd,
            )
        }

        // Valor por defecto: "0 h", con esquinas opuestas redondeadas
        Box(Modifier.weight(1f)) {
            MyAppLabelFilled(
                text = totalTimeFormatted,
                shape = ShapeLabelEnd,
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
    isSelected: Boolean,
    navigateToSelectedDiet: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.SpacingL),
        horizontalArrangement = Arrangement.SpaceAround,
    ) {
        // Etiqueta con el tipo de dieta
        Box(Modifier.weight(2f)) { MyAppLabelFilled(tipo) }
        Spacer(modifier = Modifier.width(Dimens.SpacingS))
        // Botón para seleccionar la dieta
        Box(
            Modifier
                .weight(2f)
                .clickable { navigateToSelectedDiet() },
        ) {
            val textColor =
                if (isSelected) MyTheme.customColors.success else MyTheme.colors.onPrimary
            val fontSize = if (isSelected) Dimens.FontSizeXS else Dimens.FontSizeM
            val fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal

            MyAppStyleButton(
                text = btnSelectedText,
                textColor = textColor,
                fontSize = fontSize,
                fontWeight = fontWeight,
            )
        }
        Spacer(modifier = Modifier.width(Dimens.SpacingS))
        // Etiqueta con el precio
        Box(Modifier.weight(1f)) {
            val priceText =
                if (price != null && price > 0) {
                    price.toSpanishDecimalFormat()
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
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.SpacingL),
    ) {
        Box(modifier = Modifier.weight(2f)) {
            MyAppLabelFilled(
                stringResource(R.string.my_homescreen_label_total_diets),
                Modifier.padding(end = Dimens.SpacingXL),
                shape = ShapeLabelStart,
                alignment = Alignment.CenterEnd,
            )
        }
        Box(Modifier.weight(1f)) {
            val priceText =
                if (totalPrice > 0) {
                    totalPrice.toSpanishEuroFormat()
                } else {
                    stringResource(R.string.my_homescreen_label_diets_zero)
                }
            MyAppLabelFilled(
                text = priceText, // <-- USA el valor calculado
                shape = ShapeLabelEnd,
            )
        }
    }
}
/*********************************** ZONA DIETAS *************************************************/

/*********************************** ZONA EXTRAS *************************************************/

@Composable
fun ExtrasInputRow(
    extrasText: String,
    onExtrasChange: (String) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.SpacingL),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.weight(2f)) {
            MyAppLabelFilled(
                text = stringResource(R.string.my_homescreen_label_extras),
                modifier = Modifier.padding(end = Dimens.SpacingS),
                shape = shapes.small,
                height = Dimens.HeightRowL,
                alignment = Alignment.CenterEnd,
            )
        }
        Spacer(modifier = Modifier.width(Dimens.SpacingS))
        Box(
            modifier =
                Modifier
                    .weight(1f)
                    .height(Dimens.HeightRowL) // 40.dp (La misma altura que MyAppStyleButton)
                    .background(MyTheme.colors.surface, MaterialTheme.shapes.small)
                    .dynamicBorder(
                        // <-- Borde dinámico oficial de los botones
                        shape = MaterialTheme.shapes.small,
                        brush = rememberDynamicBrush(),
                        width = Dimens.BorderNormal,
                    ).padding(horizontal = Dimens.SpacingS),
            contentAlignment = Alignment.CenterEnd,
        ) {
            if (extrasText.isEmpty()) {
                MyAppText(
                    text = stringResource(R.string.my_homescreen_label_diets_zero),
                    fontSize = Dimens.FontSizeM,
                    color = MyTheme.colors.onSurface.copy(alpha = 0.45f),
                )
            }
            BasicTextField(
                value = extrasText,
                onValueChange = onExtrasChange,
                singleLine = true,
                textStyle =
                    TextStyle(
                        fontSize = Dimens.FontSizeM, // Mismo tamaño de fuente de la app
                        fontWeight = FontWeight.Bold,
                        color = MyTheme.colors.onSurface,
                        textAlign = TextAlign.End,
                    ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/*********************************** ZONA EXTRAS *************************************************/

/*********************************** ZONA BOTONES GUARDAR Y LIMPIAR ******************************/
// Botones de guardar y limpiar
@Composable
fun ButtonsSaveAndClean(
    isSaveEnabled: Boolean,
    isEditing: Boolean,
    onSaveClick: () -> Unit,
    onCleanClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.SpacingL),
        horizontalArrangement = Arrangement.SpaceAround,
    ) {
        // Botón Guardar
        Box(
            Modifier
                .weight(1f)
                .clickable(
                    enabled = isSaveEnabled,
                    onClick = onSaveClick,
                ),
        ) {
            val buttonText =
                if (isEditing) {
                    stringResource(R.string.my_homescreen_button_update)
                } else {
                    stringResource(R.string.my_homescreen_button_save)
                }
            MyAppStyleButtonLarge(
                text = buttonText,
                enabled = isSaveEnabled,
            )
        }
        Spacer(modifier = Modifier.width(Dimens.SpacingL))
        // Botón Limpiar
        Box(
            Modifier
                .weight(1f)
                .clickable(onClick = onCleanClick),
        ) {
            val clean = stringResource(R.string.my_homescreen_button_clean)
            MyAppStyleButtonLarge(clean)
        }
    }
}

/*********************************** ZONA BOTONES GUARDAR Y LIMPIAR ******************************/

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TipoDietaPreview() {
    MyControlFlixTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            TipoDieta(
                tipo = "Comida",
                price = 15.50,
                btnSelectedText = "NACIONAL",
                isSelected = true,
                navigateToSelectedDiet = {},
            )
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ExtrasInputRowPreview() {
    MyControlFlixTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ExtrasInputRow(
                extrasText = "50,00",
                onExtrasChange = {},
            )
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ButtonsSaveAndCleanPreview() {
    MyControlFlixTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ButtonsSaveAndClean(
                isSaveEnabled = true,
                isEditing = false,
                onSaveClick = {},
                onCleanClick = {},
            )
        }
    }
}
