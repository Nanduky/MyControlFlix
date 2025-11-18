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
 * Guarda el estado y sus datos hasta el guardado o borrado
 */

// Definir el nombre del archivo donde se guardarán las preferencias.
private const val USER_PREFERENCES_NAME = "user_preferences"

// Crea una extensión para el Context que nos de acceso al DataStore.
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = USER_PREFERENCES_NAME
)

@Singleton
class UserPreferencesRepository @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    // define una clave para guardar to.do el estado del formulario como un único Sting JSON
    private val HOME_UI_STATE_KEY = stringPreferencesKey("home_ui_state")
    private val DOCUMENT_STATE_KEY = stringPreferencesKey("document_state") //NUEVO


    // Flow para leer el estado guardado
    val homeUiState: Flow<HomeUiState> = context.dataStore.data.map { preferences ->
        preferences[HOME_UI_STATE_KEY]?.let { jsonString ->
            // Si hay un string guardado, lo descodificamos de Json a HomeUiState
            try {
                Json.decodeFromString<HomeUiState>(jsonString)
            } catch (_: Exception) {
                // Si falla la decodificación, devuelve null
                null
            }
        } ?: HomeUiState() // Si no hay un string guardado, devuelve un HomeUiState vacío
    }

    // Función para guardar el estado del formulario
    suspend fun saveHomeUiState(homeUiState: HomeUiState) {
        // Convertimos el objeto HomeUiState a un String en formato JSON
        val jsonString = Json.encodeToString(homeUiState)
        context.dataStore.edit { preferences ->
            preferences[HOME_UI_STATE_KEY] = jsonString
        }
    }

    //NUEVO
    val documentState: Flow<DocumentState> = context.dataStore.data.map { preferences ->
        preferences[DOCUMENT_STATE_KEY]?.let { jsonString ->
            // Si hay un string guardado, lo descodificamos de Json a DocumentState
            try {
                Json.decodeFromString<DocumentState>(jsonString)
            } catch (_: Exception) {
                // Si falla la decodificación, devuelve null
                null
            }
        } ?: DocumentState() // Si no hay un string guardado, devuelve un DocumentState vacío
    }

    //NUEVO
    suspend fun saveDocumentState(documentState: DocumentState) {
        // Convertimos el objeto HomeUiState a un String en formato JSON
        val jsonString = Json.encodeToString(documentState)
        context.dataStore.edit { preferences ->
            preferences[DOCUMENT_STATE_KEY] = jsonString
        }
    }


    // Función para limpiar los datos guardados (útil para el botón "Limpiar") TODO: No se usa
    suspend fun clearHomeUiState() {
        context.dataStore.edit { preferences ->
            preferences.remove(HOME_UI_STATE_KEY)
        }
    }

}


