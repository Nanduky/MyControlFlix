package com.nanduky.mycontrolflix.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nanduky.mycontrolflix.view.screens.documents.DocumentState
import com.nanduky.mycontrolflix.view.screens.home.HomeUiState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UserPreferencesRepository.kt
 * Fecha de creación: 26/10/2025 a las 10:34
 *
 */

/**
 * Repositorio que gestiona la persistencia de estados de UI no guardados,
 * serializándolos como JSON en Preferences DataStore.
 * */

// Definir el nombre del archivo donde se guardarán las preferencias.
private const val USER_PREFERENCES_NAME = "user_preferences"

// Crea una extensión para el Context que nos de acceso al DataStore.
internal val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = USER_PREFERENCES_NAME
)

@Singleton
class UserPreferencesRepository @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    // Define las claves para guardar los estados de las pantallas como un único String JSON
    private val HOME_UI_STATE_KEY = stringPreferencesKey("home_ui_state")
    private val DOCUMENT_STATE_KEY = stringPreferencesKey("document_state")


    // --- HOME STATE ---
    val homeUiState: Flow<HomeUiState> = readState(HOME_UI_STATE_KEY, default = HomeUiState())

    suspend fun saveHomeUiState(homeUiState: HomeUiState) {
        saveState(HOME_UI_STATE_KEY, homeUiState)
    }

    // --- DOCUMENT STATE ---
    val documentState: Flow<DocumentState> = readState(DOCUMENT_STATE_KEY, default = DocumentState())

    suspend fun saveDocumentState(documentState: DocumentState) {
        saveState(DOCUMENT_STATE_KEY, documentState)
    }

    // Función generica para guardar cualquier estado serializable
    private suspend inline fun <reified T> saveState(key: Preferences.Key<String>, state: T) {
        val jsonString = Json.encodeToString(state)
        context.dataStore.edit { preferences ->
            preferences[key] = jsonString
        }
    }

    // Función genérica para leer cualquier estado serializable
    private inline fun <reified T> readState(key: Preferences.Key<String>, default: T): Flow<T> {
        return context.dataStore.data.map { preferences ->
            preferences[key]?.let { jsonString ->
                try {
                    Json.decodeFromString<T>(jsonString)
                } catch (_: Exception) {
                    // Opcional: Loggear el error 'e' para depuración
                    default
                }
            } ?: default
        }
    }
}


