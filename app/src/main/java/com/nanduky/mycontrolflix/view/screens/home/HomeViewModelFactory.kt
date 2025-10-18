package com.nanduky.mycontrolflix.view.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.nanduky.mycontrolflix.domain.usecase.UseCaseHorasCalculator
import com.nanduky.mycontrolflix.domain.usecase.UseCaseHorasCalculatorImpl

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: HomeScreenFactory.kt
 * Fecha de creación: 02/10/2025 a las 19:35
 *
 * Revisado
 */

object HomeViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            val application = extras[APPLICATION_KEY]
                ?: throw IllegalStateException("Application cannot be null")
            val savedStateHandle = extras.createSavedStateHandle()
            val horasCalculatorImp: UseCaseHorasCalculator = UseCaseHorasCalculatorImpl()
            return HomeViewModel(application, horasCalculatorImp, savedStateHandle) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

