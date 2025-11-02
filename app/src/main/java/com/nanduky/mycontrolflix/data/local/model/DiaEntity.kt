package com.nanduky.mycontrolflix.data.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DiaEntity.kt
 * Fecha de creación: 02/11/2025 a las 11:23
 *
 */

@Entity(tableName = "tabla_mensual")
data class DiaEntity(
    @PrimaryKey()
    val fecha: String, // "dd/MM/yyyy". No tiene valor por defecto porque es obligatoria.
    val diaSemana: String = "",
    val adr: Boolean =  false,
    val horaInicio: String = "",
    val horaFinal: String = "",
    val desayuno: Double = 0.0,
    val comida: Double = 0.0,
    val cena: Double = 0.0,
    val dormir: Double = 0.0,
    val extras: Double = 0.0
)
