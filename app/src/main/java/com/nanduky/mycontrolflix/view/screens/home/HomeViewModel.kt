package com.nanduky.mycontrolflix.view.screens.home

import android.app.Application
import android.icu.util.Calendar
import androidx.compose.material3.SnackbarDuration
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.data.datastore.UserPreferencesRepository
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.domain.usecase.UseCaseCalculateDietPrice
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetAniosDisponibles
import com.nanduky.mycontrolflix.domain.usecase.UseCaseHorasCalculator
import com.nanduky.mycontrolflix.utils.formatTotalMinutes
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
    // DEPENDENCIAS INYECTADAS
    private val application: Application,
    private val horasCalculator: UseCaseHorasCalculator,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val useCaseCalculateDietPrice: UseCaseCalculateDietPrice,
    private val useCaseGetAniosDisponibles: UseCaseGetAniosDisponibles,
) : ViewModel() {

    // PROPIEDADES PRIVADAS (helpers, constantes, etc.)

    //  Variable temporal para saber qué dieta estamos actualizando
    private var dietTypeToUpdate: EnumDietaDetalle? = null
    private var lastBackPressTime = 0L
    private val doubleBackPressExitDelay = 2000L // 2 segundos
    private var availableYears: List<Int> = emptyList()

    // ESTADO (StateFlow) Y EVENTOS (Channel/Flow) PÚBLICOS
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _eventChannel = Channel<HomeViewEvent>()
    val eventFlow = _eventChannel.receiveAsFlow()

    init {
        // Primero, cargamos la lista de años disponibles
        loadAvailableYears()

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

    // =================================================================
    // GESTORES DE EVENTOS DE LA UI (Funciones Públicas)
    // =================================================================

    // --- Eventos del formulario principal ---
    // Actualiza el estado del ADR
    fun onADRChange(selectedADR: EnumADRStatus) {
        updateStateAndPersist(_uiState.value.copy(selectedADR = selectedADR))
        recalculateAllDietPrices() // Recalculamos al cambiar el ADR
    }

    // Actualiza el estado de la fecha
    fun onDateChange(selectedDate: String) {
        updateStateAndPersist(_uiState.value.copy(selectedDate = selectedDate))
        recalculateAllDietPrices()
        validateForm()
    }

    // Actualiza el estado de la hora de inicio
    fun onStartTimeChange(startTime: TimeSelected?) {
        val newTotalTime = calcularTotalTime(startTime, uiState.value.endTime)
        updateStateAndPersist(
            _uiState.value.copy(
                startTime = startTime,
                totalMinutes = newTotalTime,
                totalTimeFormatted = formatTotalMinutes(newTotalTime)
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
                totalTimeFormatted = formatTotalMinutes(newTotalTime)
            )
        )
        validateForm()
    }

    // Función para guardar los datos del form
    fun onSaveForm() {
        val currentState = _uiState.value
        // Evento para enviar los datos a DocumentsScreen
        viewModelScope.launch {
            _eventChannel.send(
                HomeViewEvent.GoToDocuments(
                    date = currentState.selectedDate,
                    adr = currentState.selectedADR.name,
                    startHour = currentState.startTime?.hour ?: 0,
                    startMinute = currentState.startTime?.minute ?: 0,
                    endHour = currentState.endTime?.hour ?: 0,
                    endMinute = currentState.endTime?.minute ?: 0,
                    totalMinutes = currentState.totalMinutes,
                    desayuno = currentState.desayuno,
                    comida = currentState.comida,
                    cena = currentState.cena,
                    dormir = currentState.dormir,
                    totalDietas = currentState.selectedDiets.values.filterNotNull()
                        .sumOf { it.price }
                )
            )
        }

        // Evento para después de guardar
        viewModelScope.launch { onCleanForm() }
    }

    // Función para limpiar el formulario
    fun onCleanForm() {
        val initialState = HomeUiState(totalTimeFormatted = "00:00")
        updateStateAndPersist(initialState)
        loadDietsDetallesToShow()
        validateForm()
        viewModelScope.launch {
            _eventChannel.send(HomeViewEvent.ScrollToTop)
        }
    }


    // --- Eventos del DatePicker ---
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

    // --- Eventos de las Dietas ---
    fun setDietTypeToUpdate(dietType: EnumDietaDetalle) {
        dietTypeToUpdate = dietType
    }

    // --- Eventos de Navegación y Sistema ---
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

    // --- Función para solicitar mostrar un SnackBar ---
    fun requestShowSnackBar(
        message: String,
        duration: SnackbarDuration = SnackbarDuration.Short
    ) {
        viewModelScope.launch {
            _eventChannel.send(HomeViewEvent.ShowSnackbar(message, duration))
        }
    }

    fun onDietResultReturned(selectedDietName: String) {
        val currentState = uiState.value
        val dietType = dietTypeToUpdate ?: return
        // Obtener el año
        val yearToUse = getYearForCalculation(currentState.selectedDate)

        viewModelScope.launch {
            val (ambito, esAdr) = determineCalculationParams(selectedDietName)
            val tipoDietaString = convertDietTypeToString(dietType)

            val price = useCaseCalculateDietPrice(
                anio = yearToUse,
                ambito = ambito,
                tipoDieta = tipoDietaString,
                esAdr = esAdr
            )

            // Crea el objeto con toda la información
            val selectedInfo =
                if (selectedDietName == application.getString(
                        R.string.selected_diets_viewmodel_delete_diet
                    )
                ) {
                    null // Si se borra la dieta, guardamos null
                } else {
                    SelectedDietInfo(name = selectedDietName, price = price ?: 0.0)
                }
            val updateDiets = _uiState.value.selectedDiets.toMutableMap()
            updateDiets[dietType] = selectedInfo

            // Obtener los precios de las dietas seleccionadas
            val desayunoPrice = updateDiets[EnumDietaDetalle.DESAYUNO]?.price ?: 0.0
            val comidaPrice = updateDiets[EnumDietaDetalle.COMIDA]?.price ?: 0.0
            val cenaPrice = updateDiets[EnumDietaDetalle.CENA]?.price ?: 0.0
            val dormirPrice = updateDiets[EnumDietaDetalle.DORMIR]?.price ?: 0.0

            // Actualizar el estado con los precios
            updateStateAndPersist(
                _uiState.value.copy(
                    selectedDiets = updateDiets,
                    desayuno = desayunoPrice,
                    comida = comidaPrice,
                    cena = cenaPrice,
                    dormir = dormirPrice
                )
            )
            dietTypeToUpdate = null
        }
    }



    // =================================================================
    // LÓGICA INTERNA (Funciones Privadas)
    // =================================================================

    private fun determineCalculationParams(dietName: String): Pair<String, Boolean> {
        val ambito = when{
            dietName.contains("Nacional", ignoreCase = true) -> "NACIONAL"
            dietName.contains("Plaza", ignoreCase = true) -> "PLAZA"
            dietName.contains("TIR", ignoreCase = true) -> "TIR"
            dietName.contains("ADR", ignoreCase = true) -> "ADR"
            dietName.contains("Alemania", ignoreCase = true) -> "ALEMANA"
            dietName.contains("Italia", ignoreCase = true) -> "ITALIANA"
            else -> "NACIONAL"

        }
        // El Booleano esAdr solo es true si el ambito PLAZA está en SI
        val esAdr  = (ambito == "PLAZA" && _uiState.value.selectedADR == EnumADRStatus.SI)
        return Pair(ambito, esAdr)
    }

    // Cada vez que el estado cambie, lo guardamos en el DataStore
    private fun updateStateAndPersist(newState: HomeUiState) {
        _uiState.value = newState
        viewModelScope.launch { userPreferencesRepository.saveHomeUiState(newState) }
    }


    private fun validateForm() {
        val currentState = _uiState.value

        val isFormNowValid = currentState.selectedDate != "" &&
                currentState.startTime != null &&
                currentState.endTime != null

        updateStateAndPersist(currentState.copy(isEnabledButton = isFormNowValid))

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

    private fun recalculateAllDietPrices() {
        val currentState = uiState.value
        if (currentState.selectedDate.isEmpty()) return

        val yearToUse = getYearForCalculation(currentState.selectedDate)

        viewModelScope.launch {
            val recalculatedDiets = mutableMapOf<EnumDietaDetalle, SelectedDietInfo?>()

            // Recorremos las dietas seleccionadas
            for ((dietType, dietInfo) in currentState.selectedDiets) {
                if (dietInfo != null) {
                    val ambito = extractAmbitoFromName(dietInfo.name)
                    val tipoDietaString = convertDietTypeToString(dietType)

                    val newPrice = useCaseCalculateDietPrice(
                        anio = yearToUse,
                        ambito = ambito,
                        tipoDieta = tipoDietaString,
                        esAdr = currentState.selectedADR == EnumADRStatus.SI, // EnumADRStatus.CON_ADR no existe que yo recuerde
                    )
                    // Actualizamos el mapa con el nuevo precio, manteniendo el nombre
                    recalculatedDiets[dietType] = dietInfo.copy(price = newPrice ?: 0.0)
                } else {
                    // Si se borra la dieta, no la re calculamos
                    recalculatedDiets[dietType] = null
                }
            }
            updateStateAndPersist(_uiState.value.copy(selectedDiets = recalculatedDiets))
        }
    }

    private fun extractAmbitoFromName(dietName: String): String {
        return when {
            dietName.contains("Nacional", ignoreCase = true) -> "NACIONAL"
            dietName.contains("Plaza", ignoreCase = true) -> "PLAZA"
            dietName.contains("TIR", ignoreCase = true) -> "TIR"
            // Si no se encuentra un ámbito conocido, aplicamos la regla del ADR
            else -> if (_uiState.value.selectedADR == EnumADRStatus.SI) "ADR" else "NACIONAL"
        }
    }

    private fun convertDietTypeToString(dietType: EnumDietaDetalle): String {
        return when (dietType) {
            EnumDietaDetalle.DESAYUNO -> "DESAYUNO"
            EnumDietaDetalle.COMIDA -> "COMIDA"
            EnumDietaDetalle.CENA -> "CENA"
            EnumDietaDetalle.DORMIR -> "DORMIR"
            // Los otros casos nunca deberían llegar a esta función, pero por seguridad, devolvemos algo.
            else -> ""
        }
    }

    private fun loadAvailableYears() {
        useCaseGetAniosDisponibles()
            .onEach { years ->
                this.availableYears = years
            }
            .launchIn(viewModelScope)
    }

    private fun getYearForCalculation(currentDate: String): Int {
        val yearFromDate = currentDate.split("/").lastOrNull()?.toIntOrNull()
        if (yearFromDate != null && availableYears.contains(yearFromDate)) {
            return yearFromDate
        }

        val currentCalendarYear = Calendar.getInstance().get(Calendar.YEAR)
        return if (availableYears.contains(currentCalendarYear)) {
            currentCalendarYear
        } else {
            availableYears.maxOrNull() ?: currentCalendarYear
        }
    }
}

// Valores de estado de home
@Serializable
data class HomeUiState(

    // Campos para trabajar con la DB
    val selectedDate: String = "",
    // val diaSemana: String = "",
    val selectedADR: EnumADRStatus = EnumADRStatus.NO,
    val startTime: TimeSelected? = null,
    val endTime: TimeSelected? = null,
    val desayuno: Double = 0.0,
    val comida: Double = 0.0,
    val cena: Double = 0.0,
    val dormir: Double = 0.0,
    val extras: Double = 0.0,

    // Otros campos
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



