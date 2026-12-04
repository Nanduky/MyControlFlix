package com.nanduky.mycontrolflix.di

import android.content.Context
import androidx.room.Room
import com.nanduky.mycontrolflix.data.local.AppDatabase
import com.nanduky.mycontrolflix.data.local.DatabasePopulationCallback
import com.nanduky.mycontrolflix.data.local.dao.DietDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Provider
import javax.inject.Singleton

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DatabaseModule.kt
 * Fecha de creación: 02/11/2025 a las 15:48
 * Fecha de revisión: 04/12/2026
 *
 */

/**
 * Módulo de Inyección de Dependencias para la capa de datos.
 *
 * Este módulo se encarga de proveer las dependencias necesarias para la capa de datos.
 */

@Module // Manual de instrucciones
@InstallIn(SingletonComponent::class) // vive mientras viva la app
object DatabaseModule {
    // FABRICAR EL CALLBACK
    @Provides
    @Singleton
    fun provideDatabasePopulationCallback(
        // Pedimos a hilt un Provider<DietDao> para evitar la dependencia circular
        dietDaoProvider: Provider<DietDao>,
    ): DatabasePopulationCallback = DatabasePopulationCallback(dietDaoProvider)

    // FABRICAR LA BASE DE DATOS
    @Provides // Proveedor de algo
    @Singleton // Se crea una sola vez y se reutiliza
    fun provideAppDatabase(
        @ApplicationContext context: Context,
        populationCallback: DatabasePopulationCallback,
    ): AppDatabase =
        Room
            .databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "mycontrolflix_database", // Nombre del fichero de la base de datos
            ).addMigrations(AppDatabase.MIGRATION_1_2)
            .addCallback(populationCallback) // Añadir el callback a la base de datos
            .build()

    // FABRICAR EL DiaDao
    @Provides
    fun provideDiaDao(appDatabase: AppDatabase) = appDatabase.diaDao()

    @Provides
    fun provideDietDao(appDatabase: AppDatabase) = appDatabase.dietDao()
}
