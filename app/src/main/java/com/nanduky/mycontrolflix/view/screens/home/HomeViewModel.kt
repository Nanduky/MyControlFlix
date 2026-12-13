package com.nanduky.mycontrolflix.view.screens.home

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.data.datastore.UserPreferencesRepository
import com.nanduky.mycontrolflix.domain.model.Dia
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.domain.model.EnumDietaGeneral
import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import com.nanduky.mycontrolflix.domain.usecase.UseCaseCalculateDietPrice
import com.nanduky.mycontrolflix.domain.util.HorasCalculator
import com.nanduky.mycontrolflix.ui.model.ChangelogProvider
import com.nanduky.mycontrolflix.utils.dosDecimales
import com.nanduky.mycontrolflix.utils.formatTime
import com.nanduky.mycontrolflix.utils.getDayOfWeekAsInt
import com.nanduky.mycontrolflix.utils.toDayOfWeekName
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: HomeViewModel.kt
 * Fecha de creación: 06/09/2025 a las 1:37
 * Fecha de revisión: 13/12/2026
 *
 * ViewModel para la pantalla Home
 *
 */

@HiltViewModel
class HomeViewModel
    @Inject
    constructor(
        // DEPENDENCIAS INYECTADAS
        private val savedStateHandle: SavedStateHandle,
        private val horasCalculator: HorasCalculator,
        private val userPreferencesRepository: UserPreferencesRepository,
        private val useCaseCalculateDietPrice: UseCaseCalculateDietPrice,
        private val homeRepository: HomeRepository,
    ) : ViewModel() {
        // ================================================================================
        // (1) ESTADO DE LA UI Y CANAL DE EVENTOS
        //
        // Aquí se define el StateFlow que la UI observa y el Channel para eventos
        // de un solo uso (como mostrar un Snackbar o navegar).
        // ================================================================================

        private val _uiState = MutableStateFlow(HomeUiState())
        val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

        private val eventChannel = Channel<HomeViewEvent>()
        val eventFlow = eventChannel.receiveAsFlow()

        // ================================================================================
        // (2) PROPIEDADES INTERNAS DEL VIEWMODEL
        //
        // Variables de estado y configuración que no forman parte del UiState,
        // pero que el ViewModel necesita para su lógica interna.
        // ================================================================================

        private var isEditing: Boolean
            get() = savedStateHandle.get<Boolean>("is_editing") ?: false
            set(value) = savedStateHandle.set("is_editing", value)

        private var originalDateToEdit: String?
            get() = savedStateHandle.get<String>("original_date_to_edit")
            set(value) = savedStateHandle.set("original_date_to_edit", value)

        private var hasLoadedForEditing = false
        private var lastBackPressTime = 0L
        private val doubleBackPressExitDelay = 2000L // 2 segundos

        private var pendingDayToOverwrite: Dia? = null

        // ================================================================================
        // (3) BLOQUE DE INICIALIZACIÓN
        //
        // Lógica que se ejecuta una sola vez cuando el ViewModel es creado.
        // ================================================================================

        init {
            userPreferencesRepository.homeUiState
                .onEach { savedState ->
                    if (isEditing) {
                        return@onEach
                    }
                    // Preservar el estado del banner activo en memoria
                    val currentBannerDate = _uiState.value.savedBannerDate
                    val currentBannerIsUpdate = _uiState.value.savedBannerIsUpdate
                    val currentShowChangelog = _uiState.value.showChangelogDialog

                    _uiState.value =
                        savedState.copy(
                            savedBannerDate = currentBannerDate,
                            savedBannerIsUpdate = currentBannerIsUpdate,
                            showChangelogDialog = currentShowChangelog,
                        )

                    // Si la lista de dietas está vacía (primera vez), la cargamos.
                    if (savedState.dietsDetallesToShow.isEmpty()) {
                        loadDietsDetallesToShow()
                    }
                }.launchIn(viewModelScope)

            checkAndShowChangelog() // <-- NUEVO
        }

        // ================================================================================
        // (4) GESTOR PRINCIPAL DE ACCIONES DE LA UI (PÚBLICO)
        //
        // El ÚNICO punto de entrada público para que la UI notifique acciones.
        // Delega el trabajo a los manejadores de acciones privados.
        // ================================================================================

        fun handleAction(action: HomeAction) {
            when (action) {
                is HomeAction.OnADRChange -> {
                    onADRChange(action.selectedADR)
                }

                is HomeAction.OnStartTimeChange -> {
                    onStartTimeChange(action.time)
                }

                is HomeAction.OnEndTimeChange -> {
                    onEndTimeChange(action.time)
                }

                HomeAction.OnSaveForm -> {
                    onSaveForm()
                }

                HomeAction.OnCleanForm -> {
                    onCleanForm()
                }

                HomeAction.OnConfirmOverwrite -> {
                    onConfirmOverwrite()
                }

                HomeAction.OnDismissDialog -> {
                    onDismissDialog()
                }

                HomeAction.OnTodaySelected -> {
                    onTodaySelected()
                }

                is HomeAction.OnOtherDaySelected -> {
                    onOtherDaySelected(
                        action.day,
                        action.month,
                        action.year,
                    )
                }

                HomeAction.OnNavigateBackAttempt -> {
                    onNavigateBackAttempt()
                }

                HomeAction.OnCancelEdit -> {
                    // Cuando cancela, simplemente queremos volver atrás.
                    isEditing = false // Reseteamos el estado interno
                    originalDateToEdit = null
                    hasLoadedForEditing = false
                    viewModelScope.launch {
                        eventChannel.send(HomeViewEvent.NavigateBack)
                    }
                }

                HomeAction.OnDismissSuccessBanner -> {
                    _uiState.value =
                        _uiState.value.copy(
                            savedBannerDate = null,
                            savedBannerIsUpdate = false,
                        )
                }

                is HomeAction.OnExtrasChange -> {
                    onExtrasChange(action.rawValue)
                }

                HomeAction.OnConfirmAddExtras -> {
                    onConfirmExtrasMerge(addToExisting = true)
                }

                HomeAction.OnConfirmReplaceExtras -> {
                    onConfirmExtrasMerge(addToExisting = false)
                }

                HomeAction.OnDismissExtrasDialog -> {
                    _uiState.value = _uiState.value.copy(showExtrasMergeDialog = false)
                }

                HomeAction.OnDismissChangelogDialog -> {
                    _uiState.value = _uiState.value.copy(showChangelogDialog = false)
                }
            }
        }

        // ================================================================================
        // (5) MANEJADORES DE ACCIONES (PRIVADOS)
        //
        // Funciones privadas que implementan la lógica para cada acción recibida
        // en handleAction.
        // ================================================================================

        // --- Acciones del formulario ---

        // Actualiza el estado del ADR
        private fun onADRChange(selectedADR: EnumADRStatus) {
            val currentState = uiState.value
            val newSelectedDiets = currentState.selectedDiets.toMutableMap()

            // Nombres de los enums para evitar magic strings
            val nacionalName = EnumDietaGeneral.NACIONAL.name // "NACIONAL"
            val adrName = EnumDietaGeneral.ADR.name // "ADR"

            // LÓGICA DE AUTO-CORRECCIÓN DE DIETAS
            currentState.dietsDetallesToShow.forEach { dietType ->
                val dietInfo = currentState.selectedDiets[dietType]
                if (dietInfo != null) {
                    if (selectedADR == EnumADRStatus.SI && dietInfo.name == nacionalName) {
                        // CASO 1: Si cambiamos a "SÍ" y teníamos "Nacional" seleccionada...
                        // ... La reemplazamos por "ADR"
                        newSelectedDiets[dietType] = dietInfo.copy(name = adrName)
                    } else if (selectedADR == EnumADRStatus.NO && dietInfo.name == adrName) {
                        // CASO 2: Si cambiamos a "NO" y teníamos "ADR" seleccionada...
                        // ... Lla reemplazamos por "Nacional"
                        newSelectedDiets[dietType] = dietInfo.copy(name = nacionalName)
                    }
                }
            }

            // Preparamos el nuevo estado
            val newState =
                currentState.copy(selectedADR = selectedADR, selectedDiets = newSelectedDiets)
            // Actualizamos el estado de la UI con el nuevo estado
            updateUiState(newState)

            // Pasamos el mismo estado a recalcular
            recalculateAllDietPrices(stateToCalculate = newState)
        }

        // Actualiza el estado de la fecha
        private fun onDateChange(date: LocalDate) {
            val formatted = date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            val millis =
                date
                    .atStartOfDay(java.time.ZoneOffset.UTC)
                    .toInstant()
                    .toEpochMilli()
            val stateWithDate =
                _uiState.value.copy(
                    selectedDate = formatted,
                    selectedDateMillis = millis,
                )
            updateUiState(applyAutoWeekendExtra(stateWithDate))
            validateForm()
            recalculateAllDietPrices(stateToCalculate = _uiState.value)
        }

        // Actualiza el estado de la hora de inicio
        private fun onStartTimeChange(startTime: TimeSelected?) {
            val newTotalTime = calcularTotalTime(startTime, uiState.value.endTime)
            val stateWithTime =
                _uiState.value.copy(
                    startTime = startTime,
                    totalMinutes = newTotalTime,
                )
            updateUiState(applyAutoWeekendExtra(stateWithTime))
            validateForm()
        }

        // Actualiza el estado de la hora de finalización
        private fun onEndTimeChange(endTime: TimeSelected?) {
            val newTotalTime = calcularTotalTime(uiState.value.startTime, endTime)
            val stateWithTime =
                _uiState.value.copy(
                    endTime = endTime,
                    totalMinutes = newTotalTime,
                )
            updateUiState(applyAutoWeekendExtra(stateWithTime))
            validateForm()
        }

        // Válida y normaliza la entrada decimal de extras manuales (€)
        private fun onExtrasChange(rawValue: String) {
            val normalized = rawValue.replace('.', ',')
            val parts = normalized.split(',')
            if (parts.size > 2) return
            if (parts.any { part -> part.any { !it.isDigit() } }) return
            if (parts.size == 2 && parts[1].length > 2) return

            val parsedAmount = normalized.replace(',', '.').toDoubleOrNull() ?: 0.0
            updateUiState(
                _uiState.value.copy(
                    extrasInput = normalized,
                    extras = parsedAmount,
                    isManualExtra = normalized.isNotBlank(),
                ),
            )
            persistStateToDataStore()
        }

        // Función para guardar los datos del form
        private fun onSaveForm() {
            if (!uiState.value.isEnabledButton) {
                requestShowSnackBar(R.string.home_view_model_missing_data)
                return
            }
            val currentState = _uiState.value

            // Obtener el nombre del día de la semana
            val dayOfWeekName = currentState.selectedDate.toDayOfWeekName()

            // RE-CALCULO FORZADO ANTES DE GUARDAR
            val minutosParaGuardar = calcularTotalTime(currentState.startTime, currentState.endTime)

            val diaDominio =
                Dia(
                    fecha = currentState.selectedDate,
                    diaSemana = dayOfWeekName, // Aquí tiene que venir el nombre del día de la semana
                    esAdr = currentState.selectedADR == EnumADRStatus.SI,
                    horaInicio = formatTime(currentState.startTime, ""),
                    horaFinal = formatTime(currentState.endTime, ""),
                    totalMinutos = minutosParaGuardar.toInt(),
                    totalDietas =
                        currentState.selectedDiets.values
                            .filterNotNull()
                            .sumOf { it.price },
                    desayuno = currentState.desayuno,
                    comida = currentState.comida,
                    cena = currentState.cena,
                    dormir = currentState.dormir,
                    extras = currentState.extras,
                    // Los nombres de la dietas
                    nombreDesayuno = currentState.selectedDiets[EnumDietaDetalle.DESAYUNO]?.name ?: "",
                    nombreComida = currentState.selectedDiets[EnumDietaDetalle.COMIDA]?.name ?: "",
                    nombreCena = currentState.selectedDiets[EnumDietaDetalle.CENA]?.name ?: "",
                    nombreDormir = currentState.selectedDiets[EnumDietaDetalle.DORMIR]?.name ?: "",
                )

            viewModelScope.launch {
                val diaExistente = homeRepository.getDiaByFecha(diaDominio.fecha)

                if (isEditing) {
                    // Si estamos editando y ya había un extra previo distinto al nuevo (> 0), preguntamos si sumar o sustituir
                    if (currentState.originalExtras > 0.0 &&
                        currentState.extras > 0.0 &&
                        currentState.extras != currentState.originalExtras
                    ) {
                        updateUiState(_uiState.value.copy(showExtrasMergeDialog = true))
                        return@launch
                    }
                    executeEditedDaySave(diaDominio)
                } else {
                    // Si no estamos editando, comprobamos si el día ya existe
                    if (diaExistente != null && (diaExistente.totalMinutos > 0 || diaExistente.tipoActividad != null)) {
                        pendingDayToOverwrite = diaDominio
                        // Si existe, actualizamos el estado para que la UI muestre el diálogo
                        updateUiState(_uiState.value.copy(duplicateDateToConfirm = diaDominio.fecha))
                    } else {
                        try {
                            homeRepository.saveDay(diaDominio)
                            onCleanForm()
                            _uiState.value =
                                _uiState.value.copy(
                                    savedBannerDate = diaDominio.fecha,
                                    savedBannerIsUpdate = false,
                                )
                        } catch (e: Exception) {
                            requestShowSnackBar(R.string.home_view_model_day_save_error, e.message ?: "")
                        }
                    }
                }
            }
        }

        private fun onConfirmExtrasMerge(addToExisting: Boolean) {
            val currentState = _uiState.value
            val finalExtras =
                if (addToExisting) {
                    currentState.originalExtras + currentState.extras
                } else {
                    currentState.extras
                }
            val minutosParaGuardar = calcularTotalTime(currentState.startTime, currentState.endTime)
            val diaDominio =
                Dia(
                    fecha = currentState.selectedDate,
                    diaSemana = currentState.selectedDate.toDayOfWeekName(),
                    esAdr = currentState.selectedADR == EnumADRStatus.SI,
                    horaInicio = formatTime(currentState.startTime, ""),
                    horaFinal = formatTime(currentState.endTime, ""),
                    totalMinutos = minutosParaGuardar.toInt(),
                    totalDietas =
                        currentState.selectedDiets.values
                            .filterNotNull()
                            .sumOf { it.price },
                    desayuno = currentState.desayuno,
                    comida = currentState.comida,
                    cena = currentState.cena,
                    dormir = currentState.dormir,
                    extras = finalExtras,
                    nombreDesayuno = currentState.selectedDiets[EnumDietaDetalle.DESAYUNO]?.name ?: "",
                    nombreComida = currentState.selectedDiets[EnumDietaDetalle.COMIDA]?.name ?: "",
                    nombreCena = currentState.selectedDiets[EnumDietaDetalle.CENA]?.name ?: "",
                    nombreDormir = currentState.selectedDiets[EnumDietaDetalle.DORMIR]?.name ?: "",
                )
            _uiState.value = _uiState.value.copy(showExtrasMergeDialog = false)
            viewModelScope.launch {
                executeEditedDaySave(diaDominio)
            }
        }

        private suspend fun executeEditedDaySave(diaDominio: Dia) {
            try {
                val previousDate = originalDateToEdit
                if (!previousDate.isNullOrBlank() && previousDate != diaDominio.fecha) {
                    homeRepository.deleteDaysByDates(listOf(previousDate))
                }
                homeRepository.saveDay(diaDominio)
                requestShowSnackBar(R.string.home_view_model_day_updated_success)
                isEditing = false
                originalDateToEdit = null
                hasLoadedForEditing = false
                eventChannel.send(HomeViewEvent.NavigateBack)
            } catch (e: Exception) {
                requestShowSnackBar(R.string.home_view_model_day_update_error, e.message ?: "")
            }
        }

        // Función para limpiar el formulario
        private fun onCleanForm() {
            isEditing = false
            hasLoadedForEditing = false
            val initialState = HomeUiState(isEditing = false)
            originalDateToEdit = null
            updateUiState(initialState)
            persistStateToDataStore()
            loadDietsDetallesToShow()
            validateForm()
            viewModelScope.launch {
                eventChannel.send(HomeViewEvent.ScrollToTop)
            }
        }

        // --- Acciones de diálogo ---

        /**
         * Se llama cuando el usuario confirma que quiere sobreescribir el día duplicado.
         */
        private fun onConfirmOverwrite() {
            viewModelScope.launch {
                val diaAGuardar = pendingDayToOverwrite ?: return@launch
                try {
                    homeRepository.saveDay(diaAGuardar)
                    onCleanForm()
                    _uiState.value =
                        _uiState.value.copy(
                            savedBannerDate = diaAGuardar.fecha,
                            savedBannerIsUpdate = true,
                        )
                } catch (e: Exception) {
                    requestShowSnackBar(R.string.home_view_model_day_update_error, e.message ?: "")

                    // Ocultamos el diálogo limpiando el estado, pase lo que pase
                    updateUiState(uiState.value.copy(duplicateDateToConfirm = null))
                } finally {
                    pendingDayToOverwrite = null
                }
            }
        }

        /**
         * Se llama cuando el usuario cancela la sobreescritura (o cierra el diálogo).
         */
        private fun onDismissDialog() {
            pendingDayToOverwrite = null
            // Simplemente, limpiamos el estado para ocultar el diálogo
            updateUiState(uiState.value.copy(duplicateDateToConfirm = null))
            persistStateToDataStore()
        }

        // --- Acciones del selector de fecha ---

        // Función para seleccionar la fecha de Hoy
        private fun onTodaySelected() {
            onDateChange(LocalDate.now())
        }

        // Función para seleccionar otra fecha
        private fun onOtherDaySelected(
            day: Int,
            month: Int,
            year: Int,
        ) {
            onDateChange(LocalDate.of(year, month, day))
        }

        // --- Acciones de sistema/navegación ---

        // Función pàra controlar si se pulsa dos veces el botón "Atrás" para salir de la app
        private fun onNavigateBackAttempt() {
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastBackPressTime < doubleBackPressExitDelay) {
                viewModelScope.launch {
                    eventChannel.send(HomeViewEvent.ExitApp)
                }
                lastBackPressTime = 0L
            } else {
                lastBackPressTime = currentTime
                requestShowSnackBar(R.string.home_view_model_press_again_to_exit)
            }
        }

        // ================================================================================
        // (6) FUNCIONES PÚBLICAS EXPUESTAS (No controladas por HomeAction)
        //
        // Funciones que deben ser públicas porque son llamadas desde fuera del
        // flujo normal de la UI (ej. desde el NavigationWrapper).
        // ================================================================================

        /**
         * Carga los datos de un día existente en el formulario para su edición.
         * @param fecha La fecha del día a editar (seleccionada del DocumentScreen)
         */
        fun loadDayToEdit(fecha: String) {
            // Si ya hemos cargado los datos para editar, no hacemos NADA más.
            if (hasLoadedForEditing) return
            hasLoadedForEditing = true
            isEditing = true
            originalDateToEdit = fecha

            viewModelScope.launch {
                val diaAEditar = homeRepository.getDiaByFecha(fecha)

                if (diaAEditar != null) {
                    val horaInicio = parseTimeSelected(diaAEditar.horaInicio)

                    val horaFinal = parseTimeSelected(diaAEditar.horaFinal)

                    // Cargar el mapa de los nombres de las dietas y su precio
                    val dietasRecuperadas = mutableMapOf<EnumDietaDetalle, SelectedDietInfo?>()
                    if (diaAEditar.nombreDesayuno.isNotBlank()) {
                        dietasRecuperadas[EnumDietaDetalle.DESAYUNO] =
                            SelectedDietInfo(
                                name = diaAEditar.nombreDesayuno,
                                price = diaAEditar.desayuno,
                            )
                    }
                    if (diaAEditar.nombreComida.isNotBlank()) {
                        dietasRecuperadas[EnumDietaDetalle.COMIDA] =
                            SelectedDietInfo(name = diaAEditar.nombreComida, price = diaAEditar.comida)
                    }
                    if (diaAEditar.nombreCena.isNotBlank()) {
                        dietasRecuperadas[EnumDietaDetalle.CENA] =
                            SelectedDietInfo(name = diaAEditar.nombreCena, price = diaAEditar.cena)
                    }
                    if (diaAEditar.nombreDormir.isNotBlank()) {
                        dietasRecuperadas[EnumDietaDetalle.DORMIR] =
                            SelectedDietInfo(name = diaAEditar.nombreDormir, price = diaAEditar.dormir)
                    }
                    // Calcular minutos al cargar.
                    val minutosCargados = calcularTotalTime(horaInicio, horaFinal)

                    val extrasFormatted =
                        if (diaAEditar.extras > 0.0) diaAEditar.extras.dosDecimales() else ""

                    // Creamos un nuevo estado basado en el día cargado
                    val newState =
                        _uiState.value.copy(
                            selectedDate = diaAEditar.fecha,
                            startTime = horaInicio,
                            endTime = horaFinal,
                            totalMinutes = minutosCargados,
                            selectedADR = if (diaAEditar.esAdr) EnumADRStatus.SI else EnumADRStatus.NO,
                            // Los valores de las dietas se cargan directamente
                            desayuno = diaAEditar.desayuno,
                            comida = diaAEditar.comida,
                            cena = diaAEditar.cena,
                            dormir = diaAEditar.dormir,
                            extras = diaAEditar.extras,
                            extrasInput = extrasFormatted,
                            originalExtras = diaAEditar.extras,
                            selectedDiets = dietasRecuperadas,
                            // Pasa a modo edición el homeScreen
                            isEditing = true,
                            isEnabledButton = true,
                            dietsDetallesToShow =
                                listOf(
                                    EnumDietaDetalle.DESAYUNO,
                                    EnumDietaDetalle.COMIDA,
                                    EnumDietaDetalle.CENA,
                                    EnumDietaDetalle.DORMIR,
                                ),
                        )
                    updateUiState(newState)

                    // Una vez cargado, recalculamos los precios y validamos el formulario
                    recalculateAllDietPrices(stateToCalculate = newState)
                } else {
                    requestShowSnackBar(R.string.home_view_model_day_not_found)
                }
            }
        }

        fun onDietResultReturned(
            dietType: EnumDietaDetalle,
            selectedDietName: String,
        ) {
            viewModelScope.launch {
                val currentState = uiState.value
                // Obtener el año
                val yearToUse = getYearForCalculation(currentState.selectedDate)
                val (ambito, esAdr) = determineCalculationParams(selectedDietName)
                val tipoDietaString = convertDietTypeToString(dietType)

                val price =
                    useCaseCalculateDietPrice(
                        anio = yearToUse,
                        ambito = ambito,
                        tipoDieta = tipoDietaString,
                        esAdr = esAdr,
                    )

                // Crea el objeto con toda la información
                val selectedInfo =
                    if (selectedDietName == DELETE_DIET_OPTION) {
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
                updateUiState(
                    _uiState.value.copy(
                        selectedDiets = updateDiets,
                        desayuno = desayunoPrice,
                        comida = comidaPrice,
                        cena = cenaPrice,
                        dormir = dormirPrice,
                    ),
                )
                validateForm()
            }
        }

        fun requestShowSnackBar(
            @StringRes messageResId: Int,
            vararg args: Any,
        ) {
            viewModelScope.launch {
                eventChannel.send(HomeViewEvent.ShowSnackbar(messageResId, args.toList()))
            }
        }

        // ================================================================================
        // (7) LÓGICA DE NEGOCIO INTERNA (PRIVADA)
        //
        // Funciones de ayuda, cálculos y lógica interna que soportan a los
        // manejadores de acciones.
        // ================================================================================

        private fun validateForm() {
            val currentState = _uiState.value

            if (_uiState.value.isEditing) {
                // NO HACEMOS NADA. No tocamos el estado del botón.
                return
            }
            val isFormNowValid =
                _uiState.value.selectedDate.isNotBlank() &&
                    _uiState.value.startTime != null &&
                    _uiState.value.endTime != null

            updateUiState(currentState.copy(isEnabledButton = isFormNowValid))
        }

        private fun persistStateToDataStore() {
            if (!isEditing) {
                viewModelScope.launch {
                    userPreferencesRepository.saveHomeUiState(_uiState.value)
                }
            }
        }

        // Cada vez que el estado cambie, lo guardamos en el DataStore
        private fun updateUiState(newState: HomeUiState) {
            val calculatedTotalDiets =
                newState
                    .selectedDiets
                    .values
                    .filterNotNull()
                    .sumOf { it.price }
            _uiState.value = newState.copy(totalDietsPrice = calculatedTotalDiets)
        }

        // Función para calcular el tiempo de trabajo formateado
        private fun calcularTotalTime(
            startTime: TimeSelected?,
            endTime: TimeSelected?,
        ): Long {
            if (startTime == null || endTime == null) return 0L
            return horasCalculator
                .calcularTotalMinutosTrabajados(
                    horaInicio = startTime.hour,
                    minutoInicio = startTime.minute,
                    horaFin = endTime.hour,
                    minutoFin = endTime.minute,
                )?.toLong() ?: 0L
        }

        private fun recalculateAllDietPrices(stateToCalculate: HomeUiState = uiState.value) {
            viewModelScope.launch {
                val yearToUse = getYearForCalculation(stateToCalculate.selectedDate)
                val recalculatedDiets = stateToCalculate.selectedDiets.toMutableMap()

                // Recorremos las dietas seleccionadas
                for ((dietType, dietInfo) in stateToCalculate.selectedDiets) {
                    if (dietInfo != null) {
                        val ambito = extractAmbitoFromName(dietInfo.name)
                        val tipoDietaString = convertDietTypeToString(dietType)

                        val esAdrParaCalculo =
                            ambito == EnumDietaGeneral.ADR.name ||
                                (ambito == EnumDietaGeneral.PLAZA.name && stateToCalculate.selectedADR == EnumADRStatus.SI)

                        val newPrice =
                            useCaseCalculateDietPrice(
                                anio = yearToUse,
                                ambito = ambito,
                                tipoDieta = tipoDietaString,
                                esAdr = esAdrParaCalculo,
                            )
                        // Actualizamos el mapa con el nuevo precio, manteniendo el nombre
                        recalculatedDiets[dietType] = dietInfo.copy(price = newPrice ?: 0.0)
                    }
                }

                val desayunoPrice = recalculatedDiets[EnumDietaDetalle.DESAYUNO]?.price ?: 0.0
                val comidaPrice = recalculatedDiets[EnumDietaDetalle.COMIDA]?.price ?: 0.0
                val cenaPrice = recalculatedDiets[EnumDietaDetalle.CENA]?.price ?: 0.0
                val dormirPrice = recalculatedDiets[EnumDietaDetalle.DORMIR]?.price ?: 0.0

                updateUiState(
                    _uiState.value.copy(
                        selectedDiets = recalculatedDiets,
                        desayuno = desayunoPrice,
                        comida = comidaPrice,
                        cena = cenaPrice,
                        dormir = dormirPrice,
                    ),
                )
                persistStateToDataStore()
            }
        }

        private fun determineCalculationParams(dietName: String): Pair<String, Boolean> {
            val ambito = dietName.uppercase()

            // El Booleano esAdr solo es true si el ambito PLAZA está en SI
            val esAdr =
                ambito == EnumDietaGeneral.ADR.name ||
                    (ambito == EnumDietaGeneral.PLAZA.name && _uiState.value.selectedADR == EnumADRStatus.SI)
            return Pair(ambito, esAdr)
        }

        private fun loadDietsDetallesToShow() {
            // La lista de dietas depende del estado del ADR
            val dietsToShow =
                listOf(
                    EnumDietaDetalle.DESAYUNO,
                    EnumDietaDetalle.COMIDA,
                    EnumDietaDetalle.CENA,
                    EnumDietaDetalle.DORMIR,
                )
            updateUiState(_uiState.value.copy(dietsDetallesToShow = dietsToShow))
            persistStateToDataStore()
        }

        private fun extractAmbitoFromName(dietName: String): String = dietName.uppercase()

        private fun convertDietTypeToString(dietType: EnumDietaDetalle): String = dietType.name

        private fun parseTimeSelected(timeString: String): TimeSelected? {
            val parts = timeString.split(":")
            if (parts.size != 2) return null
            val hour = parts[0].toIntOrNull() ?: return null
            val minute = parts[1].toIntOrNull() ?: return null
            return TimeSelected(hour = hour, minute = minute)
        }

        private fun applyAutoWeekendExtra(state: HomeUiState): HomeUiState {
            if (state.isManualExtra || state.isEditing) return state

            val esFinDeSemana =
                state.selectedDate.isNotBlank() &&
                    state.selectedDate.getDayOfWeekAsInt().let { it == 6 || it == 7 }

            return if (esFinDeSemana && state.totalMinutes > 0L) {
                val autoAmount =
                    if (state.totalMinutes <= MINUTOS_JORNADA_CORTA_EXTRA) {
                        IMPORTE_EXTRA_CORTO
                    } else {
                        IMPORTE_EXTRA_LARGO
                    }
                state.copy(
                    extras = autoAmount,
                    extrasInput = autoAmount.dosDecimales(),
                )
            } else {
                state.copy(
                    extras = 0.0,
                    extrasInput = "",
                )
            }
        }

        private fun checkAndShowChangelog() {
            viewModelScope.launch {
                val lastSeenVersion = userPreferencesRepository.lastSeenVersionName.first()
                if (lastSeenVersion != ChangelogProvider.CURRENT_VERSION_NAME) {
                    _uiState.value = _uiState.value.copy(showChangelogDialog = true)
                    userPreferencesRepository.saveLastSeenVersionName(ChangelogProvider.CURRENT_VERSION_NAME)
                }
            }
        }

        /**
         *Función suspendida para obtener el año para el cálculo de precios.
         */
        private fun getYearForCalculation(currentDate: String): Int {
            // Si hay una fecha seleccionada, usamos esa fecha
            val yearFromDate = currentDate.split("/").lastOrNull()?.toIntOrNull()
            if (yearFromDate != null) return yearFromDate // Devolvemos el año de la fecha

            // Si esto falla, devolvemos el año actual
            return LocalDate.now().year
        }

        /**
         * Genera la lista de nombres de dietas permitidas según el tipo y el estado ADR.
         */
        fun getDietsNamesForSelection(dietType: EnumDietaDetalle): List<String> {
            val esAdrActivado = (uiState.value.selectedADR == EnumADRStatus.SI)

            val dietasOrdenadas =
                listOf(
                    EnumDietaGeneral.PLAZA,
                    EnumDietaGeneral.NACIONAL,
                    EnumDietaGeneral.ADR,
                    EnumDietaGeneral.TIR,
                    EnumDietaGeneral.ITALIANA,
                    EnumDietaGeneral.ALEMANA,
                )

            return dietasOrdenadas.mapNotNull { dieta ->
                when (dieta) {
                    EnumDietaGeneral.PLAZA -> {
                        // Plaza solo se muestra en Comida
                        if (dietType == EnumDietaDetalle.COMIDA) dieta.name else null
                    }

                    EnumDietaGeneral.ADR -> {
                        // ADR solo si el interruptor ADR está en SI
                        if (esAdrActivado) dieta.name else null
                    }

                    EnumDietaGeneral.NACIONAL -> {
                        // Nacional solo si el interruptor ADR está en NO
                        if (!esAdrActivado) dieta.name else null
                    }

                    else -> {
                        // El resto siempre se muestran
                        dieta.name
                    }
                }
            } + DELETE_DIET_OPTION // Añadimos la opción de borrar al final
        }

        companion object {
            const val DELETE_DIET_OPTION = "DELETE_DIET_OPTION"
            private const val MINUTOS_JORNADA_CORTA_EXTRA = 240L
            private const val IMPORTE_EXTRA_CORTO = 50.0
            private const val IMPORTE_EXTRA_LARGO = 100.0
        }
    }

// Valores de estado de home
@Serializable
data class HomeUiState(
    // Campos para trabajar con la DB
    val selectedDate: String = "",
    val selectedDateMillis: Long? = null,
    val selectedADR: EnumADRStatus = EnumADRStatus.NO,
    val startTime: TimeSelected? = null,
    val endTime: TimeSelected? = null,
    val desayuno: Double = 0.0,
    val comida: Double = 0.0,
    val cena: Double = 0.0,
    val dormir: Double = 0.0,
    val extras: Double = 0.0,
    val extrasInput: String = "",
    val isManualExtra: Boolean = false,
    val originalExtras: Double = 0.0,
    val showExtrasMergeDialog: Boolean = false,
    // Otros campos
    val totalMinutes: Long = 0L,
    val totalDietsPrice: Double = 0.0,
    val dietsDetallesToShow: List<EnumDietaDetalle> = emptyList(),
    val selectedDiets: Map<EnumDietaDetalle, SelectedDietInfo?> = emptyMap(),
    val isEnabledButton: Boolean = false,
    val duplicateDateToConfirm: String? = null,
    // Modo edición del día seleccionado
    val isEditing: Boolean = false,
    // Banner de confirmación de guardado
    val savedBannerDate: String? = null,
    val savedBannerIsUpdate: Boolean = false,
    // Diálogo automático de novedades de versión
    val showChangelogDialog: Boolean = false,
)

// Valor de hora seleccionada
@Serializable
data class TimeSelected(
    val hour: Int,
    val minute: Int,
)

@Serializable
data class SelectedDietInfo(
    val name: String,
    val price: Double,
)

// Estados del ADR
enum class EnumADRStatus { SI, NO }

