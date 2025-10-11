package com.nanduky.mycontrolflix.view.screens.home

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: HomeScreen.kt
 * Fecha de creación: 26/07/2025 a las 9:54
 *
 * Revisado
 */

import android.app.Activity
import android.app.Application
import android.content.pm.ActivityInfo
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nanduky.mycontrolflix.MainActivity
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.ui.components.MyAppDivider
import com.nanduky.mycontrolflix.ui.composables.DataPickerBridge
import com.nanduky.mycontrolflix.ui.theme.Dimens
import com.nanduky.mycontrolflix.utils.formatTime
import com.nanduky.mycontrolflix.utils.HandleDoubleBackToExit
import com.nanduky.mycontrolflix.view.composables.BotonOtherActivity
import com.nanduky.mycontrolflix.view.composables.BotonSelectedADR
import com.nanduky.mycontrolflix.view.composables.ButtonOtherDay
import com.nanduky.mycontrolflix.view.composables.ButtonToday
import com.nanduky.mycontrolflix.view.composables.ButtonsSaveAndClean
import com.nanduky.mycontrolflix.view.composables.LabelADR
import com.nanduky.mycontrolflix.view.composables.LabelDateSelected
import com.nanduky.mycontrolflix.view.composables.LabelTitle
import com.nanduky.mycontrolflix.view.composables.LabelTotalHoras
import com.nanduky.mycontrolflix.view.composables.LabelsTotalDiets
import com.nanduky.mycontrolflix.view.composables.SelectedHours
import com.nanduky.mycontrolflix.view.composables.TimePickerBridge
import com.nanduky.mycontrolflix.view.composables.TipoDieta
import kotlinx.coroutines.flow.collectLatest


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewHomeScreen() {
    HomeScreen(
        navigateToOtherActivity = { /* no-op para preview */ },
        navigateToSelectedDiet = { EnumDietaDetalle, adr -> /* no-op para preview */ }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(LocalContext.current.applicationContext as Application)
    ),
    navigateToOtherActivity: () -> Unit,
    navigateToSelectedDiet: (EnumDietaDetalle, adr: String) -> Unit
) {

    // Recoge el estado del ViewModel como un estado de Compose
    val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()
    // Variable para volver al inicio del formulario
    val listState = rememberLazyListState()
    // Variable que contendrá los colores de MaterialTheme
    val myColors = MaterialTheme.colorScheme

    // Guarda el estado del ADR, inicialmente "No" ( CONTROL DE ADR )
    val adrValue = uiState.selectedADR

    // Guarda la FECHA seleccionada en formato "dd/MM/yyyy" ( CONTROL DE LA FECHA )
    val selectedDate = uiState.selectedDate

    // Hora de inicio y fin agrupadas en Pair(Hora, Minuto) ( CONTROL DE HORAS DE TRABAJO )
    val startTime = uiState.startTime
    val endTime = uiState.endTime

    // Controlador de snackBar ( Antigüo Toast)
    val snackBarHostState = remember { SnackbarHostState() }

    // Para el finish()
    val context = LocalContext.current

    // Lista de tipos de dietas a mostrar
    val enumTipoDietasMostradas = remember {
        EnumDietaDetalle.entries.filter {
            it in listOf(
                EnumDietaDetalle.DESAYUNO,
                EnumDietaDetalle.COMIDA,
                EnumDietaDetalle.CENA,
                EnumDietaDetalle.DORMIR
            )
        }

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

                is HomeViewEvent.ExitApp -> {
                    (context as? MainActivity)?.finishAffinity()
                }

                is HomeViewEvent.ScrollToTop -> {
                    listState.animateScrollToItem(0)
                }
            }
        }
    }

    // Controla si se ha pulsado dos veces el botón "Atrás" para salir de la app
    HandleDoubleBackToExit(
        onFirstBackPress = { homeViewModel.onNavigateBackAttempt() },
        onSecondBackPressConfirmed = { homeViewModel.onNavigateBackAttempt() }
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
            item { Box { LabelTitle(stringResource(R.string.date)) } }

            // Botones selección días
            item {
                Spacer(Modifier.height(5.dp))
                Row(
                    Modifier.padding(horizontal = Dimens.SpacingNormal),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    // ✅ BOTÓN "HOY": selecciona directamente la fecha de hoy sin abrir el calendario
                    Box(modifier = Modifier.weight(1f)) {
                        ButtonToday { homeViewModel.onTodaySelected() }
                    }

                    // Espacio horizontal entre los botones
                    Spacer(Modifier.width(15.dp))

                    // 📅 BOTÓN "OTRO DÍA": abre el diálogo para seleccionar manualmente la fecha
                    Box(modifier = Modifier.weight(1f)) {
                        // Muestra el dialogo para seleccionar una fecha
                        DataPickerBridge(onDateChange = { day, month, year ->
                            homeViewModel.onOtherDaySelected(day, month, year)
                        }) { onClick ->
                            ButtonOtherDay(onOtherDayClick = onClick)
                        }
                    }
                }
            }

            // Spacer
            item { Spacer(modifier = Modifier.height(15.dp)) }

            // 🧾 Etiqueta con la fecha seleccionada o mensaje por defecto
            item { LabelDateSelected(selectedDate = selectedDate) }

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
                            strValue = stringResource(R.string.yes),
                            state = EnumADRStatus.SI,
                            selectedADR = uiState.selectedADR,
                            onSelectedName = { homeViewModel.onADRChange(it) }
                        )
                    }

                    // 🔘 Botón "No"
                    Box(modifier = Modifier.weight(1f)) {
                        BotonSelectedADR(
                            strValue = stringResource(R.string.no),
                            state = EnumADRStatus.NO,
                            selectedADR = uiState.selectedADR,
                            onSelectedName = { homeViewModel.onADRChange(it) }
                        )
                    }
                }
            }

            // Spacer separator ************************ FIN ADR ***********************************
            item { MyAppDivider() }

            // Bottom others activity's
            item { Box { BotonOtherActivity { navigateToOtherActivity() } } }

            // Spacer separator ************************ FIN OTRAS ACTIVIDADES *********************
            item { MyAppDivider() }

            // Label Horas de trabajo
            item { Box { LabelTitle(stringResource(R.string.working_hours)) } }

            // Horas de inicio
            item {
                // Llama a las funciones que pintan la hora seleccionada
                TimePickerBridge(
                    title = stringResource(R.string.select_start_time),
                    initialTime = startTime,
                    onTimeChange = { homeViewModel.onStartTimeChange(it) }
                ) { onClickLambda ->
                    SelectedHours(
                        hourSelected = stringResource(R.string.hour_start),
                        selectTimeWork = formatTime(startTime)
                    ) {
                        // Antes de mostrar el diálogo, forzar la orientación de pantalla
                        (context as? Activity)?.requestedOrientation =
                            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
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
                    title = stringResource(R.string.select_end_time),
                    initialTime = endTime,
                    onTimeChange = { homeViewModel.onEndTimeChange(it) }
                ) { onClickLambda ->
                    SelectedHours(
                        hourSelected = stringResource(R.string.hour_end),
                        selectTimeWork = formatTime(endTime)
                    ) {
                        (context as? Activity)?.requestedOrientation =
                            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                        onClickLambda()
                    }
                }
            }

            // Spacer entre botones
            item { Spacer(Modifier.height(5.dp)) }

            // Horas trabajadas
            item { LabelTotalHoras(uiState.totalTimeFormat) }

            // Spacer separator ************************ FIN HORAS DE TRABAJO **********************
            item { MyAppDivider() }

            // Label Dietas
            item { LabelTitle(stringResource(R.string.diets)) }

            // Tipos de dieta, botones y precios
            items(enumTipoDietasMostradas) { dieta ->

                val textBoton = when (dieta) {
                    EnumDietaDetalle.DESAYUNO -> stringResource(R.string.breakfast)
                    EnumDietaDetalle.COMIDA -> stringResource(R.string.lunch)
                    EnumDietaDetalle.CENA -> stringResource(R.string.dinner)
                    EnumDietaDetalle.DORMIR -> stringResource(R.string.sleep)
                    else -> ""

                }
                TipoDieta(textBoton) { navigateToSelectedDiet(dieta, adrValue.name) }
                Spacer(Modifier.height(5.dp))
            }

            // Etiquetas Total dietas y precio totalTotal dietas
            item { LabelsTotalDiets() }

            // Spacer separator ******************************** FIN DIETAS ************************
            item { MyAppDivider() }

            // Botones Guardar y Limpiar
            item {
                ButtonsSaveAndClean(
                    onSaveClick = { homeViewModel.onSaveForm() },
                    onCleanClick = { homeViewModel.onCleanForm() })
            }
            // Spacer
            item { Spacer(modifier = Modifier.height(15.dp)) }
        }
    }
}

