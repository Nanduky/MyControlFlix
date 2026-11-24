package com.nanduky.mycontrolflix.view.screens.diets

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.nanduky.mycontrolflix.domain.model.Diet
import com.nanduky.mycontrolflix.domain.model.EnumDietaGeneral
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetDietsByYear
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations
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
 * Fecha de revisión: 24/11/2026
 */

// Crea el ViewModel
@HiltViewModel
class DietDetailViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        private val useCaseGetDietsByYear: UseCaseGetDietsByYear,
    ) : ViewModel() {
        // Crea el StateFlow para la UI
        private val _uiState = MutableStateFlow(DietDetailUiState())
        val uiState: StateFlow<DietDetailUiState> = _uiState

        // Bloque init para iniciar la carga de datos
        init {
            val yearArgument = savedStateHandle.toRoute<NavigationDestinations.Diets>().anio
            loadDietDetails(yearArgument)
        }

        // Función para cargar detalles de dietas
        private fun loadDietDetails(year: Int) {
            useCaseGetDietsByYear(year)
                .onEach { diets ->
                    // Transformamos la lista plana de Diet en una lista agrupada para la UI
                    val groupedDiets = groupDietsForUi(diets)
                    _uiState.update {
                        it.copy(
                            dietGroups = groupedDiets,
                            isLoading = false,
                            year = year,
                        )
                    }
                }.catch { e ->
                    _uiState.update {
                        it.copy(
                            error = e.message ?: "Error desconocido.",
                            isLoading = false,
                        )
                    }
                }.launchIn(viewModelScope)
        }

        // Esta función hace la magia: agrupa las dietas por ámbito (PLAZA, NACIONAL, etc.)
        private fun groupDietsForUi(diets: List<Diet>): List<DietGroupUiModel> {
            // Definir el orden del ambito
            val customGroupOrder = EnumDietaGeneral.entries.map { it.name }

            return diets
                .groupBy { it.ambito } // Agrupa la lista por el campo "ambito"
                .map { (ambito, dietasList) ->
                    // Ordena para consistencia
                    val sortedItems = dietasList.sortedBy { it.ordenEnGrupo }
                    // Regla de negocio, Si NO es Plaza, debe mostrar total
                    val showTotal = !ambito.equals(EnumDietaGeneral.PLAZA.name, ignoreCase = true)
                    val total = if (showTotal) sortedItems.sumOf { it.precio } else 0.0
                    DietGroupUiModel(
                        groupName = ambito,
                        dietItems = sortedItems,
                        showTotal = showTotal,
                        total = total,
                    )
                }.sortedWith(compareBy { customGroupOrder.indexOf(it.groupName) }) // Orden personalizado
        }
    }

// --- NUEVOS MODELOS DE DATOS PARA LA UI (reemplazan a DietasDelAnio) ---

// Representa un grupo, ej: "NACIONAL"
data class DietGroupUiModel(
    val groupName: String,
    // La lista de dietas de ese grupo
    val dietItems: List<Diet>,
    // Comprobar si muestra el total
    val showTotal: Boolean = false,
    // Valor calculado
    val total: Double = 0.0,
)

// Define tu UiState
data class DietDetailUiState(
    val dietGroups: List<DietGroupUiModel> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    // Para poder mostrar el año si lo necesitas en la UI
    val year: Int? = null,
)
