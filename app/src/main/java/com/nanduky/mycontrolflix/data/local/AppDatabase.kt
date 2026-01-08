package com.nanduky.mycontrolflix.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nanduky.mycontrolflix.data.local.dao.DiaDao
import com.nanduky.mycontrolflix.data.local.dao.DietDao
import com.nanduky.mycontrolflix.data.local.model.DiaEntity
import com.nanduky.mycontrolflix.data.local.model.DietEntity

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: AppDatabase.kt
 * Fecha de creación: 02/11/2025 a las 15:29
 *
 */

/**
 * Clase principal de la base de datos de la aplicación, implementada con Room.
 * Define las entidades (tablas) y proporciona acceso a los DAOs.
 */
@Database(
    entities = [DiaEntity::class, DietEntity::class],
    version = 1, // version de la base de datos
    exportSchema = true // para que se pueda exportar el esquema de la base de datos

)
abstract class AppDatabase : RoomDatabase() {
    abstract fun diaDao(): DiaDao
    abstract fun dietDao(): DietDao
}



