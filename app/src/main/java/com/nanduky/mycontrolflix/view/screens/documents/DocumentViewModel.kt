package com.nanduky.mycontrolflix.view.screens.documents

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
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
 */

@HiltViewModel
class DocumentViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(DocumentState(isLoading = true))
    val uiState: StateFlow<DocumentState> = _uiState

    init {
        // Llamamos a la función que simula la carga
        loadFakeData()
    }

    private fun loadFakeData() {
        viewModelScope.launch {
            // 1. Mostramos el indicador (ya está en true por defecto)

            // 2. Esperamos 2 segundos para simular una carga de red o base de datos
            delay(2000)

            // 3. Ocultamos el indicador
            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }
}

data class DocumentState(
    val isLoading: Boolean = false,
)