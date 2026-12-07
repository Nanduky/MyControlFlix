package com.nanduky.mycontrolflix.view.screens.home

import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.Dia
import com.nanduky.mycontrolflix.domain.model.EnumTipoActividad
import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import com.nanduky.mycontrolflix.ui.model.EnumOthersActivityOptions
import com.nanduky.mycontrolflix.utils.toDayOfWeekName
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: OthersActivityViewModel.kt
 * Fecha de creación: 02/10/2025 a las 22:27
 * Fecha de revisión: 07/12/2026
 *
 */

@Serializable
data class VacationCandidateDay(
    val fecha: String,
    val diaSemana: String,
    val isChecked: Boolean = true,
    val hasExistingData: Boolean = false,
)

@Serializable
enum class EnumTipoFestivo(
    @get:StringRes val labelResId: Int,
    val defaultText: String,
) {
    FIESTA_NACIONAL(R.string.others_activity_festivo_option_nacional, "Fiesta Nacional"),
    FESTIVO_LOCAL(R.string.others_activity_festivo_option_local, "Festivo Local"),
    FIESTA_EMPRESA(R.string.others_activity_festivo_option_empresa, "Fiesta empresa"),
    OTRO_FESTIVO(R.string.others_activity_festivo_option_otro, "Festivo"),
}

@Serializable
data class OthersActivityUiState(
    val selectedItem: EnumOthersActivityOptions? = null,
    val showVacacionesDialog: Boolean = false,
    val vacacionesStartDate: String = "",
    val vacacionesStartMillis: Long? = null,
    val vacacionesEndDate: String = "",
    val vacacionesEndMillis: Long? = null,
    val candidateVacationDays: List<VacationCandidateDay> = emptyList(),
    val isInvalidRange: Boolean = false,
    val showFestivoDialog: Boolean = false,
    val festivoDate: String = "",
    val festivoMillis: Long? = null,
    val selectedTipoFestivo: EnumTipoFestivo = EnumTipoFestivo.FIESTA_NACIONAL,
    val festivoCustomDescripcion: String = "",
    val festivoHasExistingData: Boolean = false,
    val isSaving: Boolean = false,
)

sealed interface OthersActivityEvent {
    data class ShowSnackbar(
        @param:StringRes val messageResId: Int,
        val args: List<Any> = emptyList(),
    ) : OthersActivityEvent

    data class ShowPluralSnackbar(
        @param:PluralsRes val pluralResId: Int,
        val count: Int,
    ) : OthersActivityEvent
}

@HiltViewModel
class OthersActivityViewModel
    @Inject
    constructor(
        private val homeRepository: HomeRepository,
    ) : ViewModel() {
        companion object {
            private val DATE_FORMATTER: DateTimeFormatter =
                DateTimeFormatter.ofPattern("dd/MM/yyyy")
        }

        private val _uiState = MutableStateFlow(OthersActivityUiState())
        val uiState: StateFlow<OthersActivityUiState> = _uiState.asStateFlow()

        private val eventChannel = Channel<OthersActivityEvent>()
        val eventFlow = eventChannel.receiveAsFlow()

        fun onItemSelectedChange(selectedItem: EnumOthersActivityOptions) {
            if (selectedItem == EnumOthersActivityOptions.VACACIONES) {
                val today = LocalDate.now()
                val millis = today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
                val todayStr = today.format(DATE_FORMATTER)
                _uiState.update {
                    it.copy(
                        selectedItem = selectedItem,
                        showVacacionesDialog = true,
                        vacacionesStartDate = todayStr,
                        vacacionesStartMillis = millis,
                        vacacionesEndDate = todayStr,
                        vacacionesEndMillis = millis,
                        isInvalidRange = false,
                    )
                }

                recalculateCandidateDays(today, today)
                return
            }
            if (selectedItem == EnumOthersActivityOptions.FESTIVO) {
                val today = LocalDate.now()
                val millis = today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
                val todayStr = today.format(DATE_FORMATTER)
                _uiState.update {
                    it.copy(
                        selectedItem = selectedItem,
                        showFestivoDialog = true,
                        festivoDate = todayStr,
                        festivoMillis = millis,
                        selectedTipoFestivo = EnumTipoFestivo.FIESTA_NACIONAL,
                        festivoCustomDescripcion = "",
                        festivoHasExistingData = false,
                    )
                }
                checkFestivoExistingData(todayStr)
                return
            }
            _uiState.update { currentState ->
                currentState.copy(
                    selectedItem = selectedItem,
                )
            }
        }

        fun onVacacionesStartDateSelected(
            day: Int,
            month: Int,
            year: Int,
        ) {
            val start = LocalDate.of(year, month, day)
            val startMillis = start.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
            val currentEnd = parseDate(_uiState.value.vacacionesEndDate) ?: start
            val end = if (currentEnd.isBefore(start)) start else currentEnd
            val endMillis = end.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
            _uiState.update {
                it.copy(
                    vacacionesStartDate = start.format(DATE_FORMATTER),
                    vacacionesStartMillis = startMillis,
                    vacacionesEndDate = end.format(DATE_FORMATTER),
                    vacacionesEndMillis = endMillis,
                    isInvalidRange = false,
                )
            }
            recalculateCandidateDays(start, end)
        }

        fun onVacacionesEndDateSelected(
            day: Int,
            month: Int,
            year: Int,
        ) {
            val end = LocalDate.of(year, month, day)
            val endMillis = end.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
            val start = parseDate(_uiState.value.vacacionesStartDate) ?: end
            if (end.isBefore(start)) {
                _uiState.update {
                    it.copy(
                        vacacionesEndDate = end.format(DATE_FORMATTER),
                        vacacionesEndMillis = endMillis,
                        candidateVacationDays = emptyList(),
                        isInvalidRange = true,
                    )
                }
                return
            }
            _uiState.update {
                it.copy(
                    vacacionesEndDate = end.format(DATE_FORMATTER),
                    vacacionesEndMillis = endMillis,
                    isInvalidRange = false,
                )
            }
            recalculateCandidateDays(start, end)
        }

        fun onToggleVacationDay(fecha: String) {
            _uiState.update { state ->
                val updated =
                    state.candidateVacationDays.map { day ->
                        if (day.fecha == fecha) day.copy(isChecked = !day.isChecked) else day
                    }
                state.copy(candidateVacationDays = updated)
            }
        }

        fun onDismissVacacionesDialog() {
            _uiState.update {
                it.copy(
                    showVacacionesDialog = false,
                    candidateVacationDays = emptyList(),
                    isInvalidRange = false,
                )
            }
        }

        fun onConfirmVacaciones() {
            val selectedDays = _uiState.value.candidateVacationDays.filter { it.isChecked }
            if (selectedDays.isEmpty() || _uiState.value.isSaving) return
            viewModelScope.launch {
                _uiState.update { it.copy(isSaving = true) }
                try {
                    selectedDays.forEach { day ->
                        homeRepository.saveDay(
                            Dia(
                                fecha = day.fecha,
                                diaSemana = day.diaSemana,
                                tipoActividad = EnumTipoActividad.VACACIONES,
                            ),
                        )
                    }
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            showVacacionesDialog = false,
                            candidateVacationDays = emptyList(),
                        )
                    }
                    eventChannel.send(
                        OthersActivityEvent.ShowPluralSnackbar(
                            pluralResId = R.plurals.others_activity_vacaciones_saved_success,
                            count = selectedDays.size,
                        ),
                    )
                } catch (e: Exception) {
                    _uiState.update { it.copy(isSaving = false) }
                    eventChannel.send(
                        OthersActivityEvent.ShowSnackbar(
                            messageResId = R.string.others_activity_save_error,
                            args = listOf(e.message ?: ""),
                        ),
                    )
                }
            }
        }

        fun onFestivoDateSelected(
            day: Int,
            month: Int,
            year: Int,
        ) {
            val selected = LocalDate.of(year, month, day)
            val millis = selected.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
            val fechaStr = selected.format(DATE_FORMATTER)
            _uiState.update {
                it.copy(
                    festivoDate = fechaStr,
                    festivoMillis = millis,
                )
            }
            checkFestivoExistingData(fechaStr)
        }

        fun onTipoFestivoSelected(tipo: EnumTipoFestivo) {
            _uiState.update { it.copy(selectedTipoFestivo = tipo) }
        }

        fun onFestivoCustomDescripcionChanged(descripcion: String) {
            _uiState.update { it.copy(festivoCustomDescripcion = descripcion) }
        }

        fun onDismissFestivoDialog() {
            _uiState.update {
                it.copy(
                    showFestivoDialog = false,
                    festivoCustomDescripcion = "",
                    festivoHasExistingData = false,
                )
            }
        }

        fun onConfirmFestivo() {
            val state = _uiState.value
            val fechaStr = state.festivoDate
            if (fechaStr.isBlank() || state.isSaving) return

            val descripcionFinal =
                if (state.selectedTipoFestivo == EnumTipoFestivo.OTRO_FESTIVO &&
                    state.festivoCustomDescripcion.isNotBlank()
                ) {
                    state.festivoCustomDescripcion.trim()
                } else {
                    state.selectedTipoFestivo.defaultText
                }

            viewModelScope.launch {
                _uiState.update { it.copy(isSaving = true) }
                try {
                    homeRepository.saveDay(
                        Dia(
                            fecha = fechaStr,
                            diaSemana = fechaStr.toDayOfWeekName(),
                            tipoActividad = EnumTipoActividad.FESTIVO,
                            descripcionActividad = descripcionFinal,
                        ),
                    )
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            showFestivoDialog = false,
                            festivoCustomDescripcion = "",
                            festivoHasExistingData = false,
                        )
                    }
                    eventChannel.send(
                        OthersActivityEvent.ShowSnackbar(
                            messageResId = R.string.others_activity_festivo_saved_success,
                        ),
                    )
                } catch (e: Exception) {
                    _uiState.update { it.copy(isSaving = false) }
                    eventChannel.send(
                        OthersActivityEvent.ShowSnackbar(
                            messageResId = R.string.others_activity_save_error,
                            args = listOf(e.message ?: ""),
                        ),
                    )
                }
            }
        }

        private fun checkFestivoExistingData(fechaStr: String) {
            viewModelScope.launch {
                val existing = homeRepository.getDiaByFecha(fechaStr)
                val hasData =
                    existing != null &&
                        (existing.totalMinutos > 0 || existing.tipoActividad != null)
                _uiState.update { it.copy(festivoHasExistingData = hasData) }
            }
        }

        private fun recalculateCandidateDays(
            start: LocalDate,
            end: LocalDate,
        ) {
            viewModelScope.launch {
                val workingDates = mutableListOf<LocalDate>()
                var cursor = start
                while (!cursor.isAfter(end)) {
                    val isWeekend =
                        cursor.dayOfWeek == DayOfWeek.SATURDAY ||
                            cursor.dayOfWeek == DayOfWeek.SUNDAY
                    if (!isWeekend) workingDates.add(cursor)
                    cursor = cursor.plusDays(1)
                }
                val candidates =
                    workingDates.map { date ->
                        val fechaStr = date.format(DATE_FORMATTER)
                        val existing = homeRepository.getDiaByFecha(fechaStr)
                        val isFestivo = existing?.tipoActividad == EnumTipoActividad.FESTIVO
                        val hasData =
                            existing != null &&
                                !isFestivo &&
                                (
                                    existing.totalMinutos > 0 ||
                                        existing.tipoActividad !=
                                        null
                                )
                        VacationCandidateDay(
                            fecha = fechaStr,
                            diaSemana = fechaStr.toDayOfWeekName(),
                            isChecked = !isFestivo,
                            hasExistingData = hasData,
                        )
                    }
                _uiState.update {
                    it.copy(candidateVacationDays = candidates, isInvalidRange = false)
                }
            }
        }

        private fun parseDate(fechaStr: String): LocalDate? =
            runCatching {
                LocalDate.parse(fechaStr, DATE_FORMATTER)
            }.getOrNull()
    }

