package com.nanduky.mycontrolflix.view.screens.home

import android.app.Application
import android.icu.util.Calendar
import androidx.compose.material3.SnackbarDuration
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.data.repository.UserPreferencesRepository
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.domain.repository.DietsRepository
import com.nanduky.mycontrolflix.domain.usecase.UseCaseHorasCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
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
    private val dietsRepository: DietsRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    // Obtener el string una vez
    private val hoursZeroText: String by lazy {
        application.getString(R.string.my_homescreen_label_hours_zero)
    }

    //  Variable temporal para saber qué dieta estamos actualizando
    private var dietTypeToUpdate: EnumDietaDetalle? = null

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _eventChannel = Channel<HomeViewEvent>()
    val eventFlow = _eventChannel.receiveAsFlow()


    init {
        // Al iniciar, nos suscribimos a los cambios de DataStore
        userPreferencesRepository.homeUiState
            .onEach { savedState ->
                // Cuando llega un estado guardado, lo aplicamos
                // Si es la primera vez, será un HomeUiState() por defecto
                _uiState.value = savedState

                // Si la lista de dietas está vacía (primera vez), la cargamos.
                if (savedState.dietsDetallesToShow.isEmpty()) {
                    loadDietsDetallesToShow()
                }
            }
            .launchIn(viewModelScope)
    }

    // Cada vez que el estado cambie, lo guardamos en el DataStore
    private fun updateStateAndPersist(newState: HomeUiState) {
        _uiState.value = newState
        viewModelScope.launch { userPreferencesRepository.saveHomeUiState(newState) }
    }

    // Actualiza el estado del ADR
    fun onADRChange(selectedADR: EnumADRStatus) {
        updateStateAndPersist(_uiState.value.copy(selectedADR = selectedADR))
    }

    // Actualiza el estado de la fecha
    fun onDateChange(selectedDate: String) {
        updateStateAndPersist(_uiState.value.copy(selectedDate = selectedDate))
        recalculateAllDietPrices()
        validateForm()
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
        updateStateAndPersist(
            _uiState.value.copy(
                startTime = startTime,
                totalMinutes = newTotalTime,
                totalTimeFormatted = formatTotalTime(newTotalTime)
            )
        )
        validateForm()
    }

    // Actualiza el estado de la hora de finalización
    fun onEndTimeChange(endTime: TimeSelected?) {
        val newTotalTime = calcularTotalTime(uiState.value.startTime, endTime)
        updateStateAndPersist(
            _uiState.value.copy(
                endTime = endTime,
                totalMinutes = newTotalTime,
                totalTimeFormatted = formatTotalTime(newTotalTime)
            )
        )
        validateForm()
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
        val initialState = HomeUiState(totalTimeFormatted = hoursZeroText)
        updateStateAndPersist(initialState)
        loadDietsDetallesToShow()
        validateForm()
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
        validateForm()
    }

    // Función para seleccionar otra ficha SUGERENCIA --> onOtherDaySelected()
    fun onOtherDaySelected(day: Int, month: Int, year: Int) {
        val formattedDate = String.format(
            Locale.ROOT, "%02d/%02d/%d", day, month, year
        )
        onDateChange(formattedDate)
        validateForm()
    }

    private fun loadDietsDetallesToShow() {
        // La lista de dietas depende del estado del ADR
        val dietsToShow = listOf(
            EnumDietaDetalle.DESAYUNO,
            EnumDietaDetalle.COMIDA,
            EnumDietaDetalle.CENA,
            EnumDietaDetalle.DORMIR
        )
        updateStateAndPersist(_uiState.value.copy(dietsDetallesToShow = dietsToShow))
    }

    fun setDietTypeToUpdate(dietType: EnumDietaDetalle) {
        dietTypeToUpdate = dietType
    }

    private fun validateForm() {
        val currentState = _uiState.value

        val isFormNowValid = currentState.selectedDate != "" &&
                currentState.startTime != null &&
                currentState.endTime != null

        updateStateAndPersist(currentState.copy(isEnabledButton = isFormNowValid))

    }


    fun onDietResultReturned(selectedDietName: String) {
        val currentState = uiState.value
        val dietType = dietTypeToUpdate ?: return
        val adr = uiState.value.selectedADR.name
        // Obtener el año
        val yearToUse = getYearForCalculation(currentState.selectedDate)

        val price = findPriceForDiet(
            dietName = selectedDietName,
            dietType = dietType,
            year = yearToUse,
            adr = adr
        )


        // Crea el objeto con toda la información
        val selectedInfo =
            if (selectedDietName == application.getString(
                    R.string.selected_diets_viewmodel_delete_diet
                )
            ) {
                null // Si se borra la dieta, guardamos null
            } else {
                SelectedDietInfo(name = selectedDietName, price = price)
            }

        val updateDiets = _uiState.value.selectedDiets.toMutableMap()
        updateDiets[dietType] = selectedInfo
        updateStateAndPersist(_uiState.value.copy(selectedDiets = updateDiets))
        dietTypeToUpdate = null
    }

    private fun recalculateAllDietPrices() {
        val currentState = uiState.value
        if (currentState.selectedDate.isEmpty()) return

        val yearToUse = getYearForCalculation(currentState.selectedDate)
        val adr = currentState.selectedADR.name

        val recalculatedDiets = mutableMapOf<EnumDietaDetalle, SelectedDietInfo?>()

        // Recorremos las dietas seleccionadas
        for ((dietType, dietInfo) in currentState.selectedDiets) {
            if (dietInfo != null) {
                val newPrice = findPriceForDiet(
                    dietName = dietInfo.name,
                    dietType = dietType,
                    year = yearToUse,
                    adr = adr
                )
                // Actualizamos el mapa con el nuevo precio, manteniendo el nombre
                recalculatedDiets[dietType] = dietInfo.copy(price = newPrice)
            } else {
                // Si se borra la dieta, no la re calculamos
                recalculatedDiets[dietType] = null
            }
        }
        updateStateAndPersist(_uiState.value.copy(selectedDiets = recalculatedDiets))
    }

    private fun getYearForCalculation(currentDate: String): Int {
        // Intentar obtener el año de la fecha seleccionada
        val yearFromDate = currentDate.split("/").lastOrNull()?.toIntOrNull()
        if (yearFromDate != null) return yearFromDate

        // Si no se puede obtener el año de la fecha, usar el año actual
        val currentCalendarYear = Calendar.getInstance().get(Calendar.YEAR)

        // Comprobar si el año actual existe en la lista de años
        val availableYears = dietsRepository.getDefaultDietsPricesByYearMap().keys
        return if (availableYears.contains(currentCalendarYear)) {
            currentCalendarYear
        } else {
            // Si no está en la lista, devolver el último de la lista
            availableYears.maxOrNull() ?: currentCalendarYear
        }
    }


    /**
     * Busca el precio de una dieta específica para un año y tipo de dieta determinados.
     */

    // Todo sacar esto de aquí, me duelen los ojos
    private fun findPriceForDiet(
        dietName: String,
        dietType: EnumDietaDetalle,
        year: Int,
        adr: String
    ): Double {
        val pricesForYear = dietsRepository.getDefaultDietsPricesByYearMap()[year] ?: return 0.0

        val nacionalName = application.getString(R.string.selected_diets_viewmodel_diet_nacional)
        val plazaName = application.getString(R.string.selected_diets_viewmodel_diet_place)
        val adrName = application.getString(R.string.selected_diets_viewmodel_diet_adr)
        val tirName = application.getString(R.string.selected_diets_viewmodel_diet_tir)
        val italiaName = application.getString(R.string.selected_diets_viewmodel_diet_italia)
        val alemaniaName = application.getString(R.string.selected_diets_viewmodel_diet_alemania)
        val deleteName = application.getString(R.string.selected_diets_viewmodel_delete_diet)

        // Si el usuario selecciona "Borrar dieta", el precio es 0.
        if (dietName == deleteName) return 0.0

        return when (dietName) {
            nacionalName -> when (dietType) {
                EnumDietaDetalle.COMIDA -> pricesForYear.nacCom
                EnumDietaDetalle.CENA -> pricesForYear.nacCen
                EnumDietaDetalle.DORMIR -> pricesForYear.nacDor
                EnumDietaDetalle.DESAYUNO -> pricesForYear.nacDes
                else -> 0.0
            }

            adrName -> when (dietType) {
                EnumDietaDetalle.COMIDA -> pricesForYear.adrCom
                EnumDietaDetalle.CENA -> pricesForYear.adrCen
                EnumDietaDetalle.DORMIR -> pricesForYear.adrDor
                EnumDietaDetalle.DESAYUNO -> pricesForYear.adrDes
                else -> 0.0
            }

            plazaName -> when (adr) {
                "SI" -> pricesForYear.plaAdr
                "NO" -> pricesForYear.plaNor
                else -> 0.0
            }

            tirName -> when (dietType) {
                EnumDietaDetalle.COMIDA -> pricesForYear.tirCom
                EnumDietaDetalle.CENA -> pricesForYear.tirCen
                EnumDietaDetalle.DORMIR -> pricesForYear.tirDor
                EnumDietaDetalle.DESAYUNO -> pricesForYear.tirDes
                else -> 0.0
            }

            italiaName -> when (dietType) {
                EnumDietaDetalle.COMIDA -> pricesForYear.itaCom
                EnumDietaDetalle.CENA -> pricesForYear.itaCen
                EnumDietaDetalle.DORMIR -> pricesForYear.itaDor
                EnumDietaDetalle.DESAYUNO -> pricesForYear.itaDes
                else -> 0.0
            }

            alemaniaName -> when (dietType) {
                EnumDietaDetalle.COMIDA -> pricesForYear.aleCom
                EnumDietaDetalle.CENA -> pricesForYear.aleCen
                EnumDietaDetalle.DORMIR -> pricesForYear.aleDor
                EnumDietaDetalle.DESAYUNO -> pricesForYear.aleDes
                else -> 0.0
            }

            else -> 0.0
        }
    }

}

// Valores de estado de home
@Serializable
data class HomeUiState(
    val selectedADR: EnumADRStatus = EnumADRStatus.NO,
    val selectedDate: String = "",
    val startTime: TimeSelected? = null,
    val endTime: TimeSelected? = null,
    val totalMinutes: Long = 0L,
    val totalTimeFormatted: String = "",
    val dietsDetallesToShow: List<EnumDietaDetalle> = emptyList(),
    val selectedDiets: Map<EnumDietaDetalle, SelectedDietInfo?> = emptyMap(),
    val isEnabledButton: Boolean = false,

    )

// Valor de hora seleccionada
@Serializable
data class TimeSelected(val hour: Int, val minute: Int)

@Serializable
data class SelectedDietInfo(val name: String, val price: Double)

// Estados del ADR
enum class EnumADRStatus { SI, NO }



