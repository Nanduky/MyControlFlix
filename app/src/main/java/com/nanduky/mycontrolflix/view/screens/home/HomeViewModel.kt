package com.nanduky.mycontrolflix.view.screens.home

import android.app.Application
import android.icu.util.Calendar
import androidx.compose.material3.SnackbarDuration
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.usecase.UseCaseHorasCalculator
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: HomeViewModel
 * Fecha de creación: 06/09/2025 a las 1:37
 * ViewModel para la pantalla Home
 */


class HomeViewModel(
    private val application: Application,
    private val horasCalculator: UseCaseHorasCalculator
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HomeUiState(
            // Inicializa valores con el valor por defecto al inicio
            totalTimeFormat = application.getString(R.string.hours_zero),
            selectedDate = "",
            startTime = null,
            endTime = null,
            selectedADR = ADRState.NO,
        )
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _eventChannel = Channel<HomeViewEvent>()
    val eventFlow = _eventChannel.receiveAsFlow()

    // Obtener el string una vez
    private val hourZeroText: String by lazy {
        application.getString(R.string.hours_zero)
    }

    // --- Lógica existente del ViewModel ---
    // Actualiza el estado del ADR
    fun onADRChange(selectedADR: ADRState) {
        _uiState.update {
            it.copy(selectedADR = selectedADR)
        }
    }

    // Actualiza el estado de la fecha
    fun onDateChange(selectedDate: String) {
        _uiState.update {
            it.copy(selectedDate = selectedDate)
        }
    }

    // Actualiza el estado de la hora de inicio
    fun onStartTimeChange(startTime: TimeSelected?) {
        _uiState.update {
            it.copy(
                startTime = startTime,
                totalTimeFormat = calcularTotalTime(startTime, it.endTime)
            )
        }
    }

    // Actualiza el estado de la hora de finalización
    fun onEndTimeChange(endTime: TimeSelected?) {
        _uiState.update {
            it.copy(
                endTime = endTime,
                totalTimeFormat = calcularTotalTime(it.startTime, endTime)
            )
        }
    }

    //Función para calcular el tiempo de trabajo formateado
    private fun calcularTotalTime(startTime: TimeSelected?, endTime: TimeSelected?): String {
        return horasCalculator.formatHorasTrabajadas(
            startTime?.hour,
            startTime?.minute,
            endTime?.hour,
            endTime?.minute,
            hourZeroText // Usar el valor cargado una vez
        )
    }

    // --- Función para solicitar mostrar un SnackBar ---
    fun requestShowSnackBar(
        message: String,
        duration: SnackbarDuration = SnackbarDuration.Short
    ) {
        viewModelScope.launch {
            _eventChannel.send(HomeViewEvent.ShowSnackbar(message, duration))
        }
    }

    private var lastBackPressTime = 0L
    private val doubleBackPressExitDelay = 2000L // 2 segundos

    // Función pàra controlar si se pulsa dos veces el botón "Atrás" para salir de la app
    fun onNavigateBackAttempt() {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastBackPressTime < doubleBackPressExitDelay) {
            viewModelScope.launch {
                _eventChannel.send(HomeViewEvent.ExitApp)
            }
            lastBackPressTime = 0L
        } else {
            lastBackPressTime = currentTime
            requestShowSnackBar(application.getString(R.string.press_again_to_exit))
        }
    }

    // Función para guardar los datos del form
    fun onSaveForm() {

        // Evento para después de guardar
        viewModelScope.launch {
            _eventChannel.send(HomeViewEvent.ScrollToTop)

        }
    }

    // Función para limpiar el formulario
    fun onCleanForm() {
        _uiState.update { currentState ->
            currentState.copy(
                selectedADR = ADRState.NO,
                selectedDate = "",
                startTime = null,
                endTime = null,
                totalTimeFormat = hourZeroText,
            )
        }
        // Evento para que haga scroll al limpiar
        viewModelScope.launch {
            _eventChannel.send(HomeViewEvent.ScrollToTop)
        }
    }

    // Función para seleccionar la fecha de Hoy SUGERENCIA --> onTodaySelected()
    fun onTodayButtonClick() {
        val today = Calendar.getInstance()
        val day = today.get(Calendar.DAY_OF_MONTH)
        val month = today.get(Calendar.MONTH) + 1
        val year = today.get(Calendar.YEAR)
        val formattedDate = String.format(
            Locale.ROOT, "%02d/%02d/%d", day, month, year
        )
        onDateChange(formattedDate)
    }

    // Función para seleccionar otra ficha SUGERENCIA --> onOtherDaySelected()
    fun onOtherDateSelected(day: Int, month: Int, year: Int) {
        val formattedDate = String.format(
            Locale.ROOT, "%02d/%02d/%d", day, month, year)
        onDateChange(formattedDate)
    }

}

// Valores de estado de home
data class HomeUiState(
    val selectedADR: ADRState = ADRState.NO,
    val selectedDate: String = "",
    val startTime: TimeSelected? = null,
    val endTime: TimeSelected? = null,
    val totalTimeFormat: String = "",
)

// Valor de hora seleccionada
data class TimeSelected(val hour: Int, val minute: Int)

// Estados del ADR
enum class ADRState { SI, NO }

// Enumeración para los tipos de dietas (CONTROL DE LAS DIETAS)
enum class TipoDietaEnum { DESAYUNO, COMIDA, CENA, DORMIR }
