package com.nanduky.mycontrolflix.view.screens.home

import android.app.Application
import android.icu.util.Calendar
import androidx.compose.material3.SnackbarDuration
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.domain.usecase.UseCaseHorasCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.Serializable
import java.util.Locale
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: HomeViewModel.kt
 * Fecha de creación: 06/09/2025 a las 1:37
 * ViewModel para la pantalla Home
 *
 * Revisado
 */

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val application: Application,
    private val horasCalculator: UseCaseHorasCalculator,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    companion object {
        private const val ADR_STATUS_KEY = "adrStatus"
        private const val SELECTED_DATE_KEY = "selectedDate"
        private const val START_TIME_KEY = "startTime"
        private const val END_TIME_KEY = "endTime"

    }
    // Obtener el string una vez
    private val hoursZeroText: String by lazy {
        application.getString(R.string.my_homescreen_label_hours_zero)
    }
    private val _uiState = MutableStateFlow(
        HomeUiState(
            // Inicializa valores con el valor por defecto al inicio
            selectedDate = savedStateHandle.get<String>(SELECTED_DATE_KEY) ?: "",
            startTime = savedStateHandle.get<TimeSelected>(START_TIME_KEY),
            endTime = savedStateHandle.get<TimeSelected>(END_TIME_KEY),
            selectedADR = savedStateHandle.get<EnumADRStatus>(ADR_STATUS_KEY) ?: EnumADRStatus.NO,
            totalMinutes = 0L,
            totalTimeFormatted = hoursZeroText,
            dietsDetallesToShow = emptyList(),
        )
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _eventChannel = Channel<HomeViewEvent>()
    val eventFlow = _eventChannel.receiveAsFlow()

    init { // NUEVO BLOQUE (no tenía init aquí)
        loadDietsDetallesToShow()
        // Re calcular el tiempo al cargar la pantalla
        val initialTotalTime = calcularTotalTime(uiState.value.startTime, uiState.value.endTime)
        _uiState.update {
            it.copy(
                totalMinutes = initialTotalTime,
                totalTimeFormatted = formatTotalTime(initialTotalTime)
            )
        }
    }

    // --- Lógica existente del ViewModel ---
    // Actualiza el estado del ADR
    fun onADRChange(selectedADR: EnumADRStatus) {
        _uiState.update { it.copy(selectedADR = selectedADR) }
        savedStateHandle[ADR_STATUS_KEY] = selectedADR
    }

    // Actualiza el estado de la fecha
    fun onDateChange(selectedDate: String) {
        _uiState.update { it.copy(selectedDate = selectedDate) }
        savedStateHandle[SELECTED_DATE_KEY] = selectedDate
    }

    // Formateo de los minutos
    private fun formatTotalTime(totalMinutes: Long): String {
        return if (totalMinutes > 0) {
            val hours = totalMinutes / 60
            val minutes = totalMinutes % 60
            String.format(Locale.ROOT, "%02d:%02d", hours, minutes)
        } else {
            hoursZeroText
        }
    }


    // Actualiza el estado de la hora de inicio
    fun onStartTimeChange(startTime: TimeSelected?) {
        val newTotalTime = calcularTotalTime(startTime, uiState.value.endTime)
        _uiState.update {
            it.copy(
                startTime = startTime,
                totalMinutes = newTotalTime,
                totalTimeFormatted = formatTotalTime(newTotalTime)
            )
        }
        savedStateHandle[START_TIME_KEY] = startTime
    }

    // Actualiza el estado de la hora de finalización
    fun onEndTimeChange(endTime: TimeSelected?) {
        val newTotalTime = calcularTotalTime(uiState.value.startTime, endTime)
        _uiState.update {
            it.copy(
                endTime = endTime,
                totalMinutes = newTotalTime,
                totalTimeFormatted = formatTotalTime(newTotalTime)
            )
        }
        savedStateHandle[END_TIME_KEY] = endTime
    }

    //Función para calcular el tiempo de trabajo formateado
    private fun calcularTotalTime(startTime: TimeSelected?, endTime: TimeSelected?): Long {
        return horasCalculator.getTotalMinutesAsLong(
            horaInicio = startTime?.hour,
            minutoInicio = startTime?.minute,
            horaFin = endTime?.hour,
            minutoFin = endTime?.minute,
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
            requestShowSnackBar(application.getString(R.string.home_view_model_press_again_to_exit))
        }
    }

    // Función para guardar los datos del form
    fun onSaveForm() {

        // Evento para después de guardar
        viewModelScope.launch {
            onCleanForm()
        }
    }

    // Función para limpiar el formulario
    fun onCleanForm() {
        _uiState.value = HomeUiState(totalTimeFormatted = hoursZeroText)

        savedStateHandle.remove<EnumADRStatus>(ADR_STATUS_KEY)
        savedStateHandle.remove<String>(SELECTED_DATE_KEY)
        savedStateHandle.remove<TimeSelected>(START_TIME_KEY)
        savedStateHandle.remove<TimeSelected>(END_TIME_KEY)

        // Evento para que haga scroll al limpiar
        viewModelScope.launch {
            _eventChannel.send(HomeViewEvent.ScrollToTop)
        }
    }

    // Función para seleccionar la fecha de Hoy SUGERENCIA --> onTodaySelected()
    fun onTodaySelected() {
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
    fun onOtherDaySelected(day: Int, month: Int, year: Int) {
        val formattedDate = String.format(
            Locale.ROOT, "%02d/%02d/%d", day, month, year
        )
        onDateChange(formattedDate)
    }

    private fun loadDietsDetallesToShow() {
        // Lista de tipos de dietas a mostrar
        val dietsToShow = EnumDietaDetalle.entries.filter {
            it in listOf(
                EnumDietaDetalle.DESAYUNO,
                EnumDietaDetalle.COMIDA,
                EnumDietaDetalle.CENA,
                EnumDietaDetalle.DORMIR
            )
        }
        _uiState.update {
            it.copy(
                dietsDetallesToShow = dietsToShow
            )

        }
    }
}

// Valores de estado de home
data class HomeUiState(
    val selectedADR: EnumADRStatus = EnumADRStatus.NO,
    val selectedDate: String = "",
    val startTime: TimeSelected? = null,
    val endTime: TimeSelected? = null,
    val totalMinutes: Long = 0L,
    val totalTimeFormatted: String = "",
    val dietsDetallesToShow: List<EnumDietaDetalle> = emptyList(),

    )

// Valor de hora seleccionada
data class TimeSelected(val hour: Int, val minute: Int): Serializable

// Estados del ADR
enum class EnumADRStatus { SI, NO }





