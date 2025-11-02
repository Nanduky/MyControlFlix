package com.nanduky.mycontrolflix.domain.repository

import com.nanduky.mycontrolflix.data.local.model.DiaEntity

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: HomeRepository.kt
 * Fecha de creación: 02/11/2025 a las 16:08
 *
 */

/**
 * Interfaz que define las operaciones de datos para la pantalla principal (Home).
 * Actúa como un contrato que la capa de datos debe implementar.
 */
interface HomeRepository {
    /**
     * Inserta o actualiza un día en la fuente de datos.
     * @param dia El objeto DiaEntity a guardar.
     */
    suspend fun upsertDia(dia: DiaEntity)
    // Aquí, en el futuro, añadiremos más funciones, como:
    // suspend fun getDiaByFecha(fecha: String): DiaEntity? // para obtener el total de día que tiene el mes
    // suspend fun getDiasDelMes(mes: Int, anio: Int): List<DiaEntity> //  para obtener el nombre del día de la semana
}


