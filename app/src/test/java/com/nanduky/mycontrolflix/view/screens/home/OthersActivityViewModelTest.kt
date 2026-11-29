package com.nanduky.mycontrolflix.view.screens.home

import com.nanduky.mycontrolflix.ui.model.EnumOthersActivityOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: OthersActivityViewModelTest.kt
 * Fecha de creación: 29/11/2026 a las 16:21
 *
 */

class OthersActivityViewModelTest {
    private lateinit var viewModel: OthersActivityViewModel

    @Before
    fun setUp() {
        viewModel = OthersActivityViewModel()
    }

    @Test
    fun `al iniciar selectedItem es null por defecto`() {
        assertNull(viewModel.uiState.value.selectedItem)
    }

    @Test
    fun `al seleccionar una actividad actualiza selectedItem en el estado`() {
        val option = EnumOthersActivityOptions.entries.first()

        viewModel.onItemSelectedChange(option)

        assertEquals(option, viewModel.uiState.value.selectedItem)
    }
}
