package com.nanduky.mycontrolflix.view.screens.documents

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanduky.mycontrolflix.data.local.model.DiaEntity
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetLastMonthData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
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
    private val useCaseGetLastMonthData: UseCaseGetLastMonthData
) : ViewModel() {
    private val _uiState = MutableStateFlow(DocumentState())
    val uiState: StateFlow<DocumentState> = _uiState

    init {
        // Llamamos a la función que simula la carga
        loadLastMonthData()
    }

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
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            dias = listaDeDias,
                            isError = false,
                            hasData = listaDeDias.isNotEmpty(),
                        )

                    } else {
                        // Si hay problema con la carga de la DDBB, se muestra un mensaje de error
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isError = false,
                            hasData = false,
                        )
                    }
                }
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
 */
data class DocumentState(
    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val dias: List<DiaEntity> = emptyList(),
    val hasData: Boolean = true,
)