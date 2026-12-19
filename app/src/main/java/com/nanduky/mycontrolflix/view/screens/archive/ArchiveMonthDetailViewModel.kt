package com.nanduky.mycontrolflix.view.screens.archive

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.nanduky.mycontrolflix.data.datastore.UserPreferencesRepository
import com.nanduky.mycontrolflix.domain.model.Dia
import com.nanduky.mycontrolflix.domain.model.toResetState
import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import com.nanduky.mycontrolflix.domain.usecase.UseCaseResetDays
import com.nanduky.mycontrolflix.utils.getDayOfWeekAsInt
import com.nanduky.mycontrolflix.utils.toDayOfWeekName
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations
import com.nanduky.mycontrolflix.view.screens.documents.DocumentState
import com.nanduky.mycontrolflix.view.screens.documents.TotalsState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.YearMonth
import java.util.Locale
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: ArchiveMonthDetailViewModel.kt
 * Fecha de creación: 01/12/2026 a las 19:20
 * Fecha de revisión 19/12/2026
 */

@HiltViewModel
class ArchiveMonthDetailViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        private val homeRepository: HomeRepository,
        private val useCaseResetDays: UseCaseResetDays,
        private val userPreferencesRepository: UserPreferencesRepository,
    ) : ViewModel() {
        companion object {
            private const val MINUTOS_JORNADA_CORTA_EXTRA = 240
            private const val IMPORTE_EXTRA_CORTO = 50.0
            private const val IMPORTE_EXTRA_LARGO = 100.0
            private val DELAY_BORRADO = 3.seconds
        }

        private val route = savedStateHandle.toRoute<NavigationDestinations.ArchiveMonthDetail>()
        val anio: Int = route.anio
        val mes: Int = route.mes

        private val _uiState = MutableStateFlow(DocumentState(isLoading = true))
        val uiState: StateFlow<DocumentState> = _uiState.asStateFlow()

        private var diasResetsTemporalmente: List<Dia> = emptyList()
        private var resetJob: Job? = null

        init {
            loadArchivedMonth()
        }

        fun onZoomChanged(newZoomLevel: Float) {
            _uiState.update { it.copy(zoomLevel = newZoomLevel) }
            viewModelScope.launch {
                userPreferencesRepository.saveDocumentState(_uiState.value.copy(zoomLevel = newZoomLevel))
            }
        }

        fun onDiaSeleccionado(fecha: String) {
            _uiState.update { currentState ->
                val seleccionActual = currentState.fechasSeleccionadas.toMutableList()
                if (seleccionActual.contains(fecha)) {
                    seleccionActual.remove(fecha)
                } else {
                    seleccionActual.add(fecha)
                }
                currentState.copy(fechasSeleccionadas = seleccionActual)
            }
        }

        fun onCancelSelection() {
            _uiState.update { it.copy(fechasSeleccionadas = emptyList()) }
        }

        fun onSelectAll() {
            _uiState.update { currentState ->
                val todasLasFechas = currentState.dias.map { it.fecha }
                val nuevasSelecciones =
                    if (currentState.fechasSeleccionadas.size == todasLasFechas.size) {
                        emptyList()
                    } else {
                        todasLasFechas
                    }
                currentState.copy(fechasSeleccionadas = nuevasSelecciones)
            }
        }

        fun onResetSelected() {
            val currentState = _uiState.value
            val fechasAResetear = currentState.fechasSeleccionadas
            if (fechasAResetear.isEmpty()) return

            diasResetsTemporalmente = currentState.dias.filter { it.fecha in fechasAResetear }

            val diasActualizados =
                currentState.dias.map { dia ->
                    if (dia.fecha in fechasAResetear) dia.toResetState() else dia
                }

            _uiState.update {
                it.copy(
                    dias = diasActualizados,
                    totales = calculateTotals(diasActualizados),
                    fechasSeleccionadas = emptyList(),
                    showUndoDeleteSnackbar = true,
                    deletedDaysCount = diasResetsTemporalmente.size,
                )
            }

            resetJob?.cancel()
            resetJob =
                viewModelScope.launch {
                    delay(DELAY_BORRADO)
                    useCaseResetDays(fechasAResetear)
                }
        }

        fun onUndoReset() {
            resetJob?.cancel()
            val diasRestaurados =
                _uiState.value.dias.map { diaActual ->
                    diasResetsTemporalmente.find { it.fecha == diaActual.fecha } ?: diaActual
                }
            _uiState.update {
                it.copy(
                    dias = diasRestaurados,
                    totales = calculateTotals(diasRestaurados),
                    showUndoDeleteSnackbar = false,
                    deletedDaysCount = 0,
                )
            }
            diasResetsTemporalmente = emptyList()
        }

        fun onSnackbarShown() {
            _uiState.update { it.copy(showUndoDeleteSnackbar = false, deletedDaysCount = 0) }
        }

        fun loadArchivedMonth() {
            viewModelScope.launch {
                val savedZoom =
                    try {
                        userPreferencesRepository.documentState.first().zoomLevel
                    } catch (_: Exception) {
                        1.5f
                    }

                val savedUserName =
                    try {
                        userPreferencesRepository.userName.first()
                    } catch (_: Exception) {
                        ""
                    }

                homeRepository.getDiasDelMes(mes = mes, anio = anio).collect { diasFromDb ->
                    val tieneRegistros = diasFromDb.any { it.totalMinutos > 0 || it.tipoActividad != null }
                    if (!tieneRegistros) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isError = false,
                                hasData = false,
                                dias = emptyList(),
                                zoomLevel = savedZoom,
                            )
                        }
                        return@collect
                    }

                    val listaCompleta = generateFullMonthList(diasFromDb)
                    val listaConExtras = applyWeekendExtras(listaCompleta)

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isError = false,
                            hasData = true,
                            dias = listaConExtras,
                            numDiasMes = listaConExtras.size,
                            zoomLevel = savedZoom,
                            userName = savedUserName,
                            totales = calculateTotals(listaConExtras),
                        )
                    }
                }
            }
        }

        private fun generateFullMonthList(diasTrabajados: List<Dia>): List<Dia> {
            val totalDiasDelMes = YearMonth.of(anio, mes).lengthOfMonth()
            val mesYAnio = String.format(Locale.ROOT, "%02d/%d", mes, anio)

            val diasTrabajadosMap =
                diasTrabajados.associateBy { dia ->
                    dia.fecha
                        .split("/")
                        .firstOrNull()
                        ?.toIntOrNull() ?: 0
                }

            return (1..totalDiasDelMes).map { diaDelMes ->
                diasTrabajadosMap[diaDelMes] ?: createFillerDay(diaDelMes, mesYAnio)
            }
        }

        private fun createFillerDay(
            diaDelMes: Int,
            mesYAnio: String,
        ): Dia {
            val fechaRelleno = String.format(Locale.ROOT, "%02d/%s", diaDelMes, mesYAnio)
            return Dia(
                fecha = fechaRelleno,
                diaSemana = fechaRelleno.toDayOfWeekName(),
            )
        }

        private fun applyWeekendExtras(dias: List<Dia>): List<Dia> =
            dias.map { dia ->
                val esFinDeSemana = dia.fecha.getDayOfWeekAsInt().let { it == 6 || it == 7 }
                if (esFinDeSemana && dia.totalMinutos > 0) {
                    val nuevosExtras =
                        if (dia.totalMinutos <= MINUTOS_JORNADA_CORTA_EXTRA) {
                            IMPORTE_EXTRA_CORTO
                        } else {
                            IMPORTE_EXTRA_LARGO
                        }
                    dia.copy(extras = nuevosExtras)
                } else {
                    dia
                }
            }

        private fun calculateTotals(dias: List<Dia>): TotalsState =
            TotalsState(
                totalHoras = dias.sumOf { it.totalMinutos.toLong() },
                totalDiasAdr = dias.count { it.esAdr },
                totalDesayuno = dias.sumOf { it.desayuno },
                totalComida = dias.sumOf { it.comida },
                totalCena = dias.sumOf { it.cena },
                totalDormir = dias.sumOf { it.dormir },
                totalDietas = dias.sumOf { it.totalDietas },
                totalExtras = dias.sumOf { it.extras },
            )
    }
