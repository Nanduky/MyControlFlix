package com.nanduky.mycontrolflix.view.screens.diets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetAniosDisponibles
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietsAniosViewModel
 * Fecha de creación: 24/09/2025 a las 17:42
 * Fecha de revisión: 23/11/2026
 * ViewModel para la pantalla de selección de años de dietas.
 *
 */

@HiltViewModel
class DietsAniosViewModel
    @Inject
    constructor(
        useCaseGetAniosDisponibles: UseCaseGetAniosDisponibles,
    ) : ViewModel() {
        val uiState: StateFlow<DietsAniosUiState> =
            useCaseGetAniosDisponibles()
                .map { anios ->
                    DietsAniosUiState(newListAnios = anios, isLoading = false)
                }.catch { e ->
                    emit(DietsAniosUiState(isLoading = false, error = e.message))
                }.stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000),
                    initialValue = DietsAniosUiState(isLoading = true),
                )
    }

data class DietsAniosUiState(
    val newListAnios: List<Int> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
)
