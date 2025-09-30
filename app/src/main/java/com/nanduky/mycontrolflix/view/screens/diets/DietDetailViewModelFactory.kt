package com.nanduky.mycontrolflix.view.screens.diets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.nanduky.mycontrolflix.data.datasource.DataSourceDietLocal
import com.nanduky.mycontrolflix.data.datasource.DataSourceDietLocalImp
import com.nanduky.mycontrolflix.data.repository.DietasRepositoryImp
import com.nanduky.mycontrolflix.domain.repository.DietasRepository
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetDietaPorAnioImpl

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietDetailViewModelFactory.kt
 * Fecha de creación: 30/09/2025 a las 21:19
 *
 */


// Crear el Factory para la inyección de dependencias para el viewModel
class DietDetailViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        if (modelClass.isAssignableFrom(DietDetailViewModel::class.java)) {
            val savedStateHandle = extras.createSavedStateHandle()
            // Crea la DataSource (fuente de datos)
            val localDataSource: DataSourceDietLocal = DataSourceDietLocalImp()
            // Crear DietasRepositoryImp, pasándole la DataSource
            val dietasRepository: DietasRepository = DietasRepositoryImp(localDataSource)
            // Crear el UseCase, pasándole el repositorio
            val getDietasPorAnioUseCase = UseCaseGetDietaPorAnioImpl(dietasRepository)
            // Crea el ViewModel
            return DietDetailViewModel(savedStateHandle, getDietasPorAnioUseCase) as T

        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}



