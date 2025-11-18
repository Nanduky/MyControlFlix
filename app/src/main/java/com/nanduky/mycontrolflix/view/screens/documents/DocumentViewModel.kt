package com.nanduky.mycontrolflix.view.screens.documents


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanduky.mycontrolflix.data.datastore.UserPreferencesRepository
import com.nanduky.mycontrolflix.data.local.model.DiaEntity
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetLastMonthData
import com.nanduky.mycontrolflix.utils.toDayOfWeekName
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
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
    private val _uiState = MutableStateFlow(DocumentState())
    val uiState: StateFlow<DocumentState> = _uiState

    init {
        // Llamamos a la función que simula la carga

        userPreferencesRepository.documentState
            .onEach { savedState ->
                _uiState.value = _uiState.value.copy(zoomLevel = savedState.zoomLevel)
            }
            .launchIn(viewModelScope)
        loadLastMonthData()
    }

    /** Carga los datos del último mes registrado. */
    private fun loadLastMonthData() {
        viewModelScope.launch {
            // Ponemos el estado de carga a 'true'
            _uiState.value = _uiState.value.copy(isLoading = true, isError = false)

            useCaseGetLastMonthData()

                // En caso de error, se muestra un mensaje de error
                .catch { _uiState.value = DocumentState(isError = true) }

                // .collect se ejecuta cada vez que el UseCase emite un valor.
                .collect { listaDeDias ->
                    if (listaDeDias != null) {

                        // Si la lista que devuelve el UseCase está vacía, significa que la BBDD
                        // está vacía.
                        if (listaDeDias.isEmpty()) {
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                hasData = false,
                            )
                            return@collect
                        }

                        // Extraer la fecha del último mes registrado y el número de días
                        val fechaDeReferencia = listaDeDias[0].fecha
                        val totalDiasDelMes = extractNumDiasMes(fechaDeReferencia)
                        val mesYAnio = fechaDeReferencia.substring(3) // "11/2025"


                        // Mapa para los días trabajados
                        val diasTrabajadosMap = mutableMapOf<Int, DiaEntity>()
                        listaDeDias.forEach { diaEntityActual ->
                            // Extraer el dia que si existe en le BBDD
                            val numeroDelDia = diaEntityActual.fecha.substring(0, 2).toInt()
                            diasTrabajadosMap[numeroDelDia] = diaEntityActual
                        }

                        // Crear la lista completa del mes
                        val listaCompletaDelMes = mutableListOf<DiaEntity>()
                        for (diaDelMes in 1..totalDiasDelMes) {
                            val diaComoEntidad = diasTrabajadosMap[diaDelMes]
                            if (diaComoEntidad != null) {
                                // Si el día existe en el mapa, lo añadimos
                                listaCompletaDelMes.add(diaComoEntidad)
                            } else {
                                // Si no existe, creamos uno de relleno CON LA FECHA CORRECTA
                                val diaFormateado =
                                    String.format(Locale.ROOT, "%02d", diaDelMes) // "7" -> "07"
                                val fechaRelleno = "$diaFormateado/$mesYAnio"

                                // Obtener el nombre del día de la semana
                                val dayOfWeekName = fechaRelleno.toDayOfWeekName()

                                // Añadir el día de relleno a la lista
                                listaCompletaDelMes.add(
                                    DiaEntity(
                                        fecha = fechaRelleno,
                                        diaSemana = dayOfWeekName,
                                        esAdr = false,
                                        horaInicio = "",
                                        horaFinal = "",
                                        totalMinutos = 0,
                                        desayuno = 0.0,
                                        comida = 0.0,
                                        cena = 0.0,
                                        dormir = 0.0,
                                        totalDietas = 0.0,
                                        extras = 0.0,
                                    )
                                )
                            }
                        }
                        // Actualizamos el estado de la UI
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            dias = listaCompletaDelMes,
                            isError = false,
                            hasData = true,
                            numDiasMes = totalDiasDelMes
                        )

                    } else {
                        // El UseCase devolvió null, lo que indica un posible error al leer la BBDD.
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isError = true, // Si me interesa mostrar el mensaje de error
                            hasData = false,
                        )
                    }
                }
        }
    }

    /** Extraer el número de días del último mes registrado. */
    private fun extractNumDiasMes(fechaStr: String): Int {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val date = sdf.parse(fechaStr)!!

        val calendar = Calendar.getInstance()
        calendar.time = date

        return calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    /**
     * Actualiza el nivel de zoom de la pantalla.     *
     * @param newZoomLevel El nuevo nivel de zoom.
     */
    fun onZoomChanged(newZoomLevel: Float) {
        // Actualizamos el estado de la UI y lo persistimos en DataStore
        updateStateAndPersist(_uiState.value.copy(zoomLevel = newZoomLevel))
    }

    /**
     * Actualiza el estado de la UI y lo persiste en DataStore.
     * @param newState El nuevo estado de la UI.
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
    val zoomLevel: Float = 1.5f
)