package com.nanduky.mycontrolflix.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.test.core.app.ApplicationProvider
import com.nanduky.mycontrolflix.view.screens.documents.DocumentState
import com.nanduky.mycontrolflix.view.screens.home.HomeUiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UserPreferencesRepositoryTest.kt
 * Fecha de creación: 31/12/2025 a las 20:09
 * Fecha de revisión: 19/12/2026
 *
 */

@RunWith(RobolectricTestRunner::class)
class UserPreferencesRepositoryTest {
    private lateinit var repository: UserPreferencesRepository

    @Before
    fun setUp() {
        // Obtener el contexto y guardarlo
        val context = ApplicationProvider.getApplicationContext<Context>()
        // Crear una instancia del repositorio
        repository = UserPreferencesRepository(context)
    }

    @After
    fun tearDown() =
        runTest {
            // Obtener el contexto
            val context = ApplicationProvider.getApplicationContext<Context>()
            // Limpiar las preferencias
            context.dataStore.edit { it.clear() }
        }

    @Test
    fun saveAndReadDocumentState_returnsCorrectState() =
        runTest {
            val stateToSave = DocumentState(isLoading = true)
            repository.saveDocumentState(stateToSave)
            val stateToRead = repository.documentState.first()
            assertTrue(stateToRead == stateToSave)
        }

    @Test
    fun getHomeUiState_whenNothingIsSaved_returnsDefaultState() =
        runTest {
            val stateDefault = HomeUiState()
            val stateToRead = repository.homeUiState.first()
            assertTrue(stateToRead == stateDefault)
        }

    @Test
    fun getDocumentState_whenNothingIsSaved_returnsDefaultState() =
        runTest {
            val stateDefault = DocumentState()
            repository.saveDocumentState(stateDefault)
            val stateToRead = repository.documentState.first()
            assertTrue(stateToRead == stateDefault)
        }

    @Test
    fun saveAndReadHomeUiState_returnsCorrectState() =
        runTest {
            val stateToSave = HomeUiState(selectedDate = "Seleccionar fecha")
            repository.saveHomeUiState(stateToSave)
            val stateToRead = repository.homeUiState.first()
            assertTrue(stateToRead == stateToSave)
        }

    @Test
    fun saveAndReadLastSeenVersionName_returnsCorrectVersion() =
        runTest {
            val defaultVersion = repository.lastSeenVersionName.first()
            assertTrue(defaultVersion.isEmpty())

            repository.saveLastSeenVersionName("1.2.0")
            val savedVersion = repository.lastSeenVersionName.first()
            assertTrue(savedVersion == "1.2.0")
        }

    @Test
    fun saveAndReadUserName_returnsCorrectName() =
        runTest {
            val defaultName = repository.userName.first()
            assertTrue(defaultName.isEmpty())

            repository.saveUserName("  Fernando Piñón  ")
            val savedName = repository.userName.first()
            assertTrue(savedName == "  Fernando Piñón  ")
        }
}
