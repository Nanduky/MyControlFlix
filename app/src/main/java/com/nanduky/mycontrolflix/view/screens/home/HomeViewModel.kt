package com.nanduky.mycontrolflix.view.screens.home

import android.app.Application
import android.icu.util.Calendar
import androidx.compose.material3.SnackbarDuration
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.data.datastore.UserPreferencesRepository
import com.nanduky.mycontrolflix.data.local.model.DiaEntity
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import com.nanduky.mycontrolflix.domain.usecase.UseCaseCalculateDietPrice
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
//    private val dietsRepository: DietsRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val useCaseCalculateDietPrice: UseCaseCalculateDietPrice,
    private val homeRepository: HomeRepository,
) : ViewModel() {

    // PROPIEDADES PRIVADAS (helpers, constantes, etc.)

    //  Variable temporal para saber qué dieta estamos actualizando
    private var dietTypeToUpdate: EnumDietaDetalle? = null
    private var lastBackPressTime = 0L
    private val doubleBackPressExitDelay = 2000L // 2 segundos

    // ESTADO (StateFlow) Y EVENTOS (Channel/Flow) PÚBLICOS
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

    // =================================================================
    // GESTORES DE EVENTOS DE LA UI (Funciones Públicas)
    // =================================================================

    // --- Eventos del formulario principal ---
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
                    totalDietas = currentState.selectedDiets.values.filterNotNull().sumOf { it.price }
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

    fun onSaveTestDayClicked() {
        // Creamos un ViewModelScope para usar la corrutina (las funciones suspend)
        viewModelScope.launch {
            val testDay = DiaEntity(
                fecha = "01/01/2023", // Usamos una fecha fija para la prueba
                diaSemana = "Lunes",
                adr = true,
                horaInicio = "08:00",
                horaFinal = "16:00",
                desayuno = 5.0,
                comida = 10.0,
                cena = 5.0,
                dormir = 5.0,
                extras = 0.0
            )
            // Llamamos a la función del repositorio que hemos creado
            homeRepository.upsertDia(testDay)
            // Mostrar el Toast
            _eventChannel.send(HomeViewEvent.ShowToast("Día guardado correctamente"))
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


    fun onDietResultReturned(selectedDietName: String) {
        val currentState = uiState.value
        val dietType = dietTypeToUpdate ?: return
        val adr = uiState.value.selectedADR.name
        // Obtener el año
        val yearToUse = getYearForCalculation(currentState.selectedDate)

        val price = useCaseCalculateDietPrice(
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

    // =================================================================
    // LÓGICA INTERNA (Funciones Privadas)
    // =================================================================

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
        val adr = currentState.selectedADR.name

        val recalculatedDiets = mutableMapOf<EnumDietaDetalle, SelectedDietInfo?>()

        // Recorremos las dietas seleccionadas
        for ((dietType, dietInfo) in currentState.selectedDiets) {
            if (dietInfo != null) {
                val newPrice = useCaseCalculateDietPrice(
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



        // ▼▼▼ LÍNEA CORREGIDA (TEMPORAL) ▼▼▼
        // TODO: Reemplazar esto con una llamada al repositorio para obtener los años desde la BD
        val availableYears = listOf(2023, 2024, 2025) // Usamos una lista fija por ahora



        return if (availableYears.contains(currentCalendarYear)) {
            currentCalendarYear
        } else {
            // Si no está en la lista, devolver el último de la lista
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



