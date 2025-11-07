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
 *
 */

/**
 * Callback para poblar la base de datos con datos iniciales cuando se crea por primera vez.
 * Usa un Provider<DietDao> para evitar un ciclo de dependencias durante la creación
 * de la base de datos.
 */
class DatabasePopulationCallback(
    private val dietDaoProvider: Provider<DietDao>
): RoomDatabase.Callback() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    /**
     * Se llama una ÚNICA vez, cuando la base de datos es creada.
     */
    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)

        // Lanzamos una corrutina
        applicationScope.launch {
            populateDatabase()
        }
    }

    /**
     * Función suspendida que realiza la inserción de datos.
     */
    private suspend fun populateDatabase(){
        // Obtenemos el DAO usando el Provider.
        val dietDao = dietDaoProvider.get()

        // Obtenemos la lista de dietas desde nuestro InitialData.
        val initialDiets = InitialData.getDiets()

        // Usamos el DAO para insertar toda la lista en la base de datos.
        dietDao.upsertAll(initialDiets)
    }
}