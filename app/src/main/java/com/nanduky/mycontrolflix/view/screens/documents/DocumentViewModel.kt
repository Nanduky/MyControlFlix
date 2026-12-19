package com.nanduky.mycontrolflix.view.screens.documents

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanduky.mycontrolflix.data.datastore.UserPreferencesRepository
import com.nanduky.mycontrolflix.domain.model.Dia
import com.nanduky.mycontrolflix.domain.model.toResetState
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetLastMonthData
import com.nanduky.mycontrolflix.domain.usecase.UseCaseResetDays
import com.nanduky.mycontrolflix.utils.getDayOfWeekAsInt
import com.nanduky.mycontrolflix.utils.toDayOfWeekName
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

/*
* Autor: Fernando Piñón (nanduky)
* Archivo: DocumentViewModel.kt
* Fecha de creación: 02/11/2025 a las 19:26
* Fecha de revisión 19/12/2026
*
*/

/**
 * ViewModel para la pantalla de Hoja Mensual
 * Se encarga de obtener los datos del último mes registrado y gestionar el estado de la UI.
 */

@HiltViewModel
class DocumentViewModel
    @Inject
    constructor(
        private val useCaseGetLastMonthData: UseCaseGetLastMonthData,
        private val useCaseResetDays: UseCaseResetDays,
        private val userPreferencesRepository: UserPreferencesRepository,
    ) : ViewModel() {
        companion object {
            private const val MINUTOS_JORNADA_CORTA_EXTRA = 240
            private const val IMPORTE_EXTRA_CORTO = 50.0
            private const val IMPORTE_EXTRA_LARGO = 100.0
            private val DELAY_BORRADO = 3.seconds
        }

        // --- ESTADO ---
        private val _uiState = MutableStateFlow(DocumentState())
        val uiState: StateFlow<DocumentState> = _uiState.asStateFlow()

        // -- Variables para la lógica Undo ---
        private var diasResetsTemporalmente: List<Dia> = emptyList()
        private var resetJob: Job? = null

        init {
            // Carga inicial de datos
            loadLastRegisteredMonth()
        }

        // =================================================================
        // GESTORES DE EVENTOS DE LA UI (Funciones Públicas)
        // =================================================================

        /**
         * Actualiza el nivel de zoom de la pantalla.
         * @param newZoomLevel El nuevo nivel de zoom.
         */
        fun onZoomChanged(newZoomLevel: Float) {
            _uiState.update { currentState ->
                val updatedState = currentState.copy(zoomLevel = newZoomLevel)
                persistZoomLevel(newZoomLevel)
                updatedState
            }
        }

        // Función para los días seleccionados
        fun onDiaSeleccionado(fecha: String) {
            _uiState.update { currentState ->
                val seleccionActual = currentState.fechasSeleccionadas.toMutableList()
                if (seleccionActual.contains(fecha)) {
                    seleccionActual.remove(fecha) // Si ya estaba, la quita
                } else {
                    seleccionActual.add(fecha) // Si no estaba, la añade
                }
                currentState.copy(fechasSeleccionadas = seleccionActual)
            }
        }

        /** Cancela el modo selección, limpiando la lista. */
        fun onCancelSelection() {
            _uiState.update { it.copy(fechasSeleccionadas = emptyList()) }
        }

        /** Selecciona o deselecciona todos los días del mes. */
        fun onSelectAll() {
            _uiState.update { currentState ->
                val todasLasFechas = currentState.dias.map { it.fecha }
                // Si ya están todas seleccionadas, deselecciona. Si no, selecciona todas.
                val nuevasSelecciones =
                    if (currentState.fechasSeleccionadas.size == todasLasFechas.size) {
                        emptyList()
                    } else {
                        todasLasFechas
                    }
                currentState.copy(fechasSeleccionadas = nuevasSelecciones)
            }
        }

        /**
         * Resetea los datos de los días seleccionados con opción a deshacer.
         */
        fun onResetSelected() {
            val currentState = _uiState.value
            val fechasAResetear = currentState.fechasSeleccionadas
            if (fechasAResetear.isEmpty()) return

            // Guardar una copia de los días a borrar
            diasResetsTemporalmente = currentState.dias.filter { it.fecha in fechasAResetear }

            // Resetear los días seleccionados
            val diasActualizados =
                currentState.dias.map { dia ->
                    if (dia.fecha in fechasAResetear) {
                        // Si está en la lista, se resetea
                        dia.toResetState()
                    } else {
                        // si no, se devuelve tal cual
                        dia
                    }
                }

            // Actualizar el estado de la UI
            _uiState.update {
                it.copy(
                    dias = diasActualizados,
                    totales = calculateTotals(diasActualizados),
                    fechasSeleccionadas = emptyList(),
                    showUndoDeleteSnackbar = true,
                    deletedDaysCount = diasResetsTemporalmente.size,
                )
            }

            // Lanzar corrutina con delay para el borrado definitivo
            resetJob?.cancel() // Cancela el borrado
            resetJob =
                viewModelScope.launch {
                    delay(DELAY_BORRADO)
                    // Si no se cancela, ejecutamos el borrado definitivo
                    useCaseResetDays(fechasAResetear)
                }
        }

        /**
         * Cancela el borrado y restaura los días en la UI.
         */
        fun onUndoReset() {
            // Cancelar el Job de borrado definitivo
            resetJob?.cancel()

            // Restaurar los días en la UI
            val diasRestaurados =
                _uiState.value.dias.map { diaActual ->
                    diasResetsTemporalmente.find { it.fecha == diaActual.fecha } ?: diaActual
                }

            // Actualizar el estado de la UI
            _uiState.update {
                it.copy(
                    dias = diasRestaurados,
                    totales = calculateTotals(diasRestaurados),
                    showUndoDeleteSnackbar = false,
                    deletedDaysCount = 0,
                )
            }
            // Limpiar la copia temporal
            diasResetsTemporalmente = emptyList()
        }

        /**
         * Ocultar el snackbar después de que se haya mostrado
         */
        fun onSnackbarShown() {
            _uiState.update { it.copy(showUndoDeleteSnackbar = false, deletedDaysCount = 0) }
        }

        // =================================================================
        // LÓGICA INTERNA (Funciones Privadas)
        // =================================================================

        fun loadLastRegisteredMonth() {
            viewModelScope.launch {
                // Cargamos el zoom una sola vez (esto está bien así)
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

                // Esto se queda escuchando a la DB. Si editas en Home, esto salta solo.
                useCaseGetLastMonthData().collect { diasFromDb ->
                    // Si el caso de uso devuelve null, es que no hay nada o hubo error
                    if (diasFromDb == null) {
                        _uiState.update { it.copy(isLoading = false, isError = true, hasData = false) }
                        return@collect
                    }

                    // Si está vacía, simplemente no hay datos
                    if (diasFromDb.isEmpty()) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isError = false, // ¿No hay error en este caso?
                                hasData = false,
                                dias = emptyList(),
                            )
                        }
                        return@collect
                    }

                    // Si hay datos, procesamos (He simplificado la lógica para que no falle)
                    val listaCompleta = generateFullMonthList(diasFromDb)
                    val listaConExtras = applyWeekendExtras(listaCompleta)

                    // Actualizamos la UI de forma segura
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

        /**
         * Genera la lista completa de días para un mes, rellenando los días que faltan.
         */
        private fun generateFullMonthList(diasTrabajados: List<Dia>): List<Dia> {
            if (diasTrabajados.isEmpty()) {
                return emptyList()
            }
            // Extraer la fecha del último mes registrado y el número de días
            val fechaDeReferencia = diasTrabajados.first().fecha
            // Comprobar si la fecha es válida, Si no, devolver una lista vacía
            val totalDiasDelMes = extractNumDiasMes(fechaDeReferencia) ?: return emptyList()

            val partesFecha = fechaDeReferencia.split("/")
            if (partesFecha.size < 3) return emptyList()
            val mesYAnio = "${partesFecha[1]}/${partesFecha[2]}" // "11/2025"

            // Mapa para los días trabajados
            val diasTrabajadosMap =
                diasTrabajados.associateBy { dia ->
                    dia.fecha
                        .split("/")
                        .firstOrNull()
                        ?.toIntOrNull() ?: 0
                }

            // Crear la lista completa del mes
            return (1..totalDiasDelMes).map { diaDelMes ->
                diasTrabajadosMap[diaDelMes] ?: createFillerDay(diaDelMes, mesYAnio)
            }
        }

        private fun applyWeekendExtras(dias: List<Dia>): List<Dia> =
            dias.map { dia ->
                val esFinDeSemana = dia.fecha.getDayOfWeekAsInt().let { it == 6 || it == 7 }
                if (esFinDeSemana && dia.totalMinutos > 0 && dia.extras == 0.0) {
                    val nuevosExtras = if (dia.totalMinutos <= MINUTOS_JORNADA_CORTA_EXTRA) IMPORTE_EXTRA_CORTO else IMPORTE_EXTRA_LARGO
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

        /**
         * Crea una entidad `Dia` de relleno para un día no trabajado.
         */
        private fun createFillerDay(
            diaDelMes: Int,
            mesYAnio: String,
        ): Dia {
            val fechaRelleno = String.format(Locale.ROOT, "%02d/%s", diaDelMes, mesYAnio)

            // El resto de campos usan sus valores por defecto (0, 0.0,"", false)
            return Dia(
                fecha = fechaRelleno,
                diaSemana = fechaRelleno.toDayOfWeekName(),
            )
        }

        /** Extraer el número de días del último mes registrado. Devuelve null si la fecha es inválida */
        private fun extractNumDiasMes(fechaStr: String): Int? =
            try {
                val date = LocalDate.parse(fechaStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                date.lengthOfMonth()
            } catch (_: Exception) {
                null // Devuelve null en caso de error
            }

        /**
         * Actualiza el estado de la UI y lo persiste en DataStore.
         */
        private fun persistZoomLevel(newZoomLevel: Float) {
            viewModelScope.launch {
                // Suponiendo que tienes un userPreferencesRepository como en HomeViewModel
                userPreferencesRepository.saveDocumentState(_uiState.value.copy(zoomLevel = newZoomLevel))
            }
        }
    }

/**
 * Representa el estado de la UI de la pantalla de Documentos.
 *
 * @param isLoading True si se están cargando datos.
 * @param isError True si ha ocurrido un error irrecuperable.
 * @param dias La lista de días del mes a mostrar.
 * @param hasData True si la base de datos tiene algún dato para mostrar.
 *                  Sirve para diferenciar una lista vacía (mes sin datos)
 *                  de una BBDD completamente vacía.
 * @param zoomLevel El nivel de zoom actual.
 */
@Serializable
data class DocumentState(
    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val dias: List<Dia> = emptyList(),
    val hasData: Boolean = true,
    val numDiasMes: Int = 0,
    val zoomLevel: Float = 1.5f,
    val totales: TotalsState = TotalsState(),
    val fechasSeleccionadas: List<String> = emptyList(),
    val showUndoDeleteSnackbar: Boolean = false,
    val deletedDaysCount: Int = 0,
    val userName: String = "",
)

/**
 * Representa los totales de un mes.
 */
@Serializable
data class TotalsState(
    val totalHoras: Long = 0L,
    val totalDiasAdr: Int = 0,
    val totalDesayuno: Double = 0.0,
    val totalComida: Double = 0.0,
    val totalCena: Double = 0.0,
    val totalDormir: Double = 0.0,
    val totalDietas: Double = 0.0,
    val totalExtras: Double = 0.0,
)
