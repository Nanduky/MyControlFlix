package com.nanduky.mycontrolflix.data.datastore

import androidx.datastore.preferences.core.edit
import androidx.test.platform.app.InstrumentationRegistry
import com.nanduky.mycontrolflix.view.screens.documents.DocumentState
import com.nanduky.mycontrolflix.view.screens.home.HomeUiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.assertTrue

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UserPreferencesRepositoryTest.kt
 * Fecha de creación: 31/12/2025 a las 20:09
 *
 */


class UserPreferencesRepositoryTest() {


    private lateinit var repository: UserPreferencesRepository

    @Before
    fun setUp() {
        // Obtener el contexto y guardarlo
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        // Crear una instancia del repositorio
        repository = UserPreferencesRepository(context)
    }

    @After
    fun tearDown() = runTest {
        // Obtener el contexto
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        // Limpiar las preferencias
        context.dataStore.edit { it.clear() }
    }

    @Test
    fun saveAndReadDocumentState_returnsCorrectState() = runTest {
        val stateToSave = DocumentState(isLoading = true)
        repository.saveDocumentState(stateToSave)
        val stateToRead = repository.documentState.first()
        assertTrue(stateToRead == stateToSave)
    }

    @Test
    fun getHomeUiState_whenNothingIsSaved_returnsDefaultState()  = runTest{
        val stateDefault = HomeUiState()
        val stateToRead = repository.homeUiState.first()
        assertTrue(stateToRead == stateDefault)
    }

    @Test
    fun getDocumentState_whenNothingIsSaved_returnsDefaultState() = runTest {
        val stateDefault = DocumentState()
        repository.saveDocumentState(stateDefault)
        val stateToRead = repository.documentState.first()
        assertTrue(stateToRead == stateDefault)
    }

    @Test
    fun saveAndReadHomeUiState_returnsCorrectState() = runTest {
        val stateToSave = HomeUiState( selectedDate = "Seleccionar fecha")
        repository.saveHomeUiState(stateToSave)
        val stateToRead = repository.homeUiState.first()
        assertTrue(stateToRead == stateToSave)
    }

}