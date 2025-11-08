package com.nanduky.mycontrolflix.view.screens.diets


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetAniosDisponibles
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietsAniosViewModel
 * Fecha de creación: 24/09/2025 a las 17:42
 *
 * ViewModel para la pantalla de selección de años de dietas.
 *
 * Revisado
 */

@HiltViewModel
class DietsAniosViewModel @Inject constructor(
    /*private val*/ useCaseGetAniosDisponibles: UseCaseGetAniosDisponibles
) : ViewModel() {

    val uiState: StateFlow<DietsAniosUiState> = useCaseGetAniosDisponibles()
        .map { anios ->
            DietsAniosUiState(newListAnios = anios, isLoading = false)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DietsAniosUiState(isLoading = true)
        )

}

data class DietsAniosUiState(
    val newListAnios: List<Int> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

/*
    private val _uiState = MutableStateFlow(DietsAniosUiState())
    val uiState: StateFlow<DietsAniosUiState> = _uiState

    // Llama a cargar los datos cuando el ViewModel es creado
    init {
        cargarListaDeAnios()
    }

    private fun cargarListaDeAnios() {
        viewModelScope.launch {
            // 1. Indicar que estamos cargando (opcional pero bueno para UI)
            _uiState.update { currentState ->
                currentState.copy(isLoading = true)
            }
            try {
                // 2. Obtener los datos (esta es la llamada clave)
                val aniosDesdeFuenteDeDatos = useCaseGetAniosDisponibles()

                // 3. Actualizar el estado con los datos cargados y poner isLoading a false
                _uiState.update { currentState ->
                    currentState.copy(
                        newListAnios = aniosDesdeFuenteDeDatos,
                        isLoading = false,
                        error = null // Limpiar errores previos si la carga fue exitosa
                    )
                }
            } catch (e: Exception) {
                // 4. Si falla, actualizar el estado con el error y poner isLoading a false
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        error = e.message ?: "Error al cargar los años"
                    )
                }
            }
        }
    }

    */