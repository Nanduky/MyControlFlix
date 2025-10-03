package com.nanduky.mycontrolflix.view.screens.diets

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: SelectedDietsViewModel.kt
 * Fecha de creación: 28/09/2025 a las 20:11
 *
 * Revisado
 */

class SelectedDietsViewModel(
    savedStateHandle: SavedStateHandle,
    private val application: Application
) : ViewModel() {

    private val _uiState = MutableStateFlow(SelectedDietsUiState())
    var uiState: StateFlow<SelectedDietsUiState> = _uiState

    // Propiedades para guardar los parámetros de navegación
    private val adrSelected: String? = savedStateHandle.get<String>("adr")
    private val enumDietaDetalle: EnumDietaDetalle?


    // Bloque init para iniciar la carga de datos
    init {

        val tipoDietaString = savedStateHandle.get<String>("tipoDietaSelected")
        enumDietaDetalle = tipoDietaString?.let { stringValue ->
            try {
                EnumDietaDetalle.valueOf(stringValue)
            } catch (e: IllegalArgumentException) {
                null
            }

        }

        if (enumDietaDetalle != null && adrSelected != null) {
            _uiState.update { it.copy(isLoading = true) }
            //...
            loadAvailableDiets()
        } else {
            var errorMessage = "Error: Faltan datos de navegación o son invalidos."

            if (enumDietaDetalle == null) errorMessage += " Problema con el tipo de dieta"
            if (adrSelected == null) errorMessage += " Problema con el ADR"

            _uiState.update {
                it.copy(
                    error = errorMessage,
                    isLoading = false
                )
            }
        }
    }


    // Función ...
    fun loadAvailableDiets() {

        // Marcador de posición de la dieta:
        val placeholderDiets = listOf(
            application.getString(R.string.diet_nacional),
            application.getString(R.string.diet_place),
            application.getString(R.string.diet_adr),
            application.getString(R.string.diet_tir),
            application.getString(R.string.diet_italia),
            application.getString(R.string.diet_alemania),
            application.getString(R.string.delete_diet)
        )

        val finalDiets = if (enumDietaDetalle == EnumDietaDetalle.COMIDA) {
            placeholderDiets
        } else {
            placeholderDiets.filter { it != application.getString(R.string.diet_place) }
        }

        _uiState.update {
            it.copy(
                dietsList = finalDiets,
                isLoading = false,
                error = null // Limpia errores previos si la carga fue exitosa
            )
        }
    }


    fun onDietItemSelect(item: String) {
        _uiState.update {
            it.copy(selectedItem = item)
        }
    }

}

data class SelectedDietsUiState(
    val dietsList: List<String> = emptyList(),
    val selectedItem: String? = null,
    val error: String? = null,
    val isLoading: Boolean = false
)


