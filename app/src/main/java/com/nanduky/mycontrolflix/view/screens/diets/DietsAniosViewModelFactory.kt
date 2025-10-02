package com.nanduky.mycontrolflix.view.screens.diets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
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
class DietsAniosViewModelFactory : ViewModelProvider.Factory {
    // Creamos las dependencias aquí manualmente por ahora.
    private val localDataSource : DataSourceDietLocal = DataSourceDietLocalImpl()
    private val dietsRepository : DietsRepository = DietRepositoryImpl(localDataSource)
    private val useCaseGetAniosDisponibles: UseCaseGetAniosDisponibles =
        UseCaseGetAniosDisponiblesImpl(dietsRepository)

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DietsAniosViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DietsAniosViewModel(useCaseGetAniosDisponibles) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

