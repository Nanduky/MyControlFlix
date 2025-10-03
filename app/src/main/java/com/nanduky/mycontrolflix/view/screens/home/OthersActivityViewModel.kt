package com.nanduky.mycontrolflix.view.screens.home

import androidx.lifecycle.ViewModel
import com.nanduky.mycontrolflix.domain.model.EnumOthersActivityOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: OthersActivityViewModel.kt
 * Fecha de creación: 02/10/2025 a las 22:27
 *
 * Revisado
 */


data class OthersActivityUiState(
    val selectedItem: EnumOthersActivityOptions? = null
)


class OthersActivityViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(OthersActivityUiState())
    val uiState: StateFlow<OthersActivityUiState> = _uiState.asStateFlow()

    fun onItemSelectedChange(selectedItem: EnumOthersActivityOptions) {
        _uiState.update { currentState ->
            currentState.copy(
                selectedItem = selectedItem
            )
        }
    }
}


