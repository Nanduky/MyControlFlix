package com.nanduky.mycontrolflix.view.screens.diets

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.view.core.navigation.RutasDeNavigation.SelectedDiets
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: SelectedDietsViewModel.kt
 * Fecha de creación: 28/09/2025 a las 20:11
 *
 */
/**
 * ViewModel para la pantalla [SelectedDietScreen].
 *
 * Gestiona la lógica para cargar y mostrar una lista de dietas basadas
 * en los parámetros de navegación recibidos.
 *
 * @param savedStateHandle Usado para acceder a los argumentos de navegación.
 * @param application Necesario para acceder a los recursos de strings de Android.
 */

class SelectedDietsViewModel(
    savedStateHandle: SavedStateHandle,
    private val application: Application
) : ViewModel() {

    private val _uiState = MutableStateFlow(SelectedDietsUiState())
    var uiState: StateFlow<SelectedDietsUiState> = _uiState.asStateFlow()

    // Propiedades para guardar los parámetros de navegación
    private val adrSelected: String? = savedStateHandle.get<String>(SelectedDiets.KEY_ADR)
    private val enumDietaDetalle: EnumDietaDetalle? = savedStateHandle.get<EnumDietaDetalle>(SelectedDiets.KEY_TIPO_DIETA)


    // Bloque init para iniciar la carga de datos
    init {

        if (enumDietaDetalle != null && adrSelected != null) {
            _uiState.update { it.copy(isLoading = true) }
            //...
            loadAvailableDiets()
        } else {
            var errorMessageBuilder = StringBuilder(application.getString(R.string.selected_diets_viewmodel_error_invalid_data))

            if (enumDietaDetalle == null) errorMessageBuilder.append(application.getString(R.string.selected_diets_viewmodel_error_diet_type))
            if (adrSelected == null) errorMessageBuilder.append(application.getString(R.string.selected_diets_viewmodel_error_adr))

            _uiState.update {
                it.copy(
                    error = errorMessageBuilder.toString(),
                    isLoading = false
                )
            }
        }
    }


    /**
     * Prepara la lista de dietas. Excluye la dieta "Plaza" si no es una COMIDA.
     */
    // Función ...
    fun loadAvailableDiets() {

        // Marcador de posición de la dieta:
        val placeholderDiets = listOf(
            application.getString(R.string.selected_diets_viewmodel_diet_nacional),
            application.getString(R.string.selected_diets_viewmodel_diet_place),
            application.getString(R.string.selected_diets_viewmodel_diet_adr),
            application.getString(R.string.selected_diets_viewmodel_diet_tir),
            application.getString(R.string.selected_diets_viewmodel_diet_italia),
            application.getString(R.string.selected_diets_viewmodel_diet_alemania),
            application.getString(R.string.selected_diets_viewmodel_delete_diet)
        )

        val finalDiets = if (enumDietaDetalle == EnumDietaDetalle.COMIDA) {
            placeholderDiets
        } else {
            placeholderDiets.filter { it != application.getString(R.string.selected_diets_viewmodel_diet_place) }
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

/**
 * Representa el estado de la UI para [SelectedDietScreen].
 *
 * @property dietsList La lista de dietas a mostrar.
 * @property selectedItem La dieta seleccionada por el usuario.
 * @property error Mensaje de error, o null si no hay ninguno.
 * @property isLoading Indica si hay una operación de carga en progreso.
 */
data class SelectedDietsUiState(
    val dietsList: List<String> = emptyList(),
    val selectedItem: String? = null,
    val error: String? = null,
    val isLoading: Boolean = false
)


