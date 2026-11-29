package com.nanduky.mycontrolflix.data.local.dao

import com.nanduky.mycontrolflix.data.local.model.DietEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: FakeDietDao.kt
 * Fecha de creación: 11/01/2026 a las 19:42
* Fecha de revisión 29/11/2026
 *
 */

/**
 * Una implementación falsa (fake) de DietDao para usar en tests unitarios.
 * Simula el comportamiento del DAO teal usando una lista en memoria.
 */
class FakeDietDao : DietDao {
    // Nuestra "base de datos" falsa. Una simple lista mutable.
    private val diets = mutableListOf<DietEntity>()

    override fun getAvailableYears(): Flow<List<Int>> {
        // Simulamos el Flow. Cogemos los años de nuestra lista,
        // eliminamos duplicados, los ordenamos y los emitimos.
        val years = diets.map { it.anio }.distinct().sortedDescending()
        return flow { emit(years) }
    }

    override fun getDietsByYear(year: Int): Flow<List<DietEntity>> {
        // Filtramos las dietas de nuestra lista y las emitimos.
        val dietsForYears = diets.filter { it.anio == year }
        return flow { emit(dietsForYears) }
    }

    override suspend fun getPrice(
        anio: Int,
        ambito: String,
        tipoDieta: String,
        esAdr: Boolean,
    ): Double? {
        // Buscamos en nuestra lista la primera dieta que coincida.
        return diets
            .find {
                it.anio == anio && it.ambito == ambito && it.tipoDieta == tipoDieta && it.esAdr == esAdr
            }?.precio
    }

    override suspend fun upsertDiet(diet: DietEntity) {
        // Como no tenemos un ID autoincremental, esta función es más simple.
        // Quitamos la dieta si ya existe (basado en el contenido, no en el ID) y añadimos la nueva.
        diets.removeIf { it.anio == diet.anio && it.ambito == diet.ambito && it.tipoDieta == diet.tipoDieta && it.esAdr == diet.esAdr }
        diets.add(diet)
    }

    override suspend fun upsertAll(diets: List<DietEntity>) {
        // Simplemente, añadimos todas las dietas a nuestra lista.
        this.diets.addAll(diets)
    }

    override suspend fun deleteAll() {
        diets.clear()
    }
}

