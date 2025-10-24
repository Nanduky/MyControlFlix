package com.nanduky.mycontrolflix.domain.di

import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetAniosDisponibles
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetAniosDisponiblesImpl
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetDietaPorAnio
import com.nanduky.mycontrolflix.domain.usecase.UseCaseGetDietaPorAnioImpl
import com.nanduky.mycontrolflix.domain.usecase.UseCaseHorasCalculator
import com.nanduky.mycontrolflix.domain.usecase.UseCaseHorasCalculatorImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DomainModule.kt
 * Fecha de creación: 24/10/2025 a las 19:12
 *
 */

/**
 * Módulo de Hilt para la capa de Dominio (Domain Layer).
 *
 * Este módulo se encarga de proveer las implementaciones para las interfaces
 * de los Casos de Uso (Use Cases). Utiliza @Binds para enlazar las interfaces
 * con sus implementaciones, las cuales Hilt ya sabe cómo construir gracias a
 * la anotación @Inject en sus constructores.
 */

@Module
@InstallIn(SingletonComponent::class)
abstract class DomainModule {

    @Binds
    abstract fun bindsUseCaseGetAniosDisponibles(
        useCaseGetAniosDisponiblesImpl: UseCaseGetAniosDisponiblesImpl
    ): UseCaseGetAniosDisponibles

    @Binds
    abstract fun bindsUseCaseGetDietaPorAnio(
        useCaseGetDietaPorAnioImpl: UseCaseGetDietaPorAnioImpl
    ): UseCaseGetDietaPorAnio

    @Binds
    abstract fun bindsUseCaseHorasCalculator(
        useCaseHorasCalculatorImpl: UseCaseHorasCalculatorImpl
    ): UseCaseHorasCalculator


}



