package com.nanduky.mycontrolflix.view.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: OthersActivityViewModelFactory.kt
 * Fecha de creación: 02/10/2025 a las 22:46
 *
 * Revisado
 */

class OthersActivityViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        if (modelClass.isAssignableFrom(OthersActivityViewModel::class.java)) {
            return OthersActivityViewModel() as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}