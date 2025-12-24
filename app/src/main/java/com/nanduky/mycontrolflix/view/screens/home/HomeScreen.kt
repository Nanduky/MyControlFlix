package com.nanduky.mycontrolflix.view.screens.home

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: HomeScreen.kt
 * Fecha de creación: 26/07/2025 a las 9:54
 *
 * Revisado
 */

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nanduky.mycontrolflix.MainActivity
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.ui.components.MyAppDivider
import com.nanduky.mycontrolflix.ui.composables.DataPickerBridge
import com.nanduky.mycontrolflix.ui.composables.TimePickerBridge
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.utils.HandleDoubleBackToExit
import com.nanduky.mycontrolflix.utils.formatTime
import kotlinx.coroutines.flow.collectLatest


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel = hiltViewModel(),
    navigateToOtherActivity: () -> Unit,
    navigateToSelectedDiet: (EnumDietaDetalle, adr: String) -> Unit,
    onBottomBarChange: (@Composable () -> Unit) -> Unit
) {

    // Recoge el estado del ViewModel como un estado de Compose
    val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()
    // Variable para volver al inicio del formulario
    val listState = rememberLazyListState()
    // Atajo para los colores del tema.
    val myColors = MaterialTheme.colorScheme
    // Para el finish()
    val context = LocalContext.current
    // Estado del Snackbar. ( Antigüo Toast)
    val snackBarHostState = remember { SnackbarHostState() }

    // Recursos de string para valores por defecto.
    val hoursZeroText = stringResource(R.string.my_homescreen_label_hours_zero)
    val selectedDateText = stringResource(R.string.my_homescreen_label_selected_date)

    // Dialog para la opciones de guardar si existe o no
    if (uiState.diaDuplicadoParaConfirmar != null) {
        val titleText = if (uiState.isEditing) "Actualizar Día" else "Día Duplicado"
        val messageText = if (uiState.isEditing) {
            "La fecha ${uiState.diaDuplicadoParaConfirmar?.fecha} ya tiene datos. ¿Confirmas la actualización?"
        } else {
            "La fecha ${uiState.diaDuplicadoParaConfirmar?.fecha} ya existe. ¿Quieres sobrescribir los datos?"
        }
        val confirmButtonText = if (uiState.isEditing) "Actualizar" else "Sobrescribir"
        AlertDialog(
            onDismissRequest = { homeViewModel.onDismissDialog() },
            title = { Text(text =titleText) },
            text = { Text(text = messageText) },
            confirmButton = {
                Button(onClick = { homeViewModel.onConfirmOverwrite() }) {
                    Text(confirmButtonText)
                }
            },
            dismissButton = {
                Button(onClick = { homeViewModel.onDismissDialog() }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Recoge los eventos del ViewModel y los procesa
    LaunchedEffect(key1 = Unit) {
        homeViewModel.eventFlow.collectLatest { event ->
            when (event) {
                is HomeViewEvent.ShowSnackbar -> {
                    snackBarHostState.currentSnackbarData?.dismiss()
                    snackBarHostState.showSnackbar(
                        message = event.message,
                        duration = event.duration
                    )
                }

                is HomeViewEvent.ExitApp -> (context as? MainActivity)?.finishAffinity()
                is HomeViewEvent.ScrollToTop -> listState.animateScrollToItem(0)

                is HomeViewEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Controla si se ha pulsado dos veces el botón "Atrás" para salir de la app
    HandleDoubleBackToExit(
        onBackPressed = homeViewModel::onNavigateBackAttempt
    )

    Scaffold(
        // Muestra el snackBar personalizado (Toast)
        snackbarHost = {
            SnackbarHost(hostState = snackBarHostState) { snackBarData ->
                Snackbar(
                    snackbarData = snackBarData,
                    containerColor = myColors.onBackground,
                    contentColor = myColors.background,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .padding(Dimens.SpacingNormal)
                        .fillMaxWidth()
                )
            }
        }
    ) { paddingValues ->

// Lista vertical con scroll (LazyColumn) que contiene toda la pantalla
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(myColors.background)
                .padding(top = (paddingValues.calculateTopPadding() - 20.dp).coerceAtLeast(0.dp)),
            state = listState
        ) {
            // Label Fecha
            item { LabelTitle(stringResource(R.string.homescreen_header_date)) }
            item { Spacer(Modifier.height(5.dp)) }

            // Botones selección días
            item {
                Row(
                    Modifier.padding(horizontal = Dimens.SpacingNormal),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    // ✅ BOTÓN "HOY": selecciona directamente la fecha de hoy sin abrir el calendario
                    Box(modifier = Modifier.weight(1f)) {
                        ButtonToday(homeViewModel::onTodaySelected)
                    }
                    // Espacio horizontal entre los botones
                    Spacer(Modifier.width(15.dp))

                    // 📅 BOTÓN "OTRO DÍA": abre el diálogo para seleccionar manualmente la fecha
                    Box(modifier = Modifier.weight(1f)) {
                        // Muestra el dialogo para seleccionar una fecha
                        DataPickerBridge(
                            onDateChange = homeViewModel::onOtherDaySelected
                        ) { onClick ->
                            ButtonOtherDay(onOtherDayClick = onClick)
                        }
                    }
                }
            }

            // Spacer
            item { Spacer(modifier = Modifier.height(15.dp)) }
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
                        .padding(horizontal = Dimens.SpacingNormal)
                ) {
                    // Etiqueta ADR
                    Box(modifier = Modifier.weight(2f)) { LabelADR() }

                    // 🔘 Botón "Sí"
                    Box(modifier = Modifier.weight(1f)) {
                        BotonSelectedADR(
                            strValue = stringResource(R.string.homescreen_radiobutton_yes),
                            state = EnumADRStatus.SI,
                            selectedADR = uiState.selectedADR,
                            onSelectedName = homeViewModel::onADRChange
                        )
                    }

                    // 🔘 Botón "No"
                    Box(modifier = Modifier.weight(1f)) {
                        BotonSelectedADR(
                            strValue = stringResource(R.string.homescreen_radiobutton_no),
                            state = EnumADRStatus.NO,
                            selectedADR = uiState.selectedADR,
                            onSelectedName = homeViewModel::onADRChange
                        )
                    }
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
                    onTimeChange = homeViewModel::onStartTimeChange
                ) { onClickLambda ->
                    SelectedHours(
                        hourSelected = stringResource(R.string.homescreen_button_hour_start),
                        selectTimeWork = formatTime(
                            time = uiState.startTime,
                            defaultString = hoursZeroText
                        )
                    ) {
                        onClickLambda()
                    }
                }
            }

            // Spacer entre botones
            item { Spacer(Modifier.height(5.dp)) }

            // Horas de finalization
            item {
                // Llama a las funciones que pintan la hora seleccionada
                TimePickerBridge(
                    title = stringResource(R.string.home_screen_select_end_time),
                    initialTime = uiState.endTime,
                    onTimeChange = homeViewModel::onEndTimeChange
                ) { onClickLambda ->
                    SelectedHours(
                        hourSelected = stringResource(R.string.homescreen_button_hour_end),
                        selectTimeWork = formatTime(
                            time = uiState.endTime,
                            defaultString = hoursZeroText
                        )
                    ) {
                        onClickLambda()
                    }
                }
            }

            // Spacer entre botones
            item { Spacer(Modifier.height(5.dp)) }

            // Horas trabajadas
            item { LabelTotalHoras(uiState.totalTimeFormatted) }

            // Spacer separator ************************ FIN HORAS DE TRABAJO **********************
            item { MyAppDivider() }

            // Label Dietas
            item { LabelTitle(stringResource(R.string.homescreen_header_diets)) }

            // Tipos de dieta, botones y precios
            items(uiState.dietsDetallesToShow, key = {it.name}) { dieta ->

                val selectedDietInfo = uiState.selectedDiets[dieta]
                val buttonText =
                    selectedDietInfo?.name ?: stringResource(R.string.my_homescreen_button_select)

                TipoDieta(
                    tipo = stringResource(dieta.stringResId),
                    price = uiState.selectedDiets[dieta]?.price,
                    btnSelectedText = buttonText
                ) {
                    // Guarda la dieta seleccionada en el ViewModel
                    homeViewModel.setDietTypeToUpdate(dieta)
                    // Navega a la pantalla de dietas
                    navigateToSelectedDiet(dieta, uiState.selectedADR.name)
                }
                Spacer(Modifier.height(5.dp))
            }

            // Etiquetas Total dietas y precio totalTotal dietas
            item {
                // Suma todos los precios del mapa que no sean nulos.
                val totalDietsPrice = uiState.selectedDiets.values
                    .filterNotNull()
                    .sumOf { it.price }
                LabelsTotalDiets(totalDietsPrice)
            }

            // Spacer separator ******************************** FIN DIETAS ************************
            item { MyAppDivider() }

            // Botones Guardar y Limpiar
            item {
                ButtonsSaveAndClean(
                    isSaveEnabled = uiState.isEnabledButton,
                    isEditing = uiState.isEditing,
                    onSaveClick = { homeViewModel.onSaveForm() },
                    onCleanClick = homeViewModel::onCleanForm
                )
            }
            // Spacer
            item { Spacer(modifier = Modifier.height(15.dp)) }
        }
    }
}

