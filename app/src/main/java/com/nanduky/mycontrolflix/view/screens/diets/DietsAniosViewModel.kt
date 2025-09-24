package com.nanduky.mycontrolflix.view.screens.diets

import android.util.Log.i
import androidx.lifecycle.ViewModel
import androidx.room.util.copy
import com.nanduky.mycontrolflix.domain.model.DietasPorAnio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietsAniosViewModel
 * Fecha de creación: 24/09/2025 a las 17:42
 */

class DietsAniosViewModel: ViewModel()  {

 private val _uiState = MutableStateFlow(DietsAniosViewModel())
  val uiState: StateFlow<DietsAniosViewModel> = _uiState

 fun onAnioSelected(listAnios: List<DietsAniosViewModel>) {
//   _uiState.update {it ->
//       it.copy(newListDietsAnio = listAnios)
   }
 }



data class DietsAniosUiState(
 val newListDietsAnio: List<DietasPorAnio> = emptyList()
)