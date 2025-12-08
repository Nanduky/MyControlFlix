package com.nanduky.mycontrolflix.view.screens.documents


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanduky.mycontrolflix.data.datastore.UserPreferencesRepository
import com.nanduky.mycontrolflix.data.local.model.DiaEntity
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetLastMonthData
import com.nanduky.mycontrolflix.utils.toDayOfWeekName
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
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
    private val userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    // --- ESTADO ---
    private val _uiState = MutableStateFlow(DocumentState())
    val uiState: StateFlow<DocumentState> = _uiState.asStateFlow()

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
                        val listaCompleta = generateFullMonthList(diasFromDb)
                        // Si el proceso de rellenar el mes falla, lo tratamos como error
                        if (listaCompleta.isEmpty()) {
                            _uiState.value.copy(
                                isLoading = false,
                                isError = true, // Error en la generación de la lista
                                hasData = false,
                                zoomLevel = savedZoom
                            )
                        } else {

                            // Guardar los totales
                            val totalesCalculados = TotalsState(
                                totalHoras = listaCompleta.sumOf { it.totalMinutos.toLong() },
                                totalDiasAdr = listaCompleta.count { it.esAdr },
                                totalDesayuno = listaCompleta.sumOf { it.desayuno },
                                totalComida = listaCompleta.sumOf { it.comida },
                                totalCena = listaCompleta.sumOf { it.cena },
                                totalDormir = listaCompleta.sumOf { it.dormir },
                                totalDietas = listaCompleta.sumOf { it.totalDietas },
                                totalExtras = listaCompleta.sumOf { it.extras }
                            )

                            _uiState.value.copy(
                                isLoading = false,
                                isError = false,
                                hasData = true,
                                dias = listaCompleta,
                                numDiasMes = listaCompleta.size,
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

//    // --- Funciones auxiliares para gestionar el estado ---
//    private fun setLoadingState() { // <-- Value of parameter 'isLoading' is always 'true'
//        _uiState.value = _uiState.value.copy(isLoading = true)
//    }
//
//    private fun handleErrorState() {
//        _uiState.value = _uiState.value.copy(isLoading = false, isError = true, hasData = false)
//    }
//
//    private fun setNoDataState() {
//        _uiState.value = _uiState.value.copy(isLoading = false, isError = false, hasData = false)
//    }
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
    val totales: TotalsState = TotalsState()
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