package com.nanduky.mycontrolflix.view.screens.diets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.nanduky.mycontrolflix.data.datasource.DataSourceDietLocalImpl
import com.nanduky.mycontrolflix.data.repository.DietRepositoryImpl


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: SelectedDietsViewModelFactory.kt
 * Fecha de creación: 29/09/2025 a las 20:55
 *
 */


// Crear el Factory para inyectar dependencias al viewModel de SelectedDiets
class SelectedDietsViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        if (modelClass.isAssignableFrom(SelectedDietsViewModel::class.java)) {
            val application = extras[APPLICATION_KEY]
                ?: throw java.lang.IllegalArgumentException("Application not found in CreationExtras")
            val savedStateHandle = extras.createSavedStateHandle()

            val localDataSource = DataSourceDietLocalImpl(application)
            val dietsRepository = DietRepositoryImpl(localDataSource)


            return SelectedDietsViewModel(
                savedStateHandle = savedStateHandle,
                application = application,
                dietsRepository = dietsRepository
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}


