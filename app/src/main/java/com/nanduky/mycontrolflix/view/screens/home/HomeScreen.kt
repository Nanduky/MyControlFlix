@file:OptIn(ExperimentalMaterial3Api::class)

package com.nanduky.mycontrolflix.view.screens.home

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.ui.components.ChangelogDialog
import com.nanduky.mycontrolflix.ui.components.MyAppDivider
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.composables.DatePickerBridge
import com.nanduky.mycontrolflix.ui.composables.TimePickerBridge
import com.nanduky.mycontrolflix.ui.model.mappers.stringResId
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.ui.theme.MyTheme
import com.nanduky.mycontrolflix.utils.HandleDoubleBackToExit
import com.nanduky.mycontrolflix.utils.formatTime
import com.nanduky.mycontrolflix.utils.formatTotalMinutes
import com.nanduky.mycontrolflix.utils.toSpanishEuroFormat
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: HomeScreen.kt
 * Fecha de creación: 26/07/2025 a las 9:54
 * Fecha de revisión: 13/12/2026
 *
 */

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    snackBarHostState: SnackbarHostState,
    listState: LazyListState,
    onAction: (HomeAction) -> Unit,
    navigateToOtherActivity: () -> Unit,
    navigateToSelectedDiet: (EnumDietaDetalle) -> Unit,
) {
    // Atajo para los colores del tema.
    val myColors = MaterialTheme.colorScheme

    // Recursos de string para valores por defecto.
    val hoursZeroText = stringResource(R.string.my_homescreen_label_hours_zero)
    val selectedDateText = stringResource(R.string.my_homescreen_label_selected_date)

    // Dialog para las opciones de guardar si existe o no
    if (uiState.duplicateDateToConfirm != null) {
        val actualizado = stringResource(R.string.home_dialog_title_update)
        val duplicado = stringResource(R.string.home_dialog_title_duplicate)
        val confirmar = R.string.home_dialog_message_update
        val mensajeSobrescribir = R.string.home_dialog_message_overwrite
        val botonSobrescribir = stringResource(R.string.home_dialog_button_overwrite)
        val actualizar = stringResource(R.string.my_homescreen_button_update)
        val cancelar = stringResource(R.string.my_dialogs_cancel)

        val titleText = if (uiState.isEditing) actualizado else duplicado
        val messageText =
            if (uiState.isEditing) {
                stringResource(confirmar, uiState.duplicateDateToConfirm)
            } else {
                stringResource(mensajeSobrescribir, uiState.duplicateDateToConfirm)
            }
        val confirmButtonText = if (uiState.isEditing) actualizar else botonSobrescribir
        AlertDialog(
            onDismissRequest = { onAction(HomeAction.OnDismissDialog) },
            title = { Text(text = titleText) },
            text = { Text(text = messageText) },
            confirmButton = {
                Button(onClick = { onAction(HomeAction.OnConfirmOverwrite) }) {
                    Text(confirmButtonText)
                }
            },
            dismissButton = {
                Button(onClick = { onAction(HomeAction.OnDismissDialog) }) {
                    Text(cancelar)
                }
            },
        )
    }

    if (uiState.showExtrasMergeDialog) {
        AlertDialog(
            onDismissRequest = { onAction(HomeAction.OnDismissExtrasDialog) },
            title = { Text(text = stringResource(R.string.home_dialog_extras_title)) },
            text = {
                Text(
                    text =
                        stringResource(
                            R.string.home_dialog_extras_message,
                            uiState.originalExtras.toSpanishEuroFormat(),
                            uiState.extras.toSpanishEuroFormat(),
                            (uiState.originalExtras + uiState.extras).toSpanishEuroFormat(),
                        ),
                )
            },
            confirmButton = {
                Button(onClick = { onAction(HomeAction.OnConfirmAddExtras) }) {
                    Text(stringResource(R.string.home_dialog_extras_button_add))
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingS)) {
                    TextButton(onClick = { onAction(HomeAction.OnDismissExtrasDialog) }) {
                        Text(stringResource(R.string.my_dialogs_cancel))
                    }
                    Button(onClick = { onAction(HomeAction.OnConfirmReplaceExtras) }) {
                        Text(stringResource(R.string.home_dialog_extras_button_replace))
                    }
                }
            },
        )
    }

    // Diálogo automático de novedades al detectar una nueva versión.
    if (uiState.showChangelogDialog) {
        ChangelogDialog(
            onDismiss = { onAction(HomeAction.OnDismissChangelogDialog) },
            showAllVersions = false,
        )
    }

    // Controla si se ha pulsado dos veces el botón "Atrás" para salir de la app
    HandleDoubleBackToExit(
        onBackPressed = { onAction(HomeAction.OnNavigateBackAttempt) },
    )

    LaunchedEffect(uiState.savedBannerDate) {
        if (uiState.savedBannerDate != null) {
            delay(2500.milliseconds)
            onAction(HomeAction.OnDismissSuccessBanner)
        }
    }

    Scaffold(
        // Muestra el snackBar personalizado (Toast)
        snackbarHost = {
            SnackbarHost(hostState = snackBarHostState) { snackBarData ->
                Snackbar(
                    snackbarData = snackBarData,
                    containerColor = myColors.onBackground,
                    contentColor = myColors.background,
                    shape = MaterialTheme.shapes.medium,
                    modifier =
                        Modifier
                            .padding(Dimens.SpacingL)
                            .fillMaxWidth(),
                )
            }
        },
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            // Lista vertical con scroll (LazyColumn) que contiene toda la pantalla
            LazyColumn(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(myColors.background)
                        .padding(top = (paddingValues.calculateTopPadding() - Dimens.SpacingTopOffset).coerceAtLeast(0.dp)),
                state = listState,
            ) {
                // Label Fecha
                item { LabelTitle(stringResource(R.string.homescreen_header_date)) }
                item { Spacer(Modifier.height(Dimens.SpacingXS)) }

                // Botones selección días
                item {
                    Row(
                        Modifier.padding(horizontal = Dimens.SpacingL),
                        horizontalArrangement = Arrangement.SpaceAround,
                    ) {
                        // ✅ BOTÓN "HOY": selecciona directamente la fecha de hoy sin abrir el calendario
                        Box(modifier = Modifier.weight(1f)) {
                            ButtonToday { onAction(HomeAction.OnTodaySelected) }
                        }
                        // Espacio horizontal entre los botones
                        Spacer(Modifier.width(Dimens.SpacingL))

                        // 📅 BOTÓN "OTRO DÍA": abre el diálogo para seleccionar manualmente la fecha
                        Box(modifier = Modifier.weight(1f)) {
                            // Muestra el diálogo para seleccionar una fecha
                            DatePickerBridge(
                                initialDateMillis = uiState.selectedDateMillis,
                                onDateChange = { day, month, year ->
                                    onAction(HomeAction.OnOtherDaySelected(day, month, year))
                                },
                            ) { onClick ->
                                ButtonOtherDay(onOtherDayClick = onClick)
                            }
                        }
                    }
                }

                // Spacer
                item { Spacer(modifier = Modifier.height(Dimens.SpacingL)) }
                // 🧾 Etiqueta con la fecha seleccionada o mensaje por defecto
                item {
                    val dateToShow = uiState.selectedDate.ifEmpty { selectedDateText }
                    LabelDateSelected(dateText = dateToShow)
                }

                // Spacer separator ************************ FIN FECHA *********************************
                item { MyAppDivider() }

                // ADR
                item {
                    // Estado local para guardar la selección del usuario del ADR (inicialmente "No")
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimens.SpacingL),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Etiqueta ADR
                        LabelADR()
                        Spacer(modifier = Modifier.weight(1f))

                        // 🔘 Botón "Sí"

                        BotonSelectedADR(
                            strValue = stringResource(R.string.homescreen_radiobutton_yes),
                            state = EnumADRStatus.SI,
                            selectedADR = uiState.selectedADR,
                            onSelectedName = { status -> onAction(HomeAction.OnADRChange(status)) },
                        )

                        Spacer(modifier = Modifier.width(Dimens.SpacingS))

                        // 🔘 Botón "No"
                        BotonSelectedADR(
                            strValue = stringResource(R.string.homescreen_radiobutton_no),
                            state = EnumADRStatus.NO,
                            selectedADR = uiState.selectedADR,
                            onSelectedName = { status -> onAction(HomeAction.OnADRChange(status)) },
                        )
                    }
                }

                // Spacer separator ************************ FIN ADR ***********************************
                item { MyAppDivider() }

                // Bottom others activity's
                item { BotonOtherActivity(navigateToOtherActivity) }

                // Spacer separator ************************ FIN OTRAS ACTIVIDADES *********************
                item { MyAppDivider() }

                // Label Horas de trabajo
                item { LabelTitle(stringResource(R.string.homescreen_header_working_hours)) }

                // Horas de inicio
                item {
                    // Llama a las funciones que pintan la hora seleccionada
                    TimePickerBridge(
                        title = stringResource(R.string.home_screen_select_start_time),
                        initialTime = uiState.startTime,
                        onTimeChange = { status -> onAction(HomeAction.OnStartTimeChange(status)) },
                    ) { onClickLambda ->
                        SelectedHours(
                            hourSelected = stringResource(R.string.homescreen_button_hour_start),
                            selectTimeWork =
                                formatTime(
                                    time = uiState.startTime,
                                    defaultString = hoursZeroText,
                                ),
                        ) {
                            onClickLambda()
                        }
                    }
                }

                // Spacer entre botones
                item { Spacer(Modifier.height(Dimens.SpacingXS)) }

                // Horas de finalization
                item {
                    // Llama a las funciones que pintan la hora seleccionada
                    TimePickerBridge(
                        title = stringResource(R.string.home_screen_select_end_time),
                        initialTime = uiState.endTime,
                        onTimeChange = { status -> onAction(HomeAction.OnEndTimeChange(status)) },
                    ) { onClickLambda ->
                        SelectedHours(
                            hourSelected = stringResource(R.string.homescreen_button_hour_end),
                            selectTimeWork =
                                formatTime(
                                    time = uiState.endTime,
                                    defaultString = hoursZeroText,
                                ),
                        ) {
                            onClickLambda()
                        }
                    }
                }

                // Spacer entre botones
                item { Spacer(Modifier.height(Dimens.SpacingXS)) }

                // Horas trabajadas
                item { LabelTotalHoras(formatTotalMinutes(uiState.totalMinutes)) }

                // Spacer separator ************************ FIN HORAS DE TRABAJO **********************
                item { MyAppDivider() }

                // Label Dietas
                item { LabelTitle(stringResource(R.string.homescreen_header_diets)) }

                // Tipos de dieta, botones y precios
                items(
                    count = uiState.dietsDetallesToShow.size,
                    { index -> uiState.dietsDetallesToShow[index].name },
                ) { index ->

                    val dieta = uiState.dietsDetallesToShow[index]
                    val selectedDietInfo = uiState.selectedDiets[dieta]
                    val buttonText =
                        selectedDietInfo?.name ?: stringResource(R.string.my_homescreen_button_select)

                    TipoDieta(
                        tipo = stringResource(dieta.stringResId),
                        price = uiState.selectedDiets[dieta]?.price,
                        btnSelectedText = buttonText,
                        isSelected = selectedDietInfo != null,
                    ) {
                        // Navega a la pantalla de dietas
                        navigateToSelectedDiet(dieta)
                    }
                    Spacer(Modifier.height(Dimens.SpacingXS))
                }

                // Etiquetas Total dietas y precio totalTotal dietas
                item {
                    // Suma todos los precios del mapa que no sean nulos.
                    LabelsTotalDiets(uiState.totalDietsPrice)
                }

                // Spacer separator ******************************** FIN DIETAS ************************
                item { MyAppDivider() }

                // Extras manuales
                item { LabelTitle(stringResource(R.string.homescreen_header_extras)) }
                item { Spacer(Modifier.height(Dimens.SpacingXS)) }
                item {
                    ExtrasInputRow(
                        extrasText = uiState.extrasInput,
                        onExtrasChange = { value -> onAction(HomeAction.OnExtrasChange(value)) },
                    )
                }

                // Spacer separator ******************************** FIN EXTRAS ************************
                item { MyAppDivider() }

                // Botones Guardar y Limpiar
                item {
                    ButtonsSaveAndClean(
                        isSaveEnabled = uiState.isEnabledButton,
                        isEditing = uiState.isEditing,
                        onSaveClick = { onAction(HomeAction.OnSaveForm) },
                        onCleanClick = { onAction(HomeAction.OnCleanForm) },
                    )
                }
                // Spacer
                item { Spacer(modifier = Modifier.height(Dimens.SpacingL)) }
            }

            // Banner flotante de confirmación de guardado
            AnimatedVisibility(
                visible = uiState.savedBannerDate != null,
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut(),
                modifier =
                    Modifier
                        .align(Alignment.TopCenter)
                        .padding(
                            top = paddingValues.calculateTopPadding() + Dimens.SpacingS,
                            start = Dimens.SpacingL,
                            end = Dimens.SpacingL,
                        ),
            ) {
                val bannerText =
                    if (uiState.savedBannerIsUpdate) {
                        stringResource(
                            R.string.home_screen_banner_updated_success,
                            uiState.savedBannerDate.orEmpty(),
                        )
                    } else {
                        stringResource(
                            R.string.home_screen_banner_saved_success,
                            uiState.savedBannerDate.orEmpty(),
                        )
                    }
                Surface(
                    color = MyTheme.colors.surface,
                    contentColor = MyTheme.colors.onSurface,
                    border = BorderStroke(1.dp, MyTheme.colors.primary.copy(alpha = 0.6f)),
                    shadowElevation = Dimens.SpacingXS,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clickable { onAction(HomeAction.OnDismissSuccessBanner) },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = Dimens.SpacingM, vertical = Dimens.SpacingM),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingS),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MyTheme.customColors.success,
                        )
                        MyAppText(
                            text = bannerText,
                            fontSize = Dimens.FontSizeS,
                            fontWeight = FontWeight.Bold,
                            color = MyTheme.colors.onSurface,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Acciones que la HomeScreen puede enviar al HomeViewModel.
 */
sealed interface HomeAction {
    data class OnADRChange(
        val selectedADR: EnumADRStatus,
    ) : HomeAction

    data class OnStartTimeChange(
        val time: TimeSelected?,
    ) : HomeAction

    data class OnEndTimeChange(
        val time: TimeSelected?,
    ) : HomeAction

    data class OnOtherDaySelected(
        val day: Int,
        val month: Int,
        val year: Int,
    ) : HomeAction

    data object OnSaveForm : HomeAction

    data object OnCleanForm : HomeAction

    data object OnConfirmOverwrite : HomeAction

    data object OnDismissDialog : HomeAction

    data object OnTodaySelected : HomeAction

    data object OnNavigateBackAttempt : HomeAction

    data object OnCancelEdit : HomeAction

    data object OnDismissSuccessBanner : HomeAction

    data class OnExtrasChange(
        val rawValue: String,
    ) : HomeAction

    data object OnConfirmAddExtras : HomeAction

    data object OnConfirmReplaceExtras : HomeAction

    data object OnDismissExtrasDialog : HomeAction

    data object OnDismissChangelogDialog : HomeAction
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenPreview() {
    MyControlFlixTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            HomeScreen(
                uiState =
                    HomeUiState(
                        selectedDate = "15/04/2026",
                        selectedADR = EnumADRStatus.NO,
                        totalMinutes = 480L,
                        totalDietsPrice = 25.50,
                    ),
                snackBarHostState = SnackbarHostState(),
                listState = rememberLazyListState(),
                onAction = {},
                navigateToOtherActivity = {},
                navigateToSelectedDiet = {},
            )
        }
    }
}
