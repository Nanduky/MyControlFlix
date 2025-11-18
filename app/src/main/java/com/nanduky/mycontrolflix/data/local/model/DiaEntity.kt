package com.nanduky.mycontrolflix.data.local.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DiaEntity.kt
 * Fecha de creación: 02/11/2025 a las 11:23
 *
 */

@Serializable
@Entity(tableName = "tabla_mensual")
data class DiaEntity(
    @PrimaryKey()
    val fecha: String, // "dd/MM/yyyy". No tiene valor por defecto porque es obligatoria.
    @ColumnInfo(name = "dia_semana")
    val diaSemana: String = "",
    @ColumnInfo(name = "es_adr")
    val esAdr: Boolean = false,

    @ColumnInfo(name = "hora_inicio")
    val horaInicio: String = "",
    @ColumnInfo(name = "hora_final")
    val horaFinal: String = "",
    @ColumnInfo(name = "total_minutos", defaultValue = "0")
    val totalMinutos: Int = 0,
    @ColumnInfo(name = "total_dietas", defaultValue = "0.0")
    val totalDietas: Double = 0.0,

    @ColumnInfo(name = "desayuno", defaultValue = "0.0")
    val desayuno: Double = 0.0,
    @ColumnInfo(name = "comida", defaultValue = "0.0")
    val comida: Double = 0.0,
    @ColumnInfo(name = "cena", defaultValue = "0.0")
    val cena: Double = 0.0,
    @ColumnInfo(name = "dormir", defaultValue = "0.0")
    val dormir: Double = 0.0,
    @ColumnInfo(name = "extras", defaultValue = "0.0")
    val extras: Double = 0.0
)
