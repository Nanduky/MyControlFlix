package com.nanduky.mycontrolflix.view.screens.diets

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanduky.mycontrolflix.data.local.model.DietEntity
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetDietsByYear
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietDetailViewModel.kt
 * Fecha de creación: 26/09/2025 a las 18:05
 *
 * Revisado
 */


// Crea el ViewModel
@HiltViewModel
class DietDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val useCaseGetDietsByYear: UseCaseGetDietsByYear
) : ViewModel() {
    // Crea el StateFlow para la UI
    private val _uiState = MutableStateFlow(DietDetailUiState())
    val uiState: StateFlow<DietDetailUiState> = _uiState

    // Bloque init para iniciar la carga de datos
    init {
        val yearArgument = savedStateHandle.get<Int>("anio")
        if (yearArgument != null) {
            loadDietDetails(yearArgument)
        } else {
            // Manejar el caso de que 'anio' no venga en los argumentos
            _uiState.update { currentState ->
                currentState.copy(
                    error = "Error: Año no proporcionado a la pantalla de detalle.",
                    isLoading = false
                )
            }
        }
    }

    // Función para cargar detalles de dietas
    private fun loadDietDetails(year: Int) {
        useCaseGetDietsByYear(year)
            .onEach { dietEntities ->
                // Transformamos la lista plana de DietEntity en una lista agrupada para la UI
                val groupedDiets = groupDietsForUi(dietEntities)
                _uiState.update {
                    it.copy(
                        dietGroups = groupedDiets,
                        isLoading = false,
                        year = year
                    )
                }
            }
            .catch { e ->
                _uiState.update {
                    it.copy(
                        error = e.message ?: "Error desconocido.",
                        isLoading = false
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    // Esta función hace la magia: agrupa las dietas por ámbito (PLAZA, NACIONAL, etc.)
    private fun groupDietsForUi(diets: List<DietEntity>): List<DietGroupUiModel> {
        // Definir el orden del ambito
        val customGroupOrder = listOf(
            "PLAZA", "NACIONAL", "ADR", "TIR", "ITALIANA", "ALEMANA"
        )

        return diets
            .groupBy { it.ambito } // Agrupa la lista por el campo "ambito"
            .map { (ambito, dietasList) ->
                DietGroupUiModel(
                    groupName = ambito,
                    dietItems = dietasList.sortedBy { it.ordenEnGrupo } // Ordena para consistencia
                )
            }.sortedWith(compareBy { customGroupOrder.indexOf(it.groupName) }) // Orden personalizado
    }
}


// --- NUEVOS MODELOS DE DATOS PARA LA UI (reemplazan a DietasDelAnio) ---

// Representa un grupo, ej: "NACIONAL"
data class DietGroupUiModel(
    val groupName: String,
    val dietItems: List<DietEntity> // La lista de dietas de ese grupo
)


// Define tu UiState
data class DietDetailUiState(
    val dietGroups: List<DietGroupUiModel> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val year: Int? = null, // Para poder mostrar el año si lo necesitas en la UI
)

/*


// Crea el ViewModel
@HiltViewModel
class DietDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val useCaseGetDietaPorAnio: UseCaseGetDietaPorAnio
) : ViewModel() {
    // Crea el StateFlow para la UI
    private val _uiState = MutableStateFlow(DietDetailUiState())
    val uiState: StateFlow<DietDetailUiState> = _uiState

    // Bloque init para iniciar la carga de datos
    init {
        val anioArgumento = savedStateHandle.get<Int>("anio")

        if (anioArgumento != null) {
            _uiState.update { currentState ->
                currentState.copy(anioSeleccionado = anioArgumento)
            }
            cargarDetallesDietas(anioArgumento)
        } else {
            // Manejar el caso de que 'anio' no venga en los argumentos
            _uiState.update { currentState ->
                currentState.copy(
                    error = "Error: Año no proporcionado a la pantalla de detalle.",
                    isLoading = false
                )
            }
        }
    }

    // Función para cargar detalles de dietas
    private fun cargarDetallesDietas(anio: Int) {
        viewModelScope.launch {
            // Actualizar el estado a "cargado"
            _uiState.update { currentState ->
                currentState.copy(isLoading = true, error = null)// Limpiar errores previos
            }
            try {
                val dietaDelAnio = useCaseGetDietaPorAnio(anio)

                _uiState.update { currentState ->
                    if (dietaDelAnio != null) {
                        currentState.copy(dietaAnual = dietaDelAnio, isLoading = false)
                    } else {
                        currentState.copy(
                            error = "Error: No se encontraron datos para el año $anio",
                            isLoading = false
                        )
                    }
                }

            } catch (e: Exception) {
                if (e is CancellationException) {
                    throw e
                }
                // Manejar cualquier error durante la carga
                _uiState.update { currentState ->
                    currentState.copy(
                        error = e.message ?: "Error desconocido al cargar detalles.",
                        isLoading = false
                    )
                }
            }
        }
    }
}


// Define tu UiState
data class DietDetailUiState(
    val dietaAnual: DietasDelAnio? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val anioSeleccionado: Int? = null // Para poder mostrar el año si lo necesitas en la UI
)




 */