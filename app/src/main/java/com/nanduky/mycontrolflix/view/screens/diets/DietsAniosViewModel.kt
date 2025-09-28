package com.nanduky.mycontrolflix.view.screens.diets


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nanduky.mycontrolflix.data.datasource.DataSourceDietLocal
import com.nanduky.mycontrolflix.data.datasource.DataSourceDietLocalImp
import com.nanduky.mycontrolflix.data.repository.DietRepositoryImpl
import com.nanduky.mycontrolflix.domain.repository.DietsRepository
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetAniosDisponibles
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetAniosDisponiblesImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietsAniosViewModel
 * Fecha de creación: 24/09/2025 a las 17:42
 *
 * ViewModel para las dietas
 *
 * Revisado
 */

class DietsAniosViewModel(
    private val useCaseGetAniosDisponibles: UseCaseGetAniosDisponibles
) : ViewModel() {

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
}

data class DietsAniosUiState(
    val newListAnios: List<Int> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

// Crear el Factory para la inyección de dependencias para el viewModel
class DietsAniosViewModelFactory : ViewModelProvider.Factory {
    // Creamos las dependencias aquí manualmente por ahora.
    private val localDataSource : DataSourceDietLocal = DataSourceDietLocalImp()
    private val dietsRepository : DietsRepository = DietRepositoryImpl(localDataSource)
    private val useCaseGetAniosDisponibles: UseCaseGetAniosDisponibles =
        UseCaseGetAniosDisponiblesImpl(dietsRepository)

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DietsAniosViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DietsAniosViewModel(useCaseGetAniosDisponibles) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

