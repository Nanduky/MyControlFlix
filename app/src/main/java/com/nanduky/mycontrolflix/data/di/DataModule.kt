package com.nanduky.mycontrolflix.data.di

import com.nanduky.mycontrolflix.data.repository.DietRepositoryImpl
import com.nanduky.mycontrolflix.data.repository.DietasRepositoryImpl
import com.nanduky.mycontrolflix.data.repository.HomeRepositoryImpl
import com.nanduky.mycontrolflix.domain.repository.DietasRepository
import com.nanduky.mycontrolflix.domain.repository.DietsRepository
import com.nanduky.mycontrolflix.domain.repository.HomeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DataModule.kt
 * Fecha de creación: 24/10/2025 a las 18:17
 *
 */
/**
 * Módulo de Inyección de Dependencias para la capa de datos.
 *
 * Este módulo se encarga de enseñar a Hilt cómo construir las dependencias
 * definidas en los paquetes 'data' y 'domain'. Al estar instalado en
 * `SingletonComponent`, todas las dependencias proveídas aquí tendrán un ciclo de
 * vida de singleton (existirá una única instancia durante toda la vida de la app).
 *
 * Se utiliza `@Binds` para una mayor eficiencia, enlazando las interfaces
 * (ej: `DietasRepository`) con sus implementaciones concretas (ej: `DietasRepositoryImpl`),
 * las cuales Hilt ya sabe cómo crear gracias a la anotación `@Inject` en sus constructores.
 */

// Estas funciones si que se usan aunque marque lo contrario

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

        @Binds
        abstract fun bindsDietasRepository(dietasRepositoryImpl: DietasRepositoryImpl): DietasRepository

        @Binds
        abstract fun bindsDietsRepository(dietRepositoryImpl: DietRepositoryImpl): DietsRepository

    @Binds
    abstract fun bindsHomeRepository(homeRepositoryImpl: HomeRepositoryImpl): HomeRepository


    // TODO: para borrar cuando esté la DB 
    /*    @Binds
        abstract fun bindsDataSourceDietLocal(dataSourceDietLocalImpl: DataSourceDietLocalImpl): DataSourceDietLocal*/

}