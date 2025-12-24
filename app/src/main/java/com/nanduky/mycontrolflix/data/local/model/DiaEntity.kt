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
    @ColumnInfo(name = "total_minutos")
    val totalMinutos: Int = 0,
    @ColumnInfo(name = "total_dietas")
    val totalDietas: Double = 0.0,

    @ColumnInfo(name = "desayuno")
    val desayuno: Double = 0.0,
    @ColumnInfo(name = "comida")
    val comida: Double = 0.0,
    @ColumnInfo(name = "cena")
    val cena: Double = 0.0,
    @ColumnInfo(name = "dormir")
    val dormir: Double = 0.0,
    @ColumnInfo(name = "extras")
    val extras: Double = 0.0,

    @ColumnInfo(name = "nombre_desayuno")
    val nombreDesayuno: String = "",
    @ColumnInfo(name = "nombre_comida")
    val nombreComida: String = "",
    @ColumnInfo(name = "nombre_cena")
    val nombreCena: String = "",
    @ColumnInfo(name = "nombre_dormir")
    val nombreDormir: String = ""
)


