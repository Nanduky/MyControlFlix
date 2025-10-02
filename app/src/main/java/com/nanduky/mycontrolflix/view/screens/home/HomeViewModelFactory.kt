package com.nanduky.mycontrolflix.view.screens.home

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nanduky.mycontrolflix.domain.usecase.UseCaseHorasCalculator
import com.nanduky.mycontrolflix.domain.usecase.UseCaseHorasCalculatorImpl

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: HomeScreenFactory.kt
 * Fecha de creación: 02/10/2025 a las 19:35
 *
 * Revisado
 */

class HomeViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            val horasCalculatorImp: UseCaseHorasCalculator = UseCaseHorasCalculatorImpl()
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(application, horasCalculatorImp) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

