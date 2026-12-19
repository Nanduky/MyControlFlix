package com.nanduky.mycontrolflix.view.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanduky.mycontrolflix.data.datastore.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: SettingsViewModel.kt
 * Fecha de creación: 19/12/2026 a las 0:35
 * Fecha de revisión: 19/12/2026
 *
 * ViewModel para gestionar las preferencias de usuario en Ajustes.
 */

data class SettingsUiState(
    val userNameInput: String = "",
    val savedUserName: String = "",
    val showSavedConfirmation: Boolean = false,
)

@HiltViewModel
class SettingsViewModel
    @Inject
    constructor(
        private val userPreferencesRepository: UserPreferencesRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(SettingsUiState())
        val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

        init {
            userPreferencesRepository.userName
                .onEach { storedName ->
                    _uiState.update { state ->
                        state.copy(
                            savedUserName = storedName,
                            userNameInput = state.userNameInput.ifEmpty { storedName },
                        )
                    }
                }.launchIn(viewModelScope)
        }

        fun onUserNameInputChange(newValue: String) {
            _uiState.update {
                it.copy(
                    userNameInput = newValue,
                    showSavedConfirmation = false,
                )
            }
        }

        fun onSaveUserName() {
            val cleanName = _uiState.value.userNameInput.trim()
            viewModelScope.launch {
                userPreferencesRepository.saveUserName(cleanName)
                _uiState.update {
                    it.copy(
                        userNameInput = cleanName,
                        savedUserName = cleanName,
                        showSavedConfirmation = true,
                    )
                }
            }
        }
    }
