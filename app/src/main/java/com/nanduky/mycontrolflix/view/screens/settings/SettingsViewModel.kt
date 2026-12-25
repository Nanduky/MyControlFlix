package com.nanduky.mycontrolflix.view.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nanduky.mycontrolflix.data.datastore.UserPreferencesRepository
import com.nanduky.mycontrolflix.domain.model.BackupModel
import com.nanduky.mycontrolflix.domain.model.toBackupModel
import com.nanduky.mycontrolflix.domain.model.toJsonString
import com.nanduky.mycontrolflix.domain.usecase.UseCaseExportBackup
import com.nanduky.mycontrolflix.domain.usecase.UseCaseImportBackup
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
 * Fecha de revisión: 25/12/2026
 *
 * ViewModel para gestionar las preferencias de usuario en Ajustes.
 */

data class SettingsUiState(
    val userNameInput: String = "",
    val savedUserName: String = "",
    val showSavedConfirmation: Boolean = false,
    val pendingRestoreBackup: BackupModel? = null,
    val backupSuccessMessage: String? = null,
    val backupErrorMessage: String? = null,
)

@HiltViewModel
class SettingsViewModel
    @Inject
    constructor(
        private val userPreferencesRepository: UserPreferencesRepository,
        private val useCaseExportBackup: UseCaseExportBackup,
        private val useCaseImportBackup: UseCaseImportBackup,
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

        // --- EXPORTAR COPIA DE SEGURIDAD --- //
        suspend fun generateBackupJson(): String? =
            try {
                val jsonText = useCaseExportBackup()
                _uiState.update { it.copy(backupErrorMessage = null) }
                jsonText
            } catch (e: Exception) {
                _uiState.update { it.copy(backupErrorMessage = e.message ?: "Error al generar la copia") }
                null
            }

        fun onExportCompleted(success: Boolean) {
            _uiState.update {
                it.copy(
                    backupSuccessMessage = if (success) "Copia de seguridad guardada correctamente" else null,
                    backupErrorMessage = if (!success) "No se pudo guardar el archivo de copia" else null,
                )
            }
        }

        // --- IMPORTAR / RESTAURAR COPIA DE SEGURIDAD --- //
        fun onBackupFileSelected(jsonText: String) {
            runCatching {
                require(jsonText.isNotBlank()) { "El archivo seleccionado está vacío" }
                jsonText.toBackupModel()
            }.onSuccess { backupModel ->
                _uiState.update {
                    it.copy(
                        pendingRestoreBackup = backupModel,
                        backupErrorMessage = null,
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(
                        pendingRestoreBackup = null,
                        backupErrorMessage = "El archivo seleccionado no es una copia válida de MyControlFlix",
                    )
                }
            }
        }

        fun onDismissRestoreDialog() {
            _uiState.update { it.copy(pendingRestoreBackup = null) }
        }

        fun onConfirmRestoreBackup() {
            val backupToRestore = _uiState.value.pendingRestoreBackup ?: return
            viewModelScope.launch {
                runCatching {
                    useCaseImportBackup(backupToRestore.toJsonString())
                }.onSuccess { restoredModel ->
                    val count = restoredModel.dias.size
                    _uiState.update {
                        it.copy(
                            pendingRestoreBackup = null,
                            backupSuccessMessage = "Se han restaurado $count jornadas correctamente",
                            backupErrorMessage = null,
                        )
                    }
                }.onFailure { e ->
                    _uiState.update {
                        it.copy(
                            pendingRestoreBackup = null,
                            backupErrorMessage = e.message ?: "Error al restaurar la copia de seguridad",
                            backupSuccessMessage = null,
                        )
                    }
                }
            }
        }

        fun clearBackupMessages() {
            _uiState.update {
                it.copy(
                    backupSuccessMessage = null,
                    backupErrorMessage = null,
                )
            }
        }
    }
