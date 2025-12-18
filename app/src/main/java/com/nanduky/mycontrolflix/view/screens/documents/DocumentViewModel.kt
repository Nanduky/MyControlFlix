package com.nanduky.mycontrolflix.view.screens.documents


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanduky.mycontrolflix.data.datastore.UserPreferencesRepository
import com.nanduky.mycontrolflix.data.local.model.DiaEntity
import com.nanduky.mycontrolflix.domain.usecase.UseCaseDeleteDays
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetLastMonthData
import com.nanduky.mycontrolflix.utils.getDayOfWeekAsInt
import com.nanduky.mycontrolflix.utils.toDayOfWeekName
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DocumentViewModel.kt
 * Fecha de creación: 02/11/2025 a las 19:26
 *
 */

/**
 * ViewModel para la pantalla de Hoja Mensual
 * Se encarga de obtener los datos del último mes registrado y gestionar el estado de la UI.
 */

@HiltViewModel
class DocumentViewModel @Inject constructor(
    private val useCaseGetLastMonthData: UseCaseGetLastMonthData,
    private val useCaseDeleteDays: UseCaseDeleteDays,
    private val userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    // --- ESTADO ---
    private val _uiState = MutableStateFlow(DocumentState())
    val uiState: StateFlow<DocumentState> = _uiState.asStateFlow()

    // -- Variables para la lógica Undo ---
    private var diasBorradosTemporalmente: List<DiaEntity> = emptyList()
    private var deleteJob: Job? = null


    init {
        viewModelScope.launch {
            // No ponemos isLoading a true. Queremos que la tabla aparezca de golpe.

            // Ejecutamos to.do el bloque en un hilo de fondo.
            val finalState = withContext(Dispatchers.IO) {
                val savedZoom = try {
                    userPreferencesRepository.documentState.first().zoomLevel
                } catch (_: Exception) { 1.5f }

                val diasFromDb = try {
                    useCaseGetLastMonthData().first()
                } catch (_: Exception) { null }

                // Procesamiento de datos USANDO .copy()
                when {
                    diasFromDb == null -> {
                        // Partimos del estado actual y lo modificamos
                        _uiState.value.copy(
                            isLoading = false,
                            isError = true,
                            hasData = false, // Si hay error, no hay datos
                            zoomLevel = savedZoom
                        )
                    }
                    diasFromDb.isEmpty() -> {
                        _uiState.value.copy(
                            isLoading = false,
                            isError = false,
                            hasData = false, // Lista vacía significa "sin datos"
                            zoomLevel = savedZoom
                        )
                    }
                    else -> {
                        val listaCompletaSinExtras = generateFullMonthList(diasFromDb)
                        // Si el proceso de rellenar el mes falla, lo tratamos como error
                        if (listaCompletaSinExtras.isEmpty()) {
                            _uiState.value.copy(
                                isLoading = false,
                                isError = true, // Error en la generación de la lista
                                hasData = false,
                                zoomLevel = savedZoom
                            )
                        } else {

                            // Para calcular los extras
                            val listaCompletaConExtras = listaCompletaSinExtras.map { dia ->
                                // Comprobar si es fin de semana
                                val esFinDeSemana =
                                    dia.fecha.getDayOfWeekAsInt().let { it == Calendar.SATURDAY || it == Calendar.SUNDAY }

                                if(esFinDeSemana && dia.totalMinutos > 0){
                                    val nuevosExtras = when {
                                        dia.totalMinutos <= 240 -> 50.0 // Hasta 4 horas, 50€
                                        else -> 100.0 // Más de 4 horas, 100€
                                    }
                                    // Se retorna una copia del dia con los extras calculados
                                    dia.copy(extras = nuevosExtras)
                                } else {
                                    // Si no es un fin de semana con horas, devolvemos el día tal cual
                                    dia
                                }
                            }

                            // Guardar los totales
                            val totalesCalculados = TotalsState(
                                totalHoras = listaCompletaConExtras.sumOf { it.totalMinutos.toLong() },
                                totalDiasAdr = listaCompletaConExtras.count { it.esAdr },
                                totalDesayuno = listaCompletaConExtras.sumOf { it.desayuno },
                                totalComida = listaCompletaConExtras.sumOf { it.comida },
                                totalCena = listaCompletaConExtras.sumOf { it.cena },
                                totalDormir = listaCompletaConExtras.sumOf { it.dormir },
                                totalDietas = listaCompletaConExtras.sumOf { it.totalDietas },
                                totalExtras = listaCompletaConExtras.sumOf { it.extras }
                            )

                            _uiState.value.copy(
                                isLoading = false,
                                isError = false,
                                hasData = true,
                                dias = listaCompletaConExtras,
                                numDiasMes = listaCompletaConExtras.size,
                                zoomLevel = savedZoom,
                                totales = totalesCalculados
                            )
                        }
                    }
                }
            }
            // Cuando withContext termina, actualizamos la UI una sola vez
            _uiState.value = finalState
        }
    }

    // =================================================================
    // GESTORES DE EVENTOS DE LA UI (Funciones Públicas)
    // =================================================================

    /**
     * Actualiza el nivel de zoom de la pantalla.     *
     * @param newZoomLevel El nuevo nivel de zoom.
     */
    fun onZoomChanged(newZoomLevel: Float) {
        updateStateAndPersist(_uiState.value.copy(zoomLevel = newZoomLevel))
    }

    // Función para los dias seleccionados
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
            val nuevasSelecciones = if (currentState.fechasSeleccionadas.size == todasLasFechas.size) {
                emptyList()
            } else {
                todasLasFechas
            }
            currentState.copy(fechasSeleccionadas = nuevasSelecciones)
        }
    }

    /** (FUTURO) Lógica para borrar los días seleccionados. */
    fun onDeleteSelected() {
        val currentState = _uiState.value
        val fechasABorrar = currentState.fechasSeleccionadas
        if(fechasABorrar.isEmpty()) return

        // Guardar una copia de los días a borrar
        diasBorradosTemporalmente = currentState.dias.filter { it.fecha in fechasABorrar }

        // Actualizar la UI optimisticamente
        val diasQueQuedan = currentState.dias.filter { it.fecha !in fechasABorrar }
        _uiState.update {
            it.copy(
                dias = diasQueQuedan, // Mostrar la lista sin los días borrados
                fechasSeleccionadas = emptyList(), // Limpiar la selección
                // Mostrar el snackbar
                        showUndoDeleteSnackbar = true,
                undoMessage = "Se han borrado ${diasBorradosTemporalmente.size} días."
            )
        }

        // Lanzar corrutina con delay para el borrado definitivo
        deleteJob?.cancel() // Cancela el borrado
        deleteJob = viewModelScope.launch( Dispatchers.IO){
            delay(3000)

            // Si no se cancela, ejecutamos el borrado definitivo
            useCaseDeleteDays(fechasABorrar)
        }
    }
    /**
     * Cancela el borrado y restaura los días en la UI.
     */
    fun onUndoDelete() {
        // Cancelar el Job de borrado definitivo
        deleteJob?.cancel()

        // Restaurar los días en la UI
        val diasActuales = _uiState.value.dias.toMutableList()
        diasActuales.addAll(diasBorradosTemporalmente)
        // Volver a ordenar la lista por fecha para que no aparezcan al final
        diasActuales.sortBy { it.fecha.substring(0, 2).toInt() }

        _uiState.update {
            it.copy(
                dias = diasActuales,
                // Ocultamos el snackbar
                showUndoDeleteSnackbar = false
            )
        }
        // Limpiar la copia temporal
        diasBorradosTemporalmente = emptyList()
    }

    /**
     * Ocultar el snackbar después de que se haya mostrado
     */
    fun onSnackbarShown(){
        _uiState.update { it.copy(showUndoDeleteSnackbar = false, undoMessage = "") }
    }


    // =================================================================
    // LÓGICA INTERNA (Funciones Privadas)
    // =================================================================

    /**
     * Genera la lista completa de días para un mes, rellenando los días que faltan.
     */
    private fun generateFullMonthList(diasTrabajados: List<DiaEntity>): List<DiaEntity> {
        // Extraer la fecha del último mes registrado y el número de días
        val fechaDeReferencia = diasTrabajados.first().fecha
        // Comprobar si la fecha el valida, Si no, devolver una lista vacía
        val totalDiasDelMes = extractNumDiasMes(fechaDeReferencia) ?: return emptyList()
        val mesYAnio = fechaDeReferencia.substring(3) // "11/2025"
        // Mapa para los días trabajados
        val diasTrabajadosMap = diasTrabajados.associateBy { it.fecha.substring(0, 2).toInt() }

        // Crear la lista completa del mes
        return (1..totalDiasDelMes).map { diaDelMes ->
            diasTrabajadosMap[diaDelMes] ?: createFillerDay(diaDelMes, mesYAnio)
        }
    }

    /**
     * Crea una entidad `DiaEntity` de relleno para un día no trabajado.
     */
    private fun createFillerDay(diaDelMes: Int, mesYAnio: String): DiaEntity {

        val diaFormateado = String.format(Locale.ROOT, "%02d", diaDelMes)
        val fechaRelleno = "$diaFormateado/$mesYAnio"
        val dayOfWeekName = fechaRelleno.toDayOfWeekName()

        // El resto de campos usan sus valores por defecto (0, 0.0, "", false)
        return DiaEntity(fecha = fechaRelleno, diaSemana = dayOfWeekName)
    }

    /** Extraer el número de días del último mes registrado. Devuelve null si la fecha es inválida */
    private fun extractNumDiasMes(fechaStr: String): Int? {

        return try {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val date = sdf.parse(fechaStr)!!
            val calendar = Calendar.getInstance()
            calendar.time = date
            calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        } catch (_: Exception) {
            null // Devuelve null en caso de error
        }
    }

    /**
     * Actualiza el estado de la UI y lo persiste en DataStore.
     */
    private fun updateStateAndPersist(newState: DocumentState) {
        _uiState.value = newState
        viewModelScope.launch {
            // Suponiendo que tienes un userPreferencesRepository como en HomeViewModel
            userPreferencesRepository.saveDocumentState(newState)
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
    val dias: List<DiaEntity> = emptyList(),
    val hasData: Boolean = true,
    val numDiasMes: Int = 0,
    val zoomLevel: Float = 1.5f,
    val totales: TotalsState = TotalsState(),
    val fechasSeleccionadas: List<String> = emptyList(),
    val showUndoDeleteSnackbar: Boolean = false,
    val undoMessage: String = "",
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
    val totalExtras: Double = 0.0
)



