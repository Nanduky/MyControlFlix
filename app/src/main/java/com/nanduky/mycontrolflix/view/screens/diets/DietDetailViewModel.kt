package com.nanduky.mycontrolflix.view.screens.diets

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.nanduky.mycontrolflix.data.datasource.DataSourceDietLocal
import com.nanduky.mycontrolflix.data.datasource.DataSourceDietLocalImp
import com.nanduky.mycontrolflix.data.repository.DietasRepositoryImp
import com.nanduky.mycontrolflix.domain.model.DietasPorAnio
import com.nanduky.mycontrolflix.domain.repository.DietasRepository
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetDietaPorAnio
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetDietaPorAnioImpl
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietDetailViewModel.kt
 * Fecha de creación: 26/09/2025 a las 18:05
 *
 */


// 2. Crea el ViewModel
class DietDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val useCaseGetDietaPorAnio: UseCaseGetDietaPorAnio
) : ViewModel() {
    // 3. Crea el StateFlow para la UI
    private val _uiState = MutableStateFlow(DietDetailUiState())
    var uiState: StateFlow<DietDetailUiState> = _uiState

    // 4. Bloque init para iniciar la carga de datos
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

    // 5. Función para cargar detalles de dietas
    private fun cargarDetallesDietas(anio: Int) {
        viewModelScope.launch {
            // Actualizar el estado a "cargado"
            _uiState.update { currentState ->
                currentState.copy(isLoading = true, error = null)// Limpiar errores previos
            }
            try {

                val dietaDelAnio = useCaseGetDietaPorAnio(anio)
                //val todasLasDietas = getPreciosDietas()
                //val dietaDelAnio = todasLasDietas.find { it.anio == anio }
                //   ?: todasLasDietas.lastOrNull() // Mantenemos tu lógica de fallback

                _uiState.update { currentState ->
                    currentState.copy(dietaAnual = dietaDelAnio, isLoading = false)
                }
                if (dietaDelAnio == null && _uiState.value.error == null) { // Adicional: si ni siquiera el fallback funcionó
                    _uiState.update { currentState ->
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


// 1. Define tu UiState
data class DietDetailUiState(
    val dietaAnual: DietasPorAnio? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val anioSeleccionado: Int? = null // Para poder mostrar el año si lo necesitas en la UI
)


// Crear el Factory para la inyección de dependencias para el viewModel
class DietDetailViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        if (modelClass.isAssignableFrom(DietDetailViewModel::class.java)) {
            val savedStateHandle = extras.createSavedStateHandle()
            // Crea la DataSource (fuente de datos)
            val localDataSource: DataSourceDietLocal = DataSourceDietLocalImp()
            // Crear DietasRepositoryImp, pasándole la DataSource
            val dietasRepository: DietasRepository = DietasRepositoryImp(localDataSource)
            // Crear el UseCase, pasándole el repositorio
            val getDietasPorAnioUseCase = UseCaseGetDietaPorAnioImpl(dietasRepository)
            // Crea el ViewModel
            return DietDetailViewModel(savedStateHandle, getDietasPorAnioUseCase) as T

        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

