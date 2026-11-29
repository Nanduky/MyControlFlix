package com.nanduky.mycontrolflix.view.screens.archive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: ArchiveViewModel.kt
 * Fecha de creación: 29/11/2026 a las 20:19
 *
 */
data class ArchiveUiState(
    val isLoading: Boolean = true,
    val aniosDisponibles: List<Int> = emptyList(),
)

@HiltViewModel
class ArchiveViewModel
    @Inject
    constructor(
        homeRepository: HomeRepository,
    ) : ViewModel() {
        val uiState: StateFlow<ArchiveUiState> =
            homeRepository
                .getAniosConDiasGuardados()
                .map { anios ->
                    ArchiveUiState(
                        isLoading = false,
                        aniosDisponibles = anios,
                    )
                }.stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5_000),
                    initialValue = ArchiveUiState(),
                )
    }
