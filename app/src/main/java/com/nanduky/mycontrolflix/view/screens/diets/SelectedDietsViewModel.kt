package com.nanduky.mycontrolflix.view.screens.diets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetAniosDisponibles
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: SelectedDietsViewModel.kt
 * Fecha de creación: 28/09/2025 a las 20:11
 *
 */



@HiltViewModel
class SelectedDietsViewModel @Inject constructor(
    private val useCaseGetAniosDisponibles: UseCaseGetAniosDisponibles
) :
    ViewModel() {

    private val _uiState = MutableStateFlow(SelectedDietsUiState())
    val uiState: StateFlow<SelectedDietsUiState> = _uiState.asStateFlow()

    // Bloque init para iniciar la carga de datos
    init {
        loadAvailableYears()
    }

    /**
     * Carga la lista de años disponibles desde el repositorio.
     * Utiliza el patrón .onEach/.catch para manejar el Flow.
     */
    private fun loadAvailableYears() {
        useCaseGetAniosDisponibles()
            .onEach { anios ->
                // onEach se ejecuta cada vez que el Flow emite nuevos datos.
                _uiState.update {
                    it.copy(
                        // Mapeamos la lista de Int a una lista de String para la UI.
                        yearsList = anios.map { anio -> anio.toString() },
                        isLoading = false
                    )
                }
            }
            .catch { throwable ->
                // catch se ejecuta si ocurre un error en el Flow.
                _uiState.update {
                    it.copy(
                        error = "Error al cargar los años: ${throwable.message}",
                        isLoading = false
                    )
                }
            }
            // launchIn inicia la recolección del Flow en el viewModelScope.
            .launchIn(viewModelScope)
    }

    // La UI llamará a esta función para decirnos qué año se ha seleccionado.
    fun onYearSelected(year: String) {
        _uiState.update { currentState ->
            // Actualizamos el estado, cambiando solo la propiedad 'selectedYear'.
            currentState.copy(selectedYear = year)
        }
    }

}

data class SelectedDietsUiState(
    val yearsList: List<String> = emptyList(),
    val error: String? = null,
    val isLoading: Boolean = true,
    val selectedYear: String? = null,
)

/*
// Propiedades para guardar los parámetros de navegación
private val adrSelected: String? = savedStateHandle.get<String>(SelectedDiets.KEY_ADR)
private val enumDietaDetalle: EnumDietaDetalle? =
    savedStateHandle.get<EnumDietaDetalle>(SelectedDiets.KEY_TIPO_DIETA)


private fun loadInitialData() {
    if (enumDietaDetalle != null && adrSelected != null) {
        loadAvailableDiets()
    } else {
        handleInvalidArguments()
    }
}



// Función ...
fun loadAvailableDiets() {
    _uiState.update { it.copy(isLoading = true) }

    // Marcador de posición de la dieta:
    val finalDiets = dietsRepository.getAvailableDietNames(enumDietaDetalle!!)

    _uiState.update {
        it.copy(
            dietsList = finalDiets,
            isLoading = false,
            error = null // Limpia errores previos si la carga fue exitosa
        )
    }
}



private fun handleInvalidArguments() {
    val errorMessage = buildString {
        append(application.getString(R.string.selected_diets_viewmodel_error_invalid_data))
        if (enumDietaDetalle == null) {
            append(" ${application.getString(R.string.selected_diets_viewmodel_error_diet_type)}")
        }
        if (adrSelected == null) {
            append(" ${application.getString(R.string.selected_diets_viewmodel_error_adr)}")
        }
    }
    _uiState.update { it.copy(error = errorMessage, isLoading = false) }
}

fun onDietItemSelect(item: String) {
    _uiState.update {
        it.copy(selectedItem = item)
    }
}
}
*/

