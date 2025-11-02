package com.nanduky.mycontrolflix.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nanduky.mycontrolflix.data.local.dao.DiaDao
import com.nanduky.mycontrolflix.data.local.model.DiaEntity

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: AppDAtaBase.kt
 * Fecha de creación: 02/11/2025 a las 15:29
 *
 */

/**
 * Clase abstracta que representa la base de datos de la aplicación.
 *
 */

@Database(entities = [DiaEntity::class], version = 1)
 abstract class AppDatabase: RoomDatabase() {
    abstract fun diaDao(): DiaDao
}