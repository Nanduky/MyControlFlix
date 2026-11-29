package com.nanduky.mycontrolflix.view.screens.archive

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import com.nanduky.mycontrolflix.view.core.navigation.NavigationDestinations
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: ArchiveMonthsViewModel.kt
 * Fecha de creación: 29/11/2026 a las 22:36
 *
 */

data class MonthArchiveItem(
    val monthNumber: Int,
    val monthName: String,
    val workedDaysCount: Int,
)

data class ArchiveMonthsUiState(
    val anio: Int = 0,
    val meses: List<MonthArchiveItem> = emptyList(),
)

@HiltViewModel
class ArchiveMonthsViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        homeRepository: HomeRepository,
    ) : ViewModel() {
        private val anio: Int = savedStateHandle.toRoute<NavigationDestinations.ArchiveMonths>().anio

        val uiState: StateFlow<ArchiveMonthsUiState> =
            homeRepository
                .getDiasTrabajadosPorMes(anio)
                .map { mapaDias ->
                    val listaMeses =
                        (1..12).map { mesNum ->
                            val nombreMes =
                                Month
                                    .of(mesNum)
                                    .getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es-ES"))
                                    .replaceFirstChar { it.titlecase(Locale.forLanguageTag("es-ES")) }
                            MonthArchiveItem(
                                monthNumber = mesNum,
                                monthName = nombreMes,
                                workedDaysCount = mapaDias[mesNum] ?: 0,
                            )
                        }
                    ArchiveMonthsUiState(
                        anio = anio,
                        meses = listaMeses,
                    )
                }.stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5_000),
                    initialValue = ArchiveMonthsUiState(anio = anio),
                )
    }
