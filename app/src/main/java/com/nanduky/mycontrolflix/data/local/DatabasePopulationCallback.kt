package com.nanduky.mycontrolflix.data.local

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.nanduky.mycontrolflix.data.InitialData
import com.nanduky.mycontrolflix.data.local.dao.DietDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Provider

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DatabasePopulationCallback.kt
 * Fecha de creación: 07/11/2025 a las 21:05
 * Fecha de revisión: 04/12/2026
 *
 */

/**
 * Callback para poblar la base de datos con datos iniciales cuando se crea por primera vez.
 * Usa un Provider<DietDao> para evitar un ciclo de dependencias durante la creación
 * de la base de datos.
 */
class DatabasePopulationCallback(
    private val dietDaoProvider: Provider<DietDao>,
) : RoomDatabase.Callback() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var isCreating = false

    /**
     * Se llama una ÚNICA vez, cuando la base de datos es creada.
     */
    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        isCreating = true

        // Lanzamos una corrutina
        applicationScope.launch {
            populateDatabase()
        }
    }

    /**
     * Sincroníza los precios de dietas iniciales al abrir la base de datos existente.
     */
    override fun onOpen(db: SupportSQLiteDatabase) {
        super.onOpen(db)
        if (isCreating) { // <-- NUEVO
            isCreating = false // <-- NUEVO
            return // <-- NUEVO
        } // <-- NUEVO
        applicationScope.launch {
            populateDatabase()
        }
    }

    /**
     * Función suspendida que realiza la inserción de datos.
     */
    private suspend fun populateDatabase() {
        // Obtenemos el DAO usando el Provider.
        val dietDao = dietDaoProvider.get()

        // Obtenemos la lista de dietas desde nuestro InitialData.
        val initialDiets = InitialData.getDiets()

        // Limpiamos precios anteriores para evitar duplicados por ir autogenerando
        dietDao.resyncDiets(initialDiets)
    }
}
