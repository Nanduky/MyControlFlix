package com.nanduky.mycontrolflix.view.screens.diets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import com.nanduky.mycontrolflix.data.datasource.DataSourceDietLocal
import com.nanduky.mycontrolflix.data.datasource.DataSourceDietLocalImpl
import com.nanduky.mycontrolflix.data.repository.DietRepositoryImpl
import com.nanduky.mycontrolflix.domain.repository.DietsRepository
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetAniosDisponibles
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetAniosDisponiblesImpl

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietsAniosViewModelFactory.kt
 * Fecha de creación: 30/09/2025 a las 21:25
 *
 * Revisado
 */


// Crear el Factory para la inyección de dependencias para el viewModel
object DietsAniosViewModelFactory : ViewModelProvider.Factory {
    // Creamos las dependencias aquí manualmente por ahora.
/*

    */

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        if (modelClass.isAssignableFrom(DietsAniosViewModel::class.java)) {
            val application = extras[APPLICATION_KEY]
                ?: throw IllegalArgumentException("Application not found in extras")
            val localDataSource : DataSourceDietLocal = DataSourceDietLocalImpl(application)
            val dietsRepository : DietsRepository = DietRepositoryImpl(localDataSource)
            val useCaseGetAniosDisponibles: UseCaseGetAniosDisponibles =
                UseCaseGetAniosDisponiblesImpl(dietsRepository)

            return DietsAniosViewModel(useCaseGetAniosDisponibles) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

